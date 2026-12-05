package com.cerience.reader.pdf;

import com.cerience.reader.render.ImageObj;
import com.cerience.reader.render.PDFObserver;

/* JADX INFO: loaded from: classes.dex */
abstract class OutputDev {
    public static int MAX_SMALL_IMAGE_COUNT = 25;
    public static int MAX_SMALL_IMAGE_SIZE = 1600;
    private float[] defCTM = new float[6];
    private float[] defICTM = new float[6];
    private int numSmallImages;
    public PDFObserver pdfObserver;
    public CpdfRender pdfRender;

    abstract boolean interpretType3Chars();

    abstract boolean upsideDown();

    abstract boolean useDrawChar();

    OutputDev() {
    }

    boolean useTilingPatternFill() {
        return false;
    }

    boolean useShadedFills() {
        return false;
    }

    boolean useDrawForm() {
        return false;
    }

    boolean needNonText() {
        return true;
    }

    int getNumSmallImages() {
        return this.numSmallImages;
    }

    void incNumSmallImages() {
        this.numSmallImages++;
    }

    boolean isSmallTransform(GfxState state) {
        int[] ctm = state.getCTM();
        return ((ctm[3] <= MAX_SMALL_IMAGE_SIZE && ctm[3] >= (-MAX_SMALL_IMAGE_SIZE)) || (ctm[0] <= MAX_SMALL_IMAGE_SIZE && ctm[0] >= (-MAX_SMALL_IMAGE_SIZE))) && ctm[1] == 0 && ctm[2] == 0;
    }

    void setDefaultCTM(float[] ctm) {
        for (int i = 0; i < 6; i++) {
            this.defCTM[i] = ctm[i];
        }
        float det = 1.0f / ((this.defCTM[0] * this.defCTM[3]) - (this.defCTM[1] * this.defCTM[2]));
        this.defICTM[0] = this.defCTM[3] * det;
        this.defICTM[1] = (-this.defCTM[1]) * det;
        this.defICTM[2] = (-this.defCTM[2]) * det;
        this.defICTM[3] = this.defCTM[0] * det;
        this.defICTM[4] = ((this.defCTM[2] * this.defCTM[5]) - (this.defCTM[3] * this.defCTM[4])) * det;
        this.defICTM[5] = ((this.defCTM[1] * this.defCTM[4]) - (this.defCTM[0] * this.defCTM[5])) * det;
    }

    boolean checkPageSlice(Page page, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, int sliceX, int sliceY, int sliceW, int sliceH, boolean printing, Catalog catalog) {
        return true;
    }

    void startPage(int pageNum, GfxState state) {
        this.numSmallImages = 0;
    }

    void endPage() {
    }

    void startSubPage() {
    }

    void endSubPage() {
    }

    void dump() {
    }

    float[] getDefCTM() {
        return this.defCTM;
    }

    float[] getDefICTM() {
        return this.defICTM;
    }

    void saveState(GfxState state) {
    }

    void restoreState(GfxState state) {
    }

    boolean fastText() {
        return false;
    }

    void updateAll(GfxState state) {
        updateLineDash(state);
        updateFlatness(state);
        updateLineJoin(state);
        updateLineCap(state);
        updateMiterLimit(state);
        updateLineWidth(state);
        updateStrokeAdjust(state);
        updateFillColorSpace(state);
        updateFillColor(state);
        updateStrokeColorSpace(state);
        updateStrokeColor(state);
        updateBlendMode(state);
        updateFillOpacity(state);
        updateStrokeOpacity(state);
        updateFillOverprint(state);
        updateStrokeOverprint(state);
        updateTransfer(state);
        updateFont(state);
    }

    void updateCTM(GfxState state, float m11, float m12, float m21, float m22, float m31, float m32) {
    }

    void updateLineDash(GfxState state) {
    }

    void updateFlatness(GfxState state) {
    }

    void updateLineJoin(GfxState state) {
    }

    void updateLineCap(GfxState state) {
    }

    void updateMiterLimit(GfxState state) {
    }

    void updateLineWidth(GfxState state) {
    }

    void updateStrokeAdjust(GfxState state) {
    }

    void updateFillColorSpace(GfxState state) {
    }

    void updateStrokeColorSpace(GfxState state) {
    }

    void updateFillColor(GfxState state) {
    }

    void updateStrokeColor(GfxState state) {
    }

    void updateBlendMode(GfxState state) {
    }

    void updateFillOpacity(GfxState state) {
    }

    void updateStrokeOpacity(GfxState state) {
    }

    void updateFillOverprint(GfxState state) {
    }

    void updateStrokeOverprint(GfxState state) {
    }

    void updateTransfer(GfxState state) {
    }

    void updateFont(GfxState state) {
    }

    void updateTextMat(GfxState state) {
    }

    void updateCharSpace(GfxState state) {
    }

    void updateRender(GfxState state) {
    }

    void updateRise(GfxState state) {
    }

    void updateWordSpace(GfxState state) {
    }

    void updateHorizScaling(GfxState state) {
    }

    void updateTextPos(GfxState state) {
    }

    void updateTextShift(GfxState state, float shift) {
    }

    void stroke(GfxState state) {
    }

    void stroke(GfxState state, GfxRGB rgb) {
    }

    void fill(GfxState state, boolean bAntiAlias) {
    }

    void eoFill(GfxState state, boolean bAntiAlias) {
    }

    void fillStroke(GfxState state, boolean bAntiAlias) {
    }

    void eoFillStroke(GfxState state, boolean bAntiAlias) {
    }

    boolean functionShadedFill(GfxState state, GfxFunctionShading shading) {
        return false;
    }

    boolean axialShadedFill(GfxState state, GfxAxialShading shading) {
        return false;
    }

    boolean radialShadedFill(GfxState state, GfxRadialShading shading) {
        return false;
    }

    void clip(GfxState state) {
    }

    void eoClip(GfxState state) {
    }

    void clipToStrokePath(GfxState state) {
    }

    void beginStringOp(GfxState state) {
    }

    void endStringOp(GfxState state) {
    }

    void beginString(GfxState state, String s) {
    }

    void endString(GfxState state) {
    }

    void drawChar(GfxState state, float x, float y, float dx, float dy, float originX, float originY, char glyph, int nBytes, char text) {
    }

    void drawCharType3(GfxState state, float x, float y, float dx, float dy, float originX, float originY, char glyph, int nBytes, char text, float[] transform) {
    }

    void drawCharFast(GfxState state, float x, float y, float dx, char text, char glyph) {
    }

    void drawString(GfxState state, String s) {
    }

    void drawStringFast(GfxState state, char[] text, char[] glyphs, float[] xPts, float yPt, int numChars) {
    }

    boolean beginType3Char(GfxState state, int x, int y, int dx, int dy, int code, int[] u, int uLen) {
        return false;
    }

    void endType3Char(GfxState state) {
    }

    void endTextObject(GfxState state) {
    }

    ImageObj drawImageMask(GfxState state, Object ref, PDFStream str, int width, int height, boolean invert, boolean inlineImg, boolean bAddToList) {
        if (inlineImg) {
            str.reset();
            int n = height * ((width + 7) / 8);
            for (int i = 0; i < n; i++) {
                str.getChar();
            }
            str.close();
            return null;
        }
        return null;
    }

    ImageObj drawImage(GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, int[] maskColors, boolean inlineImg, boolean bAddToList) {
        if (inlineImg) {
            str.reset();
            int n = height * ((((colorMap.getNumPixelComps() * width) * colorMap.getBits()) + 7) / 8);
            for (int i = 0; i < n; i++) {
                str.getChar();
            }
            str.close();
            return null;
        }
        return null;
    }

    ImageObj drawMaskedImage(GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, PDFStream maskStr, int maskWidth, int maskHeight, boolean maskInvert, boolean bAddToList) {
        ImageObj imgObj = drawImage(state, ref, str, width, height, colorMap, null, false, bAddToList);
        return imgObj;
    }

    ImageObj drawSoftMaskedImage(PDFObserver pdfObserver, GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, PDFStream maskStr, int maskWidth, int maskHeight, GfxImageColorMap maskColorMap, boolean bAddToList) {
        return null;
    }

    void type3D0(GfxState state, float wx, float wy) {
    }

    void type3D1(GfxState state, float wx, float wy, float llx, float lly, float urx, float ury) {
    }

    void drawForm(PDFRef id) {
    }

    void psXObject(PDFStream psStream, PDFStream level1Stream) {
    }

    void beginTransparencyGroup(GfxState state, float[] bbox, GfxColorSpace blendingColorSpace, boolean isolated, boolean knockout, boolean forSoftMask) {
    }

    void endTransparencyGroup(GfxState state) {
    }

    void paintTransparencyGroup(GfxState state, float[] bbox) {
    }

    void setSoftMask(GfxState state, float[] bbox, boolean alpha, Function transferFunc, GfxColor backdropColor) {
    }

    void clearSoftMask(GfxState state) {
    }

    void processLink(Link link, Catalog catalog) {
    }

    void updateProgress(int status, int progress) {
        if (this.pdfObserver != null) {
            this.pdfObserver.pdfUpdate(status, progress);
        }
    }

    boolean cancelled() {
        if (this.pdfObserver != null) {
            return this.pdfObserver.pdfCancelled();
        }
        return false;
    }
}
