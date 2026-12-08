package ru.performanceugc.lr3.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ru.performanceugc.lr3.domain.model.PortfolioWork
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.openWebLink
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun PortfolioWorkCard(work: PortfolioWork) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxWidth().studioCard(16).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(work.title, style = MaterialTheme.typography.titleMedium, color = Ink)
        if (work.description.isNotBlank()) {
            Text(work.description, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
        TextButton({ openWebLink(context, work.videoUrl) }) { Text("Открыть видео") }
    }
}
