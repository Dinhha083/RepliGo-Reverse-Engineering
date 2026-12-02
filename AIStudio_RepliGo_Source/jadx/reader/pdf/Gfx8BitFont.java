package com.cerience.reader.pdf;

import android.graphics.Bitmap;
import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.app.Account;
import com.cerience.reader.fofi.FoFiBase;
import com.cerience.reader.fofi.FoFiTrueType;
import com.cerience.reader.fofi.FoFiType1;
import com.cerience.reader.fofi.FoFiType1C;
import com.cerience.reader.render.EncodedImage;
import com.cerience.reader.render.GlyphObj;
import com.cerience.reader.render.ImageObj;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.google.android.gms.games.GamesClient;
import java.util.Enumeration;
import java.util.Vector;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class Gfx8BitFont extends GfxFont {
    private static final StdFontMapEntry[] stdFontMap = {new StdFontMapEntry("Arial", "Helvetica"), new StdFontMapEntry("Arial,Bold", "Helvetica-Bold"), new StdFontMapEntry("Arial,BoldItalic", "Helvetica-BoldOblique"), new StdFontMapEntry("Arial,Italic", "Helvetica-Oblique"), new StdFontMapEntry("Arial-Bold", "Helvetica-Bold"), new StdFontMapEntry("Arial-BoldItalic", "Helvetica-BoldOblique"), new StdFontMapEntry("Arial-BoldItalicMT", "Helvetica-BoldOblique"), new StdFontMapEntry("Arial-BoldMT", "Helvetica-Bold"), new StdFontMapEntry("Arial-Italic", "Helvetica-Oblique"), new StdFontMapEntry("Arial-ItalicMT", "Helvetica-Oblique"), new StdFontMapEntry("ArialMT", "Helvetica"), new StdFontMapEntry("Courier,Bold", "Courier-Bold"), new StdFontMapEntry("Courier,BoldItalic", "Courier-BoldOblique"), new StdFontMapEntry("Courier,Italic", "Courier-Oblique"), new StdFontMapEntry("CourierNew", "Courier"), new StdFontMapEntry("CourierNew,Bold", "Courier-Bold"), new StdFontMapEntry("CourierNew,BoldItalic", "Courier-BoldOblique"), new StdFontMapEntry("CourierNew,Italic", "Courier-Oblique"), new StdFontMapEntry("CourierNew-Bold", "Courier-Bold"), new StdFontMapEntry("CourierNew-BoldItalic", "Courier-BoldOblique"), new StdFontMapEntry("CourierNew-Italic", "Courier-Oblique"), new StdFontMapEntry("CourierNewPS-BoldItalicMT", "Courier-BoldOblique"), new StdFontMapEntry("CourierNewPS-BoldMT", "Courier-Bold"), new StdFontMapEntry("CourierNewPS-ItalicMT", "Courier-Oblique"), new StdFontMapEntry("CourierNewPSMT", "Courier"), new StdFontMapEntry("Helvetica,Bold", "Helvetica-Bold"), new StdFontMapEntry("Helvetica,BoldItalic", "Helvetica-BoldOblique"), new StdFontMapEntry("Helvetica,Italic", "Helvetica-Oblique"), new StdFontMapEntry("Helvetica-BoldItalic", "Helvetica-BoldOblique"), new StdFontMapEntry("Helvetica-Italic", "Helvetica-Oblique"), new StdFontMapEntry("Symbol,Bold", "Symbol"), new StdFontMapEntry("Symbol,BoldItalic", "Symbol"), new StdFontMapEntry("Symbol,Italic", "Symbol"), new StdFontMapEntry("TimesNewRoman", "Times-Roman"), new StdFontMapEntry("TimesNewRoman,Bold", "Times-Bold"), new StdFontMapEntry("TimesNewRoman,BoldItalic", "Times-BoldItalic"), new StdFontMapEntry("TimesNewRoman,Italic", "Times-Italic"), new StdFontMapEntry("TimesNewRoman-Bold", "Times-Bold"), new StdFontMapEntry("TimesNewRoman-BoldItalic", "Times-BoldItalic"), new StdFontMapEntry("TimesNewRoman-Italic", "Times-Italic"), new StdFontMapEntry("TimesNewRomanPS", "Times-Roman"), new StdFontMapEntry("TimesNewRomanPS-Bold", "Times-Bold"), new StdFontMapEntry("TimesNewRomanPS-BoldItalic", "Times-BoldItalic"), new StdFontMapEntry("TimesNewRomanPS-BoldItalicMT", "Times-BoldItalic"), new StdFontMapEntry("TimesNewRomanPS-BoldMT", "Times-Bold"), new StdFontMapEntry("TimesNewRomanPS-Italic", "Times-Italic"), new StdFontMapEntry("TimesNewRomanPS-ItalicMT", "Times-Italic"), new StdFontMapEntry("TimesNewRomanPSMT", "Times-Roman"), new StdFontMapEntry("TimesNewRomanPSMT,Bold", "Times-Bold"), new StdFontMapEntry("TimesNewRomanPSMT,BoldItalic", "Times-BoldItalic"), new StdFontMapEntry("TimesNewRomanPSMT,Italic", "Times-Italic")};
    private PDFDict charProcs;
    private String[] enc;
    private boolean hasDifferences;
    private boolean hasEncoding;
    private PDFDict resources;
    private int type3FillColor;
    private boolean usesMacRomanEnc;
    private int[] widths;

    private static class StdFontMapEntry {
        String altName;
        String properName;

        StdFontMapEntry(String altNameA, String properNameA) {
            this.altName = altNameA;
            this.properName = properNameA;
        }
    }

    Gfx8BitFont(XRef xref, PDFRef idA, String nameA, int typeA, PDFDict fontDict) {
        FoFiType1C ffT1C;
        int i;
        BuiltinFontWidth w;
        BuiltinFontWidth w2;
        CharCodeToUnicode utu;
        int n;
        FoFiType1 ffT1;
        super(idA, nameA);
        this.enc = new String[256];
        this.widths = new int[256];
        this.type3FillColor = -16777216;
        int[] toUnicode = new int[256];
        int[] uBuf = new int[8];
        this.type = typeA;
        if (this.name != null) {
            StringBuffer name2 = new StringBuffer(this.name);
            int i2 = 0;
            while (i2 < name2.length()) {
                if (name2.charAt(i2) == ' ') {
                    name2.deleteCharAt(i2);
                } else {
                    i2++;
                }
            }
            int a = 0;
            int b = stdFontMap.length;
            while (b - a > 1) {
                int m = (a + b) / 2;
                if (name2.toString().compareTo(stdFontMap[m].altName) >= 0) {
                    a = m;
                } else {
                    b = m;
                }
            }
            if (name2.toString().equals(stdFontMap[a].altName)) {
                this.name = stdFontMap[a].properName;
            }
        }
        BuiltinFont builtinFont = null;
        if (this.name != null) {
            for (int i3 = 0; i3 < 14; i3++) {
                if (this.name.equals(BuiltinFontTables.obj.getBuiltinFontName(i3))) {
                    builtinFont = BuiltinFontTables.obj.getBuiltinFont(i3);
                    break;
                }
            }
        }
        if (builtinFont != null) {
            this.ascent = builtinFont.ascent;
            this.descent = builtinFont.descent;
            this.fontBBox[0] = builtinFont.bbox[0];
            this.fontBBox[1] = builtinFont.bbox[1];
            this.fontBBox[2] = builtinFont.bbox[2];
            this.fontBBox[3] = builtinFont.bbox[3];
            this.flags = builtinFont.flags;
        } else {
            this.ascent = 950;
            this.descent = -350;
            float[] fArr = this.fontBBox;
            float[] fArr2 = this.fontBBox;
            float[] fArr3 = this.fontBBox;
            this.fontBBox[3] = 0.0f;
            fArr3[2] = 0.0f;
            fArr2[1] = 0.0f;
            fArr[0] = 0.0f;
        }
        readFontDescriptor(xref, fontDict);
        if (builtinFont != null && this.embFontID == null) {
            this.ascent = builtinFont.ascent;
            this.descent = builtinFont.descent;
            this.fontBBox[0] = builtinFont.bbox[0];
            this.fontBBox[1] = builtinFont.bbox[1];
            this.fontBBox[2] = builtinFont.bbox[2];
            this.fontBBox[3] = builtinFont.bbox[3];
        }
        float[] fArr4 = this.fontMat;
        this.fontMat[3] = 1.0f;
        fArr4[0] = 1.0f;
        float[] fArr5 = this.fontMat;
        float[] fArr6 = this.fontMat;
        float[] fArr7 = this.fontMat;
        this.fontMat[5] = 0.0f;
        fArr7[4] = 0.0f;
        fArr6[2] = 0.0f;
        fArr5[1] = 0.0f;
        Object obj1 = fontDict.lookup("/FontMatrix");
        if (obj1 instanceof PDFArray) {
            for (int i4 = 0; i4 < 6 && i4 < ((PDFArray) obj1).getLength(); i4++) {
                Object obj2 = ((PDFArray) obj1).get(i4);
                if (obj2 instanceof Number) {
                    this.fontMat[i4] = ((Number) obj2).floatValue();
                }
            }
        }
        this.charProcs = null;
        this.resources = null;
        if (this.type == 5) {
            this.glyphObjs = new GlyphObj[256];
            this.charProcType = new int[256];
            Object obj3 = fontDict.lookup("/FontBBox");
            if (obj3 instanceof PDFArray) {
                for (int i5 = 0; i5 < 4 && i5 < ((PDFArray) obj3).getLength(); i5++) {
                    Object obj4 = ((PDFArray) obj3).get(i5);
                    if (obj4 instanceof Number) {
                        this.fontBBox[i5] = ((Number) obj4).floatValue();
                    }
                }
                if (this.fontBBox[2] < this.fontBBox[0]) {
                    float temp0 = this.fontBBox[0];
                    this.fontBBox[0] = this.fontBBox[2];
                    this.fontBBox[2] = temp0;
                }
                if (this.fontBBox[3] < this.fontBBox[1]) {
                    float temp1 = this.fontBBox[1];
                    this.fontBBox[1] = this.fontBBox[3];
                    this.fontBBox[3] = temp1;
                }
                if (this.fontBBox[0] <= 0.0f && this.fontBBox[1] <= 0.0f && this.fontBBox[2] == 1000.0f && this.fontBBox[3] == 1000.0f && this.fontMat[3] != 0.0f) {
                    float h = Math.abs(1.0f / this.fontMat[3]);
                    if (h > 1.0f) {
                        this.fontBBox[1] = (-h) / 3.0f;
                        this.fontBBox[2] = h;
                        this.fontBBox[3] = h;
                    } else {
                        this.fontBBox[1] = -33.0f;
                        this.fontBBox[2] = 100.0f;
                        this.fontBBox[3] = 100.0f;
                    }
                }
            }
            Object obj5 = fontDict.lookup("/CharProcs");
            if (obj5 instanceof PDFDict) {
                this.charProcs = (PDFDict) obj5;
            } else {
                PDFError.error(-1, "Missing or invalid CharProcs dictionary in Type 3 font");
            }
            Object obj6 = fontDict.lookup("/Resources");
            if (obj6 instanceof PDFDict) {
                this.resources = (PDFDict) obj6;
            }
        }
        this.hasEncoding = false;
        this.usesMacRomanEnc = false;
        String[] baseEnc = null;
        boolean baseEncFromFontFile = false;
        Object obj7 = fontDict.lookup("/Encoding");
        if (obj7 instanceof PDFDict) {
            Object obj8 = ((PDFDict) obj7).lookup("/BaseEncoding");
            if (obj8 == "/MacRomanEncoding") {
                this.hasEncoding = true;
                this.usesMacRomanEnc = true;
                baseEnc = FontEncodingTables.macRomanEncoding;
            } else if (obj8 == "/MacExpertEncoding") {
                this.hasEncoding = true;
                baseEnc = FontEncodingTables.macExpertEncoding;
            } else if (obj8 == "/WinAnsiEncoding") {
                this.hasEncoding = true;
                baseEnc = FontEncodingTables.winAnsiEncoding;
            }
        } else if (obj7 == "/MacRomanEncoding") {
            this.hasEncoding = true;
            this.usesMacRomanEnc = true;
            baseEnc = FontEncodingTables.macRomanEncoding;
        } else if (obj7 == "/MacExpertEncoding") {
            this.hasEncoding = true;
            baseEnc = FontEncodingTables.macExpertEncoding;
        } else if (obj7 == "/WinAnsiEncoding") {
            this.hasEncoding = true;
            baseEnc = FontEncodingTables.winAnsiEncoding;
        }
        if (this.type == 2 && (this.extFontFile != null || this.embFontID != null)) {
            if (this.extFontFile != null) {
                ffT1 = FoFiType1.load(this.extFontFile);
            } else {
                ffT1 = (FoFiType1) xref.objCacheGet(this.embFontID.getNum());
                if (ffT1 == null) {
                    byte[] buf = FoFiBase.readEmbFontFile(this.embFontStr);
                    ffT1 = FoFiType1.make(buf, buf.length);
                }
            }
            if (ffT1 != null) {
                if (ffT1.getName() != null && ffT1.charToGlyphTable != null) {
                    this.glyphPaths = ffT1.glyphPaths;
                    this.glyphPathLoaded = ffT1.glyphPathLoaded;
                    this.charToGlyphTable = new int[ffT1.charToGlyphTable.length];
                    System.arraycopy(this.charToGlyphTable, 0, ffT1.charToGlyphTable, 0, ffT1.charToGlyphTable.length);
                    this.embFontName = ffT1.getName();
                }
                if (baseEnc == null) {
                    baseEnc = ffT1.getEncoding();
                    baseEncFromFontFile = true;
                }
            }
            this.fontFile = ffT1;
        } else if (this.type == 3 && (this.extFontFile != null || this.embFontID != null)) {
            if (this.extFontFile != null) {
                ffT1C = FoFiType1C.load(this.extFontFile);
            } else {
                ffT1C = (FoFiType1C) xref.objCacheGet(this.embFontID.getNum());
                if (ffT1C == null) {
                    byte[] buf2 = FoFiBase.readEmbFontFile(this.embFontStr);
                    ffT1C = FoFiType1C.make(buf2, buf2.length);
                }
            }
            if (ffT1C != null) {
                if (ffT1C.getName() != null) {
                    this.glyphPaths = ffT1C.glyphPaths;
                    this.glyphPathLoaded = ffT1C.glyphPathLoaded;
                    this.charToGlyphTable = new int[ffT1C.charToGlyphTable.length];
                    System.arraycopy(this.charToGlyphTable, 0, ffT1C.charToGlyphTable, 0, ffT1C.charToGlyphTable.length);
                    this.glyphBoxHeight = ffT1C.glyphBoxHeight;
                    this.embFontName = ffT1C.getName();
                }
                if (baseEnc == null) {
                    baseEnc = ffT1C.getEncoding();
                    baseEncFromFontFile = true;
                }
            }
            this.fontFile = ffT1C;
        }
        if (baseEnc == null) {
            if (builtinFont != null && this.embFontID == null) {
                baseEnc = builtinFont.defaultBaseEnc;
                this.hasEncoding = true;
            } else if (this.type == 6) {
                baseEnc = FontEncodingTables.winAnsiEncoding;
            } else {
                baseEnc = FontEncodingTables.standardEncoding;
            }
        }
        for (int i6 = 0; i6 < 256; i6++) {
            this.enc[i6] = baseEnc[i6];
        }
        if (this.type == 3 && ((this.extFontFile != null || this.embFontID != null) && baseEncFromFontFile)) {
            for (int i7 = 0; i7 < 256; i7++) {
                if (this.enc[i7] == null && FontEncodingTables.standardEncoding[i7] != null) {
                    this.enc[i7] = FontEncodingTables.standardEncoding[i7];
                }
            }
        }
        if (obj7 instanceof PDFDict) {
            Object obj9 = ((PDFDict) obj7).lookup("/Differences");
            if (obj9 instanceof PDFArray) {
                this.hasEncoding = true;
                this.hasDifferences = true;
                int code = 0;
                for (int i8 = 0; i8 < ((PDFArray) obj9).getLength(); i8++) {
                    Object obj10 = ((PDFArray) obj9).get(i8);
                    if (obj10 instanceof Integer) {
                        code = ((Integer) obj10).intValue();
                    } else if ((obj10 instanceof String) && ((String) obj10).startsWith(Account.DIR_ROOT)) {
                        if (code >= 0 && code < 256) {
                            this.enc[code] = ((String) obj10).substring(1);
                        }
                        code++;
                    } else {
                        PDFError.error(-1, "Wrong type in font encoding resource differences");
                    }
                }
            }
        }
        boolean hex = false;
        int missing = 0;
        for (int code2 = 0; code2 < 256; code2++) {
            String charName = this.enc[code2];
            if (charName != null) {
                int iMapNameToUnicode = GlobalParams.obj.mapNameToUnicode(charName);
                toUnicode[code2] = iMapNameToUnicode;
                if (iMapNameToUnicode == 0 && !charName.equals(".notdef")) {
                    if ((charName.length() == 3 && isalpha(charName.charAt(0)) && isxdigit(charName.charAt(1)) && isxdigit(charName.charAt(2)) && ((charName.charAt(1) >= 'a' && charName.charAt(1) <= 'f') || ((charName.charAt(1) >= 'A' && charName.charAt(1) <= 'F') || ((charName.charAt(2) >= 'a' && charName.charAt(2) <= 'f') || (charName.charAt(2) >= 'A' && charName.charAt(2) <= 'F'))))) || (charName.length() == 2 && isxdigit(charName.charAt(0)) && isxdigit(charName.charAt(1)) && ((charName.charAt(0) >= 'a' && charName.charAt(0) <= 'f') || ((charName.charAt(0) >= 'A' && charName.charAt(0) <= 'F') || ((charName.charAt(1) >= 'a' && charName.charAt(1) <= 'f') || (charName.charAt(1) >= 'A' && charName.charAt(1) <= 'F')))))) {
                        hex = true;
                    }
                    missing = 1;
                }
            } else {
                toUnicode[code2] = 0;
            }
        }
        if (missing != 0 && GlobalParams.obj.getMapNumericCharNames()) {
            for (int code3 = 0; code3 < 256; code3++) {
                String charName2 = this.enc[code3];
                if (charName2 != null && toUnicode[code3] == 0 && !charName2.equals(".notdef")) {
                    int n2 = charName2.length();
                    int code4 = -1;
                    if (hex && n2 == 3 && isalpha(charName2.charAt(0)) && isxdigit(charName2.charAt(1)) && isxdigit(charName2.charAt(2))) {
                        code4 = parseHexInt(charName2, 1);
                    } else if (hex && n2 == 2 && isxdigit(charName2.charAt(0)) && isxdigit(charName2.charAt(1))) {
                        code4 = parseHexInt(charName2, 0);
                    } else if (!hex && n2 >= 2 && n2 <= 4 && isdigit(charName2.charAt(0)) && isdigit(charName2.charAt(1))) {
                        code4 = parseDecInt(charName2, 0);
                    } else if (n2 >= 3 && n2 <= 5 && isdigit(charName2.charAt(1)) && isdigit(charName2.charAt(2))) {
                        code4 = parseDecInt(charName2, 1);
                    } else if (n2 >= 4 && n2 <= 6 && isdigit(charName2.charAt(2)) && isdigit(charName2.charAt(3))) {
                        code4 = parseDecInt(charName2, 2);
                    }
                    if (code4 >= 0 && code4 <= 255) {
                        toUnicode[code3] = code4;
                    }
                }
            }
        } else if (missing != 0 && GlobalParams.obj.getMapUnknownCharNames()) {
            for (int code5 = 0; code5 < 256; code5++) {
                if (toUnicode[code5] == 0) {
                    toUnicode[code5] = code5;
                }
            }
        }
        this.ctu = CharCodeToUnicode.make8BitToUnicode(toUnicode);
        readToUnicodeCMap(fontDict, 8, this.ctu);
        if (this.name != null && (utu = GlobalParams.obj.getUnicodeToUnicode(this.name)) != null) {
            int[] toUnicode2 = new int[256];
            for (int i9 = 0; i9 < 256; i9++) {
                toUnicode2[i9] = 0;
            }
            CharCodeToUnicode ctu2 = CharCodeToUnicode.make8BitToUnicode(toUnicode2);
            for (int i10 = 0; i10 < 256; i10++) {
                if (this.ctu.mapToUnicode(i10, uBuf) >= 1 && (n = utu.mapToUnicode(uBuf[0], uBuf)) >= 1) {
                    ctu2.setMapping(i10, uBuf, n);
                }
            }
            this.ctu = ctu2;
        }
        for (int code6 = 0; code6 < 256; code6++) {
            this.widths[code6] = this.missingWidth;
        }
        Object obj11 = fontDict.lookup("/FirstChar");
        int firstChar = obj11 instanceof Integer ? ((Integer) obj11).intValue() : 0;
        firstChar = (firstChar < 0 || firstChar > 255) ? 0 : firstChar;
        Object obj12 = fontDict.lookup("/LastChar");
        int lastChar = obj12 instanceof Integer ? ((Integer) obj12).intValue() : MotionEventCompat.ACTION_MASK;
        lastChar = (lastChar < 0 || lastChar > 255) ? MotionEventCompat.ACTION_MASK : lastChar;
        double mul = this.type == 5 ? this.fontMat[0] * 1000.0f : 1.0f;
        Object obj13 = fontDict.lookup("/Widths");
        if (obj13 instanceof PDFArray) {
            this.flags |= 1;
            lastChar = ((PDFArray) obj13).getLength() < (lastChar - firstChar) + 1 ? (((PDFArray) obj13).getLength() + firstChar) - 1 : lastChar;
            for (int code7 = firstChar; code7 <= lastChar; code7++) {
                Object obj14 = ((PDFArray) obj13).get(code7 - firstChar);
                if (obj14 instanceof Number) {
                    this.widths[code7] = (int) (((double) ((Number) obj14).floatValue()) * mul);
                    if (this.widths[code7] != this.widths[firstChar]) {
                        this.flags &= -2;
                    }
                }
            }
        } else if (builtinFont != null) {
            BuiltinFontWidth w3 = builtinFont.getWidth("space");
            if (w3 != null) {
                this.widths[32] = w3.width;
            }
            for (int code8 = 0; code8 < 256; code8++) {
                if (this.enc[code8] != null && (w2 = builtinFont.getWidth(this.enc[code8])) != null) {
                    this.widths[code8] = w2.width;
                }
            }
        } else {
            if (isFixedWidth()) {
                i = 0;
            } else if (isSerif()) {
                i = 8;
            } else {
                i = 4;
            }
            i = isBold() ? i + 2 : i;
            builtinFont = BuiltinFontTables.obj.getBuiltinFont(BuiltinFontTables.fontSubst[isItalic() ? i + 1 : i]);
            BuiltinFontWidth w4 = builtinFont.getWidth("space");
            if (w4 != null) {
                this.widths[32] = w4.width;
            }
            for (int code9 = 0; code9 < 256; code9++) {
                if (this.enc[code9] != null && (w = builtinFont.getWidth(this.enc[code9])) != null) {
                    this.widths[code9] = w.width;
                }
            }
        }
        if (this.embFontID == null && this.type != 5 && builtinFont != null) {
            this.baseTrueTypeFont = builtinFont.baseTrueTypeFont;
            if (builtinFont != null) {
                this.flags = builtinFont.flags;
            }
        }
        if (this.type == 5 && this.fontBBox[0] == 0.0f && this.fontBBox[1] == 0.0f && this.fontBBox[2] == 0.0f && this.fontBBox[3] == 0.0f) {
            float maxHeight = 0.0f;
            char[] glyphBuf = new char[1];
            for (char glyph = 0; glyph < 256; glyph = (char) (glyph + 1)) {
                glyphBuf[0] = glyph;
                makeType3Bitmaps(glyphBuf, 1, -16777216);
                if (this.charProcType[glyph] == 2) {
                    Vector<RenderObj> ros = this.glyphObjs[glyph].renderObjs;
                    Enumeration<RenderObj> en1 = ros.elements();
                    while (en1.hasMoreElements()) {
                        RenderObj ro = en1.nextElement();
                        int height = Math.max(Math.abs(ro.userBBox.f167y), Math.abs(ro.userBBox.f167y + ro.userBBox.height));
                        if (ro instanceof ImageObj) {
                            ImageObj imageObj = (ImageObj) ro;
                            height = (int) (imageObj.uly + 0.5f);
                        }
                        if (height > maxHeight) {
                            maxHeight = height;
                        }
                    }
                }
            }
            this.fontBBox[3] = 1.5f * maxHeight;
            if (this.fontMat[3] > 0.0f) {
                float height2 = 1.0f / this.fontMat[3];
                if (height2 > this.fontBBox[3]) {
                    this.fontBBox[3] = height2;
                }
            }
        }
    }

    BuiltinFont findSubstFont() {
        int i;
        if (isFixedWidth()) {
            i = 0;
        } else if (isSerif()) {
            i = 8;
        } else {
            i = 4;
        }
        if (isBold() || this.origName.indexOf("Bold") != -1) {
            i += 2;
        }
        if (isItalic()) {
            i++;
        }
        return BuiltinFontTables.obj.getBuiltinFont(BuiltinFontTables.fontSubst[i]);
    }

    boolean isalpha(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    boolean isdigit(char c) {
        return c >= '0' && c <= '9';
    }

    boolean isxdigit(char c) {
        return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
    }

    int parseDecInt(String s, int start) {
        int end = start;
        while (end < s.length() && isdigit(s.charAt(end))) {
            end++;
        }
        try {
            return Integer.parseInt(s.substring(start, end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    int parseHexInt(String s, int start) {
        int end = start;
        while (end < s.length() && isxdigit(s.charAt(end))) {
            end++;
        }
        try {
            return Integer.parseInt(s.substring(start, end), 16);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override // com.cerience.reader.pdf.GfxFont
    void getNextChar(GfxFontChar ch, String s, int start, int len) {
        ch.f74n = 1;
        ch.code = s.charAt(start) & 255;
        ch.uLen = this.ctu.mapToUnicode(ch.code, ch.f75u);
        ch.f72dx = this.widths[ch.code];
        ch.originY = 0;
        ch.originX = 0;
        ch.f73dy = 0;
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public void getGlyphWidths(char[] glyphs, int start, int len, int fontHeight, float[] glyphWidths) {
        for (int i = start; i < start + len; i++) {
            glyphWidths[i] = (this.widths[glyphs[i]] * fontHeight) / 1000.0f;
        }
    }

    public int[] getWidthsArray() {
        return this.widths;
    }

    int getCharUnicode(int code, int[] u) {
        int uLen = this.ctu.mapToUnicode(code, u);
        return uLen;
    }

    public String[] getEncoding() {
        return this.enc;
    }

    /* JADX WARN: Code duplicated, block: B:102:0x00d6 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:68:0x00c1  */
    /* JADX WARN: Code duplicated, block: B:70:0x00cb  */
    int[] getCodeToGIDMap(FoFiTrueType ff) {
        String charName;
        int code;
        int[] u = new int[1];
        int[] map = new int[256];
        for (int i = 0; i < 256; i++) {
            map[i] = 0;
        }
        int msSymbolCmap = -1;
        int macRomanCmap = -1;
        int unicodeCmap = -1;
        for (int i2 = 0; i2 < ff.getNumCmaps(); i2++) {
            int cmapPlatform = ff.getCmapPlatform(i2);
            int cmapEncoding = ff.getCmapEncoding(i2);
            if ((cmapPlatform == 3 && cmapEncoding == 1) || cmapPlatform == 0) {
                unicodeCmap = i2;
            } else if (cmapPlatform == 1 && cmapEncoding == 0) {
                macRomanCmap = i2;
            } else if (cmapPlatform == 3 && cmapEncoding == 0) {
                msSymbolCmap = i2;
            }
        }
        int cmap = 0;
        boolean useMacRoman = false;
        boolean useUnicode = false;
        if (this.hasEncoding) {
            if (this.usesMacRomanEnc && macRomanCmap >= 0) {
                cmap = macRomanCmap;
                useMacRoman = true;
            } else if (unicodeCmap >= 0) {
                cmap = unicodeCmap;
                useUnicode = true;
            } else if ((this.flags & 4) != 0 && msSymbolCmap >= 0) {
                cmap = msSymbolCmap;
            } else if ((this.flags & 4) != 0 && macRomanCmap >= 0) {
                cmap = macRomanCmap;
            } else if (macRomanCmap >= 0) {
                cmap = macRomanCmap;
                useMacRoman = true;
            }
        } else if (msSymbolCmap >= 0) {
            cmap = msSymbolCmap;
        } else if (macRomanCmap >= 0) {
            cmap = macRomanCmap;
        }
        if (useMacRoman) {
            for (int i3 = 0; i3 < 256; i3++) {
                String charName2 = this.enc[i3];
                if (charName2 != null && (code = GlobalParams.obj.getMacRomanCharCode(charName2)) != 0) {
                    map[i3] = ff.mapCodeToGID(cmap, code);
                }
            }
        } else if (useUnicode) {
            for (int i4 = 0; i4 < 256; i4++) {
                String charName3 = this.enc[i4];
                if (charName3 != null) {
                    int iMapNameToUnicode = GlobalParams.obj.mapNameToUnicode(charName3);
                    u[0] = iMapNameToUnicode;
                    if (iMapNameToUnicode != 0) {
                        map[i4] = ff.mapCodeToGID(cmap, u[0]);
                    } else if (this.ctu.mapToUnicode(i4, u) != 0) {
                        map[i4] = ff.mapCodeToGID(cmap, u[0]);
                    }
                } else if (this.ctu.mapToUnicode(i4, u) != 0) {
                    map[i4] = ff.mapCodeToGID(cmap, u[0]);
                }
            }
        } else {
            for (int i5 = 0; i5 < 256; i5++) {
                int iMapCodeToGID = ff.mapCodeToGID(cmap, i5);
                map[i5] = iMapCodeToGID;
                if (iMapCodeToGID == 0) {
                    map[i5] = ff.mapCodeToGID(cmap, 61440 + i5);
                }
            }
        }
        for (int i6 = 0; i6 < 256; i6++) {
            if (map[i6] == 0 && (charName = this.enc[i6]) != null) {
                map[i6] = ff.mapNameToGID(charName);
            }
        }
        return map;
    }

    String getCharName(int code) {
        return this.enc[code];
    }

    public boolean getHasEncoding() {
        return this.hasEncoding;
    }

    public boolean getHasDifferences() {
        return this.hasDifferences;
    }

    boolean getUsesMacRomanEnc() {
        return this.usesMacRomanEnc;
    }

    int getWidth(int c) {
        return this.widths[c];
    }

    PDFDict getCharProcs() {
        return this.charProcs;
    }

    public Object getCharProc(int code) {
        if (this.enc[code] == null || this.charProcs == null) {
            return null;
        }
        String name = String.valueOf(IOUtils.DIR_SEPARATOR_UNIX) + this.enc[code];
        return this.charProcs.lookup(name);
    }

    PDFDict getResources() {
        return this.resources;
    }

    Gfx8BitFont() {
        this.enc = new String[256];
        this.widths = new int[256];
        this.type3FillColor = -16777216;
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public Object clone() {
        Gfx8BitFont newObj = new Gfx8BitFont();
        super.clone(newObj);
        newObj.enc = this.enc;
        newObj.ctu = this.ctu;
        newObj.hasEncoding = this.hasEncoding;
        newObj.usesMacRomanEnc = this.usesMacRomanEnc;
        newObj.widths = this.widths;
        newObj.charProcs = this.charProcs;
        newObj.resources = this.resources;
        return newObj;
    }

    public Vector<RenderObj> DrawType3Char(Object charProc) {
        RenderOutputDev out = new RenderOutputDev(null);
        PDFRectangle box = new PDFRectangle(0, 0, GamesClient.STATUS_ACHIEVEMENT_UNLOCK_FAILURE, GamesClient.STATUS_ACHIEVEMENT_UNLOCK_FAILURE);
        XRef resXref = null;
        if (this.resources != null) {
            resXref = this.resources.getXRef();
        }
        Gfx gfx = new Gfx(resXref, out, this.resources, box, null);
        out.startSubPage(gfx.getState());
        if (charProc instanceof PDFStream) {
            gfx.display(charProc, false);
        } else {
            PDFError.error(-1, "Missing or bad Type3 CharProc entry");
        }
        out.endSubPage();
        return out.getObjs();
    }

    public void makeType3Bitmaps(char[] glyphBuf, int glyphArraySize, int devColor) {
        synchronized (this.glyphObjs) {
            if (this.type3FillColor != ((-16777216) | devColor)) {
                clearGlyphCache();
                this.type3FillColor = (-16777216) | devColor;
            }
            for (int count = 0; count < glyphArraySize; count++) {
                char c = glyphBuf[count];
                if (this.charProcType[c] == 0) {
                    this.charProcType[c] = 1;
                    Object charProc = getCharProc(c);
                    if (charProc != null) {
                        Vector<RenderObj> ros = DrawType3Char(charProc);
                        int size = ros.size();
                        Vector<RenderObj> outObjs = new Vector<>(1, 1);
                        for (int i = 0; i < size; i++) {
                            RenderObj ro = ros.get(i);
                            if (ro instanceof ImageObj) {
                                ImageObj imageObj = (ImageObj) ro;
                                EncImageObj encImgObj = imageObj.encImgObj;
                                if (encImgObj != null) {
                                    if (devColor != 0) {
                                        int[] maskColors = {(devColor >> 16) & MotionEventCompat.ACTION_MASK, (devColor >> 8) & MotionEventCompat.ACTION_MASK, devColor & MotionEventCompat.ACTION_MASK};
                                        encImgObj.maskColors = maskColors;
                                    }
                                    EncodedImage encImg = encImgObj.getEncodedImage();
                                    if (encImg == null) {
                                        encImg = imageObj.encImgObj.makeEncodedImage(null, imageObj.userBBox.width, imageObj.userBBox.height, 1, 1, 0, 0);
                                        imageObj.encImgObj.setEncodedImage(encImg);
                                    }
                                    if (encImg != null) {
                                        Bitmap bitmap = encImg.getBitmap();
                                        if (bitmap != null) {
                                            outObjs.add(ro);
                                        }
                                    }
                                }
                            } else if (ro instanceof PathObj) {
                                outObjs.add(ro);
                            }
                        }
                        if (outObjs.size() > 0) {
                            this.charProcType[c] = 2;
                            this.glyphObjs[c] = new GlyphObj(outObjs);
                        }
                    }
                }
            }
        }
    }
}
