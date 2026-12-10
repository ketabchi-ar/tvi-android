package ir.tvi.app

import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.SmartSearchResponse
import ir.tvi.app.data.remote.UserListDetailDto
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

    @Test
    fun parseCustomListDetailWithUsernameSlugShareUrl() {
        val raw = """
            {
              "id": 12,
              "user_id": "u1",
              "username": "ardalan",
              "title": "Best Sci-Fi",
              "slug": "best-sci-fi",
              "is_favorite": false,
              "share_path": "/ardalan/best-sci-fi",
              "share_url": "https://tvi.ir/ardalan/best-sci-fi",
              "items": [
                {"id": 14, "title": "Inception", "imdb_rank": 14, "imdb_rating": 8.8}
              ]
            }
        """.trimIndent()

        val list = json.decodeFromString<UserListDetailDto>(raw)
        assertEquals("/ardalan/best-sci-fi", list.sharePath)
        assertEquals("https://tvi.ir/ardalan/best-sci-fi", list.shareUrl)
        assertEquals(14, list.items.first().imdbRank)
    }
}
