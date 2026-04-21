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

package com.android.personalcontext.evaluation.impl

import android.util.Log
import com.android.personalcontext.common.utils.TimeSource
import com.android.personalcontext.dagger.BackgroundExecutor
import com.android.personalcontext.evaluation.common.EvaluationLogger
import com.android.personalcontext.evaluation.database.EvaluationLogEntity
import com.android.personalcontext.evaluation.database.EvaluationLogEntityDao
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationCuj
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationEvent
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationEventType
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationPayload
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Singleton
class EvaluationLoggerImpl
@Inject
internal constructor(
    @BackgroundExecutor private val backgroundScope: CoroutineScope,
    private val evaluationLogEntityDao: EvaluationLogEntityDao,
    private val timeSource: TimeSource,
) : EvaluationLogger {
    private val jobMap = ConcurrentHashMap<String, Job>()
    private val cujRunning = AtomicReference(false)
    private var currentCuj = EvaluationCuj.CUJ_UNKNOWN
    private var currentEvaluationId = ""
    private var cujStartTime = Instant.EPOCH

    override suspend fun startCuj(evaluationId: String, cuj: EvaluationCuj): Boolean {
        Log.i(TAG, "startCuj: $evaluationId, $cuj")
        if (cujRunning.compareAndSet(false, true)) {
            currentEvaluationId = evaluationId
            currentCuj = cuj
            cujStartTime = timeSource.instant()
            logCujStart()
            return true
        } else {
            logCujException("Can not start the cuj. There is a cuj running!", evaluationId, cuj)
            return false
        }
    }

    override fun logEvaluationEvent(evaluationEvent: EvaluationEvent) {
        Log.i(TAG, "logEvaluationEvent ${evaluationEvent.type.name}: $evaluationEvent \n")
        val noId = evaluationEvent.getEvaluationId().isEmpty()
        val noCuj = evaluationEvent.getCuj() == EvaluationCuj.CUJ_UNKNOWN
        val isCurrentCujEvent =
            (noId && noCuj) ||
                (evaluationEvent.getEvaluationId() == currentEvaluationId &&
                    evaluationEvent.getCuj() == currentCuj)

        val isFinishEvent = CUJ_FINISH_EVENT_TYPES.contains(evaluationEvent.type)

        if (!isFinishEvent && isCurrentCujEvent && cujRunning.get()) {
            logInBackground(evaluationEvent)
        } else {
            Log.w(TAG, "The evaluation event is not available for logging! : $evaluationEvent")
            return
        }
    }

    private fun logInBackground(evaluationEvent: EvaluationEvent) {
        val jobId = UUID.randomUUID().toString()
        val job =
            backgroundScope.launch {
                val logEntity = toEvaluationLogEntity(evaluationEvent)
                val unused = evaluationLogEntityDao.insert(logEntity)
            }
        job.invokeOnCompletion { jobMap.remove(jobId) }
        jobMap.put(jobId, job)
    }

    override suspend fun endCuj(payload: EvaluationPayload?) {
        Log.i(TAG, "endCuj: $currentCuj")
        finishCujLogging()
        logCujEnd(payload)
    }

    override suspend fun endCujWithException(exceptionMessage: String) {
        Log.i(TAG, "endCuj with exception: $currentCuj")
        finishCujLogging()
        logCujException(exceptionMessage)
    }

    private suspend fun finishCujLogging() {
        cujRunning.set(false)
        jobMap.values.forEach { it.join() }
    }

    private suspend fun logCujStart() {
        val event = EvaluationEvent.newBuilder().setType(EvaluationEventType.CUJ_START).build()
        Log.i(TAG, "logEvaluationEvent ${event.type.name}: $event \n")
        val unused = evaluationLogEntityDao.insert(toEvaluationLogEntity(event))
    }

    private suspend fun logCujEnd(payload: EvaluationPayload? = null) {
        val eventBuilder =
            EvaluationEvent.newBuilder()
                .setType(EvaluationEventType.CUJ_END)
                .setDurationMs(timeSource.instant().toEpochMilli() - cujStartTime.toEpochMilli())
        if (payload != null) {
            eventBuilder.setPayload(payload)
        }
        val event = eventBuilder.build()
        Log.i(TAG, "logEvaluationEvent ${event.type.name}: $event \n")
        val unused = evaluationLogEntityDao.insert(toEvaluationLogEntity(event))
    }

    private suspend fun logCujException(
        exceptionMessage: String,
        evaluationId: String? = null,
        cuj: EvaluationCuj? = null,
    ) {
        val eventBuilder = EvaluationEvent.newBuilder().setType(EvaluationEventType.CUJ_EXCEPTION)
        if (evaluationId != null) {
            eventBuilder.setEvaluationId(evaluationId)
        }
        if (cuj != null) {
            eventBuilder.setCuj(cuj)
        }
        val payload = EvaluationPayload.newBuilder().setExceptionMessage(exceptionMessage).build()
        eventBuilder.setPayload(payload)
        val event = eventBuilder.build()
        val unused = evaluationLogEntityDao.insert(toEvaluationLogEntity(event))
    }

    override suspend fun clearLog() {
        // Waiting all logging jobs to finish.
        jobMap.values.forEach { it.join() }
        // Delete all logs
        evaluationLogEntityDao.deleteAll()
    }

    private fun toEvaluationLogEntity(evaluationEvent: EvaluationEvent): EvaluationLogEntity {
        val eventBuilder = evaluationEvent.toBuilder()
        eventBuilder.setId(UUID.randomUUID().toString())
        if (eventBuilder.getEvaluationId().isEmpty()) {
            eventBuilder.setEvaluationId(currentEvaluationId)
        }
        if (eventBuilder.getCuj() == EvaluationCuj.CUJ_UNKNOWN) {
            eventBuilder.setCuj(currentCuj)
        }
        if (eventBuilder.getTimestampMs() == 0L) {
            eventBuilder.setTimestampMs(timeSource.instant().toEpochMilli())
        }
        val event = eventBuilder.build()
        return EvaluationLogEntity(
            evaluationId = event.getEvaluationId(),
            cuj = event.getCuj(),
            eventType = event.getType(),
            event = event,
        )
    }

    companion object {
        private const val TAG = "EvaluationLoggerImpl"
        val CUJ_FINISH_EVENT_TYPES: Set<EvaluationEventType> =
            setOf(EvaluationEventType.CUJ_END, EvaluationEventType.CUJ_EXCEPTION)
    }
}
