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

package com.oriondev.moneywallet.ui.fragment.secondary

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.api.AbstractBackendServiceDelegate
import com.oriondev.moneywallet.api.BackendException
import com.oriondev.moneywallet.api.BackendServiceFactory
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.model.IFile
import com.oriondev.moneywallet.service.BackupHandlerIntentService
import com.oriondev.moneywallet.storage.database.backup.BackupManager
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.dialog.AutoBackupSettingDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import java.util.ArrayList

/**
 * Pure Jetpack Compose Material Design 3 Expressive backup file handler for a selected backend.
 */
class BackupHandlerFragment :
    Fragment(),
    AbstractBackendServiceDelegate.BackendServiceStatusListener {

    private var mAllowBackup = false
    private var mAllowRestore = false
    private var mBackendService: AbstractBackendServiceDelegate? = null
    private val mFileStack: MutableList<IFile> = ArrayList()
    private var mAutoBackupSettingDialog: AutoBackupSettingDialog? = null
    private var mLocalBroadcastManager: LocalBroadcastManager? = null

    private var mShowCover by mutableStateOf(true)
    private var mFiles by mutableStateOf<List<IFile>>(emptyList())
    private var mIsLoading by mutableStateOf(false)
    private var mHasLoadedOnce by mutableStateOf(false)
    private var mIsRefreshing by mutableStateOf(false)
    private var mHasError by mutableStateOf(false)
    private var mCanNavigateUp by mutableStateOf(false)
    private var mShowCreateBackupDialog by mutableStateOf(false)
    private var mBackupPassword by mutableStateOf("")
    private var mPendingRestoreFile by mutableStateOf<IFile?>(null)
    private var mPendingRestoreType by mutableStateOf<RestoreType?>(null)
    private var mRestorePassword by mutableStateOf("")

    private enum class RestoreType {
        STANDARD,
        PROTECTED,
        LEGACY
    }

    internal val isCoverVisible: Boolean
        get() = mShowCover

    internal fun triggerCoverAction() {
        val service = mBackendService ?: return
        val act = activity as? ComponentActivity ?: return
        try {
            service.setup(act)
        } catch (_: BackendException) {
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = arguments ?: throw IllegalStateException(
            "Arguments bundle is null, please instantiate the fragment using newInstance()."
        )
        mAllowBackup = args.getBoolean(ARG_ALLOW_BACKUP, true)
        mAllowRestore = args.getBoolean(ARG_ALLOW_RESTORE, true)
        val backendId = args.getString(ARG_BACKEND_ID, null)
        mBackendService = BackendServiceFactory.getServiceById(backendId, this)?.also {
            it.registerLaunchers(this)
        }
        mFileStack.clear()
        openOnDefaultFolder()
        mAutoBackupSettingDialog = AutoBackupSettingDialog()

        val act = activity
        if (act != null) {
            val intentFilter = IntentFilter().apply {
                addAction(LocalAction.ACTION_BACKUP_SERVICE_STARTED)
                addAction(LocalAction.ACTION_BACKUP_SERVICE_FINISHED)
                addAction(LocalAction.ACTION_BACKUP_SERVICE_FAILED)
            }
            mLocalBroadcastManager = LocalBroadcastManager.getInstance(act).also {
                it.registerReceiver(mLocalBroadcastReceiver, intentFilter)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val service = mBackendService
        val act = activity
        if (service != null && act != null) {
            if (service.isServiceEnabled(act)) {
                mShowCover = false
                loadCurrentFolder()
            } else {
                mShowCover = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mLocalBroadcastManager?.unregisterReceiver(mLocalBroadcastReceiver)
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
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
                CashLedgerTheme(darkTheme = isDark) {
                    val service = mBackendService
                    val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                    val title = service?.let { stringResource(id = it.getName()) }
                        ?: stringResource(id = R.string.title_activity_backup_services)

                    ExpressiveScaffold(
                        title = title,
                        subtitle = if (!mShowCover) mFileStack.lastOrNull()?.getName() else null,
                        isDark = isDark,
                        fillsWindow = false,
                        onNavigateBack = {
                            val p = parentFragment
                            if (p is NavigableFragment) {
                                p.navigateBack()
                            }
                        },
                        actions = {
                            if (!mShowCover && service != null) {
                                IconButton(
                                    onClick = {
                                        val tag = "${this@BackupHandlerFragment.tag}::AutoBackupSettingDialog"
                                        mAutoBackupSettingDialog?.show(childFragmentManager, tag, service.getId())
                                    },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_restore_24dp),
                                        contentDescription = stringResource(id = R.string.menu_action_service_auto_backup)
                                    )
                                }
                                if (service.isDisconnectable()) {
                                    IconButton(
                                        onClick = {
                                            val act = activity as? ComponentActivity
                                            if (act != null) {
                                                try {
                                                    service.teardown(act)
                                                } catch (_: BackendException) {
                                                }
                                            }
                                        },
                                        shapes = IconButtonDefaults.shapes()
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                                            contentDescription = stringResource(id = R.string.menu_action_service_disconnect)
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            if (!mShowCover && mAllowBackup) {
                                ExpressiveFloatingActionButton(
                                    onClick = {
                                        mBackupPassword = ""
                                        mShowCreateBackupDialog = true
                                    },
                                    contentDescription = stringResource(id = R.string.title_backup_create)
                                )
                            }
                        }
                    ) { innerPadding ->
                        if (mShowCover && service != null) {
                            ExpressiveEmptyState(
                                message = stringResource(id = service.getBackupCoverMessage()),
                                iconRes = R.drawable.ic_restore_24dp,
                                actionLabel = stringResource(id = service.getBackupCoverAction()),
                                onActionClick = {
                                    val act = activity as? ComponentActivity
                                    if (act != null) {
                                        try {
                                            service.setup(act)
                                        } catch (_: BackendException) {
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = innerPadding.calculateTopPadding())
                            )
                        } else {
                            val totalRows = mFiles.size + if (mCanNavigateUp) 1 else 0
                            PullToRefreshBox(
                                isRefreshing = mIsRefreshing,
                                onRefresh = {
                                    mIsRefreshing = true
                                    loadCurrentFolder()
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = innerPadding.calculateTopPadding())
                            ) {
                                when {
                                    mIsLoading && mFiles.isEmpty() -> ExpressiveLoadingState()
                                    mHasError -> ExpressiveEmptyState(
                                        message = stringResource(id = R.string.message_error_backend_recoverable),
                                        iconRes = R.drawable.ic_info_outline_24dp,
                                        actionLabel = stringResource(id = android.R.string.ok),
                                        onActionClick = ::loadCurrentFolder
                                    )
                                    !mHasLoadedOnce && mFiles.isEmpty() -> Box(modifier = Modifier.fillMaxSize())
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
                                            bottom = 96.dp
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
                                                            R.drawable.ic_restore_24dp
                                                        }
                                                    )
                                                },
                                                onClick = { onFileClick(file) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (mShowCreateBackupDialog) {
                        AlertDialog(
                            onDismissRequest = { mShowCreateBackupDialog = false },
                            shape = RoundedCornerShape(28.dp),
                            title = { Text(text = stringResource(id = R.string.title_backup_create)) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(text = stringResource(id = R.string.message_backup_create))
                                    OutlinedTextField(
                                        value = mBackupPassword,
                                        onValueChange = { mBackupPassword = it },
                                        label = { Text(text = stringResource(id = R.string.hint_password)) },
                                        singleLine = true,
                                        visualTransformation = PasswordVisualTransformation()
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        val act = activity
                                        val backend = mBackendService
                                        val password = mBackupPassword
                                        mShowCreateBackupDialog = false
                                        if (act != null && backend != null) {
                                            val folder = if (mFileStack.isEmpty()) ROOT_FOLDER else mFileStack[mFileStack.size - 1]
                                            val serviceIntent = Intent(act, BackupHandlerIntentService::class.java).apply {
                                                putExtra(BackupHandlerIntentService.BACKEND_ID, backend.getId())
                                                putExtra(BackupHandlerIntentService.ACTION, BackupHandlerIntentService.ACTION_BACKUP)
                                                putExtra(BackupHandlerIntentService.PARENT_FOLDER, folder)
                                                if (password.isNotEmpty()) {
                                                    putExtra(BackupHandlerIntentService.PASSWORD, password)
                                                }
                                                putExtra(BackupHandlerIntentService.CALLER_ID, BACKUP_SERVICE_CALLER_ID)
                                            }
                                            act.startService(serviceIntent)
                                        }
                                    },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(text = stringResource(id = android.R.string.ok))
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { mShowCreateBackupDialog = false },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(text = stringResource(id = android.R.string.cancel))
                                }
                            }
                        )
                    }

                    val restoreFile = mPendingRestoreFile
                    val restoreType = mPendingRestoreType
                    if (restoreFile != null && restoreType != null) {
                        when (restoreType) {
                            RestoreType.STANDARD -> ExpressiveConfirmDialog(
                                title = stringResource(id = R.string.title_backup_restore),
                                message = stringResource(id = R.string.message_backup_restore_standard),
                                confirmText = stringResource(id = android.R.string.ok),
                                onConfirm = {
                                    mPendingRestoreFile = null
                                    mPendingRestoreType = null
                                    startRestore(restoreFile, null)
                                },
                                onDismiss = {
                                    mPendingRestoreFile = null
                                    mPendingRestoreType = null
                                }
                            )
                            RestoreType.LEGACY -> ExpressiveConfirmDialog(
                                title = stringResource(id = R.string.title_backup_restore),
                                message = stringResource(id = R.string.message_backup_restore_legacy),
                                confirmText = stringResource(id = android.R.string.ok),
                                onConfirm = {
                                    mPendingRestoreFile = null
                                    mPendingRestoreType = null
                                    startRestore(restoreFile, null)
                                },
                                onDismiss = {
                                    mPendingRestoreFile = null
                                    mPendingRestoreType = null
                                }
                            )
                            RestoreType.PROTECTED -> AlertDialog(
                                onDismissRequest = {
                                    mPendingRestoreFile = null
                                    mPendingRestoreType = null
                                },
                                shape = RoundedCornerShape(28.dp),
                                title = { Text(text = stringResource(id = R.string.title_backup_restore)) },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(text = stringResource(id = R.string.message_backup_restore_protected))
                                        OutlinedTextField(
                                            value = mRestorePassword,
                                            onValueChange = { mRestorePassword = it },
                                            label = { Text(text = stringResource(id = R.string.hint_password)) },
                                            singleLine = true,
                                            visualTransformation = PasswordVisualTransformation()
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            val pw = mRestorePassword
                                            mPendingRestoreFile = null
                                            mPendingRestoreType = null
                                            startRestore(restoreFile, pw)
                                        },
                                        shapes = ButtonDefaults.shapes()
                                    ) {
                                        Text(text = stringResource(id = android.R.string.ok))
                                    }
                                },
                                dismissButton = {
                                    TextButton(
                                        onClick = {
                                            mPendingRestoreFile = null
                                            mPendingRestoreType = null
                                        },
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
        }
    }

    private fun startRestore(file: IFile, password: String?) {
        val act = activity ?: return
        val service = mBackendService ?: return
        val intent = Intent(act, BackupHandlerIntentService::class.java).apply {
            putExtra(BackupHandlerIntentService.BACKEND_ID, service.getId())
            putExtra(BackupHandlerIntentService.ACTION, BackupHandlerIntentService.ACTION_RESTORE)
            putExtra(BackupHandlerIntentService.BACKUP_FILE, file)
            if (password != null) {
                putExtra(BackupHandlerIntentService.PASSWORD, password)
            }
            putExtra(BackupHandlerIntentService.CALLER_ID, BACKUP_SERVICE_CALLER_ID)
        }
        act.startService(intent)
    }

    fun loadCurrentFolder() {
        loadFolder(if (mFileStack.isEmpty()) ROOT_FOLDER else mFileStack[mFileStack.size - 1])
    }

    private fun loadFolder(folder: IFile?) {
        val act = activity
        val service = mBackendService
        if (act != null && service != null) {
            val intent = Intent(act, BackupHandlerIntentService::class.java).apply {
                putExtra(BackupHandlerIntentService.BACKEND_ID, service.getId())
                putExtra(BackupHandlerIntentService.ACTION, BackupHandlerIntentService.ACTION_LIST)
                putExtra(BackupHandlerIntentService.PARENT_FOLDER, folder)
                putExtra(BackupHandlerIntentService.CALLER_ID, BACKUP_SERVICE_CALLER_ID)
            }
            act.startService(intent)
        }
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

    private fun onFileClick(file: IFile) {
        if (file.isDirectory()) {
            mFileStack.add(file)
            mCanNavigateUp = true
            mIsLoading = true
            mHasError = false
            loadFolder(file)
        } else if (mAllowRestore) {
            val fileName = file.getName() ?: return
            when {
                fileName.endsWith(BackupManager.BACKUP_EXTENSION_STANDARD) -> {
                    mPendingRestoreFile = file
                    mPendingRestoreType = RestoreType.STANDARD
                }
                fileName.endsWith(BackupManager.BACKUP_EXTENSION_PROTECTED) -> {
                    mRestorePassword = ""
                    mPendingRestoreFile = file
                    mPendingRestoreType = RestoreType.PROTECTED
                }
                fileName.endsWith(BackupManager.BACKUP_EXTENSION_LEGACY) -> {
                    mPendingRestoreFile = file
                    mPendingRestoreType = RestoreType.LEGACY
                }
            }
        }
    }

    override fun onBackendStatusChange(enabled: Boolean) {
        if (enabled) {
            mShowCover = false
            if (mFileStack.isEmpty()) {
                openOnDefaultFolder()
                loadCurrentFolder()
            }
        } else {
            mShowCover = true
        }
    }

    private fun openOnDefaultFolder() {
        val service = mBackendService
        if (mFileStack.isNotEmpty() || service == null) {
            return
        }
        val defaultFolder = BackendServiceFactory.getFile(service.getId(), null)
        if (defaultFolder != null) {
            mFileStack.add(defaultFolder)
        }
        mCanNavigateUp = mFileStack.isNotEmpty()
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        val act = activity
        val service = mBackendService
        @Suppress("UNCHECKED_CAST")
        val stringPermissions = permissions as? Array<String> ?: Array(permissions.size) { permissions[it] }
        if (act == null || service == null || !service.handlePermissionsResult(act, requestCode, stringPermissions, grantResults)) {
            @Suppress("DEPRECATION")
            super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val act = activity
        val service = mBackendService
        if (act == null || service == null || !service.handleActivityResult(act, requestCode, resultCode, data)) {
            @Suppress("DEPRECATION")
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private val mLocalBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (BACKUP_SERVICE_CALLER_ID != intent.getStringExtra(BackupHandlerIntentService.CALLER_ID)) {
                return
            }
            if (TextUtils.equals(action, LocalAction.ACTION_BACKUP_SERVICE_STARTED)) {
                if (intent.getIntExtra(BackupHandlerIntentService.ACTION, 0) == BackupHandlerIntentService.ACTION_LIST) {
                    mIsLoading = true
                    mHasError = false
                }
            } else if (TextUtils.equals(action, LocalAction.ACTION_BACKUP_SERVICE_FINISHED)) {
                val operation = intent.getIntExtra(BackupHandlerIntentService.ACTION, 0)
                if (operation == BackupHandlerIntentService.ACTION_LIST) {
                    val files = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableArrayListExtra(BackupHandlerIntentService.FOLDER_CONTENT, IFile::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableArrayListExtra(BackupHandlerIntentService.FOLDER_CONTENT)
                    }
                    mFiles = files.orEmpty()
                    mHasLoadedOnce = true
                    mIsLoading = false
                    mIsRefreshing = false
                    mHasError = false
                } else if (operation == BackupHandlerIntentService.ACTION_BACKUP) {
                    val backup = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BackupHandlerIntentService.BACKUP_FILE, IFile::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BackupHandlerIntentService.BACKUP_FILE)
                    }
                    if (backup != null) {
                        mFiles = listOf(backup) + mFiles
                    }
                }
            } else if (TextUtils.equals(action, LocalAction.ACTION_BACKUP_SERVICE_FAILED)) {
                if (intent.getIntExtra(BackupHandlerIntentService.ACTION, 0) == BackupHandlerIntentService.ACTION_LIST) {
                    val exception = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getSerializableExtra(BackupHandlerIntentService.EXCEPTION, Exception::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(BackupHandlerIntentService.EXCEPTION) as? Exception
                    }
                    if (exception is BackendException && exception.isRecoverable) {
                        mFiles = emptyList()
                        mHasLoadedOnce = true
                        mIsLoading = false
                        mIsRefreshing = false
                        mHasError = true
                    } else {
                        try {
                            mBackendService?.teardown(activity)
                        } catch (_: BackendException) {
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val ARG_ALLOW_BACKUP = "BackupHandlerFragment::Arguments::AllowBackup"
        private const val ARG_ALLOW_RESTORE = "BackupHandlerFragment::Arguments::AllowRestore"
        private const val ARG_BACKEND_ID = "BackupHandlerFragment::Arguments::BackendId"

        const val BACKUP_SERVICE_CALLER_ID: String = "BackupHandlerFragment"

        private val ROOT_FOLDER: IFile? = null

        @JvmStatic
        fun newInstance(backendId: String?, allowBackup: Boolean, allowRestore: Boolean): BackupHandlerFragment {
            return BackupHandlerFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_ALLOW_BACKUP, allowBackup)
                    putBoolean(ARG_ALLOW_RESTORE, allowRestore)
                    putString(ARG_BACKEND_ID, backendId)
                }
            }
        }
    }
}
