package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.util.QrCodeGenerator

@Composable
fun QrCodeCard(
    content: String,
    caption: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 188.dp
) {
    val bitmap = remember(content) {
        QrCodeGenerator.generateQrBitmap(content = content, sizePx = 512)
    }

    if (bitmap != null) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PorcelainCard,
            border = BorderStroke(1.5.dp, PorcelainBorder),
            tonalElevation = 2.dp,
            modifier = modifier.testTag("qr_code_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PorcelainCard,
                    border = BorderStroke(1.dp, PorcelainBorder)
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "رمز QR لمشاركة التحدي",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(qrSize)
                            .padding(8.dp)
                    )
                }

                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Text(
            text = "تعذر توليد رمز QR",
            style = MaterialTheme.typography.bodyMedium,
            color = InkDark
        )
    }
}
