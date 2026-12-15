/*
 * Copyright (c) 2018.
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

package com.oriondev.moneywallet.ui.fragment.single

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.fragment.app.Fragment
import com.oriondev.moneywallet.BuildConfig
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.ChangeLogLoader
import com.oriondev.moneywallet.background.LicenseLoader
import com.oriondev.moneywallet.model.ChangeLog
import com.oriondev.moneywallet.model.License
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

@Immutable
private data class AboutEntryUi(
    val iconRes: Int,
    val title: String,
    val subtitle: String? = null,
    val link: String? = null
)

@Immutable
private data class AboutSectionUi(
    val title: String?,
    val entries: List<AboutEntryUi>
)

private enum class AboutDialogState {
    NONE,
    CHANGELOG,
    LICENSES
}

/**
 * About screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val fillsWindow = resources.getBoolean(R.bool.panel_fills_window)
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val settings by ThemePreferencesStore.state.collectAsState()
                val systemDark = isSystemInDarkTheme()
                val isDark = when (settings.mode) {
                    AppThemeMode.SYSTEM_DEFAULT -> systemDark
                    AppThemeMode.LIGHT -> false
                    AppThemeMode.DARK -> true
                }
                val aboutModel = remember(context) { loadAboutData(context) }
                var dialogState by remember { mutableStateOf(AboutDialogState.NONE) }
                var changeLogs by remember { mutableStateOf<List<ChangeLog>?>(null) }
                var licenses by remember { mutableStateOf<List<License>?>(null) }

                LaunchedEffect(dialogState) {
                    if (dialogState == AboutDialogState.CHANGELOG && changeLogs == null) {
                        changeLogs = withContext(Dispatchers.IO) {
                            ChangeLogLoader(requireContext()).loadInBackground()
                        }
                    } else if (dialogState == AboutDialogState.LICENSES && licenses == null) {
                        licenses = withContext(Dispatchers.IO) {
                            LicenseLoader(requireContext()).loadInBackground()
                        }
                    }
                }

                CashLedgerTheme {
                    AboutScreenContent(
                        isDark = isDark,
                        fillsWindow = fillsWindow,
                        issueUrl = aboutModel.issueUrl,
                        extraSections = aboutModel.sections,
                        onOpenChangelog = { dialogState = AboutDialogState.CHANGELOG },
                        onRateApp = { openRateApp(requireContext()) },
                        onOpenLicenses = { dialogState = AboutDialogState.LICENSES },
                        onOpenUrl = { url -> openExternalUrl(url) }
                    )

                    when (dialogState) {
                        AboutDialogState.NONE -> Unit
                        AboutDialogState.CHANGELOG -> AboutChangeLogDialog(
                            items = changeLogs,
                            onDismiss = { dialogState = AboutDialogState.NONE }
                        )
                        AboutDialogState.LICENSES -> AboutLicensesDialog(
                            items = licenses,
                            onLicenseClick = { license -> license.url?.let { openExternalUrl(it) } },
                            onDismiss = { dialogState = AboutDialogState.NONE }
                        )
                    }
                }
            }
        }
    }

    private fun openRateApp(context: Context) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        try {
            startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            openExternalUrl("http://play.google.com/store/apps/details?id=${context.packageName}")
        }
    }

    private fun openExternalUrl(url: String) {
        if (url.isBlank()) {
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
        }
    }

    private data class AboutModel(
        val issueUrl: String?,
        val sections: List<AboutSectionUi>
    )

    private fun loadAboutData(context: Context): AboutModel {
        return try {
            val json = context.assets.open("resources/about.json")
                .bufferedReader()
                .use { it.readText() }
            val aboutObj = JSONObject(json)
            val issueUrl = aboutObj.optJSONObject("repository")?.optString("issue_url")?.ifBlank { null }
            val sections = ArrayList<AboutSectionUi>()
            val otherInfo = aboutObj.optJSONArray("other_info")
            if (otherInfo != null) {
                for (i in 0 until otherInfo.length()) {
                    val infoObj = otherInfo.getJSONObject(i)
                    val title = resolveString(context, infoObj.optString("name_resource"))
                    val itemsArray = infoObj.optJSONArray("items") ?: continue
                    val entries = ArrayList<AboutEntryUi>(itemsArray.length())
                    for (j in 0 until itemsArray.length()) {
                        val itemObj = itemsArray.getJSONObject(j)
                        val iconName = itemObj.optString("icon")
                        val iconRes = resolveDrawable(context, iconName)
                        val itemTitle = itemObj.optString("title").ifBlank {
                            resolveString(context, itemObj.optString("title_resource")).orEmpty()
                        }
                        val itemSubtitle = itemObj.optString("subtitle").ifBlank {
                            resolveString(context, itemObj.optString("subtitle_resource"))
                        }
                        val link = itemObj.optString("link").ifBlank { null }
                        entries.add(
                            AboutEntryUi(
                                iconRes = if (iconRes > 0) iconRes else R.drawable.ic_info_outline_24dp,
                                title = itemTitle,
                                subtitle = itemSubtitle,
                                link = link
                            )
                        )
                    }
                    sections.add(AboutSectionUi(title = title, entries = entries))
                }
            }
            AboutModel(issueUrl = issueUrl, sections = sections)
        } catch (_: Exception) {
            AboutModel(issueUrl = null, sections = emptyList())
        }
    }

    private fun resolveDrawable(context: Context, name: String): Int {
        if (name.isBlank()) {
            return 0
        }
        return context.resources.getIdentifier(name, "drawable", context.packageName)
    }

    private fun resolveString(context: Context, name: String): String? {
        if (name.isBlank()) {
            return null
        }
        val resId = context.resources.getIdentifier(name, "string", context.packageName)
        return if (resId > 0) context.getString(resId) else null
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutScreenContent(
    isDark: Boolean,
    fillsWindow: Boolean,
    issueUrl: String?,
    extraSections: List<AboutSectionUi>,
    onOpenChangelog: () -> Unit,
    onRateApp: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .asPaddingValues()
    val startInset = if (fillsWindow) insets.calculateStartPadding(layoutDirection) else 0.dp
    val endInset = if (fillsWindow) insets.calculateEndPadding(layoutDirection) else 0.dp
    val bottomInset = insets.calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("about_list"),
            contentPadding = PaddingValues(
                start = 16.dp + startInset,
                end = 16.dp + endInset,
                top = 12.dp,
                bottom = 24.dp + bottomInset
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "about_hero") {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(MaterialShapes.SoftBurst.toShape())
                                .background(colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                color = colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${stringResource(id = R.string.about_hint_version)} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "core_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.title_activity_about))
            }

            val coreCount = if (issueUrl != null) 4 else 3
            item(key = "about_changelog") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.about_hint_changelog),
                    shape = expressiveSegmentedShape(0, coreCount),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_track_changes_black_24dp)
                    },
                    onClick = onOpenChangelog
                )
            }
            item(key = "about_rate") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.about_hint_rate_app),
                    shape = expressiveSegmentedShape(1, coreCount),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_star_black_24dp)
                    },
                    onClick = onRateApp
                )
            }
            item(key = "about_licenses") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.about_hint_open_source_libraries),
                    shape = expressiveSegmentedShape(2, coreCount),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_library_books_black_24dp)
                    },
                    onClick = onOpenLicenses
                )
            }
            if (issueUrl != null) {
                item(key = "about_bug") {
                    ExpressiveListRowCard(
                        title = stringResource(id = R.string.about_hint_report_bug),
                        shape = expressiveSegmentedShape(3, coreCount),
                        containerColor = itemColor,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_bug_report_black_24dp)
                        },
                        onClick = { onOpenUrl(issueUrl) }
                    )
                }
            }

            extraSections.forEachIndexed { sectionIndex, section ->
                item(key = "about_spacer_$sectionIndex") {
                    Spacer(modifier = Modifier.height(14.dp))
                }
                if (!section.title.isNullOrBlank()) {
                    item(key = "about_sec_header_$sectionIndex") {
                        ExpressiveSectionHeader(title = section.title)
                    }
                }
                itemsIndexed(
                    items = section.entries,
                    key = { idx, item -> "about_${sectionIndex}_${idx}_${item.title}" }
                ) { idx, entry ->
                    ExpressiveListRowCard(
                        title = entry.title,
                        subtitle = entry.subtitle,
                        shape = expressiveSegmentedShape(idx, section.entries.size),
                        containerColor = itemColor,
                        leadingContent = {
                            ExpressiveShapeBadge(index = sectionIndex * 3 + idx + 4, iconRes = entry.iconRes)
                        },
                        onClick = { entry.link?.let(onOpenUrl) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutChangeLogDialog(
    items: List<ChangeLog>?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(id = R.string.dialog_change_log_title),
                style = MaterialTheme.typography.titleLargeEmphasized
            )
        },
        text = {
            if (items == null) {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    ExpressiveLoadingState()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items) { entry ->
                        if (entry.type == ChangeLog.TYPE_HEADER) {
                            Column(modifier = Modifier.padding(top = 6.dp)) {
                                Text(
                                    text = entry.versionName.orEmpty(),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (!entry.versionDate.isNullOrBlank()) {
                                    Text(
                                        text = entry.versionDate.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            val cleanText = HtmlCompat.fromHtml(
                                entry.changeText.orEmpty(),
                                HtmlCompat.FROM_HTML_MODE_COMPACT
                            ).toString().trim()
                            if (cleanText.isNotEmpty()) {
                                Text(
                                    text = "• $cleanText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutLicensesDialog(
    items: List<License>?,
    onLicenseClick: (License) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(id = R.string.title_licenses),
                style = MaterialTheme.typography.titleLargeEmphasized
            )
        },
        text = {
            if (items == null) {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    ExpressiveLoadingState()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items) { license ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onLicenseClick(license) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = license.name.orEmpty(),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOfNotNull(license.author, license.typeName)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        }
    )
}
