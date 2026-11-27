package com.example.studyplanner.data

import com.example.studyplanner.network.QuoteApiService

interface QuotesRepository {
    suspend fun getQuotes(): List<Quote>
}

class NetworkQuotesRepository(
    private val apiService: QuoteApiService
) : QuotesRepository {
    override suspend fun getQuotes(): List<Quote> = apiService.getQuotes().quotes
}