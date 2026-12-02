package me.flamewall.maddookie.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.flamewall.maddookie.app.data.CaveDownloads
import me.flamewall.maddookie.app.data.DownloadStatus
import me.flamewall.maddookie.app.data.LocalEpisode
import me.flamewall.maddookie.app.ui.MaddookieColors

@Composable
internal fun CaveDownloadsScreen(downloads: CaveDownloads, onPlay: (LocalEpisode) -> Unit, onBrowse: () -> Unit) {
	val episodes by downloads.episodes.collectAsState()
	val jobs by downloads.queue.jobs.collectAsState()
	LazyColumn(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
		item { Text("Downloads", color = MaddookieColors.Foreground, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
		item { Text("Cave downloads are saved in Anime Collection inside your download folder. Files remain visible outside Maddookie.", color = MaddookieColors.MutedForeground) }
		if (episodes.isEmpty() && jobs.isEmpty()) {
			item {
				Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					Text("No Cave downloads yet. Open a title to download its episodes.", color = MaddookieColors.MutedForeground)
					Button(onClick = onBrowse) { Text("Browse") }
				}
			}
		}
		if (jobs.isNotEmpty()) item { Text("Queue", color = MaddookieColors.Foreground, fontWeight = FontWeight.SemiBold) }
		items(jobs, key = { "job-${it.id}" }) { job ->
			Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
				Column(Modifier.weight(1f)) {
					Text("${job.title} · Episode ${job.episode}", color = MaddookieColors.Foreground)
					val status = when (job.status) {
						DownloadStatus.Queued -> "Queued"
						DownloadStatus.Running -> job.progressFraction?.let { "Downloading ${(it * 100).toInt()}%" } ?: "Downloading"
						DownloadStatus.Done -> "Finished"
						DownloadStatus.Failed -> "Failed: ${job.error.orEmpty()}"
						DownloadStatus.Cancelled -> "Cancelled"
					}
					Text(status, color = MaddookieColors.MutedForeground)
				}
				if (job.status == DownloadStatus.Failed || job.status == DownloadStatus.Cancelled) {
					TextButton(onClick = { downloads.queue.retry(job.id) }) { Text("Retry") }
				}
				TextButton(onClick = { downloads.queue.remove(job.id) }) {
					Text(if (job.status == DownloadStatus.Running || job.status == DownloadStatus.Queued) "Cancel" else "Remove")
				}
			}
		}
		if (episodes.isNotEmpty()) item { Text("Saved episodes", color = MaddookieColors.Foreground, fontWeight = FontWeight.SemiBold) }
		items(episodes, key = { "episode-${it.anime.id}-${it.episode}-${it.audio}" }) { episode ->
			Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
				Column(Modifier.weight(1f)) {
					Text(episode.anime.title, color = MaddookieColors.Foreground)
					Text("Episode ${episode.episode} · ${episode.audio.uppercase()}", color = MaddookieColors.MutedForeground)
				}
				TextButton(onClick = { onPlay(episode) }) { Text("Play") }
			}
		}
	}
}
