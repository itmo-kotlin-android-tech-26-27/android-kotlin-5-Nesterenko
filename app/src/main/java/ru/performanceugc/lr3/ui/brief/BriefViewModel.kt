package ru.performanceugc.lr3.ui.brief

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.domain.BriefRules
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.BriefField
import ru.performanceugc.lr3.domain.model.BriefInput
import ru.performanceugc.lr3.navigation.BRIEF_ID

@HiltViewModel
class BriefViewModel @Inject constructor(
    private val repository: BriefRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val editId = savedState.get<String>(BRIEF_ID)
    private fun readInput() = BriefInput(
        title = savedState[BriefField.TITLE.name] ?: "",
        product = savedState[BriefField.PRODUCT.name] ?: "",
        goal = savedState[BriefField.GOAL.name] ?: "",
        budget = savedState[BriefField.BUDGET.name] ?: "",
    )

    private val mutableState = MutableStateFlow(
        BriefUiState(
            input = readInput(),
            isEditing = editId != null,
            isLoading = editId != null && !savedState.contains(BriefField.TITLE.name),
        ),
    )
    val state: StateFlow<BriefUiState> = mutableState

    init {
        if (editId != null && state.value.isLoading) loadBrief(editId)
    }

    private fun loadBrief(id: String) {
        viewModelScope.launch {
            try {
                val brief = repository.findBrief(id)
                if (brief == null) {
                    showUnavailable("Бриф уже удалён.")
                    return@launch
                }
                if (brief.selectedCreatorId != null) {
                    showUnavailable("По этому брифу уже оформлен заказ.")
                    return@launch
                }
                savedState[BriefField.TITLE.name] = brief.title
                savedState[BriefField.PRODUCT.name] = brief.product
                savedState[BriefField.GOAL.name] = brief.goal
                savedState[BriefField.BUDGET.name] = brief.budget.amount.toString()
                mutableState.update { it.copy(input = readInput(), isLoading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                showUnavailable("Не удалось открыть бриф. Попробуй вернуться к списку и открыть его снова.")
            }
        }
    }

    private fun showUnavailable(message: String) {
        mutableState.update { it.copy(isLoading = false, isUnavailable = true, storageError = message) }
    }

    fun update(field: BriefField, value: String) {
        savedState[field.name] = value
        mutableState.update {
            it.copy(input = readInput(), invalidFields = it.invalidFields - field, storageError = null)
        }
    }

    fun fillExample() {
        update(BriefField.TITLE, "Новый ритуал ухода")
        update(BriefField.PRODUCT, "Увлажняющая сыворотка")
        update(BriefField.GOAL, "Показать текстуру, нанесение и результат в коротком обзоре.")
        update(BriefField.BUDGET, "12000")
    }

    fun submit() {
        val current = state.value
        if (current.isLoading || current.isSaving || current.isUnavailable || current.savedBriefId != null) return
        val input = current.input
        val invalid = BriefRules.invalidFields(input)
        mutableState.value = current.copy(invalidFields = invalid, storageError = null)
        if (invalid.isNotEmpty()) return

        val budget = checkNotNull(BriefRules.parseBudget(input.budget))
        val existingId = editId ?: savedState.get<String>(CREATED_BRIEF_ID)
        val id = existingId ?: UUID.randomUUID().toString()
        val brief = Brief(id, input.title.trim(), input.product.trim(), input.goal.trim(), budget)
        mutableState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                if (existingId == null) {
                    repository.insertBrief(brief)
                } else if (!repository.updateBrief(brief)) {
                    showUnavailable("Бриф недоступен для редактирования. Проверь его в списке.")
                    return@launch
                }
                savedState[CREATED_BRIEF_ID] = id
                mutableState.update { it.copy(savedBriefId = id) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update { it.copy(storageError = "Не удалось сохранить бриф. Попробуй ещё раз.") }
            } finally {
                mutableState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onSavedBriefOpened() {
        mutableState.update { it.copy(savedBriefId = null) }
    }
}

private const val CREATED_BRIEF_ID = "createdBriefId"
