package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.Gfx8BitFont;
import com.cerience.reader.pdf.GfxFont;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class TextObj extends RenderObj {
    private static final char CJK_MIN = 12352;
    private static final int TO_INITIALARRAYSIZE = 16;
    public int arrayCapacity;
    public char direction;
    public FontObj fontObj;
    public int glyphArraySize;
    public char[] glyphBuf;
    public char[] text;
    public int textArraySize;
    public char wMode;
    public int[] xyUserPts;

    public TextObj(XYRect bboxA, int colorA, boolean bFilledA, boolean bStrokedA, int strokeColorA, float strokeWidthA, int fontSizeA, int AA, int BA, int CA, int DA, int rotationA, char directionA, GfxFont gfxFont, CpdfRender pdfRender) {
        super(bboxA, colorA, null, null, null);
        this.text = new char[16];
        this.glyphBuf = new char[16];
        this.xyUserPts = new int[32];
        this.textArraySize = 0;
        this.glyphArraySize = 0;
        this.arrayCapacity = 16;
        this.direction = directionA;
        this.wMode = (char) gfxFont.getWMode();
        int hashCode = FontObj.makeHashCode(fontSizeA, colorA, bFilledA, bStrokedA, strokeColorA, strokeWidthA, AA, BA, CA, DA, rotationA, gfxFont);
        this.fontObj = pdfRender.fontObjCacheGet(hashCode);
        if (this.fontObj == null) {
            this.fontObj = new FontObj(fontSizeA, colorA, bFilledA, bStrokedA, strokeColorA, strokeWidthA, AA, BA, CA, DA, rotationA, gfxFont, hashCode);
            pdfRender.fontObjCachePut(hashCode, this.fontObj);
        }
    }

    public TextObj(XYRect bboxA, FontObj fontObjA) {
        super(bboxA, fontObjA.color, null, null, null);
        this.text = new char[16];
        this.glyphBuf = new char[16];
        this.xyUserPts = new int[32];
        this.textArraySize = 0;
        this.glyphArraySize = 0;
        this.arrayCapacity = 16;
        this.fontObj = fontObjA;
    }

    @Override // com.cerience.reader.render.RenderObj
    public int getObjSize() {
        int size = super.getObjSize();
        return size + 36 + (this.text.length * 2) + 16 + (this.glyphBuf.length * 2) + 16 + (this.xyUserPts.length * 4) + 16;
    }

    public void addChar(char ch, char glyph, int x, int y) {
        int xySize = this.glyphArraySize * 2;
        if (this.textArraySize == this.arrayCapacity || this.glyphArraySize == this.arrayCapacity) {
            this.arrayCapacity *= 2;
            char[] newCharArray = new char[this.arrayCapacity];
            System.arraycopy(this.text, 0, newCharArray, 0, this.textArraySize);
            this.text = newCharArray;
            char[] newCharArray2 = new char[this.arrayCapacity];
            System.arraycopy(this.glyphBuf, 0, newCharArray2, 0, this.glyphArraySize);
            this.glyphBuf = newCharArray2;
            int[] newIntArray = new int[this.arrayCapacity * 2];
            System.arraycopy(this.xyUserPts, 0, newIntArray, 0, xySize);
            this.xyUserPts = newIntArray;
        }
        char[] cArr = this.text;
        int i = this.textArraySize;
        this.textArraySize = i + 1;
        cArr[i] = ch;
        this.glyphBuf[this.glyphArraySize] = glyph;
        this.xyUserPts[xySize] = x;
        this.xyUserPts[xySize + 1] = y;
        this.glyphArraySize++;
    }

    public void addStringFast(char[] chars, char[] glyphs, int[] xyPts, int numChars) {
        int xySize = this.glyphArraySize * 2;
        if (this.textArraySize + numChars > this.arrayCapacity || this.glyphArraySize + numChars > this.arrayCapacity) {
            if (this.textArraySize >= this.glyphArraySize) {
                this.arrayCapacity = this.textArraySize + numChars;
            } else {
                this.arrayCapacity = this.glyphArraySize + numChars;
            }
            char[] newArray = new char[this.arrayCapacity];
            System.arraycopy(this.text, 0, newArray, 0, this.textArraySize);
            this.text = newArray;
            char[] newArray2 = new char[this.arrayCapacity];
            System.arraycopy(this.glyphBuf, 0, newArray2, 0, this.glyphArraySize);
            this.glyphBuf = newArray2;
            int[] newIntArray = new int[this.arrayCapacity * 2];
            System.arraycopy(this.xyUserPts, 0, newIntArray, 0, xySize);
            this.xyUserPts = newIntArray;
        }
        System.arraycopy(chars, 0, this.text, this.textArraySize, numChars);
        this.textArraySize += numChars;
        System.arraycopy(glyphs, 0, this.glyphBuf, this.glyphArraySize, numChars);
        System.arraycopy(xyPts, 0, this.xyUserPts, xySize, numChars * 2);
        this.glyphArraySize += numChars;
    }

    public void finish(int x, int y) {
        if (this.direction == 180 && this.xyUserPts[(this.textArraySize - 1) * 2] > this.xyUserPts[0]) {
            this.direction = (char) 0;
        }
        if (this.direction == 0) {
            if (x <= this.userBBox.f166x + this.userBBox.width) {
                this.userBBox.width += this.fontObj.fontSize;
            } else {
                this.userBBox.width = (x - this.userBBox.f166x) + 1;
            }
            if (this.userBBox.height == 0) {
                this.userBBox.height = this.fontObj.fontSize;
                return;
            }
            return;
        }
        if (this.direction == 'Z') {
            this.userBBox.height = (y - this.userBBox.f167y) + 1;
            if (this.userBBox.width == 0) {
                this.userBBox.width = this.fontObj.fontSize;
                return;
            }
            return;
        }
        if (this.direction == 180) {
            this.userBBox.width = ((this.userBBox.f166x + this.userBBox.width) - x) + 1;
            this.userBBox.f166x = x;
            return;
        }
        if (this.direction == 270) {
            this.userBBox.height = ((this.userBBox.f167y + this.userBBox.height) - y) + 1;
            this.userBBox.f167y = y;
            return;
        }
        if (x > this.userBBox.f166x) {
            this.userBBox.width = (x - this.userBBox.f166x) + 10;
        } else {
            int savedX = this.userBBox.f166x;
            this.userBBox.f166x = (x - this.userBBox.width) - 10;
            this.userBBox.width = ((this.userBBox.width + savedX) - (x - this.userBBox.width)) + 20;
        }
        if (y > this.userBBox.f167y + this.userBBox.height) {
            this.userBBox.height = (y - this.userBBox.f167y) + 10;
            return;
        }
        int savedY = this.userBBox.f167y;
        this.userBBox.f167y = (y - this.userBBox.height) - 10;
        this.userBBox.height = ((this.userBBox.height + savedY) - (y - this.userBBox.height)) + 20;
    }

    @Override // com.cerience.reader.render.RenderObj
    public void render(RenderComps renderComps) {
        int devFillColor;
        int devStrokeColor;
        if (XYRect.intersects(this.userBBox, renderComps.userClip)) {
            int[] transform = new int[6];
            int iTenThouToFP = Fixed32.tenThouToFP((renderComps.scaleNumerator * 10000) / renderComps.scaleDenominator);
            transform[3] = iTenThouToFP;
            transform[0] = iTenThouToFP;
            int fontSrc = this.fontObj.gfxFont.getFontSrc();
            if (this.fontObj.gfxFont.bHintedFont) {
                for (int i = 0; i < this.textArraySize; i++) {
                    if (this.text[i] >= 12352) {
                        fontSrc = 4;
                        break;
                    }
                }
            }
            Canvas c = renderComps.canvas;
            Paint p = renderComps.paint;
            p.setAntiAlias(true);
            p.setXfermode(null);
            p.setPathEffect(null);
            p.setAlpha(MotionEventCompat.ACTION_MASK);
            boolean bFill = (this.fontObj.style & 16) != 0;
            boolean bStroke = (this.fontObj.style & 32) != 0;
            if (this.extraParms != null) {
                setPaintExtraParms(p, renderComps);
                if (!getFlag((char) 2)) {
                    if ((!bFill || getFlag((char) 4)) && (!bStroke || getFlag('\b'))) {
                        return;
                    }
                } else {
                    return;
                }
            }
            p.setStyle(Paint.Style.FILL);
            c.save();
            if (renderComps.colorMode.backColor == -1) {
                if (fontSrc == 3) {
                    devFillColor = this.fontObj.color;
                    devStrokeColor = devFillColor;
                } else {
                    devFillColor = this.color;
                    devStrokeColor = this.fontObj.strokeColor;
                }
            } else {
                devFillColor = renderComps.colorMode.foreColor & ViewCompat.MEASURED_SIZE_MASK;
                devStrokeColor = devFillColor;
            }
            float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
            float adjStrokeWidth = this.fontObj.strokeWidth * scale;
            if (!bFill && adjStrokeWidth < 1.0f) {
                adjStrokeWidth = 1.0f;
            }
            if (this.userClipBox != null || this.userClipPaths != null) {
                Matrix matrix = new Matrix();
                matrix.setScale(scale, scale);
                matrix.postTranslate(renderComps.translateX, renderComps.translateY);
                if (this.userClipBox != null) {
                    RectF devClipBox = this.userClipBox.getRectF();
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
            }
            if (fontSrc == 4 || this.fontObj.bUseSystemFont) {
                renderSystemFont(p, c, renderComps, transform, bStroke, bFill, devFillColor, devStrokeColor, adjStrokeWidth);
            } else if (fontSrc == 1 || fontSrc == 2) {
                renderEmbeddedFont(p, c, renderComps, transform, bStroke, bFill, devFillColor, devStrokeColor, adjStrokeWidth);
            } else if (fontSrc == 3) {
                renderType3Font(p, c, renderComps, transform, devFillColor);
            }
            c.restore();
        }
    }

    private void renderEmbeddedFont(Paint p, Canvas c, RenderComps renderComps, int[] transform, boolean bStroke, boolean bFill, int devFillColor, int devStrokeColor, float adjStrokeWidth) {
        int fontPixHeight;
        if (transform[3] != 0) {
            fontPixHeight = ((this.fontObj.fontSize * transform[3]) + 5000) / 10000;
        } else {
            fontPixHeight = ((this.fontObj.fontSize * transform[1]) + 5000) / 10000;
        }
        if (fontPixHeight < 1) {
            fontPixHeight = fontPixHeight < 0 ? -fontPixHeight : 1;
        }
        int clipRectX = renderComps.devClip.f166x;
        int clipRectXEnd = clipRectX + renderComps.devClip.width;
        int charClipWidth = fontPixHeight * 3;
        int j = 0;
        Matrix matrix = null;
        Path scaledPath = null;
        p.setColor((-16777216) | devFillColor);
        boolean bHasTransparency = hasTransparency();
        GfxFont gfxFont = this.fontObj.gfxFont;
        Path[] glyphPaths = gfxFont.glyphPaths;
        int[] charToGlyphTable = gfxFont.charToGlyphTable;
        for (int i = 0; i < this.glyphArraySize; i++) {
            char ch = this.glyphBuf[i];
            int j2 = j + 1;
            int x = ((this.xyUserPts[j] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateX;
            j = j2 + 1;
            int y = ((this.xyUserPts[j2] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateY;
            if (x + charClipWidth > clipRectX && x - fontPixHeight < clipRectXEnd) {
                if (ch < charToGlyphTable.length) {
                    int glyphIndex = charToGlyphTable[ch];
                    synchronized (gfxFont.glyphPathLoaded) {
                        if (!gfxFont.glyphPathLoaded[glyphIndex]) {
                            gfxFont.loadGlyphPath(glyphIndex);
                        }
                    }
                    Path path = glyphPaths[glyphIndex];
                    if (path != null) {
                        int[] fontTransform = this.fontObj.baseTransform;
                        if (matrix == null) {
                            matrix = new Matrix();
                            float fontScale = fontPixHeight / gfxFont.glyphBoxHeight;
                            float[] values = {(fontTransform[0] * fontScale) / 100.0f, ((-fontScale) * fontTransform[2]) / 100.0f, 0.0f, (fontTransform[1] * fontScale) / 100.0f, ((-fontScale) * fontTransform[3]) / 100.0f, 0.0f, 0.0f, 0.0f, 1.0f};
                            matrix.setValues(values);
                        }
                        if (scaledPath == null) {
                            scaledPath = new Path();
                        }
                        path.transform(matrix, scaledPath);
                        scaledPath.offset(x, y);
                        if (bFill) {
                            if (bHasTransparency) {
                                p.setAlpha(this.extraParms.fillOpacity);
                            }
                            c.drawPath(scaledPath, p);
                        }
                        if (bStroke) {
                            p.setStrokeWidth(adjStrokeWidth);
                            p.setColor((-16777216) | devStrokeColor);
                            if (bHasTransparency) {
                                p.setAlpha(this.extraParms.strokeOpacity);
                            }
                            p.setStyle(Paint.Style.STROKE);
                            c.drawPath(scaledPath, p);
                            p.setStyle(Paint.Style.FILL);
                            p.setColor((-16777216) | devFillColor);
                        }
                    }
                } else {
                    this.fontObj.gfxFont.setFontSrc(4);
                    renderSystemFont(p, c, renderComps, transform, bStroke, bFill, devFillColor, devStrokeColor, adjStrokeWidth);
                    return;
                }
            }
        }
    }

    private void renderSystemFont(Paint p, Canvas c, RenderComps renderComps, int[] transform, boolean bStroke, boolean bFill, int devFillColor, int devStrokeColor, float adjStrokeWidth) {
        int fontPixHeight;
        int rotation = this.fontObj.rotation;
        if (transform[3] != 0) {
            fontPixHeight = ((this.fontObj.fontSize * transform[3]) + 5000) / 10000;
        } else {
            fontPixHeight = ((this.fontObj.fontSize * transform[1]) + 5000) / 10000;
        }
        if (fontPixHeight < 1) {
            fontPixHeight = fontPixHeight < 0 ? -fontPixHeight : 1;
        }
        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(fontPixHeight);
        boolean bItalic = (this.fontObj.style & 2) != 0;
        if (bItalic) {
            p.setTextSkewX(-0.25f);
        }
        char minChar = 65535;
        char maxChar = 0;
        for (int i = 0; i < this.textArraySize; i++) {
            if (this.text[i] < minChar && this.text[i] > ' ') {
                minChar = this.text[i];
            }
            if (this.text[i] > maxChar) {
                maxChar = this.text[i];
            }
        }
        float[] sysFontWidths = null;
        float[] gfxFontWidths = null;
        if (minChar <= 255) {
            sysFontWidths = new float[this.textArraySize];
            gfxFontWidths = new float[this.textArraySize];
            p.getTextWidths(this.text, 0, this.textArraySize, sysFontWidths);
            this.fontObj.gfxFont.getGlyphWidths(this.glyphBuf, 0, this.textArraySize, fontPixHeight, gfxFontWidths);
        }
        if (((this.fontObj.gfxFont instanceof Gfx8BitFont) || maxChar < 256) && !this.fontObj.gfxFont.isSymbolic() && this.fontObj.gfxFont.isSerif()) {
            p.setTypeface(Typeface.SERIF);
        }
        Path textPath = null;
        char[] charPath = null;
        if (rotation != 0) {
            textPath = new Path();
            charPath = new char[1];
        }
        boolean bHasTransparency = hasTransparency();
        boolean bFillAndStrokeTogether = bStroke && devFillColor == devStrokeColor;
        if (bFillAndStrokeTogether && bHasTransparency && this.extraParms.fillOpacity != this.extraParms.strokeOpacity) {
            bFillAndStrokeTogether = false;
        }
        if (bFill) {
            p.setColor((-16777216) | devFillColor);
            if (bHasTransparency) {
                p.setAlpha(this.extraParms.fillOpacity);
            }
            if (bFillAndStrokeTogether) {
                p.setStrokeWidth(adjStrokeWidth);
                p.setStyle(Paint.Style.FILL_AND_STROKE);
            } else {
                p.setStyle(Paint.Style.FILL);
            }
            int j = 0;
            for (int i2 = 0; i2 < this.textArraySize; i2++) {
                int j2 = j + 1;
                int x = ((this.xyUserPts[j] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateX;
                j = j2 + 1;
                int y = ((this.xyUserPts[j2] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateY;
                float textScale = 1.0f;
                if (this.text[i2] > ' ') {
                    if (this.text[i2] <= 255) {
                        float diff = gfxFontWidths[i2] - sysFontWidths[i2];
                        if (diff < -0.5d) {
                            textScale = gfxFontWidths[i2] / sysFontWidths[i2];
                        } else if (diff >= 2.0f) {
                            int delta = (int) (diff / 2.0f);
                            if (rotation == 0) {
                                x += delta;
                            } else if (rotation == 90) {
                                y += delta;
                            } else if (rotation == 180) {
                                x -= delta;
                            } else if (rotation == 270) {
                                y -= delta;
                            }
                        }
                    }
                    p.setTextScaleX(textScale);
                    if (rotation == 0) {
                        c.drawText(this.text, i2, 1, x, y, p);
                    } else {
                        textPath.rewind();
                        textPath.moveTo(x, y);
                        int x2 = x + (this.fontObj.baseTransform[0] * 100);
                        int y2 = y + (this.fontObj.baseTransform[1] * 100);
                        textPath.lineTo(x2, y2);
                        charPath[0] = this.text[i2];
                        c.drawTextOnPath(charPath, 0, 1, textPath, 0.0f, 0.0f, p);
                    }
                }
            }
        }
        if (bStroke && !bFillAndStrokeTogether) {
            p.setStrokeWidth(adjStrokeWidth);
            p.setColor((-16777216) | devStrokeColor);
            if (hasTransparency()) {
                p.setAlpha(this.extraParms.strokeOpacity);
            }
            p.setStyle(Paint.Style.STROKE);
            int j3 = 0;
            for (int i3 = 0; i3 < this.textArraySize; i3++) {
                int j4 = j3 + 1;
                int x3 = ((this.xyUserPts[j3] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateX;
                j3 = j4 + 1;
                int y3 = ((this.xyUserPts[j4] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateY;
                float textScale2 = 1.0f;
                if (this.text[i3] <= 255 && this.text[i3] > ' ') {
                    float diff2 = gfxFontWidths[i3] - sysFontWidths[i3];
                    if (diff2 < -0.5d) {
                        textScale2 = gfxFontWidths[i3] / sysFontWidths[i3];
                    } else if (diff2 >= 2.0f) {
                        int delta2 = (int) (diff2 / 2.0f);
                        if (rotation == 0) {
                            x3 += delta2;
                        } else if (rotation == 90) {
                            y3 += delta2;
                        } else if (rotation == 180) {
                            x3 -= delta2;
                        } else if (rotation == 270) {
                            y3 -= delta2;
                        }
                    }
                }
                p.setTextScaleX(textScale2);
                if (rotation == 0) {
                    c.drawText(this.text, i3, 1, x3, y3, p);
                } else {
                    textPath.rewind();
                    textPath.moveTo(x3, y3);
                    int x4 = x3 + (this.fontObj.baseTransform[0] * 100);
                    int y4 = y3 + (this.fontObj.baseTransform[1] * 100);
                    textPath.lineTo(x4, y4);
                    charPath[0] = this.text[i3];
                    c.drawTextOnPath(charPath, 0, 1, textPath, 0.0f, 0.0f, p);
                }
            }
        }
        p.setStyle(Paint.Style.FILL);
        p.setTextScaleX(1.0f);
        if (bItalic) {
            p.setTextSkewX(0.0f);
        }
    }

    private void renderType3Font(Paint p, Canvas c, RenderComps renderComps, int[] transform, int devFillColor) {
        int fontPixHeight;
        Gfx8BitFont gfxFont = (Gfx8BitFont) this.fontObj.gfxFont;
        synchronized (gfxFont.glyphObjs) {
            if (transform[3] != 0) {
                fontPixHeight = ((this.fontObj.fontSize * transform[3]) + 5000) / 10000;
            } else {
                fontPixHeight = ((this.fontObj.fontSize * transform[1]) + 5000) / 10000;
            }
            if (fontPixHeight < 1) {
                fontPixHeight = fontPixHeight < 0 ? -fontPixHeight : 1;
            }
            gfxFont.makeType3Bitmaps(this.glyphBuf, this.glyphArraySize, devFillColor);
            int[] fontTransform = this.fontObj.baseTransform;
            Matrix matrix = new Matrix();
            float fontScale = fontPixHeight / this.fontObj.gfxFont.glyphBoxHeight;
            float[] values = {(fontTransform[0] * fontScale) / 100.0f, ((-fontScale) * fontTransform[2]) / 100.0f, 0.0f, (fontTransform[1] * fontScale) / 100.0f, ((-fontScale) * fontTransform[3]) / 100.0f, 0.0f, 0.0f, 0.0f, 1.0f};
            p.setAntiAlias(true);
            if (hasTransparency()) {
                p.setAlpha(this.extraParms.fillOpacity);
            }
            int j = 0;
            for (int i = 0; i < this.glyphArraySize; i++) {
                char ch = this.glyphBuf[i];
                int j2 = j + 1;
                int x = ((this.xyUserPts[j] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateX;
                j = j2 + 1;
                int y = ((this.xyUserPts[j2] * renderComps.scaleNumerator) / renderComps.scaleDenominator) + renderComps.translateY;
                if (ch < 256 && gfxFont.charProcType[ch] == 2) {
                    Vector<RenderObj> ros = gfxFont.glyphObjs[ch].renderObjs;
                    Enumeration<RenderObj> en1 = ros.elements();
                    while (en1.hasMoreElements()) {
                        RenderObj ro = en1.nextElement();
                        if (ro instanceof ImageObj) {
                            ImageObj imageObj = (ImageObj) ro;
                            p.setColor(imageObj.color | (-16777216));
                            Bitmap bm = imageObj.encImgObj.getBitmap();
                            matrix.setValues(values);
                            matrix.preScale((imageObj.transform[0] / bm.getWidth()) / 100.0f, (imageObj.transform[3] / bm.getHeight()) / 100.0f);
                            matrix.postTranslate(x + (((imageObj.ulx * fontScale) * fontTransform[0]) / 100.0f), y - (((imageObj.uly * fontScale) * fontTransform[3]) / 100.0f));
                            c.drawBitmap(bm, matrix, p);
                        } else if (ro instanceof PathObj) {
                            PathObj pathObj = (PathObj) ro;
                            if (pathObj.userPath != null) {
                                boolean bFill = (pathObj.pathFlags & 1) != 0;
                                boolean bStroke = (pathObj.pathFlags & 2) != 0;
                                p.setColor(pathObj.color | (-16777216));
                                if (!bStroke) {
                                    p.setStyle(Paint.Style.FILL);
                                } else {
                                    float adjStrokeWidth = pathObj.userLineWidth * fontScale;
                                    if (adjStrokeWidth < 1.0f) {
                                        adjStrokeWidth = 1.0f;
                                    }
                                    p.setStrokeWidth(adjStrokeWidth);
                                    if (!bFill) {
                                        p.setStyle(Paint.Style.STROKE);
                                    } else {
                                        p.setStyle(Paint.Style.FILL_AND_STROKE);
                                    }
                                }
                                matrix.setValues(values);
                                Path scaledPath = new Path();
                                pathObj.userPath.transform(matrix, scaledPath);
                                scaledPath.offset(x, y);
                                c.drawPath(scaledPath, p);
                            }
                        }
                    }
                }
            }
        }
    }

    public String toString() {
        return this.text.toString();
    }

    public char[] getStringBuffer() {
        char[] buf = new char[this.textArraySize];
        System.arraycopy(this.text, 0, buf, 0, this.textArraySize);
        return buf;
    }

    public char[] getGlyphBuffer() {
        char[] buf = new char[this.glyphArraySize];
        System.arraycopy(this.glyphBuf, 0, buf, 0, this.glyphArraySize);
        return buf;
    }

    public int getUserPtsSize() {
        return this.glyphArraySize * 2;
    }

    public int getFontSize() {
        return this.fontObj.fontSize;
    }

    public int getColor() {
        return this.color;
    }

    public int[] getXYUserPts() {
        int xySize = this.glyphArraySize * 2;
        int[] buf = new int[xySize];
        System.arraycopy(this.xyUserPts, 0, buf, 0, xySize);
        return buf;
    }
}
