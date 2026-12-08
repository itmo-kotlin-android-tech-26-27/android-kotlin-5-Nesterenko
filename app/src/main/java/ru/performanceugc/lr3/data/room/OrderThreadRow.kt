package ru.performanceugc.lr3.data.room

import androidx.room.Embedded
import androidx.room.Relation
import ru.performanceugc.lr3.domain.model.OrderThread

data class OrderThreadRow(
    @Embedded val brief: BriefEntity,
    @Relation(parentColumn = "id", entityColumn = "briefId") val messages: List<OrderMessageEntity>,
) {
    fun toThread() = OrderThread(brief.toBrief(), messages.sortedBy { it.id }.map(OrderMessageEntity::toMessage))
}
