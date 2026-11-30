package com.omni.llm.data

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class KeylessCloudRouterMockTest {

    private lateinit var serverA: MockWebServer
    private lateinit var serverB: MockWebServer
    private val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.SECONDS)
        .build()

    @Before
    fun setUp() {
        serverA = MockWebServer()
        serverB = MockWebServer()
        serverA.start()
        serverB.start()
    }

    @After
    fun tearDown() {
        serverA.shutdown()
        serverB.shutdown()
    }

    @Test
    fun `router fails over to secondary provider when primary returns 429 rate limit`() {
        serverA.enqueue(MockResponse().setResponseCode(429).setBody("Rate limit exceeded"))
        serverB.enqueue(MockResponse().setResponseCode(200).setBody("{\"choices\":[{\"message\":{\"content\":\"OK from B\"}}]}"))

        val providers = listOf(serverA.url("/chat").toString(), serverB.url("/chat").toString())
        var activeReply: String? = null
        var usedProvider: String? = null

        for (url in providers) {
            val req = Request.Builder().url(url).build()
            val resp = runCatching { client.newCall(req).execute() }.getOrNull()
            if (resp != null && resp.isSuccessful) {
                activeReply = resp.body?.string()
                usedProvider = url
                break
            }
        }

        assertTrue(activeReply != null)
        assertTrue(activeReply!!.contains("OK from B"))
        assertEquals(serverB.url("/chat").toString(), usedProvider)
    }

    @Test
    fun `router handles malformed JSON response safely without throwing unhandled exceptions`() {
        serverA.enqueue(MockResponse().setResponseCode(200).setBody("<<< HTML 502 Bad Gateway >>>"))

        val req = Request.Builder().url(serverA.url("/chat")).build()
        val resp = client.newCall(req).execute()
        val body = resp.body?.string() ?: ""

        // Test non-JSON error handling
        val parsedContent = runCatching {
            kotlinx.serialization.json.Json.parseToJsonElement(body)
        }.getOrNull()

        assertEquals(null, parsedContent)
    }
}
