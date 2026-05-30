package com.moviles.paninisupport.data.repository

import com.moviles.paninisupport.core.UserMessages
import com.moviles.paninisupport.data.remote.ApiService
import com.moviles.paninisupport.data.remote.model.CreateTicketRequest
import com.moviles.paninisupport.data.remote.model.TicketDto
import com.moviles.paninisupport.data.remote.model.UpdatePriorityRequest
import com.moviles.paninisupport.data.remote.model.UpdateStatusRequest
import com.moviles.paninisupport.domain.mapper.toDomain
import com.moviles.paninisupport.domain.mapper.toDto
import com.moviles.paninisupport.domain.model.Ticket
import com.moviles.paninisupport.domain.model.TicketPriority
import com.moviles.paninisupport.domain.model.TicketStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

class TicketRepository(
    private val apiService: ApiService
) {
    private val tickets = MutableStateFlow(mockTickets())

    fun observeTickets(): Flow<ApiResult<List<Ticket>>> {
        return tickets.map { current ->
            ApiResult.Success(
                current
                    .map { it.toDomain() }
                    .sortedWith(compareByDescending<Ticket> { it.priority.weight }.thenByDescending { it.createdAt })
            )
        }
    }

    fun createTicket(request: CreateTicketRequest): ApiResult<Ticket> {
        val ticket = request.toDto(
            id = "TCK-${UUID.randomUUID().toString().take(8).uppercase()}",
            createdAt = LocalDate.now().toString()
        )
        tickets.update { current -> listOf(ticket) + current }
        return ApiResult.Success(ticket.toDomain())
    }

    fun updateStatus(ticketId: String, request: UpdateStatusRequest): ApiResult<Ticket> {
        return updateTicket(ticketId) { ticket -> ticket.copy(status = request.status) }
    }

    fun updatePriority(ticketId: String, request: UpdatePriorityRequest): ApiResult<Ticket> {
        return updateTicket(ticketId) { ticket -> ticket.copy(priority = request.priority) }
    }

    @Suppress("unused")
    suspend fun getTicketsFromNetworkContract(): List<TicketDto> = apiService.getTickets()

    private fun updateTicket(ticketId: String, transform: (TicketDto) -> TicketDto): ApiResult<Ticket> {
        var updated: TicketDto? = null
        tickets.update { current ->
            current.map { ticket ->
                if (ticket.id == ticketId) {
                    transform(ticket).also { updated = it }
                } else {
                    ticket
                }
            }
        }
        return updated?.let { ApiResult.Success(it.toDomain()) } ?: ApiResult.Error(UserMessages.TICKET_NOT_FOUND)
    }
}

private fun mockTickets(): List<TicketDto> {
    return listOf(
        TicketDto(
            id = "TCK-1001",
            title = "Faltante de sobres en preventa de Heredia",
            description = "El punto de venta reporta 38 cajas incompletas del album Mundial FIFA 2026 durante la recepcion.",
            supplier = "Distribuidora Centroamericana La Uruca",
            distributionCenter = "CD Alajuela Norte",
            category = "Inventory",
            priority = TicketPriority.Critical.name,
            status = TicketStatus.Open.name,
            createdAt = "2026-05-28",
            assignedTeam = "Inventario regional",
            affectedSku = "PAN-WC26-SOBRE-CR",
            estimatedImpact = "Riesgo de ruptura de stock en 12 puntos de venta"
        ),
        TicketDto(
            id = "TCK-1002",
            title = "Guia duplicada para ruta San Carlos",
            description = "El proveedor genero dos guias con el mismo lote, causando cruce de inventario entre Ciudad Quesada y Florencia.",
            supplier = "Logistica Norte Express",
            distributionCenter = "Hub San Carlos",
            category = "LogisticsError",
            priority = TicketPriority.High.name,
            status = TicketStatus.InProgress.name,
            createdAt = "2026-05-27",
            assignedTeam = "Control logistico",
            affectedSku = "PAN-WC26-ALBUM-TAPA-DURA",
            estimatedImpact = "Retraso de 24 horas en entrega a supermercados"
        ),
        TicketDto(
            id = "TCK-1003",
            title = "Proveedor no confirma reposicion de cajas danadas",
            description = "Se recibieron cajas con humedad y el proveedor aun no confirma nota de credito ni reposicion.",
            supplier = "Impresos Globales S.A.",
            distributionCenter = "CD Cartago",
            category = "Supplier",
            priority = TicketPriority.Medium.name,
            status = TicketStatus.WaitingSupplier.name,
            createdAt = "2026-05-26",
            assignedTeam = "Compras y proveedores",
            affectedSku = "PAN-WC26-STARTER-PACK",
            estimatedImpact = "Inventario retenido hasta validacion de calidad"
        ),
        TicketDto(
            id = "TCK-1004",
            title = "Error de distribucion en paquetes promocionales",
            description = "Paquetes asignados a tiendas premium fueron enviados a canal mayorista sin autorizacion.",
            supplier = "Transporte Rapido Pura Vida",
            distributionCenter = "CD Coyol",
            category = "Distribution",
            priority = TicketPriority.High.name,
            status = TicketStatus.Open.name,
            createdAt = "2026-05-25",
            assignedTeam = "Distribucion nacional",
            affectedSku = "PAN-WC26-PROMO-KIT",
            estimatedImpact = "Campana promocional incompleta en puntos prioritarios"
        )
    )
}
