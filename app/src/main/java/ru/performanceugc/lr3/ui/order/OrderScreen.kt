package ru.performanceugc.lr3.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date
import ru.performanceugc.lr3.domain.isWebLink
import ru.performanceugc.lr3.domain.model.OrderMessage
import ru.performanceugc.lr3.domain.model.OrderMessageKind
import ru.performanceugc.lr3.domain.model.OrderStatus
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.Pale
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.SectionCard
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.Violet
import ru.performanceugc.lr3.ui.common.openWebLink
import ru.performanceugc.lr3.ui.common.rubles
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun OrderScreen(
    state: OrderUiState,
    postState: OrderPostState,
    asCreator: Boolean,
    creatorName: String?,
    brand: String,
    onBack: () -> Unit,
    onPost: (OrderMessageKind, String, () -> Unit) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    var action by rememberSaveable { mutableStateOf<OrderMessageKind?>(null) }
    var actionText by rememberSaveable { mutableStateOf("") }
    val thread = state.thread
    Column(Modifier.fillMaxSize()) {
        StudioHeader("Заказ", thread?.brief?.orderStatus?.label, onBack)
        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding))
            state.readFailed -> Column(Modifier.padding(ScreenPadding)) {
                SectionCard("Не удалось загрузить заказ", "", "Попробуй открыть его ещё раз.")
            }
            thread == null -> Column(Modifier.padding(ScreenPadding)) {
                SectionCard("Заказ недоступен", "", "Вернись к списку задач.")
            }
            else -> {
                val brief = thread.brief
                val listState = rememberLazyListState()
                LaunchedEffect(thread.messages.lastOrNull()?.id) {
                    if (thread.messages.isNotEmpty()) listState.scrollToItem(thread.messages.size + 1)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    item {
                        val partner = if (asCreator) brand else creatorName ?: "Креатор"
                        SectionCard(brief.title, "$partner · ${rubles(brief.budget)}", "${brief.product}\n${brief.goal}")
                    }
                    item {
                        Text("Переписка", style = MaterialTheme.typography.titleMedium, color = Ink)
                        if (thread.messages.isEmpty()) {
                            Text("Напиши первое сообщение по заказу.", color = Muted)
                        }
                    }
                    items(thread.messages, key = { it.id }) { message ->
                        MessageBubble(message, message.fromCreator == asCreator, creatorName, brand)
                    }
                }
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    postState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (asCreator && brief.orderStatus in listOf(OrderStatus.IN_PROGRESS, OrderStatus.CHANGES_REQUESTED)) {
                        OutlinedButton(
                            onClick = { actionText = ""; action = OrderMessageKind.SUBMISSION },
                            enabled = !postState.isPosting,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("На согласование") }
                    } else if (!asCreator && brief.orderStatus == OrderStatus.IN_REVIEW) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { actionText = ""; action = OrderMessageKind.APPROVAL },
                                enabled = !postState.isPosting,
                                modifier = Modifier.weight(1f),
                            ) { Text("Утвердить") }
                            OutlinedButton(
                                onClick = { actionText = ""; action = OrderMessageKind.REVISION },
                                enabled = !postState.isPosting,
                                modifier = Modifier.weight(1f),
                            ) { Text("Запросить правки") }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            draft,
                            { draft = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Сообщение") },
                            maxLines = 4,
                            enabled = !postState.isPosting,
                        )
                        TextButton(
                            onClick = { onPost(OrderMessageKind.TEXT, draft) { draft = "" } },
                            enabled = draft.isNotBlank() && !postState.isPosting,
                        ) { Text("Отправить") }
                    }
                }
            }
        }
    }

    val pending = action
    if (pending != null && thread != null) {
        val title = when (pending) {
            OrderMessageKind.SUBMISSION -> "Отправить на согласование"
            OrderMessageKind.REVISION -> "Запросить правки"
            else -> "Утвердить работу?"
        }
        val hasInput = pending != OrderMessageKind.APPROVAL
        val valid = when (pending) {
            OrderMessageKind.SUBMISSION -> isWebLink(actionText)
            OrderMessageKind.REVISION -> actionText.isNotBlank()
            else -> true
        }
        AlertDialog(
            onDismissRequest = { if (!postState.isPosting) action = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasInput) {
                        OutlinedTextField(
                            actionText,
                            { actionText = it },
                            label = { Text(if (pending == OrderMessageKind.SUBMISSION) "Ссылка на результат" else "Что нужно изменить") },
                            enabled = !postState.isPosting,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Text("Статус заказа изменится на «Утверждён».")
                    }
                    postState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = { TextButton({ action = null }, enabled = !postState.isPosting) { Text("Отмена") } },
            confirmButton = {
                TextButton(
                    onClick = { onPost(pending, actionText) { action = null } },
                    enabled = valid && !postState.isPosting,
                ) { Text(if (pending == OrderMessageKind.APPROVAL) "Утвердить" else "Отправить") }
            },
        )
    }
}

@Composable
private fun MessageBubble(message: OrderMessage, outgoing: Boolean, creator: String?, brand: String) {
    val context = LocalContext.current
    Box(Modifier.fillMaxWidth(), contentAlignment = if (outgoing) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(
            Modifier.widthIn(max = 300.dp).studioCard(16).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val author = if (message.fromCreator) creator ?: "Креатор" else brand
            val time = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(message.sentAt))
            Text("$author · $time", style = MaterialTheme.typography.labelSmall, color = if (outgoing) Violet else Muted)
            message.kind.label?.let { Text(it, style = MaterialTheme.typography.titleSmall, color = Violet) }
            when {
                message.kind == OrderMessageKind.SUBMISSION -> TextButton({ openWebLink(context, message.text) }) {
                    Text("Открыть результат", color = Violet)
                }
                message.text.isNotEmpty() -> Text(message.text, color = Ink)
            }
        }
    }
}
