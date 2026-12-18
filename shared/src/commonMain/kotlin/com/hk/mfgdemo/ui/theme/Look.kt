package com.hk.mfgdemo.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.art_day
import com.hk.mfgdemo.resources.art_night
import com.hk.mfgdemo.resources.logo_dark
import com.hk.mfgdemo.resources.logo_light
import org.jetbrains.compose.resources.DrawableResource

/** What the top of the app is dressed in. The client picks one in the settings. */
enum class Look(
    val art: DrawableResource,
    val logo: DrawableResource,
    val ground: Color,
    val glow: Color,
    val text: Color,
    val bar: BarPaint,
    val todayBar: BarPaint,
    val darkStatusIcons: Boolean,
) {
    Day(
        art = Res.drawable.art_day,
        logo = Res.drawable.logo_dark,
        ground = MfgColors.Yellow,
        glow = MfgColors.YellowLight,
        text = MfgColors.OnYellow,
        bar = BarPaint.Amber,
        todayBar = BarPaint.Coal,
        darkStatusIcons = true,
    ),
    Night(
        art = Res.drawable.art_night,
        logo = Res.drawable.logo_light,
        ground = Color(0xFF1E1E1E),
        glow = Color(0xFF30302E),
        text = MfgColors.Text,
        bar = BarPaint.Stone,
        todayBar = BarPaint.Gold,
        darkStatusIcons = false,
    ),
}

/** Light, middle and shade of one round bar, lit from the left like the pictures. */
enum class BarPaint(val light: Color, val middle: Color, val shade: Color) {
    Gold(Color(0xFFFFDC3D), Color(0xFFFFC91A), Color(0xFFD9A000)),
    /** A step deeper than the yellow it stands on. */
    Amber(Color(0xFFFFCB1F), Color(0xFFF0B400), Color(0xFFC78F00)),
    Coal(Color(0xFF3B3B39), Color(0xFF1E1E1D), Color(0xFF0B0B0B)),
    Stone(Color(0xFF50504C), Color(0xFF3A3A38), Color(0xFF232322)),
}

val LocalLook = staticCompositionLocalOf { Look.Day }
