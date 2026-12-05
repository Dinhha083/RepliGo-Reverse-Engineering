package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PageBitmapObj {
    private ColorMode colorMode = new ColorMode();
    private boolean finished;
    private int height;
    private int pageNum;
    private RenderComps renderComps;
    private int scale;
    private int width;

    public void adjustBitmapSize(int pageNumA, int maxPageBitmapSize, int pageWidthA, int pageHeightA, ColorMode colorModeA) {
        this.pageNum = pageNumA;
        boolean bRetry = true;
        int retryCount = 0;
        int maxImageSize = maxPageBitmapSize;
        while (bRetry && retryCount < 5) {
            bRetry = false;
            try {
                int[] scaling = calculateScaling(pageWidthA, pageHeightA, maxImageSize);
                this.scale = scaling[0];
                int scaledWidth = scaling[1];
                int scaledHeight = scaling[2];
                if (this.renderComps == null || ((this.renderComps != null && this.renderComps.bitmap == null) || scaledWidth != this.width || scaledHeight != this.height)) {
                    if (this.renderComps != null) {
                        this.renderComps.recycleObjs();
                    }
                    this.width = scaledWidth;
                    this.height = scaledHeight;
                    Bitmap pageBitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.RGB_565);
                    Canvas pageCanvas = new Canvas(pageBitmap);
                    Paint pagePaint = new Paint();
                    this.renderComps = new RenderComps(pageCanvas, pagePaint, pageBitmap);
                }
            } catch (Exception e) {
            } catch (OutOfMemoryError e2) {
                bRetry = true;
                retryCount++;
                maxImageSize = (maxImageSize * 3) / 4;
            }
        }
        this.colorMode = colorModeA;
        clearPageBitmap();
    }

    public static int[] calculateScaling(int pageWidthA, int pageHeightA, int maxImageSizeA) {
        int[] scaling = new int[3];
        int size = (pageWidthA / 100) * (pageHeightA / 100);
        scaling[0] = Math.max(1, Math.min(200, (int) (Math.sqrt(((double) maxImageSizeA) / ((double) size)) * 300.0d)));
        scaling[1] = (scaling[0] * pageWidthA) / 30000;
        scaling[2] = (scaling[0] * pageHeightA) / 30000;
        return scaling;
    }

    public void clearPageBitmap() {
        if (this.renderComps != null && this.renderComps.canvas != null) {
            this.renderComps.canvas.drawColor(this.colorMode.backColor);
        }
    }

    public Bitmap getPageBitmap() {
        if (this.renderComps != null) {
            return this.renderComps.bitmap;
        }
        return null;
    }

    public int getPageNum() {
        return this.pageNum;
    }

    public void render(PageBitmapObj pageBitmapObjA) {
        this.renderComps.canvas.save();
        this.renderComps.paint.setFilterBitmap(true);
        this.renderComps.paint.setAntiAlias(true);
        Bitmap srcBitmap = pageBitmapObjA.getPageBitmap();
        RectF srcRect = new RectF(0.0f, 0.0f, srcBitmap.getWidth(), srcBitmap.getHeight());
        RectF dstRect = new RectF(0.0f, 0.0f, this.width, this.height);
        Matrix matrix = new Matrix();
        matrix.setRectToRect(srcRect, dstRect, Matrix.ScaleToFit.FILL);
        this.renderComps.canvas.drawBitmap(srcBitmap, matrix, this.renderComps.paint);
        this.renderComps.canvas.restore();
    }

    public void render(Vector<RenderObj> objsA) {
        try {
            XYRect clipRect = new XYRect(0, 0, this.renderComps.bitmap.getWidth(), this.renderComps.bitmap.getHeight());
            this.renderComps.setParms(clipRect.width, (clipRect.width * 300) / this.scale, 0, 0, clipRect, this.colorMode);
            int numObjs = objsA.size();
            for (int i = 0; i < numObjs; i++) {
                RenderObj ro = objsA.elementAt(i);
                ro.render(this.renderComps);
            }
        } catch (Exception e) {
        }
    }

    public void render(Vector<RenderObj> objsA, int firstObj, int lastObj, boolean bDumpAll, PDFObserver pdfObserver) {
        try {
            XYRect clipRect = new XYRect(0, 0, this.renderComps.bitmap.getWidth(), this.renderComps.bitmap.getHeight());
            this.renderComps.setParms(clipRect.width, (clipRect.width * 300) / this.scale, 0, 0, clipRect, this.colorMode);
            for (int i = firstObj; i <= lastObj; i++) {
                RenderObj ro = objsA.elementAt(i);
                if (!(ro instanceof ImageObj)) {
                    ro.render(this.renderComps);
                    if (bDumpAll) {
                        ro.clearBitmaps();
                    }
                } else {
                    ImageObj imageObj = (ImageObj) ro;
                    if (imageObj.encImgObj != null) {
                        if (imageObj.encImgObj.getBitmap() == null && bDumpAll) {
                            try {
                                EncodedImage encImg = imageObj.encImgObj.makeEncodedImage(pdfObserver, imageObj.userBBox.width, imageObj.userBBox.height, 1, 1, 0, 0);
                                imageObj.encImgObj.setEncodedImage(encImg);
                                if (encImg == null) {
                                    imageObj.flags = (byte) (imageObj.flags | 1);
                                }
                            } catch (Exception e) {
                            }
                        }
                        if (imageObj.encImgObj.getBitmap() != null) {
                            ro.render(this.renderComps);
                            if (bDumpAll) {
                                ro.clearBitmaps();
                            }
                        }
                    }
                }
            }
        } catch (Exception e2) {
        }
    }

    public ColorMode getColorMode() {
        return this.colorMode;
    }

    public void setColorMode(ColorMode colorModeA) {
        this.colorMode = colorModeA;
    }

    public RenderComps getRenderComps() {
        return this.renderComps;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getScale() {
        return this.scale;
    }

    public boolean isFinished() {
        return this.finished;
    }

    public void setFinished(boolean finishedA) {
        this.finished = finishedA;
    }
}
