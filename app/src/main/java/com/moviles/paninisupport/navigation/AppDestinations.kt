package com.moviles.paninisupport.navigation

object AppDestinations {
    const val LOGIN = "login"
    const val TICKETS = "tickets"
    const val CREATE_TICKET = "tickets/create"
    const val TICKET_DETAIL = "tickets/{ticketId}"

    fun ticketDetail(ticketId: String): String = "tickets/$ticketId"
}
