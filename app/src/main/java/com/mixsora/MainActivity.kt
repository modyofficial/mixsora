package com.mixsora

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.mixsora.domain.SignatureLookId
import com.mixsora.engine.NativeBridge
import com.mixsora.ui.HomeStudioScreen
import com.mixsora.ui.LookPreviewUiModel
import com.mixsora.ui.MixSoraStudioScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
            var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
            var selectedLook by remember { mutableStateOf(SignatureLookId.PORTRA_FILM) }
            var lookIntensity by remember { mutableFloatStateOf(0.85f) }

            val photoPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                uri?.let {
                    val bmp = loadScaledBitmap(context, it, maxEdge = 1440)
                    originalBitmap = bmp
                    processedBitmap = NativeBridge.renderPreviewBitmap(bmp, selectedLook, lookIntensity)
                }
            }

            LaunchedEffect(originalBitmap, selectedLook, lookIntensity) {
                val src = originalBitmap ?: return@LaunchedEffect
                processedBitmap = withContext(Dispatchers.Default) {
                    NativeBridge.renderPreviewBitmap(src, selectedLook, lookIntensity)
                }
            }

            val orig = originalBitmap
            val proc = processedBitmap

            if (orig == null || proc == null) {
                HomeStudioScreen(
                    recentProjects = listOf("Studio_01.jpg", "Portrait_A.jpg"),
                    onImportPhotoClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onBatchStudioClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onSavedLooksClick = {},
                    onModelsManagerClick = {}
                )
            } else {
                val looksList = SignatureLookId.entries.mapIndexed { index, id ->
                    LookPreviewUiModel(
                        id = id,
                        displayName = id.name.replace("_", " "),
                        matchPercentage = 96 - (index * 3),
                        isRecommended = index < 5
                    )
                }
                MixSoraStudioScreen(
                    originalBitmap = orig.asImageBitmap(),
                    processedBitmap = proc.asImageBitmap(),
                    detectedSceneLabel = "PORTRAIT • NATURAL LIGHT",
                    diagnosticSummary = "Skin Protected • Dynamic Range OK",
                    recommendedLooks = looksList,
                    selectedLook = selectedLook,
                    lookIntensity = lookIntensity,
                    onSelectLook = { selectedLook = it },
                    onIntensityChange = { lookIntensity = it },
                    onUndo = { lookIntensity = 0.85f },
                    onRedo = {},
                    onSavePreset = {},
                    onExport = { originalBitmap = null }
                )
            }
        }
    }

    private fun loadScaledBitmap(context: android.content.Context, uri: Uri, maxEdge: Int): Bitmap {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val ratio = maxEdge.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1)
        return if (ratio < 1f) {
            Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt(), (raw.height * ratio).toInt(), true)
        } else raw
    }
}
