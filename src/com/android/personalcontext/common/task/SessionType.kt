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

    // Session types.
    MEMORY_GENERATION_IMAGE,
    MEMORY_GENERATION_TEXT_MESSAGE,
    MEMORY_GENERATION_CONVERTER_CONTACT,
    EPHEMERAL_MEMORY_GENERATION,
    CAPTURED_SCREENSHOT_EPHEMERAL_MEMORY_GENERATION,
    USER_INPUT_EPHEMERAL_MEMORY_GENERATION,
    CHAT_REPLY_RECALL,
    SEARCH_SUGGEST_RECALL,
    NOTIFICATIONS,
    SUBZERO_REMINDERS_TILE,
    BUGLE_INLINE_ACTIONS,
    SUNDOG_EVENT_SUGGESTION,
    SUNDOG_LOCATION_SUGGESTION,
    CONTEXT_MENU,
    BEACON,
    AMBIENT_CUE,
    MAGIC_COMPLETE_SUGGESTION,
    FREESIA,

    // Placeholder sessions for battery quota management, with no actual logic.
    AMBIENT_CUE_UI,

    // Debug Session types.
    EXAMPLE_DELEGATED_UI,
    MEMORY_GENERATION_TEXT_MANUAL,
    MEMORY_GENERATION_IMAGE_MANUAL,
    MEMORY_GENERATION_CONVERTER_MANUAL,

    // Screenshots session types.
    SUGGESTED_ACTION,
    LIGHTWEIGHT_MEMORY_GENERATION,
    MEMORY_GENERATION,
    FULL_MEMORY_GENERATION,
    FULL_MEMORY_GENERATION_BATCH,
    FULL_MEMORY_GENERATION_MANUAL,
    MEMORY_RECALL,
    FULL_MEMORY_GENERATION_EVAL, // For MG eval only.
    MEMORY_GENERATION_RETAIL_DEMO,

    // Magic Save session types.
    MAGIC_SAVE,

    // Codelab session types.
    CODELAB_SIMPLE_SINGLE_TASK,
    CODELAB_SIMPLE_MULTI_TASK,
    CODELAB_TRAVEL_PLAN,

    // Test session types.
    TEST_INTERACTIVE_1,
    TEST_INTERACTIVE_2,
    TEST_HEAVY,
    TEST_LIGHT,
    TEST_SKIP_SYS_HEALTH,
    TEST_BACKOFF,

    // Deprecated. Use MEMORY_GENERATION_TEXT_EMAIL, MEMORY_GENERATION_TEXT_MESSAGE,
    // MEMORY_GENERATION_TEXT_KEEP_NOTE instead.
    MEMORY_GENERATION_TEXT,
    // Deprecated. Use MEMORY_GENERATION_CONVERTER_CALENDAR, MEMORY_GENERATION_CONVERTER_SCREENSHOT,
    // MEMORY_GENERATION_CONVERTER_CONTACT instead.
    MEMORY_GENERATION_CONVERTER;

    companion object {
        fun fromString(sessionType: String): SessionType =
            try {
                SessionType.valueOf(sessionType)
            } catch (e: Throwable) {
                SessionType.UNKNOWN
            }
    }
}
