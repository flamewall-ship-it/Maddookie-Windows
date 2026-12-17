package me.flamewall.maddookie.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.flamewall.maddookie.core.model.AnimeCard
import me.flamewall.maddookie.core.model.NextAiring
import me.flamewall.maddookie.app.ui.scroll.MaddookieScrollbar
import me.flamewall.maddookie.core.model.countdown
import me.flamewall.maddookie.core.model.formatLabel
import kotlinx.coroutines.CancellationException
import org.jetbrains.skia.Data
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM

 
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Ready<T>(val value: T) : LoadState<T>
    data class Failed(val message: String) : LoadState<Nothing>
}

 
suspend fun <T> loadState(block: suspend () -> T): LoadState<T> = try {
    LoadState.Ready(block())
} catch (e: CancellationException) {
    throw e
} catch (t: Throwable) {
    LoadState.Failed(t.message?.takeIf { it.isNotBlank() } ?: "Something went wrong.")
}

 
@Composable
fun Shimmer(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(8.dp)) {
    val progress by rememberAppLoop(1350)
    val brush = Brush.linearGradient(
        colors = listOf(MaddookieColors.Card, MaddookieColors.CardHover, MaddookieColors.Card),
        start = Offset(progress * 900f - 450f, 0f),
        end = Offset(progress * 900f, 260f),
    )
    Box(modifier.clip(shape).background(brush))
}

 
@Composable
fun PageScrollbar(
    state: androidx.compose.foundation.lazy.grid.LazyGridState,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) = MaddookieScrollbar(state = state, modifier = modifier, active = active)

@Composable
fun PageScrollbar(
    adapter: ScrollbarAdapter,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) = MaddookieScrollbar(adapter = adapter, modifier = modifier, active = active)

@Composable
fun PageScrollbar(
    state: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) = MaddookieScrollbar(state = state, modifier = modifier, active = active)

@Composable
fun PageScrollbar(
    state: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) = MaddookieScrollbar(state = state, modifier = modifier, active = active)

 
@Composable
fun Chip(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = MaddookieColors.Chip,
    content: Color = MaddookieColors.Foreground,
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .defaultMinSize(minHeight = 24.dp)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        leading?.invoke()
        Text(
            text = text,
            color = content,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

 
@Composable
fun ScoreTag(score: Double, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaddookieColors.Toast)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = MaddookieColors.Score,
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = "${score.toInt()}%",
            color = MaddookieColors.Foreground,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun AdultTag(modifier: Modifier = Modifier) {
    Chip(
        text = "18+",
        modifier = modifier,
        container = MaddookieColors.ToastDanger,
        content = Color.White,
    )
}

@Composable
fun NextAiringTag(nextAiring: NextAiring, modifier: Modifier = Modifier) {
    Chip(
        text = uiText(UiText.CARD_AIRING, nextAiring.episode, cardCountdown(nextAiring.airingAt, System.currentTimeMillis() / 1000, LocalUiLanguage.current)),
        modifier = modifier,
        container = MaddookieColors.Chip,
        content = MaddookieColors.Score,
    )
}

@Composable
fun UpscaledTag(modifier: Modifier = Modifier) {
    Chip(
        text = "4K",
        modifier = modifier,
        container = MaddookieColors.Gold,
        content = MaddookieColors.GoldForeground,
    )
}

 
fun cardMeta(anime: AnimeCard, language: UiLanguage = UiLanguage.ENGLISH): String {
    val format = when (anime.format) {
        "TV_SHORT" -> UiText.SCHEDULE_TV_SHORT.inLanguage(language)
        "MOVIE" -> UiText.SCHEDULE_MOVIE.inLanguage(language)
        "SPECIAL" -> UiText.SCHEDULE_SPECIAL.inLanguage(language)
        "MUSIC" -> UiText.PROFILE_MUSIC_FORMAT.inLanguage(language)
        else -> formatLabel(anime.format)
    }
    return listOfNotNull(
        format,
        anime.year?.toString(),
        anime.episodes?.let { String.format(java.util.Locale.ROOT, UiText.SCHEDULE_EPISODE_COUNT.inLanguage(language), it) },
    ).joinToString(" · ")
}

internal fun cardCountdown(airingAt: Long, now: Long, language: UiLanguage): String {
    if (language == UiLanguage.ENGLISH) return countdown(airingAt, now)
    val delta = (airingAt - now).coerceAtLeast(0)
    if (delta < 60) return UiText.CARD_AIRING_NOW.inLanguage(language)
    val duration = when {
        delta >= 86_400 -> String.format(java.util.Locale.ROOT, UiText.SCHEDULE_DURATION_DAYS.inLanguage(language), delta / 86_400, delta % 86_400 / 3_600)
        delta >= 3_600 -> String.format(java.util.Locale.ROOT, UiText.SCHEDULE_DURATION_HOURS.inLanguage(language), delta / 3_600, delta % 3_600 / 60)
        else -> String.format(java.util.Locale.ROOT, UiText.SCHEDULE_DURATION_MINUTES.inLanguage(language), delta / 60)
    }
    return String.format(java.util.Locale.ROOT, UiText.SCHEDULE_IN.inLanguage(language), duration)
}

 
fun parseAnimeColor(value: String?, fallback: Color = MaddookieColors.CardHover): Color {
    val hex = value?.trim()?.removePrefix("#") ?: return fallback
    return runCatching {
        when (hex.length) {
            6 -> Color(("FF$hex").toLong(16))
            8 -> Color(hex.toLong(16))
            else -> fallback
        }
    }.getOrDefault(fallback)
}

@Composable
fun ErrorPanel(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .widthIn(max = 440.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaddookieColors.Card)
            .border(1.dp, MaddookieColors.Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 32.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaddookieColors.CardHover),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaddookieColors.MutedForeground,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(uiText(UiText.ERROR_ANILIST), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaddookieColors.Foreground)
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaddookieColors.MutedForeground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaddookieColors.Primary,
                contentColor = MaddookieColors.PrimaryForeground,
            ),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(uiText(UiText.ERROR_TRY_AGAIN), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun EmptyPanel(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .widthIn(max = 440.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaddookieColors.Card)
            .border(1.dp, MaddookieColors.Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 32.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaddookieColors.CardHover),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaddookieColors.MutedForeground, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaddookieColors.Foreground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, fontSize = 13.sp, lineHeight = 19.sp, color = MaddookieColors.MutedForeground, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }
}

 
@Composable
fun BrandMark(size: Dp, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val pixels = with(density) { size.roundToPx() }.coerceAtLeast(24)
    val bitmap = remember(pixels) { MaddookieIcon.load(pixels) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Maddookie",
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit,
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(9.dp))
                .background(MaddookieColors.Foreground),
            contentAlignment = Alignment.Center,
        ) {
            Text("Z", color = MaddookieColors.Background, fontSize = (size.value * 0.55f).sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Loads the Maddookie icon (vector first, raster fallbacks) rasterized to [pixels].
 * Shared by the in-app brand mark and the native window icon.
 */
object MaddookieIcon {
    private val cache = HashMap<Int, ImageBitmap>()

    private fun resourcePath(pixels: Int): String = when {
        pixels <= 32 -> "/maddookie-32.png"
        pixels <= 48 -> "/maddookie-48.png"
        pixels <= 64 -> "/maddookie-64.png"
        pixels <= 128 -> "/maddookie-128.png"
        pixels <= 256 -> "/maddookie-256.png"
        else -> "/maddookie-icon.png"
    }

    fun load(pixels: Int): ImageBitmap? {
        synchronized(cache) { cache[pixels]?.let { return it } }
        val bitmap = runCatching {
            val stream = MaddookieIcon::class.java.getResourceAsStream(resourcePath(pixels))
                ?: MaddookieIcon::class.java.getResourceAsStream("/maddookie-icon.png")
                ?: MaddookieIcon::class.java.getResourceAsStream("/maddookie-128.png")
            val bytes = stream?.use { it.readBytes() } ?: return null
            org.jetbrains.skia.Image.makeFromEncoded(bytes).toComposeImageBitmap()
        }.getOrNull() ?: return null
        synchronized(cache) { cache[pixels] = bitmap }
        return bitmap
    }
}
