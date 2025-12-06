package org.group1.transport.ui

import org.group1.transport.ui.screen.analytics.functions.BusStopAnalyticsViewModel
import org.group1.transport.ui.screen.analytics.functions.PeakHoursViewModel
import org.group1.transport.ui.screen.analytics.functions.RouteEffectivenessBalanceViewModel
import org.group1.transport.ui.screen.analytics.functions.UserTripListViewModel
import org.group1.transport.ui.screen.analytics.functions.VehicleTypeAnalyticsViewModel
import org.group1.transport.ui.screen.busstop.create.BusStopCreateModel
import org.group1.transport.ui.screen.busstop.view.BusStopViewModel
import org.group1.transport.ui.screen.busstops.BusStopsModel
import org.group1.transport.ui.screen.login.LoginViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    viewModel {
        BusStopCreateModel(get(), get())
    }
    viewModel {
        BusStopsModel(get())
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
}
