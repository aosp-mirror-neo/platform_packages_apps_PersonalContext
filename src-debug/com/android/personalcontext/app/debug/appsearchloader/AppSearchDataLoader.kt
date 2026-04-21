/*
 * Copyright 2026 The Android Open Source Project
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

package com.android.personalcontext.app.debug.appsearchloader

import android.app.appsearch.AppSearchBatchResult
import android.app.appsearch.AppSearchManager
import android.app.appsearch.AppSearchResult
import android.app.appsearch.AppSearchSchema
import android.app.appsearch.AppSearchSession
import android.app.appsearch.GenericDocument
import android.app.appsearch.PutDocumentsRequest
import android.app.appsearch.SearchSpec
import android.app.appsearch.SetSchemaRequest
import android.app.appsearch.SetSchemaResponse
import android.content.Context
import android.util.Log
import com.google.android.icing.proto.DocumentProto
import com.google.android.icing.proto.PutDocumentRequest
import com.google.android.icing.proto.SchemaProto
import com.google.protobuf.ExtensionRegistryLite
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine

/**  */
object AppSearchDataLoader {
    var session: AppSearchSession? = null
    var schema: SchemaProto? = null

    const val TAG = "AppSearchDataLoader"

    fun loadSchema(context: Context, databaseName: String, schemaFile: File, executor: Executor) {
        createSession(context, databaseName, executor)
        val localSchema = AppSearchDataLoader.parseSchema(schemaFile)
        if (session == null) {
            throw RuntimeException("SetSchema was not successfully called!")
        }
        AppSearchDataLoader.setSchema(localSchema, session!!, executor)
        schema = localSchema
    }

    fun loadDocuments(documentFile: File, executor: Executor) {
        val localSchema = schema
        if (localSchema == null || session == null) {
            throw RuntimeException("SetSchema was not successfully called!")
        }
        val schemaCache: SchemaCache = AppSearchDataLoader.createSchemaCache(localSchema)
        AppSearchDataLoader.loadDocuments(documentFile, schemaCache, session!!, executor)
    }

    fun removeDocuments(
        queryExpression: String,
        context: Context,
        databaseName: String,
        executor: Executor,
    ) {
        createSession(context, databaseName, executor)
        if (session == null) {
            throw RuntimeException("Session not created!")
        }
        AppSearchDataLoader.removeDocuments(queryExpression, session!!, executor)
    }

    private fun createSession(context: Context, databaseName: String, executor: Executor) {
        val searchContext: AppSearchManager.SearchContext =
            AppSearchManager.SearchContext.Builder(databaseName).build()
        val manager: AppSearchManager? = context.getSystemService(AppSearchManager::class.java)
        if (manager == null) {
            throw RuntimeException("AppSearchManager is null!")
        }
        try {
            runBlocking { session = createSessionAwait(searchContext, manager, executor) }
        } catch (e: Exception) {
            throw java.lang.RuntimeException(e)
        }
    }

    private suspend fun createSessionAwait(
        searchContext: AppSearchManager.SearchContext,
        manager: AppSearchManager,
        executor: Executor,
    ): AppSearchSession {
        return suspendCancellableCoroutine { continuation ->
            manager.createSearchSession(searchContext, executor) { result ->
                val resultValue = result.resultValue
                if (result.isSuccess && resultValue != null) {
                    continuation.resume(resultValue)
                } else {
                    continuation.resumeWithException(RuntimeException(result.errorMessage))
                }
            }
        }
    }

    private fun setSchema(schema: SchemaProto, session: AppSearchSession, executor: Executor) {
        val request: SetSchemaRequest = AppSearchDataLoader.convertSchema(schema)
        try {
            val response: SetSchemaResponse = runBlocking {
                setSchemaAwait(request, session, executor)
            }
            Log.i(TAG, "SetSchema with response: $response")
        } catch (e: Exception) {
            throw java.lang.RuntimeException(e)
        }
    }

    private suspend fun setSchemaAwait(
        request: SetSchemaRequest,
        session: AppSearchSession,
        executor: Executor,
    ): SetSchemaResponse {
        return suspendCancellableCoroutine { continuation ->
            session.setSchema(request, executor, executor) { result ->
                val resultValue = result.resultValue
                if (result.isSuccess && resultValue != null) {
                    continuation.resume(resultValue)
                } else {
                    continuation.resumeWithException(RuntimeException(result.errorMessage))
                }
            }
        }
    }

    private fun createSchemaCache(schema: SchemaProto): SchemaCache {
        val schemaCache: SchemaCache = SchemaCache()
        for (schemaType in schema.getTypesList()) {
            schemaCache.addToSchemaMap(/* prefix= */ "", schemaType)
        }
        return schemaCache
    }

    private fun loadDocuments(
        documentFile: File,
        schemaCache: SchemaCache,
        session: AppSearchSession,
        executor: Executor,
    ) {
        val documents: MutableList<DocumentProto> = AppSearchDataLoader.parseDocuments(documentFile)
        val request: PutDocumentsRequest =
            AppSearchDataLoader.convertDocuments(documents, schemaCache)
        try {
            val response: AppSearchBatchResult<String, java.lang.Void> = runBlocking {
                putAwait(request, session, executor)
            }
            Log.i(
                TAG,
                "Indexed ${request.genericDocuments.size} documents with response: $response",
            )
        } catch (e: Exception) {
            throw java.lang.RuntimeException(e)
        }
    }

    private fun removeDocuments(
        queryExpression: String,
        session: AppSearchSession,
        executor: Executor,
    ) {
        try {
            val response: AppSearchResult<java.lang.Void> = runBlocking {
                removeAwait(queryExpression, session, executor)
            }
            Log.i(TAG, "Removed documents with response: $response")
        } catch (e: Exception) {
            throw java.lang.RuntimeException(e)
        }
    }

    private suspend fun putAwait(
        request: PutDocumentsRequest,
        session: AppSearchSession,
        executor: Executor,
    ): AppSearchBatchResult<String, java.lang.Void> {
        return suspendCancellableCoroutine { continuation ->
            session.put(request, executor) { result ->
                if (result.isSuccess) {
                    continuation.resume(result)
                } else {
                    continuation.resumeWithException(RuntimeException("Put failed!"))
                }
            }
        }
    }

    private suspend fun removeAwait(
        queryExpression: String,
        session: AppSearchSession,
        executor: Executor,
    ): AppSearchResult<java.lang.Void> {
        return suspendCancellableCoroutine { continuation ->
            session.remove(queryExpression, SearchSpec.Builder().build(), executor) { result ->
                if (result.isSuccess) {
                    continuation.resume(result)
                } else {
                    continuation.resumeWithException(RuntimeException("Remove failed!"))
                }
            }
        }
    }

    private fun parseSchema(schemaFile: File): SchemaProto {
        try {
            FileInputStream(schemaFile).use { inputStream ->
                return SchemaProto.parseFrom(inputStream, ExtensionRegistryLite.getEmptyRegistry())
            }
        } catch (e: java.lang.Exception) {
            // Handle exception
            e.printStackTrace()
            return SchemaProto.getDefaultInstance()
        }
    }

    private fun parseDocuments(documentFile: File): MutableList<DocumentProto> {
        var putRequest: PutDocumentRequest
        try {
            FileInputStream(documentFile).use { inputStream ->
                putRequest =
                    PutDocumentRequest.parseFrom(
                        inputStream,
                        ExtensionRegistryLite.getEmptyRegistry(),
                    )
            }
        } catch (e: java.lang.Exception) {
            // Handle exception
            e.printStackTrace()
            putRequest = PutDocumentRequest.getDefaultInstance()
        }
        return putRequest.getDocumentsList()
    }

    private fun convertSchema(schema: SchemaProto): SetSchemaRequest {
        val appsearchSchemas: MutableList<AppSearchSchema> = java.util.ArrayList<AppSearchSchema>()
        for (schemaType in schema.getTypesList()) {
            appsearchSchemas.add(SchemaToProtoConverter.toAppSearchSchema(schemaType))
        }
        return SetSchemaRequest.Builder()
            .addSchemas(appsearchSchemas)
            .setForceOverride(true)
            .build()
    }

    private fun convertDocuments(
        documents: MutableList<DocumentProto>,
        schemaCache: SchemaCache,
    ): PutDocumentsRequest {
        val appsearchDocuments: MutableList<GenericDocument?> =
            java.util.ArrayList<GenericDocument?>()
        // prefix is not relevant here because the protos haven't had it added.
        val prefix = ""
        for (document in documents) {
            try {
                appsearchDocuments.add(
                    GenericDocumentToProtoConverter.toGenericDocument(document, prefix, schemaCache)
                )
            } catch (e: java.lang.Exception) {
                throw java.lang.RuntimeException(e)
            }
        }
        return PutDocumentsRequest.Builder().addGenericDocuments(appsearchDocuments).build()
    }
}
