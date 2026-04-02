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

package com.android.personalcontext.evaluation.dagger

import android.app.Application
import com.android.personalcontext.ApplicationComponent
import com.android.personalcontext.aicore.AiCoreModule
import com.android.personalcontext.autofill.candidates.chatreply.ChatReplyCandidateProviderModule
import com.android.personalcontext.common.document.DocumentManagerModule
import com.android.personalcontext.common.producer.ProducerCacheManagerModule
import com.android.personalcontext.common.rag.agent.DocumentRetrieverModule
import com.android.personalcontext.common.rag.agent.EventProcessorModule
import com.android.personalcontext.common.rag.storage.appsearch.AppSearchGlobalSearchSessionModule
import com.android.personalcontext.common.rag.storage.appsearch.AppsearchStorageAdapterModule
import com.android.personalcontext.common.task.TaskManagerModule
import com.android.personalcontext.common.utils.CommonUtilsModule
import com.android.personalcontext.common.utils.GenericDatetimeHelperModule
import com.android.personalcontext.common.uuidgenerator.UuidGeneratorModule
import com.android.personalcontext.config.OsiConfigModule
import com.android.personalcontext.dagger.PersonalContextModule
import com.android.personalcontext.eligibility.dagger.EligibilityModule
import com.android.personalcontext.environment.buildtype.BuildTypeDevModule
import com.android.personalcontext.evaluation.database.EvaluationDatabaseModule
import com.android.personalcontext.evaluation.impl.EvaluationAgentModule
import com.android.personalcontext.evaluation.impl.EvaluationLoggerModule
import com.android.personalcontext.evaluation.impl.EvaluationReceiver
import com.android.personalcontext.memorygeneration.annotators.AnnotatorAgentModule
import com.android.personalcontext.memorygeneration.annotators.MgPriorityClassifierModule
import com.android.personalcontext.memorygeneration.annotators.syncer.DataSyncerModule
import com.android.personalcontext.memorygeneration.annotators.syncer.MessageGrouperModule
import com.android.personalcontext.model.service.OsiModelServiceModule
import com.android.personalcontext.search.SearchAgentModule
import com.android.personalcontext.search.magicaction.MagicActionRetrievalAgentModule
import com.android.personalcontext.search.magicrecall.MagicRecallRetrievalFlowModule
import com.android.personalcontext.shared.PreloadModelsRequestsProviderModule
import com.android.personalcontext.storage.appsearch.CommonAppSearchModule
import com.android.personalcontext.storage.appsearch.DocumentRegistrationModule
import com.android.personalcontext.storage.config.L0DataConfigModule
import com.android.personalcontext.task.LifecycleObserverModule
import com.android.personalcontext.task.cache.CacheConverterProviderModule
import com.android.personalcontext.task.cache.producercacheprovider.ProducerCacheModule
import com.android.personalcontext.task.config.SessionConfigModule
import com.android.personalcontext.task.database.TaskDatabaseModule
import com.android.personalcontext.task.document.DocumentManagerModule as TaskDocumentManagerModule
import com.android.personalcontext.task.logger.TaskLogDispatcherModule
import com.android.personalcontext.task.processor.factory.ProdProcessorFactoryModule
import com.android.personalcontext.task.processor.memorygeneration.entitymappers.AceDocumentMapperModule
import com.android.personalcontext.task.producer.magicactions.ProducerModule as MagicActionsProducerModule
import com.android.personalcontext.task.producer.memorygeneration.ProducerModule as MemoryGenerationProducerModule
import com.android.personalcontext.task.producer.model.ProducerModule as ModelProducerModule
import com.android.personalcontext.task.producer.rag.ProducerModule as RagProducerModule
import com.android.personalcontext.task.producer.retrieval.ProducerModule as RetrievalProducerModule
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules =
        [
            AceDocumentMapperModule::class,
            AiCoreModule::class,
            AnnotatorAgentModule::class,
            AppSearchGlobalSearchSessionModule::class,
            AppsearchStorageAdapterModule::class,
            BuildTypeDevModule::class,
            CacheConverterProviderModule::class,
            ChatReplyCandidateProviderModule::class,
            CommonAppSearchModule::class,
            CommonUtilsModule::class,
            DataSyncerModule::class,
            DocumentManagerModule::class,
            DocumentRegistrationModule::class,
            DocumentRetrieverModule::class,
            EligibilityModule::class,
            EvaluationAgentModule::class,
            EvaluationDatabaseModule::class,
            EvaluationLoggerModule::class,
            EventProcessorModule::class,
            GenericDatetimeHelperModule::class,
            L0DataConfigModule::class,
            LifecycleObserverModule::class,
            MagicActionRetrievalAgentModule::class,
            MagicActionsProducerModule::class,
            MagicRecallRetrievalFlowModule::class,
            MemoryGenerationProducerModule::class,
            MessageGrouperModule::class,
            MgPriorityClassifierModule::class,
            ModelProducerModule::class,
            OsiConfigModule::class,
            OsiModelServiceModule::class,
            PersonalContextModule::class,
            PreloadModelsRequestsProviderModule::class,
            ProdProcessorFactoryModule::class,
            ProducerCacheManagerModule::class,
            ProducerCacheModule::class,
            RagProducerModule::class,
            RetrievalProducerModule::class,
            SearchAgentModule::class,
            SessionConfigModule::class,
            TaskDatabaseModule::class,
            TaskDocumentManagerModule::class,
            TaskLogDispatcherModule::class,
            TaskManagerModule::class,
            UuidGeneratorModule::class,
        ]
)
interface EvaluationComponent : ApplicationComponent {
    @Component.Factory
    interface Factory {
        fun create(@BindsInstance application: Application): EvaluationComponent
    }

    fun inject(receiver: EvaluationReceiver)
}
