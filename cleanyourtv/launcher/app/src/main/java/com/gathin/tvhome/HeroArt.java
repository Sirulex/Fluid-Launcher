package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * Makes soft backdrops for the dock and Watch Next. The blur is baked into a 48×27 bitmap that
 * the ImageView stretches to fit the screen.
 */
final class HeroArt {
    static final int W = 48, H = 27;
    private static final float SATURATION = 1.7f;
    private static final int[] POSTER_RADII = {1, 3, 5};

    private HeroArt() {
    }

    /** The softened artwork, about 5 KB; null when there is nothing to draw. */
    static Bitmap from(Drawable live) {
        if (live == null) return null;
        // Draw a private copy: changing the bounds of the drawable a tile shows would blank the tile.
        Drawable d = live.getConstantState() != null ? live.getConstantState().newDrawable().mutate() : live;
        Rect saved = new Rect(d.getBounds());
        Bitmap big = Bitmap.createBitmap(W * 4, H * 4, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(big);
        c.drawColor(Color.BLACK);
        d.setBounds(0, 0, big.getWidth(), big.getHeight());
        d.draw(c);
        d.setBounds(saved);
        return soften(big, 2, 3, true);
    }

    /** Keeps a poster's proportions and dims it so the text and tiles remain readable. */
    static Bitmap fromPoster(Bitmap art, int blurLevel) {
        int width = Math.min(art.getWidth(), Math.max(1, art.getHeight() * W / H));
        int height = Math.min(art.getHeight(), Math.max(1, art.getWidth() * H / W));
        int left = (art.getWidth() - width) / 2;
        int top = (art.getHeight() - height) / 2;
        Bitmap big = Bitmap.createBitmap(W * 4, H * 4, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(big);
        canvas.drawColor(Color.BLACK);
        canvas.drawBitmap(art, new Rect(left, top, left + width, top + height),
                new Rect(0, 0, big.getWidth(), big.getHeight()),
                new Paint(Paint.FILTER_BITMAP_FLAG));
        canvas.drawColor(0x80000000);
        if (blurLevel == Config.WATCH_NEXT_BLUR_VERY_LIGHT) return soften(big, 1, 2, false);
        return soften(big, POSTER_RADII[blurLevel - 1], 3, false);
    }

    private static Bitmap soften(Bitmap big, int radius, int passes, boolean boostColor) {
        // Halve twice: each filtered halving averages 2×2 pixels, where one 4× step would skip most of them.
        Bitmap half = Bitmap.createScaledBitmap(big, W * 2, H * 2, true);
        big.recycle();
        Bitmap small = Bitmap.createScaledBitmap(half, W, H, true);
        half.recycle();

        int[] px = new int[W * H];
        small.getPixels(px, 0, W, 0, 0, W, H);
        if (boostColor) saturate(px);
        // Repeated box passes approximate a Gaussian blur.
        for (int pass = 0; pass < passes; pass++) {
            px = boxBlur(px, W, H, radius, true);
            px = boxBlur(px, W, H, radius, false);
        }
        Bitmap out = small.isMutable() ? small : small.copy(Bitmap.Config.ARGB_8888, true);
        if (out != small) small.recycle();
        out.setPixels(px, 0, W, 0, 0, W, H);
        return out;
    }

    private static void saturate(int[] px) {
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
            float lum = 0.2126f * r + 0.7152f * g + 0.0722f * b;
            px[i] = Color.rgb(clamp(lum + (r - lum) * SATURATION), clamp(lum + (g - lum) * SATURATION),
                    clamp(lum + (b - lum) * SATURATION));
        }
    }

    private static int clamp(float v) {
        return v < 0 ? 0 : v > 255 ? 255 : Math.round(v);
    }

    /** One box blur pass along rows (horizontal) or columns, edges clamped. */
    private static int[] boxBlur(int[] src, int w, int h, int radius, boolean horizontal) {
        int[] dst = new int[src.length];
        int lines = horizontal ? h : w, length = horizontal ? w : h, span = 2 * radius + 1;
        for (int line = 0; line < lines; line++) {
            for (int i = 0; i < length; i++) {
                int r = 0, g = 0, b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int j = Math.max(0, Math.min(length - 1, i + k));
                    int p = horizontal ? src[line * w + j] : src[j * w + line];
                    r += Color.red(p);
                    g += Color.green(p);
                    b += Color.blue(p);
                }
                dst[horizontal ? line * w + i : i * w + line] = Color.rgb(r / span, g / span, b / span);
            }
        }
        return dst;
    }
}
