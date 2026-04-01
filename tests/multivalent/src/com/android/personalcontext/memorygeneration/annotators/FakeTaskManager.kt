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

import com.android.personalcontext.common.task.ResponseCode
import com.android.personalcontext.common.task.SessionEvent
import com.android.personalcontext.common.task.SessionEventKey
import com.android.personalcontext.common.task.SessionMetadata
import com.android.personalcontext.common.task.SessionResults
import com.android.personalcontext.common.task.SessionType
import com.android.personalcontext.common.task.SessionView
import com.android.personalcontext.common.task.TaskCancellationKey
import com.android.personalcontext.common.task.TaskConfig
import com.android.personalcontext.common.task.TaskEvent
import com.android.personalcontext.common.task.TaskLabel
import com.android.personalcontext.common.task.TaskManager
import com.android.personalcontext.common.task.TaskName
import com.android.personalcontext.common.task.TaskRequest
import com.android.personalcontext.common.task.TaskResponse
import com.android.personalcontext.common.task.proto.SessionResultsTagProto.SessionResultsTag
import com.android.personalcontext.common.task.proto.SessionTagProto.SessionTag
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOf

/** Fake implementation of [TaskManager] for testing. */
@Singleton
class FakeTaskManager @Inject internal constructor() : TaskManager {

    override var debugInfo: String = ""

    private val sessions: MutableMap<Long, FakeSession> = mutableMapOf()
    private val taskNames: MutableSet<TaskName> = mutableSetOf()
    private val taskRequests: MutableMap<TaskName, TaskRequest> = mutableMapOf()
    private val sessionEventProviders: MutableMap<Long, () -> Unit> = mutableMapOf()
    private val sealedSessions: MutableSet<Long> = mutableSetOf()
    private var lastCanceledLabel: TaskLabel? = null

    fun addSession(
        sessionId: Long,
        sessionType: SessionType,
        events: List<SessionEvent>,
        invokeLater: Boolean = false,
        sessionTag: SessionTag = SessionTag.getDefaultInstance(),
    ) {
        sessions[sessionId] =
            FakeSession(sessionId, sessionType, events, invokeLater, sessionTag = sessionTag)
    }

    fun getTaskRequest(taskName: TaskName): TaskRequest? = taskRequests[taskName]

    override suspend fun createSession(
        ttl: Duration,
        sessionType: SessionType,
        sessionTag: SessionTag,
        coroutineContext: CoroutineContext?,
        generateSessionResultsTag: (SessionResults) -> SessionResultsTag,
    ): SessionView {
        val session = sessions.values.firstOrNull { it.sessionType == sessionType }
        val sessionId = session?.sessionId ?: UUID.randomUUID().leastSignificantBits
        val sessionMetadata =
            getSessionMetadata(
                sessionId = sessionId,
                sessionType = sessionType,
                sessionTag = sessionTag,
            )
        if (session != null) {
            sessions[sessionId] =
                session.copy(
                    sessionTag = sessionTag,
                    sessionResultsTag =
                        generateSessionResultsTag.invoke(SessionResults(eventData = session.events)),
                )
            return SessionView(sessionId, sessionMetadata, session.events.asFlow())
        }
        sessions[sessionId] =
            FakeSession(sessionId, sessionType, emptyList(), sessionTag = sessionTag)
        return SessionView(sessionId, sessionMetadata, flowOf())
    }

    override fun submitTask(
        sessionId: Long,
        taskName: TaskName,
        taskConfig: TaskConfig?,
        requiredEvents: Set<SessionEventKey>,
        taskCancellationKey: TaskCancellationKey?,
        onTaskCreate: ((SessionResults) -> TaskRequest),
        onTaskEvent: ((TaskEvent) -> Unit),
        onTaskResponse: ((ResponseCode, TaskResponse?) -> Unit),
    ): String? {
        val session = sessions[sessionId] ?: return null
        taskRequests[taskName] = onTaskCreate(SessionResults(session.events))
        taskNames.add(taskName)

        sessionEventProviders[sessionId] = {
            session.events
                .filter {
                    it is SessionEvent.SessionTaskEvent &&
                        it.sessionTaskEventKey.taskName == taskName
                }
                .forEach { onTaskEvent((it as SessionEvent.SessionTaskEvent).taskEvent) }

            session.events
                .firstOrNull {
                    it is SessionEvent.SessionTaskCompleteEvent &&
                        it.sessionTaskCompleteEventKey.taskName == taskName
                }
                ?.let {
                    onTaskResponse(
                        (it as SessionEvent.SessionTaskCompleteEvent).responseCode,
                        it.taskResponse,
                    )
                }
        }
        if (!session.invokeLater) {
            invokeSessionEvents(sessionId)
        }

        return "fake-task-id"
    }

    fun checkTaskSubmitted(taskName: TaskName): Boolean {
        return taskName in taskNames
    }

    fun checkTaskSubmittedIsEmpty(): Boolean {
        return taskNames.isEmpty()
    }

    fun invokeSessionEvents(sessionId: Long) {
        sessionEventProviders[sessionId]?.invoke()
    }

    override fun emitSessionExternalEvent(sessionId: Long, event: TaskEvent) {}

    override fun isSessionActive(sessionId: Long): Boolean = sessions.containsKey(sessionId)

    override fun getActiveSession(sessionId: Long): SessionView? =
        SessionView(
            sessionId,
            SessionMetadata(
                sessionId,
                sessions[sessionId]?.sessionType ?: SessionType.UNKNOWN,
                sessionCreationTime = Instant.EPOCH,
                sessionTag = SessionTag.getDefaultInstance(),
            ),
            sessions[sessionId]?.events?.asFlow() ?: flowOf(),
        )

    override suspend fun cancelTasksByLabel(
        taskLabel: TaskLabel,
        cutoff: Instant,
        cancellationKey: TaskCancellationKey?,
    ) {
        lastCanceledLabel = taskLabel
    }

    override suspend fun destroySession(sessionId: Long): SessionResults {
        sessionEventProviders.remove(sessionId)
        return SessionResults(sessions.remove(sessionId)?.events ?: emptyList())
    }

    override suspend fun destroy() {
        sessionEventProviders.clear()
        sessions.clear()
    }

    override fun sealSession(sessionId: Long) {
        sealedSessions.add(sessionId)
    }

    fun isSessionSealed(sessionId: Long): Boolean = sealedSessions.contains(sessionId)

    override suspend fun referToSessionOrCreateNewSession(
        ttl: Duration,
        sessionType: SessionType,
        sessionTag: SessionTag,
        coroutineContext: CoroutineContext?,
        generateSessionResultsTag: (SessionResults) -> SessionResultsTag,
        predicateFn: (SessionMetadata) -> Boolean,
        taskSubmitFn: (SessionView) -> Unit,
    ): SessionView {
        val sessionView =
            createSession(ttl, sessionType, sessionTag, coroutineContext, generateSessionResultsTag)
        taskSubmitFn(sessionView)
        return sessionView
    }

    override suspend fun getSessionView(
        sessionType: SessionType,
        predicateFn: (SessionMetadata) -> Boolean,
    ): SessionView? {
        val session = sessions.values.firstOrNull { it.sessionType == sessionType }
        if (session != null) {
            val sessionMetadata =
                getSessionMetadata(
                    sessionId = session.sessionId,
                    sessionType = sessionType,
                    sessionTag = session.sessionTag,
                    sessionResultsTag = session.sessionResultsTag,
                )
            if (predicateFn(sessionMetadata)) {
                return SessionView(session.sessionId, sessionMetadata, session.events.asFlow())
            }
        }
        return null
    }

    private fun getSessionMetadata(
        sessionId: Long,
        sessionType: SessionType,
        sessionTag: SessionTag = SessionTag.getDefaultInstance(),
        sessionResultsTag: SessionResultsTag = SessionResultsTag.getDefaultInstance(),
    ): SessionMetadata =
        SessionMetadata(
            sessionId,
            sessionType,
            sessionCreationTime = Instant.EPOCH,
            sessionTag = sessionTag,
            sessionResultsTag = sessionResultsTag,
        )
}

data class FakeSession(
    val sessionId: Long,
    val sessionType: SessionType,
    val events: List<SessionEvent>,
    val invokeLater: Boolean = false,
    val tasks: MutableSet<TaskName> = mutableSetOf(),
    val sessionTag: SessionTag = SessionTag.getDefaultInstance(),
    val sessionResultsTag: SessionResultsTag = SessionResultsTag.getDefaultInstance(),
)
