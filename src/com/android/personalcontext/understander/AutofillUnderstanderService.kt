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

package com.android.personalcontext.understander

import android.provider.DeviceConfig
import android.service.personalcontext.hint.AutofillInlineRequestHint
import android.service.personalcontext.hint.ContentCaptureConversationHint
import android.service.personalcontext.hint.HintFilter
import android.service.personalcontext.hint.HintFilter.FILTER_TYPE_REQUIRED
import android.service.personalcontext.hint.PublishedContextHint
import android.service.personalcontext.hint.UserInputHint
import android.service.personalcontext.insight.ContextInsight
import android.service.personalcontext.understander.ContextUnderstanderService
import android.util.Log
import com.android.personalcontext.PersonalContextApplication
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_AUTOFILL_ENABLE_UNDERSTANDER_SERVICE
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_NAMESPACE
import com.android.personalcontext.dagger.BackgroundExecutor
import java.util.concurrent.Executor
import javax.inject.Inject

/**
 * This service processes [AutofillInlineRequestHint] and [ContentCaptureConversationHint] to
 * provide context-aware suggestions for Autofill.
 */
class AutofillUnderstanderService : ContextUnderstanderService() {

    @Inject @BackgroundExecutor lateinit var bgExecutor: Executor

    override fun onCreate() {
        super.onCreate()
        (application as PersonalContextApplication).applicationComponent.inject(this)
        setExecutor(bgExecutor)
    }

    override fun onInitializeFilter(): HintFilter {
        if (
            !DeviceConfig.getBoolean(
                DEVICE_CONFIG_NAMESPACE,
                DEVICE_CONFIG_AUTOFILL_ENABLE_UNDERSTANDER_SERVICE,
                /*defaultValue=*/ false,
            )
        ) {
            Log.i(TAG, "AutofillUnderstanderService disabled by DeviceConfig")
            return HintFilter.Builder()
                .addHintType(UserInputHint::class.java, FILTER_TYPE_REQUIRED)
                .build()
        }

        return HintFilter.Builder()
            .addHintType(AutofillInlineRequestHint::class.java, FILTER_TYPE_REQUIRED)
            .addHintType(ContentCaptureConversationHint::class.java, FILTER_TYPE_REQUIRED)
            .build()
    }

    override fun onUnderstand(hints: List<PublishedContextHint>): List<ContextInsight> {
        Log.i(TAG, "onUnderstand: ${hints.size}")
        val hint =
            hints.firstOrNull()
                ?: run {
                    Log.e(TAG, "Empty hints")
                    return emptyList()
                }
        // Early return fro UserInputHint as it means the service is disabled.
        if (hint.contextHint is UserInputHint) return emptyList()
        // Return an empty list of insights for now.
        return emptyList()
    }

    private companion object {
        const val TAG = "AutofillUnderstanderService"
    }
}
