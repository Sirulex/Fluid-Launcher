package dev.veil.launcher.data

private val plezyImdbId = Regex("tt[0-9]+", RegexOption.IGNORE_CASE)

/** A catalog link lets Plezy find a movie or pick the next episode of a show in its libraries. */
internal fun WatchItem.plezyPlaybackUrl(): String? {
    val ids = buildList {
        tmdb?.takeIf { it > 0 }?.let { add("tmdb=$it") }
        tvdb?.takeIf { it > 0 }?.let { add("tvdb=$it") }
        imdb?.takeIf(plezyImdbId::matches)?.let { add("imdb=$it") }
    }
    if (ids.isEmpty()) return null
    val type = if (isMovie) "movie" else "show"
    return ids.joinToString(separator = "&", prefix = "plezy://play?type=$type&")
}
