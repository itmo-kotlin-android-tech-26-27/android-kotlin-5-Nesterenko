package ru.performanceugc.lr3.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM briefs WHERE id = :id AND selectedCreatorId IS NOT NULL")
    fun observeThread(id: String): Flow<OrderThreadRow?>

    @Insert
    suspend fun insertMessage(message: OrderMessageEntity)

    @Query("UPDATE briefs SET orderStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, updatedAt: Long)
}
