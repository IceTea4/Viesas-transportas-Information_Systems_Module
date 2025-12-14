package org.group1.transport.ui

import org.group1.transport.network.GeminiApiService
import org.group1.transport.ui.screen.analytics.functions.BusStopAnalyticsViewModel
import org.group1.transport.ui.screen.analytics.functions.PeakHoursViewModel
import org.group1.transport.ui.screen.analytics.functions.RouteEffectivenessBalanceViewModel
import org.group1.transport.ui.screen.analytics.functions.UserTripListViewModel
import org.group1.transport.ui.screen.analytics.functions.VehicleTypeAnalyticsViewModel
import org.group1.transport.ui.screen.users.UserAdminViewModel
import org.group1.transport.ui.screen.busstop.create.BusStopCreateModel
import org.group1.transport.ui.screen.busstop.view.BusStopViewModel
import org.group1.transport.ui.screen.busstops.BusStopsModel
import org.group1.transport.ui.screen.login.LoginViewModel
import org.group1.transport.ui.screen.route.RouteFinderViewModel
import org.group1.transport.ui.screen.support.view.HelpChatViewModel
import org.group1.transport.ui.screen.support.view.NotificationsViewModel
import org.group1.transport.ui.screen.support.view.SettingsViewModel
import org.group1.transport.ui.screen.support.view.SupportOperatorViewModel
import org.group1.transport.ui.screen.transport.*
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    // Gemini API Service
    single { GeminiApiService(androidContext()) }

    viewModel {
        BusStopCreateModel(get())
    }
    viewModel {
        BusStopsModel(get(), get())
    }
    viewModel {
        BusStopViewModel(get(), get())
    }
    viewModel {
        PeakHoursViewModel(get())
    }
    viewModel {
        BusStopAnalyticsViewModel(get())
    }
    viewModel {
        LoginViewModel(get())
    }
    viewModel {
        UserTripListViewModel(get())
    }
    viewModel {
        VehicleTypeAnalyticsViewModel(get())
    }
    viewModel {
        RouteEffectivenessBalanceViewModel(get())
    }
    viewModel {
        NotificationsViewModel(get(), get(), get())
    }
    viewModel {
        SettingsViewModel(get())
    }
    viewModel {
        SupportOperatorViewModel(get(), get(), get())
    }
    viewModel {
        HelpChatViewModel(get(), get(), get())
    }
    viewModel {
        NewRouteViewModel(get(), get(), get(), get())
    }
    viewModel {
        TransportViewModel(get(), get())
    }
    viewModel {
        CheckRouteViewModel(get(), get())
    }
    viewModel {
        EditRouteViewModel(get(), get(), get())
    }
    viewModel {
        VehicleCreationViewModel(get())
    }
    viewModel {
        RouteFinderViewModel(androidContext(), get(), get(), get(), get(), get(), get(), get())
    }
    viewModel {
        UserAdminViewModel(get())
    }
}
