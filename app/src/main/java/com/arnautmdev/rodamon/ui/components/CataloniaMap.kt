package com.arnautmdev.rodamon.ui.components

import android.graphics.RectF
import android.graphics.Region
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.PathParser
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val CAT_MIN_LAT = 40.52
private const val CAT_MAX_LAT = 42.86
private const val CAT_MIN_LON = 0.15
private const val CAT_MAX_LON = 3.34

private data class SvgMunicipalityPolygon(
    val index: Int,
    val path: Path,
    val bounds: RectF,
    val centerX: Float,
    val centerY: Float,
    val region: Region
)

private data class LoadedCataloniaSvg(
    val polygons: List<SvgMunicipalityPolygon>,
    val bounds: RectF
)

private fun parseCataloniaSvg(context: android.content.Context): LoadedCataloniaSvg {
    val polygons = mutableListOf<SvgMunicipalityPolygon>()
    val totalBounds = RectF(Float.MAX_VALUE, Float.MAX_VALUE, Float.MIN_VALUE, Float.MIN_VALUE)

    context.assets.open("mapa_catalunya.svg").use { input ->
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")

        var event = parser.eventType
        var idx = 0
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "path") {
                val id = parser.getAttributeValue(null, "id") ?: ""
                val d = parser.getAttributeValue(null, "d")
                // Skip clipPath rectangle "path6"
                if (id != "path6" && !d.isNullOrBlank()) {
                    try {
                        val androidPath = PathParser.createPathFromPathData(d)
                        if (androidPath != null) {
                            val b = RectF()
                            androidPath.computeBounds(b, true)
                            if (b.width() > 0.1f && b.height() > 0.1f) {
                                val composePath = Path().apply { asAndroidPath().set(androidPath) }
                                val clip = Region(
                                    b.left.toInt() - 1,
                                    b.top.toInt() - 1,
                                    b.right.toInt() + 1,
                                    b.bottom.toInt() + 1
                                )
                                val reg = Region()
                                reg.setPath(androidPath, clip)

                                polygons.add(
                                    SvgMunicipalityPolygon(
                                        index = idx++,
                                        path = composePath,
                                        bounds = b,
                                        centerX = b.centerX(),
                                        centerY = b.centerY(),
                                        region = reg
                                    )
                                )
                                if (b.left < totalBounds.left) totalBounds.left = b.left
                                if (b.top < totalBounds.top) totalBounds.top = b.top
                                if (b.right > totalBounds.right) totalBounds.right = b.right
                                if (b.bottom > totalBounds.bottom) totalBounds.bottom = b.bottom
                            }
                        }
                    } catch (_: Exception) {
                        // Skip malformed path safely
                    }
                }
            }
            event = parser.next()
        }
    }

    if (polygons.isEmpty()) {
        totalBounds.set(0f, 0f, 425f, 400f)
    }
    return LoadedCataloniaSvg(polygons, totalBounds)
}

@Composable
fun CataloniaMap(
    municipalities: List<MunicipalityWithRecord>,
    selectedMunicipalityId: String?,
    focusRequestId: String?,
    onFocusConsumed: () -> Unit,
    onMunicipalitySelected: (MunicipalityWithRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = RodamonThemeTokens.colors

    var svgData by remember { mutableStateOf<LoadedCataloniaSvg?>(null) }

    LaunchedEffect(Unit) {
        svgData = withContext(Dispatchers.Default) {
            parseCataloniaSvg(context)
        }
    }

    // Map each Municipality ID to its closest real SVG polygon index
    val municipalityToPolygonIndex = remember(svgData, municipalities) {
        val loaded = svgData ?: return@remember emptyMap<String, Int>()
        val b = loaded.bounds
        val map = mutableMapOf<String, Int>()
        for (item in municipalities) {
            val nx = ((item.municipality.lon - CAT_MIN_LON) / (CAT_MAX_LON - CAT_MIN_LON)).toFloat()
            val ny = ((CAT_MAX_LAT - item.municipality.lat) / (CAT_MAX_LAT - CAT_MIN_LAT)).toFloat()
            val targetX = b.left + nx * b.width()
            val targetY = b.top + ny * b.height()
            val nearest = loaded.polygons.minByOrNull { poly ->
                hypot(poly.centerX - targetX, poly.centerY - targetY)
            }
            if (nearest != null) {
                map[item.id] = nearest.index
            }
        }
        map
    }

    val polygonIndexToMunicipality = remember(municipalityToPolygonIndex, municipalities) {
        val byId = municipalities.associateBy { it.id }
        val reverse = mutableMapOf<Int, MunicipalityWithRecord>()
        for ((munId, polyIdx) in municipalityToPolygonIndex) {
            val mun = byId[munId] ?: continue
            reverse.putIfAbsent(polyIdx, mun)
        }
        reverse
    }

    val visitedPolygonIndices = remember(municipalities, municipalityToPolygonIndex) {
        municipalities
            .filter { it.visited }
            .mapNotNull { municipalityToPolygonIndex[it.id] }
            .toSet()
    }

    val selectedPolygonIndex = remember(selectedMunicipalityId, municipalityToPolygonIndex) {
        selectedMunicipalityId?.let { municipalityToPolygonIndex[it] }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var canvasHeight by remember { mutableFloatStateOf(1f) }

    fun getFitTransform(svgBounds: RectF, viewW: Float, viewH: Float): Triple<Float, Float, Float> {
        val pad = minOf(viewW, viewH) * 0.04f
        val availW = (viewW - pad * 2f).coerceAtLeast(1f)
        val availH = (viewH - pad * 2f).coerceAtLeast(1f)
        val fitScale = minOf(availW / svgBounds.width().coerceAtLeast(1f), availH / svgBounds.height().coerceAtLeast(1f))
        val tx = (viewW - svgBounds.width() * fitScale) / 2f - svgBounds.left * fitScale
        val ty = (viewH - svgBounds.height() * fitScale) / 2f - svgBounds.top * fitScale
        return Triple(fitScale, tx, ty)
    }

    LaunchedEffect(focusRequestId, svgData, canvasWidth, canvasHeight) {
        val targetId = focusRequestId ?: return@LaunchedEffect
        val loaded = svgData ?: return@LaunchedEffect
        val polyIdx = municipalityToPolygonIndex[targetId] ?: return@LaunchedEffect
        val poly = loaded.polygons.getOrNull(polyIdx) ?: return@LaunchedEffect
        if (canvasWidth > 1f && canvasHeight > 1f) {
            val (fitScale, tx, ty) = getFitTransform(loaded.bounds, canvasWidth, canvasHeight)
            val baseX = poly.centerX * fitScale + tx
            val baseY = poly.centerY * fitScale + ty
            val newScale = 3.5f
            val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
            offset = (center - Offset(baseX, baseY)) * newScale
            scale = newScale
            onFocusConsumed()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.mapBackground)
            .clipToBounds()
    ) {
        val loaded = svgData
        if (loaded == null) {
            CircularProgressIndicator(
                color = colors.primary,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { centroid, pan, zoom, _ ->
                            val prevScale = scale
                            val nextScale = (scale * zoom).coerceIn(1f, 12f)
                            val scaleChange = nextScale / prevScale
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val centroidRel = centroid - center
                            offset = (offset - centroidRel) * scaleChange + centroidRel + pan
                            scale = nextScale
                        }
                    }
                    .pointerInput(loaded, polygonIndexToMunicipality, scale, offset) {
                        detectTapGestures { tapOffset ->
                            val (fitScale, tx, ty) = getFitTransform(loaded.bounds, size.width.toFloat(), size.height.toFloat())
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val baseTap = (tapOffset - center - offset) / scale + center
                            val svgX = (baseTap.x - tx) / fitScale
                            val svgY = (baseTap.y - ty) / fitScale

                            // First check exact polygon hit inside mapped municipalities
                            val hitPoly = loaded.polygons.firstOrNull { poly ->
                                poly.region.contains(svgX.roundToInt(), svgY.roundToInt())
                            }
                            if (hitPoly != null) {
                                val direct = polygonIndexToMunicipality[hitPoly.index]
                                if (direct != null) {
                                    onMunicipalitySelected(direct)
                                    return@detectTapGestures
                                }
                            }

                            // Otherwise find nearest mapped municipality to tap
                            val nearest = loaded.polygons
                                .filter { it.index in polygonIndexToMunicipality }
                                .minByOrNull { poly -> hypot(poly.centerX - svgX, poly.centerY - svgY) }
                            if (nearest != null) {
                                val dist = hypot(nearest.centerX - svgX, nearest.centerY - svgY)
                                if (dist < 28f) {
                                    polygonIndexToMunicipality[nearest.index]?.let(onMunicipalitySelected)
                                }
                            }
                        }
                    }
            ) {
                canvasWidth = size.width
                canvasHeight = size.height
                val (fitScale, tx, ty) = getFitTransform(loaded.bounds, size.width, size.height)
                val center = Offset(size.width / 2f, size.height / 2f)
                val strokeW = (0.35f / (scale * 0.6f + 0.4f)).coerceIn(0.08f, 0.45f)

                withTransform({
                    translate(left = center.x + offset.x, top = center.y + offset.y)
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                    translate(left = -center.x, top = -center.y)
                    translate(left = tx, top = ty)
                    scale(scaleX = fitScale, scaleY = fitScale, pivot = Offset.Zero)
                }) {
                    // Draw all 946 real Catalonia municipality polygons!
                    for (poly in loaded.polygons) {
                        val isVisited = poly.index in visitedPolygonIndices
                        val isSelected = poly.index == selectedPolygonIndex

                        // IMPORTANT: Favorites do NOT change color on the map
                        drawPath(
                            path = poly.path,
                            color = if (isVisited) colors.mapVisited else colors.mapPending
                        )
                        drawPath(
                            path = poly.path,
                            color = if (isSelected) colors.textPrimary else colors.mapComarcaBorder.copy(alpha = if (isVisited) 0.45f else 0.55f),
                            style = Stroke(
                                width = if (isSelected) strokeW * 2.5f else strokeW,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }

        // Minimal zoom controls
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MapControlButton(label = "+") {
                scale = (scale * 1.4f).coerceIn(1f, 12f)
            }
            MapControlButton(label = "−") {
                val next = (scale / 1.4f).coerceIn(1f, 12f)
                scale = next
                if (next <= 1.02f) offset = Offset.Zero
            }
            if (scale > 1.05f || offset != Offset.Zero) {
                MapControlButton(label = "↺") {
                    scale = 1f
                    offset = Offset.Zero
                }
            }
        }
    }
}

@Composable
private fun MapControlButton(label: String, onClick: () -> Unit) {
    val colors = RodamonThemeTokens.colors
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface.copy(alpha = 0.92f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
