package com.rynekryz.graphyte.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.rynekryz.graphyte.ui.glass.GlassCorners
import com.rynekryz.graphyte.ui.glass.GlassScope
import com.rynekryz.graphyte.ui.glass.components.GlassButtonSize
import com.rynekryz.graphyte.ui.glass.components.GlassSplitButtonDefaults
import com.rynekryz.graphyte.ui.glass.components.GlassIconButton
import com.rynekryz.graphyte.ui.theme.Symbol

val SheetGlassCorners = GlassCorners(
    topStart = 28.dp,
    topEnd = 28.dp,
    bottomEnd = 0.dp,
    bottomStart = 0.dp,
)

val CardGlassCorners = GlassCorners(28.dp)

fun Color.glassTint(alpha: Float = 0.68f): Color = copy(alpha = alpha)

val PillGlassAppearance = GlassSplitButtonDefaults.appearance(GlassButtonSize.Medium)

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GlassScope.GlassPillNavBar(
    selected: Tab,
    onExplore: () -> Unit,
    onGo: () -> Unit,
    onSaved: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 12.dp)
            .glass(
                corners = GlassCorners(32.dp),
                tint = colors.surfaceContainerHigh.glassTint(),
                appearance = PillGlassAppearance,
            ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassNavItem("Explore", "explore", selected == Tab.Explore, onExplore, Modifier.weight(1f))
            GlassNavItem("Go", "directions_car", false, onGo, Modifier.weight(1f))
            GlassNavItem("Saved", "bookmarks", selected == Tab.Saved, onSaved, Modifier.weight(1f))
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) colors.primary else Color.Transparent,
        label = "glass-nav-container",
    )
    val content by animateColorAsState(
        if (selected) colors.onPrimary else colors.onSurface,
        label = "glass-nav-content",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(icon, size = 22.dp, tint = content)
            Spacer(Modifier.width(7.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GlassScope.GlassRecenterButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val press = remember { MutableInteractionSource() }
    Box(
        modifier
            .height(56.dp)
            .glass(
                corners = GlassCorners(28.dp),
                tint = colors.primaryContainer.glassTint(),
                appearance = PillGlassAppearance,
            )
            .clip(CircleShape)
            .clickable(interactionSource = press, indication = ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Symbol("navigation", size = 22.dp, tint = colors.onPrimaryContainer)
            Text("Re-center", style = MaterialTheme.typography.titleMedium, color = colors.onPrimaryContainer)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GlassScope.GlassFab(
    onClick: () -> Unit,
    icon: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
) {
    GlassIconButton(
        onClick = onClick,
        modifier = modifier,
        size = GlassButtonSize.Medium,
        containerColor = containerColor,
        contentColor = contentColor,
    ) { Symbol(icon, size = iconSize) }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GlassScope.GlassInfoButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassIconButton(
        onClick = onClick,
        modifier = modifier,
        size = GlassButtonSize.Small,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) { Symbol("info", size = 18.dp) }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GlassScope.GlassSmallButton(
    onClick: () -> Unit,
    icon: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    GlassIconButton(
        onClick = onClick,
        modifier = modifier,
        size = GlassButtonSize.Small,
        containerColor = containerColor,
        contentColor = contentColor,
    ) { Symbol(icon, modifier = iconModifier) }
}
