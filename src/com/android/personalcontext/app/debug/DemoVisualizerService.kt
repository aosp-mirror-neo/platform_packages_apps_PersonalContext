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

package com.android.personalcontext.app.debug

import android.content.Context
import android.os.StrictMode
import android.service.personalcontext.RenderToken
import android.service.personalcontext.embedded.InsightSurfaceClientInfo
import android.service.personalcontext.embedded.InsightSurfaceVisualizerService
import android.service.personalcontext.hint.BundleHint
import android.service.personalcontext.insight.BundleInsight
import android.service.personalcontext.insight.ContextInsight
import android.service.personalcontext.insight.PublishedContextInsight
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import com.android.personalcontext.R
import java.util.UUID

class DemoVisualizerService constructor() : InsightSurfaceVisualizerService() {
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectBlockedBackgroundActivityLaunch()
                .penaltyLog()
                .build()
        )
    }

    override fun onClientConnected(info: InsightSurfaceClientInfo) {
        Log.d(TAG, "onClientConnected: ${info.id}")
    }

    override fun onCreateEmbeddedView(
        context: Context,
        insight: PublishedContextInsight,
        renderToken: RenderToken?,
        info: InsightSurfaceClientInfo,
    ): View? {
        Log.d(TAG, "onCreateEmbeddedView: ${info.id}")

        val cuj = cujFromInsight(insight.insight)
        Log.d(TAG, "cuj: $cuj")

        val view =
            when (cuj) {
                "valid_cuj_1" ->
                    LayoutInflater.from(context).inflate(R.layout.demo_embedded_view_1, null)
                "valid_cuj_2" ->
                    LayoutInflater.from(context).inflate(R.layout.demo_embedded_view_2, null)
                else -> null
            }

        view?.findViewById<Button>(R.id.button)?.setOnClickListener {
            Log.d(TAG, "button clicked")
            info.onReceiveInsight(insight.insight)
        }

        if (view != null) {
            viewsForClients[info.id] = view
        } else {
            viewsForClients.remove(info.id)
        }

        return view
    }

    private fun cujFromInsight(insight: ContextInsight): String? {
        if (insight !is BundleInsight) {
            return null
        }

        val hints = insight.originHints
        for (hint in hints) {
            if (hint.contextHint !is BundleHint) {
                continue
            }
            val bundleHint = hint.contextHint as BundleHint
            val dataBundle = bundleHint.dataBundle
            if (dataBundle.containsKey("embedded_cuj")) {
                return dataBundle.getString("embedded_cuj")
            }
        }
        return null
    }

    override fun onClientDisconnected(info: InsightSurfaceClientInfo) {
        Log.d(TAG, "onClientDisconnected: ${info.id}")
        viewsForClients.remove(info.id)
    }

    override fun onClientUpdated(
        oldInfo: InsightSurfaceClientInfo,
        newInfo: InsightSurfaceClientInfo,
    ): Boolean {
        Log.d(TAG, "onClientUpdated: ${newInfo.id}")
        return true
    }

    private companion object {
        const val TAG = "DemoVisualizerService"
        var viewsForClients = mutableMapOf<UUID, View>()
    }
}
