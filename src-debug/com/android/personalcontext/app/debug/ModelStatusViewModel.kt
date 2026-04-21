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

package com.android.personalcontext.app.debug

import android.app.ondeviceintelligence.FeatureDetails
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.personalcontext.aicore.ActionClassification
import com.android.personalcontext.aicore.ApiEndpoint
import com.android.personalcontext.aicore.InfoExtraction
import com.android.personalcontext.aicore.IntentClassification
import com.android.personalcontext.aicore.IntentExtraction
import com.android.personalcontext.aicore.IntentKeywordExtraction as IntentKeywordExtractionAnnotation
import com.android.personalcontext.aicore.QuestionToAnswer
import com.android.personalcontext.aicore.Status
import com.android.personalcontext.aicore.TextEmbedding
import com.android.personalcontext.aicore.contextclassification.ContextClassificationRequest
import com.android.personalcontext.aicore.contextclassification.ContextClassificationResponse
import com.android.personalcontext.aicore.infoextraction.InfoExtractionRequest
import com.android.personalcontext.aicore.infoextraction.InfoExtractionResponse
import com.android.personalcontext.aicore.intentextraction.IntentExtractionRequest
import com.android.personalcontext.aicore.intentextraction.IntentExtractionResponse
import com.android.personalcontext.aicore.keywordextraction.KeywordExtractionRequest
import com.android.personalcontext.aicore.keywordextraction.KeywordExtractionResponse
import com.android.personalcontext.aicore.questiontoanswer.QuestionToAnswerRequest
import com.android.personalcontext.aicore.questiontoanswer.QuestionToAnswerResponse
import com.android.personalcontext.aicore.textembedding.TextEmbeddingRequest
import com.android.personalcontext.aicore.textembedding.TextEmbeddingResponse
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ModelStatus(
    val name: String,
    val statusCode: @Status Int,
    val isLoading: Boolean = true,
)

class ModelStatusViewModel
@Inject
constructor(
    @IntentClassification
    private val intentClassifier:
        ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse>,
    @IntentExtraction
    private val intentExtractor: ApiEndpoint<IntentExtractionRequest, IntentExtractionResponse>,
    @IntentKeywordExtractionAnnotation
    private val keywordExtractor: ApiEndpoint<KeywordExtractionRequest, KeywordExtractionResponse>,
    @ActionClassification
    private val actionClassifier:
        ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse>,
    @TextEmbedding
    private val textEmbedder: ApiEndpoint<TextEmbeddingRequest, TextEmbeddingResponse>,
    @InfoExtraction
    private val memoryGenerationModel: ApiEndpoint<InfoExtractionRequest, InfoExtractionResponse>,
    @QuestionToAnswer
    private val miniResponseGenerationModel:
        ApiEndpoint<QuestionToAnswerRequest, QuestionToAnswerResponse>,
) : ViewModel() {

    private val modelRegistry =
        listOf(
            "Intent Classification" to intentClassifier,
            "Intent Extraction" to intentExtractor,
            "Keyword Extraction" to keywordExtractor,
            "Action Classification" to actionClassifier,
            "Text Embedding" to textEmbedder,
            "Memory Generation" to memoryGenerationModel,
            "Mini Response Generation" to miniResponseGenerationModel,
        )

    private val _statuses =
        MutableStateFlow(
            modelRegistry.map {
                ModelStatus(it.first, FeatureDetails.FEATURE_STATUS_UNAVAILABLE, isLoading = true)
            }
        )
    val statuses: StateFlow<List<ModelStatus>> = _statuses.asStateFlow()

    init {
        fetchStatus()
    }

    fun fetchStatus() {
        modelRegistry.forEach { (name, provider) ->
            viewModelScope.launch {
                try {
                    val status = provider.checkStatus()
                    updateSingleModelStatus(name, status)
                } catch (e: Exception) {
                    updateSingleModelStatus(name, FeatureDetails.FEATURE_STATUS_UNAVAILABLE)
                }
            }
        }
    }

    private fun updateSingleModelStatus(name: String, status: Int) {
        _statuses.value =
            _statuses.value.map {
                if (it.name == name) it.copy(statusCode = status, isLoading = false) else it
            }
    }
}
