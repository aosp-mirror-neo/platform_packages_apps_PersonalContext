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
package com.android.personalcontext.aicore.contextclassification

import com.android.personalcontext.aicore.ApiEndpoint
import com.android.personalcontext.aicore.ApiProcessor
import com.android.personalcontext.aicore.ApiProcessor.Companion.toResponse
import com.android.personalcontext.aicore.DownloadStatus
import com.android.personalcontext.aicore.FeatureType
import com.android.personalcontext.aicore.Status
import kotlinx.coroutines.flow.Flow

/** Provides API endpoint for context classification. */
class ContextClassifier
internal constructor(private val apiProcessor: ApiProcessor, private val featureType: FeatureType) :
    ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse> {

    override suspend fun getBaseModelName(): String? = apiProcessor.getBaseModelName(featureType)

    override suspend fun checkStatus(): @Status Int = apiProcessor.checkStatus(featureType)

    override suspend fun warmup() = apiProcessor.warmup(featureType)

    override suspend fun runInference(
        request: ContextClassificationRequest
    ): ContextClassificationResponse? =
        apiProcessor
            .runInference(featureType, request)
            ?.toResponse(ContextClassificationResponse.CREATOR)

    override fun download(): Flow<DownloadStatus> = apiProcessor.download(featureType)
}
