package com.moviles.paninisupport.ui.screens.tickets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moviles.paninisupport.domain.model.Ticket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    viewModel: TicketViewModel,
    onOpenTicket: (String) -> Unit,
    onCreateTicket: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Tickets de soporte") }) },
        floatingActionButton = {
            if (state.flags.canCreateTickets) {
                FloatingActionButton(onClick = onCreateTicket) {
                    Icon(Icons.Default.Add, contentDescription = "Crear ticket")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            FeatureFlagsPanel(
                canCreate = state.flags.canCreateTickets,
                canUpdatePriority = state.flags.canUpdatePriority,
                onCreateChange = viewModel::setCreateTicketsEnabled,
                onPriorityChange = viewModel::setPriorityUpdateEnabled
            )
            state.message?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.tickets, key = { it.id }) { ticket ->
                        TicketCard(ticket = ticket, onClick = { onOpenTicket(ticket.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureFlagsPanel(
    canCreate: Boolean,
    canUpdatePriority: Boolean,
    onCreateChange: (Boolean) -> Unit,
    onPriorityChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Flag, contentDescription = null)
                Text("Feature Flags", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
            }
            FlagSwitch("Crear tickets", canCreate, onCreateChange)
            FlagSwitch("Actualizar prioridad", canUpdatePriority, onPriorityChange)
        }
    }
}

@Composable
private fun FlagSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TicketCard(ticket: Ticket, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        ListItem(
            headlineContent = { Text(ticket.title) },
            supportingContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(ticket.priority.label) })
                    AssistChip(onClick = {}, label = { Text(ticket.status.label) })
                }
            }
        )
    }
}
