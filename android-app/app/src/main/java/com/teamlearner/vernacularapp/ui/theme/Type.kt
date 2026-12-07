package com.teamlearner.vernacularapp.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode

/**
 * Dynamic font loader that automatically picks up optional bundled Noto tribal fonts in `res/font/`
 * (`noto_sans_ol_chiki.ttf`, `noto_sans_warang_citi.ttf`, `noto_sans_devanagari.ttf`) when present,
 * and falls back safely to system SansSerif with zero compile or runtime crashes.
 */
object TribalFontHelper {

    fun loadFontFamily(context: Context, resourceName: String): FontFamily {
        val resId = context.resources.getIdentifier(resourceName, "font", context.packageName)
        return if (resId != 0) {
            runCatching { FontFamily(Font(resId)) }.getOrDefault(FontFamily.SansSerif)
        } else {
            FontFamily.SansSerif
        }
    }

    @Composable
    fun rememberFontForLanguage(
        language: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): FontFamily {
        val context = LocalContext.current
        return remember(language, scriptMode) {
            when {
                language == SupportedLanguage.SANTALI && scriptMode == TribalScriptMode.NATIVE_SCRIPT ->
                    loadFontFamily(context, "noto_sans_ol_chiki")
                language == SupportedLanguage.HO && scriptMode == TribalScriptMode.NATIVE_SCRIPT ->
                    loadFontFamily(context, "noto_sans_warang_citi")
                language in setOf(
                    SupportedLanguage.HINDI,
                    SupportedLanguage.MARATHI,
                    SupportedLanguage.SANTALI,
                    SupportedLanguage.HO,
                    SupportedLanguage.MUNDARI
                ) -> loadFontFamily(context, "noto_sans_devanagari")
                else -> FontFamily.SansSerif
            }
        }
    }
}

val NatureStorybookTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 40.sp,
        color = InkPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 33.sp,
        color = InkPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 29.sp,
        color = InkPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 27.sp,
        color = InkPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = InkPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = InkSecondary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        color = InkPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = InkSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)
