package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.pdf.EncImageObj;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PathObj extends RenderObj {
    public static final short PATHFLAG_FILLTYPE_EOFILL = 4;
    public static final short PATHFLAG_NONE = 0;
    public static final short PATHFLAG_STROKE_ROUNDED = 8;
    public static final short PATHFLAG_STYLE_FILL = 1;
    public static final short PATHFLAG_STYLE_STROKE = 2;
    public static final boolean SVGAVAILABLE = false;
    public float miterLimit;
    public short numSegments;
    public short pathFlags;
    public float userLineWidth;
    public Path userPath;

    public PathObj(XYRect bboxA, int colorA, float lineWidthA, Path pathA, int pathFlagsA, int numSegmentsA, XYRect clipBoxA, Path[] clipPathsA, Vector<RenderObj> softMaskObjsA) {
        super(bboxA, colorA, clipBoxA, clipPathsA, softMaskObjsA);
        this.userPath = pathA;
        this.pathFlags = (short) pathFlagsA;
        this.userLineWidth = lineWidthA;
        this.numSegments = (short) numSegmentsA;
        this.miterLimit = 10.0f;
    }

    public void setMiterLimit(float miterLimitA) {
        this.miterLimit = miterLimitA;
    }

    @Override // com.cerience.reader.render.RenderObj
    public int getObjSize() {
        int size = super.getObjSize() + 8;
        if (this.userPath != null) {
            return size + (this.numSegments * 4) + 16;
        }
        return size;
    }

    @Override // com.cerience.reader.render.RenderObj
    public void render(RenderComps renderComps) {
        if (XYRect.intersects(this.userBBox, renderComps.userClip)) {
            RectF devClipBox = null;
            Canvas c = renderComps.canvas;
            Paint p = renderComps.paint;
            p.setXfermode(null);
            p.setPathEffect(null);
            p.setAlpha(MotionEventCompat.ACTION_MASK);
            p.setAntiAlias(true);
            p.setColor(this.color | (-16777216));
            p.setStrokeCap(Paint.Cap.BUTT);
            p.setStrokeMiter(this.miterLimit);
            boolean bFill = (this.pathFlags & 1) != 0;
            boolean bStroke = (this.pathFlags & 2) != 0;
            boolean bHasTransparency = hasTransparency();
            if ((this.pathFlags & 8) != 0) {
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setStrokeCap(Paint.Cap.ROUND);
            } else {
                p.setStrokeJoin(Paint.Join.MITER);
                p.setStrokeCap(Paint.Cap.BUTT);
            }
            if (this.extraParms != null) {
                setPaintExtraParms(p, renderComps);
                if ((!bFill || getFlag((char) 4)) && (!bStroke || getFlag('\b'))) {
                    return;
                }
            }
            c.save();
            float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
            Path devPath = renderComps.path;
            devPath.rewind();
            Matrix matrix = renderComps.matrix;
            matrix.reset();
            matrix.setScale(scale, scale);
            matrix.postTranslate(renderComps.translateX, renderComps.translateY);
            this.userPath.transform(matrix, devPath);
            if (this.userClipBox != null) {
                devClipBox = this.userClipBox.getRectF();
                devClipBox.left = (devClipBox.left * scale) + renderComps.translateX;
                devClipBox.top = (devClipBox.top * scale) + renderComps.translateY;
                devClipBox.right = (devClipBox.right * scale) + renderComps.translateX;
                devClipBox.bottom = (devClipBox.bottom * scale) + renderComps.translateY;
                c.clipRect(devClipBox);
            }
            if (this.userClipPaths != null) {
                Path devClipPath = new Path();
                int numPaths = this.userClipPaths.length;
                for (int pathCount = 0; pathCount < numPaths; pathCount++) {
                    this.userClipPaths[pathCount].transform(matrix, devClipPath);
                    c.clipPath(devClipPath);
                }
            }
            try {
                Vector<RenderObj> softMaskObjs = getSoftMaskObjs();
                if (softMaskObjs != null) {
                    renderSoftMask(renderComps, devPath, devClipBox, bFill, bStroke, softMaskObjs);
                } else {
                    if (renderComps.colorMode.backColor != -1 && this.color == 16777215) {
                        p.setColor(renderComps.colorMode.backColor);
                    }
                    if (bFill) {
                        if (bHasTransparency) {
                            p.setAlpha(this.extraParms.fillOpacity);
                        }
                        p.setStyle(Paint.Style.FILL);
                        c.drawPath(devPath, p);
                    }
                    if (bStroke) {
                        float adjStrokeWidth = this.userLineWidth * scale;
                        if (adjStrokeWidth < 1.0f) {
                            adjStrokeWidth = 1.0f;
                        }
                        p.setStrokeWidth(adjStrokeWidth);
                        if (bHasTransparency) {
                            p.setAlpha(this.extraParms.strokeOpacity);
                        }
                        p.setStyle(Paint.Style.STROKE);
                        c.drawPath(devPath, p);
                    }
                }
            } catch (Error e) {
                System.err.println("Error rendering path");
            } catch (Exception e2) {
                System.err.println("Exception rendering path");
            }
            c.restore();
        }
    }

    private void renderSoftMask(RenderComps renderComps, Path devPath, RectF devClipBox, boolean bFill, boolean bStroke, Vector<RenderObj> softMaskObjs) {
        RectF devBBox = calcDevBBox(this.userBBox, renderComps);
        RectF paintBBoxF = new RectF(devBBox);
        paintBBoxF.intersect(renderComps.devClip.getRectF());
        if (devClipBox != null) {
            paintBBoxF.intersect(devClipBox);
        }
        Rect paintBBox = new Rect();
        paintBBoxF.roundOut(paintBBox);
        if (paintBBox.right > paintBBox.left && paintBBox.bottom > paintBBox.top) {
            int paintBBoxWidth = paintBBox.right - paintBBox.left;
            int paintBBoxHeight = paintBBox.bottom - paintBBox.top;
            Bitmap softMaskBitmap = Bitmap.createBitmap(paintBBoxWidth, paintBBoxHeight, Bitmap.Config.ARGB_8888);
            Canvas softMaskGraphics = new Canvas(softMaskBitmap);
            Paint softMaskPaint = new Paint();
            RenderComps softMaskRenderComps = new RenderComps(softMaskGraphics, softMaskPaint, softMaskBitmap);
            softMaskRenderComps.setParms(renderComps.scaleNumerator, renderComps.scaleDenominator, 0, 0, renderComps.devClip, renderComps.colorMode);
            softMaskGraphics.translate(-paintBBox.left, -paintBBox.top);
            int numObjs = softMaskObjs.size();
            for (int i = 0; i < numObjs; i++) {
                RenderObj ro = softMaskObjs.elementAt(i);
                if (ro instanceof ImageObj) {
                    ImageObj io = (ImageObj) ro;
                    EncImageObj encImgObj = io.encImgObj;
                    if (encImgObj != null && encImgObj.getBitmap() != null) {
                        RectF softDevBBox = calcDevBBox(io.userBBox, renderComps);
                        RectF transBBox = new RectF(0.0f, 0.0f, encImgObj.getBitmapWidth(), encImgObj.getBitmapHeight());
                        Matrix transMatrix = new Matrix();
                        transMatrix.setRectToRect(transBBox, softDevBBox, Matrix.ScaleToFit.FILL);
                        softMaskGraphics.drawBitmap(encImgObj.getBitmap(), transMatrix, softMaskPaint);
                    }
                } else if (ro instanceof PathObj) {
                    PathObj po = (PathObj) ro;
                    po.render(softMaskRenderComps);
                }
            }
            Bitmap pathBitmap = Bitmap.createBitmap(paintBBoxWidth, paintBBoxHeight, Bitmap.Config.ARGB_8888);
            Canvas pathGraphics = new Canvas(pathBitmap);
            Paint pathPaint = new Paint();
            pathGraphics.translate(-paintBBox.left, -paintBBox.top);
            pathPaint.setColor(this.color | (-16777216));
            if (!bStroke) {
                pathPaint.setStyle(Paint.Style.FILL);
            } else {
                float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
                float adjStrokeWidth = this.userLineWidth * scale;
                if (adjStrokeWidth < 1.0f) {
                    adjStrokeWidth = 1.0f;
                }
                pathPaint.setStrokeWidth(adjStrokeWidth);
                if (!bFill) {
                    pathPaint.setStyle(Paint.Style.STROKE);
                } else {
                    pathPaint.setStyle(Paint.Style.FILL_AND_STROKE);
                }
            }
            pathGraphics.drawPath(devPath, pathPaint);
            int[] softMaskLine = new int[paintBBoxWidth];
            int[] pathLine = new int[paintBBoxWidth];
            for (int i2 = 0; i2 < paintBBoxHeight; i2++) {
                softMaskBitmap.getPixels(softMaskLine, 0, paintBBoxWidth, 0, i2, paintBBoxWidth, 1);
                pathBitmap.getPixels(pathLine, 0, paintBBoxWidth, 0, i2, paintBBoxWidth, 1);
                for (int j = 0; j < paintBBoxWidth; j++) {
                    int b = softMaskLine[j] & MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                    if (b != 65280 && (pathLine[j] & (-16777216)) != 0) {
                        pathLine[j] = (pathLine[j] & ViewCompat.MEASURED_SIZE_MASK) | (b << 16);
                    }
                }
                pathBitmap.setPixels(pathLine, 0, paintBBoxWidth, 0, i2, paintBBoxWidth, 1);
            }
            renderComps.canvas.drawBitmap(pathBitmap, (Rect) null, paintBBox, renderComps.paint);
            softMaskBitmap.recycle();
            pathBitmap.recycle();
        }
    }
}
