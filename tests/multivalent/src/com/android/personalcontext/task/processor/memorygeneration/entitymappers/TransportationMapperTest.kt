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
import com.android.personalcontext.storage.appsearch.documents.l1.Transportation
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransportationMapperTest {

    private val documentIdGenerator =
        object : UuidGenerator<String> {
            override fun randomUUID(): String = RANDOM_ID
        }
    private val mapper = TransportationMapper

    @Test
    fun map_emptyEntities_returnsDefaultTransportation() {
        val transportation = mapper.map("", emptyList(), documentIdGenerator)

        assertThat(transportation).isNotNull()
        assertThat(transportation.id).isEqualTo(RANDOM_ID)
        assertThat(transportation.namespace)
            .isEqualTo(Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME)
        assertThat(transportation.provider).isNotNull()
        assertThat(transportation.provider?.name).isEqualTo("UNKNOWN")
        assertThat(transportation.departureLocation).isNull()
        assertThat(transportation.arrivalLocation).isNull()
    }

    @Test
    fun map_allTransportationFields_populatedCorrectly() {
        val entities =
            listOf(
                MgEntityData(
                    entityType = "TRANSPORTATION_PROVIDER",
                    entityValue = "United Airlines",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_TYPE",
                    entityValue = "Flight",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_STATUS",
                    entityValue = "ACTIVE",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_FLIGHT_NUMBER",
                    entityValue = "UA123",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_CONFIRMATION_NUMBER",
                    entityValue = "CONF789",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_DEPARTURE",
                    entityValue = "SFO",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_ARRIVAL",
                    entityValue = "LHR",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_DEPARTURE_DATETIME",
                    entityValue = "2026-03-25T10:00:00Z",
                    entityTimeMs = 1774432800000L,
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_ARRIVAL_DATETIME",
                    entityValue = "2026-03-26T06:00:00Z",
                    entityTimeMs = 1774504800000L,
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_SEAT_NUMBER",
                    entityValue = "12A",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_DEPARTURE_GATE",
                    entityValue = "G92",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_ARRIVAL_GATE",
                    entityValue = "A15",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_DEPARTURE_TERMINAL",
                    entityValue = "3",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_ARRIVAL_TERMINAL",
                    entityValue = "2",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_TRAVELER",
                    entityValue = "John Doe",
                    entityTag = "United Airlines",
                ),
                MgEntityData(
                    entityType = "TRANSPORTATION_VEHICLE_LICENSE_PLATE",
                    entityValue = "ABC-1234",
                    entityTag = "United Airlines",
                ),
            )

        val summary = "Flight UA123 from SFO to LHR"
        val transportation = mapper.map(summary, entities, documentIdGenerator)

        assertThat(transportation.summary).isEqualTo(summary)
        assertThat(transportation.provider?.name).isEqualTo("United Airlines")
        assertThat(transportation.type).isEqualTo("Flight")
        assertThat(transportation.status).isEqualTo(Transportation.TRANSPORTATION_STATUS_ACTIVE)
        assertThat(transportation.transportationNumber).isEqualTo("UA123")
        assertThat(transportation.confirmationNumber).isEqualTo("CONF789")
        assertThat(transportation.departureLocation?.name).isEqualTo("SFO")
        assertThat(transportation.arrivalLocation?.name).isEqualTo("LHR")
        assertThat(transportation.departureDateTime?.timestamp).isEqualTo(1774432800000L)
        assertThat(transportation.arrivalDateTime?.timestamp).isEqualTo(1774504800000L)
        assertThat(transportation.seatNumber).containsExactly("12A")
        assertThat(transportation.departureGatePlatform).isEqualTo("G92")
        assertThat(transportation.arrivalGatePlatform).isEqualTo("A15")
        assertThat(transportation.departureTerminal).isEqualTo("3")
        assertThat(transportation.arrivalTerminal).isEqualTo("2")
        assertThat(transportation.travelers).hasSize(1)
        assertThat(transportation.travelers[0].fullName).isEqualTo("John Doe")
        assertThat(transportation.vehicle?.licensePlate).isEqualTo("ABC-1234")
    }

    @Test
    fun map_multipleTravelersAndSeats_populatedCorrectly() {
        val entities =
            listOf(
                MgEntityData(entityType = "TRANSPORTATION_SEAT_NUMBER", entityValue = "12A"),
                MgEntityData(entityType = "TRANSPORTATION_SEAT_NUMBER", entityValue = "12B"),
                MgEntityData(entityType = "TRANSPORTATION_TRAVELER", entityValue = "John Doe"),
                MgEntityData(entityType = "TRANSPORTATION_TRAVELER", entityValue = "Jane Doe"),
            )

        val transportation = mapper.map("Group travel", entities, documentIdGenerator)

        assertThat(transportation.seatNumber).containsExactly("12A", "12B")
        assertThat(transportation.travelers).hasSize(2)
        assertThat(transportation.travelers.map { it.fullName })
            .containsExactly("John Doe", "Jane Doe")
    }

    @Test
    fun map_statusMapping_worksCorrectly() {
        val statuses =
            listOf(
                "CANCELLED" to Transportation.TRANSPORTATION_STATUS_CANCELLED,
                "RESCHEDULED" to Transportation.TRANSPORTATION_STATUS_RESCHEDULED,
                "ACTIVE" to Transportation.TRANSPORTATION_STATUS_ACTIVE,
                "COMPLETED" to Transportation.TRANSPORTATION_STATUS_COMPLETED,
                "NON_USER_TRAVEL" to Transportation.TRANSPORTATION_STATUS_NON_USER_TRAVEL,
                "UNKNOWN_STATUS" to null,
            )

        for ((inputValue, expectedStatus) in statuses) {
            val entities =
                listOf(MgEntityData(entityType = "TRANSPORTATION_STATUS", entityValue = inputValue))
            val transportation = mapper.map("", entities, documentIdGenerator)
            assertThat(transportation.status).isEqualTo(expectedStatus)
        }
    }

    companion object {
        private const val RANDOM_ID = "RANDOM_ID"
    }
}
