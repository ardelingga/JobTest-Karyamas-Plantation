package com.gis.features.map.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gis.features.map.domain.model.LegendaItem
import androidx.compose.foundation.Canvas
import kotlin.math.min

private val Navy      = Color(0xFF182A45)
private val Amber     = Color(0xFFF5AA1C)
private val LabelGray = Color(0xFF64748B)
private val SectionAmber = Color(0xFFF5AA1C).copy(alpha = 0.85f)

private val LEGENDA_COLORS = mapOf(
    "Perkebunan"                    to Color(0xFFF59E0B),
    "Hutan Lahan Kering Primer"     to Color(0xFF15803D),
    "Hutan Lahan Kering Sekunder"   to Color(0xFF22C55E),
    "Hutan Rawa Primer"             to Color(0xFF0E7490),
    "Hutan Rawa Sekunder"           to Color(0xFF06B6D4),
    "Hutan Mangrove Primer"         to Color(0xFF1D4ED8),
    "Hutan Mangrove Sekunder"       to Color(0xFF3B82F6),
    "Hutan Tanaman"                 to Color(0xFF4ADE80),
    "Belukar"                       to Color(0xFF84CC16),
    "Belukar Rawa"                  to Color(0xFFA3E635),
    "Pertanian Lahan Kering"        to Color(0xFFFB923C),
    "Pertanian Lahan Kering Campur" to Color(0xFFF97316),
    "Sawah"                         to Color(0xFF34D399),
    "Tambak"                        to Color(0xFF2DD4BF),
    "Transmigrasi"                  to Color(0xFFE879F9),
    "Pemukiman"                     to Color(0xFFF43F5E),
    "Tanah Terbuka"                 to Color(0xFFD1D5DB),
    "Pertambangan"                  to Color(0xFF78716C),
    "Bandara / Pelabuhan"           to Color(0xFFA78BFA),
    "Tubuh Air"                     to Color(0xFF38BDF8),
    "Rawa"                          to Color(0xFF67E8F9)
)

private fun getLegendaColor(name: String): Color {
    LEGENDA_COLORS[name]?.let { return it }
    // Deterministic fallback based on name hash
    val hash = name.fold(0) { acc, c -> acc * 31 + c.code }
    val hue = ((hash and 0x7FFFFFFF) % 360).toFloat()
    return Color.hsl(hue, 0.65f, 0.55f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsBottomSheet(
    legendaItems: List<LegendaItem>,
    legendaFilters: Set<String>,
    onToggleFilter: (String) -> Unit,
    onResetFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    // Log untuk debugging
    android.util.Log.d("StatisticsBottomSheet", "📊 Composing with ${legendaItems.size} items")

    // Force recomposition when legendaItems changes
    LaunchedEffect(legendaItems.size) {
        android.util.Log.d("StatisticsBottomSheet", "🔄 Data changed! New size: ${legendaItems.size}")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Amber.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
        ) {
            item {
                Text(
                    "Distribusi Tutupan Lahan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                Text(
                    text = "Filter dan lihat distribusi tutupan lahan pada layer Random Points.",
                    fontSize = 13.sp,
                    color = LabelGray
                )
                Spacer(Modifier.height(16.dp))
            }

            // Pie chart section
            if (legendaItems.isNotEmpty()) {
                item {
                    DonutChart(
                        items = legendaItems,
                        filters = legendaFilters,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            } else {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Icon atau ilustrasi
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Amber.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "📊",
                                fontSize = 36.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Pilih Wilayah",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Navy
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Gunakan filter wilayah (Kabupaten/Kecamatan/Desa)\nuntuk melihat distribusi tutupan lahan di area tersebut.",
                            fontSize = 13.sp,
                            color = LabelGray,
                            modifier = Modifier.padding(horizontal = 32.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Filter section header
            item {
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "FILTER TUTUPAN LAHAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SectionAmber,
                            letterSpacing = 1.sp
                        )
                        Text(
                            "Filter layer Random Points berdasarkan kelas tutupan lahan.",
                            fontSize = 11.sp,
                            color = LabelGray
                        )
                    }
                    if (legendaFilters.isNotEmpty()) {
                        TextButton(onClick = onResetFilters) {
                            Text("Reset", fontSize = 12.sp, color = Amber, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            // Filter items
            if (legendaItems.isNotEmpty()) {
                items(legendaItems) { item ->
                    LegendaFilterRow(
                        item = item,
                        isChecked = legendaFilters.isEmpty() || legendaFilters.contains(item.name),
                        isFiltered = legendaFilters.isNotEmpty(),
                        onToggle = { onToggleFilter(item.name) }
                    )
                }
            } else {
                item {
                    Text(
                        "Tidak ada data kelas tutupan lahan.",
                        fontSize = 13.sp,
                        color = LabelGray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    items: List<LegendaItem>,
    filters: Set<String>,
    modifier: Modifier = Modifier
) {
    val displayItems = if (filters.isEmpty()) items else items.filter { filters.contains(it.name) }
    val total = displayItems.sumOf { it.count }.toFloat()

    if (total == 0f) return

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val strokeWidth = size.minDimension * 0.18f
            val radius = (size.minDimension - strokeWidth) / 2f
            val centerX = size.width / 2f
            val centerY = size.height / 2f

            var startAngle = -90f
            displayItems.forEach { item ->
                val sweep = (item.count / total) * 360f
                val color = getLegendaColor(item.name)
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep - 1f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweep
            }
        }

        // Center label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = total.toInt().toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
            Text(
                text = "titik",
                fontSize = 11.sp,
                color = LabelGray
            )
        }
    }
}

@Composable
private fun LegendaFilterRow(
    item: LegendaItem,
    isChecked: Boolean,
    isFiltered: Boolean,
    onToggle: () -> Unit
) {
    val color = getLegendaColor(item.name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = color,
                uncheckedColor = LabelGray.copy(alpha = 0.5f),
                checkmarkColor = Color.White
            ),
            modifier = Modifier.size(36.dp)
        )
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = item.name,
            fontSize = 13.sp,
            color = if (isChecked) Navy else LabelGray,
            fontWeight = if (isChecked && isFiltered) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${item.count}",
            fontSize = 12.sp,
            color = LabelGray,
            fontWeight = FontWeight.Normal
        )
    }
}
