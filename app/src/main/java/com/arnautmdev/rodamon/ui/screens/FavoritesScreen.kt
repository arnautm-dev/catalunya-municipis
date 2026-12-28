package com.arnautmdev.rodamon.ui.screens

import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.PathParser
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.ui.components.BackIcon
import com.arnautmdev.rodamon.ui.components.HeartIcon
import com.arnautmdev.rodamon.ui.components.StarIcon
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.hypot

private const val FAV_MIN_LAT = 40.52
private const val FAV_MAX_LAT = 42.86
private const val FAV_MIN_LON = 0.15
private const val FAV_MAX_LON = 3.34
private val FavDateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private data class MiniPoly(val path: Path, val bounds: RectF, val cx: Float, val cy: Float)

@Composable
fun FavoritesScreen(
    favorites: List<MunicipalityWithRecord>,
    onBack: () -> Unit,
    onSelectMunicipality: (MunicipalityWithRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = RodamonThemeTokens.colors
    var svgPolys by remember { mutableStateOf<Pair<List<MiniPoly>, RectF>?>(null) }

    LaunchedEffect(Unit) {
        svgPolys = withContext(Dispatchers.Default) {
            val list = mutableListOf<MiniPoly>()
            val total = RectF(Float.MAX_VALUE, Float.MAX_VALUE, Float.MIN_VALUE, Float.MIN_VALUE)
            context.assets.open("mapa_catalunya.svg").use { input ->
                val factory = XmlPullParserFactory.newInstance()
                val parser = factory.newPullParser()
                parser.setInput(input, "UTF-8")
                var ev = parser.eventType
                while (ev != XmlPullParser.END_DOCUMENT) {
                    if (ev == XmlPullParser.START_TAG && parser.name == "path") {
                        val id = parser.getAttributeValue(null, "id") ?: ""
                        val d = parser.getAttributeValue(null, "d")
                        if (id != "path6" && !d.isNullOrBlank()) {
                            try {
                                val ap = PathParser.createPathFromPathData(d)
                                val b = RectF()
                                ap.computeBounds(b, true)
                                if (b.width() > 0.1f && b.height() > 0.1f) {
                                    list.add(MiniPoly(Path().apply { asAndroidPath().set(ap) }, b, b.centerX(), b.centerY()))
                                    if (b.left < total.left) total.left = b.left
                                    if (b.top < total.top) total.top = b.top
                                    if (b.right > total.right) total.right = b.right
                                    if (b.bottom > total.bottom) total.bottom = b.bottom
                                }
                            } catch (_: Exception) {}
                        }
                    }
                    ev = parser.next()
                }
            }
            list to total
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp)
    ) {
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

        Text(
            text = "Favorits",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Els teus municipis preferits de Catalunya.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HeartIcon(color = colors.textSecondary.copy(alpha = 0.6f), filled = false, size = 32.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Encara no tens favorits",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Prem el cor a la fitxa d'un municipi per afegir-lo aquí.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(favorites, key = { it.id }) { item ->
                    val miniPoly = remember(svgPolys, item.id) {
                        val (list, bounds) = svgPolys ?: return@remember null
                        val nx = ((item.municipality.lon - FAV_MIN_LON) / (FAV_MAX_LON - FAV_MIN_LON)).toFloat()
                        val ny = ((FAV_MAX_LAT - item.municipality.lat) / (FAV_MAX_LAT - FAV_MIN_LAT)).toFloat()
                        val tx = bounds.left + nx * bounds.width()
                        val ty = bounds.top + ny * bounds.height()
                        list.minByOrNull { hypot(it.cx - tx, it.cy - ty) }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .clickable { onSelectMunicipality(item) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Municipality border minimap
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surfaceSecondary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (miniPoly != null) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                    val b = miniPoly.bounds
                                    val s = minOf(
                                        size.width / b.width().coerceAtLeast(0.1f),
                                        size.height / b.height().coerceAtLeast(0.1f)
                                    )
                                    val ox = (size.width - b.width() * s) / 2f - b.left * s
                                    val oy = (size.height - b.height() * s) / 2f - b.top * s
                                    withTransform({
                                        translate(left = ox, top = oy)
                                        scale(scaleX = s, scaleY = s, pivot = androidx.compose.ui.geometry.Offset.Zero)
                                    }) {
                                        drawPath(miniPoly.path, color = colors.primary)
                                        drawPath(
                                            miniPoly.path,
                                            color = colors.textPrimary.copy(alpha = 0.35f),
                                            style = Stroke(width = 0.8f / s, join = StrokeJoin.Round)
                                        )
                                    }
                                }
                            } else {
                                HeartIcon(color = colors.primary, filled = true, size = 22.dp)
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.comarca.uppercase(Locale.forLanguageTag("ca-ES")),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // Rating with half-stars
                            val rating = item.record.rating
                            if (rating != null && rating > 0f) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    for (s in 1..5) {
                                        val frac = (rating - (s - 1)).coerceIn(0f, 1f)
                                        StarIcon(
                                            color = colors.primary,
                                            fillFraction = if (frac >= 0.75f) 1f else if (frac >= 0.25f) 0.5f else 0f,
                                            size = 14.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format(Locale.forLanguageTag("ca-ES"), "%.1f", rating),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            val dateEpoch = item.record.visitDateEpochDay
                            if (item.visited && dateEpoch != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Visitat el ${LocalDate.ofEpochDay(dateEpoch).format(FavDateFmt)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            } else if (!item.visited) {
                                Text(
                                    text = "Pendent de visitar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
