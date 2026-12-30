package com.example.stayease.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// StayEase Design System — Modern + Youthful + Clean (Forest Green & Soft Sage)
// =============================================================================

// Core Brand & Surface Tokens
val ForestGreen = Color(0xFF315C50)         // Primary brand color
val ForestGreenDark = Color(0xFF23443B)     // Pressed / high-contrast primary
val SoftSage = Color(0xFFDCE9E2)            // Secondary container / subtle active surface
val SoftSageLight = Color(0xFFEEF4F0)       // Very light tint for quiet containers
val OnSoftSage = Color(0xFF1F3D35)          // Text/icon on Soft Sage

val AppBackground = Color(0xFFF8F9F7)       // Main screen background
val AppSurface = Color(0xFFFFFFFF)          // Cards, sheets, top/bottom bars
val AppSurfaceSubtle = Color(0xFFF2F4F1)    // Subtle input/chip fill

val TextPrimary = Color(0xFF252925)         // Primary ink
val TextSecondary = Color(0xFF777D78)       // Secondary / muted ink

val BorderLight = Color(0xFFE8EBE7)         // Hairline borders & outlines
val DividerLight = Color(0xFFEDF0EC)        // Hairline section dividers

val WarmOrange = Color(0xFFE7A45B)          // Accent — restrained highlights only
val WarmOrangeDeep = Color(0xFFC47D32)      // Accessible warm orange text/icon
val WarmOrangeSoft = Color(0xFFFCF3E8)      // Subtle warm highlight tint
val OnWarmOrangeSoft = Color(0xFF6B4212)    // Text on warm highlight tint

// Restrained Semantic Status Palette
val StatusConfirmedText = Color(0xFF246A4D)
val StatusConfirmedBg = Color(0xFFE6F3EC)
val StatusPendingText = Color(0xFFA0641F)
val StatusPendingBg = Color(0xFFFCF3E6)
val StatusCompletedText = Color(0xFF475C58)
val StatusCompletedBg = Color(0xFFECF1EF)
val StatusCancelledText = Color(0xFF8C4A46)
val StatusCancelledBg = Color(0xFFF7ECEB)
val StatusRejectedText = Color(0xFFB33A32)
val StatusRejectedBg = Color(0xFFFCEAEA)

// Dark Mode Counterparts
val ForestGreenDarkTheme = Color(0xFF8CC4B2)
val OnForestGreenDarkTheme = Color(0xFF0E2921)
val ForestContainerDarkTheme = Color(0xFF204238)
val OnForestContainerDarkTheme = Color(0xFFDCE9E2)

val SageSecondaryDarkTheme = Color(0xFFB5CEC3)
val OnSageSecondaryDarkTheme = Color(0xFF1E352D)
val SageContainerDarkTheme = Color(0xFF2E4940)
val OnSageContainerDarkTheme = Color(0xFFDCE9E2)

val WarmOrangeDarkTheme = Color(0xFFF0BA7D)
val OnWarmOrangeDarkTheme = Color(0xFF4A2B06)
val WarmOrangeContainerDarkTheme = Color(0xFF663D0F)
val OnWarmOrangeContainerDarkTheme = Color(0xFFFCF3E8)

val BackgroundDark = Color(0xFF121614)
val SurfaceDark = Color(0xFF191E1B)
val SurfaceVariantDark = Color(0xFF232A26)
val OnSurfaceVariantDark = Color(0xFFBAC3BC)
val BorderDark = Color(0xFF2C342F)

// =============================================================================
// Compatibility Aliases (preserves existing screens like AdminPanelScreen)
// =============================================================================
val StayNavy = ForestGreen
val StayCoral = WarmOrange
val StayCoralDeep = ForestGreen
val StayIvory = AppBackground

val NavyPrimaryLight = ForestGreen
val OnNavyPrimaryLight = Color(0xFFFFFFFF)
val NavyContainerLight = SoftSage
val OnNavyContainerLight = OnSoftSage

val SlateSecondaryLight = Color(0xFF536B63)
val OnSlateSecondaryLight = Color(0xFFFFFFFF)
val SlateContainerLight = SoftSageLight
val OnSlateContainerLight = OnSoftSage

val CoralTertiaryLight = WarmOrange
val OnCoralTertiaryLight = Color(0xFFFFFFFF)
val CoralContainerLight = WarmOrangeSoft
val OnCoralContainerLight = OnWarmOrangeSoft

val BackgroundLight = AppBackground
val SurfaceLight = AppSurface
val SurfaceVariantLight = AppSurfaceSubtle
val OnSurfaceVariantLight = TextSecondary
val OutlineIvory = BorderLight
val DividerIvory = DividerLight
val InkPrimary = TextPrimary
val InkSecondary = TextSecondary

val NavyPrimaryDark = ForestGreenDarkTheme
val OnNavyPrimaryDark = OnForestGreenDarkTheme
val NavyContainerDark = ForestContainerDarkTheme
val OnNavyContainerDark = OnForestContainerDarkTheme

val SlateSecondaryDark = SageSecondaryDarkTheme
val OnSlateSecondaryDark = OnSageSecondaryDarkTheme
val SlateContainerDark = SageContainerDarkTheme
val OnSlateContainerDark = OnSageContainerDarkTheme

val CoralTertiaryDark = WarmOrangeDarkTheme
val OnCoralTertiaryDark = OnWarmOrangeDarkTheme
val CoralContainerDark = WarmOrangeContainerDarkTheme
val OnCoralContainerDark = OnWarmOrangeContainerDarkTheme

val NavyGradientStart = ForestGreen
val NavyGradientMid = ForestGreen
val NavyGradientEnd = ForestGreenDark

val StarGold = WarmOrange
val ConfirmedGreen = StatusConfirmedText
val ConfirmedGreenBg = StatusConfirmedBg
val CancelledRed = StatusRejectedText
val CancelledRedBg = StatusRejectedBg
