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

package com.android.personalcontext.magicrecall.shared

import android.util.Log
import com.android.personalcontext.common.task.SessionEventKey
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.common.task.SessionView
import com.android.personalcontext.common.task.SkippingTaskRequest
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.task.TaskName
import com.android.personalcontext.common.task.proto.SessionResultsTagProto
import com.android.personalcontext.common.task.proto.SessionTagProto
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.config.magicrecall.MagicRecallConfig
import com.android.personalcontext.magicrecall.util.MagicRecallUtils.getRecallSkipReason
import com.android.personalcontext.shared.ChatMessagesUtils.reformat
import com.android.personalcontext.shared.ChatMessagesUtils.toMessagesString
import com.android.personalcontext.shared.LanguageDetectionUtils
import com.android.personalcontext.shared.proto.ChatDataProto.ChatMessage
import com.android.personalcontext.shared.proto.ChatDataProto.ChatMessages
import com.android.personalcontext.task.processor.chatintentclassification.ChatIntentClassificationRequest
import com.android.personalcontext.task.processor.chatintentclassification.ChatIntentClassificationResponse
import com.android.personalcontext.task.processor.magicrecall.ChatMagicRecallTaskRequest
import com.android.personalcontext.task.processor.magicrecall.ChatMagicRecallTaskResponse
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/** Helper class to encapsulate the logic of Magic Recall for different CUJs. */
object MagicRecallHelper {
    private val TAG = "MagicRecallHelper"
    val CHAT_INTENT_CLASSIFICATION_TASK_NAME: TaskName = TaskName("ChatIntentClassification")
    val CHAT_REPLY_RECALL_TASK_NAME: TaskName = TaskName("ChatReplyRecallTask")

    suspend fun createMagicRecallSessionView(
        clientSessionId: String,
        sourcePackageName: String,
        messages: List<ChatMessage>,
        endToEndStartTimeMs: Long,
        mrConfig: MagicRecallConfig,
        timeSource: TimeSource,
        taskManager: TaskManager,
    ): SessionView {
        val maxChatMessagesCount = mrConfig.maxChatMessagesCount
        val formattedMessages =
            ChatMessages.newBuilder()
                .addAllChatMessages(messages.takeLast(maxChatMessagesCount).map { it.reformat() })
                .build()
        val messagesHash = formattedMessages.toMessagesString().hashCode().toString()
        Log.i(
            TAG,
            String.format(
                "Try to reuse session for clientSessionId: %s, packageName: %s, messagesHash: %s",
                clientSessionId,
                sourcePackageName,
                messagesHash,
            ),
        )
        val recallRequestCooldownThresholdInMinutes =
            mrConfig.recallRequestCooldownThresholdInMinutes
        val recallSuggestionTimeoutThresholdInMinutes =
            mrConfig.recallSuggestionTimeoutThresholdInMinutes
        val endToEndTimeoutMs = mrConfig.autofillChatRequestTimeoutMs
        val supportedLanguageToThresholdMap = mrConfig.recallSupportedLanguagesThreshold
        val magicRecallSessionView =
            taskManager.referToSessionOrCreateNewSession(
                ttl = 5.minutes,
                SessionType.CHAT_REPLY_RECALL,
                sessionTag =
                    SessionTagProto.SessionTag.newBuilder()
                        .setClientSessionId(clientSessionId)
                        .setSourcePackageName(sourcePackageName)
                        .setInputHash(messagesHash)
                        .build(),
                generateSessionResultsTag = { results ->
                    val recallResponse =
                        results.getTaskResponseOrNull<ChatMagicRecallTaskResponse>(
                            CHAT_REPLY_RECALL_TASK_NAME
                        )
                    // TODO: get actual content from response
                    val referenceableTtl =
                        if (recallResponse?.response?.temp?.isNotEmpty() == true) {
                            // Served for case #2, nonempty response lives longer for future
                            // reference.
                            recallSuggestionTimeoutThresholdInMinutes.minutes.inWholeMilliseconds
                        } else {
                            // Served for case #1, the empty ones lives in minutes to dedup
                            // requests.
                            recallRequestCooldownThresholdInMinutes.minutes.inWholeMilliseconds
                        }
                    SessionResultsTagProto.SessionResultsTag.newBuilder()
                        .setSearchableTtlMs(1.days.inWholeMilliseconds)
                        .setReferenceableTtlMs(referenceableTtl)
                        .build()
                },
                predicateFn = { metadata ->
                    metadata.sessionTag.inputHash == messagesHash &&
                        metadata.sessionTag.sourcePackageName == sourcePackageName
                },
            ) {
                val sessionId = it.sessionId
                // Step1, chat intent classification to decide whether to continue
                taskManager.submitTask(
                    sessionId,
                    CHAT_INTENT_CLASSIFICATION_TASK_NAME,
                    onTaskCreate = { ChatIntentClassificationRequest(formattedMessages) },
                )

                // Step2, trigger chat magic recall if applied
                taskManager.submitTask(
                    sessionId,
                    CHAT_REPLY_RECALL_TASK_NAME,
                    requiredEvents =
                        setOf(
                            SessionEventKey.SessionTaskCompleteEventKey(
                                taskName = CHAT_INTENT_CLASSIFICATION_TASK_NAME
                            )
                        ),
                    onTaskCreate = { sessionResults ->
                        val intentClassificationResult =
                            sessionResults.getTaskResponseOrNull<ChatIntentClassificationResponse>(
                                CHAT_INTENT_CLASSIFICATION_TASK_NAME
                            )
                        val detectedLanguage =
                            LanguageDetectionUtils.getSupportedLanguage(
                                supportedLanguageToThresholdMap,
                                intentClassificationResult?.languagesDetected ?: emptyList(),
                            ) ?: "en"
                        val recallSkipReason =
                            getRecallSkipReason(detectedLanguage, intentClassificationResult)
                        if (recallSkipReason != null) {
                            Log.i(
                                TAG,
                                String.format(
                                    "%s is skipped due to %s",
                                    CHAT_REPLY_RECALL_TASK_NAME.name,
                                    recallSkipReason,
                                ),
                            )
                            SkippingTaskRequest(recallSkipReason)
                        } else {
                            ChatMagicRecallTaskRequest(
                                chatMessages = formattedMessages,
                                requestTimeMs = endToEndStartTimeMs,
                                acceptableLatencyInMs = endToEndTimeoutMs,
                                detectedLanguage =
                                    detectedLanguage!!, // already checked in the skip reason
                            )
                        }
                    },
                )
            }
        return magicRecallSessionView
    }
}
