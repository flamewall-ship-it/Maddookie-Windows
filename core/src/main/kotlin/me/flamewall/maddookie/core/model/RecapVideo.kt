package me.flamewall.maddookie.core.model

data class RecapVideo(
    val id: String,
    val title: String,
    val channelName: String,
    val durationSeconds: Long,
    val thumbnailUrl: String,
)