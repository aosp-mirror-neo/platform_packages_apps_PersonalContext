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

package com.android.personalcontext.app.debug

import android.provider.DeviceConfig
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_AUTOFILL_PROTOTYPE_ENABLED
import com.android.personalcontext.common.utils.Constants.DEVICE_CONFIG_NAMESPACE

@Composable
fun ChatCujScreen(viewModel: ChatCujViewModel = viewModel()) {

    var inputText by remember { mutableStateOf("") }
    val chatMRResult by viewModel.chatMRResult.collectAsState()
    val chatMAResult by viewModel.chatMAResult.collectAsState()
    val notificationResult by viewModel.notificationResult.collectAsState()
    val autofillResult by viewModel.autofillMRResult.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Enter custom query (optional)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.onChatMRClicked(inputText) }) {
            Text("Trigger Magic Recall from Chat")
        }
        chatMRResult?.let { result ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "MR result=$result")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.onChatMAClicked(inputText) }) {
            Text("Trigger Magic Action from Chat")
        }
        chatMAResult?.let { result ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "MA result=$result")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.onNotificationMRClicked(inputText) }) {
            Text("Trigger Magic Recall from Notification")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.onNotificationMAClicked(inputText) }) {
            Text("Trigger Magic Action from Notification")
        }
        notificationResult?.let { result ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Notification result=$result")
        }

        // TODO(b/496475455): replace with enableAutofillPrototype() once the flag is available
        if (
            DeviceConfig.getBoolean(
                DEVICE_CONFIG_NAMESPACE,
                DEVICE_CONFIG_AUTOFILL_PROTOTYPE_ENABLED,
                /*defaultValue=*/ false,
            )
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { viewModel.onAutofillMRClicked(inputText) }) {
                Text("Trigger Magic Recall from Autofill")
            }
            autofillResult?.let { result ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text =
                        "Autofill MR result=$result, text=${result.candidatesList.firstOrNull()?.entity?.name}"
                )
            }
        }
    }
}
