package ru.performanceugc.lr3.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import ru.performanceugc.lr3.domain.isWebLink

internal fun openWebLink(context: Context, url: String) {
    if (!isWebLink(url)) return
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
    }
}
