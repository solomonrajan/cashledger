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
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.core.graphics.ColorUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.ShapeAppearanceModel
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.utils.SystemBars

/**
 * Created by andrea on 11/04/18.
 */
class ThemedFloatingActionButton : FloatingActionButton, ThemeEngine.ThemeConsumer {

    private var mInsetBottom = true
    private var mInsetApplied = false

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        readInsetAttribute(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        readInsetAttribute(context, attrs)
    }

    private fun readInsetAttribute(context: Context, attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.ThemedFloatingActionButton, 0, 0)
        try {
            mInsetBottom = typedArray.getBoolean(R.styleable.ThemedFloatingActionButton_systemBarInsetBottom, true)
        } finally {
            typedArray.recycle()
        }
    }

    /**
     * Not the constructor: the parent sets the layout params during inflation, after the view is
     * built, so there is no margin to read yet at that point. Once only, because a second pass
     * would read a margin that already carries the inset and treat it as the baseline.
     */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (mInsetBottom && !mInsetApplied) {
            mInsetApplied = true
            SystemBars.marginBottomAndSides(this)
        }
    }

    override fun onApplyTheme(theme: ITheme) {
        val density = resources.displayMetrics.density
        val cornerPx = density * EXPRESSIVE_FAB_RADIUS_DP
        shapeAppearanceModel = ShapeAppearanceModel.builder()
            .setAllCorners(CornerFamily.ROUNDED, cornerPx)
            .build()
        customSize = (density * EXPRESSIVE_FAB_SIZE_DP).toInt()
        setMaxImageSize((density * EXPRESSIVE_FAB_ICON_SIZE_DP).toInt())
        useCompatPadding = false
        compatElevation = density * EXPRESSIVE_FAB_ELEVATION_DP
        compatPressedTranslationZ = density * EXPRESSIVE_FAB_PRESSED_TRANSLATION_Z_DP
        val containerColor = theme.colorPrimaryContainer
        val contentColor = theme.colorOnPrimaryContainer
        backgroundTintList = ColorStateList.valueOf(containerColor)
        setRippleColor(ColorUtils.setAlphaComponent(contentColor, RIPPLE_ALPHA))
        setIconColor(theme)
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        setIconColor(ThemeEngine.getTheme())
    }

    private fun setIconColor(theme: ITheme) {
        val drawable = drawable ?: return
        val color = theme.colorOnPrimaryContainer
        super.setImageDrawable(TintHelper.createTintedDrawable(drawable, color))
    }

    companion object {
        private const val EXPRESSIVE_FAB_RADIUS_DP = 18f
        private const val EXPRESSIVE_FAB_SIZE_DP = 56f
        private const val EXPRESSIVE_FAB_ICON_SIZE_DP = 24f
        private const val EXPRESSIVE_FAB_ELEVATION_DP = 3f
        private const val EXPRESSIVE_FAB_PRESSED_TRANSLATION_Z_DP = 3f
        private const val RIPPLE_ALPHA = 0x1F
    }
}
