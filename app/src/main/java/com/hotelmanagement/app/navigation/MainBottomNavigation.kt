package com.hotelmanagement.app.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hotelmanagement.app.HotelApplication
import com.hotelmanagement.app.R
import com.hotelmanagement.app.data.repository.KitchenRepository
import com.hotelmanagement.app.data.repository.BarRepository
import com.hotelmanagement.app.ui.*
import com.hotelmanagement.app.ui.screens.DashboardScreen
import com.hotelmanagement.app.viewmodel.*
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val titleRes: Int) {
    object Dashboard : Screen("dashboard", R.string.title_dashboard)
    object Booking : Screen("booking", R.string.title_bookings)
    object Rooms : Screen("rooms", R.string.title_rooms)
    object Guests : Screen("guests", R.string.title_guests)
    object Kitchen : Screen("kitchen", R.string.title_kitchen)
    object Bar : Screen("bar", R.string.title_bar)
    object Menu : Screen("menu", R.string.title_menu)
    object Services : Screen("services", R.string.title_services)
    object Staff : Screen("staff", R.string.title_staff)
    object Reports : Screen("reports", R.string.title_reports)
    object Housekeeping : Screen("housekeeping", R.string.title_rooms)
    object Inventory : Screen("inventory", R.string.title_inventory)
    object Feedback : Screen("feedback", R.string.title_feedback)
    object Calendar : Screen("calendar", R.string.title_bookings)
    object Settings : Screen("settings", R.string.title_settings)
    object CreateBooking : Screen("create_booking", R.string.title_new_booking)
    object GuestDetail : Screen("guest_detail/{guestId}", R.string.title_guests) {
        fun createRoute(guestId: Int) = "guest_detail/$guestId"
    }
    object BookingDetail : Screen("booking_detail/{bookingId}", R.string.title_bookings) {
        fun createRoute(bookingId: Int) = "booking_detail/$bookingId"
    }
}

@Composable
fun MainBottomNavigation(viewModel: HotelViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    val context = LocalContext.current
    val app = context.applicationContext as HotelApplication
    
    val kitchenRepository = remember { KitchenRepository(app.database.kitchenDao()) }
    val kitchenViewModel: KitchenViewModel = viewModel(factory = KitchenViewModel.Factory(kitchenRepository))
    
    val barRepository = remember { BarRepository(app.database.barDao()) }
    val barViewModel: BarViewModel = viewModel(factory = BarViewModel.Factory(barRepository))
    
    val staffViewModel: StaffViewModel = viewModel(factory = StaffViewModel.Factory(app.staffRepository))

    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val (bottomBarItems, drawerItems) = remember(userRole) {
        val allItems = when (userRole) {
            "guest" -> listOf(Screen.Dashboard, Screen.Services, Screen.Menu)
            "admin" -> listOf(Screen.Dashboard, Screen.Booking, Screen.Rooms, Screen.Guests, Screen.Kitchen, Screen.Bar, Screen.Staff, Screen.Reports, Screen.Housekeeping, Screen.Inventory, Screen.Feedback, Screen.Calendar, Screen.Settings, Screen.Menu)
            "bar_staff" -> listOf(Screen.Dashboard, Screen.Bar, Screen.Menu)
            else -> listOf(Screen.Dashboard, Screen.Booking, Screen.Rooms, Screen.Menu)
        }
        
        if (allItems.size > 5) {
            val main = allItems.take(4)
            val other = allItems.drop(4)
            main to other
        } else {
            allItems to emptyList()
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Error) {
            snackbarHostState.showSnackbar(
                message = (uiState as UiState.Error).message,
                actionLabel = retryLabel,
                duration = SnackbarDuration.Long
            ).also { result ->
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.refreshAllData()
                }
            }
            viewModel.clearError()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            if (drawerItems.isNotEmpty()) {
                ModalDrawerSheet {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "More Services",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                    drawerItems.forEach { screen ->
                        NavigationDrawerItem(
                            label = { Text(if (screen == Screen.Calendar) "Booking Calendar" else if (screen == Screen.Settings) "Hotel Settings" else stringResource(screen.titleRes)) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(getIconForScreen(screen), contentDescription = null) },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val showBottomBar = (bottomBarItems + drawerItems).any { it.route == currentDestination?.route }
                
                if (showBottomBar) {
                    NavigationBar {
                        bottomBarItems.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(getIconForScreen(screen), contentDescription = null) },
                                label = { Text(stringResource(screen.titleRes)) },
                                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        if (drawerItems.isNotEmpty()) {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.MoreVert, contentDescription = "More") },
                                label = { Text("More") },
                                selected = drawerItems.any { it.route == currentDestination?.route },
                                onClick = { scope.launch { drawerState.open() } }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route,
                    enterTransition = { fadeIn() + slideInHorizontally() },
                    exitTransition = { fadeOut() + slideOutHorizontally() }
                ) {
                    composable(Screen.Dashboard.route) { 
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) }
                        ) 
                    }
                    composable(Screen.Booking.route) { 
                        BookingsListScreen(
                            viewModel = viewModel, 
                            onCreateBookingClick = { navController.navigate(Screen.CreateBooking.route) },
                            onBookingClick = { bookingId -> 
                                navController.navigate(Screen.BookingDetail.createRoute(bookingId))
                            }
                        ) 
                    }
                    composable(Screen.CreateBooking.route) { 
                        BookingScreen(viewModel = viewModel, onBookingCreated = { navController.popBackStack() }) 
                    }
                    composable(Screen.Rooms.route) { RoomManagementScreen(viewModel) }
                    composable(Screen.Guests.route) { 
                        GuestsScreen(
                            viewModel = viewModel,
                            onGuestClick = { guestId -> 
                                navController.navigate(Screen.GuestDetail.createRoute(guestId))
                            }
                        ) 
                    }
                    composable(Screen.Kitchen.route) { KitchenScreen(kitchenViewModel) }
                    composable(Screen.Bar.route) { BarScreen(barViewModel) }
                    composable(Screen.Staff.route) { StaffManagementScreen(staffViewModel) }
                    composable(Screen.Reports.route) { ReportsScreen(viewModel) }
                    composable(Screen.Housekeeping.route) { HousekeepingScreen(viewModel) }
                    composable(Screen.Inventory.route) { InventoryScreen(viewModel) }
                    composable(Screen.Feedback.route) { FeedbackManagementScreen(viewModel) }
                    composable(Screen.Calendar.route) { BookingCalendarScreen(viewModel) }
                    composable(Screen.Settings.route) { SettingsScreen(viewModel) }
                    composable(Screen.Menu.route) { 
                        RestaurantMenuScreen(
                            kitchenViewModel = kitchenViewModel,
                            barViewModel = barViewModel,
                            hotelViewModel = viewModel,
                            onOrderPlaced = { 
                                navController.navigate(Screen.Services.route) {
                                    popUpTo(Screen.Dashboard.route)
                                }
                            }
                        ) 
                    }
                    composable(Screen.Services.route) {
                        GuestServiceScreen(
                            viewModel = viewModel,
                            onNavigateToMenu = { navController.navigate(Screen.Menu.route) }
                        )
                    }
                    composable(
                        route = Screen.GuestDetail.route,
                        arguments = listOf(navArgument("guestId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val guestId = backStackEntry.arguments?.getInt("guestId") ?: 0
                        GuestDetailScreen(
                            guestId = guestId,
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = Screen.BookingDetail.route,
                        arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                        BookingDetailScreen(
                            bookingId = bookingId,
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }

                if (uiState is UiState.Loading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

private fun getIconForScreen(screen: Screen) = when (screen) {
    Screen.Dashboard -> Icons.Default.Home
    Screen.Booking -> Icons.Default.DateRange
    Screen.Rooms -> Icons.Default.MeetingRoom
    Screen.Guests -> Icons.Default.Person
    Screen.Kitchen -> Icons.Default.Kitchen
    Screen.Bar -> Icons.Default.LocalBar
    Screen.Menu -> Icons.Default.Restaurant
    Screen.Services -> Icons.Default.RoomService
    Screen.Staff -> Icons.Default.Badge
    Screen.Reports -> Icons.Default.Assessment
    Screen.Housekeeping -> Icons.Default.CleaningServices
    Screen.Inventory -> Icons.Default.Inventory
    Screen.Feedback -> Icons.Default.Feedback
    Screen.Calendar -> Icons.Default.CalendarMonth
    Screen.Settings -> Icons.Default.Settings
    else -> Icons.Default.DateRange
}
