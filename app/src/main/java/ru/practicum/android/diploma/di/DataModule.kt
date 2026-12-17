package ru.practicum.android.diploma.di

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import ru.practicum.android.diploma.data.db.AppDatabase
import ru.practicum.android.diploma.data.db.FAVORITES_MIGRATION_2_3
import ru.practicum.android.diploma.data.db.dao.FavoriteVacancyDao
import ru.practicum.android.diploma.data.mapper.FavoritesVacancyMapper
import ru.practicum.android.diploma.data.mapper.VacancyDetailsMapper
import ru.practicum.android.diploma.data.mapper.VacancyMapper
import ru.practicum.android.diploma.data.network.NetworkClient
import ru.practicum.android.diploma.data.network.NetworkConnectionChecker
import ru.practicum.android.diploma.data.network.RetrofitFactory
import ru.practicum.android.diploma.data.network.RetrofitNetworkClient
import ru.practicum.android.diploma.data.network.VacancyApi
import ru.practicum.android.diploma.data.repository.FavoritesVacancyRepositoryImpl
import ru.practicum.android.diploma.data.repository.FilterRepositoryImpl
import ru.practicum.android.diploma.data.repository.VacancyDetailsRepositoryImpl
import ru.practicum.android.diploma.data.repository.VacancyRepositoryImpl
import ru.practicum.android.diploma.data.storage.FilterStorage
import ru.practicum.android.diploma.domain.api.FavoritesRepository
import ru.practicum.android.diploma.domain.api.FilterRepository
import ru.practicum.android.diploma.domain.api.VacancyDetailsRepository
import ru.practicum.android.diploma.domain.api.VacancyRepository

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "database.db"
        )
            .addMigrations(FAVORITES_MIGRATION_2_3)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single<FavoriteVacancyDao> {
        get<AppDatabase>().favoriteVacancyDao()
    }

    single { NetworkConnectionChecker(androidContext()) }
    single<NetworkClient> { RetrofitNetworkClient(get()) }

    single { RetrofitFactory.create() }
    single<VacancyApi> { get<Retrofit>().create(VacancyApi::class.java) }
    single { VacancyMapper() }
    single<VacancyRepository> { VacancyRepositoryImpl(get(), get(), get()) }

    single { VacancyDetailsMapper() }
    single<VacancyDetailsRepository> { VacancyDetailsRepositoryImpl(get(), get(), get()) }

    single { FavoritesVacancyMapper() }
    single<FavoritesRepository> { FavoritesVacancyRepositoryImpl(get(), get()) }

    single { FilterStorage(androidContext()) }
    single<FilterRepository> { FilterRepositoryImpl(get()) }
}
