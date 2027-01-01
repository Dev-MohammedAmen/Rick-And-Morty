package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.repository.RickAndMortyRepository
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val repository: RickAndMortyRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState(loading = true))
    val state = _state.asStateFlow()

    private var loadedSearch = ""
    private var nextPageJob: Job? = null

    init {
        viewModelScope.launch {
            _state
                .map { it.search to it.statusFilter }
                .distinctUntilChanged()
                .debounce { (search, _) -> if (search == loadedSearch) 0L else 450L }
                .collectLatest { loadFirstPage() }
        }
    }

    fun onAction(action: CharacterListAction) {
        when (action) {
            is CharacterListAction.OnSearchChanged ->
                _state.update { it.copy(search = action.search) }

            is CharacterListAction.OnStatusFilterChanged ->
                _state.update { it.copy(statusFilter = action.filter) }

            CharacterListAction.OnRetry ->
                viewModelScope.launch { loadFirstPage() }

            CharacterListAction.OnNextPageRequested ->
                loadNextPage()
        }
    }

    private suspend fun loadFirstPage() {
        // A page still in flight belongs to the previous query and must not be appended.
        nextPageJob?.cancel()
        val query = _state.value
        loadedSearch = query.search
        _state.update {
            it.copy(loading = true, loadingMore = false, error = null, page = 1, next = true)
        }
        when (val result = repository.getCharactersByName(page = 1, name = query.search.trim(), status = query.statusFilter.query.ifEmpty { null })) {
            is Result.Success -> _state.update {
                it.copy(loading = false, characters = result.data, next = result.data.isNotEmpty())
            }
            is Result.Failure -> _state.update {
                it.copy(loading = false, characters = emptyList(), error = result.error, next = false)
            }
        }
    }

    private fun loadNextPage() {
        val current = _state.value
        if (current.loading || current.loadingMore || !current.next || current.characters.isEmpty()) return

        nextPageJob = viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            val nextPage = current.page + 1
            when (val result = repository.getCharactersByName(page = nextPage, name = current.search.trim(), status = current.statusFilter.query.ifEmpty { null })) {
                is Result.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        page = nextPage,
                        characters = (it.characters + result.data).distinctBy { c -> c.id },
                        next = result.data.isNotEmpty()
                    )
                }
                is Result.Failure -> _state.update {
                    it.copy(loadingMore = false, next = false)
                }
            }
        }
    }
}
