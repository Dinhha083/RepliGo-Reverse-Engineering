package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.render.XYRect;

/* JADX INFO: loaded from: classes.dex */
public class GfxState implements Cloneable {
    public static final int gfxBlendColor = 14;
    public static final int gfxBlendColorBurn = 7;
    public static final int gfxBlendColorDodge = 6;
    public static final int gfxBlendDarken = 4;
    public static final int gfxBlendDifference = 10;
    public static final int gfxBlendExclusion = 11;
    public static final int gfxBlendHardLight = 8;
    public static final int gfxBlendHue = 12;
    public static final int gfxBlendLighten = 5;
    public static final int gfxBlendLuminosity = 15;
    public static final int gfxBlendMultiply = 1;
    public static final int gfxBlendNormal = 0;
    public static final int gfxBlendOverlay = 3;
    public static final int gfxBlendSaturation = 13;
    public static final int gfxBlendScreen = 2;
    public static final int gfxBlendSoftLight = 9;
    private int blendMode;
    private float charSpace;
    private GfxBBox clipBBox;
    private int[] ctm;
    private float curX;
    private float curY;
    private GfxColor fillColor;
    private GfxColorSpace fillColorSpace;
    private double fillOpacity;
    private boolean fillOverprint;
    private GfxPattern fillPattern;
    private int flatness;
    private float[] float_ctm;
    private GfxFont font;
    private float fontSize;
    private GfxBlendModeInfo[] gfxBlendModeNames;
    private int hDPI;
    private float horizScaling;
    private float leading;
    private int lineCap;
    private float[] lineDash;
    private float lineDashStart;
    private int lineJoin;
    private float lineWidth;
    private float lineX;
    private float lineY;
    private float miterLimit;
    private float[] noRotate_ctm;
    private int pageHeight;
    private int pageWidth;
    private GfxPath path;
    private int px1;
    private int px2;
    private int py1;
    private int py2;
    private int render;
    private float rise;
    int rotate;
    private GfxState saved;
    private boolean strokeAdjust;
    private GfxColor strokeColor;
    private GfxColorSpace strokeColorSpace;
    private double strokeOpacity;
    private boolean strokeOverprint;
    private GfxPattern strokePattern;
    private float[] textMat;
    Function[] transfer;
    private int vDPI;
    private float wordSpace;

    private static class GfxBlendModeInfo {
        int mode;
        String name;

        GfxBlendModeInfo(String nameA, int modeA) {
            this.name = nameA;
            this.mode = modeA;
        }
    }

    GfxState() {
        this.gfxBlendModeNames = new GfxBlendModeInfo[]{new GfxBlendModeInfo("/Normal", 0), new GfxBlendModeInfo("/Compatible", 0), new GfxBlendModeInfo("/Multiply", 1), new GfxBlendModeInfo("/Screen", 2), new GfxBlendModeInfo("/Overlay", 3), new GfxBlendModeInfo("/Darken", 4), new GfxBlendModeInfo("/Lighten", 5), new GfxBlendModeInfo("/ColorDodge", 6), new GfxBlendModeInfo("/ColorBurn", 7), new GfxBlendModeInfo("/HardLight", 8), new GfxBlendModeInfo("/SoftLight", 9), new GfxBlendModeInfo("/Difference", 10), new GfxBlendModeInfo("/Exclusion", 11), new GfxBlendModeInfo("/Hue", 12), new GfxBlendModeInfo("/Saturation", 13), new GfxBlendModeInfo("/Color", 14), new GfxBlendModeInfo("/Luminosity", 15)};
        this.ctm = new int[6];
        this.float_ctm = new float[6];
        this.noRotate_ctm = new float[6];
        this.transfer = new Function[4];
        this.textMat = new float[6];
    }

    GfxState(int hDPIA, int vDPIA, PDFRectangle pageBox, int rotateA, boolean upsideDown) {
        this.gfxBlendModeNames = new GfxBlendModeInfo[]{new GfxBlendModeInfo("/Normal", 0), new GfxBlendModeInfo("/Compatible", 0), new GfxBlendModeInfo("/Multiply", 1), new GfxBlendModeInfo("/Screen", 2), new GfxBlendModeInfo("/Overlay", 3), new GfxBlendModeInfo("/Darken", 4), new GfxBlendModeInfo("/Lighten", 5), new GfxBlendModeInfo("/ColorDodge", 6), new GfxBlendModeInfo("/ColorBurn", 7), new GfxBlendModeInfo("/HardLight", 8), new GfxBlendModeInfo("/SoftLight", 9), new GfxBlendModeInfo("/Difference", 10), new GfxBlendModeInfo("/Exclusion", 11), new GfxBlendModeInfo("/Hue", 12), new GfxBlendModeInfo("/Saturation", 13), new GfxBlendModeInfo("/Color", 14), new GfxBlendModeInfo("/Luminosity", 15)};
        this.ctm = new int[6];
        this.float_ctm = new float[6];
        this.noRotate_ctm = new float[6];
        this.transfer = new Function[4];
        this.textMat = new float[6];
        this.hDPI = hDPIA;
        this.vDPI = vDPIA;
        this.rotate = rotateA;
        this.px1 = pageBox.f149x1;
        this.py1 = pageBox.f151y1;
        this.px2 = pageBox.f150x2;
        this.py2 = pageBox.f152y2;
        float kx = this.hDPI / 72.0f;
        float ky = this.vDPI / 72.0f;
        if (this.rotate == 90) {
            this.float_ctm[0] = 0.0f;
            this.float_ctm[1] = upsideDown ? ky : -ky;
            this.float_ctm[2] = kx;
            this.float_ctm[3] = 0.0f;
            this.float_ctm[4] = ((-kx) * this.py1) / 100.0f;
            this.float_ctm[5] = ((upsideDown ? -this.px1 : this.px2) * ky) / 100.0f;
            this.pageWidth = (int) (((double) ((this.py2 - this.py1) * kx)) + 0.5d);
            this.pageHeight = (int) (((double) ((this.px2 - this.px1) * ky)) + 0.5d);
        } else if (this.rotate == 180) {
            this.float_ctm[0] = -kx;
            this.float_ctm[1] = 0.0f;
            this.float_ctm[2] = 0.0f;
            this.float_ctm[3] = upsideDown ? ky : -ky;
            this.float_ctm[4] = (this.px2 * kx) / 100.0f;
            this.float_ctm[5] = ((upsideDown ? -this.py1 : this.py2) * ky) / 100.0f;
            this.pageWidth = (int) (((double) ((this.px2 - this.px1) * kx)) + 0.5d);
            this.pageHeight = (int) (((double) ((this.py2 - this.py1) * ky)) + 0.5d);
        } else if (this.rotate == 270) {
            this.float_ctm[0] = 0.0f;
            this.float_ctm[1] = upsideDown ? -ky : ky;
            this.float_ctm[2] = -kx;
            this.float_ctm[3] = 0.0f;
            this.float_ctm[4] = (this.py2 * kx) / 100.0f;
            this.float_ctm[5] = ((upsideDown ? this.px2 : -this.px1) * ky) / 100.0f;
            this.pageWidth = (int) (((double) ((this.py2 - this.py1) * kx)) + 0.5d);
            this.pageHeight = (int) (((double) ((this.px2 - this.px1) * ky)) + 0.5d);
        } else {
            this.float_ctm[0] = kx;
            this.float_ctm[1] = 0.0f;
            this.float_ctm[2] = 0.0f;
            this.float_ctm[3] = upsideDown ? -ky : ky;
            this.float_ctm[4] = ((-kx) * this.px1) / 100.0f;
            this.float_ctm[5] = ((upsideDown ? this.py2 : -this.py1) * ky) / 100.0f;
            this.pageWidth = (int) (((double) ((this.px2 - this.px1) * kx)) + 0.5d);
            this.pageHeight = (int) (((double) ((this.py2 - this.py1) * ky)) + 0.5d);
        }
        this.noRotate_ctm[0] = this.float_ctm[0];
        this.noRotate_ctm[1] = this.float_ctm[1];
        this.noRotate_ctm[2] = this.float_ctm[2];
        this.noRotate_ctm[3] = this.float_ctm[3];
        this.noRotate_ctm[4] = this.float_ctm[4];
        this.noRotate_ctm[5] = this.float_ctm[5];
        if (this.float_ctm[0] >= 0.0f) {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) + 0.5d);
        } else {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[1] >= 0.0f) {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) + 0.5d);
        } else {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[2] >= 0.0f) {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) + 0.5d);
        } else {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[3] >= 0.0f) {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) + 0.5d);
        } else {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) - 0.5d);
        }
        this.ctm[4] = (int) (this.float_ctm[4] * 100.0f);
        this.ctm[5] = (int) (this.float_ctm[5] * 100.0f);
        this.fillColorSpace = new GfxDeviceGrayColorSpace();
        this.strokeColorSpace = new GfxDeviceGrayColorSpace();
        this.fillColor = new GfxColor();
        this.strokeColor = new GfxColor();
        this.fillPattern = null;
        this.strokePattern = null;
        this.blendMode = 0;
        this.fillOpacity = 1.0d;
        this.strokeOpacity = 1.0d;
        this.fillOverprint = false;
        this.strokeOverprint = false;
        Function[] functionArr = this.transfer;
        Function[] functionArr2 = this.transfer;
        Function[] functionArr3 = this.transfer;
        this.transfer[3] = null;
        functionArr3[2] = null;
        functionArr2[1] = null;
        functionArr[0] = null;
        this.lineWidth = 100.0f;
        this.lineDash = null;
        this.lineDashStart = 0.0f;
        this.flatness = 1;
        this.lineJoin = 0;
        this.lineCap = 0;
        this.miterLimit = 10.0f;
        this.strokeAdjust = false;
        this.font = null;
        this.fontSize = 0.0f;
        this.textMat[0] = 1.0f;
        this.textMat[1] = 0.0f;
        this.textMat[2] = 0.0f;
        this.textMat[3] = 1.0f;
        this.textMat[4] = 0.0f;
        this.textMat[5] = 0.0f;
        this.charSpace = 0.0f;
        this.wordSpace = 0.0f;
        this.horizScaling = 1.0f;
        this.leading = 0.0f;
        this.rise = 0.0f;
        this.render = 0;
        this.path = new GfxPath();
        this.curY = 0.0f;
        this.curX = 0.0f;
        this.lineY = 0.0f;
        this.lineX = 0.0f;
        this.clipBBox = new GfxBBox(0.0f, 0.0f, this.pageWidth / 100.0f, this.pageHeight / 100.0f);
        this.saved = null;
    }

    public Object clone() {
        GfxState state = new GfxState();
        state.hDPI = this.hDPI;
        state.vDPI = this.vDPI;
        state.ctm = (int[]) this.ctm.clone();
        state.float_ctm = (float[]) this.float_ctm.clone();
        state.noRotate_ctm = (float[]) this.noRotate_ctm.clone();
        state.px1 = this.px1;
        state.py1 = this.py1;
        state.px2 = this.px2;
        state.py2 = this.py2;
        state.pageWidth = this.pageWidth;
        state.pageHeight = this.pageHeight;
        state.rotate = this.rotate;
        state.fillColorSpace = this.fillColorSpace;
        state.strokeColorSpace = this.strokeColorSpace;
        state.fillColor = (GfxColor) this.fillColor.clone();
        state.strokeColor = (GfxColor) this.strokeColor.clone();
        if (this.fillPattern != null) {
            state.fillPattern = (GfxPattern) this.fillPattern.clone();
        }
        if (this.strokePattern != null) {
            state.strokePattern = (GfxPattern) this.strokePattern.clone();
        }
        state.blendMode = this.blendMode;
        state.fillOpacity = this.fillOpacity;
        state.strokeOpacity = this.strokeOpacity;
        state.fillOverprint = this.fillOverprint;
        state.strokeOverprint = this.strokeOverprint;
        state.transfer = new Function[this.transfer.length];
        for (int i = this.transfer.length - 1; i >= 0; i--) {
            if (this.transfer[i] != null) {
                state.transfer[i] = (Function) this.transfer[i].clone();
            }
        }
        state.lineWidth = this.lineWidth;
        if (this.lineDash != null) {
            state.lineDash = (float[]) this.lineDash.clone();
        }
        state.lineDashStart = this.lineDashStart;
        state.flatness = this.flatness;
        state.lineJoin = this.lineJoin;
        state.lineCap = this.lineCap;
        state.miterLimit = this.miterLimit;
        state.strokeAdjust = this.strokeAdjust;
        state.font = this.font;
        state.fontSize = this.fontSize;
        state.textMat = (float[]) this.textMat.clone();
        state.charSpace = this.charSpace;
        state.wordSpace = this.wordSpace;
        state.horizScaling = this.horizScaling;
        state.leading = this.leading;
        state.rise = this.rise;
        state.render = this.render;
        state.path = this.path;
        state.curX = this.curX;
        state.curY = this.curY;
        state.lineX = this.lineX;
        state.lineY = this.lineY;
        state.clipBBox = (GfxBBox) this.clipBBox.clone();
        return state;
    }

    int getHDPI() {
        return this.hDPI;
    }

    int getVDPI() {
        return this.vDPI;
    }

    int[] getCTM() {
        return this.ctm;
    }

    float[] getfloatCTM() {
        return this.float_ctm;
    }

    float[] getNoRotateCTM() {
        return this.noRotate_ctm;
    }

    int getX1() {
        return this.px1;
    }

    int getY1() {
        return this.py1;
    }

    int getX2() {
        return this.px2;
    }

    int getY2() {
        return this.py2;
    }

    int getPageWidth() {
        return this.pageWidth;
    }

    int getPageHeight() {
        return this.pageHeight;
    }

    int getRotate() {
        return this.rotate;
    }

    GfxColor getFillColor() {
        return this.fillColor;
    }

    GfxColor getStrokeColor() {
        return this.strokeColor;
    }

    int getFillGray() {
        return this.fillColorSpace.getGray(this.fillColor);
    }

    int getStrokeGray() {
        return this.strokeColorSpace.getGray(this.strokeColor);
    }

    GfxRGB getFillRGB() {
        return this.fillColorSpace.getRGB(this.fillColor);
    }

    GfxRGB getStrokeRGB() {
        return this.strokeColorSpace.getRGB(this.strokeColor);
    }

    GfxCMYK getFillCMYK() {
        return this.fillColorSpace.getCMYK(this.fillColor);
    }

    GfxCMYK getStrokeCMYK() {
        return this.strokeColorSpace.getCMYK(this.strokeColor);
    }

    GfxColorSpace getFillColorSpace() {
        return this.fillColorSpace;
    }

    GfxColorSpace getStrokeColorSpace() {
        return this.strokeColorSpace;
    }

    GfxPattern getFillPattern() {
        return this.fillPattern;
    }

    GfxPattern getStrokePattern() {
        return this.strokePattern;
    }

    int getBlendMode() {
        return this.blendMode;
    }

    double getFillOpacity() {
        return this.fillOpacity;
    }

    double getStrokeOpacity() {
        return this.strokeOpacity;
    }

    boolean getFillOverprint() {
        return this.fillOverprint;
    }

    boolean getStrokeOverprint() {
        return this.strokeOverprint;
    }

    Function[] getTransfer() {
        return this.transfer;
    }

    float getLineWidth() {
        return this.lineWidth;
    }

    float[] getLineDash() {
        return this.lineDash;
    }

    float getLineDashStart() {
        return this.lineDashStart;
    }

    int getFlatness() {
        return this.flatness;
    }

    int getLineJoin() {
        return this.lineJoin;
    }

    int getLineCap() {
        return this.lineCap;
    }

    float getMiterLimit() {
        return this.miterLimit;
    }

    boolean getStrokeAdjust() {
        return this.strokeAdjust;
    }

    GfxFont getFont() {
        return this.font;
    }

    float getFontSize() {
        return this.fontSize;
    }

    float[] getTextMat() {
        return this.textMat;
    }

    float getCharSpace() {
        return this.charSpace;
    }

    float getWordSpace() {
        return this.wordSpace;
    }

    float getHorizScaling() {
        return this.horizScaling;
    }

    float getLeading() {
        return this.leading;
    }

    float getRise() {
        return this.rise;
    }

    int getRender() {
        return this.render;
    }

    GfxPath getPath() {
        return this.path;
    }

    void setPath(GfxPath pathA) {
        this.path = pathA;
    }

    float getCurX() {
        return this.curX;
    }

    float getCurY() {
        return this.curY;
    }

    GfxBBox getClipBBox() {
        return this.clipBBox;
    }

    GfxBBox getUserClipBBox() {
        float det = 1.0f / ((this.float_ctm[0] * this.float_ctm[3]) - (this.float_ctm[1] * this.float_ctm[2]));
        float[] ictm = {this.float_ctm[3] * det, (-this.float_ctm[1]) * det, (-this.float_ctm[2]) * det, this.float_ctm[0] * det, ((this.float_ctm[2] * this.float_ctm[5]) - (this.float_ctm[3] * this.float_ctm[4])) * det, ((this.float_ctm[1] * this.float_ctm[4]) - (this.float_ctm[0] * this.float_ctm[5])) * det};
        float xMax1 = (this.clipBBox.xMin * ictm[0]) + (this.clipBBox.yMin * ictm[2]) + ictm[4];
        float xMin1 = xMax1;
        float yMax1 = (this.clipBBox.xMin * ictm[1]) + (this.clipBBox.yMin * ictm[3]) + ictm[5];
        float yMin1 = yMax1;
        float tx = (this.clipBBox.xMin * ictm[0]) + (this.clipBBox.yMax * ictm[2]) + ictm[4];
        float ty = (this.clipBBox.xMin * ictm[1]) + (this.clipBBox.yMax * ictm[3]) + ictm[5];
        if (tx < xMin1) {
            xMin1 = tx;
        } else if (tx > xMax1) {
            xMax1 = tx;
        }
        if (ty < yMin1) {
            yMin1 = ty;
        } else if (ty > yMax1) {
            yMax1 = ty;
        }
        float tx2 = (this.clipBBox.xMax * ictm[0]) + (this.clipBBox.yMin * ictm[2]) + ictm[4];
        float ty2 = (this.clipBBox.xMax * ictm[1]) + (this.clipBBox.yMin * ictm[3]) + ictm[5];
        if (tx2 < xMin1) {
            xMin1 = tx2;
        } else if (tx2 > xMax1) {
            xMax1 = tx2;
        }
        if (ty2 < yMin1) {
            yMin1 = ty2;
        } else if (ty2 > yMax1) {
            yMax1 = ty2;
        }
        float tx3 = (this.clipBBox.xMax * ictm[0]) + (this.clipBBox.yMax * ictm[2]) + ictm[4];
        float ty3 = (this.clipBBox.xMax * ictm[1]) + (this.clipBBox.yMax * ictm[3]) + ictm[5];
        if (tx3 < xMin1) {
            xMin1 = tx3;
        } else if (tx3 > xMax1) {
            xMax1 = tx3;
        }
        if (ty3 < yMin1) {
            yMin1 = ty3;
        } else if (ty3 > yMax1) {
            yMax1 = ty3;
        }
        return new GfxBBox(xMin1, yMin1, xMax1, yMax1);
    }

    float getLineX() {
        return this.lineX;
    }

    float getLineY() {
        return this.lineY;
    }

    boolean isCurPt() {
        return this.path.isCurPt();
    }

    boolean isPath() {
        return this.path.isPath();
    }

    IPoint transform(int x1, int y1) {
        return new IPoint((((((this.ctm[0] * x1) + (this.ctm[2] * y1)) + 50) / 100) + this.ctm[4]) / 100, (((((this.ctm[1] * x1) + (this.ctm[3] * y1)) + 50) / 100) + this.ctm[5]) / 100);
    }

    IPoint transform(float x1, float y1) {
        return new IPoint((int) ((this.float_ctm[0] * x1) + (this.float_ctm[2] * y1) + this.float_ctm[4]), (int) ((this.float_ctm[1] * x1) + (this.float_ctm[3] * y1) + this.float_ctm[5]));
    }

    int transformXLocRot0(float x1) {
        return (int) ((this.float_ctm[0] * x1) + this.float_ctm[4]);
    }

    int transformYLocRot0(float y1) {
        return (int) ((this.float_ctm[3] * y1) + this.float_ctm[5]);
    }

    IPoint transformDelta(float x1, float y1) {
        return new IPoint((int) ((this.float_ctm[0] * x1) + (this.float_ctm[2] * y1)), (int) ((this.float_ctm[1] * x1) + (this.float_ctm[3] * y1)));
    }

    FPoint textTransform(float x1, float y1) {
        return new FPoint((this.textMat[0] * x1) + (this.textMat[2] * y1) + this.textMat[4], (this.textMat[1] * x1) + (this.textMat[3] * y1) + this.textMat[5]);
    }

    IPoint textTransformDelta(int x1, int y1) {
        return new IPoint((int) ((this.textMat[0] * x1) + (this.textMat[2] * y1)), (int) ((this.textMat[1] * x1) + (this.textMat[3] * y1)));
    }

    FPoint textTransformDelta(float x1, float y1) {
        return new FPoint((this.textMat[0] * x1) + (this.textMat[2] * y1), (this.textMat[1] * x1) + (this.textMat[3] * y1));
    }

    float textTransformDeltaX(float x1) {
        return this.textMat[0] * x1;
    }

    float textTransformDeltaY(float y1) {
        return this.textMat[3] * y1;
    }

    int transformWidth(int w) {
        double x = ((double) (this.ctm[0] + this.ctm[2])) / 100.0d;
        double y = ((double) (this.ctm[1] + this.ctm[3])) / 100.0d;
        return (int) (((((double) w) * Math.sqrt(0.5d * ((x * x) + (y * y)))) + 50.0d) / 100.0d);
    }

    float transformWidth(float w) {
        float x = (this.ctm[0] + this.ctm[2]) / 100.0f;
        float y = (this.ctm[1] + this.ctm[3]) / 100.0f;
        return (float) (((((double) w) * Math.sqrt(0.5d * ((double) ((x * x) + (y * y))))) + 50.0d) / 100.0d);
    }

    float getTransformedLineWidth() {
        return transformWidth(this.lineWidth);
    }

    int getTransformedFontSize() {
        float x1 = this.textMat[2] * this.fontSize;
        float y1 = this.textMat[3] * this.fontSize;
        float x2 = (this.float_ctm[0] * x1) + (this.float_ctm[2] * y1);
        float y2 = (this.float_ctm[1] * x1) + (this.float_ctm[3] * y1);
        return (int) Math.sqrt((x2 * x2) + (y2 * y2));
    }

    int[] getFontTransMat() {
        int[] m = {(int) (((this.textMat[0] * this.float_ctm[0]) + (this.textMat[1] * this.float_ctm[2])) * this.fontSize), (int) (((this.textMat[0] * this.float_ctm[1]) + (this.textMat[1] * this.float_ctm[3])) * this.fontSize), (int) (((this.textMat[2] * this.float_ctm[0]) + (this.textMat[3] * this.float_ctm[2])) * this.fontSize), (int) (((this.textMat[2] * this.float_ctm[1]) + (this.textMat[3] * this.float_ctm[3])) * this.fontSize)};
        m[0] = (int) (m[0] * this.horizScaling);
        m[1] = (int) (m[1] * this.horizScaling);
        return m;
    }

    void setCTM(float a, float b, float c, float d, float e, float f) {
        this.float_ctm[0] = a;
        this.float_ctm[1] = b;
        this.float_ctm[2] = c;
        this.float_ctm[3] = d;
        this.float_ctm[4] = e;
        this.float_ctm[5] = f;
        for (int i = 0; i < 6; i++) {
            if (this.float_ctm[i] > 1.0E10d) {
                this.float_ctm[i] = 1.0E10f;
            } else if (this.float_ctm[i] < -1.0E10d) {
                this.float_ctm[i] = -1.0E10f;
            }
        }
        if (this.float_ctm[0] >= 0.0f) {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) + 0.5d);
        } else {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[1] >= 0.0f) {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) + 0.5d);
        } else {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[2] >= 0.0f) {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) + 0.5d);
        } else {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[3] >= 0.0f) {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) + 0.5d);
        } else {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) - 0.5d);
        }
        this.ctm[4] = (int) (this.float_ctm[4] * 100.0f);
        this.ctm[5] = (int) (this.float_ctm[5] * 100.0f);
    }

    void concatCTM(float a, float b, float c, float d, float e, float f) {
        float a1 = this.float_ctm[0];
        float b1 = this.float_ctm[1];
        float c1 = this.float_ctm[2];
        float d1 = this.float_ctm[3];
        this.float_ctm[0] = (a * a1) + (b * c1);
        this.float_ctm[1] = (a * b1) + (b * d1);
        this.float_ctm[2] = (c * a1) + (d * c1);
        this.float_ctm[3] = (c * b1) + (d * d1);
        this.float_ctm[4] = (e * a1) + (f * c1) + this.float_ctm[4];
        this.float_ctm[5] = (e * b1) + (f * d1) + this.float_ctm[5];
        for (int i = 0; i < 6; i++) {
            if (this.float_ctm[i] > 1.0E10d) {
                this.float_ctm[i] = 1.0E10f;
            } else if (this.float_ctm[i] < -1.0E10d) {
                this.float_ctm[i] = -1.0E10f;
            }
        }
        if (this.float_ctm[0] >= 0.0f) {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) + 0.5d);
        } else {
            this.ctm[0] = (int) (((double) (this.float_ctm[0] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[1] >= 0.0f) {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) + 0.5d);
        } else {
            this.ctm[1] = (int) (((double) (this.float_ctm[1] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[2] >= 0.0f) {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) + 0.5d);
        } else {
            this.ctm[2] = (int) (((double) (this.float_ctm[2] * 100.0f)) - 0.5d);
        }
        if (this.float_ctm[3] >= 0.0f) {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) + 0.5d);
        } else {
            this.ctm[3] = (int) (((double) (this.float_ctm[3] * 100.0f)) - 0.5d);
        }
        this.ctm[4] = (int) (this.float_ctm[4] * 100.0f);
        this.ctm[5] = (int) (this.float_ctm[5] * 100.0f);
    }

    void shiftCTM(float tx, float ty) {
        float[] fArr = this.float_ctm;
        fArr[4] = fArr[4] + tx;
        float[] fArr2 = this.float_ctm;
        fArr2[5] = fArr2[5] + ty;
        this.ctm[4] = (int) (this.float_ctm[4] * 100.0f);
        this.ctm[5] = (int) (this.float_ctm[5] * 100.0f);
        this.clipBBox.xMin += tx;
        this.clipBBox.yMin += ty;
        this.clipBBox.xMax += tx;
        this.clipBBox.yMax += ty;
    }

    void setFillColorSpace(GfxColorSpace colorSpace) {
        this.fillColorSpace = colorSpace;
    }

    void setStrokeColorSpace(GfxColorSpace colorSpace) {
        this.strokeColorSpace = colorSpace;
    }

    void setFillColor(GfxColor color) {
        this.fillColor.set(color);
    }

    void setStrokeColor(GfxColor color) {
        this.strokeColor.set(color);
    }

    void setFillPattern(GfxPattern pattern) {
        this.fillPattern = pattern;
    }

    void setStrokePattern(GfxPattern pattern) {
        this.strokePattern = pattern;
    }

    void setBlendMode(int mode) {
        this.blendMode = mode;
    }

    void setFillOpacity(double opac) {
        this.fillOpacity = opac;
    }

    void setStrokeOpacity(double opac) {
        this.strokeOpacity = opac;
    }

    void setFillOverprint(boolean op) {
        this.fillOverprint = op;
    }

    void setStrokeOverprint(boolean op) {
        this.strokeOverprint = op;
    }

    void setTransfer(Function[] funcs) {
        for (int i = 0; i < 4; i++) {
            this.transfer[i] = funcs[i];
        }
    }

    void setLineWidth(float width) {
        this.lineWidth = width;
    }

    void setLineDash(float[] dash, float start) {
        this.lineDash = dash;
        this.lineDashStart = start;
    }

    void setFlatness(int flatnessA) {
        this.flatness = flatnessA;
    }

    void setLineJoin(int lineJoinA) {
        this.lineJoin = lineJoinA;
    }

    void setLineCap(int lineCapA) {
        this.lineCap = lineCapA;
    }

    void setMiterLimit(float miterLimitA) {
        this.miterLimit = miterLimitA;
    }

    void setStrokeAdjust(boolean sa) {
        this.strokeAdjust = sa;
    }

    void setFont(GfxFont fontA, float fontSizeA) {
        this.font = fontA;
        this.fontSize = fontSizeA;
    }

    void setTextMat(float a, float b, float c, float d, float e, float f) {
        this.textMat[0] = a;
        this.textMat[1] = b;
        this.textMat[2] = c;
        this.textMat[3] = d;
        this.textMat[4] = e;
        this.textMat[5] = f;
    }

    void setCharSpace(float space) {
        this.charSpace = space;
    }

    void setWordSpace(float space) {
        this.wordSpace = space;
    }

    void setHorizScaling(float scale) {
        this.horizScaling = 0.01f * scale;
    }

    void setLeading(float leadingA) {
        this.leading = leadingA;
    }

    void setRise(float riseA) {
        this.rise = riseA;
    }

    void setRender(int renderA) {
        this.render = renderA;
    }

    void moveTo(float x, float y) {
        GfxPath gfxPath = this.path;
        this.curX = x;
        this.curY = y;
        gfxPath.moveTo(x, y);
    }

    void lineTo(float x, float y) {
        GfxPath gfxPath = this.path;
        this.curX = x;
        this.curY = y;
        gfxPath.lineTo(x, y);
    }

    void curveTo(float x1, float y1, float x2, float y2, float x3, float y3) {
        GfxPath gfxPath = this.path;
        this.curX = x3;
        this.curY = y3;
        gfxPath.curveTo(x1, y1, x2, y2, x3, y3);
    }

    void closePath() {
        this.path.close();
        this.curX = this.path.getLastX();
        this.curY = this.path.getLastY();
    }

    void clearPath() {
        this.path.clear();
    }

    void clip() {
        closePath();
        XYRect bbox = this.path.getBBox(this.float_ctm, 0.0f);
        int minPtX = bbox.f166x;
        int minPtY = bbox.f167y;
        int maxPtX = bbox.f166x + bbox.width;
        int maxPtY = bbox.f167y + bbox.height;
        if (minPtX > this.clipBBox.xMin) {
            this.clipBBox.xMin = minPtX;
        }
        if (minPtY > this.clipBBox.yMin) {
            this.clipBBox.yMin = minPtY;
        }
        if (maxPtX < this.clipBBox.xMax) {
            this.clipBBox.xMax = maxPtX;
        }
        if (maxPtY < this.clipBBox.yMax) {
            this.clipBBox.yMax = maxPtY;
        }
    }

    void clipToStrokePath() {
        int minPtX;
        int maxPtX;
        int minPtY;
        int maxPtY;
        XYRect bbox = this.path.getBBox(this.float_ctm, 0.0f);
        int minPtX2 = bbox.f166x;
        int minPtY2 = bbox.f167y;
        int maxPtX2 = bbox.f166x + bbox.width;
        int maxPtY2 = bbox.f167y + bbox.height;
        int t0 = Math.abs(this.ctm[0]);
        int t1 = Math.abs(this.ctm[2]);
        if (t0 > t1) {
            minPtX = minPtX2 - ((int) ((this.lineWidth * t0) / 2.0f));
            maxPtX = maxPtX2 + ((int) ((this.lineWidth * t0) / 2.0f));
        } else {
            minPtX = minPtX2 - ((int) ((this.lineWidth * t1) / 2.0f));
            maxPtX = maxPtX2 + ((int) ((this.lineWidth * t1) / 2.0f));
        }
        int t2 = Math.abs(this.ctm[0]);
        int t3 = Math.abs(this.ctm[3]);
        if (t2 > t3) {
            minPtY = minPtY2 - ((int) ((this.lineWidth * t2) / 2.0f));
            maxPtY = maxPtY2 + ((int) ((this.lineWidth * t2) / 2.0f));
        } else {
            minPtY = minPtY2 - ((int) ((this.lineWidth * t3) / 2.0f));
            maxPtY = maxPtY2 + ((int) ((this.lineWidth * t3) / 2.0f));
        }
        if (minPtX > this.clipBBox.xMin) {
            this.clipBBox.xMin = minPtX;
        }
        if (minPtY > this.clipBBox.yMin) {
            this.clipBBox.yMin = minPtY;
        }
        if (maxPtX < this.clipBBox.xMax) {
            this.clipBBox.xMax = maxPtX;
        }
        if (maxPtY < this.clipBBox.yMax) {
            this.clipBBox.yMax = maxPtY;
        }
    }

    void textSetPos(float tx, float ty) {
        this.lineX = tx;
        this.lineY = ty;
    }

    void textMoveTo(float tx, float ty) {
        this.lineX = tx;
        this.lineY = ty;
        FPoint pt = textTransform(tx, ty);
        this.curX = pt.f52x;
        this.curY = pt.f53y;
    }

    void textShift(float tx, float ty) {
        FPoint d = textTransformDelta(tx, ty);
        this.curX += d.f52x;
        this.curY += d.f53y;
    }

    void shift(float dx, float dy) {
        this.curX += dx;
        this.curY += dy;
    }

    GfxState save() {
        GfxState newState = (GfxState) clone();
        newState.saved = this;
        return newState;
    }

    GfxState restore() {
        if (this.saved != null) {
            GfxState oldState = this.saved;
            oldState.path = this.path;
            oldState.curX = this.curX;
            oldState.curY = this.curY;
            oldState.lineX = this.lineX;
            oldState.lineY = this.lineY;
            return oldState;
        }
        return this;
    }

    boolean hasSaves() {
        return this.saved != null;
    }

    Integer parseBlendMode(Object obj) {
        if ((obj instanceof String) && ((String) obj).startsWith(Account.DIR_ROOT)) {
            for (int i = 0; i < this.gfxBlendModeNames.length; i++) {
                if (((String) obj) == this.gfxBlendModeNames[i].name) {
                    return new Integer(this.gfxBlendModeNames[i].mode);
                }
            }
            return null;
        }
        if (!(obj instanceof PDFArray)) {
            return null;
        }
        for (int i2 = 0; i2 < ((PDFArray) obj).getLength(); i2++) {
            Object obj2 = ((PDFArray) obj).get(i2);
            if (!(obj2 instanceof String) || !((String) obj2).startsWith(Account.DIR_ROOT)) {
                return null;
            }
            for (int j = 0; j < this.gfxBlendModeNames.length; j++) {
                if (((String) obj2) == this.gfxBlendModeNames[j].name) {
                    return new Integer(this.gfxBlendModeNames[j].mode);
                }
            }
        }
        return new Integer(0);
    }
}
