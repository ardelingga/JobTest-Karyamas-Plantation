package com.gis.features.map.presentation.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Satellite
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy  = Color(0xFF182A45)
private val Amber = Color(0xFFF5AA1C)
private val Label = Color(0xFF64748B)
private val SectionAmber = Color(0xFFF5AA1C).copy(alpha = 0.85f)

private data class LayerItem(
    val id: String,
    val label: String,
    val sublabel: String,
    val icon: ImageVector,
    val iconTint: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayerBottomSheet(
    visibleLayers: Set<String>,
    onToggleLayer: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val vectorLayers = listOf(
        LayerItem("desa_kalimantan", "Desa Kalimantan", "Vector tiles", Icons.Filled.Park,      Color(0xFF16A34A)),
        LayerItem("random_point",    "Random Points",   "Vector tiles", Icons.Filled.Apartment,  Color(0xFF2563EB))
    )
    val rasterLayers = listOf(
        LayerItem("desa_kalimantan_raster", "Desa Kalimantan", "WMS imagery", Icons.Filled.Satellite, Color(0xFF16A34A)),
        LayerItem("random_point_raster",    "Random Points",   "WMS imagery", Icons.Filled.Satellite, Color(0xFF2563EB))
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
        ) {
            Text("Layer Management", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Toggle between vector tiles and WMS imagery.",
                fontSize = 13.sp, color = Label
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                item {
                    SectionHeader("VECTOR TILES", "High-performance rendering")
                }
                items(vectorLayers) { layer ->
                    LayerRow(layer, visibleLayers, onToggleLayer)
                }
                item {
                    SectionHeader("WMS IMAGERY", "Server-rendered raster tiles")
                }
                items(rasterLayers) { layer ->
                    LayerRow(layer, visibleLayers, onToggleLayer)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 24.dp, bottom = 10.dp)) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SectionAmber,
            letterSpacing = 1.sp
        )
        Text(text = subtitle, fontSize = 11.sp, color = Label)
    }
}

@Composable
private fun LayerRow(
    layer: LayerItem,
    visibleLayers: Set<String>,
    onToggleLayer: (String) -> Unit
) {
    val isOn = visibleLayers.contains(layer.id)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(layer.iconTint.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(layer.icon, null, tint = layer.iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = layer.label,
                fontSize = 14.sp,
                fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isOn) Navy else Label
            )
            Text(text = layer.sublabel, fontSize = 11.sp, color = Label.copy(alpha = 0.7f))
        }
        Switch(
            checked = isOn,
            onCheckedChange = { onToggleLayer(layer.id) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Amber,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            ),
            modifier = Modifier.scale(0.85f)
        )
    }
}
