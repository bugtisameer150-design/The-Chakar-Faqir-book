package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val UrduNastaliqFont = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

val UrduNaskhFont = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

val UrduTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = UrduNastaliqFont,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 68.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = UrduNastaliqFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 52.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = UrduNastaliqFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 44.sp
    ),
    titleLarge = TextStyle(
        fontFamily = UrduNastaliqFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 40.sp
    ),
    titleMedium = TextStyle(
        fontFamily = UrduNaskhFont,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 30.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = UrduNastaliqFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 38.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = UrduNaskhFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp
    ),
    labelLarge = TextStyle(
        fontFamily = UrduNaskhFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelMedium = TextStyle(
        fontFamily = UrduNaskhFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )
)
