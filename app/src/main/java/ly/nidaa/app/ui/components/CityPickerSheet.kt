package ly.nidaa.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.model.LibyaRegion
import ly.nidaa.app.domain.model.LibyanCity
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularSmallStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    selectedCityId: String,
    useExactGps: Boolean,
    isDetectingGps: Boolean,
    gpsStatusMessage: String?,
    onDismiss: () -> Unit,
    onCitySelected: (LibyanCity) -> Unit,
    onRequestGps: () -> Unit
) {
    val c = NidaaTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var regionFilter by remember { mutableStateOf<LibyaRegion?>(null) }

    val results = remember(query, regionFilter) {
        LibyanCitiesCatalog.search(query, regionFilter)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مدن وبلدات ليبيا",
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.textPrimary
                    )
                    Text(
                        text = "${LibyanCitiesCatalog.cities.size} مدينة محلية • تعمل دون إنترنت",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.tealContainer)
                        .border(1.dp, c.teal.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable(enabled = !isDetectingGps, onClick = onRequestGps)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isDetectingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = c.tealText
                            )
                        } else {
                            Icon(
                                imageVector = NidaaIcons.GpsCrosshair,
                                contentDescription = null,
                                tint = c.tealText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "GPS محلي",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.tealText
                        )
                    }
                }
            }

            if (!gpsStatusMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceElevated)
                        .border(1.dp, c.teal.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = gpsStatusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.tealText
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "ابحث عن مدينة أو بلدة (مثال: شحات، طرابلس، سبها)",
                        color = c.textMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = NidaaIcons.Search,
                        contentDescription = null,
                        tint = c.goldText,
                        modifier = Modifier.size(18.dp)
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = c.gold,
                    unfocusedBorderColor = c.surfaceBorder,
                    focusedTextColor = c.textPrimary,
                    unfocusedTextColor = c.textPrimary,
                    focusedContainerColor = c.surfaceElevated,
                    unfocusedContainerColor = c.surfaceElevated
                )
            )

            Spacer(Modifier.height(10.dp))

            // Region filter pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options: List<Pair<LibyaRegion?, String>> = listOf(
                    null to "الكل",
                    LibyaRegion.EAST to "الشرق",
                    LibyaRegion.WEST to "الغرب",
                    LibyaRegion.SOUTH to "الجنوب"
                )
                options.forEach { (region, label) ->
                    val selected = regionFilter == region
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) c.goldContainer else c.surfaceElevated)
                            .border(
                                1.dp,
                                if (selected) c.gold else c.surfaceBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { regionFilter = region }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) c.goldText else c.textSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.id }) { city ->
                    val isSelected = city.id == selectedCityId && !useExactGps
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) c.goldContainer else c.surfaceElevated.copy(alpha = 0.7f))
                            .border(
                                1.dp,
                                if (isSelected) c.gold else c.surfaceBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onCitySelected(city)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = NidaaIcons.LocationPin,
                                contentDescription = null,
                                tint = if (isSelected) c.goldText else c.tealText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = city.nameAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) c.goldText else c.textPrimary
                                )
                                Text(
                                    text = "${city.region.titleAr} • ${String.format(Locale.US, "%.2f°N  %.2f°E", city.latitude, city.longitude)}",
                                    style = TabularSmallStyle,
                                    color = c.textMuted
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = NidaaIcons.CheckCircle,
                                contentDescription = null,
                                tint = c.goldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
