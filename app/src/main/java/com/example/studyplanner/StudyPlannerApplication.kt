package com.example.studyplanner

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.studyplanner.data.OfflineTasksRepository
import com.example.studyplanner.data.TaskDatabase
import com.example.studyplanner.data.TasksRepository
import com.example.studyplanner.data.UserPreferencesRepository
import com.example.studyplanner.data.NetworkQuotesRepository
import com.example.studyplanner.data.QuotesRepository
import com.example.studyplanner.network.QuoteApi


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class StudyPlannerApplication : Application() {
    val repository: TasksRepository by lazy {
        OfflineTasksRepository(TaskDatabase.getDatabase(this).taskDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(dataStore)
    }

    val quotesRepository: QuotesRepository by lazy {
        NetworkQuotesRepository(QuoteApi.retrofitService)
    }
}