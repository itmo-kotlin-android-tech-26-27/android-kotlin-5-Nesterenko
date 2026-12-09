package ru.performanceugc.lr3.ui.references

import ru.performanceugc.lr3.domain.model.ReferenceProduct

sealed interface ReferencesUiState {
    data object Loading : ReferencesUiState
    data class Success(val products: List<ReferenceProduct>) : ReferencesUiState
    data object Empty : ReferencesUiState
    data class Error(val message: String) : ReferencesUiState
}
