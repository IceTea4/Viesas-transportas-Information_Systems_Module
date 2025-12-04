package org.group1.transport.ui.screen.analytics.functions

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val analyticsModule = module {
    single {
        AnalyticsService(get(), get())
    }

    viewModel {
        PeakHoursViewModel(get())
    }
}
