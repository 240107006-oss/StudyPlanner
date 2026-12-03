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
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json {
    prettyPrint = true
    encodeDefaults = true
    ignoreUnknownKeys = true
}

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

    fun exportTasks(output: OutputStream, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = json.encodeToString(uiState.value.tasks)
            output.use { it.write(text.toByteArray()) }
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun importTasks(input: InputStream, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = try {
                val text = input.use { it.readBytes().decodeToString() }
                val tasks = json.decodeFromString<List<Task>>(text)
                tasks.forEach { repository.insertTask(it.copy(id = 0)) }
                true
            } catch (e: Exception) {
                false
            }
            withContext(Dispatchers.Main) { onResult(success) }
        }
    }
}