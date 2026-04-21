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

package com.android.personalcontext.app.debug.memorygeneration

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.personalcontext.dagger.BackgroundContext
import com.android.personalcontext.memorygeneration.annotators.AnnotatorAgent
import com.android.personalcontext.memorygeneration.annotators.AnnotatorTriggeringSource
import com.android.personalcontext.memorygeneration.annotators.DocumentSnapshotDiff
import com.android.personalcontext.storage.appsearch.L0DataReader
import com.android.personalcontext.storage.appsearch.MemoryAppSearchManager
import com.android.personalcontext.storage.config.DataSource
import java.time.Duration
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MemoryGenerationViewModel
@Inject
internal constructor(
    @BackgroundContext private val backgroundContext: CoroutineContext,
    private val l0DataReader: L0DataReader,
    private val memoryAppSearchManager: MemoryAppSearchManager,
    private val annotatorAgent: AnnotatorAgent,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MgUiState())
    val uiState: StateFlow<MgUiState> = _uiState.asStateFlow()

    private fun readL0(dataSource: DataSource) {
        viewModelScope.launch(backgroundContext) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val l0Data = l0DataReader.getAll(dataSource)
                _uiState.update {
                    it.copy(
                        l0Response = l0Data.map { item -> item.doc.toString() },
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                handleError("L0 Read Failed", e)
            }
        }
    }

    fun readL0Messages() = readL0(DataSource.MESSAGE)

    fun readL0Contacts() = readL0(DataSource.CONTACT)

    fun displayDocumentSnapshotDiffs() {
        viewModelScope.launch(backgroundContext) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                withTimeout(REFRESH_TIMEOUT) {
                    val documentSnapshotDiffs = annotatorAgent.getDocumentDiff()
                    _uiState.update {
                        it.copy(documentSnapshotDiffs = documentSnapshotDiffs, isLoading = false)
                    }
                }
            } catch (e: Exception) {
                handleError("Refresh Failed", e)
            }
        }
    }

    // TODO(samcackett@): Temporary hack until annotator is added
    private var processAllJob: Job? = null

    fun processAll(dataSources: List<DataSource>? = null) {
        processAllJob?.cancel()

        processAllJob =
            viewModelScope.launch(backgroundContext) {
                _uiState.update { it.copy(isLoading = true) }

                val result = runCatching {
                    withTimeout(60 * 1000) {
                        Log.i(TAG, "Starting annotateForAll.")
                        annotatorAgent.runForAll(
                            ttl = Duration.ofHours(5),
                            source = AnnotatorTriggeringSource.MANUAL,
                            dataSources = dataSources,
                        )
                    }
                }

                _uiState.update { it.copy(isLoading = false) }

                result
                    .onSuccess { displayDocumentSnapshotDiffs() }
                    .onFailure { e ->
                        Log.e(TAG, "Error in processAll", e)
                        _uiState.update { it.copy(errorMessage = e.message) }
                    }
            }
    }

    fun deleteAllMgData() {
        viewModelScope.launch(backgroundContext) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                withTimeout(REFRESH_TIMEOUT) {
                    memoryAppSearchManager.deleteMemoryByGenerationTag()
                    _uiState.update { it.copy(isLoading = false) }
                    displayDocumentSnapshotDiffs()
                }
            } catch (e: Exception) {
                handleError("Deleting MG data failed", e)
            }
        }
    }

    private fun handleError(prefix: String, e: Exception) {
        Log.e(TAG, prefix, e)
        _uiState.update {
            it.copy(isLoading = false, errorMessage = "$prefix: ${e.message ?: "Unknown Error"}")
        }
    }

    companion object {
        const val TAG = "MemoryGenerationViewModel"
        const val REFRESH_TIMEOUT = 30 * 1000L
    }
}

data class MgUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val l0Response: List<String> = emptyList(),
    val documentSnapshotDiffs: List<DocumentSnapshotDiff> = emptyList(),
) {
    val isIdle: Boolean = l0Response.isEmpty() && documentSnapshotDiffs.isEmpty() && !isLoading
}

internal fun MgUiState.toDocumentStatsString(): String {
    return when {
        isIdle -> "Not yet run"
        errorMessage != null -> "Error: $errorMessage"
        else -> "Fetch complete"
    }
}
