package com.nbsoftware.learningplan.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
object ApplicationScopeModule {

    /**
     * 提供一个与应用程序生命周期绑定的 CoroutineScope 实例。
     * 使用 SupervisorJob 确保当其中一个子协程失败时，不会取消其他兄弟协程。
     * @return 应用程序级的 CoroutineScope
     */
    @Provides
    @Singleton
    @ApplicationScope // 使用我们定义的限定符注解
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
    }

    @Provides
    @Singleton
    fun provideGeneralCoroutineScope(
        @ApplicationScope applicationScope: CoroutineScope
    ): CoroutineScope {
        return applicationScope
    }
}