package com.kmp.cineverse.presentation.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

actual fun Modifier.photoBackdropBlur(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
    }
    return graphicsLayer {
        renderEffect = RenderEffect
            .createBlurEffect(36f, 36f, Shader.TileMode.CLAMP)
            .asComposeRenderEffect()
    }
}
