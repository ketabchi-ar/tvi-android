package ir.tvi.app

import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.SmartSearchResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiModelsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parseSmartSearchResponseWithPersianTitle() {
        val raw = """
            {
              "results": [
                {
                  "id": 1,
                  "title": "Inception",
                  "title_fa": "تلقین",
                  "genre": "Sci-Fi",
                  "status": "Movie"
                }
              ],
              "source": "local"
            }
        """.trimIndent()

        val parsed = json.decodeFromString<SmartSearchResponse>(raw)
        assertEquals("local", parsed.source)
        assertEquals(1, parsed.results.size)
        val show: ShowDto = parsed.results.first()
        assertEquals("تلقین", show.titleFa)
    }
}
