package com.movtery.zalithlauncher.ui.akira

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.isActive
import kotlin.math.sin
import kotlin.random.Random

enum class FxType { STARS, SNOW, RAIN }

object AkiraFx {
    var types: Set<FxType> = setOf(FxType.STARS, FxType.SNOW)
    var density = 120
    var speed = 1f
    var size = 3f
    var wind = 0f
    var alpha = 0.8f
    var color = Color.White
}

private class P(var x: Float, var y: Float, val r: Float, var ph: Float, val v: Float)

@Composable
fun AkiraEffects(modifier: Modifier = Modifier) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    var tick by remember { mutableLongStateOf(0L) }
    val ps = remember { mutableMapOf<FxType, MutableList<P>>() }

    LaunchedEffect(size) {
        if (size.width == 0) return@LaunchedEffect
        val w = size.width.toFloat(); val h = size.height.toFloat()
        ps.clear()
        AkiraFx.types.forEach { t ->
            val k = when (t) { FxType.STARS -> 1.5f; FxType.RAIN -> 1.2f; else -> 0.6f }
            ps[t] = MutableList((AkiraFx.density * k).toInt()) {
                P(Random.nextFloat() * w, Random.nextFloat() * h,
                    (0.4f + Random.nextFloat()) * AkiraFx.size * (if (t == FxType.STARS) 0.45f else 1f) * 2f,
                    Random.nextFloat() * 6.28f, 0.5f + Random.nextFloat())
            }
        }
        while (isActive) {
            withFrameNanos { }
            val m = AkiraFx.speed; val wd = AkiraFx.wind
            for ((t, l) in ps) for (p in l) {
                p.ph += 0.03f * m
                when (t) {
                    FxType.STARS -> p.x += 0.1f * m * p.v + wd * 0.02f * m
                    FxType.SNOW -> { p.y += (1.2f + p.v) * m * 1.5f; p.x += sin(p.ph) * m + wd * 0.5f * m }
                    FxType.RAIN -> { p.y += (18f + p.v * 10f) * m; p.x += wd * 2f * m }
                }
                if (p.x > w + 20) p.x = -20f
                if (p.x < -20) p.x = w + 20
                if (p.y > h + 20) p.y = -20f
                if (p.y < -20) p.y = h + 20
            }
            tick++
        }
    }

    Canvas(modifier.onSizeChanged { size = it }) {
        @Suppress("UNUSED_VARIABLE") val redraw = tick
        for ((t, l) in ps) for (p in l) {
            when (t) {
                FxType.STARS -> drawCircle(AkiraFx.color.copy(alpha = AkiraFx.alpha * (0.5f + 0.5f * sin(p.ph * 2))), p.r, Offset(p.x, p.y))
                FxType.SNOW -> drawCircle(AkiraFx.color.copy(alpha = AkiraFx.alpha), p.r, Offset(p.x, p.y))
                FxType.RAIN -> drawLine(AkiraFx.color.copy(alpha = AkiraFx.alpha * 0.55f), Offset(p.x, p.y),
                    Offset(p.x - AkiraFx.wind * 3f, p.y - 20f - p.r * 4f), strokeWidth = p.r.coerceAtLeast(2f) / 2f)
            }
        }
    }
}
