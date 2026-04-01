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

import com.android.personalcontext.storage.config.DataSource
import java.time.Duration

/**
 * Annotator workflow agent, include following steps:
 * 1. Sync between L0 (raw) data and L1 memory, calculate snapshot diffs, delete outdated L1s.
 * 2. Check MG eligibility
 * 3. Calculate MG priority, dispatch memory generation tasks.
 */
interface AnnotatorAgent {

    /**
     * Run annotator workflow for all.
     *
     * It is supposed to be triggered by Periodic Worker, including a full annotation workflow:
     * DataSyncer -> Priority Calculation -> Enqueue MGs.
     *
     * @param ttl the TTL of the annotator workflow.
     * @param source the triggering source of the annotator workflow.
     * @param dataSources the data sources to be processed in the annotator workflow if eligible. If
     *   null, process all eligible data sources.
     */
    suspend fun runForAll(
        ttl: Duration,
        source: AnnotatorTriggeringSource,
        dataSources: List<DataSource>? = null,
    )

    /**
     * Run annotator workflow triggered by Observer.
     *
     * Only triggers DataSyncer by Observer.
     */
    suspend fun runForObserver(ttl: Duration)

    /**
     * Get latest snapshot diff between (L0, L1) document for all supported data sources. This is
     * read-only and exposed for debug UI.
     */
    suspend fun getDocumentDiff(): List<DocumentSnapshotDiff>
}
