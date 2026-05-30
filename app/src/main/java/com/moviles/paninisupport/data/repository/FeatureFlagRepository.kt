package com.moviles.paninisupport.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FeatureFlags(
    val canCreateTickets: Boolean = true,
    val canUpdatePriority: Boolean = true
)

class FeatureFlagRepository {
    private val flags = MutableStateFlow(FeatureFlags())

    fun observeFlags(): StateFlow<FeatureFlags> = flags.asStateFlow()

    fun setCreateTicketsEnabled(enabled: Boolean) {
        flags.update { it.copy(canCreateTickets = enabled) }
    }

    fun setPriorityUpdateEnabled(enabled: Boolean) {
        flags.update { it.copy(canUpdatePriority = enabled) }
    }
}
