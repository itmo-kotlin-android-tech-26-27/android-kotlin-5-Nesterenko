package ru.performanceugc.lr3.ui.business

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.BusinessProfile
import ru.performanceugc.lr3.domain.model.OrderStatus
import ru.performanceugc.lr3.ui.common.Badge
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.Night
import ru.performanceugc.lr3.ui.common.Pale
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.SectionCard
import ru.performanceugc.lr3.ui.common.StudioButton
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.Violet
import ru.performanceugc.lr3.ui.common.White
import ru.performanceugc.lr3.ui.common.studioCard
import ru.performanceugc.lr3.ui.order.HistoryCard

@Composable
fun BusinessDetails(
    profile: BusinessProfile?,
    history: BusinessHistoryUiState?,
    creatorName: (String) -> String?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpen: (Brief) -> Unit,
    onCreate: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        StudioHeader(if (history != null) "Мой бизнес" else "Профиль бизнеса", null, onBack)
        LazyColumn(
            contentPadding = PaddingValues(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (profile == null) {
                item { SectionCard("Профиль недоступен", "", "Вернись к каталогу бизнесов.") }
                return@LazyColumn
            }
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Night, Violet))).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Badge(if (history != null) "Кабинет бренда" else "Бренд")
                    Text(profile.brand, style = MaterialTheme.typography.headlineLarge, color = White)
                    if (profile.contact.isNotBlank()) {
                        Text(profile.contact, style = MaterialTheme.typography.bodyMedium, color = Pale)
                    }
                }
            }
            item { SectionCard("О бренде", "", profile.description.ifBlank { "Описание пока не добавлено" }) }
            if (history != null) {
                item { StudioButton("Редактировать профиль", onEdit) }
                item {
                    Text("Брифы и заказы", style = MaterialTheme.typography.titleLarge, color = Ink)
                }
                when {
                    history.isLoading -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    history.readFailed -> item {
                        SectionCard("Не удалось загрузить историю", "", "Открой профиль ещё раз.")
                    }
                    else -> {
                        val orders = history.briefs.filter { it.selectedCreatorId != null }
                        val approved = orders.count { it.orderStatus == OrderStatus.APPROVED }
                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SummaryMetric("Брифов", history.briefs.size, Modifier.weight(1f))
                                SummaryMetric("Активных", orders.size - approved, Modifier.weight(1f))
                                SummaryMetric("Утверждено", approved, Modifier.weight(1f))
                            }
                        }
                        if (history.briefs.isEmpty()) item {
                            SectionCard("История пока пуста", "", "Создай бриф и подбери креатора для первого заказа.")
                        }
                        items(history.briefs, key = { it.id }) { brief ->
                            val partner = brief.selectedCreatorId?.let(creatorName).orEmpty()
                            val status = brief.orderStatus.takeIf { brief.selectedCreatorId != null }
                            HistoryCard(brief, partner, status) { onOpen(brief) }
                        }
                    }
                }
                item { StudioButton("Создать бриф", onCreate) }
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: Int, modifier: Modifier) {
    Column(modifier.studioCard(14).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = Violet)
        Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
    }
}
