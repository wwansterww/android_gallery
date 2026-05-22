package com.example.afinal.di

import androidx.room.Room
import com.example.afinal.data.db.AppDatabase
import com.example.afinal.data.db.MIGRATION_1_2
import com.example.afinal.data.db.MIGRATION_2_3
import com.example.afinal.data.repository.MediaRepositoryImpl
import com.example.afinal.domain.repository.MediaRepository
import com.example.afinal.domain.usecase.*
import com.example.afinal.presentation.viewmodel.*
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "gallery_db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration() // на случай непредвиденных изменений
            .build()
    }
    single { get<AppDatabase>().mediaDao() }
}

val repositoryModule = module {
    single<MediaRepository> {
        MediaRepositoryImpl(dao = get(), context = androidContext())
    }
}

val useCaseModule = module {
    factory { GetAllMediaUseCase(get()) }
    factory { GetImagesUseCase(get()) }
    factory { GetVideosUseCase(get()) }
    factory { GetFavoritesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { GetMediaByIdUseCase(get()) }
}

val viewModelModule = module {
    viewModel { FoldersViewModel(get(), get()) }
    viewModel { ImagesViewModel(get(), get()) }
    viewModel { VideosViewModel(get(), get()) }
    viewModel { FavoritesViewModel(get(), get()) }
    viewModel { (mediaId: String) -> DetailViewModel(mediaId, get()) }
    viewModel { MapViewModel() }
    viewModel { AuthViewModel(get()) }
}

val appModules = listOf(databaseModule, repositoryModule, useCaseModule, viewModelModule)