package ru.performanceugc.lr3.ui.order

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.OrderStatus
import ru.performanceugc.lr3.ui.common.Badge
import ru.performanceugc.lr3.ui.common.Glyph
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Mint
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.Pine
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.SectionCard
import ru.performanceugc.lr3.ui.common.StudioGlyph
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.Violet
import ru.performanceugc.lr3.ui.common.rubles
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun OrderListScreen(
    state: OrderListUiState,
    actingCreatorId: String?,
    creatorName: (String) -> String?,
    brand: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val orders = state.orders.filter { actingCreatorId == null || it.selectedCreatorId == actingCreatorId }
    val title = if (actingCreatorId == null) "Мои заказы" else "Входящие задачи"
    Column(Modifier.fillMaxSize()) {
        StudioHeader(title, null, onBack)
        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding))
            state.readFailed -> Column(Modifier.padding(ScreenPadding)) {
                SectionCard("Не удалось загрузить заказы", "", "Вернись на главную и открой список ещё раз.")
            }
            orders.isEmpty() -> Column(Modifier.padding(ScreenPadding)) {
                val hint = if (actingCreatorId == null) "Выбери креатора по брифу, чтобы создать заказ."
                    else "Здесь появятся заказы, в которых клиент выбрал тебя."
                SectionCard("Заказов пока нет", "", hint)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(orders, key = { it.id }) { brief ->
                    val partner = if (actingCreatorId == null) brief.selectedCreatorId?.let(creatorName).orEmpty() else brand
                    HistoryCard(brief, partner, brief.orderStatus) { onOpen(brief.id) }
                }
            }
        }
    }
}

@Composable
internal fun HistoryCard(brief: Brief, partner: String, status: OrderStatus?, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().studioCard().clickable(role = Role.Button, onClick = onOpen).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OrderStatusBadge(status)
            Text(brief.title, style = MaterialTheme.typography.titleMedium, color = Ink)
            val details = listOf(partner.ifBlank { brief.product }, rubles(brief.budget)).joinToString(" · ")
            Text(details, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        StudioGlyph(Glyph.FORWARD, Violet)
    }
}

@Composable
internal fun OrderStatusBadge(status: OrderStatus?) {
    when (status) {
        null -> Badge("Без креатора")
        OrderStatus.APPROVED -> Badge(status.label, Mint, Pine)
        else -> Badge(status.label)
    }
}
