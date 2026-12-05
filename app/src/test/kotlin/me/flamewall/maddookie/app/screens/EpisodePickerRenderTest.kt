package me.flamewall.maddookie.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import me.flamewall.maddookie.app.data.AnimeEpisode
import me.flamewall.maddookie.app.data.AppSettings
import me.flamewall.maddookie.app.ui.MaddookieColors
import me.flamewall.maddookie.app.ui.MaddookieTheme
import me.flamewall.maddookie.app.ui.LocalReducedMotion
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class EpisodePickerRenderTest {
    @Test
    fun thePickerRendersAMassiveEpisodeListWithTheSearchField() {
        val output = System.getenv("MADDOOKIE_EPISODE_PREVIEW_DIR")?.let(Path::of)
            ?: Files.createTempDirectory("episode-picker")
        Files.createDirectories(output)
        val episodes = (1..1184).map { AnimeEpisode(it.toDouble(), null) }
        val scene = ImageComposeScene(980, 900, Density(1f)) {
            MaddookieTheme(AppSettings()) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Box(
                        Modifier.fillMaxSize().background(MaddookieColors.Background).padding(24.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            EpisodePicker(
                                episodes = episodes,
                                fallbackArt = null,
                                aniListWatchedEpisodes = 1179,
                                continueProgress = null,
                                localByEpisode = emptyMap(),
                                onWatchEpisode = {},
                            )
                        }
                    }
                }
            }
        }
        try {
            var bytes = ByteArray(0)
            for (frame in 0..8) bytes = scene.render(frame * 40_000_000L).encodeToData()!!.use { it.bytes }
            val path = output.resolve("episode-picker.png")
            Files.write(path, bytes)
            assertTrue(Files.size(path) > 2_000)
        } finally {
            scene.close()
        }
    }
}
