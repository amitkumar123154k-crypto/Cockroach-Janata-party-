package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val user by viewModel.currentUser.collectAsStateWithLifecycle()
            val themeMode = user?.isDarkMode ?: true // Default to dark mode for political CJP aesthetic!

            MyApplicationTheme(darkTheme = themeMode) {
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
                val unreadNotifications = remember(notifications) {
                    notifications.count { !it.isRead }
                }

                // AI Safety Alerts listener using SharedFlow
                val context = LocalContext.current
                var activeSafetyAlertReason by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    viewModel.safetyMessage.collectLatest { message ->
                        activeSafetyAlertReason = message
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (currentScreen != AppScreen.LOGIN) {
                            CjpHeader(
                                onNotificationsClick = { viewModel.navigateTo(AppScreen.NOTIFICATIONS) },
                                onSettingsClick = { viewModel.navigateTo(AppScreen.PROFILE) },
                                unreadNotificationsCount = unreadNotifications,
                                offlineMode = true // Standard local Room storage & Backup indication!
                            )
                        }
                    },
                    bottomBar = {
                        if (currentScreen != AppScreen.LOGIN) {
                            CjpBottomNavBar(
                                currentScreen = currentScreen,
                                onTabSelected = { screen ->
                                    viewModel.navigateTo(screen)
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        // Displaying right Screen Composable
                        when (currentScreen) {
                            AppScreen.LOGIN -> LoginScreen(
                                onLoginSuccess = { phone, name ->
                                    viewModel.loginOrSignUp(phone, name)
                                }
                            )
                            AppScreen.FEED -> FeedScreen(viewModel = viewModel)
                            AppScreen.EXPLORE_SEARCH -> ExploreSearchScreen(viewModel = viewModel)
                            AppScreen.CREATE_POST -> CreatePostScreen(viewModel = viewModel)
                            AppScreen.CHATS -> ChatsScreen(viewModel = viewModel)
                            AppScreen.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
                            AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                            AppScreen.SETTINGS -> ProfileScreen(viewModel = viewModel)
                        }

                        // AI Content Moderation warning dialogue popup
                        if (activeSafetyAlertReason != null) {
                            AlertDialog(
                                onDismissRequest = { activeSafetyAlertReason = null },
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("⚠️ एआई कंटेंट मॉडरेशन संकेत", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                    }
                                },
                                text = {
                                    Column {
                                        Text(
                                            text = "सुरक्षा नीतियों के तहत पोस्ट/टिप्पणी को ब्लॉक किया गया है।",
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        Text(
                                            text = activeSafetyAlertReason ?: "",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { activeSafetyAlertReason = null },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("ठीक है (OK)", color = Color.White)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
