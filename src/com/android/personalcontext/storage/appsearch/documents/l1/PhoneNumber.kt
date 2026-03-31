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

/** A phone number document. */
@Document
data class PhoneNumber(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  /** The phone number itself. */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val phoneNumber: String? = null,
  /** The type of the phone number. */
  @PhoneNumberType
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS)
  val type: String? = null,
  /** The custom type of the phone number. Set when [type] is [PHONE_NUMBER_TYPE_CUSTOM]. */
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val customType: String? = null,
) {
  public companion object {
    /** The phone number is a mobile phone number. */
    public const val PHONE_NUMBER_TYPE_MOBILE = "MOBILE"
    /** The phone number is a home phone number. */
    public const val PHONE_NUMBER_TYPE_HOME = "HOME"
    /** The phone number is a work phone number. */
    public const val PHONE_NUMBER_TYPE_WORK = "WORK"
    /** The phone number is a main phone number. */
    public const val PHONE_NUMBER_TYPE_MAIN = "MAIN"
    /** The phone number is a fax work phone number. */
    public const val PHONE_NUMBER_TYPE_WORK_FAX = "WORK_FAX"
    /** The phone number is a fax home phone number. */
    public const val PHONE_NUMBER_TYPE_HOME_FAX = "HOME_FAX"
    /** The phone number is a pager phone number. */
    public const val PHONE_NUMBER_TYPE_PAGER = "PAGER"
    /** The phone number's type does not fit into any other predefined categories. */
    public const val PHONE_NUMBER_TYPE_OTHER = "OTHER"
    /** The phone number is a custom phone number. */
    public const val PHONE_NUMBER_TYPE_CUSTOM = "CUSTOM"

    /** The type of a phone number. */
    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
      PHONE_NUMBER_TYPE_MOBILE,
      PHONE_NUMBER_TYPE_HOME,
      PHONE_NUMBER_TYPE_WORK,
      PHONE_NUMBER_TYPE_MAIN,
      PHONE_NUMBER_TYPE_WORK_FAX,
      PHONE_NUMBER_TYPE_HOME_FAX,
      PHONE_NUMBER_TYPE_PAGER,
      PHONE_NUMBER_TYPE_OTHER,
      PHONE_NUMBER_TYPE_CUSTOM,
    )
    internal annotation class PhoneNumberType
  }
}
