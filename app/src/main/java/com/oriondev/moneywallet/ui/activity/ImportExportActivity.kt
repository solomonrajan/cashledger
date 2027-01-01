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

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.TextUtils
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.model.DataFormat
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.ExportColumnsPicker
import com.oriondev.moneywallet.picker.ImportExportFormatPicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.service.ImportExportIntentService
import com.oriondev.moneywallet.storage.database.data.csv.CsvImportMapping
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.fragment.dialog.GenericProgressDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSingleChoiceDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSwitchRowCard
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateFormatter
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.ArrayList
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Pure Jetpack Compose Material Design 3 Expressive Import/Export screen.
 */
class ImportExportActivity :
    ThemedActivity(),
    ImportExportFormatPicker.Controller,
    DateTimePicker.Controller,
    WalletPicker.MultiWalletController,
    WalletPicker.SingleWalletController,
    ExportColumnsPicker.Controller {

    private var dataFormatPicker: ImportExportFormatPicker? = null
    private var startDateTimePicker: DateTimePicker? = null
    private var endDateTimePicker: DateTimePicker? = null
    private var walletPicker: WalletPicker? = null
    private var exportColumnsPicker: ExportColumnsPicker? = null
    private var importWalletPicker: WalletPicker? = null

    private var importFile: File? = null
    private var exportFolderUri: Uri? = null
    private var importHeader: CsvImportMapping.Header? = null
    private var importMapping: CsvImportMapping = CsvImportMapping()
    private var mode = MODE_EXPORT
    private var tokens = ArrayList<String>()
    private var progressDialog: GenericProgressDialog? = null
    private var localBroadcastManager: LocalBroadcastManager? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mFormat by mutableStateOf<DataFormat?>(null)
    private var mFormatError by mutableStateOf<String?>(null)
    private var mImportFileName by mutableStateOf("")
    private var mImportFileError by mutableStateOf<String?>(null)
    private var mExportFolderName by mutableStateOf("")
    private var mExportFolderError by mutableStateOf<String?>(null)
    private var mStartDate by mutableStateOf<Date?>(null)
    private var mEndDate by mutableStateOf<Date?>(null)
    private var mExportWalletsText by mutableStateOf("")
    private var mExportWalletsError by mutableStateOf<String?>(null)
    private var mExportWalletsCount by mutableIntStateOf(0)
    private var mExportColumnsText by mutableStateOf("")
    private var mUniqueWallet by mutableStateOf(false)
    private var mShowImportMapping by mutableStateOf(false)
    private var mImportWalletName by mutableStateOf("")
    private var mImportWalletError by mutableStateOf<String?>(null)
    private var mDateColumnText by mutableStateOf("")
    private var mDateColumnError by mutableStateOf<String?>(null)
    private var mAmountColumnText by mutableStateOf("")
    private var mAmountColumnError by mutableStateOf<String?>(null)
    private var mDescriptionColumnText by mutableStateOf("")
    private var mNoteColumnText by mutableStateOf("")
    private var mCategoryColumnText by mutableStateOf("")
    private var mDateFormatText by mutableStateOf("")
    private var mDateFormatError by mutableStateOf<String?>(null)
    private var mDecimalComma by mutableStateOf(false)
    private var mSpendingPositive by mutableStateOf(false)

    private var mShowImportBackupWarning by mutableStateOf(false)
    private var mDialogTitleRes by mutableStateOf<Int?>(null)
    private var mDialogMessage by mutableStateOf<String?>(null)
    private var mOpenExportAfterAck by mutableStateOf<Pair<Uri, String?>?>(null)
    private var mChoiceDialog by mutableStateOf<ChoiceDialogState?>(null)

    private data class ChoiceDialogState(
        val title: String,
        val options: List<Pair<String, String>>,
        val selectedKey: String,
        val onSelect: (Int) -> Unit
    )

    private val importFileLauncher: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                onImportFileSelected(uri)
            }
        }

    private val exportFolderLauncher: ActivityResultLauncher<Uri?> =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                onExportFolderSelected(uri)
            }
        }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onThemeChanged(theme: ITheme) {
        super.onThemeChanged(theme)
        mTheme = theme
        mThemeVersion++
    }

    private val localBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val token = intent.getStringExtra(ImportExportIntentService.TOKEN)
            if (!tokens.contains(token)) {
                return
            }
            when (intent.action) {
                LocalAction.ACTION_IMPORT_SERVICE_STARTED -> {
                    if (progressDialog == null) {
                        progressDialog = GenericProgressDialog.newInstance(
                            R.string.title_data_importing,
                            R.string.message_data_import_running,
                            true
                        )
                    }
                    progressDialog?.show(supportFragmentManager, TAG_PROGRESS_DIALOG)
                }
                LocalAction.ACTION_IMPORT_SERVICE_FINISHED -> {
                    progressDialog?.dismissAllowingStateLoss()
                    progressDialog = null
                    val roundedAmounts = intent.getIntExtra(ImportExportIntentService.ROUNDED_AMOUNTS, 0)
                    var message = if (roundedAmounts > 0) {
                        getString(R.string.message_data_import_success_rounded, roundedAmounts)
                    } else {
                        getString(R.string.message_data_import_success)
                    }
                    val alreadySavedRows = intent.getIntExtra(ImportExportIntentService.ALREADY_SAVED_ROWS, 0)
                    if (alreadySavedRows > 0) {
                        message += " " + getString(R.string.message_data_import_already_saved, alreadySavedRows)
                    }
                    mDialogTitleRes = R.string.title_success
                    mDialogMessage = message
                    mOpenExportAfterAck = null
                }
                LocalAction.ACTION_IMPORT_SERVICE_FAILED -> {
                    progressDialog?.dismissAllowingStateLoss()
                    progressDialog = null
                    val exception = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getSerializableExtra(ImportExportIntentService.EXCEPTION, Exception::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(ImportExportIntentService.EXCEPTION) as? Exception
                    }
                    mDialogTitleRes = R.string.title_failed
                    mDialogMessage = getString(R.string.message_data_import_failed, exception?.message ?: "")
                    mOpenExportAfterAck = null
                }
                LocalAction.ACTION_EXPORT_SERVICE_STARTED -> {
                    if (progressDialog == null) {
                        progressDialog = GenericProgressDialog.newInstance(
                            R.string.title_data_exporting,
                            R.string.message_data_export_running,
                            true
                        )
                    }
                    progressDialog?.show(supportFragmentManager, TAG_PROGRESS_DIALOG)
                }
                LocalAction.ACTION_EXPORT_SERVICE_FINISHED -> {
                    progressDialog?.dismissAllowingStateLoss()
                    progressDialog = null
                    val resultUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(ImportExportIntentService.RESULT_FILE_URI, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(ImportExportIntentService.RESULT_FILE_URI)
                    }
                    val resultType = intent.getStringExtra(ImportExportIntentService.RESULT_FILE_TYPE)
                    try {
                        saveExportToSelectedFolder(resultUri, resultType)
                    } catch (e: IOException) {
                        mDialogTitleRes = R.string.title_failed
                        mDialogMessage = getString(R.string.message_data_export_failed, e.message ?: "")
                        mOpenExportAfterAck = null
                        return
                    }
                    mDialogTitleRes = R.string.title_success
                    mDialogMessage = getString(R.string.message_data_export_success)
                    mOpenExportAfterAck = resultUri?.let { it to resultType }
                }
                LocalAction.ACTION_EXPORT_SERVICE_FAILED -> {
                    progressDialog?.dismissAllowingStateLoss()
                    progressDialog = null
                    val exception = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getSerializableExtra(ImportExportIntentService.EXCEPTION, Exception::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(ImportExportIntentService.EXCEPTION) as? Exception
                    }
                    mDialogTitleRes = R.string.title_failed
                    mDialogMessage = getString(R.string.message_data_export_failed, exception?.message ?: "")
                    mOpenExportAfterAck = null
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = intent?.getIntExtra(MODE, MODE_EXPORT) ?: MODE_EXPORT

        if (savedInstanceState != null) {
            savedInstanceState.getStringArrayList(SS_TOKEN)?.let { tokens = it }
            savedInstanceState.getString(SS_IMPORT_FILE)?.let { importPath ->
                val file = File(importPath)
                importFile = file
                mImportFileName = file.name
                try {
                    importHeader = CsvImportMapping.readHeader(file)
                    val mapping = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        savedInstanceState.getSerializable(SS_IMPORT_MAPPING, CsvImportMapping::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        savedInstanceState.getSerializable(SS_IMPORT_MAPPING) as? CsvImportMapping
                    }
                    onImportHeaderRead(mapping)
                } catch (_: Exception) {
                    importFile = null
                    mImportFileName = ""
                }
            }
            savedInstanceState.getString(SS_EXPORT_FOLDER_URI)?.let { exportUriStr ->
                val uri = Uri.parse(exportUriStr)
                exportFolderUri = uri
                mExportFolderName = DocumentFile.fromTreeUri(this, uri)?.name.orEmpty()
            }
        }

        val fm = supportFragmentManager
        dataFormatPicker = ImportExportFormatPicker.createPicker(fm, TAG_DATA_FORMAT_PICKER)
        startDateTimePicker = DateTimePicker.createPicker(fm, TAG_START_DATE_TIME_PICKER, null)
        endDateTimePicker = DateTimePicker.createPicker(fm, TAG_END_DATE_TIME_PICKER, null)
        walletPicker = WalletPicker.createPicker(fm, TAG_WALLET_PICKER, null as Array<Wallet>?)
        exportColumnsPicker = ExportColumnsPicker.createPicker(fm, TAG_COLUMNS_PICKER)
        importWalletPicker = WalletPicker.createPicker(fm, TAG_IMPORT_WALLET_PICKER, null as Wallet?)
        progressDialog = fm.findFragmentByTag(TAG_PROGRESS_DIALOG) as? GenericProgressDialog

        val intentFilter = IntentFilter().apply {
            addAction(LocalAction.ACTION_IMPORT_SERVICE_STARTED)
            addAction(LocalAction.ACTION_IMPORT_SERVICE_FINISHED)
            addAction(LocalAction.ACTION_IMPORT_SERVICE_FAILED)
            addAction(LocalAction.ACTION_EXPORT_SERVICE_STARTED)
            addAction(LocalAction.ACTION_EXPORT_SERVICE_FINISHED)
            addAction(LocalAction.ACTION_EXPORT_SERVICE_FAILED)
        }
        localBroadcastManager = LocalBroadcastManager.getInstance(this).also {
            it.registerReceiver(localBroadcastReceiver, intentFilter)
        }

        val titleRes = if (mode == MODE_IMPORT) R.string.title_activity_import_data else R.string.title_activity_export_data
        val saveLabelRes = if (mode == MODE_IMPORT) R.string.menu_action_import_data else R.string.menu_action_export_data

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val formatLabel = when (mFormat) {
                    DataFormat.CSV -> stringResource(id = R.string.hint_data_format_csv)
                    DataFormat.XLS -> stringResource(id = R.string.hint_data_format_xls)
                    DataFormat.PDF -> stringResource(id = R.string.hint_data_format_pdf)
                    null -> ""
                }
                val showUniqueWallet = mode == MODE_EXPORT &&
                    mExportWalletsCount > 1 &&
                    (mFormat == DataFormat.XLS || mFormat == DataFormat.PDF)

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onPrimaryActionClick,
                    saveLabelRes = saveLabelRes
                ) {
                    ExpressiveSectionHeader(title = stringResource(id = titleRes))
                    if (mode == MODE_IMPORT) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            ExpressiveEditorPickerRow(
                                title = formatLabel.ifBlank { stringResource(id = R.string.hint_import_format) },
                                subtitle = stringResource(id = R.string.hint_import_format),
                                errorText = mFormatError,
                                shape = expressiveSegmentedShape(0, 2),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_file_document_24dp)
                                },
                                onClick = { dataFormatPicker?.showPicker(arrayOf(DataFormat.CSV)) }
                            )
                            ExpressiveEditorPickerRow(
                                title = mImportFileName.ifBlank { stringResource(id = R.string.hint_import_file) },
                                subtitle = stringResource(id = R.string.hint_import_file),
                                errorText = mImportFileError,
                                shape = expressiveSegmentedShape(1, 2),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_folder_open_black_24dp)
                                },
                                onClick = { importFileLauncher.launch(arrayOf("*/*")) }
                            )
                        }

                        if (mShowImportMapping) {
                            ExpressiveSectionHeader(title = stringResource(id = R.string.csv_import_mapping_intro))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveEditorPickerRow(
                                    title = mImportWalletName.ifBlank { stringResource(id = R.string.hint_wallet) },
                                    subtitle = stringResource(id = R.string.hint_wallet),
                                    errorText = mImportWalletError,
                                    shape = expressiveSegmentedShape(0, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                    },
                                    onClick = { importWalletPicker?.showSingleWalletPicker() }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mDateColumnText.ifBlank { stringResource(id = R.string.csv_import_date_column) },
                                    subtitle = stringResource(id = R.string.csv_import_date_column),
                                    errorText = mDateColumnError,
                                    shape = expressiveSegmentedShape(1, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_date_range_black_24dp)
                                    },
                                    onClick = {
                                        showColumnPicker(getString(R.string.csv_import_date_column), false, importMapping.date) {
                                            importMapping.date = it
                                            mDateColumnError = null
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mAmountColumnText.ifBlank { stringResource(id = R.string.csv_import_amount_column) },
                                    subtitle = stringResource(id = R.string.csv_import_amount_column),
                                    errorText = mAmountColumnError,
                                    shape = expressiveSegmentedShape(2, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_coin_24dp)
                                    },
                                    onClick = {
                                        showColumnPicker(getString(R.string.csv_import_amount_column), false, importMapping.amount) {
                                            importMapping.amount = it
                                            mAmountColumnError = null
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mDescriptionColumnText.ifBlank { stringResource(id = R.string.csv_import_description_column) },
                                    subtitle = stringResource(id = R.string.csv_import_description_column),
                                    shape = expressiveSegmentedShape(3, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_format_align_left_black_24dp)
                                    },
                                    onClick = {
                                        showColumnPicker(getString(R.string.csv_import_description_column), true, importMapping.description) {
                                            importMapping.description = it
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mNoteColumnText.ifBlank { stringResource(id = R.string.csv_import_note_column) },
                                    subtitle = stringResource(id = R.string.csv_import_note_column),
                                    shape = expressiveSegmentedShape(4, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_mode_edit_black_24dp)
                                    },
                                    onClick = {
                                        showColumnPicker(getString(R.string.csv_import_note_column), true, importMapping.note) {
                                            importMapping.note = it
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mCategoryColumnText.ifBlank { stringResource(id = R.string.csv_import_category_column) },
                                    subtitle = stringResource(id = R.string.csv_import_category_column),
                                    shape = expressiveSegmentedShape(5, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_table_large_24dp)
                                    },
                                    onClick = {
                                        showColumnPicker(getString(R.string.csv_import_category_column), true, importMapping.category) {
                                            importMapping.category = it
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = mDateFormatText.ifBlank { stringResource(id = R.string.csv_import_date_format) },
                                    subtitle = stringResource(id = R.string.csv_import_date_format),
                                    errorText = mDateFormatError,
                                    shape = expressiveSegmentedShape(6, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_event_24dp)
                                    },
                                    onClick = {
                                        showChoicePicker(
                                            title = getString(R.string.csv_import_date_format),
                                            items = CsvImportMapping.DATE_PATTERNS,
                                            checked = CsvImportMapping.DATE_PATTERNS.indexOf(importMapping.datePattern)
                                        ) { which ->
                                            importMapping.datePattern = CsvImportMapping.DATE_PATTERNS[which]
                                            mDateFormatError = null
                                        }
                                    }
                                )
                                ExpressiveEditorPickerRow(
                                    title = stringResource(
                                        id = if (mDecimalComma) R.string.csv_import_decimal_comma else R.string.csv_import_decimal_dot
                                    ),
                                    subtitle = stringResource(id = R.string.csv_import_decimal_separator),
                                    shape = expressiveSegmentedShape(7, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_equalizer_24dp)
                                    },
                                    onClick = {
                                        showChoicePicker(
                                            title = getString(R.string.csv_import_decimal_separator),
                                            items = arrayOf(
                                                getString(R.string.csv_import_decimal_dot),
                                                getString(R.string.csv_import_decimal_comma)
                                            ),
                                            checked = if (importMapping.decimalComma) 1 else 0
                                        ) { which ->
                                            importMapping.decimalComma = (which == 1)
                                            mDecimalComma = importMapping.decimalComma
                                        }
                                    }
                                )
                                ExpressiveSwitchRowCard(
                                    title = stringResource(id = R.string.csv_import_spending_positive),
                                    checked = mSpendingPositive,
                                    onCheckedChange = { mSpendingPositive = it },
                                    shape = expressiveSegmentedShape(8, 9),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_check_black_24dp)
                                    }
                                )
                            }
                        }
                    } else {
                        val exportRowCount = 5 + (if (mFormat != null) 1 else 0) + (if (showUniqueWallet) 1 else 0)
                        var rowIdx = 0
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            ExpressiveEditorPickerRow(
                                title = formatLabel.ifBlank { stringResource(id = R.string.hint_export_format) },
                                subtitle = stringResource(id = R.string.hint_export_format),
                                errorText = mFormatError,
                                shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_file_document_24dp)
                                },
                                onClick = { dataFormatPicker?.showPicker(arrayOf(DataFormat.CSV, DataFormat.XLS, DataFormat.PDF)) }
                            )
                            ExpressiveEditorPickerRow(
                                title = mStartDate?.let { DateFormatter.getFormattedDate(it) } ?: stringResource(id = R.string.hint_start_date),
                                subtitle = stringResource(id = R.string.hint_start_date),
                                shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_date_range_black_24dp)
                                },
                                onClick = { startDateTimePicker?.showDatePicker() },
                                onClearClick = if (mStartDate != null) {
                                    {
                                        startDateTimePicker?.currentDateTime = null
                                        mStartDate = null
                                    }
                                } else {
                                    null
                                }
                            )
                            ExpressiveEditorPickerRow(
                                title = mEndDate?.let { DateFormatter.getFormattedDate(it) } ?: stringResource(id = R.string.hint_end_date),
                                subtitle = stringResource(id = R.string.hint_end_date),
                                shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_event_24dp)
                                },
                                onClick = { endDateTimePicker?.showDatePicker() },
                                onClearClick = if (mEndDate != null) {
                                    {
                                        endDateTimePicker?.currentDateTime = null
                                        mEndDate = null
                                    }
                                } else {
                                    null
                                }
                            )
                            ExpressiveEditorPickerRow(
                                title = mExportWalletsText.ifBlank { stringResource(id = R.string.hint_wallets) },
                                subtitle = stringResource(id = R.string.hint_wallets),
                                errorText = mExportWalletsError,
                                shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                },
                                onClick = { walletPicker?.showMultiWalletPicker() }
                            )
                            ExpressiveEditorPickerRow(
                                title = mExportFolderName.ifBlank { stringResource(id = R.string.hint_export_folder) },
                                subtitle = stringResource(id = R.string.hint_export_folder),
                                errorText = mExportFolderError,
                                shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_folder_open_black_24dp)
                                },
                                onClick = { exportFolderLauncher.launch(null) }
                            )
                            if (mFormat != null) {
                                ExpressiveEditorPickerRow(
                                    title = mExportColumnsText.ifBlank { stringResource(id = R.string.hint_export_optional_columns) },
                                    subtitle = stringResource(id = R.string.hint_export_optional_columns),
                                    shape = expressiveSegmentedShape(rowIdx++, exportRowCount),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_table_large_24dp)
                                    },
                                    onClick = { exportColumnsPicker?.showPicker() }
                                )
                            }
                            if (showUniqueWallet) {
                                ExpressiveSwitchRowCard(
                                    title = stringResource(id = R.string.hint_export_unique_wallet),
                                    checked = mUniqueWallet,
                                    onCheckedChange = { mUniqueWallet = it },
                                    shape = expressiveSegmentedShape(rowIdx, exportRowCount),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                    }
                                )
                            }
                        }

                        if (mFormat == DataFormat.CSV) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(id = R.string.hint_export_csv_no_transfers),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }

                if (mShowImportBackupWarning) {
                    ExpressiveConfirmDialog(
                        title = stringResource(id = R.string.title_warning),
                        message = stringResource(id = R.string.message_data_import_without_backup),
                        confirmText = stringResource(id = android.R.string.ok),
                        onConfirm = {
                            mShowImportBackupWarning = false
                            importData()
                        },
                        onDismiss = { mShowImportBackupWarning = false }
                    )
                }

                val dlgTitle = mDialogTitleRes
                val dlgMessage = mDialogMessage
                if (dlgTitle != null && dlgMessage != null) {
                    val openTarget = mOpenExportAfterAck
                    AlertDialog(
                        onDismissRequest = {
                            mDialogTitleRes = null
                            mDialogMessage = null
                            mOpenExportAfterAck = null
                        },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = dlgTitle)) },
                        text = { Text(text = dlgMessage) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    mDialogTitleRes = null
                                    mDialogMessage = null
                                    mOpenExportAfterAck = null
                                    if (openTarget != null) {
                                        val target = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(openTarget.first, openTarget.second)
                                            flags = Intent.FLAG_ACTIVITY_NO_HISTORY
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        try {
                                            startActivity(Intent.createChooser(target, getString(R.string.action_open)))
                                        } catch (_: ActivityNotFoundException) {
                                        }
                                    }
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        },
                        dismissButton = if (openTarget != null) {
                            {
                                TextButton(
                                    onClick = {
                                        mDialogTitleRes = null
                                        mDialogMessage = null
                                        mOpenExportAfterAck = null
                                    },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(text = stringResource(id = android.R.string.cancel))
                                }
                            }
                        } else {
                            null
                        }
                    )
                }

                val choice = mChoiceDialog
                if (choice != null) {
                    ExpressiveSingleChoiceDialog(
                        title = choice.title,
                        options = choice.options,
                        selectedKey = choice.selectedKey,
                        onSelect = { key ->
                            val idx = key.toIntOrNull()
                            mChoiceDialog = null
                            if (idx != null) {
                                choice.onSelect(idx)
                                updateImportMappingFields()
                            }
                        },
                        onDismiss = { mChoiceDialog = null }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        localBroadcastManager?.unregisterReceiver(localBroadcastReceiver)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        importFile?.let { outState.putString(SS_IMPORT_FILE, it.absolutePath) }
        exportFolderUri?.let { outState.putString(SS_EXPORT_FOLDER_URI, it.toString()) }
        outState.putSerializable(SS_IMPORT_MAPPING, importMapping)
        outState.putStringArrayList(SS_TOKEN, tokens)
    }

    private fun onPrimaryActionClick() {
        if (mode == MODE_IMPORT) {
            val formatValid = dataFormatPicker?.isSelected == true
            val fileValid = importFile != null
            mFormatError = if (formatValid) null else getString(R.string.error_input_missing_format)
            mImportFileError = if (fileValid) null else getString(R.string.error_input_missing_input_file)
            val mappingValid = !mShowImportMapping || validateImportMapping()
            if (formatValid && fileValid && mappingValid) {
                mShowImportBackupWarning = true
            }
        } else {
            val formatValid = dataFormatPicker?.isSelected == true
            val walletsValid = walletPicker?.isSelected == true
            val folderValid = exportFolderUri != null
            mFormatError = if (formatValid) null else getString(R.string.error_input_missing_format)
            mExportWalletsError = if (walletsValid) null else getString(R.string.error_input_missing_multiple_wallets)
            mExportFolderError = if (folderValid) null else getString(R.string.error_input_missing_output_folder)
            if (formatValid && walletsValid && folderValid) {
                exportData()
            }
        }
    }

    fun importData() {
        val serviceIntent = Intent(this, ImportExportIntentService::class.java).apply {
            putExtra(ImportExportIntentService.MODE, ImportExportIntentService.MODE_IMPORT)
            putExtra(ImportExportIntentService.FORMAT, dataFormatPicker?.currentFormat)
            putExtra(ImportExportIntentService.FILE, importFile)
            if (mShowImportMapping) {
                val header = importHeader
                if (header != null) {
                    importMapping.separator = header.separator
                }
                importMapping.spendingPositive = mSpendingPositive
                val headerCells = header?.cells
                if (headerCells != null) {
                    @Suppress("UNCHECKED_CAST")
                    PreferenceManager.setCsvImportMapping(
                        CsvImportMapping.signature(headerCells as Array<String?>),
                        importMapping.encode()
                    )
                }
                importWalletPicker?.currentWallet?.let { importMapping.walletId = it.id }
                putExtra(ImportExportIntentService.MAPPING, importMapping)
            }
            val token = UUID.randomUUID().toString()
            tokens.add(token)
            putExtra(ImportExportIntentService.TOKEN, token)
        }
        startService(serviceIntent)
    }

    fun exportData() {
        val serviceIntent = Intent(this, ImportExportIntentService::class.java).apply {
            putExtra(ImportExportIntentService.MODE, ImportExportIntentService.MODE_EXPORT)
            putExtra(ImportExportIntentService.FORMAT, dataFormatPicker?.currentFormat)
            putExtra(ImportExportIntentService.START_DATE, startDateTimePicker?.currentDateTime)
            putExtra(ImportExportIntentService.END_DATE, endDateTimePicker?.currentDateTime)
            putExtra(ImportExportIntentService.WALLETS, walletPicker?.currentWallets)
            putExtra(ImportExportIntentService.FOLDER, getExportCacheDir())
            putExtra(ImportExportIntentService.UNIQUE_WALLET, mUniqueWallet)
            putExtra(ImportExportIntentService.OPTIONAL_COLUMNS, exportColumnsPicker?.currentServiceColumns)
            val token = UUID.randomUUID().toString()
            tokens.add(token)
            putExtra(ImportExportIntentService.TOKEN, token)
        }
        startService(serviceIntent)
    }

    private fun onImportFileSelected(uri: Uri) {
        importWalletPicker?.onWalletSelected(null)
        try {
            var displayName = queryDisplayName(uri)
            if (TextUtils.isEmpty(displayName)) {
                displayName = "import"
            }
            val cleanName = displayName?.replace('/', '_') ?: "import"
            val staged = File(cacheDir, "import_$cleanName")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(staged).use { output ->
                    copyStream(input, output)
                }
            } ?: throw IOException("unable to open the selected file")

            importFile = staged
            mImportFileName = displayName.orEmpty()
            mImportFileError = null
            try {
                importHeader = CsvImportMapping.readHeader(staged)
            } catch (e: RuntimeException) {
                throw IOException(e.message, e)
            }
            onImportHeaderRead(null)

            if (dataFormatPicker?.isSelected != true) {
                val dot = displayName?.lastIndexOf('.') ?: -1
                if (dot >= 0 && displayName?.substring(dot)?.lowercase(Locale.ENGLISH) == ".csv") {
                    dataFormatPicker?.currentFormat = DataFormat.CSV
                }
            }
        } catch (e: IOException) {
            importFile = null
            mImportFileName = ""
            importHeader = null
            onImportHeaderRead(null)
            mDialogTitleRes = R.string.title_failed
            mDialogMessage = getString(R.string.message_data_import_failed, e.message ?: "")
            mOpenExportAfterAck = null
        }
    }

    private fun onImportHeaderRead(chosen: CsvImportMapping?) {
        val currentHeader = importHeader
        val mapped = currentHeader != null && !currentHeader.nativeHeader
        mShowImportMapping = mapped
        if (!mapped) {
            return
        }
        val targetMapping = chosen ?: getRememberedImportMapping().also {
            mSpendingPositive = it.spendingPositive
        }
        importMapping = targetMapping
        updateImportMappingFields()
    }

    private fun getRememberedImportMapping(): CsvImportMapping {
        val header = importHeader ?: return CsvImportMapping()
        val cells = header.cells ?: return CsvImportMapping()
        @Suppress("UNCHECKED_CAST")
        val signature = CsvImportMapping.signature(cells as Array<String?>)
        val remembered = CsvImportMapping.decode(PreferenceManager.getCsvImportMapping(signature))
        val columns = cells.size
        if (remembered != null && remembered.date < columns && remembered.amount < columns &&
            remembered.description < columns && remembered.note < columns && remembered.category < columns
        ) {
            return remembered
        }
        return CsvImportMapping()
    }

    private fun validateImportMapping(): Boolean {
        val walletOk = importWalletPicker?.isSelected == true
        val dateOk = importMapping.date != CsvImportMapping.NONE
        val amountOk = importMapping.amount != CsvImportMapping.NONE
        val dateFmtOk = importMapping.datePattern != null
        mImportWalletError = if (walletOk) null else getString(R.string.error_input_missing_wallet)
        mDateColumnError = if (dateOk) null else getString(R.string.csv_import_error_missing_date_column)
        mAmountColumnError = if (amountOk) null else getString(R.string.csv_import_error_missing_amount_column)
        mDateFormatError = if (dateFmtOk) null else getString(R.string.csv_import_error_missing_date_format)
        return walletOk && dateOk && amountOk && dateFmtOk
    }

    private fun updateImportMappingFields() {
        mDateColumnText = getColumnName(importMapping.date).orEmpty()
        mAmountColumnText = getColumnName(importMapping.amount).orEmpty()
        mDescriptionColumnText = getColumnName(importMapping.description).orEmpty()
        mNoteColumnText = getColumnName(importMapping.note).orEmpty()
        mCategoryColumnText = getColumnName(importMapping.category).orEmpty()
        mDateFormatText = importMapping.datePattern.orEmpty()
        mDecimalComma = importMapping.decimalComma
    }

    private fun getColumnName(column: Int): String? {
        if (column == CsvImportMapping.NONE) {
            return null
        }
        val header = importHeader ?: return null
        val cells = header.cells ?: return null
        if (column < 0 || column >= cells.size) {
            return null
        }
        val name = cells[column].trim()
        return if (name.isEmpty()) getString(R.string.csv_import_column_unnamed, column + 1) else name
    }

    private fun showColumnPicker(title: String, optional: Boolean, current: Int, onPicked: (Int) -> Unit) {
        val cells = importHeader?.cells ?: return
        val offset = if (optional) 1 else 0
        val items = Array(cells.size + offset) { index ->
            if (optional && index == 0) {
                getString(R.string.csv_import_column_none)
            } else {
                getColumnName(index - offset).orEmpty()
            }
        }
        showChoicePicker(title, items, current + offset) { which ->
            onPicked(which - offset)
        }
    }

    private fun showChoicePicker(title: String, items: Array<String>, checked: Int, onPicked: (Int) -> Unit) {
        mChoiceDialog = ChoiceDialogState(
            title = title,
            options = items.mapIndexed { idx, label -> idx.toString() to label },
            selectedKey = checked.toString(),
            onSelect = onPicked
        )
    }

    private fun onExportFolderSelected(uri: Uri) {
        exportFolderUri = uri
        mExportFolderName = DocumentFile.fromTreeUri(this, uri)?.name.orEmpty()
        mExportFolderError = null
    }

    private fun getExportCacheDir(): File {
        val directory = File(cacheDir, "export")
        if (!directory.exists()) {
            directory.mkdirs()
        }
        return directory
    }

    @Throws(IOException::class)
    private fun saveExportToSelectedFolder(sourceUri: Uri?, type: String?) {
        val folderUri = exportFolderUri ?: throw IOException("missing export destination")
        if (sourceUri == null) {
            throw IOException("missing export destination")
        }
        val folder = DocumentFile.fromTreeUri(this, folderUri)
            ?: throw IOException("unable to open the destination folder")
        var name = queryDisplayName(sourceUri)
        if (TextUtils.isEmpty(name)) {
            name = sourceUri.lastPathSegment
        }
        val finalName = name ?: "export"
        val target = folder.createFile("application/octet-stream", finalName)
            ?: throw IOException("unable to create the file in the destination folder")
        val input = contentResolver.openInputStream(sourceUri)
        val output = contentResolver.openOutputStream(target.uri)
        if (input == null || output == null) {
            input?.close()
            output?.close()
            throw IOException("unable to copy the export to the destination")
        }
        input.use { inStream ->
            output.use { outStream ->
                copyStream(inStream, outStream)
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } else {
                null
            }
        }
    }

    @Throws(IOException::class)
    private fun copyStream(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(8192)
        var read: Int
        while (input.read(buffer).also { read = it } != -1) {
            output.write(buffer, 0, read)
        }
        output.flush()
    }

    override fun onFormatChanged(tag: String?, format: DataFormat?) {
        mFormat = format
        if (format != null) {
            mFormatError = null
        }
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        when (tag) {
            TAG_START_DATE_TIME_PICKER -> mStartDate = date
            TAG_END_DATE_TIME_PICKER -> mEndDate = date
        }
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        mImportWalletName = wallet?.name.orEmpty()
        if (wallet != null) {
            mImportWalletError = null
        }
    }

    override fun onWalletListChanged(tag: String?, wallets: Array<Wallet>?) {
        mExportWalletsCount = wallets?.size ?: 0
        mExportWalletsText = wallets?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        if (!wallets.isNullOrEmpty()) {
            mExportWalletsError = null
        }
    }

    override fun onExportColumnsChanged(tag: String?, columns: Array<String>?) {
        mExportColumnsText = columns?.joinToString(", ").orEmpty()
    }

    companion object {
        const val MODE = "ImportExportActivity::Argument::Mode"

        const val MODE_EXPORT = 0
        const val MODE_IMPORT = 1

        private const val TAG_DATA_FORMAT_PICKER = "ImportExportActivity::Tag::DataFormatPicker"
        private const val TAG_START_DATE_TIME_PICKER = "ImportExportActivity::Tag::StartDateTimePicker"
        private const val TAG_END_DATE_TIME_PICKER = "ImportExportActivity::Tag::EndDateTimePicker"
        private const val TAG_WALLET_PICKER = "ImportExportActivity::Tag::WalletPicker"
        private const val TAG_IMPORT_WALLET_PICKER = "ImportExportActivity::Tag::ImportWalletPicker"
        private const val TAG_COLUMNS_PICKER = "ImportExportActivity::Tag::ColumnsPicker"
        private const val TAG_PROGRESS_DIALOG = "ImportExportActivity::tag::GenericProgressDialog"

        private const val SS_IMPORT_FILE = "ImportExportActivity::SavedState::ImportFile"
        private const val SS_EXPORT_FOLDER_URI = "ImportExportActivity::SavedState::ExportFolderUri"
        private const val SS_IMPORT_MAPPING = "ImportExportActivity::SavedState::ImportMapping"
        const val SS_TOKEN = "ImportExportActivity::SavedState::Token"
    }
}
