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

/** A list entity. */
@Document
data class ListDocument(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Context */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val title: String? = null,
  @ListType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val type: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val customType: String? = null,

  /** Content */
  @DocumentProperty(indexNestedProperties = true) val items: List<ListItem> = emptyList(),

  /** Summary and context data for the list. */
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
    /** List type enum */
    const val LIST_TYPE_SHOPPING = "SHOPPING"
    const val LIST_TYPE_TODO = "TODO"
    const val LIST_TYPE_CUSTOM = "CUSTOM"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(LIST_TYPE_SHOPPING, LIST_TYPE_TODO, LIST_TYPE_CUSTOM)
    internal annotation class ListType
  }
}
