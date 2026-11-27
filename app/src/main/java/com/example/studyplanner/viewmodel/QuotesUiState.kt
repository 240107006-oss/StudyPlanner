package com.example.studyplanner.viewmodel

import com.example.studyplanner.data.Quote

sealed interface QuotesUiState {
    object Loading : QuotesUiState
    data class Success(val quotes: List<Quote>) : QuotesUiState
    object Empty : QuotesUiState
    data class Error(val message: String) : QuotesUiState
}