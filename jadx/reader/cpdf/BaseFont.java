package com.cerience.reader.cpdf;

import android.support.v4.view.ViewCompat;
import com.cerience.reader.app.Account;
import com.cerience.reader.fofi.FoFiTrueType;
import com.cerience.reader.pdf.CharCodeToUnicode;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.Gfx8BitFont;
import com.cerience.reader.pdf.GfxFont;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFObject;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.Page;
import com.cerience.reader.pdf.XRef;
import com.cerience.reader.render.FontObj;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public abstract class BaseFont {
    protected static final int FONT_UNITS = 1000;
    protected static final int SOURCE_FILE = 1;
    protected static final int SOURCE_NONE = 0;
    protected static final int SOURCE_USER = 2;
    protected static final int USE_DIRECT_OBJS = 1;
    protected static final int USE_INDIRECT_OBJS = 2;
    protected static FontCache fontCache = new FontCache();
    protected boolean dirty;
    protected String encoding;
    protected FontObj fontObj;
    protected float missingWidth;
    protected String name;
    protected CpdfRender pdfRender;
    protected ArrayList<PDFRef> refs = new ArrayList<>();
    protected float size;
    protected int source;

    public abstract int getNumRefs();

    protected abstract PDFDict makeFontDict(int i);

    protected abstract void renderToStream(int i, DataOutputStream dataOutputStream) throws Exception;

    static BaseFont getInstance(String name, float size, int color, int pageNum, CpdfRender pdfRender) {
        BaseFont font;
        Object obj = findFont(name, size, color, pageNum, pdfRender);
        if (obj instanceof FontObj) {
            font = getInstance((FontObj) obj, pdfRender);
        } else {
            if (obj instanceof PDFRef) {
                return getInstance((PDFRef) obj, name, size, color, pageNum, pdfRender);
            }
            font = getInstance(name, size, color, (String) null, pdfRender);
        }
        return font;
    }

    static BaseFont getInstance(PDFRef ref, String name, float size, int color, int pageNum, CpdfRender pdfRender) {
        int fontColor = color & ViewCompat.MEASURED_SIZE_MASK;
        XRef xref = pdfRender.getPage(pageNum).getResourceDict().getXRef();
        FontObj fontObj = makeFontObj(xref, ref, name, size, fontColor);
        BaseFont font = getInstance(fontObj, pdfRender);
        return font;
    }

    static BaseFont getInstance(String name, float size, int color, String encoding, CpdfRender pdfRender) {
        BaseFont font;
        int fontColor = color & ViewCompat.MEASURED_SIZE_MASK;
        BaseFont font2 = fontCache.find(name, size, fontColor, encoding);
        if (font2 != null) {
            return font2;
        }
        if (FontBase14.isBase14Font(name)) {
            font = new FontBase14(name, size, fontColor, encoding, pdfRender);
        } else if (encoding == null) {
            font = new FontType1(name, size, fontColor, encoding, pdfRender);
        } else {
            font = new FontType0(name, size, fontColor, encoding, pdfRender);
        }
        fontCache.add(font);
        return font;
    }

    static BaseFont getInstance(FontObj fontObj, CpdfRender pdfRender) {
        BaseFont font;
        BaseFont font2 = fontCache.find(fontObj);
        if (font2 != null) {
            return font2;
        }
        if (FontBase14.isBase14Font(fontObj.gfxFont.rsrcName)) {
            font = new FontBase14(fontObj, pdfRender);
        } else if (fontObj.gfxFont.isCIDFont()) {
            font = new FontType0(fontObj, pdfRender);
        } else {
            font = new FontType1(fontObj, pdfRender);
        }
        fontCache.add(font);
        return font;
    }

    static void clearFontCache() {
        fontCache.clear();
    }

    BaseFont(String name, float size, int color, String encoding, CpdfRender pdfRender) {
        this.name = name;
        this.size = size;
        this.pdfRender = pdfRender;
        this.encoding = encoding;
        this.fontObj = makeFontObj(size, color);
        if (this.fontObj.gfxFont.getID() != null) {
            this.refs.add(this.fontObj.gfxFont.getID());
        }
    }

    BaseFont(FontObj fontObj, CpdfRender pdfRender) {
        this.name = fontObj.gfxFont.getOrigName();
        this.size = convertDevToUserFontSize(fontObj.fontSize);
        this.refs.add(fontObj.gfxFont.getID());
        this.pdfRender = pdfRender;
        this.fontObj = fontObj;
        this.source = 1;
    }

    static float convertDevToUserFontSize(int devSize) {
        float userSize = devSize * 0.24f;
        float decimal = userSize - ((int) userSize);
        return (decimal == 0.0f || decimal == 0.25f || decimal == 0.5f || decimal == 0.75f) ? userSize : Math.round(userSize);
    }

    static int convertUserToDevFontSize(float size) {
        int devSize = (int) ((4.1666665f * size) + 0.5f);
        return devSize;
    }

    PDFRef getRef() {
        if (this.refs.isEmpty()) {
            return null;
        }
        return this.refs.get(0);
    }

    public PDFRef getRef(int index) {
        if (index < this.refs.size()) {
            return this.refs.get(index);
        }
        return null;
    }

    void addRef(PDFRef ref) {
        this.refs.add(ref);
    }

    void clearRefs() {
        this.refs.clear();
    }

    FontObj getFontObj() {
        return this.fontObj;
    }

    protected String getSubtype() {
        return "Type1";
    }

    String getBaseFontName() {
        return this.name;
    }

    String getRsrcName() {
        return this.name;
    }

    int getSource() {
        return this.source;
    }

    void setSource(int source) {
        this.source = source;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    float getSize() {
        return this.size;
    }

    int getFontHeight() {
        return this.fontObj.fontSize;
    }

    int getAscent() {
        float[] fontBBox = this.fontObj.gfxFont.getFontBBox();
        float height = (int) (fontBBox[3] - fontBBox[1]);
        if (height == 0.0f) {
            height = 1000.0f;
        }
        float ascent = fontBBox[3];
        if (ascent == 0.0f) {
            ascent = this.fontObj.gfxFont.getAscent();
            if (ascent == 0.0f) {
                ascent = 1000.0f;
            }
        }
        return (int) ((this.fontObj.fontSize * ascent) / height);
    }

    int getLineSpacing(int leading) {
        return leading != 0 ? (int) (((leading * 4.1666665f) + 50.0f) / 100.0f) : (getFontHeight() * 12) / 10;
    }

    float[] getGlyphWidths(char[] chars, int start, int length) {
        float[] widths = new float[length];
        this.fontObj.gfxFont.getGlyphWidths(chars, start, length, this.fontObj.fontSize, widths);
        return widths;
    }

    float getMissingWidth(float[] fontWidths) {
        if (this.missingWidth == 0.0f) {
            this.missingWidth = this.fontObj.gfxFont.getMissingWidth() / 1000;
            if (this.missingWidth == 0.0f && fontWidths != null) {
                float sumWidths = 0.0f;
                float maxWidth = 0.0f;
                int numWidths = fontWidths.length;
                for (int i = 0; i < numWidths; i++) {
                    sumWidths += fontWidths[i];
                    if (maxWidth < fontWidths[i]) {
                        maxWidth = fontWidths[i];
                    }
                }
                float avgWidth = sumWidths / numWidths;
                this.missingWidth = (avgWidth + maxWidth) / 2.0f;
            }
        }
        if (this.missingWidth == 0.0f) {
            this.missingWidth = (this.fontObj.fontSize * 3) / 5;
        }
        return this.missingWidth;
    }

    protected String getBaseEncoding() {
        return this.encoding;
    }

    char[] mapToCharCode(String unicode, boolean zeroNonmapped) {
        CharCodeToUnicode ctu = this.fontObj.gfxFont.getToUnicode();
        char[] chars = unicode.toCharArray();
        int length = unicode.length();
        for (int i = 0; i < length; i++) {
            if (chars[i] > 255) {
                int ch = ctu.mapToCharCode(chars[i]);
                if (ch != 0 || zeroNonmapped) {
                    chars[i] = (char) ch;
                } else {
                    chars[i] = 164;
                }
            }
        }
        return chars;
    }

    char mapToCharCode(char ch) {
        CharCodeToUnicode ctu = this.fontObj.gfxFont.getToUnicode();
        return (char) ctu.mapToCharCode(ch);
    }

    private static Object findFont(String name, float size, int color, int pageNum, CpdfRender pdfRender) {
        GfxFont gfxFont;
        int fontColor = color & ViewCompat.MEASURED_SIZE_MASK;
        Vector<FontObj> fontObjs = pdfRender.fontObjCacheGetAll();
        Iterator<FontObj> it = fontObjs.iterator();
        while (it.hasNext()) {
            FontObj fontObj = it.next();
            float userSize = convertDevToUserFontSize(fontObj.fontSize);
            if (fontObj.color == fontColor && userSize == size && (gfxFont = fontObj.gfxFont) != null && (gfxFont.getOrigName().equals(name) || gfxFont.rsrcName.equals(name))) {
                return fontObj;
            }
        }
        Page page = pdfRender.getPage(pageNum);
        PDFDict dict = page.getResourceDict();
        Object obj = dict.lookup("/Font");
        if (obj instanceof PDFDict) {
            Object obj2 = ((PDFDict) obj).lookupNF(Account.DIR_ROOT + name);
            if (obj2 instanceof PDFRef) {
                return (PDFRef) obj2;
            }
        }
        return null;
    }

    protected static FontObj makeFontObj(XRef xref, PDFRef ref, String name, float size, int color) {
        PDFDict dict = (PDFDict) xref.fetch(ref);
        GfxFont gfxFont = GfxFont.makeFont(xref, Account.DIR_ROOT + name, ref, dict);
        mapBuiltInFont(gfxFont);
        int devSize = convertUserToDevFontSize(size);
        int hashCode = FontObj.makeHashCode(devSize, color, true, false, 0, 0.0f, 100, 0, 0, 100, 0, gfxFont);
        return new FontObj(devSize, color, true, false, 0, 0.0f, 100, 0, 0, 100, 0, gfxFont, hashCode);
    }

    protected FontObj makeFontObj(float size, int color) {
        FontObj cachedFontObj = this.pdfRender.fontObjCacheGet(getRsrcName());
        if (matches(cachedFontObj, size, color)) {
            this.source = 1;
            this.dirty = false;
            return cachedFontObj;
        }
        this.source = 2;
        this.dirty = true;
        GfxFont gfxFont = GfxFont.makeFont(null, Account.DIR_ROOT + getRsrcName(), null, makeFontDict(1));
        mapBuiltInFont(gfxFont);
        int devSize = convertUserToDevFontSize(size);
        int hashCode = FontObj.makeHashCode(devSize, color, true, false, 0, 0.0f, 100, 0, 0, 100, 0, gfxFont);
        return new FontObj(devSize, color, true, false, 0, 0.0f, 100, 0, 0, 100, 0, gfxFont, hashCode);
    }

    boolean matches(FontObj fontObj, float size, int color) {
        if (fontObj == null || !getRsrcName().equals(fontObj.gfxFont.rsrcName)) {
            return false;
        }
        float userSize = convertDevToUserFontSize(fontObj.fontSize);
        return userSize == size && fontObj.color == color;
    }

    public byte[] renderToBytes(int index) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        try {
            renderToStream(index, dos);
            dos.flush();
            dos.close();
        } catch (Exception e) {
        }
        byte[] result = baos.toByteArray();
        return result;
    }

    protected void appendToDict(PDFDict dict, String key, Object object) {
        PDFObject obj = new PDFObject();
        obj.obj = object;
        if (object instanceof PDFRef) {
            obj.type = 10;
        } else if (object instanceof PDFDict) {
            obj.type = 8;
        } else if (object instanceof PDFArray) {
            obj.type = 7;
        } else if (object instanceof String) {
            obj.type = 5;
        }
        dict.add(key, obj);
    }

    private static void mapBuiltInFont(GfxFont gfxFont) {
        gfxFont.setFontSrc(4);
        if (gfxFont.baseTrueTypeFont != null) {
            String[] encoding = ((Gfx8BitFont) gfxFont).getEncoding();
            gfxFont.fontFile = gfxFont.baseTrueTypeFont;
            gfxFont.glyphPaths = gfxFont.baseTrueTypeFont.glyphPaths;
            gfxFont.glyphPathLoaded = gfxFont.baseTrueTypeFont.glyphPathLoaded;
            gfxFont.glyphBoxHeight = gfxFont.baseTrueTypeFont.glyphBoxHeight;
            gfxFont.charToGlyphTable = new int[256];
            FoFiTrueType ttFont = (FoFiTrueType) gfxFont.fontFile;
            boolean bHasDifferences = ((Gfx8BitFont) gfxFont).getHasDifferences();
            boolean bUseBaseFont = true;
            for (int num = 0; num < 256; num++) {
                String charName = encoding[num];
                if (charName != null) {
                    gfxFont.charToGlyphTable[num] = ttFont.mapNameToGID(charName);
                    if (gfxFont.charToGlyphTable[num] == 0) {
                        if (charName.equals("mu")) {
                            gfxFont.charToGlyphTable[num] = ttFont.mapNameToGID("mu1");
                        } else if (charName.equals("Omega")) {
                            gfxFont.charToGlyphTable[num] = ttFont.mapNameToGID("Ohm");
                        } else if (charName.equals(".notdef")) {
                            gfxFont.charToGlyphTable[num] = 0;
                        } else if (bHasDifferences) {
                            bUseBaseFont = false;
                        }
                    }
                }
            }
            if (bUseBaseFont) {
                gfxFont.setFontSrc(2);
            } else {
                gfxFont.setFontSrc(4);
                gfxFont.charToGlyphTable = null;
                gfxFont.baseTrueTypeFont = null;
            }
        }
        if (gfxFont.getType() == 5) {
            gfxFont.setFontSrc(3);
            float[] fontMat = gfxFont.getFontMatrix();
            float[] fontBBox = gfxFont.getFontBBox();
            if (fontMat[3] > 0.0f) {
                gfxFont.glyphBoxHeight = 1.0f / fontMat[3];
            } else {
                gfxFont.glyphBoxHeight = fontBBox[3] - fontBBox[1];
            }
        }
    }
}
