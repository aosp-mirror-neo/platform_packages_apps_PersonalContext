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
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig

/** An account document. */
@Document
data class Account(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,

  // The full, plain text name of the account. For example, "test.account7@gmail.com".
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_RFC822,
  )
  val accountName: String? = null,

  // The handle of the account. For example, "test.account7".
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val accountHandle: String? = null,

  // A unique id associated with this account. For example, the obfuscated Gaia id.
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_VERBATIM,
  )
  val accountId: String? = null,

  // The type of account. In this case, almost always "com.google".
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_VERBATIM,
  )
  val accountType: String? = null,

  // Service that owns the account (ex. Netflix, Spotify, etc.)
  @StringProperty(indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES)
  val serviceName: String? = null,
  @StringProperty(serializer = UriAsStringSerializer::class) val profileUrl: Uri? = null,
) {}
