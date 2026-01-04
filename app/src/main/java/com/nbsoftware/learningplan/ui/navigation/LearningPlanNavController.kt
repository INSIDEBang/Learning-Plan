package com.nbsoftware.learningplan.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

/**
 * 应用中使用的导航目标。
 */
object MainDestinations {
    const val HOME_ROUTE = "home"
    const val SUBJECT_ROUTE = "subject"
    const val SUBJECT_ID_KEY = "subjectId"
    const val TASK_ROUTE = "task"
    const val TASK_ID_KEY = "taskId"
    const val SESSION_ROUTE = "session"
}

/**
 * 记忆并创建一个 [LearningPlanNavController] 实例
 */
@Composable
fun rememberLearningPlanNavController(navController: NavHostController = rememberNavController()): LearningPlanNavController =
    remember(navController) {
        LearningPlanNavController(navController)
    }

/**
 * 负责管理 UI 导航逻辑。
 */
@Stable
class LearningPlanNavController(val navController: NavHostController) {

    // ----------------------------------------------------------
    // 导航状态的唯一真相来源 (Navigation state source of truth)
    // ----------------------------------------------------------

    /**
     * 执行向上导航 (Navigate Up)。
     */
    fun upPress() {
        navController.navigateUp()
    }

    /**
     * 导航到底部导航栏中的指定路由。
     */
    fun navigateToBottomBarRoute(route: String) {
        if (route != navController.currentDestination?.route) {
            navController.navigate(route) {
                // 确保目标副本只有一个位于堆栈顶部
                launchSingleTop = true
                // 在重新选择相同项目时，恢复以前保存的状态
                restoreState = true
                // 弹出返回堆栈到第一个目的地并保存状态。这样可以在任何其他底部标签页中按返回键时，
                // 都能回到起始目的地。
                popUpTo(findStartDestination(navController.graph).id) {
                    saveState = true
                }
            }
        }
    }

    /**
     * 导航到学科 (Subject) 详情页。
     *
     * @param subjectId 要查看的学科的 ID。
     * @param from 触发导航的 NavBackStackEntry。
     */
    fun navigateToSubjectDetail(subjectId: Int, from: NavBackStackEntry) {
        // 为了丢弃重复的导航事件，我们要检查 Lifecycle
        if (from.lifecycleIsResumed()) {
            // 构建带 ID 参数的路由
            navController.navigate("${MainDestinations.SUBJECT_ROUTE}/$subjectId")
        }
    }

    /**
     * 导航到任务 (Task) 详情页。
     *
     * @param taskId 要查看的任务的 ID。
     * @param from 触发导航的 NavBackStackEntry。
     */
    fun navigateToTaskDetail(taskId: Int = -1, subjectId: Int = -1, from: NavBackStackEntry) {
        if (from.lifecycleIsResumed()) {
            // 路由现在可以携带可选的 subjectId
            navController.navigate("${MainDestinations.TASK_ROUTE}?${MainDestinations.TASK_ID_KEY}=$taskId&${MainDestinations.SUBJECT_ID_KEY}=$subjectId")
        }
    }
}

/**
 * 如果生命周期未恢复，则意味着此 NavBackStackEntry 已经处理了一个导航事件。
 *
 * 这用于去除重复的导航事件。
 */
private fun NavBackStackEntry.lifecycleIsResumed() =
    this.lifecycle.currentState == Lifecycle.State.RESUMED

private val NavGraph.startDestination: NavDestination?
    get() = findNode(startDestinationId)

/**
 * 复制自 NavigationUI.kt 中的类似函数
 *
 * https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:navigation/navigation-ui/src/main/java/androidx/navigation/ui/NavigationUI.kt
 */
private tailrec fun findStartDestination(graph: NavDestination): NavDestination {
    return if (graph is NavGraph) findStartDestination(graph.startDestination!!) else graph
}