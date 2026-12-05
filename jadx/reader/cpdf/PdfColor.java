package com.cerience.reader.cpdf;

import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.render.RenderObj;

/* JADX INFO: loaded from: classes.dex */
public class PdfColor {
    private static final int INVALID = Integer.MAX_VALUE;
    private int alpha;
    private int blue;
    private int green;
    private int red;

    PdfColor(double redA, double greenA, double blueA) {
        this.alpha = MotionEventCompat.ACTION_MASK;
        this.red = (int) ((redA * 255.0d) + 0.5d);
        this.green = (int) ((greenA * 255.0d) + 0.5d);
        this.blue = (int) ((blueA * 255.0d) + 0.5d);
    }

    PdfColor(int colorA) {
        if (colorA == 0) {
            this.alpha = Integer.MAX_VALUE;
            return;
        }
        this.alpha = (colorA >> 24) & MotionEventCompat.ACTION_MASK;
        this.red = (colorA >> 16) & MotionEventCompat.ACTION_MASK;
        this.green = (colorA >> 8) & MotionEventCompat.ACTION_MASK;
        this.blue = colorA & MotionEventCompat.ACTION_MASK;
    }

    public int intValue() {
        if (this.alpha == Integer.MAX_VALUE) {
            return 0;
        }
        return (this.alpha << 24) | (this.red << 16) | (this.green << 8) | this.blue;
    }

    boolean isValid() {
        return this.alpha != Integer.MAX_VALUE;
    }

    boolean isGrayscale() {
        return this.alpha != Integer.MAX_VALUE && this.red == this.green && this.green == this.blue;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append(PdfUtils.intToNumberStr(this.red, 10, MotionEventCompat.ACTION_MASK));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(PdfUtils.intToNumberStr(this.green, 10, MotionEventCompat.ACTION_MASK));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(PdfUtils.intToNumberStr(this.blue, 10, MotionEventCompat.ACTION_MASK));
        return sb.toString();
    }

    String toGrayString() {
        return PdfUtils.intToNumberStr(this.red, 10, MotionEventCompat.ACTION_MASK);
    }

    String toHexString() {
        StringBuffer sb = new StringBuffer();
        if (this.red < 16) {
            sb.append('0');
        }
        sb.append(Integer.toHexString(this.red).toUpperCase());
        if (this.green < 16) {
            sb.append('0');
        }
        sb.append(Integer.toHexString(this.green).toUpperCase());
        if (this.blue < 16) {
            sb.append('0');
        }
        sb.append(Integer.toHexString(this.blue).toUpperCase());
        return sb.toString();
    }

    String toPDFString() {
        StringBuffer sb = new StringBuffer();
        sb.append('[');
        sb.append(PdfUtils.intToFloatStr(this.red, 10, MotionEventCompat.ACTION_MASK));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(PdfUtils.intToFloatStr(this.green, 10, MotionEventCompat.ACTION_MASK));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(PdfUtils.intToFloatStr(this.blue, 10, MotionEventCompat.ACTION_MASK));
        sb.append(']');
        return sb.toString();
    }
}
