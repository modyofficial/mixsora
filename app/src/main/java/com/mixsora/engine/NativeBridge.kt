package com.mixsora.engine

import android.graphics.Bitmap
import com.mixsora.domain.SignatureLookId
import java.nio.ByteBuffer

object NativeBridge {
    init {
        System.loadLibrary("mixsora_native")
    }

    external fun nativeProcessTile(
        rgbaTile: ByteArray,
        skinMaskTile: ByteArray?,
        width: Int,
        height: Int,
        paramsArray: FloatArray
    )

    fun renderPreviewBitmap(
        source: Bitmap,
        look: SignatureLookId,
        intensity: Float,
        exposureGain: Float = 1.0f
    ): Bitmap {
        val working = source.copy(Bitmap.Config.ARGB_8888, true)
        val width = working.width
        val height = working.height
        val buffer = ByteBuffer.allocate(width * height * 4)
        working.copyPixelsToBuffer(buffer)
        val pixels = buffer.array()

        val lookParams = buildLookVector(look, intensity, exposureGain)
        nativeProcessTile(pixels, null, width, height, lookParams)

        buffer.rewind()
        working.copyPixelsFromBuffer(buffer)
        return working
    }

    private fun buildLookVector(look: SignatureLookId, intensity: Float, gain: Float): FloatArray {
        return when (look) {
            SignatureLookId.NATURAL_SKIN_PRO -> floatArrayOf(gain, 1.06f, intensity, 0.35f, 0.92f, 0.90f, 0.0f, 0.0f, 0.01f, 0.02f, 0.01f, 0.0f)
            SignatureLookId.PORTRA_FILM      -> floatArrayOf(gain, 1.04f, intensity, 0.30f, 0.90f, 0.85f, -0.01f, 0.01f, 0.02f, 0.04f, 0.02f, -0.02f)
            SignatureLookId.FUJI_SOFT        -> floatArrayOf(gain, 0.96f, intensity, 0.25f, 0.90f, 0.85f, -0.02f, 0.03f, 0.03f, 0.02f, 0.02f, 0.01f)
            SignatureLookId.OLD_MONEY        -> floatArrayOf(gain, 1.08f, intensity, 0.30f, 0.95f, 0.85f, 0.02f, 0.01f, -0.02f, 0.04f, 0.03f, -0.01f)
            SignatureLookId.CINEMATIC_PRO    -> floatArrayOf(gain, 1.15f, intensity, 0.25f, 0.92f, 0.92f, -0.04f, 0.02f, 0.05f, 0.06f, 0.02f, -0.04f)
            SignatureLookId.DARK_MOODY       -> floatArrayOf(gain * 0.82f, 1.22f, intensity, 0.20f, 0.95f, 0.80f, -0.02f, 0.0f, 0.02f, 0.01f, 0.01f, 0.0f)
            SignatureLookId.GOLDEN_HOUR      -> floatArrayOf(gain * 1.04f, 1.05f, intensity, 0.30f, 0.90f, 0.85f, 0.03f, 0.01f, -0.03f, 0.08f, 0.04f, -0.04f)
            SignatureLookId.FASHION_EDITORIAL-> floatArrayOf(gain, 1.18f, intensity, 0.40f, 0.96f, 0.90f, -0.01f, 0.0f, 0.01f, 0.02f, 0.02f, 0.01f)
            SignatureLookId.VINTAGE_GOLD     -> floatArrayOf(gain, 0.95f, intensity, 0.25f, 0.88f, 0.80f, 0.04f, 0.02f, -0.03f, 0.07f, 0.05f, -0.03f)
            SignatureLookId.MONOCHROME_MASTER-> floatArrayOf(gain, 1.25f, intensity, 0.20f, 0.95f, 0.50f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        }
    }
}
