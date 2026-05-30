package com.moviles.paninisupport.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.moviles.paninisupport.data.AppContainer
import com.moviles.paninisupport.ui.screens.create.CreateTicketScreen
import com.moviles.paninisupport.ui.screens.detail.TicketDetailScreen
import com.moviles.paninisupport.ui.screens.login.LoginScreen
import com.moviles.paninisupport.ui.screens.login.LoginViewModel
import com.moviles.paninisupport.ui.screens.login.LoginViewModelFactory
import com.moviles.paninisupport.ui.screens.tickets.TicketViewModel
import com.moviles.paninisupport.ui.screens.tickets.TicketViewModelFactory
import com.moviles.paninisupport.ui.screens.tickets.TicketsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val ticketFactory = remember {
        TicketViewModelFactory(
            ticketRepository = AppContainer.ticketRepository,
            featureFlagRepository = AppContainer.featureFlagRepository
        )
    }
    val ticketViewModel: TicketViewModel = viewModel(factory = ticketFactory)

    NavHost(
        navController = navController,
        startDestination = AppDestinations.LOGIN
    ) {
        composable(AppDestinations.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(AppContainer.authRepository)
            )
            LoginScreen(
                viewModel = loginViewModel,
                onLoggedIn = {
                    navController.navigate(AppDestinations.TICKETS) {
                        popUpTo(AppDestinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(AppDestinations.TICKETS) {
            TicketsScreen(
                viewModel = ticketViewModel,
                onOpenTicket = { navController.navigate(AppDestinations.ticketDetail(it)) },
                onCreateTicket = { navController.navigate(AppDestinations.CREATE_TICKET) }
            )
        }
        composable(AppDestinations.CREATE_TICKET) {
            CreateTicketScreen(
                viewModel = ticketViewModel,
                onBack = { navController.popBackStack() },
                onCreated = { ticketId ->
                    navController.navigate(AppDestinations.ticketDetail(ticketId)) {
                        popUpTo(AppDestinations.TICKETS)
                    }
                }
            )
        }
        composable(
            route = AppDestinations.TICKET_DETAIL,
            arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
        ) { entry ->
            TicketDetailScreen(
                ticketId = entry.arguments?.getString("ticketId").orEmpty(),
                viewModel = ticketViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
