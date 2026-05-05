package com.example.studentcontactapps.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Student(
    val nim: String,
    val name: String,
    val major: String
) : Parcelable
