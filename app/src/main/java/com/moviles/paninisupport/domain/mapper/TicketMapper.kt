package com.moviles.paninisupport.domain.mapper

import com.moviles.paninisupport.data.remote.model.CreateTicketRequest
import com.moviles.paninisupport.data.remote.model.TicketDto
import com.moviles.paninisupport.domain.model.Ticket
import com.moviles.paninisupport.domain.model.TicketCategory
import com.moviles.paninisupport.domain.model.TicketPriority
import com.moviles.paninisupport.domain.model.TicketStatus

fun TicketDto.toDomain(): Ticket {
    return Ticket(
        id = id,
        title = title,
        description = description,
        supplier = supplier,
        distributionCenter = distributionCenter,
        category = category.toCategory(),
        priority = priority.toPriority(),
        status = status.toStatus(),
        createdAt = createdAt,
        assignedTeam = assignedTeam,
        affectedSku = affectedSku,
        estimatedImpact = estimatedImpact
    )
}

fun CreateTicketRequest.toDto(id: String, createdAt: String): TicketDto {
    return TicketDto(
        id = id,
        title = title,
        description = description,
        supplier = supplier,
        distributionCenter = distributionCenter,
        category = category,
        priority = priority,
        status = TicketStatus.Open.name,
        createdAt = createdAt,
        assignedTeam = "Mesa de soporte regional",
        affectedSku = affectedSku,
        estimatedImpact = "Pendiente de clasificacion operativa"
    )
}

private fun String.toPriority(): TicketPriority {
    return TicketPriority.entries.firstOrNull { it.name == this } ?: TicketPriority.Medium
}

private fun String.toStatus(): TicketStatus {
    return TicketStatus.entries.firstOrNull { it.name == this } ?: TicketStatus.Open
}

private fun String.toCategory(): TicketCategory {
    return TicketCategory.entries.firstOrNull { it.name == this } ?: TicketCategory.Support
}
