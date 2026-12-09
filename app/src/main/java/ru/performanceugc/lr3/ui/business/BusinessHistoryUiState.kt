package ru.performanceugc.lr3.ui.business

import ru.performanceugc.lr3.domain.model.Brief

data class BusinessHistoryUiState(
    val briefs: List<Brief> = emptyList(),
    val isLoading: Boolean = true,
    val readFailed: Boolean = false,
)
