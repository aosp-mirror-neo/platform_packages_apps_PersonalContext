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
import androidx.appsearch.annotation.Document.BooleanProperty
import androidx.appsearch.annotation.Document.DocumentProperty
import androidx.appsearch.annotation.Document.EmbeddingProperty
import androidx.appsearch.annotation.Document.LongProperty
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.EmbeddingPropertyConfig
import androidx.appsearch.app.AppSearchSchema.LongPropertyConfig
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig
import androidx.appsearch.app.EmbeddingVector

/** An order entity. */
@Document
data class Order(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Context */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val orderNumber: String? = null,
  @OrderStatus
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val orderStatus: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val orderDateTime: DateTime? = null,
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
  val merchantBusiness: Business? = null,

  /** Content */
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "productName",
        "brand",
        "categoryGcid",
        "productUrl",
        "imageUrl",
        "price.value",
        "price.displayValue",
        "color",
        "size",
        "modelNumber",
      ]
  )
  val orderedItems: List<Product>? = null,
  @LongProperty(indexingType = LongPropertyConfig.INDEXING_TYPE_RANGE) val itemCount: Long? = null,

  /** Logistics */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val trackingNumber: String? = null,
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
  val carrierBusiness: Business? = null,
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES,
    serializer = UriAsStringSerializer::class,
  )
  val trackingUrl: Uri? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val deliveryDateTime: DateTime? = null,

  /** Returns */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val returnDeadline: DateTime? = null,
  @BooleanProperty val isReturnable: Boolean? = null,

  /** Totals */
  @DocumentProperty(indexableNestedPropertiesList = ["value", "displayValue"])
  val totalPrice: CurrencyUnit? = null,
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "formattedAddress",
        "addressLine1",
        "addressLine2",
        "city",
        "stateRegion",
        "zipPostalCode",
        "countryCode",
      ]
  )
  val shippingAddress: Address? = null,

  /** Summary and context data for the order. */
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
    /** Order status enum */
    const val ORDER_STATUS_CANCELLED = "CANCELLED"
    const val ORDER_STATUS_RESCHEDULED = "RESCHEDULED"
    const val ORDER_STATUS_RETURNED = "RETURNED"
    const val ORDER_STATUS_ACTIVE = "ACTIVE"
    const val ORDER_STATUS_SHIPPED = "SHIPPED"
    const val ORDER_STATUS_DELIVERED = "DELIVERED"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      ORDER_STATUS_CANCELLED,
      ORDER_STATUS_RESCHEDULED,
      ORDER_STATUS_RETURNED,
      ORDER_STATUS_ACTIVE,
      ORDER_STATUS_SHIPPED,
      ORDER_STATUS_DELIVERED,
    )
    internal annotation class OrderStatus
  }
}
