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

package com.android.personalcontext.autofill.candidates.chatreply

import com.android.personalcontext.autofill.candidates.CandidateProvider
import com.android.personalcontext.autofill.candidates.CandidatesResult
import com.android.personalcontext.autofill.candidates.RecallSessionDetails
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.autofill.proto.AutofillConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig
import com.android.personalcontext.autofill.proto.CandidateProviderConfig.Scenario
import com.android.personalcontext.task.processor.magicrecall.RecallTaskDetails
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatReplyCandidateProvider @Inject internal constructor() : CandidateProvider {
    override val handledConfigType: CandidateProviderConfig.ConfigCase =
        CandidateProviderConfig.ConfigCase.CHAT_REPLY_CANDIDATE_PROVIDER_CONFIG

    override fun canHandleByScenario(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
    ): Scenario? = null

    override suspend fun getCandidates(
        request: AutofillCandidateRequest,
        autofillConfig: AutofillConfig,
        supportedScenario: CandidateProviderConfig.Scenario,
    ): CandidatesResult =
        CandidatesResult(listOf(), RecallSessionDetails(-1, "", RecallTaskDetails()))
}
