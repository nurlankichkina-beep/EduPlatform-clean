package com.example.eduplatform.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.User

@Composable
fun MainScreen(
    db: AppDatabase,
    user: User,
    navController: NavController,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs: List<Pair<String, ImageVector>> = listOf(
        "Asosiy" to Icons.Default.Home,
        "Fanlar" to Icons.Default.List,
        "AI" to Icons.Default.AutoAwesome,
        "Yutuqlar" to Icons.Default.EmojiEvents,
        "Profil" to Icons.Default.Person
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1E293B),
                contentColor = Color.White
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF00D2FF),
                            selectedTextColor = Color(0xFF00D2FF),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color(0xFF0F172A)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> DashboardScreen(db = db, user = user, navController = navController)
                1 -> HomeScreen(
                    db = db,
                    userName = user.name,
                    onCourseClick = { course ->
                        navController.navigate("course/${course.id}")
                    },
                    onProfileClick = { selectedTab = 4 }
                )
                2 -> AiChatScreen()
                3 -> AchievementsScreen(
                    db = db,
                    user = user,
                    onLessonClick = { id -> navController.navigate("lesson/$id") }
                )
                4 -> ProfileScreen(
                    db = db,
                    user = user,
                    onLogout = onLogout,
                    onBack = { selectedTab = 0 }
                )
            }
        }
    }
}