package org.group1.transport

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
import org.group1.transport.ui.screen.transport.TransportScreen
import org.group1.transport.ui.theme.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.group1.transport.db.*
import org.group1.transport.notification.NotificationHelper
import org.group1.transport.notification.TripNotificationScheduler
import org.group1.transport.ui.screen.transport.VehicleCreationScreen
import org.koin.android.ext.android.inject
import java.time.LocalTime
import java.util.Calendar
import java.util.Date
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private val database: AppDatabase by inject()
    private val userDao: UserDao by inject()
    private val busStopDao: BusStopDao by inject()
    private val routeDao: RouteDao by inject()
    private val tripDao: TripDao by inject()
    private val ticketDao: TicketDao by inject()
    private val vehicleDao: VehicleDao by inject()
    private val messageDao: MessageDao by inject()
    private val userMessageDao: UserMessageDao by inject()

    private var initialRoute: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if we're opening from a notification
        handleNotificationIntent(intent)

        // --- Data Population ---
        CoroutineScope(Dispatchers.IO).launch {
            database.clearAllTables()
            populateDatabase()
        }

        // Start the notification scheduler
        val scheduler = TripNotificationScheduler(
            context = this,
            tripDao = tripDao,
            userDao = userDao,
            messageDao = messageDao,
            userMessageDao = userMessageDao
        )
        scheduler.schedulePeriodicCheck()

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val navController = rememberNavController()

                // Navigate to notifications screen if opened from notification
                androidx.compose.runtime.LaunchedEffect(initialRoute) {
                    initialRoute?.let { route ->
                        navController.navigate(route)
                        initialRoute = null
                    }
                }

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
                        org.group1.transport.ui.screen.support.view.SupportSettingScreen(navController = navController)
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
                    composable(route = "VehicleCreationScreen"){
                        VehicleCreationScreen(navController)
                    }
                    // laikinas gal
                    composable(
                        route = "check_route/{routeId}",
                        arguments = listOf(navArgument("routeId") { type =
                            NavType.IntType })
                    ) { backStackEntry ->
                        val routeId = backStackEntry.arguments?.getInt("routeId")
                        requireNotNull(routeId) { "routeId parameter was not found" }
                        CheckRoute(navController = navController, routeId = routeId)
                    }
                    // laikinas gal
                    composable(
                        route = "edit_route/{routeId}",
                        arguments = listOf(navArgument("routeId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val routeId = backStackEntry.arguments?.getInt("routeId")
                        requireNotNull(routeId) { "routeId parameter was not found" }
                        EditRoute(navController = navController, routeId = routeId)
                    }
                    // laikinas gal
                    composable(route = "findFastest"){
                        RouteFinder(navController)
                    }
                }
            }
        }
    }

    private suspend fun populateDatabase() {
        // 1. Add Users and capture their generated IDs
        val userIds = (1..10).map {
            userDao.insert(UserEntity(
                name = "User$it",
                surname = "Surname$it",
                email = "user$it@example.com",
                password = "password",
                username = "user$it",
                city = "City$it",
                address = "Address$it",
                notifications = it % 2 == 0,
                isBlocked = false,
                role = if (it == 1) Role.ADMINISTRATOR else Role.USER
            ))
        }

        // Insert some users for testing
        val testId = userDao.insert(UserEntity(
            name = "Adrijus",
            surname = "Palevičius",
            email = "Adrijus@gmail.com",
            password = "nelengvas",
            username = "4dr1jus",
            city = "Kaunas",
            address = "Kauno g. 20",
            notifications = false,
            isBlocked = false,
            role = Role.ADMINISTRATOR))

        val testId2 = userDao.insert(UserEntity(
            name = "AretasN",
            surname = "PupelisN",
            email = "thesatera27@gmail.com",
            password = "AretasN",
            username = "AretasN",
            city = "Kaunas",
            address = "Kauno g. 67",
            notifications = false,
            isBlocked = false,
            role = Role.USER))

        val testId3 = userDao.insert(UserEntity(
            name = "AretasA",
            surname = "PupelisA",
            email = "thesatera27@gmail.com",
            password = "AretasA",
            username = "AretasA",
            city = "Kaunas",
            address = "Kauno g. 67",
            notifications = false,
            isBlocked = false,
            role = Role.ADMINISTRATOR))

        // 2. Add Bus Stops
        val busStopIds = (1..20).map {
            busStopDao.insert(BusStopEntity(
                name = "Bus Stop $it",
                address = "Stop Address $it",
                latitude = 54.9 + it * 0.01,
                longitude = 23.9 + it * 0.01
            ))
        }

        // 3. Add Routes
        val routeIds = (1..2).map {
            routeDao.insert(RouteEntity(
                start = "Start Point $it",
                end = "End Point $it",
                totalDuration = Random.nextLong(1800, 7200),
                totalDistance = Random.nextDouble(5.0, 25.0)
            ))
        }

        // 4. Add Trips for random users
        val tripIds = (1..2).map {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 45))
            }
            tripDao.insert(TripEntity(
                startAddress = "Start Address For Trip $it",
                endAddress = "End Address For Trip $it",
                creationDate = calendar.time,
                departureTime = LocalTime.of(Random.nextInt(6, 22), Random.nextInt(0, 60)),
                arrivalTime = LocalTime.of(Random.nextInt(7, 23), Random.nextInt(0, 60)),
                duration = Random.nextInt(10, 60),
                distance = Random.nextDouble(2.0, 15.0),
                transferCount = Random.nextInt(0, 3),
                userId = userIds.random().toInt()
            ))
        }

        // 5. Add Vehicles
        tripIds.forEach { tripId ->
            val calendar = Calendar.getInstance().apply { add(Calendar.YEAR, -Random.nextInt(1, 10)) }
            vehicleDao.insert(VehicleEntity(
                number = "V${tripId}",
                year = calendar.time,
                seats = Random.nextInt(20, 50),
                standingSpots = Random.nextInt(10, 30),
                type = VehicleType.entries.random(),
                tripId = tripId.toInt(),
                routeId = routeIds.random().toInt()
            ))
        }

        // 6. Add Tickets for random users
        (1..100).map {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 40))
            }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(Random.nextInt(0, 24), Random.nextInt(0, 60)),
                activationDate = calendar.time,
                price = Random.nextDouble(1.0, 5.0),
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.entries.random(),
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.random().toInt(),
                userId = userIds.random().toInt()
            ))
        }

        // 7. Add specific trips for testing
        val testTripIds = (1..7).map {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -Random.nextInt(5, 50))
            }
            tripDao.insert(TripEntity(
                startAddress = "Home",
                endAddress = "Workplace $it",
                creationDate = calendar.time,
                departureTime = LocalTime.of(8, Random.nextInt(0, 30)),
                arrivalTime = LocalTime.of(9, Random.nextInt(0, 30)),
                duration = Random.nextInt(20, 40),
                distance = Random.nextDouble(5.0, 10.0),
                transferCount = Random.nextInt(0, 2),
                userId = testId.toInt()
            ))
        }

        // 8. Add tickets for testing
        testTripIds.forEach { tripId ->
             val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -Random.nextInt(1, 28))
            }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(Random.nextInt(7, 19), Random.nextInt(0, 60)),
                activationDate = calendar.time,
                price = 2.0,
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.ACTIVATED,
                tripId = tripId.toInt(),
                busStopId = busStopIds.random().toInt(),
                userId = testId.toInt()
            ))
        }

        // 9. Add 20 specific tickets for 19:30-20:00 peak hour testing
        (1..20).map {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 29))
            }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(19, Random.nextInt(30, 60)), // 19:30 - 19:59
                activationDate = calendar.time,
                price = 1.25,
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.ACTIVATED,
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.random().toInt(),
                userId = userIds.random().toInt()
            ))
        }

        // 10. Add data for Route Effectiveness testing
        if (routeIds.isNotEmpty() && userIds.isNotEmpty() && busStopIds.isNotEmpty()) {
            val targetRouteId = routeIds.first()
            val busyRides = listOf(
                Pair(10, LocalTime.of(8, 30)),
                Pair(15, LocalTime.of(17, 0)),
                Pair(20, LocalTime.of(18, 0))
            )

            busyRides.forEach { (daysAgo, departureTime) ->
                val rideDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }.time
                val newTripIds = (1..5).map {
                    tripDao.insert(TripEntity(
                        startAddress = "Overload Start",
                        endAddress = "Overload End",
                        creationDate = rideDate,
                        departureTime = departureTime,
                        arrivalTime = departureTime.plusHours(1),
                        duration = 60,
                        distance = 20.0,
                        transferCount = 1,
                        userId = userIds.random().toInt()
                    ))
                }

                newTripIds.forEach { tripId ->
                    vehicleDao.insert(VehicleEntity(
                        number = "BUSY-V-${tripId}",
                        year = Calendar.getInstance().apply{ add(Calendar.YEAR, -2)}.time,
                        seats = 30,
                        standingSpots = 20,
                        type = VehicleType.BUS,
                        tripId = tripId.toInt(),
                        routeId = null
                    ))

                    ticketDao.insert(TicketEntity(
                        activationTime = departureTime,
                        activationDate = rideDate,
                        price = 1.0,
                        expiryDate = Date(rideDate.time + 3600000),
                        status = Status.ACTIVATED,
                        tripId = tripId.toInt(),
                        busStopId = busStopIds.random().toInt(),
                        userId = userIds.random().toInt()
                    ))
                }
            }
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.action == NotificationHelper.NOTIFICATION_ACTION) {
            initialRoute = intent.getStringExtra("navigate_to")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }
}
