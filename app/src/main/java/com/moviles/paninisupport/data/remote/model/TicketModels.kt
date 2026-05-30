package com.moviles.paninisupport.data.remote.model

data class TicketDto(
    val id: String,
    val title: String,
    val description: String,
    val supplier: String,
    val distributionCenter: String,
    val category: String,
    val priority: String,
    val status: String,
    val createdAt: String,
    val assignedTeam: String,
    val affectedSku: String,
    val estimatedImpact: String
)

data class CreateTicketRequest(
    val title: String,
    val description: String,
    val supplier: String,
    val distributionCenter: String,
    val category: String,
    val priority: String,
    val affectedSku: String
)

data class UpdateStatusRequest(
    val status: String
)

data class UpdatePriorityRequest(
    val priority: String
)
