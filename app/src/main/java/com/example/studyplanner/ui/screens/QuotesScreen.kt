package com.example.studyplanner.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.R
import com.example.studyplanner.data.Quote
import com.example.studyplanner.ui.components.QuoteCard
import com.example.studyplanner.ui.theme.StudyPlannerTheme
import com.example.studyplanner.viewmodel.QuotesUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen(
    uiState: QuotesUiState,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quotes_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is QuotesUiState.Loading -> CircularProgressIndicator()

                is QuotesUiState.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.quotes) { quote ->
                        QuoteCard(quote = quote)
                    }
                }

                is QuotesUiState.Empty -> Text(stringResource(R.string.no_quotes))

                is QuotesUiState.Error -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(uiState.message)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuotesScreenSuccessPreview() {
    StudyPlannerTheme {
        QuotesScreen(
            uiState = QuotesUiState.Success(
                listOf(
                    Quote(1, "Time is money.", "Benjamin Franklin"),
                    Quote(2, "Stay hungry, stay foolish.", "Steve Jobs")
                )
            ),
            onRetry = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun QuotesScreenErrorPreview() {
    StudyPlannerTheme {
        QuotesScreen(
            uiState = QuotesUiState.Error("No internet connection"),
            onRetry = {},
            onBackClick = {}
        )
    }
}