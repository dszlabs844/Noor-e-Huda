package com.example.data.quran

data class Ayah(
    val surahId: Int,
    val surahNameEn: String,
    val surahNameAr: String,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val arabic: String,
    val urdu: String,
    val english: String
)

data class Surah(
    val id: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val translationTitle: String,
    val revelationType: String,
    val ayahs: List<Ayah>
) {
    val ayahCount: Int get() = ayahs.size
    val startJuz: Int get() = ayahs.firstOrNull()?.juz ?: 1
}

data class ParaInfo(
    val number: Int,
    val nameArabic: String,
    val nameTransliteration: String,
    val firstSurahId: Int,
    val firstSurahNameEn: String,
    val firstAyahNumber: Int,
    val ayahCount: Int
)

data class QuranSearchResult(
    val surahId: Int,
    val surahNameEn: String,
    val surahNameAr: String,
    val ayahNumber: Int,
    val paraNumber: Int,
    val arabic: String,
    val urdu: String,
    val english: String
)
