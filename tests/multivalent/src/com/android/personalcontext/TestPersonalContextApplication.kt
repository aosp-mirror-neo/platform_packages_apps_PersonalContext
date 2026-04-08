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

package com.android.personalcontext

import android.util.Log

class TestPersonalContextApplication : PersonalContextApplication() {

    private var _applicationComponent: ApplicationComponent? = null

    override val applicationComponent: ApplicationComponent
        get() =
            _applicationComponent
                ?: error(
                    "Dagger component not initialized. Call initDaggerComponent() in your test setUp()."
                )

    fun initDaggerComponent(component: ApplicationComponent) {
        _applicationComponent = component
        applicationComponent.inject(this)
    }

    override fun onCreate() {
        // We DO NOT initialize the Dagger component here anymore.
        // Tests must call initDaggerComponent(mutatedComponentBuilder().create(this)) in @Before
        Log.i(TAG, "onCreate: SKIPPING automatic model download. Waiting for test to init Dagger.")
    }

    private companion object {
        const val TAG = "TestPCApplication"
    }
}
