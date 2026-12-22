@file:OptIn(ExperimentalSerializationApi::class)

package com.ainews.globalbrief.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

object FeedDefaults {
    /**
     * Default GitHub raw data directory for this repository.
     * Can be changed anytime inside the app's Settings dialog.
     */
    const val DEFAULT_FEED_BASE_URL = "https://raw.githubusercontent.com/hirocaovn2026/AI_News/main/data/"
    const val MAX_ARTICLES_PER_TOPIC = 10

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    /**
     * Converts https://raw.githubusercontent.com/{owner}/{repo}/{branch}/{path}
     * to GitHub Contents API URL for reliable private-repo access with Fine-Grained PATs.
     */
    fun toGitHubApiRawUrl(rawUrl: String): String? {
        val prefix = "https://raw.githubusercontent.com/"
        if (!rawUrl.startsWith(prefix)) return null
        val parts = rawUrl.removePrefix(prefix).split("/", limit = 4)
        if (parts.size < 4) return null
        val (owner, repo, branch, path) = parts
        if (owner.isBlank() || repo.isBlank() || branch.isBlank() || path.isBlank()) return null
        return "https://api.github.com/repos/$owner/$repo/contents/$path?ref=$branch"
    }
}

@Serializable
data class NewsArticle(
    val id: String,
    @SerialName("topic_id") val topicId: String,
    val rank: Int,
    @SerialName("source_name") val sourceName: String,
    @SerialName("source_url") val sourceUrl: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("published_at") val publishedAt: String,
    @SerialName("read_minutes") val readMinutes: Int = 1,
    @JsonNames("title_en") val title: String = "",
    @JsonNames("summary_en") val summary: String = "",
    @SerialName("key_points") @JsonNames("key_points_en") val keyPoints: List<String> = emptyList(),
    @SerialName("why_it_matters") @JsonNames("why_it_matters_en") val whyItMatters: String = "",
)

@Serializable
data class SavedArticleEntry(
    val article: NewsArticle,
    @SerialName("saved_at") val savedAt: String,
    @SerialName("is_important") val isImportant: Boolean = false,
    @SerialName("user_note") val userNote: String = "",
)

@Serializable
data class TopicDigest(
    val id: String,
    @JsonNames("name_en") val name: String = "",
    @JsonNames("description_en") val description: String = "",
    @SerialName("accent_hex") val accentHex: String = "#2563EB",
    @JsonNames("overview_en") val overview: String = "",
    @SerialName("article_count") val articleCount: Int = 0,
    val articles: List<NewsArticle> = emptyList(),
)

@Serializable
data class DailyDigest(
    @SerialName("schema_version") val schemaVersion: Int = 2,
    val date: String,
    @SerialName("generated_at") val generatedAt: String,
    @SerialName("max_articles_per_topic") val maxArticlesPerTopic: Int = FeedDefaults.MAX_ARTICLES_PER_TOPIC,
    @SerialName("total_articles") val totalArticles: Int = 0,
    val topics: List<TopicDigest> = emptyList(),
) {
    fun enforcedLimit(): DailyDigest {
        val cappedTopics = topics.map { topic ->
            val cappedArticles = topic.articles.take(FeedDefaults.MAX_ARTICLES_PER_TOPIC)
            topic.copy(
                articleCount = cappedArticles.size,
                articles = cappedArticles
            )
        }
        return copy(
            topics = cappedTopics,
            totalArticles = cappedTopics.sumOf { it.articles.size }
        )
    }
}

@Serializable
data class ManifestEntry(
    val date: String,
    @SerialName("generated_at") val generatedAt: String,
    @SerialName("total_articles") val totalArticles: Int = 0,
    val path: String,
)

@Serializable
data class DigestManifest(
    @SerialName("latest_date") val latestDate: String,
    @SerialName("updated_at") val updatedAt: String,
    val editions: List<ManifestEntry> = emptyList(),
)

object SavedExportFormatter {
    fun toMarkdown(entries: List<SavedArticleEntry>, exportedDateLabel: String): String {
        return buildString {
            appendLine("# GlobalBrief — Saved Important Stories ($exportedDateLabel)")
            appendLine()
            appendLine("Total articles: ${entries.size}")
            appendLine()
            entries.forEachIndexed { idx, entry ->
                val a = entry.article
                val star = if (entry.isImportant) "IMPORTANT | " else ""
                appendLine("---")
                appendLine("## ${idx + 1}. ${star}[${a.topicId.uppercase()}] ${a.title}")
                appendLine()
                appendLine("- **Source:** ${a.sourceName} | **Published:** ${a.publishedAt}")
                appendLine("- **Saved at:** ${entry.savedAt}")
                appendLine("- **Original link:** ${a.sourceUrl}")
                if (entry.userNote.isNotBlank()) {
                    appendLine("- **Personal note:** ${entry.userNote}")
                }
                appendLine()
                appendLine("### Summary")
                appendLine(a.summary)
                if (a.keyPoints.isNotEmpty()) {
                    appendLine()
                    appendLine("### Key Takeaways")
                    a.keyPoints.forEachIndexed { kpIdx, point ->
                        appendLine("${kpIdx + 1}. $point")
                    }
                }
                if (a.whyItMatters.isNotBlank()) {
                    appendLine()
                    appendLine("**Why It Matters:** ${a.whyItMatters}")
                }
                appendLine()
            }
        }
    }
}
