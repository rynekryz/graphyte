@file:OptIn(ExperimentalMaterial3Api::class)

package com.rynekryz.graphyte.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rynekryz.graphyte.data.Place
import com.rynekryz.graphyte.ui.glass.GlassCorners
import com.rynekryz.graphyte.ui.glass.GlassScope
import com.rynekryz.graphyte.ui.theme.Symbol

@Composable
fun Modifier.pressScale(interaction: MutableInteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "press-scale",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

fun displayInitial(name: String): String = name.trim().take(1).uppercase()

@Composable
fun SearchPill(
    onClick: () -> Unit,
    onAvatar: () -> Unit,
    avatar: android.graphics.Bitmap?,
    name: String,
    modifier: Modifier = Modifier,
    glassScope: GlassScope? = null,
) {
    val press = remember { MutableInteractionSource() }
    var greeted by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2400)
        greeted = false
    }
    val row = @Composable {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp).heightIn(min = 60.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(
                "search",
                size = 26.dp,
                weight = 600,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            AnimatedContent(
                targetState = greeted,
                transitionSpec = {
                    fadeIn(animationSpec = tween(700)) togetherWith fadeOut(animationSpec = tween(700))
                },
                modifier = Modifier.weight(1f),
                label = "search-pill-text",
            ) { hello ->
                if (hello) {
                    Text(
                        "Graphyte",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                } else {
                    Text(
                        "Search here",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onAvatar),
                contentAlignment = Alignment.Center,
            ) {
                if (avatar != null) {
                    Image(
                        bitmap = avatar.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (name.isNotBlank()) {
                    Text(
                        displayInitial(name),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                } else {
                    Symbol("person", size = 20.dp, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
    if (glassScope != null) {
        with(glassScope) {
            Box(
                modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .glass(
                        corners = GlassCorners(30.dp),
                        tint = MaterialTheme.colorScheme.surfaceContainerHighest.glassTint(),
                    )
                    .clickable(interactionSource = press, indication = null, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
            ) { row() }
        }
    } else {
        Surface(
            onClick = onClick,
            interactionSource = press,
            modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).pressScale(press),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowElevation = 6.dp,
        ) { row() }
    }
}

@Composable
fun PlaceSheet(
    place: Place,
    saved: Boolean,
    loading: Boolean,
    onClose: () -> Unit,
    onDirections: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    glassScope: GlassScope? = null,
) {
    val sheet = @Composable {
        Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp).padding(bottom = 16.dp)) {
            DragHandle()
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(place.name, style = MaterialTheme.typography.headlineSmall, maxLines = 2)
                    if (place.subtitle.isNotBlank()) {
                        Text(
                            place.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
                FilledTonalIconButton(onClick = onClose) { Symbol("close") }
            }
            Spacer(Modifier.size(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onDirections) {
                    Symbol("directions", size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Directions")
                }
                FilledTonalButton(onClick = onSave) {
                    Symbol(if (saved) "bookmark_added" else "bookmark_add", size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(if (saved) "Saved" else "Save")
                }
                FilledTonalIconButton(onClick = onShare) { Symbol("share") }
            }
            if (place.address.isNotBlank() || loading) {
                Spacer(Modifier.size(16.dp))
                HorizontalDivider()
                Spacer(Modifier.size(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Symbol("location_on", tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(16.dp))
                    if (place.address.isNotBlank()) {
                        Text(place.address, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (loading) CircularProgressIndicator(Modifier.size(40.dp))
                }
            }
        }
    }
    if (glassScope != null) {
        with(glassScope) {
            Box(
                Modifier.fillMaxWidth().glass(
                    corners = SheetGlassCorners,
                    tint = MaterialTheme.colorScheme.surfaceContainer.glassTint(),
                )
            ) { sheet() }
        }
    } else {
        Surface(shape = SheetShape, color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 8.dp) { sheet() }
    }
}

fun sharePlace(context: Context, place: Place) {
    val lat = place.point.lat
    val lon = place.point.lon
    val url = "https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=17/$lat/$lon"
    val text = buildString {
        append(place.name)
        if (place.address.isNotBlank()) append("\n").append(place.address)
        append("\n").append(url)
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, null))
}
