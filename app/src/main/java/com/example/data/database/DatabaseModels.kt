package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_prompts")
data class SavedPrompt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String, // "Image", "Video", "Script", "Speech"
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "IMAGE", "VIDEO", "AUDIO", "AVATAR"
    val prompt: String,
    val resultUrl: String, // Can be local asset placeholder or mock url
    val details: String, // Style, voice, settings description
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "cloned_voices")
data class ClonedVoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sampleFilePath: String? = null,
    val gender: String, // "Male", "Female", "Neutral"
    val accent: String, // e.g. "US English", "UK English"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_transactions")
data class CreditTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actionName: String,
    val creditsChange: Int, // e.g. -5, -10, +100
    val timestamp: Long = System.currentTimeMillis()
)
