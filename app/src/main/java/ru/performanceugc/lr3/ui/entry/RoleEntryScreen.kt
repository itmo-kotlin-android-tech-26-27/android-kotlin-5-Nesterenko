package ru.performanceugc.lr3.ui.entry

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.Creator
import ru.performanceugc.lr3.ui.common.Avatar
import ru.performanceugc.lr3.ui.common.Glyph
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Mint
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.Night
import ru.performanceugc.lr3.ui.common.Pale
import ru.performanceugc.lr3.ui.common.Pine
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.StudioGlyph
import ru.performanceugc.lr3.ui.common.StudioHeader
import ru.performanceugc.lr3.ui.common.Violet
import ru.performanceugc.lr3.ui.common.White
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun RoleEntryScreen(
    creators: List<Creator>,
    choosingCreator: Boolean,
    onClient: () -> Unit,
    onChooseCreator: () -> Unit,
    onCreator: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = choosingCreator, onBack = onBack)
    Column(Modifier.fillMaxSize()) {
        if (choosingCreator) {
            StudioHeader("Вход креатора", null, onBack)
            LazyColumn(
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text("Выбери демопрофиль", style = MaterialTheme.typography.headlineSmall, color = Ink)
                }
                items(creators, key = { it.id }) { creator ->
                    Row(
                        Modifier.fillMaxWidth().studioCard()
                            .clickable(role = Role.Button) { onCreator(creator.id) }.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(creator)
                        Column(Modifier.weight(1f)) {
                            Text(creator.name, style = MaterialTheme.typography.titleMedium, color = Ink)
                            Text(creator.platform, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        StudioGlyph(Glyph.FORWARD, Violet)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                            .background(Brush.linearGradient(listOf(Night, Violet))).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        StudioGlyph(Glyph.MARK, White)
                        Text("Performance UGC", style = MaterialTheme.typography.headlineLarge, color = White)
                        Text("В какой роли ты сегодня?", style = MaterialTheme.typography.titleMedium, color = Pale)
                    }
                }
                item {
                    RoleCard(
                        "Клиент", "Брифы, поиск креаторов и согласование заказов",
                        Glyph.BRIEF, Pale, Violet, onClient,
                    )
                }
                item {
                    RoleCard(
                        "Креатор", "Портфолио, входящие задачи и переписка",
                        Glyph.MARK, Mint, Pine, onChooseCreator,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    glyph: Glyph,
    iconBackground: Color,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 104.dp).studioCard()
            .clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            StudioGlyph(glyph, accent)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Ink)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
        StudioGlyph(Glyph.FORWARD, accent)
    }
}
