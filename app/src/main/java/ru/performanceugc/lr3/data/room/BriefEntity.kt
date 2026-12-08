package ru.performanceugc.lr3.data.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.OrderStatus
import ru.performanceugc.lr3.domain.model.Rubles

@Entity(tableName = "briefs")
data class BriefEntity(
    @PrimaryKey val id: String,
    val title: String,
    val product: String,
    val goal: String,
    val budgetRubles: Int,
    val selectedCreatorId: String?,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "'IN_PROGRESS'") val orderStatus: String = OrderStatus.IN_PROGRESS.name,
) {
    fun toBrief() = Brief(id, title, product, goal, Rubles(budgetRubles), selectedCreatorId, OrderStatus.valueOf(orderStatus))
}

internal fun Brief.toEntity(updatedAt: Long = System.currentTimeMillis()) =
    BriefEntity(id, title, product, goal, budget.amount, selectedCreatorId, updatedAt, orderStatus.name)
