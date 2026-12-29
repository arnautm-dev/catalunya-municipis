package com.arnautmdev.rodamon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.data.model.UserStats
import com.arnautmdev.rodamon.ui.components.CataloniaMap
import com.arnautmdev.rodamon.ui.components.SearchIcon
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    municipalities: List<MunicipalityWithRecord>,
    stats: UserStats,
    searchQuery: String,
    searchResults: List<MunicipalityWithRecord>,
    onSearchQueryChange: (String) -> Unit,
    onSelectMunicipality: (MunicipalityWithRecord) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    val scope = rememberCoroutineScope()
    var focusRequestId by remember { mutableStateOf<String?>(null) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showRuletaDialog by remember { mutableStateOf<Boolean>(false) }
    var mysteryDestination by remember { mutableStateOf<MunicipalityWithRecord?>(null) }
    var isSpinning by remember { mutableStateOf(false) }
    var rollingDisplayTitle by remember { mutableStateOf("") }

    val percentage = if (stats.totalMunicipalities > 0) {
        (stats.visitedCount * 100f / stats.totalMunicipalities).toInt()
    } else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 12.dp)
    ) {
        // Header matching original style
        Text(
            text = "rodamón",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.primary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Catalunya, municipi a municipi.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Ruleta Viatgera card with rolling roulette slot-machine animation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceSecondary)
                .border(1.dp, colors.primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .clickable(enabled = !isSpinning) {
                    scope.launch {
                        isSpinning = true
                        val unvisited = municipalities.filter { !it.visited }
                        val pool = unvisited.ifEmpty { municipalities }
                        if (pool.isNotEmpty()) {
                            val rollDelays = listOf(50L, 70L, 95L, 125L, 160L, 210L, 270L, 350L, 450L)
                            for (delayMs in rollDelays) {
                                rollingDisplayTitle = municipalities.random().name
                                delay(delayMs)
                            }
                            val target = pool.random()
                            rollingDisplayTitle = target.name
                            delay(300)
                            mysteryDestination = target
                            showRuletaDialog = true
                        }
                        isSpinning = false
                    }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Destí aleatori (Ruleta Viatgera)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tria un nou municipi al mapa",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Text(
                    text = "Gira ➔",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Explora el mapa",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Search bar + Favorites button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SearchIcon(color = colors.textSecondary, size = 16.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cerca un municipi...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary.copy(alpha = 0.8f)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.textPrimary
                            ),
                            cursorBrush = SolidColor(colors.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "✕",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable { onSearchQueryChange("") }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenFavorites),
                contentAlignment = Alignment.Center
            ) {
                com.arnautmdev.rodamon.ui.components.HeartIcon(
                    color = colors.primary,
                    filled = stats.favoriteCount > 0,
                    size = 20.dp
                )
            }
        }

        // Search results dropdown
        if (searchQuery.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            ) {
                if (searchResults.isEmpty()) {
                    Text(
                        text = "No s'ha trobat cap municipi per a «$searchQuery».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    LazyColumn {
                        items(searchResults, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedId = item.id
                                        focusRequestId = item.id
                                        onSearchQueryChange("")
                                        onSelectMunicipality(item)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = item.comarca,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (item.visited) colors.primary else colors.border)
                                )
                            }
                            HorizontalDivider(color = colors.border.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Map container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceSecondary)
                .padding(12.dp)
        ) {
            CataloniaMap(
                municipalities = municipalities,
                selectedMunicipalityId = selectedId,
                focusRequestId = focusRequestId,
                onFocusConsumed = { focusRequestId = null },
                onMunicipalitySelected = { item ->
                    selectedId = item.id
                    onSelectMunicipality(item)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Legend
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Visitats",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.mapPending)
                            .border(1.dp, colors.mapComarcaBorder, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pendents",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dark green summary card
        val progress = if (stats.totalMunicipalities > 0) {
            stats.visitedCount.toFloat() / stats.totalMunicipalities.toFloat()
        } else 0f

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primary)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "EL TEU RECORREGUT",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.onPrimary.copy(alpha = 0.78f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stats.visitedCount.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = colors.onPrimary
                )
                Text(
                    text = "de ${stats.totalMunicipalities} municipis visitats ($percentage%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colors.onPrimary.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.onPrimary)
                )
            }
        }
    }

    if (isSpinning) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(text = "Ruleta Viatgera", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Seleccionant destí aleatori...",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = rollingDisplayTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.primary
                    )
                }
            },
            confirmButton = {},
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (showRuletaDialog && mysteryDestination != null) {
        val dest = mysteryDestination!!
        AlertDialog(
            onDismissRequest = { showRuletaDialog = false },
            title = {
                Column {
                    Text(text = "Destí aleatori trobat", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Seleccionat per la Ruleta Viatgera", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSecondary)
                        .padding(16.dp)
                ) {
                    Text(
                        text = dest.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Comarca: ${dest.comarca}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (dest.visited) "Municipi ja visitat" else "Municipi pendent d'explorar",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (dest.visited) colors.primary else colors.textSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRuletaDialog = false
                        selectedId = dest.id
                        onSelectMunicipality(dest)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                ) {
                    Text("Veure al mapa", color = colors.onPrimary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            showRuletaDialog = false
                            isSpinning = true
                            val unvisited = municipalities.filter { !it.visited }
                            val pool = unvisited.ifEmpty { municipalities }
                            if (pool.isNotEmpty()) {
                                val rollDelays = listOf(50L, 70L, 95L, 125L, 160L, 210L, 270L, 350L, 450L)
                                for (delayMs in rollDelays) {
                                    rollingDisplayTitle = municipalities.random().name
                                    delay(delayMs)
                                }
                                val target = pool.random()
                                rollingDisplayTitle = target.name
                                delay(300)
                                mysteryDestination = target
                                showRuletaDialog = true
                            }
                            isSpinning = false
                        }
                    }
                ) {
                    Text("Tirar de nou", color = colors.primary)
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}
