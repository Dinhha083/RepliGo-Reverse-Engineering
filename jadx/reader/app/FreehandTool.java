package com.cerience.reader.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.MotionEvent;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class FreehandTool extends ObjectSelector {
    private static final int MIN_FREEHAND_SIZE = 9;
    private String contents;
    private Vector<Vector<XYPoint>> drawingPaths;
    private Vector<XYPoint> drawingPoints;

    /* JADX INFO: renamed from: p */
    private Paint f11p;
    private Path path;

    FreehandTool(RenderView rv) {
        super(rv);
        this.drawingPaths = new Vector<>();
        this.path = new Path();
        this.f11p = new Paint();
        this.f11p.setAntiAlias(true);
        this.f11p.setStyle(Paint.Style.STROKE);
        this.f11p.setStrokeJoin(Paint.Join.ROUND);
        this.f11p.setStrokeCap(Paint.Cap.ROUND);
        refresh();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int type() {
        return 3;
    }

    Vector<XYPoint> getDrawingPoints() {
        return this.drawingPoints;
    }

    Vector<Vector<XYPoint>> getDrawingPaths() {
        return this.drawingPaths;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEmpty() {
        return this.drawingPoints == null && this.drawingPaths.isEmpty();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void cancel(boolean repaint) {
        this.drawingPaths.clear();
        this.drawingPoints = null;
        super.cancel(repaint);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public String getText() {
        return this.contents;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void setText(String text) {
        this.contents = text;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == 0) {
            this.drawingPoints = new Vector<>();
            this.state = 1;
        }
        if (this.drawingPoints != null) {
            Point pagePt = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
            XYPoint pt = new XYPoint(pagePt.x, pagePt.y);
            this.drawingPoints.addElement(pt);
            if (event.getAction() == 1) {
                this.state = 1;
                XYRect rect = getDrawingPointsBBox();
                if (rect != null) {
                    if (rect.width < 9 && rect.height < 9) {
                        this.drawingPoints.clear();
                        int xCenter = rect.f166x + (rect.width / 2);
                        int yCenter = rect.f167y + (rect.height / 2);
                        this.drawingPoints.addElement(new XYPoint(xCenter, yCenter + 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter + 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter - 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter, yCenter - 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter - 3, yCenter - 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter - 3, yCenter));
                        this.drawingPoints.addElement(new XYPoint(xCenter - 3, yCenter + 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter, yCenter + 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter + 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter));
                        this.drawingPoints.addElement(new XYPoint(xCenter + 3, yCenter - 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter, yCenter - 3));
                        this.drawingPoints.addElement(new XYPoint(xCenter - 1, yCenter - 1));
                        this.drawingPoints.addElement(new XYPoint(xCenter - 1, yCenter));
                        this.drawingPoints.addElement(new XYPoint(xCenter, yCenter));
                    }
                    this.drawingPaths.addElement(this.drawingPoints);
                    this.drawingPoints = null;
                    this.f15rv.startActionMode();
                }
            }
            this.f15rv.invalidate();
        }
        return true;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void draw(Canvas canvas) {
        if (!this.drawingPaths.isEmpty() || this.drawingPoints != null) {
            for (Vector<XYPoint> points : this.drawingPaths) {
                drawPoints(canvas, points);
            }
            if (this.drawingPoints != null) {
                drawPoints(canvas, this.drawingPoints);
            }
        }
    }

    void drawPoints(Canvas canvas, Vector<XYPoint> points) {
        int size = points.size();
        XYPoint pt = points.elementAt(0);
        RenderState rs = this.f15rv.getRenderState();
        Point screenPt1 = this.f15rv.getScreenPoint(rs.pageNum, pt.f164x, pt.f165y);
        Point screenPt2 = null;
        Point endPt = new Point();
        this.path.moveTo(screenPt1.x, screenPt1.y);
        for (int i = 1; i < size; i++) {
            XYPoint pt2 = points.elementAt(i);
            screenPt2 = this.f15rv.getScreenPoint(rs.pageNum, pt2.f164x, pt2.f165y);
            endPt.x = (screenPt1.x + screenPt2.x) / 2;
            endPt.y = (screenPt1.y + screenPt2.y) / 2;
            this.path.quadTo(screenPt1.x, screenPt1.y, endPt.x, endPt.y);
            screenPt1 = screenPt2;
        }
        if (screenPt2 != null) {
            this.path.lineTo(screenPt2.x, screenPt2.y);
        }
        canvas.drawPath(this.path, this.f11p);
        this.path.rewind();
    }

    XYRect getDrawingPointsBBox() {
        if (!this.drawingPoints.isEmpty()) {
            int xMin = Integer.MAX_VALUE;
            int yMin = Integer.MAX_VALUE;
            int xMax = ExploreByTouchHelper.INVALID_ID;
            int yMax = ExploreByTouchHelper.INVALID_ID;
            for (XYPoint point : this.drawingPoints) {
                if (xMin > point.f164x) {
                    xMin = point.f164x;
                }
                if (yMin > point.f165y) {
                    yMin = point.f165y;
                }
                if (xMax < point.f164x) {
                    xMax = point.f164x;
                }
                if (yMax < point.f165y) {
                    yMax = point.f165y;
                }
            }
            return new XYRect(xMin, yMin, xMax - xMin, yMax - yMin);
        }
        return null;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void refresh() {
        this.f11p.setColor(Prefs.getFreehandColor(this.f15rv.getContext()));
        RenderState rs = this.f15rv.getRenderState();
        float strokeWidth = ((Prefs.getFreehandWidth(this.f15rv.getContext()) * 4.1666665f) * rs.f22rc.hDevDPI) / rs.f22rc.hUserDPI;
        this.f11p.setStrokeWidth(strokeWidth);
    }
}
