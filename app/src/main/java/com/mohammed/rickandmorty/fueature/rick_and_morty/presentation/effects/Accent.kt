package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.mohammed.rickandmorty.ui.theme.PortalGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

private const val HUE_BUCKETS = 24
private val accentCache = LruCache<String, Color>(200)

/** The colour that defines a character, read from their portrait. Portal green until known. */
@Composable
fun rememberAccent(imageUrl: String?): State<Color> {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val accent = remember(imageUrl) {
        mutableStateOf(imageUrl?.let(accentCache::get) ?: PortalGreen)
    }
    LaunchedEffect(imageUrl) {
        if (imageUrl.isNullOrBlank() || inspecting || accentCache.get(imageUrl) != null) return@LaunchedEffect
        val request = ImageRequest.Builder(context).data(imageUrl).allowHardware(false).build()
        val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
            ?: return@LaunchedEffect
        val color = withContext(Dispatchers.Default) {
            val small = Bitmap.createScaledBitmap(result.image.toBitmap(), 32, 32, true)
            val pixels = IntArray(32 * 32)
            small.getPixels(pixels, 0, 32, 0, 0, 32, 32)
            dominantAccent(pixels)
        }
        accentCache.put(imageUrl, color)
        accent.value = color
    }
    return accent
}

/** Picks the strongest hue in [argb] and returns it at a consistent, luminous strength. */
internal fun dominantAccent(argb: IntArray): Color {
    val weights = FloatArray(HUE_BUCKETS)
    val hues = FloatArray(HUE_BUCKETS)
    for (pixel in argb) {
        val r = (pixel shr 16 and 0xFF) / 255f
        val g = (pixel shr 8 and 0xFF) / 255f
        val b = (pixel and 0xFF) / 255f
        val high = max(r, max(g, b))
        val chroma = high - min(r, min(g, b))
        if (chroma < 0.08f) continue
        val hue = when (high) {
            r -> 60f * ((g - b) / chroma).mod(6f)
            g -> 60f * ((b - r) / chroma + 2f)
            else -> 60f * ((r - g) / chroma + 4f)
        }
        val saturation = chroma / high
        // Skin and walls are nearly everywhere; let them win only when nothing else is there.
        val common = hue in 12f..52f && saturation < 0.62f
        val weight = saturation * high * if (common) 0.18f else 1f
        val bucket = (hue / 360f * HUE_BUCKETS).toInt().coerceIn(0, HUE_BUCKETS - 1)
        weights[bucket] += weight
        hues[bucket] += hue * weight
    }
    val best = weights.indices.maxBy { weights[it] }
    if (weights[best] < argb.size * 0.004f) return PortalGreen
    return Color.hsv((hues[best] / weights[best]).coerceIn(0f, 360f), 0.64f, 0.96f)
}

/** Shifts this colour towards white or black until it is legible as text on [background]. */
fun Color.legibleOn(background: Color, ratio: Float = 4.6f): Color {
    val target = if (background.luminance() < 0.5f) Color.White else Color.Black
    var step = 0f
    while (step < 1f) {
        val candidate = lerp(this, target, step)
        val a = candidate.luminance() + 0.05f
        val b = background.luminance() + 0.05f
        if (max(a, b) / min(a, b) >= ratio) return candidate
        step += 0.05f
    }
    return target
}
