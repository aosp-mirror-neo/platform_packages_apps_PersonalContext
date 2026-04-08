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

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.personalcontext.PersonalContextApplicationComponent
import com.android.personalcontext.TestPersonalContextApplication
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.common.uuidgenerator.UuidGenerator
import com.android.personalcontext.config.memorygeneration.MemoryGenerationConfig
import com.android.personalcontext.memorygeneration.annotators.syncer.DataSyncer
import com.android.personalcontext.memorygeneration.annotators.syncer.FakeTimeSource
import com.android.personalcontext.storage.appsearch.documents.l0.Contact
import com.android.personalcontext.storage.appsearch.documents.l0.Message
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.MessageL0Data
import com.android.personalcontext.task.producer.memorygeneration.ContactConverterTest.Companion.CREATION_TIMESTAMP
import com.android.tools.dagger.mutation.annotations.BindValue
import com.android.tools.dagger.mutation.annotations.MutatedComponent
import com.google.common.truth.Truth.assertThat
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
@MutatedComponent(target = PersonalContextApplicationComponent::class)
class AnnotatorAgentImplTest {
    private lateinit var app: TestPersonalContextApplication

    @BindValue val mgPriorityClassifier: MgPriorityClassifier = mock()
    @BindValue val taskManager: TaskManager = FakeTaskManager()
    @BindValue val timeSource: TimeSource = FakeTimeSource()
    @BindValue val dataSyncer: DataSyncer = mock()
    @BindValue val mgConfigReader: MemoryGenerationConfig = MemoryGenerationConfig()
    @BindValue val longIdGenerator: UuidGenerator<Long> = mock()

    private lateinit var annotatorAgent: AnnotatorAgentImpl

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        (timeSource as FakeTimeSource).setNow(Instant.ofEpochMilli(CREATION_TIMESTAMP))

        app.initDaggerComponent(mutatedComponentBuilder().application(app).build())

        annotatorAgent = app.applicationComponent.annotatorAgent() as AnnotatorAgentImpl
    }

    @Test
    fun runForAll_whenSyncReturnsNoData_doesNotRunMg() = runTest {
        (timeSource as FakeTimeSource).setNow(Instant.ofEpochMilli(123L))
        whenever(dataSyncer.syncL0Data()).thenReturn(Pair(emptyList(), AnnotatorStats()))
        whenever(longIdGenerator.randomUUID()).thenReturn(12345L)

        annotatorAgent.runForAll(Duration.ofSeconds(10), AnnotatorTriggeringSource.WORKER)

        assertThat((taskManager as FakeTaskManager).checkTaskSubmittedIsEmpty()).isTrue()
    }

    @Test
    fun runForAll_withData_runsMg() = runTest {
        val l0Data1 = ContactL0Data(Contact(id = "contact_id1", name = "Test name"))
        val l0Data2 = MessageL0Data(Message(id = "message_id2", dateReceived = 2L))
        val l0Data3 = MessageL0Data(Message(id = "message_id3", dateReceived = 3L))
        val l0DocAndL1Metadata1 = L0DocAndL1Metadata(l0DataList = listOf(l0Data1))
        val l0DocAndL1Metadata2 = L0DocAndL1Metadata(l0DataList = listOf(l0Data2))
        val l0DocAndL1Metadata3 = L0DocAndL1Metadata(l0DataList = listOf(l0Data3))
        (timeSource as FakeTimeSource).setNow(Instant.ofEpochMilli(123L))
        (taskManager as FakeTaskManager).addSession(
            1L,
            SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
            listOf(),
        )
        whenever(dataSyncer.syncL0Data())
            .thenReturn(
                Pair(
                    listOf(l0DocAndL1Metadata1, l0DocAndL1Metadata2, l0DocAndL1Metadata3),
                    AnnotatorStats(),
                )
            )
        whenever(longIdGenerator.randomUUID()).thenReturn(12345L)
        whenever(mgPriorityClassifier.getPriority(any())).thenReturn(1.0)

        annotatorAgent.runForAll(Duration.ofSeconds(10), AnnotatorTriggeringSource.WORKER)

        assertThat(taskManager.checkTaskSubmittedIsEmpty()).isFalse()
    }

    @Test
    fun runForObserver_withData_runsMg() = runTest {
        val l0Data1 = ContactL0Data(Contact(id = "contact_id1", name = "Test name"))
        val l0Data2 = MessageL0Data(Message(id = "message_id2", dateReceived = 2L))
        val l0Data3 = MessageL0Data(Message(id = "message_id3", dateReceived = 3L))
        val l0DocAndL1Metadata1 = L0DocAndL1Metadata(l0DataList = listOf(l0Data1))
        val l0DocAndL1Metadata2 = L0DocAndL1Metadata(l0DataList = listOf(l0Data2))
        val l0DocAndL1Metadata3 = L0DocAndL1Metadata(l0DataList = listOf(l0Data3))
        (timeSource as FakeTimeSource).setNow(Instant.ofEpochMilli(123L))
        (taskManager as FakeTaskManager).addSession(
            1L,
            SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
            listOf(),
        )
        whenever(dataSyncer.syncL0Data())
            .thenReturn(
                Pair(
                    listOf(l0DocAndL1Metadata1, l0DocAndL1Metadata2, l0DocAndL1Metadata3),
                    AnnotatorStats(),
                )
            )
        whenever(longIdGenerator.randomUUID()).thenReturn(12345L)
        whenever(mgPriorityClassifier.getPriority(any())).thenReturn(1.0)

        annotatorAgent.runForObserver(Duration.ofSeconds(10))

        // Run for observer does not run MG now.
        assertThat(taskManager.checkTaskSubmittedIsEmpty()).isTrue()
    }
}
