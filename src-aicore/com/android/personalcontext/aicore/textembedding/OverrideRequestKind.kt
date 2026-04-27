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
package com.android.personalcontext.aicore.textembedding

import androidx.annotation.IntDef
import kotlin.annotation.AnnotationTarget
import kotlin.annotation.Target

/** Request kind specified by the client to override the server-configured value. */
@IntDef(
    OverrideRequestKind.UNSPECIFIED,
    OverrideRequestKind.INTERACTIVE,
    OverrideRequestKind.NON_INTERACTIVE,
    OverrideRequestKind.OPPORTUNISTIC,
)
@Target(AnnotationTarget.TYPE_PARAMETER, AnnotationTarget.TYPE, AnnotationTarget.VALUE_PARAMETER)
annotation class OverrideRequestKind {
    companion object {
        const val UNSPECIFIED = 0
        const val INTERACTIVE = 1
        const val NON_INTERACTIVE = 2
        const val OPPORTUNISTIC = 3
    }
}
