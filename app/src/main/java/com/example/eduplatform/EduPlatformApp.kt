package com.example.eduplatform

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Buddy
import com.example.eduplatform.data.CourseTestResult
import com.example.eduplatform.data.Gamification
import com.example.eduplatform.data.Lesson
import com.example.eduplatform.data.LessonDone
import com.example.eduplatform.data.LessonGenerator
import com.example.eduplatform.data.Streak
import com.example.eduplatform.data.User
import com.example.eduplatform.pages.*
import kotlinx.coroutines.launch

@Composable
fun EduPlatformApp(db: AppDatabase) {
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf<User?>(null) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                db = db,
                onLoginSuccess = { user ->
                    currentUser = user
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                db = db,
                onRegisterSuccess = { user ->
                    currentUser = user
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("home") {
            val user = currentUser
            if (user != null) {
                MainScreen(
                    db = db,
                    user = user,
                    navController = navController,
                    onLogout = {
                        currentUser = null
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                }
            }
        }
        composable(
            route = "course/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: 0
            var courseTitle by remember { mutableStateOf("") }
            LaunchedEffect(courseId) {
                courseTitle = db.courseDao().getCourseById(courseId)?.title ?: ""
            }
            CourseDetailScreen(
                db = db,
                courseId = courseId,
                courseTitle = courseTitle,
                userName = currentUser?.name ?: "",
                onLessonClick = { lesson -> navController.navigate("lesson/${lesson.id}") },
                onStartTest = { navController.navigate("test/$courseId") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getInt("lessonId") ?: 0
            LessonRoute(
                db = db,
                lessonId = lessonId,
                userName = currentUser?.name ?: "",
                navController = navController
            )
        }
        composable(
            route = "test/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: 0
            val userName = currentUser?.name ?: ""
            val scope = rememberCoroutineScope()
            TestScreen(
                db = db,
                courseId = courseId,
                userName = userName,
                onResult = { score, total ->
                    scope.launch {
                        db.courseDao().saveTest(CourseTestResult(userName, courseId, score, total))
                        Gamification.syncAsync(db, userName)
                    }
                },
                onBackToCourse = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable("review") {
            ReviewScreen(
                db = db,
                userName = currentUser?.name ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private class LessonInfo(val lesson: Lesson, val next: Lesson?, val alreadyDone: Boolean)

@Composable
private fun LessonRoute(
    db: AppDatabase,
    lessonId: Int,
    userName: String,
    navController: NavController
) {
    val dao = db.courseDao()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var attempt by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<LessonInfo?>(null) }
    var fallback by remember { mutableStateOf<LessonInfo?>(null) }
    var courseTitle by remember { mutableStateOf("") }

    LaunchedEffect(lessonId, attempt) {
        error = null
        info = null
        fallback = null
        val result = LessonGenerator.ensureReady(db, lessonId)
        val lesson = result.lesson
        if (lesson == null) {
            error = result.error ?: "Dars topilmadi"
            return@LaunchedEffect
        }
        courseTitle = result.courseTitle
        val next = dao.getNextLesson(lesson.courseId, lesson.orderIndex)
        val done = dao.getDoneRow(userName, lesson.id) != null
        val loaded = LessonInfo(lesson, next, done)
        if (result.error != null) {
            error = result.error
            fallback = loaded
        } else {
            info = loaded
        }
    }

    val shown = info
    if (shown == null) {
        LessonLoadingScreen(
            error = error,
            onRetry = { attempt++ },
            onSkip = {
                val f = fallback
                if (f != null) {
                    info = f
                    error = null
                } else {
                    navController.popBackStack()
                }
            },
            onBack = { navController.popBackStack() }
        )
    } else {
        LaunchedEffect(shown.lesson.id) {
            Buddy.lessonStart(shown.lesson.id, shown.lesson.title)
        }
        LessonDetailScreen(
            lessonTitle = shown.lesson.title,
            lessonContent = shown.lesson.content,
            courseTitle = courseTitle,
            isLast = shown.next == null,
            alreadyDone = shown.alreadyDone,
            onFinish = {
                scope.launch {
                    dao.markDone(LessonDone(userName, shown.lesson.id, shown.lesson.courseId))
                    Streak.touch(context, userName)
                    Gamification.syncAsync(db, userName)
                    val next = shown.next
                    if (next != null) {
                        navController.navigate("lesson/${next.id}") {
                            popUpTo("lesson/{lessonId}") { inclusive = true }
                        }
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