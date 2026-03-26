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

package com.android.personalcontext.autofill.common

import com.android.personalcontext.autofill.common.ContentSelectorUtils.matchContentSelector
import com.android.personalcontext.autofill.proto.CandidateProviderConfig.Scenario
import com.android.personalcontext.autofill.proto.ContentSelector

/** Utility class to match for a list of [Scenario]. */
object ScenarioMatcherUtils {
    /**
     * Find the matched scenario, which contains the given target slot in its supported source list
     *
     * @param scenarioList the list to be searched through, which defined in each
     *   [CandidateProviderConfig]
     * @param targetSlot the target slot from the autofill request.
     * @return the matched scenario which contains the target slot in its supported sources.
     */
    fun matchScenario(scenarioList: List<Scenario>, targetSlot: ContentSelector): Scenario? {
        return scenarioList.firstOrNull { scenario ->
            matchContentSelector(scenario.supportedSourceList, targetSlot)
        }
    }
}
