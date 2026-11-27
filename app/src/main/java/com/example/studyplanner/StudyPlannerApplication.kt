package com.example.studyplanner

import android.app.Application
import com.example.studyplanner.data.OfflineTasksRepository
import com.example.studyplanner.data.TaskDatabase
import com.example.studyplanner.data.TasksRepository

class StudyPlannerApplication : Application() {
    val repository: TasksRepository by lazy {
        OfflineTasksRepository(TaskDatabase.getDatabase(this).taskDao())
    }
}