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

import android.util.Log
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.task.runOneTask
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.common.uuidgenerator.UuidGenerator
import com.android.personalcontext.config.memorygeneration.MemoryGenerationConfig
import com.android.personalcontext.memorygeneration.annotators.syncer.DataSyncer
import com.android.personalcontext.storage.config.DataSource
import com.android.personalcontext.task.processor.memorygeneration.MemoryGenerationTaskUtils
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toKotlinDuration
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout

@Singleton
class AnnotatorAgentImpl
@Inject
internal constructor(
    private val mgPriorityClassifier: MgPriorityClassifier,
    private val taskManager: TaskManager,
    private val timeSource: TimeSource,
    private val dataSyncer: DataSyncer,
    private val mgConfigReader: MemoryGenerationConfig,
    private val longIdGenerator: UuidGenerator<Long>,
) : AnnotatorAgent {
    private val mutex = Mutex()

    override suspend fun runForAll(
        ttl: Duration,
        source: AnnotatorTriggeringSource,
        dataSources: List<DataSource>?,
    ) {
        Log.i(
            TAG,
            String.format(
                "Annotator flow triggered by %s: ttl=%ss, dataSources=%s",
                source.name,
                ttl.toSeconds(),
                dataSources,
            ),
        )
        runForAllWithMutex(ttl, source, dataSources)
    }

    override suspend fun runForObserver(ttl: Duration) {
        Log.i(TAG, String.format("Annotator flow triggered by Observer: ttl=%ss", ttl.toSeconds()))

        runCatching {
            withTimeout(ttl.toKotlinDuration()) {
                if (mgConfigReader.enableObserverTrigger) {
                    val (_, statsFromSyncer) = dataSyncer.syncL0Data()
                    val annotatorStats =
                        statsFromSyncer.copy(triggeringSource = AnnotatorTriggeringSource.OBSERVER)
                    Log.i(
                        TAG,
                        String.format("End of runForObserver, annotatorStats: %s", annotatorStats),
                    )
                } else {
                    Log.i(TAG, String.format("Observer triggered annotator is disabled."))
                }
            }
        }
    }

    private suspend fun runForAllWithMutex(
        ttl: Duration,
        source: AnnotatorTriggeringSource,
        dataSources: List<DataSource>?,
    ) {
        if (mutex.isLocked) {
            Log.i(TAG, String.format("annotateForAll is already running"))
            return
        }
        return mutex.withLock { runForAllInternal(ttl, source, dataSources) }
    }

    override suspend fun getDocumentDiff(): List<DocumentSnapshotDiff> {
        Log.i(TAG, String.format("Starting getDocumentDiff"))
        return dataSyncer.computeL0DataDiff()
    }

    private suspend fun runForAllInternal(
        ttl: Duration,
        source: AnnotatorTriggeringSource,
        dataSources: List<DataSource>?,
    ) {
        val isManual = source == AnnotatorTriggeringSource.MANUAL

        val annotationId = longIdGenerator.randomUUID()
        var annotatorStats: AnnotatorStats? = null
        // Count the processed MG tasks before finished or timeout.
        runCatching {
            withTimeout(ttl.toKotlinDuration()) {
                Log.i(TAG, String.format("Starting annotateForAll."))
                val (l0DocAndL1MetadataList, statsFromSyncer) = dataSyncer.syncL0Data(dataSources)
                annotatorStats = statsFromSyncer.copy(triggeringSource = source)
                logAnnotationStarted(annotationId, annotatorStats!!)
                runMgForSnapshotDiffs(
                    l0DocAndL1MetadataList,
                    isManual,
                    requireNotNull(annotatorStats),
                )
            }
        }

        if (annotatorStats != null) {
            annotatorStats!!.runMgEndMillis = timeSource.instant().toEpochMilli()
        }

        Log.i(TAG, String.format("End of runForAllInternal, annotatorStats: %s", annotatorStats))
    }

    /**
     * Run MG for snapshot diffs.
     *
     * @param annotatorStats is used to collect the stats during the run. It will be updated in
     *   place.
     */
    private suspend fun runMgForSnapshotDiffs(
        l0DocAndL1MetadataList: List<L0DocAndL1Metadata>,
        isManual: Boolean,
        annotatorStats: AnnotatorStats,
    ) {
        val startTime = timeSource.instant().toEpochMilli()
        annotatorStats.priorityClassificationStartMillis = startTime

        val requests =
            buildMgTaskRequestsWithPriority(
                l0DocAndL1MetadataList,
                startTime,
                isManual,
                annotatorStats,
            )

        annotatorStats.priorityClassificationEndMillis = timeSource.instant().toEpochMilli()
        annotatorStats.runMgStartMillis = timeSource.instant().toEpochMilli()

        for (item in requests) {
            if (annotatorStats.skippedSessionTypesToMgCount.containsKey(item.sessionType)) {
                annotatorStats.skippedSessionTypesToMgCount.merge(item.sessionType, 1, Int::plus)
                annotatorStats.skippedSessionTypesToL0Count.merge(
                    item.sessionType,
                    item.l0DocAndL1Metadata.l0DataList.size,
                    Int::plus,
                )
                continue
            }

            Log.i(
                TAG,
                "Running MG task for: ${item.l0DocAndL1Metadata.l0DataList.firstOrNull()?.l0DataNamespace?.name}",
            )

            taskManager.runOneTask(5.minutes, item.sessionType, item.taskRequest)
        }
    }

    /**
     * Build MG task requests with priority score.
     *
     * @param annotatorStats is used to collect the stats during the run. It will be updated in
     *   place.
     */
    private suspend fun buildMgTaskRequestsWithPriority(
        l0DataToRunMg: List<L0DocAndL1Metadata>,
        requestTimeMs: Long,
        isManual: Boolean,
        annotatorStats: AnnotatorStats,
    ): List<MgPriorityClassifierRequest> {
        val requestWithPriorityPairs =
            l0DataToRunMg
                .mapNotNull {
                    val taskRequest =
                        MemoryGenerationTaskUtils.buildMgTaskRequest(
                            it.l0DataList,
                            memoryId = it.l1Metadata?.id,
                            messageGroupIsOpening = it.messageGroupIsOpening ?: false,
                        )
                    if (taskRequest == null) {
                        null
                    } else {
                        val sessionType =
                            MemoryGenerationTaskUtils.taskRequestToSessionType(
                                taskRequest,
                                isManual,
                            )
                        MgPriorityClassifierRequest(it, taskRequest, sessionType, requestTimeMs)
                    }
                }
                .map { Pair(it, mgPriorityClassifier.getPriority(it)) }

        val sortedRequestWithScores =
            requestWithPriorityPairs.filter({ it.second != null }).sortedByDescending { it.second }

        Log.i(
            TAG,
            String.format(
                "Sorted request with scores: %s",
                sortedRequestWithScores.map {
                    "${it.first.l0DocAndL1Metadata.l0DataList.map{v -> v.keyString()}}: ${it.second}"
                },
            ),
        )

        annotatorStats.tier2FilterCount =
            requestWithPriorityPairs.size - sortedRequestWithScores.size

        return sortedRequestWithScores.map { it.first }
    }

    private fun logAnnotationStarted(annotationId: Long, annotatorStats: AnnotatorStats) {
        Log.i(TAG, String.format("logAnnotationStarted AnnotatorStats: %s", annotatorStats))
    }

    private companion object {
        const val TAG = "AnnotatorAgentImpl"
    }
}
