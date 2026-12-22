package com.ainews.globalbrief.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ainews.globalbrief.data.model.ManifestEntry
import com.ainews.globalbrief.data.model.NewsArticle
import com.ainews.globalbrief.data.model.SavedArticleEntry
import com.ainews.globalbrief.data.model.TopicDigest
import com.ainews.globalbrief.ui.state.NewsUiState
import com.ainews.globalbrief.ui.theme.topicAccentColor

fun topicIcon(topicId: String): ImageVector {
    return when (topicId) {
        "ai" -> Icons.Rounded.AutoAwesome
        "space" -> Icons.Rounded.RocketLaunch
        "climate" -> Icons.Rounded.Eco
        "conflict" -> Icons.Rounded.Shield
        NewsUiState.SECTION_SAVED -> Icons.Rounded.Bookmark
        else -> Icons.Rounded.Public
    }
}

fun shortTopicTitle(topic: TopicDigest): String {
    return when (topic.id) {
        "ai" -> "AI"
        "space" -> "Space"
        "climate" -> "Climate"
        "conflict" -> "Conflicts"
        else -> topic.name.ifBlank { topic.id.uppercase() }
    }
}

fun shortTopicTitleById(topicId: String): String {
    return when (topicId) {
        "ai" -> "AI"
        "space" -> "Space"
        "climate" -> "Climate"
        "conflict" -> "Conflicts"
        else -> topicId.uppercase()
    }
}

fun formatTimestampCompact(isoString: String): String {
    if (isoString.length >= 16 && isoString.contains("T")) {
        return isoString.substring(5, 10) + " " + isoString.substring(11, 16) + " UTC"
    }
    return isoString.take(10)
}

@Composable
fun TopicTabBar(
    topics: List<TopicDigest>,
    selectedSection: String,
    totalCount: Int,
    savedCount: Int,
    onSelectSection: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = NewsUiState.SECTION_ALL) {
            TopicPill(
                label = "All ($totalCount)",
                icon = topicIcon(NewsUiState.SECTION_ALL),
                accentColor = MaterialTheme.colorScheme.primary,
                selected = selectedSection == NewsUiState.SECTION_ALL,
                onClick = { onSelectSection(NewsUiState.SECTION_ALL) }
            )
        }
        items(topics, key = { it.id }) { topic ->
            TopicPill(
                label = "${shortTopicTitle(topic)} (${topic.articles.size})",
                icon = topicIcon(topic.id),
                accentColor = topicAccentColor(topic.id, topic.accentHex),
                selected = selectedSection == topic.id,
                onClick = { onSelectSection(topic.id) }
            )
        }
        item(key = NewsUiState.SECTION_SAVED) {
            TopicPill(
                label = "Saved ($savedCount)",
                icon = topicIcon(NewsUiState.SECTION_SAVED),
                accentColor = Color(0xFFD97706),
                selected = selectedSection == NewsUiState.SECTION_SAVED,
                onClick = { onSelectSection(NewsUiState.SECTION_SAVED) }
            )
        }
    }
}

@Composable
private fun TopicPill(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container = if (selected) accentColor else MaterialTheme.colorScheme.surface
    val content = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = content,
        border = border,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (selected) Color.White else accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun SavedVaultFilterBar(
    topics: List<TopicDigest>,
    selectedTopicFilter: String,
    onlyImportant: Boolean,
    filteredCount: Int,
    onSelectTopicFilter: (String) -> Unit,
    onToggleOnlyImportant: () -> Unit,
    onExportAllToPhone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Saved Vault ($filteredCount)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onExportAllToPhone,
                enabled = filteredCount > 0,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export (.md)", style = MaterialTheme.typography.labelMedium)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "vault_important") {
                FilterChip(
                    selected = onlyImportant,
                    onClick = onToggleOnlyImportant,
                    label = { Text("Important") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFD97706)
                        )
                    }
                )
            }
            item(key = "vault_all") {
                FilterChip(
                    selected = selectedTopicFilter == NewsUiState.SECTION_ALL,
                    onClick = { onSelectTopicFilter(NewsUiState.SECTION_ALL) },
                    label = { Text("All topics") }
                )
            }
            items(topics, key = { "vault_${it.id}" }) { topic ->
                FilterChip(
                    selected = selectedTopicFilter == topic.id,
                    onClick = { onSelectTopicFilter(topic.id) },
                    label = { Text(shortTopicTitleById(topic.id)) }
                )
            }
        }
    }
}

@Composable
fun NewsArticleCard(
    article: NewsArticle,
    topicLabel: String,
    savedEntry: SavedArticleEntry?,
    isRead: Boolean,
    isSelectionMode: Boolean = false,
    isBatchSelected: Boolean = false,
    showVaultActions: Boolean = false,
    onOpen: () -> Unit,
    onBookmarkAction: () -> Unit,
    onExportSingle: (() -> Unit)? = null,
    onDeleteSaved: (() -> Unit)? = null,
) {
    val accent = topicAccentColor(article.topicId)
    val isSaved = savedEntry != null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBatchSelected)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else
                MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isBatchSelected) 2.dp else 1.dp,
            color = if (isBatchSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Icon(
                        imageVector = if (isBatchSelected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = "Select story",
                        tint = if (isBatchSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .padding(end = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "$topicLabel • #${article.rank}",
                        color = accent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (savedEntry?.isImportant == true) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Important",
                                color = Color(0xFF92400E),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${article.sourceName} · ${article.readMinutes}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isRead && !isSelectionMode) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Read",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 2.dp)
                    )
                }
                if (!isSelectionMode) {
                    IconButton(
                        onClick = onBookmarkAction,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Manage saved story" else "Save story",
                            tint = if (isSaved) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (!article.imageUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (savedEntry != null && (showVaultActions || savedEntry.userNote.isNotBlank())) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Saved: ${savedEntry.savedAt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (savedEntry.userNote.isNotBlank()) {
                            Text(
                                text = "Note: ${savedEntry.userNote}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (showVaultActions) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = onBookmarkAction,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.EditNote, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit / ⭐")
                                }
                                if (onExportSingle != null) {
                                    TextButton(
                                        onClick = onExportSingle,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Export")
                                    }
                                }
                                if (onDeleteSaved != null) {
                                    TextButton(
                                        onClick = onDeleteSaved,
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SaveManageDialog(
    article: NewsArticle,
    existingEntry: SavedArticleEntry?,
    onSave: (isImportant: Boolean, userNote: String) -> Unit,
    onExportSingle: () -> Unit,
    onRequestDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var isImportant by remember(article.id, existingEntry) {
        mutableStateOf(existingEntry?.isImportant ?: false)
    }
    var noteText by remember(article.id, existingEntry) {
        mutableStateOf(existingEntry?.userNote ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingEntry == null) "Save to Vault" else "Manage Saved Story",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Saved stories stay permanently in the app (unaffected by daily news updates) until you delete them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFD97706)
                        )
                        Text("Mark as Important", style = MaterialTheme.typography.titleSmall)
                    }
                    Switch(checked = isImportant, onCheckedChange = { isImportant = it })
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal note (optional)") },
                    placeholder = { Text("e.g. Track EU AI Act impact...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        onExportSingle()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export story as Markdown (.md)")
                }
                if (existingEntry != null && onRequestDelete != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onRequestDelete()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove from Saved Vault")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(isImportant, noteText.trim())
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun DeleteSavedConfirmDialog(
    articleTitle: String,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Delete", style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                text = "Are you sure you want to permanently remove \"$articleTitle\" from your Saved Vault?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmDelete()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SettingsDialog(
    currentFeedUrl: String,
    currentGitHubToken: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSaveFeedConfig: (String, String) -> Unit,
    onToggleDark: () -> Unit,
) {
    var urlText by remember(currentFeedUrl) { mutableStateOf(currentFeedUrl) }
    var tokenText by remember(currentGitHubToken) { mutableStateOf(currentGitHubToken) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Settings", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter your GitHub Raw data/ folder URL to fetch daily briefings automatically:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("Feed Base URL") },
                    placeholder = { Text("https://raw.githubusercontent.com/user/repo/main/data/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tokenText,
                    onValueChange = { tokenText = it },
                    label = { Text("GitHub Token (only needed if repo is Private)") },
                    placeholder = { Text("github_pat_... (Contents: Read-only)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isDark, onCheckedChange = { onToggleDark() })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSaveFeedConfig(urlText, tokenText)
                onDismiss()
            }) {
                Text("Save & Refresh")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun EditionPickerDialog(
    editions: List<ManifestEntry>,
    currentDate: String,
    onSelectEdition: (ManifestEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Select Edition", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (editions.isEmpty()) {
                    Text("No archived editions available yet.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    editions.take(10).forEach { entry ->
                        val selected = entry.date == currentDate
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectEdition(entry)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline
                                            )
                                    )
                                    Text(
                                        text = entry.date,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "${entry.totalArticles} stories",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
