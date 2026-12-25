package com.mishkat.quran.feature.tools

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.theme.MishkatThemeTokens
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

private data class CityItem(
    val nameArabic: String,
    val lat: Double,
    val lon: Double,
    val utcOffset: Double
)

private data class CalcMethod(
    val id: String,
    val labelRes: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Double? = null
)

private data class PrayerOutput(
    val times: List<Pair<Int, Double>>,
    val qiblaDegrees: Double
)

private val GLOBAL_CITIES = listOf(
    CityItem("القاهرة", 30.0444, 31.2357, 2.0),
    CityItem("الإسكندرية", 31.2001, 29.9187, 2.0),
    CityItem("الجيزة", 30.0131, 31.2089, 2.0),
    CityItem("مكة المكرمة", 21.4225, 39.8262, 3.0),
    CityItem("المدينة المنورة", 24.4672, 39.6024, 3.0),
    CityItem("الرياض", 24.7136, 46.6753, 3.0),
    CityItem("جدة", 21.4858, 39.1925, 3.0),
    CityItem("الدمام", 26.4207, 50.0888, 3.0),
    CityItem("دبي", 25.2048, 55.2708, 4.0),
    CityItem("أبوظبي", 24.4539, 54.3773, 4.0),
    CityItem("الدوحة", 25.2854, 51.5310, 3.0),
    CityItem("الكويت", 29.3759, 47.9774, 3.0),
    CityItem("المنامة", 26.2285, 50.5860, 3.0),
    CityItem("مسقط", 23.5880, 58.3829, 4.0),
    CityItem("عمّان", 31.9454, 35.9284, 3.0),
    CityItem("القدس", 31.7683, 35.2137, 2.0),
    CityItem("بيروت", 33.8938, 35.5018, 2.0),
    CityItem("دمشق", 33.5138, 36.2765, 3.0),
    CityItem("بغداد", 33.3152, 44.3661, 3.0),
    CityItem("الرباط", 34.0209, -6.8416, 1.0),
    CityItem("الدار البيضاء", 33.5731, -7.5898, 1.0),
    CityItem("الجزائر", 36.7538, 3.0588, 1.0),
    CityItem("تونس", 36.8065, 10.1815, 1.0),
    CityItem("طرابلس", 32.8872, 13.1913, 2.0),
    CityItem("الخرطوم", 15.5007, 32.5599, 2.0),
    CityItem("صنعاء", 15.3694, 44.1910, 3.0),
    CityItem("إسطنبول", 41.0082, 28.9784, 3.0),
    CityItem("كوالالمبور", 3.1390, 101.6869, 8.0),
    CityItem("جاكرتا", -6.2088, 106.8456, 7.0),
    CityItem("لندن", 51.5072, -0.1276, 0.0),
    CityItem("باريس", 48.8566, 2.3522, 1.0),
    CityItem("نيويورك", 40.7128, -74.0060, -5.0)
)

private fun calculatePrayers(
    lat: Double,
    lon: Double,
    utcOffset: Double,
    method: CalcMethod,
    hanafiAsr: Boolean
): PrayerOutput {
    val cal = Calendar.getInstance(TimeZone.getDefault())
    val day = cal.get(Calendar.DAY_OF_YEAR).toDouble()
    val b = 2.0 * PI * (day - 81.0) / 364.0
    val eqTime = 9.87 * sin(2.0 * b) - 7.53 * cos(b) - 1.5 * sin(b)
    val decl = Math.toRadians(23.45 * sin(2.0 * PI * (284.0 + day) / 365.0))
    val latRad = Math.toRadians(lat)
    val noon = 12.0 + utcOffset - (lon / 15.0) - (eqTime / 60.0)

    fun ha(angleDeg: Double): Double {
        val cosH = (sin(Math.toRadians(angleDeg)) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
        return Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0
    }

    val shadowFactor = if (hanafiAsr) 2.0 else 1.0
    val asrAngle = Math.toDegrees(atan2(1.0, shadowFactor + tan(abs(latRad - decl))))
    val maghrib = noon + ha(-0.833)
    val isha = if (method.ishaMinutesAfterMaghrib != null) {
        maghrib + (method.ishaMinutesAfterMaghrib / 60.0)
    } else {
        noon + ha(-method.ishaAngle)
    }

    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val dLon = kaabaLon - Math.toRadians(lon)
    val bearing = (Math.toDegrees(atan2(sin(dLon), cos(latRad) * tan(kaabaLat) - sin(latRad) * cos(dLon))) + 360.0) % 360.0

    return PrayerOutput(
        times = listOf(
            R.string.prayer_fajr to (noon - ha(-method.fajrAngle)),
            R.string.prayer_sunrise to (noon - ha(-0.833)),
            R.string.prayer_dhuhr to noon,
            R.string.prayer_asr to (noon + ha(asrAngle)),
            R.string.prayer_maghrib to maghrib,
            R.string.prayer_isha to isha
        ),
        qiblaDegrees = bearing
    )
}

private fun formatClock(rawHours: Double): String {
    val wrapped = ((rawHours % 24.0) + 24.0) % 24.0
    val h = floor(wrapped).toInt()
    val m = ((wrapped - h) * 60.0).roundToInt().coerceIn(0, 59)
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}".toEasternArabicDigits()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerQiblaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    val methods = remember {
        listOf(
            CalcMethod("egypt", R.string.method_egypt, 19.5, 17.5),
            CalcMethod("ummalqura", R.string.method_ummalqura, 18.5, 0.0, 90.0),
            CalcMethod("mwl", R.string.method_mwl, 18.0, 17.0),
            CalcMethod("isna", R.string.method_isna, 15.0, 15.0),
            CalcMethod("karachi", R.string.method_karachi, 18.0, 18.0)
        )
    }

    var selectedCityIdx by remember { mutableIntStateOf(0) }
    var useCustomGps by remember { mutableStateOf(false) }
    var gpsLat by remember { mutableDoubleStateOf(30.0444) }
    var gpsLon by remember { mutableDoubleStateOf(31.2357) }
    var methodIdx by remember { mutableIntStateOf(0) }
    var hanafiAsr by remember { mutableStateOf(false) }
    var currentHourFraction by remember { mutableDoubleStateOf(12.0) }
    var hasSensor by remember { mutableStateOf(false) }
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var alignedLock by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            @SuppressLint("MissingPermission")
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = runCatching {
                lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }.getOrNull()
            if (loc != null) {
                gpsLat = loc.latitude
                gpsLon = loc.longitude
                useCustomGps = true
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val c = Calendar.getInstance()
            currentHourFraction = c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60.0 + c.get(Calendar.SECOND) / 3600.0
            delay(15_000L)
        }
    }

    val activeCity = GLOBAL_CITIES[selectedCityIdx]
    val activeLat = if (useCustomGps) gpsLat else activeCity.lat
    val activeLon = if (useCustomGps) gpsLon else activeCity.lon
    val activeOffset = if (useCustomGps) {
        TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3600000.0
    } else activeCity.utcOffset

    val result = remember(activeLat, activeLon, activeOffset, methodIdx, hanafiAsr) {
        calculatePrayers(activeLat, activeLon, activeOffset, methods[methodIdx], hanafiAsr)
    }

    // مستشعر بوصلة القبلة اللمسية
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        hasSensor = rotSensor != null
        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                    azimuthDeg = deg
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm.unregisterListener(listener) }
    }

    val relativeAngle = ((result.qiblaDegrees - azimuthDeg) + 360.0) % 360.0
    val diffFromCenter = minOf(relativeAngle, 360.0 - relativeAngle)
    val isAligned = hasSensor && diffFromCenter <= 3.0
    LaunchedEffect(isAligned) {
        if (isAligned && !alignedLock) {
            alignedLock = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (!isAligned) {
            alignedLock = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.search_back_cd)
                )
            }
            Text(
                text = stringResource(R.string.prayer_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        MishkatSecondaryButton(
            text = stringResource(R.string.prayer_use_gps),
            leadingIcon = Icons.Rounded.MyLocation,
            onClick = {
                val ok = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (ok) {
                    @SuppressLint("MissingPermission")
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    val loc = runCatching {
                        lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    }.getOrNull()
                    if (loc != null) {
                        gpsLat = loc.latitude
                        gpsLon = loc.longitude
                        useCustomGps = true
                    }
                } else {
                    locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            GLOBAL_CITIES.forEachIndexed { idx, city ->
                FilterChip(
                    selected = !useCustomGps && selectedCityIdx == idx,
                    onClick = {
                        useCustomGps = false
                        selectedCityIdx = idx
                    },
                    label = { Text(text = city.nameArabic) }
                )
            }
        }

        // طريقة الحساب ومذهب العصر
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            methods.forEachIndexed { idx, m ->
                FilterChip(
                    selected = methodIdx == idx,
                    onClick = { methodIdx = idx },
                    label = { Text(text = stringResource(m.labelRes)) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            FilterChip(
                selected = !hanafiAsr,
                onClick = { hanafiAsr = false },
                label = { Text(text = stringResource(R.string.asr_shafi)) }
            )
            FilterChip(
                selected = hanafiAsr,
                onClick = { hanafiAsr = true },
                label = { Text(text = stringResource(R.string.asr_hanafi)) }
            )
        }

        // بوصلة القبلة اللمسية
        MishkatCard(
            borderColor = if (isAligned) Color(0xFF0F4C3A) else extended.cardBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isAligned) stringResource(R.string.qibla_aligned_label)
                    else stringResource(R.string.prayer_qibla_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isAligned) MaterialTheme.colorScheme.primary else extended.goldAccent
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                val ringColor = if (isAligned) Color(0xFF10B981) else extended.goldAccent
                val needleColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f - 8.dp.toPx()
                        drawCircle(color = ringColor, radius = radius, style = Stroke(width = if (isAligned) 7.dp.toPx() else 4.dp.toPx()))
                        val angleRad = Math.toRadians((if (hasSensor) relativeAngle else result.qiblaDegrees) - 90.0)
                        val end = Offset(
                            x = center.x + (radius * 0.8f * cos(angleRad)).toFloat(),
                            y = center.y + (radius * 0.8f * sin(angleRad)).toFloat()
                        )
                        drawLine(color = needleColor, start = center, end = end, strokeWidth = 6.dp.toPx())
                        drawCircle(color = ringColor, radius = 8.dp.toPx(), center = center)
                    }
                }
                Text(
                    text = stringResource(
                        R.string.prayer_qibla_degree_format,
                        result.qiblaDegrees.roundToInt().toEasternArabicDigits()
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.goldAccent
                )
                if (!hasSensor) {
                    Text(
                        text = stringResource(R.string.qibla_no_sensor_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // مواقيت الصلاة + العد التنازلي للصلاة القادمة
        val nextPrayer = result.times.firstOrNull { it.second > currentHourFraction } ?: result.times.first()
        val diffHours = ((nextPrayer.second - currentHourFraction) + 24.0) % 24.0
        val remH = floor(diffHours).toInt()
        val remM = ((diffHours - remH) * 60.0).roundToInt().coerceIn(0, 59)

        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(
                    R.string.prayer_next_countdown_format,
                    stringResource(nextPrayer.first),
                    remH.toEasternArabicDigits(),
                    remM.toEasternArabicDigits()
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            result.times.forEach { (labelRes, rawH) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = spacing.xxs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = stringResource(labelRes), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatClock(rawH),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (labelRes == nextPrayer.first) extended.goldAccent else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.prayer_approx_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
