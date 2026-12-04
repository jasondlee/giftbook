package com.steeplesoft.giftbook.database

import android.content.Context.MODE_PRIVATE
import android.content.pm.ApplicationInfo
import com.steeplesoft.giftbook.AppContext

internal const val demoDataPreferencesName = "giftbook"
internal const val disableDemoDataPreferenceKey = "giftbook.test.disableDemoData"

actual val loadDemoDataOnStartup: Boolean
    get() {
        val context = AppContext.get()
        val isDebuggable =
            (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val demoDataDisabled = context
            .getSharedPreferences(demoDataPreferencesName, MODE_PRIVATE)
            .getBoolean(disableDemoDataPreferenceKey, false)

        return isDebuggable && !demoDataDisabled
    }
