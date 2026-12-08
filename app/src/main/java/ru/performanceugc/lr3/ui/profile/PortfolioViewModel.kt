package ru.performanceugc.lr3.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.data.PortfolioRepository
import ru.performanceugc.lr3.domain.isWebLink
import ru.performanceugc.lr3.navigation.CREATOR_ID

@HiltViewModel
class PortfolioViewModel @Inject constructor(
    briefs: BriefRepository,
    private val repository: PortfolioRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val creatorId: String = checkNotNull(savedState[CREATOR_ID])
    val creator = checkNotNull(briefs.creators.find { it.id == creatorId })
    val publishing = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    val works = repository.observeWorks(creatorId)
        .map { PortfolioUiState(it, isLoading = false) }
        .catch { emit(PortfolioUiState(isLoading = false, readFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PortfolioUiState())

    fun publish(title: String, description: String, url: String, onSaved: () -> Unit) {
        if (publishing.value || title.isBlank() || !isWebLink(url)) return
        publishing.value = true
        error.value = null
        viewModelScope.launch {
            try {
                repository.publish(creatorId, title, description, url)
                onSaved()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error.value = "Не удалось добавить работу. Попробуй ещё раз."
            } finally {
                publishing.value = false
            }
        }
    }
}
