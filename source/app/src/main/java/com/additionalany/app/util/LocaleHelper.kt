package com.additionalany.app.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.additionalany.app.data.local.AppLanguage

/** Switches the whole app's locale (and therefore RTL/LTR layout direction)
 * at runtime via AndroidX's per-app language support. This recreates the
 * current Activity automatically, which is the standard, supported way to
 * do an in-app language switch on API 26+. */
object LocaleHelper {
    fun apply(language: AppLanguage) {
        val tag = if (language == AppLanguage.FA) "fa" else "en"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}
