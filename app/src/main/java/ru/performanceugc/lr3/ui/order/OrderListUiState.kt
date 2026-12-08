package ru.performanceugc.lr3.ui.order

import ru.performanceugc.lr3.domain.model.Brief

data class OrderListUiState(
    val orders: List<Brief> = emptyList(),
    val isLoading: Boolean = true,
    val readFailed: Boolean = false,
)
