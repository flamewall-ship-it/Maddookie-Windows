package me.flamewall.maddookie.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.flamewall.maddookie.app.data.Dependency
import me.flamewall.maddookie.app.data.DependencyManager
import me.flamewall.maddookie.app.data.DependencyState
import me.flamewall.maddookie.app.data.DependencyStatus
import me.flamewall.maddookie.app.ui.MaddookieColors
import me.flamewall.maddookie.app.ui.PageScrollbar

internal fun formatSetupBytes(value: Long): String {
    if (value <= 0L) return "0 B"
    val units = listOf("B", "KB", "MB", "GB")
    var amount = value.toDouble()
    var unit = 0
    while (amount >= 1024.0 && unit < units.lastIndex) {
        amount /= 1024.0
        unit++
    }
    val digits = if (unit == 0 || amount >= 100.0) 0 else 1
    return "%.${digits}f %s".format(amount, units[unit])
}

@Composable
fun SetupScreen(manager: DependencyManager, onContinue: () -> Unit) {
    val states by manager.states.collectAsState()
    val dependencies = Dependency.entries.map { requireNotNull(states[it]) }
    val complete = dependencies.all { it.status == DependencyStatus.Installed }

    LaunchedEffect(manager) { manager.start() }

    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaddookieColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Maddookie setup",
                    color = MaddookieColors.Foreground,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Downloading missing runtimes. First-time setup may take a few minutes; failures show the service and step that needs attention.",
                    color = MaddookieColors.MutedForeground,
                    fontSize = 14.sp,
                )
            }

            dependencies.forEach { state ->
                DependencyCard(
                    state = state,
                    onRetry = { manager.retry(state.dependency) },
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    onClick = manager::retryAll,
                    enabled = !complete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaddookieColors.MutedForeground),
                ) {
                    Text("Retry all")
                }
                Button(
                    onClick = onContinue,
                    enabled = complete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaddookieColors.Primary,
                        contentColor = MaddookieColors.PrimaryForeground,
                        disabledContainerColor = MaddookieColors.Secondary,
                        disabledContentColor = MaddookieColors.MutedForeground,
                    ),
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        PageScrollbar(scrollState, Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
private fun DependencyCard(state: DependencyState, onRetry: () -> Unit) {
    val label = when (state.dependency) {
        Dependency.JRE -> "Java runtime"
        Dependency.MPV -> "mpv player"
        Dependency.FFMPEG -> "ffmpeg tools"
        Dependency.UPSCALER -> "Upscaler models"
    }
    val detail = when (state.status) {
        DependencyStatus.Pending -> "Waiting"
        DependencyStatus.Resolving -> "Checking download source…"
        DependencyStatus.Downloading -> listOfNotNull(
            state.totalBytes.takeIf { it > 0L }?.let { "${formatSetupBytes(state.bytes)} / ${formatSetupBytes(it)}" },
            state.speedBps.takeIf { it > 0L }?.let { "${formatSetupBytes(it)}/s" },
        ).joinToString(" · ").ifBlank { "Downloading…" }
        DependencyStatus.Verifying -> "Verifying checksum"
        DependencyStatus.Extracting -> "Installing"
        DependencyStatus.Installed -> "Ready"
        DependencyStatus.Failed -> state.error ?: "Setup failed"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaddookieColors.Card)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (state.status) {
                DependencyStatus.Installed -> Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaddookieColors.Success,
                    modifier = Modifier.size(20.dp),
                )
                DependencyStatus.Resolving, DependencyStatus.Downloading, DependencyStatus.Verifying, DependencyStatus.Extracting ->
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaddookieColors.Primary,
                        strokeWidth = 2.dp,
                    )
                else -> Box(Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = MaddookieColors.Foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    detail,
                    color = if (state.status == DependencyStatus.Failed) MaddookieColors.Destructive else MaddookieColors.MutedForeground,
                    fontSize = 12.sp,
                    maxLines = 4,
                )
            }
            if (state.status == DependencyStatus.Failed) {
                TextButton(onClick = onRetry) { Text("Retry", color = MaddookieColors.Primary) }
            }
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { state.progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = if (state.status == DependencyStatus.Failed) MaddookieColors.Destructive else MaddookieColors.Primary,
            trackColor = MaddookieColors.Secondary,
        )
    }
}
