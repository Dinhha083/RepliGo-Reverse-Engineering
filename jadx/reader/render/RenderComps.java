package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;

/* JADX INFO: loaded from: classes.dex */
public class RenderComps {
    public static final int NO_CLIP = 10000;
    public Bitmap bitmap;
    public Canvas canvas;
    public ColorMode colorMode;
    public XYRect devClip;
    public Matrix matrix;
    public Paint paint;
    public Path path;

    /* JADX INFO: renamed from: rc */
    public RenderContext f160rc;
    public int scaleDenominator;
    public int scaleNumerator;
    public int translateX;
    public int translateY;
    public XYRect userClip;

    public RenderComps() {
    }

    public RenderComps(Canvas canvasA, Paint paintA, Bitmap bitmapA) {
        this.canvas = canvasA;
        this.paint = paintA;
        this.bitmap = bitmapA;
        this.matrix = new Matrix();
        this.path = new Path();
    }

    public RenderComps(Canvas canvasA, Paint paintA, Bitmap bitmapA, RenderContext rcA) {
        this.canvas = canvasA;
        this.paint = paintA;
        this.bitmap = bitmapA;
        this.matrix = new Matrix();
        this.path = new Path();
        this.f160rc = rcA;
    }

    public void setParms(int scaleNumeratorA, int scaleDenominatorA, int translateXA, int translateYA, XYRect devClipA, ColorMode colorModeA) {
        this.scaleNumerator = scaleNumeratorA;
        this.scaleDenominator = scaleDenominatorA;
        this.translateX = translateXA;
        this.translateY = translateYA;
        this.devClip = new XYRect(devClipA.f166x, devClipA.f167y, devClipA.width, devClipA.height);
        this.userClip = new XYRect(((devClipA.f166x - translateXA) * this.scaleDenominator) / this.scaleNumerator, ((devClipA.f167y - translateYA) * this.scaleDenominator) / this.scaleNumerator, (devClipA.width * this.scaleDenominator) / this.scaleNumerator, (devClipA.height * this.scaleDenominator) / this.scaleNumerator);
        this.colorMode = colorModeA;
    }

    public void recycleObjs() {
        if (this.bitmap != null) {
            this.bitmap.recycle();
            this.bitmap = null;
        }
        this.canvas = null;
        this.paint = null;
    }
}
