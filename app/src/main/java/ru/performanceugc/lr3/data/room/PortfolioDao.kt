package ru.performanceugc.lr3.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio_works WHERE creatorId = :creatorId ORDER BY id DESC")
    fun observeWorks(creatorId: String): Flow<List<PortfolioWorkEntity>>

    @Insert
    suspend fun insert(work: PortfolioWorkEntity)
}
