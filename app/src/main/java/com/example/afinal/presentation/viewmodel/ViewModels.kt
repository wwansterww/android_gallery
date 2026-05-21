package com.example.afinal.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.usecase.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// ─── Folders ────────────────────────────────────────────────────────────────

data class FoldersUiState(
    val imageCount: Int = 0,
    val videoCount: Int = 0,
    val favoriteCount: Int = 0,
    val appTitle: String = "Gallery",   // from Remote Config
    val isLoading: Boolean = true
)

class FoldersViewModel(
    private val getAllMedia: GetAllMediaUseCase,
    private val getFavorites: GetFavoritesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoldersUiState())
    val uiState: StateFlow<FoldersUiState> = _uiState.asStateFlow()

    init {
        loadRemoteConfig()
        viewModelScope.launch {
            combine(getAllMedia(), getFavorites()) { all, favs ->
                FoldersUiState(
                    imageCount = all.count { it.type == com.example.afinal.domain.model.MediaType.IMAGE },
                    videoCount = all.count { it.type == com.example.afinal.domain.model.MediaType.VIDEO },
                    favoriteCount = favs.size,
                    appTitle = _uiState.value.appTitle,
                    isLoading = false
                )
            }.collect { _uiState.value = it }
        }
    }

    private fun loadRemoteConfig() {
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        remoteConfig.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 })
        remoteConfig.setDefaultsAsync(mapOf("app_title" to "Gallery"))
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val title = remoteConfig.getString("app_title")
                _uiState.update { it.copy(appTitle = title) }
            }
        }
    }
}

// ─── Images ─────────────────────────────────────────────────────────────────

data class MediaListUiState(
    val items: List<MediaItem> = emptyList(),
    val isLoading: Boolean = true
)

class ImagesViewModel(
    private val getImages: GetImagesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MediaListUiState())
    val uiState: StateFlow<MediaListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getImages().collect { items ->
                _uiState.value = MediaListUiState(items = items, isLoading = false)
            }
        }
    }

    fun onToggleFavorite(id: String) {
        viewModelScope.launch { toggleFavorite(id) }
    }
}

// ─── Videos ─────────────────────────────────────────────────────────────────

class VideosViewModel(
    private val getVideos: GetVideosUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MediaListUiState())
    val uiState: StateFlow<MediaListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getVideos().collect { items ->
                _uiState.value = MediaListUiState(items = items, isLoading = false)
            }
        }
    }

    fun onToggleFavorite(id: String) {
        viewModelScope.launch { toggleFavorite(id) }
    }
}

// ─── Favorites ──────────────────────────────────────────────────────────────

class FavoritesViewModel(
    private val getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MediaListUiState())
    val uiState: StateFlow<MediaListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFavorites().collect { items ->
                _uiState.value = MediaListUiState(items = items, isLoading = false)
            }
        }
    }

    fun onToggleFavorite(id: String) {
        viewModelScope.launch { toggleFavorite(id) }
    }
}

// ─── Detail ─────────────────────────────────────────────────────────────────

data class DetailUiState(
    val item: MediaItem? = null,
    val isLoading: Boolean = true
)

class DetailViewModel(
    private val mediaId: String,
    private val getMediaById: GetMediaByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val item = getMediaById(mediaId)
            _uiState.value = DetailUiState(item = item, isLoading = false)
        }
    }
}

// ─── Map (Lab 6) ─────────────────────────────────────────────────────────────

data class MapUiState(
    val currentTime: String = "",
    val latitude: Double = 43.2220,  // Almaty default
    val longitude: Double = 76.8512
)

class MapViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss\ndd MMM yyyy")

    init {
        startClock()
    }

    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                _uiState.update { it.copy(currentTime = LocalDateTime.now().format(formatter)) }
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    fun updateLocation(lat: Double, lng: Double) {
        _uiState.update { it.copy(latitude = lat, longitude = lng) }
    }
}

// ─── Auth (Lab 11) ───────────────────────────────────────────────────────────

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val email: String?) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
    object LoggedOut : AuthUiState()
}

class AuthViewModel(private val app: Application) : AndroidViewModel(app) {

    private val auth: FirebaseAuth = Firebase.auth

    private val _uiState = MutableStateFlow<AuthUiState>(
        if (auth.currentUser != null)
            AuthUiState.Success(auth.currentUser?.email)
        else
            AuthUiState.Idle
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _uiState.value = AuthUiState.Success(auth.currentUser?.email)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Sign in failed")
            }
        }
    }

    fun registerWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                _uiState.value = AuthUiState.Success(auth.currentUser?.email)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _uiState.value = AuthUiState.LoggedOut
    }

    fun resetError() {
        _uiState.value = AuthUiState.Idle
    }
}
