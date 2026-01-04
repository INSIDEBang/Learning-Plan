package com.nbsoftware.learningplan.data.repository

import com.nbsoftware.learningplan.data.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    /**
     * 插入或更新一个任务。
     */
    suspend fun upsertTask(task: Task)

    /**
     * 根据ID删除一个任务。
     */
    suspend fun deleteTask(taskId: Int)

    /**
     * 根据ID获取一个任务。
     */
    suspend fun getTaskById(taskId: Int): Task?

    /**
     * 获取某个科目下所有未完成（Upcoming）的任务，并按截止日期和优先级排序。
     */
    fun getUpcomingTasksForSubject(subjectId: Int): Flow<List<Task>>

    /**
     * 获取某个科目下所有已完成（Completed）的任务，并按截止日期和优先级排序。
     */
    fun getCompletedTasksForSubject(subjectId: Int): Flow<List<Task>>

    /**
     * 获取所有科目下所有未完成（Upcoming）的任务，并按截止日期和优先级排序。
     */
    fun getAllUpcomingTasks(): Flow<List<Task>>
}