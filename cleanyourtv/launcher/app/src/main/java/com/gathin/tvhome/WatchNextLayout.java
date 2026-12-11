package com.gathin.tvhome;

/** Continue Watching sizes its artwork in the measured space above the dock. */
enum WatchNextLayout {
    CARDS("cards"),
    FEATURED("featured");

    final String key;

    WatchNextLayout(String key) { this.key = key; }

    static WatchNextLayout fromKey(String key) {
        for (WatchNextLayout layout : values()) if (layout.key.equals(key)) return layout;
        return CARDS;
    }

    private static final float WIDE_ART = 16f / 9;
    private static final int CARDS_ACROSS = 3;
    private static final float FEATURED_ART_SHARE = 0.62f;

    static int gap(int width) { return Math.max(1, Math.round(width * 0.012f)); }

    static int focusRoom(int width, float scale) {
        return (int) Math.ceil(width * (scale - 1f) / 2f);
    }

    record Cards(int height, int titleHeight, int[] widths) {}
    record Featured(int width, int height, int indicatorHeight) {
        int totalHeight() { return height + indicatorHeight; }
    }

    static Cards cards(int width, int height, int gap, float[] aspects) {
        int contentWidth = width - gap * (aspects.length - 1);
        float totalAspect = 0;
        for (float aspect : aspects) totalAspect += aspect;
        // A shelf with one or two entries leaves space for a third, instead of magnifying its artwork.
        float fullRowAspect = aspects.length < CARDS_ACROSS ? Math.max(CARDS_ACROSS * WIDE_ART, totalAspect) : totalAspect;
        float pixelsPerAspect = contentWidth / fullRowAspect;
        int titleHeight = Math.min(Math.round(width * 0.045f), height / 4);
        int artHeight = Math.min(height - titleHeight, Math.round(pixelsPerAspect));
        int[] widths = new int[aspects.length];
        int previousEdge = 0;
        float edge = 0;
        for (int i = 0; i < widths.length; i++) {
            edge += aspects[i];
            // Round edges, so when a row fills the dock, its right edge lands on the dock's right edge.
            int nextEdge = Math.round(edge * pixelsPerAspect);
            widths[i] = nextEdge - previousEdge;
            previousEdge = nextEdge;
        }
        return new Cards(artHeight, titleHeight, widths);
    }

    static Featured featured(int width, int height, int gap) {
        int indicatorHeight = Math.min(gap, height / 5);
        int artHeight = height - indicatorHeight;
        int artWidth = Math.min(Math.round((width - gap) * FEATURED_ART_SHARE), (int) (artHeight * WIDE_ART));
        return new Featured(artWidth, Math.min(artHeight, Math.round(artWidth / WIDE_ART)), indicatorHeight);
    }
}
