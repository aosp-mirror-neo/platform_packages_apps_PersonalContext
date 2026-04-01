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

import androidx.core.net.toUri
import com.android.personalcontext.common.utils.Constants
import com.android.personalcontext.common.utils.MgResultData
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.common.utils.TimeUtils
import com.android.personalcontext.shared.ProducerErrorCode
import com.android.personalcontext.storage.appsearch.documents.l0.SignificantDate
import com.android.personalcontext.storage.appsearch.documents.l1.EmailAddress
import com.android.personalcontext.storage.appsearch.documents.l1.Person
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber
import com.android.personalcontext.storage.config.L0DataNamespace
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.L0Data
import javax.inject.Inject
import javax.inject.Singleton

/** A util that converts L0 Contact to L1 Memory. */
@Singleton
class ContactConverter @Inject constructor(private val timeSource: TimeSource) {
    fun convert(l0Data: L0Data): MgConverterOutput =
        when (l0Data.l0DataNamespace) {
            L0DataNamespace.CONTACT,
            L0DataNamespace.PRELOAD_CONTACT -> convertContactToPerson(l0Data as ContactL0Data)
            else -> MgConverterOutput(null, errorCode = ProducerErrorCode.UNHANDLED_CONVERTER)
        }

    private fun convertContactToPerson(l0Data: ContactL0Data): MgConverterOutput {
        val doc = l0Data.document
        val name = doc.name.orEmpty()

        val phoneNumbers = mutableListOf<PhoneNumber>()
        val emailAddresses = mutableListOf<EmailAddress>()
        val contactPointSummaries = mutableListOf<String>()

        if (doc.contactPoints.isNotEmpty()) {
            doc.contactPoints.forEach { cp ->
                // Phones
                if (cp.telephone.isNotEmpty()) {
                    val (type, custom) = mapToPhoneNumberType(cp.label)
                    val phones = cp.telephone.map { it.trim() }

                    phones.forEach { phone ->
                        phoneNumbers.add(
                            PhoneNumber(
                                id = "${doc.id}_phone_$phone",
                                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                phoneNumber = phone,
                                type = type,
                                customType = custom,
                            )
                        )
                    }

                    val labelSuffix = cp.label?.let { " ($it phone)" }.orEmpty()
                    val verb = if (phones.size == 1) "is" else "are"
                    contactPointSummaries.add(
                        "There $verb ${phones.size} phone number(s) listed: ${phones.joinToString("; ")}$labelSuffix."
                    )
                }

                // Emails
                if (cp.email.isNotEmpty()) {
                    val (type, custom) = mapToEmailAddressType(cp.label)
                    val emails = cp.email.map { it.trim() }

                    emails.forEach { email ->
                        emailAddresses.add(
                            EmailAddress(
                                id = "${doc.id}_email_$email",
                                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                                emailAddress = email,
                                type = type,
                                customType = custom,
                            )
                        )
                    }

                    val labelSuffix = cp.label?.let { " ($it email)" }.orEmpty()
                    val verb = if (emails.size == 1) "is" else "are"
                    contactPointSummaries.add(
                        "There $verb ${emails.size} email address(es) listed: ${emails.joinToString("; ")}$labelSuffix."
                    )
                }
            }
        }

        val birthdayDate =
            doc.significantDates.firstOrNull { it.type == SignificantDate.TYPE_BIRTHDAY }
        val parsedBirthday = TimeUtils.parseBirthdayToDateTime(birthdayDate?.rawDate?.trim())

        val summary =
            buildString {
                    if (name.isNotBlank()) {
                        append("The contact's full name is $name. ")
                    }

                    val joinedContactPointSummaries = contactPointSummaries.joinToString(" ")
                    if (joinedContactPointSummaries.isNotBlank()) {
                        append(joinedContactPointSummaries)
                    }

                    // Handle significant dates
                    doc.significantDates.forEach { date ->
                        val rawDate = date.rawDate?.trim() ?: ""
                        if (rawDate.isNotBlank()) {
                            val parsedDate = TimeUtils.parseBirthdayToDateTime(rawDate)
                            val displayTime = parsedDate?.displayTime ?: rawDate
                            val label =
                                when (date.type) {
                                    SignificantDate.TYPE_BIRTHDAY -> "birthday"
                                    SignificantDate.TYPE_ANNIVERSARY -> "anniversary"
                                    SignificantDate.TYPE_CUSTOM ->
                                        date.customLabel?.takeIf { it.isNotBlank() }
                                            ?: "significant date"
                                    else -> "significant date"
                                }
                            append(" The contact's $label is recorded as $displayTime.")
                        }
                    }

                    // TODO(b/486095823): Need additional fields CL merged ag/38285862
                    // val relation = doc.relation ?: ""
                    // if (relation.isNotBlank()) {
                    //     append(" This contact is noted as their '$relation.'")
                    // }

                    // TODO: This field isn't in OS Agent Cache schema and so is only added to the
                    // summary
                    if (doc.isImportant) {
                        append(" This contact is marked as a favorite/starred.")
                    }
                }
                .trim()

        val person =
            Person(
                id = doc.id,
                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                fullName = doc.name,
                givenName = doc.givenName,
                familyName = doc.familyName,
                email = emailAddresses,
                birthday = parsedBirthday,
                phoneNumber = phoneNumbers,
                // relationshipType = relation,
                summary = summary,
                tag = name.ifBlank { "The contact" },
                lastUpdateTimeMs = timeSource.instant().toEpochMilli(),
                deeplinks = doc.externalUri?.let { listOf(it) } ?: emptyList(),
                externalUri = doc.externalUri?.toUri(),
            )

        return MgConverterOutput(MgResultData(aceEntities = listOf(person)))
    }

    private fun mapToPhoneNumberType(label: String?): Pair<String, String?> {
        val normalizedLabel = label?.trim()?.uppercase() ?: return "" to null
        return when (normalizedLabel) {
            "MOBILE",
            "CELL" -> PhoneNumber.PHONE_NUMBER_TYPE_MOBILE to null
            "HOME" -> PhoneNumber.PHONE_NUMBER_TYPE_HOME to null
            "WORK" -> PhoneNumber.PHONE_NUMBER_TYPE_WORK to null
            "MAIN" -> PhoneNumber.PHONE_NUMBER_TYPE_MAIN to null
            "WORK_FAX" -> PhoneNumber.PHONE_NUMBER_TYPE_WORK_FAX to null
            "HOME_FAX" -> PhoneNumber.PHONE_NUMBER_TYPE_HOME_FAX to null
            "PAGER" -> PhoneNumber.PHONE_NUMBER_TYPE_PAGER to null
            "OTHER" -> PhoneNumber.PHONE_NUMBER_TYPE_OTHER to null
            "" -> PhoneNumber.PHONE_NUMBER_TYPE_OTHER to null
            else -> {
                // If it doesn't match a standard type, treat it as a CUSTOM type
                // and preserve the original string in the customType field.
                PhoneNumber.PHONE_NUMBER_TYPE_CUSTOM to label
            }
        }
    }

    private fun mapToEmailAddressType(label: String?): Pair<String, String?> {
        val normalizedLabel = label?.trim()?.uppercase() ?: return "" to null
        return when (normalizedLabel) {
            "HOME" -> EmailAddress.EMAIL_ADDRESS_TYPE_HOME to null
            "WORK" -> EmailAddress.EMAIL_ADDRESS_TYPE_WORK to null
            "OTHER" -> EmailAddress.EMAIL_ADDRESS_TYPE_OTHER to null
            "" -> EmailAddress.EMAIL_ADDRESS_TYPE_OTHER to null
            else -> {
                // If it doesn't match a standard type (Home/Work),
                // set type to CUSTOM and store the original label in customType.
                EmailAddress.EMAIL_ADDRESS_TYPE_CUSTOM to label
            }
        }
    }

    companion object {
        private const val TAG = "ContactConverter"
    }
}
