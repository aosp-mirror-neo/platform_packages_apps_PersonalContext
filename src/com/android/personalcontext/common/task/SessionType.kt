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

package com.android.personalcontext.common.task

/** The type of the session. */
enum class SessionType {
    UNKNOWN,
    MEMORY_GENERATION_TEXT_MESSAGE,
    MEMORY_GENERATION_CONVERTER_CONTACT,
    CHAT_REPLY_RECALL,
    NOTIFICATIONS,
    CONTEXT_MENU,
    AMBIENT_CUE,

    // Debug Session types.
    MEMORY_GENERATION_TEXT_MANUAL,
    MEMORY_GENERATION_CONVERTER_MANUAL;

    companion object {
        fun fromString(sessionType: String): SessionType =
            try {
                SessionType.valueOf(sessionType)
            } catch (e: Throwable) {
                SessionType.UNKNOWN
            }
    }
}
