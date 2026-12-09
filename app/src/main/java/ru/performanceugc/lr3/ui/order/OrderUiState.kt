package ru.performanceugc.lr3.ui.order

import ru.performanceugc.lr3.domain.model.OrderThread

data class OrderUiState(
    val thread: OrderThread? = null,
    val isLoading: Boolean = true,
    val readFailed: Boolean = false,
)
