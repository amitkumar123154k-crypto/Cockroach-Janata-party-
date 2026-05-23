package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import androidx.compose.ui.res.painterResource

// ==========================================
// 1. LOGIN SCREEN
// ==========================================
@Composable
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }

    // Google Sign-In states
    var showGoogleSelector by remember { mutableStateOf(false) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var googleSigningInUserEmail by remember { mutableStateOf("") }
    var googleSigningInUserName by remember { mutableStateOf("") }

    if (isGoogleSigningIn) {
        LaunchedEffect(googleSigningInUserEmail) {
            kotlinx.coroutines.delay(1500) // Beautiful authentic sign-in delay
            isGoogleSigningIn = false
            onLoginSuccess(googleSigningInUserEmail, googleSigningInUserName)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2C16), // Dark green
                        Color(0xFF1E5B2C), // Vibrant green
                        Color(0xFF6E5618)  // Saturated mustard
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cockroach CJP Flag Emblem
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🪳", fontSize = 48.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "कॉकरोच जनता पार्टी",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "कूड़ेदान संकल्प मोर्चा (CJP Social)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Input Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("पूरा नाम (Full Name)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Input Phone/Email
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("फोन नंबर या ईमेल (Phone/Email)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("identifier_input"),
                    leadingIcon = { Icon(imageVector = Icons.Default.ContactMail, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp)
                )

                if (inputError.isNotBlank()) {
                    Text(
                        text = inputError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || identifier.isBlank()) {
                            inputError = "कृपया सभी फ़ील्ड भरें!"
                        } else {
                            onLoginSuccess(identifier.trim(), name.trim())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = "क्रांति में शामिल हों ✊",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // OR Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Divider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
                    Text(
                        text = "या (OR)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        fontWeight = FontWeight.Medium
                    )
                    Divider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Google Sign In Button
                OutlinedButton(
                    onClick = {
                        showGoogleSelector = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_login_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1F1F1F)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)) // Soft grey border typical for Google
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = com.example.R.drawable.ic_google),
                            contentDescription = "Google Logo",
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Google से साइन इन करें",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1F1F1F)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "✓ १००% सुरक्षित स्थानीय बैकअप • प्राइवेसी प्रोटेक्टेड",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        // Simulating Google Account Selector Dialog (One-Tap/Google Chooser)
        if (showGoogleSelector) {
            AlertDialog(
                onDismissRequest = { showGoogleSelector = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(28.dp),
                containerColor = Color.White,
                tonalElevation = 6.dp,
                title = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Small stylized google logo indicator
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = com.example.R.drawable.ic_google),
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(28.dp),
                                tint = Color.Unspecified
                            )
                        }
                        Text(
                            text = "एक खाता चुनें",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1F1F),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "com.aistudio.cockroachjp पर आगे बढ़ने के लिए",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5F6368),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                },
                text = {
                    val accounts = listOf(
                        Pair("amitkumar123154k@gmail.com", "Amit Kumar"),
                        Pair("cjp.warrior@gmail.com", "क्रांतिकारी कॉकरोच"),
                        Pair("janata.sevak@gmail.com", "जनता सेवक (CJP)")
                    )

                    Column {
                        Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 8.dp))
                        
                        accounts.forEach { account ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        googleSigningInUserEmail = account.first
                                        googleSigningInUserName = account.second
                                        isGoogleSigningIn = true
                                        showGoogleSelector = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Circular Avatar with initials
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(0xFFE8F0FE), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = account.second.take(1),
                                        color = Color(0xFF1967D2),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = account.second,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1F1F1F)
                                    )
                                    Text(
                                        text = account.first,
                                        fontSize = 12.sp,
                                        color = Color(0xFF5F6368)
                                    )
                                }
                            }
                            Divider(color = Color(0xFFF1F3F4))
                        }

                        // Use another account option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    googleSigningInUserEmail = "user.new@gmail.com"
                                    googleSigningInUserName = "नया उपयोगकर्ता"
                                    isGoogleSigningIn = true
                                    showGoogleSelector = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).padding(8.dp),
                                tint = Color(0xFF5F6368)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "दूसरा खाता जोड़ें",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A73E8)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "आगे बढ़ने के लिए Google आपका नाम, ईमेल पता और प्रोफाइल फोटो CJP Social के साथ साझा करेगा। ऐप का उपयोग करने से पहले इसकी गोपनीयता नीति और नियमों की समीक्षा करें।",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF5F6368),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                },
                confirmButton = {}
            )
        }

        // Beautiful full modal Loader for Google Sign-In progress
        if (isGoogleSigningIn) {
            AlertDialog(
                onDismissRequest = {},
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                title = null,
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF4285F4),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Google से साइन इन किया जा रहा है...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1F1F1F)
                        )
                        Text(
                            text = "कृपया प्रतीक्षा करें...",
                            fontSize = 12.sp,
                            color = Color(0xFF5F6368),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                },
                confirmButton = {}
            )
        }
    }
}

// ==========================================
// 2. FEED SCREEN
// ==========================================
@Composable
fun FeedScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.allPosts.collectAsStateWithLifecycle()
    var selectedCommentPostId by remember { mutableStateOf<Int?>(null) }
    val comments by viewModel.activePostComments.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        if (posts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🪹", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "कोई पोस्ट उपलब्ध नहीं है।",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "पहले कार्यकर्ता बनें और पहली क्रांतिकारी सामग्री अपलोड करें!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.navigateTo(AppScreen.CREATE_POST) }) {
                    Text("नया पोस्ट बनाएं ✏️")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(posts) { post ->
                    FeedItemCard(
                        post = post,
                        onLikeClick = { viewModel.toggleLike(post.id) },
                        onCommentsClick = {
                            selectedCommentPostId = post.id
                            viewModel.selectPostComments(post.id)
                        },
                        onReportClick = { reason ->
                            viewModel.reportPost(post.id, reason)
                        }
                    )
                }
            }
        }

        // Drop-up comments sheet
        if (selectedCommentPostId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable {
                        selectedCommentPostId = null
                        viewModel.selectPostComments(null)
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(modifier = Modifier.clickable(enabled = false, onClick = {})) {
                    CommentsSection(
                        comments = comments,
                        onAddComment = { text ->
                            viewModel.addComment(selectedCommentPostId!!, text)
                        },
                        onClose = {
                            selectedCommentPostId = null
                            viewModel.selectPostComments(null)
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. EXPLORE / SEARCH SCREEN
// ==========================================
@Composable
fun ExploreSearchScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val posts by viewModel.allPosts.collectAsStateWithLifecycle()
    val groups by viewModel.allGroups.collectAsStateWithLifecycle()

    var activeTabFilter by remember { mutableStateOf("POSTS") } // POSTS or GROUPS

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search text field
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("कार्यकर्ता या हैशटैग खोजें...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = null)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Categories selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTabFilter == "POSTS",
                onClick = { activeTabFilter = "POSTS" },
                label = { Text("पार्टी पोस्ट्स ✨ (${posts.size})") }
            )
            FilterChip(
                selected = activeTabFilter == "GROUPS",
                onClick = { activeTabFilter = "GROUPS" },
                label = { Text("चैट ग्रुप्स 🪺 (${groups.size})") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Display Filter Results
        if (activeTabFilter == "POSTS") {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (posts.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔍 No Matching Posts", fontWeight = FontWeight.Bold)
                            Text("कोई मेल खाने वाला पार्टी पोस्ट नहीं मिला।")
                        }
                    }
                }
                items(posts) { post ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(AppScreen.FEED) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = post.authorAvatar, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = post.authorName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = post.caption,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp
                                )
                            }
                            Icon(imageVector = Icons.Default.Favorite, tint = Color.Red, contentDescription = null)
                            Text(text = " ${post.likesCount}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (groups.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔍 No Matching Groups", fontWeight = FontWeight.Bold)
                            Text("कोई चैट समूह नहीं मिला।")
                        }
                    }
                }
                items(groups) { group ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectGroup(group.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = group.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(imageVector = Icons.Default.ArrowForwardIos, modifier = Modifier.size(14.dp), contentDescription = null)
                            }
                            Text(
                                text = group.description,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. CREATE POST SCREEN
// ==========================================
@Composable
fun CreatePostScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    var caption by remember { mutableStateOf("") }
    var selectedMediaTypeIsVideo by remember { mutableStateOf(false) }
    var customMediaUrl by remember { mutableStateOf("") }
    val isUploading by viewModel.uploadingStatus.collectAsStateWithLifecycle()

    // Interactive Pre-made Cockroach Satiric Templates!
    val templates = listOf(
        Triple("🪳 कचरा क्रांति सभा", "https://images.unsplash.com/photo-1578328819058-b69f3a3b0f6b?w=400", "कचरा क्रांति सभा में आज भारी उपस्थिति! कूड़ेदान को राष्ट्र भवन घोषित किया जाये! ✊"),
        Triple("🍲 आधी रात धावा", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400", "आज रात रसोई के शकर डब्बे में सीजेपी की सफल बैठक सम्पन्न हुई। 🍲🍰"),
        Triple("🐜 चींटी एकता मोर्चा", "https://images.unsplash.com/photo-1559827291-72ee739d0d9a?w=400", "चींटियों और कीट सेना का अटूट गठबंधन। मनुष्य का डस्टर भी हमें नहीं डरा सकता!"),
        Triple("🧼 हिट स्प्रे मुर्दाबाद", "https://images.unsplash.com/photo-1533227268222-75828538a3bd?w=400", "हिट स्प्रे बंद करो! प्रकृति से खिलवाड़ बंद करो मनुष्य! 🧴❌💥")
    )

    var activeTemplateIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "नया क्रांतिकारी सामग्री अपलोड करें",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "सुरक्षित अपलोड: आपके प्रत्येक सामग्री को एआई (Gemini AI) से स्कैन किया जाएगा। अश्लील, अभद्र या हिंसात्मक सामग्री तुरंत ब्लॉक होगी।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Media Type Selector
        item {
            Text(text = "सामग्री का प्रकार (Media Type):", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedMediaTypeIsVideo = false },
                    color = if (!selectedMediaTypeIsVideo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Photo, contentDescription = null)
                        Text("चित्र (Photo)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedMediaTypeIsVideo = true },
                    color = if (selectedMediaTypeIsVideo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.VideoLibrary, contentDescription = null)
                        Text("वीडियो (Video)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        // Interactive templates selector
        item {
            Text(text = "पार्टी पोस्टर टेम्पलेट चुनें (Templates):", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                templates.forEachIndexed { index, (title, _, _) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTemplateIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                activeTemplateIndex = index
                                customMediaUrl = templates[index].second
                                caption = templates[index].third
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            color = if (activeTemplateIndex == index) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Input Custom URL
        item {
            OutlinedTextField(
                value = customMediaUrl,
                onValueChange = {
                    customMediaUrl = it
                    activeTemplateIndex = -1 // reset template
                },
                placeholder = { Text("वैकल्पिक: ऑनलाइन इमेज/वीडियो यूआरएल पेस्ट करें") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Input Caption / Text
        item {
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("अपनी क्रांतिकारी राय / विवरण लिखें (Caption)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Action Trigger
        item {
            if (isUploading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "एआई कंटेंट मॉडरेशन चालू है...",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 64.dp)
                    )
                }
            } else {
                Button(
                    onClick = {
                        if (caption.isBlank()) return@Button
                        viewModel.uploadPost(
                            caption = caption,
                            imageUrl = customMediaUrl.ifBlank { "offline_template" },
                            isVideo = selectedMediaTypeIsVideo
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("प्रेस कॉन्फ्रेंस / अपलोड करें 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

// ==========================================
// 5. CHATS SCREEN (MESSENGER SECTIONS)
// ==========================================
@Composable
fun ChatsScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val groups by viewModel.allGroups.collectAsStateWithLifecycle()
    val activeGroupId by viewModel.activeGroupId.collectAsStateWithLifecycle()
    val messages by viewModel.activeGroupMessages.collectAsStateWithLifecycle()

    var showGroupCreateDialog by remember { mutableStateOf(false) }
    var groupNameInput by remember { mutableStateOf("") }
    var groupDescInput by remember { mutableStateOf("") }
    var userMessageText by remember { mutableStateOf("") }

    val activeGroup = remember(activeGroupId, groups) {
        groups.find { it.id == activeGroupId }
    }

    if (activeGroup == null) {
        // Groups list view
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "कॉकरोच सेना मुख्यालय 💬",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(onClick = { showGroupCreateDialog = true }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("नया ग्रुप")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (groups.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("कोई ग्रुप नहीं मिला। क्रांतिकारी ग्रुप बनाएं!")
                        }
                    }
                }
                items(groups) { group ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectGroup(group.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🪳", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(group.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    group.description,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    } else {
        // Inside active group chat room!
        Column(modifier = modifier.fillMaxSize()) {
            // Group Chat Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.selectGroup(null) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🪳", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = activeGroup.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(text = activeGroup.description, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Messages Container
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isCurrentUser = (msg.senderId == viewModel.currentUser.value?.id)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isCurrentUser) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(msg.senderAvatar.ifEmpty { "🪳" }, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isCurrentUser) 12.dp else 0.dp,
                                bottomEnd = if (isCurrentUser) 0.dp else 12.dp
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                if (!isCurrentUser) {
                                    Text(
                                        text = msg.senderName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    color = if (isCurrentUser) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Message send field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userMessageText,
                    onValueChange = { userMessageText = it },
                    placeholder = { Text("विचार लिखिए संदेश में...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (userMessageText.isNotBlank()) {
                            viewModel.sendMessage(userMessageText)
                            userMessageText = ""
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }

    // Modal group construction Dialog
    if (showGroupCreateDialog) {
        AlertDialog(
            onDismissRequest = { showGroupCreateDialog = false },
            title = { Text("नया चैनेल/ग्रुप बनाएं (Create CJP Group)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = groupNameInput,
                        onValueChange = { groupNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ग्रुप का नाम (Name)") }
                    )
                    OutlinedTextField(
                        value = groupDescInput,
                        onValueChange = { groupDescInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("विवरण (Description)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (groupNameInput.isNotBlank()) {
                        viewModel.createGroup(groupNameInput, groupDescInput)
                        groupNameInput = ""
                        groupDescInput = ""
                        showGroupCreateDialog = false
                    }
                }) {
                    Text("ग्रुप बनाएं (Create)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGroupCreateDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

// ==========================================
// 6. NOTIFICATIONS SCREEN
// ==========================================
@Composable
fun NotificationsScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "सुरक्षा और अलर्ट्स 🔔",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = { viewModel.markNotificationsAsRead() }) {
                Text("सभी पढ़ें ✓ (Mark read)")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (notifications.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("कोई नई सूचना नहीं है।")
                    }
                }
            }
            items(notifications) { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (notif.title.contains("ब्लॉक") || notif.title.contains("सुरक्षा")) "⚠️" else "🔔",
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(notif.description, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. PROFILE & SETTINGS CUSTOMIZATION SCREEN
// ==========================================
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val posts by viewModel.allPosts.collectAsStateWithLifecycle()

    val myPosts = remember(posts, user) {
        posts.filter { it.userId == user?.id }
    }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user?.name ?: "") }
    var editBio by remember { mutableStateOf(user?.bio ?: "") }
    var editAvatar by remember { mutableStateOf(user?.avatar ?: "🪳") }
    var editIsPrivate by remember { mutableStateOf(user?.isPrivateProfile ?: false) }
    var editAllowSharing by remember { mutableStateOf(user?.allowSharing ?: true) }

    val avatarsList = listOf("🪳", "🐜", "🦗", "🕷️", "🐝", "🦟")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Bio Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Banner & Avatar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.secondary,
                                    MaterialTheme.colorScheme.primary
                                )
                            ), RoundedCornerShape(8.dp)
                        )
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text((user?.avatar?.ifEmpty { "🪳" }) ?: "🪳", fontSize = 48.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(user?.name ?: "कार्यकर्ता", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("@${user?.id ?: ""}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = user?.bio ?: "कॉकरोच जनता पार्टी का कर्मठ सिपाही!",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            editName = user?.name ?: ""
                            editBio = user?.bio ?: ""
                            editAvatar = user?.avatar ?: "🪳"
                            editIsPrivate = user?.isPrivateProfile ?: false
                            editAllowSharing = user?.allowSharing ?: true
                            showEditProfileDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("प्रोफाइल बदलें")
                    }

                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("लॉगआउट")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Privacy and Preferences quick indicators
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "प्राइवेट प्रोफाइल", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = if (user?.isPrivateProfile == true) "सक्रिय 🛡️" else "सार्वजनिक 🌐", fontSize = 13.sp)
                }
                Divider(modifier = Modifier.width(1.dp).height(30.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "सामग्री शेयरिंग", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = if (user?.allowSharing == true) "अनुमति ✓" else "बंद ❌", fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("मेरे आंदोलन पोस्ट्स (${myPosts.size})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (myPosts.isEmpty()) {
                item {
                    Text("आपने अभी तक कोई पोस्ट नहीं की है। नए पोस्ट आइकॉन में जाकर अपना पहला पोस्ट अपलोड करें!", fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            }
            items(myPosts) { post ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(post.caption, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { viewModel.toggleLike(post.id) }) {
                            Icon(imageVector = Icons.Filled.Favorite, tint = Color.Red, contentDescription = null)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("प्रोफाइल कस्टमाइज़ करें (Edit Profile)") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("कार्यकर्ता अवतार चुनें (Select Avatar):", fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            avatarsList.forEach { av ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .border(
                                            2.dp,
                                            if (editAvatar == av) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { editAvatar = av },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("आपका नाम (Name)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("नया विवरण (Bio)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = editIsPrivate, onCheckedChange = { editIsPrivate = it })
                            Text("प्राइवेट प्रोफाइल रखें (Private Profile)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = editAllowSharing, onCheckedChange = { editAllowSharing = it })
                            Text("दूसरों को शेयर करने दें")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateProfile(editName, editBio, editAvatar, editIsPrivate, editAllowSharing)
                    showEditProfileDialog = false
                }) {
                    Text("सुरक्षित करें (Save)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}
