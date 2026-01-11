package com.example.universitycourseapp.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(participant: Participant)

    @Query("SELECT * FROM participant_table WHERE userId = :id")
    fun getParticipant(id: Int): Flow<Participant?>
}
