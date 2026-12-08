package ru.performanceugc.lr3.domain

import java.net.URI

internal fun isWebLink(value: String): Boolean {
    val uri = runCatching { URI(value.trim()) }.getOrNull() ?: return false
    return uri.scheme?.lowercase() in setOf("https", "http") && !uri.host.isNullOrBlank()
}
