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

import android.os.Parcel
import android.os.Parcelable
import com.android.personalcontext.safeparcel.AbstractSafeParcelable
import com.android.personalcontext.safeparcel.SafeParcelable

/** A single Answer text. */
@SafeParcelable.Class(creator = "AnswerParcelableCreator")
data class Answer
@SafeParcelable.Constructor
constructor(
    @field:SafeParcelable.Field(id = 1, getter = "getText")
    @param:SafeParcelable.Param(id = 1)
    val text: String
) : AbstractSafeParcelable() {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        AnswerParcelableCreator.writeToParcel(this, dest, flags)
    }

    companion object {
        @JvmField val CREATOR: Parcelable.Creator<Answer> = AnswerParcelableCreator()
    }
}
