/*
 * Copyright (c) 2026 solomonrajan.
 *
 * This file is part of MoneyWallet.
 *
 * MoneyWallet is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MoneyWallet is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MoneyWallet.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.oriondev.moneywallet.ui.screen.components

import android.graphics.Typeface
import android.text.style.StyleSpan
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.text.HtmlCompat
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.ChangeLog
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore

@Immutable
data class ChangeLogVersionSection(
    val versionName: String,
    val versionDate: String?,
    val changes: List<String>
)

/**
 * Groups flat [ChangeLog] header/item entries produced by [com.oriondev.moneywallet.background.ChangeLogLoader]
 * into structured per-version sections for Material 3 Expressive segmented rendering.
 */
fun groupChangeLogsByVersion(items: List<ChangeLog>): List<ChangeLogVersionSection> {
    val sections = ArrayList<ChangeLogVersionSection>()
    var currentVersion: String? = null
    var currentDate: String? = null
    var currentChanges = ArrayList<String>()

    fun flushCurrent() {
        val version = currentVersion ?: return
        if (currentChanges.isNotEmpty() || version.isNotBlank()) {
            sections.add(
                ChangeLogVersionSection(
                    versionName = version,
                    versionDate = currentDate,
                    changes = currentChanges.toList()
                )
            )
        }
        currentChanges = ArrayList()
    }

    for (entry in items) {
        if (entry.type == ChangeLog.TYPE_HEADER) {
            flushCurrent()
            currentVersion = entry.versionName.orEmpty().trim()
            currentDate = entry.versionDate?.trim()?.ifBlank { null }
        } else {
            val raw = entry.changeText?.trim().orEmpty()
            if (raw.isNotEmpty()) {
                if (currentVersion == null) {
                    currentVersion = ""
                    currentDate = null
                }
                currentChanges.add(raw)
            }
        }
    }
    flushCurrent()
    return sections
}

private fun formatChangeLogHtml(rawHtml: String): AnnotatedString {
    val spanned = HtmlCompat.fromHtml(rawHtml, HtmlCompat.FROM_HTML_MODE_COMPACT)
    val text = spanned.toString().trim()
    val leadingWhitespace = spanned.toString().indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
    return buildAnnotatedString {
        append(text)
        val styleSpans = spanned.getSpans(0, spanned.length, StyleSpan::class.java)
        for (span in styleSpans) {
            val start = (spanned.getSpanStart(span) - leadingWhitespace).coerceIn(0, text.length)
            val end = (spanned.getSpanEnd(span) - leadingWhitespace).coerceIn(0, text.length)
            if (start < end) {
                when (span.style) {
                    Typeface.BOLD -> addStyle(SpanStyle(fontWeight = FontWeight.SemiBold), start, end)
                    Typeface.ITALIC -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
                    Typeface.BOLD_ITALIC -> addStyle(
                        SpanStyle(fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic),
                        start,
                        end
                    )
                }
            }
        }
    }
}

@Composable
fun ExpressiveChangeLogDialog(
    items: List<ChangeLog>?,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ExpressiveChangeLogContent(
            items = items,
            onDismiss = onDismiss
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveChangeLogContent(
    items: List<ChangeLog>?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by ThemePreferencesStore.state.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.mode) {
        AppThemeMode.SYSTEM_DEFAULT -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colorScheme = MaterialTheme.colorScheme
    val segmentColor = if (isDark) colorScheme.surfaceContainer else colorScheme.surfaceContainerLowest
    val sections = remember(items) {
        items?.let(::groupChangeLogsByVersion)
    }

    Surface(
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .heightIn(max = 640.dp),
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp
    ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ExpressiveShapeBadge(
                        index = 0,
                        iconRes = R.drawable.ic_track_changes_black_24dp,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.dialog_change_log_title),
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val latestVersion = sections?.firstOrNull()?.versionName
                        if (!latestVersion.isNullOrBlank()) {
                            Text(
                                text = stringResource(id = R.string.relative_string_version_name, latestVersion),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    when {
                        sections == null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            ) {
                                ExpressiveLoadingState()
                            }
                        }
                        sections.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(id = R.string.dialog_change_log_title),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                sections.forEachIndexed { sectionIndex, section ->
                                    val isLatest = sectionIndex == 0
                                    if (sectionIndex > 0) {
                                        item(key = "cl_spacer_$sectionIndex") {
                                            Spacer(modifier = Modifier.height(14.dp))
                                        }
                                    }
                                    item(key = "cl_header_${sectionIndex}_${section.versionName}") {
                                        ChangeLogVersionHeader(
                                            section = section,
                                            isLatest = isLatest
                                        )
                                    }
                                    itemsIndexed(
                                        items = section.changes,
                                        key = { itemIndex, _ -> "cl_item_${sectionIndex}_$itemIndex" }
                                    ) { itemIndex, changeHtml ->
                                        ChangeLogSegmentedItem(
                                            rawHtml = changeHtml,
                                            isLatestSection = isLatest,
                                            shape = expressiveSegmentedShape(itemIndex, section.changes.size),
                                            containerColor = segmentColor
                                        )
                                    }
                                }
                                item(key = "cl_bottom_spacer") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(
                            text = stringResource(id = android.R.string.ok),
                            style = MaterialTheme.typography.labelLargeEmphasized
                        )
                    }
                }
            }
        }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChangeLogVersionHeader(
    section: ChangeLogVersionSection,
    isLatest: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (section.versionName.isNotBlank()) {
                stringResource(id = R.string.relative_string_version_name, section.versionName)
            } else {
                stringResource(id = R.string.dialog_change_log_title)
            },
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = if (isLatest) colorScheme.primary else colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (isLatest) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer
            ) {
                Text(
                    text = stringResource(id = R.string.changelog_badge_latest),
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (!section.versionDate.isNullOrBlank()) {
            Text(
                text = section.versionDate,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ChangeLogSegmentedItem(
    rawHtml: String,
    isLatestSection: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    containerColor: androidx.compose.ui.graphics.Color
) {
    val colorScheme = MaterialTheme.colorScheme
    val formattedText = remember(rawHtml) { formatChangeLogHtml(rawHtml) }
    val dotColor = if (isLatestSection) colorScheme.primary else colorScheme.outline

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 7.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = formattedText,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
