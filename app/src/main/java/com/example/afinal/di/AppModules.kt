package com.example.afinal.di

import androidx.room.Room
import com.example.afinal.data.db.AppDatabase
import com.example.afinal.data.db.MIGRATION_1_2
import com.example.afinal.data.repository.MediaRepositoryImpl
import com.example.afinal.domain.repository.MediaRepository
import com.example.afinal.domain.usecase.*
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.model.MediaType
import com.example.afinal.presentation.viewmodel.*
import com.example.afinal.R
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

// SOLID: Dependency Inversion — all dependencies wired through Koin

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "gallery_db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }
    single { get<AppDatabase>().mediaDao() }
}

val repositoryModule = module {
    single<MediaRepository> {
        MediaRepositoryImpl(
            dao = get(),
            seedData = provideSeedData()
        )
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

val appModules = listOf(
    databaseModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)

private fun provideSeedData(): List<MediaItem> = listOf(
    MediaItem("img1", "City Photo",    MediaType.IMAGE, R.drawable.a1, "A bustling city skyline."),
    MediaItem("img2", "Nature Photo",  MediaType.IMAGE, R.drawable.a2, "Serene nature landscape."),
    MediaItem("img3", "Minimal Photo", MediaType.IMAGE, R.drawable.a3, "Clean minimalist shot."),
    MediaItem("vid1", "Short Video 1", MediaType.VIDEO, R.raw.video_1, "Sample clip #1."),
    MediaItem("vid2", "Short Video 2", MediaType.VIDEO, R.raw.video_2, "Sample clip #2.")
)
