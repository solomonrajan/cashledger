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
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.LockMode
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import kotlin.math.hypot

/**
 * Security lock screen (PIN, Pattern, Fingerprint) rendered in pure Jetpack Compose with Material Design 3 Expressive.
 */
class LockActivity : ThemedActivity() {

    private var mAction = ACTION_UNLOCK
    private var mTargetLockMode: LockMode = LockMode.NONE

    private var mNewCode: String? = null
    private var mCurrentStep = 0
    private var mCurrentLockMode by mutableStateOf<LockMode?>(null)
    private var mHelpTextRes by mutableIntStateOf(R.string.help_insert_pin_code)
    private var mIsErrorState by mutableStateOf(false)
    private var mEnteredPin by mutableStateOf("")

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mBiometricPrompt: BiometricPrompt? = null
    private var mPromptInfo: BiometricPrompt.PromptInfo? = null
    private var mResumed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        unpackIntent(intent, savedInstanceState)
        setupInitialPrompt()

        mBiometricPrompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onFingerprintScan(true)
                }

                override fun onAuthenticationFailed() {
                    onFingerprintScan(false)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFingerprintScan(false)
                }
            }
        )
        mPromptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.app_name))
            .setNegativeButtonText(getString(android.R.string.cancel))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                LockScreen(
                    lockMode = mCurrentLockMode ?: LockMode.PIN,
                    helpMessage = stringResource(id = mHelpTextRes),
                    isError = mIsErrorState,
                    enteredPinLength = mEnteredPin.length,
                    pinLength = PIN_CODE_LENGTH,
                    onDigitClick = { digit -> handlePinDigit(digit) },
                    onBackspaceClick = {
                        if (mEnteredPin.isNotEmpty()) {
                            mEnteredPin = mEnteredPin.dropLast(1)
                            mIsErrorState = false
                        }
                    },
                    onPatternCompleted = { pattern -> onPatternComplete(pattern) },
                    onBiometricRetry = { maybeShowBiometricPrompt() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mResumed = true
        maybeShowBiometricPrompt()
    }

    override fun onPause() {
        super.onPause()
        mResumed = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_NEW_CODE, mNewCode)
        outState.putInt(SS_CURRENT_STEP, mCurrentStep)
        outState.putSerializable(SS_CURRENT_LOCK_MODE, mCurrentLockMode)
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

    @Suppress("DEPRECATION")
    private fun unpackIntent(intent: Intent?, savedInstanceState: Bundle?) {
        mAction = intent?.getIntExtra(ACTION, ACTION_UNLOCK) ?: ACTION_UNLOCK
        mTargetLockMode = (intent?.getSerializableExtra(MODE) as? LockMode) ?: LockMode.NONE
        if (savedInstanceState != null) {
            mNewCode = savedInstanceState.getString(SS_NEW_CODE)
            mCurrentStep = savedInstanceState.getInt(SS_CURRENT_STEP)
            mCurrentLockMode = savedInstanceState.getSerializable(SS_CURRENT_LOCK_MODE) as? LockMode
        } else {
            mCurrentLockMode = when (mAction) {
                ACTION_ENABLE -> mTargetLockMode
                else -> PreferenceManager.getCurrentLockMode()
            }
        }
    }

    private fun setupInitialPrompt() {
        mHelpTextRes = when (mCurrentLockMode) {
            LockMode.PIN -> when (mAction) {
                ACTION_ENABLE -> {
                    mCurrentStep = STEP_INSERT_NEW_CODE
                    R.string.help_create_new_pin_code
                }
                ACTION_CHANGE_KEY, ACTION_CHANGE_MODE -> {
                    mCurrentStep = STEP_INSERT_OLD_CODE
                    R.string.help_insert_old_pin_code
                }
                else -> R.string.help_insert_pin_code
            }
            LockMode.SEQUENCE -> when (mAction) {
                ACTION_ENABLE -> {
                    mCurrentStep = STEP_INSERT_NEW_CODE
                    R.string.help_create_new_sequence
                }
                ACTION_CHANGE_KEY, ACTION_CHANGE_MODE -> {
                    mCurrentStep = STEP_INSERT_OLD_CODE
                    R.string.help_insert_old_sequence
                }
                else -> R.string.help_insert_sequence
            }
            LockMode.FINGERPRINT -> when (mAction) {
                ACTION_ENABLE, ACTION_CHANGE_KEY, ACTION_CHANGE_MODE -> {
                    mCurrentStep = STEP_INSERT_OLD_CODE
                    R.string.help_create_fingerprint
                }
                else -> R.string.help_insert_fingerprint
            }
            else -> R.string.help_insert_pin_code
        }
    }

    private fun handlePinDigit(digit: String) {
        if (mEnteredPin.length >= PIN_CODE_LENGTH) {
            return
        }
        mIsErrorState = false
        val updated = mEnteredPin + digit
        mEnteredPin = updated
        if (updated.length == PIN_CODE_LENGTH) {
            onPinCodeComplete(updated)
        }
    }

    private fun maybeShowBiometricPrompt() {
        if (!mResumed || mCurrentLockMode != LockMode.FINGERPRINT || mAction == ACTION_CHANGE_KEY) {
            return
        }
        val status = BiometricManager.from(this).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        )
        if (status == BiometricManager.BIOMETRIC_SUCCESS) {
            val prompt = mBiometricPrompt
            val info = mPromptInfo
            if (prompt != null && info != null) {
                prompt.authenticate(info)
            }
        } else {
            mHelpTextRes = R.string.help_fingerprint_not_initialized
        }
    }

    private fun onPinCodeComplete(code: String) {
        mEnteredPin = ""
        when (mAction) {
            ACTION_UNLOCK -> {
                if (TextUtils.equals(code, PreferenceManager.getCurrentLockCode())) {
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_pin_code_failed
                }
            }
            ACTION_DISABLE -> {
                if (TextUtils.equals(code, PreferenceManager.getCurrentLockCode())) {
                    PreferenceManager.setCurrentLockMode(LockMode.NONE)
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    PreferenceManager.setCurrentLockCode(null)
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_pin_code_failed
                }
            }
            ACTION_ENABLE, ACTION_CHANGE_KEY, ACTION_CHANGE_MODE -> {
                if (mCurrentStep == STEP_INSERT_OLD_CODE) {
                    if (TextUtils.equals(code, PreferenceManager.getCurrentLockCode())) {
                        mCurrentStep = STEP_INSERT_NEW_CODE
                        mIsErrorState = false
                        if (mAction == ACTION_CHANGE_MODE) {
                            mCurrentLockMode = mTargetLockMode
                        }
                        mHelpTextRes = when (mCurrentLockMode) {
                            LockMode.SEQUENCE -> R.string.help_create_new_sequence
                            LockMode.FINGERPRINT -> R.string.help_create_fingerprint
                            else -> R.string.help_create_new_pin_code
                        }
                        maybeShowBiometricPrompt()
                    } else {
                        mIsErrorState = true
                        mHelpTextRes = R.string.help_insert_pin_code_failed
                    }
                } else if (mCurrentStep == STEP_INSERT_NEW_CODE) {
                    mNewCode = code
                    mCurrentStep = STEP_VERIFY_NEW_CODE
                    mIsErrorState = false
                    mHelpTextRes = R.string.help_verify_created_pin_code
                } else if (mCurrentStep == STEP_VERIFY_NEW_CODE) {
                    if (TextUtils.equals(mNewCode, code)) {
                        PreferenceManager.setCurrentLockMode(LockMode.PIN)
                        PreferenceManager.setCurrentLockCode(code)
                        PreferenceManager.setLastLockTime(System.currentTimeMillis())
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        mCurrentStep = STEP_INSERT_NEW_CODE
                        mIsErrorState = true
                        mHelpTextRes = R.string.help_verify_created_pin_code_failed
                    }
                }
            }
        }
    }

    private fun onPatternComplete(pattern: String) {
        when (mAction) {
            ACTION_UNLOCK -> {
                if (TextUtils.equals(pattern, PreferenceManager.getCurrentLockCode())) {
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_sequence_failed
                }
            }
            ACTION_DISABLE -> {
                if (TextUtils.equals(pattern, PreferenceManager.getCurrentLockCode())) {
                    PreferenceManager.setCurrentLockMode(LockMode.NONE)
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    PreferenceManager.setCurrentLockCode(null)
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_sequence_failed
                }
            }
            ACTION_ENABLE, ACTION_CHANGE_KEY, ACTION_CHANGE_MODE -> {
                if (mCurrentStep == STEP_INSERT_OLD_CODE) {
                    if (TextUtils.equals(pattern, PreferenceManager.getCurrentLockCode())) {
                        mCurrentStep = STEP_INSERT_NEW_CODE
                        mIsErrorState = false
                        if (mAction == ACTION_CHANGE_MODE) {
                            mCurrentLockMode = mTargetLockMode
                        }
                        mHelpTextRes = when (mCurrentLockMode) {
                            LockMode.PIN -> R.string.help_create_new_pin_code
                            LockMode.FINGERPRINT -> R.string.help_create_fingerprint
                            else -> R.string.help_create_new_sequence
                        }
                        maybeShowBiometricPrompt()
                    } else {
                        mIsErrorState = true
                        mHelpTextRes = R.string.help_insert_sequence_failed
                    }
                } else if (mCurrentStep == STEP_INSERT_NEW_CODE) {
                    mNewCode = pattern
                    mCurrentStep = STEP_VERIFY_NEW_CODE
                    mIsErrorState = false
                    mHelpTextRes = R.string.help_verify_created_sequence
                } else if (mCurrentStep == STEP_VERIFY_NEW_CODE) {
                    if (TextUtils.equals(mNewCode, pattern)) {
                        PreferenceManager.setCurrentLockMode(LockMode.SEQUENCE)
                        PreferenceManager.setCurrentLockCode(pattern)
                        PreferenceManager.setLastLockTime(System.currentTimeMillis())
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        mCurrentStep = STEP_INSERT_NEW_CODE
                        mIsErrorState = true
                        mHelpTextRes = R.string.help_verify_created_sequence_failed
                    }
                }
            }
        }
    }

    private fun onFingerprintScan(recognized: Boolean) {
        when (mAction) {
            ACTION_UNLOCK -> {
                if (recognized) {
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_fingerprint_failed
                }
            }
            ACTION_DISABLE -> {
                if (recognized) {
                    PreferenceManager.setCurrentLockMode(LockMode.NONE)
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    PreferenceManager.setCurrentLockCode(null)
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_fingerprint_failed
                }
            }
            ACTION_ENABLE -> {
                if (recognized) {
                    PreferenceManager.setCurrentLockMode(LockMode.FINGERPRINT)
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_fingerprint_failed
                }
            }
            ACTION_CHANGE_MODE -> {
                if (mCurrentStep == STEP_INSERT_OLD_CODE && recognized) {
                    mCurrentStep = STEP_INSERT_NEW_CODE
                    mCurrentLockMode = mTargetLockMode
                    mIsErrorState = false
                    mHelpTextRes = when (mCurrentLockMode) {
                        LockMode.PIN -> R.string.help_create_new_pin_code
                        LockMode.SEQUENCE -> R.string.help_create_new_sequence
                        else -> R.string.help_create_fingerprint
                    }
                } else if (mCurrentStep == STEP_INSERT_NEW_CODE && recognized) {
                    PreferenceManager.setCurrentLockMode(LockMode.FINGERPRINT)
                    PreferenceManager.setLastLockTime(System.currentTimeMillis())
                    setResult(RESULT_OK)
                    finish()
                } else {
                    mIsErrorState = true
                    mHelpTextRes = R.string.help_insert_fingerprint_failed
                }
            }
        }
    }

    companion object {
        const val MODE = "LockActivity::Arguments::Mode"
        const val ACTION = "LockActivity::Arguments::Action"

        private const val SS_NEW_CODE = "LockActivity::SavedState::NewCode"
        private const val SS_CURRENT_STEP = "LockActivity::SavedState::CurrentStep"
        private const val SS_CURRENT_LOCK_MODE = "LockActivity::SavedState::CurrentLockMode"

        const val ACTION_UNLOCK = 0
        const val ACTION_DISABLE = 1
        const val ACTION_ENABLE = 2
        const val ACTION_CHANGE_KEY = 3
        const val ACTION_CHANGE_MODE = 4

        private const val PIN_CODE_LENGTH = 5
        private const val STEP_INSERT_OLD_CODE = 1
        private const val STEP_INSERT_NEW_CODE = 2
        private const val STEP_VERIFY_NEW_CODE = 3

        @JvmStatic
        fun unlock(activity: Activity): Intent = Intent(activity, LockActivity::class.java).apply {
            putExtra(ACTION, ACTION_UNLOCK)
        }

        @JvmStatic
        fun enableLock(activity: Activity, lockMode: LockMode): Intent = Intent(activity, LockActivity::class.java).apply {
            putExtra(MODE, lockMode)
            putExtra(ACTION, ACTION_ENABLE)
        }

        @JvmStatic
        fun disableLock(activity: Activity): Intent = Intent(activity, LockActivity::class.java).apply {
            putExtra(ACTION, ACTION_DISABLE)
        }

        @JvmStatic
        fun changeKey(activity: Activity): Intent = Intent(activity, LockActivity::class.java).apply {
            putExtra(ACTION, ACTION_CHANGE_KEY)
        }

        @JvmStatic
        fun changeMode(activity: Activity, lockMode: LockMode): Intent = Intent(activity, LockActivity::class.java).apply {
            putExtra(MODE, lockMode)
            putExtra(ACTION, ACTION_CHANGE_MODE)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LockScreen(
    lockMode: LockMode,
    helpMessage: String,
    isError: Boolean,
    enteredPinLength: Int,
    pinLength: Int,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onPatternCompleted: (String) -> Unit,
    onBiometricRetry: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val messageColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error else colorScheme.onSurfaceVariant,
        label = "LockHelpColor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MaterialShapes.SoftBurst.toShape())
                    .background(if (isError) colorScheme.errorContainer else colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (lockMode == LockMode.FINGERPRINT) {
                            R.drawable.ic_fingerprint_black_80dp
                        } else {
                            R.drawable.ic_vpn_key_black_24dp
                        }
                    ),
                    contentDescription = null,
                    tint = if (isError) colorScheme.onErrorContainer else colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = helpMessage,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = messageColor,
                textAlign = TextAlign.Center
            )

            when (lockMode) {
                LockMode.PIN -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (index in 0 until pinLength) {
                            val filled = index < enteredPinLength
                            val scale by animateFloatAsState(
                                targetValue = if (filled) 1.2f else 1f,
                                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                                label = "PinDotScale"
                            )
                            Box(
                                modifier = Modifier
                                    .size((14 * scale).dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isError -> colorScheme.error
                                            filled -> colorScheme.primary
                                            else -> colorScheme.surfaceVariant
                                        }
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    PinKeypadGrid(
                        onDigitClick = onDigitClick,
                        onBackspaceClick = onBackspaceClick
                    )
                }
                LockMode.SEQUENCE -> {
                    ExpressivePatternGrid(
                        isError = isError,
                        onPatternCompleted = onPatternCompleted,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .aspectRatio(1f)
                    )
                }
                LockMode.FINGERPRINT, LockMode.NONE -> {
                    Button(
                        onClick = onBiometricRetry,
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_fingerprint_black_80dp),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(text = stringResource(id = R.string.setting_item_security_fingerprint))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PinKeypadGrid(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "DEL")
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                row.forEach { key ->
                    when (key) {
                        "" -> Spacer(modifier = Modifier.size(72.dp))
                        "DEL" -> {
                            val source = remember { MutableInteractionSource() }
                            Surface(
                                modifier = Modifier
                                    .size(72.dp)
                                    .expressivePressScale(source, pressedScale = 0.90f),
                                shape = RoundedCornerShape(24.dp),
                                color = colorScheme.secondaryContainer,
                                interactionSource = source,
                                onClick = onBackspaceClick
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                                        contentDescription = null,
                                        tint = colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        else -> {
                            val source = remember { MutableInteractionSource() }
                            Surface(
                                modifier = Modifier
                                    .size(72.dp)
                                    .expressivePressScale(source, pressedScale = 0.90f),
                                shape = CircleShape,
                                color = colorScheme.surfaceContainerLow,
                                interactionSource = source,
                                onClick = { onDigitClick(key) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                                            fontFamily = GoogleSansCodeFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.onSurface
                                    )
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
private fun ExpressivePatternGrid(
    isError: Boolean,
    onPatternCompleted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val selectedIndices = remember { mutableStateListOf<Int>() }
    var dragPointer by remember { mutableStateOf<Offset?>(null) }
    val activeColor = if (isError) colorScheme.error else colorScheme.primary
    val idleDotColor = colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(colorScheme.surfaceContainerLow)
            .pointerInput(Unit) {
                fun findHit(pos: Offset): Int? {
                    val stepX = size.width / 3f
                    val stepY = size.height / 3f
                    val hitRadius = minOf(stepX, stepY) * 0.34f
                    for (idx in 0 until 9) {
                        val row = idx / 3
                        val col = idx % 3
                        val cx = stepX * (col + 0.5f)
                        val cy = stepY * (row + 0.5f)
                        if (hypot((pos.x - cx).toDouble(), (pos.y - cy).toDouble()) <= hitRadius) {
                            return idx
                        }
                    }
                    return null
                }

                detectDragGestures(
                    onDragStart = { start ->
                        selectedIndices.clear()
                        dragPointer = start
                        findHit(start)?.let { selectedIndices.add(it) }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        dragPointer = change.position
                        findHit(change.position)?.let { hit ->
                            if (!selectedIndices.contains(hit)) {
                                selectedIndices.add(hit)
                            }
                        }
                    },
                    onDragEnd = {
                        dragPointer = null
                        if (selectedIndices.size >= 2) {
                            onPatternCompleted(selectedIndices.joinToString(separator = ""))
                        }
                        selectedIndices.clear()
                    },
                    onDragCancel = {
                        dragPointer = null
                        selectedIndices.clear()
                    }
                )
            }
    ) {
        val stepX = size.width / 3f
        val stepY = size.height / 3f
        fun centerOf(idx: Int): Offset = Offset(stepX * (idx % 3 + 0.5f), stepY * (idx / 3 + 0.5f))

        if (selectedIndices.isNotEmpty()) {
            val linePath = Path()
            selectedIndices.forEachIndexed { i, dotIdx ->
                val p = centerOf(dotIdx)
                if (i == 0) linePath.moveTo(p.x, p.y) else linePath.lineTo(p.x, p.y)
            }
            dragPointer?.let { linePath.lineTo(it.x, it.y) }
            drawPath(
                path = linePath,
                color = activeColor.copy(alpha = 0.55f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        for (idx in 0 until 9) {
            val c = centerOf(idx)
            val isSelected = selectedIndices.contains(idx)
            if (isSelected) {
                drawCircle(color = activeColor.copy(alpha = 0.22f), radius = 20.dp.toPx(), center = c)
            }
            drawCircle(
                color = if (isSelected) activeColor else idleDotColor,
                radius = if (isSelected) 9.dp.toPx() else 6.dp.toPx(),
                center = c
            )
        }
    }
}
