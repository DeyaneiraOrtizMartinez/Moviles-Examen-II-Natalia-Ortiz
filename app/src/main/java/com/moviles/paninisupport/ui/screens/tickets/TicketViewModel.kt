package com.moviles.paninisupport.ui.screens.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.moviles.paninisupport.core.UserMessages
import com.moviles.paninisupport.data.remote.model.CreateTicketRequest
import com.moviles.paninisupport.data.remote.model.UpdatePriorityRequest
import com.moviles.paninisupport.data.remote.model.UpdateStatusRequest
import com.moviles.paninisupport.data.repository.ApiResult
import com.moviles.paninisupport.data.repository.FeatureFlagRepository
import com.moviles.paninisupport.data.repository.FeatureFlags
import com.moviles.paninisupport.data.repository.TicketRepository
import com.moviles.paninisupport.domain.model.Ticket
import com.moviles.paninisupport.domain.model.TicketCategory
import com.moviles.paninisupport.domain.model.TicketPriority
import com.moviles.paninisupport.domain.model.TicketStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TicketUiState(
    val tickets: List<Ticket> = emptyList(),
    val flags: FeatureFlags = FeatureFlags(),
    val isLoading: Boolean = true,
    val message: String? = null
)

data class CreateTicketUiState(
    val title: String = "",
    val description: String = "",
    val supplier: String = "Distribuidora Centroamericana La Uruca",
    val distributionCenter: String = "CD Alajuela Norte",
    val category: TicketCategory = TicketCategory.Inventory,
    val priority: TicketPriority = TicketPriority.Medium,
    val affectedSku: String = "PAN-WC26-SOBRE-CR"
)

class TicketViewModel(
    private val ticketRepository: TicketRepository,
    private val featureFlagRepository: FeatureFlagRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _createState = MutableStateFlow(CreateTicketUiState())
    val createState: StateFlow<CreateTicketUiState> = _createState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                ticketRepository.observeTickets(),
                featureFlagRepository.observeFlags()
            ) { ticketsResult, flags -> ticketsResult to flags }
                .collect { (ticketsResult, flags) ->
                    when (ticketsResult) {
                        is ApiResult.Success -> _uiState.update {
                            it.copy(
                                tickets = ticketsResult.data,
                                flags = flags,
                                isLoading = false
                            )
                        }
                        is ApiResult.Error -> _uiState.update {
                            it.copy(message = ticketsResult.message, flags = flags, isLoading = false)
                        }
                    }
                }
        }
    }

    fun ticketById(ticketId: String): Ticket? = uiState.value.tickets.firstOrNull { it.id == ticketId }

    fun setCreateTicketsEnabled(enabled: Boolean) {
        featureFlagRepository.setCreateTicketsEnabled(enabled)
    }

    fun setPriorityUpdateEnabled(enabled: Boolean) {
        featureFlagRepository.setPriorityUpdateEnabled(enabled)
    }

    fun updateStatus(ticketId: String, status: TicketStatus) {
        when (val result = ticketRepository.updateStatus(ticketId, UpdateStatusRequest(status.name))) {
            is ApiResult.Success -> _uiState.update { it.copy(message = UserMessages.STATUS_UPDATED) }
            is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
        }
    }

    fun updatePriority(ticketId: String, priority: TicketPriority) {
        if (!uiState.value.flags.canUpdatePriority) {
            _uiState.update { it.copy(message = UserMessages.PRIORITY_DISABLED) }
            return
        }
        when (val result = ticketRepository.updatePriority(ticketId, UpdatePriorityRequest(priority.name))) {
            is ApiResult.Success -> _uiState.update { it.copy(message = UserMessages.PRIORITY_UPDATED) }
            is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
        }
    }

    fun updateCreateDraft(transform: (CreateTicketUiState) -> CreateTicketUiState) {
        _createState.update(transform)
    }

    fun createTicket(): String? {
        if (!uiState.value.flags.canCreateTickets) {
            _uiState.update { it.copy(message = UserMessages.CREATE_DISABLED) }
            return null
        }
        val draft = createState.value
        if (draft.title.isBlank() || draft.description.isBlank()) {
            _uiState.update { it.copy(message = "Titulo y descripcion son obligatorios.") }
            return null
        }
        val request = CreateTicketRequest(
            title = draft.title,
            description = draft.description,
            supplier = draft.supplier,
            distributionCenter = draft.distributionCenter,
            category = draft.category.name,
            priority = draft.priority.name,
            affectedSku = draft.affectedSku
        )
        return when (val result = ticketRepository.createTicket(request)) {
            is ApiResult.Success -> {
                _createState.value = CreateTicketUiState()
                _uiState.update { it.copy(message = UserMessages.TICKET_CREATED) }
                result.data.id
            }
            is ApiResult.Error -> {
                _uiState.update { it.copy(message = result.message) }
                null
            }
        }
    }
}

class TicketViewModelFactory(
    private val ticketRepository: TicketRepository,
    private val featureFlagRepository: FeatureFlagRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TicketViewModel(ticketRepository, featureFlagRepository) as T
    }
}
