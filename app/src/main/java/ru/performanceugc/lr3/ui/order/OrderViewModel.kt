package ru.performanceugc.lr3.ui.order

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.data.OrderRepository
import ru.performanceugc.lr3.domain.model.OWN_BUSINESS
import ru.performanceugc.lr3.domain.model.OrderMessageKind
import ru.performanceugc.lr3.navigation.ACTING_CREATOR_ID
import ru.performanceugc.lr3.navigation.ORDER_ID

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val repository: OrderRepository,
    briefs: BriefRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val orderId: String = checkNotNull(savedState[ORDER_ID])
    val actingCreatorId: String? = savedState[ACTING_CREATOR_ID]
    val creators = briefs.creators.associateBy { it.id }
    val brand = briefs.businesses
        .map { businesses -> businesses.find { it.id == OWN_BUSINESS }?.brand ?: "Мой бизнес" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Мой бизнес")

    val state = repository.observeThread(orderId, actingCreatorId)
        .map { OrderUiState(it, isLoading = false) }
        .catch { emit(OrderUiState(isLoading = false, readFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderUiState())

    private val posting = MutableStateFlow(OrderPostState())
    val postState = posting.asStateFlow()

    fun post(kind: OrderMessageKind, text: String, onSaved: () -> Unit) {
        if (posting.value.isPosting) return
        posting.value = OrderPostState(isPosting = true)
        viewModelScope.launch {
            try {
                if (repository.post(orderId, actingCreatorId, kind, text)) {
                    posting.value = OrderPostState()
                    onSaved()
                } else {
                    posting.value = OrderPostState(error = "Действие недоступно. Проверь статус заказа.")
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                posting.value = OrderPostState(error = "Не удалось сохранить сообщение. Попробуй ещё раз.")
            }
        }
    }
}
