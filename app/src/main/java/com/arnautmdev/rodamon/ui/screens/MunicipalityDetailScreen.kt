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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.ui.components.BackIcon
import com.arnautmdev.rodamon.ui.components.CheckIcon
import com.arnautmdev.rodamon.ui.components.HeartIcon
import com.arnautmdev.rodamon.ui.components.OsmMapView
import com.arnautmdev.rodamon.ui.components.StarIcon
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CatalanLocale = Locale.forLanguageTag("ca-ES")
private val DateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MunicipalityDetailScreen(
    item: MunicipalityWithRecord,
    onBack: () -> Unit,
    onMarkVisited: () -> Unit,
    onUnmarkVisitedConfirmed: () -> Unit,
    onDateChanged: (Long) -> Unit,
    onRatingChanged: (Float?) -> Unit,
    onNotesChanged: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    var showUnmarkDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var notesField by remember(item.id) {
        mutableStateOf(
            androidx.compose.ui.text.input.TextFieldValue(
                text = item.record.notes,
                selection = androidx.compose.ui.text.TextRange(item.record.notes.length)
            )
        )
    }

    LaunchedEffect(item.record.notes) {
        if (notesField.text != item.record.notes) {
            notesField = notesField.copy(
                text = item.record.notes,
                selection = androidx.compose.ui.text.TextRange(item.record.notes.length)
            )
        }
    }

    val popFormatted = remember(item.municipality.population) {
        NumberFormat.getIntegerInstance(CatalanLocale).format(item.municipality.population) + " hab"
    }
    val areaFormatted = remember(item.municipality.areaKm2) {
        NumberFormat.getNumberInstance(CatalanLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(item.municipality.areaKm2) + " km²"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Back row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBack)
                .padding(vertical = 4.dp, horizontal = 2.dp)
        ) {
            BackIcon(color = colors.textPrimary, size = 20.dp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Inici",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Comarca + Name + Check & Heart actions matching "02 · Fitxa municipal"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.comarca.uppercase(CatalanLocale),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (item.visited) colors.primary.copy(alpha = 0.14f) else colors.surfaceSecondary)
                        .clickable {
                            if (item.visited) showUnmarkDialog = true else onMarkVisited()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    CheckIcon(
                        color = if (item.visited) colors.primary else colors.textSecondary.copy(alpha = 0.6f),
                        size = 20.dp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (item.favorite) colors.primary.copy(alpha = 0.14f) else colors.surfaceSecondary)
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    HeartIcon(
                        color = colors.primary,
                        filled = item.favorite,
                        size = 20.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // OpenStreetMap view
        OsmMapView(
            lat = item.municipality.lat,
            lon = item.municipality.lon,
            municipalityName = item.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Split info bar: Població | Superfície
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceSecondary)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = "Població",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = popFormatted,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(colors.border)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = "Superfície",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = areaFormatted,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!item.visited) {
            Button(
                onClick = onMarkVisited,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Marcar com a visitat",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Marca aquest municipi com a visitat per registrar la data, valorar-lo i guardar notes personals.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        } else {
            // Data de visita (plain fixed text, clickable to edit)
            Text(
                text = "Data de visita",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            val dateText = item.record.visitDateEpochDay?.let {
                LocalDate.ofEpochDay(it).format(DateFmt)
            } ?: "Selecciona una data"

            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showDatePicker = true }
                    .padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Valoració (5 stars with half-star support)
            Text(
                text = "Valoració",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            val currentRating = item.record.rating ?: 0f
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (star in 1..5) {
                    val frac = (currentRating - (star - 1)).coerceIn(0f, 1f)
                    val fillFraction = when {
                        frac >= 0.75f -> 1f
                        frac >= 0.25f -> 0.5f
                        else -> 0f
                    }
                    Box(modifier = Modifier.size(32.dp)) {
                        StarIcon(
                            color = if (fillFraction > 0f) colors.primary else colors.textSecondary.copy(alpha = 0.55f),
                            fillFraction = fillFraction,
                            size = 32.dp
                        )
                        Row(modifier = Modifier.fillMaxSize()) {
                            // Left half -> star - 0.5
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable {
                                        val half = star - 0.5f
                                        onRatingChanged(if (currentRating == half) null else half)
                                    }
                            )
                            // Right half -> star
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable {
                                        val full = star.toFloat()
                                        onRatingChanged(if (currentRating == full) null else full)
                                    }
                            )
                        }
                    }
                }
                if (currentRating > 0f) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format(CatalanLocale, "%.1f/5", currentRating),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Notes (larger text + cursor/selection-aware formatting: bold, italic, links)
            val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
            var previewNotes by remember(item.id) { mutableStateOf(false) }

            fun applyWrap(prefix: String, suffix: String) {
                val sel = notesField.selection
                val start = sel.min.coerceIn(0, notesField.text.length)
                val end = sel.max.coerceIn(0, notesField.text.length)
                val before = notesField.text.substring(0, start)
                val selected = notesField.text.substring(start, end)
                val after = notesField.text.substring(end)
                val newText = before + prefix + selected + suffix + after
                val newCursor = if (selected.isEmpty()) {
                    start + prefix.length
                } else {
                    start + prefix.length + selected.length + suffix.length
                }
                notesField = androidx.compose.ui.text.input.TextFieldValue(
                    text = newText,
                    selection = androidx.compose.ui.text.TextRange(newCursor)
                )
                onNotesChanged(newText)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!previewNotes) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.surfaceSecondary)
                                .clickable { applyWrap("**", "**") }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("B", fontWeight = FontWeight.Bold, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.surfaceSecondary)
                                .clickable { applyWrap("*", "*") }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "I",
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.surfaceSecondary)
                                .clickable { applyWrap("https://", "") }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Enllaç", color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (notesField.text.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (previewNotes) colors.primary else colors.surfaceSecondary)
                                .clickable { previewNotes = !previewNotes }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (previewNotes) "Editar" else "Veure",
                                color = if (previewNotes) colors.onPrimary else colors.textPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                if (previewNotes) {
                    val annotated = remember(notesField.text, colors.primary) {
                        parseSimpleRichText(notesField.text, colors.primary)
                    }
                    androidx.compose.foundation.text.ClickableText(
                        text = annotated,
                        style = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        onClick = { offset ->
                            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                .firstOrNull()?.let { ann ->
                                    try {
                                        uriHandler.openUri(ann.item)
                                    } catch (_: Exception) {}
                                }
                        }
                    )
                } else {
                    if (notesField.text.isEmpty()) {
                        Text(
                            text = "Escriu els teus records (**negreta**, *cursiva*, https://...)",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary.copy(alpha = 0.75f)
                        )
                    }
                    BasicTextField(
                        value = notesField,
                        onValueChange = {
                            notesField = it
                            onNotesChanged(it.text)
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.primary),
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            TextButton(
                onClick = { showUnmarkDialog = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "Desmarcar com a visitat",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.textSecondary
                )
            }
        }
    }

    if (showUnmarkDialog) {
        AlertDialog(
            onDismissRequest = { showUnmarkDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Desmarcar municipi?",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Si desmarques ${item.name} com a visitat, s'eliminaran la data de visita, la valoració i les notes associades.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnmarkDialog = false
                        onUnmarkVisitedConfirmed()
                    }
                ) {
                    Text("Eliminar", color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnmarkDialog = false }) {
                    Text("Cancel·lar", color = colors.textSecondary)
                }
            }
        )
    }

    if (showDatePicker) {
        val todayEpochDay = LocalDate.now().toEpochDay()
        val initialMillis = (item.record.visitDateEpochDay ?: todayEpochDay) * 86_400_000L
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val day = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    return day <= todayEpochDay
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val selectedDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                            onDateChanged(selectedDay)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Guardar", color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel·lar", color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun parseSimpleRichText(
    input: String,
    linkColor: androidx.compose.ui.graphics.Color
): androidx.compose.ui.text.AnnotatedString {
    val pattern = Regex("""\*\*(.+?)\*\*|\*(.+?)\*|(https?://\S+)""")
    return androidx.compose.ui.text.buildAnnotatedString {
        var lastIndex = 0
        for (match in pattern.findAll(input)) {
            if (match.range.first > lastIndex) {
                append(input.substring(lastIndex, match.range.first))
            }
            val bold = match.groups[1]?.value
            val italic = match.groups[2]?.value
            val url = match.groups[3]?.value
            when {
                bold != null -> {
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold))
                    append(bold)
                    pop()
                }
                italic != null -> {
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
                    append(italic)
                    pop()
                }
                url != null -> {
                    pushStringAnnotation(tag = "URL", annotation = url)
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = linkColor,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )
                    )
                    append(url)
                    pop()
                    pop()
                }
            }
            lastIndex = match.range.last + 1
        }
        if (lastIndex < input.length) {
            append(input.substring(lastIndex))
        }
    }
}
