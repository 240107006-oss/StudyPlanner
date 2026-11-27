package com.example.studyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.QuotesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class QuotesViewModel(private val repository: QuotesRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<QuotesUiState>(QuotesUiState.Loading)
    val uiState: StateFlow<QuotesUiState> = _uiState.asStateFlow()

    init {
        loadQuotes()
    }

    fun loadQuotes() {
        viewModelScope.launch {
            _uiState.value = QuotesUiState.Loading
            _uiState.value = try {
                val quotes = repository.getQuotes()
                if (quotes.isEmpty()) QuotesUiState.Empty else QuotesUiState.Success(quotes)
            } catch (e: IOException) {
                QuotesUiState.Error("No internet connection")
            } catch (e: HttpException) {
                QuotesUiState.Error("Server error: ${e.code()}")
            }
        }
    }
}