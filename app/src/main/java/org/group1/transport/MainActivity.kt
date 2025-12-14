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
    private val routeBusStopDao: RouteBusStopDao by inject()

    private var initialRoute: String? = null
    private var pendingNavigationRoute: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if we're opening from a notification
        handleNotificationIntent(intent)

        // --- Data Population ---
        CoroutineScope(Dispatchers.IO).launch {
            database.clearAllTables()
            //populateDatabase()
            populateDatabaseForTesting()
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

                // Navigate to notifications screen if opened from notification AND user is logged in
                androidx.compose.runtime.LaunchedEffect(initialRoute) {
                    initialRoute?.let { route ->
                        // Check if user is already logged in
                        val userId = SessionManager.loggedInUserId.value
                        if (userId != null) {
                            // User is logged in, navigate directly to notifications
                            navController.navigate(route) {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                        // If not logged in, the LoginScreen will handle navigation after login
                        // Store the route for after login
                        pendingNavigationRoute = route
                        initialRoute = null
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable(route = "login") {
                        LoginScreen(navController) {
                            // After successful login, check if there's a pending route from notification
                            val pendingRoute = pendingNavigationRoute
                            pendingNavigationRoute = null

                            if (pendingRoute != null) {
                                navController.navigate(pendingRoute) {
                                    popUpTo("login") { inclusive = true }
                                }
                            } else {
                                navController.navigate("route") {
                                    popUpTo("login") { inclusive = true }
                                }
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
                        org.group1.transport.ui.screen.support.view.SupportNotificationsScreen(navController = navController)
                    }
                    composable(route = "support/operator") {
                        org.group1.transport.ui.screen.support.view.SupportOperatorScreen()
                    }
                    composable(route = "support/help") {
                        org.group1.transport.ui.screen.support.view.SupportHelpChatScreen(navController = navController)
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

    /*private suspend fun populateDatabase() {
        // ...
    }*/

    private suspend fun populateDatabaseForTesting() {
        // ------------------------------------------------
        // --- INSERTING MAIN USERS ---
        val testId0 = userDao.insert(UserEntity(
            name = "Adrijus",
            surname = "Palevičius",
            email = "AdrijusA@gmail.com",
            password = "nelengvas",
            username = "4dr1jusA",
            city = "Kaunas",
            address = "Kauno g. 20",
            notifications = false,
            isBlocked = false,
            role = Role.ADMINISTRATOR))

        val testId1 = userDao.insert(UserEntity(
            name = "Adrijus",
            surname = "Palevičius",
            email = "AdrijusU@gmail.com",
            password = "nelengvas",
            username = "4dr1jusU",
            city = "Kaunas",
            address = "Kauno g. 20",
            notifications = false,
            isBlocked = false,
            role = Role.USER))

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
        // ------------------------------------------------
        // --- ADDING FILLER DATA TO TEST THE SYSTEM ---
        //  5 random users
        val randomUserIds = (1..5).map {
            userDao.insert(UserEntity(
                name = "User$it",
                surname = "Surname$it",
                email = "user$it@example.com",
                password = "password",
                username = "user$it",
                city = "City$it",
                address = "Address$it",
                notifications = false,
                isBlocked = false,
                role = Role.USER))
        }
        val allUserIds = listOf(testId0, testId1, testId2, testId3) + randomUserIds


        // 20 random bus stops
        val busStopIds = (1..20).map {
            busStopDao.insert(BusStopEntity(
                name = "Bus Stop $it",
                address = "Stop Address $it",
                latitude = 54.9 + it * 0.01,
                longitude = 23.9 + it * 0.01))
        }

        // 100 random trips
        val tripIds = (1..100).map {
            tripDao.insert(TripEntity(
                startAddress = "Start Address $it",
                endAddress = "End Address $it",
                creationDate = Date(),
                departureTime = LocalTime.now(),
                arrivalTime = LocalTime.now().plusMinutes(1),
                duration = 60,
                distance = 10.0,
                transferCount = 1,
                userId = allUserIds.random().toInt()))
        }
        
        // 10 random routes
        val routeIds = (1..10).map {
            routeDao.insert(RouteEntity(
                start = "Start Point $it",
                end = "End Point $it",
                totalDuration = Random.nextLong(1800, 7200),
                totalDistance = Random.nextDouble(5.0, 25.0)
            ))
        }

        // Create a specific route from Bus Stop 1 to Bus Stop 10
        val testRouteId = routeDao.insert(RouteEntity(
            start = "Bus Stop 1",
            end = "Bus Stop 10",
            totalDuration = 600L, // 10 minutes
            totalDistance = 5.0 // 5 km
        )).toInt()

        // Add only Bus Stop 1 and Bus Stop 10 to this route
        routeBusStopDao.insert(RouteBusStopEntity(
            routeStopNumber = 1,
            distanceToNext = 5.0,
            timeToNext = 600L,
            routeId = testRouteId,
            busStopId = busStopIds[0].toInt() // Bus Stop 1
        ))
        routeBusStopDao.insert(RouteBusStopEntity(
            routeStopNumber = 2,
            distanceToNext = 0.0,
            timeToNext = 0L,
            routeId = testRouteId,
            busStopId = busStopIds[9].toInt() // Bus Stop 10
        ))

        // Create a vehicle for this test route
        vehicleDao.insert(VehicleEntity(
            number = "TEST-1-10",
            year = Calendar.getInstance().time,
            seats = 40,
            standingSpots = 20,
            type = VehicleType.BUS,
            tripId = tripIds.first().toInt(),
            routeId = testRouteId
        ))

        // 10 random vehicles
        val vehicleIds = (1..10).map {
            val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 40)) }
            vehicleDao.insert(VehicleEntity(
                number = "ABC-$it",
                year = calendar.time,
                seats = 30,
                standingSpots = 10,
                type = VehicleType.entries.random(),
                tripId = tripIds.random().toInt(),
                routeId = routeIds.random().toInt()
            ))
        }


        // 100 random tickets
        (1..100).forEach {
            val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 40)) }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(Random.nextInt(0, 24), Random.nextInt(0, 60)),
                activationDate = calendar.time,
                price = Random.nextDouble(1.0, 5.0),
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.entries.random(),
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.random().toInt(),
                userId = allUserIds.random().toInt()
            ))
        }


        // ------------------------------------------------
        // --- SPECIFIC TESTS ---
        // 20 specific tickets to test Peak Hours (19:00 - 19:30)
        (1..20).forEach {
            val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 29)) }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(19, Random.nextInt(0, 30)), // 19:00 - 19:29
                activationDate = calendar.time,
                price = 1.75,
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.ACTIVATED,
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.random().toInt(),
                userId = allUserIds.random().toInt()
            ))
        }

        // 20 specific tickets to test Bus Stop Popularity (Bus Stop 1)
        (1..20).forEach {
            val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 29)) }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(Random.nextInt(0, 24), Random.nextInt(0, 60)),
                activationDate = calendar.time,
                price = Random.nextDouble(1.0, 5.0),
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.ACTIVATED,
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.first().toInt(),
                userId = allUserIds.random().toInt()
            ))
        }

        // 10 tickets to test User Trip List (4dr1jusA)
        (1..10).forEach {
            val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -Random.nextInt(0, 29)) }
            ticketDao.insert(TicketEntity(
                activationTime = LocalTime.of(Random.nextInt(0, 24), Random.nextInt(0, 60)),
                activationDate = calendar.time,
                price = Random.nextDouble(1.0, 5.0),
                expiryDate = Date(calendar.time.time + 3600000),
                status = Status.ACTIVATED,
                tripId = tripIds.random().toInt(),
                busStopId = busStopIds.first().toInt(),
                userId = allUserIds.first().toInt()
            ))
        }

        // Route Effectiveness Test Data
        if (routeIds.isNotEmpty() && allUserIds.isNotEmpty()) {
            val targetRouteId = routeIds.first()
            val busyRides = listOf(
                Pair(10, LocalTime.of(8, 30)),
                Pair(15, LocalTime.of(17, 0)),
                Pair(20, LocalTime.of(18, 0))
            )

            busyRides.forEach { (daysAgo, departureTime) ->
                val rideDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }.time
                
                // Create 55 user trips for the same physical ride
                val newTripIds = (1..47).map {
                    tripDao.insert(TripEntity(
                        startAddress = "Overload Start",
                        endAddress = "Overload End",
                        creationDate = rideDate,
                        departureTime = departureTime,
                        arrivalTime = departureTime.plusHours(1),
                        duration = 60,
                        distance = 20.0,
                        transferCount = 1,
                        userId = allUserIds.random().toInt()
                    ))
                }

                // Create a vehicle and tickets for each trip
                newTripIds.forEach { tripId ->
                    vehicleDao.insert(VehicleEntity(
                        number = "BUSY-V-${tripId}",
                        year = Calendar.getInstance().apply{ add(Calendar.YEAR, -2)}.time,
                        seats = 30,
                        standingSpots = 20,
                        type = VehicleType.BUS,
                        tripId = tripId.toInt(),
                        routeId = targetRouteId.toInt()
                    ))

                    ticketDao.insert(TicketEntity(
                        activationTime = departureTime,
                        activationDate = rideDate,
                        price = 1.0,
                        expiryDate = Date(rideDate.time + 3600000),
                        status = Status.ACTIVATED,
                        tripId = tripId.toInt(),
                        busStopId = busStopIds.random().toInt(),
                        userId = allUserIds.random().toInt()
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
