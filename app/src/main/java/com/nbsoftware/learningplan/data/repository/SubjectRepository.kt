package com.nbsoftware.learningplan.data.repository

import com.nbsoftware.learningplan.data.model.Subject
import kotlinx.coroutines.flow.Flow

interface SubjectRepository {

    /**
     * 插入或更新一个科目。
     */
    suspend fun upsertSubject(subject: Subject)

    /**
     * 获取所有科目的总数。
     */
    fun getTotalSubjectCount(): Flow<Int>

    /**
     * 获取所有科目的目标总小时数。
     */
    fun getTotalGoalHours(): Flow<Float>

    /**
     * 根据ID删除一个科目及其相关的任务和学习记录（Session）。
     */
    suspend fun deleteSubjectById(subjectId: Int)

    /**
     * 根据ID获取一个科目。
     */
    fun getSubjectFlowById(subjectId: Int): Flow<Subject?>

    suspend fun getSubjectById(subjectId: Int): Subject?

    /**
     * 获取所有科目列表。
     */
    fun getAllSubjects(): Flow<List<Subject>>
}