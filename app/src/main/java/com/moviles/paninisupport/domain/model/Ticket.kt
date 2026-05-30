package com.moviles.paninisupport.domain.model

data class Ticket(
    val id: String,
    val title: String,
    val description: String,
    val supplier: String,
    val distributionCenter: String,
    val category: TicketCategory,
    val priority: TicketPriority,
    val status: TicketStatus,
    val createdAt: String,
    val assignedTeam: String,
    val affectedSku: String,
    val estimatedImpact: String
)

enum class TicketPriority(val label: String, val weight: Int) {
    Critical("Critica", 4),
    High("Alta", 3),
    Medium("Media", 2),
    Low("Baja", 1)
}

enum class TicketStatus(val label: String) {
    Open("Abierto"),
    InProgress("En proceso"),
    WaitingSupplier("Esperando proveedor"),
    Resolved("Resuelto")
}

enum class TicketCategory(val label: String) {
    Inventory("Inventario"),
    Distribution("Distribucion"),
    Supplier("Proveedor"),
    LogisticsError("Error logistico"),
    Support("Soporte operativo")
}
