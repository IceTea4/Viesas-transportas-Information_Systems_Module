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
                    startDestination = "route"
                ) {
                    composable(route = "busstops") {
                        BusStopsScreen(navController)
                    }
                    composable(route = "route") {
                        RouteScreen(navController)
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
                    composable(route = "analytics/busstop") {
                        BusStopAnalyticsScreen(navController)
                    }
                    composable(route = "analytics/peakhours") {
                        PeakHoursScreen(navController)
                    }
                    composable(route = "analytics/routeeffectivenessbalance") {
                        RouteEffectivenessBalanceScreen(navController)
                    }
                    composable(route = "analytics/transporttypeanalytics") {
                        TransportTypeAnalyticsScreen(navController)
                    }
                    composable(route = "analytics/usertriplist") {
                        UserTripListScreen(navController)
                    }
                    composable(route = "busstopView/{busstopId}") {
                        BusStopViewScreen(navController)
                    }
                }
            }
        }
    }
}
