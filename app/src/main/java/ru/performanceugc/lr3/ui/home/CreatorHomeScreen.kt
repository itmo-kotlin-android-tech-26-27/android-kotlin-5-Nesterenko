package ru.performanceugc.lr3.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.Creator
import ru.performanceugc.lr3.ui.common.Avatar
import ru.performanceugc.lr3.ui.common.HomeLink
import ru.performanceugc.lr3.ui.common.Night
import ru.performanceugc.lr3.ui.common.Pale
import ru.performanceugc.lr3.ui.common.ScreenPadding
import ru.performanceugc.lr3.ui.common.StudioButton
import ru.performanceugc.lr3.ui.common.White

@Composable
internal fun CreatorHomeScreen(
    creator: Creator,
    onTasks: () -> Unit,
    onPortfolio: () -> Unit,
    onBusinesses: () -> Unit,
    onSwitchRole: () -> Unit,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Кабинет креатора", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onSwitchRole) { Text("Сменить роль") }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Night).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Avatar(creator, 60)
            Text(creator.name, style = MaterialTheme.typography.headlineLarge, color = White)
            Text(creator.about, style = MaterialTheme.typography.bodyMedium, color = Pale)
        }
        StudioButton("Задачи", onTasks)
        HomeLink("Моё портфолио", onPortfolio, Modifier.fillMaxWidth())
        HomeLink("Каталог бизнесов", onBusinesses, Modifier.fillMaxWidth())
    }
}
