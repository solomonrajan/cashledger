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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.api.BackendServiceFactory
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.model.IFile
import com.oriondev.moneywallet.service.BackendHandlerIntentService
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.ArrayList

/**
 * Pure Jetpack Compose Material Design 3 Expressive backend folder explorer.
 */
class BackendExplorerActivity : ThemedActivity() {

    private var mBackendId: String? = null
    private val mFileStack: MutableList<IFile> = ArrayList()
    private var mLocalBroadcastManager: LocalBroadcastManager? = null
    private var mReloadOnStart = false

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mFiles by mutableStateOf<List<IFile>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mIsRefreshing by mutableStateOf(false)
    private var mHasError by mutableStateOf(false)
    private var mCanNavigateUp by mutableStateOf(false)
    private var mShowCreateFolderDialog by mutableStateOf(false)
    private var mNewFolderName by mutableStateOf("")

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onThemeChanged(theme: ITheme) {
        super.onThemeChanged(theme)
        mTheme = theme
        mThemeVersion++
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBackendId = intent?.getStringExtra(BACKEND_ID)
        mFileStack.clear()
        val defaultFolder = BackendServiceFactory.getFile(mBackendId, null)
        if (defaultFolder != null) {
            mFileStack.add(defaultFolder)
        }
        mCanNavigateUp = mFileStack.isNotEmpty()

        val intentFilter = IntentFilter().apply {
            addAction(LocalAction.ACTION_BACKEND_SERVICE_STARTED)
            addAction(LocalAction.ACTION_BACKEND_SERVICE_FINISHED)
            addAction(LocalAction.ACTION_BACKEND_SERVICE_FAILED)
        }
        val lbm = LocalBroadcastManager.getInstance(this)
        mLocalBroadcastManager = lbm
        lbm.registerReceiver(mLocalBroadcastReceiver, intentFilter)
        loadCurrentFolder()

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                val totalRows = mFiles.size + if (mCanNavigateUp) 1 else 0

                ExpressiveScaffold(
                    title = stringResource(id = R.string.title_activity_backend_folder_picker),
                    subtitle = getCurrentFolder()?.getName(),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    actions = {
                        Button(
                            onClick = ::selectCurrentFolder,
                            shapes = ButtonDefaults.shapes(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_black_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = android.R.string.ok),
                                style = MaterialTheme.typography.labelLargeEmphasized
                            )
                        }
                    },
                    floatingActionButton = {
                        ExpressiveFloatingActionButton(
                            onClick = {
                                mNewFolderName = ""
                                mShowCreateFolderDialog = true
                            },
                            iconRes = R.drawable.ic_create_new_folder_black_24dp,
                            contentDescription = stringResource(id = R.string.title_backend_create_folder)
                        )
                    }
                ) { innerPadding ->
                    ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
                        PullToRefreshBox(
                            isRefreshing = mIsRefreshing,
                            onRefresh = {
                                mIsRefreshing = true
                                loadCurrentFolder()
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            when {
                                mIsLoading && mFiles.isEmpty() -> ExpressiveLoadingState()
                                mHasError -> ExpressiveEmptyState(
                                    message = stringResource(id = R.string.message_error_backend_recoverable),
                                    iconRes = R.drawable.ic_info_outline_24dp,
                                    actionLabel = stringResource(id = android.R.string.ok),
                                    onActionClick = ::loadCurrentFolder
                                )
                                totalRows == 0 -> ExpressiveEmptyState(
                                    message = stringResource(id = R.string.message_no_file_found),
                                    iconRes = R.drawable.ic_folder_open_black_24dp
                                )
                                else -> LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 12.dp,
                                        bottom = 96.dp + bodyPadding.calculateBottomPadding()
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (mCanNavigateUp) {
                                        item(key = "nav_up") {
                                            ExpressiveListRowCard(
                                                title = "..",
                                                subtitle = stringResource(id = R.string.action_back),
                                                shape = expressiveSegmentedShape(0, totalRows),
                                                containerColor = itemSurface,
                                                leadingContent = {
                                                    ExpressiveShapeBadge(
                                                        index = 0,
                                                        iconRes = R.drawable.ic_arrow_back_black_24dp
                                                    )
                                                },
                                                onClick = ::navigateUpFolder
                                            )
                                        }
                                    }
                                    itemsIndexed(
                                        items = mFiles,
                                        key = { index, file -> "${index}_${file.getName()}_${file.isDirectory()}" }
                                    ) { index, file ->
                                        val rowIndex = index + if (mCanNavigateUp) 1 else 0
                                        ExpressiveListRowCard(
                                            title = file.getName().orEmpty(),
                                            shape = expressiveSegmentedShape(rowIndex, totalRows),
                                            containerColor = itemSurface,
                                            leadingContent = {
                                                ExpressiveShapeBadge(
                                                    index = rowIndex,
                                                    iconRes = if (file.isDirectory()) {
                                                        R.drawable.ic_folder_open_black_24dp
                                                    } else {
                                                        R.drawable.ic_file_outline_24dp
                                                    }
                                                )
                                            },
                                            onClick = {
                                                if (file.isDirectory()) {
                                                    mFileStack.add(file)
                                                    mCanNavigateUp = true
                                                    mIsLoading = true
                                                    mHasError = false
                                                    loadFolder(file)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (mShowCreateFolderDialog) {
                    AlertDialog(
                        onDismissRequest = { mShowCreateFolderDialog = false },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = R.string.title_backend_create_folder)) },
                        text = {
                            OutlinedTextField(
                                value = mNewFolderName,
                                onValueChange = { mNewFolderName = it },
                                label = { Text(text = stringResource(id = R.string.hint_new_folder)) },
                                singleLine = true
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    val name = mNewFolderName
                                    mShowCreateFolderDialog = false
                                    val serviceIntent = Intent(this@BackendExplorerActivity, BackendHandlerIntentService::class.java).apply {
                                        putExtra(BackendHandlerIntentService.BACKEND_ID, mBackendId)
                                        putExtra(BackendHandlerIntentService.ACTION, BackendHandlerIntentService.ACTION_CREATE_FOLDER)
                                        putExtra(BackendHandlerIntentService.PARENT_FOLDER, getCurrentFolder())
                                        putExtra(BackendHandlerIntentService.FOLDER_NAME, name)
                                    }
                                    startService(serviceIntent)
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { mShowCreateFolderDialog = false },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.cancel))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (mReloadOnStart) {
            mReloadOnStart = false
            loadCurrentFolder()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mLocalBroadcastManager?.unregisterReceiver(mLocalBroadcastReceiver)
    }

    private fun selectCurrentFolder() {
        var folder = getCurrentFolder()
        if (folder == null) {
            folder = BackendServiceFactory.getFile(mBackendId, null)
        }
        if (folder == null) {
            Toast.makeText(this, R.string.message_backend_open_a_folder, Toast.LENGTH_LONG).show()
            return
        }
        setResult(RESULT_OK, Intent().apply { putExtra(RESULT_FILE, folder) })
        finish()
    }

    private fun navigateUpFolder() {
        if (mFileStack.isNotEmpty()) {
            mFileStack.removeAt(mFileStack.size - 1)
            mCanNavigateUp = mFileStack.isNotEmpty()
            mIsLoading = true
            mHasError = false
            loadCurrentFolder()
        }
    }

    private fun getCurrentFolder(): IFile? {
        return if (mFileStack.isEmpty()) ROOT_FOLDER else mFileStack[mFileStack.size - 1]
    }

    private fun loadCurrentFolder() {
        loadFolder(getCurrentFolder())
    }

    private fun loadFolder(folder: IFile?) {
        val intent = Intent(this, BackendHandlerIntentService::class.java).apply {
            putExtra(BackendHandlerIntentService.BACKEND_ID, mBackendId)
            putExtra(BackendHandlerIntentService.ACTION, BackendHandlerIntentService.ACTION_LIST)
            putExtra(BackendHandlerIntentService.PARENT_FOLDER, folder)
        }
        startService(intent)
    }

    private val mLocalBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (TextUtils.equals(action, LocalAction.ACTION_BACKEND_SERVICE_STARTED)) {
                if (intent.getIntExtra(BackendHandlerIntentService.ACTION, 0) == BackendHandlerIntentService.ACTION_LIST) {
                    mIsLoading = true
                    mHasError = false
                }
            } else if (TextUtils.equals(action, LocalAction.ACTION_BACKEND_SERVICE_FINISHED)) {
                val operation = intent.getIntExtra(BackendHandlerIntentService.ACTION, 0)
                if (operation == BackendHandlerIntentService.ACTION_LIST) {
                    val files: List<IFile>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableArrayListExtra(BackendHandlerIntentService.FOLDER_CONTENT, IFile::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableArrayListExtra(BackendHandlerIntentService.FOLDER_CONTENT)
                    }
                    mFiles = files.orEmpty()
                    mIsLoading = false
                    mIsRefreshing = false
                    mHasError = false
                } else if (operation == BackendHandlerIntentService.ACTION_CREATE_FOLDER) {
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                        loadCurrentFolder()
                    } else {
                        mReloadOnStart = true
                    }
                }
            } else if (TextUtils.equals(action, LocalAction.ACTION_BACKEND_SERVICE_FAILED)) {
                val operation = intent.getIntExtra(BackendHandlerIntentService.ACTION, 0)
                if (operation == BackendHandlerIntentService.ACTION_LIST) {
                    mFiles = emptyList()
                    mIsLoading = false
                    mIsRefreshing = false
                    mHasError = true
                } else if (operation == BackendHandlerIntentService.ACTION_CREATE_FOLDER) {
                    Toast.makeText(context, R.string.message_error_backend_recoverable, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    companion object {
        const val BACKEND_ID = "BackendExplorerActivity::Arguments::BackendId"
        const val RESULT_FILE = "BackendExplorerActivity::Result::File"
        private val ROOT_FOLDER: IFile? = null
    }
}
