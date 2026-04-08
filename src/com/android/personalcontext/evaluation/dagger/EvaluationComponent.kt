/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.personalcontext.evaluation.dagger

import android.app.Application
import com.android.personalcontext.ApplicationComponent
import com.android.personalcontext.evaluation.database.EvaluationDatabaseModule
import com.android.personalcontext.evaluation.impl.EvaluationAgentModule
import com.android.personalcontext.evaluation.impl.EvaluationLoggerModule
import com.android.personalcontext.evaluation.impl.EvaluationReceiver
import com.android.personalcontext.shared.dagger.SharedComponentModule
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules =
        [
            SharedComponentModule::class,
            EvaluationAgentModule::class,
            EvaluationDatabaseModule::class,
            EvaluationLoggerModule::class,
        ]
)
interface EvaluationComponent : ApplicationComponent {
    @Component.Builder
    interface Builder {
        @BindsInstance fun application(application: Application): Builder

        fun build(): EvaluationComponent
    }

    fun inject(receiver: EvaluationReceiver)
}
