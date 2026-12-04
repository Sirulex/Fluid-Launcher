package dev.veil.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlezyTest {
    @Test fun movieIncludesAvailableCatalogIds() {
        val item = WatchItem(isMovie = true, title = "Movie", traktId = 1, imdb = "tt0133093", tmdb = 603)
        assertEquals("plezy://play?type=movie&tmdb=603&imdb=tt0133093", item.plezyPlaybackUrl())
    }

    @Test fun episodeHandsOffTheShowWithAValidId() {
        val item = WatchItem(
            isMovie = false, title = "Show", traktId = null, imdb = "invalid", tmdb = null,
            tvdb = 81189, season = 2, episode = 3,
        )
        assertEquals("plezy://play?type=show&tvdb=81189", item.plezyPlaybackUrl())
    }

    @Test fun missingCatalogIdsDoNotProduceALink() {
        val item = WatchItem(isMovie = true, title = "Movie", traktId = 1, imdb = null, tmdb = 0)
        assertNull(item.plezyPlaybackUrl())
    }
}
