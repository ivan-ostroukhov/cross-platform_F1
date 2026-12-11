package com.example.apex.presentation.locale

import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

actual object LocalAppLocale {
    private val localLocale = staticCompositionLocalOf {
        Locale.getDefault().toLanguageTag()
    }

    actual val current: String
        @Composable get() = localLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val localeTag = value ?: Locale.getDefault().toLanguageTag()
        val javaLocale = Locale.forLanguageTag(localeTag)
        Locale.setDefault(javaLocale)
        LocaleList.setDefault(LocaleList.forLanguageTags(localeTag))
        return localLocale provides localeTag
    }
}
