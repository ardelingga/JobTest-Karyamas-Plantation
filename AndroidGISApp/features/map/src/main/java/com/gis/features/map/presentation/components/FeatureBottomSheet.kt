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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gis.features.map.domain.model.GeoFeature
import org.maplibre.android.geometry.LatLng

private val Navy       = Color(0xFF182A45)
private val NavyLight  = Color(0xFF1E3554)
private val Amber      = Color(0xFFF5AA1C)
private val Label      = Color(0xFF64748B)
private val CardBg     = Color(0xFFF8F9FB)
private val DividerCol = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureBottomSheet(
    feature: GeoFeature?,
    location: LatLng? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val blockName = feature?.properties?.get("name")
        ?: feature?.properties?.get("block_name")
        ?: feature?.layerName?.replace("_", " ")?.capitalizeWords()
        ?: "Dropped Pin"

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Layer badge + close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Navy.copy(alpha = 0.07f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = feature?.layerName?.replace("_", " ")?.uppercase() ?: "DROPPED PIN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy.copy(alpha = 0.7f),
                        letterSpacing = 0.8.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.Close, null, tint = Label, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(8.dp))

            // Title
            Text(text = blockName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)

            // Coordinates
            location?.let {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBg, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Place, null, tint = Amber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = String.format("%.6f,  %.6f", it.latitude, it.longitude),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                        color = Navy
                    )
                }
            }

            // Attributes
            if (feature != null) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = DividerCol)
                Text(
                    text = "DETAILS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Amber.copy(alpha = 0.85f),
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    feature.properties.forEach { (key, value) ->
                        if (key !in listOf("name", "block_name")) {
                            AttributeRow(label = key.replace("_", " ").capitalizeWords(), value = value)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 13.sp, color = Label, modifier = Modifier.weight(0.45f))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Navy, modifier = Modifier.weight(0.55f))
    }
}

private fun String.capitalizeWords() =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
