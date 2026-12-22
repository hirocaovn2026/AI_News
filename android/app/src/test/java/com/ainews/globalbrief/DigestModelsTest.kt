package com.ainews.globalbrief

import com.ainews.globalbrief.data.model.DailyDigest
import com.ainews.globalbrief.data.model.FeedDefaults
import com.ainews.globalbrief.data.model.NewsArticle
import com.ainews.globalbrief.data.model.SavedArticleEntry
import com.ainews.globalbrief.data.model.SavedExportFormatter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DigestModelsTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun enforcedLimitCapsEachTopicAtTenArticles() {
        val articlesJson = (1..13).joinToString(",") { idx ->
            """
            {
              "id": "id-$idx",
              "topic_id": "ai",
              "rank": $idx,
              "source_name": "MIT Tech Review",
              "source_url": "https://example.com/$idx",
              "published_at": "2026-11-26T06:00:00Z",
              "read_minutes": 1,
              "title": "AI Story $idx",
              "summary": "Concise English summary."
            }
            """.trimIndent()
        }

        val payload = """
            {
              "schema_version": 2,
              "date": "2026-11-26",
              "generated_at": "2026-11-26T06:05:00Z",
              "max_articles_per_topic": 10,
              "total_articles": 13,
              "topics": [
                {
                  "id": "ai",
                  "name": "AI & Tech",
                  "article_count": 13,
                  "articles": [$articlesJson]
                }
              ]
            }
        """.trimIndent()

        val parsed = json.decodeFromString<DailyDigest>(payload).enforcedLimit()
        assertEquals(10, parsed.topics.first().articles.size)
        assertEquals(10, parsed.topics.first().articleCount)
        assertEquals(10, parsed.totalArticles)
    }

    @Test
    fun legacyBilingualJsonStillDeserializesCleanly() {
        val legacyPayload = """
            {
              "schema_version": 1,
              "date": "2026-11-26",
              "generated_at": "2026-11-26T06:05:00Z",
              "total_articles": 1,
              "topics": [
                {
                  "id": "space",
                  "name_en": "Space Science",
                  "name_vi": "Khoa học vũ trụ",
                  "overview_en": "Top Space Science updates.",
                  "overview_vi": "Tổng hợp tin vũ trụ.",
                  "article_count": 1,
                  "articles": [
                    {
                      "id": "space-legacy-1",
                      "topic_id": "space",
                      "rank": 1,
                      "source_name": "NASA",
                      "source_url": "https://nasa.gov/1",
                      "published_at": "2026-11-26T06:00:00Z",
                      "read_minutes": 1,
                      "title_en": "Voyager probe resumes telemetry",
                      "title_vi": "[EN-Source] Voyager probe resumes telemetry",
                      "summary_en": "Deep space engineers restored communications.",
                      "summary_vi": "Bản tin cũ...",
                      "key_points_en": ["Signal locked at Goldstone"],
                      "key_points_vi": ["Nguồn tin: NASA"],
                      "why_it_matters_en": "Extends interstellar science.",
                      "why_it_matters_vi": "Kéo dài sứ mệnh."
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = json.decodeFromString<DailyDigest>(legacyPayload).enforcedLimit()
        val topic = parsed.topics.first()
        val article = topic.articles.first()
        assertEquals("Space Science", topic.name)
        assertEquals("Top Space Science updates.", topic.overview)
        assertEquals("Voyager probe resumes telemetry", article.title)
        assertEquals("Deep space engineers restored communications.", article.summary)
        assertEquals(listOf("Signal locked at Goldstone"), article.keyPoints)
        assertEquals("Extends interstellar science.", article.whyItMatters)
    }

    @Test
    fun normalizeBaseUrlAppendsTrailingSlash() {
        assertEquals("", FeedDefaults.normalizeBaseUrl("   "))
        assertEquals(
            "https://raw.githubusercontent.com/user/repo/main/data/",
            FeedDefaults.normalizeBaseUrl("https://raw.githubusercontent.com/user/repo/main/data")
        )
        assertEquals(
            "https://api.github.com/repos/hirocaovn2026/AI_News/contents/data/daily_digest.json?ref=main",
            FeedDefaults.toGitHubApiRawUrl(
                "https://raw.githubusercontent.com/hirocaovn2026/AI_News/main/data/daily_digest.json"
            )
        )
    }

    @Test
    fun savedVaultRoundTripAndMarkdownExportWork() {
        val article = NewsArticle(
            id = "ai-99",
            topicId = "ai",
            rank = 1,
            sourceName = "Reuters",
            sourceUrl = "https://reuters.com/ai-99",
            publishedAt = "2026-11-26T06:00:00Z",
            title = "Global AI safety framework signed",
            summary = "Countries agreed on shared evaluation benchmarks.",
            keyPoints = listOf("Shared safety tests"),
            whyItMatters = "Sets baseline cross-border rules."
        )
        val entry = SavedArticleEntry(
            article = article,
            savedAt = "2026-11-26 21:20",
            isImportant = true,
            userNote = "Track regulatory enforcement timeline"
        )

        val encoded = json.encodeToString(listOf(entry))
        val decoded = json.decodeFromString<List<SavedArticleEntry>>(encoded)
        assertEquals(1, decoded.size)
        assertTrue(decoded.first().isImportant)
        assertEquals("Track regulatory enforcement timeline", decoded.first().userNote)

        val markdown = SavedExportFormatter.toMarkdown(decoded, "2026-11-26")
        assertTrue(markdown.contains("IMPORTANT"))
        assertTrue(markdown.contains("Global AI safety framework signed"))
        assertTrue(markdown.contains("Track regulatory enforcement timeline"))
    }
}
