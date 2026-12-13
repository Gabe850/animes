package com.gabe850.animes.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabe850.core.models.Anime
import com.gabe850.core.repository.AnimeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface HomeState {
    data object Loading : HomeState
    data class Success(
        val trending: List<Anime>,
        val season: List<Anime>,
        val popular: List<Anime>
    ) : HomeState
    data class Error(val message: String) : HomeState
}

/** Guarda os dados da tela; sobrevive quando o celular gira. */
class HomeViewModel : ViewModel() {

    private val repository = AnimeRepository()

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = HomeState.Loading
            try {
                // As três buscas rodam ao mesmo tempo
                val result = coroutineScope {
                    val trending = async { repository.trending() }
                    val season = async { repository.currentSeason() }
                    val popular = async { repository.popular() }
                    HomeState.Success(trending.await(), season.await(), popular.await())
                }
                _state.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = HomeState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }
}
