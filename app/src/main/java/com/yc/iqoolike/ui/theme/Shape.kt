package com.yc.iqoolike.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object AppRadii {
    val Badge = 6.dp
    val Control = 10.dp
    val Card = 14.dp
    val HeroCard = 20.dp
    val Sheet = 24.dp
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(AppRadii.Badge),
    small = RoundedCornerShape(AppRadii.Control),
    medium = RoundedCornerShape(AppRadii.Card),
    large = RoundedCornerShape(AppRadii.HeroCard),
    extraLarge = RoundedCornerShape(AppRadii.Sheet)
)
