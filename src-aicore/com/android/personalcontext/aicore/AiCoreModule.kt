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
package com.android.personalcontext.aicore

import android.app.ondeviceintelligence.OnDeviceIntelligenceManager
import android.content.Context
import com.android.personalcontext.aicore.contextclassification.ContextClassificationRequest
import com.android.personalcontext.aicore.contextclassification.ContextClassificationResponse
import com.android.personalcontext.aicore.contextclassification.ContextClassifier
import com.android.personalcontext.aicore.infoextraction.InfoExtractionRequest
import com.android.personalcontext.aicore.infoextraction.InfoExtractionResponse
import com.android.personalcontext.aicore.infoextraction.InfoExtractor
import com.android.personalcontext.aicore.intentextraction.IntentExtractionRequest
import com.android.personalcontext.aicore.intentextraction.IntentExtractionResponse
import com.android.personalcontext.aicore.intentextraction.IntentExtractor
import com.android.personalcontext.aicore.keywordextraction.KeywordExtractionRequest
import com.android.personalcontext.aicore.keywordextraction.KeywordExtractionResponse
import com.android.personalcontext.aicore.keywordextraction.KeywordExtractor
import com.android.personalcontext.aicore.prompt.GenerateContentRequest
import com.android.personalcontext.aicore.prompt.GenerateContentResponse
import com.android.personalcontext.aicore.prompt.GenerativeModel
import com.android.personalcontext.aicore.questiontoanswer.QuestionToAnswerGenerator
import com.android.personalcontext.aicore.questiontoanswer.QuestionToAnswerRequest
import com.android.personalcontext.aicore.questiontoanswer.QuestionToAnswerResponse
import com.android.personalcontext.aicore.textembedding.TextEmbedder
import com.android.personalcontext.aicore.textembedding.TextEmbeddingRequest
import com.android.personalcontext.aicore.textembedding.TextEmbeddingResponse
import com.android.personalcontext.dagger.ApplicationContext
import dagger.Module
import dagger.Provides
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlin.annotation.AnnotationRetention.RUNTIME

/** Qualifier for injecting [KeywordExtractor] for intent keyword extraction. */
@Qualifier @Retention(RUNTIME) annotation class IntentKeywordExtraction

/** Qualifier for injecting [KeywordExtractor] for memory entity extraction. */
@Qualifier @Retention(RUNTIME) annotation class MemoryEntityExtraction

/** Qualifier for injecting [ContextClassifier] for intent classification. */
@Qualifier @Retention(RUNTIME) annotation class IntentClassification

/** Qualifier for injecting [ContextClassifier] for action classification. */
@Qualifier @Retention(RUNTIME) annotation class ActionClassification

/**
 * Qualifier for injecting [IntentExtractor] for intent query generation and action param
 * extraction.
 */
@Qualifier @Retention(RUNTIME) annotation class IntentExtraction

/** Qualifier for injecting [TextEmbedder] for text embedding. */
@Qualifier @Retention(RUNTIME) annotation class TextEmbedding

/** Qualifier for injecting [ContextClassifier] for MG gating. */
@Qualifier @Retention(RUNTIME) annotation class MgGating

/** Qualifier for injecting [GenerativeModel] for prompt. */
@Qualifier @Retention(RUNTIME) annotation class Prompt

/** Qualifier for injecting [QuestionToAnswerGenerator] for mini RG. */
@Qualifier @Retention(RUNTIME) annotation class QuestionToAnswer

/** Qualifier for injecting [InfoExtractor] for MG. */
@Qualifier @Retention(RUNTIME) annotation class InfoExtraction

/** Provides singleton dependencies for aicore module. */
@Module
abstract class AiCoreModule {
    companion object {

        @ActionClassification
        @Provides
        @Singleton
        fun provideActionClassifier(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse> {
            return ContextClassifier(apiProcessor, FeatureType.ACTION_CLASSIFICATION)
        }

        @IntentClassification
        @Provides
        @Singleton
        fun provideIntentClassifier(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse> {
            return ContextClassifier(apiProcessor, FeatureType.INTENT_CLASSIFICATION)
        }

        @IntentExtraction
        @Provides
        @Singleton
        fun provideIntentExtractor(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<IntentExtractionRequest, IntentExtractionResponse> {
            return IntentExtractor(apiProcessor, FeatureType.INTENT_EXTRACTION)
        }

        @MemoryEntityExtraction
        @Provides
        @Singleton
        fun provideMemoryEntityExtractor(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<KeywordExtractionRequest, KeywordExtractionResponse> {
            return KeywordExtractor(apiProcessor, FeatureType.MEMORY_ENTITY_EXTRACTION)
        }

        @IntentKeywordExtraction
        @Provides
        @Singleton
        fun provideIntentKeywordExtractor(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<KeywordExtractionRequest, KeywordExtractionResponse> {
            return KeywordExtractor(apiProcessor, FeatureType.INTENT_KEYWORD_EXTRACTION)
        }

        @TextEmbedding
        @Provides
        @Singleton
        fun provideTextEmbedder(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<TextEmbeddingRequest, TextEmbeddingResponse> {
            return TextEmbedder(apiProcessor, FeatureType.TEXT_EMBEDDING)
        }

        @MgGating
        @Provides
        @Singleton
        fun provideMgGatingClassifier(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<ContextClassificationRequest, ContextClassificationResponse> {
            return ContextClassifier(apiProcessor, FeatureType.MG_GATING)
        }

        @Prompt
        @Provides
        @Singleton
        fun provideGenerativeModel(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<GenerateContentRequest, GenerateContentResponse> {
            return GenerativeModel(apiProcessor, FeatureType.PROMPT)
        }

        @InfoExtraction
        @Provides
        @Singleton
        fun provideInfoExtractor(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<InfoExtractionRequest, InfoExtractionResponse> {
            return InfoExtractor(apiProcessor, FeatureType.INFO_EXTRACTION)
        }

        @QuestionToAnswer
        @Provides
        @Singleton
        fun provideQuestionToAnswerGenerator(
            apiProcessor: ApiProcessor
        ): ApiEndpoint<QuestionToAnswerRequest, QuestionToAnswerResponse> {
            return QuestionToAnswerGenerator(apiProcessor, FeatureType.QUESTION_TO_ANSWER)
        }

        @Provides
        @Singleton
        fun provideOnDeviceIntelligenceManager(
            @ApplicationContext context: Context
        ): OnDeviceIntelligenceManager {
            return context.getSystemService(OnDeviceIntelligenceManager::class.java)
        }
    }
}
