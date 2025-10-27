package com.example.dms_ejercicio_3.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.dms_ejercicio_3.data.local.dao.JobApplicationDao
import com.example.dms_ejercicio_3.data.local.dao.UserDao
import com.example.dms_ejercicio_3.data.local.entities.JobApplicationEntity
import com.example.dms_ejercicio_3.data.local.entities.UserEntity

@Database(
    entities = [UserEntity::class, JobApplicationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun jobApplicationDao(): JobApplicationDao
}

