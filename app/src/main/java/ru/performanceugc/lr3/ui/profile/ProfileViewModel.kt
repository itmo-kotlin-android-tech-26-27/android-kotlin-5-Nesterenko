package ru.performanceugc.lr3.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.data.PortfolioRepository
import ru.performanceugc.lr3.domain.BriefRules
import ru.performanceugc.lr3.navigation.BRIEF_ID
import ru.performanceugc.lr3.navigation.CREATOR_ID

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: BriefRepository,
    portfolio: PortfolioRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val creator = repository.creators.find { it.id == savedState.get<String>(CREATOR_ID) }
    private val briefId = savedState.get<String>(BRIEF_ID)
    val project = creator?.projects?.find { it.id == savedState.get<String>("projectId") }
    val works = (creator?.id?.let(portfolio::observeWorks) ?: flowOf(emptyList()))
        .map { PortfolioUiState(it, isLoading = false) }
        .catch { emit(PortfolioUiState(isLoading = false, readFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PortfolioUiState())
    private val storageError = MutableStateFlow<String?>(null)
    private var selectionJob: Job? = null
    private val initial = ProfileUiState(null, creator, false, isLoading = briefId != null)

    val state = (briefId?.let(repository::observeBrief) ?: flowOf(null))
        .map { brief ->
            ProfileUiState(brief, creator, brief != null && creator != null && BriefRules.fitsBudget(brief, creator))
        }
        .catch { emit(initial.copy(isLoading = false, readFailed = true)) }
        .combine(storageError) { profile, error -> profile.copy(storageError = error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    fun confirm() {
        val author = creator ?: return
        val brief = state.value.brief ?: return
        if (selectionJob?.isActive == true || !state.value.fitsBudget || brief.selectedCreatorId != null) return
        storageError.value = null
        selectionJob = viewModelScope.launch {
            try {
                if (!repository.selectCreator(brief.id, author.id)) {
                    storageError.value = "Бриф изменился. Проверь его бюджет и статус."
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                storageError.value = "Не удалось сохранить выбор. Попробуй ещё раз."
            }
        }
    }
}
