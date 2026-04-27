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

package com.android.personalcontext.evaluation.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationCuj
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationEvent
import com.android.personalcontext.evaluation.proto.EvaluationProto.EvaluationEventType

@Entity(tableName = "evaluation_log_entity")
data class EvaluationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "evaluation_id") val evaluationId: String,
    @ColumnInfo(name = "cuj") val cuj: EvaluationCuj,
    @ColumnInfo(name = "event_type") val eventType: EvaluationEventType,
    @ColumnInfo(name = "event") val event: EvaluationEvent,
)
