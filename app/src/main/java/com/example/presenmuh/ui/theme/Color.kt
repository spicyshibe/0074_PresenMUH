package com.example.presenmuh.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.presenmuh.R

// Compose design tokens backed directly by res/values/colors.xml (no inline hex values).
val PurplePrimary: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.purple_primary)
val PurplePrimaryDark: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.purple_primary_dark)
val PurpleInk: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.purple_ink)
val PurpleHeaderInk: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.purple_header_ink)
val LavenderSurface: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.lavender_surface)
val LavenderLight: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.lavender_light)
val LavenderBorder: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.lavender_border)

val WhiteBg: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.white_bg)
val MutedText: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.muted_text)
val SubtleDivider: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.subtle_divider)
val TransparentColor: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.transparent)

val DangerRed: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.danger_red)
val DangerRedBg: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.danger_red_bg)
val DangerRedText: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.danger_red_text)

val UmyGreen: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.umy_green)
val UmyGold: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.umy_gold)

// Backward-compatible semantic aliases
val PrimaryBlue: Color @Composable @ReadOnlyComposable get() = PurplePrimary
val PrimaryBlueLight: Color @Composable @ReadOnlyComposable get() = PurplePrimaryDark
val SecondaryTeal: Color @Composable @ReadOnlyComposable get() = UmyGreen
val TertiaryAmber: Color @Composable @ReadOnlyComposable get() = UmyGold
val ErrorRed: Color @Composable @ReadOnlyComposable get() = DangerRed

val SurfaceLight: Color @Composable @ReadOnlyComposable get() = WhiteBg
val SurfaceCard: Color @Composable @ReadOnlyComposable get() = WhiteBg
val OnPrimaryWhite: Color @Composable @ReadOnlyComposable get() = WhiteBg

val BadgeActiveBg: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.badge_active_bg)
val BadgeActiveText: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.badge_active_text)
val BadgeInactiveBg: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.badge_inactive_bg)
val BadgeInactiveText: Color @Composable @ReadOnlyComposable get() = colorResource(R.color.badge_inactive_text)
val BadgeDangerBg: Color @Composable @ReadOnlyComposable get() = DangerRedBg
val BadgeDangerText: Color @Composable @ReadOnlyComposable get() = DangerRedText
val BadgeInfoBg: Color @Composable @ReadOnlyComposable get() = LavenderSurface
val BadgeInfoText: Color @Composable @ReadOnlyComposable get() = PurpleHeaderInk
