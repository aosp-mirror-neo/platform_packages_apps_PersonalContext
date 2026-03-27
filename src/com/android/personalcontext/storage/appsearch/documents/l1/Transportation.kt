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

/* A transportation entity. */
@Document
data class Transportation(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Context */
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
  val provider: Business? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val type: String? = null,
  @TransportationStatus
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val status: String? = null,

  /** Identifiers */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val confirmationNumber: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val transportationNumber: String? = null,
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "vin",
        "licensePlate",
        "makeModel",
        "year",
        "registrationNumber",
        "issuingState",
        "registrationExpirationDateTime",
        "issuerName",
        "issuerCountry",
      ]
  )
  val vehicle: Vehicle? = null,

  /** Departure */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val departureLocationCode: String? = null,
  @DocumentProperty(
    indexableNestedPropertiesList =
      ["name", "alias", "placeId.placeId", "address", "geoCoordinates"]
  )
  val departureLocation: Location? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val departureTerminal: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val departureGatePlatform: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val departureDateTime: DateTime? = null,

  /** Arrival */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val arrivalLocationCode: String? = null,
  @DocumentProperty(
    indexableNestedPropertiesList =
      ["name", "alias", "placeId.placeId", "address", "geoCoordinates"]
  )
  val arrivalLocation: Location? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val arrivalTerminal: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val arrivalGatePlatform: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val arrivalDateTime: DateTime? = null,

  /** Seat Assignment */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val seatNumber: List<String> = emptyList(),
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val boardingGroup: List<String> = emptyList(),
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val seatClass: List<String> = emptyList(),

  /** Ticket */
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    serializer = UriAsStringSerializer::class,
  )
  val ticketDeeplink: List<Uri> = emptyList(),
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val ticketNumber: List<String> = emptyList(),

  /** Travelers */
  // CHANGE NEEDED HERE
  @DocumentProperty(
    indexableNestedPropertiesList = ["fullName", "email.emailAddress", "phoneNumber.phoneNumber"]
  )
  val travelers: List<Person> = emptyList(),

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
    /** The event is cancelled. */
    const val TRANSPORTATION_STATUS_CANCELLED = "CANCELLED"
    /** The event is rescheduled. */
    const val TRANSPORTATION_STATUS_RESCHEDULED = "RESCHEDULED"
    /** The event is active. */
    const val TRANSPORTATION_STATUS_ACTIVE = "ACTIVE"
    /** The event is completed. */
    const val TRANSPORTATION_STATUS_COMPLETED = "COMPLETED"
    /** The event is travel for someone other than the user. */
    const val TRANSPORTATION_STATUS_NON_USER_TRAVEL = "NON_USER_TRAVEL"

    /** The status of an event. */
    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      TRANSPORTATION_STATUS_CANCELLED,
      TRANSPORTATION_STATUS_RESCHEDULED,
      TRANSPORTATION_STATUS_ACTIVE,
      TRANSPORTATION_STATUS_COMPLETED,
      TRANSPORTATION_STATUS_NON_USER_TRAVEL,
    )
    internal annotation class TransportationStatus
  }
}
