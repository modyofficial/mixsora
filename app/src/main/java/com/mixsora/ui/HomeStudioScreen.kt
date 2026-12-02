package com.mixsora.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mixsora.R

@Composable
fun MixSoraBrandBadge(
    sizeDp: Int = 38,
    showTitle: Boolean = true
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.ic_mixsora_logo_3d),
            contentDescription = "Mix Sora Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFE0B0FF), Color(0xFFFFD580), Color(0xFF7AF5D8))
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
        )
        if (showTitle) {
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Mix sora",
                    color = Color(0xFFF6F4F0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "AI PHOTO STUDIO",
                    color = Color(0xFF9EA3B0),
                    fontSize = 9.sp,
                    letterSpacing = 1.8.sp
                )
            }
        }
    }
}

@Composable
fun HomeStudioScreen(
    recentProjects: List<String>,
    onImportPhotoClick: () -> Unit,
    onBatchStudioClick: () -> Unit,
    onSavedLooksClick: () -> Unit,
    onModelsManagerClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0D))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MixSoraBrandBadge(sizeDp = 42, showTitle = true)

            Surface(
                onClick = onModelsManagerClick,
                color = Color(0xFF16171D),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "Offline AI • Ready",
                    color = Color(0xFF7AF5D8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1B23), Color(0xFF111217))
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(0x44FFFFFF), Color(0x11FFFFFF))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { onImportPhotoClick() }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.ic_mixsora_logo_3d),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(16.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Import Photograph",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AI Scene Analysis • Adaptive 10 Signature Looks",
                    color = Color(0xFFA0A4B2),
                    fontSize = 12.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioActionCard(
                title = "Batch Studio",
                subtitle = "Multi-photo queue",
                accent = Color(0xFFE0B0FF),
                modifier = Modifier.weight(1f),
                onClick = onBatchStudioClick
            )
            StudioActionCard(
                title = "Saved Looks",
                subtitle = "Personal recipes",
                accent = Color(0xFFFFD580),
                modifier = Modifier.weight(1f),
                onClick = onSavedLooksClick
            )
        }

        Column {
            Text(
                text = "RECENT PROJECTS",
                color = Color(0xFF8C909E),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(recentProjects) { project ->
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 118.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF171820)),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = project,
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioActionCard(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(86.dp),
        color = Color(0xFF15161D),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = Color(0xFF9EA3B0), fontSize = 11.sp)
        }
    }
}
