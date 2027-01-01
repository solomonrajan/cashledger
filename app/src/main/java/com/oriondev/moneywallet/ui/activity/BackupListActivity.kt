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

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.service.BackupHandlerIntentService
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.dialog.GenericProgressDialog
import com.oriondev.moneywallet.ui.fragment.multipanel.BackupMultiPanelFragment
import com.oriondev.moneywallet.ui.fragment.secondary.BackupHandlerFragment
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme

/**
 * Pure Jetpack Compose host activity for backup services and restore flows.
 */
class BackupListActivity : ThemedActivity() {

    private var mFragment: Fragment? = null
    private var mProgressDialog: GenericProgressDialog? = null
    private var mContainerId: Int = 0

    private var mResultTitleRes by mutableStateOf<Int?>(null)
    private var mResultMessage by mutableStateOf<String?>(null)
    private var mFinishOnResultAck by mutableStateOf(false)

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContainerId = savedInstanceState?.getInt(SS_CONTAINER_ID, 0) ?: 0
        if (mContainerId == 0) {
            mContainerId = R.id.fragment_container
        }
        mProgressDialog = supportFragmentManager.findFragmentByTag(TAG_PROGRESS_DIALOG) as? GenericProgressDialog

        val intentFilter = IntentFilter().apply {
            addAction(LocalAction.ACTION_BACKUP_SERVICE_STARTED)
            addAction(LocalAction.ACTION_BACKUP_SERVICE_RUNNING)
            addAction(LocalAction.ACTION_BACKUP_SERVICE_FINISHED)
            addAction(LocalAction.ACTION_BACKUP_SERVICE_FAILED)
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, intentFilter)

        setContent {
            BackHandler {
                val frag = mFragment
                if (frag is NavigableFragment && frag.navigateBack()) {
                    return@BackHandler
                }
                finish()
            }
            CashLedgerTheme {
                AndroidView(
                    factory = { context ->
                        FragmentContainerView(context).apply {
                            id = mContainerId
                        }
                    },
                    update = {
                        val fm = supportFragmentManager
                        val existing = fm.findFragmentByTag(TAG_FRAGMENT_BACKUP)
                        if (existing != null) {
                            mFragment = existing
                        } else {
                            val mode = intent?.getIntExtra(BACKUP_MODE, FULL) ?: FULL
                            val newFrag = BackupMultiPanelFragment.newInstance(mode == FULL, true)
                            mFragment = newFrag
                            fm.beginTransaction()
                                .replace(mContainerId, newFrag, TAG_FRAGMENT_BACKUP)
                                .commitNowAllowingStateLoss()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                val titleRes = mResultTitleRes
                val message = mResultMessage
                if (titleRes != null && message != null) {
                    AlertDialog(
                        onDismissRequest = {
                            mResultTitleRes = null
                            mResultMessage = null
                        },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = titleRes)) },
                        text = { Text(text = message) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    val shouldFinish = mFinishOnResultAck
                                    mResultTitleRes = null
                                    mResultMessage = null
                                    mFinishOnResultAck = false
                                    if (shouldFinish) {
                                        setResult(Activity.RESULT_OK)
                                        finish()
                                    }
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_CONTAINER_ID, mContainerId)
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver)
    }

    private val mBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action ?: return
            val callerId = intent.getStringExtra(BackupHandlerIntentService.CALLER_ID)
            if (BackupHandlerFragment.BACKUP_SERVICE_CALLER_ID != callerId) {
                return
            }
            when (action) {
                LocalAction.ACTION_BACKUP_SERVICE_STARTED -> {
                    if (mProgressDialog == null) {
                        mProgressDialog = when (intent.getIntExtra(BackupHandlerIntentService.ACTION, 0)) {
                            BackupHandlerIntentService.ACTION_BACKUP -> {
                                GenericProgressDialog.newInstance(R.string.title_backup_creation, R.string.message_async_init, false)
                            }
                            BackupHandlerIntentService.ACTION_RESTORE -> {
                                GenericProgressDialog.newInstance(R.string.title_backup_restoring, R.string.message_async_init, false)
                            }
                            else -> return
                        }
                    }
                    mProgressDialog?.show(supportFragmentManager, TAG_PROGRESS_DIALOG)
                }
                LocalAction.ACTION_BACKUP_SERVICE_RUNNING -> {
                    val progressDialog = mProgressDialog
                    if (progressDialog != null) {
                        val status = intent.getIntExtra(BackupHandlerIntentService.PROGRESS_STATUS, 0)
                        val value = intent.getIntExtra(BackupHandlerIntentService.PROGRESS_VALUE, 0)
                        val contentRes = when (status) {
                            BackupHandlerIntentService.STATUS_BACKUP_CREATION -> R.string.message_backup_status_creation
                            BackupHandlerIntentService.STATUS_BACKUP_UPLOADING -> R.string.message_backup_status_uploading
                            BackupHandlerIntentService.STATUS_BACKUP_DOWNLOADING -> R.string.message_backup_status_downloading
                            BackupHandlerIntentService.STATUS_BACKUP_RESTORING -> R.string.message_backup_status_restoring
                            else -> 0
                        }
                        progressDialog.updateProgress(contentRes, value)
                    }
                }
                LocalAction.ACTION_BACKUP_SERVICE_FINISHED -> {
                    mProgressDialog?.dismissAllowingStateLoss()
                    mProgressDialog = null
                    val messageRes = when (intent.getIntExtra(BackupHandlerIntentService.ACTION, 0)) {
                        BackupHandlerIntentService.ACTION_BACKUP -> R.string.message_backup_creation_success
                        BackupHandlerIntentService.ACTION_RESTORE -> R.string.message_backup_restoring_success
                        else -> return
                    }
                    mResultTitleRes = R.string.title_success
                    mResultMessage = getString(messageRes)
                    mFinishOnResultAck = intent.getIntExtra(BACKUP_MODE, FULL) == RESTORE_ONLY
                }
                LocalAction.ACTION_BACKUP_SERVICE_FAILED -> {
                    mProgressDialog?.dismissAllowingStateLoss()
                    mProgressDialog = null
                    val exception = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getSerializableExtra(BackupHandlerIntentService.EXCEPTION, Exception::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(BackupHandlerIntentService.EXCEPTION) as? Exception
                    }
                    val message = exception?.message
                    val messageString = when (intent.getIntExtra(BackupHandlerIntentService.ACTION, 0)) {
                        BackupHandlerIntentService.ACTION_BACKUP -> {
                            getString(R.string.message_backup_creation_failed, message)
                        }
                        BackupHandlerIntentService.ACTION_RESTORE -> {
                            getString(R.string.message_backup_restoring_failed, message)
                        }
                        else -> return
                    }
                    mResultTitleRes = R.string.title_failed
                    mResultMessage = messageString
                    mFinishOnResultAck = false
                }
            }
        }
    }

    companion object {
        const val BACKUP_MODE = "BackupListActivity::BackupMode"

        const val FULL = 0
        const val RESTORE_ONLY = 1

        private const val SS_CONTAINER_ID = "BackupListActivity::State::ContainerId"
        private const val TAG_FRAGMENT_BACKUP = "BackupListActivity::tag::BackupMultiPanelFragment"
        private const val TAG_PROGRESS_DIALOG = "BackupListActivity::tag::GenericProgressDialog"
    }
}
