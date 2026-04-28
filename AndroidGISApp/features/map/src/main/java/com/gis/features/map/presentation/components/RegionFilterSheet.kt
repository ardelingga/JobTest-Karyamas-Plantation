package com.gis.features.map.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gis.features.map.domain.model.RegionFilter
import com.gis.features.map.domain.model.RegionItem

private val Navy      = Color(0xFF182A45)
private val Amber     = Color(0xFFF5AA1C)
private val LabelGray = Color(0xFF64748B)
private val SectionAmber = Color(0xFFF5AA1C).copy(alpha = 0.85f)
private val FieldBg = Color(0xFFF8F9FB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionFilterSheet(
    regionFilter: RegionFilter,
    kabupatenList: List<RegionItem>,
    kecamatanList: List<RegionItem>,
    desaList: List<RegionItem>,
    onSelectKabupaten: (RegionItem) -> Unit,
    onSelectKecamatan: (RegionItem) -> Unit,
    onSelectDesa: (RegionItem) -> Unit,
    onClearFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(bottom = 48.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Amber.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Amber,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Filter Wilayah", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
                    Text(
                        "Pilih wilayah untuk memfilter data pada peta.",
                        fontSize = 13.sp,
                        color = LabelGray
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            // Kabupaten dropdown
            CustomRegionDropdown(
                label = "Kabupaten / Kota",
                placeholder = "Semua Kabupaten/Kota",
                selected = regionFilter.kabupaten,
                items = kabupatenList,
                enabled = kabupatenList.isNotEmpty(),
                onSelect = onSelectKabupaten
            )

            Spacer(Modifier.height(14.dp))

            // Kecamatan dropdown
            CustomRegionDropdown(
                label = "Kecamatan",
                placeholder = if (regionFilter.kabupaten == null) "Pilih Kabupaten terlebih dahulu" else "Semua Kecamatan",
                selected = regionFilter.kecamatan,
                items = kecamatanList,
                enabled = regionFilter.kabupaten != null && kecamatanList.isNotEmpty(),
                onSelect = onSelectKecamatan
            )

            Spacer(Modifier.height(14.dp))

            // Desa dropdown
            CustomRegionDropdown(
                label = "Desa / Kelurahan",
                placeholder = if (regionFilter.kecamatan == null) "Pilih Kecamatan terlebih dahulu" else "Semua Desa",
                selected = regionFilter.desa,
                items = desaList,
                enabled = regionFilter.kecamatan != null && desaList.isNotEmpty(),
                onSelect = onSelectDesa
            )

            if (!regionFilter.isEmpty()) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = onClearFilter,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Reset Semua Filter", color = Amber, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun CustomRegionDropdown(
    label: String,
    placeholder: String,
    selected: String?,
    items: List<RegionItem>,
    enabled: Boolean,
    onSelect: (RegionItem) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "arrow rotation"
    )

    Column {
        // Label
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SectionAmber,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(6.dp))

        // Dropdown trigger
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (enabled) FieldBg else Color(0xFFF1F3F5))
                .border(
                    width = 1.5.dp,
                    color = if (expanded) Amber else if (enabled) Color(0xFFE2E8F0) else Color(
                        0xFFE2E8F0
                    ).copy(0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = enabled) { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected ?: placeholder,
                    fontSize = 15.sp,
                    fontWeight = if (selected != null) FontWeight.Medium else FontWeight.Normal,
                    color = if (enabled) {
                        if (selected != null) Navy else LabelGray
                    } else LabelGray.copy(0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (enabled) Amber else LabelGray.copy(0.5f),
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(rotationAngle)
                )
            }
        }

        // Dropdown menu
        AnimatedVisibility(
            visible = expanded && enabled,
            enter = fadeIn(tween(200)) + expandVertically(tween(300)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(250))
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                LazyColumn {
                    items(items) { item ->
                        val isSelected = item.name == selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(item)
                                    expanded = false
                                }
                                .background(if (isSelected) Amber.copy(0.08f) else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.name,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) Amber else Navy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Amber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (item != items.last()) {
                            HorizontalDivider(
                                color = Color(0xFFF1F3F5),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
