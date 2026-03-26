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

package com.android.personalcontext.config.magicrecall

/** OSI Magic Recall configs. */
data class MagicRecallConfig(
    val autofillChatRequestTimeoutMs: Long = 1500,
    val recallSuggestionTimeoutThresholdInMinutes: Int = 30,
    val recallRequestCooldownThresholdInMinutes: Int = 1,
    val recallSupportedLanguagesThreshold: List<String> = listOf("en"),
    val enablePiiDetection: Boolean = false,
    val maxChatMessagesCount: Int = 5,
    val enableMagicRecallChatFa: Boolean = false,
    val logMagicRecallChatFaEntityCategoryAndIntentDataType: Boolean = false,
    val recallSearchSessionReferenceTtlMinutes: Int = 5,
    val enableMagicRecallSearchRerank: Boolean = false,
    val enablePersonalInfoRetrieval: Boolean = false,
    val enableMagicRecallNonChatFa: Boolean = false,
)
