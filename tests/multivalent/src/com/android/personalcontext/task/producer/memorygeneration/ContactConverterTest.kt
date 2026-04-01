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

package com.android.personalcontext.task.producer.memorygeneration

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.personalcontext.memorygeneration.annotators.syncer.FakeTimeSource
import com.android.personalcontext.shared.ProducerErrorCode
import com.android.personalcontext.storage.appsearch.documents.l0.Contact
import com.android.personalcontext.storage.appsearch.documents.l0.ContactPoint
import com.android.personalcontext.storage.appsearch.documents.l0.Message
import com.android.personalcontext.storage.appsearch.documents.l0.SignificantDate
import com.android.personalcontext.storage.appsearch.documents.l1.EmailAddress
import com.android.personalcontext.storage.appsearch.documents.l1.Person
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.MessageL0Data
import com.google.common.truth.Truth.assertThat
import java.time.Instant
import kotlin.test.assertNotNull
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactConverterTest {

    private lateinit var timeSource: FakeTimeSource
    private lateinit var contactConverter: ContactConverter

    @Before
    fun setUp() {
        timeSource = FakeTimeSource()
        timeSource.setNow(Instant.ofEpochMilli(CREATION_TIMESTAMP))
        contactConverter = ContactConverter(timeSource)
    }

    @Test
    fun convert_validContact_returnsPopulatedPerson() = runTest {
        val output = contactConverter.convert(CONTACT_L0_DATA)
        val person = output.mgResultData?.aceEntities?.first() as? Person

        assertThat(person).isNotNull()
        assertThat(output.errorCode).isNull()

        assertThat(person?.id).isEqualTo(CONTACT_ID)
        assertThat(person?.namespace).isEqualTo("ANDROID_CONTEXT_ENGINE")
        assertThat(person?.fullName).isEqualTo(FULL_NAME)
        assertThat(person?.tag).isEqualTo(FULL_NAME)

        val phoneNumbers = person?.phoneNumber
        assertNotNull(phoneNumbers)
        assertThat(phoneNumbers.size).isEqualTo(10)
        assertThat(phoneNumbers.first().phoneNumber).isEqualTo("01234567890")
        assertThat(phoneNumbers.first().type).isEqualTo(PhoneNumber.PHONE_NUMBER_TYPE_MOBILE)

        val emails = person.email
        assertNotNull(emails)
        assertThat(emails.size).isEqualTo(1)
        assertThat(emails.first().emailAddress).isEqualTo("john.doe@android.com")
        assertThat(emails.first().type).isEqualTo(EmailAddress.EMAIL_ADDRESS_TYPE_WORK)

        assertThat(person.lastUpdateTimeMs).isEqualTo(CREATION_TIMESTAMP)
        assertThat(person.externalUri).isEqualTo(Uri.parse(EXTERNAL_URI_STR))
        assertThat(person.deeplinks.size).isEqualTo(1)
        assertThat(person.deeplinks.first()).isEqualTo(EXTERNAL_URI_STR)
        assertThat(person.birthday?.displayTime).isEqualTo("4 March 1990")

        val expectedSummary =
            "The contact's full name is John Anthony Doe. " +
                "There are 5 phone number(s) listed: 01234567890; +441234567890; 1234567890; 1234 567890; 44 1234 567890 (Mobile phone). " +
                "There are 5 phone number(s) listed: 0987654321; +44987654321; 987654321; 9876 54321; 44 9876 54321 (Work phone). " +
                "There is 1 email address(es) listed: john.doe@android.com (Work email). " +
                "The contact's birthday is recorded as 4 March 1990. " +
                "The contact's anniversary is recorded as 20 May. " +
                "The contact's adoption day is recorded as 1 January 2020. " +
                "This contact is marked as a favorite/starred."

        assertThat(person.summary).isEqualTo(expectedSummary)
    }

    @Test
    fun convert_emptyContact_returnsMinimalPerson() = runTest {
        // Edge case: Contact with no name and no contact points
        val emptyDoc =
            Contact(id = "empty_id", namespace = "", name = null, contactPoints = emptyList())
        val output = contactConverter.convert(ContactL0Data(emptyDoc))
        val person = output.mgResultData?.aceEntities?.first() as? Person

        assertThat(person).isNotNull()
        assertThat(person?.fullName).isNull()
        assertThat(person?.tag).isEqualTo("The contact")
        assertThat(person?.summary).isEmpty()
        assertThat(person?.phoneNumber).isEmpty()
        assertThat(person?.email).isEmpty()
        assertThat(person?.birthday).isNull()
    }

    @Test
    fun convert_unhandledType_returnsErrorCode() = runTest {
        val l0Data = MessageL0Data(Message(id = "unhandled_id"))
        val output = contactConverter.convert(l0Data)

        assertThat(output.mgResultData).isNull()
        assertThat(output.errorCode).isEqualTo(ProducerErrorCode.UNHANDLED_CONVERTER)
    }

    companion object {
        const val CONTACT_ID = "1"
        const val FULL_NAME = "John Anthony Doe"
        const val CREATION_TIMESTAMP = 1732000000000L
        const val EXTERNAL_URI_STR =
            "content://com.android.contacts/contacts/lookup/1234i4cf23f388e93c7a4/123"

        private val CONTACT_L0_DOC =
            Contact(
                id = CONTACT_ID,
                namespace = "",
                externalUri = EXTERNAL_URI_STR,
                name = FULL_NAME,
                givenName = "John",
                middleName = "Anthony",
                familyName = "Doe",
                isImportant = true,
                significantDates =
                    listOf(
                        SignificantDate(
                            id = "sig_date_1",
                            namespace = "",
                            rawDate = "1990-03-04",
                            type = SignificantDate.TYPE_BIRTHDAY,
                            customLabel = null,
                        ),
                        SignificantDate(
                            id = "sig_date_2",
                            namespace = "",
                            rawDate = "--05-20",
                            type = SignificantDate.TYPE_ANNIVERSARY,
                            customLabel = null,
                        ),
                        SignificantDate(
                            id = "sig_date_3",
                            namespace = "",
                            rawDate = "2020-01-01",
                            type = SignificantDate.TYPE_CUSTOM,
                            customLabel = "adoption day",
                        ),
                    ),
                contactPoints =
                    listOf(
                        ContactPoint(
                            id = "",
                            namespace = "",
                            label = "Mobile",
                            telephone =
                                listOf(
                                    "01234567890",
                                    "+441234567890",
                                    "1234567890",
                                    "1234 567890",
                                    "44 1234 567890",
                                ),
                        ),
                        ContactPoint(
                            id = "",
                            namespace = "",
                            label = "Work",
                            telephone =
                                listOf(
                                    "0987654321",
                                    "+44987654321",
                                    "987654321",
                                    "9876 54321",
                                    "44 9876 54321",
                                ),
                        ),
                        ContactPoint(
                            id = "",
                            namespace = "",
                            label = "Work",
                            email = listOf("john.doe@android.com"),
                        ),
                    ),
            )
        val CONTACT_L0_DATA = ContactL0Data(CONTACT_L0_DOC)
    }
}
