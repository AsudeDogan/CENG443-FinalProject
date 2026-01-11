package com.example.universitycourseapp.repository

import com.example.universitycourseapp.model.Participant
import com.example.universitycourseapp.model.ParticipantDao
import kotlinx.coroutines.flow.Flow

class ParticipantRepository(private val participantDao: ParticipantDao) {

    val allParticipants: Flow<List<Participant>>? = null // Not strictly needed for this app but good practice

    suspend fun insert(participant: Participant) {
        participantDao.insert(participant)
    }

    fun getParticipant(id: Int): Flow<Participant?> {
        return participantDao.getParticipant(id)
    }
}
