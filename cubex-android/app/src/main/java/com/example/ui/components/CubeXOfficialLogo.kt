package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R

/**
 * Displays the official CubeX AI crystal logo exactly as supplied — preserving
 * the C emblem and blue, cyan, and violet crystal appearance with zero alterations.
 */
@Composable
fun CubeXOfficialLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 0.dp,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cubex_official_logo)
    } else {
        null
    }
    val shapeMod = if (cornerRadius > 0.dp) {
        Modifier.clip(RoundedCornerShape(cornerRadius))
    } else {
        Modifier
    }

    AsyncImage(
        model = R.drawable.img_cubex_official_logo,
        contentDescription = stringResource(R.string.cd_official_logo),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .then(shapeMod),
    )
}
