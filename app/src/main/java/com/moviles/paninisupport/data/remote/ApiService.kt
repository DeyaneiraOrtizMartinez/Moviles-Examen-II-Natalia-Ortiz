package com.moviles.paninisupport.data.remote

import com.moviles.paninisupport.core.AppConstants
import com.moviles.paninisupport.data.remote.model.CreateTicketRequest
import com.moviles.paninisupport.data.remote.model.LoginRequest
import com.moviles.paninisupport.data.remote.model.LoginResponse
import com.moviles.paninisupport.data.remote.model.TicketDto
import com.moviles.paninisupport.data.remote.model.UpdatePriorityRequest
import com.moviles.paninisupport.data.remote.model.UpdateStatusRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST(AppConstants.Api.Paths.LOGIN)
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET(AppConstants.Api.Paths.TICKETS)
    suspend fun getTickets(): List<TicketDto>

    @POST(AppConstants.Api.Paths.TICKETS)
    suspend fun createTicket(@Body request: CreateTicketRequest): TicketDto

    @PATCH(AppConstants.Api.Paths.TICKET_STATUS)
    suspend fun updateTicketStatus(
        @Path("ticketId") ticketId: String,
        @Body request: UpdateStatusRequest
    ): TicketDto

    @PATCH(AppConstants.Api.Paths.TICKET_PRIORITY)
    suspend fun updateTicketPriority(
        @Path("ticketId") ticketId: String,
        @Body request: UpdatePriorityRequest
    ): TicketDto
}
