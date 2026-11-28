package com.elrstelemetri;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

/**
 * Container for the goggles video, in one of two layouts:
 * <ul>
 * <li><b>next to the map</b> (see {@link SplitLayout}): the video fills its side of the screen; the split is
 * set by dragging the divider next to it;</li>
 * <li><b>window</b> (see {@link FloatLayout}): the map fills the screen and the video floats over it. Drag the
 * video to move it, pinch it with two fingers or drag the ◢ corner to resize it.</li>
 * </ul>
 * Buttons on the video: the layout button switches between the two layouts, ✕ hides the video.
 */
public final class VideoWindow extends FrameLayout {

    public interface Listener {
        /** ✕ pressed: hide the video. */
        void onClose();

        /** Layout button pressed: next to the map ↔ window. */
        void onToggleLayout();

        /** The window was moved or resized by the user (rect in parent pixels), to persist it. */
        void onGeometryChanged(int[] rect);
    }

    public final VideoPanel video;
    private final ImageView handle, layoutButton;
    private final int slop;
    private final ScaleGestureDetector pinch;
    private Listener listener;

    private boolean floating, styled;
    private int[] area = {0, 0, 0, 0};   // free area of the parent the window must stay in
    private int[] rect = {0, 0, 0, 0};   // current window rect while floating
    private final int minW, minH;

    // gesture state
    private float downX, downY;
    private int[] startRect;
    private boolean dragging, resizing, pinching;
    private float pinchScale, pinchFx, pinchFy;

    @SuppressLint("ClickableViewAccessibility")
    public VideoWindow(Context c, VideoPanel video) {
        super(c);
        this.video = video;
        slop = ViewConfiguration.get(c).getScaledTouchSlop();
        minW = dp(160);
        minH = dp(90);
        setBackgroundColor(Color.BLACK);
        addView(video, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        handle = new ImageView(c);
        handle.setImageResource(R.drawable.ic_resize);
        handle.setPadding(dp(5), dp(5), dp(5), dp(5));
        handle.setBackground(buttonBg());
        handle.setContentDescription("Resize video");
        addView(handle, new LayoutParams(dp(40), dp(40), Gravity.BOTTOM | Gravity.END));
        handle.setOnTouchListener(this::onCornerTouch);

        pinch = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector d) {
                if (!floating || resizing) return false;
                startGesture();
                pinching = true;
                dragging = false;
                pinchScale = 1f;
                pinchFx = d.getFocusX();
                pinchFy = d.getFocusY();
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector d) {
                pinchScale *= d.getScaleFactor();
                setRect(FloatLayout.pinch(startRect, pinchScale, pinchFx, pinchFy, area, minW, minH));
                return true;
            }
        });
        pinch.setQuickScaleEnabled(false);

        LinearLayout controls = new LinearLayout(c);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        layoutButton = controlButton(c, R.drawable.ic_pip, () -> {
            if (listener != null) listener.onToggleLayout();
        });
        layoutButton.setContentDescription("Video as a window over the map");
        controls.addView(layoutButton);
        ImageView close = controlButton(c, R.drawable.ic_close, () -> {
            if (listener != null) listener.onClose();
        });
        close.setContentDescription("Close video");
        controls.addView(close);
        addView(controls, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));
        setFloating(false);
    }

    private GradientDrawable buttonBg() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(160, 0, 0, 0));
        bg.setCornerRadius(dp(6));
        return bg;
    }

    private ImageView controlButton(Context c, int icon, Runnable action) {
        ImageView b = new ImageView(c);
        b.setImageResource(icon);
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setBackground(buttonBg());
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(34), dp(34));
        lp.setMargins(dp(3), dp(3), dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public int minWidth() {
        return minW;
    }

    public int minHeight() {
        return minH;
    }

    /** Window over the map (movable, resizable) or the video's side of the split screen. */
    public void setFloating(boolean f) {
        if (f == floating && styled) return;
        styled = true;
        floating = f;
        handle.setVisibility(f ? View.VISIBLE : View.GONE);
        layoutButton.setImageResource(f ? R.drawable.ic_split : R.drawable.ic_pip);
        layoutButton.setContentDescription(f ? "Video next to the map" : "Video as a window over the map");
        // a thin frame shows the window's edge over the map
        if (f) {
            GradientDrawable frame = new GradientDrawable();
            frame.setColor(Color.BLACK);
            frame.setStroke(dp(1.5f), Color.argb(200, 150, 160, 175));
            setBackground(frame);
            setPadding(dp(1.5f), dp(1.5f), dp(1.5f), dp(1.5f));
        } else {
            setBackgroundColor(Color.BLACK);
            setPadding(0, 0, 0, 0);
        }
        if (!f) endGesture(false);
    }

    public boolean isFloating() {
        return floating;
    }

    /** Places the floating window: {@code r} and the free area {@code free} in parent pixels. */
    public void placeFloating(int[] r, int[] free) {
        area = free.clone();
        if (dragging || resizing || pinching) return;  // the gesture places the window itself
        setRect(FloatLayout.clamp(r, area, minW, minH));
    }

    /** Current window rect in parent pixels (floating only). */
    public int[] floatingRect() {
        return rect.clone();
    }

    private void setRect(int[] r) {
        rect = r;
        int w = SplitLayout.width(r), h = SplitLayout.height(r);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
        if (lp != null && lp.width == w && lp.height == h && lp.leftMargin == r[0] && lp.topMargin == r[1]) return;
        lp = new FrameLayout.LayoutParams(w, h, Gravity.TOP | Gravity.START);
        lp.leftMargin = r[0];
        lp.topMargin = r[1];
        setLayoutParams(lp);
    }

    // ---------------------------------------------------------------- Move and pinch (floating)

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        if (!floating) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                down(e);
                return false;           // a tap still reaches the video (connect button)
            case MotionEvent.ACTION_POINTER_DOWN:
                return !resizing;       // second finger: pinch to resize
            case MotionEvent.ACTION_MOVE:
                return !resizing && moved(e);
            default:
                return false;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!floating) return super.onTouchEvent(e);
        // the window moves while it is pinched: give the detector parent coordinates, which stay put
        // (the same coordinates as the window rect)
        MotionEvent p = MotionEvent.obtain(e);
        p.offsetLocation(getLeft(), getTop());
        pinch.onTouchEvent(p);
        p.recycle();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                down(e);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (pinching || resizing || e.getPointerCount() > 1) return true;
                if (dragging || moved(e)) {
                    dragging = true;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    setRect(FloatLayout.move(startRect, Math.round(e.getRawX() - downX),
                            Math.round(e.getRawY() - downY), area, minW, minH));
                }
                return true;
            case MotionEvent.ACTION_UP:
                endGesture(true);
                return true;
            case MotionEvent.ACTION_CANCEL:
                endGesture(true);
                return true;
            default:
                return true;
        }
    }

    private void down(MotionEvent e) {
        downX = e.getRawX();
        downY = e.getRawY();
        startGesture();
        dragging = false;
        pinching = false;
    }

    private void startGesture() {
        startRect = rect.clone();
    }

    private boolean moved(MotionEvent e) {
        return Math.abs(e.getRawX() - downX) > slop || Math.abs(e.getRawY() - downY) > slop;
    }

    private void endGesture(boolean report) {
        boolean changed = dragging || pinching || resizing;
        dragging = false;
        pinching = false;
        resizing = false;
        if (report && changed && listener != null) listener.onGeometryChanged(rect.clone());
    }

    // ---------------------------------------------------------------- Corner resize

    private boolean onCornerTouch(View v, MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getRawX();
                downY = e.getRawY();
                startGesture();
                resizing = true;
                // stops both this window (move) and the map from taking the gesture
                v.getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                setRect(FloatLayout.resizeCorner(startRect, Math.round(e.getRawX() - downX),
                        Math.round(e.getRawY() - downY), area, minW, minH));
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                endGesture(true);
                return true;
            default:
                return true;
        }
    }
}
