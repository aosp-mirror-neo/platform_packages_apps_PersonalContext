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

/** Defines contract with AICore on device intelligence. */
internal object FeatureDetails {

    /** A request type to get feature status. */
    const val FEATURE_STATUS = "FEATURE_STATUS"

    /** A request type to get download size. */
    const val DOWNLOADABLE_SIZE_IN_BYTES = "DOWNLOADABLE_SIZE_IN_BYTES"

    /** A request type to get token capacity. */
    const val TOKEN_CAPACITY = "TOKEN_CAPACITY"
}
