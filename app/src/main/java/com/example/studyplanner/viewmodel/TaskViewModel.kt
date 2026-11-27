package com.example.studyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.Task
import com.example.studyplanner.data.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TasksRepository) : ViewModel() {

    val uiState: StateFlow<TaskUiState> =
        repository.getAllTasksStream()
            .map { TaskUiState(tasks = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = TaskUiState()
            )

    fun addTask(title: String, subject: String, description: String, dueDate: String) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = title,
                    subject = subject,
                    description = description,
                    dueDate = dueDate
                )
            )
        }
    }

    fun toggleDone(id: Int) {
        val task = uiState.value.tasks.find { it.id == id } ?: return
        viewModelScope.launch {
            repository.updateTask(task.copy(isDone = !task.isDone))
        }
    }

    fun deleteTask(id: Int) {
        val task = uiState.value.tasks.find { it.id == id } ?: return
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}