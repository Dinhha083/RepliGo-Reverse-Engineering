package com.cerience.reader.pdf;

import android.graphics.Bitmap;
import android.graphics.Path;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.render.EncodedImage;
import com.cerience.reader.render.GroupObj;
import com.cerience.reader.render.ImageObj;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYDimension;
import com.cerience.reader.render.XYRect;
import com.google.common.primitives.UnsignedBytes;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class RenderOutputDev extends OutputDev {
    private static final int FASTTEXT_CHARSPACE_FLAG = 4;
    private static final int FASTTEXT_CTM_FLAG = 1;
    private static final int FASTTEXT_FONT_FLAG = 2;
    private static final int FASTTEXT_HORIZSCALING_FLAG = 128;
    private static final int FASTTEXT_NONMARKINGFILL_FLAG = 256;
    private static final int FASTTEXT_NONMARKINGSTROKE_FLAG = 512;
    private static final int FASTTEXT_RENDER_FLAG = 16;
    private static final int FASTTEXT_RISE_FLAG = 32;
    private static final int FASTTEXT_TEXTMAT_FLAG = 8;
    private static final int FASTTEXT_TRUE = 0;
    private static final int FASTTEXT_WORDSPACE_FLAG = 64;
    public static final int GROUP_ANNOTATION = 1;
    public static final int GROUP_NONE = 0;
    private Vector<RenderObj> annotationObjs;
    private TextObj curTextObj;
    private int groupNum;
    private int groupType;
    private PDFRef lastFontID;
    private int lastTextA;
    private int lastTextB;
    private int lastTextBaseline;
    private int lastTextC;
    private int lastTextD;
    private TextObj lastTextObj;
    private int lastTextPosition;
    private int lastTextRenderMode;
    private Vector<RenderObj> loadingObjs;
    private int maxTextPositionX;
    private int maxTextPositionY;
    private int numberObjsRendered;
    private int numberObjsSized;
    private Vector<RenderObj> objs;
    private int objsSize;
    private int pageHeight;
    private int pageWidth;
    private RenderOutputState renderOutputState;
    private Vector<ImageObj> smallImageObjs;
    private RenderTransparencyGroup transparencyGroupStack;

    RenderOutputDev(CpdfRender pdfRenderA) {
        this.pdfRender = pdfRenderA;
    }

    public void clearObjs() {
        recycleObjs(this.objs);
        this.objs = null;
        if (this.pdfRender != null) {
            this.pdfRender.cleanImageCache(this.pdfRender.getLoadingPageNum());
        }
    }

    public Vector<RenderObj> getObjs() {
        return this.objs;
    }

    public void setObjs(Vector<RenderObj> objsA) {
        this.objs = objsA;
    }

    public int getNumObjsRendered() {
        return this.numberObjsRendered;
    }

    public int getObjsSize() {
        if (this.objs == null) {
            this.objsSize = 0;
        } else if (this.numberObjsSized != this.objs.size()) {
            this.objsSize += calcObjsSize(this.numberObjsSized, this.objs.size() - 1);
            this.numberObjsSized = this.objs.size();
        }
        return this.objsSize;
    }

    public int calcObjsSize(int firstObj, int lastObj) {
        int size = 0;
        for (int i = firstObj; i <= lastObj; i++) {
            RenderObj ro = this.objs.elementAt(i);
            size += ro.getObjSize();
        }
        return size;
    }

    public void recycleObjs(Vector<RenderObj> objsA) {
        if (objsA != null) {
            clearBitmaps(objsA);
            objsA.clear();
        }
    }

    public Vector<RenderObj> getAnnotRenderObjs() {
        return this.annotationObjs;
    }

    public void setAnnotRenderObjs(Vector<RenderObj> objs) {
        this.annotationObjs = objs;
    }

    public void clearBitmaps(Vector<RenderObj> objsA) {
        if (objsA != null) {
            Enumeration<RenderObj> en = objsA.elements();
            while (en.hasMoreElements()) {
                RenderObj ro = en.nextElement();
                ro.clearBitmaps();
            }
        }
    }

    public void close() {
        this.lastFontID = null;
        this.pdfObserver = null;
        this.pdfRender = null;
    }

    int getPageWidth() {
        return this.pageWidth;
    }

    int getPageHeight() {
        return this.pageHeight;
    }

    public int getLoadingPageNum() {
        if (this.pdfRender != null) {
            return this.pdfRender.getLoadingPageNum();
        }
        return 0;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void startPage(int pageNum, GfxState state) {
        super.startPage(pageNum, state);
        this.objs = new Vector<>(250, 250);
        setLoadingObjs(this.objs);
        this.annotationObjs = new Vector<>();
        this.curTextObj = null;
        this.lastTextPosition = 0;
        this.lastTextBaseline = 0;
        this.pageWidth = state.getPageWidth();
        this.pageHeight = state.getPageHeight();
        this.maxTextPositionX = this.pageWidth / 100;
        this.maxTextPositionY = this.pageHeight / 100;
        this.renderOutputState = new RenderOutputState();
        this.renderOutputState.clipBox = new XYRect(0, 0, this.maxTextPositionX, this.maxTextPositionY);
        this.numberObjsRendered = 0;
        this.numberObjsSized = 0;
        this.objsSize = 0;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void endPage() {
        finalizeLoadingObjs();
    }

    void startSubPage(GfxState state) {
        this.objs = new Vector<>(5, 5);
        setLoadingObjs(this.objs);
        this.curTextObj = null;
        this.pageWidth = state.getPageWidth();
        this.pageHeight = state.getPageHeight();
        this.maxTextPositionX = this.pageWidth / 100;
        this.maxTextPositionY = this.pageHeight / 100;
        this.renderOutputState = new RenderOutputState();
        this.renderOutputState.clipBox = new XYRect(0, 0, this.pageWidth, this.pageHeight);
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void endSubPage() {
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void dump() {
        if (this.pdfRender != null && this.objs != null) {
            int pageNum = this.pdfRender.getLoadingPageNum();
            boolean drawWithBitmap = this.pdfRender.getDrawWithBitmap(pageNum);
            if (drawWithBitmap || (this.pdfRender.isFocusPage(pageNum) && !this.pdfRender.isLoadingTextOnly() && this.pdfRender.getUseBitmapForProgress())) {
                if (drawWithBitmap) {
                    this.numberObjsRendered = 0;
                }
                int numberObjs = this.objs.size();
                this.pdfRender.getPageBitmapObj().render(this.objs, this.numberObjsRendered, numberObjs - 1, drawWithBitmap, this.pdfObserver);
                this.numberObjsRendered = numberObjs;
                if (drawWithBitmap) {
                    recycleObjs(this.objs);
                    this.pdfRender.cleanObjCache();
                    this.pdfRender.cleanImageCache(this.pdfRender.getLoadingPageNum());
                }
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    boolean needNonText() {
        return this.pdfRender == null || !this.pdfRender.isLoadingTextOnly();
    }

    @Override // com.cerience.reader.pdf.OutputDev
    boolean upsideDown() {
        return true;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    ImageObj drawImageMask(GfxState state, Object ref, PDFStream str, int width, int height, boolean invert, boolean inlineImg, boolean bAddToList) {
        EncImageObj encImgObj;
        XYRect lastClipBox;
        int[] ctm = state.getCTM();
        ImageInfo imgInfo = getImageInfo(ctm);
        if (imgInfo == null) {
            super.drawImageMask(state, ref, str, width, height, invert, inlineImg, bAddToList);
            return null;
        }
        XYRect clipBox = getClipBox(imgInfo.bbox);
        GfxRGB rgb = state.getFillRGB();
        byte[] color = {(byte) (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK), (byte) (GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK), (byte) (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK)};
        int[] maskColors = {color[0] & UnsignedBytes.MAX_VALUE, color[1] & UnsignedBytes.MAX_VALUE, color[2] & UnsignedBytes.MAX_VALUE};
        if (isSmallTransform(state) && this.loadingObjs != null && this.loadingObjs.size() > 0) {
            RenderObj lastRenderObj = this.loadingObjs.lastElement();
            if (lastRenderObj instanceof ImageObj) {
                ImageObj lastImageObj = (ImageObj) lastRenderObj;
                XYDimension tileSize = lastImageObj.getTileSize();
                if (lastImageObj.encImgObj != null && (((tileSize == null && lastImageObj.userBBox.width == width && lastImageObj.userBBox.height == height) || (tileSize != null && tileSize.equals(width, height))) && lastImageObj.userBBox.adjoins(imgInfo.bbox) && lastImageObj.encImgObj.equals(str, width, height, null, maskColors, true, invert, imgInfo.rotationMirror, null, 0, 0))) {
                    Path[] paths1 = lastImageObj.getUserClipPaths();
                    Path[] paths2 = this.renderOutputState.getClipPathPaths();
                    if (paths1 == paths2) {
                        if (clipBox != null && (lastClipBox = lastImageObj.getUserClipBox()) != null) {
                            lastClipBox.union(clipBox);
                        }
                        lastImageObj.userBBox.union(imgInfo.bbox);
                        lastImageObj.flags = (byte) (lastImageObj.flags | 6);
                        if (tileSize == null) {
                            lastImageObj.setTileSize(width, height);
                            if (lastImageObj.encImgObj.getBitmap() == null) {
                                try {
                                    EncodedImage encImg = lastImageObj.encImgObj.makeEncodedImage(this.pdfObserver, width, height, 1, 1, 0, 0);
                                    lastImageObj.encImgObj.setEncodedImage(encImg);
                                    if (encImg == null) {
                                        lastImageObj.flags = (byte) (lastImageObj.flags | 1);
                                    }
                                } catch (Exception e) {
                                }
                            }
                        }
                        return null;
                    }
                }
            }
        }
        if (0 != 0) {
            encImgObj = null;
        } else {
            encImgObj = new EncImageObj(str, width, height, null, maskColors, true, invert, imgInfo.rotationMirror, null, 0, 0);
        }
        ImageObj imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encImgObj, ctm, clipBox, this.renderOutputState.getClipPathPaths(), null);
        if (this.pdfRender != null && bAddToList) {
            this.pdfRender.addToCache(imgObj, this.pdfObserver);
        }
        imgObj.setFillOpacity(state.getFillOpacity());
        imgObj.setBlendMode(state.getBlendMode());
        if (state.getFillColorSpace().isNonMarking()) {
            imgObj.setFlag((char) 4);
        }
        if (bAddToList) {
            addLoadingObj(imgObj);
        }
        return imgObj;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    ImageObj drawImage(GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, int[] maskColors, boolean inlineImg, boolean bAddToList) {
        ImageObj imgObj = null;
        int[] ctm = state.getCTM();
        ImageInfo imgInfo = getImageInfo(ctm);
        if (imgInfo == null) {
            super.drawImage(state, ref, str, width, height, colorMap, maskColors, inlineImg, bAddToList);
            return null;
        }
        XYRect clipBox = getClipBox(imgInfo.bbox);
        if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
            EncImageObj encImgObj = new EncImageObj(str, width, height, colorMap, maskColors, false, false, imgInfo.rotationMirror, null, 0, 0);
            imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encImgObj, ctm, clipBox, this.renderOutputState.getClipPathPaths(), null);
            imgObj.setFillOpacity(state.getFillOpacity());
            imgObj.setBlendMode(state.getBlendMode());
            if (bAddToList) {
                if (height > 1 || imgObj.userBBox.height > 10) {
                    if (this.pdfRender != null) {
                        this.pdfRender.addToCache(imgObj, this.pdfObserver);
                    }
                    addLoadingObj(imgObj);
                } else {
                    if (this.smallImageObjs == null) {
                        this.smallImageObjs = new Vector<>();
                    }
                    this.smallImageObjs.addElement(imgObj);
                    if (this.smallImageObjs.size() >= 250) {
                        addSmallImages();
                        this.smallImageObjs = null;
                    }
                }
            }
        }
        return imgObj;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    ImageObj drawSoftMaskedImage(PDFObserver pdfObserver, GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, PDFStream maskStr, int maskWidth, int maskHeight, GfxImageColorMap maskColorMap, boolean bAddToList) {
        EncodedImage encMaskImg;
        ImageObj imgObj = null;
        int[] ctm = state.getCTM();
        ImageInfo imgInfo = getImageInfo(ctm);
        if (imgInfo == null) {
            super.drawImage(state, ref, str, width, height, colorMap, null, false, bAddToList);
            return null;
        }
        XYRect clipBox = getClipBox(imgInfo.bbox);
        EncImageObj encImgObj = new EncImageObj(str, width, height, colorMap, null, false, false, imgInfo.rotationMirror, null, 0, 0);
        EncImageObj encMaskImgObj = new EncImageObj(maskStr, maskWidth, maskHeight, maskColorMap, null, false, false, imgInfo.rotationMirror, null, 0, 0);
        if (encImgObj != null && encMaskImgObj != null) {
            int imgWidth = encImgObj.getWidth();
            int imgHeight = encImgObj.getHeight();
            if (imgWidth * imgHeight < 100000 && encImgObj.getWidth() == encMaskImgObj.getWidth() && encImgObj.getHeight() == encMaskImgObj.getHeight()) {
                EncodedImage encImg = encImgObj.makeEncodedImage(pdfObserver, imgInfo.bbox.width, imgInfo.bbox.height, 1, 1, 0, 0);
                if (encImg != null && (encMaskImg = encMaskImgObj.makeEncodedImage(pdfObserver, imgInfo.bbox.width, imgInfo.bbox.height, 1, 1, 0, 0)) != null) {
                    Bitmap encImgBitmap = encImg.getBitmap();
                    Bitmap encMaskImgBitmap = encMaskImg.getBitmap();
                    int[] encImgLine = new int[imgWidth];
                    int[] encMaskImgLine = new int[imgWidth];
                    Bitmap outputBitmap = Bitmap.createBitmap(imgWidth, imgHeight, Bitmap.Config.ARGB_8888);
                    for (int i = 0; i < imgHeight; i++) {
                        encMaskImgBitmap.getPixels(encMaskImgLine, 0, imgWidth, 0, i, imgWidth, 1);
                        encImgBitmap.getPixels(encImgLine, 0, imgWidth, 0, i, imgWidth, 1);
                        for (int j = 0; j < imgWidth; j++) {
                            int b = encMaskImgLine[j] & MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                            if (b != 65280) {
                                encImgLine[j] = (encImgLine[j] & ViewCompat.MEASURED_SIZE_MASK) | (b << 16);
                            }
                        }
                        outputBitmap.setPixels(encImgLine, 0, imgWidth, 0, i, imgWidth, 1);
                    }
                    EncodedImage outputEncImg = new EncodedImage(outputBitmap, Bitmap.CompressFormat.PNG, 100, imgWidth, imgHeight, 1, 1, true);
                    encImgObj.setEncodedImage(outputEncImg);
                    imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encImgObj, ctm, clipBox, this.renderOutputState.getClipPathPaths(), null);
                    encMaskImgObj.clearEncodedImage();
                }
            } else {
                ImageObj maskImgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encMaskImgObj, ctm, null, null, null);
                if (this.pdfRender != null && bAddToList) {
                    this.pdfRender.addToCache(maskImgObj, pdfObserver);
                }
                Vector<RenderObj> softMaskObjs = new Vector<>();
                softMaskObjs.add(maskImgObj);
                imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encImgObj, ctm, clipBox, this.renderOutputState.getClipPathPaths(), softMaskObjs);
                if (this.pdfRender != null && bAddToList) {
                    this.pdfRender.addToCache(imgObj, pdfObserver);
                }
            }
        }
        if (imgObj == null) {
            imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, null, ctm, null, null, null);
            if (this.pdfRender != null && bAddToList) {
                this.pdfRender.addToCache(imgObj, pdfObserver);
            }
            super.drawImage(state, ref, str, width, height, colorMap, null, false, bAddToList);
        }
        imgObj.setFillOpacity(state.getFillOpacity());
        imgObj.setBlendMode(state.getBlendMode());
        if (bAddToList) {
            addLoadingObj(imgObj);
        }
        return imgObj;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    ImageObj drawMaskedImage(GfxState state, Object ref, PDFStream str, int width, int height, GfxImageColorMap colorMap, PDFStream maskStr, int maskWidth, int maskHeight, boolean maskInvert, boolean bAddToList) {
        int[] ctm = state.getCTM();
        ImageInfo imgInfo = getImageInfo(ctm);
        if (imgInfo == null) {
            return null;
        }
        XYRect clipBox = getClipBox(imgInfo.bbox);
        EncImageObj encImgObj = new EncImageObj(str, width, height, colorMap, null, false, maskInvert, imgInfo.rotationMirror, maskStr, maskWidth, maskHeight);
        ImageObj imgObj = new ImageObj(imgInfo.bbox, imgInfo.ulx, imgInfo.uly, encImgObj, ctm, clipBox, this.renderOutputState.getClipPathPaths(), null);
        if (this.pdfRender != null && bAddToList) {
            this.pdfRender.addToCache(imgObj, this.pdfObserver);
        }
        imgObj.setFillOpacity(state.getFillOpacity());
        imgObj.setBlendMode(state.getBlendMode());
        if (bAddToList) {
            addLoadingObj(imgObj);
        }
        return imgObj;
    }

    private ImageInfo getImageInfo(int[] ctm) {
        float xScale;
        float yScale;
        float xShear;
        float yShear;
        float ulx;
        float uly;
        float urx;
        float ury;
        float llx;
        float lly;
        float lrx;
        float lry;
        float bx0;
        float bx1;
        float by0;
        float by1;
        int rotationMirror;
        if (Math.abs((ctm[0] * ctm[3]) - (ctm[1] * ctm[2])) == 0) {
            PDFError.error(-1, "Singular CTM in drawImage");
            return null;
        }
        boolean rot = Math.abs(ctm[1]) > Math.abs(ctm[0]);
        if (rot) {
            xScale = -ctm[1];
            yScale = (-ctm[2]) + ((int) ((((long) ctm[0]) * ((long) ctm[3])) / ((long) ctm[1])));
            xShear = (ctm[3] * 100) / yScale;
            yShear = ((-ctm[0]) * 100) / ctm[1];
        } else {
            xScale = ctm[0];
            yScale = (-ctm[3]) + ((int) ((((long) ctm[1]) * ((long) ctm[2])) / ((long) ctm[0])));
            xShear = ((-ctm[2]) * 100) / yScale;
            yShear = (ctm[1] * 100) / ctm[0];
        }
        float tx = (ctm[2] + ctm[4]) / 100.0f;
        float ty = (ctm[3] + ctm[5]) / 100.0f;
        float scaledWidth = ((Math.abs(xScale) + 100.0f) - 1.0f) / 100.0f;
        float xSign = xScale < 0.0f ? -1 : 1;
        float scaledHeight = ((Math.abs(yScale) + 100.0f) - 1.0f) / 100.0f;
        float ySign = yScale < 0.0f ? -1 : 1;
        float urx1 = xSign * (scaledWidth - 1.0f);
        float ury1 = (yShear * urx1) / 100.0f;
        float llx1 = ((xShear * ySign) * (scaledHeight - 1.0f)) / 100.0f;
        float lly1 = ((scaledHeight - 1.0f) * ySign) + ((yShear * llx1) / 100.0f);
        float lrx1 = ((scaledWidth - 1.0f) * xSign) + (((xShear * ySign) * (scaledHeight - 1.0f)) / 100.0f);
        float lry1 = ((scaledHeight - 1.0f) * ySign) + ((yShear * lrx1) / 100.0f);
        if (rot) {
            ulx = tx + 0.0f;
            uly = ty - 0.0f;
            urx = tx + ury1;
            ury = ty - urx1;
            llx = tx + lly1;
            lly = ty - llx1;
            lrx = tx + lry1;
            lry = ty - lrx1;
        } else {
            ulx = tx + 0.0f;
            uly = ty + 0.0f;
            urx = tx + urx1;
            ury = ty + ury1;
            llx = tx + llx1;
            lly = ty + lly1;
            lrx = tx + lrx1;
            lry = ty + lry1;
        }
        if (ulx < urx) {
            if (ulx < llx) {
                bx0 = ulx < lrx ? ulx : lrx;
            } else {
                bx0 = llx < lrx ? llx : lrx;
            }
        } else if (urx < llx) {
            bx0 = urx < lrx ? urx : lrx;
        } else {
            bx0 = llx < lrx ? llx : lrx;
        }
        if (ulx > urx) {
            if (ulx > llx) {
                bx1 = ulx > lrx ? ulx : lrx;
            } else {
                bx1 = llx > lrx ? llx : lrx;
            }
        } else if (urx > llx) {
            bx1 = urx > lrx ? urx : lrx;
        } else {
            bx1 = llx > lrx ? llx : lrx;
        }
        if (uly < ury) {
            if (uly < lly) {
                by0 = uly < lry ? uly : lry;
            } else {
                by0 = lly < lry ? lly : lry;
            }
        } else if (ury < lly) {
            by0 = ury < lry ? ury : lry;
        } else {
            by0 = lly < lry ? lly : lry;
        }
        if (uly > ury) {
            if (uly > lly) {
                by1 = uly > lry ? uly : lry;
            } else {
                by1 = lly > lry ? lly : lry;
            }
        } else if (ury > lly) {
            by1 = ury > lry ? ury : lry;
        } else {
            by1 = lly > lry ? lly : lry;
        }
        float bx2 = (float) Math.ceil(bx0);
        float by2 = (float) Math.ceil(by0);
        float bx3 = (float) Math.floor(bx1);
        float by3 = (float) Math.floor(by1);
        float bw = (bx3 - bx2) + 1.0f;
        if (bw < 1.0f) {
            bw = 1.0f;
        }
        float bh = (by3 - by2) + 1.0f;
        if (bh < 1.0f) {
            bh = 1.0f;
        }
        if (scaledWidth <= 0.0f || scaledHeight <= 0.0f) {
            return null;
        }
        if (ctm[0] == 0 && ctm[3] == 0) {
            if (ctm[1] > 0 && ctm[2] > 0) {
                rotationMirror = 1;
            } else if (ctm[1] < 0 && ctm[2] < 0) {
                rotationMirror = 2;
            } else {
                rotationMirror = 5;
            }
        } else if (ctm[1] == 0 && ctm[2] == 0) {
            if (ctm[0] > 0 && ctm[3] > 0) {
                rotationMirror = 3;
            } else if (ctm[0] < 0 && ctm[3] < 0) {
                rotationMirror = 4;
            } else {
                rotationMirror = 5;
            }
        } else {
            rotationMirror = 5;
        }
        return new ImageInfo((int) bx2, (int) by2, (int) bw, (int) bh, ulx, uly, rotationMirror);
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void eoFill(GfxState state, boolean bAntiAlias) {
        float[] floatCTM = state.getfloatCTM();
        GfxPath gfxPath = state.getPath();
        Path nativePath = gfxPath.getNativePath(floatCTM);
        if (nativePath != null) {
            nativePath.setFillType(Path.FillType.EVEN_ODD);
            XYRect bbox = gfxPath.getBBox(floatCTM, 0.0f);
            XYRect clipBox = getClipBox(bbox);
            if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
                PathObj pathObj = new PathObj(bbox, makeColor(state.getFillRGB()), 1.0f, nativePath, 5, gfxPath.getNumSegments(), clipBox, this.renderOutputState.getClipPathPaths(), this.renderOutputState.softMaskObjs);
                pathObj.setFillOpacity(state.getFillOpacity());
                pathObj.setBlendMode(state.getBlendMode());
                pathObj.setMiterLimit(state.getMiterLimit());
                if (!bAntiAlias) {
                    pathObj.setNoAntialiasMode(true);
                }
                if (state.getFillColorSpace().isNonMarking()) {
                    pathObj.setFlag((char) 4);
                }
                addLoadingObj(pathObj);
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void fill(GfxState state, boolean bAntiAlias) {
        float[] floatCTM = state.getfloatCTM();
        GfxPath gfxPath = state.getPath();
        Path nativePath = gfxPath.getNativePath(floatCTM);
        if (nativePath != null) {
            nativePath.setFillType(Path.FillType.WINDING);
            XYRect bbox = gfxPath.getBBox(floatCTM, 0.0f);
            XYRect clipBox = getClipBox(bbox);
            if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
                PathObj pathObj = new PathObj(bbox, makeColor(state.getFillRGB()), 1.0f, nativePath, 1, gfxPath.getNumSegments(), clipBox, this.renderOutputState.getClipPathPaths(), this.renderOutputState.softMaskObjs);
                pathObj.setFillOpacity(state.getFillOpacity());
                pathObj.setBlendMode(state.getBlendMode());
                pathObj.setMiterLimit(state.getMiterLimit());
                if (!bAntiAlias) {
                    pathObj.setNoAntialiasMode(true);
                }
                if (state.getFillColorSpace().isNonMarking()) {
                    pathObj.setFlag((char) 4);
                }
                addLoadingObj(pathObj);
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void stroke(GfxState state) {
        stroke(state, state.getStrokeRGB());
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void stroke(GfxState state, GfxRGB rgb) {
        float[] floatCTM = state.getfloatCTM();
        GfxPath gfxPath = state.getPath();
        Path nativePath = gfxPath.getNativePath(floatCTM);
        if (nativePath != null) {
            float lineWidth = state.getTransformedLineWidth();
            XYRect bbox = gfxPath.getBBox(floatCTM, lineWidth);
            XYRect clipBox = getClipBox();
            if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
                if (state.getLineCap() != 1 || gfxPath.rectF.right != gfxPath.rectF.left || gfxPath.rectF.top != gfxPath.rectF.bottom) {
                    PathObj pathObj = new PathObj(bbox, makeColor(rgb), lineWidth, nativePath, 2, gfxPath.getNumSegments(), clipBox, this.renderOutputState.getClipPathPaths(), null);
                    pathObj.setStrokeOpacity(state.getStrokeOpacity());
                    pathObj.setBlendMode(state.getBlendMode());
                    pathObj.setMiterLimit(state.getMiterLimit());
                    if (state.getLineDash() != null) {
                        float[] lineDash = state.getLineDash();
                        float[] transLineDash = new float[lineDash.length];
                        for (int i = 0; i < lineDash.length; i++) {
                            transLineDash[i] = state.transformWidth(lineDash[i]);
                        }
                        pathObj.setPathEffect(transLineDash, state.transformWidth(state.getLineDashStart()));
                    }
                    if (state.getLineCap() != 0) {
                        pathObj.setLineCap(state.getLineCap());
                    }
                    if (state.getLineJoin() != 0) {
                        pathObj.setLineJoin(state.getLineJoin());
                    }
                    if (state.getStrokeColorSpace().isNonMarking()) {
                        pathObj.setFlag('\b');
                    }
                    addLoadingObj(pathObj);
                    return;
                }
                nativePath.rewind();
                nativePath.addCircle(gfxPath.rectF.left, gfxPath.rectF.top, lineWidth / 2.0f, Path.Direction.CW);
                PathObj pathObj2 = new PathObj(bbox, makeColor(rgb), 0.0f, nativePath, 1, 1, clipBox, this.renderOutputState.getClipPathPaths(), null);
                pathObj2.setStrokeOpacity(state.getStrokeOpacity());
                pathObj2.setBlendMode(state.getBlendMode());
                pathObj2.setMiterLimit(state.getMiterLimit());
                if (state.getStrokeColorSpace().isNonMarking()) {
                    pathObj2.setFlag('\b');
                }
                addLoadingObj(pathObj2);
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void fillStroke(GfxState state, boolean bAntiAlias) {
        float[] floatCTM = state.getfloatCTM();
        GfxPath gfxPath = state.getPath();
        Path nativePath = gfxPath.getNativePath(floatCTM);
        if (nativePath != null) {
            nativePath.setFillType(Path.FillType.WINDING);
            float lineWidth = state.getTransformedLineWidth();
            XYRect bbox = gfxPath.getBBox(floatCTM, lineWidth);
            XYRect clipBox = getClipBox();
            if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
                PathObj pathObj = new PathObj(bbox, makeColor(state.getFillRGB()), lineWidth, nativePath, 3, gfxPath.getNumSegments(), clipBox, this.renderOutputState.getClipPathPaths(), this.renderOutputState.softMaskObjs);
                pathObj.setFillOpacity(state.getFillOpacity());
                pathObj.setStrokeOpacity(state.getStrokeOpacity());
                pathObj.setBlendMode(state.getBlendMode());
                pathObj.setMiterLimit(state.getMiterLimit());
                if (!bAntiAlias) {
                    pathObj.setNoAntialiasMode(true);
                }
                if (state.getLineDash() != null) {
                    float[] lineDash = state.getLineDash();
                    float[] transLineDash = new float[lineDash.length];
                    for (int i = 0; i < lineDash.length; i++) {
                        transLineDash[i] = state.transformWidth(lineDash[i]);
                    }
                    pathObj.setPathEffect(transLineDash, state.transformWidth(state.getLineDashStart()));
                }
                if (state.getLineCap() != 0) {
                    pathObj.setLineCap(state.getLineCap());
                }
                if (state.getLineJoin() != 0) {
                    pathObj.setLineJoin(state.getLineJoin());
                }
                if (state.getFillColorSpace().isNonMarking()) {
                    pathObj.setFlag((char) 4);
                }
                if (state.getStrokeColorSpace().isNonMarking()) {
                    pathObj.setFlag('\b');
                }
                addLoadingObj(pathObj);
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void eoFillStroke(GfxState state, boolean bAntiAlias) {
        float[] floatCTM = state.getfloatCTM();
        GfxPath gfxPath = state.getPath();
        Path nativePath = gfxPath.getNativePath(floatCTM);
        if (nativePath != null) {
            nativePath.setFillType(Path.FillType.EVEN_ODD);
            float lineWidth = state.getTransformedLineWidth();
            XYRect bbox = gfxPath.getBBox(floatCTM, lineWidth);
            XYRect clipBox = getClipBox();
            if (clipBox == null || (clipBox.width > 0 && clipBox.height > 0)) {
                PathObj pathObj = new PathObj(bbox, makeColor(state.getFillRGB()), lineWidth, nativePath, 7, gfxPath.getNumSegments(), clipBox, this.renderOutputState.getClipPathPaths(), this.renderOutputState.softMaskObjs);
                pathObj.setFillOpacity(state.getFillOpacity());
                pathObj.setStrokeOpacity(state.getStrokeOpacity());
                pathObj.setBlendMode(state.getBlendMode());
                pathObj.setMiterLimit(state.getMiterLimit());
                if (!bAntiAlias) {
                    pathObj.setNoAntialiasMode(true);
                }
                if (state.getLineDash() != null) {
                    float[] lineDash = state.getLineDash();
                    float[] transLineDash = new float[lineDash.length];
                    for (int i = 0; i < lineDash.length; i++) {
                        transLineDash[i] = state.transformWidth(lineDash[i]);
                    }
                    pathObj.setPathEffect(transLineDash, state.transformWidth(state.getLineDashStart()));
                }
                if (state.getLineCap() != 0) {
                    pathObj.setLineCap(state.getLineCap());
                }
                if (state.getLineJoin() != 0) {
                    pathObj.setLineJoin(state.getLineJoin());
                }
                addLoadingObj(pathObj);
            }
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void clip(GfxState state) {
        GfxPath gfxPath = state.getPath();
        gfxPath.finalize(state.getfloatCTM());
        if (!gfxPath.isRect()) {
            if (gfxPath.isClosed()) {
                Path newClipPath = new Path(gfxPath.getPath());
                this.renderOutputState.addClipPath(newClipPath, (short) 1);
                return;
            }
            return;
        }
        this.renderOutputState.clipBox.intersect(gfxPath.getBBox(state.getfloatCTM(), 0.0f));
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void eoClip(GfxState state) {
        GfxPath gfxPath = state.getPath();
        gfxPath.finalize(state.getfloatCTM());
        if (!gfxPath.isRect()) {
            if (gfxPath.isClosed()) {
                Path newClipPath = new Path(gfxPath.getPath());
                this.renderOutputState.addClipPath(newClipPath, (short) 5);
                return;
            }
            return;
        }
        this.renderOutputState.clipBox.intersect(gfxPath.getBBox(state.getfloatCTM(), 0.0f));
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void clipToStrokePath(GfxState state) {
        GfxPath gfxPath = state.getPath();
        gfxPath.finalize(state.getfloatCTM());
        Path newClipPath = new Path(gfxPath.getPath());
        this.renderOutputState.addClipPath(newClipPath, (short) 2);
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void beginString(GfxState state, String s) {
        this.curTextObj = null;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void endString(GfxState state) {
        if (this.curTextObj != null) {
            float[] mat = state.getfloatCTM();
            float x = state.getCurX();
            float y = state.getCurY();
            int ptX = (int) ((mat[0] * x) + (mat[2] * y) + mat[4]);
            int ptY = (int) ((mat[1] * x) + (mat[3] * y) + mat[5]);
            this.curTextObj.finish(ptX, ptY);
            XYRect clipBox = getClipBox(this.curTextObj.userBBox);
            if (clipBox != null) {
                if (clipBox.width == 0 || clipBox.height == 0) {
                    removeLastTextObj();
                } else {
                    this.curTextObj.setUserClipBox(getClipBox());
                }
            }
            Path[] textClipPaths = this.renderOutputState.getClipPathPaths();
            if (textClipPaths != null) {
                this.curTextObj.setUserClipPaths(textClipPaths);
            }
            this.curTextObj = null;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void drawChar(GfxState state, float x, float y, float dx, float dy, float originX, float originY, char glyph, int nBytes, char text) {
        int textRenderMode = state.getRender();
        float baseX = x - originX;
        float baseY = y - originY;
        float[] mat = state.getfloatCTM();
        int basePtX = (int) ((mat[0] * baseX) + (mat[2] * baseY) + mat[4]);
        int basePtY = (int) ((mat[1] * baseX) + (mat[3] * baseY) + mat[5]);
        int dirPtX = (int) ((mat[0] * dx) + (mat[2] * dy));
        int dirPtY = (int) ((mat[1] * dx) + (mat[3] * dy));
        if (this.curTextObj == null) {
            int color = makeColor(state.getFillRGB());
            GfxFont gfxFont = state.getFont();
            float fontSize = state.getFontSize();
            int transformedFontSize = state.getTransformedFontSize();
            if (transformedFontSize < 1) {
                transformedFontSize = 1;
            }
            int[] ftm = state.getFontTransMat();
            int A = (ftm[0] * 100) / transformedFontSize;
            int B = (ftm[1] * 100) / transformedFontSize;
            int C = ((-ftm[2]) * 100) / transformedFontSize;
            int D = ((-ftm[3]) * 100) / transformedFontSize;
            int rotation = getRotation(A, B, C, D);
            char direction = 0;
            if (dirPtX > 0) {
                if (dirPtY == 0) {
                    direction = 0;
                } else if (dirPtY > 0) {
                    direction = 315;
                } else {
                    direction = '-';
                }
            } else if (dirPtX == 0) {
                if (dirPtY > 0) {
                    direction = 'Z';
                } else if (dirPtY < 0) {
                    direction = 270;
                }
            } else if (dirPtY == 0) {
                direction = 180;
            } else if (dirPtY > 0) {
                direction = 225;
            } else {
                direction = 135;
            }
            TextObj lastTextObj = getLastTextObj();
            if (lastTextObj != null && gfxFont.getID().equals(this.lastFontID) && transformedFontSize == lastTextObj.getFontSize() && rotation == lastTextObj.fontObj.rotation && direction == lastTextObj.direction && A == this.lastTextA && B == this.lastTextB && C == this.lastTextC && D == this.lastTextD && textRenderMode == this.lastTextRenderMode && color == lastTextObj.getColor() && lastTextObj.getUserClipBox() == null && lastTextObj.getUserClipPaths() == null) {
                if (direction < 'Z' || direction > 270) {
                    if (basePtX > this.lastTextPosition && basePtY == this.lastTextBaseline && (this.renderOutputState.clipBox == null || this.renderOutputState.clipBox.contains(lastTextObj.userBBox))) {
                        this.curTextObj = lastTextObj;
                        this.lastTextPosition = basePtX;
                    }
                } else if (direction == 'Z') {
                    if (basePtY > this.lastTextPosition && basePtX == this.lastTextBaseline && (this.renderOutputState.clipBox == null || this.renderOutputState.clipBox.contains(lastTextObj.userBBox))) {
                        this.curTextObj = lastTextObj;
                        this.lastTextPosition = basePtY;
                    }
                } else if (direction == 270) {
                    if (basePtY < this.lastTextPosition && basePtX == this.lastTextBaseline && (this.renderOutputState.clipBox == null || this.renderOutputState.clipBox.contains(lastTextObj.userBBox))) {
                        this.curTextObj = lastTextObj;
                        this.lastTextPosition = basePtY;
                    }
                } else if (basePtX < this.lastTextPosition && basePtY == this.lastTextBaseline && (this.renderOutputState.clipBox == null || this.renderOutputState.clipBox.contains(lastTextObj.userBBox))) {
                    this.curTextObj = lastTextObj;
                    this.lastTextPosition = basePtX;
                }
            } else if (direction == 'Z' && lastTextObj != null && lastTextObj.wMode == 1 && text == 160) {
                return;
            }
            if (this.curTextObj == null) {
                int fontAscent = (int) Math.max(gfxFont.getAscent(), gfxFont.fontBBox[3]);
                int fontDescent = (int) Math.min(gfxFont.getDescent(), gfxFont.fontBBox[1]);
                if (fontAscent < 500 && gfxFont.glyphBoxHeight < 500.0f && gfxFont.glyphBoxHeight > 100.0f) {
                    fontAscent = (int) ((fontAscent * 1000) / gfxFont.glyphBoxHeight);
                    fontDescent = (int) ((fontDescent * 1000) / gfxFont.glyphBoxHeight);
                }
                float[] textMat = state.getTextMat();
                float temp = (fontAscent * fontSize) / 1000.0f;
                float ascentPtX = textMat[2] * temp;
                float ascentPtY = textMat[3] * temp;
                float temp2 = (fontDescent * fontSize) / 1000.0f;
                float descentPtX = textMat[2] * temp2;
                float descentPtY = textMat[3] * temp2;
                int aPtX = (int) ((mat[0] * (baseX + ascentPtX)) + (mat[2] * (baseY + ascentPtY)) + mat[4]);
                int aPtY = (int) ((mat[1] * (baseX + ascentPtX)) + (mat[3] * (baseY + ascentPtY)) + mat[5]);
                int bPtX = (int) ((mat[0] * (baseX + descentPtX)) + (mat[2] * (baseY + descentPtY)) + mat[4]);
                int bPtY = (int) ((mat[1] * (baseX + descentPtX)) + (mat[3] * (baseY + descentPtY)) + mat[5]);
                XYRect bbox = new XYRect(Math.min(aPtX, bPtX), Math.min(aPtY, bPtY), Math.abs(aPtX - bPtX), Math.abs(aPtY - bPtY));
                if (textRenderMode == 0) {
                    this.curTextObj = new TextObj(bbox, color, true, false, 0, 0.0f, transformedFontSize, A, B, C, D, rotation, direction, gfxFont, this.pdfRender);
                    if (state.getFillColorSpace().isNonMarking()) {
                        this.curTextObj.setFlag((char) 4);
                    }
                    if (state.getFillOpacity() < 1.0d) {
                        this.curTextObj.setFillOpacity(state.getFillOpacity());
                    }
                    if (state.getStrokeOpacity() < 1.0d) {
                        this.curTextObj.setStrokeOpacity(state.getStrokeOpacity());
                    }
                } else {
                    int mode = textRenderMode & 3;
                    boolean bFilled = mode == 0 || mode == 2;
                    boolean bStroked = mode == 1 || mode == 2;
                    int fillColor = color;
                    int strokeColor = makeColor(state.getStrokeRGB());
                    if ((textRenderMode & 4) != 0) {
                        bFilled = true;
                        fillColor = 8355711;
                        strokeColor = 8355711;
                    }
                    this.curTextObj = new TextObj(bbox, fillColor, bFilled, bStroked, strokeColor, state.getTransformedLineWidth(), transformedFontSize, A, B, C, D, rotation, direction, gfxFont, this.pdfRender);
                    if ((textRenderMode & 4) != 0) {
                        this.curTextObj.setFlag((char) 2);
                    }
                    if (state.getFillColorSpace().isNonMarking()) {
                        this.curTextObj.setFlag((char) 4);
                    }
                    if (state.getStrokeColorSpace().isNonMarking()) {
                        this.curTextObj.setFlag('\b');
                    }
                    if (state.getFillOpacity() < 1.0d) {
                        this.curTextObj.setFillOpacity(state.getFillOpacity());
                    }
                    if (state.getStrokeOpacity() < 1.0d) {
                        this.curTextObj.setStrokeOpacity(state.getStrokeOpacity());
                    }
                }
                addLoadingObj(this.curTextObj);
                this.lastFontID = gfxFont.getID();
                this.lastTextA = A;
                this.lastTextB = B;
                this.lastTextC = C;
                this.lastTextD = D;
                this.lastTextRenderMode = textRenderMode;
                if (rotation == 0 || rotation == 180) {
                    this.lastTextBaseline = basePtY;
                    this.lastTextPosition = basePtX;
                } else {
                    this.lastTextBaseline = basePtX;
                    this.lastTextPosition = basePtY;
                }
            }
        }
        this.curTextObj.addChar(text, glyph, basePtX, basePtY);
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void drawCharType3(GfxState state, float x, float y, float dx, float dy, float originX, float originY, char glyph, int nBytes, char text, float[] transform) {
        int color;
        int transformedFontSize;
        int A;
        int B;
        int C;
        int D;
        if (state.getRender() != 3) {
            IPoint basePt = state.transform(x, y);
            IPoint dirPt = state.transformDelta(dx, dy);
            if (this.curTextObj == null) {
                if ((state.getRender() & 3) == 1) {
                    color = makeColor(state.getStrokeRGB());
                } else {
                    color = makeColor(state.getFillRGB());
                }
                GfxFont gfxFont = state.getFont();
                float size = gfxFont.fontBBox[3] - gfxFont.fontBBox[1];
                if (Math.abs(transform[3]) > Math.abs(transform[2])) {
                    transformedFontSize = Math.max((int) (((double) Math.abs(transform[3] * size)) + 0.5d), 1);
                    A = (int) ((100.0f * transform[0]) / Math.abs(transform[3]));
                    B = (int) ((100.0f * transform[1]) / Math.abs(transform[3]));
                    C = (int) ((100.0f * transform[2]) / transform[3]);
                    D = transform[3] < 0.0f ? 100 : -100;
                } else {
                    transformedFontSize = Math.max((int) (((double) Math.abs(transform[2] * size)) + 0.5d), 1);
                    A = (int) ((100.0f * transform[0]) / Math.abs(transform[2]));
                    B = (int) ((100.0f * transform[1]) / Math.abs(transform[2]));
                    C = transform[2] < 0.0f ? 100 : -100;
                    D = (int) ((100.0f * transform[3]) / transform[2]);
                }
                int rotation = getRotation(A, B, C, D);
                char direction = 0;
                if (dirPt.f98x > 0) {
                    if (dirPt.f99y == 0) {
                        direction = 0;
                    } else if (dirPt.f99y > 0) {
                        direction = 315;
                    } else {
                        direction = '-';
                    }
                } else if (dirPt.f98x == 0) {
                    if (dirPt.f99y > 0) {
                        direction = 'Z';
                    } else if (dirPt.f99y < 0) {
                        direction = 270;
                    }
                } else if (dirPt.f99y == 0) {
                    direction = 180;
                } else if (dirPt.f99y > 0) {
                    direction = 225;
                } else {
                    direction = 135;
                }
                TextObj lastTextObj = getLastTextObj();
                if (lastTextObj != null && gfxFont.getID().equals(this.lastFontID) && transformedFontSize == lastTextObj.getFontSize() && rotation == lastTextObj.fontObj.rotation && direction == lastTextObj.direction && A == this.lastTextA && B == this.lastTextB && C == this.lastTextC && D == this.lastTextD && color == lastTextObj.getColor() && lastTextObj.getUserClipBox() == null && lastTextObj.getUserClipPaths() == null && basePt.f98x > this.lastTextPosition && basePt.f99y == this.lastTextBaseline) {
                    this.curTextObj = lastTextObj;
                    this.lastTextPosition = basePt.f98x;
                }
                if (this.curTextObj == null) {
                    XYRect bbox = new XYRect(basePt.f98x - transformedFontSize, basePt.f99y - transformedFontSize, transformedFontSize * 2, transformedFontSize * 2);
                    this.curTextObj = new TextObj(bbox, color, true, false, 0, 0.0f, transformedFontSize, A, B, C, D, rotation, direction, gfxFont, this.pdfRender);
                    addLoadingObj(this.curTextObj);
                    this.lastFontID = gfxFont.getID();
                    this.lastTextA = A;
                    this.lastTextB = B;
                    this.lastTextC = C;
                    this.lastTextD = D;
                    this.lastTextBaseline = basePt.f99y;
                    this.lastTextPosition = basePt.f98x;
                }
            }
            this.curTextObj.addChar(text, glyph, basePt.f98x, basePt.f99y);
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void drawCharFast(GfxState state, float x, float y, float dx, char text, char glyph) {
        drawChar(state, x, y, dx, 0.0f, 0.0f, 0.0f, glyph, 1, text);
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void drawStringFast(GfxState state, char[] text, char[] glyphs, float[] xPts, float yPt, int numChars) {
        int color;
        IPoint topLeftPt;
        IPoint btmRightPt;
        IPoint basePt = state.transform(xPts[0], yPt);
        if ((state.getRender() & 3) == 1) {
            color = makeColor(state.getStrokeRGB());
        } else {
            color = makeColor(state.getFillRGB());
        }
        GfxFont gfxFont = state.getFont();
        float fontSize = state.getFontSize();
        int transformedFontSize = state.getTransformedFontSize();
        if (transformedFontSize < 1) {
            transformedFontSize = 1;
        }
        int[] ftm = state.getFontTransMat();
        int A = (ftm[0] * 100) / transformedFontSize;
        int B = (ftm[1] * 100) / transformedFontSize;
        int C = ((-ftm[2]) * 100) / transformedFontSize;
        int D = ((-ftm[3]) * 100) / transformedFontSize;
        int rotation = getRotation(A, B, C, D);
        float fontAscent = gfxFont.getAscent();
        float fontDescent = gfxFont.getDescent();
        if (fontAscent < 500.0f && gfxFont.glyphBoxHeight < 500.0f && gfxFont.glyphBoxHeight > 100.0f) {
            fontAscent = (1000.0f * fontAscent) / gfxFont.glyphBoxHeight;
            fontDescent = (1000.0f * fontDescent) / gfxFont.glyphBoxHeight;
        }
        float ascent = state.textTransformDeltaY((fontAscent * fontSize) / 1000.0f);
        float descent = state.textTransformDeltaY((fontDescent * fontSize) / 1000.0f);
        if (rotation == 0) {
            topLeftPt = state.transform(xPts[0], yPt + ascent);
            btmRightPt = state.transform(xPts[numChars], yPt + descent);
        } else {
            topLeftPt = state.transform(xPts[numChars], yPt + descent);
            btmRightPt = state.transform(xPts[0], yPt + ascent);
        }
        if (topLeftPt.f98x >= btmRightPt.f98x) {
            float min = xPts[0];
            float max = xPts[0];
            for (int i = 1; i <= numChars; i++) {
                if (xPts[i] < min) {
                    min = xPts[i];
                }
                if (xPts[i] > max) {
                    max = xPts[i];
                }
            }
            IPoint tempPoint = state.transform(min, yPt);
            topLeftPt.f98x = tempPoint.f98x;
            IPoint tempPoint2 = state.transform(transformedFontSize + max, yPt);
            btmRightPt.f98x = tempPoint2.f98x;
        }
        XYRect bbox = new XYRect(topLeftPt.f98x, topLeftPt.f99y, (btmRightPt.f98x - topLeftPt.f98x) + 1, (btmRightPt.f99y - topLeftPt.f99y) + 1);
        this.curTextObj = new TextObj(bbox, color, true, false, 0, 0.0f, transformedFontSize, A, B, C, D, rotation, (char) 0, gfxFont, this.pdfRender);
        addLoadingObj(this.curTextObj);
        int[] xyDevPts = new int[numChars * 2];
        int y = state.transformYLocRot0(yPt);
        int j = 0;
        for (int i2 = 0; i2 < numChars; i2++) {
            int j2 = j + 1;
            xyDevPts[j] = state.transformXLocRot0(xPts[i2]);
            j = j2 + 1;
            xyDevPts[j2] = y;
        }
        this.curTextObj.addStringFast(text, glyphs, xyDevPts, numChars);
        this.lastFontID = gfxFont.getID();
        this.lastTextA = A;
        this.lastTextB = B;
        this.lastTextC = C;
        this.lastTextD = D;
        this.lastTextBaseline = basePt.f99y;
        this.lastTextPosition = btmRightPt.f98x;
    }

    int getRotation(int A, int B, int C, int D) {
        int rotation = -1;
        if (B == 0 && C == 0) {
            if (A > 0 && D > 0) {
                rotation = 0;
            } else if (A < 0 && D < 0) {
                rotation = 180;
            }
        } else if (A == 0 && D == 0) {
            if (B > 0 && C < 0) {
                rotation = 90;
            } else if (B < 0 && C > 0) {
                rotation = 270;
            }
        }
        if (rotation == -1) {
            return 45;
        }
        return rotation;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    boolean interpretType3Chars() {
        return false;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    boolean useDrawChar() {
        return true;
    }

    int makeColor(GfxRGB rgb) {
        int red = GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK;
        int green = GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK;
        int blue = GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK;
        return (red << 16) | (green << 8) | blue;
    }

    XYRect getClipBox() {
        if (this.renderOutputState.clipBox == null) {
            return null;
        }
        XYRect clipBox = new XYRect(this.renderOutputState.clipBox);
        return clipBox;
    }

    XYRect getClipBox(XYRect objectBox) {
        if (this.renderOutputState.clipBox == null || this.renderOutputState.clipBox.contains(objectBox)) {
            return null;
        }
        XYRect clipBox = new XYRect(objectBox);
        clipBox.intersect(this.renderOutputState.clipBox);
        return clipBox;
    }

    void setClipBox(XYRect clipBoxA) {
        this.renderOutputState.clipBox = clipBoxA;
    }

    Path[] getClipPaths() {
        return this.renderOutputState.clipPaths;
    }

    void setClipPaths(Path[] clipPathsA) {
        this.renderOutputState.clipPaths = clipPathsA;
    }

    private static class ImageInfo {
        public XYRect bbox;
        public int rotationMirror;
        public float ulx;
        public float uly;

        ImageInfo(int x, int y, int w, int h, float ulxA, float ulyA, int rotationMirrorA) {
            this.bbox = new XYRect(x, y, w, h);
            this.ulx = ulxA;
            this.uly = ulyA;
            this.rotationMirror = rotationMirrorA;
        }
    }

    private static class RenderTransparencyGroup {
        GroupObj groupObj;
        boolean inTransparency;
        RenderTransparencyGroup next;
        Vector<RenderObj> objs;
        Vector<RenderObj> originalObjs;

        RenderTransparencyGroup() {
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void beginTransparencyGroup(GfxState state, float[] bbox, GfxColorSpace blendingColorSpace, boolean isolated, boolean knockout, boolean forSoftMask) {
        RenderTransparencyGroup transparencyGroup = new RenderTransparencyGroup();
        transparencyGroup.originalObjs = getLoadingObjs();
        transparencyGroup.objs = new Vector<>(5);
        setLoadingObjs(transparencyGroup.objs);
        transparencyGroup.next = this.transparencyGroupStack;
        this.transparencyGroupStack = transparencyGroup;
        transparencyGroup.inTransparency = true;
        XYRect clipBox = getClipBox();
        if (!forSoftMask) {
            transparencyGroup.groupObj = new GroupObj(clipBox, 0, isolated, knockout, clipBox, this.renderOutputState.getClipPathPaths(), null);
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void endTransparencyGroup(GfxState state) {
        finalizeLoadingObjs();
        setLoadingObjs(this.transparencyGroupStack.originalObjs);
        this.transparencyGroupStack.inTransparency = false;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void paintTransparencyGroup(GfxState state, float[] bbox) {
        RenderTransparencyGroup transparencyGroup = this.transparencyGroupStack;
        if (transparencyGroup.objs.size() > 0) {
            GroupObj go = transparencyGroup.groupObj;
            go.setSoftMaskObjs(this.renderOutputState.softMaskObjs);
            go.setFillOpacity(state.getFillOpacity());
            go.setStrokeOpacity(state.getStrokeOpacity());
            go.setBlendMode(state.getBlendMode());
            if (go.hasTransparency() && go.getGroupNum() != 0 && PdfAnnotList.isEnabled()) {
                go.setBlendMode(0);
            }
            go.setObjs(transparencyGroup.objs);
            addLoadingObj(go);
        }
        this.transparencyGroupStack = this.transparencyGroupStack.next;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void setSoftMask(GfxState state, float[] bbox, boolean alpha, Function transferFunc, GfxColor backdropColor) {
        if (this.transparencyGroupStack.objs.size() > 0) {
            this.renderOutputState.softMaskObjs = this.transparencyGroupStack.objs;
        }
        this.transparencyGroupStack = this.transparencyGroupStack.next;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void clearSoftMask(GfxState state) {
        this.renderOutputState.softMaskObjs = null;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void saveState(GfxState state) {
        RenderOutputState newRenderOutputState = new RenderOutputState();
        newRenderOutputState.clipBox = new XYRect(this.renderOutputState.clipBox);
        newRenderOutputState.clipPaths = this.renderOutputState.clipPaths;
        newRenderOutputState.softMaskObjs = this.renderOutputState.softMaskObjs;
        newRenderOutputState.fastTextFlags = this.renderOutputState.fastTextFlags;
        newRenderOutputState.next = this.renderOutputState;
        this.renderOutputState = newRenderOutputState;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void restoreState(GfxState state) {
        RenderOutputState tempRenderOutputState = this.renderOutputState;
        this.renderOutputState = this.renderOutputState.next;
        tempRenderOutputState.next = null;
        tempRenderOutputState.clipBox = null;
        tempRenderOutputState.clipPaths = null;
        tempRenderOutputState.softMaskObjs = null;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    boolean fastText() {
        return this.renderOutputState.fastTextFlags == 0;
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateCTM(GfxState state, float m11, float m12, float m21, float m22, float m31, float m32) {
        int[] ctm = state.getCTM();
        if (ctm[1] != 0 || ctm[2] != 0 || state.getRotate() != 0) {
            this.renderOutputState.fastTextFlags |= 1;
        } else {
            this.renderOutputState.fastTextFlags &= -2;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateFillColorSpace(GfxState state) {
        if (state.getFillColorSpace().isNonMarking()) {
            this.renderOutputState.fastTextFlags |= 256;
        } else {
            this.renderOutputState.fastTextFlags &= -257;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateStrokeColorSpace(GfxState state) {
        if (state.getStrokeColorSpace().isNonMarking()) {
            this.renderOutputState.fastTextFlags |= 512;
        } else {
            this.renderOutputState.fastTextFlags &= -513;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateFont(GfxState state) {
        GfxFont font = state.getFont();
        if (!(font instanceof Gfx8BitFont) || font.fontSrc == 3) {
            this.renderOutputState.fastTextFlags |= 2;
        } else {
            this.renderOutputState.fastTextFlags &= -3;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateTextMat(GfxState state) {
        float[] tm = state.getTextMat();
        if (tm[1] != 0.0f || tm[2] != 0.0f || tm[0] < 0.0f || tm[3] < 0.0f) {
            this.renderOutputState.fastTextFlags |= 8;
        } else {
            this.renderOutputState.fastTextFlags &= -9;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateCharSpace(GfxState state) {
        if (state.getCharSpace() != 0.0f) {
            this.renderOutputState.fastTextFlags |= 4;
        } else {
            this.renderOutputState.fastTextFlags &= -5;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateRender(GfxState state) {
        if (state.getRender() != 0) {
            this.renderOutputState.fastTextFlags |= 16;
        } else {
            this.renderOutputState.fastTextFlags &= -17;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateRise(GfxState state) {
        if (state.getRise() != 0.0f) {
            this.renderOutputState.fastTextFlags |= 32;
        } else {
            this.renderOutputState.fastTextFlags &= -33;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateWordSpace(GfxState state) {
        if (state.getWordSpace() != 0.0f) {
            this.renderOutputState.fastTextFlags |= 64;
        } else {
            this.renderOutputState.fastTextFlags &= -65;
        }
    }

    @Override // com.cerience.reader.pdf.OutputDev
    void updateHorizScaling(GfxState state) {
        if (state.getHorizScaling() != 1.0d) {
            this.renderOutputState.fastTextFlags |= 128;
        } else {
            this.renderOutputState.fastTextFlags &= -129;
        }
    }

    void beginRenderGroup(int type, int num) {
        if (PdfAnnotList.isEnabled()) {
            finalizeLoadingObjs();
            this.groupType = type;
            this.groupNum = num;
        }
    }

    void endRenderGroup() {
        if (PdfAnnotList.isEnabled()) {
            finalizeLoadingObjs();
            this.groupType = 0;
        }
    }

    private static class RenderOutputState {
        private XYRect clipBox;
        private Path[] clipPaths;
        private int fastTextFlags = 0;
        private RenderOutputState next;
        public Vector<RenderObj> softMaskObjs;

        RenderOutputState() {
        }

        void addClipPath(Path clipPathA, short styleA) {
            if ((styleA & 1) != 0) {
                if ((styleA & 4) != 0) {
                    clipPathA.setFillType(Path.FillType.EVEN_ODD);
                } else {
                    clipPathA.setFillType(Path.FillType.WINDING);
                }
            }
            if (this.clipPaths == null) {
                this.clipPaths = new Path[1];
                this.clipPaths[0] = clipPathA;
                return;
            }
            Path[] oldClipPaths = this.clipPaths;
            int numPaths = this.clipPaths.length + 1;
            this.clipPaths = new Path[numPaths];
            for (int pathCount = 0; pathCount < numPaths - 1; pathCount++) {
                this.clipPaths[pathCount] = oldClipPaths[pathCount];
            }
            this.clipPaths[numPaths - 1] = clipPathA;
        }

        Path[] getClipPathPaths() {
            return this.clipPaths;
        }
    }

    public Vector<RenderObj> getLoadingObjs() {
        return this.loadingObjs;
    }

    public void setLoadingObjs(Vector<RenderObj> objs) {
        this.lastTextObj = null;
        this.smallImageObjs = null;
        this.loadingObjs = objs;
    }

    public void addLoadingObj(RenderObj obj) {
        Vector<RenderObj> objsList = this.loadingObjs;
        if (this.groupType == 1 && PdfAnnotList.isEnabled()) {
            obj.setGroupNum(this.groupNum);
            if (this.transparencyGroupStack == null || !this.transparencyGroupStack.inTransparency) {
                objsList = this.annotationObjs;
            }
        }
        if (this.lastTextObj != null) {
            objsList.addElement(this.lastTextObj);
        }
        if (this.smallImageObjs != null) {
            addSmallImages();
        }
        if (obj instanceof TextObj) {
            this.lastTextObj = (TextObj) obj;
        } else {
            this.lastTextObj = null;
            objsList.addElement(obj);
        }
    }

    private TextObj getLastTextObj() {
        return this.lastTextObj;
    }

    private void removeLastTextObj() {
        this.lastTextObj = null;
    }

    void finalizeLoadingObjs() {
        if (this.lastTextObj != null) {
            boolean inTransparency = this.transparencyGroupStack != null && this.transparencyGroupStack.inTransparency;
            if (this.groupType == 1 && !inTransparency && PdfAnnotList.isEnabled()) {
                this.annotationObjs.addElement(this.lastTextObj);
            } else {
                this.loadingObjs.addElement(this.lastTextObj);
            }
            this.lastTextObj = null;
        }
        if (this.smallImageObjs != null) {
            addSmallImages();
        }
    }

    void addSmallImages() {
        int lastImage;
        int newDirection;
        int numImages = this.smallImageObjs.size();
        for (int imagesProcessed = 0; imagesProcessed < numImages; imagesProcessed = lastImage + 1) {
            int firstImage = imagesProcessed;
            lastImage = firstImage;
            try {
                ImageObj imgObj = this.smallImageObjs.get(firstImage);
                XYRect clipBox = imgObj.userClipBox;
                Path[] clipPaths = imgObj.getUserClipPaths();
                float xScale = imgObj.encImgObj.getWidth() / imgObj.userBBox.width;
                XYRect userBBox = new XYRect(imgObj.userBBox);
                boolean bSame = true;
                ImageObj prevImgObj = imgObj;
                int direction = 0;
                while (bSame && lastImage < numImages - 1) {
                    ImageObj imgObj2 = this.smallImageObjs.get(lastImage + 1);
                    if (imgObj2.userBBox.f167y > prevImgObj.userBBox.f167y) {
                        newDirection = 1;
                    } else {
                        newDirection = imgObj2.userBBox.f167y < prevImgObj.userBBox.f167y ? -1 : 0;
                    }
                    if (clipBox != imgObj2.userClipBox || clipPaths != imgObj2.getUserClipPaths() || imgObj2.userBBox.f167y > prevImgObj.userBBox.f167y + userBBox.height || imgObj2.userBBox.f167y + imgObj2.userBBox.height < prevImgObj.userBBox.f167y) {
                        bSame = false;
                    } else if (newDirection != direction && direction != 0 && newDirection != 0) {
                        bSame = false;
                    }
                    if (bSame) {
                        xScale = Math.min(xScale, imgObj2.userBBox.width / imgObj2.encImgObj.getWidth());
                        userBBox.union(imgObj2.userBBox);
                        lastImage++;
                        prevImgObj = imgObj2;
                        if (newDirection != 0) {
                            direction = newDirection;
                        }
                    }
                }
                if (lastImage != firstImage) {
                    int[] yLocs = new int[(lastImage - firstImage) + 1];
                    ImageObj prevImgObj2 = this.smallImageObjs.get(firstImage);
                    ImageObj prevImgObj3 = prevImgObj2;
                    int imgBitmapHeight = 1;
                    for (int i = firstImage + 1; i <= lastImage; i++) {
                        ImageObj imgObj3 = this.smallImageObjs.get(i);
                        if (direction >= 0) {
                            if (imgObj3.userBBox.f167y > prevImgObj3.userBBox.f167y) {
                                imgBitmapHeight++;
                            }
                            yLocs[i - firstImage] = imgBitmapHeight - 1;
                        } else {
                            if (imgObj3.userBBox.f167y < prevImgObj3.userBBox.f167y) {
                                imgBitmapHeight++;
                            }
                            yLocs[i - firstImage] = imgBitmapHeight - 1;
                        }
                        prevImgObj3 = imgObj3;
                    }
                    if (direction == -1) {
                        for (int i2 = firstImage; i2 <= lastImage; i2++) {
                            yLocs[i2 - firstImage] = (imgBitmapHeight - yLocs[i2 - firstImage]) - 1;
                        }
                    }
                    int imgBitmapWidth = (int) ((userBBox.width * xScale) + 0.5f);
                    int[] buf = new int[imgBitmapWidth];
                    Bitmap imgBitmap = Bitmap.createBitmap(imgBitmapWidth, imgBitmapHeight, Bitmap.Config.ARGB_8888);
                    imgBitmap.eraseColor(0);
                    for (int i3 = firstImage; i3 <= lastImage; i3++) {
                        ImageObj imgObj4 = this.smallImageObjs.get(i3);
                        EncImageObj encImgObj = imgObj4.encImgObj;
                        if (encImgObj != null) {
                            EncodedImage encImg = encImgObj.getEncodedImage();
                            if (encImg == null) {
                                EncodedImage encImg2 = encImgObj.makeEncodedImage(this.pdfObserver, imgObj4.userBBox.width, imgObj4.userBBox.height, 1, 1, 0, 0);
                                encImgObj.setEncodedImage(encImg2);
                                Bitmap smallBitmap = encImgObj.getBitmap();
                                if (smallBitmap != null) {
                                    int w = encImgObj.getWidth();
                                    int x = (int) (((imgObj4.userBBox.f166x - userBBox.f166x) * xScale) + 0.5f);
                                    int y = yLocs[i3 - firstImage];
                                    int w2 = (int) ((imgObj4.userBBox.width * xScale) + 0.5f);
                                    if (w2 < 1) {
                                        w2 = 1;
                                    }
                                    if (w == w2) {
                                        if (x + w > imgBitmapWidth) {
                                            w = imgBitmapWidth - x;
                                        }
                                        smallBitmap.getPixels(buf, 0, w, 0, 0, w, 1);
                                    } else {
                                        w = w2;
                                        if (x + w > imgBitmapWidth) {
                                            w = imgBitmapWidth - x;
                                        }
                                        Bitmap tempBitmap = Bitmap.createScaledBitmap(smallBitmap, w, 1, false);
                                        tempBitmap.getPixels(buf, 0, w, 0, 0, w, 1);
                                    }
                                    imgBitmap.setPixels(buf, 0, imgBitmapWidth, x, y, w, 1);
                                }
                            }
                        }
                    }
                    EncodedImage encImg3 = new EncodedImage(imgBitmap, Bitmap.CompressFormat.PNG, 100, imgBitmap.getWidth(), imgBitmap.getHeight(), 1, 1, true);
                    GfxColorSpace colorSpace = new GfxDeviceRGBColorSpace();
                    int[] transform = {userBBox.width, 0, 0, userBBox.height, userBBox.f166x, userBBox.f167y};
                    GfxImageColorMap colorMap = new GfxImageColorMap(8, null, colorSpace);
                    EncImageObj encImgObj2 = new EncImageObj(null, userBBox.width, userBBox.height, colorMap, null, false, false, 0, null, 0, 0);
                    encImgObj2.setEncodedImage(encImg3);
                    ImageObj newImgObj = new ImageObj(userBBox, userBBox.f166x, userBBox.f167y, encImgObj2, transform, clipBox, clipPaths, null);
                    if (this.pdfRender != null) {
                        this.pdfRender.addToCache(newImgObj, this.pdfObserver);
                    }
                    this.loadingObjs.addElement(newImgObj);
                    for (int i4 = firstImage; i4 <= lastImage; i4++) {
                        ImageObj imgObj5 = this.smallImageObjs.get(i4);
                        EncImageObj encImgObj3 = imgObj5.encImgObj;
                        if (encImgObj3 != null) {
                            encImgObj3.clearEncodedImage();
                            imgObj5.encImgObj = null;
                        }
                    }
                } else {
                    ImageObj imgObj6 = this.smallImageObjs.get(firstImage);
                    if (this.pdfRender != null) {
                        this.pdfRender.addToCache(imgObj6, this.pdfObserver);
                    }
                    this.loadingObjs.addElement(imgObj6);
                }
            } catch (Exception e) {
                for (int i5 = imagesProcessed; i5 < numImages; i5++) {
                    ImageObj imgObj7 = this.smallImageObjs.get(i5);
                    if (this.pdfRender != null) {
                        this.pdfRender.addToCache(imgObj7, this.pdfObserver);
                    }
                    this.loadingObjs.addElement(imgObj7);
                }
                this.smallImageObjs = null;
            }
        }
        this.smallImageObjs = null;
    }
}
