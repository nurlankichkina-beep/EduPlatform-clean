package com.example.eduplatform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.AppSettings
import com.example.eduplatform.data.Buddy
import com.example.eduplatform.data.CourseTestResult
import com.example.eduplatform.data.Lesson
import com.example.eduplatform.data.LessonDone
import com.example.eduplatform.data.LessonGenerator
import com.example.eduplatform.data.Seeder
import com.example.eduplatform.data.User
import com.example.eduplatform.data.UserPreferences
import com.example.eduplatform.data.Voice
import com.example.eduplatform.pages.CourseDetailScreen
import com.example.eduplatform.pages.LessonDetailScreen
import com.example.eduplatform.pages.LessonLoadingScreen
import com.example.eduplatform.pages.LoginScreen
import com.example.eduplatform.pages.MainScreen
import com.example.eduplatform.pages.RegisterScreen
import com.example.eduplatform.pages.TestScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Voice.init(applicationContext)
        val db = AppDatabase.getDatabase(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ThemeBox {
                    AppNav(db)
                }
            }
        }
    }
}

@Composable
fun AppNav(db: AppDatabase) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf<User?>(null) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showBuddy = route != null && route != "login" && route != "register"

    LaunchedEffect(Unit) {
        val settings = UserPreferences(context).getSettings().first()
        AppSettings.dark = settings.first
        AppSettings.lang = settings.second
        Seeder.seedIfEmpty(db)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = "login") {
            composable("login") {
                LoginScreen(
                    db = db,
                    onLoginSuccess = { user ->
                        currentUser = user
                        navController.navigate("main") { popUpTo("login") { inclusive = true } }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }

            composable("register") {
                RegisterScreen(
                    db = db,
                    onRegisterSuccess = { user ->
                        currentUser = user
                        navController.navigate("main") { popUpTo("login") { inclusive = true } }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("main") {
                val user = currentUser
                if (user == null) {
                    LaunchedEffect(Unit) {
                        navController.navigate("login") { popUpTo(navController.graph.id) { inclusive = true } }
                    }
                } else {
                    MainScreen(
                        db = db,
                        user = user,
                        navController = navController,
                        onLogout = {
                            currentUser = null
                            navController.navigate("login") { popUpTo(navController.graph.id) { inclusive = true } }
                        }
                    )
                }
            }

            composable("course/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                var title by remember { mutableStateOf("") }
                LaunchedEffect(id) { title = db.courseDao().getCourseById(id)?.title ?: "" }
                CourseDetailScreen(
                    db = db,
                    courseId = id,
                    courseTitle = title,
                    userName = currentUser?.name ?: "",
                    onLessonClick = { lesson: Lesson -> navController.navigate("lesson/${lesson.id}") },
                    onStartTest = { navController.navigate("test/$id") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("lesson/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                var lesson by remember { mutableStateOf<Lesson?>(null) }
                var fallback by remember { mutableStateOf<Lesson?>(null) }
                var courseTitle by remember { mutableStateOf("") }
                var error by remember { mutableStateOf<String?>(null) }
                var attempt by remember { mutableIntStateOf(0) }
                var nextId by remember { mutableStateOf<Int?>(null) }
                var alreadyDone by remember { mutableStateOf(false) }

                LaunchedEffect(id, attempt) {
                    error = null
                    lesson = null
                    val result = LessonGenerator.ensureReady(db, id)
                    courseTitle = result.courseTitle
                    val found = result.lesson
                    if (found == null) {
                        error = result.error ?: "Dars topilmadi"
                    } else {
                        val dao = db.courseDao()
                        nextId = dao.getNextLesson(found.courseId, found.orderIndex)?.id
                        alreadyDone = currentUser?.let { dao.getDoneRow(it.name, id) } != null
                        if (result.error == null) {
                            lesson = found
                        } else {
                            fallback = found
                            error = result.error
                        }
                    }
                }

                val current = lesson
                if (current == null) {
                    LessonLoadingScreen(
                        error = error,
                        onRetry = { attempt++ },
                        onSkip = {
                            lesson = fallback
                            error = null
                        },
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    LaunchedEffect(current.id) {
                        if (!alreadyDone) Buddy.lessonStart(current.id, current.title)
                    }
                    LessonDetailScreen(
                        lessonTitle = current.title,
                        lessonContent = current.content,
                        courseTitle = courseTitle,
                        isLast = nextId == null,
                        alreadyDone = alreadyDone,
                        onFinish = {
                            val user = currentUser
                            val next = nextId
                            scope.launch {
                                if (user != null) {
                                    db.courseDao().markDone(LessonDone(user.name, current.id, current.courseId))
                                }
                                if (next != null) {
                                    navController.navigate("lesson/$next") { popUpTo("course/{id}") }
                                } else {
                                    Buddy.allLessonsDone()
                                    navController.popBackStack()
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable("test/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val courseId = entry.arguments?.getInt("id") ?: 0
                TestScreen(
                    db = db,
                    courseId = courseId,
                    userName = currentUser?.name ?: "",
                    onResult = { score, total ->
                        val user = currentUser
                        if (user != null) {
                            scope.launch {
                                val dao = db.courseDao()
                                val old = dao.getTest(user.name, courseId)
                                val better = old == null || score * old.total > old.score * total
                                if (better) {
                                    dao.saveTest(CourseTestResult(user.name, courseId, score, total))
                                }
                            }
                        }
                    },
                    onBackToCourse = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        BuddyOverlay(visible = showBuddy)
    }
}