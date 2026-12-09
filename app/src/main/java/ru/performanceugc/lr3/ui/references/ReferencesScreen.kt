package ru.performanceugc.lr3.ui.references

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.ui.common.EmptyCard
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.SectionCard
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun ReferencesScreen(
    state: ReferencesUiState,
    submittedQuery: String,
    onSearch: (String) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(submittedQuery) }
    val focusManager = LocalFocusManager.current
    val submit = {
        if (draft.isNotBlank()) {
            focusManager.clearFocus()
            onSearch(draft)
        }
    }

    Column(Modifier.fillMaxSize()) {
        StudioHeader("Товары для брифа", null, onBack)
        LazyColumn(
            contentPadding = PaddingValues(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Примеры товаров", style = MaterialTheme.typography.headlineSmall, color = Ink)
                    Text(
                        "Поиск по английскому названию в демокаталоге DummyJSON.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Название товара") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submit() }),
                        )
                        TextButton(onClick = submit, enabled = draft.isNotBlank()) {
                            Text("Найти")
                        }
                    }
                }
            }
            when (state) {
                ReferencesUiState.Loading -> item {
                    Column(
                        Modifier.fillMaxWidth().studioCard().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Загружаем товары", style = MaterialTheme.typography.titleMedium, color = Ink)
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
                is ReferencesUiState.Success -> items(state.products, key = { it.id }) { product ->
                    ReferenceProductCard(product)
                }
                ReferencesUiState.Empty -> item {
                    SectionCard("Ничего не найдено", "", "Попробуй другое название товара.")
                }
                is ReferencesUiState.Error -> item {
                    EmptyCard("Не удалось загрузить товары", state.message, "Повторить", onRetry)
                }
            }
        }
    }
}
