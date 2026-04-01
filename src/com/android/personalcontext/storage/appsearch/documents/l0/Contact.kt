/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.personalcontext.storage.appsearch.documents.l0

import androidx.appsearch.annotation.Document

/** Represents a Person in AppSearch. */
@Document(name = Contact.SCHEMA_TYPE)
data class Contact(
    /** The namespace for this document. */
    @Document.Namespace val namespace: String = NAMESPACE,

    /** The unique ID for this Person document. Row id. */
    @Document.Id val id: String,

    /** Full display name. */
    @Document.StringProperty val name: String? = null,

    /** Given name from CP2. */
    @Document.StringProperty val givenName: String? = null,

    /** Middle name from CP2. */
    @Document.StringProperty val middleName: String? = null,

    /** Family name from CP2. */
    @Document.StringProperty val familyName: String? = null,

    /**
     * Lookup URI from CP2. Example:
     * content://com.android.contacts/contacts/lookup/1234i4cf25f388e93c7a4/123
     */
    @Document.StringProperty val externalUri: String? = null,

    /** Indicates if the contact is important (e.g., starred). */
    @Document.BooleanProperty val isImportant: Boolean = false,

    /** Nested ContactPoint documents. Phone numbers, emails etc. */
    @Document.DocumentProperty val contactPoints: List<ContactPoint> = emptyList(),

    /** Relations to this Person (e.g., spouse, father). */
    @Document.StringProperty val relations: List<String> = emptyList(),

    /** Significant dates (e.g. Birthday, Anniversary). */
    @Document.DocumentProperty val significantDates: List<SignificantDate> = emptyList(),

    /** Notes about this Person. */
    @Document.StringProperty val notes: List<String> = emptyList(),

    /** Internal fingerprint for detecting significant changes. */
    @Document.BytesProperty val fingerprint: ByteArray? = null,
) {
    companion object {
        const val NAMESPACE = "Contact"
        const val SCHEMA_TYPE = "builtin:Person"
    }
}
