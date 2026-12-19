package cn.songxukeji.glass.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asComposeShader
import com.kyant.backdrop.isRuntimeShaderSupported

/**
 * 海盐玻璃覆盖层：一个 shader 内完成体积染色（Oklab 混合）、沙蚀颗粒、粉笔感边缘亮光、
 * 底部透射光与受光方向。写法取 AGSL / SkSL 公共子集，Android 13+ 与桌面 Skiko 共用同一份源码。
 *
 * 调色板的 sRGB -> Oklab 与 Oklab -> linear 在 CPU 端预计算并由 [SeaGlassDrawCache] 缓存，
 * shader 内只做 Oklab 线性混合与一次 linear -> sRGB 输出，避免逐像素多次 pow。
 */
internal const val SeaGlassSurfaceShaderString: String = """
uniform float2 size;
uniform float4 cornerRadii;
uniform float3 tintLab;
uniform float3 tintDeepLab;
uniform float4 rimColor;
uniform float tintDensity;
uniform float coarseness;
uniform float rimGlow;
uniform float thickness;
uniform float bulge;
uniform float transmission;
uniform float lightDegrees;
uniform float tumbled;

float radiusAt(float2 centeredCoord, float4 radii) {
    if (centeredCoord.x >= 0.0) {
        if (centeredCoord.y <= 0.0) return radii.y;
        else return radii.z;
    } else {
        if (centeredCoord.y <= 0.0) return radii.x;
        else return radii.w;
    }
}

float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    float outside = length(max(cornerCoord, 0.0)) - radius;
    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);
    return outside + inside;
}

float linearToSrgb(float c) {
    float v = max(c, 0.0);
    if (v <= 0.0031308) return v * 12.92;
    return 1.055 * pow(v, 1.0 / 2.4) - 0.055;
}

float3 oklabToLinear(float3 lab) {
    float l_ = lab.x + 0.3963377774 * lab.y + 0.2158037573 * lab.z;
    float m_ = lab.x - 0.1055613458 * lab.y - 0.0638541728 * lab.z;
    float s_ = lab.x - 0.0894841775 * lab.y - 1.2914855480 * lab.z;
    float l = l_ * l_ * l_;
    float m = m_ * m_ * m_;
    float s = s_ * s_ * s_;
    return float3(
        4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
        -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
        -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    );
}

float3 oklabToSrgb(float3 lab) {
    float3 linear = oklabToLinear(lab);
    return clamp(float3(linearToSrgb(linear.r), linearToSrgb(linear.g), linearToSrgb(linear.b)), 0.0, 1.0);
}

float hash21(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float grainAt(float2 coord) {
    float n1 = hash21(floor(coord / 1.6));
    float n2 = hash21(floor(coord / 3.2) + 17.0);
    float n3 = hash21(floor(coord / 6.4) + 31.0);
    return 0.55 * n1 + 0.30 * n2 + 0.15 * n3;
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - halfSize;
    float radius = radiusAt(p, cornerRadii);
    float sd = sdRoundedRect(p, halfSize, radius);

    float bevel = clamp(min(size.x, size.y) * 0.22, 6.0, 48.0);
    float sdEdge = clamp(1.0 + sd / bevel, 0.0, 1.0);
    float tumbledMode = clamp(tumbled, 0.0, 1.0);
    // Tumbled outlines are clipped to a wobbling path, so the rounded-rect SDF edge lies:
    // use a uniform body profile and let the Compose rim stroke trace the wobbly contour.
    float edge = mix(sdEdge, 1.0, tumbledMode);

    float density = clamp(tintDensity, 0.0, 1.0);
    float coarse = clamp(coarseness, 0.0, 1.0);
    float glow = clamp(rimGlow, 0.0, 1.0);
    float thickScale = clamp(thickness, 0.0, 14.0) / 6.0;
    float centerThickness = 0.30 + 0.25 * clamp(bulge, 0.0, 1.0);
    float thicknessProfile = mix(centerThickness, 1.0, edge * edge) * thickScale;

    float coverage = 1.0 - clamp(exp(-2.2 * density * thicknessProfile), 0.0, 1.0);
    float deepMix = clamp(density * thicknessProfile * 1.35, 0.0, 1.0);
    float3 rgb = oklabToSrgb(mix(tintLab, tintDeepLab, deepMix));

    float grain = grainAt(coord) - 0.5;
    rgb = rgb + float3(1.0) * (grain * 0.16 * coarse * (0.5 + 0.5 * edge));
    rgb = clamp(rgb, 0.0, 1.0);

    float angle = lightDegrees * 0.01745329252;
    float2 lightDir = float2(sin(angle), -cos(angle));
    float2 q = float2(p.x / max(halfSize.x, 1.0), p.y / max(halfSize.y, 1.0));
    float2 outward = normalize(q + float2(0.0001, 0.0001));
    float facing = clamp(0.5 + 0.5 * dot(outward, lightDir), 0.0, 1.0);

    float rim = smoothstep(0.62, 1.0, sdEdge) * glow * (0.45 + 0.55 * facing) * (1.0 - tumbledMode);
    rgb = mix(rgb, rimColor.rgb, rim);

    float trans = clamp(transmission, 0.0, 1.0);
    float bottomBand = smoothstep(0.50, 1.0, coord.y / max(size.y, 1.0));
    float bottomEdge = mix(smoothstep(0.45, 1.0, sdEdge), 1.0, tumbledMode);
    float bottom = bottomBand * bottomEdge * trans;
    rgb = mix(rgb, rimColor.rgb, bottom * 0.55);

    float alpha = clamp(coverage + rim * 0.25 + bottom * 0.22, 0.0, 1.0);
    return half4(rgb * alpha, alpha);
}
"""

@Composable
internal fun rememberSeaGlassSurfaceShader(): RuntimeShader? {
    return remember {
        if (isRuntimeShaderSupported()) RuntimeShader(SeaGlassSurfaceShaderString) else null
    }
}

/**
 * 每块玻璃持有一个缓存：避免 draw 回调里每帧分配 Path / FloatArray，
 * 同时缓存调色板的 Oklab 转换结果。
 */
internal class SeaGlassDrawCache {
    val cornerRadii = FloatArray(4)
    val tintLab = FloatArray(3)
    val tintDeepLab = FloatArray(3)

    private val path = Path()
    private var cachedShape: Shape? = null
    private var cachedSize: Size = Size.Unspecified
    private var cachedDirection: LayoutDirection? = null
    private var cachedDensity = -1f
    private var cachedPalette: GlassPalette? = null

    fun pathFor(
        shape: Shape,
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path {
        if (cachedShape != shape ||
            cachedSize != size ||
            cachedDirection != layoutDirection ||
            cachedDensity != density.density
        ) {
            fillCornerRadii(shape, size, layoutDirection, density, cornerRadii)
            path.reset()
            path.addOutline(shape.createOutline(size, layoutDirection, density))
            cachedShape = shape
            cachedSize = size
            cachedDirection = layoutDirection
            cachedDensity = density.density
        }
        return path
    }

    fun updatePalette(palette: GlassPalette) {
        if (cachedPalette == palette) return
        cachedPalette = palette
        val tint = OklabMath.rgbToOklab(palette.tint)
        tintLab[0] = tint.l
        tintLab[1] = tint.a
        tintLab[2] = tint.b
        val deep = OklabMath.rgbToOklab(palette.tintDeep)
        tintDeepLab[0] = deep.l
        tintDeepLab[1] = deep.a
        tintDeepLab[2] = deep.b
    }
}

internal fun DrawScope.drawSeaGlassSurface(
    shader: RuntimeShader,
    style: GlassStyle,
    palette: GlassPalette,
    shape: Shape,
    cache: SeaGlassDrawCache,
) {
    cache.updatePalette(palette)
    val path = cache.pathFor(shape, size, layoutDirection, this)

    shader.setFloatUniform("size", size.width, size.height)
    shader.setFloatUniform("cornerRadii", cache.cornerRadii)
    shader.setFloatUniform("tintLab", cache.tintLab[0], cache.tintLab[1], cache.tintLab[2])
    shader.setFloatUniform("tintDeepLab", cache.tintDeepLab[0], cache.tintDeepLab[1], cache.tintDeepLab[2])
    shader.setFloatUniform(
        "rimColor",
        palette.rim.red,
        palette.rim.green,
        palette.rim.blue,
        1f,
    )
    shader.setFloatUniform("tintDensity", style.tintDensity.coerceIn(0f, 1f))
    shader.setFloatUniform("coarseness", style.coarseness.coerceIn(0f, 1f))
    shader.setFloatUniform("rimGlow", style.rimGlow.coerceIn(0f, 1f))
    shader.setFloatUniform("thickness", style.thickness.value.coerceIn(0f, 14f))
    shader.setFloatUniform("bulge", style.bulge.coerceIn(0f, 1f))
    shader.setFloatUniform("transmission", style.transmission.coerceIn(0f, 1f))
    shader.setFloatUniform("lightDegrees", style.lightDegrees)
    shader.setFloatUniform("tumbled", if (shape is TumbledShape) 1f else 0f)

    clipPath(path) {
        drawRect(brush = ShaderBrush(shader.asComposeShader()))
    }
    // Tideglass / sea-glass 规范：静止的细亮边（随 shape 轮廓，不随指针移动）。
    val rimAlpha = style.rimGlow.coerceIn(0f, 1f)
    if (rimAlpha > 0f) {
        drawPath(
            path = path,
            color = palette.rim.copy(alpha = 0.55f * rimAlpha),
            style = Stroke(width = (1.1f + 0.3f * style.coarseness.coerceIn(0f, 1f)) * density),
        )
    }
}
