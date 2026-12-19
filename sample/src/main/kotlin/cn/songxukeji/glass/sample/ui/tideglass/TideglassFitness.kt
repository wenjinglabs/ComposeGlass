package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.glassBackdrop

@Composable
fun TideglassFitness(backdrop: GlassBackdrop, onBack: () -> Unit) {
    val brand = TideglassBrand.Kelly
    val ink = brand.ink
    val cardStyle = tideCardStyle(cornerRadius = 28.dp)
    var range by remember { mutableIntStateOf(0) }
    var dockIndex by remember { mutableIntStateOf(0) }
    val kmValues = listOf("15.3", "61.8", "214")
    val goalTexts = listOf(
        "9.7 km to your 25 km goal",
        "38.2 km to your 100 km goal",
        "On pace for 1,040 km",
    )

    Box(Modifier.fillMaxSize()) {
        TideglassBackground(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop(backdrop),
            brand = brand,
            pattern = TideglassPattern.Contour,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 122.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // App bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TideCircleButton(backdrop, brand, TideGlyph.Back, size = 40.dp, onClick = onBack)
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(brand.rimA, brand.tint))),
                )
                Text("Tern", color = ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TideCircleButton(backdrop, brand, TideGlyph.Calendar, size = 40.dp)
                TideAvatar("RA", brand, size = 40.dp, ring = true)
            }

            Text(
                "Good run, Rae",
                color = ink,
                fontSize = 27.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp,
                modifier = Modifier.padding(start = 4.dp),
            )

            // Week / distance card
            TideCard(backdrop, brand, modifier = Modifier.fillMaxWidth(), style = cardStyle, padding = PaddingValues(18.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("This week", color = brand.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                kmValues[range],
                                color = ink,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-1.4).sp,
                            )
                            Text(
                                "km",
                                color = brand.inkSoft,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 5.dp, bottom = 6.dp),
                            )
                        }
                    }
                    TideSegmented(
                        options = listOf("Week", "Month", "Year"),
                        selectedIndex = range,
                        onSelect = { range = it },
                        backdrop = backdrop,
                        brand = brand,
                        modifier = Modifier.width(168.dp),
                        height = 36.dp,
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Bars
                val days = listOf("M", "T", "W", "T", "F", "S", "S")
                val heights = listOf(0.56f, 0.68f, 0.08f, 0.90f, 0.08f, 0.08f, 0.08f)
                val lightBar = lerp(Color.White, brand.tint, 0.42f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    days.forEachIndexed { index, day ->
                        val isToday = index == 3
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier.height(88.dp),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    Modifier
                                        .width(24.dp)
                                        .fillMaxHeight(heights[index])
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isToday) brand.deep else lightBar),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                day,
                                color = if (isToday) ink else brand.inkSoft,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(goalTexts[range], color = brand.inkSoft, fontSize = 13.sp)
                    Text("3 runs", color = brand.inkSoft, fontSize = 13.sp)
                }
            }

            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile("1", "h 22", "m", "Time", TideGlyph.Timer, backdrop, brand, Modifier.weight(1f))
                StatTile("5:21", "", "/km", "Avg pace", TideGlyph.Flame, backdrop, brand, Modifier.weight(1f))
                StatTile("186", "", "m", "Climb", TideGlyph.Peak, backdrop, brand, Modifier.weight(1f))
            }

            // Map card
            TideCard(
                backdrop,
                brand,
                modifier = Modifier.fillMaxWidth(),
                style = tideCardStyle(cornerRadius = 24.dp, tintDensity = 0.14f, shadowRadius = 14.dp, shadowAlpha = 0.12f),
                padding = PaddingValues(0.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(206.dp)) {
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val land = lerp(Color.White, brand.tint, 0.12f)
                        drawRect(land)

                        // park
                        val park = Path().apply {
                            moveTo(w * 0.52f, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h * 0.44f)
                            cubicTo(w * 0.86f, h * 0.52f, w * 0.70f, h * 0.48f, w * 0.62f, h * 0.36f)
                            cubicTo(w * 0.56f, h * 0.28f, w * 0.54f, h * 0.14f, w * 0.52f, 0f)
                            close()
                        }
                        drawPath(park, lerp(Color.White, brand.tint, 0.30f))

                        // water band
                        val water = Path().apply {
                            moveTo(0f, h * 0.56f)
                            cubicTo(w * 0.14f, h * 0.50f, w * 0.26f, h * 0.58f, w * 0.38f, h * 0.54f)
                            cubicTo(w * 0.50f, h * 0.50f, w * 0.62f, h * 0.36f, w * 0.74f, h * 0.38f)
                            cubicTo(w * 0.86f, h * 0.40f, w * 0.92f, h * 0.44f, w, h * 0.42f)
                            lineTo(w, h * 0.58f)
                            cubicTo(w * 0.90f, h * 0.62f, w * 0.84f, h * 0.58f, w * 0.74f, h * 0.56f)
                            cubicTo(w * 0.62f, h * 0.54f, w * 0.46f, h * 0.78f, w * 0.32f, h * 0.80f)
                            cubicTo(w * 0.20f, h * 0.82f, w * 0.10f, h * 0.72f, 0f, h * 0.74f)
                            close()
                        }
                        drawPath(water, lerp(Color.White, brand.rimA, 0.60f))

                        // streets
                        val street = brand.ink.copy(alpha = 0.10f)
                        val streetStroke = 5.dp.toPx()
                        drawLine(street, Offset(w * 0.12f, 0f), Offset(w * 0.20f, h), strokeWidth = streetStroke)
                        drawLine(street, Offset(w * 0.66f, 0f), Offset(w * 0.72f, h), strokeWidth = streetStroke)
                        drawLine(street, Offset(0f, h * 0.22f), Offset(w, h * 0.30f), strokeWidth = streetStroke)
                        drawLine(street, Offset(0f, h * 0.60f), Offset(w, h * 0.54f), strokeWidth = streetStroke)

                        // route
                        val route = Path().apply {
                            moveTo(w * 0.20f, h * 0.50f)
                            cubicTo(w * 0.27f, h * 0.45f, w * 0.35f, h * 0.52f, w * 0.43f, h * 0.48f)
                            cubicTo(w * 0.51f, h * 0.44f, w * 0.58f, h * 0.30f, w * 0.70f, h * 0.29f)
                            cubicTo(w * 0.80f, h * 0.28f, w * 0.86f, h * 0.38f, w * 0.88f, h * 0.48f)
                            cubicTo(w * 0.82f, h * 0.58f, w * 0.70f, h * 0.56f, w * 0.62f, h * 0.58f)
                            cubicTo(w * 0.54f, h * 0.60f, w * 0.48f, h * 0.68f, w * 0.40f, h * 0.74f)
                            cubicTo(w * 0.32f, h * 0.80f, w * 0.22f, h * 0.78f, w * 0.18f, h * 0.66f)
                            cubicTo(w * 0.16f, h * 0.60f, w * 0.18f, h * 0.56f, w * 0.20f, h * 0.50f)
                        }
                        drawPath(route, Color.White, style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round))
                        drawPath(route, brand.deep, style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round))
                        drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(w * 0.20f, h * 0.50f))
                        drawCircle(brand.deep, radius = 5.5.dp.toPx(), center = Offset(w * 0.20f, h * 0.50f))
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Riverside loop", color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("6.2 km · 31:04", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Next run note
            TideCard(backdrop, brand, modifier = Modifier.fillMaxWidth(), style = cardStyle) {
                Text("Saturday: long run", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "10 km at an easy pace. Slow enough that you could hold a conversation.",
                    color = brand.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        // Bottom dock + start orb
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TideDock(
                backdrop = backdrop,
                brand = brand,
                items = listOf(
                    TideDockItem("Today", TideGlyph.Chart),
                    TideDockItem("Plan", TideGlyph.Calendar, badge = "1"),
                    TideDockItem("Routes", TideGlyph.Route),
                    TideDockItem("You", TideGlyph.User),
                ),
                selectedIndex = dockIndex,
                onSelect = { dockIndex = it },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            TideCircleButton(backdrop, brand, TideGlyph.Play, size = 56.dp, deep = true, onClick = {})
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    mid: String,
    unit: String,
    label: String,
    glyph: TideGlyph,
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
) {
    TideCard(
        backdrop = backdrop,
        brand = brand,
        modifier = modifier,
        style = tideCardStyle(cornerRadius = 22.dp, tintDensity = 0.16f, shadowRadius = 12.dp, shadowAlpha = 0.10f),
        padding = PaddingValues(horizontal = 12.dp, vertical = 13.dp),
    ) {
        TideIcon(glyph, brand.deep, 20.dp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = brand.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp)
            if (mid.isNotEmpty()) {
                Text(
                    mid,
                    color = brand.ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 3.dp),
                )
            }
            Text(
                unit,
                color = brand.ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(label, color = brand.inkSoft, fontSize = 12.sp)
    }
}
