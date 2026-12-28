package com.example.data.quran

import android.content.Context
import com.example.data.content.IslamicContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class QuranRepository(private val context: Context) {

    @Volatile
    private var cachedSurahs: List<Surah> = emptyList()

    @Volatile
    private var cachedParas: List<ParaInfo> = emptyList()

    @Volatile
    private var cachedParaAyahs: Map<Int, List<Ayah>> = emptyMap()

    suspend fun loadQuran(): Pair<List<Surah>, List<ParaInfo>> = withContext(Dispatchers.IO) {
        if (cachedSurahs.isNotEmpty() && cachedParas.isNotEmpty()) {
            return@withContext cachedSurahs to cachedParas
        }

        val jsonText = context.assets.open("quran_complete.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(jsonText)
        val surahsArray = root.getJSONArray("surahs")
        val surahs = ArrayList<Surah>(surahsArray.length())
        val paraMap = HashMap<Int, ArrayList<Ayah>>(30)

        for (i in 0 until surahsArray.length()) {
            val sObj = surahsArray.getJSONObject(i)
            val id = sObj.getInt("id")
            val nameAr = sObj.getString("ar")
            val nameEn = sObj.getString("en")
            val tr = sObj.getString("tr")
            val rv = sObj.getString("rv")
            val ayArray = sObj.getJSONArray("ay")
            val ayahs = ArrayList<Ayah>(ayArray.length())

            for (j in 0 until ayArray.length()) {
                val aObj = ayArray.getJSONObject(j)
                val juz = aObj.getInt("j")
                val ayah = Ayah(
                    surahId = id,
                    surahNameEn = nameEn,
                    surahNameAr = nameAr,
                    numberInSurah = aObj.getInt("n"),
                    juz = juz,
                    page = aObj.getInt("p"),
                    arabic = aObj.getString("ar"),
                    urdu = aObj.getString("ur"),
                    english = aObj.getString("en")
                )
                ayahs.add(ayah)
                paraMap.getOrPut(juz) { ArrayList() }.add(ayah)
            }

            surahs.add(
                Surah(
                    id = id,
                    nameArabic = nameAr,
                    nameEnglish = nameEn,
                    translationTitle = tr,
                    revelationType = rv,
                    ayahs = ayahs
                )
            )
        }

        val paras = (1..30).map { paraNum ->
            val list = paraMap[paraNum].orEmpty()
            val first = list.firstOrNull()
            val meta = IslamicContent.paraMetadata.getOrNull(paraNum - 1)
            ParaInfo(
                number = paraNum,
                nameArabic = meta?.first ?: "الجزء $paraNum",
                nameTransliteration = meta?.second ?: "Para $paraNum",
                firstSurahId = first?.surahId ?: 1,
                firstSurahNameEn = first?.surahNameEn ?: "",
                firstAyahNumber = first?.numberInSurah ?: 1,
                ayahCount = list.size
            )
        }

        cachedSurahs = surahs
        cachedParas = paras
        cachedParaAyahs = paraMap
        surahs to paras
    }

    fun getSurahById(surahId: Int): Surah? = cachedSurahs.firstOrNull { it.id == surahId }

    fun getAyahsForPara(paraNumber: Int): List<Ayah> = cachedParaAyahs[paraNumber].orEmpty()

    suspend fun searchAyahs(query: String, maxResults: Int = 35): List<QuranSearchResult> =
        withContext(Dispatchers.Default) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()
            val lower = trimmed.lowercase()
            val results = ArrayList<QuranSearchResult>(maxResults)
            for (surah in cachedSurahs) {
                for (ayah in surah.ayahs) {
                    if (ayah.english.lowercase().contains(lower) ||
                        ayah.urdu.contains(trimmed) ||
                        ayah.arabic.contains(trimmed)
                    ) {
                        results.add(
                            QuranSearchResult(
                                surahId = surah.id,
                                surahNameEn = surah.nameEnglish,
                                surahNameAr = surah.nameArabic,
                                ayahNumber = ayah.numberInSurah,
                                paraNumber = ayah.juz,
                                arabic = ayah.arabic,
                                urdu = ayah.urdu,
                                english = ayah.english
                            )
                        )
                        if (results.size >= maxResults) return@withContext results
                    }
                }
            }
            results
        }
}
