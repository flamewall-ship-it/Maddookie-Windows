package me.flamewall.maddookie.app.screens

import me.flamewall.maddookie.app.ui.HOME_PAGE_LIMIT
import me.flamewall.maddookie.app.ui.HOME_PAGE_SIZE
import me.flamewall.maddookie.core.model.AnimeCard

internal fun mergeHomeCards(existing: List<AnimeCard>, incoming: List<AnimeCard>): List<AnimeCard> =
	(existing + incoming).distinctBy { it.id }

internal fun homePageCount(size: Int): Int =
	((size + HOME_PAGE_SIZE - 1) / HOME_PAGE_SIZE).coerceIn(1, HOME_PAGE_LIMIT)

internal fun <T> homePage(items: List<T>, page: Int): List<T> =
	items.drop((page.coerceIn(1, HOME_PAGE_LIMIT) - 1) * HOME_PAGE_SIZE).take(HOME_PAGE_SIZE)
