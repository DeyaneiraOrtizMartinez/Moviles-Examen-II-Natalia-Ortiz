package com.moviles.paninisupport.data

import com.moviles.paninisupport.data.remote.RetrofitClient
import com.moviles.paninisupport.data.repository.AuthRepository
import com.moviles.paninisupport.data.repository.FeatureFlagRepository
import com.moviles.paninisupport.data.repository.TicketRepository

object AppContainer {
    val apiService = RetrofitClient.apiService
    val authRepository = AuthRepository()
    val featureFlagRepository = FeatureFlagRepository()
    val ticketRepository = TicketRepository(apiService)
}
