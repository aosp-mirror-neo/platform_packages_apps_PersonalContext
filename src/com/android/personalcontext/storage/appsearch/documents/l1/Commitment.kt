/*
 * Copyright (C) 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.personalcontext.storage.appsearch.documents.l1

import android.net.Uri
import androidx.annotation.StringDef
import androidx.appsearch.annotation.Document
import androidx.appsearch.annotation.Document.DocumentProperty
import androidx.appsearch.annotation.Document.EmbeddingProperty
import androidx.appsearch.annotation.Document.LongProperty
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.EmbeddingPropertyConfig
import androidx.appsearch.app.AppSearchSchema.LongPropertyConfig
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig
import androidx.appsearch.app.EmbeddingVector

/** A commitment entity. */
@Document
data class Commitment(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /* Context */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val taskSummary: String? = null,
  @CaptureType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val captureType: String? = null,
  @ActionType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val actionType: String? = null,

  /* Timing */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val dateTime: DateTime? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val triggeringCondition: String? = null,

  /* Linked Data */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val relatedEntityId: String? = null,
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    serializer = UriAsStringSerializer::class,
  )
  val evidenceDeepLink: Uri? = null,

  /* Social */
  @DocumentProperty(
    indexableNestedPropertiesList = ["fullName", "email.emailAddress", "phoneNumber.phoneNumber"]
  )
  val requesters: List<Person> = emptyList(),

  /** Summary and context data */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val summary: String? = null,
  @EmbeddingProperty(indexingType = EmbeddingPropertyConfig.INDEXING_TYPE_SIMILARITY)
  val summaryEmbedding: EmbeddingVector? = null,
  @StringProperty val contextSnippets: List<String> = emptyList(),
  @EmbeddingProperty(indexingType = EmbeddingPropertyConfig.INDEXING_TYPE_SIMILARITY)
  val contextEmbeddings: List<EmbeddingVector> = emptyList(),
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val tag: String? = null,
  @StringProperty val deeplinks: List<String> = emptyList(),
  @LongProperty(indexingType = LongPropertyConfig.INDEXING_TYPE_RANGE)
  val lastUpdateTimeMs: Long? = null,
) {
  companion object {
    /** Capture type enum. */
    const val CAPTURE_TYPE_EXPLICIT = "EXPLICIT"
    const val CAPTURE_TYPE_IMPLICIT = "IMPLICIT"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(CAPTURE_TYPE_EXPLICIT, CAPTURE_TYPE_IMPLICIT)
    internal annotation class CaptureType

    /** Action type enum. */
    const val ACTION_TYPE_PAY = "PAY"
    const val ACTION_TYPE_CALL = "CALL"
    const val ACTION_TYPE_VIEW = "VIEW"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(ACTION_TYPE_PAY, ACTION_TYPE_CALL, ACTION_TYPE_VIEW)
    internal annotation class ActionType
  }
}
