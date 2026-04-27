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

package com.android.personalcontext.app.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.AutofillCandidateResponse
import com.android.personalcontext.autofill.proto.ContentSelector
import com.android.personalcontext.notification.proto.ChatNotificationMessages
import com.android.personalcontext.notification.proto.NotificationSuggestionRequest
import com.android.personalcontext.requesthandler.AutofillRequestHandlerPrototype
import com.android.personalcontext.requesthandler.ChatMagicActionsRequestHandler
import com.android.personalcontext.requesthandler.ChatMagicRecallRequestHandler
import com.android.personalcontext.requesthandler.NotificationRequestHandler
import com.android.personalcontext.requesthandler.NotificationRequestHandler.NotificationSuggestionResponse
import com.android.personalcontext.shared.proto.ChatDataProto.ChatMessage
import com.android.personalcontext.shared.proto.ConversationInfo
import com.android.personalcontext.shared.proto.ConversationSnapshot
import com.android.personalcontext.task.processor.magicactions.MagicActionsTaskResponse
import com.android.personalcontext.task.processor.magicrecall.ChatMagicRecallTaskResponse
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatCujViewModel
@Inject
constructor(
    private val magicRecallHandler: ChatMagicRecallRequestHandler,
    private val magicActionHandler: ChatMagicActionsRequestHandler,
    private val notificationHandler: NotificationRequestHandler,
    private val autofillHandler: AutofillRequestHandlerPrototype,
) : ViewModel() {

    private val _chatMRResult = MutableStateFlow<ChatMagicRecallTaskResponse?>(null)
    val chatMRResult: StateFlow<ChatMagicRecallTaskResponse?> = _chatMRResult.asStateFlow()
    private val _chatMAResult = MutableStateFlow<MagicActionsTaskResponse?>(null)
    val chatMAResult: StateFlow<MagicActionsTaskResponse?> = _chatMAResult.asStateFlow()
    private val _notificationResult = MutableStateFlow<NotificationSuggestionResponse?>(null)
    val notificationResult: StateFlow<NotificationSuggestionResponse?> =
        _notificationResult.asStateFlow()
    private val _autofillMRResult = MutableStateFlow<AutofillCandidateResponse?>(null)
    val autofillMRResult: StateFlow<AutofillCandidateResponse?> = _autofillMRResult.asStateFlow()

    fun onChatMRClicked(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val messages =
                if (query.isNotBlank()) {
                    buildCustomChatMessages(query)
                } else {
                    buildSampleMRChatMessages()
                }
            _chatMRResult.value = magicRecallHandler.handleRequest(messages)
        }
    }

    fun onChatMAClicked(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val messages =
                if (query.isNotBlank()) {
                    buildCustomChatMessages(query)
                } else {
                    buildSampleMAChatMessages()
                }
            _chatMAResult.value = magicActionHandler.handleRequest(messages)
        }
    }

    fun onNotificationMRClicked(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val notification =
                if (query.isNotBlank()) {
                    buildCustomNotificationRequest(query)
                } else {
                    buildSampleMRNotificationRequest()
                }
            _notificationResult.value = notificationHandler.handleRequest(notification)
        }
    }

    fun onNotificationMAClicked(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val notification =
                if (query.isNotBlank()) {
                    buildCustomNotificationRequest(query)
                } else {
                    buildSampleMANotificationRequest()
                }
            _notificationResult.value = notificationHandler.handleRequest(notification)
        }
    }

    fun onAutofillMRClicked(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val messages =
                if (query.isNotBlank()) {
                    buildCustomChatMessages(query)
                } else {
                    buildSampleMRChatMessages()
                }

            val request =
                AutofillCandidateRequest.newBuilder()
                    .setRequestId(AUTOFILL_REQUEST_ID)
                    .setAutofillId(AUTOFILL_ID)
                    .setAutofillRequestTimestampMs(System.currentTimeMillis())
                    .setCurrentTargetSlot(
                        ContentSelector.newBuilder()
                            .setActivityName(AUTOFILL_WHATSAPP_ACTIVITY)
                            .setPackageName(AUTOFILL_WHATSAPP_PACKAGE)
                            .build()
                    )
                    .setSkipPendingIntentGeneration(true)
                    .setConversationInfo(
                        ConversationInfo.newBuilder()
                            .setConversationSnapshot(
                                ConversationSnapshot.newBuilder()
                                    .setCaptureTimestampMs(System.currentTimeMillis())
                                    .addAllChatMessages(messages)
                                    .setIsLastMessageFromTheUser(
                                        messages.lastOrNull()?.isOutgoingMessage ?: false
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            _autofillMRResult.value = autofillHandler.handleRequest(request)
        }
    }

    private fun buildCustomChatMessages(query: String): List<ChatMessage> {
        return listOf(
            ChatMessage.newBuilder()
                .apply {
                    authorName = "Fred"
                    isOutgoingMessage = false
                    text = query
                }
                .build()
        )
    }

    private fun buildSampleMRChatMessages(): List<ChatMessage> {
        val chatMessagesList: List<ChatMessage> =
            listOf(
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Fred"
                        isOutgoingMessage = false
                        text = "How's the Paris trip planning going?"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Ted"
                        isOutgoingMessage = true
                        text = "Everything's under control. I just booked the flight."
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Fred"
                        isOutgoingMessage = false
                        text = "Awesome! Do you have the flight number handy?"
                    }
                    .build(),
            )
        return chatMessagesList
    }

    private fun buildSampleMAChatMessages(): List<ChatMessage> {
        val chatMessagesList: List<ChatMessage> =
            listOf(
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "User"
                        isOutgoingMessage = true
                        text = "Hey!!"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "User"
                        isOutgoingMessage = true
                        text = "Love to see ya today I'm at work but could do lunch?"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Christoph"
                        isOutgoingMessage = false
                        text = "Sure thing! Name your time and place"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Christoph"
                        isOutgoingMessage = false
                        text = "I think it's just gonna be you and me"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "User"
                        isOutgoingMessage = true
                        text = "Okay! How about noon at Asian bistro?"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "User"
                        isOutgoingMessage = true
                        text = "It's near Panera bread"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "User"
                        isOutgoingMessage = true
                        text = "At noon?"
                    }
                    .build(),
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Christoph"
                        isOutgoingMessage = false
                        text = "Sounds good see you there"
                    }
                    .build(),
            )
        return chatMessagesList
    }

    private fun buildCustomNotificationRequest(query: String): NotificationSuggestionRequest {
        val chatNotificationMessages =
            ChatNotificationMessages.newBuilder()
                .setSbnKey("sbnKey")
                .setPackageName("fake.package.name")
                .setPostTimeMs(System.currentTimeMillis())
                .addAllChatMessages(buildCustomChatMessages(query))
                .build()
        return NotificationSuggestionRequest.newBuilder()
            .setChatNotificationMessages(chatNotificationMessages)
            .build()
    }

    private fun buildSampleMRNotificationRequest(): NotificationSuggestionRequest {
        val chatNotificationMessages =
            ChatNotificationMessages.newBuilder()
                .setSbnKey("sbnKey")
                .setPackageName("fake.package.name")
                .setPostTimeMs(System.currentTimeMillis())
                .addAllChatMessages(buildSampleMRChatMessages())
                .build()
        return NotificationSuggestionRequest.newBuilder()
            .setChatNotificationMessages(chatNotificationMessages)
            .build()
    }

    private fun buildSampleMANotificationRequest(): NotificationSuggestionRequest {
        val chatMessagesList: List<ChatMessage> =
            listOf(
                ChatMessage.newBuilder()
                    .apply {
                        authorName = "Fred"
                        isOutgoingMessage = false
                        text = "See you at Panera Bread on Friday 11:00am"
                    }
                    .build()
            )
        val chatNotificationMessages =
            ChatNotificationMessages.newBuilder()
                .setSbnKey("sbnKey")
                .setPackageName("fake.package.name")
                .setPostTimeMs(System.currentTimeMillis())
                .addAllChatMessages(chatMessagesList)
                .build()
        return NotificationSuggestionRequest.newBuilder()
            .setChatNotificationMessages(chatNotificationMessages)
            .build()
    }

    private companion object {
        const val AUTOFILL_REQUEST_ID = "413256a9-b13c-4dcd-9b7d-1c6394da90f4"
        const val AUTOFILL_ID = "1073741824"
        const val AUTOFILL_WHATSAPP_ACTIVITY = "com.whatsapp.Conversation"
        const val AUTOFILL_WHATSAPP_PACKAGE = "com.whatsapp"
    }
}
