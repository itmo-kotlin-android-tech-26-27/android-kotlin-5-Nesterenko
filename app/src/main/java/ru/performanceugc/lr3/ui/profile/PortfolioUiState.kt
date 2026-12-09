package ru.performanceugc.lr3.ui.profile

import ru.performanceugc.lr3.domain.model.PortfolioWork

data class PortfolioUiState(
    val works: List<PortfolioWork> = emptyList(),
    val isLoading: Boolean = true,
    val readFailed: Boolean = false,
)
