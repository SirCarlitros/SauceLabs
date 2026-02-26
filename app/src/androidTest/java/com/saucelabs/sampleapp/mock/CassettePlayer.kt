package com.saucelabs.sampleapp.mock

import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject

/**
 * Loads a cassette JSON file from `androidTest/assets/cassettes/` and enqueues
 * every recorded response into [MockServerManager] in the original order.
 *
 * A cassette represents one complete recorded session (e.g., a full checkout flow).
 * It is loaded **once** at the start of a test — the mock server then replays
 * each response as the app makes its API calls during the UI flow.
 *
 * ## Cassette format (`assets/cassettes/<name>.json`)
 * ```json
 * {
 *   "name": "checkout_flow",
 *   "interactions": [
 *     {
 *       "request":  { "method": "POST", "path": "/api/login" },
 *       "response": { "status": 200, "headers": {...}, "body": {...} }
 *     },
 *     ...
 *   ]
 * }
 * ```
 * The `body` field may be a JSON object or a plain string — both are supported.
 *
 * ## Usage in a test
 * ```kotlin
 * CassettePlayer(mockServer).load("checkout_flow.json")
 * Page<LoginPage>()...
 * ```
 */
class CassettePlayer(private val mockServer: MockServerManager) {

    /**
     * Reads [fileName] from `assets/cassettes/`, parses every interaction,
     * and bulk-enqueues all responses into [mockServer].
     */
    fun load(fileName: String) {
        val raw = readCassetteFile(fileName)
        val root = JSONObject(raw)
        val interactions = root.getJSONArray("interactions")

        repeat(interactions.length()) { index ->
            val interaction = interactions.getJSONObject(index)
            val response = interaction.getJSONObject("response")

            val status = response.getInt("status")
            val body = response.get("body").toString()
            val contentType = response.optJSONObject("headers")
                ?.optString("Content-Type", "application/json")
                ?: "application/json"

            mockServer.enqueue(body = body, code = status, contentType = contentType)
        }
    }

    private fun readCassetteFile(fileName: String): String {
        val path = "cassettes/$fileName"
        return try {
            InstrumentationRegistry.getInstrumentation()
                .context   // test APK context — owns the assets
                .assets
                .open(path)
                .bufferedReader()
                .use { it.readText() }
        } catch (e: Exception) {
            throw IllegalArgumentException("Cassette not found: $path", e)
        }
    }
}
