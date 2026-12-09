package ru.performanceugc.lr3.ui.references

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import ru.performanceugc.lr3.data.ProductReferenceRepository

@HiltViewModel
class ReferencesViewModel @Inject constructor(
    private val repository: ProductReferenceRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    val submittedQuery: String
        get() = savedState["productQuery"] ?: "mascara"

    private val mutableState = MutableStateFlow<ReferencesUiState>(ReferencesUiState.Loading)
    val state = mutableState.asStateFlow()
    private var request: Job? = null

    init {
        retry()
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        savedState["productQuery"] = trimmed
        retry()
    }

    fun retry() {
        request?.cancel()
        val query = submittedQuery
        mutableState.value = ReferencesUiState.Loading
        request = viewModelScope.launch {
            val result = try {
                val products = repository.search(query)
                if (products.isEmpty()) ReferencesUiState.Empty else ReferencesUiState.Success(products)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                ReferencesUiState.Error("Не удалось подключиться к каталогу. Проверь интернет и попробуй снова.")
            } catch (_: HttpException) {
                ReferencesUiState.Error("Каталог временно недоступен. Попробуй ещё раз.")
            } catch (_: SerializationException) {
                ReferencesUiState.Error("Каталог вернул ответ в неожиданном формате.")
            }
            ensureActive()
            mutableState.value = result
        }
    }
}
