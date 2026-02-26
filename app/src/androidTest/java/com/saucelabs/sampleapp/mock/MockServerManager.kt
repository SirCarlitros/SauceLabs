package com.saucelabs.sampleapp.mock

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

/**
 * Thin wrapper around [MockWebServer].
 *
 * Responses are loaded and enqueued by [CassettePlayer] — this class only
 * owns the server lifecycle and the primitive [enqueue] used by the player.
 */
class MockServerManager {

    private val server = MockWebServer()

    /** Root URL of the running server, e.g. `http://localhost:54321/`. */
    val baseUrl: String get() = server.url("/").toString()

    fun start()    = server.start()
    fun shutdown() = server.shutdown()

    fun enqueue(body: String, code: Int = 200, contentType: String = "application/json") {
        server.enqueue(
            MockResponse()
                .setResponseCode(code)
                .addHeader("Content-Type", contentType)
                .setBody(body)
        )
    }
}

