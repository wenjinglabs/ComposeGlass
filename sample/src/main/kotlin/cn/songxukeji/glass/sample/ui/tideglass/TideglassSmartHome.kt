package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.seaGlass

@Composable
fun TideglassSmartHome(backdrop: GlassBackdrop, onBack: () -> Unit) {
    val brand = TideglassBrand.Amber
    val ink = brand.ink
    val cardStyle = tideCardStyle(cornerRadius = 28.dp)

    var room by remember { mutableIntStateOf(0) }
    var mode by remember { mutableIntStateOf(0) }
    var ceilingOn by remember { mutableStateOf(true) }
    var floorLampOn by remember { mutableStateOf(false) }
    var blindsOpen by remember { mutableStateOf(false) }
    var speakerPlaying by remember { mutableStateOf(true) }

    Box(Modifier.fillMaxSize()) {
        TideglassBackground(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop(backdrop),
            brand = brand,
            pattern = TideglassPattern.Warm,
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
                Text(
                    "Linden House",
                    color = ink,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.weight(1f),
                )
                TideCircleButton(backdrop, brand, TideGlyph.Plus, size = 42.dp)
                TideAvatar("JM", brand, size = 42.dp, ring = true)
            }

            Text(
                "2 lights on · back door unlocked",
                color = brand.inkSoft,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp),
            )

            TideSegmented(
                options = listOf("Living room", "Kitchen", "Bedroom"),
                selectedIndex = room,
                onSelect = { room = it },
                backdrop = backdrop,
                brand = brand,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp,
            )

            // Climate card
            TideCard(backdrop, brand, modifier = Modifier.fillMaxWidth(), style = cardStyle, padding = PaddingValues(18.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("Inside now", color = brand.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "21.5°",
                            color = ink,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-1.8).sp,
                            lineHeight = 60.sp,
                        )
                        Text("Heating to 22°", color = brand.inkSoft, fontSize = 13.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TideCircleButton(backdrop, brand, TideGlyph.Plus, size = 42.dp)
                        TideCircleButton(backdrop, brand, TideGlyph.Minus, size = 42.dp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("Auto", "Heat", "Cool", "Off").forEachIndexed { index, label ->
                        TideChip(
                            text = label,
                            backdrop = backdrop,
                            brand = brand,
                            selected = mode == index,
                            tintDensity = if (mode == index) 0.44f else 0.12f,
                            onClick = { mode = index },
                        )
                    }
                }
            }

            // Lights card
            TideCard(backdrop, brand, modifier = Modifier.fillMaxWidth(), style = cardStyle, padding = PaddingValues(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Ceiling lights", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("70%", color = brand.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TideIcon(TideGlyph.Bulb, brand.inkSoft, 22.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.62f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.70f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(brand.deep, lerp(brand.deep, brand.tint, 0.38f))
                                    )
                                ),
                        )
                    }
                }
            }

            // Devices header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Devices",
                    color = ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.weight(1f),
                )
                Text("Edit", color = brand.deep, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(4.dp))
                TideIcon(TideGlyph.ChevronRight, brand.deep, 15.dp)
            }

            // Device tiles
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DeviceTile(
                    "Ceiling",
                    if (ceilingOn) "On · 70%" else "Off",
                    TideGlyph.Bulb,
                    active = ceilingOn,
                    backdrop = backdrop,
                    brand = brand,
                    modifier = Modifier.weight(1f),
                    onClick = { ceilingOn = !ceilingOn },
                )
                DeviceTile(
                    "Floor lamp",
                    if (floorLampOn) "On" else "Off",
                    TideGlyph.Lamp,
                    active = floorLampOn,
                    backdrop = backdrop,
                    brand = brand,
                    modifier = Modifier.weight(1f),
                    onClick = { floorLampOn = !floorLampOn },
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DeviceTile(
                    "Blinds",
                    if (blindsOpen) "Open" else "Closed",
                    TideGlyph.Blinds,
                    active = blindsOpen,
                    backdrop = backdrop,
                    brand = brand,
                    modifier = Modifier.weight(1f),
                    onClick = { blindsOpen = !blindsOpen },
                )
                DeviceTile(
                    "Speaker",
                    if (speakerPlaying) "Playing" else "Paused",
                    TideGlyph.Speaker,
                    active = speakerPlaying,
                    backdrop = backdrop,
                    brand = brand,
                    modifier = Modifier.weight(1f),
                    onClick = { speakerPlaying = !speakerPlaying },
                )
            }
        }

        // Bottom dock
        TideDockContainer(
            backdrop = backdrop,
            brand = brand,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
        ) {
            TideDockTab("Home", TideGlyph.Home, brand, Modifier.weight(1f), selected = true)
            TideDockTab("Energy", TideGlyph.Bolt, brand, Modifier.weight(1f))
            TideDockTab("Activity", TideGlyph.Bell, brand, Modifier.weight(1f))
            TideDockTab("Settings", TideGlyph.Sliders, brand, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DeviceTile(
    title: String,
    subtitle: String,
    glyph: TideGlyph,
    active: Boolean,
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val style = if (active) {
        tideDeepStyle(cornerRadius = 30.dp, shadowRadius = 12.dp, shadowAlpha = 0.18f)
            .copy(frostRadius = 10.dp)
    } else {
        tideCardStyle(cornerRadius = 30.dp, tintDensity = 0.14f, shadowRadius = 12.dp, shadowAlpha = 0.12f)
    }
    val palette = if (active) brand.deepPalette else brand.cardPalette
    val contentColor = if (active) Color.White else brand.ink
    Row(
        modifier = modifier
            .height(74.dp)
            .glassJellyPress(interaction, intensity = 0.7f)
            .seaGlass(backdrop = backdrop, style = style, palette = palette, shape = RoundedCornerShape(30.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.68f)),
            contentAlignment = Alignment.Center,
        ) {
            TideIcon(glyph, contentColor, 19.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                subtitle,
                color = contentColor.copy(alpha = if (active) 0.86f else 0.64f),
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}
