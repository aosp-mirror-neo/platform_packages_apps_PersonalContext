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

/** Status used for feature downloading. */
sealed class DownloadStatus {

    /**
     * Status for feature download started.
     *
     * @property bytesToDownload the total bytes to be downloaded for this feature.
     */
    data class DownloadStarted(val bytesToDownload: Long) : DownloadStatus()

    /**
     * Status for feature downloading failed.
     *
     * @param failureStatus the download failure status
     */
    data class DownloadFailed(@param:DownloadFailureStatus val failureStatus: Int) :
        DownloadStatus()

    /**
     * Status for feature downloading progress.
     *
     * @property totalBytesDownloaded the already downloaded bytes for this feature.
     */
    data class DownloadProgress(val totalBytesDownloaded: Long) : DownloadStatus()

    /** Status for feature downloading completed. */
    object DownloadCompleted : DownloadStatus()
}
