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

package com.android.personalcontext.understander

import android.content.Context
import android.provider.DeviceConfig
import android.service.personalcontext.hint.AutofillInlineRequestHint
import android.service.personalcontext.hint.ContentCaptureConversationEvent
import android.service.personalcontext.hint.ContentCaptureConversationHint
import android.service.personalcontext.hint.HintFilter
import android.service.personalcontext.hint.HintFilter.FILTER_TYPE_ALLOWED
import android.service.personalcontext.hint.HintFilter.FILTER_TYPE_REQUIRED
import android.service.personalcontext.hint.PublishedContextHint
import android.service.personalcontext.hint.UserInputHint
import android.service.personalcontext.insight.ContextInsight
import android.service.personalcontext.insight.DisplayInsight
import android.service.personalcontext.insight.InsightDisplayDetails
import android.service.personalcontext.understander.ContextUnderstanderService
import android.util.Log
import com.android.personalcontext.PersonalContextApplication
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.ContentSelector
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_AUTOFILL_PROTOTYPE_ENABLED
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_NAMESPACE
import com.android.personalcontext.dagger.ApplicationContext
import com.android.personalcontext.dagger.BackgroundExecutor
import com.android.personalcontext.requesthandler.AutofillRequestHandlerPrototype
import com.android.personalcontext.shared.proto.ConversationInfo
import com.android.personalcontext.shared.proto.ConversationSnapshot
import com.android.personalcontext.understander.helper.ChatMessageConverter
import java.util.concurrent.Executor
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

// TODO(b/484051196): remove once AutofillUnderstanderService is implemented
class AutofillUnderstanderServicePrototype : ContextUnderstanderService() {

    @Inject lateinit var autofillRequestHandler: AutofillRequestHandlerPrototype
    @Inject @BackgroundExecutor lateinit var bgExecutor: Executor
    @Inject @ApplicationContext lateinit var context: Context

    override fun onCreate() {
        super.onCreate()
        (application as PersonalContextApplication).applicationComponent.inject(this)
        setExecutor(bgExecutor)
    }

    override fun onInitializeFilter(): HintFilter {
        // TODO(b/496475455): replace with enableAutofillPrototype() once the flag is available
        if (
            !DeviceConfig.getBoolean(
                DEVICE_CONFIG_NAMESPACE,
                DEVICE_CONFIG_AUTOFILL_PROTOTYPE_ENABLED,
                /*defaultValue=*/ false,
            )
        ) {
            Log.i(TAG, "AutofillUnderstanderServicePrototype disabled by DeviceConfig")
            return HintFilter.Builder()
                .addHintType(UserInputHint::class.java, FILTER_TYPE_REQUIRED)
                .build()
        }

        return HintFilter.Builder()
            .addHintType(ContentCaptureConversationHint::class.java, FILTER_TYPE_ALLOWED)
            .addHintType(AutofillInlineRequestHint::class.java, FILTER_TYPE_ALLOWED)
            .build()
    }

    override fun onUnderstand(
        hints: MutableList<PublishedContextHint>
    ): MutableList<ContextInsight> {
        Log.d(TAG, "Autofill onUnderstand: ${hints.size}")
        Log.d(TAG, "Hint types: ${hints.map {it.contextHint.javaClass.simpleName}}")
        // Extract the first hint as only one hint is sent per request
        val hint = hints.firstOrNull() ?: return mutableListOf()
        return when (hint.contextHint) {
            is ContentCaptureConversationHint -> {
                processConversationHints(hint)
                mutableListOf()
            }
            is AutofillInlineRequestHint -> {
                runBlocking {
                    return@runBlocking processAutofillHint(hint)
                }
            }
            else -> mutableListOf()
        }
    }

    // TODO: process ConversationEnterEvents
    private fun processConversationHints(publishedConversationHint: PublishedContextHint) {
        Log.i(TAG, "onUnderstand: ContentCaptureConversationHint received")
        val conversationHint =
            publishedConversationHint.contextHint as ContentCaptureConversationHint
        val conversationEvent = conversationHint.conversationEvent
        val clientEventTimestamp = conversationEvent.clientEventTimestamp.toEpochMilli()
        Log.d(
            TAG,
            "Received conversation event of type ${conversationEvent::class.simpleName} at $clientEventTimestamp",
        )
        if (clientEventTimestamp < latestConversationSnapshotInfo.conversationEnteredTimestampMs)
            return

        when (conversationEvent) {
            is ContentCaptureConversationEvent.ConversationExitEvent -> {
                latestConversationSnapshotInfo = ConversationInfo.newBuilder().build()
                return
            }
            is ContentCaptureConversationEvent.ConversationUpdateEvent -> {
                val conversationData = conversationEvent.conversationData
                val chatMessages =
                    conversationData.chatMessages.map { ChatMessageConverter.toMessage(it) }
                latestConversationSnapshotInfo =
                    ConversationInfo.newBuilder()
                        .setConversationSnapshot(
                            ConversationSnapshot.newBuilder()
                                .setIsLastMessageFromTheUser(
                                    chatMessages.lastOrNull()?.isOutgoingMessage ?: false
                                )
                                .addAllChatMessages(chatMessages)
                                .setComponentName(conversationData.componentName.flattenToString())
                                .build()
                        )
                        .setConversationEnteredTimestampMs(
                            conversationEvent.clientEventTimestamp.toEpochMilli()
                        )
                        .build()
            }
        }
    }

    // TODO: add icon
    // TODO: add an extra hint for border rendering
    private suspend fun processAutofillHint(
        publishedAutofillHint: PublishedContextHint
    ): MutableList<ContextInsight> {
        Log.i(TAG, "onUnderstand: AutofillInlineRequestHint received")

        val autofillInlineRequestHint =
            publishedAutofillHint.contextHint as AutofillInlineRequestHint
        val autofillCandidateRequest =
            getAutofillCandidateRequest(autofillInlineRequestHint, latestConversationSnapshotInfo)
        val response = autofillRequestHandler.handleRequest(autofillCandidateRequest)

        Log.i(TAG, "onUnderstand: received ${response.candidatesCount} candidates")

        return response.candidatesList
            .map { autofillCandidate ->
                DisplayInsight.Builder(
                        InsightDisplayDetails.Builder(autofillCandidate.entity.name)
                            .setSubtitle(autofillCandidate.entity.attribution)
                            .setContentDescription(autofillCandidate.entity.attribution)
                            .build()
                    )
                    .addOriginHint(publishedAutofillHint)
                    .build()
            }
            .toMutableList()
    }

    /*
     * Gets the [AutofillCandidateRequest] from the [AutofillInlineRequestHint] and the latest
     * [ConversationInfo] from the cache. Attach the [ConversationInfo] to the request
     * if the current input box is in the same app as the latest [ConversationInfo].
     *
     * @param autofillInlineRequestHint The [AutofillInlineRequestHint] to get the request from.
     * @param latestConversationSnapshot The latest [ConversationInfo] from the cache.
     * @return The [AutofillCandidateRequest] built from the [AutofillInlineRequestHint] and the
     *   latest [ConversationInfo].
     */
    private fun getAutofillCandidateRequest(
        autofillInlineRequestHint: AutofillInlineRequestHint,
        latestConversationSnapshot: ConversationInfo,
    ): AutofillCandidateRequest {
        val toAttachConvoSnapshot =
            latestConversationSnapshot.takeIf {
                it.conversationSnapshot.componentName ==
                    autofillInlineRequestHint.activityComponent.flattenToString()
            }

        val requestBuilder =
            AutofillCandidateRequest.newBuilder()
                .setRequestId(autofillInlineRequestHint.hintId.toString())
                .setAutofillId(autofillInlineRequestHint.focusedId.toString())
                .setAutofillRequestTimestampMs(
                    autofillInlineRequestHint.requestTimestamp.toEpochMilli()
                )
                .setCurrentTargetSlot(
                    ContentSelector.newBuilder()
                        .setPackageName(autofillInlineRequestHint.activityComponent.packageName)
                        .setActivityName(autofillInlineRequestHint.activityComponent.className)
                        .build()
                )
                .setSkipPendingIntentGeneration(true)

        // Handle conditional conversation info
        toAttachConvoSnapshot?.let {
            Log.i(TAG, "Attaching conversation snapshot")
            requestBuilder.setConversationInfo(
                ConversationInfo.newBuilder()
                    .setConversationSnapshot(it.conversationSnapshot)
                    .build()
            )
        }

        return requestBuilder.build()
    }

    private companion object {
        const val TAG = "AutofillUnderstanderServicePrototype"

        var latestConversationSnapshotInfo: ConversationInfo = ConversationInfo.newBuilder().build()
    }
}
