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

package com.android.personalcontext.shared

import android.util.Log
import com.android.personalcontext.model.proto.TextClassifierProto

object LanguageDetectionUtils {

    private val TAG = "LanguageDetectionUtils"

    /**
     * Returns the supported language.
     *
     * @param supportedLanguagesThresholds a list of supported languages and their thresholds in the
     *   format of "language:threshold".
     * @param scoredLanguageResults The list of scored language results. If the score is not set,
     *   the language has already passed the threshold check and is considered supported, so it will
     *   be returned directly. Otherwise, scores will be checked against the thresholds to determine
     *   the supported language.
     * @return The supported language.
     */
    fun getSupportedLanguage(
        supportedLanguagesThresholds: List<String>,
        scoredLanguageResults: List<TextClassifierProto.DetectLanguageResponse.ScoredLanguageResult>,
    ): String? {
        // Get the map of language code to threshold from the supportedLanguagesThresholds.
        Log.i(TAG, "Finding supported language from $scoredLanguageResults")

        if (scoredLanguageResults.isEmpty()) {
            Log.i(TAG, "No scored language results found")
            return null
        }

        for (scoredLanguageResult in scoredLanguageResults) {
            if (!scoredLanguageResult.hasScore()) {
                val supportedLanguage = scoredLanguageResult.language.lowercase()
                Log.i(
                    TAG,
                    "Found supported language from dynamic language detection: $supportedLanguage",
                )
                return supportedLanguage
            }
        }

        Log.i(TAG, "Finding supported language from simple language detection")

        val supportedLanguageToThresholdMap =
            supportedLanguagesThresholds
                .mapNotNull { getLanguageThresholdMap(it) }
                .flatMap { it.entries }
                .associate { it.key to it.value }

        if (supportedLanguageToThresholdMap.isEmpty()) {
            Log.i(TAG, "No supported languages found in the config, $supportedLanguagesThresholds")
            return null
        }
        for (scoredLanguageResult in scoredLanguageResults) {
            val language = scoredLanguageResult.language.lowercase()
            val score = scoredLanguageResult.score // [0-1] value
            val threshold = supportedLanguageToThresholdMap[language]
            if (threshold != null && score >= threshold) {
                return language.also {
                    Log.i(TAG, "Found supported language from simple language detection: $it")
                }
            }
        }
        Log.i(TAG, "No supported language found after language detection")
        return null
    }

    /**
     * Returns the map of language code to threshold from the supportedLanguagesThresholds.
     *
     * @param thresholdString a string in the format of "language:threshold".
     * @return The map of language code in lowercase to threshold.
     */
    private fun getLanguageThresholdMap(thresholdString: String): Map<String, Float>? {
        val entries = thresholdString.split(":")
        if (entries.size != 2 || entries[1].toFloatOrNull() == null) {
            Log.i(TAG, "invalid threshold string: $thresholdString")
            return null
        }
        return mapOf(entries[0].trim().lowercase() to entries[1].trim().toFloat())
    }
}
