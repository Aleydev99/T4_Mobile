package com.example.studentcontactapps.utils

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object FileHelper {

    private fun getFileName(studentNim: String): String {
        return "note_$studentNim.txt"
    }

    fun saveNote(context: Context, studentNim: String, content: String): Boolean {
        return try {
            val fileName = getFileName(studentNim)
            val fileOutputStream: FileOutputStream =
                context.openFileOutput(fileName, Context.MODE_PRIVATE)
            fileOutputStream.write(content.toByteArray())
            fileOutputStream.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun loadNote(context: Context, studentNim: String): String? {
        return try {
            val fileName = getFileName(studentNim)
            val fileInputStream: FileInputStream = context.openFileInput(fileName)
            val content = fileInputStream.bufferedReader().use { it.readText() }
            fileInputStream.close()
            content
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteNote(context: Context, studentNim: String): Boolean {
        val fileName = getFileName(studentNim)
        val file = File(context.filesDir, fileName)
        return if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }

    fun isNoteExists(context: Context, studentNim: String): Boolean {
        val fileName = getFileName(studentNim)
        val file = File(context.filesDir, fileName)
        return file.exists()
    }

    fun getFileSize(context: Context, studentNim: String): Long {
        val fileName = getFileName(studentNim)
        val file = File(context.filesDir, fileName)
        return if (file.exists()) file.length() else 0L
    }
}
