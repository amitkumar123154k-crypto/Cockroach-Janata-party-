package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    LOGIN,
    FEED,
    EXPLORE_SEARCH,
    CREATE_POST,
    CHATS,
    NOTIFICATIONS,
    PROFILE,
    SETTINGS
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository.getRepository(application)

    // Current State Managers
    private val _currentScreen = MutableStateFlow(AppScreen.LOGIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active Selection States
    private val _activeGroupId = MutableStateFlow<Int?>(null)
    val activeGroupId: StateFlow<Int?> = _activeGroupId.asStateFlow()

    private val _selectedPostIdForComments = MutableStateFlow<Int?>(null)
    val selectedPostIdForComments: StateFlow<Int?> = _selectedPostIdForComments.asStateFlow()

    // Safety Alert States
    private val _safetyMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val safetyMessage: SharedFlow<String> = _safetyMessage.asSharedFlow()

    private val _uploadingStatus = MutableStateFlow(false)
    val uploadingStatus: StateFlow<Boolean> = _uploadingStatus.asStateFlow()

    // Data Source Mapping
    val allPosts: StateFlow<List<PostEntity>> = combine(repository.allPosts, _searchQuery) { posts, query ->
        if (query.isBlank()) {
            posts
        } else {
            posts.filter { it.caption.contains(query, ignoreCase = true) || it.authorName.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGroups: StateFlow<List<GroupEntity>> = combine(repository.allGroups, _searchQuery) { groups, query ->
        if (query.isBlank()) {
            groups
        } else {
            groups.filter { it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Group Messages Mapping
    val activeGroupMessages: StateFlow<List<MessageEntity>> = _activeGroupId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getMessagesForGroup(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Post Comments Mapping
    val activePostComments: StateFlow<List<CommentEntity>> = _selectedPostIdForComments.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getCommentsForPost(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Prepopulate interesting CJP materials on startup if DB is empty
        viewModelScope.launch {
            repository.allPosts.first().let { currentList ->
                if (currentList.isEmpty()) {
                    initializeMockCockroachData()
                }
            }
        }
    }

    // --- Navigation ---
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectGroup(groupId: Int?) {
        _activeGroupId.value = groupId
        if (groupId != null) {
            _currentScreen.value = AppScreen.CHATS
        }
    }

    fun selectPostComments(postId: Int?) {
        _selectedPostIdForComments.value = postId
    }

    // --- Search ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Auth/Profile Actions ---
    fun loginOrSignUp(id: String, name: String) {
        viewModelScope.launch {
            // Check if user exists
            var user = repository.getUserSync(id)
            if (user == null) {
                user = UserEntity(
                    id = id,
                    name = name,
                    avatar = "🪳",
                    bio = "कॉकरोच जनता पार्टी (CJP) का कर्मठ कार्यकर्ता! कूड़ेदान हमारी ताक़त है। ✊",
                    banner = "#2E7D32" // Green primary CJP brand color
                )
                repository.registerOrUpdateUser(user)
            }
            _currentUser.value = user
            _currentScreen.value = AppScreen.FEED
            
            // Welcome Notification
            repository.registerOrUpdateUser(user)
        }
    }

    fun updateProfile(name: String, bio: String, avatar: String, isPrivate: Boolean, allowSharing: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                name = name,
                bio = bio,
                avatar = avatar,
                isPrivateProfile = isPrivate,
                allowSharing = allowSharing
            )
            repository.registerOrUpdateUser(updated)
            _currentUser.value = updated
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(isDarkMode = enabled)
            repository.registerOrUpdateUser(updated)
            _currentUser.value = updated
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.LOGIN
    }

    // --- Social / Feed Interactions ---
    fun uploadPost(caption: String, imageUrl: String, isVideo: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _uploadingStatus.value = true
            val result = repository.createPost(
                userId = user.id,
                authorName = user.name,
                authorAvatar = user.avatar,
                imageUrl = imageUrl,
                isVideo = isVideo,
                caption = caption
            )
            _uploadingStatus.value = false
            when (result) {
                is PostResult.Success -> {
                    _currentScreen.value = AppScreen.FEED
                }
                is PostResult.Blocked -> {
                    _safetyMessage.tryEmit(result.reason)
                }
                is PostResult.Error -> {
                    _safetyMessage.tryEmit("अपलोड करने में त्रुटि: ${result.message}")
                }
            }
        }
    }

    fun toggleLike(postId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleLike(postId, user.id)
        }
    }

    fun addComment(postId: Int, text: String) {
        val user = _currentUser.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val (isSafe, reason) = GeminiModerator.checkContentContentSafety(text)
            if (isSafe) {
                repository.addComment(postId, user.id, user.name, user.avatar, text)
            } else {
                _safetyMessage.tryEmit("कमेंट ब्लॉक किया गया: $reason")
            }
        }
    }

    fun reportPost(postId: Int, reason: String) {
        viewModelScope.launch {
            repository.reportPost(postId, reason)
        }
    }

    // --- Groups & Messenger Actions ---
    fun createGroup(name: String, description: String) {
        val user = _currentUser.value ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            val (isSafe, reason) = GeminiModerator.checkContentContentSafety(name + " " + description)
            if (isSafe) {
                val id = repository.createGroup(name, description, user.id)
                selectGroup(id.toInt())
            } else {
                _safetyMessage.tryEmit("समूह निर्माण ब्लॉक किया गया: $reason")
            }
        }
    }

    fun sendMessage(text: String) {
        val user = _currentUser.value ?: return
        val groupId = _activeGroupId.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(groupId, user.id, user.name, user.avatar, text)
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    // --- Prepopulating SATIRICAL CJP / COCKROACH JANATA PARTY Post Content ---
    private suspend fun initializeMockCockroachData() {
        // Pre-create some famous cockroach influencers
        val laela = UserEntity("laela", "सेनापति लाला", "🪳", "गंदगी हमारी ताक़त है!", "#2E7D32")
        val kalu = UserEntity("kalu", "क्रांतिकारी कालू", "🐜", "अन्याय के ख़िलाफ़ चींटी और कॉकरोच का गठबंधन।", "#7B1FA2")
        val kadak = UserEntity("kadak", "लेफ्टिनent कड़क", "🦗", "हिट्स (HIT) मुक्त भारत हमारा संकल्प है।", "#1976D2")

        repository.registerOrUpdateUser(laela)
        repository.registerOrUpdateUser(kalu)
        repository.registerOrUpdateUser(kadak)

        // Mock Groups
        val grpId1 = repository.createGroup("CJP मुख्य कार्यालय 🪳", "कॉकरोच जनता पार्टी की मुख्य क्रांतिकारी रणनीति यहाँ तय होगी।", "laela")
        val grpId2 = repository.createGroup("रसोई घर छापामार दस्ता 🍲", "रात 2 बजे के रसोइया सर्जिकल हमलों की चर्चा।", "kalu")

        // Populate introductory messages inside groups
        repository.sendMessage(grpId1.toInt(), "laela", "सेनापति लाला", "🪳", "सभी मित्रों को सूचित किया जाता है कि कूड़ेदान आवंटन अभियान जल्द शुरू होगा।")
        repository.sendMessage(grpId1.toInt(), "kadak", "लेफ्टिनent कड़क", "🦗", "सेनापति, मनुष्य फिर से नया वैक्यूम क्लीनर लाए हैं। चौकन्ना रहें!")
        
        repository.sendMessage(grpId2.toInt(), "kalu", "क्रांतिकारी कालू", "🐜", "साथियों! आज रात 1 बजे चीनी के डब्बे पर हमला निश्चित है। संगठित रहें!")

        // Prepopulate Mock Posts (Custom images placeholders designed with emojis or styled text)
        // Post 1
        repository.createPost(
            userId = "laela",
            authorName = "सेनापति लाला",
            authorAvatar = "🪳",
            imageUrl = "https://images.unsplash.com/photo-1578328819058-b69f3a3b0f6b?w=400", // Garbage bin photo reference
            isVideo = false,
            caption = "भाइयों और बहनों! कूड़ेदान हमारा जन्मसिद्ध अधिकार है, और हम इसे लेकर रहेंगे! कॉकरोच जनता पार्टी जिंदाबाद! 🪳✊ #CJP #Unity #CleanDustbins"
        ).let { result ->
            if (result is PostResult.Success) {
                repository.toggleLike(result.postId, "kalu")
                repository.addComment(result.postId, "kalu", "क्रांतिकारी कालू", "🐜", "पूर्ण समर्थन लाला भाई! हर नाली हमारा किला है! ✊🚩")
                repository.addComment(result.postId, "kadak", "लेफ्टिनent कड़क", "🦗", "इंसानों की हिट स्प्रे की साज़िश नाकाम करेंगे!")
            }
        }

        // Post 2
        repository.createPost(
            userId = "kalu",
            authorName = "क्रांतिकारी कालू",
            authorAvatar = "🐜",
            imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400", // Tasty food bowl references
            isVideo = false,
            caption = "रसोई घर में आधी रात का सर्जिकल स्ट्राइक सफ़ल रहा! पूरा पनीर डोसा हमारा! 🍲🧈🍳 सब मिलकर खाओ!"
        ).let { result ->
            if (result is PostResult.Success) {
                repository.toggleLike(result.postId, "laela")
                repository.addComment(result.postId, "laela", "सेनापति लाला", "🪳", "क्या बात है! मुझे भी थोड़ा भाग भेजो।")
            }
        }

        // Post 3
        repository.createPost(
            userId = "kadak",
            authorName = "लेफ्टिनent कड़क",
            authorAvatar = "🦗",
            imageUrl = "https://images.unsplash.com/photo-1533227268222-75828538a3bd?w=400", // Alert sign
            isVideo = true,
            caption = "इंसान चाहे जितनी भी हिट्स (HIT Spray) छिड़क ले, कॉकरोच और कीट सेना कभी नहीं झुकेगी! अमर रहें! 🩹🧴❌💥"
        )
    }
}
