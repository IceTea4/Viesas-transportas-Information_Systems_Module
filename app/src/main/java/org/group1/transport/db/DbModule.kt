package org.group1.transport.db

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dbModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "org.aj.transport.v2.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    single {
        get<AppDatabase>().busstops()
    }

    single {
        get<AppDatabase>().routes()
    }

    single {
        get<AppDatabase>().users()
    }

    single {
        get<AppDatabase>().trips()
    }

    single {
        get<AppDatabase>().tickets()
    }

    single {
        get<AppDatabase>().vehicles()
    }

    single {
        get<AppDatabase>().messages()
    }

    single {
        get<AppDatabase>().userMessages()
    }

    single {
        get<AppDatabase>().routebusstops()
    }

    single {
        SessionManager
    }
}
