package com.elrstelemetri;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Geometry of the video window over the map: stays inside the free area, keeps its aspect when pinched. */
public class FloatLayoutTest {

    private static final int[] AREA = {0, 100, 1600, 740};   // 1600 x 640

    private static boolean inside(int[] r, int[] a) {
        return r[0] >= a[0] && r[1] >= a[1] && r[2] <= a[2] && r[3] <= a[3];
    }

    @Test
    public void defaultIsTopRightAt16by9() {
        int[] r = FloatLayout.defaultRect(AREA, 160, 90);
        assertEquals(AREA[2], r[2]);
        assertEquals(AREA[1], r[1]);
        assertEquals(640, SplitLayout.width(r));
        assertEquals(360, SplitLayout.height(r));
    }

    @Test
    public void invalidStoredGeometryGivesTheDefault() {
        int[] d = FloatLayout.defaultRect(AREA, 160, 90);
        assertArrayEquals(d, FloatLayout.fromFractions(null, AREA, 160, 90));
        assertArrayEquals(d, FloatLayout.fromFractions(new float[]{Float.NaN, 0, 0.3f, 0.3f}, AREA, 160, 90));
        assertArrayEquals(d, FloatLayout.fromFractions(new float[]{0, 0, 0, 0.3f}, AREA, 160, 90));
        assertFalse(FloatLayout.valid(new float[]{0, 0, 1.5f, 0.3f}));
    }

    @Test
    public void fractionsRoundTrip() {
        int[] r = {300, 220, 700, 445};
        float[] f = FloatLayout.toFractions(r, AREA);
        assertTrue(FloatLayout.valid(f));
        assertArrayEquals(r, FloatLayout.fromFractions(f, AREA, 160, 90));
    }

    @Test
    public void geometryFollowsAnotherScreenSizeAndStaysInside() {
        float[] f = FloatLayout.toFractions(new int[]{1200, 500, 1600, 740}, AREA);   // bottom-right corner
        int[] small = {0, 50, 800, 400};
        int[] r = FloatLayout.fromFractions(f, small, 160, 90);
        assertTrue(inside(r, small));
        assertEquals(small[2], r[2]);
        assertEquals(small[3], r[3]);
    }

    @Test
    public void moveIsClampedAndKeepsTheSize() {
        int[] r = FloatLayout.move(new int[]{100, 200, 420, 380}, -5000, 5000, AREA, 160, 90);
        assertArrayEquals(new int[]{0, 560, 320, 740}, r);
    }

    @Test
    public void cornerResizeHasAMinimumAndStopsAtTheEdge() {
        int[] start = {100, 200, 420, 380};
        assertArrayEquals(new int[]{100, 200, 260, 290}, FloatLayout.resizeCorner(start, -1000, -1000, AREA, 160, 90));
        assertArrayEquals(new int[]{100, 200, 1600, 740}, FloatLayout.resizeCorner(start, 9000, 9000, AREA, 160, 90));
    }

    @Test
    public void pinchKeepsAspectAndTheFocusPoint() {
        int[] start = {400, 300, 720, 480};   // 320 x 180
        int[] r = FloatLayout.pinch(start, 1.5f, 560, 390, AREA, 160, 90);   // focus = centre
        assertEquals(480, SplitLayout.width(r));
        assertEquals(270, SplitLayout.height(r));
        assertEquals(560, (r[0] + r[2]) / 2);
        assertEquals(390, (r[1] + r[3]) / 2);
    }

    @Test
    public void pinchIsLimitedToTheAreaAndTheMinimum() {
        int[] start = {400, 300, 720, 480};
        int[] big = FloatLayout.pinch(start, 50f, 560, 390, AREA, 160, 90);
        assertTrue(inside(big, AREA));
        assertEquals(320 / 180.0, SplitLayout.width(big) / (double) SplitLayout.height(big), 0.01);
        int[] tiny = FloatLayout.pinch(start, 0.01f, 560, 390, AREA, 160, 90);
        assertEquals(160, SplitLayout.width(tiny));
        assertEquals(90, SplitLayout.height(tiny));
    }
}
