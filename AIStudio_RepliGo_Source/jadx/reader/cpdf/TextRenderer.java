package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.util.Pair;
import com.cerience.reader.app.Account;
import com.cerience.reader.blocker.CharObj;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.GfxFont;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class TextRenderer extends WidgetRenderer {
    protected static final int ALIGN_BOTTOM = 32;
    protected static final int ALIGN_CENTER = 1;
    protected static final int ALIGN_LEFT = 0;
    protected static final int ALIGN_MIDDLE = 16;
    protected static final int ALIGN_RIGHT = 2;
    protected static final int ALIGN_TOP = 0;
    protected int align;
    protected boolean allowAnnotResize;
    protected boolean autoFontSizing;
    protected Vector<CharObj> charObjs;
    protected List<Pair<Float, Float>> combSegments;
    protected PdfFont font;

    TextRenderer(PdfWidgetAnnot widget) {
        super(widget);
        this.charObjs = new Vector<>();
        int quadding = widget.getField().getQuadding();
        this.align = quadding == -1 ? 0 : quadding;
        float fontSize = widget.getFontSize();
        if (fontSize == 0.0f) {
            this.autoFontSizing = true;
            fontSize = calcAutoFontSize();
        }
        this.font = createFont(widget.getFontName(), fontSize, widget.getTextColor().intValue());
    }

    PdfFont createFont(String name, float fontSize, int color) {
        GfxFont gfxFont = null;
        CpdfRender pdfRender = this.widget.annotList.getPdfRender();
        if (this.font != null && this.font.getShortName().equals(name)) {
            gfxFont = this.font.fontObj.gfxFont;
        } else {
            FontObj fontObj = pdfRender.fontObjCacheGet(name);
            if (fontObj != null) {
                gfxFont = fontObj.gfxFont;
            } else {
                ParseObject.ParseIndirect rsrcs = this.widget.findFormFontResource(name);
                if (rsrcs != null) {
                    PDFRef ref = (PDFRef) rsrcs.getXpdfObj();
                    gfxFont = PdfFont.makeGfxFont(this.widget.xref, ref, name);
                }
            }
        }
        if (gfxFont != null) {
            return PdfFont.createInstance(gfxFont, fontSize, color, pdfRender);
        }
        return PdfFont.createInstance(name, fontSize, color, pdfRender);
    }

    public void recalcFontSize() {
        this.font = createFont(this.widget.getFontName(), calcAutoFontSize(), this.widget.getTextColor().intValue());
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    protected float calcAutoFontSize() {
        XYRect textR = getTextRect();
        float fieldHeight = textR.height * 0.24f;
        float fieldWidth = textR.width * 0.24f;
        float fontSize = fieldHeight * 0.7f;
        if (fontSize < 4.0f) {
            fontSize = 4.0f;
        }
        PdfField field = this.widget.getField();
        if (field.isCombField()) {
            fieldWidth /= field.getMaxLength();
        }
        if (fieldWidth < fieldHeight) {
            fontSize = fieldWidth * 0.75f;
        }
        if ((field.getType() == 3 || field.flagIsSet(4096)) && fontSize > 12.0f) {
            return 12.0f;
        }
        return fontSize;
    }

    protected float calcAutoFontSize(int rectDim, int textDim) {
        return (this.font.size * rectDim) / textDim;
    }

    public int getFontHeight() {
        return this.font.getFontHeight();
    }

    public int getLineSpacing() {
        return this.font.getLineSpacing(0);
    }

    protected float getLeading() {
        return 1.2f;
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    String getFontRsrcName() {
        return this.font.fontObj.gfxFont.rsrcName;
    }

    void setAllowGrow(boolean allowAnnotResize) {
        this.allowAnnotResize = allowAnnotResize;
    }

    public XYRect getTextRect() {
        XYRect devR = this.widget.getDevRect();
        int xPad = getHorzTextPad();
        int yPad = getVertTextPad();
        return new XYRect(devR.f166x + xPad, devR.f167y + yPad, devR.width - (xPad * 2), devR.height - (yPad * 2));
    }

    public XYRect getCharObjRect(int pos) {
        Vector<CharObj> chObjs = getCharObjs();
        if (chObjs.size() == 0) {
            XYRect textR = getTextRect();
            PdfField field = this.widget.getField();
            if (field.flagIsSet(16777216) || field.flagIsClear(4096)) {
                int left = textR.f166x;
                if (field.isCombField()) {
                    XYRect devR = this.widget.getDevRect();
                    float strokeWidth = this.widget.getDevBorderWidthF();
                    int numElements = this.widget.getField().getMaxLength();
                    left = (int) (left + (((devR.width - strokeWidth) / numElements) / 2.0f));
                } else if ((this.align & 1) != 0) {
                    left = textR.f166x + (textR.width / 2);
                } else if ((this.align & 2) != 0) {
                    left = textR.f166x + textR.width;
                }
                int fontHeight = this.font.getFontHeight();
                int top = textR.f167y + ((textR.height - fontHeight) / 2);
                return new XYRect(left, top, 1, fontHeight);
            }
            int left2 = textR.f166x;
            if ((this.align & 1) != 0) {
                left2 = textR.f166x + (textR.width / 2);
            } else if ((this.align & 2) != 0) {
                left2 = textR.f166x + textR.width;
            }
            return new XYRect(left2, textR.f167y, 1, this.font.getFontObj().fontSize);
        }
        int index = pos / 2;
        if (index < chObjs.size()) {
            CharObj obj = chObjs.elementAt(index);
            TextObj textObj = obj.textObj;
            int height = textObj.userBBox.height;
            if (obj.unicodeValue == '\n' && pos % 2 != 0) {
                CharObj firstObj = chObjs.elementAt(0);
                int lineSpacing = getLineSpacing();
                return new XYRect(firstObj.xBegin, textObj.userBBox.f167y + lineSpacing, 1, height);
            }
            return new XYRect(obj.xBegin, textObj.userBBox.f167y, (obj.xEnd - obj.xBegin) + 1, height);
        }
        CharObj obj2 = chObjs.elementAt(chObjs.size() - 1);
        TextObj textObj2 = obj2.textObj;
        int height2 = textObj2.userBBox.height;
        if (obj2.unicodeValue == '\n') {
            CharObj firstObj2 = chObjs.elementAt(0);
            int lineSpacing2 = getLineSpacing();
            return new XYRect(firstObj2.xBegin, textObj2.userBBox.f167y + lineSpacing2, 1, height2);
        }
        return new XYRect(obj2.xEnd, textObj2.userBBox.f167y, 1, height2);
    }

    public int getCharObjPos(int x, int y) {
        boolean singleLine = isSingleLineField();
        Vector<CharObj> chObjs = getCharObjs();
        int size = chObjs.size();
        int pos = size * 2;
        if (size <= 0) {
            return pos;
        }
        if (x != Integer.MAX_VALUE || y != Integer.MAX_VALUE) {
            CharObj prevObj = null;
            for (int i = 0; i < size; i++) {
                CharObj obj = chObjs.elementAt(i);
                if (y <= obj.yEnd || singleLine) {
                    if (y < obj.yBegin && !singleLine) {
                        if (prevObj == null) {
                            return 0;
                        }
                        if (y < prevObj.yEnd && prevObj.yEnd < obj.yBegin) {
                            return ((i - 1) * 2) + 1;
                        }
                    }
                    if (x <= obj.xBegin) {
                        int pos2 = i * 2;
                        if (prevObj != null && prevObj.unicodeValue != '\n' && x - prevObj.xEnd < obj.xBegin - x && y <= prevObj.yEnd) {
                            return ((i - 1) * 2) + 1;
                        }
                        return pos2;
                    }
                    if (x <= obj.xEnd) {
                        int pos3 = i * 2;
                        if (x - obj.xBegin > obj.xEnd - x) {
                            return pos3 + 1;
                        }
                        return pos3;
                    }
                    if (obj.unicodeValue == '\n') {
                        return i * 2;
                    }
                }
                prevObj = obj;
            }
            return pos;
        }
        return pos;
    }

    private boolean isSingleLineField() {
        if (this.widget.getField().flagIsClear(4096)) {
            return true;
        }
        if (!this.widget.getField().flagIsSet(8388608)) {
            return false;
        }
        XYRect devR = this.widget.getDevRect();
        int numberTextLines = devR.height / this.font.getFontHeight();
        return numberTextLines < 2;
    }

    public void translateCharObjs(int dx, int dy) {
        Vector<CharObj> chObjs = getCharObjs();
        for (CharObj charObj : chObjs) {
            charObj.xBegin += dx;
            charObj.yBegin += dy;
            charObj.xEnd += dx;
            charObj.yEnd += dy;
            charObj.baseline += dy;
        }
    }

    protected void translateCharObjs(int start, int count, int dx, int dy) {
        Vector<CharObj> chObjs = getCharObjs();
        int end = start + count;
        for (int i = start; i < end; i++) {
            CharObj charObj = chObjs.elementAt(i);
            charObj.xBegin += dx;
            charObj.yBegin += dy;
            charObj.xEnd += dx;
            charObj.yEnd += dy;
            charObj.baseline += dy;
        }
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        int borderStyle;
        Vector<RenderObj> ros = super.renderToObjects(devR, rectIndex, readMode);
        PdfColor borderColor = this.widget.getForeColor();
        if (this.widget.getField().isCombField() && borderColor.isValid() && ((borderStyle = this.widget.getBorderStyle()) == 1 || borderStyle == 2 || borderStyle == 0)) {
            this.combSegments = new ArrayList();
            Vector<RenderObj> combObjs = renderCombObjs(devR, rectIndex);
            for (RenderObj obj : combObjs) {
                ros.addElement(obj);
            }
        }
        if (this.widget.getDisplayText() != null) {
            Vector<TextObj> textObjs = renderTextObjs();
            for (RenderObj obj2 : textObjs) {
                ros.addElement((TextObj) obj2);
            }
        }
        return ros;
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    public byte[] renderToStream(XYRect userRect) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            renderAppearanceStream(dos);
            dos.flush();
            dos.close();
            byte[] result = baos.toByteArray();
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    protected Vector<RenderObj> renderCombObjs(XYRect devR, int rectIndex) {
        Vector<RenderObj> ros = new Vector<>();
        float strokeWidth = this.widget.getDevBorderWidthF();
        float halfStrokeWidth = strokeWidth / 2.0f;
        float x = devR.f166x + halfStrokeWidth;
        float y1 = devR.f167y + halfStrokeWidth;
        float x2 = ((devR.f166x + devR.width) - 1) - halfStrokeWidth;
        float y2 = ((devR.f167y + devR.height) - 1) - halfStrokeWidth;
        XYRect clipBox = PdfUtils.createClipBox(devR.f166x, devR.f167y, x2, y2, halfStrokeWidth);
        int borderColor = this.widget.getForeColor().intValue();
        int numElements = this.widget.getField().getMaxLength();
        float dx = (devR.width - strokeWidth) / numElements;
        for (int i = 0; i < numElements - 1; i++) {
            x += dx;
            Path path = new Path();
            path.moveTo(x, y1);
            path.lineTo(x, y2);
            path.close();
            PathObj pathObj = new PathObj(clipBox, borderColor, strokeWidth, path, 2, 1, null, null, null);
            ros.addElement(pathObj);
            float offx = devR.f166x + halfStrokeWidth;
            float offy = devR.f167y + halfStrokeWidth;
            this.combSegments.add(new Pair<>(Float.valueOf(x - offx), Float.valueOf(y1 - offy)));
            this.combSegments.add(new Pair<>(Float.valueOf(x - offx), Float.valueOf(y2 - offy)));
        }
        return ros;
    }

    protected Vector<TextObj> renderTextObjs() {
        int topY;
        Vector<TextObj> textObjs = new Vector<>();
        String displayText = this.widget.getDisplayText();
        if (displayText != null) {
            char[] glyphBuf = this.font.mapToCharCode(displayText, true);
            int length = glyphBuf.length;
            char[] unicodeValues = new char[length];
            char[] glyphValues = new char[length];
            int[] charX = new int[length];
            boolean multiLineText = this.widget.getField().flagIsSet(4096) || this.widget.getField().getType() == 3;
            boolean comb = this.widget.getField().isCombField();
            int textColor = this.widget.getTextColor().intValue();
            float borderWidth = this.widget.getForeColor().isValid() ? this.widget.getDevBorderWidthF() : 0.0f;
            XYRect textRect = getTextRect();
            boolean done = false;
            while (!done) {
                done = true;
                this.charObjs.removeAllElements();
                float[] glyphWidths = this.font.getGlyphWidths(glyphBuf, 0, length);
                float missingCharWidth = -1.0f;
                int fontHeight = this.font.getFontHeight();
                int lineSpacing = getLineSpacing();
                if (multiLineText && !this.widget.getField().hasDropDown()) {
                    topY = textRect.f167y + (lineSpacing - fontHeight);
                } else {
                    topY = textRect.f167y + ((textRect.height - fontHeight) / 2);
                }
                int baseline = this.font.getAscent() + topY + (lineSpacing - fontHeight);
                int bottomY = topY + fontHeight;
                int maxX = textRect.f166x + (textRect.width - 1);
                int maxY = textRect.f167y + (textRect.height - 1);
                if (bottomY > maxY) {
                    if (this.allowAnnotResize) {
                        maxY = resizeAnnot(bottomY, maxY);
                    } else if (!this.autoFontSizing && this.widget.getField().getType() == 2) {
                        int formatType = this.widget.getFormatType();
                        if (formatType == 0) {
                            baseline = Math.min(Math.min(maxY, bottomY), textRect.f167y + this.font.getAscent());
                        }
                    }
                } else if (baseline > bottomY && this.widget.getField().getType() == 2) {
                    baseline = Math.max(bottomY, textRect.f167y + this.font.getAscent());
                }
                XYRect textClipR = getTextRect();
                XYRect textObjRect = new XYRect(textRect.f166x, topY, 0, fontHeight);
                TextObj textObj = new TextObj(textObjRect, this.font.getFontObj());
                textObj.color = textColor;
                if (this.widget.getOpacity() != 100) {
                    textObj.setFillOpacity(((double) this.widget.getOpacity()) / 100.0d);
                    textObj.setBlendMode(0);
                }
                textObj.setUserClipBox(textClipR);
                float curX = textRect.f166x;
                int startIndex = 0;
                int breakIndex = -1;
                int index = 0;
                XYRect devR = this.widget.getDevRect();
                float elementPad = 0.0f;
                float elementWidth = 0.0f;
                if (comb) {
                    elementWidth = (devR.width - borderWidth) / this.widget.getField().getMaxLength();
                    curX += borderWidth / 2.0f;
                }
                while (index < length) {
                    boolean newLine = false;
                    char ch = displayText.charAt(index);
                    float charWidth = glyphWidths[index];
                    if (charWidth == 0.0f) {
                        if (missingCharWidth == -1.0f) {
                            missingCharWidth = this.font.getMissingCharWidth(glyphWidths);
                        }
                        charWidth = missingCharWidth;
                    }
                    if (comb) {
                        elementPad = (elementWidth - charWidth) / 2.0f;
                        curX += elementPad;
                    }
                    unicodeValues[index] = ch;
                    glyphValues[index] = this.font.mapToCharCode(ch);
                    charX[index] = (int) (0.5f + curX);
                    if (ch == '\n') {
                        breakIndex = index;
                        newLine = true;
                    } else if (ch == ' ') {
                        breakIndex = index;
                    }
                    if (curX + charWidth > maxX) {
                        newLine = true;
                    }
                    if (!multiLineText) {
                        newLine = false;
                    }
                    if (newLine && (index > 0 || ch == '\n')) {
                        if (breakIndex == -1) {
                            breakIndex = Math.max(index - 1, startIndex);
                        }
                        for (int i = startIndex; i <= breakIndex; i++) {
                            if (unicodeValues[i] == '\n') {
                                textObj.addChar(RenderObj.RO_LINECAPSQUARE, RenderObj.RO_LINECAPSQUARE, charX[i], baseline);
                                addChar(charX[i], topY, 0, fontHeight, unicodeValues[i], glyphValues[i], textObj);
                            } else {
                                textObj.addChar(unicodeValues[i], glyphValues[i], charX[i], baseline);
                                float curCharWidth = glyphWidths[i] == 0.0f ? missingCharWidth : glyphWidths[i];
                                addChar(charX[i], topY, (int) (0.5f + curCharWidth), fontHeight, unicodeValues[i], glyphValues[i], textObj);
                            }
                        }
                        textObj.finish((int) (1.0f + curX), ((int) (this.font.size + 0.5f)) + topY);
                        textObjs.addElement(textObj);
                        adjustHorzAlignment(textObj, textRect, curX);
                        curX = textRect.f166x;
                        baseline += lineSpacing;
                        topY += lineSpacing;
                        bottomY += lineSpacing;
                        if (bottomY > maxY && this.allowAnnotResize) {
                            maxY = resizeAnnot(bottomY, maxY);
                            textClipR = getTextRect();
                        }
                        XYRect textObjRect2 = new XYRect(textRect.f166x, topY, 0, this.font.getFontHeight());
                        textObj = new TextObj(textObjRect2, this.font.getFontObj());
                        textObj.color = textColor;
                        textObj.setUserClipBox(textClipR);
                        if (this.widget.getOpacity() != 100) {
                            textObj.setFillOpacity(((double) this.widget.getOpacity()) / 100.0d);
                            textObj.setBlendMode(0);
                        }
                        startIndex = breakIndex + 1;
                        breakIndex = -1;
                        index = startIndex;
                    } else {
                        curX += charWidth;
                        index++;
                        if (comb && index < length) {
                            curX += elementPad;
                        }
                    }
                }
                if (startIndex < length) {
                    if (bottomY > maxY && this.allowAnnotResize) {
                        maxY = resizeAnnot(bottomY, maxY);
                        textObj.setUserClipBox(getTextRect());
                    }
                    int breakIndex2 = length - 1;
                    for (int i2 = startIndex; i2 <= breakIndex2; i2++) {
                        if (unicodeValues[i2] == '\n') {
                            textObj.addChar(RenderObj.RO_LINECAPSQUARE, RenderObj.RO_LINECAPSQUARE, charX[i2], baseline);
                            addChar(charX[i2], topY, 0, fontHeight, unicodeValues[i2], glyphValues[i2], textObj);
                        } else {
                            textObj.addChar(unicodeValues[i2], glyphValues[i2], charX[i2], baseline);
                            float curCharWidth2 = glyphWidths[i2] == 0.0f ? missingCharWidth : glyphWidths[i2];
                            addChar(charX[i2], topY, (int) (0.5f + curCharWidth2), fontHeight, unicodeValues[i2], glyphValues[i2], textObj);
                        }
                    }
                    textObj.finish((int) (1.0f + curX), ((int) (this.font.size + 0.5f)) + topY);
                    textObjs.addElement(textObj);
                    adjustHorzAlignment(textObj, textRect, curX);
                }
                adjustVertAlignment(textObjs, textRect, bottomY);
                if (this.autoFontSizing) {
                    XYRect textObjR = textObj.userBBox;
                    int endX = textObjR.f166x + (textObjR.width - 1);
                    if (endX > maxX) {
                        textObjs.removeAllElements();
                        this.font = createFont(this.widget.getFontName(), calcAutoFontSize(textRect.width, textObjR.width), textColor);
                        done = false;
                    } else if (bottomY > maxY) {
                        textObjs.removeAllElements();
                        this.font = createFont(this.widget.getFontName(), calcAutoFontSize(textRect.height, textRect.height + (bottomY - maxY)), textColor);
                        done = false;
                    }
                }
            }
        }
        return textObjs;
    }

    protected int getHorzTextPad() {
        if (this.widget.getBorderStyle() == 4 || this.widget.getBorderStyle() == 3) {
            return Math.round(this.widget.getDevBorderWidthF() * 1.5f * 2.0f);
        }
        if (this.widget.getForeColor().isValid()) {
            return Math.round(this.widget.getDevBorderWidthF() * 1.5f);
        }
        return 0;
    }

    protected int getVertTextPad() {
        if (this.widget.getBorderStyle() == 4 || this.widget.getBorderStyle() == 3) {
            return Math.round(this.widget.getDevBorderWidthF() * 1.5f * 2.0f);
        }
        if (this.widget.getForeColor().isValid()) {
            return Math.round(this.widget.getDevBorderWidthF() * 1.5f);
        }
        return 0;
    }

    protected void adjustHorzAlignment(TextObj textObj, XYRect textRect, float curX) {
        if ((this.align & 1) != 0) {
            int textObjWidth = ((int) (curX + 0.5f)) - textRect.f166x;
            int xPad = (textRect.width - textObjWidth) / 2;
            int size = textObj.getUserPtsSize();
            int[] xyUserPts = textObj.xyUserPts;
            for (int i = 0; i < size; i += 2) {
                xyUserPts[i] = xyUserPts[i] + xPad;
            }
            int count = size / 2;
            int start = this.charObjs.size() - count;
            translateCharObjs(start, count, xPad, 0);
            return;
        }
        if ((this.align & 2) != 0) {
            int textObjWidth2 = ((int) (curX + 0.5f)) - textRect.f166x;
            int xPad2 = textRect.width - textObjWidth2;
            int size2 = textObj.getUserPtsSize();
            int[] xyUserPts2 = textObj.xyUserPts;
            for (int i2 = 0; i2 < size2; i2 += 2) {
                xyUserPts2[i2] = xyUserPts2[i2] + xPad2;
            }
            int count2 = size2 / 2;
            int start2 = this.charObjs.size() - count2;
            translateCharObjs(start2, count2, xPad2, 0);
        }
    }

    protected void adjustVertAlignment(Vector<TextObj> textObjs, XYRect textRect, float curY) {
        if ((this.align & 16) != 0) {
            int ascent = this.font.getAscent();
            int yPad = (textRect.height - ascent) / 2;
            for (TextObj textObj : textObjs) {
                int size = textObj.getUserPtsSize();
                int[] xyUserPts = textObj.xyUserPts;
                for (int i = 1; i < size; i += 2) {
                    xyUserPts[i] = xyUserPts[i] + yPad;
                }
            }
            translateCharObjs(0, yPad);
        }
    }

    private int resizeAnnot(int bottom, int maxY) {
        int growSize = bottom - maxY;
        XYRect devR = this.widget.getDevRect();
        devR.height += growSize;
        this.widget.assignDevRect(devR);
        return bottom;
    }

    public Vector<CharObj> getCharObjs() {
        if (this.charObjs == null) {
            this.widget.createRenderObjs();
            if (this.charObjs == null) {
                this.charObjs = new Vector<>();
            }
        }
        return this.charObjs;
    }

    private void addChar(int x, int y, int dx, int dy, char c, char glyph, TextObj textObj) {
        CharObj charObj = new CharObj(x, y, x + dx, y + dy, y + dy, c, glyph, textObj);
        if (!this.charObjs.isEmpty()) {
            CharObj prevChar = this.charObjs.lastElement();
            charObj.prevChar = prevChar;
            if (prevChar != null) {
                prevChar.nextChar = charObj;
                charObj.index = prevChar.index + 1;
            }
        }
        this.charObjs.add(charObj);
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    protected WidgetRenderer.RenderAppearanceResult renderAppearanceStream(DataOutputStream dos) throws Exception {
        int prevX;
        int prevY;
        float charY;
        WidgetRenderer.RenderAppearanceResult result = new WidgetRenderer.RenderAppearanceResult();
        result.fontName = this.widget.getFontName();
        renderBorders(dos);
        dos.writeBytes("/Tx BMC\n");
        dos.writeBytes("q\n");
        float strokeWidth = this.widget.getUserBorderWidth();
        XYRect userRect = this.widget.getUserRect();
        dos.writeBytes(PdfUtils.fltToNumberStr(strokeWidth, 4));
        dos.write(32);
        dos.writeBytes(PdfUtils.fltToNumberStr(strokeWidth, 4));
        dos.write(32);
        if (this.widget.rotate == 0) {
            dos.writeBytes(PdfUtils.fltToNumberStr((userRect.width / 100.0f) - (2.0f * strokeWidth), 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToNumberStr((userRect.height / 100.0f) - (2.0f * strokeWidth), 4));
        } else {
            dos.writeBytes(PdfUtils.fltToNumberStr((userRect.height / 100.0f) - (2.0f * strokeWidth), 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToNumberStr((userRect.width / 100.0f) - (2.0f * strokeWidth), 4));
        }
        dos.writeBytes(" re\n");
        dos.writeBytes("W\n");
        dos.writeBytes("n\n");
        renderHighlightsStream(dos);
        int curTextColor = this.widget.getTextColor().intValue();
        dos.writeBytes(PdfUtils.renderColorOp(this.widget.getTextColor(), false));
        dos.write(10);
        dos.writeBytes("BT\n");
        dos.writeBytes(Account.DIR_ROOT);
        dos.writeBytes(result.fontName);
        dos.write(32);
        dos.writeBytes(PdfWidgetAnnot.fltToNumberString(this.font.size, 2));
        dos.writeBytes(" Tf\n");
        int ascent = this.font.getAscent();
        int leading = (int) (ascent * (getLeading() - 1.0f));
        if (this.widget.rotate == 90) {
            prevX = userRect.f166x + userRect.width;
            prevY = userRect.f167y;
        } else if (this.widget.rotate == 270 || this.widget.rotate == -90) {
            prevX = userRect.f166x;
            prevY = userRect.f167y + userRect.height;
        } else {
            prevX = userRect.f166x;
            prevY = userRect.f167y;
        }
        Vector<RenderObj> renderObjs = this.widget.getRenderObjs();
        int size = renderObjs.size();
        for (int j = 0; j < size; j++) {
            RenderObj obj = renderObjs.elementAt(j);
            if (obj instanceof TextObj) {
                TextObj textObj = (TextObj) obj;
                float textObjHeight = textObj.userBBox.height * 0.24f * 100.0f;
                String text = PdfUtils.encodeText(new String(textObj.getStringBuffer()), this.font.getFontObj(), false);
                if (this.combSegments != null && this.combSegments.size() > 0) {
                    int[] xyPts = textObj.getXYUserPts();
                    int lenNoParens = text.length() - 2;
                    char[] chars = new char[lenNoParens];
                    text.getChars(1, lenNoParens + 1, chars, 0);
                    float lastX = 0.0f;
                    if (this.widget.rotate != 0) {
                        charY = (userRect.width - textObjHeight) / 2.0f;
                    } else {
                        charY = (userRect.height - textObjHeight) / 2.0f;
                    }
                    for (int i = 0; i < xyPts.length / 2; i++) {
                        float x = xyPts[i * 2];
                        float charX = (x - textObj.userBBox.f166x) * 0.24f * 100.0f;
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString((int) (charX - lastX), 4, 100));
                        dos.write(32);
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString((int) charY, 4, 100));
                        dos.writeBytes(" Td\n");
                        dos.writeBytes(String.format("(%c)", Character.valueOf(chars[i])));
                        dos.writeBytes(" Tj\n");
                        lastX = charX;
                        charY = 0.0f;
                    }
                } else {
                    curTextColor = renderTextColor(textObj, curTextColor, dos);
                    int baseline = textObj.userBBox.f167y + ascent + leading;
                    if (baseline > textObj.userBBox.f167y + textObj.userBBox.height) {
                        baseline = textObj.userBBox.f167y + ascent;
                    }
                    XYPoint userPt = this.widget.annotList.getPdfRender().cvtDevToScaledUser(textObj.xyUserPts[0], baseline, this.widget.getPageNum());
                    int textX = userPt.f164x;
                    int textY = userPt.f165y;
                    if (this.widget.rotate == 90) {
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(textY - prevY, 4, 100));
                        dos.write(32);
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(prevX - textX, 4, 100));
                    } else if (this.widget.rotate == -90 || this.widget.rotate == 270) {
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(prevY - textY, 4, 100));
                        dos.write(32);
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(textX - prevX, 4, 100));
                    } else {
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(textX - prevX, 4, 100));
                        dos.write(32);
                        dos.writeBytes(PdfWidgetAnnot.intToNumberString(textY - prevY, 4, 100));
                    }
                    dos.writeBytes(" Td\n");
                    dos.writeBytes(text);
                    dos.writeBytes(" Tj\n");
                    prevX = textX;
                    prevY = textY;
                }
            }
        }
        dos.writeBytes("ET\n");
        dos.writeBytes("Q\n");
        dos.writeBytes("EMC\n");
        return result;
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    protected void renderBorders(DataOutputStream dos) throws Exception {
        super.renderBorders(dos);
        float borderWidth = this.widget.getUserBorderWidth();
        PdfColor borderColor = this.widget.getForeColor();
        if (this.combSegments != null && this.combSegments.size() > 0 && borderWidth > 0.0f && borderColor.isValid()) {
            Iterator<Pair<Float, Float>> iter = this.combSegments.iterator();
            while (iter.hasNext()) {
                Pair<Float, Float> segment = iter.next();
                float x = ((Float) segment.first).floatValue();
                float y1 = ((Float) segment.second).floatValue();
                float y2 = ((Float) iter.next().second).floatValue();
                int lineX = (int) (0.24f * x * 100.0f);
                int lineY1 = (int) (0.24f * y1 * 100.0f);
                int lineY2 = (int) (0.24f * y2 * 100.0f);
                dos.writeBytes(String.format("%s %s m\n", PdfWidgetAnnot.intToNumberString(lineX, 4, 100), PdfWidgetAnnot.intToNumberString(lineY2, 4, 100)));
                dos.writeBytes(String.format("%s %s l\n", PdfWidgetAnnot.intToNumberString(lineX, 4, 100), PdfWidgetAnnot.intToNumberString(lineY1, 4, 100)));
            }
            dos.writeBytes("s\n");
        }
    }

    protected int renderTextColor(TextObj textObj, int textColor, DataOutputStream dos) throws Exception {
        return textColor;
    }

    protected void renderHighlightsStream(DataOutputStream dos) throws Exception {
    }
}
