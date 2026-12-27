package com.fakestore.profile

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import com.fakestore.profile.data.ResumeDownloader
import com.fakestore.profile.domain.model.Profile
import java.io.IOException
import java.io.File

class ProfileTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun validResumeUrl() {
        assertTrue(Profile(resumeUrl = "").isResumeUrlValid())
        assertTrue(Profile(resumeUrl = "https://example.com/cv.pdf").isResumeUrlValid())
        assertFalse(Profile(resumeUrl = "not a link").isResumeUrlValid())
        assertFalse(Profile(resumeUrl = "file:///cv.pdf").isResumeUrlValid())
        assertFalse(Profile(resumeUrl = "http://example.com/cv.pdf").isResumeUrlValid())
    }

    @Test
    fun downloadPdf() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("%PDF-1.4\nexample"))
            val file = temp.newFile("resume.pdf")
            ResumeDownloader().download(server.url("/cv.pdf").toString(), file)
            assertEquals("%PDF-1.4\nexample", file.readText())
            assertEquals("/cv.pdf", server.takeRequest().path)
        }
    }

    @Test
    fun rejectHtml() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("<html>error</html>"))
            val file = File(temp.root, "resume.pdf")
            try {
                ResumeDownloader().download(server.url("/cv").toString(), file)
                fail("Ожидалась ошибка")
            } catch (e: IOException) {
                assertFalse(file.exists())
            }
        }
    }

    @Test
    fun failedRequest() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(404))
            val file = temp.newFile("resume.pdf")
            try {
                ResumeDownloader().download(server.url("/cv.pdf").toString(), file)
                fail("Ожидалась ошибка")
            } catch (e: IOException) {
                assertFalse(file.exists())
            }
        }
    }
}
