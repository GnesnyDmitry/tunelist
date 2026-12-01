package dev.gnesny.tunelist.di

import android.content.Context
import com.google.gson.Gson
import dev.gnesny.tunelist.App
import dev.gnesny.tunelist.search.data.DtoTrackMapper
import dev.gnesny.tunelist.search.data.GsonConverter
import dev.gnesny.tunelist.search.data.LocalTrackStorage
import dev.gnesny.tunelist.search.data.TrackRepositoryImpl
import dev.gnesny.tunelist.search.data.network.ITunesSearchApi
import dev.gnesny.tunelist.search.data.network.NetworkClient
import dev.gnesny.tunelist.search.data.network.RetrofitNetworkClient
import dev.gnesny.tunelist.search.domain.TrackInteractorImpl
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.search.presentation.SearchViewModel
import dev.gnesny.tunelist.search.ui.SearchScreenUiStateMapper
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val searchModule = module {

    viewModel<SearchViewModel> {
        SearchViewModel(
            searchInteractor = get(),
            searchScreenUiStateMapper = SearchScreenUiStateMapper(),
        )
    }

    single<TrackInteractor> {
        TrackInteractorImpl(
            repository = get(),
        )
    }

    single<TrackRepository> {
        TrackRepositoryImpl(
            networkClient = get(),
            dtoTrackMapper = get(),
            localTrackStorage = get(),
        )
    }

    single<NetworkClient> {
        RetrofitNetworkClient(
            imdbService = get(),
            context = get(),
        )
    }

    factory<DtoTrackMapper> {
        DtoTrackMapper()
    }

    single<LocalTrackStorage> {
        LocalTrackStorage(
            gsonConverter = get(),
            sharedPreferences = get(),
        )
    }

    single {
        androidContext()
            .getSharedPreferences("app_preference", Context.MODE_PRIVATE)
    }

    factory { Gson() }

    single<GsonConverter> {
        GsonConverter(
            gson = get(),
        )
    }

    single<ITunesSearchApi> {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ITunesSearchApi::class.java)
    }

    single<App> {
        App.instance
    }
}
