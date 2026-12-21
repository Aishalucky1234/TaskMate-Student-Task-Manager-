package com.example.taskmate

import androidx.test.ext.junit.runners.AndroidJUnit4
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class GeminiServiceTest {

    private lateinit var server: MockWebServer

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun geminiReturnsSuccessfulResponse() {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "choices": [{
                        "message": {
                          "content": "Hello from Gemini"
                        }
                      }]
                    }
                    """.trimIndent()
                )
        )

        val service = GeminiService(
            apiKey = "test-api-key",
            endpoint = server.url("/").toString()
        )

        val latch = CountDownLatch(1)
        var result = ""

        service.runAgent(
            prompt = "Hello",
            executeTool = { _, _, done -> done("OK") }
        ) {
            result = it
            latch.countDown()
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS))
        assertTrue(result.contains("Hello from Gemini"))

        val request = server.takeRequest()
        assertTrue(request.path == "/")
        assertTrue(request.getHeader("Authorization")
            .contains("Bearer test-api-key"))
    }

    @Test
    fun geminiHandlesApiError() {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"error":"Unauthorized"}""")
        )

        val service = GeminiService(
            apiKey = "wrong-key",
            endpoint = server.url("/").toString()
        )

        val latch = CountDownLatch(1)
        var result = ""

        service.runAgent(
            prompt = "Hello",
            executeTool = { _, _, done -> done("OK") }
        ) {
            result = it
            latch.countDown()
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS))
        assertTrue(result.contains("API error 401"))
    }
}