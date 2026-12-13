package com.freejam.raspisanie.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

const val SCHEDULE_XML_URL = "https://rsp.vkust.ru/schedule.xml"

class ScheduleRepository(private val context: Context) {

    private val cacheFile = File(context.filesDir, "schedule.xml")

    /** Загружает последнюю скачанную версию schedule.xml, а если её нет — встроенную в assets. */
    suspend fun loadLocal(): RawSchedule = withContext(Dispatchers.IO) {
        val cached = runCatching {
            if (cacheFile.exists() && cacheFile.length() > 1024) {
                AscXmlParser.parse(cacheFile.readBytes())
            } else {
                null
            }
        }.getOrNull()

        cached ?: context.assets.open("schedule.xml").use { stream ->
            AscXmlParser.parse(stream.readBytes())
        }
    }

    /** Скачивает свежий schedule.xml с https://rsp.vkust.ru/schedule.xml и возвращает новое расписание, если хеш изменился (или при force=true). */
    suspend fun fetchFromRemote(current: RawSchedule, force: Boolean = false): FetchResult = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(SCHEDULE_XML_URL).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", "FreeJam-Raspisanie/1.0")
            try {
                val bytes = connection.inputStream.use { it.readBytes() }
                if (bytes.size < 1024) return@runCatching FetchResult.Error
                val fresh = AscXmlParser.parse(bytes)
                cacheFile.writeBytes(bytes)
                if (!force && fresh.meta.hash == current.meta.hash) {
                    FetchResult.Unchanged(fresh)
                } else {
                    FetchResult.Updated(fresh)
                }
            } finally {
                connection.disconnect()
            }
        }.getOrElse { FetchResult.Error }
    }
}

sealed interface FetchResult {
    data class Updated(val schedule: RawSchedule) : FetchResult
    data class Unchanged(val schedule: RawSchedule) : FetchResult
    data object Error : FetchResult
}
