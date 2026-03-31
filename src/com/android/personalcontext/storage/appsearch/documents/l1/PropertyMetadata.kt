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
import androidx.appsearch.annotation.Document.DocumentProperty
import androidx.appsearch.annotation.Document.EmbeddingProperty
import androidx.appsearch.annotation.Document.LongProperty
import androidx.appsearch.annotation.Document.StringProperty
import androidx.appsearch.app.AppSearchSchema.EmbeddingPropertyConfig
import androidx.appsearch.app.AppSearchSchema.StringPropertyConfig
import androidx.appsearch.app.EmbeddingVector

/** Metadata for entity property. */
@Document
data class PropertyMetadata(
  @Document.Id val id: String,
  @Document.Namespace val namespace: String,
  @DocumentProperty(indexableNestedPropertiesList = ["accountId", "accountName"])
  val account: Account? = null,

  // List of indices associated with the top-level entity deeplinks.
  @LongProperty val deeplinks: List<Long> = emptyList(),
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_PREFIXES,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_PLAIN,
  )
  val description: String? = null,
  @EmbeddingProperty(indexingType = EmbeddingPropertyConfig.INDEXING_TYPE_SIMILARITY)
  val contentEmbedding: EmbeddingVector? = null,

  // Holds the Id of the associated entity
  @StringProperty(
    joinableValueType = StringPropertyConfig.JOINABLE_VALUE_TYPE_QUALIFIED_ID,
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_VERBATIM,
    // Joined property needs to have this name for Geller to populate correctly device-side.
    // Server-side, this device should hold just the id of the entity that it's joined to.
    name = "parentQualifiedId",
  )
  val entityId: String? = null,
  // Holds the property name that this metadata is associated with
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_VERBATIM,
  )
  val propertyName: String? = null,
  // Holds the property name with indices included for repeated fields (person[1].name)
  @StringProperty val propertyNamePath: String? = null,

  // Holds the schema type of the entity that this metadata is associated with
  @StringProperty(
    indexingType = StringPropertyConfig.INDEXING_TYPE_EXACT_TERMS,
    tokenizerType = StringPropertyConfig.TOKENIZER_TYPE_VERBATIM,
  )
  val entityType: String? = null,
) {}
