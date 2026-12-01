package com.example.dogbreeds.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dogbreeds.data.repository.DogRepository
import com.example.dogbreeds.domain.Breed
import com.example.dogbreeds.domain.toDomain
import java.io.IOException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * Exposes one reactive state for the list and keeps the search, refresh and
 * favourite concerns out of the composables.
 */
class BreedViewModel(
    private val repository: DogRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)

    /** One-off messages (refresh failures, favourite errors) shown in a Snackbar. */
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    /** Everything currently cached, regardless of the search query. */
    val breeds: StateFlow<List<Breed>> = repository.observeBreeds()
        .map { entities ->
            entities.map { entity -> entity.toDomain(repository.galleryFor(entity.id)) }
        }
        .catch { _events.emit("Не удалось прочитать локальную базу данных") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    val favorites: StateFlow<List<Breed>> = breeds
        .map { all -> all.filter(Breed::isFavorite) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    /**
     * Search filtering happens in the ViewModel: the DB flow and the query flow
     * are combined, so every keystroke produces a new immutable UI state.
     */
    val uiState: StateFlow<UiState> = combine(
        breeds,
        _searchQuery,
        _isRefreshing,
        _syncError
    ) { allBreeds, query, refreshing, error ->
        val trimmedQuery = query.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            allBreeds
        } else {
            allBreeds.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
        }

        when {
            allBreeds.isEmpty() && refreshing -> UiState.Loading
            allBreeds.isEmpty() && error != null -> UiState.Error(error)
            filtered.isEmpty() -> UiState.Empty(isSearchResult = trimmedQuery.isNotEmpty())
            else -> UiState.Success(filtered)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading
    )

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    /**
     * Pull-to-refresh and retry share this method. Room keeps showing cached
     * data while the request is in flight; the cache is replaced only on success.
     */
    fun refresh() {
        if (_isRefreshing.value) return

        _isRefreshing.value = true
        _syncError.value = null

        viewModelScope.launch {
            val result = repository.refreshBreeds()
            _isRefreshing.value = false

            result.onFailure { throwable ->
                val message = throwable.toUserMessage()
                _syncError.value = message

                val hasCache = repository.cachedCount() > 0
                _events.emit(
                    if (hasCache) {
                        "$message. Показаны сохранённые данные."
                    } else {
                        "Не удалось загрузить породы: $message"
                    }
                )
            }
        }
    }

    fun toggleFavorite(breedId: Int, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(breedId, !currentStatus)
                .onFailure { _events.emit("Не удалось изменить избранное") }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is IOException -> "Нет подключения к интернету"
        is HttpException -> "Ошибка сервера (${code()})"
        else -> message ?: "Неизвестная ошибка"
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(repository: DogRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { BreedViewModel(repository) }
        }
    }
}

sealed interface UiState {
    data object Loading : UiState
    data class Success(val breeds: List<Breed>) : UiState
    data class Error(val message: String) : UiState
    data class Empty(val isSearchResult: Boolean) : UiState
}
