package br.edu.ifpb.petcare.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette — Modern, warm & WCAG AA compliant
val SagePrimaryLight = Color(0xFF2F6B57)
val OnPrimaryLight = Color(0xFFFFFFFF)
val SagePrimaryContainerLight = Color(0xFFE5F0EB)
val OnPrimaryContainerLight = Color(0xFF173A2E)

val CoralSecondaryLight = Color(0xFFC85A3A)
val OnSecondaryLight = Color(0xFFFFFFFF)
val CoralSecondaryContainerLight = Color(0xFFFDECE6)
val OnSecondaryContainerLight = Color(0xFF7A2E17)

val AmberTertiaryLight = Color(0xFFB4690E)
val OnTertiaryLight = Color(0xFFFFFFFF)
val AmberTertiaryContainerLight = Color(0xFFFEF3DC)
val OnTertiaryContainerLight = Color(0xFF6E3E05)

val WarmBackgroundLight = Color(0xFFFAF8F5)
val OnBackgroundLight = Color(0xFF1C2421)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF1C2421)
val SurfaceVariantLight = Color(0xFFEFF4F1)
val OnSurfaceVariantLight = Color(0xFF4B5B55)
val OutlineVariantLight = Color(0xFFDCE5E0)

val ErrorLight = Color(0xFFBA3B3B)
val ErrorContainerLight = Color(0xFFFDECEC)
val OnErrorContainerLight = Color(0xFF6E1B1B)

// Dark Palette — Cohesive low-glare dark surfaces with high legibility
val SagePrimaryDark = Color(0xFF7CC4A9)
val OnPrimaryDark = Color(0xFF0E2B21)
val SagePrimaryContainerDark = Color(0xFF214A3C)
val OnPrimaryContainerDark = Color(0xFFD6EFE5)

val CoralSecondaryDark = Color(0xFFF29A7E)
val OnSecondaryDark = Color(0xFF3B160B)
val CoralSecondaryContainerDark = Color(0xFF4E261A)
val OnSecondaryContainerDark = Color(0xFFFFDAD0)

val AmberTertiaryDark = Color(0xFFF0B967)
val OnTertiaryDark = Color(0xFF382304)
val AmberTertiaryContainerDark = Color(0xFF4A3310)
val OnTertiaryContainerDark = Color(0xFFFCE4BA)

val WarmBackgroundDark = Color(0xFF121816)
val OnBackgroundDark = Color(0xFFE8EFEA)
val SurfaceDark = Color(0xFF1A221F)
val OnSurfaceDark = Color(0xFFE8EFEA)
val SurfaceVariantDark = Color(0xFF232E2A)
val OnSurfaceVariantDark = Color(0xFFA3B4AD)
val OutlineVariantDark = Color(0xFF2C3A35)

val ErrorDark = Color(0xFFF28B82)
val ErrorContainerDark = Color(0xFF5C1E1E)
val OnErrorContainerDark = Color(0xFFFFDAD6)

@Immutable
data class PetCareExtendedColors(
    val dogContainer: Color,
    val onDogContainer: Color,
    val catContainer: Color,
    val onCatContainer: Color,
    val birdContainer: Color,
    val onBirdContainer: Color,
    val otherPetContainer: Color,
    val onOtherPetContainer: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val drawerContainer: Color,
    val onDrawerContainer: Color,
    val drawerActivePill: Color
)

val LightExtendedColors = PetCareExtendedColors(
    dogContainer = Color(0xFFE5F0EB),
    onDogContainer = Color(0xFF215241),
    catContainer = Color(0xFFFDECE6),
    onCatContainer = Color(0xFF8C3B22),
    birdContainer = Color(0xFFFEF3DC),
    onBirdContainer = Color(0xFF7D4908),
    otherPetContainer = Color(0xFFEAF0F6),
    onOtherPetContainer = Color(0xFF2C4A66),
    shimmerBase = Color(0xFFE7ECE9),
    shimmerHighlight = Color(0xFFF4F7F5),
    drawerContainer = Color(0xF2265847),
    onDrawerContainer = Color(0xFFFFFFFF),
    drawerActivePill = Color(0x2EFFFFFF)
)

val DarkExtendedColors = PetCareExtendedColors(
    dogContainer = Color(0xFF214A3C),
    onDogContainer = Color(0xFFBCE6D5),
    catContainer = Color(0xFF4E261A),
    onCatContainer = Color(0xFFFFC8B8),
    birdContainer = Color(0xFF4A3310),
    onBirdContainer = Color(0xFFF9D89C),
    otherPetContainer = Color(0xFF223647),
    onOtherPetContainer = Color(0xFFBED8EE),
    shimmerBase = Color(0xFF212B27),
    shimmerHighlight = Color(0xFF2D3A35),
    drawerContainer = Color(0xF519362C),
    onDrawerContainer = Color(0xFFE8EFEA),
    drawerActivePill = Color(0x267CC4A9)
)

val LocalPetCareExtendedColors = staticCompositionLocalOf { LightExtendedColors }
