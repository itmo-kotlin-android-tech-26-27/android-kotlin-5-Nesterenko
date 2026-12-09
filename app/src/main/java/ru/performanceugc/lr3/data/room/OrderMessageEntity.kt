package ru.performanceugc.lr3.data.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import ru.performanceugc.lr3.domain.model.OrderMessage
import ru.performanceugc.lr3.domain.model.OrderMessageKind

@Entity(
    tableName = "order_messages",
    foreignKeys = [ForeignKey(
        entity = BriefEntity::class,
        parentColumns = ["id"],
        childColumns = ["briefId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("briefId")],
)
data class OrderMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val briefId: String,
    val fromCreator: Boolean,
    val kind: String,
    val text: String,
    val sentAt: Long,
) {
    fun toMessage() = OrderMessage(id, fromCreator, OrderMessageKind.valueOf(kind), text, sentAt)
}
