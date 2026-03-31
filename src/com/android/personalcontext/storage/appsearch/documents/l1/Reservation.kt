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

/** A reservation entity. */
@Document
data class Reservation(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Context */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES) val name: String,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES) val type: String,
  @ReservationStatus
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val reservationStatus: String? = null,

  /** Provider */
  @DocumentProperty(indexableNestedPropertiesList = ["name", "phoneNumbers"])
  val business: Business? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val platform: String? = null,

  /** Timing */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val startDateTime: DateTime? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val endDateTime: DateTime? = null,

  /** Details */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val confirmationNumber: String? = null,
  @LongProperty(indexingType = LongPropertyConfig.INDEXING_TYPE_RANGE) val groupSize: Long? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val roomAssignment: String? = null,
  @DocumentProperty() val price: CurrencyUnit? = null,
  @LongProperty(indexingType = LongPropertyConfig.INDEXING_TYPE_RANGE)
  val hotelNights: Long? = null,

  /** Location */
  @DocumentProperty(indexableNestedPropertiesList = ["name", "alias"]) val venue: Location? = null,

  /** Contact */
  @DocumentProperty(indexableNestedPropertiesList = ["phoneNumber", "type", "customType"])
  val contactPhone: PhoneNumber? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["emailAddress", "type", "customType"])
  val contactEmail: EmailAddress? = null,

  /** Guest */
  @DocumentProperty() val holder: Person? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["fullName", "phoneNumber", "email"])
  val participantList: List<Person> = emptyList(),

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
  public companion object {

    /** Reservation status enum */
    public const val RESERVATION_STATUS_CANCELLED = "CANCELLED"
    public const val RESERVATION_STATUS_RESCHEDULED = "RESCHEDULED"
    public const val RESERVATION_STATUS_ACTIVE = "ACTIVE"
    public const val RESERVATION_STATUS_COMPLETED = "COMPLETED"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      RESERVATION_STATUS_CANCELLED,
      RESERVATION_STATUS_RESCHEDULED,
      RESERVATION_STATUS_ACTIVE,
      RESERVATION_STATUS_COMPLETED,
    )
    internal annotation class ReservationStatus
  }
}
