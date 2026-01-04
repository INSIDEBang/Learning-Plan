package com.nbsoftware.learningplan.di

import com.nbsoftware.learningplan.data.repository.SessionRepository
import com.nbsoftware.learningplan.data.repository.SubjectRepository
import com.nbsoftware.learningplan.data.repository.TaskRepository
import com.nbsoftware.learningplan.data.repository.impl.SessionRepositoryImpl
import com.nbsoftware.learningplan.data.repository.impl.SubjectRepositoryImpl
import com.nbsoftware.learningplan.data.repository.impl.TaskRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Singleton
    @Binds
    abstract fun bindSubjectRepository(
        impl: SubjectRepositoryImpl
    ): SubjectRepository

    @Singleton
    @Binds
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository

    @Singleton
    @Binds
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository
}