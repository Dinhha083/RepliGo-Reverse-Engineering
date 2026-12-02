package com.cerience.reader.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import com.cerience.reader.render.XYRect;

/* JADX INFO: loaded from: classes.dex */
public class RectSelector extends ObjectSelector {
    public static final int ARROW = 3;
    public static final int LINE = 2;
    private static final int MIN_LINE_LENGTH = 20;
    public static final int OVAL = 1;
    public static final int RECTANGLE = 0;
    protected int borderColor;
    protected float borderWidth;
    protected Point endPoint;
    protected int fillColor;
    protected Point maxDevPt;
    protected PointF prevPoint;
    protected Point startPoint;
    protected int type;

    RectSelector(RenderView rv, int type, float borderWidth, int borderColor, int fillColor, ObjectSelector.OnSelectedListener listener) {
        super(rv, listener);
        this.type = type;
        this.borderWidth = borderWidth;
        this.borderColor = borderColor;
        this.fillColor = fillColor;
        this.maxDevPt = calcMaxPoint();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int type() {
        return 2;
    }

    public int objectType() {
        return this.type;
    }

    XYRect getRect() {
        XYRect r = getXYRect();
        if (this.type == 0 || this.type == 1) {
            int halfStrokeWidth = (int) ((this.borderWidth * 4.1666665f) / 2.0f);
            if (r.width >= 0) {
                r.f166x -= halfStrokeWidth;
                r.width += halfStrokeWidth * 2;
            } else {
                r.f166x += halfStrokeWidth;
                r.width -= halfStrokeWidth * 2;
            }
            if (r.height >= 0) {
                r.f167y -= halfStrokeWidth;
                r.height += halfStrokeWidth * 2;
            } else {
                r.f167y += halfStrokeWidth;
                r.height -= halfStrokeWidth * 2;
            }
        }
        return r;
    }

    void setColor(int color) {
        this.borderColor = color;
    }

    void setFillColor(int color) {
        this.fillColor = color;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEmpty() {
        return this.startPoint == null || this.endPoint == null;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == 0) {
            if (this.startPoint == null) {
                this.prevPoint = new PointF(event.getX(), event.getY());
                Point pagePt = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
                if (withinPage(pagePt)) {
                    this.startPoint = pagePt;
                }
                this.state = 3;
            } else {
                this.state = 4;
            }
        } else if (event.getAction() == 2) {
            if (isNewPoint(this.prevPoint.x, this.prevPoint.y, event.getX(), event.getY())) {
                this.prevPoint.set(event.getX(), event.getY());
                Point pagePt2 = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
                if (withinPage(pagePt2)) {
                    if (this.startPoint == null) {
                        this.startPoint = pagePt2;
                    }
                    this.endPoint = pagePt2;
                }
                this.f15rv.invalidate();
            }
        } else if (event.getAction() == 1) {
            if (this.state != 4 && this.startPoint != null) {
                Point pagePt3 = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
                if (withinPage(pagePt3)) {
                    this.endPoint = pagePt3;
                }
                if (this.listener != null && this.endPoint != null) {
                    enforceMinSize();
                    this.listener.onSelected(this);
                }
            }
        } else if (event.getAction() == 3) {
            this.state = 4;
        }
        return (this.state & 2) != 0;
    }

    protected boolean withinPage(Point devPt) {
        return devPt.x >= 0 && devPt.x <= this.maxDevPt.x && devPt.y >= 0 && devPt.y <= this.maxDevPt.y;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void draw(Canvas canvas) {
        if (this.startPoint != null && this.endPoint != null) {
            RenderState rs = this.f15rv.getRenderState();
            Paint p = new Paint();
            float strokeWidth = ((this.borderWidth * 4.1666665f) * rs.f22rc.hDevDPI) / rs.f22rc.hUserDPI;
            p.setStrokeWidth(Math.max(1.0f, strokeWidth));
            int pageNum = this.f15rv.getRenderState().pageNum;
            if (this.type == 0 || this.type == 1) {
                XYRect r = getXYRect();
                Rect screenRect = this.f15rv.getScreenRect(pageNum, r);
                if (this.fillColor != 0) {
                    p.setColor(this.fillColor);
                    p.setStyle(Paint.Style.FILL);
                    if (this.type == 0) {
                        canvas.drawRect(screenRect, p);
                    } else {
                        canvas.drawOval(new RectF(screenRect), p);
                    }
                }
                p.setStyle(Paint.Style.STROKE);
                p.setColor(this.borderColor);
                if (this.type == 0) {
                    canvas.drawRect(screenRect, p);
                    return;
                } else {
                    canvas.drawOval(new RectF(screenRect), p);
                    return;
                }
            }
            if (this.type == 2 || this.type == 3) {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(this.borderColor);
                Point screenPt1 = this.f15rv.getScreenPoint(pageNum, this.startPoint.x, this.startPoint.y);
                Point screenPt2 = this.f15rv.getScreenPoint(pageNum, this.endPoint.x, this.endPoint.y);
                canvas.drawLine(screenPt1.x, screenPt1.y, screenPt2.x, screenPt2.y, p);
            }
        }
    }

    protected void enforceMinSize() {
        int minLength = Math.max(this.type == 3 ? (int) (this.borderWidth * 4.1666665f * 7.0f) : 20, (int) (this.borderWidth * 4.1666665f * 2.0f));
        int width = this.endPoint.x - this.startPoint.x;
        int height = this.endPoint.y - this.startPoint.y;
        if (Math.abs(width) < minLength && Math.abs(height) < minLength) {
            int width2 = width < 0 ? -minLength : minLength;
            if (height < 0) {
                int height2 = -minLength;
            }
            this.endPoint.x = this.startPoint.x + width2;
            this.endPoint.y = this.startPoint.y + width2;
        }
    }

    protected XYRect getXYRect() {
        return new XYRect(this.startPoint.x, this.startPoint.y, (this.endPoint.x - this.startPoint.x) + 1, (this.endPoint.y - this.startPoint.y) + 1);
    }
}
