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

package com.oriondev.moneywallet.model

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Parcelable
import android.widget.ImageView
import androidx.compose.runtime.Immutable
import org.json.JSONException
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * Created by andrea on 23/01/18.
 */
@Immutable
abstract class Icon internal constructor() : Parcelable {

    enum class Type(private val mType: String) {
        RESOURCE("resource"),
        COLOR("color");

        override fun toString(): String = mType

        companion object {
            @JvmStatic
            fun get(type: String?): Type? {
                if (type != null) {
                    when (type) {
                        "resource" -> return RESOURCE
                        "color" -> return COLOR
                    }
                }
                return null
            }
        }
    }

    abstract val type: Type

    @Throws(JSONException::class)
    protected abstract fun writeJSON(jsonObject: JSONObject)

    abstract fun getDrawable(context: Context): Drawable?

    abstract fun apply(imageView: ImageView): Boolean

    final override fun toString(): String {
        return try {
            val jsonObject = JSONObject()
            jsonObject.put(TYPE, type.toString())
            writeJSON(jsonObject)
            jsonObject.toString()
        } catch (e: JSONException) {
            super.toString()
        }
    }

    override fun describeContents(): Int = 0

    companion object {
        private const val TYPE = "type"
        private val drawableIdCache = ConcurrentHashMap<String, Int>()

        @JvmStatic
        @Throws(JSONException::class)
        fun getType(jsonObject: JSONObject): Type? {
            return Type.get(jsonObject.getString(TYPE))
        }

        @JvmStatic
        fun getDrawableId(context: Context, resource: String): Int {
            val cacheKey = "${context.packageName}:$resource"
            drawableIdCache[cacheKey]?.let { return it }
            val resolvedId = context.resources.getIdentifier(resource, "drawable", context.packageName)
            if (resolvedId > 0) {
                drawableIdCache[cacheKey] = resolvedId
            }
            return resolvedId
        }
    }
}

