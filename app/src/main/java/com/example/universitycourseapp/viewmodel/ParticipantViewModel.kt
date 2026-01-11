package com.example.universitycourseapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.universitycourseapp.model.Participant
import com.example.universitycourseapp.repository.ParticipantRepository
import kotlinx.coroutines.launch

class ParticipantViewModel(private val repository: ParticipantRepository) : ViewModel() {

    fun registerParticipant(participant: Participant) = viewModelScope.launch {
        repository.insert(participant)
    }

    fun getParticipant(id: Int): LiveData<Participant?> {
        return repository.getParticipant(id).asLiveData()
    }
}

class ParticipantViewModelFactory(private val repository: ParticipantRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ParticipantViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ParticipantViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
