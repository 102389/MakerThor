// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.activities;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import org.yuzu.yuzu_emu.activities.MakerMode.Mode;

// UI thread only. Each screen releases its references when its activity goes away.
public final class MakerThor {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final MakerMode.Tap upper = new MakerMode.Tap();
    private static final MakerMode.Tap lower = new MakerMode.Tap();
    private static final int[] origin = new int[2];
    private static Activity owner;
    private static SurfaceView game, top;
    private static Mode mode = Mode.FULL;
    private static LinearLayout cover;
    private static Chronometer timer;
    private static ImageView preview;
    private static TextView heading;
    private static Bitmap pinned;
    private static int generation;
    private static boolean swallowed, pending;

    private static final View.OnLayoutChangeListener resize =
        (v,l,t,r,b,ol,ot,or,ob) -> {
            if (v == top && mode == Mode.EDIT) transform(true);
        };

    public static void attach(Activity a, String id, SurfaceView view) {
        boolean supported = view != null && MakerMode.TITLE.equalsIgnoreCase(id);
        if (supported && owner == a && game == view) return;
        if (owner != null) detach(owner);
        if (supported) {
            owner = a;
            game = view;
        }
    }

    public static void detach(Activity a) {
        if (owner != a) return;
        reset();
        owner = null;
        game = null;
    }

    public static void topStarted(SurfaceView v) {
        if (top == v) return;
        if (top != null) topStopped(top);
        top = v;
        v.addOnLayoutChangeListener(resize);
    }

    public static void topStopped(SurfaceView v) {
        if (top != v) return;
        reset();
        v.removeOnLayoutChangeListener(resize);
        top = null;
    }

    private static boolean ready() {
        if (game == null || top == null || game.getWidth() <= 0 || top.getWidth() <= 0
            || game.getHeight() <= 0 || top.getHeight() <= 0) return false;
        Display bottom = game.getDisplay(), panel = top.getDisplay();
        return bottom != null && panel != null
            && MakerMode.eligible(MakerMode.TITLE, bottom.getDisplayId(), panel.getDisplayId());
    }

    private static void clearCapture() {
        generation++;
        pending = false;
        pinned = null;
    }

    private static void reset() {
        show(Mode.FULL);
        swallowed = false;
        upper.cancel();
    }

    private static int slop(View v) {
        return ViewConfiguration.get(v.getContext()).getScaledTouchSlop();
    }

    public static boolean topTouch(SurfaceView v, MotionEvent e) {
        if (v == null || v != top || !ready()) return false;
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            upper.begin(e.getRawX(), e.getRawY(), slop(v));
        } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
            upper.cancel();
        } else if (upper.update(e.getRawX(), e.getRawY(), e.getPointerCount())
                && action == MotionEvent.ACTION_UP) {
            upper.cancel();
            boolean hold = e.getEventTime() - e.getDownTime() >= MakerMode.HOLD_MS;
            if (mode == Mode.EDIT && !hold) capture();
            show(MakerMode.next(mode, hold));
        }
        return true;
    }

    private static boolean playHit(MotionEvent e) {
        return MakerMode.play((e.getRawX()-origin[0])/game.getWidth(),
            (e.getRawY()-origin[1])/game.getHeight());
    }

    public static boolean bottomTouch(Activity a, MotionEvent e) {
        if (owner != a) return false;
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!ready()) {
                reset();
                return false;
            }
            swallowed = mode == Mode.TEST;
            lower.cancel();
            if (mode == Mode.EDIT) {
                clearCapture();
                game.getLocationOnScreen(origin);
                if (playHit(e)) {
                    lower.begin(e.getRawX(), e.getRawY(), slop(game));
                    capture();
                }
            }
            return swallowed;
        }
        // Preserve ownership of each gesture even if a mode changes between DOWN and UP.
        if (swallowed) return true;
        if (!lower.active()) return false;
        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN
                || !lower.update(e.getRawX(), e.getRawY(), e.getPointerCount()) || !playHit(e)) {
            lower.cancel();
            clearCapture();
        } else if (action == MotionEvent.ACTION_UP) {
            lower.cancel();
            int stamp = generation;
            // Let the editor process UP before covering it.
            main.post(() -> {
                if (stamp == generation && mode == Mode.EDIT && ready()) show(Mode.TEST);
            });
        }
        return false;
    }

    private static void capture() {
        clearCapture();
        if (Build.VERSION.SDK_INT < 26 || !game.getHolder().getSurface().isValid()) return;
        Rect frame = game.getHolder().getSurfaceFrame();
        int w = frame.width(), h = frame.height();
        if (w < 2 || h < 2) return;
        int left = Math.round(w * MakerMode.LEFT), y = Math.round(h * MakerMode.TOP);
        Rect crop = new Rect(left, y, left + Math.round(w * MakerMode.SIZE),
            y + Math.round(h * MakerMode.SIZE));
        // Crop and resize in one transfer. Never reuse a destination while PixelCopy owns it.
        Bitmap result = Bitmap.createBitmap(416, 234, Bitmap.Config.ARGB_8888);
        final int stamp = generation;
        pending = true;
        try {
            PixelCopy.request(game, crop, result, status -> {
                if (generation != stamp) return;
                pending = false;
                if (status == PixelCopy.SUCCESS) pinned = result;
                refreshPreview();
            }, main);
        } catch (IllegalArgumentException invalidSurface) {
            pending = false;
        }
    }

    private static void transform(boolean edit) {
        if (top == null) return;
        float scale = edit ? 1f / MakerMode.SIZE : 1f;
        float inset = (1f - MakerMode.SIZE) / 2;
        top.setScaleX(scale);
        top.setScaleY(scale);
        top.setTranslationX(edit ? (inset - MakerMode.LEFT) * scale * top.getWidth() : 0);
        top.setTranslationY(edit ? (inset - MakerMode.TOP) * scale * top.getHeight() : 0);
    }

    private static void refreshPreview() {
        if (preview == null) return;
        preview.setImageBitmap(pinned);
        heading.setText(pending ? "PLAYTEST   /   CAPTURING" :
            pinned == null ? "PLAYTEST   /   SNAPSHOT UNAVAILABLE" : "PLAYTEST   /   EDITOR SNAPSHOT");
    }

    private static void show(Mode next) {
        lower.cancel();
        if (next != Mode.TEST) clearCapture();
        if (mode == next) return;
        if (cover != null) {
            timer.stop();
            preview.setImageDrawable(null);
            if (cover.getParent() instanceof ViewGroup) ((ViewGroup)cover.getParent()).removeView(cover);
            timer = null;
            heading = null;
            preview = null;
            cover = null;
        }
        mode = next;
        transform(next == Mode.EDIT);
        if (next != Mode.TEST) return;
        cover = new LinearLayout(owner);
        cover.setOrientation(LinearLayout.VERTICAL);
        cover.setGravity(Gravity.CENTER);
        cover.setBackgroundColor(Color.rgb(16,25,41));
        cover.setClickable(true);
        heading = label("", 15, 0xffffcf43);
        preview = new ImageView(owner);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cover.addView(preview, new LinearLayout.LayoutParams(-1, 0, 1f));
        refreshPreview();
        timer = new Chronometer(owner);
        timer.setTextSize(24);
        timer.setTextColor(Color.WHITE);
        timer.setBase(SystemClock.elapsedRealtime());
        cover.addView(timer);
        timer.start();
        label("Tap top for editor view   /   Hold top for full view", 13, 0xff84ecd2);
        owner.addContentView(cover, new ViewGroup.LayoutParams(-1,-1));
    }

    private static TextView label(String text, int size, int color) {
        TextView t = new TextView(owner);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(6,12,6,12);
        cover.addView(t);
        return t;
    }
}
