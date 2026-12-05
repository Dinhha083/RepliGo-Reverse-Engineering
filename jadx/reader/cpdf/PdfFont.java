package com.cerience.reader.cpdf;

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
import com.cerience.reader.pdf.XRef;
import com.cerience.reader.render.FontObj;

/* JADX INFO: loaded from: classes.dex */
public class PdfFont {
    public int color;
    public FontObj fontObj;
    protected float missingWidth;
    protected String name;
    protected CpdfRender pdfRender;
    protected String shortName;
    public float size;

    static PdfFont createInstance(GfxFont gfxFont, float size, int color, CpdfRender pdfRender) {
        int id = CPdfBase14.getBase14Id(gfxFont.rsrcName);
        if (id != -1) {
            PdfFont font = new CPdfBase14(gfxFont, size, color, pdfRender);
            return font;
        }
        PdfFont font2 = new PdfFont(gfxFont, size, color, pdfRender);
        return font2;
    }

    static PdfFont createInstance(String name, float size, int color, CpdfRender pdfRender) {
        int id = CPdfBase14.getBase14Id(name);
        if (id != -1) {
            PdfFont font = new CPdfBase14(CPdfBase14.shortNames[id], size, color, pdfRender);
            return font;
        }
        PdfFont font2 = new PdfFont(name, size, color, pdfRender);
        return font2;
    }

    PdfFont(String name, float size, int color, CpdfRender pdfRender) {
        this.shortName = name;
        this.size = size;
        this.color = color;
        this.pdfRender = pdfRender;
        createFontObj();
    }

    PdfFont(GfxFont gfxFont, float size, int color, CpdfRender pdfRender) {
        this.name = gfxFont.getOrigName();
        this.shortName = gfxFont.rsrcName;
        this.missingWidth = gfxFont.getMissingWidth();
        this.size = size;
        this.color = color;
        this.pdfRender = pdfRender;
        createFontObj(gfxFont);
    }

    String getShortName() {
        return this.shortName;
    }

    String getLongName() {
        return this.shortName;
    }

    FontObj getFontObj() {
        return this.fontObj;
    }

    static GfxFont makeGfxFont(XRef xref, PDFRef ref, String name) {
        Object obj = xref.fetch(ref);
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        GfxFont gfxFont = GfxFont.makeFont(xref, Account.DIR_ROOT + name, ref, (PDFDict) obj);
        mapBuiltInFont(gfxFont);
        return gfxFont;
    }

    int getFontHeight() {
        return this.fontObj.fontSize;
    }

    int getAscent() {
        int ascent = this.fontObj.gfxFont.getAscent();
        if (ascent == 0) {
            float[] fontBBox = this.fontObj.gfxFont.getFontBBox();
            ascent = (int) fontBBox[3];
            if (ascent == 0) {
                ascent = 1000;
            }
        }
        return ((this.fontObj.fontSize * ascent) + 500) / 1000;
    }

    int getLineSpacing(int leading) {
        return leading != 0 ? (int) (((leading * 4.1666665f) + 50.0f) / 100.0f) : (getFontHeight() * 12) / 10;
    }

    float[] getGlyphWidths(char[] glyphBuf, int start, int length) {
        float[] widths = new float[length];
        this.fontObj.gfxFont.getGlyphWidths(glyphBuf, start, length, this.fontObj.fontSize, widths);
        return widths;
    }

    float getMissingCharWidth(float[] gfxFontWidths) {
        if (this.missingWidth == 0.0f) {
            this.missingWidth = this.fontObj.gfxFont.getMissingWidth() / 1000;
            if (this.missingWidth == 0.0f) {
                float sumCharWidth = 0.0f;
                float maxCharWidth = 0.0f;
                int numGlyphs = gfxFontWidths.length;
                for (int i = 0; i < numGlyphs; i++) {
                    sumCharWidth += gfxFontWidths[i];
                    if (maxCharWidth < gfxFontWidths[i]) {
                        maxCharWidth = gfxFontWidths[i];
                    }
                }
                float avgCharWidth = sumCharWidth / numGlyphs;
                this.missingWidth = (avgCharWidth + maxCharWidth) / 2.0f;
                if (this.missingWidth == 0.0f) {
                    this.missingWidth = (this.fontObj.fontSize * 3) / 5;
                }
            }
        }
        return this.missingWidth;
    }

    float getTextWidth(String text) {
        char[] glyphBuf = mapToCharCode(text, true);
        float[] glyphWidths = getGlyphWidths(glyphBuf, 0, glyphBuf.length);
        float sumCharWidth = 0.0f;
        for (float f : glyphWidths) {
            sumCharWidth += f;
        }
        return sumCharWidth;
    }

    int getGlyphHeight() {
        return this.fontObj.fontSize;
    }

    char[] mapToCharCode(String text, boolean zeroNonmapped) {
        char[] chars = text.toCharArray();
        int length = text.length();
        CharCodeToUnicode ctu = this.fontObj.gfxFont.getToUnicode();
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

    private void createFontObj() {
        GfxFont gfxFont = GfxFont.makeFont(null, Account.DIR_ROOT + getShortName(), null, createType1Dict());
        mapBuiltInFont(gfxFont);
        createFontObj(gfxFont);
    }

    private void createFontObj(GfxFont gfxFont) {
        int fontSize = (int) ((this.size * 4.1666665f) + 0.5f);
        int hashCode = makeFontHashCode(gfxFont, fontSize, this.color);
        this.fontObj = this.pdfRender.fontObjCacheGet(hashCode);
        if (this.fontObj == null) {
            this.fontObj = new FontObj(fontSize, this.color, true, false, 0, 0.0f, 100, 0, 0, 100, 0, gfxFont, hashCode);
            this.pdfRender.fontObjCachePut(hashCode, this.fontObj);
        }
    }

    private PDFDict createType1Dict() {
        PDFDict fontDict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/Font";
        fontDict.add("/Type", obj);
        obj.obj = "/Type1";
        fontDict.add("/Subtype", obj);
        obj.obj = Account.DIR_ROOT + getLongName();
        fontDict.add("/BaseFont", obj);
        obj.obj = Account.DIR_ROOT + getShortName();
        fontDict.add("/Name", obj);
        String diffs = getDifferences();
        if (diffs != null) {
            PDFDict encodingDict = new PDFDict(null);
            obj.obj = "/Encoding";
            encodingDict.add("/Type", obj);
            obj.type = 7;
            obj.obj = createDiffsArray(diffs);
            encodingDict.add("/Differences", obj);
            obj.type = 8;
            obj.obj = encodingDict;
            fontDict.add("/Encoding", obj);
        }
        return fontDict;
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
            gfxFont.glyphBoxHeight = fontBBox[3] - fontBBox[1];
            if (gfxFont.glyphBoxHeight <= 0.0f) {
                if (fontMat[3] > 0.0f) {
                    gfxFont.glyphBoxHeight = 1.0f / fontMat[3];
                } else {
                    gfxFont.glyphBoxHeight = 1.0f;
                }
            }
        }
    }

    private int makeFontHashCode(GfxFont gfxFont, int size, int color) {
        int result = gfxFont.rsrcName.hashCode() + 527;
        int result2 = (((((((((((result * 31) + gfxFont.getName().hashCode()) * 31) + gfxFont.getType()) * 31) + gfxFont.getFontSrc()) * 31) + gfxFont.getFlags()) * 31) + size) * 31) + color;
        String diffs = getDifferences();
        if (diffs != null) {
            return (result2 * 31) + diffs.hashCode();
        }
        return result2;
    }

    String getDifferences() {
        return null;
    }

    PDFArray createDiffsArray(String diffs) {
        PDFArray array = new PDFArray(null);
        int nextSpace = -1;
        int curSlash = diffs.indexOf(47);
        int nextSlash = diffs.indexOf(47, curSlash + 1);
        while (curSlash < diffs.length()) {
            if (curSlash < nextSpace) {
                if (nextSlash < nextSpace) {
                    array.add(diffs.substring(curSlash, nextSlash));
                } else {
                    array.add(diffs.substring(curSlash, nextSpace));
                }
                curSlash = nextSlash;
                nextSlash = diffs.indexOf(47, curSlash + 1);
                if (nextSlash == -1) {
                    nextSlash = diffs.length();
                }
            } else {
                array.add(Integer.valueOf(Integer.parseInt(diffs.substring(nextSpace + 1, curSlash))));
                nextSpace = diffs.indexOf(32, curSlash);
                if (nextSpace == -1) {
                    nextSpace = Integer.MAX_VALUE;
                }
            }
        }
        return array;
    }

    static class CPdfBase14 extends PdfFont {
        private static String[] longNames = {"Courier", "Courier-Bold", "Courier-Oblique", "Courier-BoldOblique", "Helvetica", "Helvetica-Bold", "Helvetica-Oblique", "Helvetica-BoldOblique", "Times", "Times-Bold", "Times-Italic", "Times-BoldItalic", "Symbol", "ZapfDingbats"};
        public static String[] shortNames = {"Cour", "CoBl", "CoOb", "CoBO", "Helv", "HeBl", "HeOb", "HeBO", "Times", "TiBl", "TiIt", "TiBI", "Symb", "ZaDb"};
        private static String differences = "24/breve/caron/circumflex/dotaccent/hungarumlaut/ogonek/ring/tilde 39/quotesingle 96/grave 128/bullet/dagger/daggerdbl/ellipsis/emdash/endash/florin/fraction/guilsinglleft/guilsinglright/minus/perthousand/quotedblbase/quotedblleft/quotedblright/quoteleft/quoteright/quotesinglbase/trademark/fi/fl/Lslash/OE/Scaron/Ydieresis/Zcaron/dotlessi/lslash/oe/scaron/zcaron 160/Euro 164/currency 166/brokenbar 168/dieresis/copyright/ordfeminine 172/logicalnot/.notdef/registered/macron/degree/plusminus/twosuperior/threesuperior/acute/mu 183/periodcentered/cedilla/onesuperior/ordmasculine 188/onequarter/onehalf/threequarters 192/Agrave/Aacute/Acircumflex/Atilde/Adieresis/Aring/AE/Ccedilla/Egrave/Eacute/Ecircumflex/Edieresis/Igrave/Iacute/Icircumflex/Idieresis/Eth/Ntilde/Ograve/Oacute/Ocircumflex/Otilde/Odieresis/multiply/Oslash/Ugrave/Uacute/Ucircumflex/Udieresis/Yacute/Thorn/germandbls/agrave/aacute/acircumflex/atilde/adieresis/aring/ae/ccedilla/egrave/eacute/ecircumflex/edieresis/igrave/iacute/icircumflex/idieresis/eth/ntilde/ograve/oacute/ocircumflex/otilde/odieresis/divide/oslash/ugrave/uacute/ucircumflex/udieresis/yacute/thorn/ydieresis";

        static int getBase14Id(String name) {
            int id = 0;
            for (String fname : shortNames) {
                if (fname.equals(name)) {
                    return id;
                }
                id++;
            }
            int id2 = 0;
            for (String fname2 : longNames) {
                if (fname2.equals(name)) {
                    return id2;
                }
                id2++;
            }
            return -1;
        }

        CPdfBase14(String name, float size, int color, CpdfRender pdfRender) {
            super(name, size, color, pdfRender);
        }

        CPdfBase14(GfxFont gfxFont, float size, int color, CpdfRender pdfRender) {
            super(gfxFont, size, color, pdfRender);
        }

        @Override // com.cerience.reader.cpdf.PdfFont
        String getLongName() {
            int id = 0;
            for (String fname : shortNames) {
                if (fname.equals(this.shortName)) {
                    return longNames[id];
                }
                id++;
            }
            return longNames[4];
        }

        @Override // com.cerience.reader.cpdf.PdfFont
        String getDifferences() {
            if (this.shortName.equals("Symb") || this.shortName.equals("ZaDb")) {
                return null;
            }
            return differences;
        }
    }
}
