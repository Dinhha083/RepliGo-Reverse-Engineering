package com.cerience.reader.cpdf;

import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.RectF;
import com.cerience.reader.app.Account;
import com.cerience.reader.blocker.CharObj;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFDocEncoding;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class TextBoxRenderer extends DrawingRenderer {
    protected static final int CS_CJKHAN = 4;
    protected static final int CS_JAPANESE = 3;
    protected static final int CS_KOREAN = 2;
    protected static final int CS_LATIN = 1;
    protected static final int CS_NONE = 0;
    protected static final int CS_OTHER = 5;
    protected Vector<CharObj> charObjs;
    BaseFont defaultFont;
    protected ArrayList<BaseFont> fonts;

    private class FontSpan {
        int end;
        BaseFont font;
        int start;

        FontSpan(BaseFont font, int start, int end) {
            this.font = font;
            this.start = start;
            this.end = end;
        }
    }

    TextBoxRenderer(PdfAnnot annot) {
        super(annot);
        this.charObjs = new Vector<>();
        this.fonts = new ArrayList<>();
    }

    void setDefaultFont() {
        PdfTextBoxAnnot textBox = (PdfTextBoxAnnot) this.annot;
        this.defaultFont = BaseFont.getInstance(textBox.getDefaultFontName(), getFontSize(), textBox.getTextColor().intValue(), this.annot.getPageNum(), this.annot.annotList.getPdfRender());
    }

    BaseFont addFont(FontObj fontObj) {
        CpdfRender pdfRender = this.annot.annotList.getPdfRender();
        return BaseFont.getInstance(fontObj, pdfRender);
    }

    ArrayList<BaseFont> getFonts() {
        return this.fonts;
    }

    float getFontSize() {
        return ((PdfTextBoxAnnot) this.annot).getFontSize();
    }

    void setFontSize(float fontSize) {
        if (this.fonts.isEmpty()) {
            this.defaultFont = BaseFont.getInstance(this.defaultFont.name, fontSize, ((PdfTextBoxAnnot) this.annot).getTextColor().intValue(), this.defaultFont.encoding, this.annot.annotList.getPdfRender());
            return;
        }
        ArrayList<BaseFont> newFonts = new ArrayList<>();
        int color = ((PdfTextBoxAnnot) this.annot).getTextColor().intValue();
        CpdfRender pdfRender = this.annot.annotList.getPdfRender();
        for (BaseFont font : this.fonts) {
            BaseFont newFont = BaseFont.getInstance(font.name, fontSize, color, font.encoding, pdfRender);
            newFonts.add(newFont);
        }
        this.fonts = newFonts;
    }

    BaseFont getFont() {
        return this.fonts.isEmpty() ? this.defaultFont : this.fonts.get(0);
    }

    BaseFont getDefaultFont() {
        return this.defaultFont;
    }

    public XYRect getTextRect() {
        return ((PdfTextBoxAnnot) this.annot).getTextRect();
    }

    public XYRect getCharObjRect(int pos) {
        Vector<CharObj> chObjs = getCharObjs();
        if (chObjs.size() == 0) {
            XYRect textR = getTextRect();
            int left = textR.f166x;
            if (((PdfTextBoxAnnot) this.annot).getHorzAlignment() == 1) {
                left = textR.f166x + (textR.width / 2);
            } else if (((PdfTextBoxAnnot) this.annot).getHorzAlignment() == 2) {
                left = textR.f166x + textR.width;
            }
            return new XYRect(left, textR.f167y, 1, getFont().getFontHeight());
        }
        int index = pos / 2;
        if (index < chObjs.size()) {
            CharObj obj = chObjs.elementAt(index);
            TextObj textObj = obj.textObj;
            int height = textObj.userBBox.height;
            if (obj.unicodeValue == '\n' && pos % 2 != 0) {
                CharObj firstObj = chObjs.elementAt(0);
                int lineSpacing = getFont().getLineSpacing(0);
                return new XYRect(firstObj.xBegin, textObj.userBBox.f167y + lineSpacing, 1, height);
            }
            return new XYRect(obj.xBegin, textObj.userBBox.f167y, (obj.xEnd - obj.xBegin) + 1, height);
        }
        CharObj obj2 = chObjs.elementAt(chObjs.size() - 1);
        TextObj textObj2 = obj2.textObj;
        int height2 = textObj2.userBBox.height;
        if (obj2.unicodeValue == '\n') {
            CharObj firstObj2 = chObjs.elementAt(0);
            int lineSpacing2 = getFont().getLineSpacing(0);
            return new XYRect(firstObj2.xBegin, textObj2.userBBox.f167y + lineSpacing2, 1, height2);
        }
        return new XYRect(obj2.xEnd, textObj2.userBBox.f167y, 1, height2);
    }

    public int getCharObjPos(int x, int y) {
        Vector<CharObj> chObjs = getCharObjs();
        if (chObjs.size() == 0) {
            return 0;
        }
        if (x == Integer.MAX_VALUE || y == Integer.MAX_VALUE) {
            return chObjs.size() * 2;
        }
        CharObj obj = findFirstCharObj(chObjs, y);
        CharObj prevObj = null;
        int yEnd = obj.yEnd;
        int pos = -1;
        while (obj != null && obj.yEnd == yEnd) {
            if (x <= obj.xBegin) {
                pos = obj.index * 2;
                if (prevObj != null && prevObj.unicodeValue != '\n' && x - prevObj.xEnd < obj.xBegin - x) {
                    pos = ((obj.index - 1) * 2) + 1;
                    break;
                }
                break;
                break;
                break;
            }
            if (x <= obj.xEnd) {
                pos = obj.index * 2;
                if (x - obj.xBegin <= obj.xEnd - x) {
                    break;
                }
                pos++;
                break;
            }
            if (obj.unicodeValue == '\n') {
                pos = obj.index * 2;
                break;
            }
            prevObj = obj;
            obj = obj.nextChar;
        }
        if (pos == -1) {
            return (prevObj.index * 2) + 1;
        }
        return pos;
    }

    public CharObj findFirstCharObj(Vector<CharObj> chObjs, int y) {
        int dist;
        CharObj minCharObj = null;
        int curY = 0;
        int minDist = Integer.MAX_VALUE;
        for (CharObj obj : chObjs) {
            if (curY != obj.yEnd) {
                if (y <= obj.yBegin) {
                    dist = obj.yBegin - y;
                } else if (y >= obj.yEnd) {
                    dist = y - obj.yEnd;
                } else {
                    dist = Math.min(y - obj.yBegin, obj.yEnd - y);
                }
                if (dist > minDist) {
                    break;
                }
                minDist = dist;
                minCharObj = obj;
                curY = obj.yEnd;
            }
        }
        return minCharObj;
    }

    @Override // com.cerience.reader.cpdf.DrawingRenderer, com.cerience.reader.cpdf.AnnotRenderer
    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        Vector<TextObj> textObjs = renderTextObjs();
        Vector<RenderObj> ros = super.renderToObjects(this.annot.getDevRect(), rectIndex, readMode);
        for (RenderObj obj : textObjs) {
            ros.addElement(obj);
        }
        return ros;
    }

    protected Vector<TextObj> renderTextObjs() {
        Vector<TextObj> textObjs = new Vector<>();
        this.charObjs.removeAllElements();
        String displayText = this.annot.getContents();
        if (displayText.length() != 0) {
            ArrayList<FontSpan> fontSpans = makeFontSpans(displayText);
            XYRect textRect = getTextRect();
            PointF renderPoint = new PointF(textRect.f166x, textRect.f167y);
            for (FontSpan span : fontSpans) {
                String text = displayText.substring(span.start, span.end);
                renderTextString(text, span.font, renderPoint, textObjs);
            }
        }
        return textObjs;
    }

    protected ArrayList<FontSpan> makeFontSpans(String text) {
        ArrayList<FontSpan> spans = new ArrayList<>();
        if (hasCJKChars(text) || hasKoreanChars(text) || hasJapaneseChars(text)) {
            int curCharSet = getCharSet(text, 0);
            int start = 0;
            int length = text.length();
            for (int i = 0; i < length; i++) {
                int charSet = getCharSet(text, i);
                if (charSet != curCharSet) {
                    FontSpan span = makeFontSpan(curCharSet, start, i);
                    spans.add(span);
                    curCharSet = charSet;
                    start = i;
                }
            }
            FontSpan span2 = makeFontSpan(curCharSet, start, length);
            spans.add(span2);
        } else if (hasUnicodeChars(text)) {
            FontSpan span3 = makeFontSpan(5, 0, text.length());
            spans.add(span3);
        } else {
            FontSpan span4 = makeFontSpan(1, 0, text.length());
            spans.add(span4);
        }
        return spans;
    }

    protected FontSpan makeFontSpan(int charSet, int start, int end) {
        BaseFont font;
        String name = getFontRsrcName(charSet);
        for (BaseFont font2 : this.fonts) {
            BaseFont font3 = font2;
            if (font3.getRsrcName().equals(name)) {
                return new FontSpan(font3, start, end);
            }
        }
        PdfTextBoxAnnot textBox = (PdfTextBoxAnnot) this.annot;
        if (charSet == 1) {
            font = this.defaultFont;
        } else {
            font = BaseFont.getInstance("DroidSansFallback", getFontSize(), textBox.getTextColor().intValue(), getFontEncoding(charSet), textBox.annotList.getPdfRender());
        }
        this.fonts.add(font);
        return new FontSpan(font, start, end);
    }

    private int getCharSet(String text, int index) {
        int codePoint = text.codePointAt(index);
        if (isKoreanChar(codePoint)) {
            return 2;
        }
        if (isJapaneseChar(codePoint)) {
            return 3;
        }
        if (isCJKChar(codePoint)) {
            return 4;
        }
        if (isUnicodeChar(codePoint)) {
            return 5;
        }
        return 1;
    }

    private String getFontRsrcName(int charSet) {
        if (charSet == 1) {
            return "Helv";
        }
        if (charSet == 2) {
            return "DroidSansFallback-UniKS-UCS2-H";
        }
        return "DroidSansFallback-UniJIS-UCS2-H";
    }

    private String getFontEncoding(int charSet) {
        if (charSet == 2) {
            return "UniKS-UCS2-H";
        }
        if (charSet == 3 || charSet == 4 || charSet == 5) {
            return "UniJIS-UCS2-H";
        }
        return "WinAnsiEncoding";
    }

    private boolean isKoreanChar(int codePoint) {
        if (codePoint >= 4352 && codePoint <= 4607) {
            return true;
        }
        if (codePoint < 12592 || codePoint > 12687) {
            return codePoint >= 44032 && codePoint <= 55203;
        }
        return true;
    }

    private boolean isJapaneseChar(int codePoint) {
        if (codePoint < 12352 || codePoint > 12447) {
            return codePoint >= 12448 && codePoint <= 12543;
        }
        return true;
    }

    private boolean isCJKChar(int codePoint) {
        return codePoint >= 19968 && codePoint <= 40959;
    }

    private boolean isUnicodeChar(int codePoint) {
        if (codePoint < 24) {
            return false;
        }
        if (codePoint >= 32 && codePoint <= 126) {
            return false;
        }
        if (codePoint >= 161 && codePoint <= 255) {
            return false;
        }
        for (int i = 24; i < 32; i++) {
            if (codePoint == PDFDocEncoding.enc[i]) {
                return false;
            }
        }
        for (int i2 = 128; i2 < 161; i2++) {
            if (codePoint == PDFDocEncoding.enc[i2]) {
                return false;
            }
        }
        return true;
    }

    private boolean hasCJKChars(String text) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            if (isCJKChar(text.codePointAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasKoreanChars(String text) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            if (isKoreanChar(text.codePointAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasJapaneseChars(String text) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            if (isJapaneseChar(text.codePointAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasUnicodeChars(String text) {
        int length = text.length();
        for (int i = 0; i < length; i++) {
            if (isUnicodeChar(text.codePointAt(i))) {
                return true;
            }
        }
        return false;
    }

    protected void renderTextString(String text, BaseFont font, PointF renderPoint, Vector<TextObj> textObjs) {
        PdfTextBoxAnnot textBox = (PdfTextBoxAnnot) this.annot;
        float curX = 0.0f;
        int topY = 0;
        char[] charCodes = font.mapToCharCode(text, true);
        int length = charCodes.length;
        int[] charXs = new int[length];
        XYRect textRect = getTextRect();
        int textColor = textBox.getTextColor().intValue();
        boolean firstChar = textObjs.size() > 0;
        boolean done = false;
        while (!done) {
            done = true;
            curX = renderPoint.x;
            topY = (int) renderPoint.y;
            int bottomY = topY + font.getFontHeight();
            float[] glyphWidths = font.getGlyphWidths(charCodes, 0, length);
            float missingCharWidth = -1.0f;
            int fontHeight = font.getFontHeight();
            int lineSpacing = font.getLineSpacing(0);
            int baseline = topY + font.getAscent();
            int maxX = textRect.f166x + (textRect.width - 1);
            int maxY = textRect.f167y + (textRect.height - 1);
            if (bottomY > maxY && textBox.allowAutoResize()) {
                maxY = resizeAnnot(bottomY, maxY);
                textRect = getTextRect();
            }
            XYRect textObjRect = new XYRect((int) curX, topY, 0, fontHeight);
            TextObj textObj = new TextObj(textObjRect, font.getFontObj());
            textObj.color = textColor;
            renderOpacity(textObj);
            textObj.setUserClipBox(textRect);
            int index = 0;
            int startIndex = 0;
            int breakIndex = -1;
            while (index < length) {
                boolean newLine = false;
                char ch = text.charAt(index);
                float charWidth = glyphWidths[index];
                if (charWidth == 0.0f) {
                    if (missingCharWidth == -1.0f) {
                        missingCharWidth = font.getMissingWidth(glyphWidths);
                    }
                    charWidth = missingCharWidth;
                }
                charXs[index] = (int) (0.5f + curX);
                if (ch == '\n') {
                    breakIndex = index;
                    newLine = true;
                } else if (ch == ' ') {
                    breakIndex = index;
                }
                if (curX + charWidth > maxX) {
                    newLine = true;
                }
                if (newLine && (!firstChar || ch == '\n')) {
                    if (breakIndex == -1) {
                        breakIndex = Math.max(index - 1, startIndex);
                    }
                    appendToTextObj(text, startIndex, breakIndex + 1, font, charCodes, glyphWidths, charXs, topY, baseline, textObj);
                    textObjs.addElement(textObj);
                    curX = textRect.f166x;
                    baseline += lineSpacing;
                    topY += lineSpacing;
                    bottomY += lineSpacing;
                    if (bottomY > maxY && textBox.allowAutoResize()) {
                        maxY = resizeAnnot(bottomY, maxY);
                        textRect = getTextRect();
                    }
                    XYRect textObjRect2 = new XYRect((int) curX, topY, 0, font.getFontHeight());
                    textObj = new TextObj(textObjRect2, font.getFontObj());
                    textObj.color = textColor;
                    textObj.setUserClipBox(textRect);
                    renderOpacity(textObj);
                    startIndex = breakIndex + 1;
                    breakIndex = -1;
                    index = startIndex;
                } else {
                    curX += charWidth;
                    index++;
                }
                firstChar = false;
            }
            if (startIndex < length) {
                if (bottomY > maxY && textBox.allowAutoResize()) {
                    resizeAnnot(bottomY, maxY);
                    textRect = getTextRect();
                    textObj.setUserClipBox(textRect);
                }
                int breakIndex2 = length - 1;
                appendToTextObj(text, startIndex, length, font, charCodes, glyphWidths, charXs, topY, baseline, textObj);
                textObjs.addElement(textObj);
            }
        }
        renderPoint.set(curX, topY);
    }

    protected int calcInitialTop(XYRect rect) {
        return rect.f167y;
    }

    protected void appendToTextObj(String text, int start, int end, BaseFont font, char[] charCodes, float[] glyphWidths, int[] charXs, int top, int baseline, TextObj textObj) {
        int fontHeight = font.getFontHeight();
        for (int i = start; i < end; i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                textObj.addChar(RenderObj.RO_LINECAPSQUARE, RenderObj.RO_LINECAPSQUARE, charXs[i], baseline);
                addChar(c, charXs[i], top, 0, fontHeight, charCodes[i], textObj);
            } else {
                textObj.addChar(c, charCodes[i], charXs[i], baseline);
                float curCharWidth = glyphWidths[i] == 0.0f ? font.getMissingWidth(glyphWidths) : glyphWidths[i];
                addChar(c, charXs[i], top, (int) (0.5f + curCharWidth), fontHeight, charCodes[i], textObj);
            }
        }
        int lastCharWidth = (int) (glyphWidths[end + (-1)] == 0.0f ? font.getMissingWidth(glyphWidths) : glyphWidths[end - 1]);
        int lastX = charXs[end - 1] + lastCharWidth + 1;
        textObj.finish(lastX, ((int) (font.getSize() + 0.5f)) + top);
    }

    private int resizeAnnot(int bottom, int maxY) {
        int growSize = bottom - maxY;
        XYRect devR = this.annot.getDevRect();
        devR.height += growSize;
        this.annot.assignDevRect(devR);
        return bottom;
    }

    public Vector<CharObj> getCharObjs() {
        if (this.charObjs.size() == 0 && this.annot.getContents().length() > 0) {
            this.annot.createRenderObjs();
            if (this.charObjs == null) {
                this.charObjs = new Vector<>();
            }
        }
        return this.charObjs;
    }

    private void addChar(char c, int x, int y, int dx, int dy, char glyph, TextObj textObj) {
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

    @Override // com.cerience.reader.cpdf.DrawingRenderer, com.cerience.reader.cpdf.AnnotRenderer
    protected void renderAppearanceStream(DataOutputStream dos) throws Exception {
        super.renderAppearanceStream(dos);
        dos.writeBytes("q\n");
        renderCTM(dos);
        XYRect userRect = this.annot.getUserRect();
        RectF rectF = new RectF(userRect.f166x / 100.0f, userRect.f167y / 100.0f, ((userRect.f166x + userRect.width) - 1) / 100.0f, ((userRect.f167y + userRect.height) - 1) / 100.0f);
        Matrix matrix = new Matrix();
        matrix.postRotate(-this.annot.getRotate());
        matrix.mapRect(rectF);
        renderClipBox(rectF, dos);
        dos.writeBytes("0 g\n");
        dos.writeBytes("0 G\n");
        dos.writeBytes("1 w\n");
        String displayText = this.annot.getContents();
        if (displayText.length() > 0) {
            dos.writeBytes("BT\n");
            renderTextObjsStream(matrix, dos);
            dos.writeBytes("ET\n");
        }
        dos.writeBytes("Q\n");
    }

    @Override // com.cerience.reader.cpdf.DrawingRenderer
    protected void renderOpacity(DataOutputStream dos) throws Exception {
    }

    protected void renderTextObjsStream(Matrix matrix, DataOutputStream dos) throws Exception {
        BaseFont curFont = null;
        int pageNum = this.annot.getPageNum();
        float[] pts = new float[2];
        int textColor = -16777216;
        int ascent = 0;
        int prevX = 0;
        int prevY = 0;
        for (RenderObj obj : this.annot.getRenderObjs()) {
            if (obj instanceof TextObj) {
                TextObj textObj = (TextObj) obj;
                int hashCode = textObj.fontObj.hashCode;
                for (BaseFont font : this.fonts) {
                    if (font.getFontObj().hashCode == hashCode) {
                        if (curFont == font) {
                            break;
                        }
                        curFont = renderFont(font, dos);
                        ascent = curFont.getAscent();
                        break;
                    }
                }
                if (textColor != textObj.getColor()) {
                    textColor = renderTextColor(textObj.getColor(), dos);
                }
                int baseline = textObj.userBBox.f167y + ascent;
                XYPoint userPt = this.annot.annotList.getPdfRender().cvtDevToScaledUser(textObj.userBBox.f166x, baseline, pageNum);
                pts[0] = userPt.f164x;
                pts[1] = userPt.f165y;
                matrix.mapPoints(pts);
                int textX = (int) pts[0];
                int textY = (int) pts[1];
                dos.writeBytes(PdfUtils.intToNumberStr(textX - prevX, 4, 100));
                dos.write(32);
                dos.writeBytes(PdfUtils.intToNumberStr(textY - prevY, 4, 100));
                dos.writeBytes(" Td\n");
                prevX = textX;
                prevY = textY;
                String text = new String(textObj.getStringBuffer());
                dos.writeBytes(PdfUtils.encodeText(text, curFont.getFontObj(), false));
                dos.writeBytes(" Tj\n");
            }
        }
    }

    void renderCTM(DataOutputStream dos) throws Exception {
        int rotate = this.annot.getRotate();
        if (rotate == 90) {
            dos.writeBytes("0 1 -1 0 0 0 cm\n");
            return;
        }
        if (rotate == 180) {
            dos.writeBytes("-1 0 0 -1 0 0 cm\n");
        } else if (rotate == 270) {
            dos.writeBytes("0 -1 1 0 0 0 cm\n");
        } else {
            dos.writeBytes("1 0 0 1 0 0 cm\n");
        }
    }

    void renderClipBox(RectF rectF, DataOutputStream dos) throws Exception {
        float strokeWidth = this.annot.getUserBorderWidth();
        dos.writeBytes(PdfUtils.fltToNumberStr(rectF.left + (strokeWidth * 2.0f), 4));
        dos.write(32);
        dos.writeBytes(PdfUtils.fltToNumberStr(rectF.top + (strokeWidth * 2.0f), 4));
        dos.write(32);
        dos.writeBytes(PdfUtils.fltToNumberStr(rectF.width() - (strokeWidth * 4.0f), 4));
        dos.write(32);
        dos.writeBytes(PdfUtils.fltToNumberStr(rectF.height() - (strokeWidth * 4.0f), 4));
        dos.writeBytes(" re\n");
        dos.writeBytes("W\n");
        dos.writeBytes("n\n");
    }

    protected BaseFont renderFont(BaseFont font, DataOutputStream dos) throws Exception {
        dos.writeBytes(Account.DIR_ROOT);
        dos.writeBytes(font.getRsrcName());
        dos.write(32);
        dos.writeBytes(PdfUtils.fltToNumberStr(font.getSize(), 2));
        dos.writeBytes(" Tf\n");
        return font;
    }

    protected int renderTextColor(int color, DataOutputStream dos) throws Exception {
        dos.writeBytes(PdfUtils.renderColorOp(new PdfColor(color), false));
        dos.write(10);
        return color;
    }
}
