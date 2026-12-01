package com.zoomix.camera

import java.util.concurrent.atomic.AtomicReference

/**
 * Estado compartilhado do sistema de estabilização.
 *
 * EIS e Horizon Lock são independentes e podem funcionar juntos.
 * Os deslocamentos são normalizados em relação às dimensões do frame.
 */
data class StabilizationSnapshot(
    val eisEnabled: Boolean = false,
    val horizonLockEnabled: Boolean = false,
    val rollDegrees: Float = 0f,
    val shiftX: Float = 0f,
    val shiftY: Float = 0f,
    val cropScale: Float = 1f
)

class ZoomixStabilizer {

    private val state = AtomicReference(StabilizationSnapshot())

    fun snapshot(): StabilizationSnapshot = state.get()

    fun setModes(eis: Boolean, horizonLock: Boolean) {
        state.updateAndGet {
            it.copy(
                eisEnabled = eis,
                horizonLockEnabled = horizonLock
            )
        }
    }

    fun updateMotion(
        rollDegrees: Float,
        shiftX: Float,
        shiftY: Float,
        cropScale: Float
    ) {
        state.updateAndGet {
            it.copy(
                rollDegrees = rollDegrees,
                shiftX = shiftX,
                shiftY = shiftY,
                cropScale = cropScale.coerceAtLeast(1f)
            )
        }
    }

    fun resetMotion() {
        state.updateAndGet {
            it.copy(
                rollDegrees = 0f,
                shiftX = 0f,
                shiftY = 0f,
                cropScale = 1f
            )
        }
    }
}
