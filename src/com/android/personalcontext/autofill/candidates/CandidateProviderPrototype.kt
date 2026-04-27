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

package com.android.personalcontext.autofill.candidates

import com.android.personalcontext.autofill.proto.AutofillCandidate
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.AutofillConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig.Scenario
import com.android.personalcontext.autofill.proto.IntentClassifierResult
import com.android.personalcontext.task.processor.magicrecall.RecallTaskDetails

/** Provides the potential candidates to support some scenarios of the autofill suggest. */
interface CandidateProviderPrototype {
    // The type of the CandidateProviderConfig that this candidate provider handles.
    val handledConfigType: CandidateProviderConfig.ConfigCase

    /**
     * Whether the current request can be handled by a given supported scenario of this candidate
     * provider. If yes, returns the matching scenario, otherwise returns null.
     *
     * Applied rules will be:
     * 1. whether the required candidate provider config is provided in the autofill config. Missing
     *    config means the candidate provider is currently disabled.
     * 2. whether the target source in the request can be supported by any of the scenario in the
     *    candidate provider config.
     *
     * @param request the [AutofillCandidateRequest].
     * @param autofillConfig the selected [AutofillConfig]
     * @return the supported scenario for this request.
     */
    fun canHandleByScenario(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
    ): Scenario?

    /**
     * Returns the candidates for the request
     *
     * @param request the [AutofillCandidateRequest].
     * @param autofillConfig the selected [AutofillConfig]
     * @param supportedScenario the supported scenario of this request.
     * @return [CandidatesResult], which contains the autofill candidates and also the task
     *   execution details for logging purpose.
     */
    suspend fun getCandidates(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
        supportedScenario: Scenario,
    ): CandidatesResult
}

/**
 * The result of the candidate provider.
 *
 * @param candidates the list of autofill candidates.
 * @param recallSessionDetails the details of the recall session.
 * @param intentClassifierResult the result of the intent classifier, if no intent classifier is
 *   used, this will be [IntentClassifierResult.RESULT_UNSPECIFIED].
 */
data class CandidatesResult(
    val candidates: List<AutofillCandidate>,
    val recallSessionDetails: RecallSessionDetails,
    val intentClassifierResult: IntentClassifierResult = IntentClassifierResult.RESULT_UNSPECIFIED,
)

/**
 * The details of the recall session.
 *
 * @param sessionId the session id of the recall session.
 * @param clientSessionId the client session id of the recall session.
 * @param recallTaskDetails the details of the recall task.
 * @param hitCache whether the recall task hit cache, default to false.
 */
data class RecallSessionDetails(
    val sessionId: Long,
    val clientSessionId: String,
    val recallTaskDetails: RecallTaskDetails,
    val hitCache: Boolean = false,
)
