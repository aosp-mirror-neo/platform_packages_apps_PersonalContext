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

package com.android.personalcontext.storage.appsearch.documents.l0

import androidx.appsearch.annotation.Document
import androidx.appsearch.app.AppSearchSchema
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig.INDEXING_TYPE_PREFIXES
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig.TOKENIZER_TYPE_PLAIN
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig.TOKENIZER_TYPE_VERBATIM

@Document(name = SignificantDate.SCHEMA_TYPE)
data class SignificantDate(
    @Document.Namespace val namespace: String,
    @Document.Id val id: String,

    /** The raw date string recorded in CP2. Example: "1990-03-04" or "--03-04" */
    @Document.StringProperty(
        indexingType = INDEXING_TYPE_PREFIXES,
        tokenizerType = TOKENIZER_TYPE_VERBATIM,
    )
    val rawDate: String?,

    /** Returns the type of the significant date (e.g., birthday, anniversary). */
    @Document.LongProperty(indexingType = AppSearchSchema.LongPropertyConfig.INDEXING_TYPE_RANGE)
    val type: Int,

    /** Returns the custom label associated with this date. */
    @Document.StringProperty(
        indexingType = INDEXING_TYPE_PREFIXES,
        tokenizerType = TOKENIZER_TYPE_PLAIN,
    )
    val customLabel: String?,
    @Document.CreationTimestampMillis val creationTimestampMillis: Long = 0L,
    @Document.TtlMillis val ttlMillis: Long = 0L,
    @Document.Score val score: Int = 0,
) {
    companion object {
        const val SCHEMA_TYPE = "builtin:SignificantDate"
        const val TYPE_CUSTOM = 0
        const val TYPE_ANNIVERSARY = 1
        const val TYPE_OTHER = 2
        const val TYPE_BIRTHDAY = 3
    }
}
