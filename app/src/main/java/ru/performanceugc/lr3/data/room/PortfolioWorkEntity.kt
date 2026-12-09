package ru.performanceugc.lr3.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import ru.performanceugc.lr3.domain.model.PortfolioWork

@Entity(tableName = "portfolio_works", indices = [Index("creatorId")])
data class PortfolioWorkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatorId: String,
    val title: String,
    val description: String,
    val videoUrl: String,
) {
    fun toWork() = PortfolioWork(id, title, description, videoUrl)
}
