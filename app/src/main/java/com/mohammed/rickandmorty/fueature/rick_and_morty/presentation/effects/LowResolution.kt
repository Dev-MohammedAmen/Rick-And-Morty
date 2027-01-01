package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil

/**
 * Draws [block] into a texture [factor] times smaller and stretches it back. Soft shapes look the
 * same while the GPU fills factor squared fewer pixels.
 */
internal fun DrawScope.drawLowResolution(
    layer: GraphicsLayer,
    factor: Float,
    block: DrawScope.() -> Unit
) {
    val small = IntSize(ceil(size.width / factor).toInt(), ceil(size.height / factor).toInt())
    if (small.width <= 0 || small.height <= 0) return
    layer.compositingStrategy = CompositingStrategy.Offscreen
    layer.record(size = small, block = block)
    scale(size.width / small.width, size.height / small.height, pivot = Offset.Zero) { drawLayer(layer) }
}
