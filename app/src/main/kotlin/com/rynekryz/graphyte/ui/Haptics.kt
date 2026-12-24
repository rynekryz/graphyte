package com.rynekryz.graphyte.ui

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

private var cachedVibrator: Vibrator? = null
private var vibratorFetched = false

private fun Context.vibratorOrNull(): Vibrator? {
    if (vibratorFetched) return cachedVibrator
    vibratorFetched = true
    cachedVibrator = runCatching {
        (applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    }.getOrNull()
    return cachedVibrator
}

private data class HapticPattern(
    val primitives: List<Pair<Int, Float>>,
    val timings: LongArray,
    val amplitudes: IntArray,
    val fallbackDurationMs: Long,
)

private fun Vibrator.play(pattern: HapticPattern) {
    if (!hasVibrator()) return
    if (pattern.primitives.isNotEmpty() && supportsPrimitives(pattern)) {
        val played = runCatching {
            val composition = VibrationEffect.startComposition()
            pattern.primitives.forEach { (primitive, scale) -> composition.addPrimitive(primitive, scale) }
            vibrate(composition.compose())
        }.isSuccess
        if (played) return
    }
    val played = runCatching {
        val effect = if (hasAmplitudeControl()) {
            VibrationEffect.createWaveform(pattern.timings, pattern.amplitudes, -1)
        } else {
            VibrationEffect.createWaveform(pattern.timings, -1)
        }
        vibrate(effect)
    }.isSuccess
    if (played) return
    runCatching {
        vibrate(VibrationEffect.createOneShot(pattern.fallbackDurationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

private fun Vibrator.supportsPrimitives(pattern: HapticPattern): Boolean = runCatching {
    areAllPrimitivesSupported(*pattern.primitives.map { it.first }.toIntArray())
}.getOrDefault(false)

class Haptics(
    private val vibrator: Vibrator?,
    private val enabled: () -> Boolean,
) {
    private val tickPattern = HapticPattern(
        primitives = listOf(VibrationEffect.Composition.PRIMITIVE_TICK to 0.7f),
        timings = longArrayOf(0, 20),
        amplitudes = intArrayOf(0, 90),
        fallbackDurationMs = 20,
    )

    private val clickPattern = HapticPattern(
        primitives = listOf(VibrationEffect.Composition.PRIMITIVE_CLICK to 0.85f),
        timings = longArrayOf(0, 25),
        amplitudes = intArrayOf(0, 150),
        fallbackDurationMs = 25,
    )

    private val confirmPattern = HapticPattern(
        primitives = listOf(
            VibrationEffect.Composition.PRIMITIVE_QUICK_RISE to 0.7f,
            VibrationEffect.Composition.PRIMITIVE_THUD to 0.9f,
        ),
        timings = longArrayOf(0, 12, 40, 18),
        amplitudes = intArrayOf(0, 140, 0, 200),
        fallbackDurationMs = 60,
    )

    private val rejectPattern = HapticPattern(
        primitives = listOf(
            VibrationEffect.Composition.PRIMITIVE_THUD to 0.8f,
            VibrationEffect.Composition.PRIMITIVE_THUD to 0.6f,
        ),
        timings = longArrayOf(0, 20, 60, 20, 60, 20),
        amplitudes = intArrayOf(0, 180, 0, 180, 0, 180),
        fallbackDurationMs = 100,
    )

    fun tick() {
        if (!enabled()) return
        vibrator?.play(tickPattern)
    }

    fun click() {
        if (!enabled()) return
        vibrator?.play(clickPattern)
    }

    fun confirm() {
        if (!enabled()) return
        vibrator?.play(confirmPattern)
    }

    fun reject() {
        if (!enabled()) return
        vibrator?.play(rejectPattern)
    }
}

@Composable
fun rememberHaptics(enabled: Boolean = LocalHapticsEnabled.current): Haptics {
    val context = LocalContext.current
    val enabledState = rememberUpdatedState(enabled)
    return remember { Haptics(context.vibratorOrNull()) { enabledState.value } }
}

val LocalHapticsEnabled = compositionLocalOf { true }
