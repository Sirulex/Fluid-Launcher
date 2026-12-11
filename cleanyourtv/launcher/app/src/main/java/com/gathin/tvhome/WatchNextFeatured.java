package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One focused poster and a fixed details column. The two content layers fade in place. */
final class WatchNextFeatured extends LinearLayout {
    final FrameLayout art;
    private final FrameLayout details;
    private final ImageView[] images = new ImageView[2];
    private final Details[] pages = new Details[2];
    private int current = -1;

    WatchNextFeatured(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        setClipChildren(false);
        art = new FrameLayout(context);
        art.setId(R.id.watchNextCard);
        art.setFocusable(true);
        art.setClipToOutline(true);
        addView(art, new LayoutParams(0, LayoutParams.MATCH_PARENT));

        details = new FrameLayout(context);
        addView(details, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        for (int i = 0; i < images.length; i++) {
            ImageView image = new ImageView(context);
            image.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            image.setAlpha(0f);
            art.addView(image, new FrameLayout.LayoutParams(-1, -1));
            images[i] = image;

            Details page = new Details(context);
            page.setAlpha(0f);
            page.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            details.addView(page, new FrameLayout.LayoutParams(-1, -1));
            pages[i] = page;
        }
    }

    void size(WatchNextLayout.Featured geometry, int width, int gap) {
        LayoutParams artParams = (LayoutParams) art.getLayoutParams();
        artParams.width = geometry.width();
        art.setLayoutParams(artParams);
        LayoutParams detailsParams = (LayoutParams) details.getLayoutParams();
        detailsParams.leftMargin = gap;
        details.setLayoutParams(detailsParams);

        int detailsWidth = width - geometry.width() - gap;
        float heading = Math.min(geometry.height() * 0.16f, detailsWidth * 0.082f);
        float body = Math.min(geometry.height() * 0.085f, detailsWidth * 0.055f);
        for (Details page : pages) page.size(heading, body);
    }

    void show(Drawable artwork, boolean hasPoster, String title, String metadata, String description, boolean animate) {
        int next = current == 0 ? 1 : 0;
        ImageView image = images[next];
        Details page = pages[next];
        image.animate().cancel();
        page.animate().cancel();
        image.setAlpha(0f);
        page.setAlpha(0f);
        image.setScaleType(hasPoster ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_INSIDE);
        image.setImageDrawable(artwork);
        page.title.setText(title);
        page.metadata.setText(metadata);
        page.description.setText(description);
        page.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        art.setContentDescription(metadata.isEmpty() ? title : title + ", " + metadata);
        image.bringToFront();
        page.bringToFront();

        if (current >= 0) {
            pages[current].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            fade(images[current], 0f, animate);
            fade(pages[current], 0f, animate);
        }
        fade(image, 1f, animate && current >= 0);
        fade(page, 1f, animate && current >= 0);
        current = next;
    }

    void clear() {
        art.setContentDescription(null);
        for (int i = 0; i < images.length; i++) {
            fade(images[i], 0f, false);
            images[i].setImageDrawable(null);
            fade(pages[i], 0f, false);
            pages[i].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            pages[i].title.setText(null);
            pages[i].metadata.setText(null);
            pages[i].description.setText(null);
        }
        current = -1;
    }

    private static void fade(View view, float alpha, boolean animate) {
        view.animate().cancel();
        if (animate) view.animate().alpha(alpha).setDuration(180).start();
        else view.setAlpha(alpha);
    }

    private static final class Details extends LinearLayout {
        final TextView title;
        final TextView metadata;
        final TextView description;

        Details(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_VERTICAL);
            title = text(context, Color.WHITE, 2);
            title.setTypeface(UiFont.get(context, R.string.font_medium));
            metadata = text(context, 0xD9FFFFFF, 1);
            description = text(context, 0xEBFFFFFF, 4);
            addView(title, new LayoutParams(-1, 0));
            addView(metadata, new LayoutParams(-1, 0));
            addView(description, new LayoutParams(-1, 0));
        }

        void size(float heading, float body) {
            size(title, heading, 2.4f);
            size(metadata, body, 1.5f);
            size(description, body, 4.8f);
        }

        private static TextView text(Context context, int color, int lines) {
            TextView view = new TextView(context);
            view.setTextColor(color);
            view.setTypeface(UiFont.get(context, R.string.font_regular));
            view.setIncludeFontPadding(false);
            view.setMaxLines(lines);
            view.setEllipsize(TextUtils.TruncateAt.END);
            return view;
        }

        private static void size(TextView view, float pixels, float lineRoom) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, pixels);
            LayoutParams params = (LayoutParams) view.getLayoutParams();
            params.height = (int) Math.ceil(pixels * lineRoom);
            view.setLayoutParams(params);
        }
    }
}
