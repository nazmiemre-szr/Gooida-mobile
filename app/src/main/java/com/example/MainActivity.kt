package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GooidaScreen
import com.example.ui.GooidaTab
import com.example.ui.GooidaViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateListingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.NotificationScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GooidaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkTheme = viewModel.isDarkModeOverride ?: isSystemInDarkTheme()
            MyApplicationTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreenContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreenContent(
    viewModel: GooidaViewModel
) {
    if (!viewModel.isAuthenticated) {
        AuthScreen(viewModel = viewModel)
    } else {
        MainDashboardShell(viewModel = viewModel)
    }
}

@Composable
fun MainDashboardShell(
    viewModel: GooidaViewModel
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(top = statusBarPadding.calculateTopPadding()),
        bottomBar = {
            if (viewModel.currentScreen == GooidaScreen.MainDashboard) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding().testTag("gooida_bottom_navigation")
                ) {
                    NavigationBarItem(
                        selected = viewModel.currentTab == GooidaTab.DIRECTORY,
                        onClick = { viewModel.switchTab(GooidaTab.DIRECTORY) },
                        icon = { Icon(Icons.Default.List, contentDescription = "Directory") },
                        label = { Text("Directory", fontSize = 10.sp) },
                        colors = NavigationBarItemColorsCustom(),
                        modifier = Modifier.testTag("nav_item_directory")
                    )

                    NavigationBarItem(
                        selected = viewModel.currentTab == GooidaTab.CHAT,
                        onClick = { viewModel.switchTab(GooidaTab.CHAT) },
                        icon = { Icon(Icons.Default.Info, contentDescription = "Inbox Chats") },
                        label = { Text("Inbox Chat", fontSize = 10.sp) },
                        colors = NavigationBarItemColorsCustom(),
                        modifier = Modifier.testTag("nav_item_chat")
                    )

                    NavigationBarItem(
                        selected = viewModel.currentTab == GooidaTab.ADD_POST,
                        onClick = { viewModel.switchTab(GooidaTab.ADD_POST) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = "Add Post") },
                        label = { Text("Post New", fontSize = 10.sp) },
                        colors = NavigationBarItemColorsCustom(),
                        modifier = Modifier.testTag("nav_item_add_post")
                    )

                    NavigationBarItem(
                        selected = viewModel.currentTab == GooidaTab.NOTIFICATIONS,
                        onClick = { viewModel.switchTab(GooidaTab.NOTIFICATIONS) },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                        label = { Text("Alerts", fontSize = 10.sp) },
                        colors = NavigationBarItemColorsCustom(),
                        modifier = Modifier.testTag("nav_item_notifications")
                    )

                    NavigationBarItem(
                        selected = viewModel.currentTab == GooidaTab.ADMIN,
                        onClick = { viewModel.switchTab(GooidaTab.ADMIN) },
                        icon = { Icon(Icons.Default.Lock, contentDescription = "Admin") },
                        label = { Text("Admin Panel", fontSize = 10.sp) },
                        colors = NavigationBarItemColorsCustom(),
                        modifier = Modifier.testTag("nav_item_admin")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (viewModel.currentScreen == GooidaScreen.MainDashboard) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            when (viewModel.currentScreen) {
                is GooidaScreen.Authentication -> {
                    AuthScreen(viewModel = viewModel)
                }
                is GooidaScreen.MainDashboard -> {
                    when (viewModel.currentTab) {
                        GooidaTab.DIRECTORY -> DashboardScreen(viewModel = viewModel)
                        GooidaTab.CHAT -> ChatScreen(viewModel = viewModel)
                        GooidaTab.ADD_POST -> CreateListingScreen(viewModel = viewModel)
                        GooidaTab.NOTIFICATIONS -> NotificationScreen(viewModel = viewModel)
                        GooidaTab.ADMIN -> AdminScreen(viewModel = viewModel)
                    }
                }
                is GooidaScreen.DetailView -> {
                    DetailScreen(viewModel = viewModel)
                }
                is GooidaScreen.ChatView -> {
                    ChatScreen(viewModel = viewModel)
                }
            }

            FloatingThemeSwitcher(viewModel = viewModel)
        }
    }
}

@Composable
fun FloatingThemeSwitcher(viewModel: GooidaViewModel) {
    val indicatorColor = when (viewModel.isDarkModeOverride) {
        null -> Color.Gray
        true -> MaterialTheme.colorScheme.primary
        false -> MaterialTheme.colorScheme.secondary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = androidx.compose.ui.Alignment.TopStart
    ) {
        Box(
            modifier = Modifier
                .size(width = 32.dp, height = 32.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .clickable { viewModel.toggleDarkMode() }
                .testTag("accessibility_theme_dark_toggle"),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(indicatorColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun NavigationBarItemColorsCustom() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
)
