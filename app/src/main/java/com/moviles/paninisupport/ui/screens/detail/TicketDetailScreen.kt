package com.moviles.paninisupport.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moviles.paninisupport.core.UserMessages
import com.moviles.paninisupport.domain.model.Ticket
import com.moviles.paninisupport.domain.model.TicketPriority
import com.moviles.paninisupport.domain.model.TicketStatus
import com.moviles.paninisupport.ui.screens.tickets.TicketViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TicketDetailScreen(
    ticketId: String,
    viewModel: TicketViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val ticket = viewModel.ticketById(ticketId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del ticket") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (ticket == null) {
            Text(
                UserMessages.TICKET_NOT_FOUND,
                modifier = Modifier.padding(padding).padding(16.dp)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TicketSummary(ticket)
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailRow("Proveedor", ticket.supplier)
                    DetailRow("Centro de distribucion", ticket.distributionCenter)
                    DetailRow("Categoria", ticket.category.label)
                    DetailRow("Fecha de creacion", ticket.createdAt)
                    DetailRow("Equipo asignado", ticket.assignedTeam)
                    DetailRow("SKU afectado", ticket.affectedSku)
                    DetailRow("Impacto estimado", ticket.estimatedImpact)
                }
            }

            Text("Actualizar estado", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TicketStatus.entries.forEach { status ->
                    OutlinedButton(
                        onClick = { viewModel.updateStatus(ticket.id, status) },
                        enabled = status != ticket.status
                    ) {
                        Text(status.label)
                    }
                }
            }

            Text("Actualizar prioridad", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TicketPriority.entries.sortedByDescending { it.weight }.forEach { priority ->
                    Button(
                        onClick = { viewModel.updatePriority(ticket.id, priority) },
                        enabled = state.flags.canUpdatePriority && priority != ticket.priority
                    ) {
                        Text(priority.label)
                    }
                }
            }
            if (!state.flags.canUpdatePriority) {
                Text(UserMessages.PRIORITY_DISABLED, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TicketSummary(ticket: Ticket) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(ticket.title, style = MaterialTheme.typography.headlineSmall)
            Text(ticket.description)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(ticket.priority.label) })
                AssistChip(onClick = {}, label = { Text(ticket.status.label) })
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
