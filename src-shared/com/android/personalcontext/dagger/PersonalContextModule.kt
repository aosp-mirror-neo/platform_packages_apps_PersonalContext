/*
 * Copyright (C) 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.personalcontext.dagger

import android.app.Application
import android.content.Context
import com.google.common.util.concurrent.ListeningExecutorService
import com.google.common.util.concurrent.MoreExecutors
import dagger.Module
import dagger.Provides
import dagger.Reusable
import java.util.concurrent.Executor
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher

@Module
abstract class PersonalContextModule {

    companion object {
        @ApplicationContext
        @Provides
        fun provideContext(application: Application): Context = application

        @BackgroundExecutor
        @Provides
        fun provideBackgroundThreadPoolExecutor(): ThreadPoolExecutor {
            val nThreads = Runtime.getRuntime().availableProcessors()
            return ThreadPoolExecutor(
                nThreads,
                nThreads,
                1L,
                TimeUnit.SECONDS,
                LinkedBlockingQueue<Runnable>(),
            )
        }

        @BackgroundExecutor
        @Provides
        fun provideBackgroundExecutor(
            @BackgroundExecutor threadPoolExecutor: ThreadPoolExecutor
        ): Executor = threadPoolExecutor

        @Provides
        @BackgroundExecutor
        fun provideListeningExecutorService(
            @BackgroundExecutor threadPoolExecutor: ThreadPoolExecutor
        ): ListeningExecutorService {
            return MoreExecutors.listeningDecorator(threadPoolExecutor)
        }

        @BackgroundContext
        @Provides
        fun provideBackgroundContext(
            @BackgroundExecutor backgroundExecutor: Executor
        ): CoroutineContext {
            return backgroundExecutor.asCoroutineDispatcher()
        }

        @Provides
        @Reusable
        @BackgroundExecutor
        fun providePersonalContextBackgroundScope(
            @BackgroundContext backgroundContext: CoroutineContext
        ): CoroutineScope = PersonalContextCoroutineScope(backgroundContext)
    }
}
