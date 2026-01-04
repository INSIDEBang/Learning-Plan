package com.nbsoftware.learningplan.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Session(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val relatedToSubject: String,
    val date: Long,
    val duration: Long,
    val subjectId: Int
)
