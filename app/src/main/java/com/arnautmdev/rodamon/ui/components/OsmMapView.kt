package com.arnautmdev.rodamon.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TILE_SIZE = 256
private val TILE_SEMAPHORE = Semaphore(4)

private fun lonToWorldX(lon: Double, zoom: Int): Double =
    (lon + 180.0) / 360.0 * (1 shl zoom) * TILE_SIZE

private fun latToWorldY(lat: Double, zoom: Int): Double {
    val rad = Math.toRadians(lat.coerceIn(-85.0511, 85.0511))
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * (1 shl zoom) * TILE_SIZE
}

private fun worldXToLon(wx: Double, zoom: Int): Double =
    wx / ((1 shl zoom) * TILE_SIZE) * 360.0 - 180.0

private fun worldYToLat(wy: Double, zoom: Int): Double {
    val n = PI - 2.0 * PI * wy / ((1 shl zoom) * TILE_SIZE)
    return Math.toDegrees(kotlin.math.atan(sinh(n)))
}

private fun downloadTile(key: String): Bitmap? {
    val urls = listOf(
        "https://tile.openstreetmap.org/$key.png",
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/$key.png"
    )
    for (urlStr in urls) {
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", "RodamonAndroidApp/1.0 (https://github.com/arnautmdev/rodamon)")
            }
            if (conn.responseCode == 200) {
                val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) return bmp
            }
            conn.disconnect()
        } catch (_: Exception) {
            // Try fallback URL
        }
    }
    return null
}

@Composable
fun OsmMapView(
    lat: Double,
    lon: Double,
    municipalityName: String,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    var zoom by remember(lat, lon) { mutableIntStateOf(13) }
    var centerLat by remember(lat, lon) { mutableDoubleStateOf(lat) }
    var centerLon by remember(lat, lon) { mutableDoubleStateOf(lon) }
    var zoomAccumulator by remember { mutableFloatStateOf(1f) }
    var viewW by remember { mutableIntStateOf(600) }
    var viewH by remember { mutableIntStateOf(400) }
    var isOffline by remember { mutableStateOf(false) }

    val tileCache = remember { mutableStateMapOf<String, Bitmap>() }
    val inFlight = remember { mutableStateMapOf<String, Boolean>() }

    val centerWX = lonToWorldX(centerLon, zoom)
    val centerWY = latToWorldY(centerLat, zoom)

    val minTileX = floor((centerWX - viewW / 2.0) / TILE_SIZE).toInt()
    val maxTileX = ceil((centerWX + viewW / 2.0) / TILE_SIZE).toInt()
    val minTileY = floor((centerWY - viewH / 2.0) / TILE_SIZE).toInt()
    val maxTileY = ceil((centerWY + viewH / 2.0) / TILE_SIZE).toInt()

    // Fetch all visible tiles with controlled concurrency & automatic CartoDB fallback
    LaunchedEffect(minTileX, maxTileX, minTileY, maxTileY, zoom) {
        val maxIdx = (1 shl zoom) - 1
        var anyMissing = false
        for (tx in minTileX..maxTileX) {
            for (ty in minTileY..maxTileY) {
                if (ty < 0 || ty > maxIdx) continue
                val wrappedTx = ((tx % (maxIdx + 1)) + (maxIdx + 1)) % (maxIdx + 1)
                val key = "$zoom/$wrappedTx/$ty"
                if (tileCache.containsKey(key) || inFlight[key] == true) continue
                anyMissing = true
                inFlight[key] = true
                launch(Dispatchers.IO) {
                    val bmp = TILE_SEMAPHORE.withPermit {
                        downloadTile(key)
                    }
                    withContext(Dispatchers.Main) {
                        inFlight.remove(key)
                        if (bmp != null) {
                            tileCache[key] = bmp
                            isOffline = false
                        } else if (tileCache.isEmpty()) {
                            isOffline = true
                        }
                    }
                }
            }
        }
        if (!anyMissing) isOffline = false
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceSecondary)
            .clipToBounds()
            .onSizeChanged {
                if (it.width > 0) viewW = it.width
                if (it.height > 0) viewH = it.height
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(zoom) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val curWX = lonToWorldX(centerLon, zoom) - pan.x.toDouble()
                        val curWY = latToWorldY(centerLat, zoom) - pan.y.toDouble()
                        centerLon = worldXToLon(curWX, zoom)
                        centerLat = worldYToLat(curWY, zoom).coerceIn(-85.0, 85.0)

                        zoomAccumulator *= gestureZoom
                        if (zoomAccumulator >= 1.35f && zoom < 18) {
                            zoom += 1
                            zoomAccumulator = 1f
                        } else if (zoomAccumulator <= 0.72f && zoom > 3) {
                            zoom -= 1
                            zoomAccumulator = 1f
                        }
                    }
                }
        ) {
            val maxIdx = (1 shl zoom) - 1
            val halfW = size.width / 2.0
            val halfH = size.height / 2.0

            for (tx in minTileX..maxTileX) {
                for (ty in minTileY..maxTileY) {
                    if (ty < 0 || ty > maxIdx) continue
                    val wrappedTx = ((tx % (maxIdx + 1)) + (maxIdx + 1)) % (maxIdx + 1)
                    val key = "$zoom/$wrappedTx/$ty"
                    val bmp = tileCache[key] ?: continue

                    val left = (tx * TILE_SIZE - centerWX + halfW).roundToInt()
                    val top = (ty * TILE_SIZE - centerWY + halfH).roundToInt()

                    drawImage(
                        image = bmp.asImageBitmap(),
                        dstOffset = IntOffset(left, top),
                        dstSize = IntSize(TILE_SIZE + 1, TILE_SIZE + 1)
                    )
                }
            }
        }

        if (isOffline && tileCache.isEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Mapa OpenStreetMap no disponible",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Cal connexió a Internet per carregar el mapa de $municipalityName.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OsmBtn("+") { if (zoom < 18) zoom += 1 }
            OsmBtn("−") { if (zoom > 3) zoom -= 1 }
            OsmBtn("⌖") {
                centerLat = lat
                centerLon = lon
                zoom = 13
            }
        }

        Text(
            text = "© OpenStreetMap",
            fontSize = 9.sp,
            color = colors.textPrimary.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.surface.copy(alpha = 0.8f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun OsmBtn(label: String, onClick: () -> Unit) {
    val colors = RodamonThemeTokens.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface.copy(alpha = 0.92f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}
