package ru.performanceugc.lr3.data.room

import androidx.room.Database
import androidx.room.RoomDatabase

internal const val BRIEF_DATABASE_NAME = "studio_briefs.db"

@Database(
    entities = [BriefEntity::class, OrderMessageEntity::class, PortfolioWorkEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class BriefDatabase : RoomDatabase() {
    abstract fun briefDao(): BriefDao
    abstract fun orderDao(): OrderDao
    abstract fun portfolioDao(): PortfolioDao
}
