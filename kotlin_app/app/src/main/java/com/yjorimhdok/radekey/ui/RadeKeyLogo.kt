package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yjorimhdok.radekey.R

/**
 * 1:1 port of src/components/RadeKeyLogo.tsx using the generated RadeKey app logo asset.
 */
@Composable
fun RadeKeyLogo(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_radekey_logo),
        contentDescription = "Biểu tượng ứng dụng RadeKey",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
    )
}
