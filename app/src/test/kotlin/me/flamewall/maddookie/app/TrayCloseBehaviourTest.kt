package me.flamewall.maddookie.app

import me.flamewall.maddookie.app.data.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class TrayCloseBehaviourTest {
    @Test
    fun minimizeToTrayDefaultsToOn() {
        assertEquals(true, AppSettings().minimizeToTray)
    }

    @Test
    fun closingHidesTheWindowWhenEnabledAndTheTrayExists() {
        assertEquals(
            CloseAction.HideToTray,
            closeActionFor(
                settings = AppSettings(minimizeToTray = true),
                traySupported = true,
                quitting = false,
            ),
        )
    }

    @Test
    fun closingQuitsWhenTheSettingIsOff() {
        assertEquals(
            CloseAction.Quit,
            closeActionFor(
                settings = AppSettings(minimizeToTray = false),
                traySupported = true,
                quitting = false,
            ),
        )
    }

    @Test
    fun closingQuitsWhenThePlatformHasNoTraySoTheWindowIsNeverTrapped() {
        assertEquals(
            CloseAction.Quit,
            closeActionFor(
                settings = AppSettings(minimizeToTray = true),
                traySupported = false,
                quitting = false,
            ),
        )
    }

    @Test
    fun anExplicitTrayExitAlwaysQuits() {
        assertEquals(
            CloseAction.Quit,
            closeActionFor(
                settings = AppSettings(minimizeToTray = true),
                traySupported = true,
                quitting = true,
            ),
        )
    }

    @Test
    fun theSettingRoundTripsAndOldFilesDefaultToOn() {
        val root = java.nio.file.Files.createTempDirectory("Maddookie-tray-setting")
        try {
            val file = root.resolve("settings.properties").toFile()
            java.nio.file.Files.writeString(file.toPath(), "playIntro=true\n")
            val store = me.flamewall.maddookie.app.data.AppSettingsStore(file)
            assertEquals(true, store.settings.value.minimizeToTray)

            store.update { it.copy(minimizeToTray = false) }
            assertEquals(false, me.flamewall.maddookie.app.data.AppSettingsStore(file).settings.value.minimizeToTray)
            store.update { it.copy(minimizeToTray = true) }
            assertEquals(true, me.flamewall.maddookie.app.data.AppSettingsStore(file).settings.value.minimizeToTray)
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test
    fun theTrayIconFallsBackToASolidPainterInsteadOfCrashing() {
        val painter = trayIcon()
        check(painter is androidx.compose.ui.graphics.painter.Painter)
    }
}
