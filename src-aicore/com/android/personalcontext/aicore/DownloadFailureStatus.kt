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

import android.app.ondeviceintelligence.DownloadCallback
import androidx.annotation.IntDef

/** The download failure status of a requested feature. */
@IntDef(
    DownloadFailureStatus.UNKNOWN,
    DownloadFailureStatus.NOT_ENOUGH_DISK_SPACE,
    DownloadFailureStatus.NETWORK_FAILURE,
    DownloadFailureStatus.DOWNLOADING,
    DownloadFailureStatus.UNAVAILABLE,
)
@Retention(AnnotationRetention.SOURCE)
annotation class DownloadFailureStatus {
    companion object {
        const val UNKNOWN = DownloadCallback.DOWNLOAD_FAILURE_STATUS_UNKNOWN

        /**
         * Sent when feature download could not succeed due to there being no available disk space
         * on the device.
         */
        const val NOT_ENOUGH_DISK_SPACE =
            DownloadCallback.DOWNLOAD_FAILURE_STATUS_NOT_ENOUGH_DISK_SPACE

        /** Sent when feature download could not succeed due to a network error. */
        const val NETWORK_FAILURE = DownloadCallback.DOWNLOAD_FAILURE_STATUS_NETWORK_FAILURE

        /**
         * Sent when feature download has been initiated already, hence no need to request download
         * again.
         */
        const val DOWNLOADING = DownloadCallback.DOWNLOAD_FAILURE_STATUS_DOWNLOADING

        /**
         * Sent when feature download did not start due to errors (e.g. remote exception of features
         * not available).
         */
        const val UNAVAILABLE = DownloadCallback.DOWNLOAD_FAILURE_STATUS_UNAVAILABLE
    }
}
