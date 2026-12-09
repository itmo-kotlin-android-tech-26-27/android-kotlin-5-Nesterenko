package ru.performanceugc.lr3.ui.references

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import ru.performanceugc.lr3.domain.model.ReferenceProduct
import ru.performanceugc.lr3.ui.common.Ink
import ru.performanceugc.lr3.ui.common.Muted
import ru.performanceugc.lr3.ui.common.Pale
import ru.performanceugc.lr3.ui.common.studioCard

@Composable
internal fun ReferenceProductCard(product: ReferenceProduct) {
    Column(
        Modifier.fillMaxWidth().studioCard().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProductImage(product)
        Text(product.title, style = MaterialTheme.typography.titleMedium, color = Ink)
        product.brand?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = Muted) }
        if (product.description.isNotBlank()) {
            Text(product.description, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}

@Composable
private fun ProductImage(product: ReferenceProduct) {
    val imageUrl = product.imageUrl
    var imageState by remember(imageUrl) { mutableStateOf<AsyncImagePainter.State?>(null) }
    Box(
        Modifier.fillMaxWidth().height(192.dp).clip(RoundedCornerShape(14.dp)).background(Pale),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = product.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onState = { imageState = it },
            )
        }
        when {
            imageUrl == null || imageState is AsyncImagePainter.State.Error ->
                Text("Изображение недоступно", color = Muted, style = MaterialTheme.typography.bodySmall)
            imageState !is AsyncImagePainter.State.Success ->
                CircularProgressIndicator(Modifier.size(28.dp))
        }
    }
}
