package ru.performanceugc.lr3.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.performanceugc.lr3.data.BriefRepository
import ru.performanceugc.lr3.domain.model.OWN_BUSINESS

@HiltViewModel
class OrderListViewModel @Inject constructor(repository: BriefRepository) : ViewModel() {
    val creators = repository.creators.associateBy { it.id }
    val brand = repository.businesses
        .map { businesses -> businesses.find { it.id == OWN_BUSINESS }?.brand ?: "Мой бизнес" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Мой бизнес")

    val state = repository.briefs
        .map { briefs -> OrderListUiState(briefs.filter { it.selectedCreatorId != null }, isLoading = false) }
        .catch { emit(OrderListUiState(isLoading = false, readFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderListUiState())
}
