package com.example.universitycourseapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participant_table")
data class Participant(
    @PrimaryKey(autoGenerate = false)
    val userId: Int,
    val fullName: String,
    val title: String,
    val registrationType: String,
    val profilePhotoUri: String
)
