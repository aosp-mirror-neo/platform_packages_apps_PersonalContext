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

package com.android.personalcontext.task.processor.memorygeneration

import androidx.appsearch.app.GenericDocument
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.personalcontext.common.document.CachedDocumentManager
import com.android.personalcontext.common.processor.ProcessorContext
import com.android.personalcontext.common.shared.FakeTimeSource
import com.android.personalcontext.common.task.ResponseCode
import com.android.personalcontext.common.task.TaskRequest
import com.android.personalcontext.common.task.testing.FakeTaskMetadata
import com.android.personalcontext.common.utils.Constants
import com.android.personalcontext.common.utils.MgEntityData
import com.android.personalcontext.common.utils.MgResultData
import com.android.personalcontext.common.uuidgenerator.UuidGenerator
import com.android.personalcontext.config.memorygeneration.MemoryGenerationConfig
import com.android.personalcontext.shared.proto.EntityTypeProto.MemoryEntityType.EntityType
import com.android.personalcontext.storage.appsearch.documents.l1.Person
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber
import com.android.personalcontext.storage.appsearch.documents.l1.PhoneNumber.Companion.PHONE_NUMBER_TYPE_MOBILE
import com.android.personalcontext.storage.common.MemoryData
import com.android.personalcontext.storage.common.MemoryEntityData
import com.android.personalcontext.storage.common.MemoryWrapperData
import com.android.personalcontext.storage.config.DataSource
import com.android.personalcontext.storage.config.L0DataNamespace
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.L0Data
import com.android.personalcontext.storage.l0data.L0DataKey
import com.android.personalcontext.storage.l0data.MessageL0Data
import com.android.personalcontext.storage.proto.MemoryProto.AnnotationState
import com.android.personalcontext.storage.proto.MemoryProto.MemoryEntityInfo
import com.android.personalcontext.storage.proto.MemoryProto.MemoryInfo
import com.android.personalcontext.storage.proto.MemoryProto.MemoryInfo.StateReason
import com.android.personalcontext.storage.proto.MemoryProto.MessageGroupInfo
import com.android.personalcontext.storage.proto.MemoryProto.ServingState
import com.android.personalcontext.storage.utils.TestUtils
import com.android.personalcontext.task.processor.ProcessorErrorReason
import com.android.personalcontext.task.processor.memorygeneration.entitymappers.MapperType
import com.android.personalcontext.task.processor.memorygeneration.entitymappers.PersonMapper
import com.android.personalcontext.task.producer.memorygeneration.LoadL0DataProducerOutput
import com.google.common.truth.Truth.assertThat
import java.time.Instant
import javax.inject.Provider
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class MgResponseUtilsTest {

    private val documentManager: CachedDocumentManager = mock()
    private lateinit var timeSource: FakeTimeSource
    private val mgConfigReader = MemoryGenerationConfig()
    private val aceDocumentConverter =
        AceDocumentConverterImpl(
            mapOf(MapperType.PERSON to Provider { PersonMapper }),
            object : UuidGenerator<String> {
                override fun randomUUID(): String = PERSON_ID
            },
        )

    @Before
    fun setUp() {
        timeSource = FakeTimeSource()
        timeSource.setNow(FAKE_NOW)
    }

    @Test
    fun getL0Data_genericMgTaskRequest_expectedResult() = runTest {
        val messageL0Data1 = MessageL0Data(TestUtils.createMessage(id = "message_id_1"))
        val messageL0Data2 = MessageL0Data(TestUtils.createMessage(id = "message_id_2"))
        val processorContext =
            ProcessorContext(
                taskRequest =
                    GenericMemoryGenerationTaskRequest(
                        l0DataKeys = listOf(messageL0Data1.key(), messageL0Data2.key())
                    ),
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(
                                l0Datas =
                                    mapOf(
                                        messageL0Data1.key() to messageL0Data1,
                                        messageL0Data2.key() to messageL0Data2,
                                    )
                            )
                    ),
            )
        val l0Datas = MgResponseUtils.getL0DataList(processorContext)
        val l0Data = MgResponseUtils.getL0Data(processorContext)

        assertThat(l0Datas).containsExactly(messageL0Data1, messageL0Data2)
        assertThat(l0Data).isEqualTo(messageL0Data1)
    }

    @Test
    fun getL0Data_converterMgTaskRequest_expectedResult() = runTest {
        val contactL0Data = TestUtils.CONTACT_L0_DATA
        val processorContext =
            ProcessorContext(
                taskRequest =
                    ConverterMemoryGenerationTaskRequest(
                        l0DataList = listOf(contactL0Data),
                        l0DataKeys = listOf(contactL0Data.key()),
                    ),
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(
                                l0Datas = mapOf(contactL0Data.key() to contactL0Data)
                            )
                    ),
            )
        val l0Data = MgResponseUtils.getL0Data(processorContext)

        assertThat(l0Data).isEqualTo(contactL0Data)
    }

    @Test
    fun getL0Data_unknownTaskRequest_expectedResult() = runTest {
        val processorContext =
            ProcessorContext(
                taskRequest = TASK_REQUEST,
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(l0Datas = mapOf<L0DataKey, L0Data>())
                    ),
            )
        val l0Data = MgResponseUtils.getL0Data(processorContext)

        assertThat(l0Data).isNull()
    }

    @Test
    fun processorStateToError_expectedResult() = runTest {
        val stateReasonUnknown = MgResponseUtils.processorStateToError(ProcessorErrorReason.UNKNOWN)
        val stateReasonL0NotFound =
            MgResponseUtils.processorStateToError(ProcessorErrorReason.L0_DATA_NOT_FOUND)
        val stateReasonAicoreMgError =
            MgResponseUtils.processorStateToError(ProcessorErrorReason.AICORE_MG_ERROR_UNHANDLED)
        val stateReasonAicoreMgUnsafe =
            MgResponseUtils.processorStateToError(ProcessorErrorReason.AICORE_MG_UNSAFE)
        val stateReasonSourceContentUnsafe =
            MgResponseUtils.processorStateToError(ProcessorErrorReason.SOURCE_CONTENT_UNSAFE)
        val stateReasonAicoreMgModelUnavailable =
            MgResponseUtils.processorStateToError(
                ProcessorErrorReason.AICORE_MG_ERROR_MODEL_UNAVAILABLE
            )

        assertThat(stateReasonUnknown).isEqualTo(StateReason.STATE_REASON_UNKNOWN)
        assertThat(stateReasonL0NotFound).isEqualTo(StateReason.STATE_REASON_L0_NOT_FOUND)
        assertThat(stateReasonAicoreMgError).isEqualTo(StateReason.STATE_REASON_AICORE_MG_ERROR)
        assertThat(stateReasonAicoreMgUnsafe).isEqualTo(StateReason.STATE_REASON_AICORE_MG_UNSAFE)
        assertThat(stateReasonSourceContentUnsafe)
            .isEqualTo(StateReason.STATE_REASON_SOURCE_CONTENT_UNSAFE)
        assertThat(stateReasonAicoreMgModelUnavailable)
            .isEqualTo(StateReason.STATE_REASON_MG_MODEL_UNAVAILABLE)
    }

    @Test
    fun updateL1Memory_l0DataNotFound_skipUpdate() = runTest {
        val emailL0Data = ContactL0Data(TestUtils.createContact(id = "123"))
        val processorContext =
            ProcessorContext(
                taskRequest =
                    GenericMemoryGenerationTaskRequest(l0DataKeys = listOf(emailL0Data.key())),
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(l0Datas = mapOf())
                    ),
            )
        val unused =
            MgResponseUtils.updateL1Memory(
                responseCode = ResponseCode.CODE_SUCCESS,
                mgProcessorErrors = listOf(),
                context = processorContext,
                documentManager = documentManager,
                timeSource = timeSource,
                l0DataKey = emailL0Data.key(),
                mgConfigReader = mgConfigReader,
                aceDocumentConverter = aceDocumentConverter,
            )

        verify(documentManager, never()).updateDocument(anyDocument(), any())
    }

    @Test
    fun updateL1Memory_contact_success_updateDocument() = runTest {
        whenever(documentManager.getMutatingDocument<MemoryWrapperData>())
            .thenReturn(
                MemoryWrapperData(
                    memoryData =
                        MemoryData(
                            id = "memory_id",
                            rawText = listOf("contacts"),
                            memoryTimeMs = DEFAULT_TIMEMS,
                            memoryInfo =
                                MemoryInfo.newBuilder().apply { annotationErrorCount = 1 }.build(),
                        )
                )
            )
        val contactL0Data =
            ContactL0Data(
                TestUtils.createContact(
                    id = "contact_id",
                    givenName = "given_name",
                    familyName = "family_name",
                )
            )
        val processorContext =
            ProcessorContext(
                taskRequest =
                    GenericMemoryGenerationTaskRequest(l0DataKeys = listOf(contactL0Data.key())),
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(
                                l0Datas = mapOf(contactL0Data.key() to contactL0Data)
                            )
                    ),
            )
        val entityTag = "sender_name"
        val entityValue = "1234567890"
        val unused =
            MgResponseUtils.updateL1Memory(
                responseCode = ResponseCode.CODE_SUCCESS,
                mgProcessorErrors = listOf(),
                mgResultData =
                    MgResultData(
                        title = "title",
                        summary = "summary",
                        entities =
                            listOf(
                                MgEntityData(
                                    entityType = EntityType.PERSON_PHONE.name,
                                    entityValue = entityValue,
                                    entityDescription = "person phone",
                                    entityTag = entityTag,
                                    entityTimeMs = DEFAULT_TIMEMS,
                                )
                            ),
                    ),
                context = processorContext,
                documentManager = documentManager,
                timeSource = timeSource,
                modelVersion = "model_version",
                l0DataKey = contactL0Data.key(),
                mgConfigReader = mgConfigReader,
                aceDocumentConverter = aceDocumentConverter,
            )

        val memoryWrapperDataCaptor = argumentCaptor<MemoryWrapperData>()
        verify(documentManager, times(1)).updateDocument(memoryWrapperDataCaptor.capture())

        val actualMemoryWrapper = memoryWrapperDataCaptor.firstValue
        val generatedEntityId = actualMemoryWrapper.memoryEntityDataList.firstOrNull()?.id ?: ""
        val actualAceEntities = actualMemoryWrapper.aceEntities ?: emptyList()
        assertThat(actualAceEntities).hasSize(1)

        val actualPersonDoc = actualAceEntities[0]
        val actualPhoneNumberDocs = actualPersonDoc.getPropertyDocumentArray("phoneNumber")
        assertThat(actualPhoneNumberDocs).hasLength(1)

        val actualPhoneNumberDoc = actualPhoneNumberDocs!![0]
        val generatedPhoneNumberId = actualPhoneNumberDoc.id

        // Verify updated memory.
        val expectedMemoryInfo =
            MemoryInfo.newBuilder()
                .setModelVersion("model_version")
                .setAnnotationState(AnnotationState.ANNOTATION_COMPLETE)
                .addStateReasons(StateReason.STATE_REASON_LLM_MG_DONE)
                .setUseLegion(false)
                .setAnnotationErrorCount(0)
                .setAnnotationFatalErrorCount(0)
                .build()

        val expectedEntityData =
            MemoryEntityData(
                id = generatedEntityId,
                entityType = EntityType.PERSON_PHONE,
                entityText = entityValue,
                entityDescription = "person phone",
                entityTag = entityTag,
                entityTimeMs = DEFAULT_TIMEMS,
                entityInfo = MemoryEntityInfo.newBuilder().build(),
            )

        val expectedPhoneNumberDoc =
            PhoneNumber(
                namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                id = generatedPhoneNumberId,
                phoneNumber = entityValue,
                type = PHONE_NUMBER_TYPE_MOBILE,
            )

        val expectedPersonDoc =
            GenericDocument.fromDocumentClass(
                Person(
                    namespace = Constants.PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME,
                    id = PERSON_ID,
                    phoneNumber = listOf(expectedPhoneNumberDoc),
                )
            )

        val expectedUpdatedMemory =
            MemoryWrapperData(
                memoryData =
                    MemoryData(
                        id = "memory_id",
                        sourceDataType = DataSource.CONTACT,
                        sourceNamespace = L0DataNamespace.CONTACT,
                        sourceDataIds = listOf("contact_id"),
                        sourceDataHashes = listOf(contactL0Data.mgHash()),
                        memoryTimeMs = 0,
                        title = "title",
                        summary = "summary",
                        rawText = listOf("given_name\nfamily_name"),
                        memoryContent = null,
                        memoryInfo = expectedMemoryInfo,
                        servingState = listOf(ServingState.STATE_MR_OK),
                        entityIds = listOf(generatedEntityId, PERSON_ID),
                    ),
                memoryEntityDataList = listOf(expectedEntityData),
                aceEntities = listOf(expectedPersonDoc),
            )

        assertThat(actualMemoryWrapper.memoryData).isEqualTo(expectedUpdatedMemory.memoryData)
        assertThat(actualMemoryWrapper.memoryEntityDataList)
            .isEqualTo(expectedUpdatedMemory.memoryEntityDataList)
        assertThat(actualAceEntities).hasSize(expectedUpdatedMemory.aceEntities.size)

        assertThat(actualPersonDoc.id).isEqualTo(expectedPersonDoc.id)
        assertThat(actualPersonDoc.schemaType).isEqualTo(expectedPersonDoc.schemaType)

        val expectedPhoneDoc = expectedPersonDoc.getPropertyDocumentArray("phoneNumber")!![0]
        assertThat(actualPhoneNumberDoc?.id).isEqualTo(expectedPhoneDoc.id)
        assertThat(actualPhoneNumberDoc?.schemaType).isEqualTo(expectedPhoneDoc.schemaType)
        assertThat(actualPhoneNumberDoc?.getPropertyString("phoneNumber"))
            .isEqualTo(expectedPhoneDoc.getPropertyString("phoneNumber"))
    }

    @Test
    fun updateL1Memory_messageGrouping_updateDocument() = runTest {
        whenever(documentManager.getMutatingDocument<MemoryWrapperData>())
            .thenReturn(
                MemoryWrapperData(
                    memoryData =
                        MemoryData(
                            id = "memory_id",
                            rawText = listOf("message_text"),
                            memoryTimeMs = DEFAULT_TIMEMS,
                        )
                )
            )
        val messageL0Data1 =
            MessageL0Data(
                TestUtils.createMessage(
                    id = "message_id_1",
                    text = "message_text_1",
                    dateReceived = DEFAULT_TIMEMS,
                    conversationId = "conversation_id",
                )
            )
        val messageL0Data2 =
            MessageL0Data(
                TestUtils.createMessage(
                    id = "message_id_2",
                    text = "message_text_2",
                    dateReceived = DEFAULT_TIMEMS + 1000L,
                    conversationId = "conversation_id",
                )
            )
        val processorContext =
            ProcessorContext(
                taskRequest =
                    GenericMemoryGenerationTaskRequest(
                        l0DataKeys = listOf(messageL0Data1.key(), messageL0Data2.key()),
                        messageGroupIsOpening = true,
                    ),
                taskMetadata = FakeTaskMetadata.DEFAULT,
                producerOutputMap =
                    mapOf(
                        MemoryGenerationConstants.LOAD_L0_DATA_DOCUMENT_NODE_NAME to
                            LoadL0DataProducerOutput(
                                l0Datas =
                                    mapOf(
                                        messageL0Data1.key() to messageL0Data1,
                                        messageL0Data2.key() to messageL0Data2,
                                    )
                            )
                    ),
            )
        val unused =
            MgResponseUtils.updateL1Memory(
                responseCode = ResponseCode.CODE_SUCCESS,
                mgProcessorErrors = listOf(ProcessorErrorReason.AICORE_MG_UNSAFE),
                mgResultData =
                    MgResultData(title = "title", summary = "summary", entities = listOf()),
                context = processorContext,
                documentManager = documentManager,
                timeSource = timeSource,
                l0DataKey = messageL0Data1.key(),
                mgConfigReader = mgConfigReader,
                aceDocumentConverter = aceDocumentConverter,
            )

        val expectedMemoryInfo =
            MemoryInfo.newBuilder()
                .setAnnotationState(AnnotationState.ANNOTATION_UNSAFE)
                .addStateReasons(StateReason.STATE_REASON_AICORE_MG_UNSAFE)
                .setUseLegion(false)
                .setAnnotationErrorCount(0)
                .setAnnotationFatalErrorCount(0)
                .setMessageGroup(
                    MessageGroupInfo.newBuilder()
                        .setConversationId("conversation_id")
                        .setIsOpening(true)
                        .setStartTimeMs(DEFAULT_TIMEMS)
                        .setEndTimeMs(DEFAULT_TIMEMS + 1000L)
                        .build()
                )
                .build()

        val expectedUpdatedMemory =
            MemoryWrapperData(
                memoryData =
                    MemoryData(
                        id = "memory_id",
                        sourceDataType = DataSource.MESSAGE,
                        sourceNamespace = L0DataNamespace.MESSAGE,
                        sourceDataIds = listOf("message_id_1", "message_id_2"),
                        sourceDataHashes = listOf(messageL0Data1.mgHash(), messageL0Data2.mgHash()),
                        memoryTimeMs = DEFAULT_TIMEMS + 1000L,
                        title = "title",
                        summary = "summary",
                        rawText = listOf(messageL0Data1.rawText, messageL0Data2.rawText),
                        memoryContent = null,
                        memoryInfo = expectedMemoryInfo,
                        servingState = listOf(),
                    ),
                memoryEntityDataList = listOf(),
            )

        val memoryWrapperDataCaptor = argumentCaptor<MemoryWrapperData>()
        verify(documentManager, times(1)).updateDocument(memoryWrapperDataCaptor.capture())
        assertThat(memoryWrapperDataCaptor.firstValue).isEqualTo(expectedUpdatedMemory)
    }

    private companion object {
        const val DEFAULT_TIMEMS = 1709019499517L
        val TASK_REQUEST = object : TaskRequest {}
        val FAKE_NOW: Instant = Instant.ofEpochMilli(DEFAULT_TIMEMS + 5000L)
        const val PERSON_ID = "PERSON_ID"

        /**
         * A custom matcher to work around the error:
         * ```Cannot use 'CapturedType(*)' as reified type parameter```
         * when using org.mockito.kotlin.any.
         */
        fun <T> anyDocument(): T {
            val unused = org.mockito.Mockito.any<T>()
            @Suppress("UNCHECKED_CAST")
            return (null as T)
        }
    }
}
