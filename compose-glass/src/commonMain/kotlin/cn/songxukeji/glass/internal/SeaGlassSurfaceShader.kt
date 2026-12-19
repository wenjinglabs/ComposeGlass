package cn.songxukeji.glass.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asComposeShader
import com.kyant.backdrop.isRuntimeShaderSupported
import org.intellij.lang.annotations.Language

/**
 * 海盐玻璃覆盖层：一个 shader 内完成体积染色（Oklab 混合）、沙蚀颗粒与粉笔感边缘亮光。
 * 写法取 AGSL / SkSL 公共子集，Android 13+ 与桌面 Skiko 共用同一份源码。
 */
@Language("AGSL")
internal const val SeaGlassSurfaceShaderString: String = """
uniform float2 size;
uniform float4 cornerRadii;
uniform float4 tintColor;
uniform float4 tintDeepColor;
uniform float4 rimColor;
uniform float tintDensity;
uniform float coarseness;
uniform float rimGlow;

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

float srgbToLinear(float c) {
    if (c <= 0.04045) return c / 12.92;
    return pow((c + 0.055) / 1.055, 2.4);
}

float linearToSrgb(float c) {
    float v = max(c, 0.0);
    if (v <= 0.0031308) return v * 12.92;
    return 1.055 * pow(v, 1.0 / 2.4) - 0.055;
}

float cbrtSigned(float x) {
    if (x < 0.0) return -pow(-x, 1.0 / 3.0);
    return pow(x, 1.0 / 3.0);
}

float3 linearToOklab(float3 c) {
    float l = 0.4122214708 * c.r + 0.5363325363 * c.g + 0.0514459929 * c.b;
    float m = 0.2119034982 * c.r + 0.6806995451 * c.g + 0.1073969566 * c.b;
    float s = 0.0883024619 * c.r + 0.2817188376 * c.g + 0.6299787005 * c.b;
    float l_ = cbrtSigned(l);
    float m_ = cbrtSigned(m);
    float s_ = cbrtSigned(s);
    return float3(
        0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_,
        1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_,
        0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
    );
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

float3 oklabMix(float3 a, float3 b, float t) {
    float3 linearA = float3(srgbToLinear(a.r), srgbToLinear(a.g), srgbToLinear(a.b));
    float3 linearB = float3(srgbToLinear(b.r), srgbToLinear(b.g), srgbToLinear(b.b));
    float3 mixed = oklabToLinear(mix(linearToOklab(linearA), linearToOklab(linearB), clamp(t, 0.0, 1.0)));
    return clamp(float3(linearToSrgb(mixed.r), linearToSrgb(mixed.g), linearToSrgb(mixed.b)), 0.0, 1.0);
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
    float edge = clamp(1.0 + sd / bevel, 0.0, 1.0);
    float thickness = mix(0.45, 1.0, edge * edge);

    float density = clamp(tintDensity, 0.0, 1.0);
    float coarse = clamp(coarseness, 0.0, 1.0);
    float glow = clamp(rimGlow, 0.0, 1.0);

    float coverage = 1.0 - exp(-2.2 * density * thickness);
    float deepMix = clamp(density * thickness * 1.35, 0.0, 1.0);
    float3 rgb = oklabMix(tintColor.rgb, tintDeepColor.rgb, deepMix);

    float grain = grainAt(coord) - 0.5;
    rgb = rgb + float3(1.0) * (grain * 0.16 * coarse * (0.5 + 0.5 * edge));
    rgb = clamp(rgb, 0.0, 1.0);

    float rim = smoothstep(0.62, 1.0, edge) * glow;
    rgb = mix(rgb, rimColor.rgb, rim);

    float alpha = clamp(coverage + rim * 0.25, 0.0, 1.0);
    return half4(rgb * alpha, alpha);
}
"""

@Composable
internal fun rememberSeaGlassSurfaceShader(): RuntimeShader? {
    return remember {
        if (isRuntimeShaderSupported()) RuntimeShader(SeaGlassSurfaceShaderString) else null
    }
}

internal fun DrawScope.drawSeaGlassSurface(
    shader: RuntimeShader,
    style: GlassStyle,
    palette: GlassPalette,
    shape: Shape,
) {
    shader.setFloatUniform("size", size.width, size.height)
    shader.setFloatUniform(
        "cornerRadii",
        cornerRadiiFor(shape, size, layoutDirection, this),
    )
    shader.setFloatUniform(
        "tintColor",
        palette.tint.red,
        palette.tint.green,
        palette.tint.blue,
        1f,
    )
    shader.setFloatUniform(
        "tintDeepColor",
        palette.tintDeep.red,
        palette.tintDeep.green,
        palette.tintDeep.blue,
        1f,
    )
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

    val path = Path().also { it.addOutline(shape.createOutline(size, layoutDirection, this)) }
    clipPath(path) {
        drawRect(brush = ShaderBrush(shader.asComposeShader()))
    }
}
