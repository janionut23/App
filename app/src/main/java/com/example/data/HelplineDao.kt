package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HelplineDao {
    @Query("SELECT * FROM helplines ORDER BY isPrimaryEmergency DESC, isUserCreated DESC, name ASC")
    fun observeAllHelplines(): Flow<List<HelplineEntity>>

    @Query("SELECT * FROM helplines WHERE isFavorite = 1 OR isUserCreated = 1 ORDER BY isUserCreated DESC, isPrimaryEmergency DESC, name ASC")
    fun observeSavedHelplines(): Flow<List<HelplineEntity>>

    @Query("SELECT COUNT(*) FROM helplines WHERE seedKey IS NOT NULL AND seedKey NOT LIKE 'import_%'")
    suspend fun getSeededCount(): Int

    @Query("SELECT seedKey FROM helplines WHERE isFavorite = 1 AND seedKey IS NOT NULL")
    suspend fun getFavoriteSeedKeys(): List<String>

    @Query("DELETE FROM helplines WHERE isUserCreated = 0 AND (seedKey IS NULL OR seedKey NOT LIKE 'import_%')")
    suspend fun deleteAllSeeded()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HelplineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpline(item: HelplineEntity): Long

    @Update
    suspend fun updateHelpline(item: HelplineEntity)

    @Query("UPDATE helplines SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM helplines WHERE id = :id AND isUserCreated = 1")
    suspend fun deleteUserContact(id: Long)

    @Query("DELETE FROM helplines WHERE id = :id AND seedKey LIKE 'import_%'")
    suspend fun deleteImportedCharity(id: Long)
}
