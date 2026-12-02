package com.cerience.reader.pdf;

import android.graphics.Path;
import com.cerience.reader.app.Account;
import com.cerience.reader.fofi.FoFiBase;
import com.cerience.reader.fofi.FoFiTrueType;
import com.cerience.reader.render.GlyphObj;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public abstract class GfxFont implements Cloneable {
    public static final int CHARPROC_EMPTY = 1;
    public static final int CHARPROC_UNKNOWN = 0;
    public static final int CHARPROC_VALID = 2;
    public static final int FONTSRC_BASE14 = 2;
    public static final int FONTSRC_EMBEDDED = 1;
    public static final int FONTSRC_SYSTEM = 4;
    public static final int FONTSRC_TYPE3 = 3;
    public static final int fontBold = 262144;
    public static final int fontCIDType0 = 8;
    public static final int fontCIDType0C = 9;
    public static final int fontCIDType0COT = 10;
    public static final int fontCIDType2 = 11;
    public static final int fontCIDType2OT = 12;
    public static final int fontFixedWidth = 1;
    public static final int fontItalic = 64;
    public static final int fontSerif = 2;
    public static final int fontSymbolic = 4;
    public static final int fontTrueType = 6;
    public static final int fontTrueTypeOT = 7;
    public static final int fontType1 = 2;
    public static final int fontType1C = 3;
    public static final int fontType1COT = 4;
    public static final int fontType3 = 5;
    public static final int fontUnknownType = 1;
    protected int ascent;
    public boolean bHintedFont;
    public FoFiTrueType baseTrueTypeFont;
    public int[] charProcType;
    public int[] charToGlyphTable;
    protected CharCodeToUnicode ctu;
    protected int descent;
    protected PDFRef embFontID;
    protected String embFontName;
    protected PDFStream embFontStr;
    protected String extFontFile;
    protected int flags;
    protected float[] fontBBox;
    public FoFiBase fontFile;
    protected float[] fontMat;
    protected int fontSrc;
    public float glyphBoxHeight;
    public GlyphObj[] glyphObjs;
    public boolean[] glyphPathLoaded;
    public Path[] glyphPaths;

    /* JADX INFO: renamed from: id */
    protected PDFRef f71id;
    protected int missingWidth;
    protected String name;
    protected String origName;
    public String rsrcName;
    protected int type;
    private static final String[] type1Exts = {".pfa", ".pfb", ".ps", StringUtils.EMPTY};
    private static final String[] ttExts = {".ttf"};

    public abstract void getGlyphWidths(char[] cArr, int i, int i2, int i3, float[] fArr);

    abstract void getNextChar(GfxFontChar gfxFontChar, String str, int i, int i2);

    public static GfxFont makeFont(XRef xref, String tagA, PDFRef idA, PDFDict fontDict) {
        GfxFont font;
        String nameA = null;
        Object obj1 = fontDict.lookup("/BaseFont");
        if ((obj1 instanceof String) && ((String) obj1).startsWith(Account.DIR_ROOT)) {
            nameA = ((String) obj1).substring(1);
        }
        Object obj2 = fontDict.lookup("/Subtype");
        if (obj2.equals("/Type1") || obj2.equals("/MMType1")) {
            font = new Gfx8BitFont(xref, idA, nameA, 2, fontDict);
        } else if (obj2.equals("/Type1C")) {
            font = new Gfx8BitFont(xref, idA, nameA, 3, fontDict);
        } else if (obj2.equals("/Type3")) {
            font = new Gfx8BitFont(xref, idA, nameA, 5, fontDict);
        } else if (obj2.equals("/TrueType")) {
            font = new Gfx8BitFont(xref, idA, nameA, 6, fontDict);
        } else if (obj2.equals("/Type0")) {
            try {
                GfxFont font2 = new GfxCIDFont(xref, idA, nameA, fontDict);
                font = font2;
            } catch (SyntaxException exc) {
                PDFError.error(-1, exc.getMessage());
                return null;
            }
        } else {
            PDFError.error(-1, "Unknown font type: '" + (obj2 instanceof String ? (String) obj2 : "???") + "'");
            font = new Gfx8BitFont(xref, idA, nameA, 1, fontDict);
        }
        font.rsrcName = tagA.substring(1);
        return font;
    }

    GfxFont(PDFRef idA, String nameA) {
        this.fontMat = new float[6];
        this.fontBBox = new float[4];
        this.bHintedFont = false;
        this.f71id = idA;
        this.name = nameA;
        this.origName = this.name;
        this.embFontName = null;
        this.embFontID = null;
        this.embFontStr = null;
        this.extFontFile = null;
        this.ctu = null;
    }

    public void loadGlyphPath(int glyphIndex) {
        this.fontFile.loadGlyphPath(glyphIndex);
    }

    protected void readFontDescriptor(XRef xref, PDFDict fontDict) {
        int t;
        this.missingWidth = 0;
        Object obj1 = fontDict.lookup("/FontDescriptor");
        if (obj1 instanceof PDFDict) {
            PDFDict dict1 = (PDFDict) obj1;
            Object obj2 = dict1.lookup("/Flags");
            if (obj2 instanceof Integer) {
                this.flags = ((Integer) obj2).intValue();
            }
            Object obj3 = dict1.lookup("/FontName");
            if ((obj3 instanceof String) && ((String) obj3).startsWith(Account.DIR_ROOT)) {
                this.embFontName = ((String) obj3).substring(1);
            }
            Object obj4 = dict1.lookupNF("/FontFile");
            if (obj4 instanceof PDFRef) {
                this.embFontID = (PDFRef) obj4;
                if (this.type != 2) {
                    PDFError.error(-1, "Mismatch between font type and embedded font file");
                    this.type = 2;
                }
            }
            if (this.embFontID == null) {
                Object obj5 = dict1.lookupNF("/FontFile2");
                if (obj5 instanceof PDFRef) {
                    this.embFontID = (PDFRef) obj5;
                    if (this.type != 6 && this.type != 11) {
                        PDFError.error(-1, "Mismatch between font type and embedded font file");
                        this.type = this.type == 8 ? 11 : 6;
                    }
                }
            }
            if (this.embFontID == null) {
                Object obj6 = dict1.lookupNF("/FontFile3");
                if (obj6 instanceof PDFRef) {
                    Object obj7 = xref.fetch((PDFRef) obj6);
                    if (obj7 instanceof PDFStream) {
                        Object obj8 = ((PDFStream) obj7).getDict().lookup("/Subtype");
                        if (obj8 == "/Type1") {
                            this.embFontID = (PDFRef) obj6;
                            if (this.type != 2) {
                                PDFError.error(-1, "Mismatch between font type and embedded font file");
                                this.type = 2;
                            }
                        } else if (obj8 == "/Type1C") {
                            this.embFontID = (PDFRef) obj6;
                            if (this.type != 2 && this.type != 3) {
                                PDFError.error(-1, "Mismatch between font type and embedded font file");
                            }
                            this.type = 3;
                        } else if (obj8 == "/TrueType") {
                            this.embFontID = (PDFRef) obj6;
                            if (this.type != 6) {
                                PDFError.error(-1, "Mismatch between font type and embedded font file");
                                this.type = 6;
                            }
                        } else if (obj8 == "/CIDFontType0C") {
                            this.embFontID = (PDFRef) obj6;
                            if (this.type != 8) {
                                PDFError.error(-1, "Mismatch between font type and embedded font file");
                            }
                            this.type = 9;
                        } else if (obj8 == "/OpenType") {
                            this.embFontID = (PDFRef) obj6;
                            if (this.type == 6) {
                                this.type = 7;
                            } else if (this.type == 2) {
                                this.type = 4;
                            } else if (this.type == 8) {
                                this.type = 10;
                            } else if (this.type == 11) {
                                this.type = 12;
                            } else {
                                PDFError.error(-1, "Mismatch between font type and embedded font file");
                            }
                        } else {
                            PDFError.error(-1, "Unknown embedded font type '" + (obj8 instanceof String ? (String) obj8 : "???") + "'");
                        }
                    }
                }
            }
            Object obj9 = dict1.lookup("/MissingWidth");
            if (obj9 instanceof Number) {
                this.missingWidth = ((Number) obj9).intValue();
            }
            Object obj10 = dict1.lookup("/Ascent");
            if ((obj10 instanceof Number) && (t = ((Number) obj10).intValue()) != 0) {
                this.ascent = t;
            }
            Object obj11 = dict1.lookup("/Descent");
            if (obj11 instanceof Number) {
                int t2 = ((Number) obj11).intValue();
                if (t2 != 0) {
                    this.descent = t2;
                }
                if (this.descent > 0) {
                    this.descent = -this.descent;
                }
            }
            Object obj12 = dict1.lookup("/FontBBox");
            if (obj12 instanceof PDFArray) {
                for (int i = 0; i < 4 && i < ((PDFArray) obj12).getLength(); i++) {
                    Object obj13 = ((PDFArray) obj12).get(i);
                    if (obj13 instanceof Number) {
                        this.fontBBox[i] = ((Number) obj13).floatValue();
                    }
                }
            }
            if (this.embFontID != null) {
                Object obj14 = xref.fetch(this.embFontID);
                if (obj14 instanceof PDFStream) {
                    this.embFontStr = (PDFStream) obj14;
                } else {
                    PDFError.error(-1, "Embedded font file is not a stream");
                    this.embFontID = null;
                }
            }
        }
    }

    protected CharCodeToUnicode readToUnicodeCMap(PDFDict fontDict, int nBits, CharCodeToUnicode ctu) {
        PDFRef ref = null;
        if (ctu == null) {
            Object obj1 = fontDict.lookupNF("/ToUnicode");
            if ((obj1 instanceof PDFRef) && (ctu = GlobalParams.obj.getCIDToUnicode(null, (ref = (PDFRef) obj1))) != null) {
                return ctu;
            }
        }
        Object obj2 = fontDict.lookup("/ToUnicode");
        if (!(obj2 instanceof PDFStream)) {
            return null;
        }
        PDFStream stream = (PDFStream) obj2;
        stream.reset();
        byte[] buf = null;
        int totalSizeRead = 0;
        int bufSize = 2048;
        try {
            buf = new byte[2048];
            int sizeToRead = 2048;
            while (true) {
                int temp = stream.read(buf, totalSizeRead, sizeToRead);
                if (temp > 0) {
                    totalSizeRead += temp;
                }
                if (temp < sizeToRead) {
                    break;
                }
                sizeToRead = bufSize;
                bufSize += sizeToRead;
                byte[] newBuf = new byte[bufSize];
                System.arraycopy(buf, 0, newBuf, 0, totalSizeRead);
                buf = newBuf;
            }
        } catch (IOException e) {
        }
        byte[] cmapBuf = new byte[totalSizeRead];
        System.arraycopy(buf, 0, cmapBuf, 0, totalSizeRead);
        stream.close();
        if (ctu != null) {
            ctu.mergeCMap(cmapBuf, nBits);
        } else {
            ctu = CharCodeToUnicode.parseCMap(ref, cmapBuf, nBits);
            GlobalParams.obj.addToCache(ctu);
        }
        return ctu;
    }

    protected void findExtFontFile() {
        if (this.name != null) {
            if (this.type == 2) {
                this.extFontFile = GlobalParams.obj.findFontFile(this.name, type1Exts);
            } else if (this.type == 6) {
                this.extFontFile = GlobalParams.obj.findFontFile(this.name, ttExts);
            }
        }
    }

    public PDFRef getID() {
        return this.f71id;
    }

    public String getName() {
        return this.name;
    }

    public String getOrigName() {
        return this.origName;
    }

    public int getType() {
        return this.type;
    }

    public int getFontSrc() {
        return this.fontSrc;
    }

    public void setFontSrc(int fontSrcA) {
        this.fontSrc = fontSrcA;
    }

    public boolean isCIDFont() {
        return false;
    }

    public CharCodeToUnicode getToUnicode() {
        return this.ctu;
    }

    PDFRef getEmbeddedFontID() {
        return this.embFontID;
    }

    PDFStream getEmbeddedFontStream() {
        return this.embFontStr;
    }

    String getEmbeddedFontName() {
        return this.embFontName;
    }

    String getExtFontFile() {
        return this.extFontFile;
    }

    public int getFlags() {
        return this.flags;
    }

    public boolean isFixedWidth() {
        return (this.flags & 1) != 0;
    }

    public boolean isSerif() {
        return (this.flags & 2) != 0;
    }

    public boolean isSymbolic() {
        return (this.flags & 4) != 0;
    }

    public boolean isItalic() {
        return (this.flags & 64) != 0;
    }

    public boolean isBold() {
        return (this.flags & 262144) != 0;
    }

    public float[] getFontMatrix() {
        return this.fontMat;
    }

    public float[] getFontBBox() {
        return this.fontBBox;
    }

    public int getAscent() {
        return this.ascent;
    }

    public int getDescent() {
        return this.descent;
    }

    public int getWMode() {
        return 0;
    }

    byte[] readExtFontFile() {
        try {
            RandomAccessFile f = new RandomAccessFile(this.extFontFile, "r");
            try {
                byte[] buf = new byte[(int) f.length()];
                f.readFully(buf);
                f.close();
                return buf;
            } catch (IOException e) {
                PDFError.error(-1, "Error reading external font file '" + this.extFontFile + "'");
                return null;
            }
        } catch (FileNotFoundException e2) {
            PDFError.error(-1, "External font file '" + this.extFontFile + "' vanished");
            return null;
        }
    }

    public int getMissingWidth() {
        return this.missingWidth;
    }

    public Object clone() {
        return null;
    }

    GfxFont() {
        this.fontMat = new float[6];
        this.fontBBox = new float[4];
        this.bHintedFont = false;
    }

    protected void clone(GfxFont newObj) {
        newObj.f71id = new PDFRef(this.f71id.getNum(), this.f71id.getGen());
        if (this.name != null) {
            newObj.name = new String(this.name);
        }
        if (this.origName != null) {
            newObj.origName = new String(this.origName);
        }
        newObj.type = this.type;
        newObj.flags = this.flags;
        if (this.embFontName != null) {
            newObj.embFontName = new String(this.embFontName);
        }
        if (this.embFontID != null) {
            newObj.embFontID = new PDFRef(this.embFontID.getNum(), this.embFontID.getGen());
        }
        if (this.extFontFile != null) {
            newObj.extFontFile = new String(this.extFontFile);
        }
        newObj.fontMat = (float[]) this.fontMat.clone();
        newObj.fontBBox = (float[]) this.fontBBox.clone();
        newObj.missingWidth = this.missingWidth;
        newObj.ascent = this.ascent;
        newObj.descent = this.descent;
    }

    public void clearGlyphCache() {
        if (this.glyphObjs != null) {
            synchronized (this.glyphObjs) {
                for (int i = 0; i < 256; i++) {
                    this.glyphObjs[i] = null;
                    this.charProcType[i] = 0;
                }
            }
        }
    }
}
