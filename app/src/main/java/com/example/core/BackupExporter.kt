package com.example.core

import com.example.AppConfig
import com.example.data.local.AyahBookmarkEntity
import com.example.data.local.DuaBookmarkEntity
import com.example.data.local.SurahBookmarkEntity
import com.example.data.local.TasbeehSessionEntity
import com.example.data.preferences.UserPreferences
import org.json.JSONArray
import org.json.JSONObject

object BackupExporter {
    fun buildJson(
        prefs: UserPreferences,
        surahBookmarks: List<SurahBookmarkEntity>,
        ayahBookmarks: List<AyahBookmarkEntity>,
        duaBookmarks: List<DuaBookmarkEntity>,
        tasbeehSessions: List<TasbeehSessionEntity>
    ): String {
        val root = JSONObject()
        root.put("app", AppConfig.APP_NAME)
        root.put("version", AppConfig.APP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val lastRead = JSONObject()
        lastRead.put("surahId", prefs.lastReadSurahId)
        lastRead.put("paraNumber", prefs.lastReadParaNumber)
        lastRead.put("ayahNumber", prefs.lastReadAyahNumber)
        lastRead.put("mode", prefs.lastReadMode)
        root.put("lastRead", lastRead)

        root.put("userName", prefs.userName)
        root.put("city", prefs.cityName)
        root.put("kidsStars", prefs.kidsStars)

        val surahArr = JSONArray()
        surahBookmarks.forEach {
            surahArr.put(
                JSONObject()
                    .put("surahId", it.surahId)
                    .put("surahNameEn", it.surahNameEn)
                    .put("timestamp", it.timestamp)
            )
        }
        root.put("surahBookmarks", surahArr)

        val ayahArr = JSONArray()
        ayahBookmarks.forEach {
            ayahArr.put(
                JSONObject()
                    .put("surahId", it.surahId)
                    .put("ayahNumber", it.ayahNumber)
                    .put("paraNumber", it.paraNumber)
                    .put("timestamp", it.timestamp)
            )
        }
        root.put("ayahBookmarks", ayahArr)

        val duaArr = JSONArray()
        duaBookmarks.forEach {
            duaArr.put(
                JSONObject()
                    .put("duaId", it.duaId)
                    .put("title", it.title)
                    .put("category", it.category)
                    .put("timestamp", it.timestamp)
            )
        }
        root.put("duaBookmarks", duaArr)

        val tasbeehArr = JSONArray()
        tasbeehSessions.forEach {
            tasbeehArr.put(
                JSONObject()
                    .put("dhikrName", it.dhikrName)
                    .put("count", it.count)
                    .put("goal", it.goal)
                    .put("timestamp", it.timestamp)
            )
        }
        root.put("tasbeehSessions", tasbeehArr)

        return root.toString(2)
    }
}
