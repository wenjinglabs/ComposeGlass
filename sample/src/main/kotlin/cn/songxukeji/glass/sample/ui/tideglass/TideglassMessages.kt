package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.seaGlass

@Composable
fun TideglassMessages(backdrop: GlassBackdrop, onBack: () -> Unit) {
    val brand = TideglassBrand.Lavender
    val ink = brand.ink
    val incomingShape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
    val outgoingShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 6.dp, bottomStart = 20.dp)

    Box(Modifier.fillMaxSize()) {
        TideglassBackground(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop(backdrop),
            brand = brand,
            pattern = TideglassPattern.Fish,
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // App bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TideCircleButton(backdrop, brand, TideGlyph.Back, size = 40.dp, onClick = onBack)
                Box(Modifier.width(68.dp).height(30.dp)) {
                    listOf(
                        "I" to brand.rimB,
                        "T" to brand.rimC,
                        "S" to brand.rimA,
                    ).forEachIndexed { index, (letter, color) ->
                        Box(
                            modifier = Modifier
                                .padding(start = (index * 19).dp)
                                .size(27.dp)
                                .clip(CircleShape)
                                .background(color),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(letter, color = ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("Saturday hike", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ines, Theo, Sam, you", color = brand.inkSoft, fontSize = 11.sp)
                }
                TideCircleButton(backdrop, brand, TideGlyph.More, size = 40.dp)
            }

            // Chat log
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    TideChip("Today", backdrop, brand, tintDensity = 0.16f)
                }

                MessageRow("IN", brand.rimB) {
                    InBubble(backdrop, brand, incomingShape) {
                        Sender("Ines", brand)
                        Text(
                            "Forecast says clear skies Saturday. Are we still doing the ridge trail?",
                            color = ink,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        )
                        Meta("9:12 AM", brand)
                    }
                }

                MessageRow("TH", brand.rimC) {
                    InBubble(backdrop, brand, incomingShape) {
                        Sender("Theo", brand)
                        Text(
                            "I'm in. Can someone drive? My car's in the shop until Monday.",
                            color = ink,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        )
                        Meta("9:14 AM", brand)
                    }
                }

                OutBubble(backdrop, brand, outgoingShape, "I'll drive. Pick-ups at 7:30?", "9:20 AM")
                OutBubble(backdrop, brand, outgoingShape, "There's one seat left if Sam wants it", "9:20 AM")

                Spacer(Modifier.height(2.dp))
                MessageRow("IN", brand.rimB) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PhotoBubble(backdrop, brand)
                        InBubble(backdrop, brand, incomingShape) {
                            Text(
                                "Worth the early start. Clouds come in after noon.",
                                color = ink,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                            )
                            Meta("9:31 AM", brand)
                        }
                        TideChip("🔥 2", backdrop, brand, tintDensity = 0.30f, modifier = Modifier.padding(start = 2.dp))
                    }
                }

                MessageRow("SA", brand.rimA) {
                    InBubble(backdrop, brand, incomingShape) {
                        Sender("Sam", brand)
                        Text(
                            "Yes to the seat! I'll bring coffee for the car.",
                            color = ink,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        )
                        Meta("9:34 AM", brand)
                    }
                }

                OutBubble(backdrop, brand, outgoingShape, "Deal. I'll text when I'm outside.", "9:36 AM")
                Spacer(Modifier.height(4.dp))
            }

            // Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val composerStyle = tideCardStyle(
                    cornerRadius = 28.dp,
                    tintDensity = 0.14f,
                    shadowRadius = 16.dp,
                    shadowAlpha = 0.14f,
                ).copy(frostRadius = 24.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .seaGlass(
                            backdrop = backdrop,
                            style = composerStyle,
                            palette = brand.cardPalette,
                            shape = RoundedCornerShape(28.dp),
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TideIcon(TideGlyph.Plus, ink, 20.dp)
                    Text(
                        "Message",
                        color = brand.inkFaint,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TideIcon(TideGlyph.Smile, ink.copy(alpha = 0.8f), 22.dp)
                }
                TideCircleButton(backdrop, brand, TideGlyph.Mic, size = 54.dp, deep = true)
            }
        }
    }
}

@Composable
private fun MessageRow(
    avatar: String,
    avatarColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(avatarColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(avatar, color = Color(0xFF221A38), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            content = content,
        )
    }
}

@Composable
private fun InBubble(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    shape: RoundedCornerShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = tideCardStyle(
        cornerRadius = 20.dp,
        tintDensity = 0.10f,
        shadowRadius = 12.dp,
        shadowAlpha = 0.10f,
    ).copy(frostRadius = 20.dp)
    TideCard(
        backdrop = backdrop,
        brand = brand,
        style = style,
        shape = shape,
        padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        content = content,
    )
}

@Composable
private fun OutBubble(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    shape: RoundedCornerShape,
    text: String,
    time: String,
) {
    val style = tideCardStyle(
        cornerRadius = 20.dp,
        tintDensity = 0.38f,
        shadowRadius = 12.dp,
        shadowAlpha = 0.10f,
    ).copy(frostRadius = 20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 56.dp),
        horizontalAlignment = Alignment.End,
    ) {
        TideCard(
            backdrop = backdrop,
            brand = brand,
            style = style,
            shape = shape,
            padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(text, color = brand.ink, fontSize = 15.sp, lineHeight = 21.sp)
            Text(
                time,
                color = brand.inkFaint,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun Sender(name: String, brand: TideglassBrand) {
    Text(name, color = brand.deep, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun ColumnScope.Meta(time: String, brand: TideglassBrand) {
    Text(
        time,
        color = brand.inkFaint,
        fontSize = 11.sp,
        modifier = Modifier
            .align(Alignment.End)
            .padding(top = 2.dp),
    )
}

@Composable
private fun PhotoBubble(backdrop: GlassBackdrop, brand: TideglassBrand) {
    val style = tideCardStyle(
        cornerRadius = 20.dp,
        tintDensity = 0.12f,
        shadowRadius = 14.dp,
        shadowAlpha = 0.12f,
    ).copy(frostRadius = 18.dp)
    val shape = RoundedCornerShape(20.dp)
    TideCard(
        backdrop = backdrop,
        brand = brand,
        modifier = Modifier.width(238.dp),
        style = style,
        shape = shape,
        padding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(154.dp)
                .clip(shape),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Sky
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFF7C7A5), Color(0xFFEFB9B6), Color(0xFFD9C4E6)),
                        startY = 0f,
                        endY = h,
                    )
                )
                // Sun
                drawCircle(Color(0xFFF9E4BA), radius = w * 0.12f, center = Offset(w * 0.70f, h * 0.28f))
                // Back mountains
                val far = Path().apply {
                    moveTo(0f, h * 0.72f)
                    lineTo(w * 0.22f, h * 0.36f)
                    lineTo(w * 0.34f, h * 0.52f)
                    lineTo(w * 0.52f, h * 0.20f)
                    lineTo(w * 0.72f, h * 0.48f)
                    lineTo(w * 0.84f, h * 0.34f)
                    lineTo(w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(far, Color(0xFF8C82B6))
                // Snow cap
                val snow = Path().apply {
                    moveTo(w * 0.52f, h * 0.20f)
                    lineTo(w * 0.58f, h * 0.31f)
                    lineTo(w * 0.53f, h * 0.29f)
                    lineTo(w * 0.49f, h * 0.33f)
                    lineTo(w * 0.46f, h * 0.29f)
                    close()
                }
                drawPath(snow, Color(0xFFEDE8F6))
                // Front mountains
                val near = Path().apply {
                    moveTo(0f, h * 0.80f)
                    lineTo(w * 0.18f, h * 0.56f)
                    lineTo(w * 0.36f, h * 0.74f)
                    lineTo(w * 0.58f, h * 0.50f)
                    lineTo(w * 0.78f, h * 0.72f)
                    lineTo(w * 0.92f, h * 0.60f)
                    lineTo(w, h * 0.72f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(near, Color(0xFF565083))
                // Water
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFB4AFDA), Color(0xFFDDD8F2)),
                        startY = h * 0.74f,
                        endY = h,
                    ),
                    topLeft = Offset(0f, h * 0.74f),
                    size = Size(w, h * 0.26f),
                )
                // Trees
                listOf(0.18f to 0.86f, 0.25f to 0.82f, 0.80f to 0.86f, 0.86f to 0.83f).forEach { (x, top) ->
                    val tree = Path().apply {
                        moveTo(w * x, h * top)
                        lineTo(w * (x + 0.045f), h * 0.92f)
                        lineTo(w * (x - 0.045f), h * 0.92f)
                        close()
                    }
                    drawPath(tree, Color(0xFF3F3A67))
                }
                // Water reflections
                drawLine(
                    Color.White.copy(alpha = 0.55f),
                    Offset(w * 0.42f, h * 0.80f),
                    Offset(w * 0.58f, h * 0.80f),
                    strokeWidth = 2.5f,
                )
                drawLine(
                    Color.White.copy(alpha = 0.4f),
                    Offset(w * 0.46f, h * 0.86f),
                    Offset(w * 0.62f, h * 0.86f),
                    strokeWidth = 2.5f,
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.78f)),
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("The lake at the top, last June", color = brand.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("9:31 AM", color = brand.inkFaint, fontSize = 10.sp)
            }
        }
    }
}
