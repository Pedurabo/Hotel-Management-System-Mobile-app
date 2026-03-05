package com.hotelmanagement.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.hotelmanagement.app.ui.*
import com.hotelmanagement.app.ui.screens.DashboardScreen
import com.hotelmanagement.app.viewmodel.HotelViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    hotelViewModel: HotelViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(viewModel = hotelViewModel)
        }
        
        composable(Screen.Booking.route) {
            BookingsListScreen(
                viewModel = hotelViewModel,
                onCreateBookingClick = { navController.navigate(Screen.CreateBooking.route) },
                onBookingClick = { bookingId -> 
                    navController.navigate("booking_detail/$bookingId")
                }
            )
        }
        
        composable(Screen.CreateBooking.route) {
            BookingScreen(
                viewModel = hotelViewModel,
                onBookingCreated = { navController.popBackStack() }
            )
        }
        
        composable(
            route = "booking_detail/{bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
            BookingDetailScreen(
                bookingId = bookingId,
                viewModel = hotelViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Rooms.route) {
            RoomManagementScreen(viewModel = hotelViewModel)
        }
        
        composable(Screen.Guests.route) {
            GuestsScreen(
                viewModel = hotelViewModel,
                onGuestClick = { guestId -> 
                    navController.navigate(Screen.GuestDetail.createRoute(guestId))
                }
            )
        }
        
        composable(
            route = Screen.GuestDetail.route,
            arguments = listOf(navArgument("guestId") { type = NavType.IntType })
        ) { backStackEntry ->
            val guestId = backStackEntry.arguments?.getInt("guestId") ?: 0
            GuestDetailScreen(
                guestId = guestId,
                viewModel = hotelViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
