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
import androidx.appsearch.annotation.Document.BooleanProperty
import androidx.appsearch.annotation.Document.DocumentProperty
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig

/** An identification document. */
@Document
data class IdDocument(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val idNumber: String? = null,
  @IdDocumentType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val type: String? = null,
  /** The custom type of the ID. Set when [type] is [ID_DOCUMENT_TYPE_CUSTOM]. */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val customType: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val issuingCountry: String? = null,
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val issuingRegion: String? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val issuingDate: DateTime? = null,
  @DocumentProperty(indexableNestedPropertiesList = ["timestamp", "displayTime"])
  val expirationDate: DateTime? = null,
  @BooleanProperty val isSpii: Boolean? = true,
) {
  companion object {
    /** ID document type enum */
    const val ID_DOCUMENT_TYPE_DRIVERS_LICENSE = "DRIVERS_LICENSE"
    const val ID_DOCUMENT_TYPE_SSN = "SSN"
    const val ID_DOCUMENT_TYPE_AADHAAR = "AADHAAR"
    const val ID_DOCUMENT_TYPE_PAN = "PAN"
    const val ID_DOCUMENT_TYPE_CUSTOM = "CUSTOM"

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      ID_DOCUMENT_TYPE_DRIVERS_LICENSE,
      ID_DOCUMENT_TYPE_SSN,
      ID_DOCUMENT_TYPE_AADHAAR,
      ID_DOCUMENT_TYPE_PAN,
      ID_DOCUMENT_TYPE_CUSTOM,
    )
    internal annotation class IdDocumentType
  }
}
