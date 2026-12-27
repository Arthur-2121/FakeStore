package com.fakestore.profile.data

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class ResumeDownloader(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .followSslRedirects(false)
        .build()
) {
    fun download(url: String, file: File) {
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Ошибка загрузки")
                val body = response.body ?: throw IOException("Пустой ответ")
                if (body.contentLength() > MAX_SIZE) throw IOException("Файл слишком большой")

                body.byteStream().buffered().use { input ->
                    val header = ByteArray(5)
                    var read = 0
                    while (read < header.size) {
                        val count = input.read(header, read, header.size - read)
                        if (count < 0) break
                        read += count
                    }
                    if (read != header.size || String(header, Charsets.US_ASCII) != "%PDF-") {
                        throw IOException("По ссылке нет PDF")
                    }
                    file.outputStream().use { output ->
                        output.write(header)
                        var total = header.size.toLong()
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            total += count
                            if (total > MAX_SIZE) throw IOException("Файл слишком большой")
                            output.write(buffer, 0, count)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    companion object {
        private const val MAX_SIZE = 20L * 1024 * 1024
    }
}
