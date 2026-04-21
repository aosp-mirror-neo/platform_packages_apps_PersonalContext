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

package com.android.personalcontext.evaluation.impl

import android.content.Context
import android.util.Base64
import android.util.Log
import com.android.personalcontext.app.debug.appsearchloader.AppSearchDataLoader
import com.android.personalcontext.dagger.ApplicationContext
import com.android.personalcontext.evaluation.common.EvaluationLogger
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationCuj
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationCujRequest
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationPayload
import com.android.personalcontext.requesthandler.ChatMagicRecallRequestHandler
import com.google.common.util.concurrent.MoreExecutors
import com.google.protobuf.ExtensionRegistryLite
import java.io.File
import javax.inject.Inject

class EvaluationAgentImpl
@Inject
internal constructor(
    private val evaluationLogger: EvaluationLogger,
    private var magicRecallHandler: ChatMagicRecallRequestHandler,
    @ApplicationContext private val context: Context,
) : EvaluationAgent {

    override suspend fun triggerCuj(
        evaluationId: String,
        cujString: String,
        cujRequestInBase64: String,
    ) {
        val cuj = EvaluationCuj.valueOf(cujString)

        val cujRequest =
            if (cujRequestInBase64.isNotEmpty()) {
                EvaluationCujRequest.parseFrom(
                    Base64.decode(cujRequestInBase64, Base64.DEFAULT),
                    ExtensionRegistryLite.getEmptyRegistry(),
                )
            } else {
                null
            }

        Log.i(TAG, "trigger cuj=${cuj.name}, evaluationId=$evaluationId, cujRequest=$cujRequest")

        val ifRequestNotNull:
            suspend (block: suspend (cujRequest: EvaluationCujRequest) -> Unit) -> Unit =
            { block ->
                if (cujRequest != null) {
                    block(cujRequest)
                } else {
                    if (evaluationLogger.startCuj(evaluationId, cuj)) {
                        evaluationLogger.endCujWithException("No request for the cuj: ${cuj.name}")
                    }
                }
            }

        when (cuj) {
            EvaluationCuj.CUJ_CHAT_MAGIC_RECALL ->
                ifRequestNotNull { runChatMagicRecall(evaluationId, it.chatMagicRecallRequest) }
            EvaluationCuj.CUJ_L1_DATA_PRELOAD ->
                ifRequestNotNull { runL1DataPreload(evaluationId, it.l1DataPreloadRequest) }
            else -> {
                throw IllegalArgumentException("Unsupported cuj: ${cuj.name}")
            }
        }
    }

    private suspend fun runChatMagicRecall(
        evaluationId: String,
        cujRequest: EvaluationCujRequest.ChatMagicRecallRequest,
    ) =
        withCujLog(evaluationId, EvaluationCuj.CUJ_CHAT_MAGIC_RECALL) {
            val response = magicRecallHandler.handleRequest(cujRequest.chatMessagesList)
            null
        }

    private suspend fun runL1DataPreload(
        evaluationId: String,
        request: EvaluationCujRequest.L1DataPreloadRequest,
    ) =
        withCujLog(evaluationId, EvaluationCuj.CUJ_L1_DATA_PRELOAD) {
            val schemaFile = File(request.schemaPath)
            val dataFile = File(request.dataPath)
            val executor = MoreExecutors.directExecutor()
            val dataLoader = AppSearchDataLoader

            dataLoader.loadSchema(context, /* databaseName= */ TAG, schemaFile, executor)
            Log.i(TAG, "Successfully loaded AppSearch schema from ${schemaFile.absolutePath}.")
            dataLoader.loadDocuments(dataFile, executor)
            Log.i(TAG, "Successfully loaded AppSearch documents from ${dataFile.absolutePath}.")
            null
        }

    private suspend fun withCujLog(
        evaluationId: String,
        cuj: EvaluationCuj,
        block: suspend () -> EvaluationPayload?,
    ) {
        if (evaluationLogger.startCuj(evaluationId, cuj)) {
            Log.i(TAG, "Evaluation CUJ started: cuj=$cuj, evaluationId=$evaluationId")
            try {
                val payload = block()
                evaluationLogger.endCuj(payload)
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Evaluation CUJ end with exception!: cuj=${cuj.name}, evaluationId=$evaluationId",
                    e,
                )
                evaluationLogger.endCujWithException(e.message ?: "Unknown exception")
                throw e
            }
            Log.i(TAG, "Evaluation CUJ end: cuj=${cuj.name}, evaluationId=$evaluationId")
        }
    }

    companion object {
        private const val TAG = "EvaluationAgentImpl"
    }
}
