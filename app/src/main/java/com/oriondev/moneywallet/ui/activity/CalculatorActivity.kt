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

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.EquationSolver

/**
 * Calculator & keypad screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CalculatorActivity : ThemedActivity(), EquationSolver.Controller {

    private var solver: EquationSolver? = null
    private var keypadMode by mutableStateOf(false)
    private var allowNegative by mutableStateOf(false)
    private var displayText by mutableStateOf("0")
    private var isPendingOp by mutableStateOf(false)
    private var showNegativeError by mutableStateOf(false)

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        keypadMode = intent?.getIntExtra(ACTIVITY_MODE, MODE_CALCULATOR) == MODE_KEYPAD
        allowNegative = intent?.getBooleanExtra(ALLOW_NEGATIVE, false) == true

        val newSolver = EquationSolver(savedInstanceState, this)
        solver = newSolver
        if (savedInstanceState == null) {
            @Suppress("DEPRECATION")
            val currency: CurrencyUnit? = intent?.getParcelableExtra(CURRENCY)
            val money = intent?.getLongExtra(MONEY, 0L) ?: 0L
            newSolver.setValue(currency, money)
        }

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                CalculatorScreen(
                    isDark = mTheme.isDark,
                    displayText = displayText,
                    confirmReady = keypadMode && !isPendingOp,
                    onKeyPress = { op -> handleOperation(op) },
                    onNavigateBack = { finish() }
                )

                if (showNegativeError) {
                    ExpressiveConfirmDialog(
                        title = stringResource(id = R.string.title_error),
                        message = stringResource(id = R.string.message_error_negative_amount),
                        confirmText = stringResource(id = android.R.string.ok),
                        onConfirm = { showNegativeError = false },
                        onDismiss = { showNegativeError = false }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        solver?.onSaveInstanceState(outState)
    }

    override fun onThemeSetup(theme: ITheme) {
        super.onThemeSetup(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onUpdateDisplay(text: String) {
        displayText = text
        isPendingOp = solver?.isPendingOperation() == true
    }

    private fun handleOperation(operation: String) {
        val currentSolver = solver ?: return
        val cursorEnd = displayText.length
        when (operation) {
            OP_CLEAR -> currentSolver.clear()
            OP_CANCEL -> currentSolver.backspace(cursorEnd)
            OP_EXECUTE -> execute()
            OP_ADDITION -> currentSolver.appendOperation(EquationSolver.Operation.ADDITION)
            OP_SUBTRACTION -> currentSolver.appendOperation(EquationSolver.Operation.SUBTRACTION)
            OP_MULTIPLICATION -> currentSolver.appendOperation(EquationSolver.Operation.MULTIPLICATION)
            OP_DIVISION -> currentSolver.appendOperation(EquationSolver.Operation.DIVISION)
            OP_POINT -> currentSolver.insertPoint(cursorEnd)
            else -> currentSolver.insertNumber(operation, cursorEnd)
        }
        isPendingOp = currentSolver.isPendingOperation()
    }

    private fun execute() {
        val currentSolver = solver ?: return
        if (currentSolver.isPendingOperation()) {
            currentSolver.execute(true)
        } else if (keypadMode) {
            val money = currentSolver.getResult()
            if (money < 0L && !allowNegative) {
                showNegativeError = true
                return
            }
            setResult(RESULT_OK, Intent().putExtra(MONEY, money))
            finish()
        }
    }

    companion object {
        const val ACTIVITY_MODE = "CalculatorActivity::Parameters::ActivityMode"
        const val CURRENCY = "CalculatorActivity::Parameters::Currency"
        const val MONEY = "CalculatorActivity::Parameters::Money"
        const val ALLOW_NEGATIVE = "CalculatorActivity::Parameters::AllowNegative"
        const val MODE_CALCULATOR = 0
        const val MODE_KEYPAD = 1

        internal const val OP_00 = "00"
        internal const val OP_0 = "0"
        internal const val OP_1 = "1"
        internal const val OP_2 = "2"
        internal const val OP_3 = "3"
        internal const val OP_4 = "4"
        internal const val OP_5 = "5"
        internal const val OP_6 = "6"
        internal const val OP_7 = "7"
        internal const val OP_8 = "8"
        internal const val OP_9 = "9"
        internal const val OP_POINT = "."
        internal const val OP_CLEAR = "C"
        internal const val OP_CANCEL = "B"
        internal const val OP_ADDITION = "A"
        internal const val OP_SUBTRACTION = "S"
        internal const val OP_MULTIPLICATION = "M"
        internal const val OP_DIVISION = "D"
        internal const val OP_EXECUTE = "E"
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CalculatorScreen(
    isDark: Boolean,
    displayText: String,
    confirmReady: Boolean,
    onKeyPress: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val equalsLabel = stringResource(
        id = if (confirmReady) R.string.keyboard_confirm else R.string.keyboard_equal
    )

    ExpressiveScaffold(
        title = stringResource(id = R.string.title_activity_calculator),
        isDark = isDark,
        onNavigateBack = onNavigateBack
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp + bodyPadding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.32f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Text(
                            text = displayText,
                            style = MaterialTheme.typography.displayMediumEmphasized.copy(
                                fontFamily = GoogleSansCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.68f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rows = listOf(
                        listOf("C" to CalculatorActivity.OP_CLEAR, "⌫" to CalculatorActivity.OP_CANCEL, "÷" to CalculatorActivity.OP_DIVISION, "×" to CalculatorActivity.OP_MULTIPLICATION),
                        listOf("7" to CalculatorActivity.OP_7, "8" to CalculatorActivity.OP_8, "9" to CalculatorActivity.OP_9, "−" to CalculatorActivity.OP_SUBTRACTION),
                        listOf("4" to CalculatorActivity.OP_4, "5" to CalculatorActivity.OP_5, "6" to CalculatorActivity.OP_6, "+" to CalculatorActivity.OP_ADDITION),
                        listOf("1" to CalculatorActivity.OP_1, "2" to CalculatorActivity.OP_2, "3" to CalculatorActivity.OP_3, equalsLabel to CalculatorActivity.OP_EXECUTE),
                        listOf("00" to CalculatorActivity.OP_00, "0" to CalculatorActivity.OP_0, "." to CalculatorActivity.OP_POINT)
                    )
                    rows.forEachIndexed { rIdx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { (label, op) ->
                                val isAction = op == CalculatorActivity.OP_EXECUTE
                                val isOperator = op in setOf(
                                    CalculatorActivity.OP_DIVISION,
                                    CalculatorActivity.OP_MULTIPLICATION,
                                    CalculatorActivity.OP_SUBTRACTION,
                                    CalculatorActivity.OP_ADDITION
                                )
                                val isUtility = op == CalculatorActivity.OP_CLEAR || op == CalculatorActivity.OP_CANCEL
                                val bgColor: Color
                                val fgColor: Color
                                when {
                                    isAction -> {
                                        bgColor = colorScheme.primary
                                        fgColor = colorScheme.onPrimary
                                    }
                                    isOperator -> {
                                        bgColor = colorScheme.secondaryContainer
                                        fgColor = colorScheme.onSecondaryContainer
                                    }
                                    isUtility -> {
                                        bgColor = colorScheme.tertiaryContainer
                                        fgColor = colorScheme.onTertiaryContainer
                                    }
                                    else -> {
                                        bgColor = itemColor
                                        fgColor = colorScheme.onSurface
                                    }
                                }
                                val keyWeight = if (rIdx == 4 && op == CalculatorActivity.OP_0) 2f else 1f
                                val source = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .weight(keyWeight)
                                        .fillMaxSize()
                                        .expressivePressScale(source, pressedScale = 0.93f),
                                    shape = RoundedCornerShape(24.dp),
                                    color = bgColor,
                                    interactionSource = source,
                                    onClick = { onKeyPress(op) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                                                fontFamily = GoogleSansCodeFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = fgColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (rIdx == 4) {
                                Spacer(modifier = Modifier.weight(0.01f))
                            }
                        }
                    }
                }
            }
        }
    }
}
