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

import com.android.personalcontext.autofill.proto.AutofillCandidate
import com.android.personalcontext.autofill.proto.AutofillCandidateEntity
import com.android.personalcontext.autofill.proto.AutofillCandidateRequest
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.magicrecall.data.RecallSuggestionResult
import com.android.personalcontext.shared.proto.RecallSuggestionMetadataProto
import com.google.common.annotations.VisibleForTesting

object CandidateUtils {
    @VisibleForTesting const val CANDIDATE_DELIMITER = "<##>"

    /** Converts a [RecallSuggestionResult] into a list of [AutofillCandidate]. */
    // TODO(b/484051196): implement RecallSuggestionResult to receive full MR response
    fun convertRecallResultToCandidates(
        recallResult: RecallSuggestionResult,
        autofillCandidateRequest: AutofillCandidateRequest,
        clientSessionId: String,
        timeSource: TimeSource,
    ): List<AutofillCandidate> {
        val entity =
            AutofillCandidateEntity.newBuilder()
                .setName(recallResult.temp)
                .setType(
                    RecallSuggestionMetadataProto.SuggestionType.SUGGESTION_TYPE_TEXT.toString()
                )
                .setContainsPii(true)
                .build()
        return listOf(
            AutofillCandidate.newBuilder()
                .setId(getCandidateId(clientSessionId, entity.name))
                .setCurrentSource(autofillCandidateRequest.currentTargetSlot)
                .setEntity(entity)
                .setLatestTimestampMs(timeSource.instant().toEpochMilli())
                .build()
        )
    }

    /**
     * For Autofill, [clientSessionId] and [suggestionText] are used to generate the unique
     * candidate ID in each session in the formast of
     * <clientSessionId><CANDIDATE_DELIMITER><suggestionText>. Note that CandidateId is different
     * across the sessions, even for the same suggestion from the same document.
     */
    fun getCandidateId(clientSessionId: String, suggestionText: String): String =
        clientSessionId + CANDIDATE_DELIMITER + suggestionText
}
