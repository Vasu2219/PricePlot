package com.example.price_plot.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.lightColorScheme

val DeepBlue       = Color(0xFF172238)
val DeepBlueLight  = Color(0xFF33435F)
val DeepBlueDark   = Color(0xFF101A2D)
val Sunshine       = Color(0xFFFFDF00)
val Amber          = Color(0xFFFFB800)
val GoldenYellow   = Color(0xFFFFC107)
val Sunset         = Color(0xFFF59E0B)
val SunshineGradient = Brush.linearGradient(listOf(Sunshine, Amber))
val OrangeAccent   = Color(0xFF965300)
val GreenButton    = Color(0xFF08764D)
val TextGray       = Color(0xFFB0C4DE)
val ContentBg      = Color(0xFFFFFBF1)
val CardBg         = Color(0xFFFFFFFF)   // white card surface
val TextDark       = DeepBlue
val TextMedium     = Color(0xFF414B5C)

val PriceLensColors = lightColorScheme(
    primary = DeepBlue, onPrimary = Color.White,
    primaryContainer = GoldenYellow, onPrimaryContainer = DeepBlue,
    secondary = OrangeAccent, onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDB2), onSecondaryContainer = DeepBlue,
    background = ContentBg, onBackground = DeepBlue,
    surface = CardBg, onSurface = DeepBlue,
    surfaceVariant = Color(0xFFFFF1C9), onSurfaceVariant = TextMedium,
    surfaceTint = Color.Transparent
)
