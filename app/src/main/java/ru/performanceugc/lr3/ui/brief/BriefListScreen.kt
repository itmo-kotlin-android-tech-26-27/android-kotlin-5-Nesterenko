package ru.performanceugc.lr3.ui.brief

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.ui.common.ActionBar
import ru.performanceugc.lr3.ui.common.Badge
import ru.performanceugc.lr3.ui.common.EmptyCard
import ru.performanceugc.lr3.ui.common.Glyph
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.StudioButton
import ru.performanceugc.lr3.ui.common.StudioGlyph
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.Violet
import ru.performanceugc.lr3.ui.common.rubles
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
fun BriefListScreen(
    state: BriefListUiState,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (String) -> Unit,
    onOpen: (Brief) -> Unit,
    onDelete: (String) -> Unit,
    onSort: (Boolean) -> Unit,
    onRetry: () -> Unit,
) {
    var pendingDeletionId by rememberSaveable { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        StudioHeader("Мои брифы", null, onBack)
        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding))
            state.readFailed -> Column(Modifier.padding(ScreenPadding)) {
                EmptyCard("Не удалось загрузить брифы", "Попробуй открыть список ещё раз.", "Повторить", onRetry)
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text("Порядок брифов", style = MaterialTheme.typography.titleMedium, color = Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(!state.sortByBudget, { onSort(false) }, label = { Text("Сначала новые") })
                            FilterChip(state.sortByBudget, { onSort(true) }, label = { Text("Меньший бюджет") })
                        }
                    }
                    state.writeError?.let { message ->
                        item { Text(message, color = MaterialTheme.colorScheme.error) }
                    }
                    if (state.briefs.isEmpty()) {
                        item {
                            EmptyCard(
                                "Брифов пока нет", "Создай бриф, чтобы подобрать креатора.",
                                "Создать бриф", onCreate,
                            )
                        }
                    }
                    items(state.briefs, key = { it.id }) { brief ->
                        BriefListCard(
                            brief = brief,
                            onOpen = { onOpen(brief) },
                            onEdit = { onEdit(brief.id) },
                            onDelete = { pendingDeletionId = brief.id },
                        )
                    }
                }
                if (state.briefs.isNotEmpty()) {
                    ActionBar { StudioButton("Создать бриф", onCreate) }
                }
            }
        }
    }

    val pendingBrief = state.briefs.find { it.id == pendingDeletionId }
    if (pendingBrief != null) {
        AlertDialog(
            onDismissRequest = { pendingDeletionId = null },
            title = { Text("Удалить бриф?") },
            text = {
                val warning = if (pendingBrief.selectedCreatorId != null) "\nЗаказ и его переписка также будут удалены." else ""
                Text(pendingBrief.title + warning)
            },
            dismissButton = { TextButton({ pendingDeletionId = null }) { Text("Отмена") } },
            confirmButton = {
                TextButton(onClick = {
                    pendingDeletionId = null
                    onDelete(pendingBrief.id)
                }) { Text("Удалить") }
            },
        )
    }
}

@Composable
private fun BriefListCard(
    brief: Brief,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().studioCard()) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(brief.title, style = MaterialTheme.typography.titleMedium, color = Ink, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
                Text(brief.product, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                if (brief.selectedCreatorId != null) {
                    Text(brief.orderStatus.label, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
            Badge(rubles(brief.budget))
            StudioGlyph(Glyph.FORWARD, Violet)
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (brief.selectedCreatorId == null) {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.semantics { contentDescription = "Редактировать бриф ${brief.title}" },
                ) { Text("Редактировать") }
            }
            TextButton(
                onClick = onDelete,
                modifier = Modifier.semantics { contentDescription = "Удалить бриф ${brief.title}" },
            ) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
        }
    }
}
