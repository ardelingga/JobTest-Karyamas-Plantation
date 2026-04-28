package com.gis.features.map.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pentagon
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gis.features.map.domain.model.DrawingMode
import com.gis.features.map.presentation.utils.GeometryUtils
import org.maplibre.android.geometry.LatLng

private val NavyMedium = Color(0xFF182A45).copy(alpha = 0.94f)
private val OrangeAmber = Color(0xFFF5AA1C)
private val DrawingGreen = Color(0xFF00C853)
private val DrawingGreenDark = Color(0xFF00897B)

@Composable
fun DrawingToolbar(
    drawingMode: DrawingMode,
    drawingPoints: List<LatLng>,
    drawnFeaturesCount: Int,
    onStartDrawing: (DrawingMode) -> Unit,
    onUndo: () -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var toolsExpanded by remember { mutableStateOf(false) }

    val isDrawing = drawingMode != DrawingMode.IDLE
    val canFinish = when (drawingMode) {
        DrawingMode.POLYGON -> drawingPoints.size >= 3
        DrawingMode.POLYLINE -> drawingPoints.size >= 2
        else -> false
    }

    // Live measurement
    val measurementText = when (drawingMode) {
        DrawingMode.POLYGON -> if (drawingPoints.size >= 3) {
            val area = GeometryUtils.polygonArea(drawingPoints)
            val perimeter = GeometryUtils.polygonPerimeter(drawingPoints)
            "Luas: ${GeometryUtils.formatArea(area)}  |  Keliling: ${GeometryUtils.formatDistance(perimeter)}"
        } else "Tap peta untuk menambah titik"

        DrawingMode.POLYLINE -> if (drawingPoints.size >= 2) {
            val length = GeometryUtils.totalLength(drawingPoints)
            "Panjang: ${GeometryUtils.formatDistance(length)}"
        } else "Tap peta untuk menambah titik"

        DrawingMode.MARKER -> "Tap peta untuk menempatkan marker"
        DrawingMode.IDLE -> ""
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ── Active drawing controls ──────────────────────────────────────────
        AnimatedVisibility(
            visible = isDrawing,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                // Measurement info panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyMedium.copy(alpha = 0.95f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(DrawingGreen, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (drawingMode) {
                                    DrawingMode.POLYGON -> "Menggambar Polygon"
                                    DrawingMode.POLYLINE -> "Menggambar Garis"
                                    DrawingMode.MARKER -> "Menempatkan Marker"
                                    else -> ""
                                },
                                color = DrawingGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "${drawingPoints.size} titik",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                        if (measurementText.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = measurementText,
                                color = OrangeAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Action buttons: Undo | Finish | Cancel
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawingActionButton(
                        icon = Icons.Filled.Undo,
                        label = "Undo",
                        tint = Color.White,
                        enabled = drawingPoints.isNotEmpty(),
                        onClick = onUndo
                    )
                    if (canFinish) {
                        DrawingActionButton(
                            icon = Icons.Filled.Check,
                            label = "Selesai",
                            tint = DrawingGreen,
                            enabled = true,
                            onClick = {
                                toolsExpanded = false
                                onFinish()
                            }
                        )
                    }
                    DrawingActionButton(
                        icon = Icons.Filled.Close,
                        label = "Batal",
                        tint = Color(0xFFEF5350),
                        enabled = true,
                        onClick = {
                            toolsExpanded = false
                            onCancel()
                        }
                    )
                }
            }
        }

        // ── Tool selector (shown when IDLE) ──────────────────────────────────
        AnimatedVisibility(
            visible = !isDrawing,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Expanded tools
                AnimatedVisibility(
                    visible = toolsExpanded,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
                ) {
                    Column(
                        modifier = Modifier
                            .background(NavyMedium, RoundedCornerShape(12.dp))
                            .width(52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DrawingToolButton(
                            icon = Icons.Filled.Pentagon,
                            label = "Polygon",
                            onClick = {
                                toolsExpanded = false
                                onStartDrawing(DrawingMode.POLYGON)
                            }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                        DrawingToolButton(
                            icon = Icons.Filled.LinearScale,
                            label = "Garis",
                            onClick = {
                                toolsExpanded = false
                                onStartDrawing(DrawingMode.POLYLINE)
                            }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                        DrawingToolButton(
                            icon = Icons.Filled.LocationOn,
                            label = "Marker",
                            onClick = {
                                toolsExpanded = false
                                onStartDrawing(DrawingMode.MARKER)
                            }
                        )
                        if (drawnFeaturesCount > 0) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                            DrawingToolButton(
                                icon = Icons.Filled.Close,
                                label = "Hapus Semua",
                                tint = Color(0xFFEF5350),
                                onClick = {
                                    toolsExpanded = false
                                    onClearAll()
                                }
                            )
                        }
                    }
                }

                // Main toggle FAB
                IconButton(
                    onClick = { toolsExpanded = !toolsExpanded },
                    modifier = Modifier
                        .background(
                            color = if (toolsExpanded) DrawingGreenDark else NavyMedium,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .size(52.dp)
                ) {
                    Icon(
                        imageVector = if (toolsExpanded) Icons.Filled.Close else Icons.Filled.Edit,
                        contentDescription = "Drawing tools",
                        tint = Color.White
                    )
                }

                // Badge for existing drawings
                if (drawnFeaturesCount > 0 && !toolsExpanded) {
                    Box(
                        modifier = Modifier
                            .background(OrangeAmber, CircleShape)
                            .size(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = drawnFeaturesCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawingToolButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(52.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun DrawingActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .background(
                color = NavyMedium.copy(alpha = if (enabled) 1f else 0.5f),
                shape = RoundedCornerShape(10.dp)
            )
            .size(52.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = tint.copy(alpha = if (enabled) 1f else 0.4f),
            modifier = Modifier.size(22.dp)
        )
    }
}
