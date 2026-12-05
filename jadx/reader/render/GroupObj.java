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
public class GroupObj extends RenderObj {
    public static final short PATHFLAG_FILLTYPE_EOFILL = 4;
    public static final short PATHFLAG_NONE = 0;
    public static final short PATHFLAG_STROKE_ROUNDED = 8;
    public static final short PATHFLAG_STYLE_FILL = 1;
    public static final short PATHFLAG_STYLE_STROKE = 2;
    public static final boolean SVGAVAILABLE = false;
    boolean isolated;
    boolean knockout;
    public Vector<RenderObj> objs;

    public GroupObj(XYRect bboxA, int colorA, boolean isolatedA, boolean knockoutA, XYRect clipBoxA, Path[] clipPathsA, Vector<RenderObj> softMaskObjsA) {
        super(bboxA, colorA, clipBoxA, clipPathsA, softMaskObjsA);
        this.isolated = isolatedA;
        this.knockout = knockoutA;
    }

    @Override // com.cerience.reader.render.RenderObj
    public int getObjSize() {
        int size = 0;
        if (this.objs != null) {
            int numObjs = this.objs.size();
            for (int i = 0; i < numObjs; i++) {
                RenderObj ro = this.objs.elementAt(i);
                size += ro.getObjSize();
            }
        }
        return size;
    }

    public void setObjs(Vector<RenderObj> objsA) {
        this.objs = objsA;
    }

    @Override // com.cerience.reader.render.RenderObj
    public void render(RenderComps renderComps) {
        Bitmap softMaskBitmap;
        if (XYRect.intersects(this.userBBox, renderComps.userClip)) {
            Canvas c = renderComps.canvas;
            Paint p = renderComps.paint;
            p.setXfermode(null);
            p.setAlpha(MotionEventCompat.ACTION_MASK);
            p.setAntiAlias(true);
            p.setColor(this.color | (-16777216));
            if (this.extraParms != null) {
                setPaintExtraParms(p, renderComps);
            }
            c.save();
            RectF devClipBox = null;
            float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
            Matrix matrix = renderComps.matrix;
            matrix.reset();
            matrix.setScale(scale, scale);
            matrix.postTranslate(renderComps.translateX, renderComps.translateY);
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
            if (this.objs != null) {
                try {
                    RectF paintBBoxF = calcDevBBox(this.userBBox, renderComps);
                    paintBBoxF.intersect(renderComps.devClip.getRectF());
                    if (devClipBox != null) {
                        paintBBoxF.intersect(devClipBox);
                    }
                    Rect paintBBox = new Rect();
                    paintBBoxF.roundOut(paintBBox);
                    if (paintBBox.right > paintBBox.left && paintBBox.bottom > paintBBox.top) {
                        if (renderComps.bitmap != null) {
                            boolean bCancelled = false;
                            int paintBBoxWidth = paintBBox.right - paintBBox.left;
                            int paintBBoxHeight = paintBBox.bottom - paintBBox.top;
                            int maxHeight = 250000 / paintBBoxWidth;
                            int stripHeight = Math.min(maxHeight, paintBBoxHeight);
                            int bitmapHeight = stripHeight;
                            Vector<RenderObj> softMaskObjs = getSoftMaskObjs();
                            Canvas softMaskCanvas = null;
                            Paint softMaskPaint = null;
                            RenderComps softMaskRenderComps = null;
                            if (softMaskObjs == null) {
                                softMaskBitmap = null;
                            } else {
                                softMaskBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                                softMaskCanvas = new Canvas(softMaskBitmap);
                                softMaskPaint = new Paint();
                                softMaskRenderComps = new RenderComps(softMaskCanvas, softMaskPaint, softMaskBitmap);
                                softMaskRenderComps.setParms(renderComps.scaleNumerator, renderComps.scaleDenominator, 0, 0, renderComps.devClip, renderComps.colorMode);
                                softMaskCanvas.translate(-paintBBox.left, -paintBBox.top);
                            }
                            Bitmap groupBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                            Canvas groupCanvas = new Canvas(groupBitmap);
                            Paint groupPaint = new Paint();
                            RenderContext rc = renderComps.f160rc;
                            RenderComps groupRenderComps = new RenderComps(groupCanvas, groupPaint, groupBitmap, rc);
                            groupRenderComps.setParms(renderComps.scaleNumerator, renderComps.scaleDenominator, 0, 0, renderComps.devClip, renderComps.colorMode);
                            groupCanvas.translate(-paintBBox.left, -paintBBox.top);
                            int stripOffset = 0;
                            Rect stripBBox = new Rect(paintBBox);
                            Bitmap softMaskBitmap2 = softMaskBitmap;
                            while (stripOffset < paintBBoxHeight && !bCancelled) {
                                stripHeight = Math.min(stripHeight, paintBBoxHeight - stripOffset);
                                stripBBox.top = paintBBox.top + stripOffset;
                                stripBBox.bottom = stripBBox.top + stripHeight;
                                if (bitmapHeight != stripHeight) {
                                    bitmapHeight = stripHeight;
                                    if (softMaskObjs != null) {
                                        softMaskBitmap2.recycle();
                                        softMaskBitmap2 = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                                        softMaskCanvas.setBitmap(softMaskBitmap2);
                                    }
                                    groupBitmap.recycle();
                                    groupBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                                    groupCanvas.setBitmap(groupBitmap);
                                }
                                if (this.extraParms.blendMode == 1) {
                                    groupBitmap.eraseColor(-1);
                                } else if (this.isolated || renderComps.bitmap == null) {
                                    groupBitmap.eraseColor(0);
                                } else {
                                    Matrix inverse = new Matrix();
                                    renderComps.canvas.getMatrix().invert(inverse);
                                    groupRenderComps.canvas.drawBitmap(renderComps.bitmap, inverse, null);
                                }
                                int numObjs = this.objs.size();
                                for (int i = 0; i < numObjs && !bCancelled; i++) {
                                    this.objs.elementAt(i).render(groupRenderComps);
                                    if (rc != null) {
                                        bCancelled = rc.isCancelled();
                                    }
                                }
                                if (!bCancelled) {
                                    if (softMaskObjs != null) {
                                        softMaskBitmap2.eraseColor(0);
                                        int numSoftMaskObjs = softMaskObjs.size();
                                        for (int i2 = 0; i2 < numSoftMaskObjs; i2++) {
                                            RenderObj ro = softMaskObjs.elementAt(i2);
                                            if (ro instanceof ImageObj) {
                                                ImageObj io = (ImageObj) ro;
                                                EncImageObj encImgObj = io.encImgObj;
                                                if (encImgObj != null && encImgObj.getBitmap() != null) {
                                                    RectF softDevBBox = calcDevBBox(io.userBBox, renderComps);
                                                    RectF transBBox = new RectF(0.0f, 0.0f, encImgObj.getBitmapWidth(), encImgObj.getBitmapHeight());
                                                    Matrix transMatrix = new Matrix();
                                                    transMatrix.setRectToRect(transBBox, softDevBBox, Matrix.ScaleToFit.FILL);
                                                    softMaskCanvas.drawBitmap(encImgObj.getBitmap(), transMatrix, softMaskPaint);
                                                }
                                            } else if (ro instanceof PathObj) {
                                                PathObj po = (PathObj) ro;
                                                po.render(softMaskRenderComps);
                                            }
                                        }
                                        int[] softMaskLine = new int[paintBBoxWidth];
                                        int[] groupLine = new int[paintBBoxWidth];
                                        for (int i3 = 0; i3 < stripHeight; i3++) {
                                            softMaskBitmap2.getPixels(softMaskLine, 0, paintBBoxWidth, 0, i3, paintBBoxWidth, 1);
                                            groupBitmap.getPixels(groupLine, 0, paintBBoxWidth, 0, i3, paintBBoxWidth, 1);
                                            for (int j = 0; j < paintBBoxWidth; j++) {
                                                int b = softMaskLine[j] & MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                                                if (b != 65280 && (groupLine[j] & (-16777216)) != 0) {
                                                    groupLine[j] = (groupLine[j] & ViewCompat.MEASURED_SIZE_MASK) | (b << 16);
                                                }
                                            }
                                            groupBitmap.setPixels(groupLine, 0, paintBBoxWidth, 0, i3, paintBBoxWidth, 1);
                                        }
                                    }
                                    renderComps.canvas.drawBitmap(groupBitmap, (Rect) null, stripBBox, renderComps.paint);
                                    if (softMaskCanvas != null) {
                                        softMaskCanvas.translate(0.0f, -stripHeight);
                                    }
                                    groupCanvas.translate(0.0f, -stripHeight);
                                    stripOffset += stripHeight;
                                }
                            }
                            if (softMaskBitmap2 != null) {
                                softMaskBitmap2.recycle();
                            }
                            groupBitmap.recycle();
                        } else {
                            int numObjs2 = this.objs.size();
                            for (int i4 = 0; i4 < numObjs2; i4++) {
                                RenderObj ro2 = this.objs.elementAt(i4);
                                if (this.extraParms.blendMode == 1) {
                                    ro2.setBlendMode(1);
                                    ro2.setFillOpacity(1.0d);
                                    ro2.setStrokeOpacity(1.0d);
                                } else if (this.extraParms.fillOpacity != 255) {
                                    ro2.setFillOpacity(((double) this.extraParms.fillOpacity) / 255.0d);
                                    ro2.setStrokeOpacity(((double) this.extraParms.strokeOpacity) / 255.0d);
                                }
                                ro2.render(renderComps);
                            }
                        }
                    }
                } catch (Error e) {
                    System.out.println("GroupObj: Rendering Error");
                } catch (Exception e2) {
                    System.out.println("GroupObj: Rendering Exception");
                }
            }
            c.restore();
        }
    }
}
