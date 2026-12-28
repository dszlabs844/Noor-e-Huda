package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surah_bookmarks")
data class SurahBookmarkEntity(
    @PrimaryKey val surahId: Int,
    val surahNameEn: String,
    val surahNameAr: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ayah_bookmarks", primaryKeys = ["surahId", "ayahNumber"])
data class AyahBookmarkEntity(
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameEn: String,
    val arabicSnippet: String,
    val paraNumber: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dua_bookmarks")
data class DuaBookmarkEntity(
    @PrimaryKey val duaId: String,
    val title: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbeeh_sessions")
data class TasbeehSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dhikrName: String,
    val count: Int,
    val goal: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "kids_completed_items")
data class KidsCompletedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val starsEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)
