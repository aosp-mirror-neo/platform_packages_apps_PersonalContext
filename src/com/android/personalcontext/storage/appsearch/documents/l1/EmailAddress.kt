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
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig

/** An email address document. */
@Document
data class EmailAddress(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  /** The email address. */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val emailAddress: String? = null,
  /** The type of the email address. */
  @EmailAddressType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val type: String? = null,
  /** The custom type of the email address. Set when [type] is [EMAIL_ADDRESS_TYPE_CUSTOM]. */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val customType: String? = null,
) {
  companion object {
    /** The email address is a home email address. */
    const val EMAIL_ADDRESS_TYPE_HOME = "HOME"
    /** The email address is a work email address. */
    const val EMAIL_ADDRESS_TYPE_WORK = "WORK"
    /** The email address's type does not fit into any other predefined categories. */
    const val EMAIL_ADDRESS_TYPE_OTHER = "OTHER"
    /** The email address is a custom email address. */
    const val EMAIL_ADDRESS_TYPE_CUSTOM = "CUSTOM"

    /** The type of an email address. */
    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      EMAIL_ADDRESS_TYPE_HOME,
      EMAIL_ADDRESS_TYPE_WORK,
      EMAIL_ADDRESS_TYPE_OTHER,
      EMAIL_ADDRESS_TYPE_CUSTOM,
    )
    internal annotation class EmailAddressType
  }
}
