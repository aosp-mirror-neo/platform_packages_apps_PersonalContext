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

import android.Manifest
import android.app.ondeviceintelligence.DownloadCallback
import android.app.ondeviceintelligence.Feature
import android.app.ondeviceintelligence.FeatureDetails
import android.app.ondeviceintelligence.OnDeviceIntelligenceException
import android.app.ondeviceintelligence.OnDeviceIntelligenceManager
import android.app.ondeviceintelligence.ProcessingCallback
import android.app.ondeviceintelligence.StreamingProcessingCallback
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OutcomeReceiver
import android.os.Parcel
import android.os.Parcelable
import android.os.Parcelable.Creator
import android.os.PersistableBundle
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.os.use
import com.android.personalcontext.aicore.FeatureDetails.FEATURE_STATUS
import com.android.personalcontext.aicore.prompt.GenerateContentRequest
import com.android.personalcontext.dagger.BackgroundExecutor
import dagger.Lazy
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Processes the API requests through [OnDeviceIntelligenceManager].
 *
 * [OnDeviceIntelligenceManager] runs callbacks on [bgExecutor].
 */
@Singleton
class ApiProcessor
@Inject
internal constructor(
    private val odiManagerLazy: Lazy<OnDeviceIntelligenceManager>,
    @param:BackgroundExecutor private val bgExecutor: Executor,
) {
    private val odiManager by lazy { odiManagerLazy.get() }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    suspend fun getBaseModelName(featureType: FeatureType): String? {
        return try {
            getFeature(featureType).modelName
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(
                TAG,
                "Feature $featureType checkStatus failed due to OnDeviceIntelligenceException",
                e,
            )
            null
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred during feature $featureType checkStatus", e)
            null
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    suspend fun checkStatus(featureType: FeatureType): @Status Int {
        try {
            val feature = getFeature(featureType)
            feature.featureParams.putString(FEATURE_DETAILS_REQUEST_TYPE, FEATURE_STATUS)

            return suspendCancellableCoroutine { continuation ->
                odiManager.getFeatureDetails(
                    feature,
                    bgExecutor,
                    object : OutcomeReceiver<FeatureDetails, OnDeviceIntelligenceException> {

                        override fun onResult(result: FeatureDetails) {
                            Log.d(TAG, "Feature ${feature.name} details: ${result.featureStatus}")
                            if (continuation.isActive) {
                                continuation.resume(result.featureStatus) { _, _, _ -> }
                            }
                        }

                        override fun onError(error: OnDeviceIntelligenceException) {
                            Log.w(
                                TAG,
                                "Feature ${feature.name} checkStatus failed:" +
                                    "error=${error.errorCode}, message=${error.message}",
                            )
                            if (continuation.isActive) {
                                continuation.resumeWithException(error)
                            }
                        }
                    },
                )
            }
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(
                TAG,
                "Feature $featureType checkStatus failed due to OnDeviceIntelligenceException",
                e,
            )
            return Status.SERVICE_UNAVAILABLE
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred during feature $featureType checkStatus", e)
            return Status.SERVICE_UNAVAILABLE
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    suspend fun warmup(featureType: FeatureType) {
        try {
            val feature = getFeature(featureType)
            return suspendCancellableCoroutine { continuation ->
                odiManager.processRequest(
                    feature,
                    Bundle(),
                    OnDeviceIntelligenceManager.REQUEST_TYPE_PREPARE,
                    CancellationSignal(),
                    /* processingSignal = */ null,
                    bgExecutor,
                    object : ProcessingCallback {

                        override fun onResult(result: Bundle) {
                            Log.d(TAG, "Feature ${feature.name} warmup result: $result")
                            if (continuation.isActive) {
                                continuation.resume(Unit) { _, _, _ -> }
                            }
                        }

                        override fun onError(error: OnDeviceIntelligenceException) {
                            Log.w(
                                TAG,
                                "Feature ${feature.name} warmup failed:" +
                                    "error=${error.errorCode}, message=${error.message}",
                            )
                            if (continuation.isActive) {
                                continuation.resumeWithException(error)
                            }
                        }
                    },
                )
            }
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(TAG, "Feature $featureType warmup failed due to OnDeviceIntelligenceException", e)
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred during feature $featureType warmup", e)
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    fun download(featureType: FeatureType): Flow<DownloadStatus> = callbackFlow {
        try {
            val feature = getFeature(featureType)
            val callback =
                object : DownloadCallback {
                    override fun onDownloadStarted(bytesToDownload: Long) {
                        trySend(DownloadStatus.DownloadStarted(bytesToDownload))
                    }

                    override fun onDownloadProgress(totalBytesDownloaded: Long) {
                        trySend(DownloadStatus.DownloadProgress(totalBytesDownloaded))
                    }

                    override fun onDownloadFailed(
                        failureStatus: Int,
                        errorMessage: String?,
                        errorParams: PersistableBundle,
                    ) {
                        Log.w(TAG, "Feature ${feature.name} download failed, msg=$errorMessage")
                        trySend(DownloadStatus.DownloadFailed(failureStatus))
                        close()
                    }

                    override fun onDownloadCompleted(downloadParams: PersistableBundle) {
                        trySend(DownloadStatus.DownloadCompleted)
                        close()
                    }
                }

            val cancellationSignal = CancellationSignal()
            odiManager.requestFeatureDownload(feature, cancellationSignal, bgExecutor, callback)

            awaitClose {
                // Cancel the download when the flow is closed or cancelled.
                cancellationSignal.cancel()
            }
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(
                TAG,
                "Feature $featureType download failed due to OnDeviceIntelligenceException",
                e,
            )
            trySend(DownloadStatus.DownloadFailed(DownloadFailureStatus.UNAVAILABLE))
            close()
        } catch (e: CancellationException) {
            // Rethrow cancellation exception for normal flow cancellation case, this is
            // coroutine mechanism and won't crash the downstream
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred during feature $featureType download", e)
            trySend(DownloadStatus.DownloadFailed(DownloadFailureStatus.UNAVAILABLE))
            close()
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    suspend fun runInference(featureType: FeatureType, request: Parcelable): Bundle? {
        try {
            val feature = getFeature(featureType)
            val bundle = request.writeToBundle()

            return suspendCancellableCoroutine { continuation ->
                odiManager.processRequest(
                    feature,
                    bundle,
                    OnDeviceIntelligenceManager.REQUEST_TYPE_INFERENCE,
                    CancellationSignal(),
                    /* processingSignal = */ null,
                    bgExecutor,
                    object : ProcessingCallback {

                        override fun onResult(result: Bundle) {
                            Log.d(TAG, "Feature ${feature.name} runInference result: $result")
                            if (continuation.isActive) {
                                continuation.resume(result) { _, _, _ -> }
                            }
                        }

                        override fun onError(error: OnDeviceIntelligenceException) {
                            Log.w(
                                TAG,
                                "Feature ${feature.name} runInference failed:" +
                                    "error=${error.errorCode}, message=${error.message}",
                            )
                            if (continuation.isActive) {
                                continuation.resumeWithException(error)
                            }
                        }
                    },
                )
            }
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(
                TAG,
                "Feature $featureType runInference failed due to OnDeviceIntelligenceException",
                e,
            )
            return null
        } catch (e: Exception) {
            Log.e(TAG, "An unexpected error occurred during feature $featureType runInference", e)
            return null
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    fun runStreamingInference(featureType: FeatureType, request: Parcelable): Flow<Bundle>? {
        try {
            return callbackFlow {
                val feature = getFeature(featureType)
                val bundle = request.writeToBundle()

                val callback =
                    object : StreamingProcessingCallback {
                        override fun onResult(result: Bundle) {
                            close()
                        }

                        override fun onError(error: OnDeviceIntelligenceException) {
                            Log.w(
                                TAG,
                                "Feature ${feature.name} runInference failed:" +
                                    "error=${error.errorCode}, message=${error.message}",
                            )
                            close()
                        }

                        override fun onPartialResult(partialResult: Bundle) {
                            trySend(partialResult)
                        }
                    }

                odiManager.processRequestStreaming(
                    feature,
                    bundle,
                    OnDeviceIntelligenceManager.REQUEST_TYPE_INFERENCE,
                    CancellationSignal(),
                    /* processingSignal = */ null,
                    bgExecutor,
                    callback,
                )

                // No-op
                awaitClose {}
            }
        } catch (e: OnDeviceIntelligenceException) {
            Log.e(
                TAG,
                "Feature $featureType runStreamingInference failed due to OnDeviceIntelligenceException",
                e,
            )
            return null
        } catch (e: Exception) {
            Log.e(
                TAG,
                "An unexpected error occurred during feature $featureType runStreamingInference",
                e,
            )
            return null
        }
    }

    @RequiresPermission(Manifest.permission.USE_ON_DEVICE_INTELLIGENCE)
    private suspend fun getFeature(featureType: FeatureType): Feature =
        suspendCancellableCoroutine { continuation ->
            odiManager.getFeature(featureType.type, bgExecutor) {
                Log.d(TAG, "Feature $featureType: $it")
                if (continuation.isActive) {
                    continuation.resume(it) { _, _, _ -> }
                }
            }
        }

    companion object {
        private const val TAG = "ApiProcessor"

        /**
         * A bundle key to put request type into feature params in
         * [android.app.ondeviceintelligence.Feature].
         */
        private const val FEATURE_DETAILS_REQUEST_TYPE = "feature_details_request_type"

        /** The bundle key used to sent the request for inference. */
        private const val REQUEST_KEY = "request"
        /** The bundle key to get response from inference result. */
        private const val RESPONSE_KEY = "response"

        /** Writes the parcelable into a bundle with request key. */
        fun Parcelable.writeToBundle(bundle: Bundle? = null): Bundle {
            val outBundle = bundle ?: Bundle()
            // TODO: Refactor this to a more generic solution.
            if (this is GenerateContentRequest) {
                writeToBundle(outBundle)
            }
            Parcel.obtain().use {
                writeToParcel(it, /* flags= */ 0)
                outBundle.putByteArray(REQUEST_KEY, it.marshall())
            }
            return outBundle
        }

        /** Creates a response T from the response data in the bundle. */
        fun <T : Parcelable> Bundle.toResponse(creator: Creator<T>): T {
            val bytes = checkNotNull(getByteArray(RESPONSE_KEY))
            return Parcel.obtain().use {
                it.apply {
                    unmarshall(bytes, 0, bytes.size)
                    setDataPosition(0)
                }
                creator.createFromParcel(it)
            }
        }
    }
}
