/*
 * Copyright (C) 2025 The Android Open Source Project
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

import android.service.personalcontext.hint.ContentCaptureConversationEvent
import android.service.personalcontext.hint.ContentCaptureConversationHint
import android.service.personalcontext.hint.HintFilter
import android.service.personalcontext.hint.HintFilter.FILTER_TYPE_REQUIRED
import android.service.personalcontext.hint.PublishedContextHint
import android.service.personalcontext.insight.BundleInsight
import android.service.personalcontext.insight.ContextInsight
import android.service.personalcontext.understander.ContextUnderstanderService
import android.util.Log
import com.android.personalcontext.PersonalContextApplication
import com.android.personalcontext.dagger.BackgroundExecutor
import com.android.personalcontext.requesthandler.ChatMagicActionsRequestHandler
import com.android.personalcontext.requesthandler.ChatMagicRecallRequestHandler
import com.android.personalcontext.shared.proto.ChatDataProto.ChatMessage
import com.android.personalcontext.understander.helper.ChatMessageConverter
import com.android.personalcontext.understander.helper.InsightCollectionUtils.toInsightCollectionOrNull
import java.util.concurrent.Executor
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

class ChatUnderstanderService : ContextUnderstanderService() {

    @Inject lateinit var magicRecallHandler: ChatMagicRecallRequestHandler

    @Inject lateinit var magicActionHandler: ChatMagicActionsRequestHandler

    @Inject @BackgroundExecutor lateinit var bgExecutor: Executor

    override fun onCreate() {
        super.onCreate()
        (application as PersonalContextApplication).applicationComponent.inject(this)
        setExecutor(bgExecutor)
    }

    override fun onInitializeFilter(): HintFilter {
        return HintFilter.Builder()
            .addHintType(ContentCaptureConversationHint::class.java, FILTER_TYPE_REQUIRED)
            .build()
    }

    override fun onUnderstand(hints: List<PublishedContextHint>): List<ContextInsight> {
        Log.i(TAG, "onUnderstand: ${hints.size}")

        val hint = hints.firstOrNull() ?: return emptyList()
        val conversationHint = hint.contextHint as ContentCaptureConversationHint
        val conversationEvent = conversationHint.conversationEvent
        Log.i(TAG, "conversationEvent=$conversationEvent")

        if (conversationEvent is ContentCaptureConversationEvent.ConversationExitEvent) {
            Log.i(TAG, "Handle ConversationExitEvent")
            val exitInsight = listOf(BundleInsight.Builder().addOriginHint(hint).build())
            val insightCollection = exitInsight.toInsightCollectionOrNull()
            return listOfNotNull(insightCollection)
        }

        if (conversationEvent !is ContentCaptureConversationEvent.ConversationUpdateEvent) {
            Log.i(TAG, "Unsupported event type")
            return emptyList()
        }

        // chatMessages is the only field we handled in a conversationData for now
        val conversationData = conversationEvent.conversationData
        val chatMessagesProtoList = mutableListOf<ChatMessage>()
        for (chatMessage in conversationData.chatMessages) {
            val chatMessageProto = ChatMessageConverter.toMessage(chatMessage)
            chatMessagesProtoList.add(chatMessageProto)
        }

        val outputInsights = runBlocking {
            // MR
            val mrInsights =
                magicRecallHandler.handleRequest(chatMessagesProtoList)?.toDisplayInsights(hint)
                    ?: emptyList()

            // MA
            val maInsights =
                magicActionHandler
                    .handleRequest(chatMessagesProtoList)
                    ?.toActionableInsights(this@ChatUnderstanderService, hint) ?: emptyList()

            mrInsights + maInsights
        }

        Log.i(TAG, "Posting insights to understood: ${outputInsights.size} $outputInsights")
        val insightCollection = outputInsights.toInsightCollectionOrNull()
        return listOfNotNull(insightCollection)
    }

    private companion object {
        const val TAG = "ChatUnderstanderService"
    }
}
