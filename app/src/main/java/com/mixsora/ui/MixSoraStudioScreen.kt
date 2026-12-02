package com.mixsora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mixsora.domain.SignatureLookId

data class LookPreviewUiModel(
    val id: SignatureLookId,
    val displayName: String,
    val matchPercentage: Int,
    val isRecommended: Boolean
)

@Composable
fun MixSoraStudioScreen(
    originalBitmap: ImageBitmap,
    processedBitmap: ImageBitmap,
    detectedSceneLabel: String,
    diagnosticSummary: String,
    recommendedLooks: List<LookPreviewUiModel>,
    selectedLook: SignatureLookId,
    lookIntensity: Float,
    onSelectLook: (SignatureLookId) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSavePreset: () -> Unit,
    onExport: () -> Unit
) {
    var splitFraction by remember { mutableFloatStateOf(0.5f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0D))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MixSoraBrandBadge(sizeDp = 32, showTitle = false)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onUndo) { Text("Undo", color = Color(0xFFA0A4AE)) }
                TextButton(onClick = onRedo) { Text("Redo", color = Color(0xFFA0A4AE)) }
                TextButton(onClick = onSavePreset) { Text("Save", color = Color(0xFFFFD580)) }
                Button(
                    onClick = onExport,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0B0FF))
                ) {
                    Text("Export", color = Color(0xFF0A0A0D), fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            color = Color(0xFF16171D),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AI SCENE: $detectedSceneLabel",
                    color = Color(0xFFFFD580),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = diagnosticSummary,
                    color = Color(0xFFB4B8C2),
                    fontSize = 11.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        splitFraction = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dstSize = IntSize(size.width.toInt(), size.height.toInt())
                drawImage(image = processedBitmap, dstSize = dstSize)

                val splitX = size.width * splitFraction
                clipRect(left = 0f, top = 0f, right = splitX, bottom = size.height) {
                    drawImage(image = originalBitmap, dstSize = dstSize)
                }

                drawLine(
                    color = Color.White,
                    start = Offset(splitX, 0f),
                    end = Offset(splitX, size.height),
                    strokeWidth = 3f
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Look Intensity", color = Color(0xFF9EA3AE), fontSize = 12.sp)
                Text("${(lookIntensity * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
            }
            Slider(
                value = lookIntensity,
                onValueChange = onIntensityChange,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFE0B0FF),
                    activeTrackColor = Color(0xFFE0B0FF)
                )
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(recommendedLooks) { look ->
                val isSelected = look.id == selectedLook
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0xFF252832) else Color(0xFF16181E))
                        .clickable { onSelectLook(look.id) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (look.isRecommended) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x33FFD580))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AI ${look.matchPercentage}%",
                                color = Color(0xFFFFD580),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = look.displayName,
                        color = if (isSelected) Color.White else Color(0xFFB0B4BE),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
