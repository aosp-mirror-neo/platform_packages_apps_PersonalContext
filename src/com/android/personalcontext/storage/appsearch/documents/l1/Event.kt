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

/** An event entity. */
@Document
data class Event(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Event context */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val name: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val type: String? = null,

  /** Event timing */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val startDateTime: DateTime? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val endDateTime: DateTime? = null,
  @EventStatus
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val eventStatus: String? = null,

  /** Event location */
  @DocumentProperty(
    indexableNestedPropertiesList =
      ["name", "alias", "placeId.placeId", "address", "geoCoordinates"]
  )
  val location: Location? = null,

  /** Event virtual */
  @StringProperty val virtualUrl: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val virtualPlatform: String? = null,

  /** Event Access */
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    serializer = UriAsStringSerializer::class,
  )
  val ticketDeeplink: Uri? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val confirmationNumber: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val seatAssignment: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["value", "displayValue"])
  val price: CurrencyUnit? = null,

  /** Event Contact */
  @DocumentProperty(indexableNestedPropertiesList = ["phoneNumber", "type", "customType"])
  val contactPhone: List<PhoneNumber> = emptyList(),
  @DocumentProperty(indexableNestedPropertiesList = ["emailAddress", "type", "customType"])
  val contactEmail: List<EmailAddress> = emptyList(),

  /** Event organizer */
  @DocumentProperty(indexableNestedPropertiesList = ["name"]) val organizer: Organization? = null,

  /** Event people */
  @DocumentProperty(
    indexableNestedPropertiesList = ["fullName", "email.emailAddress", "phoneNumber.phoneNumber"]
  )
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
  companion object {
    /** Event status enum */
    const val EVENT_STATUS_CANCELLED = "CANCELLED"
    const val EVENT_STATUS_RESCHEDULED = "RESCHEDULED"
    const val EVENT_STATUS_ACTIVE = "ACTIVE"
    const val EVENT_STATUS_COMPLETED = "COMPLETED"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      EVENT_STATUS_CANCELLED,
      EVENT_STATUS_RESCHEDULED,
      EVENT_STATUS_ACTIVE,
      EVENT_STATUS_COMPLETED,
    )
    internal annotation class EventStatus
  }
}
