/*
 * Copyright (C) 2025 The Android Open Source Project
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
package com.android.personalcontext.aicore.contextclassification

import android.os.Parcel
import android.os.Parcelable
import com.android.personalcontext.safeparcel.AbstractSafeParcelable
import com.android.personalcontext.safeparcel.SafeParcelable

/** A single classification in a [ContextClassificationResponse]. */
@SafeParcelable.Class(creator = "ClassificationParcelableCreator")
data class Classification
@SafeParcelable.Constructor
constructor(
    @field:SafeParcelable.Field(id = 1, getter = "getLabel")
    @param:SafeParcelable.Param(id = 1)
    val label: String,
    @field:SafeParcelable.Field(id = 2, getter = "getIndex")
    @param:SafeParcelable.Param(id = 2)
    val index: Int,
    @field:SafeParcelable.Field(id = 3, getter = "getScore")
    @param:SafeParcelable.Param(id = 3)
    val score: Float,
) : AbstractSafeParcelable() {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        ClassificationParcelableCreator.writeToParcel(this, dest, flags)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Classification> = ClassificationParcelableCreator()
    }
}
