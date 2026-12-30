package com.auraisland.overlay.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.auraisland.overlay.R

/**
 * Shared open-source Inter typeface for both the Dynamic Island overlay and iOS 26 Settings UI.
 * Single font bundle inside :overlay avoids duplicating TTF assets in the APK.
 */
val OverlayInterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/**
 * Fixed-width tabular numeral style (`tnum`) preventing pill width jitter as seconds/percentages change.
 */
val TabularNumericStyle = TextStyle(
    fontFamily = OverlayInterFontFamily,
    fontFeatureSettings = "tnum"
)
