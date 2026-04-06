/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.personalcontext.requesthandler

import android.os.Trace
import android.util.Log
import com.android.personalcontext.common.task.SessionEventKey
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.common.task.SkippingReason
import com.android.personalcontext.common.task.SkippingTaskRequest
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.task.TaskName
import com.android.personalcontext.common.task.waitUntilCompleted
import com.android.personalcontext.contextmenu.proto.ContextMenuSuggestionRequest
import com.android.personalcontext.magicactions.actions.ActionData
import com.android.personalcontext.model.proto.ActionClassificationProto.ActionClassificationRequest
import com.android.personalcontext.model.proto.ActionParamExtractionProto.ActionParamExtractionRequest
import com.android.personalcontext.model.proto.common.TextSelectionProto.TextSelection
import com.android.personalcontext.systrace.SysTraceConstants
import com.android.personalcontext.task.processor.magicactions.MagicActionsRequestInput
import com.android.personalcontext.task.processor.magicactions.MagicActionsTaskRequest.MagicActionsTokenIntentTaskRequest
import com.android.personalcontext.task.processor.magicactions.MagicActionsTaskRequest.MagicActionsTokenParamsTaskRequest
import com.android.personalcontext.task.processor.magicactions.MagicActionsTaskResponse
import com.android.personalcontext.task.processor.magicactions.MagicActionsTokenParamsRequestInput
import com.android.personalcontext.task.processor.magicactions.Surface
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.currentCoroutineContext

class ContextMenuRequestHandler @Inject internal constructor(private val taskManager: TaskManager) {
    suspend fun handleRequest(
        request: ContextMenuSuggestionRequest
    ): ContextMenuSuggestionResponse {
        Trace.beginAsyncSection(
            SysTraceConstants.CONTEXT_MENU_REQUEST_HANDLING_LABEL,
            SysTraceConstants.CONTEXT_MENU_REQUEST_HANDLING_COOKIE,
        )

        val contextMenuSessionView =
            taskManager.createSession(
                ttl = 5.minutes,
                sessionType = SessionType.CONTEXT_MENU,
                coroutineContext = currentCoroutineContext(),
            )

        taskManager.submitTask(
            contextMenuSessionView.sessionId,
            CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_NAME,
            onTaskCreate = { _ ->
                MagicActionsTokenIntentTaskRequest(
                    MagicActionsRequestInput(
                        actionClassificationRequest =
                            ActionClassificationRequest.newBuilder()
                                .setTextSelectionData(request.toTextSelection())
                                .build(),
                        actionGenerationCap = MAX_MAGIC_ACTIONS_GENERATION_COUNT,
                        trampolineActivitySessionId = contextMenuSessionView.sessionId,
                        showShortTitle = true,
                        surface = Surface.CONTEXT_MENU,
                    )
                )
            },
        )

        taskManager.submitTask(
            contextMenuSessionView.sessionId,
            CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_PARAM_TASK_NAME,
            requiredEvents = setOf(CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_COMPLETE_EVENT_KEY),
            onTaskCreate = { sessionResults ->
                val actions: List<ActionData> =
                    sessionResults
                        .getTaskResponseOrNull<MagicActionsTaskResponse>(
                            CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_NAME
                        )
                        ?.getActionData() ?: emptyList()
                if (actions.isEmpty()) {
                    Log.i(TAG, "No actions generated from context menu, Skipping")
                    SkippingTaskRequest(SkippingReason.NO_INTENT)
                } else {
                    MagicActionsTokenParamsTaskRequest(
                        MagicActionsTokenParamsRequestInput(
                            actionClassificationRequest =
                                ActionClassificationRequest.newBuilder()
                                    .setTextSelectionData(request.toTextSelection())
                                    .build(),
                            actionParamExtractionRequest =
                                actions.map { action ->
                                    ActionParamExtractionRequest.newBuilder()
                                        .setActionType(action.actionType)
                                        .setTextSelectionData(request.toTextSelection())
                                        .build()
                                },
                            skipPersonalContextQueries = true,
                            surface = Surface.CONTEXT_MENU,
                        )
                    )
                }
            },
        )
        taskManager.sealSession(contextMenuSessionView.sessionId)

        // TODO: Using a Trampoline activity, we can return the INTENT task and capture the PARAM
        // task at a later time for optimization.
        val sessionResults = contextMenuSessionView.waitUntilCompleted()
        val contextMenuMagicActionsTokenParamTaskResponse =
            sessionResults.getTaskResponseOrNull<MagicActionsTaskResponse>(
                CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_PARAM_TASK_NAME
            )

        Trace.endAsyncSection(
            SysTraceConstants.CONTEXT_MENU_REQUEST_HANDLING_LABEL,
            SysTraceConstants.CONTEXT_MENU_REQUEST_HANDLING_COOKIE,
        )

        Log.d(
            TAG,
            "contextMenuMagicActionsTokenParamTaskResponse: $contextMenuMagicActionsTokenParamTaskResponse",
        )
        return ContextMenuSuggestionResponse(
            magicActionSuggestion = listOfNotNull(contextMenuMagicActionsTokenParamTaskResponse)
        )
    }

    private fun ContextMenuSuggestionRequest.toTextSelection(): TextSelection =
        TextSelection.newBuilder()
            .setTextBeforeSelection(text.substring(0, startIndex))
            .setTextSelection(text.substring(startIndex, endIndex))
            .setTextAfterSelection(text.substring(endIndex))
            .build()

    private fun MagicActionsTaskResponse.getActionData(): List<ActionData> =
        actionParsingProducerOutput.parsedActions.mapNotNull {
            if (it.actionData.remoteAction == null) return@mapNotNull null
            it.actionData
        }

    data class ContextMenuSuggestionResponse(
        val magicActionSuggestion: List<MagicActionsTaskResponse>?
    )

    private companion object {
        const val TAG = "ContextMenuRequestHandler"

        val CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_NAME =
            TaskName("ContextMenuMagicActionsTokenIntentTask")
        val CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_PARAM_TASK_NAME =
            TaskName("ContextMenuMagicActionsTokenParamTask")
        val CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_COMPLETE_EVENT_KEY =
            SessionEventKey.SessionTaskCompleteEventKey(
                taskName = CONTEXT_MENU_MAGIC_ACTIONS_TOKEN_INTENT_TASK_NAME
            )

        const val MAX_MAGIC_ACTIONS_GENERATION_COUNT = 1
    }
}
