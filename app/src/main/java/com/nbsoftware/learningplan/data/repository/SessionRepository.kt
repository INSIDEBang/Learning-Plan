package com.nbsoftware.learningplan.data.repository

import com.nbsoftware.learningplan.data.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {

    /**
     * 插入一个新的学习记录（Session）。
     */
    suspend fun insertSession(session: Session)

    /**
     * 删除一个学习记录（Session）。
     */
    suspend fun deleteSession(session: Session)

    /**
     * 获取所有学习记录（Session）列表，并按日期降序排序。
     */
    fun getAllSessions(): Flow<List<Session>>

    /**
     * 获取最近的五条学习记录。
     */
    fun getRecentFiveSessions(): Flow<List<Session>>

    /**
     * 获取某个科目最近的十条学习记录。
     */
    fun getRecentTenSessionsForSubject(subjectId: Int): Flow<List<Session>>

    /**
     * 获取所有学习记录的总时长（以毫秒为单位）。
     */
    fun getTotalSessionsDuration(): Flow<Long>

    /**
     * 获取某个科目学习记录的总时长（以毫秒为单位）。
     */
    fun getTotalSessionsDurationBySubject(subjectId: Int): Flow<Long>
}