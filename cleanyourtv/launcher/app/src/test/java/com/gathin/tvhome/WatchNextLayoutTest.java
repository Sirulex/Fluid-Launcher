package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WatchNextLayoutTest {
    @Test
    public void threeCardsFillTheDockEvenWhenTheArtworkHeightIsConstrained() {
        int width = 1512;
        int gap = WatchNextLayout.gap(width);
        float[] aspects = {16f / 9, 3f / 2, 2f / 3};
        WatchNextLayout.Cards cards = WatchNextLayout.cards(width, 240, gap, aspects);
        assertEquals(width, cards.widths()[0] + cards.widths()[1] + cards.widths()[2] + 2 * gap);
        assertEquals(240, cards.height() + cards.titleHeight());
        assertTrue(cards.widths()[0] > cards.widths()[1]);
        assertTrue(cards.widths()[1] > cards.widths()[2]);
    }

    @Test
    public void shelfUsesTheSameLayoutProportionsAtTwiceTheResolution() {
        int width = 1500, height = 450;
        float[] aspects = {16f / 9, 16f / 9, 16f / 9};
        WatchNextLayout.Cards small = WatchNextLayout.cards(width, height, WatchNextLayout.gap(width), aspects);
        WatchNextLayout.Cards large = WatchNextLayout.cards(width * 2, height * 2, WatchNextLayout.gap(width * 2), aspects);
        assertEquals(small.height() * 2, large.height(), 1);
        assertEquals(small.titleHeight() * 2, large.titleHeight(), 1);
        for (int i = 0; i < aspects.length; i++) assertEquals(small.widths()[i] * 2, large.widths()[i], 1);

        WatchNextLayout.Featured smallFeatured = WatchNextLayout.featured(width, height, 2 * WatchNextLayout.gap(width));
        WatchNextLayout.Featured largeFeatured = WatchNextLayout.featured(width * 2, height * 2, 2 * WatchNextLayout.gap(width * 2));
        assertEquals(smallFeatured.height() * 2, largeFeatured.height(), 1);
        assertEquals(smallFeatured.width() * 2, largeFeatured.width(), 1);
        assertEquals(height, smallFeatured.totalHeight());
        assertEquals(smallFeatured.indicatorHeight() * 2, largeFeatured.indicatorHeight(), 1);
        assertTrue(width - smallFeatured.width() - 2 * WatchNextLayout.gap(width) > width / 3);
    }

    @Test
    public void shelfReservesRoomForFocusZoomOnBothSides() {
        int width = 1128;
        float scale = 1.025f;
        int margin = WatchNextLayout.focusRoom(width, scale);
        assertTrue(width + 2 * margin >= width * scale);
    }

    @Test
    public void fewerCardsLeaveRoomForMoreEntriesAndUnknownSettingsUseCards() {
        WatchNextLayout.Cards cards = WatchNextLayout.cards(1500, 500, 18, new float[] {16f / 9});
        assertEquals(500, cards.widths()[0]);
        assertEquals(WatchNextLayout.CARDS, WatchNextLayout.fromKey(null));
        assertEquals(WatchNextLayout.CARDS, WatchNextLayout.fromKey("old-value"));
        assertEquals(WatchNextLayout.FEATURED, WatchNextLayout.fromKey("featured"));
    }
}
