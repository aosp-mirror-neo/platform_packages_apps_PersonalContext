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

package com.android.personalcontext.evaluation.database

import android.content.Context
import androidx.room.Room
import com.android.personalcontext.dagger.ApplicationContext
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
internal object EvaluationDatabaseModule {
    private const val DATABASE_NAME = "evaluation_database"

    @Provides
    @Singleton
    fun provideEvaluationDatabase(@ApplicationContext context: Context): EvaluationDatabase {
        return Room.databaseBuilder(context, EvaluationDatabase::class.java, DATABASE_NAME).build()
    }

    @Provides
    @Singleton
    fun provideEvaluationDao(database: EvaluationDatabase): EvaluationLogEntityDao {
        return database.evaluationLogEntityDao()
    }
}
