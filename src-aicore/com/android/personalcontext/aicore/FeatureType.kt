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

/** Defines feature types for aicore. */
@JvmInline
value class FeatureType private constructor(val type: Int) {
    companion object {
        val INTENT_EXTRACTION = FeatureType(801)
        val ACTION_CLASSIFICATION = FeatureType(802)
        val INTENT_CLASSIFICATION = FeatureType(803)
        val INTENT_KEYWORD_EXTRACTION = FeatureType(804)
        val TEXT_EMBEDDING = FeatureType(805)
        val MEMORY_ENTITY_EXTRACTION = FeatureType(806)
        val MG_GATING = FeatureType(808)
        val PROMPT = FeatureType(807)
        val QUESTION_TO_ANSWER = FeatureType(811)
        val INFO_EXTRACTION = FeatureType(810)
    }
}
