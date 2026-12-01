package com.gesturecontrol.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gesturecontrol.app.R
import kotlinx.coroutines.launch

data class InstructionStepData(
    val stepIndex: Int,
    val imageResId: Int,
    val rectLeft: Float,
    val rectTop: Float,
    val rectRight: Float,
    val rectBottom: Float,
    val targetX: Float,
    val targetY: Float,
    val badgeNumber: Int,
)

@Composable
fun InstructionDialog(
    onDismiss: () -> Unit
) {
    val steps = remember {
        listOf(
            InstructionStepData(
                stepIndex = 1,
                imageResId = R.drawable.instrukcja_1,
                rectLeft = 0.14f, rectTop = 0.375f, rectRight = 0.60f, rectBottom = 0.450f,
                targetX = 0.39f, targetY = 0.415f,
                badgeNumber = 1,
            ),
            InstructionStepData(
                stepIndex = 2,
                imageResId = R.drawable.instrukcja_2,
                rectLeft = 0.05f, rectTop = 0.28f, rectRight = 0.45f, rectBottom = 0.36f,
                targetX = 0.40f, targetY = 0.320f,
                badgeNumber = 2,
            ),
            InstructionStepData(
                stepIndex = 3,
                imageResId = R.drawable.instrukcja_3,
                rectLeft = 0.88f, rectTop = 0.05f, rectRight = 0.98f, rectBottom = 0.10f,
                targetX = 0.93f, targetY = 0.075f,
                badgeNumber = 3,
            ),
            InstructionStepData(
                stepIndex = 4,
                imageResId = R.drawable.instrukcja_4,
                rectLeft = 0.25f, rectTop = 0.05f, rectRight = 0.99f, rectBottom = 0.10f,
                targetX = 0.60f, targetY = 0.075f,
                badgeNumber = 4,
            ),
            InstructionStepData(
                stepIndex = 5,
                imageResId = R.drawable.instrukcja_7, // Swapped step 7 here!
                rectLeft = 0.68f, rectTop = 0.192f, rectRight = 0.92f, rectBottom = 0.242f,
                targetX = 0.800f, targetY = 0.217f,
                badgeNumber = 5,
            ),
            InstructionStepData(
                stepIndex = 6,
                imageResId = R.drawable.instrukcja_5, // Swapped step 5 here!
                rectLeft = 0.05f, rectTop = 0.290f, rectRight = 0.95f, rectBottom = 0.395f,
                targetX = 0.725f, targetY = 0.365f,
                badgeNumber = 6,
            ),
            InstructionStepData(
                stepIndex = 7,
                imageResId = R.drawable.instrukcja_6, // Step 6 here!
                rectLeft = 0.16f, rectTop = 0.640f, rectRight = 0.84f, rectBottom = 0.700f,
                targetX = 0.50f, targetY = 0.670f,
                badgeNumber = 7,
            )
        )
    }

    val pagerState = rememberPagerState { steps.size }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF18171C)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header text
                Text(
                    text = "Instrukcja uruchomienia (${pagerState.currentPage + 1}/${steps.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Screenshot + Pulsing Overlay Container
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        InstructionStepView(
                            step = steps[page],
                            onNext = {
                                if (page < (steps.size - 1)) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page + 1)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Navigation arrow buttons overlay on left / right
                    if (pagerState.currentPage > 0) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Poprzedni",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (pagerState.currentPage < steps.size - 1) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Następny",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Bottom Zamknij Button (purple style matching screenshot)
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD0BCFF),
                        contentColor = Color(0xFF381E72)
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        "Zamknij",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun InstructionStepView(
    step: InstructionStepData,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseAnimation")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    val borderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderAlpha"
    )

    val primaryOrange = Color(0xFFE64A19)
    val accentOrange = Color(0xFFFF5722)

    BoxWithConstraints(
        modifier = modifier.clickable { onNext() },
        contentAlignment = Alignment.Center
    ) {
        val imageAspectRatio = 1080f / 2400f
        val boxAspectRatio = maxWidth.value / maxHeight.value

        val (contentWidth, contentHeight) = if (boxAspectRatio > imageAspectRatio) {
            Pair(maxHeight * imageAspectRatio, maxHeight)
        } else {
            Pair(maxWidth, maxWidth / imageAspectRatio)
        }

        Box(
            modifier = Modifier
                .size(contentWidth, contentHeight)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = step.imageResId),
                contentDescription = "Instrukcja krok ${step.badgeNumber}",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                val left = step.rectLeft * canvasWidth
                val top = step.rectTop * canvasHeight
                val right = step.rectRight * canvasWidth
                val bottom = step.rectBottom * canvasHeight
                val rectWidth = right - left
                val rectHeight = bottom - top

                val targetXPx = step.targetX * canvasWidth
                val targetYPx = step.targetY * canvasHeight

                val cornerRadius = 12.dp.toPx()

                // 1. Outer glowing/pulsing stroke for rectangle
                drawRoundRect(
                    color = accentOrange.copy(alpha = borderAlpha * 0.45f),
                    topLeft = Offset(left - 3.dp.toPx(), top - 3.dp.toPx()),
                    size = Size(rectWidth + 6.dp.toPx(), rectHeight + 6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadius + 3.dp.toPx()),
                    style = Stroke(width = 5.dp.toPx())
                )

                // 2. Solid main orange rounded rect border
                drawRoundRect(
                    color = primaryOrange.copy(alpha = borderAlpha),
                    topLeft = Offset(left, top),
                    size = Size(rectWidth, rectHeight),
                    cornerRadius = CornerRadius(cornerRadius),
                    style = Stroke(width = 3.dp.toPx())
                )

                // 3. Inner pulsing target marker at (targetX, targetY)
                val baseRadius = 16.dp.toPx()
                val expandingRadius = baseRadius * pulseScale

                // Expanding ripple ring
                drawCircle(
                    color = accentOrange.copy(alpha = pulseAlpha),
                    center = Offset(targetXPx, targetYPx),
                    radius = expandingRadius,
                    style = Stroke(width = 3.dp.toPx())
                )

                // White outline circle
                drawCircle(
                    color = Color.White,
                    center = Offset(targetXPx, targetYPx),
                    radius = baseRadius,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Solid center dot
                drawCircle(
                    color = accentOrange,
                    center = Offset(targetXPx, targetYPx),
                    radius = baseRadius * 0.55f
                )

                // 4. Badge circle with number at top-left of target rectangle
                val badgeRadius = 15.dp.toPx()
                val badgeCenter = Offset(left, top)

                drawCircle(
                    color = primaryOrange,
                    center = badgeCenter,
                    radius = badgeRadius
                )

                drawCircle(
                    color = Color.White,
                    center = badgeCenter,
                    radius = badgeRadius,
                    style = Stroke(width = 2.dp.toPx())
                )

                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 14.sp.toPx()
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }

                val fontMetrics = textPaint.fontMetrics
                val textY = badgeCenter.y - (fontMetrics.ascent + fontMetrics.descent) / 2

                drawContext.canvas.nativeCanvas.drawText(
                    step.badgeNumber.toString(),
                    badgeCenter.x,
                    textY,
                    textPaint
                )
            }
        }
    }
}
