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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.personalcontext.app.debug.memorygeneration.MemoryGenerationScreen
import com.android.personalcontext.app.debug.memorygeneration.MemoryGenerationViewModel
import javax.inject.Inject
import javax.inject.Provider
import kotlinx.coroutines.launch

class DebugActivity : ComponentActivity() {

    @Inject lateinit var modelStatusViewModelProvider: Provider<ModelStatusViewModel>

    @Inject lateinit var entityDebugViewModelProvider: Provider<EntityDebugViewModel>

    @Inject lateinit var chatCujViewModelProvider: Provider<ChatCujViewModel>

    @Inject lateinit var memoryGenerationViewModelProvider: Provider<MemoryGenerationViewModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as DebugApplication).applicationComponent.let {
            if (it is DebugComponent) {
                it.inject(this)
            }
        }

        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                DebugDrawerContent(
                    modelStatusViewModelProvider = modelStatusViewModelProvider,
                    entityDebugViewModelProvider = entityDebugViewModelProvider,
                    chatCujViewModelProvider = chatCujViewModelProvider,
                    memoryGenerationViewModelProvider = memoryGenerationViewModelProvider,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugDrawerContent(
    modelStatusViewModelProvider: Provider<ModelStatusViewModel>,
    entityDebugViewModelProvider: Provider<EntityDebugViewModel>,
    chatCujViewModelProvider: Provider<ChatCujViewModel>,
    memoryGenerationViewModelProvider: Provider<MemoryGenerationViewModel>,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    // Default to Entity Screen
    var currentScreen by remember { mutableStateOf(DebugScreen.Entity) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "Choose a screen",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
                DebugScreen.entries.forEach { screen ->
                    NavigationDrawerItem(
                        label = { Text(text = screen.label) },
                        selected = currentScreen == screen,
                        onClick = {
                            currentScreen = screen
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(currentScreen.label) },
                    navigationIcon = {
                        TextButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text("Menu")
                        }
                    },
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    DebugScreen.ModelStatus -> {
                        ModelStatusScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        object : ViewModelProvider.Factory {
                                            override fun <T : ViewModel> create(
                                                modelClass: Class<T>
                                            ): T {
                                                @Suppress("UNCHECKED_CAST")
                                                return modelStatusViewModelProvider.get() as T
                                            }
                                        }
                                )
                        )
                    }
                    DebugScreen.Entity -> {
                        EntityDebugScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        object : ViewModelProvider.Factory {
                                            override fun <T : ViewModel> create(
                                                modelClass: Class<T>
                                            ): T {
                                                @Suppress("UNCHECKED_CAST")
                                                return entityDebugViewModelProvider.get() as T
                                            }
                                        }
                                )
                        )
                    }
                    DebugScreen.ChatCuj -> {
                        ChatCujScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        object : ViewModelProvider.Factory {
                                            override fun <T : ViewModel> create(
                                                modelClass: Class<T>
                                            ): T {
                                                @Suppress("UNCHECKED_CAST")
                                                return chatCujViewModelProvider.get() as T
                                            }
                                        }
                                )
                        )
                    }
                    DebugScreen.MemoryGeneration -> {
                        MemoryGenerationScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        object : ViewModelProvider.Factory {
                                            override fun <T : ViewModel> create(
                                                modelClass: Class<T>
                                            ): T {
                                                @Suppress("UNCHECKED_CAST")
                                                return memoryGenerationViewModelProvider.get() as T
                                            }
                                        }
                                )
                        )
                    }
                    DebugScreen.EmbeddedCuj -> {
                        EmbeddedCujScreen()
                    }
                }
            }
        }
    }
}

enum class DebugScreen(val label: String) {
    ModelStatus("Model Status"),
    Entity("Entity Debug"),
    ChatCuj("CUJs"),
    MemoryGeneration("Memory Generation"),
    EmbeddedCuj("Embedded CUJ"),
}
