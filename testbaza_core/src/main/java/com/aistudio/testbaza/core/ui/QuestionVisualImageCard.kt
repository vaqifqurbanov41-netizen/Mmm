package com.aistudio.testbaza.core.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aistudio.testbaza.core.ui.theme.EnTestBazaStrings
import com.aistudio.testbaza.core.ui.theme.LocalTestBazaStrings
import com.aistudio.testbaza.core.ui.theme.LocalVipColors
import com.aistudio.testbaza.core.ui.theme.RuTestBazaStrings
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun QuestionVisualImageCard(
    imagePath: String?,
    modifier: Modifier = Modifier,
    maxHeight: Dp = 260.dp,
) {
    if (imagePath.isNullOrBlank()) return

    val vip = LocalVipColors.current
    val s = LocalTestBazaStrings.current
    val zoomLabel = when (s) {
        EnTestBazaStrings -> "Zoom"
        RuTestBazaStrings -> "Увеличить"
        else -> "Böyüt"
    }
    val pinchLabel = when (s) {
        EnTestBazaStrings -> "Pinch with two fingers to zoom"
        RuTestBazaStrings -> "Масштабируйте двумя пальцами"
        else -> "İki barmaqla yaxınlaşdırın"
    }
    val imageDesc = when (s) {
        EnTestBazaStrings -> "Question diagram or image"
        RuTestBazaStrings -> "Изображение или диаграмма к вопросу"
        else -> "Sualın şəkil və ya diaqram təsviri"
    }
    val zoomedImageDesc = when (s) {
        EnTestBazaStrings -> "Zoomed question image"
        RuTestBazaStrings -> "Увеличенное изображение вопроса"
        else -> "Böyüdülmüş sual təsviri"
    }
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(imagePath)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }.getOrNull()
        }
    }

    val loadedBitmap = bitmap ?: return
    var showZoomDialog by remember(imagePath) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showZoomDialog = true }
            .testTag("question_visual_image_card"),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, vip.goldBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = imageDesc,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp, max = maxHeight),
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                shape = RoundedCornerShape(8.dp),
                color = vip.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, vip.border),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = zoomLabel,
                        tint = vip.gold,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = zoomLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = vip.textPrimary,
                    )
                }
            }
        }
    }

    if (showZoomDialog) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            BackHandler { showZoomDialog = false }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(vip.background.copy(alpha = 0.96f))
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 64.dp)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                if (newScale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, vip.goldBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offsetX
                                translationY = offsetY
                            },
                    ) {
                        Image(
                            bitmap = loadedBitmap.asImageBitmap(),
                            contentDescription = zoomedImageDesc,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pinchLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = vip.textSecondary,
                    )
                    Surface(
                        shape = CircleShape,
                        color = vip.surface,
                        border = BorderStroke(1.dp, vip.borderStrong),
                    ) {
                        IconButton(
                            onClick = { showZoomDialog = false },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("visual_zoom_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = s.closeCd,
                                tint = vip.textPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
