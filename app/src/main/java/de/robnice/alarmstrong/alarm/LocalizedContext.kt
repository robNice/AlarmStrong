package de.robnice.alarmstrong.alarm

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build

/**
 * For the texts of notifications: the language chosen for Alarmstrong in the Android settings also
 * without an open activity. Android then falls back to the language of the system.
 */
fun Context.localized(): Context {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    val locales = getSystemService(LocaleManager::class.java).applicationLocales
    if (locales.isEmpty) return this
    return createConfigurationContext(Configuration(resources.configuration).apply { setLocales(locales) })
}
