package com.arnautmdev.rodamon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnautmdev.rodamon.data.model.MainTab
import com.arnautmdev.rodamon.data.repository.ExportImportManager
import com.arnautmdev.rodamon.data.repository.RodamonRepository
import com.arnautmdev.rodamon.ui.components.HomeIcon
import com.arnautmdev.rodamon.ui.components.ProfileIcon
import com.arnautmdev.rodamon.ui.components.TrophyIcon
import com.arnautmdev.rodamon.ui.screens.AchievementsScreen
import com.arnautmdev.rodamon.ui.screens.HomeScreen
import com.arnautmdev.rodamon.ui.screens.MunicipalityDetailScreen
import com.arnautmdev.rodamon.ui.screens.ProfileScreen
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import com.arnautmdev.rodamon.ui.theme.RodamónTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = RodamonRepository(applicationContext)
        setContent {
            val themeMode by repository.themeMode.collectAsState()
            RodamónTheme(themeMode = themeMode) {
                RodamonApp(repository = repository)
            }
        }
    }
}

@Composable
private fun RodamonApp(repository: RodamonRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val municipalities by repository.municipalities.collectAsState()
    val achievements by repository.achievements.collectAsState()
    val stats by repository.stats.collectAsState()
    val themeMode by repository.themeMode.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeMunicipalityId by remember { mutableStateOf<String?>(null) }
    var showFavorites by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var pendingImportCount by remember { mutableStateOf(0) }

    val searchResults = remember(searchQuery, municipalities) {
        repository.searchMunicipalities(searchQuery)
    }

    // Discrete notification when an achievement is unlocked automatically
    LaunchedEffect(Unit) {
        repository.unlockedEvents.collect { ach ->
            snackbarHostState.showSnackbar("Assoliment desbloquejat: ${ach.title}")
        }
    }

    // SAF JSON Export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = repository.exportToJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    snackbarHostState.showSnackbar("Dades exportades correctament.")
                } catch (_: Exception) {
                    snackbarHostState.showSnackbar("No s'han pogut exportar les dades.")
                }
            }
        }
    }

    // SAF JSON Import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: throw IllegalArgumentException("Fitxer buit")

                    val validation = ExportImportManager.parseAndValidate(json)
                    validation.onSuccess { payload ->
                        pendingImportJson = json
                        pendingImportCount = payload.records.size
                    }.onFailure { err ->
                        snackbarHostState.showSnackbar(err.message ?: "Fitxer JSON no vàlid.")
                    }
                } catch (_: Exception) {
                    snackbarHostState.showSnackbar("Error en llegir el fitxer seleccionat.")
                }
            }
        }
    }

    BackHandler(enabled = activeMunicipalityId != null || showFavorites) {
        if (activeMunicipalityId != null) {
            activeMunicipalityId = null
        } else {
            showFavorites = false
        }
    }

    val colors = RodamonThemeTokens.colors

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (activeMunicipalityId == null && !showFavorites) {
                RodamonBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        val detailItem = activeMunicipalityId?.let { id ->
            municipalities.find { it.id == id }
        }

        if (detailItem != null) {
            MunicipalityDetailScreen(
                item = detailItem,
                onBack = { activeMunicipalityId = null },
                onMarkVisited = { repository.markVisited(detailItem.id) },
                onUnmarkVisitedConfirmed = { repository.unmarkVisitedAndClear(detailItem.id) },
                onDateChanged = { epochDay -> repository.updateVisitDate(detailItem.id, epochDay) },
                onRatingChanged = { rating -> repository.updateRating(detailItem.id, rating) },
                onNotesChanged = { notes -> repository.updateNotes(detailItem.id, notes) },
                onToggleFavorite = { repository.toggleFavorite(detailItem.id) },
                modifier = contentModifier
            )
        } else if (showFavorites) {
            com.arnautmdev.rodamon.ui.screens.FavoritesScreen(
                favorites = municipalities.filter { it.favorite },
                onBack = { showFavorites = false },
                onSelectMunicipality = { item -> activeMunicipalityId = item.id },
                modifier = contentModifier
            )
        } else {
            when (currentTab) {
                MainTab.HOME -> HomeScreen(
                    municipalities = municipalities,
                    stats = stats,
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectMunicipality = { item -> activeMunicipalityId = item.id },
                    onOpenFavorites = { showFavorites = true },
                    modifier = contentModifier
                )
                MainTab.ACHIEVEMENTS -> AchievementsScreen(
                    achievements = achievements,
                    modifier = contentModifier
                )
                MainTab.PROFILE -> ProfileScreen(
                    municipalities = municipalities,
                    stats = stats,
                    themeMode = themeMode,
                    onThemeModeSelected = { repository.setThemeMode(it) },
                    onExportClick = { exportLauncher.launch("rodamon-dades.json") },
                    onImportClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = contentModifier
                )
            }
        }
    }

    // Confirmation dialog before overwriting data on import
    val jsonToImport = pendingImportJson
    if (jsonToImport != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Substituir les dades actuals?",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "S'han trobat $pendingImportCount registres compatibles. Vols substituir les dades actuals per les d'aquest fitxer?",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingImportJson = null
                        val result = repository.importFromJson(jsonToImport)
                        scope.launch {
                            result.onSuccess { count ->
                                snackbarHostState.showSnackbar("S'han importat $count registres.")
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Error en importar.")
                            }
                        }
                    }
                ) {
                    Text("Importar", color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text("Cancel·lar", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun RodamonBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    val colors = RodamonThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val itemColor = if (selected) colors.primary else colors.textSecondary.copy(alpha = 0.7f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (tab) {
                        MainTab.HOME -> HomeIcon(color = itemColor, size = 21.dp)
                        MainTab.ACHIEVEMENTS -> TrophyIcon(color = itemColor, size = 21.dp)
                        MainTab.PROFILE -> ProfileIcon(color = itemColor, size = 21.dp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = itemColor
                    )
                }
            }
        }
    }
}
