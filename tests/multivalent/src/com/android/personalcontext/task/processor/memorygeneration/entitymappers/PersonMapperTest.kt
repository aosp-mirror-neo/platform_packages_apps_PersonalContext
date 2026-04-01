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

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.personalcontext.common.utils.Constants
import com.android.personalcontext.common.utils.MgEntityData
import com.android.personalcontext.common.uuidgenerator.UuidGenerator
import com.android.personalcontext.storage.appsearch.documents.l1.EmailAddress
import com.android.personalcontext.storage.appsearch.documents.l1.IdDocument
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonMapperTest {

    private val documentIdGenerator =
        object : UuidGenerator<String> {
            override fun randomUUID(): String = PERSON_ID
        }
    private val mapper = PersonMapper

    @Test
    fun map_emptyEntities_returnsPersonWithNulls() {
        val person = mapper.map("", emptyList(), documentIdGenerator)

        assertThat(person).isNotNull()
        assertThat(person.id).isEqualTo(PERSON_ID)
        assertThat(person.namespace).isEqualTo(Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME)
        assertThat(person.fullName).isNull()
        assertThat(person.email).isEmpty()
        assertThat(person.phoneNumber).isEmpty()
        assertThat(person.address).isEmpty()
        assertThat(person.birthday).isNull()
        assertThat(person.driversLicense).isNull()
        assertThat(person.idDocuments).isEmpty()
        assertThat(person.passport).isNull()
    }

    @Test
    fun map_allPersonFields_populatedCorrectly() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_NAME",
                    entityValue = "Jane Smith",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSONAL_INFO_EMAIL_ADDRESS",
                    entityValue = "jane.smith@example.com",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSON_PHONE",
                    entityValue = "555-0101",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSONAL_INFO_ADDRESS",
                    entityValue = "123 Main St",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSON_BIRTHDAY",
                    entityValue = "946684800000",
                    entityTag = "tag",
                ), // Jan 1, 2000
                MgEntityData(
                    entityType = "PERSON_DRIVERS_LICENSE_NUMBER",
                    entityValue = "DL123",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSONAL_INFO_ID_NUMBER",
                    entityValue = "ID456",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSONAL_INFO_ID_NUMBER",
                    entityValue = "ID789",
                    entityTag = "tag",
                ),
            )

        val person = mapper.map("Jane Smith", entities, documentIdGenerator)

        assertThat(person).isNotNull()
        assertThat(person.id).isEqualTo(PERSON_ID)
        assertThat(person.namespace).isEqualTo(Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME)
        assertThat(person.fullName).isEqualTo("Jane Smith")
        assertThat(person.summary).isEqualTo("Jane Smith")

        assertThat(person.email).isNotNull()
        assertThat(person.email?.map { it.emailAddress }).containsExactly("jane.smith@example.com")
        assertThat(person.email?.map { it.type })
            .containsExactly(EmailAddress.EMAIL_ADDRESS_TYPE_OTHER)

        assertThat(person.phoneNumber).isNotNull()
        assertThat(person.phoneNumber?.map { it.phoneNumber }).containsExactly("555-0101")
        assertThat(person.phoneNumber?.map { it.type })
            .containsExactly(PhoneNumber.PHONE_NUMBER_TYPE_OTHER)

        assertThat(person.address).hasSize(1)
        assertThat(person.address[0].formattedAddress).isEqualTo("123 Main St")

        assertThat(person.birthday).isNotNull()
        assertThat(person.birthday?.timestamp).isEqualTo(946684800000L)

        assertThat(person.driversLicense).isNotNull()
        assertThat(person.driversLicense?.idNumber).isEqualTo("DL123")
        assertThat(person.driversLicense?.type)
            .isEqualTo(IdDocument.ID_DOCUMENT_TYPE_DRIVERS_LICENSE)

        assertThat(person.idDocuments).hasSize(2)
        assertThat(person.idDocuments.map { it.idNumber }).containsExactly("ID456", "ID789")
    }

    @Test
    fun map_multipleEmails_addsAll() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_EMAIL",
                    entityValue = "first@example.com",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSON_EMAIL",
                    entityValue = "second@example.com",
                    entityTag = "tag",
                ),
            )
        val person = mapper.map("", entities, documentIdGenerator)
        assertThat(person.email).hasSize(2)
        assertThat(person.email.map { it.emailAddress })
            .containsExactly("first@example.com", "second@example.com")
    }

    @Test
    fun map_multiplePhones_addsAll() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_PHONE",
                    entityValue = "111-2222",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "DIALER_PHONE_NUMBER",
                    entityValue = "333-4444",
                    entityTag = "tag",
                ),
            )
        val person = mapper.map("", entities, documentIdGenerator)
        assertThat(person.phoneNumber).hasSize(2)
        assertThat(person.phoneNumber.map { it.phoneNumber })
            .containsExactly("111-2222", "333-4444")
    }

    @Test
    fun map_multipleAddresses_addsAll() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_ADDRESS",
                    entityValue = "Addr 1",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "PERSONAL_INFO_ADDRESS",
                    entityValue = "Addr 2",
                    entityTag = "tag",
                ),
            )
        val person = mapper.map("", entities, documentIdGenerator)
        assertThat(person.address).hasSize(2)
        assertThat(person.address.map { it.formattedAddress }).containsExactly("Addr 1", "Addr 2")
    }

    @Test
    fun map_invalidBirthday_isNull() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_BIRTHDAY",
                    entityValue = "NotADate",
                    entityTag = "tag",
                )
            )
        val person = mapper.map("", entities, documentIdGenerator)
        assertThat(person.birthday).isNull()
    }

    @Test
    fun map_irrelevantEntityTypes_areIgnored() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "PERSON_NAME",
                    entityValue = "Only Name",
                    entityTag = "tag",
                ),
                MgEntityData(
                    entityType = "EVENT_NAME",
                    entityValue = "Some Event",
                    entityTag = "tag",
                ),
            )
        val person = mapper.map("", entities, documentIdGenerator)
        assertThat(person.fullName).isEqualTo("Only Name")
        // No fields should be populated from EVENT_NAME
    }

    companion object {
        private const val PERSON_ID = "FAKE_RANDOM_ID"
    }
}
