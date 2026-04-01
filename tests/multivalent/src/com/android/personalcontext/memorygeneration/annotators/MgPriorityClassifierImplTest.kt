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

package com.android.personalcontext.memorygeneration.annotators

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.config.memorygeneration.MemoryGenerationConfig
import com.android.personalcontext.storage.appsearch.documents.l0.Message
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.MessageL0Data
import com.android.personalcontext.storage.utils.TestUtils
import com.android.personalcontext.task.processor.memorygeneration.GenericMemoryGenerationTaskRequest
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class MgPriorityClassifierImplTest {
    private val mgFilter: MgFilter = mock()
    private val mgConfigReader = MemoryGenerationConfig()
    private val mgPriorityClassifier: MgPriorityClassifierImpl =
        MgPriorityClassifierImpl(mgFilter, mgConfigReader)

    @Test
    fun getPriority_emptyL0DocViews_returnsNull() = runTest {
        val l0DocAndL1Metadata =
            L0DocAndL1Metadata(
                l0DataList = listOf(),
                l1Metadata = null,
                multiRoundMg = false,
                messageGroupIsOpening = false,
            )
        val l0DataKeys = l0DocAndL1Metadata.l0DataList.map { it.key() }
        // Creates a MgPriorityClassifierRequest object with the L0DocAndL1Metadata,
        // GenericMemoryGenerationTaskRequest, session type, and query time.
        val request =
            MgPriorityClassifierRequest(
                l0DocAndL1Metadata = l0DocAndL1Metadata,
                taskRequest = GenericMemoryGenerationTaskRequest(l0DataKeys = l0DataKeys),
                sessionType = SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
                queryTimeMs = NOW_MS,
            )
        // Mocks the behavior of mgFilter.checkFilterForMgTier2 to return false.
        whenever(mgFilter.checkFilterForMgTier2(l0DocAndL1Metadata))
            .thenReturn(MgFilter.MgFilterResult(false))

        // Calls the getPriority function with the request.
        val priority = mgPriorityClassifier.getPriority(request)

        // The priority should be null because the l0DocViews is empty.
        assertThat(priority).isNull()
    }

    @Test
    fun getPriority_unfilteredMessage_returnsGreaterThanZero() = runTest {
        // Creates a message document view with a specific id and received date.
        val messageL0Data1 =
            MessageL0Data(Message(id = "message_id1", dateReceived = DATE_RECEIVED_MS))
        val messageL0Data2 =
            MessageL0Data(Message(id = "message_id2", dateReceived = DATE_RECEIVED_MS))

        // Creates a L0DocAndL1Metadata object with the message document view.
        val l0DocAndL1Metadata1 =
            L0DocAndL1Metadata(
                l0DataList = listOf(messageL0Data1),
                l1Metadata = null,
                multiRoundMg = false,
                messageGroupIsOpening = false,
            )
        val l0DocAndL1Metadata2 =
            L0DocAndL1Metadata(
                l0DataList = listOf(messageL0Data1, messageL0Data2),
                l1Metadata = null,
                multiRoundMg = false,
                messageGroupIsOpening = false,
            )
        // Creates a list of DocumentViewKey from the message document view.
        val l0DataKeys1 = l0DocAndL1Metadata1.l0DataList.map { it.key() }
        val l0DataKeys2 = l0DocAndL1Metadata2.l0DataList.map { it.key() }
        // Creates a MgPriorityClassifierRequest object with the L0DocAndL1Metadata,
        // GenericMemoryGenerationTaskRequest, session type, and query time.
        val request1 =
            MgPriorityClassifierRequest(
                l0DocAndL1Metadata = l0DocAndL1Metadata1,
                taskRequest = GenericMemoryGenerationTaskRequest(l0DataKeys = l0DataKeys1),
                sessionType = SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
                queryTimeMs = NOW_MS,
            )
        val request2 =
            MgPriorityClassifierRequest(
                l0DocAndL1Metadata = l0DocAndL1Metadata2,
                taskRequest = GenericMemoryGenerationTaskRequest(l0DataKeys = l0DataKeys2),
                sessionType = SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
                queryTimeMs = NOW_MS,
            )
        // Mocks the behavior of mgFilter.checkFilterForMgTier2 to return false.
        whenever(mgFilter.checkFilterForMgTier2(l0DocAndL1Metadata1))
            .thenReturn(MgFilter.MgFilterResult(false))
        whenever(mgFilter.checkFilterForMgTier2(l0DocAndL1Metadata2))
            .thenReturn(MgFilter.MgFilterResult(false))

        // Calls the getPriority function with the request.
        val priority1 = mgPriorityClassifier.getPriority(request1)
        val priority2 = mgPriorityClassifier.getPriority(request2)

        // Asserts that the priority is not null and greater than 0.0, indicating that the message
        // document has been prioritized.
        assertThat(priority1).isNotNull()
        assertThat(priority1).isGreaterThan(0.0)
        assertThat(priority2).isNotNull()
        assertThat(priority2).isGreaterThan(0.0)
        assertThat(priority1).isEqualTo(priority2)
    }

    @Test
    fun getPriority_unfilteredContact_returnsGreaterThanZero() = runTest {
        val contactL0Data = ContactL0Data(TestUtils.createContact(id = "contact_id"))
        val l0DocAndL1Metadata =
            L0DocAndL1Metadata(
                l0DataList = listOf(contactL0Data),
                l1Metadata = null,
                multiRoundMg = false,
                messageGroupIsOpening = false,
            )
        val l0DataKeys = l0DocAndL1Metadata.l0DataList.map { it.key() }
        val request =
            MgPriorityClassifierRequest(
                l0DocAndL1Metadata = l0DocAndL1Metadata,
                taskRequest = GenericMemoryGenerationTaskRequest(l0DataKeys = l0DataKeys),
                sessionType = SessionType.MEMORY_GENERATION_CONVERTER_CONTACT,
                queryTimeMs = NOW_MS,
            )
        whenever(mgFilter.checkFilterForMgTier2(l0DocAndL1Metadata))
            .thenReturn(MgFilter.MgFilterResult(false))

        val priority = mgPriorityClassifier.getPriority(request)

        assertThat(priority).isNotNull()
        assertThat(priority).isGreaterThan(0.0)
    }

    private companion object {
        const val DATE_RECEIVED_MS = 1700000000000L
        const val NOW_MS = 1700000100000L
    }
}
