package com.gis.features.map.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gis.features.map.domain.model.BasemapOption
import com.gis.features.map.domain.model.BasemapType

private val Navy  = Color(0xFF182A45)
private val Amber = Color(0xFFF5AA1C)
private val Label = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasemapBottomSheet(
    selectedBasemap: BasemapOption,
    onBasemapSelected: (BasemapOption) -> Unit,
    onDismiss: () -> Unit
) {
    val groupedBasemaps = remember { BasemapOption.ALL_OPTIONS.groupBy { it.brand } }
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
            Text("Select Basemap", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(4.dp))
            Text("Choose the map style that fits your workflow.", fontSize = 13.sp, color = Label)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                groupedBasemaps.forEach { (brand, options) ->
                    item {
                        Column {
                            Text(
                                text = brand.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber.copy(alpha = 0.85f),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                options.forEach { option ->
                                    val isSelected = selectedBasemap.url == option.url
                                    BasemapRow(option, isSelected) { onBasemapSelected(option) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BasemapRow(option: BasemapOption, isSelected: Boolean, onClick: () -> Unit) {
    val borderMod = if (isSelected)
        Modifier.border(1.5.dp, Amber, RoundedCornerShape(12.dp))
    else
        Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(borderMod)
            .background(
                if (isSelected) Amber.copy(alpha = 0.06f) else Color(0xFFF8F9FB),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = option.icon, fontSize = 22.sp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.name,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) Navy else Color(0xFF334155)
            )
            Text(
                text = if (option.type == BasemapType.VECTOR) "Vector Style" else "Raster Tiles",
                fontSize = 12.sp,
                color = Label.copy(alpha = 0.8f)
            )
        }
        if (isSelected) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = Amber,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
