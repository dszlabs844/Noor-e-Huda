package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoorDao {

    // Surah bookmarks
    @Query("SELECT * FROM surah_bookmarks ORDER BY timestamp DESC")
    fun observeSurahBookmarks(): Flow<List<SurahBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahBookmark(bookmark: SurahBookmarkEntity)

    @Query("DELETE FROM surah_bookmarks WHERE surahId = :surahId")
    suspend fun deleteSurahBookmark(surahId: Int)

    // Ayah bookmarks
    @Query("SELECT * FROM ayah_bookmarks ORDER BY timestamp DESC")
    fun observeAyahBookmarks(): Flow<List<AyahBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahBookmark(bookmark: AyahBookmarkEntity)

    @Query("DELETE FROM ayah_bookmarks WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteAyahBookmark(surahId: Int, ayahNumber: Int)

    // Dua bookmarks
    @Query("SELECT * FROM dua_bookmarks ORDER BY timestamp DESC")
    fun observeDuaBookmarks(): Flow<List<DuaBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuaBookmark(bookmark: DuaBookmarkEntity)

    @Query("DELETE FROM dua_bookmarks WHERE duaId = :duaId")
    suspend fun deleteDuaBookmark(duaId: String)

    // Tasbeeh sessions
    @Query("SELECT * FROM tasbeeh_sessions ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentTasbeehSessions(): Flow<List<TasbeehSessionEntity>>

    @Query("SELECT * FROM tasbeeh_sessions ORDER BY timestamp DESC")
    suspend fun getAllTasbeehSessions(): List<TasbeehSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbeehSession(session: TasbeehSessionEntity)

    @Query("DELETE FROM tasbeeh_sessions WHERE id = :id")
    suspend fun deleteTasbeehSessionById(id: Int)

    @Query("DELETE FROM tasbeeh_sessions")
    suspend fun clearAllTasbeehSessions()

    // Kids Mode completed items
    @Query("SELECT * FROM kids_completed_items ORDER BY timestamp DESC")
    fun observeKidsCompletedItems(): Flow<List<KidsCompletedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertKidsCompletedItem(item: KidsCompletedItemEntity): Long

    // One-shot exports for JSON backup
    @Query("SELECT * FROM surah_bookmarks ORDER BY surahId ASC")
    suspend fun getAllSurahBookmarks(): List<SurahBookmarkEntity>

    @Query("SELECT * FROM ayah_bookmarks ORDER BY surahId ASC, ayahNumber ASC")
    suspend fun getAllAyahBookmarks(): List<AyahBookmarkEntity>

    @Query("SELECT * FROM dua_bookmarks ORDER BY timestamp DESC")
    suspend fun getAllDuaBookmarks(): List<DuaBookmarkEntity>
}
