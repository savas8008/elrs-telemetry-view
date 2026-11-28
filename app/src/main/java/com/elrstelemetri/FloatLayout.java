package com.elrstelemetri;

/**
 * Geometry of the free-floating video window (the "window" video layout, see {@link Settings#VIDEO_LAYOUT_FLOAT}):
 * the map fills the screen and the video floats over it, moved by dragging, resized by pinching or by
 * dragging its corner. The window always stays inside the free area (between the top bar and the
 * buttons) and never gets smaller than the minimum size.
 * <p>
 * The geometry is stored as fractions of the free area ({x, y, w, h}) so it survives rotation and
 * screens of another size. Rectangles are {left, top, right, bottom} in pixels.
 */
public final class FloatLayout {

    /** Default width as a share of the free area; the height follows the video's 16:9 aspect. */
    public static final float DEFAULT_W = 0.40f;
    public static final float ASPECT = 16f / 9f;

    private FloatLayout() {
    }

    /** True when {@code f} is a usable stored geometry {x, y, w, h}. */
    public static boolean valid(float[] f) {
        if (f == null || f.length != 4) return false;
        for (float v : f) if (Float.isNaN(v) || Float.isInfinite(v)) return false;
        return f[2] > 0 && f[3] > 0 && f[2] <= 1.001f && f[3] <= 1.001f;
    }

    /** First placement: top-right corner of the free area, clear of the telemetry panel on the left. */
    public static int[] defaultRect(int[] area, int minW, int minH) {
        int aw = SplitLayout.width(area), ah = SplitLayout.height(area);
        int w = Math.round(aw * DEFAULT_W);
        int h = Math.round(w / ASPECT);
        if (h > ah) {
            h = ah;
            w = Math.round(h * ASPECT);
        }
        return clamp(new int[]{area[2] - w, area[1], area[2], area[1] + h}, area, minW, minH);
    }

    /** Stored fractions to pixels, clamped; invalid fractions give the default placement. */
    public static int[] fromFractions(float[] f, int[] area, int minW, int minH) {
        if (!valid(f)) return defaultRect(area, minW, minH);
        int aw = SplitLayout.width(area), ah = SplitLayout.height(area);
        int l = area[0] + Math.round(f[0] * aw), t = area[1] + Math.round(f[1] * ah);
        return clamp(new int[]{l, t, l + Math.round(f[2] * aw), t + Math.round(f[3] * ah)}, area, minW, minH);
    }

    /** Pixels to fractions of the free area, to persist. */
    public static float[] toFractions(int[] r, int[] area) {
        float aw = Math.max(1, SplitLayout.width(area)), ah = Math.max(1, SplitLayout.height(area));
        return new float[]{(r[0] - area[0]) / aw, (r[1] - area[1]) / ah,
                SplitLayout.width(r) / aw, SplitLayout.height(r) / ah};
    }

    /**
     * Keeps {@code r} inside {@code area}: the size is limited to min..area, then the window is pushed
     * back inside (its size is kept when it is moved against an edge).
     */
    public static int[] clamp(int[] r, int[] area, int minW, int minH) {
        int aw = SplitLayout.width(area), ah = SplitLayout.height(area);
        int w = Math.max(Math.min(minW, aw), Math.min(SplitLayout.width(r), aw));
        int h = Math.max(Math.min(minH, ah), Math.min(SplitLayout.height(r), ah));
        int l = Math.max(area[0], Math.min(r[0], area[2] - w));
        int t = Math.max(area[1], Math.min(r[1], area[3] - h));
        return new int[]{l, t, l + w, t + h};
    }

    /** Dragging the window: same size, moved by (dx, dy). */
    public static int[] move(int[] start, int dx, int dy, int[] area, int minW, int minH) {
        return clamp(new int[]{start[0] + dx, start[1] + dy, start[2] + dx, start[3] + dy}, area, minW, minH);
    }

    /** Dragging the bottom-right corner: the top-left corner stays, the size follows the finger. */
    public static int[] resizeCorner(int[] start, int dx, int dy, int[] area, int minW, int minH) {
        int aw = SplitLayout.width(area), ah = SplitLayout.height(area);
        int w = Math.max(Math.min(minW, aw), Math.min(SplitLayout.width(start) + dx, area[2] - start[0]));
        int h = Math.max(Math.min(minH, ah), Math.min(SplitLayout.height(start) + dy, area[3] - start[1]));
        return clamp(new int[]{start[0], start[1], start[0] + w, start[1] + h}, area, minW, minH);
    }

    /**
     * Pinch: scales the window around the fingers' focus point (fx, fy, in screen pixels), keeping its
     * aspect ratio, limited so it is neither smaller than the minimum nor larger than the free area.
     */
    public static int[] pinch(int[] start, float scale, float fx, float fy, int[] area, int minW, int minH) {
        int sw = SplitLayout.width(start), sh = SplitLayout.height(start);
        if (sw <= 0 || sh <= 0 || Float.isNaN(scale) || scale <= 0) return start.clone();
        float s = scale;
        s = Math.max(s, Math.max(Math.min(minW, SplitLayout.width(area)) / (float) sw,
                Math.min(minH, SplitLayout.height(area)) / (float) sh));
        s = Math.min(s, Math.min(SplitLayout.width(area) / (float) sw, SplitLayout.height(area) / (float) sh));
        int w = Math.round(sw * s), h = Math.round(sh * s);
        int l = Math.round(fx - (fx - start[0]) * s);
        int t = Math.round(fy - (fy - start[1]) * s);
        return clamp(new int[]{l, t, l + w, t + h}, area, minW, minH);
    }
}
