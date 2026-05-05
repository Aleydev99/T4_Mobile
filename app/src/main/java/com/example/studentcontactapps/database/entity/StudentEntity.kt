package com.example.studentcontactapps.database.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val nim: String,
    val prodi: String,
    val email: String,
    val semester: Int,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable
