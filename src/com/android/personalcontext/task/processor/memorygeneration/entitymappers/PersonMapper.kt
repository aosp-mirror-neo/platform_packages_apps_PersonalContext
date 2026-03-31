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

package com.android.personalcontext.task.processor.memorygeneration.entitymappers

import android.util.Log
import com.android.personalcontext.common.utils.Constants
import com.android.personalcontext.common.utils.MgEntityData
import com.android.personalcontext.common.uuidgenerator.UuidGenerator
import com.android.personalcontext.search.EntityTypeUtils
import com.android.personalcontext.shared.proto.EntityTypeProto.MemoryEntityType.EntityType
import com.android.personalcontext.storage.appsearch.documents.l1.Address
import com.android.personalcontext.storage.appsearch.documents.l1.DateTime
import com.android.personalcontext.storage.appsearch.documents.l1.EmailAddress
import com.android.personalcontext.storage.appsearch.documents.l1.IdDocument
import com.android.personalcontext.storage.appsearch.documents.l1.Person
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber

private const val TAG = "PersonMapper"

/** Mapper for creating Person documents. */
object PersonMapper : AceDocumentMapper<Person> {
    override fun map(
        summary: String,
        entities: List<MgEntityData>,
        documentIdGenerator: UuidGenerator<String>,
    ): Person {
        var fullName: String? = null
        var email: EmailAddress? = null
        var phoneNumber: PhoneNumber? = null
        val addresses = mutableListOf<Address>()
        var birthday: DateTime? = null
        var driversLicense: IdDocument? = null
        val idDocuments = mutableListOf<IdDocument>()

        for (entity in entities) {
            val type = EntityTypeUtils.getNonNullEntityType(entity.entityType)
            if (type == EntityType.ENTITY_TYPE_UNKNOWN) continue

            val value = entity.entityValue
            if (value.isNullOrBlank()) continue

            when (type) {
                EntityType.PERSON_NAME,
                EntityType.PERSONAL_INFO_NAME -> fullName = value

                EntityType.PERSON_EMAIL,
                EntityType.PERSONAL_INFO_EMAIL_ADDRESS -> {
                    if (email == null) {
                        email =
                            EmailAddress(
                                id = documentIdGenerator.randomUUID(),
                                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                emailAddress = value,
                                type = EmailAddress.EMAIL_ADDRESS_TYPE_OTHER,
                            )
                    } else {
                        Log.w(TAG, "Multiple emails found for $value, only using the first one.")
                    }
                }

                EntityType.PERSON_PHONE,
                EntityType.PERSONAL_INFO_PHONE_NUMBER,
                EntityType.DIALER_PHONE_NUMBER -> {
                    if (phoneNumber == null) {
                        phoneNumber =
                            PhoneNumber(
                                id = documentIdGenerator.randomUUID(),
                                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                phoneNumber = value,
                                type = PhoneNumber.PHONE_NUMBER_TYPE_OTHER,
                            )
                    } else {
                        Log.w(
                            TAG,
                            "Multiple phone numbers found for $value, only using the first one.",
                        )
                    }
                }

                EntityType.PERSON_ADDRESS,
                EntityType.PERSONAL_INFO_ADDRESS -> {
                    addresses.add(
                        Address(
                            id = documentIdGenerator.randomUUID(),
                            namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                            formattedAddress = value,
                        )
                    )
                }

                EntityType.PERSON_BIRTHDAY,
                EntityType.PERSONAL_INFO_BIRTHDAY -> {
                    val birthdayMillis = value.toLongOrNull()
                    if (birthdayMillis != null) {
                        if (birthday == null) {
                            birthday =
                                DateTime(
                                    id = documentIdGenerator.randomUUID(),
                                    namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                    timestamp = birthdayMillis,
                                )
                        } else {
                            Log.w(
                                TAG,
                                "Multiple birthdays found for $value, only using the first one.",
                            )
                        }
                    } else {
                        Log.w(TAG, "Could not parse birthday to Long: $value")
                    }
                }

                EntityType.PERSON_DRIVERS_LICENSE_NUMBER,
                EntityType.PERSONAL_INFO_DRIVERS_LICENSE_NUMBER -> {
                    if (driversLicense == null) {
                        driversLicense =
                            IdDocument(
                                id = documentIdGenerator.randomUUID(),
                                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                idNumber = value,
                                type = IdDocument.ID_DOCUMENT_TYPE_DRIVERS_LICENSE,
                            )
                    }
                }

                EntityType.PERSON_ID_NUMBER,
                EntityType.PERSONAL_INFO_ID_NUMBER -> {
                    idDocuments.add(
                        IdDocument(
                            id = documentIdGenerator.randomUUID(),
                            namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                            idNumber = value,
                            type = IdDocument.ID_DOCUMENT_TYPE_CUSTOM,
                        )
                    )
                }

                else -> {} // Ignore other types for Person
            }
        }

        return Person(
            id = documentIdGenerator.randomUUID(),
            namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
            summary = summary,
            fullName = fullName,
            email = email,
            phoneNumber = phoneNumber,
            address = addresses,
            birthday = birthday,
            driversLicense = driversLicense,
            idDocuments = idDocuments,
        )
    }
}
