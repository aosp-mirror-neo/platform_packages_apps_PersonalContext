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

package com.android.personalcontext

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import com.android.personalcontext.app.receiver.InitializationReceiver
import com.android.personalcontext.dagger.BackgroundExecutor
import com.android.personalcontext.memorygeneration.annotators.AnnotatorAgent
import com.android.personalcontext.model.service.ModelDownloadWorkerFactory
import com.android.personalcontext.model.service.OsiModelService
import com.android.personalcontext.shared.PreloadModelsRequestsProvider
import com.android.personalcontext.understander.AutofillUnderstanderService
import com.android.personalcontext.understander.AutofillUnderstanderServicePrototype
import com.android.personalcontext.understander.ChatUnderstanderService
import com.android.personalcontext.understander.ContextMenuUnderstanderService
import com.android.personalcontext.understander.NotificationUnderstanderService
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Interface for the application components that support injection of services. */
interface ApplicationComponent {
    fun inject(application: PersonalContextApplication)

    fun inject(service: ChatUnderstanderService)

    fun inject(service: NotificationUnderstanderService)

    fun inject(service: ContextMenuUnderstanderService)

    fun inject(service: AutofillUnderstanderService)

    fun inject(receiver: InitializationReceiver)

    fun inject(service: AutofillUnderstanderServicePrototype)

    fun getWorkerFactory(): ModelDownloadWorkerFactory

    fun annotatorAgent(): AnnotatorAgent
}

/** Implementation of the [Application] class for PersonalContext. */
open class PersonalContextApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: ModelDownloadWorkerFactory
    @Inject lateinit var modelService: OsiModelService
    @Inject lateinit var preloadModelsRequestsProvider: PreloadModelsRequestsProvider
    @Inject @BackgroundExecutor lateinit var backgroundScope: CoroutineScope

    open val applicationComponent: ApplicationComponent by lazy {
        DaggerPersonalContextApplicationComponent.builder().application(this).build()
    }

    override fun onCreate() {
        super.onCreate()
        applicationComponent.inject(this)

        Log.i(TAG, "Triggering model download.")
        backgroundScope.launch {
            modelService.downloadModels(preloadModelsRequestsProvider.getDownloadModelsRequest())
        }
    }

    override val workManagerConfiguration: Configuration
        get() =
            Configuration.Builder()
                .setWorkerFactory(applicationComponent.getWorkerFactory())
                .build()

    private companion object {
        const val TAG = "PersonalContextApplication"
    }
}
