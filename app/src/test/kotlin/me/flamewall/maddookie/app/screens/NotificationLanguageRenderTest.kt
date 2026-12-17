package me.flamewall.maddookie.app.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.flamewall.maddookie.app.data.AppSettings
import me.flamewall.maddookie.app.data.NoticeStore
import me.flamewall.maddookie.app.ui.MaddookieTheme
import me.flamewall.maddookie.app.ui.LocalUiLanguage
import me.flamewall.maddookie.app.ui.UiLanguage
import org.junit.jupiter.api.io.TempDir

@OptIn(ExperimentalComposeUiApi::class)
class NotificationLanguageRenderTest {
	@TempDir lateinit var root: Path

	@Test
	fun notificationHistoryRendersInBothLanguagesWithoutChangingSavedNotices() {
		val store = NoticeStore(root.resolve("notices.properties").toFile())
		store.add(kind = "download", title = "100% Anime", body = "External text")
		val language = mutableStateOf(UiLanguage.ENGLISH)
		val scene = ImageComposeScene(900, 700, Density(1f)) {
			CompositionLocalProvider(LocalUiLanguage provides language.value) {
				MaddookieTheme(AppSettings()) {
					NotificationsScreen(store, notifier = null, onOpenAnime = {})
				}
			}
		}
		try {
			for (frame in 0..3) scene.render(frame * 50_000_000L)
			val english = scene.render(200_000_000L).encodeToData()!!.use { it.bytes }
			language.value = UiLanguage.SIMPLIFIED_CHINESE
			Snapshot.sendApplyNotifications()
			for (frame in 5..8) scene.render(frame * 50_000_000L)
			val chinese = scene.render(450_000_000L).encodeToData()!!.use { it.bytes }
			assertFalse(english.contentEquals(chinese))
			assertTrue(store.notices.value.single().title == "100% Anime")
			assertTrue(store.notices.value.single().body == "External text")
		} finally {
			scene.close()
		}
	}
}