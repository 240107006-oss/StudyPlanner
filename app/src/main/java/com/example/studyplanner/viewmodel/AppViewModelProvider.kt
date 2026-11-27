package com.example.studyplanner.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studyplanner.StudyPlannerApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            TaskViewModel(studyPlannerApplication().repository)
        }
        initializer {
            SettingsViewModel(studyPlannerApplication().userPreferencesRepository)
        }
        initializer {
            QuotesViewModel(studyPlannerApplication().quotesRepository)
        }
    }
}

fun CreationExtras.studyPlannerApplication(): StudyPlannerApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as StudyPlannerApplication