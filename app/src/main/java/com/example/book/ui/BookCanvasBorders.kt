package com.example.book.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.book.BookContent
import com.example.book.toUrduDigits
import com.example.ui.theme.LocalBookPalette
import com.example.ui.theme.UrduNaskhFont

@Composable
fun BookPageFrame(
    pageNumber: Int,
    totalPages: Int,
    runningHeader: String,
    showRunningHeader: Boolean,
    showCornerOrnaments: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalBookPalette.current
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.pageBackground)
        ) {
            // Printed Urdu Book Hashiya (Double Border & Corner Rosettes)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val outerPad = 8.dp.toPx()
                val innerPad = 14.dp.toPx()
                val goldColor = palette.borderGold.copy(alpha = 0.55f)
                val innerGoldColor = palette.borderGold.copy(alpha = 0.30f)

                drawRect(
                    color = goldColor,
                    topLeft = Offset(outerPad, outerPad),
                    size = Size(size.width - outerPad * 2, size.height - outerPad * 2),
                    style = Stroke(width = 1.4.dp.toPx())
                )

                drawRect(
                    color = innerGoldColor,
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
                    style = Stroke(width = 0.8.dp.toPx())
                )

                if (showCornerOrnaments) {
                    val cornerOffset = innerPad + 8.dp.toPx()
                    val diamondRadius = 5.dp.toPx()
                    drawCornerDiamond(Offset(cornerOffset, cornerOffset), diamondRadius, goldColor)
                    drawCornerDiamond(Offset(size.width - cornerOffset, cornerOffset), diamondRadius, goldColor)
                    drawCornerDiamond(Offset(cornerOffset, size.height - cornerOffset), diamondRadius, goldColor)
                    drawCornerDiamond(Offset(size.width - cornerOffset, size.height - cornerOffset), diamondRadius, goldColor)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                if (showRunningHeader) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = runningHeader,
                            fontFamily = UrduNaskhFont,
                            fontSize = 11.sp,
                            color = palette.secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = BookContent.BOOK_TITLE,
                            fontFamily = UrduNaskhFont,
                            fontSize = 11.sp,
                            color = palette.secondaryInk.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(
                        thickness = 0.7.dp,
                        color = palette.borderGold.copy(alpha = 0.35f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    content = content
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = palette.borderGold.copy(alpha = 0.28f)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "— ${pageNumber.toUrduDigits()} —",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = UrduNaskhFont,
                    color = palette.secondaryInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun OrnamentalDivider(
    modifier: Modifier = Modifier
) {
    val palette = LocalBookPalette.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val centerY = size.height / 2f
        val centerX = size.width / 2f
        val lineColor = palette.borderGold.copy(alpha = 0.65f)
        val accentColor = palette.accent

        // Left & Right tapering lines
        drawLine(
            color = lineColor,
            start = Offset(size.width * 0.12f, centerY),
            end = Offset(centerX - 18.dp.toPx(), centerY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = lineColor,
            start = Offset(centerX + 18.dp.toPx(), centerY),
            end = Offset(size.width * 0.88f, centerY),
            strokeWidth = 1.dp.toPx()
        )

        // Center diamond medallion
        val r = 6.dp.toPx()
        val diamond = Path().apply {
            moveTo(centerX, centerY - r)
            lineTo(centerX + r, centerY)
            lineTo(centerX, centerY + r)
            lineTo(centerX - r, centerY)
            close()
        }
        drawPath(path = diamond, color = accentColor)
        drawPath(path = diamond, color = lineColor, style = Stroke(width = 1.dp.toPx()))

        // Flanking dots
        drawCircle(color = lineColor, radius = 2.dp.toPx(), center = Offset(centerX - 12.dp.toPx(), centerY))
        drawCircle(color = lineColor, radius = 2.dp.toPx(), center = Offset(centerX + 12.dp.toPx(), centerY))
    }
}

private fun DrawScope.drawCornerDiamond(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path = path, color = color, style = Stroke(width = 1.1.dp.toPx()))
    drawCircle(color = color, radius = 1.5.dp.toPx(), center = center)
}
