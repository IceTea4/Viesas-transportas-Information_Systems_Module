package org.group1.transport.ui.screen.analytics.functions

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val analyticsModule = module {
    single {
        AnalyticsService(get(), get(), get(), get(), get())
    }

    viewModel {
        PeakHoursViewModel(get())
    }
    
    viewModel {
        VehicleTypeAnalyticsViewModel(get())
    }

    viewModel {
        RouteEffectivenessBalanceViewModel(get())
    }
}
