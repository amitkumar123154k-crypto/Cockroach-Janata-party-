package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

sealed class PostResult {
    data class Success(val postId: Int) : PostResult()
    data class Blocked(val reason: String) : PostResult()
    data class Error(val message: String) : PostResult()
}

class AppRepository(private val db: AppDatabase) {

    // DAOs
    private val userDao = db.userDao()
    private val postDao = db.postDao()
    private val commentDao = db.commentDao()
    private val groupDao = db.groupDao()
    private val messageDao = db.messageDao()
    private val notificationDao = db.notificationDao()

    // Flow Properties for UI
    val allPosts: Flow<List<PostEntity>> = postDao.getAllPosts()
    val allGroups: Flow<List<GroupEntity>> = groupDao.getAllGroups()
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.getNotifications()

    // --- User Related Actions ---
    fun getUser(id: String): Flow<UserEntity?> = userDao.getUser(id)
    
    suspend fun getUserSync(id: String): UserEntity? = userDao.getUserSync(id)

    suspend fun registerOrUpdateUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    // --- Post Related Actions with Content Moderation ---
    suspend fun createPost(
        userId: String,
        authorName: String,
        authorAvatar: String,
        imageUrl: String,
        isVideo: Boolean,
        caption: String
    ): PostResult {
        // Run AI-powered or fallback content moderation
        val (isSafe, reason) = GeminiModerator.checkContentContentSafety(caption)
        if (!isSafe) {
            // Unsafe content blocked! Insert a notification about attempts if needed
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "एआई सुरक्षा ब्लॉक (AI Blocked Post)",
                    description = "आपका पोस्ट ब्लॉक किया गया क्योंकि यह आपत्तिजनक सामग्री नीतियों का उल्लंघन करता है। कारण: $reason",
                    isRead = false
                )
            )
            return PostResult.Blocked(reason)
        }

        return try {
            val post = PostEntity(
                userId = userId,
                authorName = authorName,
                authorAvatar = authorAvatar,
                imageUrl = imageUrl,
                isVideo = isVideo,
                caption = caption
            )
            val id = postDao.insertPost(post)
            
            // Add a mock notification for other users
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "नया पोस्ट अपलोड हुआ! 🪳",
                    description = "$authorName ने कॉकरोच जनता पार्टी में नया पोस्ट अपलोड किया!",
                    isRead = false
                )
            )
            PostResult.Success(id.toInt())
        } catch (e: Exception) {
            PostResult.Error(e.message ?: "अज्ञात त्रुटि")
        }
    }

    suspend fun toggleLike(postId: Int, currentUserId: String) {
        // Find post, if exists, toggle like
        val postsList = postDao.getAllPosts().firstOrNull() ?: return
        val post = postsList.find { it.id == postId } ?: return
        
        val newIsLiked = !post.isLikedByCurrentUser
        val newLikesCount = if (newIsLiked) post.likesCount + 1 else maxOf(0, post.likesCount - 1)
        
        val updatedPost = post.copy(
            isLikedByCurrentUser = newIsLiked,
            likesCount = newLikesCount
        )
        postDao.updatePost(updatedPost)

        if (newIsLiked) {
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "पसंद किया गया! (Liked)",
                    description = "आपके पोस्ट को कॉकरोच जनता पार्टी के साथी सदस्य द्वारा लाइक किया गया!",
                    isRead = false
                )
            )
        }
    }

    suspend fun deletePost(postId: Int) {
        postDao.deletePost(postId)
    }

    suspend fun reportPost(postId: Int, reason: String) {
        // Flag the post as reported so it gets hidden
        val postsList = postDao.getAllPosts().firstOrNull() ?: return
        val post = postsList.find { it.id == postId } ?: return
        
        val updatedPost = post.copy(
            reported = true,
            reportReason = reason
        )
        postDao.updatePost(updatedPost)

        notificationDao.insertNotification(
            NotificationEntity(
                title = "कंटेंट रिपोर्ट किया गया (Reported)",
                description = "एक पोस्ट को सफलतापूर्वक रिपोर्ट किया गया। हमारी टीम समीक्षा करेगी।",
                isRead = false
            )
        )
    }

    // --- Comments Related Actions ---
    fun getCommentsForPost(postId: Int): Flow<List<CommentEntity>> = commentDao.getCommentsForPost(postId)

    suspend fun addComment(postId: Int, authorId: String, authorName: String, authorAvatar: String, text: String) {
        val comment = CommentEntity(
            postId = postId,
            authorId = authorId,
            authorName = authorName,
            authorAvatar = authorAvatar,
            text = text
        )
        commentDao.insertComment(comment)

        notificationDao.insertNotification(
            NotificationEntity(
                title = "नया कमेंट आया! 💬",
                description = "$authorName ने आपके पोस्ट पर कमेंट किया: '$text'",
                isRead = false
            )
        )
    }

    // --- Chat Groups & Direct Messages ---
    suspend fun createGroup(name: String, description: String, creatorId: String): Long {
        val group = GroupEntity(
            name = name,
            description = description,
            creatorId = creatorId
        )
        val groupId = groupDao.insertGroup(group)

        // Prepopulate standard CJP welcoming message
        messageDao.insertMessage(
            MessageEntity(
                groupId = groupId.toInt(),
                senderId = "system",
                senderName = "कॉकरोच सेनापति",
                senderAvatar = "🪳",
                text = "कॉकरोच जनता पार्टी (CJP) के नए ग्रुप '$name' में सभी का स्वागत है! देश में क्रांति की शुरुआत यहीं से होगी! ✊✊"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                title = "नया ग्रुप बनाया गया!",
                description = "सफलतापूर्वक '$name' ग्रुप का गठन किया गया!",
                isRead = false
            )
        )

        return groupId
    }

    fun getMessagesForGroup(groupId: Int): Flow<List<MessageEntity>> = messageDao.getMessagesForGroup(groupId)

    suspend fun sendMessage(groupId: Int, senderId: String, senderName: String, senderAvatar: String, text: String) {
        // First clean/moderate the chat text fallback
        val (isSafe, reason) = GeminiModerator.checkContentContentSafety(text)
        val processedText = if (isSafe) text else "⚠️ [यह संदेश आपत्तिजनक होने के कारण एआई द्वारा सेंसर किया गया]"

        val msg = MessageEntity(
            groupId = groupId,
            senderId = senderId,
            senderName = senderName,
            senderAvatar = senderAvatar,
            text = processedText
        )
        messageDao.insertMessage(msg)
    }

    // --- Notification Actions ---
    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllNotificationsAsRead()
    }

    companion object {
        @Volatile
        private var INSTANCE: AppRepository? = null

        fun getRepository(context: Context): AppRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getDatabase(context)
                val repository = AppRepository(db)
                INSTANCE = repository
                repository
            }
        }
    }
}
