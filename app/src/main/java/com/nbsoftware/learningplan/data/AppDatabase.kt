package com.nbsoftware.learningplan.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nbsoftware.learningplan.data.dao.SessionDao
import com.nbsoftware.learningplan.data.dao.SubjectDao
import com.nbsoftware.learningplan.data.dao.TaskDao
import com.nbsoftware.learningplan.data.model.Session
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.data.model.Task
import com.nbsoftware.learningplan.util.ColorListConverter

@Database(
    entities = [Subject::class, Task::class, Session::class],
    version = 1
)
@TypeConverters(ColorListConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun subjectDao(): SubjectDao
    abstract fun taskDao(): TaskDao
    abstract fun sessionDao(): SessionDao
}