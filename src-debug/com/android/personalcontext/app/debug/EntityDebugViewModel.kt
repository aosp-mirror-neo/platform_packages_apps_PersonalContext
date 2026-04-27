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

import android.content.Context
import android.util.Log
import androidx.appsearch.app.SearchSpec
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.personalcontext.app.debug.appsearchloader.AppSearchDataLoader
import com.android.personalcontext.common.rag.agent.DocumentRetriever
import com.android.personalcontext.common.rag.agent.RetrieveRequest
import com.android.personalcontext.common.rag.agent.retrieve.ScoredDocument
import com.android.personalcontext.common.rag.agent.retrieve.SimilarityType
import com.android.personalcontext.common.rag.agent.retrieve.search
import com.android.personalcontext.storage.L1Data
import com.android.personalcontext.storage.appsearch.AppSearchSessionProvider
import com.android.personalcontext.storage.appsearch.documents.MemoryDocument
import com.android.personalcontext.storage.appsearch.documents.MemoryEntityDocument
import com.google.common.util.concurrent.MoreExecutors
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EntityDebugViewModel
@Inject
internal constructor(
    private val appSearchSessionProvider: AppSearchSessionProvider,
    private val documentRetriever: DocumentRetriever,
) : ViewModel() {
    private val _entities = MutableStateFlow<List<String>>(emptyList())
    val entities = _entities.asStateFlow()

    // Note: If your loader uses the Platform AppSearchSession,
    // ensure types match or use the internal executor.
    val appsearchDataLoader: AppSearchDataLoader = AppSearchDataLoader

    fun readEntities(query: String = "") {
        viewModelScope.launch { readEntitiesFromAppSearch(query) }
    }

    fun readMemoryGeneratedEntities(query: String = "") {
        viewModelScope.launch {
            readEntitiesFromAppSearch(
                query,
                listOf(MemoryDocument.NAMESPACE, MemoryEntityDocument.NAMESPACE),
            )
        }
    }

    fun searchEmbeddings(query: String = "") {
        viewModelScope.launch { embeddingSearch(query) }
    }

    /** Loads schema and document data from the app's assets into AppSearch. */
    fun loadAppSearchData(context: Context) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    // Prepare temporary files from assets
                    val schemaFile = copyAssetToCache(context, "schema.binarypb")
                    val dataFile = copyAssetToCache(context, "data.binarypb")
                    val executor = MoreExecutors.directExecutor()

                    appsearchDataLoader.loadSchema(
                        context = context,
                        databaseName = TAG,
                        schemaFile = schemaFile,
                        executor = executor,
                    )
                    Log.i(TAG, "Successfully loaded AppSearch schema from assets.")
                    appsearchDataLoader.loadDocuments(dataFile, executor)
                    Log.i(TAG, "Successfully loaded AppSearch documents from assets.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load AppSearch data from assets", e)
            }
        }
    }

    /** Clears loaded data from the app's AppSearch database. */
    fun clearLoadedAppSearchData(context: Context) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val executor = MoreExecutors.directExecutor()
                    appsearchDataLoader.removeDocuments(
                        context = context,
                        databaseName = TAG,
                        queryExpression = "",
                        executor = executor,
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to clear AppSearch data", e)
            }
        }
    }

    /**
     * Helper to copy a file from the assets folder to the internal cache directory. This allows
     * file-based APIs to access bundled proto data.
     */
    private fun copyAssetToCache(context: Context, fileName: String): File {
        val cacheFile = File(context.cacheDir, fileName)
        context.assets.open(fileName).use { input ->
            cacheFile.outputStream().use { output -> input.copyTo(output) }
        }
        return cacheFile
    }

    private suspend fun readEntitiesFromAppSearch(
        query: String,
        namespaces: List<String> = emptyList(),
    ) {
        val namespaceList = namespaces + listOf("ANDROID_CONTEXT_ENGINE")
        val globalSearchSession = appSearchSessionProvider.getGlobalSearchSession()
        val searchSpec =
            SearchSpec.Builder()
                .setRankingStrategy(SearchSpec.RANKING_STRATEGY_RELEVANCE_SCORE)
                .setResultCountPerPage(100)
                .addFilterNamespaces(namespaceList)
                .build()
        val searchResults = globalSearchSession.search(query, searchSpec)
        val results = searchResults.nextPageAsync.await()
        _entities.value = results.map { it.genericDocument.toString() }
        Log.i("EntityDebugViewModel", "Found ${results?.size} entities")
        Log.i("EntityDebugViewModel", "Entities: ${results.map { it.genericDocument.toString() }}")
    }

    private suspend fun embeddingSearch(query: String) {
        if (query.isEmpty()) {
            Log.w("EntityDebugViewModel", "Embedding search query is empty")
            _entities.value = emptyList()
            return
        }
        val embedding = documentRetriever.generateQueryEmbedding(listOf(query)).first()
        if (embedding == null) {
            Log.w("EntityDebugViewModel", "Embedding is null for query: $query")
            _entities.value = emptyList()
            return
        }
        Log.i("EntityDebugViewModel", "Embedding: $embedding")
        val request =
            RetrieveRequest(
                searchRequest =
                    search(L1Data.TYPE)
                        .similarToEmbeddings(
                            embeddings = listOf(embedding),
                            similarityType = SimilarityType.DOT_PRODUCT,
                            thresholds = listOf(0.0),
                        )
                        .build(),
                refinementSteps = emptyList(),
                traceTags = emptyList(),
            )
        Log.i("EntityDebugViewModel", "RetrieveRequest: $request")
        val results: List<ScoredDocument<L1Data>> = documentRetriever.retrieve(request).documents
        Log.i("EntityDebugViewModel", "Embedding search results: $results")
        _entities.value =
            results
                .sortedByDescending { it.getEmbeddingMatchScore() }
                .map { "score: ${it.getEmbeddingMatchScore()}\n${it.document.toDebugString()}" }
    }

    companion object {
        const val TAG = "EntityDebugViewModel"
    }
}
