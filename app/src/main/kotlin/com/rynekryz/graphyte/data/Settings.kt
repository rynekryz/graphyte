package com.rynekryz.graphyte.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import org.json.JSONObject
import java.io.File

enum class UnitsMode(val label: String) { Auto("Auto"), Km("Km"), Miles("Mi") }

enum class ThemeMode(val label: String) { System("System"), Light("Light"), Dark("Dark") }

enum class PaletteStyle(val label: String) {
    TonalSpot("Tonal spot"),
    Vibrant("Vibrant"),
    Fidelity("Fidelity"),
    FruitSalad("Fruit salad"),
    Monochromatic("Monochromatic"),
}

data class Settings(
    val name: String = "",
    val voice: Boolean = true,
    val keepScreenOn: Boolean = true,
    val units: UnitsMode = UnitsMode.Auto,
    val theme: ThemeMode = ThemeMode.System,
    val paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    val seedColor: Int? = null,
    val avatarVersion: Int = 0,
    val haptics: Boolean = true,
    val rotateGestures: Boolean = true,
    val tiltGestures: Boolean = true,
    val autoNight: Boolean = true,
    val materialGlass: Boolean = false,
    val mapStyle: MapStyleOption? = null,
    val oobeDone: Boolean = false,
)

class SettingsStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("graphyte", Context.MODE_PRIVATE)
    private val avatarDir = File(context.filesDir, "avatar").apply { mkdirs() }
    val avatarFile = File(avatarDir, "avatar.png")

    fun load(): Settings {
        val o = runCatching { JSONObject(prefs.getString("settings", "{}") ?: "{}") }.getOrNull() ?: return Settings()
        val units = runCatching { UnitsMode.valueOf(o.getString("units")) }.getOrDefault(UnitsMode.Auto)
        val theme = runCatching { ThemeMode.valueOf(o.getString("theme")) }.getOrDefault(ThemeMode.System)
        val palette = runCatching { PaletteStyle.valueOf(o.getString("paletteStyle")) }.getOrDefault(PaletteStyle.TonalSpot)
        val seed = if (o.has("seedColor")) o.optInt("seedColor") or 0xFF000000.toInt() else null
        val style = runCatching { MapStyleOption.valueOf(o.getString("mapStyle")) }.getOrNull()
        val name = o.optString("name", "").take(24)
        return Settings(
            name = name,
            voice = o.optBoolean("voice", true),
            keepScreenOn = o.optBoolean("keepScreenOn", true),
            units = units,
            theme = theme,
            paletteStyle = palette,
            seedColor = seed,
            haptics = o.optBoolean("haptics", true),
            rotateGestures = o.optBoolean("rotateGestures", true),
            tiltGestures = o.optBoolean("tiltGestures", true),
            autoNight = o.optBoolean("autoNight", true),
            materialGlass = o.optBoolean("materialGlass", false),
            mapStyle = style,
            oobeDone = o.optBoolean("oobeDone", false),
        )
    }

    fun save(settings: Settings) {
        val o = JSONObject()
            .put("name", settings.name)
            .put("voice", settings.voice)
            .put("keepScreenOn", settings.keepScreenOn)
            .put("units", settings.units.name)
            .put("theme", settings.theme.name)
            .put("paletteStyle", settings.paletteStyle.name)
            .put("haptics", settings.haptics)
            .put("rotateGestures", settings.rotateGestures)
            .put("tiltGestures", settings.tiltGestures)
            .put("autoNight", settings.autoNight)
            .put("materialGlass", settings.materialGlass)
            .put("oobeDone", settings.oobeDone)
        if (settings.seedColor != null) o.put("seedColor", settings.seedColor)
        if (settings.mapStyle != null) o.put("mapStyle", settings.mapStyle.name)
        prefs.edit().putString("settings", o.toString()).apply()
    }

    fun setAvatar(uri: Uri): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val full = ImageDecoder.decodeBitmap(source) { d, info, _ ->
            val max = maxOf(info.size.width, info.size.height)
            d.setTargetSampleSize(max / 1024 + 1)
        }
        val side = minOf(full.width, full.height)
        val x = (full.width - side) / 2
        val y = (full.height - side) / 2
        val square = Bitmap.createScaledBitmap(
            Bitmap.createBitmap(full, x, y, side, side), 512, 512, true,
        )
        avatarFile.outputStream().use { square.compress(Bitmap.CompressFormat.PNG, 90, it) }
        return square
    }

    fun readAvatar(): Bitmap? = runCatching { BitmapFactory.decodeFile(avatarFile.path) }.getOrNull()

    fun removeAvatar() {
        avatarFile.delete()
    }
}
