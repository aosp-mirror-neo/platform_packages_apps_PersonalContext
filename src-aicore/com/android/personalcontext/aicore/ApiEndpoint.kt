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
package com.android.personalcontext.aicore

import kotlinx.coroutines.flow.Flow

/** Defines common APIs for all endpoints. */
interface ApiEndpoint<RequestT, ResponseT> {
    /**
     * Returns [String] representing the base model name.
     *
     * The model name may be used for logging, debugging, or feature gating purposes.
     *
     * @return null if get model name failed.
     */
    suspend fun getBaseModelName(): String?

    /**
     * Checks the current availability status of the feature.
     *
     * @return [Status.SERVICE_UNAVAILABLE] if check status failed.
     */
    suspend fun checkStatus(): @Status Int

    /**
     * Downloads the required model assets if they are not already available.
     *
     * Use this method to proactively download models before inference. The returned [Flow] emits
     * [DownloadStatus] to report progress and completion status.
     *
     * @return a [Flow] which will emit [DownloadStatus]s for download progress updates.
     */
    fun download(): Flow<DownloadStatus>

    /**
     * Warms up the inference engine for use by loading necessary models and initializing runtime
     * components.
     *
     * While calling this method is optional, we recommend invoking it well before the first
     * inference call to reduce the latency of the initial inference.
     */
    suspend fun warmup()

    /**
     * Performs asynchronous inference on the provided input request.
     *
     * @return null if inference failed.
     */
    suspend fun runInference(request: RequestT): ResponseT?

    /**
     * Performs asynchronous streaming inference on the provided input request.
     *
     * @return null if streaming inference failed.
     * @throws [UnsupportedOperationException] if the inference does not support streaming.
     */
    fun runStreamingInference(request: RequestT): Flow<ResponseT>? {
        throw UnsupportedOperationException("${this.javaClass.name} does not support streaming")
    }
}
