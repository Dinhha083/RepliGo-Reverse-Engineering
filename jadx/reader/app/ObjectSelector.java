package com.cerience.reader.app;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Point;
import android.view.MotionEvent;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.render.XYDimension;

/* JADX INFO: loaded from: classes.dex */
public class ObjectSelector {
    public static final int CANCELLED = 4;
    protected static final int DEFAULT_MOVE_THRESHOLD = 5;
    public static final int FOCUS = 2;
    public static final int INITIALIZED = 0;
    public static final int SELECTED = 1;
    public static final int TYPE_ANNOT = 4;
    public static final int TYPE_FORM = 5;
    public static final int TYPE_FREEHAND = 3;
    public static final int TYPE_OBJECT = 0;
    public static final int TYPE_POINT = 1;
    public static final int TYPE_RECT = 2;
    protected OnSelectedListener listener;
    protected int moveThreshold;

    /* JADX INFO: renamed from: rv */
    protected RenderView f15rv;
    protected int state;

    public interface OnSelectedListener {
        void onSelected(ObjectSelector objectSelector);
    }

    ObjectSelector(RenderView rv) {
        this.f15rv = rv;
        this.listener = null;
        this.state = 0;
        this.moveThreshold = 5;
    }

    ObjectSelector(RenderView rv, OnSelectedListener listener) {
        this.f15rv = rv;
        this.listener = listener;
        this.state = 0;
        this.moveThreshold = 5;
    }

    public int type() {
        return 0;
    }

    public boolean isEmpty() {
        return true;
    }

    public boolean isSelected() {
        return (this.state & 1) != 0;
    }

    public boolean isEditing() {
        return false;
    }

    public boolean hasFocus() {
        return (this.state & 2) != 0;
    }

    public boolean allowLongPressEvents() {
        return true;
    }

    public boolean isCancelled() {
        return (this.state & 4) != 0;
    }

    public void cancel(boolean repaint) {
        this.state = 4;
        if (repaint) {
            this.f15rv.postInvalidate();
        }
    }

    public void refresh() {
    }

    public String getText() {
        return null;
    }

    public void setText(String text) {
    }

    public int getSoftKeyboardSize() {
        return 0;
    }

    protected void onConfigurationChanged(Configuration newConfig) {
    }

    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    public void draw(Canvas canvas) {
    }

    public void drawHandles(Canvas canvas) {
    }

    protected boolean isNewPoint(float x1, float y1, float x2, float y2) {
        return Math.abs(x2 - x1) > ((float) this.moveThreshold) || Math.abs(y2 - y1) > ((float) this.moveThreshold);
    }

    protected Point calcMaxPoint() {
        CpdfRender pdfRender = this.f15rv.getRenderState().pdfRender;
        RenderState rs = this.f15rv.getRenderState();
        XYDimension dims = pdfRender.getPageDimensions(rs.pageNum, rs.f22rc.hUserDPI, rs.f22rc.vUserDPI);
        return new Point(dims.width - 1, dims.height - 1);
    }

    protected boolean isPinchZoomEvent(MotionEvent event) {
        return event.getPointerCount() > 1;
    }
}
