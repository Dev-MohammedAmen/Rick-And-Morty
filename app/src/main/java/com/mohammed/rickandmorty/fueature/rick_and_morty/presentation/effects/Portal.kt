package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.mohammed.rickandmorty.ui.theme.PortalDeep
import com.mohammed.rickandmorty.ui.theme.PortalGlow
import com.mohammed.rickandmorty.ui.theme.PortalGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Immutable
data class PortalColors(val deep: Color, val mid: Color, val glow: Color) {
    companion object {
        val Classic = PortalColors(PortalDeep, PortalGreen, PortalGlow)

        /** A portal that leads to the dimension a given colour belongs to. */
        fun from(accent: Color) = PortalColors(
            deep = lerp(accent, Color(0xFF080618), 0.72f),
            mid = accent,
            glow = lerp(accent, Color.White, 0.72f)
        )
    }
}

/** Radius of the liquid itself, as a fraction of the composable's half size. The rest is halo. */
const val PORTAL_BODY = 0.8f

// Swirling liquid: noise is sampled in a space that twists harder towards the centre.
private const val PORTAL_AGSL = """
uniform float2 uSize;
uniform float uTime;
uniform float4 uDeep;
uniform float4 uMid;
uniform float4 uGlow;

// Whole-number arithmetic that stays exact in 32-bit floats. The usual fract() hashes round
// differently from cell to cell on some GPUs, which shows as straight cuts through the swirl.
float wrap(float x) {
    return x - 289.0 * floor((x + 0.5) / 289.0);
}

float hash(float2 p) {
    float x = wrap(p.x);
    x = wrap((x * 34.0 + 1.0) * x) + wrap(p.y);
    return wrap((x * 34.0 + 1.0) * x) / 289.0;
}

float noise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + float2(1.0, 0.0)), f.x),
        mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), f.x),
        f.y
    );
}

float fbm(float2 p) {
    return noise(p) * 0.55 + noise(p * 2.03 + 7.1) * 0.3 + noise(p * 4.1 + 3.7) * 0.15;
}

float2 turn(float2 p, float a) {
    float s = sin(a);
    float c = cos(a);
    return float2(c * p.x - s * p.y, s * p.x + c * p.y);
}

half4 main(float2 coord) {
    float2 uv = (coord - 0.5 * uSize) / (0.5 * min(uSize.x, uSize.y));
    float r = length(uv);
    float2 dir = uv / max(r, 0.001);

    float wobble = noise(dir * 2.4 + float2(uTime * 0.7, -uTime * 0.5)) - 0.5;
    float edge = $PORTAL_BODY + wobble * 0.09;
    float rr = r / edge;

    float twist = 3.4 / (rr + 0.45);
    float2 q = turn(uv, twist - uTime * 0.55);
    float n = fbm(q * 3.2 + float2(0.0, uTime * 0.18));
    float2 d2 = turn(dir, twist * 1.25 - uTime * 0.8);
    float arms = 0.5 + 0.5 * sin(atan(d2.y, d2.x) * 4.0 + n * 5.5);
    float v = smoothstep(0.12, 0.95, n * 0.62 + arms * 0.48);

    half3 col = mix(half3(uDeep.rgb), half3(uMid.rgb), half(smoothstep(0.05, 0.62, v)));
    col = mix(col, half3(uGlow.rgb), half(smoothstep(0.66, 0.98, v) * 0.85));
    col = mix(col, half3(uGlow.rgb), half(exp(-rr * 5.5)));
    float rim = smoothstep(0.80, 0.95, rr) * (1.0 - smoothstep(0.95, 1.02, rr));
    col = mix(col, half3(uGlow.rgb), half(rim * 0.8));

    float body = 1.0 - smoothstep(0.975, 1.0, rr);
    float halo = exp(-max(rr - 1.0, 0.0) * 9.0) * 0.55 * (1.0 - smoothstep(0.78, 1.0, r));
    float alpha = max(body, halo);
    half3 outCol = mix(half3(uMid.rgb), col, half(body));
    return half4(outCol * half(alpha), half(alpha));
}
"""

/** Whether portals are drawn by the GPU shader. Needs Android 13. */
val LocalShaderPortals = staticCompositionLocalOf {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
}

/** A living portal. GPU shader on Android 13+, a layered canvas drawing below that. */
@Composable
fun Portal(
    modifier: Modifier = Modifier,
    colors: PortalColors = PortalColors.Classic
) {
    val time = rememberAnimationTime()
    val current by rememberUpdatedState(colors)

    if (LocalShaderPortals.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val program = remember { PortalProgram() }
        val layer = rememberGraphicsLayer()
        Spacer(
            modifier.drawBehind {
                drawLowResolution(layer, factor = 1.8f) { with(program) { draw(time.floatValue, current) } }
            }
        )
    } else {
        val path = remember { Path() }
        val arms = remember { Path() }
        Spacer(modifier.drawBehind { drawCanvasPortal(time.floatValue, current, path, arms) })
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class PortalProgram {
    private val shader = RuntimeShader(PORTAL_AGSL)
    private val brush = ShaderBrush(shader)

    fun DrawScope.draw(time: Float, colors: PortalColors) {
        if (size.minDimension <= 0f) return
        shader.setFloatUniform("uSize", size.width, size.height)
        shader.setFloatUniform("uTime", time)
        setColor("uDeep", colors.deep)
        setColor("uMid", colors.mid)
        setColor("uGlow", colors.glow)
        drawRect(brush)
    }

    private fun setColor(name: String, color: Color) =
        shader.setFloatUniform(name, color.red, color.green, color.blue, color.alpha)
}

internal fun DrawScope.drawCanvasPortal(time: Float, colors: PortalColors, path: Path, arms: Path) {
    val half = min(size.width, size.height) / 2f
    if (half <= 0f) return
    val body = half * PORTAL_BODY

    drawCircle(
        Brush.radialGradient(
            0.6f to colors.mid.copy(alpha = 0.55f),
            1f to Color.Transparent,
            center = center,
            radius = half
        ),
        radius = half
    )

    path.reset()
    val steps = 72
    for (i in 0..steps) {
        val a = i / steps.toFloat() * 2f * PI.toFloat()
        val r = body * (0.97f + 0.025f * sin(a * 3f + time * 1.3f) + 0.018f * sin(a * 5f - time * 1.9f))
        val x = center.x + cos(a) * r
        val y = center.y + sin(a) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    clipPath(path) {
        drawCircle(
            Brush.radialGradient(
                0f to colors.mid,
                0.55f to lerp(colors.deep, colors.mid, 0.45f),
                1f to colors.deep,
                center = center,
                radius = body
            ),
            radius = body * 1.1f
        )
        // Three passes of spiral arms, each thinner, brighter and faster than the last.
        drawArms(time * 0.55f, 5, body, 0.20f, colors.mid.copy(alpha = 0.45f), arms)
        drawArms(time * 0.8f + 0.5f, 5, body, 0.09f, colors.mid.copy(alpha = 0.9f), arms)
        drawArms(time * 1.1f + 0.9f, 4, body, 0.032f, colors.glow.copy(alpha = 0.85f), arms)
        drawCircle(
            Brush.radialGradient(
                0f to colors.glow,
                0.35f to colors.glow.copy(alpha = 0.7f),
                1f to Color.Transparent,
                center = center,
                radius = body * 0.42f
            ),
            radius = body * 0.42f
        )
    }
    drawPath(path, colors.glow.copy(alpha = 0.85f), style = Stroke(half * 0.03f))
}

/** Spiral arms as single tapered shapes, so translucent colours never overlap themselves. */
private fun DrawScope.drawArms(
    rotation: Float,
    count: Int,
    radius: Float,
    width: Float,
    color: Color,
    path: Path
) {
    val segments = 28
    path.reset()
    repeat(count) { arm ->
        val base = rotation + arm * 2f * PI.toFloat() / count
        // Out along one edge, back along the other.
        for (i in 0..segments * 2 + 1) {
            val outward = i <= segments
            val t = (if (outward) i else segments * 2 + 1 - i) / segments.toFloat()
            val side = if (outward) 1f else -1f
            val reach = 0.04f + t * 1.04f
            val angle = base - t * 3.1f + side * width * (0.3f + 0.7f * t) * 2.3f
            val x = center.x + cos(angle) * radius * reach
            val y = center.y + sin(angle) * radius * reach
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
    }
    drawPath(path, color)
}
