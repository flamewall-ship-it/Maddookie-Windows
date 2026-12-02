package me.flamewall.maddookie.app

import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class MainLauncherTest {
	@Test
	fun forwardsSkikoNativeLibraryPathToSetupJre() {
		val properties = Properties().apply {
			setProperty("skiko.library.path", "C:\\Maddookie\\app")
			setProperty("compose.application.resources.dir", "C:\\Maddookie\\app\\resources")
			setProperty("jpackage.app-version", "1.0.15")
			setProperty("unrelated.property", "ignored")
		}

		val forwarded = forwardedJvmProperties(properties)

		assertContains(forwarded, "-Dskiko.library.path=C:\\Maddookie\\app")
		assertContains(forwarded, "-Dcompose.application.resources.dir=C:\\Maddookie\\app\\resources")
		assertContains(forwarded, "-Djpackage.app-version=1.0.15")
		assertFalse(forwarded.any { it.startsWith("-Dunrelated.property=") })
	}
}
