package com.nbsoftware.learningplan.di

import com.nbsoftware.learningplan.util.SnackBarHandler
import com.nbsoftware.learningplan.util.SnackBarHandlerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SnackBarHandlerModule {

    @Binds
    @Singleton
    abstract fun bindSnackBarHandler(impl: SnackBarHandlerImpl): SnackBarHandler
}