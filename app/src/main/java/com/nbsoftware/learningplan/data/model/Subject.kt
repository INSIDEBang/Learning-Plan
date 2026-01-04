package com.nbsoftware.learningplan.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nbsoftware.learningplan.ui.theme.gradient1
import com.nbsoftware.learningplan.ui.theme.gradient2
import com.nbsoftware.learningplan.ui.theme.gradient3
import com.nbsoftware.learningplan.ui.theme.gradient4
import com.nbsoftware.learningplan.ui.theme.gradient5

@Entity
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val name: String,
    val goalHours: Float,
    val colors: List<Int>
) {
    companion object {
        val subjectCardColors = listOf(gradient1, gradient2, gradient3, gradient4, gradient5)
    }
}
