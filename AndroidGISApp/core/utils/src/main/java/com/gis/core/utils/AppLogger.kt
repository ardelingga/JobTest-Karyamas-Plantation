package com.gis.core.utils

import android.util.Log

object AppLogger {
    private const val DEFAULT_TAG = "GISApp"

    // Set to false in production via BuildConfig
    var isDebug: Boolean = true

    fun d(message: String, tag: String = DEFAULT_TAG) {
        if (isDebug) Log.d(tag, message)
    }

    fun i(message: String, tag: String = DEFAULT_TAG) {
        if (isDebug) Log.i(tag, message)
    }

    fun w(message: String, tag: String = DEFAULT_TAG) {
        Log.w(tag, message)
    }

    fun e(message: String, throwable: Throwable? = null, tag: String = DEFAULT_TAG) {
        Log.e(tag, message, throwable)
    }
}
