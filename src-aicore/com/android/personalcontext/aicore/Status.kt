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

import android.app.ondeviceintelligence.FeatureDetails
import androidx.annotation.IntDef
import kotlin.annotation.AnnotationRetention
import kotlin.annotation.AnnotationTarget
import kotlin.annotation.Target

/** The status of a requested feature. */
@IntDef(
    Status.UNAVAILABLE,
    Status.DOWNLOADABLE,
    Status.DOWNLOADING,
    Status.AVAILABLE,
    Status.SERVICE_UNAVAILABLE,
)
@Retention(AnnotationRetention.SOURCE)
@Target(
    AnnotationTarget.TYPE,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.FIELD,
    AnnotationTarget.TYPE_PARAMETER,
)
annotation class Status {
    companion object {
        /** Invalid or unavailable feature. */
        const val UNAVAILABLE = FeatureDetails.FEATURE_STATUS_UNAVAILABLE

        /** Feature can be downloaded on request. */
        const val DOWNLOADABLE = FeatureDetails.FEATURE_STATUS_DOWNLOADABLE

        /** Feature is being downloaded. */
        const val DOWNLOADING = FeatureDetails.FEATURE_STATUS_DOWNLOADING

        /** Feature is fully downloaded and ready to use. */
        const val AVAILABLE = FeatureDetails.FEATURE_STATUS_AVAILABLE

        /** Underlying service is unavailable and feature status cannot be fetched. */
        const val SERVICE_UNAVAILABLE = FeatureDetails.FEATURE_STATUS_SERVICE_UNAVAILABLE
    }
}
