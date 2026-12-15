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

package com.oriondev.moneywallet.ui.activity

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.service.UpgradeLegacyEditionIntentService
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme

/**
 * Welcome & legacy upgrade launcher rendered in pure Jetpack Compose with Material Design 3 Expressive.
 */
class LauncherActivity : ThemedActivity() {

    private var mUpgradeLegacyEditionError by mutableStateOf<String?>(null)
    private var mUpgradeInProgress by mutableStateOf(false)

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isMainScreenAtTheBaseOfThisTask()) {
            finish()
            return
        }
        if (UpgradeLegacyEditionIntentService.isLegacyEditionDetected(this)) {
            val intentFilter = IntentFilter().apply {
                addAction(LocalAction.ACTION_LEGACY_EDITION_UPGRADE_STARTED)
                addAction(LocalAction.ACTION_LEGACY_EDITION_UPGRADE_FINISHED)
                addAction(LocalAction.ACTION_LEGACY_EDITION_UPGRADE_FAILED)
            }
            LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, intentFilter)
            if (savedInstanceState == null) {
                startService(Intent(this, UpgradeLegacyEditionIntentService::class.java))
            } else {
                mUpgradeLegacyEditionError = savedInstanceState.getString(SS_UPGRADE_ERROR)
            }
            setContent {
                CashLedgerTheme {
                    LauncherUpgradeScreen(
                        inProgress = mUpgradeInProgress,
                        errorMessage = mUpgradeLegacyEditionError,
                        onAcknowledgeError = { startMainActivity() }
                    )
                }
            }
        } else if (isFirstStart()) {
            setContent {
                CashLedgerTheme {
                    LauncherFirstStartScreen(
                        onStartFresh = {
                            @Suppress("DEPRECATION")
                            startActivityForResult(
                                Intent(this@LauncherActivity, TutorialActivity::class.java),
                                REQUEST_FIRST_START
                            )
                        },
                        onRestoreBackup = {
                            val intent = Intent(this@LauncherActivity, BackupListActivity::class.java).apply {
                                putExtra(BackupListActivity.BACKUP_MODE, BackupListActivity.RESTORE_ONLY)
                            }
                            @Suppress("DEPRECATION")
                            startActivityForResult(intent, REQUEST_FIRST_START)
                        }
                    )
                }
            }
        } else {
            startMainActivity()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_UPGRADE_ERROR, mUpgradeLegacyEditionError)
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver)
    }

    private fun isFirstStart(): Boolean {
        if (PreferenceManager.isFirstStartDone()) {
            return false
        }
        val wallets = walletCount()
        if (wallets == 0) {
            return true
        }
        if (wallets > 0) {
            PreferenceManager.setIsFirstStartDone(true)
        }
        return false
    }

    private fun walletCount(): Int {
        contentResolver.query(
            DataContentProvider.CONTENT_WALLETS,
            arrayOf(Contract.Wallet.ID),
            null,
            null,
            null
        )?.use { cursor ->
            return cursor.count
        }
        return -1
    }

    @Suppress("DEPRECATION")
    private fun isMainScreenAtTheBaseOfThisTask(): Boolean {
        if (isTaskRoot) {
            return false
        }
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val appTasks = manager.appTasks ?: return false
        for (task in appTasks) {
            val info = try {
                task.taskInfo
            } catch (_: IllegalArgumentException) {
                continue
            }
            if (info != null && info.persistentId == taskId) {
                val base = info.baseActivity
                if (base != null && MainActivity::class.java.name == base.className) {
                    return true
                }
            }
        }
        return false
    }

    private fun startMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        publishShortcuts()
        finish()
    }

    private fun publishShortcuts() {
        val transaction = ShortcutInfoCompat.Builder(this, "fast_transaction")
            .setShortLabel(getString(R.string.title_activity_new_transaction))
            .setLongLabel(getString(R.string.title_activity_new_transaction))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_add_24dp))
            .setIntent(Intent(Intent.ACTION_VIEW, null, this, NewEditTransactionActivity::class.java))
            .setRank(0)
            .build()
        val transfer = ShortcutInfoCompat.Builder(this, "fast_transfer")
            .setShortLabel(getString(R.string.title_activity_new_transfer))
            .setLongLabel(getString(R.string.title_activity_new_transfer))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_transfer_24dp))
            .setIntent(Intent(Intent.ACTION_VIEW, null, this, NewEditTransferActivity::class.java))
            .setRank(1)
            .build()
        ShortcutManagerCompat.addDynamicShortcuts(this, listOf(transaction, transfer))
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_FIRST_START) {
            if (resultCode == RESULT_OK) {
                PreferenceManager.setIsFirstStartDone(true)
                startMainActivity()
            }
        } else {
            @Suppress("DEPRECATION")
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private val mBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != null) {
                when (intent.action) {
                    LocalAction.ACTION_LEGACY_EDITION_UPGRADE_STARTED -> mUpgradeInProgress = true
                    LocalAction.ACTION_LEGACY_EDITION_UPGRADE_FINISHED -> startMainActivity()
                    LocalAction.ACTION_LEGACY_EDITION_UPGRADE_FAILED -> {
                        mUpgradeInProgress = false
                        mUpgradeLegacyEditionError = intent.getStringExtra(
                            UpgradeLegacyEditionIntentService.ERROR_MESSAGE
                        )
                    }
                }
            }
        }
    }

    companion object {
        private const val SS_UPGRADE_ERROR = "LauncherActivity::SavedState::UpgradeLegacyEditionError"
        private const val REQUEST_FIRST_START = 273
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LauncherFirstStartScreen(
    onStartFresh: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(MaterialShapes.SoftBurst.toShape())
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onStartFresh,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.MediumContainerHeight)
                ) {
                    Text(
                        text = stringResource(id = R.string.activity_launcher_first_start_button_first_time),
                        style = MaterialTheme.typography.titleSmallEmphasized
                    )
                }

                OutlinedButton(
                    onClick = onRestoreBackup,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.MediumContainerHeight)
                ) {
                    Text(
                        text = stringResource(id = R.string.activity_launcher_first_start_button_restore_backup),
                        style = MaterialTheme.typography.titleSmallEmphasized
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LauncherUpgradeScreen(
    inProgress: Boolean,
    errorMessage: String?,
    onAcknowledgeError: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_restore_24dp),
                    contentDescription = null,
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp)
                )
            }
            if (inProgress) {
                LoadingIndicator(
                    modifier = Modifier.size(44.dp),
                    color = colorScheme.primary
                )
            }
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = colorScheme.onSurface
            )
        }
    }

    if (!errorMessage.isNullOrBlank()) {
        ExpressiveConfirmDialog(
            title = stringResource(id = R.string.title_failed),
            message = stringResource(id = R.string.message_error_legacy_upgrade_failed, errorMessage),
            confirmText = stringResource(id = android.R.string.ok),
            onConfirm = onAcknowledgeError,
            onDismiss = onAcknowledgeError
        )
    }
}
