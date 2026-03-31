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

/** A coupon entity. */
@Document
data class Coupon(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Coupon data */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val couponCode: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val offerDescription: String? = null,
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "name",
        "brandName",
        "alias",
        "organization.name",
        "location.name",
        "location.alias",
        "location.placeId.placeId",
        "location.address",
        "location.geoCoordinates",
      ]
  )
  val business: Business? = null,

  /** Validity */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val expirationDate: DateTime? = null,
  @BooleanProperty val isRedeemed: Boolean? = null,

  /** Applicability */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val eligibleCategories: List<String>? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["value", "displayValue"])
  val minimumSpend: CurrencyUnit? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val restrictionSummary: String? = null,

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
) {}
