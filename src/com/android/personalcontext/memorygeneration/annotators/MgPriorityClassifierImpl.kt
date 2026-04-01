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

package com.android.personalcontext.memorygeneration.annotators

import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.config.memorygeneration.MemoryGenerationConfig
import com.android.personalcontext.search.MemoryUtils
import com.android.personalcontext.storage.l0data.ContactL0Data
import com.android.personalcontext.storage.l0data.MessageL0Data
import com.android.personalcontext.task.processor.memorygeneration.MemoryGenerationTaskUtils
import javax.inject.Inject

/** Implementation of [MgPriorityClassifier]. */
class MgPriorityClassifierImpl
@Inject
internal constructor(
    private val mgFilter: MgFilter,
    private val mgConfigReader: MemoryGenerationConfig,
) : MgPriorityClassifier {
    // priority_score = source_type_score * recency_score * boost_score
    // Currently only applies recency score.
    override suspend fun getPriority(request: MgPriorityClassifierRequest): Double? {
        if (mgFilter.checkFilterForMgTier2(request.l0DocAndL1Metadata).isExcluded) {
            return null
        }
        if (request.l0DocAndL1Metadata.l0DataList.isEmpty()) {
            return null
        }
        return BASE_PRIORITY *
            getTaskRequestROI(request) *
            getBoostScore(request) *
            getDecayRate(request) *
            getPenaltyFactor(request)
    }

    private fun getTaskRequestROI(request: MgPriorityClassifierRequest): Double {
        if (request.l0DocAndL1Metadata.l0DataList.isEmpty()) {
            return 0.0
        }
        val mgPriorityConfig = mgConfigReader.mgPriorityConfig
        // ROI = (source_type_weight / mg_cost)
        val sourceTypeScore =
            when (request.l0DocAndL1Metadata.l0DataList.first()) {
                is MessageL0Data -> {
                    if (request.l0DocAndL1Metadata.l0DataList.size > 1) {
                        mgPriorityConfig.sourceTypeWeightGroupedMessage
                    } else {
                        mgPriorityConfig.sourceTypeWeightMessage
                    }
                }
                is ContactL0Data -> mgPriorityConfig.sourceTypeWeightContact
                else -> 0.0
            }
        val mgCost = getTimeCost(request, mgPriorityConfig)
        return sourceTypeScore / mgCost
    }

    private fun getTimeCost(
        request: MgPriorityClassifierRequest,
        mgPriorityConfig: MgPriorityConfig,
    ): Double {
        return when (request.sessionType) {
            SessionType.MEMORY_GENERATION_TEXT_MESSAGE,
            SessionType.MEMORY_GENERATION_TEXT_MANUAL -> mgPriorityConfig.textBasedTimeCost
            SessionType.MEMORY_GENERATION_CONVERTER_CONTACT,
            SessionType.MEMORY_GENERATION_CONVERTER_MANUAL ->
                mgPriorityConfig.simpleConverterTimeCost

            else -> 1.0
        }
    }

    private fun getDecayRate(request: MgPriorityClassifierRequest): Double {
        val memoryTimeMs =
            MemoryGenerationTaskUtils.getTimeMsForRecencyRank(request.l0DocAndL1Metadata.l0DataList)
        // If no memory time, the L0 data is timeless, no time decay.
        if (memoryTimeMs == 0L) {
            return 1.0
        }
        val timeDiff = Math.abs(request.queryTimeMs - memoryTimeMs)
        return MemoryUtils.calculateDecay(
            timeDiff,
            mgConfigReader.mgPriorityConfig.recencyDecayConstant,
            mgConfigReader.mgPriorityConfig.recencyDecayRate,
        )
    }

    private fun getBoostScore(request: MgPriorityClassifierRequest): Double {
        return 1.0
    }

    private fun getPenaltyFactor(request: MgPriorityClassifierRequest): Double {
        val l1Metadata = request.l0DocAndL1Metadata.l1Metadata
        val annotationErrorCount = l1Metadata?.annotationFatalErrorCount ?: 0
        // If the MG error account is N, the factor would be the success rate of the N+1 try.
        // It would be nearly Count(Memory success at n+1) / Count(Memory fail at least n times)
        val mgRetryCount = 12513.0
        val mgAiCoreErrorCount = 95023.0
        val rate = mgRetryCount / (mgRetryCount + mgAiCoreErrorCount)
        val factor = Math.pow(rate, annotationErrorCount.toDouble())
        return factor
    }

    companion object {
        private const val BASE_PRIORITY = 1.0
    }
}
