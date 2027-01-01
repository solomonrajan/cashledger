/*
 * Copyright (c) 2018.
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

package com.oriondev.moneywallet.ui.fragment.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.oriondev.moneywallet.background.ChangeLogLoader
import com.oriondev.moneywallet.model.ChangeLog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveChangeLogContent
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Created by andrea on 06/04/18.
 */
class ChangeLogDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val appContext = requireContext().applicationContext
                var changeLogs by remember { mutableStateOf<List<ChangeLog>?>(null) }

                LaunchedEffect(Unit) {
                    changeLogs = withContext(Dispatchers.IO) {
                        ChangeLogLoader(appContext).loadInBackground()
                    }
                }

                CashLedgerTheme {
                    ExpressiveChangeLogContent(
                        items = changeLogs,
                        onDismiss = { dismissAllowingStateLoss() }
                    )
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun showSafely(fragmentManager: FragmentManager, tag: String?) {
            val dialog = fragmentManager.findFragmentByTag(tag) as? ChangeLogDialog
            if (dialog == null) {
                val newDialog = ChangeLogDialog()
                newDialog.show(fragmentManager, tag)
            } else {
                fragmentManager.beginTransaction().show(dialog).commit()
            }
        }
    }
}
