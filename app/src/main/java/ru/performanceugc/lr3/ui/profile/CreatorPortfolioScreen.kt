package ru.performanceugc.lr3.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.isWebLink
import ru.performanceugc.lr3.domain.model.Creator
import ru.performanceugc.lr3.ui.common.Glyph
import ru.performanceugc.lr3.ui.common.HomeLink
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.SectionCard
import ru.performanceugc.lr3.ui.common.StudioButton
import ru.performanceugc.lr3.ui.common.StudioHeader

@Composable
internal fun CreatorPortfolioScreen(
    creator: Creator,
    state: PortfolioUiState,
    publishing: Boolean,
    error: String?,
    onBack: () -> Unit,
    onProject: (String) -> Unit,
    onPublish: (String, String, String, () -> Unit) -> Unit,
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var videoUrl by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        StudioHeader("Моё портфолио", null, onBack)
        LazyColumn(
            contentPadding = PaddingValues(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(creator.name, style = MaterialTheme.typography.headlineMedium, color = Ink)
                StudioButton("Добавить работу", { editing = true }, Modifier.padding(top = 12.dp), glyph = Glyph.PLUS)
            }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (state.readFailed) item { SectionCard("Не удалось загрузить работы", "", "Открой портфолио ещё раз.") }
            items(state.works, key = { it.id }) { work -> PortfolioWorkCard(work) }
            if (creator.projects.isNotEmpty()) item {
                Text("Примеры работ", style = MaterialTheme.typography.titleMedium, color = Ink)
            }
            items(creator.projects, key = { "demo-${it.id}" }) { project ->
                HomeLink(project.title, { onProject(project.id) }, Modifier.fillMaxWidth())
            }
        }
    }
    if (editing) {
        AlertDialog(
            onDismissRequest = { if (!publishing) editing = false },
            title = { Text("Добавить работу") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Название") }, singleLine = true,
                        enabled = !publishing, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("Описание") }, maxLines = 4,
                        enabled = !publishing, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(videoUrl, { videoUrl = it }, label = { Text("Ссылка на видео") }, singleLine = true,
                        enabled = !publishing, modifier = Modifier.fillMaxWidth(),
                        supportingText = { Text("Вставь ссылку https:// или http://", color = Muted) })
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = { TextButton({ editing = false }, enabled = !publishing) { Text("Отмена") } },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPublish(title, description, videoUrl) {
                            title = ""
                            description = ""
                            videoUrl = ""
                            editing = false
                        }
                    },
                    enabled = title.isNotBlank() && isWebLink(videoUrl) && !publishing,
                ) { Text("Добавить") }
            },
        )
    }
}
