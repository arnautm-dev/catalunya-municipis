package com.arnautmdev.rodamon.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as GCanvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.graphics.PathParser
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.data.model.ThemeMode
import com.arnautmdev.rodamon.data.model.UserStats
import com.arnautmdev.rodamon.ui.components.ShareIcon
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(
    municipalities: List<MunicipalityWithRecord>,
    stats: UserStats,
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    val context = LocalContext.current

    val percentage = if (stats.totalMunicipalities > 0) {
        (stats.visitedCount * 100f / stats.totalMunicipalities).toInt()
    } else 0

    val rankTitle = when {
        stats.visitedCount >= 100 -> "Llegendari Rodamón"
        stats.visitedCount >= 60 -> "Mestre del territori"
        stats.visitedCount >= 30 -> "Explorador avançat"
        stats.visitedCount >= 15 -> "Explorador intrèpid"
        stats.visitedCount >= 5 -> "Excursionista regular"
        else -> "Iniciat"
    }

    val rankDesc = when {
        stats.visitedCount >= 100 -> "Ets una autèntica llegenda de Catalunya."
        stats.visitedCount >= 60 -> "Coneixes pràcticament cada racó del país."
        stats.visitedCount >= 30 -> "El teu mapa compta amb un progrés excel·lent."
        stats.visitedCount >= 15 -> "Ja tens molt camí fet, continua així."
        stats.visitedCount >= 5 -> "Els caps de setmana són ideals per descobrir món."
        else -> "Comença la teua gran aventura pel territori."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Perfil",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "El teu perfil local en aquest dispositiu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            // Share image icon button with actual SVG Catalonia map rendering
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceSecondary)
                    .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .clickable {
                        val uri = generateProgressImage(context, stats, rankTitle, percentage, municipalities)
                        if (uri != null) {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartir progrés amb mapa"))
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                ShareIcon(
                    color = colors.primary,
                    size = 20.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Explorer Rank Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceSecondary)
                .border(1.dp, colors.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            Text(
                text = "TÍTOL D'EXPLORADOR",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rankTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = rankDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Progrés global: $percentage% completat (${stats.visitedCount} de ${stats.totalMunicipalities} municipis)",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary stats grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primary)
                .padding(18.dp)
        ) {
            Text(
                text = "RESUM PERSONAL",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.onPrimary.copy(alpha = 0.78f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCell(
                    value = stats.visitedCount.toString(),
                    label = "Municipis visitats",
                    modifier = Modifier.weight(1f)
                )
                StatCell(
                    value = stats.favoriteCount.toString(),
                    label = "Favorits",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCell(
                    value = stats.exploredComarquesCount.toString(),
                    label = "Comarques explorades",
                    modifier = Modifier.weight(1f)
                )
                StatCell(
                    value = "${stats.unlockedAchievementsCount}/${stats.totalAchievements}",
                    label = "Assoliments",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Theme preference
        Text(
            text = "Tema de l'aplicació",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceSecondary)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThemeMode.entries.forEach { mode ->
                val selected = mode == themeMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) colors.surface else colors.surfaceSecondary)
                        .clickable { onThemeModeSelected(mode) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) colors.primary else colors.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Data management
        Text(
            text = "Gestió de dades",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Exporta o importa el teu progrés en format JSON.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onExportClick,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Exportar dades", color = colors.onPrimary)
            }
            OutlinedButton(
                onClick = onImportClick,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Importar dades", color = colors.primary)
            }
        }
    }
}

@Composable
private fun StatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onPrimary.copy(alpha = 0.8f)
        )
    }
}

private fun generateProgressImage(context: Context, stats: UserStats, rankTitle: String, percentage: Int, municipalities: List<MunicipalityWithRecord>): Uri? {
    return try {
        val width = 1080
        val height = 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = GCanvas(bitmap)

        // Background color
        canvas.drawColor(Color.parseColor("#E9EDE5"))

        val paint = Paint().apply {
            isAntiAlias = true
        }

        // Main background card
        paint.color = Color.parseColor("#344C3D")
        val rect = RectF(40f, 40f, width - 40f, height - 40f)
        canvas.drawRoundRect(rect, 36f, 36f, paint)

        // Title
        paint.color = Color.WHITE
        paint.textSize = 64f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("RODAMÓN", 80f, 130f, paint)

        // Subtitle
        paint.textSize = 28f
        paint.alpha = 200
        canvas.drawText("Mapa i Progrés de Catalunya", 80f, 175f, paint)
        paint.alpha = 255

        // Explorer title badge
        paint.color = Color.parseColor("#A3AE91")
        paint.textSize = 24f
        canvas.drawText("TÍTOL: $rankTitle ($percentage%)", 80f, 230f, paint)

        // Map Box Container
        paint.color = Color.parseColor("#26382D")
        val mapBoxRect = RectF(80f, 260f, width - 80f, 1020f)
        canvas.drawRoundRect(mapBoxRect, 24f, 24f, paint)

        // Draw actual Catalonia SVG map paths
        val inputStream = context.assets.open("mapa_catalunya.svg")
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser()
        parser.setInput(inputStream, "UTF-8")

        val svgWidth = 425f
        val svgHeight = 400f
        val scaleX = mapBoxRect.width() / svgWidth
        val scaleY = (mapBoxRect.height() - 80f) / svgHeight
        val scale = minOf(scaleX, scaleY) * 0.96f

        val offsetX = mapBoxRect.left + (mapBoxRect.width() - svgWidth * scale) / 2f
        val offsetY = mapBoxRect.top + 60f + (mapBoxRect.height() - 80f - svgHeight * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        var event = parser.eventType
        var index = 0
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "path") {
                val id = parser.getAttributeValue(null, "id") ?: ""
                val d = parser.getAttributeValue(null, "d")
                if (id != "path6" && !d.isNullOrBlank()) {
                    try {
                        val path = PathParser.createPathFromPathData(d)
                        if (path != null) {
                            val isVisited = index < municipalities.size && municipalities[index].visited

                            paint.style = Paint.Style.FILL
                            paint.color = if (isVisited) Color.parseColor("#344C3D") else Color.parseColor("#E9EDE5")
                            canvas.drawPath(path, paint)

                            paint.style = Paint.Style.STROKE
                            paint.strokeWidth = 0.6f
                            paint.color = Color.parseColor("#A3AE91")
                            canvas.drawPath(path, paint)

                            index++
                        }
                    } catch (_: Exception) {}
                }
            }
            event = parser.next()
        }
        inputStream.close()
        canvas.restore()

        // Map label inside container
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = 24f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("MAPA DE CATALUNYA · VISITATS EN VERD", 120f, 310f, paint)

        // Metrics section below map
        paint.color = Color.parseColor("#26382D")
        val statsRect = RectF(80f, 1060f, width - 80f, 1410f)
        canvas.drawRoundRect(statsRect, 24f, 24f, paint)

        paint.color = Color.WHITE
        paint.textSize = 32f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("Resum del Territori", 120f, 1125f, paint)

        paint.textSize = 28f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Municipis visitats: ${stats.visitedCount} / ${stats.totalMunicipalities} ($percentage%)", 120f, 1190f, paint)
        canvas.drawText("Comarques explorades: ${stats.exploredComarquesCount} / ${stats.totalComarques}", 120f, 1250f, paint)
        canvas.drawText("Assoliments desbloquejats: ${stats.unlockedAchievementsCount} / ${stats.totalAchievements}", 120f, 1310f, paint)

        paint.color = Color.parseColor("#A3AE91")
        paint.textSize = 22f
        canvas.drawText("Catalunya, municipi a municipi - Rodamón", 120f, 1375f, paint)

        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = File(cachePath, "rodamon_progres_mapa.png")
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
