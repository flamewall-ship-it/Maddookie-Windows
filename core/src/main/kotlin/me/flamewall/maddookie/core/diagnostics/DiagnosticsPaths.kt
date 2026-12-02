package me.flamewall.maddookie.core.diagnostics

import java.nio.file.Files
import java.nio.file.Path

object DiagnosticsPaths {
    val root: Path
        get() = System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let { Path.of(it, "Maddookie") }
            ?: Path.of(System.getProperty("user.home"), "AppData", "Roaming", "Maddookie")
    val logs: Path
        get() = root.resolve("logs")
    val heapDumps: Path
        get() = root.resolve("heapdumps")

    fun ensure() {
        Files.createDirectories(logs)
        Files.createDirectories(heapDumps)
    }
}
