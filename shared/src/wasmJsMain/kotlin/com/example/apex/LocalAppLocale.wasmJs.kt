package com.example.apex.presentation.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf

@OptIn(ExperimentalWasmJsInterop::class)
private fun applyBrowserLocale(lang: String): Unit = js(
    "(function(l) { try { Object.defineProperty(window.navigator, 'languages', { value: [l], configurable: true }); Object.defineProperty(window.navigator, 'language', { value: l, configurable: true }); } catch (e) {} })(lang)"
)

actual object LocalAppLocale {
    private val localLocale = staticCompositionLocalOf { "ru" }

    actual val current: String
        @Composable get() = localLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val locale = value ?: "ru"
        applyBrowserLocale(locale)
        return localLocale provides locale
    }
}
