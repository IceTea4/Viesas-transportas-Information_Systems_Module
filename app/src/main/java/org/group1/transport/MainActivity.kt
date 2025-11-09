package org.group1.transport

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.group1.transport.ui.screen.route.RouteScreen
import org.group1.transport.ui.screen.route.RouteFinder
import org.group1.transport.ui.screen.analytics.AnalyticsScreen
import org.group1.transport.ui.screen.analytics.functions.BusStopAnalyticsScreen
import org.group1.transport.ui.screen.analytics.functions.PeakHoursScreen
import org.group1.transport.ui.screen.analytics.functions.RouteEffectivenessBalanceScreen
import org.group1.transport.ui.screen.analytics.functions.TransportTypeAnalyticsScreen
import org.group1.transport.ui.screen.analytics.functions.UserTripListScreen
import org.group1.transport.ui.screen.users.UsersScreen
import org.group1.transport.ui.screen.busstop.create.BusStopCreateScreen
import org.group1.transport.ui.screen.busstop.view.BusStopViewScreen
import org.group1.transport.ui.screen.busstops.BusStopsScreen
import org.group1.transport.ui.screen.login.LoginScreen
import org.group1.transport.ui.screen.transport.CheckRoute
import org.group1.transport.ui.screen.transport.LaikinasAutobusas // laikinas
import org.group1.transport.ui.screen.transport.NewRoute
import org.group1.transport.ui.screen.transport.EditRoute
import org.group1.transport.ui.settings.TransportScreen
import org.group1.transport.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable(route = "login") {
                        LoginScreen(navController) {
                            navController.navigate("route"){
                                popUpTo("login"){ inclusive = true}
                            }
                        }
                    }
                    composable(route = "busstops") {
                        BusStopsScreen(navController)
                    }
                    composable(route = "route") {
                        RouteScreen(navController)
                    }
                    composable(route = "support/setting") {
                        org.group1.transport.ui.screen.support.view.SupportSettingScreen()
                    }
                    composable(route = "support/notifications") {
                        org.group1.transport.ui.screen.support.view.SupportNotificationsScreen()
                    }
                    composable(route = "support/operator") {
                        org.group1.transport.ui.screen.support.view.SupportOperatorScreen()
                    }
                    composable(route = "support/help") {
                        org.group1.transport.ui.screen.support.view.SupportHelpChatScreen()
                    }
                    composable(route = "transport") {
                        TransportScreen(navController)
                    }
                    composable(route = "busstopCreate") {
                        BusStopCreateScreen(navController)
                    }
                    composable(route = "users") {
                        UsersScreen(navController)
                    }
                    composable(route = "analytics") {
                        AnalyticsScreen(navController)
                    }
                    composable(route = "analytics/BusStop") {
                        BusStopAnalyticsScreen(navController)
                    }
                    composable(route = "analytics/PeakHours") {
                        PeakHoursScreen(navController)
                    }
                    composable(route = "analytics/RouteEffectivenessBalance") {
                        RouteEffectivenessBalanceScreen(navController)
                    }
                    composable(route = "analytics/TransportType") {
                        TransportTypeAnalyticsScreen(navController)
                    }
                    composable(route = "analytics/TripList") {
                        UserTripListScreen(navController)
                    }
                    composable(route = "busstopView/{busstopId}") {
                        BusStopViewScreen(navController)
                    }
                    // laikinas
                    composable(route = "bus"){
                        LaikinasAutobusas(navController)
                    }
                    // laikinas gal
                    composable(route = "giveRoute"){
                        NewRoute(navController)
                    }
                    // laikinas gal
                    composable(route = "editRoute"){
                        EditRoute(navController)
                    }
                    // laikinas gal
                    composable(route = "checkRoute"){
                        CheckRoute(navController)
                    }
                    // laikinas gal
                    composable(route = "findFastest"){
                        RouteFinder(navController)
                    }
                }
            }
        }
    }
}
