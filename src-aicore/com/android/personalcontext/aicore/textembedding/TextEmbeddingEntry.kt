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
package com.android.personalcontext.aicore.textembedding

import android.os.Parcel
import android.os.Parcelable
import com.android.personalcontext.safeparcel.AbstractSafeParcelable
import com.android.personalcontext.safeparcel.SafeParcelable

/** Text embedding entry (possible one of many) for a [TextEmbeddingResponse]. */
@SafeParcelable.Class(creator = "TextEmbeddingEntryParcelableCreator")
data class TextEmbeddingEntry
@SafeParcelable.Constructor
constructor(
    @field:SafeParcelable.Field(id = 1, getter = "getEmbedding")
    @param:SafeParcelable.Param(id = 1)
    val embedding: FloatArray
) : AbstractSafeParcelable() {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        TextEmbeddingEntryParcelableCreator.writeToParcel(this, dest, flags)
    }

    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is TextEmbeddingEntry) return false
        return embedding contentEquals other.embedding
    }

    override fun hashCode(): Int {
        return embedding.contentHashCode()
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TextEmbeddingEntry> = TextEmbeddingEntryParcelableCreator()
    }
}
