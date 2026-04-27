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

package com.android.personalcontext.app.debug

import android.service.personalcontext.hint.BundleHint
import android.service.personalcontext.hint.HintFilter
import android.service.personalcontext.hint.HintFilter.FILTER_TYPE_REQUIRED
import android.service.personalcontext.hint.PublishedContextHint
import android.service.personalcontext.insight.BundleInsight
import android.service.personalcontext.insight.ContextInsight
import android.service.personalcontext.understander.ContextUnderstanderService
import android.util.Log

class EmbeddedUnderstanderService : ContextUnderstanderService() {

    override fun onInitializeFilter(): HintFilter {
        return HintFilter.Builder()
            .addHintType(BundleHint::class.java, FILTER_TYPE_REQUIRED)
            .build()
    }

    override fun onUnderstand(hints: List<PublishedContextHint>): List<ContextInsight> {
        Log.i(TAG, "EmbeddedUnderstanderService onUnderstand: ${hints.size}")
        for (hint in hints) {
            if (hint.contextHint !is BundleHint) {
                continue
            }
            val bundleHint = hint.contextHint as BundleHint
            val dataBundle = bundleHint.dataBundle
            if (dataBundle.containsKey("embedded_cuj")) {
                val insightBuilder = BundleInsight.Builder()
                insightBuilder.addOriginHint(hint)
                return listOf(insightBuilder.build()) as List<ContextInsight>
            }
        }
        return emptyList<ContextInsight>() as List<ContextInsight>
    }

    private companion object {
        const val TAG = "EmbeddedUnderstanderService"
    }
}
