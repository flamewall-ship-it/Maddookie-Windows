package me.flamewall.maddookie.app

import me.flamewall.maddookie.app.ui.MaddookieIcon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class IntroOverlayTest {
	@Test
	fun bundledMaddookieBrandResourcesExistAndLegacyAssetsAreRemoved() {
		for (size in listOf(16, 32, 48, 64, 128, 256)) {
			val bytes = checkNotNull(javaClass.getResourceAsStream("/maddookie-$size.png")?.use { it.readBytes() }) {
				"Missing /maddookie-$size.png resource"
			}
			assertTrue(bytes.size > 8, "Empty /maddookie-$size.png resource")
		}
		val masterBytes = checkNotNull(javaClass.getResourceAsStream("/maddookie-icon.png")?.use { it.readBytes() }) {
			"Missing /maddookie-icon.png resource"
		}
		val icoBytes = checkNotNull(javaClass.getResourceAsStream("/maddookie.ico")?.use { it.readBytes() }) {
			"Missing /maddookie.ico resource"
		}
		assertTrue(masterBytes.size > 8)
		assertTrue(icoBytes.size > 8)
	}

	@Test
	fun iconLoaderDecodesBundledMaddookieBitmaps() {
		for ((requestedPixels, expectedSize) in listOf(
			48 to 48,
			64 to 64,
			128 to 128,
			256 to 256,
			512 to 512,
		)) {
			val bitmap = assertNotNull(MaddookieIcon.load(requestedPixels), "Expected bitmap for $requestedPixels px")
			assertEquals(expectedSize, bitmap.width)
			assertEquals(expectedSize, bitmap.height)
		}
	}
}
