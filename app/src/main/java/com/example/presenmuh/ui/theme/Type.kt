package com.example.presenmuh.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.presenmuh.R

@Composable
fun appTypography(): Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = textDimenResource(R.dimen.text_body_large),
        lineHeight = textDimenResource(R.dimen.text_body_large_line_height),
        letterSpacing = textDimenResource(R.dimen.text_letter_spacing_body)
    )
)
