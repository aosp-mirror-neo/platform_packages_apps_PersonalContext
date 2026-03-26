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

package com.android.personalcontext.requesthandler

import android.content.Context
import android.util.Log
import com.android.personalcontext.autofill.candidates.CandidateProvider
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.AutofillCandidateResponse
import com.android.personalcontext.autofill.proto.AutofillConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.dagger.ApplicationContext
import javax.inject.Inject

class AutofillRequestHandler
@Inject
internal constructor(
    private val candidateProviders: Set<@JvmSuppressWildcards CandidateProvider>,
    @ApplicationContext private val appContext: Context,
    private val timeSource: TimeSource,
) {
    // TODO(b/484051196): add support for multiple languages (intent classifier problem?)
    // TODO(b/484051196): add attribution
    suspend fun handleRequest(request: AutofillCandidateRequest): AutofillCandidateResponse {
        // TODO(b/484051196): use real config
        val autofillConfig = generateAutofillConfig(request)

        val nonPiiRequest = request.toBuilder().clearConversationInfo().build()
        Log.i(
            TAG,
            "handleRequest $nonPiiRequest based on autofill config version ${autofillConfig.version}",
        )
        val osiHandlingStartTime = timeSource.instant().toEpochMilli()

        // Get candidate provider ranking from the config
        val candidateProviderConfigRanking: List<CandidateProviderConfig.ConfigCase> =
            autofillConfig.candidateProviderConfigsList.map { it.configCase }
        Log.i(TAG, "Candidate Provider Config Ranking: $candidateProviderConfigRanking")

        // Filter eligible providers and pick the first eligible one based on the ranking.
        val eligibleProviderToScenarioMap =
            candidateProviders
                .mapNotNull { candidateProvider ->
                    candidateProvider.canHandleByScenario(request, autofillConfig)?.let { scenario
                        ->
                        candidateProvider to scenario
                    }
                }
                .associateBy { (candidateProvider, _) -> candidateProvider.handledConfigType }
        Log.i(TAG, "All eligible candidate providers, ${eligibleProviderToScenarioMap.keys}")

        val firstEligibleProviderAndScenario =
            candidateProviderConfigRanking.firstNotNullOfOrNull { config ->
                eligibleProviderToScenarioMap[config]
            }

        if (firstEligibleProviderAndScenario == null) {
            Log.i(TAG, "No eligible registered candidate provider for the current request.")
            return AutofillCandidateResponse.newBuilder().build()
        }

        val (firstEligibleProvider, supportedScenario) = firstEligibleProviderAndScenario
        val candidatesResult =
            firstEligibleProvider.getCandidates(request, autofillConfig, supportedScenario)
        val result = candidatesResult.candidates
        val intentResult = candidatesResult.intentClassifierResult
        val osiHandlingEndTime = timeSource.instant().toEpochMilli()
        Log.i(
            TAG,
            """
                |AutofillRequestHandler Done [${osiHandlingEndTime - osiHandlingStartTime} ms] under early return is ${request.earlyReturnWithIntentClassifierResult}. Picked candidate provider
                | for ${firstEligibleProvider.handledConfigType}, which recommends ${result.size} candidates with intent classification result: $intentResult"""
                .trimMargin(),
        )

        return if (result.isEmpty()) {
            AutofillCandidateResponse.newBuilder().setIntentClassifierResult(intentResult).build()
        } else {
            AutofillCandidateResponse.newBuilder()
                .addAllCandidates(result)
                .setIntentClassifierResult(intentResult)
                .setHitCache(candidatesResult.recallSessionDetails.hitCache)
                .build()
        }
    }

    private fun generateAutofillConfig(request: AutofillCandidateRequest): AutofillConfig {
        val locale = appContext.resources.configuration.locales[0]?.language ?: "en"
        return AutofillConfig.newBuilder()
            .addCandidateProviderConfigs(
                CandidateProviderConfig.newBuilder()
                    .setChatReplyCandidateProviderConfig(
                        CandidateProviderConfig.ChatReplyCandidateProviderConfig.newBuilder()
                            .setChatAppScenario(
                                CandidateProviderConfig.Scenario.newBuilder()
                                    .setScenarioType(
                                        CandidateProviderConfig.ScenarioType
                                            .SCENARIO_TYPE_CHAT_REPLY
                                    )
                                    .addSupportedSource(request.currentTargetSlot)
                                    .build()
                            )
                            .addSupportedLanguages(locale)
                            .build()
                    )
            )
            .build()
    }

    private companion object {
        const val TAG = "AutofillRequestHandler"
    }
}
