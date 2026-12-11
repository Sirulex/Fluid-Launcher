package com.gathin.tvhome;

import static android.media.tv.TvContract.WatchNextPrograms.*;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/** A read-only shelf of Android TV Watch Next cards. Published links stay in the app that supplied them. */
final class WatchNextShelf {
    static final int PERMISSION_REQUEST = 43;
    static final int CARD_RADIUS_DP = 12;
    static final float FOCUS_SCALE = 1.025f;
    private static final String PERMISSION = "android.permission.READ_TV_LISTINGS";
    private static final String ENABLED = "enabled";
    private static final int MAX_CARDS = 4;
    private static final int CARD_GAP_DP = 10;
    private static final int SIDE_ROOM_DP = 10;
    private static final int FOCUS_ROOM_DP = 4;
    private static final int MAX_ART_HEIGHT_DP = 168;
    private static final int MIN_ART_HEIGHT_DP = 50;
    private static final int TITLE_HEIGHT_DP = 42;
    private static final int FADE_MS = 180;
    private static final String[] COLUMNS = { _ID, COLUMN_PACKAGE_NAME, COLUMN_TITLE, COLUMN_INTENT_URI,
            COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS, COLUMN_WATCH_NEXT_TYPE,
            COLUMN_THUMBNAIL_URI, COLUMN_THUMBNAIL_ASPECT_RATIO, COLUMN_POSTER_ART_URI,
            COLUMN_POSTER_ART_ASPECT_RATIO };

    private record Artwork(String uri, int aspect) {}
    private record Entry(long id, String pkg, String title, String link, long engagement,
                         Artwork thumbnail, Artwork poster) {}
    private record Card(Entry entry, Bitmap art, Bitmap backdrop, float aspect) {}

    private final Activity activity;
    private final ContentResolver resolver;
    private final SharedPreferences prefs;
    private final LinearLayout shelf;
    private final LinearLayout cards;
    private final TextView title;
    private final Runnable reposition;
    private final Runnable focusTop;
    private final Consumer<View> focusDock;
    private final boolean animations;
    private final int blurLevel;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Runnable refresh = this::refresh;
    private final ContentObserver observer = new ContentObserver(main) {
        @Override public void onChange(boolean selfChange, Uri uri) { scheduleRefresh(); }
    };
    private boolean active;
    private boolean observing;
    private boolean showEmptyNotice;
    private int generation;
    private long focusedId = -1;
    private long backdropId;
    private Future<?> pending;
    private int sizedWidth = -1;
    private int sizedBottom;
    private int shelfHeight;
    private boolean shelfVisible;

    WatchNextShelf(Activity activity, FrameLayout host, Runnable reposition, Runnable focusTop,
                   Consumer<View> focusDock, boolean animations, int blurLevel, long backdropId) {
        this.activity = activity;
        this.reposition = reposition;
        this.focusTop = focusTop;
        this.focusDock = focusDock;
        this.animations = animations;
        this.blurLevel = blurLevel;
        this.backdropId = backdropId;
        resolver = activity.getContentResolver();
        prefs = activity.getSharedPreferences("watch_next", Activity.MODE_PRIVATE);
        shelf = new LinearLayout(activity);
        shelf.setId(R.id.watchNextShelf);
        shelf.setOrientation(LinearLayout.VERTICAL);
        shelf.setClipChildren(false);
        shelf.setClipToPadding(false);
        // The host clips this shelf to its bounds. Keep space for the first, last and lower edges
        // to zoom inside the shelf, rather than outside it in a layout margin.
        shelf.setPadding(dp(SIDE_ROOM_DP), 0, dp(SIDE_ROOM_DP), dp(FOCUS_ROOM_DP));
        shelf.setAlpha(0f);
        shelf.setVisibility(View.GONE);
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(-1, 0);
        host.addView(shelf, placement);

        title = new TextView(activity);
        title.setId(R.id.watchNextTitle);
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setTypeface(UiFont.get(activity, R.string.font_light));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setVisibility(View.INVISIBLE);
        shelf.addView(title, new LinearLayout.LayoutParams(-1, dp(TITLE_HEIGHT_DP)));
        cards = new LinearLayout(activity);
        cards.setClipChildren(false);
        shelf.addView(cards, new LinearLayout.LayoutParams(-1, 0, 1));
        shelf.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (shelf.hasFocus()) shelf.post(reposition);
        });
    }

    boolean enabled() { return hasPermission() && prefs.getBoolean(ENABLED, true); }

    void toggle() {
        if (!hasPermission()) {
            activity.requestPermissions(new String[] { PERMISSION }, PERMISSION_REQUEST);
            return;
        }
        setEnabled(!enabled());
    }

    void permissionResult() {
        if (hasPermission()) setEnabled(true);
        else message(R.string.watch_next_permission);
    }

    private void setEnabled(boolean enabled) {
        prefs.edit().putBoolean(ENABLED, enabled).apply();
        showEmptyNotice = enabled;
        sync();
    }

    void resume() { active = true; sync(); }

    void pause() {
        active = false;
        cancelRefresh();
        stopObserving();
    }

    void close() { pause(); worker.shutdownNow(); }

    private boolean hasPermission() {
        return activity.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private void sync() {
        if (!active) return;
        if (!enabled()) {
            cancelRefresh();
            stopObserving();
            backdropId = -1;
            render(Collections.emptyList());
            return;
        }
        if (!observing) {
            try {
                resolver.registerContentObserver(CONTENT_URI, true, observer);
                observing = true;
            } catch (RuntimeException ignored) {
                // A missing vendor provider still leaves the dock usable.
            }
        }
        scheduleRefresh();
    }

    private void stopObserving() {
        if (!observing) return;
        resolver.unregisterContentObserver(observer);
        observing = false;
    }

    private void cancelRefresh() {
        main.removeCallbacks(refresh);
        generation++;
        if (pending != null) pending.cancel(true);
    }

    private void scheduleRefresh() {
        if (!active || !enabled()) return;
        main.removeCallbacks(refresh);
        main.postDelayed(refresh, 150);
    }

    private void refresh() {
        cancelRefresh();
        int request = generation;
        pending = worker.submit(() -> {
            List<Card> result = query();
            main.post(() -> {
                if (!active || request != generation) return;
                render(result);
                if (showEmptyNotice && result.isEmpty()) message(R.string.watch_next_empty);
                showEmptyNotice = false;
            });
        });
    }

    private List<Card> query() {
        List<Entry> entries = new ArrayList<>();
        try (Cursor cursor = resolver.query(CONTENT_URI, COLUMNS, null, null, null)) {
            if (cursor != null) while (cursor.moveToNext()) {
                if (Thread.currentThread().isInterrupted()) return Collections.emptyList();
                String pkg = cursor.getString(1);
                String title = cursor.getString(2);
                String link = cursor.getString(3);
                if (TextUtils.isEmpty(pkg) || pkg.equals(activity.getPackageName()) || TextUtils.isEmpty(title)
                        || TextUtils.isEmpty(link) || cursor.getInt(5) == WATCH_NEXT_TYPE_WATCHLIST) continue;
                entries.add(new Entry(cursor.getLong(0), pkg, title, link, cursor.getLong(4),
                        readArtwork(cursor, 6), readArtwork(cursor, 8)));
            }
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
        entries.sort(Comparator.comparingLong(Entry::engagement).reversed().thenComparingLong(Entry::id));
        List<Card> result = new ArrayList<>();
        for (Entry entry : entries) {
            if (Thread.currentThread().isInterrupted() || result.size() == MAX_CARDS) break;
            Artwork source = entry.thumbnail;
            Bitmap art = artwork(entry.pkg, source.uri);
            if (art == null) {
                source = entry.poster;
                art = artwork(entry.pkg, source.uri);
            }
            Bitmap backdrop = art == null || blurLevel == 0 ? null : HeroArt.fromPoster(art, blurLevel);
            result.add(new Card(entry, art, backdrop, aspect(source.aspect, art)));
        }
        return result;
    }

    private static Artwork readArtwork(Cursor cursor, int index) {
        return new Artwork(cursor.getString(index), cursor.isNull(index + 1) ? -1 : cursor.getInt(index + 1));
    }

    private static float aspect(int declared, Bitmap art) {
        // Fit the painted pixels, including when a provider's advertised ratio differs from its bitmap.
        if (art != null) return Math.max(0.5f, Math.min(3f, art.getWidth() / (float) art.getHeight()));
        return switch (declared) {
            case ASPECT_RATIO_16_9 -> 16f / 9;
            case ASPECT_RATIO_3_2 -> 3f / 2;
            case ASPECT_RATIO_4_3 -> 4f / 3;
            case ASPECT_RATIO_1_1 -> 1f;
            case ASPECT_RATIO_2_3 -> 2f / 3;
            default -> 16f / 9;
        };
    }

    private Bitmap artwork(String pkg, String value) {
        if (value == null) return null;
        Uri uri = Uri.parse(value);
        String authority = uri.getAuthority();
        if (authority == null) return null;
        try {
            if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
                ProviderInfo provider = activity.getPackageManager().resolveContentProvider(authority, 0);
                if (provider == null || !pkg.equals(provider.packageName)) return null;
            } else if (!ContentResolver.SCHEME_ANDROID_RESOURCE.equals(uri.getScheme()) || !pkg.equals(authority)) {
                return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream input = resolver.openInputStream(uri)) { BitmapFactory.decodeStream(input, null, options); }
            if (options.outWidth <= 0 || options.outHeight <= 0) return null;
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 640) options.inSampleSize *= 2;
            options.inJustDecodeBounds = false;
            try (InputStream input = resolver.openInputStream(uri)) { return BitmapFactory.decodeStream(input, null, options); }
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }

    private void render(List<Card> result) {
        boolean hadFocus = cards.hasFocus();
        if (hadFocus && result.isEmpty()) focusDock.accept(cards.getFocusedChild());
        cards.removeAllViews();
        title.setVisibility(View.INVISIBLE);
        for (Card card : result) addCard(card);
        sizedWidth = -1;
        reposition.run();
        if (hadFocus && !result.isEmpty()) focusCard();
    }

    private void addCard(Card card) {
        Entry entry = card.entry;
        ImageView tile = new ImageView(activity);
        tile.setId(R.id.watchNextCard);
        tile.setFocusable(true);
        tile.setContentDescription(entry.title);
        tile.setTag(card);
        tile.setBackground(rounded(Color.TRANSPARENT));
        tile.setClipToOutline(true);
        StateListDrawable rim = new StateListDrawable();
        rim.addState(new int[] { android.R.attr.state_focused }, rounded(Color.TRANSPARENT));
        rim.addState(new int[0], rounded(0x38ffffff));
        tile.setForeground(rim);
        // The layout already matches the bitmap's ratio. Filling the last rounded pixel avoids a gap
        // between the image and the rim, including after the tile is scaled around its center.
        tile.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (card.art != null) {
            tile.setImageBitmap(card.art);
        } else {
            tile.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            try {
                tile.setImageDrawable(activity.getPackageManager().getApplicationIcon(entry.pkg));
            } catch (PackageManager.NameNotFoundException ignored) {
                tile.setImageResource(android.R.drawable.ic_media_play);
            }
        }
        tile.setOnClickListener(v -> open(entry));
        tile.setOnFocusChangeListener((v, focused) -> {
            if (animations) {
                float scale = focused ? FOCUS_SCALE : 1f;
                tile.animate().scaleX(scale).scaleY(scale).setDuration(focused ? 160 : 140).start();
            }
            if (focused) {
                focusedId = entry.id;
                title.setText(entry.title);
                title.setVisibility(View.VISIBLE);
                if (card.backdrop != null && backdropId != entry.id) {
                    backdropId = entry.id;
                    reposition.run();
                }
            } else if (focusedId == entry.id) {
                title.setVisibility(View.INVISIBLE);
            }
        });
        tile.setOnKeyListener(this::navigate);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1);
        if (cards.getChildCount() != 0) params.setMarginStart(dp(CARD_GAP_DP));
        cards.addView(tile, params);
    }

    private void resize(int width, int bottom) {
        if (width == sizedWidth && bottom == sizedBottom) return;
        sizedWidth = width;
        sizedBottom = bottom;
        int count = cards.getChildCount();
        shelfHeight = 0;
        if (count == 0) return;
        float totalAspect = 0f;
        for (int i = 0; i < count; i++) totalAspect += ((Card) cards.getChildAt(i).getTag()).aspect;
        int space = width - dp(SIDE_ROOM_DP) * 2 - dp(CARD_GAP_DP) * (count - 1);
        int titleHeight = dp(TITLE_HEIGHT_DP);
        int focusRoom = dp(FOCUS_ROOM_DP);
        int centerRoom = bottom - 2 * titleHeight;
        int minHeight = dp(MIN_ART_HEIGHT_DP);
        int verticalLimit = centerRoom >= minHeight ? centerRoom : bottom - titleHeight - focusRoom;
        int artHeight = Math.min(dp(MAX_ART_HEIGHT_DP), Math.min(verticalLimit, (int) (space / totalAspect)));
        if (artHeight < minHeight) return;
        shelfHeight = titleHeight + artHeight + focusRoom;
        for (int i = 0; i < count; i++) {
            View tile = cards.getChildAt(i);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tile.getLayoutParams();
            params.width = (int) (artHeight * ((Card) tile.getTag()).aspect);
            tile.setLayoutParams(params);
        }
        FrameLayout.LayoutParams placement = (FrameLayout.LayoutParams) shelf.getLayoutParams();
        placement.height = shelfHeight;
        shelf.setLayoutParams(placement);
    }

    boolean position(int width, int bottom, boolean atDock) {
        resize(width, bottom);
        boolean visible = atDock && shelfHeight > 0;
        if (!visible && cards.hasFocus()) focusDock.accept(cards.getFocusedChild());
        // Keep the images centered in the open space. The title occupies the margin above them.
        int top = Math.max(0, (bottom - shelfHeight - dp(TITLE_HEIGHT_DP) + dp(FOCUS_ROOM_DP)) / 2);
        FrameLayout.LayoutParams placement = (FrameLayout.LayoutParams) shelf.getLayoutParams();
        if (placement.topMargin != top) {
            placement.topMargin = top;
            shelf.setLayoutParams(placement);
        }
        setShelfVisible(visible);
        return visible;
    }

    private void setShelfVisible(boolean visible) {
        if (shelfVisible == visible) return;
        shelfVisible = visible;
        // Keep the artwork drawn during the fade-out and take its cards out of focus search immediately.
        shelf.setDescendantFocusability(visible ? ViewGroup.FOCUS_BEFORE_DESCENDANTS : ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        shelf.setImportantForAccessibility(visible ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        float alpha = visible ? 1f : 0f;
        if (!animations) {
            shelf.setAlpha(alpha);
            shelf.setVisibility(visible ? View.VISIBLE : View.GONE);
            return;
        }
        shelf.animate().cancel();
        if (visible) shelf.setVisibility(View.VISIBLE);
        shelf.animate().alpha(alpha).setDuration(FADE_MS)
                .withEndAction(visible ? null : () -> shelf.setVisibility(View.GONE))
                .start();
    }

    boolean focusCard() {
        if (!shelfVisible) return false;
        for (int i = 0; i < cards.getChildCount(); i++) {
            View card = cards.getChildAt(i);
            if (((Card) card.getTag()).entry.id == focusedId) return card.requestFocus();
        }
        return cards.getChildAt(0).requestFocus();
    }

    long backdropId() { return backdropId; }

    Bitmap backdrop() {
        Bitmap first = null;
        for (int i = 0; i < cards.getChildCount(); i++) {
            Card card = (Card) cards.getChildAt(i).getTag();
            if (card.backdrop == null) continue;
            if (card.entry.id == backdropId) return card.backdrop;
            if (first == null) first = card.backdrop;
        }
        return first;
    }

    private boolean navigate(View tile, int key, KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
        switch (key) {
            case KeyEvent.KEYCODE_DPAD_UP: focusTop.run(); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN: focusDock.accept(tile); return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                int step = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1;
                if (cards.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) step = -step;
                int index = cards.indexOfChild(tile) + step;
                if (index >= 0 && index < cards.getChildCount()) cards.getChildAt(index).requestFocus();
                return true;
            default: return false;
        }
    }

    private void open(Entry entry) {
        try {
            Intent intent = Intent.parseUri(entry.link, Intent.URI_INTENT_SCHEME);
            if (intent.getSelector() == null
                    && (intent.getComponent() == null || entry.pkg.equals(intent.getComponent().getPackageName()))) {
                intent.setPackage(entry.pkg);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
                return;
            }
        } catch (URISyntaxException | RuntimeException ignored) {
            // Stale rows can survive the app that published them.
        }
        message(R.string.watch_next_open_failed);
    }

    private GradientDrawable rounded(int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.TRANSPARENT);
        if (stroke != Color.TRANSPARENT) shape.setStroke(dp(1), stroke);
        shape.setCornerRadius(dp(CARD_RADIUS_DP));
        return shape;
    }

    private void message(int text) { Toast.makeText(activity, text, Toast.LENGTH_SHORT).show(); }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
}
