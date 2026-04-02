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

import com.android.personalcontext.annotators.proto.MemoryGenerationPriorityConfig
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.task.LoggableTaskRequest

/** Interface for Memory Generation priority classifier. */
interface MgPriorityClassifier {
    /**
     * Returns the memory generation priority of the given data.
     *
     * The priority is used to determine the order to run MG processors.
     *
     * @param request The request for MG priority classifier.
     * @return MG priority score. If null, this MG data should be dropped.
     */
    suspend fun getPriority(request: MgPriorityClassifierRequest): Double?
}

/** The request for memory generation priority classifier. */
data class MgPriorityClassifierRequest(
    val l0DocAndL1Metadata: L0DocAndL1Metadata,
    val taskRequest: LoggableTaskRequest,
    val sessionType: SessionType,
    val queryTimeMs: Long,
)

/** The config for memory generation priority classifier. */
data class MgPriorityConfig(
    // The constant to calculate the decay rate.
    val recencyDecayConstant: Double = 0.0,
    // The rate to calculate the decay rate.
    val recencyDecayRate: Double = 0.0,
    // The time cost for text based memory generation.
    val textBasedTimeCost: Double = 1.0,
    // The time cost for simple converter memory generation.
    val simpleConverterTimeCost: Double = 1.0,
    // The time cost for private inference memory generation.
    val legionTimeCost: Double = 1.0,
    // The time cost for screenshot memory generation.
    val screenshotTimeCost: Double = 1.0,
    // The source type weight for Email.
    val sourceTypeWeightEmail: Double = 1.0,
    // The source type weight for Message.
    val sourceTypeWeightMessage: Double = 1.0,
    // The source type weight for Grouped Message.
    val sourceTypeWeightGroupedMessage: Double = 1.0,
    // The source type weight for Keep Note.
    val sourceTypeWeightKeepNote: Double = 1.0,
    // The source type weight for Task.
    val sourceTypeWeightTask: Double = 1.0,
    // The source type weight for Calendar.
    val sourceTypeWeightCalendar: Double = 1.0,
    // The source type weight for LLM Calendar in multi-round MG.
    val sourceTypeWeightLlmCalendar: Double = 1.0,
    // The source type weight for PWM Contact.
    val sourceTypeWeightContact: Double = 1.0,
    // The source type weight for Pixel Screenshots.
    val sourceTypeWeightScreenshot: Double = 1.0,
    // The source type weight for Loam File.
    val sourceTypeWeightLoamFile: Double = 1.0,
) {
    companion object {
        fun fromProto(proto: MemoryGenerationPriorityConfig): MgPriorityConfig {
            return MgPriorityConfig(
                recencyDecayConstant = proto.recencyDecayConstant,
                recencyDecayRate = proto.recencyDecayRate,
                textBasedTimeCost = proto.textBasedTimeCost,
                simpleConverterTimeCost = proto.simpleConverterTimeCost,
                legionTimeCost = proto.legionTimeCost,
                screenshotTimeCost = proto.screenshotTimeCost,
                sourceTypeWeightEmail = proto.sourceTypeWeightEmail,
                sourceTypeWeightMessage = proto.sourceTypeWeightMessage,
                sourceTypeWeightGroupedMessage = proto.sourceTypeWeightGroupedMessage,
                sourceTypeWeightKeepNote = proto.sourceTypeWeightKeepNote,
                sourceTypeWeightCalendar = proto.sourceTypeWeightCalendar,
                sourceTypeWeightLlmCalendar = proto.sourceTypeWeightLlmCalendar,
                sourceTypeWeightContact = proto.sourceTypeWeightContact,
                sourceTypeWeightScreenshot = proto.sourceTypeWeightScreenshot,
                sourceTypeWeightTask = proto.sourceTypeWeightTask,
            )
        }
    }
}
