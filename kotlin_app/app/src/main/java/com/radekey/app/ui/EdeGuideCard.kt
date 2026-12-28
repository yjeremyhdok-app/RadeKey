package com.radekey.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radekey.app.model.EDE_RULES_LIST
import com.radekey.app.theme.OffsetPoppy

/**
 * 1:1 port of src/components/EdeGuideCard.tsx
 */
@Composable
fun EdeGuideCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
            .background(OffsetPoppy.Colors.card)
            .padding(OffsetPoppy.Spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Hướng dẫn gõ tiếng Êđê",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = OffsetPoppy.Colors.ink
            )
            Text(
                text = "12 quy tắc",
                fontSize = 12.sp,
                color = OffsetPoppy.Colors.secondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EDE_RULES_LIST.chunked(2).forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEachIndexed { colIdx, rule ->
                        val idx = rowIdx * 2 + colIdx
                        val dot = when (idx % 3) {
                            0 -> OffsetPoppy.Colors.cyan
                            1 -> OffsetPoppy.Colors.magenta
                            else -> OffsetPoppy.Colors.yellow
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(OffsetPoppy.Colors.canvas)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dot)
                                )
                                Text(
                                    text = rule.combo,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OffsetPoppy.Colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${rule.lower}/${rule.upper}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Bấm đúp hoặc thêm X/W ngay sau chữ cái để ghép dấu. Bấm lặp lại lần nữa để hoàn tác về ký tự gốc.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = OffsetPoppy.Colors.secondary
        )
    }
}
