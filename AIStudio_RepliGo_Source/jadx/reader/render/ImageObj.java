package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.support.v4.internal.view.SupportMenu;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.pdf.EncImageObj;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ImageObj extends RenderObj {
    public static final int IF_FAILEDLOAD = 1;
    public static final int IF_TILED = 2;
    public static final int IF_UPDATED = 4;
    public static final int RM_MIRHOR = 4;
    public static final int RM_MIRVERT = 3;
    public static final int RM_NONE = 0;
    public static final int RM_OTHER = 5;
    public static final int RM_ROT270 = 2;
    public static final int RM_ROT90 = 1;
    public EncImageObj encImgObj;
    public byte flags;
    public float[] transform;
    public float ulx;
    public float uly;

    public ImageObj(XYRect bboxA, float ulxA, float ulyA, EncImageObj encImgObjA, int[] transformA, XYRect clipBoxA, Path[] clipPathsA, Vector<RenderObj> softMaskObjsA) {
        super(bboxA, SupportMenu.CATEGORY_MASK, clipBoxA, clipPathsA, softMaskObjsA);
        this.transform = new float[6];
        this.ulx = ulxA;
        this.uly = ulyA;
        this.encImgObj = encImgObjA;
        this.transform[0] = transformA[0];
        this.transform[1] = transformA[1];
        this.transform[2] = -transformA[2];
        this.transform[3] = -transformA[3];
        this.transform[4] = transformA[4];
        this.transform[5] = transformA[5];
    }

    @Override // com.cerience.reader.render.RenderObj
    public int getObjSize() {
        int size = super.getObjSize() + 89 + 5000;
        if (this.encImgObj != null) {
            return size + this.encImgObj.getSize();
        }
        return size;
    }

    @Override // com.cerience.reader.render.RenderObj
    public void clearBitmaps() {
        super.clearBitmaps();
        if (this.encImgObj != null) {
            this.encImgObj.clearEncodedImage();
            this.encImgObj.setEncodedImage(null);
        }
    }

    private void setColorMatrix(Paint pA, float[] colorMatrixArrayA) {
        if (colorMatrixArrayA != null) {
            pA.setColorFilter(new ColorMatrixColorFilter(colorMatrixArrayA));
        } else {
            pA.setColorFilter(null);
        }
    }

    /* JADX WARN: Code duplicated, block: B:37:0x0125 A[Catch: Exception -> 0x0196, TRY_ENTER, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    /* JADX WARN: Code duplicated, block: B:39:0x013c A[Catch: Exception -> 0x0196, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    /* JADX WARN: Code duplicated, block: B:42:0x014a A[Catch: Exception -> 0x0196, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    /* JADX WARN: Code duplicated, block: B:45:0x0199 A[Catch: Exception -> 0x0196, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    /* JADX WARN: Code duplicated, block: B:47:0x01a3 A[Catch: Exception -> 0x0196, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    /* JADX WARN: Code duplicated, block: B:48:0x01cb A[Catch: Exception -> 0x0196, TryCatch #1 {Exception -> 0x0196, blocks: (B:10:0x005d, B:12:0x0063, B:14:0x006d, B:16:0x007f, B:17:0x00b7, B:19:0x00bd, B:25:0x00f0, B:27:0x00f6, B:29:0x00fa, B:31:0x00fe, B:33:0x0106, B:37:0x0125, B:39:0x013c, B:40:0x0141, B:42:0x014a, B:45:0x0199, B:47:0x01a3, B:48:0x01cb, B:49:0x01dc, B:51:0x01e4, B:52:0x01fc), top: B:58:0x005d }] */
    @Override // com.cerience.reader.render.RenderObj
    public void render(RenderComps renderComps) {
        ImageObj softMaskImageObj;
        Matrix matrix2;
        if (XYRect.intersects(this.userBBox, renderComps.userClip)) {
            RectF devBBox = calcDevBBox(this.userBBox, renderComps);
            RectF devClipBox = null;
            Path devClipPath = null;
            Canvas c = renderComps.canvas;
            Paint p = renderComps.paint;
            p.setXfermode(null);
            p.setPathEffect(null);
            p.setAlpha(MotionEventCompat.ACTION_MASK);
            p.setAntiAlias(true);
            if (this.extraParms != null) {
                setPaintExtraParms(p, renderComps);
                if (getFlag((char) 4)) {
                    return;
                }
            }
            c.save();
            try {
                if (this.encImgObj != null && this.encImgObj.getBitmap() != null) {
                    float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
                    if (this.userClipBox != null) {
                        devClipBox = this.userClipBox.getRectF();
                        devClipBox.left = (devClipBox.left * scale) + renderComps.translateX;
                        devClipBox.top = (devClipBox.top * scale) + renderComps.translateY;
                        devClipBox.right = (devClipBox.right * scale) + renderComps.translateX;
                        devClipBox.bottom = (devClipBox.bottom * scale) + renderComps.translateY;
                    }
                    if (this.userClipPaths != null) {
                        Matrix matrix = new Matrix();
                        matrix.setScale(scale, scale);
                        matrix.postTranslate(renderComps.translateX, renderComps.translateY);
                        Path devClipPath2 = new Path();
                        try {
                            int numPaths = this.userClipPaths.length;
                            for (int pathCount = 0; pathCount < numPaths; pathCount++) {
                                this.userClipPaths[pathCount].transform(matrix, devClipPath2);
                                c.clipPath(devClipPath2);
                            }
                            devClipPath = devClipPath2;
                            softMaskImageObj = getSoftMaskImageObj();
                            if (softMaskImageObj == null && softMaskImageObj.encImgObj != null && softMaskImageObj.encImgObj != null && softMaskImageObj.encImgObj.getBitmap() != null) {
                                renderSoftMask(renderComps, devBBox, devClipBox, devClipPath, softMaskImageObj);
                            } else {
                                matrix2 = new Matrix();
                                calcMatrix(this.encImgObj, devBBox, this.transform, renderComps, matrix2);
                                if (devClipBox != null) {
                                    c.clipRect(devClipBox);
                                }
                                if ((this.flags & 2) == 2) {
                                    Bitmap scaledBitmap = Bitmap.createBitmap(this.encImgObj.getBitmap(), 0, 0, this.encImgObj.getBitmapWidth(), this.encImgObj.getBitmapHeight(), matrix2, true);
                                    BitmapShader shader = new BitmapShader(scaledBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                                    p.setStyle(Paint.Style.FILL);
                                    p.setShader(shader);
                                    c.drawRect(devBBox, p);
                                    p.setShader(null);
                                    scaledBitmap.recycle();
                                } else if (this.encImgObj.getColorMatrixArray() != null) {
                                    setColorMatrix(p, this.encImgObj.getColorMatrixArray());
                                    c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                                    setColorMatrix(p, null);
                                } else {
                                    c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                                }
                            }
                        } catch (Exception e) {
                        }
                    } else {
                        softMaskImageObj = getSoftMaskImageObj();
                        if (softMaskImageObj == null) {
                            matrix2 = new Matrix();
                            calcMatrix(this.encImgObj, devBBox, this.transform, renderComps, matrix2);
                            if (devClipBox != null) {
                                c.clipRect(devClipBox);
                            }
                            if ((this.flags & 2) == 2) {
                                Bitmap scaledBitmap2 = Bitmap.createBitmap(this.encImgObj.getBitmap(), 0, 0, this.encImgObj.getBitmapWidth(), this.encImgObj.getBitmapHeight(), matrix2, true);
                                BitmapShader shader2 = new BitmapShader(scaledBitmap2, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                                p.setStyle(Paint.Style.FILL);
                                p.setShader(shader2);
                                c.drawRect(devBBox, p);
                                p.setShader(null);
                                scaledBitmap2.recycle();
                            } else if (this.encImgObj.getColorMatrixArray() != null) {
                                setColorMatrix(p, this.encImgObj.getColorMatrixArray());
                                c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                                setColorMatrix(p, null);
                            } else {
                                c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                            }
                        } else {
                            matrix2 = new Matrix();
                            calcMatrix(this.encImgObj, devBBox, this.transform, renderComps, matrix2);
                            if (devClipBox != null) {
                                c.clipRect(devClipBox);
                            }
                            if ((this.flags & 2) == 2) {
                                Bitmap scaledBitmap3 = Bitmap.createBitmap(this.encImgObj.getBitmap(), 0, 0, this.encImgObj.getBitmapWidth(), this.encImgObj.getBitmapHeight(), matrix2, true);
                                BitmapShader shader3 = new BitmapShader(scaledBitmap3, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                                p.setStyle(Paint.Style.FILL);
                                p.setShader(shader3);
                                c.drawRect(devBBox, p);
                                p.setShader(null);
                                scaledBitmap3.recycle();
                            } else if (this.encImgObj.getColorMatrixArray() != null) {
                                setColorMatrix(p, this.encImgObj.getColorMatrixArray());
                                c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                                setColorMatrix(p, null);
                            } else {
                                c.drawBitmap(this.encImgObj.getBitmap(), matrix2, p);
                            }
                        }
                    }
                } else if ((this.flags & 1) == 0) {
                    p.setColor(ColorMode.NIGHT_FORE_COLOR);
                    p.setStyle(Paint.Style.FILL);
                    c.drawRect(devBBox, p);
                } else {
                    p.setColor(-1);
                    p.setStyle(Paint.Style.FILL);
                    c.drawRect(devBBox, p);
                    p.setColor(-7829368);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(1.0f);
                    c.drawRect(devBBox, p);
                    p.setColor(SupportMenu.CATEGORY_MASK);
                    c.drawLine(devBBox.left + 1.0f, devBBox.top + 1.0f, devBBox.right - 1.0f, devBBox.bottom - 1.0f, p);
                    c.drawLine(devBBox.left + 1.0f, devBBox.bottom - 1.0f, devBBox.right - 1.0f, devBBox.top + 1.0f, p);
                }
            } catch (Exception e2) {
            }
            c.restore();
        }
    }

    private void renderSoftMask(RenderComps renderComps, RectF devBBox, RectF devClipBox, Path devClipPath, ImageObj softMaskImageObj) {
        EncImageObj softEncImgObj = softMaskImageObj.encImgObj;
        Matrix imageMatrix = new Matrix();
        calcMatrix(this.encImgObj, devBBox, this.transform, renderComps, imageMatrix);
        Matrix softMatrix = new Matrix();
        calcMatrix(softEncImgObj, devBBox, this.transform, renderComps, softMatrix);
        RectF paintBBoxF = new RectF(devBBox);
        paintBBoxF.intersect(renderComps.devClip.getRectF());
        boolean bPaint = true;
        if (devClipBox != null) {
            bPaint = paintBBoxF.intersect(devClipBox);
        }
        if (bPaint) {
            Rect paintBBox = new Rect();
            paintBBoxF.roundOut(paintBBox);
            if (paintBBox.right > paintBBox.left && paintBBox.bottom > paintBBox.top) {
                int paintBBoxWidth = paintBBox.right - paintBBox.left;
                int paintBBoxHeight = paintBBox.bottom - paintBBox.top;
                int stripHeight = Math.min(8, paintBBoxHeight);
                int bitmapHeight = stripHeight;
                Bitmap softMaskBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                Canvas softMaskCanvas = new Canvas(softMaskBitmap);
                softMaskCanvas.translate(-paintBBox.left, -paintBBox.top);
                Paint softPaint = new Paint();
                if (softMaskImageObj.encImgObj.getColorMatrixArray() != null) {
                    setColorMatrix(softPaint, softMaskImageObj.encImgObj.getColorMatrixArray());
                }
                Bitmap imageBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                Canvas imageCanvas = new Canvas(imageBitmap);
                imageCanvas.translate(-paintBBox.left, -paintBBox.top);
                Paint imagePaint = new Paint();
                if (this.encImgObj.getColorMatrixArray() != null) {
                    setColorMatrix(imagePaint, this.encImgObj.getColorMatrixArray());
                }
                int stripOffset = 0;
                Rect stripBBox = new Rect(paintBBox);
                int[] softMaskLine = new int[paintBBoxWidth];
                int[] imageLine = new int[paintBBoxWidth];
                while (stripOffset < paintBBoxHeight) {
                    stripHeight = Math.min(stripHeight, paintBBoxHeight - stripOffset);
                    stripBBox.top = paintBBox.top + stripOffset;
                    stripBBox.bottom = stripBBox.top + stripHeight;
                    if (bitmapHeight != stripHeight) {
                        bitmapHeight = stripHeight;
                        softMaskBitmap.recycle();
                        softMaskBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                        softMaskCanvas.setBitmap(softMaskBitmap);
                        imageBitmap.recycle();
                        imageBitmap = Bitmap.createBitmap(paintBBoxWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                        imageCanvas.setBitmap(imageBitmap);
                    }
                    softMaskBitmap.eraseColor(0);
                    softMaskCanvas.drawBitmap(softEncImgObj.getBitmap(), softMatrix, softPaint);
                    imageCanvas.drawBitmap(this.encImgObj.getBitmap(), imageMatrix, imagePaint);
                    for (int i = 0; i < stripHeight; i++) {
                        softMaskBitmap.getPixels(softMaskLine, 0, paintBBoxWidth, 0, i, paintBBoxWidth, 1);
                        imageBitmap.getPixels(imageLine, 0, paintBBoxWidth, 0, i, paintBBoxWidth, 1);
                        for (int j = 0; j < paintBBoxWidth; j++) {
                            int b = softMaskLine[j] & MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                            if (b != 65280) {
                                imageLine[j] = (imageLine[j] & ViewCompat.MEASURED_SIZE_MASK) | (b << 16);
                            }
                        }
                        imageBitmap.setPixels(imageLine, 0, paintBBoxWidth, 0, i, paintBBoxWidth, 1);
                        if (renderComps.f160rc != null && renderComps.f160rc.isCancelled()) {
                            break;
                        }
                    }
                    renderComps.canvas.drawBitmap(imageBitmap, (Rect) null, stripBBox, renderComps.paint);
                    softMaskCanvas.translate(0.0f, -stripHeight);
                    imageCanvas.translate(0.0f, -stripHeight);
                    stripOffset += stripHeight;
                    if (renderComps.f160rc != null && renderComps.f160rc.isCancelled()) {
                        break;
                    }
                }
                softMaskBitmap.recycle();
                imageBitmap.recycle();
            }
        }
    }

    private void calcMatrix(EncImageObj encImgObj, RectF devBBox, float[] transform, RenderComps renderComps, Matrix matrix) {
        float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
        Matrix tempMatrix = new Matrix();
        if (encImgObj.rotationMirror == 5) {
            float[] values = {((transform[0] / 100.0f) / encImgObj.getBitmapWidth()) * scale, ((transform[2] / 100.0f) / encImgObj.getBitmapHeight()) * scale, (this.ulx * scale) + renderComps.translateX, ((transform[1] / 100.0f) / encImgObj.getBitmapWidth()) * scale, ((transform[3] / 100.0f) / encImgObj.getBitmapHeight()) * scale, (this.uly * scale) + renderComps.translateY, 0.0f, 0.0f, 1.0f};
            matrix.setValues(values);
            return;
        }
        if (encImgObj.rotationMirror == 1) {
            tempMatrix.setRotate(90.0f);
        } else if (encImgObj.rotationMirror == 2) {
            tempMatrix.setRotate(270.0f);
        } else if (encImgObj.rotationMirror == 3) {
            tempMatrix.setScale(1.0f, -1.0f);
        } else if (encImgObj.rotationMirror == 4) {
            tempMatrix.setScale(-1.0f, 1.0f);
        }
        RectF transBBox = new RectF(0.0f, 0.0f, encImgObj.getBitmapWidth(), encImgObj.getBitmapHeight());
        tempMatrix.mapRect(transBBox);
        XYDimension tileSize = getTileSize();
        if (tileSize != null) {
            RectF tileBBox = new RectF(0.0f, 0.0f, tileSize.width * scale, tileSize.height * scale);
            matrix.setRectToRect(transBBox, tileBBox, Matrix.ScaleToFit.FILL);
        } else {
            matrix.setRectToRect(transBBox, devBBox, Matrix.ScaleToFit.FILL);
        }
        matrix.preConcat(tempMatrix);
    }
}
