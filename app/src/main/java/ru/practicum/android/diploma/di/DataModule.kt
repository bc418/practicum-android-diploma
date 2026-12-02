package ru.practicum.android.diploma.di

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.practicum.android.diploma.data.db.AppDatabase
import ru.practicum.android.diploma.data.db.dao.FavoriteVacancyDao
import ru.practicum.android.diploma.data.network.NetworkClient
import ru.practicum.android.diploma.data.network.NetworkConnectionChecker
import ru.practicum.android.diploma.data.network.RetrofitNetworkClient

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "database.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single<FavoriteVacancyDao> {
        get<AppDatabase>().favoriteVacancyDao()
    }

    single { NetworkConnectionChecker(androidContext()) }
    single<NetworkClient> { RetrofitNetworkClient(get()) }
}
