package com.interlinksudan.thbat2027.ui.features.quran

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

internal data class QuranSurahInfo(
    val number: Int,
    val name: String,
    val ayahCount: Int,
    val firstPage: Int,
    val lastPage: Int,
    val firstJuz: Int
)

internal data class QuranAyahData(
    val key: String,
    val surah: Int,
    val number: Int,
    val page: Int,
    val juz: Int,
    val text: String,
    val tafsir: String
)

internal data class QuranRecitationData(
    val id: Int,
    val reciterId: Int,
    val reciterName: String,
    val title: String,
    val riwayah: String,
    val files: String,
    val surahFilesId: Int?
)

internal data class QuranAudioData(
    val surah: Int,
    val url: String,
    val durationMs: Long?,
    val recitationId: Int,
    val reciterName: String,
    val timings: JSONArray
)

internal object QuranRepository {
    private const val API = "https://api.quranpedia.net/v2"
    private const val TAFSIR_ID = 2012
    private const val RIWAYAH = "hafs"
    private const val CONNECT_TIMEOUT = 15_000
    private const val READ_TIMEOUT = 30_000

    private val approvedReciters = linkedMapOf(
        "محمود خليل الحصري" to listOf("الحصري"),
        "محمد صديق المنشاوي" to listOf("المنشاوي", "المنشاوى"),
        "عبد الباسط عبد الصمد" to listOf("عبدالباسط", "عبد الباسط"),
        "مشاري العفاسي" to listOf("العفاسي", "مشاري"),
        "ماهر المعيقلي" to listOf("المعيقلي"),
        "عبد الرحمن السديس" to listOf("السديس")
    )

    private suspend fun getJson(path: String): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL("$API$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT
            readTimeout = READ_TIMEOUT
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Thbat-Android/1.0")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) {
                val message = runCatching { JSONObject(body).optString("message") }.getOrNull()
                throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "تعذر جلب بيانات القرآن ($code)")
            }
            JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    suspend fun loadSurahs(): List<QuranSurahInfo> {
        val root = getJson("/surahs")
        val data = root.getJSONArray("data")
        val result = buildList {
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                add(
                    QuranSurahInfo(
                        number = item.getInt("surah"),
                        name = item.getString("name_ar"),
                        ayahCount = item.getInt("ayah_count"),
                        firstPage = item.optInt("first_page", 1),
                        lastPage = item.optInt("last_page", 1),
                        firstJuz = item.optInt("first_juz", 1)
                    )
                )
            }
        }
        require(result.size == 114 && result.map { it.number }.toSet().size == 114) {
            "قائمة السور الواردة من المصدر غير مكتملة"
        }
        return result.sortedBy { it.number }
    }

    suspend fun loadSurah(surah: Int): List<QuranAyahData> {
        require(surah in 1..114) { "رقم السورة غير صحيح" }
        return parseAyahResponse(getJson("/surahs/$surah/ayahs?tafsirs=$TAFSIR_ID"))
    }

    suspend fun loadPage(page: Int): List<QuranAyahData> {
        require(page in 1..604) { "رقم الصفحة يجب أن يكون بين 1 و604" }
        return parseAyahResponse(getJson("/pages/$page/ayahs?tafsirs=$TAFSIR_ID"))
    }

    suspend fun loadJuz(juz: Int): List<QuranAyahData> {
        require(juz in 1..30) { "رقم الجزء يجب أن يكون بين 1 و30" }
        return parseAyahResponse(getJson("/juzs/$juz/ayahs?tafsirs=$TAFSIR_ID"))
    }

    suspend fun searchAyahs(query: String): List<QuranAyahData> {
        require(query.isNotBlank()) { "اكتب كلمة أو عبارة للبحث" }
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        return parseAyahResponse(getJson("/search?q=$encoded&tafsirs=$TAFSIR_ID&per_page=50"))
    }

    suspend fun loadAyahsByKeys(keys: List<String>): List<QuranAyahData> {
        require(keys.isNotEmpty() && keys.size <= 300)
        val encoded = URLEncoder.encode(keys.joinToString(","), "UTF-8")
        return parseAyahResponse(getJson("/ayahs?keys=$encoded&tafsirs=$TAFSIR_ID"))
    }

    suspend fun loadOfflinePage(context: Context, page: Int): List<QuranAyahData> {
        require(page in 1..604)
        return loadAllOfflineAyahs(context).filter { it.page == page }
    }

    suspend fun loadOfflineJuz(context: Context, juz: Int): List<QuranAyahData> {
        require(juz in 1..30)
        return loadAllOfflineAyahs(context).filter { it.juz == juz }
    }

    suspend fun searchOffline(context: Context, query: String): List<QuranAyahData> {
        require(query.isNotBlank())
        val needle = normalizeArabic(query)
        return loadAllOfflineAyahs(context).filter {
            normalizeArabic(it.text).contains(needle) ||
                normalizeArabic(it.tafsir).contains(needle)
        }.take(50)
    }

    suspend fun loadOfflineAyahsByKeys(context: Context, keys: List<String>): List<QuranAyahData> {
        require(keys.size <= 300)
        val requested = keys.toSet()
        return loadAllOfflineAyahs(context).filter { it.key in requested }
    }

    private suspend fun loadAllOfflineAyahs(context: Context): List<QuranAyahData> {
        val result = mutableListOf<QuranAyahData>()
        for (surah in listOfflineSurahs(context)) {
            runCatching { loadOfflineSurah(context, surah) }.getOrNull()?.let(result::addAll)
        }
        return result
    }

    private fun parseAyahResponse(root: JSONObject): List<QuranAyahData> {
        val meta = root.optJSONObject("meta") ?: JSONObject()
        val tafsirMeta = meta.optJSONArray("tafsirs") ?: JSONArray()
        val approvedTafsir = (0 until tafsirMeta.length()).map { tafsirMeta.getJSONObject(it) }
            .firstOrNull { it.optInt("id") == TAFSIR_ID }
            ?: throw IllegalStateException("مصدر التفسير الميسر غير مؤكد في استجابة الخدمة")
        require(
            approvedTafsir.optString("name_ar") == "التفسير الميسر" &&
                approvedTafsir.optString("author_ar") == "مجمع الملك فهد لطباعة المصحف الشريف" &&
                approvedTafsir.optString("language") == "ar" &&
                approvedTafsir.optInt("ayah_count") == 6236
        ) {
            "بيانات مصدر التفسير الميسر لا تطابق بيانات مجمع الملك فهد المعتمدة"
        }
        val data = root.getJSONArray("data")
        val result = buildList {
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                val tafsirs = item.optJSONArray("tafsirs") ?: JSONArray()
                val tafsir = (0 until tafsirs.length()).map { tafsirs.getJSONObject(it) }
                    .firstOrNull { it.optInt("id") == TAFSIR_ID }
                add(
                    QuranAyahData(
                        key = item.getString("key"),
                        surah = item.getInt("surah"),
                        number = item.getInt("ayah"),
                        page = item.optInt("page", 0),
                        juz = item.optInt("juz", 0),
                        text = item.getString("text"),
                        tafsir = tafsir?.optString("text").orEmpty()
                    )
                )
            }
        }
        require(result.isNotEmpty() && result.all { it.text.isNotBlank() }) {
            "لم تصل آيات صحيحة من مصدر القرآن"
        }
        require(result.all { it.tafsir.isNotBlank() }) {
            "بيانات التفسير الميسر غير مكتملة لهذه الاستجابة"
        }
        return result
    }

    suspend fun loadHafsRecitations(): List<QuranRecitationData> {
        val root = getJson("/recitations?files=surah&riwayah=$RIWAYAH&timings=any")
        val data = root.getJSONArray("data")
        val result = mutableListOf<QuranRecitationData>()
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            if (item.optString("riwayah") != RIWAYAH) continue
            val reciterName = item.optString("reciter_ar")
            val normalized = normalizeArabic(reciterName)
            val approved = approvedReciters.keys.firstOrNull { candidate ->
                normalized.contains(normalizeArabic(candidate)) ||
                    approvedReciters.getValue(candidate).any { normalized.contains(normalizeArabic(it)) }
            } ?: continue
            result += QuranRecitationData(
                id = item.getInt("id"),
                reciterId = item.optInt("reciter_id"),
                reciterName = approved,
                title = item.optString("name_ar", "مصحف $approved"),
                riwayah = item.optString("riwayah"),
                files = item.optString("files"),
                surahFilesId = item.takeIf { it.has("surah_files_id") && !it.isNull("surah_files_id") }
                    ?.optInt("surah_files_id")
            )
        }
        return result.distinctBy { it.id }
    }

    suspend fun loadSurahAudio(recitation: QuranRecitationData, surah: Int): QuranAudioData {
        require(surah in 1..114)
        require(recitation.riwayah == RIWAYAH)
        val root = getJson("/recitations/${recitation.id}/surahs/$surah")
        val data = root.getJSONObject("data")
        val metaRecitation = root.optJSONObject("meta")?.optJSONObject("recitation")
            ?: throw IllegalStateException("بيانات مطابقة التلاوة غير متاحة")
        require(metaRecitation.optString("riwayah") == RIWAYAH) {
            "التسجيل ليس برواية حفص"
        }
        val apiReciter = normalizeArabic(metaRecitation.optString("reciter_ar"))
        require(apiReciter.contains(normalizeArabic(recitation.reciterName)) ||
            approvedReciters[recitation.reciterName].orEmpty().any { apiReciter.contains(normalizeArabic(it)) }) {
            "اسم القارئ في ملف الصوت لا يطابق الاختيار"
        }
        val audioUrl = data.getString("url")
        require(audioUrl.startsWith("https://")) { "رابط الصوت غير آمن" }
        return QuranAudioData(
            surah = data.getInt("surah"),
            url = audioUrl,
            durationMs = data.takeIf { it.has("duration_ms") && !it.isNull("duration_ms") }
                ?.optLong("duration_ms"),
            recitationId = recitation.id,
            reciterName = recitation.reciterName,
            timings = data.optJSONArray("ayahs") ?: JSONArray()
        )
    }

    suspend fun saveSurahOffline(context: Context, surah: Int): File = withContext(Dispatchers.IO) {
        val raw = fetchRaw("$API/surahs/$surah/ayahs?mushaf=hafs&tafsirs=$TAFSIR_ID")
        val parsed = JSONObject(raw)
        val tafsirMeta = parsed.optJSONObject("meta")?.optJSONArray("tafsirs") ?: JSONArray()
        val verifiedTafsir = (0 until tafsirMeta.length()).map { tafsirMeta.getJSONObject(it) }
            .firstOrNull { it.optInt("id") == TAFSIR_ID }
            ?: throw IllegalStateException("مصدر التفسير الميسر غير موجود في بيانات التنزيل")
        require(
            verifiedTafsir.optString("name_ar") == "التفسير الميسر" &&
                verifiedTafsir.optString("author_ar") == "مجمع الملك فهد لطباعة المصحف الشريف" &&
                verifiedTafsir.optInt("ayah_count") == 6236
        ) { "مصدر التفسير الميسر غير مطابق للجهة المعتمدة" }
        val ayahs = parsed.getJSONArray("data")
        require(ayahs.length() > 0)
        val textRows = JSONArray()
        val tafsirRows = JSONArray()
        for (i in 0 until ayahs.length()) {
            val ayah = ayahs.getJSONObject(i)
            textRows.put(
                JSONObject()
                    .put("key", ayah.getString("key"))
                    .put("surah", ayah.getInt("surah"))
                    .put("ayah", ayah.getInt("ayah"))
                    .put("page", ayah.optInt("page"))
                    .put("juz", ayah.optInt("juz"))
                    .put("text", ayah.getString("text"))
            )
            val tafsirs = ayah.optJSONArray("tafsirs") ?: JSONArray()
            val tafsir = (0 until tafsirs.length()).map { tafsirs.getJSONObject(it) }
                .firstOrNull { it.optInt("id") == TAFSIR_ID }
            if (tafsir != null && tafsir.optString("text").isNotBlank()) {
                tafsirRows.put(
                    JSONObject()
                        .put("key", ayah.getString("key"))
                        .put("surah", surah)
                        .put("ayah", ayah.getInt("ayah"))
                        .put("text", tafsir.getString("text"))
                )
            }
        }
        require(textRows.length() == ayahs.length()) { "بيانات النص غير مكتملة" }
        require(tafsirRows.length() == ayahs.length()) { "بيانات التفسير الميسر غير مكتملة" }

        val base = File(context.filesDir, "quran/offline/hafs/$surah")
        val canonicalBase = base.canonicalFile
        val canonicalRoot = File(context.filesDir, "quran/offline/hafs").canonicalFile
        require(canonicalBase.path.startsWith(canonicalRoot.path + File.separator) ||
            canonicalBase == canonicalRoot)
        require(canonicalBase.mkdirs() || canonicalBase.isDirectory)

        writeAtomically(File(canonicalBase, "text.json"), textRows.toString())
        writeAtomically(File(canonicalBase, "tafsir.json"), tafsirRows.toString())
        val manifest = runCatching { JSONObject(File(canonicalBase, "manifest.json").readText()) }
            .getOrDefault(JSONObject())
            .put("schema", 1)
            .put("riwayah", RIWAYAH)
            .put("surah", surah)
            .put("source", "Quranpedia API / King Fahd Complex Tafsir 2012")
            .put("tafsirId", TAFSIR_ID)
            .put("textSha256", sha256(File(canonicalBase, "text.json")))
            .put("tafsirSha256", sha256(File(canonicalBase, "tafsir.json")))
            .put("ayahCount", ayahs.length())
        writeAtomically(File(canonicalBase, "manifest.json"), manifest.toString())
        canonicalBase
    }

    suspend fun loadOfflineSurah(context: Context, surah: Int): List<QuranAyahData> = withContext(Dispatchers.IO) {
        val directory = File(context.filesDir, "quran/offline/hafs/$surah").canonicalFile
        val root = File(context.filesDir, "quran/offline/hafs").canonicalFile
        require(surah in 1..114 && directory.path.startsWith(root.path + File.separator))
        val manifest = JSONObject(File(directory, "manifest.json").readText())
        require(manifest.optInt("schema") == 1 && manifest.optString("riwayah") == RIWAYAH &&
            manifest.optInt("surah") == surah) { "بيانات الحفظ لا تطابق الرواية أو السورة" }
        val textFile = File(directory, "text.json")
        val tafsirFile = File(directory, "tafsir.json")
        require(sha256(textFile) == manifest.getString("textSha256") &&
            sha256(tafsirFile) == manifest.getString("tafsirSha256")) { "فشل التحقق من سلامة البيانات المحفوظة" }
        val textRows = JSONArray(textFile.readText())
        val tafsirRows = JSONArray(tafsirFile.readText())
        val tafsirByKey = buildMap {
            for (i in 0 until tafsirRows.length()) {
                val row = tafsirRows.getJSONObject(i)
                put(row.getString("key"), row.getString("text"))
            }
        }
        buildList {
            for (i in 0 until textRows.length()) {
                val row = textRows.getJSONObject(i)
                val key = row.getString("key")
                add(QuranAyahData(
                    key = key,
                    surah = row.getInt("surah"),
                    number = row.getInt("ayah"),
                    page = row.optInt("page"),
                    juz = row.optInt("juz"),
                    text = row.getString("text"),
                    tafsir = tafsirByKey[key].orEmpty()
                ))
            }
        }
    }

    suspend fun listOfflineSurahs(context: Context): List<Int> = withContext(Dispatchers.IO) {
        (1..114).filter { surah ->
            runCatching {
                val directory = File(context.filesDir, "quran/offline/hafs/$surah").canonicalFile
                val root = File(context.filesDir, "quran/offline/hafs").canonicalFile
                if (!directory.path.startsWith(root.path + File.separator)) return@runCatching false
                val manifestFile = File(directory, "manifest.json")
                val manifest = JSONObject(manifestFile.readText())
                if (manifest.optInt("schema") != 1 ||
                    manifest.optString("riwayah") != RIWAYAH ||
                    manifest.optInt("surah") != surah
                ) return@runCatching false
                val textFile = File(directory, "text.json")
                val tafsirFile = File(directory, "tafsir.json")
                val audioFile = File(directory, "audio.mp3")
                val textAndTafsirValid = textFile.isFile && tafsirFile.isFile &&
                    manifest.optString("textSha256").isNotBlank() &&
                    manifest.optString("tafsirSha256").isNotBlank() &&
                    sha256(textFile) == manifest.optString("textSha256") &&
                    sha256(tafsirFile) == manifest.optString("tafsirSha256")
                val audioValid = audioFile.isFile &&
                    manifest.optString("audioSha256").isNotBlank() &&
                    sha256(audioFile) == manifest.optString("audioSha256") && isMp3(audioFile)
                textAndTafsirValid || audioValid
            }.getOrDefault(false)
        }
    }

    suspend fun saveSurahAudioOffline(context: Context, audio: QuranAudioData): File = withContext(Dispatchers.IO) {
        val directory = File(context.filesDir, "quran/offline/hafs/${audio.surah}")
        val audioFile = File(directory, "audio.mp3")
        val hash = downloadAudio(audio, audioFile)
        val manifestFile = File(directory, "manifest.json")
        val manifest = runCatching { JSONObject(manifestFile.readText()) }.getOrDefault(
            JSONObject().put("schema", 1).put("riwayah", RIWAYAH).put("surah", audio.surah)
        )
        require(manifest.optString("riwayah") == RIWAYAH &&
            manifest.optInt("surah") == audio.surah) { "بيانات السورة المحفوظة غير مطابقة" }
        manifest.put("audioSha256", hash)
        manifest.put("audioSource", audio.url)
        manifest.put("recitationId", audio.recitationId)
        manifest.put("reciter", audio.reciterName)
        writeAtomically(manifestFile, manifest.toString())
        audioFile
    }

    suspend fun offlineAudioFile(context: Context, surah: Int): File? = withContext(Dispatchers.IO) {
        val directory = File(context.filesDir, "quran/offline/hafs/$surah").canonicalFile
        val root = File(context.filesDir, "quran/offline/hafs").canonicalFile
        if (surah !in 1..114 || !directory.path.startsWith(root.path + File.separator)) return@withContext null
        runCatching {
            val manifest = JSONObject(File(directory, "manifest.json").readText())
            val audio = File(directory, "audio.mp3")
            if (manifest.optString("riwayah") == RIWAYAH &&
                manifest.optInt("surah") == surah &&
                manifest.optString("audioSha256").isNotBlank() &&
                sha256(audio) == manifest.getString("audioSha256") && isMp3(audio)
            ) audio else null
        }.getOrNull()
    }

    suspend fun downloadAudio(audio: QuranAudioData, destination: File): String = withContext(Dispatchers.IO) {
        require(audio.url.startsWith("https://"))
        val parent = destination.parentFile ?: error("مسار حفظ الصوت غير صالح")
        require(parent.mkdirs() || parent.isDirectory)
        val canonicalParent = parent.canonicalFile
        val canonicalDestination = destination.canonicalFile
        require(canonicalDestination.path.startsWith(canonicalParent.path + File.separator))
        val part = File(canonicalParent, destination.name + ".part")
        val connection = (URL(audio.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT
            readTimeout = 60_000
            setRequestProperty("User-Agent", "Thbat-Android/1.0")
        }
        try {
            val code = connection.responseCode
            require(code in 200..299) { "تعذر تنزيل التلاوة ($code)" }
            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(part).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                    }
                    output.fd.sync()
                }
            }
            require(isMp3(part)) { "الملف المستلم ليس ملف MP3 صالحاً مبدئياً" }
            if (canonicalDestination.exists()) canonicalDestination.delete()
            check(part.renameTo(canonicalDestination)) { "تعذر تثبيت ملف التلاوة" }
            sha256(canonicalDestination)
        } catch (error: Throwable) {
            part.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchRaw(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT
            readTimeout = READ_TIMEOUT
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Thbat-Android/1.0")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("تعذر تنزيل بيانات السورة ($code)")
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun writeAtomically(target: File, content: String) {
        val temporary = File(target.parentFile, target.name + ".tmp")
        FileOutputStream(temporary).use {
            it.write(content.toByteArray(Charsets.UTF_8))
            it.fd.sync()
        }
        if (target.exists()) target.delete()
        check(temporary.renameTo(target)) { "تعذر حفظ بيانات القرآن محلياً" }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun isMp3(file: File): Boolean = runCatching {
        java.io.RandomAccessFile(file, "r").use { audio ->
            if (audio.length() < 4L) return@use false
            val header = ByteArray(3)
            audio.readFully(header)
            val id3 = header[0] == 'I'.code.toByte() &&
                header[1] == 'D'.code.toByte() && header[2] == '3'.code.toByte()
            val first = header[0].toInt() and 0xFF
            val second = header[1].toInt() and 0xFF
            id3 || (first == 0xFF && (second and 0xE0) == 0xE0)
        }
    }.getOrDefault(false)

    private fun normalizeArabic(value: String): String =
        value.replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
            .replace("ى", "ي").replace("ة", "ه")
            .replace(" ", "")
}
