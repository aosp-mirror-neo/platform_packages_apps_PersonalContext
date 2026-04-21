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

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.os.OutcomeReceiver
import android.service.personalcontext.embedded.ClientUpdateException
import android.service.personalcontext.embedded.InsightSurfaceClient
import android.service.personalcontext.embedded.InsightSurfaceClientUpdate
import android.service.personalcontext.embedded.InsightSurfaceSession
import android.service.personalcontext.embedded.InsightSurfaceSessionException
import android.service.personalcontext.hint.BundleHint
import android.service.personalcontext.insight.ContextInsight
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.SurfaceView
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun EmbeddedCujScreen() {
    val context = LocalContext.current
    val logView = remember { TextView(context) }
    val aceEmbedView = remember { AceEmbedView(context, logView) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
    ) {
        Button(onClick = { aceEmbedView.publishHint("valid_cuj_1") }) { Text("CUJ 1") }

        Button(onClick = { aceEmbedView.publishHint("valid_cuj_2") }) { Text("CUJ 2") }
        Button(onClick = { aceEmbedView.publishHint("invalid_cuj") }) { Text("Invalid CUJ") }
        Button(onClick = { aceEmbedView.updateSize(EMBEDDED_WIDTH_1, EMBEDDED_HEIGHT) }) {
            Text("Update Size: $EMBEDDED_WIDTH_1 X $EMBEDDED_HEIGHT")
        }
        Button(onClick = { aceEmbedView.updateSize(EMBEDDED_WIDTH_2, EMBEDDED_HEIGHT) }) {
            Text("Update Size: $EMBEDDED_WIDTH_2 X $EMBEDDED_HEIGHT")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.border(width = 2.dp, color = Color.Red).padding(10.dp)) {
            AndroidView(
                factory = { aceEmbedView.apply { setZOrderOnTop(true) } },
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AndroidView(factory = { logView }, modifier = Modifier.fillMaxSize())
    }
}

private class AceEmbedView : SurfaceView {
    private var client: InsightSurfaceClient? = null
    private var session: InsightSurfaceSession? = null
    private var logView: TextView? = null

    constructor(context: Context, logView: TextView) : super(context) {
        this.logView = logView
    }

    constructor(
        context: Context,
        attrs: AttributeSet,
        defStyle: Int,
    ) : super(context, attrs, defStyle) {}

    init {
        registerClient()
    }

    fun publishHint(cuj: String) {
        client?.publishHints(
            setOf(
                BundleHint.Builder()
                    .setDataBundle(Bundle().apply { putString("embedded_cuj", cuj) })
                    .build()
            )
        )
    }

    private fun registerClient() {
        client =
            InsightSurfaceClient.Builder(context)
                .setMeasureSpecs(
                    View.MeasureSpec.makeMeasureSpec(EMBEDDED_WIDTH_1, MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(EMBEDDED_HEIGHT, MeasureSpec.EXACTLY),
                )
                .addReceiver(
                    object : InsightSurfaceClient.InsightReceiver {
                        override fun onReceive(insight: ContextInsight): Boolean {
                            logMessage("received insight: $insight")
                            val builder = AlertDialog.Builder(context)
                            with(builder) {
                                setTitle("Received Insight")
                                setMessage("Received insight: $insight")
                                setPositiveButton("Yes") { dialog, _ -> dialog.cancel() }
                                setNegativeButton("No") { dialog, _ -> dialog.cancel() }
                                show()
                            }
                            return true
                        }
                    }
                )
                .build()

        client?.register(
            context.mainExecutor,
            object : InsightSurfaceClient.ClientCallback {
                override fun onSessionCreated(session: InsightSurfaceSession) {
                    logMessage("session created")
                    this@AceEmbedView.session = session

                    if (session.surfacePackage != null) {
                        this@AceEmbedView.setChildSurfacePackage(session.surfacePackage!!)
                    } else {
                        logMessage("surface package is null")
                    }

                    this@AceEmbedView.visibility = View.VISIBLE
                }

                override fun onSessionDestroyed(session: InsightSurfaceSession) {
                    logMessage("session destroyed")
                }

                override fun onSessionUpdated(session: InsightSurfaceSession) {
                    logMessage("session updated: ${session.surfacePackage}")
                }

                override fun onSizeChanged(width: Int, height: Int) {
                    logMessage("onSizeChanged: $width, $height")
                    this@AceEmbedView.layoutParams.width = width
                    this@AceEmbedView.layoutParams.height = height
                    this@AceEmbedView.requestLayout()
                }

                override fun onError(exception: InsightSurfaceSessionException) {
                    logMessage("session error: ${exception.message}")
                    this@AceEmbedView.visibility = View.GONE
                    this@AceEmbedView.session?.surfacePackage?.release()
                }
            },
        )
    }

    fun updateSize(width: Int, height: Int) {
        session?.let {
            val clientUpdate =
                InsightSurfaceClientUpdate.Builder()
                    .setMeasureSpecWidth(
                        View.MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY)
                    )
                    .setMeasureSpecHeight(
                        View.MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
                    )
                    .build()
            it.update(
                clientUpdate,
                object : OutcomeReceiver<InsightSurfaceClientUpdate, ClientUpdateException> {
                    override fun onResult(result: InsightSurfaceClientUpdate) {
                        logMessage("onResult: $result")
                    }

                    override fun onError(error: ClientUpdateException) {
                        logMessage("onError: $error")
                    }
                },
            )
        }
    }

    private fun logMessage(message: String) {
        Log.d(TAG, message)
        logView?.post { logView?.setText(TextUtils.concat(message + "\n", logView?.text)) }
    }
}

private const val TAG = "EmbeddedCujScreen"
private const val EMBEDDED_WIDTH_1 = 500
private const val EMBEDDED_WIDTH_2 = 700
private const val EMBEDDED_HEIGHT = 300
