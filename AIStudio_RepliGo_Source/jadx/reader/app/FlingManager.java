package com.cerience.reader.app;

import android.support.v4.widget.ExploreByTouchHelper;
import android.widget.Scroller;

/* JADX INFO: loaded from: classes.dex */
public class FlingManager implements Runnable {
    private boolean aborted;
    private boolean flinging;
    private int hint;
    private int lastX;
    private int lastY;

    /* JADX INFO: renamed from: rv */
    private RenderView f9rv;
    private Scroller scroller;

    public FlingManager(RenderView rv) {
        this.f9rv = rv;
        this.scroller = new Scroller(rv.getContext());
    }

    private void init() {
        stop();
        this.lastY = 0;
        this.lastX = 0;
        this.aborted = false;
        this.flinging = true;
        this.hint = 1;
    }

    public boolean isFlinging() {
        return this.flinging;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (!this.aborted) {
            if (this.scroller.computeScrollOffset()) {
                int x = this.scroller.getCurrX();
                int y = this.scroller.getCurrY();
                if (x != this.lastX || y != this.lastY) {
                    int dx = this.lastX - x;
                    int dy = this.lastY - y;
                    boolean scrolled = this.f9rv.scrollDelta(dx, dy, this.hint);
                    this.lastX = x;
                    this.lastY = y;
                    if (this.hint == 1) {
                        this.hint = 2;
                    }
                    if (!scrolled) {
                        RenderState rs = this.f9rv.getRenderState();
                        int rightBoundary = rs.f22rc.getScrollRange().f164x - this.f9rv.getClientWidth();
                        int bottomBoundary = rs.f22rc.getScrollRange().f165y - this.f9rv.getClientHeight();
                        boolean doneX = rs.scroll.f164x == 0 || rs.scroll.f164x == rightBoundary;
                        boolean doneY = rs.scroll.f165y == 0 || rs.scroll.f165y == bottomBoundary;
                        if (doneX && doneY) {
                            stop();
                            this.f9rv.scrollDelta(0, 0, 3);
                            return;
                        }
                    }
                }
                this.f9rv.post(this);
                return;
            }
            this.f9rv.scrollDelta(0, 0, 3);
            this.flinging = false;
        }
    }

    public void start(int velocityX, int velocityY) {
        init();
        this.scroller.fling(this.lastX, this.lastY, velocityX, velocityY, ExploreByTouchHelper.INVALID_ID, Integer.MAX_VALUE, ExploreByTouchHelper.INVALID_ID, Integer.MAX_VALUE);
        this.f9rv.post(this);
    }

    public void start(int velocityX, int velocityY, int minX, int maxX, int minY, int maxY) {
        init();
        this.scroller.fling(this.lastX, this.lastY, velocityX, velocityY, minX, maxX, minY, maxY);
        if (minX != Integer.MIN_VALUE && maxX == Integer.MAX_VALUE) {
            this.scroller.setFinalX(minX);
        } else if (minX == Integer.MIN_VALUE && maxX != Integer.MAX_VALUE) {
            this.scroller.setFinalX(maxX);
        }
        if (minY != Integer.MIN_VALUE && maxY == Integer.MAX_VALUE) {
            this.scroller.setFinalY(minY);
        } else if (minY == Integer.MIN_VALUE && maxY != Integer.MAX_VALUE) {
            this.scroller.setFinalY(maxY);
        }
        this.f9rv.post(this);
    }

    public void start(int dx, int dy, int duration) {
        init();
        this.scroller.startScroll(this.lastX, this.lastY, dx, dy, duration);
        this.f9rv.post(this);
    }

    public void stop() {
        this.aborted = true;
        this.flinging = false;
        this.f9rv.removeCallbacks(this);
        this.scroller.abortAnimation();
    }
}
