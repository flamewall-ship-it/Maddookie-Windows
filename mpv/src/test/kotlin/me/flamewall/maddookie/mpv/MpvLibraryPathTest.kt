package me.flamewall.maddookie.mpv

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class MpvLibraryPathTest {

    @Test
    fun propertyOverrideWins() {
        val dir = Files.createTempDirectory("maddookie-mpv-property-")
        val library = dir.resolve("libmpv-2.dll")
        Files.writeString(library, "stub")

        val previous = System.getProperty("Maddookie.mpv.library")
        System.setProperty("Maddookie.mpv.library", library.toString())
        try {
            assertEquals(library.toString(), Mpv.defaultLibraryPath())
            assertEquals(library.toString(), System.getProperty("Maddookie.mpv.library"))
        } finally {
            if (previous == null) {
                System.clearProperty("Maddookie.mpv.library")
            } else {
                System.setProperty("Maddookie.mpv.library", previous)
            }
            dir.toFile().deleteRecursively()
        }
    }
}