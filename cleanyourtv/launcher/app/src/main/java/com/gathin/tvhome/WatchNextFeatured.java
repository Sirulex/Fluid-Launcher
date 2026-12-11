package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
    private final LinearLayout artworkColumn;
    private final FrameLayout details;
    private final PageIndicator indicator;
    private final ImageView[] images = new ImageView[2];
    private final Details[] pages = new Details[2];
    private int current = -1;

    WatchNextFeatured(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        setClipChildren(false);
        artworkColumn = new LinearLayout(context);
        artworkColumn.setOrientation(VERTICAL);
        artworkColumn.setClipChildren(false);
        addView(artworkColumn, new LayoutParams(0, LayoutParams.MATCH_PARENT));

        art = new FrameLayout(context);
        art.setId(R.id.watchNextCard);
        art.setFocusable(true);
        art.setClipToOutline(true);
        artworkColumn.addView(art, new LayoutParams(LayoutParams.MATCH_PARENT, 0));
        indicator = new PageIndicator(context);
        artworkColumn.addView(indicator, new LayoutParams(LayoutParams.MATCH_PARENT, 0));

        details = new FrameLayout(context);
        addView(details, new LayoutParams(0, 0, 1));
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
        LayoutParams columnParams = (LayoutParams) artworkColumn.getLayoutParams();
        columnParams.width = geometry.width();
        artworkColumn.setLayoutParams(columnParams);
        LayoutParams artParams = (LayoutParams) art.getLayoutParams();
        artParams.height = geometry.height();
        art.setLayoutParams(artParams);
        LayoutParams indicatorParams = (LayoutParams) indicator.getLayoutParams();
        indicatorParams.height = geometry.indicatorHeight();
        indicator.setLayoutParams(indicatorParams);
        LayoutParams detailsParams = (LayoutParams) details.getLayoutParams();
        detailsParams.leftMargin = gap;
        detailsParams.height = geometry.height();
        details.setLayoutParams(detailsParams);

        int detailsWidth = width - geometry.width() - gap;
        float heading = Math.min(geometry.height() * 0.15f, detailsWidth * 0.082f);
        for (Details page : pages) page.size(heading, geometry.height(), detailsWidth * 0.055f);
    }

    void show(Drawable artwork, boolean hasPoster, String title, String metadata, String description,
              int index, int count, boolean animate) {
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
        String position = getContext().getString(R.string.watch_next_position, index + 1, count);
        art.setContentDescription((metadata.isEmpty() ? title : title + ", " + metadata) + ", " + position);
        indicator.select(index, count, animate);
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
        indicator.select(0, 0, false);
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

    private static final class PageIndicator extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private ValueAnimator slide;
        private float position;
        private int count;

        PageIndicator(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void select(int selected, int count, boolean animate) {
            if (slide != null) {
                slide.cancel();
                slide = null;
            }
            if (animate && this.count == count && position != selected) {
                slide = ValueAnimator.ofFloat(position, selected);
                slide.setDuration(190);
                slide.addUpdateListener(value -> {
                    position = (float) value.getAnimatedValue();
                    invalidate();
                });
                slide.start();
            } else {
                position = selected;
            }
            this.count = count;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            if (count == 0) return;
            float radius = Math.min(getHeight() * 0.13f, getWidth() / (7f * count));
            float spacing = 5.5f * radius;
            float start = (getWidth() - spacing * (count - 1)) / 2f;
            float y = getHeight() * 0.65f;
            paint.setColor(0x66FFFFFF);
            for (int i = 0; i < count; i++) canvas.drawCircle(start + i * spacing, y, radius, paint);
            float active = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? count - 1 - position : position;
            float x = start + active * spacing;
            paint.setColor(Color.WHITE);
            canvas.drawRoundRect(x - 2f * radius, y - radius, x + 2f * radius, y + radius, radius, radius, paint);
        }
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
            description = text(context, 0xEBFFFFFF, 6);
            addView(title, new LayoutParams(-1, 0));
            addView(metadata, new LayoutParams(-1, 0));
            addView(description, new LayoutParams(-1, 0));
        }

        void size(float heading, int height, float bodyLimit) {
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, heading);
            int headingHeight = title.getLineHeight() * title.getMaxLines();
            int remaining = height - headingHeight;
            int bodyLines = metadata.getMaxLines() + description.getMaxLines();
            int lineBudget = Math.max(1, remaining / bodyLines);
            float body = Math.min(bodyLimit, remaining / 9f);
            description.setTextSize(TypedValue.COMPLEX_UNIT_PX, body);
            int lineHeight = description.getLineHeight();
            if (lineHeight > lineBudget) {
                body *= (lineBudget - 0.5f) / lineHeight;
                description.setTextSize(TypedValue.COMPLEX_UNIT_PX, body);
                lineHeight = description.getLineHeight();
            }
            metadata.setTextSize(TypedValue.COMPLEX_UNIT_PX, body);
            int gap = Math.max(0, Math.min(Math.round(body * 0.2f), remaining - bodyLines * lineHeight));
            setHeight(title, headingHeight);
            setHeight(metadata, lineHeight + gap);
            setHeight(description, lineHeight * description.getMaxLines());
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

        private static void setHeight(TextView view, int height) {
            LayoutParams params = (LayoutParams) view.getLayoutParams();
            params.height = height;
            view.setLayoutParams(params);
        }
    }
}
