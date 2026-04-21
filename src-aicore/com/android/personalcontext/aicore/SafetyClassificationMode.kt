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

package com.android.personalcontext.aicore

import androidx.annotation.IntDef
import kotlin.annotation.AnnotationTarget
import kotlin.annotation.Target

/** Instruction on how to handle safety classification for a request. */
@IntDef(SafetyClassificationMode.NONE, SafetyClassificationMode.WARN)
@Target(AnnotationTarget.TYPE_PARAMETER, AnnotationTarget.TYPE)
annotation class SafetyClassificationMode {
    companion object {
        /** No safety classification requested. */
        const val NONE = 0
        /** Provide answer to client, but flag safety classification result in output. */
        const val WARN = 1
    }
}
