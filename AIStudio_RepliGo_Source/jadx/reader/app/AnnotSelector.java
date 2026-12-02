package com.cerience.reader.app;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.CornerPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Handler;
import android.os.ResultReceiver;
import android.support.v4.view.MotionEventCompat;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.FloatMath;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import com.cerience.reader.blocker.PageRect;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfTextAnnot;
import com.cerience.reader.cpdf.PdfTextBoxAnnot;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.XYRect;
import java.util.ArrayList;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class AnnotSelector extends ObjectSelector {
    private PdfAnnot annot;
    private AnnotDecorator decorator;
    private boolean isNew;
    private PointF prevScreenPt;

    AnnotSelector(RenderView rv, PdfAnnot annot, boolean isNew) {
        super(rv);
        this.annot = annot;
        this.isNew = isNew;
        if (annot.getType() == 1) {
            this.decorator = new StickyNoteDecorator(rv, annot);
            return;
        }
        if (annot.getType() == 18) {
            this.decorator = new FreehandDecorator(rv, annot);
            return;
        }
        if (annot.getType() == 10 || annot.getType() == 11) {
            this.decorator = new LineDecorator(rv, annot);
            return;
        }
        if (annot.isDrawing()) {
            this.decorator = new AnnotDecorator(rv, annot);
            return;
        }
        if (annot.getType() == 7 || annot.getType() == 8) {
            this.decorator = new TextBoxDecorator(rv, annot, isNew);
        } else if (annot.getType() == 2 || annot.getType() == 3 || annot.getType() == 4) {
            this.decorator = new TextMarkupDecorator(rv, annot);
        } else {
            this.decorator = new StaticDecorator(rv, annot);
        }
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int type() {
        return 4;
    }

    PdfAnnot getAnnot() {
        return this.annot;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int getSoftKeyboardSize() {
        return this.decorator.getSoftKeyboardSize();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEmpty() {
        return this.annot == null;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEditing() {
        return this.decorator.isEditing();
    }

    boolean isNewAnnot() {
        return this.isNew;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean allowLongPressEvents() {
        return !this.decorator.isEditing();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void refresh() {
        this.decorator.refresh();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void cancel(boolean repaint) {
        this.decorator.cancel();
        super.cancel(repaint);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public String getText() {
        return this.annot.isTextMarkup() ? this.annot.getSubject() : this.annot.getContents();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void setText(String text) {
        if (this.annot.isTextMarkup()) {
            this.annot.setSubject(text);
        } else {
            this.annot.setContents(text);
        }
    }

    @Override // com.cerience.reader.app.ObjectSelector
    protected void onConfigurationChanged(Configuration newConfig) {
        this.decorator.onConfigurationChanged(newConfig);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == 0) {
            if (isPinchZoomEvent(event)) {
                this.decorator.onPinchZoom();
                return false;
            }
            this.prevScreenPt = new PointF(event.getX(), event.getY());
            Point pagePt = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
            boolean handled = this.decorator.onTouchDown(pagePt, event);
            this.state = this.decorator.isActived() ? 3 : 1;
            return handled;
        }
        if (event.getAction() == 2) {
            if (isPinchZoomEvent(event)) {
                this.state = 1;
                this.decorator.onPinchZoom();
                return false;
            }
            if ((this.state & 2) == 0) {
                return false;
            }
            if (!isNewPoint(this.prevScreenPt.x, this.prevScreenPt.y, event.getX(), event.getY())) {
                return true;
            }
            this.decorator.setMoveThreshold();
            this.prevScreenPt.set(event.getX(), event.getY());
            Point pagePt2 = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
            boolean handled2 = this.decorator.onTouchMove(pagePt2, event);
            this.f15rv.invalidate();
            return handled2;
        }
        if (event.getAction() == 1) {
            Point pagePt3 = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
            boolean handled3 = this.decorator.onTouchUp(pagePt3, event);
            this.moveThreshold = 5;
            return handled3;
        }
        if (event.getAction() != 3) {
            return false;
        }
        boolean handled4 = this.decorator.onTouchCancel();
        this.moveThreshold = 5;
        return handled4;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void draw(Canvas canvas) {
        if (this.state != 4) {
            this.decorator.draw(canvas);
        }
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void drawHandles(Canvas canvas) {
        if (this.state != 4 && !this.f15rv.getRenderState().readMode) {
            this.decorator.drawHandles(canvas);
        }
    }

    private class ActionHandle {
        protected static final int ACTION_MOVE = 2;
        protected static final int ACTION_NONE = 0;
        protected static final int ACTION_RESIZE = 1;
        protected static final int POS_MIDDLE_CENTER = 0;
        protected static final int POS_NONE = -1;
        protected static final int POS_X1 = 7;
        protected static final int POS_X1Y1 = 1;
        protected static final int POS_X1Y2 = 4;
        protected static final int POS_X2 = 8;
        protected static final int POS_X2Y1 = 3;
        protected static final int POS_X2Y2 = 2;
        protected static final int POS_Y1 = 5;
        protected static final int POS_Y2 = 6;
        protected static final int QO_OFFSET = 4;
        private static final int SELECTION_HANDLE_RADIUS = 24;
        protected int action;
        protected Bitmap bitmap;
        protected Point devPoint;
        protected int endColor;
        protected int position;

        /* JADX INFO: renamed from: rv */
        protected RenderView f4rv;
        protected int startColor;

        ActionHandle(RenderView rv, int position, int action, XYRect devRect, Bitmap bitmap) {
            this.f4rv = rv;
            this.position = position;
            this.action = action;
            this.bitmap = bitmap;
            this.devPoint = calcPoint(devRect);
            assignColors();
        }

        int getPosition() {
            return this.position;
        }

        int getAction() {
            return this.action;
        }

        void assignColors() {
            this.startColor = -10433811;
            this.endColor = -15101744;
        }

        protected Point calcPoint(XYRect r) {
            switch (this.position) {
                case 0:
                    return new Point(r.f166x + (r.width / 2), r.f167y + (r.height / 2));
                case 1:
                    return new Point(r.f166x, r.f167y);
                case 2:
                    return new Point((r.f166x + r.width) - 1, (r.f167y + r.height) - 1);
                case 3:
                    return new Point((r.f166x + r.width) - 1, r.f167y);
                case 4:
                    return new Point(r.f166x, (r.f167y + r.height) - 1);
                case 5:
                    return new Point(r.f166x + (r.width / 2), r.f167y);
                case 6:
                    return new Point(r.f166x + (r.width / 2), (r.f167y + r.height) - 1);
                case 7:
                    return new Point(r.f166x, r.f167y + (r.height / 2));
                case 8:
                    return new Point((r.f166x + r.width) - 1, r.f167y + (r.height / 2));
                default:
                    return null;
            }
        }

        void updatePoint(XYRect devRect) {
            this.devPoint = calcPoint(devRect);
        }

        protected void offsetScreenPoint(Point pt) {
            switch (this.position) {
                case 1:
                    pt.x -= 4;
                    pt.y -= 4;
                    break;
                case 2:
                    pt.x += 4;
                    pt.y += 4;
                    break;
                case 3:
                    pt.x += 4;
                    pt.y -= 4;
                    break;
                case 4:
                    pt.x -= 4;
                    pt.y += 4;
                    break;
                case 5:
                    pt.y -= 4;
                    break;
                case 6:
                    pt.y += 4;
                    break;
                case 7:
                    pt.x -= 4;
                    break;
                case 8:
                    pt.x += 4;
                    break;
            }
        }

        protected int getDevDimen(XYRect devRect, boolean clip) {
            int pageNum = this.f4rv.getRenderState().pageNum;
            Rect screenR = this.f4rv.getScreenRect(pageNum, devRect);
            int radius = getScreenDimen(screenR, clip);
            XYRect screenRect = new XYRect(0, 0, radius, radius);
            Rect devR = this.f4rv.getPageRect(pageNum, screenRect);
            return devR.width();
        }

        protected int getScreenDimen(Rect screenRect, boolean clip) {
            int maxRadius;
            if (this.bitmap != null) {
                return Math.max(this.bitmap.getWidth(), this.bitmap.getHeight()) / 2;
            }
            int radius = this.f4rv.getScreenDPI() / SELECTION_HANDLE_RADIUS;
            if (clip) {
                maxRadius = Math.min(Math.abs(screenRect.width()), Math.abs(screenRect.height())) / 4;
            } else {
                maxRadius = Math.max(Math.abs(screenRect.width()), Math.abs(screenRect.height())) / 4;
            }
            return Math.max(1, Math.min(radius, maxRadius));
        }

        protected int distance(int x, int y) {
            int dx = this.devPoint.x - x;
            int dy = this.devPoint.y - y;
            return (int) Math.sqrt((dx * dx) + (dy * dy));
        }

        void draw(Canvas canvas, Rect screenRect, boolean sizeForMinHandle) {
            if (this.bitmap != null) {
                Paint paint = new Paint();
                int dx = this.bitmap.getWidth() / 2;
                int dy = this.bitmap.getHeight() / 2;
                Point screenPt = this.f4rv.getScreenPoint(this.f4rv.getRenderState().pageNum, this.devPoint.x, this.devPoint.y);
                offsetScreenPoint(screenPt);
                canvas.drawBitmap(this.bitmap, screenPt.x - dx, screenPt.y - dy, paint);
                return;
            }
            if (this.position != 0) {
                int dimen = getScreenDimen(screenRect, sizeForMinHandle);
                float shadowSize = Math.max(2.0f, dimen / 5.0f);
                Paint fillPaint = new Paint();
                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(this.endColor);
                fillPaint.setAntiAlias(true);
                Paint strokePaint = new Paint();
                strokePaint.setColor(this.endColor);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setShadowLayer(shadowSize, 0.0f, shadowSize, -10461088);
                strokePaint.setStrokeWidth(shadowSize);
                strokePaint.setAntiAlias(true);
                Point screenPt2 = this.f4rv.getScreenPoint(this.f4rv.getRenderState().pageNum, this.devPoint.x, this.devPoint.y);
                Shader gradient = new RadialGradient(screenPt2.x, screenPt2.y, dimen, this.startColor, this.endColor, Shader.TileMode.CLAMP);
                fillPaint.setShader(gradient);
                RectF rectF = new RectF(screenPt2.x - dimen, screenPt2.y - dimen, screenPt2.x + dimen, screenPt2.y + dimen);
                canvas.drawRoundRect(rectF, 1.5f, 1.5f, strokePaint);
                canvas.drawRoundRect(rectF, 1.5f, 1.5f, fillPaint);
            }
        }
    }

    private class AnnotDecorator {
        protected static final int RECT_MIN_DIM = 20;
        protected PdfAnnot annot;
        protected XYRect devRect;
        protected Point maxDevPt;
        protected Point prevDevPt;

        /* JADX INFO: renamed from: rv */
        protected RenderView f5rv;
        protected ArrayList<ActionHandle> handles = createActionHandles();
        protected ActionHandle activeHandle = null;

        AnnotDecorator(RenderView rv, PdfAnnot annot) {
            this.annot = annot;
            this.f5rv = rv;
            this.devRect = new XYRect(annot.getDevRect());
            this.maxDevPt = AnnotSelector.this.calcMaxPoint();
        }

        protected ArrayList<ActionHandle> createActionHandles() {
            ArrayList<ActionHandle> actionHandles = new ArrayList<>();
            actionHandles.add(AnnotSelector.this.new ActionHandle(this.f5rv, 0, 2, this.devRect, null));
            for (int i = 1; i < 9; i++) {
                actionHandles.add(AnnotSelector.this.new ActionHandle(this.f5rv, i, 1, this.devRect, null));
            }
            return actionHandles;
        }

        protected int calcMaxRadius() {
            int maxRadius = 0;
            for (ActionHandle handle : this.handles) {
                int radius = handle.getDevDimen(this.devRect, false);
                if (maxRadius < radius) {
                    maxRadius = radius;
                }
            }
            return maxRadius;
        }

        protected void updateActionHandles() {
            XYRect devR = this.annot.makeScalarRect(this.devRect);
            for (ActionHandle handle : this.handles) {
                handle.updatePoint(devR);
            }
        }

        protected void refresh() {
            this.devRect = new XYRect(this.annot.getDevRect());
            if (this.devRect.width < getMinRectSize()) {
                int xDiff = getMinRectSize() - this.devRect.width;
                this.devRect.f166x -= xDiff / 2;
                this.devRect.width += xDiff;
            }
            if (this.devRect.height < getMinRectSize()) {
                int yDiff = getMinRectSize() - this.devRect.height;
                this.devRect.f167y -= yDiff / 2;
                this.devRect.height += yDiff;
            }
        }

        protected void cancel() {
        }

        protected boolean onTouchDown(Point devPt, MotionEvent event) {
            this.activeHandle = hitTest(devPt.x, devPt.y);
            return this.activeHandle != null;
        }

        protected boolean onTouchMove(Point devPt, MotionEvent event) {
            clipToPage(devPt);
            updateRect(devPt);
            return this.activeHandle != null;
        }

        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            boolean handled = this.activeHandle != null;
            this.activeHandle = null;
            return handled;
        }

        protected boolean onTouchCancel() {
            boolean handled = this.activeHandle != null;
            this.activeHandle = null;
            return handled;
        }

        protected void onPinchZoom() {
        }

        public boolean isEditing() {
            return false;
        }

        protected boolean isActived() {
            return this.activeHandle != null;
        }

        void setMoveThreshold() {
            AnnotSelector.this.moveThreshold = 0;
        }

        protected int getSoftKeyboardSize() {
            return 0;
        }

        protected void onConfigurationChanged(Configuration newConfig) {
        }

        protected ActionHandle hitTest(int x, int y) {
            ActionHandle minHandle = null;
            int maxDist = calcMaxRadius() * 3;
            if (contains(x, y, maxDist)) {
                this.prevDevPt = new Point(x, y);
                int minDist = maxDist;
                for (ActionHandle handle : this.handles) {
                    if (minHandle == null && handle.getPosition() == 0) {
                        minHandle = handle;
                    } else {
                        int dist = handle.distance(x, y);
                        if (minDist >= dist) {
                            minDist = dist;
                            minHandle = handle;
                        }
                    }
                }
            }
            return minHandle;
        }

        protected boolean contains(int x, int y, int pad) {
            if (this.devRect.width >= 0) {
                if (x < this.devRect.f166x - pad || x > ((this.devRect.f166x + this.devRect.width) - 1) + pad) {
                    return false;
                }
            } else if (x < ((this.devRect.f166x + this.devRect.width) + 1) - pad || x > this.devRect.f166x + pad) {
                return false;
            }
            if (this.devRect.height >= 0) {
                if (y < this.devRect.f167y - pad || y > ((this.devRect.f167y + this.devRect.height) - 1) + pad) {
                    return false;
                }
            } else if (y < ((this.devRect.f167y + this.devRect.height) + 1) - pad || y > this.devRect.f167y + pad) {
                return false;
            }
            return true;
        }

        protected void updateRect(Point devPt) {
            if (this.activeHandle != null) {
                if (this.activeHandle.getAction() == 1) {
                    switch (this.activeHandle.getPosition()) {
                        case 0:
                            int xShift = devPt.x - this.prevDevPt.x;
                            int yShift = devPt.y - this.prevDevPt.y;
                            this.devRect.f166x += xShift;
                            this.devRect.f167y += yShift;
                            clipToPage(this.devRect);
                            break;
                        case 1:
                            int x2 = (this.devRect.f166x + this.devRect.width) - 1;
                            int y2 = (this.devRect.f167y + this.devRect.height) - 1;
                            this.devRect.f166x = Math.max(0, Math.min(x2 - getMinRectSize(), devPt.x));
                            this.devRect.f167y = Math.max(0, Math.min(y2 - getMinRectSize(), devPt.y));
                            this.devRect.width = (x2 - this.devRect.f166x) + 1;
                            this.devRect.height = (y2 - this.devRect.f167y) + 1;
                            break;
                        case 2:
                            this.devRect.width = (Math.min(this.maxDevPt.x, Math.max(this.devRect.f166x + getMinRectSize(), devPt.x)) - this.devRect.f166x) + 1;
                            this.devRect.height = (Math.min(this.maxDevPt.y, Math.max(this.devRect.f167y + getMinRectSize(), devPt.y)) - this.devRect.f167y) + 1;
                            break;
                        case 3:
                            int y3 = (this.devRect.f167y + this.devRect.height) - 1;
                            this.devRect.width = (Math.min(this.maxDevPt.x, Math.max(this.devRect.f166x + getMinRectSize(), devPt.x)) - this.devRect.f166x) + 1;
                            this.devRect.f167y = Math.max(0, Math.min(y3 - getMinRectSize(), devPt.y));
                            this.devRect.height = (y3 - this.devRect.f167y) + 1;
                            break;
                        case 4:
                            int x3 = (this.devRect.f166x + this.devRect.width) - 1;
                            this.devRect.f166x = Math.max(0, Math.min(x3 - getMinRectSize(), devPt.x));
                            this.devRect.height = (Math.min(this.maxDevPt.y, Math.max(this.devRect.f167y + getMinRectSize(), devPt.y)) - this.devRect.f167y) + 1;
                            this.devRect.width = (x3 - this.devRect.f166x) + 1;
                            break;
                        case 5:
                            int y4 = (this.devRect.f167y + this.devRect.height) - 1;
                            this.devRect.f167y = Math.max(0, Math.min(y4 - getMinRectSize(), devPt.y));
                            this.devRect.height = (y4 - this.devRect.f167y) + 1;
                            break;
                        case 6:
                            this.devRect.height = (Math.min(this.maxDevPt.y, Math.max(this.devRect.f167y + getMinRectSize(), devPt.y)) - this.devRect.f167y) + 1;
                            break;
                        case 7:
                            int x4 = (this.devRect.f166x + this.devRect.width) - 1;
                            this.devRect.f166x = Math.max(0, Math.min(x4 - getMinRectSize(), devPt.x));
                            this.devRect.width = (x4 - this.devRect.f166x) + 1;
                            break;
                        case 8:
                            this.devRect.width = (Math.min(this.maxDevPt.x, Math.max(this.devRect.f166x + getMinRectSize(), devPt.x)) - this.devRect.f166x) + 1;
                            break;
                    }
                } else if (this.activeHandle.getAction() == 2) {
                    int xShift2 = devPt.x - this.prevDevPt.x;
                    int yShift2 = devPt.y - this.prevDevPt.y;
                    this.devRect.f166x += xShift2;
                    this.devRect.f167y += yShift2;
                    clipToPage(this.devRect);
                }
            }
            updateActionHandles();
            this.prevDevPt.x = devPt.x;
            this.prevDevPt.y = devPt.y;
            this.annot.setDevRect(this.devRect);
        }

        protected int getMinRectSize() {
            int minSize = Math.round(this.annot.getDevBorderWidthF() * 2.0f);
            return Math.max(20, minSize);
        }

        protected void clipToPage(Point devPt) {
            if (devPt.x < 0) {
                devPt.x = 0;
            }
            if (devPt.y < 0) {
                devPt.y = 0;
            }
            if (devPt.x > this.maxDevPt.x) {
                devPt.x = this.maxDevPt.x;
            }
            if (devPt.y > this.maxDevPt.y) {
                devPt.y = this.maxDevPt.y;
            }
        }

        protected void clipToPage(XYRect devR) {
            if (devR.f166x < 0) {
                devR.f166x = 0;
            }
            if (devR.f167y < 0) {
                devR.f167y = 0;
            }
            if (devR.f166x + devR.width > this.maxDevPt.x) {
                devR.f166x = (this.maxDevPt.x - devR.width) + 1;
            }
            if (devR.f167y + devR.height > this.maxDevPt.y) {
                devR.f167y = (this.maxDevPt.y - devR.height) + 1;
            }
        }

        protected void draw(Canvas canvas) {
            XYRect devR = new XYRect(this.devRect);
            devR.width--;
            devR.height--;
            Rect screenRect = this.f5rv.getScreenRect(this.annot.getPageNum(), devR);
            if (this.annot.getDevBorderWidth() > 0) {
                screenRect.inset(1, 1);
            }
            Paint p = new Paint();
            p.setColor(-16777216);
            p.setStyle(Paint.Style.FILL);
            p.setAlpha(96);
            canvas.drawRect(screenRect, p);
        }

        protected void drawHandles(Canvas canvas) {
            XYRect devR = new XYRect(this.devRect);
            devR.width--;
            devR.height--;
            Rect screenRect = this.f5rv.getScreenRect(this.annot.getPageNum(), devR);
            drawHandles(canvas, screenRect, true);
        }

        protected void drawHandles(Canvas canvas, Rect screenRect, boolean sizeForMin) {
            for (ActionHandle handle : this.handles) {
                handle.draw(canvas, screenRect, sizeForMin);
            }
        }
    }

    private class StaticDecorator extends AnnotDecorator {
        StaticDecorator(RenderView rv, PdfAnnot annot) {
            super(rv, annot);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected ActionHandle hitTest(int x, int y) {
            return null;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void updateRect(Point devPt) {
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void draw(Canvas canvas) {
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void drawHandles(Canvas canvas) {
        }
    }

    private class TextMarkupDecorator extends AnnotDecorator {
        TextMarkupDecorator(RenderView rv, PdfAnnot annot) {
            super(rv, annot);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected ArrayList<ActionHandle> createActionHandles() {
            return new ArrayList<>();
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void draw(Canvas canvas) {
            Rect newRect;
            RenderState rs = this.f5rv.getRenderState();
            Rect lastRect = null;
            Region region = new Region();
            Vector<XYRect> devRects = this.annot.getDevRects();
            int offset = 10;
            if (rs.readMode) {
                devRects = this.annot.getReflowRects();
                offset = (rs.f22rc.hDevDPI * 10) / rs.f22rc.hUserDPI;
            }
            for (XYRect devRect : devRects) {
                XYRect r = new XYRect(devRect);
                r.f166x -= offset;
                r.f167y -= offset;
                r.width += (offset * 2) - 1;
                r.height += (offset * 2) - 1;
                Rect curRect = this.f5rv.getScreenRect(rs.pageNum, r);
                if (lastRect == null || curRect.right < lastRect.left || curRect.left > lastRect.right) {
                    newRect = curRect;
                } else {
                    int top = Math.min(curRect.top, lastRect.bottom);
                    int bottom = Math.max(curRect.bottom, lastRect.top);
                    newRect = new Rect(curRect.left, top, curRect.right, bottom);
                }
                region.union(newRect);
                lastRect = curRect;
            }
            Paint p = new Paint();
            p.setColor(-16777216);
            p.setAlpha(96);
            p.setPathEffect(new CornerPathEffect(1.0f));
            p.setStyle(Paint.Style.STROKE);
            float width = 20.0f * (this.f5rv.getRenderState().f22rc.hDevDPI / this.f5rv.getRenderState().f22rc.hUserDPI);
            p.setStrokeWidth(width);
            p.setAntiAlias(true);
            Path path = region.getBoundaryPath();
            canvas.drawPath(path, p);
        }
    }

    private class FreehandDecorator extends AnnotDecorator {
        FreehandDecorator(RenderView rv, PdfAnnot annot) {
            super(rv, annot);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void clipToPage(XYRect devR) {
            if (devR.f166x + devR.width > this.maxDevPt.x) {
                devR.f166x = (this.maxDevPt.x - devR.width) + 1;
            }
            if (devR.f167y + devR.height > this.maxDevPt.y) {
                devR.f167y = (this.maxDevPt.y - devR.height) + 1;
            }
            if (devR.f166x < 0) {
                devR.f166x = 0;
            }
            if (devR.f167y < 0) {
                devR.f167y = 0;
            }
        }
    }

    private class LineDecorator extends AnnotDecorator {
        LineDecorator(RenderView rv, PdfAnnot annot) {
            super(rv, annot);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected ArrayList<ActionHandle> createActionHandles() {
            ArrayList<ActionHandle> actionHandles = new ArrayList<>();
            actionHandles.add(AnnotSelector.this.new ActionHandle(this.f5rv, 0, 2, this.devRect, null));
            for (int i = 1; i < 3; i++) {
                actionHandles.add(AnnotSelector.this.new ActionHandle(this.f5rv, i, 1, this.devRect, null));
            }
            return actionHandles;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void updateActionHandles() {
            XYRect devR = this.devRect;
            for (ActionHandle handle : this.handles) {
                handle.updatePoint(devR);
            }
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void refresh() {
            this.devRect = new XYRect(this.annot.getDevRect());
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        void setMoveThreshold() {
            AnnotSelector.this.moveThreshold = 5;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected boolean contains(int x, int y, int pad) {
            if (!super.contains(x, y, pad)) {
                return false;
            }
            if (Math.abs(this.devRect.f166x - x) < pad && Math.abs(this.devRect.f167y - y) < pad) {
                return true;
            }
            if (Math.abs(((this.devRect.f166x + this.devRect.width) - 1) - x) < pad && Math.abs(((this.devRect.f167y + this.devRect.height) - 1) - y) < pad) {
                return true;
            }
            boolean contained = this.annot.contains(x, y, this.f5rv.getRenderState().readMode);
            return contained;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void updateRect(Point devPt) {
            if (this.activeHandle.getAction() == 2) {
                super.updateRect(devPt);
            } else {
                int pos = this.activeHandle.getPosition();
                if (pos == 1) {
                    resizeX1Y1(devPt);
                } else if (pos == 2) {
                    resizeX2Y2(devPt);
                }
                this.annot.setDevRect(this.devRect);
            }
            updateActionHandles();
        }

        private void resizeX1Y1(Point devPt) {
            int x2 = (this.devRect.f166x + this.devRect.width) - 1;
            int y2 = (this.devRect.f167y + this.devRect.height) - 1;
            this.devRect.f166x = Math.max(0, Math.min(this.maxDevPt.x, devPt.x));
            this.devRect.f167y = Math.max(0, Math.min(this.maxDevPt.y, devPt.y));
            this.devRect.width = (x2 - this.devRect.f166x) + 1;
            this.devRect.height = (y2 - this.devRect.f167y) + 1;
            snapLineToAngle(this.devRect, x2, y2);
        }

        private void resizeX2Y2(Point devPt) {
            this.devRect.width = (Math.min(this.maxDevPt.x, Math.max(0, devPt.x)) - this.devRect.f166x) + 1;
            this.devRect.height = (Math.min(this.maxDevPt.y, Math.max(0, devPt.y)) - this.devRect.f167y) + 1;
            snapLineToAngle(this.devRect, -1, -1);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void draw(Canvas canvas) {
            int pageNum = this.annot.getPageNum();
            Point screenPt1 = this.f5rv.getScreenPoint(pageNum, this.devRect.f166x, this.devRect.f167y);
            int width = this.devRect.width;
            int height = this.devRect.height;
            Point screenPt2 = this.f5rv.getScreenPoint(pageNum, this.devRect.f166x + width, this.devRect.f167y + height);
            Rect screenRect = new Rect(screenPt1.x, screenPt1.y, screenPt2.x, screenPt2.y);
            Paint p = new Paint();
            p.setColor(-16777216);
            p.setStyle(Paint.Style.FILL);
            float scale = this.f5rv.getRenderState().f22rc.hDevDPI / this.f5rv.getRenderState().f22rc.hUserDPI;
            float selectWidth = 112.5f * scale;
            p.setStrokeWidth(selectWidth);
            p.setAlpha(96);
            canvas.drawLine(screenRect.left, screenRect.top, screenRect.right, screenRect.bottom, p);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void drawHandles(Canvas canvas) {
            int pageNum = this.annot.getPageNum();
            Point screenPt1 = this.f5rv.getScreenPoint(pageNum, this.devRect.f166x, this.devRect.f167y);
            int width = this.devRect.width;
            int height = this.devRect.height;
            Point screenPt2 = this.f5rv.getScreenPoint(pageNum, this.devRect.f166x + width, this.devRect.f167y + height);
            Rect screenRect = new Rect(screenPt1.x, screenPt1.y, screenPt2.x, screenPt2.y);
            drawHandles(canvas, screenRect, false);
        }

        private void snapLineToAngle(XYRect devRect, int xEnd, int yEnd) {
            float scale = this.f5rv.getRenderState().f22rc.hUserDPI / this.f5rv.getRenderState().f22rc.hDevDPI;
            int threshold = (int) (2.0f * scale * 4.1666665f);
            int width = Math.abs(devRect.width);
            int height = Math.abs(devRect.height);
            if (Math.abs(width - height) < threshold * 2) {
                int average = (width + height) / 2;
                devRect.width = devRect.width < 0 ? -average : average;
                if (devRect.height < 0) {
                    average = -average;
                }
                devRect.height = average;
                if (xEnd != -1) {
                    devRect.f166x = (xEnd - devRect.width) + 1;
                }
                if (yEnd != -1) {
                    devRect.f167y = (yEnd - devRect.height) + 1;
                    return;
                }
                return;
            }
            if (width < threshold) {
                if (devRect.height != 0) {
                    devRect.width = 0;
                    if (xEnd != -1) {
                        devRect.f166x = xEnd;
                        return;
                    }
                    return;
                }
                return;
            }
            if (height < threshold && devRect.width != 0) {
                devRect.height = 0;
                if (yEnd != -1) {
                    devRect.f167y = yEnd;
                }
            }
        }
    }

    private class StickyNoteDecorator extends AnnotDecorator {
        private Path outline;

        StickyNoteDecorator(RenderView rv, PdfAnnot annot) {
            super(rv, annot);
            this.outline = ((PdfTextAnnot) annot).getOutlinePath();
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected ArrayList<ActionHandle> createActionHandles() {
            ArrayList<ActionHandle> actionHandles = new ArrayList<>();
            actionHandles.add(AnnotSelector.this.new ActionHandle(this.f5rv, 0, 2, this.devRect, null));
            return actionHandles;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void updateRect(Point devPt) {
            if (this.activeHandle.getAction() == 2) {
                int left = this.devRect.width < 0 ? this.devRect.f166x + this.devRect.width + 1 : this.devRect.f166x;
                int top = this.devRect.height < 0 ? this.devRect.f167y + this.devRect.height + 1 : this.devRect.f167y;
                int xOffsetInRect = this.prevDevPt.x - left;
                int yOffsetInRect = this.prevDevPt.y - top;
                int xDev = Math.min(Math.max(devPt.x, xOffsetInRect), this.maxDevPt.x - (this.devRect.width - xOffsetInRect));
                int yDev = Math.min(Math.max(devPt.y, yOffsetInRect), this.maxDevPt.y - (this.devRect.height - yOffsetInRect));
                int xShift = xDev - this.prevDevPt.x;
                int yShift = yDev - this.prevDevPt.y;
                this.prevDevPt.x = xDev;
                this.prevDevPt.y = yDev;
                if (xShift != 0 || yShift != 0) {
                    this.devRect.f166x += xShift;
                    this.devRect.f167y += yShift;
                    this.annot.setDevRect(this.devRect);
                }
            }
            updateActionHandles();
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void draw(Canvas canvas) {
            Path path = new Path(this.outline);
            RenderState rs = this.f5rv.getRenderState();
            XYRect devR = this.devRect;
            if (rs.readMode) {
                Vector<XYRect> devRects = this.annot.getReflowRects();
                devR = new XYRect(devRects.firstElement());
                int unscaledY2 = devR.f167y + devR.height;
                devR.width = (devR.width * rs.f22rc.hDevDPI) / rs.f22rc.hUserDPI;
                devR.height = (devR.height * rs.f22rc.hDevDPI) / rs.f22rc.hUserDPI;
                if (devR.f167y < 0) {
                    devR.f167y = 0;
                } else {
                    devR.f167y = unscaledY2 - devR.height;
                }
            }
            Rect screenRect = this.f5rv.getScreenRect(rs.pageNum, devR);
            Matrix matrix = new Matrix();
            matrix.postScale((rs.f22rc.hDevDPI / rs.f22rc.hUserDPI) * 1.8f, (rs.f22rc.vDevDPI / rs.f22rc.vUserDPI) * 1.8f);
            matrix.postRotate(rs.rotation);
            float xCenter = screenRect.exactCenterX();
            float yCenter = screenRect.exactCenterY();
            float width = screenRect.width() * 1.8f;
            float height = screenRect.height() * 1.8f;
            if (rs.rotation == 0) {
                matrix.postTranslate(xCenter - (0.5f * width), yCenter - (0.4444f * height));
            } else if (rs.rotation == 90) {
                matrix.postTranslate((0.4444f * width) + xCenter, yCenter - (0.5f * height));
            } else if (rs.rotation == 180) {
                matrix.postTranslate((0.5f * width) + xCenter, (0.4444f * height) + yCenter);
            } else if (rs.rotation == 270) {
                matrix.postTranslate(xCenter - (0.4444f * width), (0.5f * height) + yCenter);
            }
            path.transform(matrix);
            Paint p = new Paint();
            p.setStyle(Paint.Style.FILL);
            p.setColor(-16777216);
            p.setAntiAlias(true);
            p.setAlpha(96);
            canvas.drawPath(path, p);
        }
    }

    public class TextBoxDecorator extends AnnotDecorator {
        InplaceTextEditor editor;
        int hardKeyboardHidden;
        boolean moved;
        int orientation;
        PointF prevScreenPt;
        int touchCount;
        boolean zooming;

        TextBoxDecorator(RenderView rv, PdfAnnot annot, boolean activate) {
            super(rv, annot);
            this.editor = new InplaceTextEditor((PdfTextBoxAnnot) annot);
            this.prevScreenPt = new PointF();
            Configuration config = rv.getContext().getResources().getConfiguration();
            this.orientation = config.orientation;
            if (activate) {
                this.editor.activate(0, 0);
                this.touchCount++;
            }
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void cancel() {
            AnnotSelector.this.state = 4;
            this.editor.deactivate();
            super.cancel();
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected int getSoftKeyboardSize() {
            if (this.editor.isEditing()) {
                return this.editor.keyboardSize;
            }
            return 0;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void onConfigurationChanged(Configuration newConfig) {
            if (this.editor.isEditing()) {
                if (this.hardKeyboardHidden != newConfig.hardKeyboardHidden) {
                    if (newConfig.hardKeyboardHidden == 1) {
                        this.editor.activate(-1, -1);
                    } else {
                        this.editor.pause();
                    }
                }
                if (this.orientation != newConfig.orientation) {
                    this.f5rv.postDelayed(new Runnable() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.1
                        @Override // java.lang.Runnable
                        public void run() {
                            TextBoxDecorator.this.editor.closeKeyboard();
                            if (TextBoxDecorator.this.orientation == 2) {
                                TextBoxDecorator.this.editor.scrollIntoView(false);
                            }
                        }
                    }, 500L);
                }
            }
            this.hardKeyboardHidden = newConfig.hardKeyboardHidden;
            this.orientation = newConfig.orientation;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected boolean onTouchDown(Point devPt, MotionEvent event) {
            if (this.zooming) {
                return false;
            }
            this.prevScreenPt.x = event.getRawX();
            this.prevScreenPt.y = event.getRawY();
            this.touchCount++;
            if (this.editor.isEditing()) {
                this.activeHandle = super.hitTest(devPt.x, devPt.y);
                if (this.activeHandle != null) {
                    this.editor.setCursorHandle(true);
                }
                return this.activeHandle != null;
            }
            return super.onTouchDown(devPt, event);
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected boolean onTouchMove(Point devPt, MotionEvent event) {
            int maxTapMove;
            if (this.activeHandle == null || this.zooming) {
                return false;
            }
            boolean handled = false;
            int xDist = (int) (this.prevScreenPt.x - event.getRawX());
            int yDist = (int) (this.prevScreenPt.y - event.getRawY());
            if (!this.moved && !this.editor.isCursorMoving() && Math.abs(xDist) < (maxTapMove = ViewConfiguration.get(this.f5rv.getContext()).getScaledTouchSlop()) && Math.abs(yDist) < maxTapMove) {
                handled = true;
            }
            if (!handled) {
                if (!this.editor.isEditing()) {
                    this.moved = true;
                    handled = super.onTouchMove(devPt, event);
                } else {
                    if (this.editor.isCursorMoving() || this.editor.inCursorHandle(event.getX(), event.getY())) {
                        this.editor.setCursorMoving(true);
                        XYRect cursorRect = this.editor.getCursorHandleRect();
                        this.editor.activate(devPt.x, devPt.y - cursorRect.height);
                    } else {
                        this.moved = true;
                        this.f5rv.scrollDelta(xDist, yDist, 5);
                    }
                    this.prevScreenPt.x = event.getRawX();
                    this.prevScreenPt.y = event.getRawY();
                    this.prevDevPt.x = devPt.x;
                    this.prevDevPt.y = devPt.y;
                    handled = true;
                }
            }
            if (handled) {
                this.prevDevPt.x = devPt.x;
                this.prevDevPt.y = devPt.y;
                return handled;
            }
            return handled;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            boolean handled = (this.activeHandle == null || this.zooming) ? false : true;
            if (this.moved) {
                RenderState rs = this.f5rv.getRenderState();
                int mostVisisblePage = rs.f22rc.getMostVisiblePage(null);
                boolean scrolled = this.f5rv.scrollToPage(mostVisisblePage, true);
                if (!scrolled && this.annot.getPageNum() != mostVisisblePage) {
                    this.editor.deactivate();
                    this.f5rv.syncVisiblePage();
                }
            } else if (handled && !this.editor.isCursorMoving() && this.touchCount > 1) {
                this.editor.activate(devPt.x, devPt.y);
                this.f5rv.invalidate();
            }
            this.moved = false;
            this.zooming = false;
            this.activeHandle = null;
            this.editor.setCursorMoving(false);
            this.editor.startCursor(0);
            return handled;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected boolean onTouchCancel() {
            boolean handled = (this.activeHandle == null || this.zooming) ? false : true;
            this.moved = false;
            this.zooming = false;
            this.editor.setCursorMoving(false);
            this.activeHandle = null;
            this.editor.startCursor(0);
            return handled;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void onPinchZoom() {
            this.zooming = true;
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        public boolean isEditing() {
            return this.editor.isEditing();
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void draw(Canvas canvas) {
            if (!this.editor.isEditing()) {
                super.draw(canvas);
            }
        }

        @Override // com.cerience.reader.app.AnnotSelector.AnnotDecorator
        protected void drawHandles(Canvas canvas) {
            if (this.editor.isEditing()) {
                this.editor.draw(canvas);
            } else {
                super.drawHandles(canvas);
            }
        }

        private class InplaceTextEditor {
            static final int ACTIVE = 1;
            static final int CS_MOVING = 4;
            static final int CS_SHOW_CURSOR = 1;
            static final int CS_SHOW_HANDLE = 2;
            static final int INACTIVE = 0;
            static final int PAUSED = 2;
            private PdfTextBoxAnnot annot;
            private Bitmap cursorHandle;
            private Handler cursorHandler = new Handler();
            private int cursorState;
            private Runnable cursorTask;
            private HiddenEditText editText;
            private boolean hasCandidatesView;
            private boolean keyPress;
            private int keyboardSize;
            private int luminance;
            private int state;
            private int textPos;
            private boolean typing;

            InplaceTextEditor(PdfTextBoxAnnot annot) {
                this.annot = annot;
                createEditText();
                this.cursorHandle = BitmapFactory.decodeResource(TextBoxDecorator.this.f5rv.getResources(), C0180R.drawable.cer_text_select_handle_middle);
                this.textPos = -1;
                this.state = 0;
            }

            boolean isEditing() {
                return this.state != 0;
            }

            void createEditText() {
                this.editText = TextBoxDecorator.this.new HiddenEditText(TextBoxDecorator.this.f5rv.getContext(), this.annot.getContents(), this);
                this.editText.addTextChangedListener(new TextWatcher() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.1
                    private boolean checkForCandidatesView = false;
                    private char prevChar;

                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable s) {
                        InplaceTextEditor.this.editText.setSelection((InplaceTextEditor.this.textPos + 1) / 2);
                        if (InplaceTextEditor.this.keyboardSize > 0 && !InplaceTextEditor.this.hasCandidatesView && this.checkForCandidatesView) {
                            InplaceTextEditor.this.editText.postDelayed(new Runnable() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    int curSize = InplaceTextEditor.this.getSoftKeyboardSize();
                                    if (curSize > InplaceTextEditor.this.keyboardSize) {
                                        InplaceTextEditor.this.hasCandidatesView = true;
                                        InplaceTextEditor.this.setSoftKeyboardSize(curSize);
                                    }
                                }
                            }, 500L);
                        }
                    }

                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        boolean z = false;
                        String newText = s.subSequence(start, start + count).toString();
                        InplaceTextEditor.this.textPos = InplaceTextEditor.this.annot.replaceChars(start, before, newText);
                        InplaceTextEditor.this.typing = true;
                        InplaceTextEditor.this.setCursorHandle(false);
                        TextBoxDecorator.this.refresh();
                        InplaceTextEditor.this.scrollIntoView(false);
                        TextBoxDecorator.this.f5rv.invalidate();
                        char curChar = count > 0 ? s.charAt(start) : (char) 0;
                        if (!InplaceTextEditor.this.hasCandidatesView && InplaceTextEditor.this.keyboardSize > 0 && before == 0 && count == 1 && curChar != ' ' && this.prevChar == ' ') {
                            z = true;
                        }
                        this.checkForCandidatesView = z;
                        this.prevChar = curChar;
                    }
                });
            }

            void addEditText() {
                ViewGroup layout = (ViewGroup) TextBoxDecorator.this.f5rv.getParent();
                layout.addView(this.editText);
                TextBoxDecorator.this.f5rv.bringToFront();
            }

            void removeEditText() {
                TextBoxDecorator.this.f5rv.bringToFront();
                ((ViewGroup) TextBoxDecorator.this.f5rv.getParent()).removeView(this.editText);
            }

            void focusEditText() {
                this.editText.requestFocus();
                this.editText.setSelection((this.textPos + 1) / 2);
            }

            void activate(int x, int y) {
                if (this.state == 0) {
                    calcLuminance();
                    addEditText();
                }
                openKeyboard();
                if (this.state != 2) {
                    if (this.textPos == -1) {
                        this.textPos = this.annot.getCharObjPos(Integer.MAX_VALUE, Integer.MAX_VALUE);
                    } else if (x != -1 && y != -1) {
                        this.textPos = this.annot.getCharObjPos(x, y);
                    }
                    this.editText.setSelection((this.textPos + 1) / 2);
                }
                int delay = this.state == 0 ? 1000 : 0;
                startCursor(delay);
                this.state = 1;
            }

            void deactivate() {
                this.textPos = 0;
                setCursorState(1, false);
                stopCursor();
                if (this.state != 0) {
                    closeKeyboard();
                    removeEditText();
                }
                this.state = 0;
            }

            void pause() {
                if (this.state == 1) {
                    this.state = 2;
                }
            }

            private void openKeyboard() {
                focusEditText();
                InputMethodManager imm = (InputMethodManager) TextBoxDecorator.this.f5rv.getContext().getSystemService("input_method");
                if (imm != null) {
                    imm.showSoftInput(this.editText, 1, new ResultReceiver(null) { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.2
                        @Override // android.os.ResultReceiver
                        protected void onReceiveResult(int resultCode, Bundle resultData) {
                            if (resultCode == 2 || resultCode == 0) {
                                InplaceTextEditor.this.editText.postDelayed(new Runnable() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.2.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        int size = InplaceTextEditor.this.getSoftKeyboardSize();
                                        if (InplaceTextEditor.this.keyboardSize == size) {
                                            return;
                                        }
                                        InplaceTextEditor.this.setSoftKeyboardSize(size);
                                    }
                                }, 500L);
                            }
                        }
                    });
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void closeKeyboard() {
                InputMethodManager imm = (InputMethodManager) TextBoxDecorator.this.f5rv.getContext().getSystemService("input_method");
                if (imm != null) {
                    imm.hideSoftInputFromWindow(this.editText.getWindowToken(), 0);
                }
                setSoftKeyboardSize(0);
            }

            private boolean isSoftKeyboardVisible() {
                return TextBoxDecorator.this.f5rv.getVisibleBottom() < TextBoxDecorator.this.f5rv.getHeight();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public int getSoftKeyboardSize() {
                int visBottom = TextBoxDecorator.this.f5rv.getVisibleBottom();
                int viewBottom = TextBoxDecorator.this.f5rv.getHeight() + TextBoxDecorator.this.f5rv.getVisibleTop();
                if (viewBottom == visBottom) {
                    return 0;
                }
                return (viewBottom - 1) - visBottom;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setSoftKeyboardSize(int size) {
                this.keyboardSize = size;
                int pageNum = this.annot.getPageNum();
                if (this.keyboardSize > 0) {
                    XYRect pageR = TextBoxDecorator.this.f5rv.getRenderState().f22rc.getDevRect(pageNum);
                    boolean scrolled = false;
                    if (TextBoxDecorator.this.f5rv.getClientHeight() < pageR.height || TextBoxDecorator.this.f5rv.getRenderState().f22rc.isHorizontalLayout()) {
                        boolean scrollToTop = TextBoxDecorator.this.f5rv.getHeight() > pageR.height;
                        scrolled = scrollIntoView(scrollToTop);
                    }
                    if (!scrolled) {
                        TextBoxDecorator.this.f5rv.scrollToPage(pageNum, true);
                        return;
                    }
                    return;
                }
                this.state = 2;
                this.hasCandidatesView = false;
                if (pageNum == TextBoxDecorator.this.f5rv.getRenderState().f22rc.getMostVisiblePage(null)) {
                    if (TextBoxDecorator.this.f5rv.getRenderState().f22rc.isVerticalLayout()) {
                        TextBoxDecorator.this.f5rv.scrollToPage(pageNum, true);
                    } else {
                        TextBoxDecorator.this.f5rv.scrollDelta(0, 0, 0);
                    }
                }
            }

            public boolean handleKeyPress(int keyCode, KeyEvent event) {
                boolean handled = false;
                if (keyCode == 20) {
                    this.keyPress = true;
                    XYRect r = this.annot.getCharRect(this.textPos);
                    int midPt = r.f167y + (r.height / 2);
                    int pos = this.annot.getCharObjPos(r.f166x, this.annot.getFontHeight() + midPt);
                    XYRect newR = this.annot.getCharRect(pos);
                    if (newR.f167y > r.f167y) {
                        this.textPos = pos;
                        this.editText.setSelection((this.textPos + 1) / 2);
                    } else {
                        focusEditText();
                    }
                    handled = true;
                } else if (keyCode == 21) {
                    this.keyPress = true;
                    this.textPos = this.textPos >= 2 ? this.textPos - 2 : 0;
                    this.editText.setSelection((this.textPos + 1) / 2);
                    handled = true;
                } else if (keyCode == 22) {
                    this.keyPress = true;
                    int length = this.annot.getContents().length();
                    int maxPos = length == 0 ? 0 : (length * 2) - 1;
                    if (this.textPos + 2 < maxPos) {
                        maxPos = this.textPos + 2;
                    }
                    this.textPos = maxPos;
                    this.editText.setSelection((this.textPos + 1) / 2);
                    handled = true;
                } else if (keyCode == 19) {
                    this.keyPress = true;
                    XYRect r2 = this.annot.getCharRect(this.textPos);
                    int midPt2 = r2.f167y + (r2.height / 2);
                    int pos2 = this.annot.getCharObjPos(r2.f166x, midPt2 - this.annot.getFontHeight());
                    XYRect newR2 = this.annot.getCharRect(pos2);
                    if (newR2.f167y < r2.f167y) {
                        this.textPos = pos2;
                        this.editText.setSelection((this.textPos + 1) / 2);
                    } else {
                        focusEditText();
                    }
                    handled = true;
                }
                if (handled) {
                    drawCursor();
                }
                return handled;
            }

            boolean scrollIntoView(boolean scrollToTop) {
                XYRect devR = this.annot.getCharObjRect(this.textPos);
                int x2 = (devR.f166x + devR.width) - 1;
                int y2 = (devR.f167y + devR.height) - 1;
                int pageNum = this.annot.getPageNum();
                Rect pageDevR = TextBoxDecorator.this.f5rv.getPageRect(pageNum, new XYRect(0, 0, TextBoxDecorator.this.f5rv.getClientWidth(), TextBoxDecorator.this.f5rv.getClientHeight()));
                int xOffset = 0;
                if (devR.f166x < pageDevR.left) {
                    xOffset = (devR.f166x - 10) - pageDevR.left;
                } else if (x2 > pageDevR.right) {
                    xOffset = (x2 + 10) - pageDevR.right;
                }
                int yOffset = 0;
                if (devR.f167y < pageDevR.top) {
                    yOffset = (devR.f167y - 10) - pageDevR.top;
                } else {
                    Point keyboard = TextBoxDecorator.this.f5rv.getPagePoint(pageNum, 0.0f, TextBoxDecorator.this.f5rv.getVisibleBottom() - TextBoxDecorator.this.f5rv.getVisibleTop());
                    if (y2 > keyboard.y) {
                        yOffset = (y2 + 10) - keyboard.y;
                    }
                }
                if (scrollToTop) {
                    Point minOffset = TextBoxDecorator.this.f5rv.getPagePoint(pageNum, 0.0f, 5.0f);
                    if (yOffset < (-minOffset.y)) {
                        yOffset = -minOffset.y;
                    }
                }
                if (xOffset != 0 || yOffset != 0) {
                    pageDevR.offset(xOffset, yOffset);
                    Vector<XYRect> v = new Vector<>();
                    v.addElement(new XYRect(pageDevR.left, pageDevR.top, pageDevR.width(), pageDevR.height()));
                    PageRect pageRect = new PageRect(v, 3);
                    TextBoxDecorator.this.f5rv.ensureVisible(pageRect);
                    return true;
                }
                return false;
            }

            void calcLuminance() {
                boolean invert = false;
                int color = this.annot.getFillColor().intValue();
                if (color == 0) {
                    color = this.annot.getForeColor().intValue();
                    invert = true;
                }
                int red = (color >> 16) & MotionEventCompat.ACTION_MASK;
                int green = (color >> 8) & MotionEventCompat.ACTION_MASK;
                int blue = color & MotionEventCompat.ACTION_MASK;
                float lum = (((red * red) * 241) / 1000) + (((green * green) * 691) / 1000) + (((blue * blue) * 68) / 1000);
                this.luminance = (int) FloatMath.sqrt(lum);
                if (invert) {
                    this.luminance = 255 - this.luminance;
                }
            }

            boolean inCursorHandle(float x, float y) {
                if (!getCursorState(2)) {
                    return false;
                }
                XYRect r = this.annot.getCharRect(this.textPos);
                int cursorHeight = this.annot.getFontHeight();
                int cursorOffset = cursorHeight / 10;
                int y1 = r.f167y - cursorOffset;
                int y2 = Math.min(y1 + cursorHeight, (TextBoxDecorator.this.devRect.f167y + TextBoxDecorator.this.devRect.height) - 1);
                Point screenPt2 = TextBoxDecorator.this.f5rv.getScreenPoint(this.annot.getPageNum(), r.f166x, y2);
                float xPad = this.cursorHandle.getWidth();
                float yPad = this.cursorHandle.getHeight() / 2;
                RectF handleRect = new RectF(screenPt2.x - xPad, screenPt2.y - yPad, screenPt2.x + xPad, screenPt2.y + this.cursorHandle.getHeight() + yPad);
                return handleRect.contains(x, y);
            }

            XYRect getCursorHandleRect() {
                if (!getCursorState(2)) {
                    return new XYRect();
                }
                XYRect r = this.annot.getCharRect(this.textPos);
                Rect cursorRect = TextBoxDecorator.this.f5rv.getPageRect(this.annot.getPageNum(), new XYRect(0, 0, this.cursorHandle.getWidth(), this.cursorHandle.getHeight()));
                r.f166x -= cursorRect.width() / 2;
                r.f167y += r.height;
                r.width = cursorRect.width();
                r.height = cursorRect.height();
                return r;
            }

            boolean getCursorState(int flag) {
                return (this.cursorState & flag) != 0;
            }

            void setCursorState(int flag, boolean enable) {
                if (enable) {
                    this.cursorState |= flag;
                } else {
                    this.cursorState &= flag ^ (-1);
                }
            }

            void setCursorHandle(boolean show) {
                if (show) {
                    this.cursorState |= 2;
                } else {
                    this.cursorState &= -3;
                }
            }

            boolean isCursorMoving() {
                return (this.cursorState & 4) != 0;
            }

            void setCursorMoving(boolean moving) {
                if (moving) {
                    this.cursorState |= 4;
                } else {
                    this.cursorState &= -5;
                }
            }

            void startCursor(int startdelay) {
                if (this.cursorTask == null) {
                    this.cursorTask = new Runnable() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.3
                        @Override // java.lang.Runnable
                        public void run() {
                            InplaceTextEditor.this.drawCursor();
                            InplaceTextEditor.this.cursorHandler.postDelayed(this, 500L);
                        }
                    };
                }
                this.cursorHandler.removeCallbacks(this.cursorTask);
                this.cursorHandler.postDelayed(this.cursorTask, startdelay);
            }

            void stopCursor() {
                this.cursorHandler.removeCallbacks(this.cursorTask);
                this.cursorTask = null;
            }

            void drawCursor() {
                boolean showCursor = (!getCursorState(1)) | this.typing | this.keyPress | getCursorState(4);
                setCursorState(1, showCursor);
                boolean redraw = this.keyPress || showCursor || !this.typing || !getCursorState(4);
                if (redraw) {
                    TextBoxDecorator.this.f5rv.invalidate();
                    if (showCursor && this.keyboardSize > 0 && !isSoftKeyboardVisible()) {
                        TextBoxDecorator.this.f5rv.post(new Runnable() { // from class: com.cerience.reader.app.AnnotSelector.TextBoxDecorator.InplaceTextEditor.4
                            @Override // java.lang.Runnable
                            public void run() {
                                InplaceTextEditor.this.setSoftKeyboardSize(0);
                            }
                        });
                    }
                }
                this.typing = false;
                this.keyPress = false;
            }

            void draw(Canvas canvas) {
                if (this.state != 0 && getCursorState(1)) {
                    Paint paint = new Paint();
                    if (this.luminance < 130) {
                        paint.setColor(ColorMode.NIGHT_FORE_COLOR);
                    } else {
                        paint.setColor(-16777216);
                    }
                    paint.setStyle(Paint.Style.STROKE);
                    float scale = TextBoxDecorator.this.f5rv.getRenderState().f22rc.hDevDPI / TextBoxDecorator.this.f5rv.getRenderState().f22rc.hUserDPI;
                    float strokeWidth = Math.min(3.0f, 0.8f + scale);
                    paint.setStrokeWidth(strokeWidth);
                    int pageNum = this.annot.getPageNum();
                    XYRect r = this.annot.getCharRect(this.textPos);
                    int cursorHeight = this.annot.getFontHeight();
                    int cursorOffset = cursorHeight / 10;
                    int y1 = r.f167y - cursorOffset;
                    int y2 = Math.min(y1 + cursorHeight, (TextBoxDecorator.this.devRect.f167y + TextBoxDecorator.this.devRect.height) - 1);
                    Point screenPt1 = TextBoxDecorator.this.f5rv.getScreenPoint(pageNum, r.f166x, Math.max(y1, TextBoxDecorator.this.devRect.f167y));
                    Point screenPt2 = TextBoxDecorator.this.f5rv.getScreenPoint(pageNum, r.f166x, y2);
                    int halfWidth = Math.max(((int) strokeWidth) / 2, 1);
                    canvas.drawLine(screenPt1.x + halfWidth, screenPt1.y, screenPt2.x + halfWidth, screenPt2.y, paint);
                }
                if (getCursorState(2)) {
                    Paint paint2 = new Paint();
                    XYRect r2 = this.annot.getCharRect(this.textPos);
                    int cursorHeight2 = this.annot.getFontHeight();
                    int cursorOffset2 = cursorHeight2 / 10;
                    int y3 = Math.min((r2.f167y - cursorOffset2) + cursorHeight2, (TextBoxDecorator.this.devRect.f167y + TextBoxDecorator.this.devRect.height) - 1);
                    Point screenPt3 = TextBoxDecorator.this.f5rv.getScreenPoint(this.annot.getPageNum(), r2.f166x, y3);
                    canvas.drawBitmap(this.cursorHandle, screenPt3.x - (this.cursorHandle.getWidth() / 2.0f), screenPt3.y, paint2);
                }
            }
        }

        private class HiddenEditText extends EditText {
            private InplaceTextEditor editor;

            HiddenEditText(Context context, String text, InplaceTextEditor editor) {
                super(context);
                this.editor = editor;
                setImeOptions(268435456);
                setText(text);
            }

            @Override // android.widget.TextView, android.view.View
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                setMeasuredDimension(Integer.MAX_VALUE, 100);
            }

            @Override // android.widget.TextView, android.view.View, android.view.KeyEvent.Callback
            public boolean onKeyDown(int keyCode, KeyEvent event) {
                if (this.editor.handleKeyPress(keyCode, event)) {
                    return true;
                }
                return super.onKeyDown(keyCode, event);
            }
        }
    }
}
