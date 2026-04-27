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

package com.android.personalcontext.autofill.candidates.chatreply

import android.content.Context
import android.util.Log
import com.android.personalcontext.autofill.candidates.CandidateProviderPrototype
import com.android.personalcontext.autofill.candidates.CandidatesResult
import com.android.personalcontext.autofill.candidates.RecallSessionDetails
import com.android.personalcontext.autofill.common.CandidateUtils
import com.android.personalcontext.autofill.common.ScenarioMatcherUtils.matchScenario
import com.android.personalcontext.autofill.proto.AutofillCandidate
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.AutofillConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig.Scenario
import com.android.personalcontext.autofill.proto.IntentClassifierResult
import com.android.personalcontext.common.task.SessionEventKey
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.task.waitUntilCompleted
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.config.magicrecall.MagicRecallConfig
import com.android.personalcontext.dagger.ApplicationContext
import com.android.personalcontext.magicrecall.shared.MagicRecallHelper.CHAT_INTENT_CLASSIFICATION_TASK_NAME
import com.android.personalcontext.magicrecall.shared.MagicRecallHelper.CHAT_REPLY_RECALL_TASK_NAME
import com.android.personalcontext.magicrecall.shared.MagicRecallHelper.createMagicRecallSessionView
import com.android.personalcontext.task.processor.chatintentclassification.ChatIntentClassificationResponse
import com.android.personalcontext.task.processor.magicrecall.ChatMagicRecallTaskResponse
import com.android.personalcontext.task.processor.magicrecall.RecallTaskDetails
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatReplyCandidateProviderPrototype
@Inject
internal constructor(
    private val taskManager: TaskManager,
    private val timeSource: TimeSource,
    private val mrConfig: MagicRecallConfig,
    @ApplicationContext private val context: Context,
) : CandidateProviderPrototype {
    override val handledConfigType: CandidateProviderConfig.ConfigCase =
        CandidateProviderConfig.ConfigCase.CHAT_REPLY_CANDIDATE_PROVIDER_CONFIG

    override fun canHandleByScenario(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
    ): Scenario? {
        // Step1, check whether the candidate is registered in the chosen config.
        val targetConfig =
            autofillConfig.candidateProviderConfigsList.firstOrNull {
                it.hasChatReplyCandidateProviderConfig()
            }

        if (targetConfig == null) {
            Log.i(TAG, "Skip $handledConfigType candidate provider as not registered in the config")
            return null
        }

        // Step2, check whether there is a matching scenario in the candidate provider config
        // that supports current target slot.
        val chatReplyConfig = targetConfig.chatReplyCandidateProviderConfig
        val matchedScenario =
            matchScenario(listOf(chatReplyConfig.chatAppScenario), request.currentTargetSlot)
        if (matchedScenario == null) {
            Log.i(TAG, "Skip $handledConfigType candidate provider as target slot not supported")
            return null
        }

        // Step3, check whether the system locale is a supported language in the candidate provider
        // config.
        val locale = context.resources.configuration.locales[0]?.language ?: ""
        if (!chatReplyConfig.supportedLanguagesList.contains(locale)) {
            Log.i(TAG, "Skip $handledConfigType candidate provider as system locale not supported")
            return null
        }

        // Step4, whether there exist convo messages.
        val conversationInfo = request.conversationInfo
        return if (!conversationInfo.hasConversationSnapshot()) {
            Log.i(
                TAG,
                "Skip $handledConfigType candidate provider as no conversation snapshot found",
            )
            null
        } else {
            if (conversationInfo.conversationSnapshot.chatMessagesCount <= 0) {
                Log.i(TAG, "Skip $handledConfigType candidate provider as no messages found")
                null
            } else {
                val shouldHandle =
                    !conversationInfo.conversationSnapshot.isLastMessageFromTheUser ||
                        (conversationInfo.conversationSnapshot.isLastMessageFromTheUser &&
                            !chatReplyConfig.ignoreLastMsgIsOutgoingRequest)
                return if (shouldHandle) {
                    matchedScenario
                } else {
                    Log.i(
                        TAG,
                        "Skip $handledConfigType candidate provider as last message is outgoing.",
                    )
                    null
                }
            }
        }
    }

    override suspend fun getCandidates(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
        supportedScenario: Scenario,
    ): CandidatesResult {
        Log.i(TAG, "GetCandidates for config $handledConfigType")
        val sessionView =
            createMagicRecallSessionView(
                clientSessionId = request.requestId,
                sourcePackageName = request.currentTargetSlot.packageName,
                messages = request.conversationInfo.conversationSnapshot.chatMessagesList,
                endToEndStartTimeMs = request.autofillRequestTimestampMs,
                mrConfig,
                timeSource,
                taskManager,
            )

        val sessionId = sessionView.sessionId
        val clientSessionId = sessionView.sessionMetadata.sessionTag.clientSessionId

        val sessionResults = sessionView.waitUntilCompleted()
        val intentClassificationResult =
            sessionResults.getTaskResponseOrNull<ChatIntentClassificationResponse>(
                CHAT_INTENT_CLASSIFICATION_TASK_NAME
            )
        Log.i(TAG, "intentClassificationResult=$intentClassificationResult")

        val (chatRecallResponse, chatRecallErrorCode) =
            sessionResults.getTaskResponseAndCodeOrNull<ChatMagicRecallTaskResponse>(
                CHAT_REPLY_RECALL_TASK_NAME
            ) ?: Pair(null, null)
        Log.i(TAG, "chatRecallResponse=$chatRecallResponse")

        val (candidatesList: List<AutofillCandidate>, recallTaskDetails: RecallTaskDetails) =
            when {
                chatRecallResponse == null || chatRecallResponse.response.temp.isNullOrEmpty() ->
                    Pair(emptyList(), RecallTaskDetails())
                else ->
                    Pair(
                        CandidateUtils.convertRecallResultToCandidates(
                            chatRecallResponse.response,
                            request,
                            clientSessionId,
                            timeSource,
                        ),
                        chatRecallResponse.recallTaskDetails,
                    )
            }

        Log.i(
            TAG,
            String.format(
                "Return %d candidates with RecallTaskDetails: %s",
                candidatesList.size,
                recallTaskDetails,
            ),
        )
        return CandidatesResult(
            candidatesList,
            RecallSessionDetails(sessionId, clientSessionId, recallTaskDetails),
            intentClassificationResult.toIntentClassifierResult(),
        )
    }

    fun ChatIntentClassificationResponse?.toIntentClassifierResult(): IntentClassifierResult =
        when {
            this?.isNotSafe == true -> IntentClassifierResult.RESULT_REQUEST_NOT_SAFE
            this?.shouldTriggerMagicRecall == true -> IntentClassifierResult.RESULT_HAS_QUERY_INTENT
            this?.shouldTriggerMagicRecall == false -> IntentClassifierResult.RESULT_NO_QUERY_INTENT
            else -> IntentClassifierResult.RESULT_UNSPECIFIED
        }

    private companion object {
        const val TAG = "ChatReplyCandidateProviderPrototype"
        val CHAT_INTENT_CLASSIFICATION_TASK_COMPLETE_EVENT_KEY:
            SessionEventKey.SessionTaskCompleteEventKey =
            SessionEventKey.SessionTaskCompleteEventKey(
                taskName = CHAT_INTENT_CLASSIFICATION_TASK_NAME
            )
    }
}
