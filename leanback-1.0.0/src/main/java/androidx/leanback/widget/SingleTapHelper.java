package androidx.leanback.widget;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.leanback.R;

/**
 * MOD (phone build): open an item with a single tap.
 * <p>
 * Leanback item views are focusable in touch mode, so by default the first tap only moves
 * focus to the item and a second tap is needed to click it. This listener lets the default
 * handling run (pressed state, long-press timer, focus change) and then performs the click
 * itself, but only in the case where the default handling took focus and swallowed the click.
 * Already focused items, scroll gestures and long presses are left untouched, so nothing
 * opens twice and the context menu still works.
 * <p>
 * Enabled by the boolean resource {@code lb_single_tap_enabled} (false in the library,
 * overridden to true by the phone flavor).
 */
public final class SingleTapHelper {
    private static Boolean sEnabled;

    private SingleTapHelper() {
    }

    public static boolean isEnabled(View view) {
        if (sEnabled == null) {
            try {
                sEnabled = view.getResources().getBoolean(R.bool.lb_single_tap_enabled);
            } catch (Exception e) {
                sEnabled = false;
            }
        }

        return sEnabled;
    }

    public static void apply(View view) {
        if (view == null || !isEnabled(view)) {
            return;
        }

        view.setOnTouchListener(new SingleTapListener());
    }

    private static final class SingleTapListener implements View.OnTouchListener {
        private float mDownX;
        private float mDownY;
        private long mDownTimeMs;
        private boolean mWasFocused;
        private boolean mTracking;

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(final View v, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    mDownX = event.getX();
                    mDownY = event.getY();
                    mDownTimeMs = event.getEventTime();
                    mWasFocused = v.isFocused();
                    mTracking = v.isFocusableInTouchMode() && !mWasFocused;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (mTracking && isMovedTooFar(v, event)) {
                        mTracking = false;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    if (mTracking
                            && !isMovedTooFar(v, event)
                            && event.getEventTime() - mDownTimeMs < ViewConfiguration.getLongPressTimeout()) {
                        // Let the default UP handling run first (it moves the focus), then click.
                        v.post(new Runnable() {
                            @Override
                            public void run() {
                                // If focus couldn't be taken, the default handling has already clicked.
                                if (v.isFocused() && v.getWindowToken() != null) {
                                    v.performClick();
                                }
                            }
                        });
                    }
                    mTracking = false;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    mTracking = false;
                    break;
            }

            // Never consume: keep the default touch handling intact.
            return false;
        }

        private boolean isMovedTooFar(View v, MotionEvent event) {
            int slop = ViewConfiguration.get(v.getContext()).getScaledTouchSlop();
            return Math.abs(event.getX() - mDownX) > slop || Math.abs(event.getY() - mDownY) > slop;
        }
    }
}
