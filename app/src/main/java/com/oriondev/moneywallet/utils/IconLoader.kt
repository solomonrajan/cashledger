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

package com.oriondev.moneywallet.utils

import android.text.TextUtils
import android.widget.ImageView
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.VectorIcon
import org.json.JSONException
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * Created by andrea on 27/01/18.
 */
object IconLoader {

    @JvmField
    val UNKNOWN: Icon = ColorIcon("#FFC107", "?")

    @JvmStatic
    fun getColorIconString(source: String?): String {
        val trimmed = source?.trim()?.replace(" +".toRegex(), " ")
        if (!trimmed.isNullOrEmpty()) {
            val parts = trimmed.split(" ")
            return if (parts.size >= 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
                ("${parts[0][0]}${parts[1][0]}").uppercase()
            } else {
                trimmed.substring(0, 1).uppercase()
            }
        }
        return "?"
    }

    private const val MAX_ICON_CACHE_SIZE = 256
    private val parsedIconCache = ConcurrentHashMap<String, Icon>()

    @JvmStatic
    fun parse(icon: String?): Icon? {
        if (icon != null) {
            parsedIconCache[icon]?.let { return it }
            try {
                val jsonObject = JSONObject(icon)
                val parsed = when (Icon.getType(jsonObject)) {
                    Icon.Type.RESOURCE -> VectorIcon(jsonObject)
                    Icon.Type.COLOR -> ColorIcon(jsonObject)
                    else -> null
                }
                if (parsed != null) {
                    if (parsedIconCache.size >= MAX_ICON_CACHE_SIZE) {
                        parsedIconCache.clear()
                    }
                    parsedIconCache.putIfAbsent(icon, parsed)
                }
                return parsed
            } catch (e: JSONException) {
                // TODO keep track?
                e.printStackTrace()
            }
        }
        return null
    }

    @JvmStatic
    fun parseAndLoad(encoded: String?, imageView: ImageView) {
        loadInto(parse(encoded), imageView)
    }

    @JvmStatic
    fun parseAndLoad(encoded: String?, fallback: Icon?, imageView: ImageView) {
        loadInto(parse(encoded), fallback, imageView)
    }

    @JvmStatic
    fun loadInto(icon: Icon?, imageView: ImageView) {
        loadInto(icon, UNKNOWN, imageView)
    }

    @JvmStatic
    fun loadInto(icon: Icon?, fallback: Icon?, imageView: ImageView) {
        if (icon == null || !icon.apply(imageView)) {
            fallback?.apply(imageView)
        }
    }
}

