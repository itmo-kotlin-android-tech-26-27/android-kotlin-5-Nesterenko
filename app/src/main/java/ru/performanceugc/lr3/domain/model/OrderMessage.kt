package ru.performanceugc.lr3.domain.model

data class OrderMessage(
    val id: Long,
    val fromCreator: Boolean,
    val kind: OrderMessageKind,
    val text: String,
    val sentAt: Long,
)
