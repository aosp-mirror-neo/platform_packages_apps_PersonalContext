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

/** A person entity. */
@Document
data class Person(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  /** Name */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val fullName: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val givenName: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val familyName: String? = null,

  /** Email */
  @DocumentProperty(indexableNestedPropertiesList = ["emailAddress", "type", "customType"])
  val email: List<EmailAddress> = emptyList(),

  /** Birthday */
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val birthday: DateTime? = null,

  /** Driver's license */
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "idNumber",
        "type",
        "customType",
        "issuingCountry",
        "issuingRegion",
        "issuingDate.timestamp",
        "issuingDate.displayTime",
        "expirationDate.timestamp",
        "expirationDate.displayTime",
      ]
  )
  val driversLicense: IdDocument? = null,

  /** ID Documents */
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "idNumber",
        "type",
        "customType",
        "issuingCountry",
        "issuingRegion",
        "issuingDate.timestamp",
        "issuingDate.displayTime",
        "expirationDate.timestamp",
        "expirationDate.displayTime",
      ]
  )
  val idDocuments: List<IdDocument> = emptyList(),

  /** Passport */
  @DocumentProperty(
    indexableNestedPropertiesList =
      [
        "passportNumber",
        "issuingCountry",
        "issueDate.timestamp",
        "issueDate.displayTime",
        "expirationDate.timestamp",
        "expirationDate.displayTime",
        "gender",
        "issuedBy",
      ]
  )
  val passport: Passport? = null,

  /** Phone */
  @DocumentProperty(indexableNestedPropertiesList = ["phoneNumber", "type", "customType"])
  val phoneNumber: List<PhoneNumber> = emptyList(),

  /** Address */
  @DocumentProperty(indexableNestedPropertiesList = ["address", "type", "customType"])
  val address: List<Address> = emptyList(),

  /** Relationship */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val relationshipType: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["fullName"])
  val emergencyContact: Person? = null,
  @BooleanProperty val isEmergencyContact: Boolean? = null,
  @BooleanProperty val isDependent: Boolean? = null,

  /**
   * An external URI for this [Person]. It should be a
   * [android.provider.ContactsContract.Contacts.CONTENT_LOOKUP_URI].
   */
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    serializer = UriAsStringSerializer::class,
  )
  val externalUri: Uri? = null,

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
