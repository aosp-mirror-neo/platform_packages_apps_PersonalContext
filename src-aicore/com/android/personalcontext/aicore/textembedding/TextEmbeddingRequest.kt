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

/**
 * The request for the [TextEmbedder] API.
 *
 * @property messages a list of [TextEmbeddingMessage].
 * @property overrideRequestKind to override the server-configured value.
 */
@SafeParcelable.Class(creator = "TextEmbeddingRequestParcelableCreator")
data class TextEmbeddingRequest
@SafeParcelable.Constructor
constructor(
    @field:SafeParcelable.Field(id = 1, getter = "getMessages")
    @param:SafeParcelable.Param(id = 1)
    val messages: List<TextEmbeddingMessage>,
    @field:SafeParcelable.Field(id = 2, getter = "getOverrideRequestKind")
    @param:SafeParcelable.Param(id = 2)
    val overrideRequestKind: @OverrideRequestKind Int,
) : AbstractSafeParcelable() {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        TextEmbeddingRequestParcelableCreator.writeToParcel(this, dest, flags)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TextEmbeddingRequest> =
            TextEmbeddingRequestParcelableCreator()
    }
}
