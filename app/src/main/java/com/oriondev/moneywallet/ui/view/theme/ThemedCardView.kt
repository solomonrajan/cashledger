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

package com.oriondev.moneywallet.ui.view.theme

import android.content.Context
import android.util.AttributeSet
import androidx.cardview.widget.CardView

/**
 * Created by andrea on 20/08/18.
 */
class ThemedCardView : CardView, ThemeEngine.ThemeConsumer {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    override fun onApplyTheme(theme: ITheme) {
        // setBackgroundColor would replace the RoundRectDrawable CardView installs, taking the
        // rounded corners with it and leaving CardView's own reference to that drawable dangling,
        // so setRadius and friends would silently stop working. The shadow survives, squared off:
        // elevation is a property of the View, not of the background
        radius = resources.displayMetrics.density * CARD_CORNER_RADIUS_DP
        cardElevation = 0f
        setCardBackgroundColor(theme.colorCardBackground)
    }

    companion object {
        private const val CARD_CORNER_RADIUS_DP = 24f
    }
}
