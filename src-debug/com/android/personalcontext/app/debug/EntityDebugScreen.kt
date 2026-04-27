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

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Debug screen for debugging the annotator. */
@Composable
fun EntityDebugScreen(viewModel: EntityDebugViewModel = viewModel()) {
    val entities: List<String> by viewModel.entities.collectAsStateWithLifecycle()
    val query = rememberTextFieldState()

    val context = LocalContext.current.applicationContext
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        TextField(state = query, placeholder = { Text("Search query") })
        Button(onClick = { viewModel.searchEmbeddings(query.text.toString()) }) {
            Text(text = "Embedding Search")
        }
        Button(onClick = { viewModel.readEntities(query.text.toString()) }) {
            Text(text = "Substring Search")
        }
        Button(onClick = { viewModel.readMemoryGeneratedEntities(query.text.toString()) }) {
            Text(text = "MG Search")
        }
        Button(onClick = { viewModel.loadAppSearchData(context) }) {
            Text(text = "Load AppSearch Schema+Data")
        }
        Button(onClick = { viewModel.clearLoadedAppSearchData(context) }) {
            Text(text = "Clear Loaded AppSearch Schema+Data")
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items = entities, key = { it }) { entity ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        text = entity,
                        modifier = Modifier.padding(16.dp).horizontalScroll(rememberScrollState()),
                        softWrap = false,
                    )
                }
            }
        }
    }
}
