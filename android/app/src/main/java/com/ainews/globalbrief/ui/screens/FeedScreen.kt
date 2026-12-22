package com.ainews.globalbrief.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ainews.globalbrief.data.model.ManifestEntry
import com.ainews.globalbrief.data.model.NewsArticle
import com.ainews.globalbrief.data.model.SavedArticleEntry
import com.ainews.globalbrief.ui.components.DeleteSavedConfirmDialog
import com.ainews.globalbrief.ui.components.EditionPickerDialog
import com.ainews.globalbrief.ui.components.NewsArticleCard
import com.ainews.globalbrief.ui.components.SaveManageDialog
import com.ainews.globalbrief.ui.components.SavedVaultFilterBar
import com.ainews.globalbrief.ui.components.SettingsDialog
import com.ainews.globalbrief.ui.components.TopicTabBar
import com.ainews.globalbrief.ui.components.shortTopicTitle
import com.ainews.globalbrief.ui.state.NewsUiState
import com.ainews.globalbrief.ui.theme.topicAccentColor

@Composable
fun FeedScreen(
    uiState: NewsUiState,
    isDark: Boolean,
    onRefresh: () -> Unit,
    onSelectSection: (String) -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onSaveArticle: (NewsArticle, Boolean?, String?) -> Unit,
    onDeleteSavedArticle: (String) -> Unit,
    onToggleSelectionMode: () -> Unit,
    onToggleBatchItem: (String) -> Unit,
    onSaveBatchSelected: (Boolean) -> List<SavedArticleEntry>,
    onSelectSavedTopicFilter: (String) -> Unit,
    onToggleSavedOnlyImportant: () -> Unit,
    onBuildExportMarkdown: (List<SavedArticleEntry>) -> String,
    onNotifyStatus: (String) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectEdition: (ManifestEntry) -> Unit,
    onSaveFeedConfig: (String, String) -> Unit,
    onToggleDark: () -> Unit,
    onDismissStatus: () -> Unit,
) {
    val context = LocalContext.current
    var showSettings by remember { mutableStateOf(false) }
    var showEditions by remember { mutableStateOf(false) }
    var manageTarget by remember { mutableStateOf<NewsArticle?>(null) }
    var deleteTarget by remember { mutableStateOf<NewsArticle?>(null) }
    var pendingExportText by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val content = pendingExportText
        pendingExportText = null
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotifyStatus("Exported stories to device storage.")
            }.onFailure { err ->
                onNotifyStatus("Unable to write file: ${err.message}")
            }
        }
    }

    fun launchExport(entries: List<SavedArticleEntry>, filePrefix: String) {
        if (entries.isEmpty()) return
        pendingExportText = onBuildExportMarkdown(entries)
        val datePart = uiState.digest?.date ?: "GlobalBrief"
        exportLauncher.launch("${filePrefix}_$datePart.md")
    }

    val digest = uiState.digest
    val topicsById = remember(digest) { digest?.topics?.associateBy { it.id }.orEmpty() }
    val visibleArticles = remember(uiState) { uiState.visibleArticles() }
    val isInSavedVault = uiState.selectedSection == NewsUiState.SECTION_SAVED

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Newspaper,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GlobalBrief",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Daily Briefings: AI • Space • Climate • Conflicts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isInSavedVault) {
                            IconButton(onClick = onToggleSelectionMode) {
                                Icon(
                                    imageVector = Icons.Rounded.Checklist,
                                    contentDescription = "Select stories to save",
                                    tint = if (uiState.isSelectionMode)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        IconButton(onClick = { onToggleSearch(!uiState.isSearchActive) }) {
                            Icon(
                                imageVector = if (uiState.isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search"
                            )
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh"
                            )
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }

                    if (uiState.isSearchActive) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search headlines, summaries, sources, or notes...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { showEditions = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Edition ${digest?.date ?: "--"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = "Max 10/topic • ≤ 2 pages/story",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (digest != null) {
                        TopicTabBar(
                            topics = digest.topics,
                            selectedSection = uiState.selectedSection,
                            totalCount = digest.totalArticles,
                            savedCount = uiState.savedVault.size,
                            onSelectSection = onSelectSection
                        )
                    }

                    if (isInSavedVault && digest != null) {
                        SavedVaultFilterBar(
                            topics = digest.topics,
                            selectedTopicFilter = uiState.savedTopicFilter,
                            onlyImportant = uiState.savedOnlyImportant,
                            filteredCount = visibleArticles.size,
                            onSelectTopicFilter = onSelectSavedTopicFilter,
                            onToggleOnlyImportant = onToggleSavedOnlyImportant,
                            onExportAllToPhone = {
                                launchExport(uiState.visibleSavedEntries(), "GlobalBrief_Saved")
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (uiState.isRefreshing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        bottomBar = {
            if (uiState.isSelectionMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.selectedBatchIds.size} selected",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = { onSaveBatchSelected(false) },
                            enabled = uiState.selectedBatchIds.isNotEmpty()
                        ) {
                            Text("Save")
                        }
                        Button(
                            onClick = {
                                val saved = onSaveBatchSelected(true)
                                launchExport(saved, "GlobalBrief_Selected")
                            },
                            enabled = uiState.selectedBatchIds.isNotEmpty()
                        ) {
                            Text("Save ⭐ & Export")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.feedBaseUrl.isBlank() && !isInSavedVault) {
                item(key = "feed_setup_tip") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Using bundled sample edition",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Open Settings to configure your GitHub Raw URL for daily updates.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { showSettings = true }) {
                                Text("Settings")
                            }
                        }
                    }
                }
            }

            if (!uiState.statusMessage.isNullOrBlank()) {
                item(key = "status_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissStatus) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            val activeTopic = uiState.currentTopic()
            if (activeTopic != null && activeTopic.overview.isNotBlank()) {
                item(key = "topic_overview_${activeTopic.id}") {
                    val accent = topicAccentColor(activeTopic.id, activeTopic.accentHex)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accent.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${activeTopic.name} Briefing",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeTopic.overview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (visibleArticles.isEmpty()) {
                item(key = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isInSavedVault)
                                    "No saved stories match your filter"
                                else
                                    "No matching stories found",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isInSavedVault)
                                    "Tap the bookmark icon on any story to save it permanently."
                                else
                                    "Try another topic tab or clear your search query.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(visibleArticles, key = { "${it.topicId}_${it.id}" }) { article ->
                    val topicMeta = topicsById[article.topicId]
                    val topicLabel = topicMeta?.let(::shortTopicTitle) ?: article.topicId.uppercase()
                    val savedEntry = uiState.savedById[article.id]

                    NewsArticleCard(
                        article = article,
                        topicLabel = topicLabel,
                        savedEntry = savedEntry,
                        isRead = article.id in uiState.readIds,
                        isSelectionMode = uiState.isSelectionMode,
                        isBatchSelected = article.id in uiState.selectedBatchIds,
                        showVaultActions = isInSavedVault,
                        onOpen = {
                            if (uiState.isSelectionMode) {
                                onToggleBatchItem(article.id)
                            } else {
                                onOpenArticle(article)
                            }
                        },
                        onBookmarkAction = {
                            if (savedEntry == null) {
                                onSaveArticle(article, false, "")
                            } else {
                                manageTarget = article
                            }
                        },
                        onExportSingle = savedEntry?.let { entry ->
                            { launchExport(listOf(entry), "GlobalBrief_${article.topicId}") }
                        },
                        onDeleteSaved = savedEntry?.let {
                            { deleteTarget = article }
                        }
                    )
                }
            }
        }
    }

    manageTarget?.let { article ->
        SaveManageDialog(
            article = article,
            existingEntry = uiState.savedById[article.id],
            onSave = { important, note -> onSaveArticle(article, important, note) },
            onExportSingle = {
                val entry = uiState.savedById[article.id]
                    ?: SavedArticleEntry(article = article, savedAt = uiState.digest?.date ?: "")
                launchExport(listOf(entry), "GlobalBrief_${article.topicId}")
            },
            onRequestDelete = { deleteTarget = article },
            onDismiss = { manageTarget = null }
        )
    }

    deleteTarget?.let { article ->
        DeleteSavedConfirmDialog(
            articleTitle = article.title,
            onConfirmDelete = { onDeleteSavedArticle(article.id) },
            onDismiss = { deleteTarget = null }
        )
    }

    if (showSettings) {
        SettingsDialog(
            currentFeedUrl = uiState.feedBaseUrl,
            currentGitHubToken = uiState.githubToken,
            isDark = isDark,
            onDismiss = { showSettings = false },
            onSaveFeedConfig = onSaveFeedConfig,
            onToggleDark = onToggleDark
        )
    }

    if (showEditions) {
        EditionPickerDialog(
            editions = uiState.manifest?.editions.orEmpty(),
            currentDate = digest?.date.orEmpty(),
            onSelectEdition = onSelectEdition,
            onDismiss = { showEditions = false }
        )
    }
}
