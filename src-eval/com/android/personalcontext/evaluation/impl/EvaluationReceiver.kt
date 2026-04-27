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

package com.android.personalcontext.evaluation.impl

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.android.personalcontext.PersonalContextApplication
import com.android.personalcontext.dagger.BackgroundExecutor
import com.android.personalcontext.evaluation.dagger.EvaluationComponent
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class EvaluationReceiver : BroadcastReceiver() {

    @Inject @BackgroundExecutor lateinit var backgroundScope: CoroutineScope
    @Inject lateinit var evaluationAgent: EvaluationAgent

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "onReceive: action=${intent.action}")

        val application = context.applicationContext as PersonalContextApplication
        val component = application.applicationComponent
        if (component is EvaluationComponent) {
            component.inject(this)
        }

        if (intent.action != ACTION_EVALUATE) {
            return
        }

        backgroundScope.launch {
            val evaluationId = intent.getExtraString(PARAM_EVALUATION_ID)
            val cujString = intent.getExtraString(PARAM_CUJ)
            val cujRequestInBase64 = intent.getExtraString(PARAM_CUJ_REQUEST_IN_BASE64)
            evaluationAgent.triggerCuj(evaluationId, cujString, cujRequestInBase64)
        }
    }

    companion object {
        private const val TAG = "EvaluationReceiver"
        private const val ACTION_EVALUATE = "com.android.personalcontext.evaluation.EVALUATE"

        private const val PARAM_EVALUATION_ID = "evaluationId"
        private const val PARAM_CUJ = "cuj"
        private const val PARAM_CUJ_REQUEST_IN_BASE64 = "cujRequestInBase64"
    }
}

private fun Intent.getExtraString(name: String, default: String = "") =
    this.extras?.getString(name) ?: default
