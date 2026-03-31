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
import androidx.appsearch.annotation.Document
import androidx.appsearch.annotation.Document.BooleanProperty
import androidx.appsearch.annotation.Document.DocumentProperty
import androidx.appsearch.annotation.Document.EmbeddingProperty
import androidx.appsearch.annotation.Document.LongProperty
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.EmbeddingPropertyConfig
import androidx.appsearch.app.AppSearchSchema.LongPropertyConfig
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig
import androidx.appsearch.app.EmbeddingVector

/** A product entity. */
@Document
data class Product(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Identity */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val productName: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val brand: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val categoryGcid: String? = null,

  /** Details */
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES,
    serializer = UriAsStringSerializer::class,
  )
  val productUrl: Uri? = null,
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES,
    serializer = UriAsStringSerializer::class,
  )
  val imageUrl: Uri? = null,

  /** Commerce */
  @DocumentProperty(indexNestedProperties = true) val price: CurrencyUnit? = null,
  @BooleanProperty val purchasedStatus: Boolean? = null,

  /** Specs */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val color: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val size: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val modelNumber: String? = null,

  /** Summary and context data for the product. */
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
)
