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

package com.android.personalcontext.aicore.questiontoanswer

import android.os.IBinder
import android.os.Parcel
import android.os.Parcelable
import com.android.personalcontext.aicore.SafetyClassificationMode
import com.android.personalcontext.aicore.UserProperties
import com.android.personalcontext.safeparcel.AbstractSafeParcelable
import com.android.personalcontext.safeparcel.SafeParcelable

/** A request to a [QuestionToAnswerGenerator] inference. */
@SafeParcelable.Class(creator = "QuestionToAnswerRequestParcelableCreator")
data class QuestionToAnswerRequest
@SafeParcelable.Constructor
constructor(
    @field:SafeParcelable.Field(id = 1, getter = "getQuestion")
    @param:SafeParcelable.Param(id = 1)
    val question: String? = null,
    @field:SafeParcelable.Field(id = 2, getter = "getSafetyClassificationMode")
    @param:SafeParcelable.Param(id = 2)
    val safetyClassificationMode: @SafetyClassificationMode Int = SafetyClassificationMode.WARN,
    @field:SafeParcelable.Field(id = 3, getter = "getMemories")
    @param:SafeParcelable.Param(id = 3)
    val memories: String? = null,
    @field:SafeParcelable.Field(id = 4, getter = "getTaskStateChangeCallback")
    @param:SafeParcelable.Param(id = 4)
    val taskStateChangeCallback: IBinder? = null,
    @field:SafeParcelable.Field(id = 5, getter = "getPromptValues")
    @param:SafeParcelable.Param(id = 5)
    val promptValues: List<String>,
    @field:SafeParcelable.Field(id = 6, getter = "getAppendedResult")
    @param:SafeParcelable.Param(id = 6)
    val appendedResult: String? = null,
    @field:SafeParcelable.Field(id = 7, getter = "getStreamingCallback")
    @param:SafeParcelable.Param(id = 7)
    val streamingCallback: IBinder? = null,
    @field:SafeParcelable.Field(id = 8, getter = "getUserProperties")
    @param:SafeParcelable.Param(id = 8)
    val userProperties: UserProperties? = null,
) : AbstractSafeParcelable() {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        QuestionToAnswerRequestParcelableCreator.writeToParcel(this, dest, flags)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<QuestionToAnswerRequest> =
            QuestionToAnswerRequestParcelableCreator()
    }
}
