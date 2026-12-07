package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object CompletionSoundPlayer {
    private const val SAMPLE_RATE = 44100

    private val chimeSamples: ShortArray by lazy {
        val durationSec = 0.28
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(totalSamples)

        // Two gentle ascending harmonic notes (D5 -> A5) using sine + subtle triangle wave
        for (i in 0 until totalSamples) {
            val t = i / SAMPLE_RATE.toDouble()
            var sampleValue = 0.0

            // Note 1: 587.33 Hz (D5), fades smoothly from t = 0.0 to 0.16s
            if (t < 0.16) {
                val attack = (t / 0.008).coerceAtMost(1.0)
                val decay = exp(-t * 22.0)
                val sine1 = sin(2.0 * PI * 587.33 * t)
                val tri1 = 2.0 * abs(2.0 * ((t * 587.33) - kotlin.math.floor(t * 587.33 + 0.5))) - 1.0
                sampleValue += (sine1 * 0.80 + tri1 * 0.20) * attack * decay
            }

            // Note 2: 880.0 Hz (A5), starts gently at 0.065s
            val t2 = t - 0.065
            if (t2 >= 0.0) {
                val attack2 = (t2 / 0.010).coerceAtMost(1.0)
                val decay2 = exp(-t2 * 15.0)
                val sine2 = sin(2.0 * PI * 880.0 * t2)
                val tri2 = 2.0 * abs(2.0 * ((t2 * 880.0) - kotlin.math.floor(t2 * 880.0 + 0.5))) - 1.0
                sampleValue += (sine2 * 0.85 + tri2 * 0.15) * attack2 * decay2 * 0.90
            }

            // Keep amplitude soft & pleasant (~20% of full scale)
            val scaled = (sampleValue * 0.20 * Short.MAX_VALUE)
                .coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble())
            samples[i] = scaled.toInt().toShort()
        }
        samples
    }

    fun playSoftChime(enabled: Boolean = true) {
        if (!enabled) return
        thread(isDaemon = true, name = "LumaChime") {
            runCatching {
                val data = chimeSamples
                val byteCount = data.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(data, 0, data.size)
                track.play()
                Thread.sleep(340)
                track.stop()
                track.release()
            }
        }
    }
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val angleRad: Float,
    val speedFactor: Float,
    val radiusDp: Float,
    val color: Color,
    val isCapsule: Boolean,
    val spinSpeed: Float
)

@Composable
fun CardConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val particles = remember(triggerKey) {
        val rng = Random(triggerKey * 9973 + 17)
        val palette = listOf(
            VioletPrimary,
            VioletPrimaryContainer,
            PeachPriority,
            SuccessGreen,
            Color(0xFF7AA2F7),
            Color(0xFFF472B6)
        )
        List(26) { idx ->
            ConfettiParticle(
                startXFraction = 0.20f + rng.nextFloat() * 0.60f,
                startYFraction = 0.18f + rng.nextFloat() * 0.55f,
                angleRad = (rng.nextFloat() * 2f * PI.toFloat()),
                speedFactor = 0.35f + rng.nextFloat() * 0.65f,
                radiusDp = 2.6f + rng.nextFloat() * 3.0f,
                color = palette[idx % palette.size],
                isCapsule = idx % 2 == 0,
                spinSpeed = (rng.nextFloat() - 0.5f) * 320f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p >= 0.995f) return

    // Smooth opacity fade-out across the tail of the 1.25s burst
    val alpha = when {
        p < 0.12f -> (p / 0.12f)
        p > 0.62f -> (1f - (p - 0.62f) / 0.38f).coerceIn(0f, 1f)
        else -> 1f
    }

    // Pure non-blocking Canvas overlay (never intercepts pointer/touch events)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val spreadRadius = minOf(w, h) * 0.52f

        particles.forEach { particle ->
            val travel = spreadRadius * particle.speedFactor * p
            val gravityOffset = h * 0.14f * (p * p)
            val x = w * particle.startXFraction + cos(particle.angleRad) * travel
            val y = h * particle.startYFraction + sin(particle.angleRad) * travel * 0.85f + gravityOffset

            val pxSize = particle.radiusDp.dp.toPx()
            val drawColor = particle.color.copy(alpha = alpha * 0.92f)

            if (particle.isCapsule) {
                rotate(degrees = particle.spinSpeed * p, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = drawColor,
                        topLeft = Offset(x - pxSize * 1.1f, y - pxSize * 0.55f),
                        size = Size(pxSize * 2.2f, pxSize * 1.1f),
                        cornerRadius = CornerRadius(pxSize * 0.55f, pxSize * 0.55f)
                    )
                }
            } else {
                drawCircle(
                    color = drawColor,
                    radius = pxSize * 0.85f,
                    center = Offset(x, y)
                )
            }
        }
    }
}
