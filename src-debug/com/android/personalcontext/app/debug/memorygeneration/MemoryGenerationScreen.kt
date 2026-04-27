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

package com.android.personalcontext.app.debug.memorygeneration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.android.personalcontext.memorygeneration.annotators.DocumentSnapshotDiff
import com.android.personalcontext.memorygeneration.annotators.L0DocAndL1Metadata
import com.android.personalcontext.storage.config.DataSource

@Composable
fun MemoryGenerationScreen(viewModel: MemoryGenerationViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnnotatorOverallUi(state, viewModel)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        ) {
            Button(onClick = { viewModel.readL0Messages() }, enabled = !state.isLoading) {
                Text("Read Messages L0")
            }
            Button(onClick = { viewModel.readL0Contacts() }, enabled = !state.isLoading) {
                Text("Read Contacts L0")
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        ) {
            Button(onClick = { viewModel.deleteAllMgData() }, enabled = !state.isLoading) {
                Text("Delete all MG data")
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        if (state.l0Response.isNotEmpty()) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    modifier = Modifier.padding(bottom = 8.dp),
                    text = "L0 Read Success. Found ${state.l0Response.size} results.",
                    style = MaterialTheme.typography.titleMedium,
                )
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = state.l0Response, key = { it }) { l0 -> Text(text = l0) }
                }
            }
        }

        if (state.errorMessage != null) {
            Text("Error: ${state.errorMessage}", color = Color.Red)
        }
    }
}

@Composable
fun AnnotatorOverallUi(state: MgUiState, viewModel: MemoryGenerationViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            LoadingButton(
                text = "Refresh",
                onClick = { viewModel.displayDocumentSnapshotDiffs() },
                isLoading = state.isLoading,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(),
                onClick = { viewModel.processAll(listOf(DataSource.CONTACT, DataSource.MESSAGE)) },
            ) {
                Text(text = "Process all")
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))

    Column(
        modifier =
            Modifier.clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text =
                    "Document Fetch Status: ${viewModel.uiState.collectAsState().value.toDocumentStatsString()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Annotator Stats:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        val statColumnKeys = listOf("To Process", "To Delete", "Processed", "Filtered")

        // Table Header
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            Text(
                text = "Data Source",
                modifier = Modifier.weight(2.0f).padding(horizontal = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            for (key in statColumnKeys) {
                Text(
                    text = key,
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (key == "Processed") {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
            }
        }
        // Divider after header
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        // Table Rows
        for (diff in state.documentSnapshotDiffs) {
            val statsMap = diff.toDetailedStatsList().associate { it }
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(
                    text = diff.dataSource.toString(),
                    modifier = Modifier.weight(2.0f).padding(horizontal = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                for (key in statColumnKeys) {
                    Text(
                        text = statsMap[key] ?: "-",
                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color =
                            if (key == "Processed") {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
            // Add a Divider after each data row
            if (diff != state.documentSnapshotDiffs.lastOrNull()) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
        }

        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
        }
    }
}

@Composable
fun LoadingButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    Button(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        enabled = !isLoading && enabled,
        onClick = onClick,
        colors = colors,
    ) {
        Text(text)
        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                modifier =
                    Modifier.align(Alignment.CenterVertically).padding(start = 16.dp).size(24.dp),
            )
        }
    }
}

internal fun List<L0DocAndL1Metadata>.l0Size(): Int = map { it.l0DataList.size }.sum()

/**
 * Returns a list of key-value pairs representing detailed statistics from the DocumentSnapshotDiff,
 * suitable for display in a table.
 */
internal fun DocumentSnapshotDiff.toDetailedStatsList(): List<Pair<String, String>> {
    return listOf(
        "Data Source" to this.dataSource.toString(),
        "To Process" to (this.toAdd.l0Size() + this.toUpdate.l0Size()).toString(),
        "To Delete" to this.toDelete.size.toString(),
        "Processed" to this.toKeep.toString(),
        "Filtered" to this.filtered.toString(),
    )
}
