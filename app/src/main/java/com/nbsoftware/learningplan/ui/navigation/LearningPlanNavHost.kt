package com.nbsoftware.learningplan.ui.navigation

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.nbsoftware.learningplan.ui.screen.dashboard.DashboardScreen
import com.nbsoftware.learningplan.ui.screen.session.SessionScreen
import com.nbsoftware.learningplan.ui.screen.session.StudySessionTimerService
import com.nbsoftware.learningplan.ui.screen.subject.SubjectScreen
import com.nbsoftware.learningplan.ui.screen.task.TaskScreen

@Composable
fun LearningPlanNavHost(
    modifier: Modifier,
    learningPlanNavController: LearningPlanNavController,
    timerService: StudySessionTimerService
) {
    Surface {
        NavHost(
            navController = learningPlanNavController.navController,
            startDestination = MainDestinations.HOME_ROUTE,
        ) {
            composable(MainDestinations.HOME_ROUTE) { from ->
                DashboardScreen(
                    onSubjectCardClick = { subjectId ->
                        learningPlanNavController.navigateToSubjectDetail(subjectId, from)
                    },
                    onAddTaskClick = {
                        learningPlanNavController.navigateToTaskDetail(from = from)
                    },
                    onTaskCardClick = { taskId ->
                        learningPlanNavController.navigateToTaskDetail(taskId = taskId, from = from)
                    },
                    onStartSessionButtonClick = {
                        learningPlanNavController.navController.navigate(MainDestinations.SESSION_ROUTE)
                    }
                )
            }

            composable(
                route = "${MainDestinations.SUBJECT_ROUTE}/{${MainDestinations.SUBJECT_ID_KEY}}",
                arguments = listOf(navArgument(MainDestinations.SUBJECT_ID_KEY) {
                    type = NavType.IntType
                })
            ) { from ->
                SubjectScreen(
                    onBackButtonClick = learningPlanNavController::upPress,
                    onAddTaskButtonClick = { subjectId ->
                        learningPlanNavController.navigateToTaskDetail(
                            subjectId = subjectId,
                            from = from
                        )
                    },
                    onTaskCardClick = { taskId, subjectId ->
                        learningPlanNavController.navigateToTaskDetail(
                            taskId = taskId,
                            subjectId = subjectId,
                            from = from
                        )
                    }
                )
            }

            composable(
                route = "${MainDestinations.TASK_ROUTE}?${MainDestinations.TASK_ID_KEY}={${MainDestinations.TASK_ID_KEY}}&${MainDestinations.SUBJECT_ID_KEY}={${MainDestinations.SUBJECT_ID_KEY}}",
                arguments = listOf(
                    navArgument(MainDestinations.TASK_ID_KEY) { type = NavType.IntType },
                    navArgument(MainDestinations.SUBJECT_ID_KEY) { type = NavType.IntType }
                )
            ) {
                TaskScreen(
                    onBackButtonClick = learningPlanNavController::upPress
                )
            }

            composable(
                route = MainDestinations.SESSION_ROUTE,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "learning_plan://session" }
                )
            ) {
                SessionScreen(
                    timerService = timerService,
                    onBackButtonClick = learningPlanNavController::upPress
                )
            }
        }
    }
}