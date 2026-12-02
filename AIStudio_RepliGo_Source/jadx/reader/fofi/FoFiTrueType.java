package com.cerience.reader.fofi;

import android.graphics.Path;
import android.support.v4.internal.view.SupportMenu;
import com.cerience.reader.pdf.PDFStream;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public class FoFiTrueType extends FoFiBase {
    private static final String[] macGlyphNames = {".notdef", "null", "CR", "space", "exclam", "quotedbl", "numbersign", "dollar", "percent", "ampersand", "quotesingle", "parenleft", "parenright", "asterisk", "plus", "comma", "hyphen", "period", "slash", "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "colon", "semicolon", "less", "equal", "greater", "question", "at", "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "bracketleft", "backslash", "bracketright", "asciicircum", "underscore", "grave", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "braceleft", "bar", "braceright", "asciitilde", "Adieresis", "Aring", "Ccedilla", "Eacute", "Ntilde", "Odieresis", "Udieresis", "aacute", "agrave", "acircumflex", "adieresis", "atilde", "aring", "ccedilla", "eacute", "egrave", "ecircumflex", "edieresis", "iacute", "igrave", "icircumflex", "idieresis", "ntilde", "oacute", "ograve", "ocircumflex", "odieresis", "otilde", "uacute", "ugrave", "ucircumflex", "udieresis", "dagger", "degree", "cent", "sterling", "section", "bullet", "paragraph", "germandbls", "registered", "copyright", "trademark", "acute", "dieresis", "notequal", "AE", "Oslash", "infinity", "plusminus", "lessequal", "greaterequal", "yen", "mu1", "partialdiff", "summation", "product", "pi", "integral", "ordfeminine", "ordmasculine", "Ohm", "ae", "oslash", "questiondown", "exclamdown", "logicalnot", "radical", "florin", "approxequal", "increment", "guillemotleft", "guillemotright", "ellipsis", "nbspace", "Agrave", "Atilde", "Otilde", "OE", "oe", "endash", "emdash", "quotedblleft", "quotedblright", "quoteleft", "quoteright", "divide", "lozenge", "ydieresis", "Ydieresis", "fraction", "currency", "guilsinglleft", "guilsinglright", "fi", "fl", "daggerdbl", "periodcentered", "quotesinglbase", "quotedblbase", "perthousand", "Acircumflex", "Ecircumflex", "Aacute", "Edieresis", "Egrave", "Iacute", "Icircumflex", "Idieresis", "Igrave", "Oacute", "Ocircumflex", "applelogo", "Ograve", "Uacute", "Ucircumflex", "Ugrave", "dotlessi", "circumflex", "tilde", "overscore", "breve", "dotaccent", "ring", "cedilla", "hungarumlaut", "ogonek", "caron", "Lslash", "lslash", "Scaron", "scaron", "Zcaron", "zcaron", "brokenbar", "Eth", "eth", "Yacute", "yacute", "Thorn", "thorn", "minus", "multiply", "onesuperior", "twosuperior", "threesuperior", "onehalf", "onequarter", "threequarters", "franc", "Gbreve", "gbreve", "Idot", "Scedilla", "scedilla", "Cacute", "cacute", "Ccaron", "ccaron", "dmacron"};
    private static final int transformScale = 16384;
    private static final int ttcfTag = 1953784678;
    private boolean bPostTableRead;
    private int[] bbox;
    private TrueTypeCmap[] cmaps;
    private FoFiType1C ffT1C;
    private int[] glyphLocations;
    private TrueTypeTable glyphTable;
    private int locaFmt;
    private int nCmaps;
    private int nTables;
    private Hashtable<String, Integer> nameToGID;
    private boolean openTypeCFF;
    private TrueTypeTable[] tables;

    private static class TrueTypeTable {
        int checksum;
        int len;
        int offset;
        int origOffset;
        int tag;

        private TrueTypeTable() {
        }

        /* synthetic */ TrueTypeTable(TrueTypeTable trueTypeTable) {
            this();
        }
    }

    private static class TrueTypeCmap {
        int encoding;
        int fmt;
        int len;
        int offset;
        int platform;

        private TrueTypeCmap() {
        }

        /* synthetic */ TrueTypeCmap(TrueTypeCmap trueTypeCmap) {
            this();
        }
    }

    public static FoFiTrueType make(byte[] fileA, int lenA) {
        try {
            return new FoFiTrueType(fileA, lenA);
        } catch (FoFiBoundsException e) {
            return null;
        }
    }

    public static FoFiTrueType load(String fileName) {
        byte[] fileA = FoFiBase.readFile(fileName);
        if (fileA == null) {
            return null;
        }
        try {
            return new FoFiTrueType(fileA, fileA.length);
        } catch (FoFiBoundsException e) {
            return null;
        }
    }

    private FoFiTrueType(byte[] bufA, int lenA) throws FoFiBoundsException {
        super(bufA, lenA);
        this.bbox = new int[4];
        this.bPostTableRead = false;
        this.tables = null;
        this.nTables = 0;
        this.cmaps = null;
        this.nCmaps = 0;
        this.nameToGID = null;
        this.uncompressedFontSize = bufA.length;
        parse();
    }

    public FoFiTrueType(PDFStream embFontStr) {
        super(embFontStr);
        this.bbox = new int[4];
        this.bPostTableRead = false;
        this.tables = null;
        this.nTables = 0;
        this.cmaps = null;
        this.nCmaps = 0;
        this.nameToGID = null;
    }

    @Override // com.cerience.reader.fofi.FoFiBase
    public boolean init() {
        if (this.embFontStr == null || !bufferEmbFontFile(this.embFontStr)) {
            return false;
        }
        try {
            parse();
            return true;
        } catch (FoFiBoundsException e) {
            return false;
        }
    }

    @Override // com.cerience.reader.fofi.FoFiBase
    public void loadGlyphPath(int glyphIndex) {
        if (glyphIndex < this.nGlyphs) {
            if (!this.openTypeCFF) {
                if (this.glyphTable != null) {
                    try {
                        Path path = cvtGlyphToPath(this.glyphTable, this.glyphLocations, glyphIndex);
                        this.glyphPaths[glyphIndex] = path;
                        this.glyphPathLoaded[glyphIndex] = true;
                        return;
                    } catch (FoFiBoundsException e) {
                        return;
                    }
                }
                return;
            }
            this.ffT1C.loadGlyphPath(glyphIndex);
        }
    }

    public int getNumCmaps() {
        return this.nCmaps;
    }

    public int getCmapPlatform(int i) {
        return this.cmaps[i].platform;
    }

    public int getCmapEncoding(int i) {
        return this.cmaps[i].encoding;
    }

    public int mapCodeToGID(int i, int c) {
        if (i < 0 || i >= this.nCmaps) {
            return 0;
        }
        int pos = this.cmaps[i].offset;
        try {
            switch (this.cmaps[i].fmt) {
                case 0:
                    if (c < 0 || c >= this.cmaps[i].len - 6) {
                        return 0;
                    }
                    return getU8(this.cmaps[i].offset + 6 + c);
                case 4:
                    int segCnt = getU16BE(pos + 6) / 2;
                    int a = -1;
                    int b = segCnt - 1;
                    int segEnd = getU16BE(pos + 14 + (b * 2));
                    if (c > segEnd) {
                        return 0;
                    }
                    while (b - a > 1) {
                        int m = (a + b) / 2;
                        int segEnd2 = getU16BE(pos + 14 + (m * 2));
                        if (segEnd2 < c) {
                            a = m;
                        } else {
                            b = m;
                        }
                    }
                    int segStart = getU16BE(pos + 16 + (segCnt * 2) + (b * 2));
                    int segDelta = getU16BE(pos + 16 + (segCnt * 4) + (b * 2));
                    int segOffset = getU16BE(pos + 16 + (segCnt * 6) + (b * 2));
                    if (c < segStart) {
                        return 0;
                    }
                    if (segOffset == 0) {
                        return (c + segDelta) & SupportMenu.USER_MASK;
                    }
                    int gid = getU16BE(pos + 16 + (segCnt * 6) + (b * 2) + segOffset + ((c - segStart) * 2));
                    if (gid != 0) {
                        return (gid + segDelta) & SupportMenu.USER_MASK;
                    }
                    return gid;
                case 6:
                    int cmapFirst = getU16BE(pos + 6);
                    int cmapLen = getU16BE(pos + 8);
                    if (c < cmapFirst || c >= cmapFirst + cmapLen) {
                        return 0;
                    }
                    return getU16BE(pos + 10 + ((c - cmapFirst) * 2));
                default:
                    return 0;
            }
        } catch (FoFiBoundsException e) {
            return 0;
        }
    }

    public int mapNameToGID(String name) {
        Integer i;
        if (!this.bPostTableRead) {
            readPostTable();
            this.bPostTableRead = true;
        }
        if (this.nameToGID == null || (i = this.nameToGID.get(name)) == null) {
            return 0;
        }
        return i.intValue();
    }

    void parse() throws FoFiBoundsException {
        int pos;
        int pos2;
        int topTag = getU32BE(0);
        if (topTag == ttcfTag) {
            pos = getU32BE(12);
        } else {
            pos = 0;
        }
        int ver = getU32BE(pos);
        this.openTypeCFF = ver == 1330926671;
        this.nTables = 0;
        int nTablesInHeader = getU16BE(pos + 4);
        this.tables = new TrueTypeTable[nTablesInHeader];
        int pos3 = pos + 12;
        for (int i = 0; i < nTablesInHeader; i++) {
            this.tables[i] = new TrueTypeTable(null);
            this.tables[i].tag = getU32BE(pos3);
            this.tables[i].checksum = getU32BE(pos3 + 4);
            this.tables[i].offset = getU32BE(pos3 + 8);
            this.tables[i].len = getU32BE(pos3 + 12);
            if (this.tables[i].offset + this.tables[i].len >= this.tables[i].offset && this.tables[i].offset + this.tables[i].len <= this.uncompressedFontSize) {
                this.nTables++;
            }
            pos3 += 16;
        }
        if (seekTable("head") < 0 || seekTable("hhea") < 0 || seekTable("maxp") < 0 || seekTable("hmtx") < 0 || ((!this.openTypeCFF && seekTable("loca") < 0) || ((!this.openTypeCFF && seekTable("glyf") < 0) || (this.openTypeCFF && seekTable("CFF ") < 0)))) {
            throw new FoFiBoundsException();
        }
        int i2 = seekTable("maxp");
        this.nGlyphs = getU16BE(this.tables[i2].offset + 4);
        int i3 = seekTable("head");
        this.bbox[0] = getS16BE(this.tables[i3].offset + 36);
        this.bbox[1] = getS16BE(this.tables[i3].offset + 38);
        this.bbox[2] = getS16BE(this.tables[i3].offset + 40);
        this.bbox[3] = getS16BE(this.tables[i3].offset + 42);
        this.locaFmt = getS16BE(this.tables[i3].offset + 50);
        this.glyphBoxHeight = getU16BE(this.tables[i3].offset + 18);
        this.creationDate = getU32BE(this.tables[i3].offset + 24);
        this.modifiedDate = getU32BE(this.tables[i3].offset + 32);
        if (!this.openTypeCFF) {
            TrueTypeTable locationsTable = this.tables[seekTable("loca")];
            if (locationsTable.len < 0) {
                throw new FoFiBoundsException();
            }
            if (locationsTable.len < (this.locaFmt != 0 ? 4 : 2) * (this.nGlyphs + 1)) {
                this.nGlyphs = (locationsTable.len / (this.locaFmt != 0 ? 4 : 2)) - 1;
            }
            this.glyphLocations = new int[this.nGlyphs + 1];
            for (int j = 0; j <= this.nGlyphs; j++) {
                if (this.locaFmt != 0) {
                    pos2 = getU32BE(locationsTable.offset + (j * 4));
                } else {
                    int pos4 = getU16BE(locationsTable.offset + (j * 2));
                    pos2 = pos4 * 2;
                }
                if (pos2 < 0 || pos2 >= this.uncompressedFontSize) {
                    throw new FoFiBoundsException();
                }
                this.glyphLocations[j] = pos2;
            }
            this.glyphTable = this.tables[seekTable("glyf")];
            this.glyphPaths = new Path[this.nGlyphs];
            this.glyphPathLoaded = new boolean[this.nGlyphs];
        } else {
            int i4 = seekTable("CFF ");
            int offset = this.tables[i4].offset;
            int len = this.tables[i4].len;
            byte[] buf2 = new byte[len];
            int i5 = 0;
            int offset2 = offset;
            while (i5 < len) {
                buf2[i5] = (byte) getU8(offset2);
                i5++;
                offset2++;
            }
            this.ffT1C = FoFiType1C.make(buf2, len);
            this.glyphPaths = this.ffT1C.glyphPaths;
            this.glyphPathLoaded = new boolean[this.nGlyphs];
        }
        int i6 = seekTable("cmap");
        if (i6 >= 0) {
            int pos5 = this.tables[i6].offset + 2;
            this.nCmaps = getU16BE(pos5);
            int pos6 = pos5 + 2;
            this.cmaps = new TrueTypeCmap[this.nCmaps];
            for (int j2 = 0; j2 < this.nCmaps; j2++) {
                this.cmaps[j2] = new TrueTypeCmap(null);
                this.cmaps[j2].platform = getU16BE(pos6);
                this.cmaps[j2].encoding = getU16BE(pos6 + 2);
                this.cmaps[j2].offset = this.tables[i6].offset + getU32BE(pos6 + 4);
                pos6 += 8;
                this.cmaps[j2].fmt = getU16BE(this.cmaps[j2].offset);
                this.cmaps[j2].len = getU16BE(this.cmaps[j2].offset + 2);
            }
            return;
        }
        this.nCmaps = 0;
    }

    private Path cvtGlyphToPath(TrueTypeTable glyphTable, int[] glyphLocations, int index) throws FoFiBoundsException {
        int arg1;
        int arg2;
        int pos = glyphTable.offset + glyphLocations[index];
        int glyphLength = glyphLocations[index + 1] - glyphLocations[index];
        if (glyphLength <= 0) {
            return null;
        }
        Path path = new Path();
        int numberOfContours = getS16BE(pos);
        int pos2 = pos + 10;
        if (numberOfContours > 0) {
            addSimpleGlyphToPath(pos2, numberOfContours, path, null);
        } else if (numberOfContours == -1) {
            int[] transform = new int[6];
            boolean bMoreComponents = true;
            while (bMoreComponents) {
                int flags = getU16BE(pos2);
                int pos3 = pos2 + 2;
                int glyphIndex = getU16BE(pos3);
                int pos4 = pos3 + 2;
                if ((flags & 32) == 0) {
                    bMoreComponents = false;
                }
                if ((flags & 1) != 0) {
                    arg1 = getS16BE(pos4);
                    int pos5 = pos4 + 2;
                    arg2 = getS16BE(pos5);
                    pos2 = pos5 + 2;
                } else {
                    arg1 = getS8(pos4);
                    int pos6 = pos4 + 1;
                    arg2 = getS8(pos6);
                    pos2 = pos6 + 1;
                }
                transform[0] = 16384;
                transform[1] = 0;
                transform[2] = 0;
                transform[3] = 16384;
                transform[4] = arg1;
                transform[5] = arg2;
                if ((flags & 8) != 0) {
                    transform[0] = getS16BE(pos2);
                    pos2 += 2;
                    transform[3] = transform[0];
                } else if ((flags & 64) != 0) {
                    transform[0] = getS16BE(pos2);
                    int pos7 = pos2 + 2;
                    transform[3] = getS16BE(pos7);
                    pos2 = pos7 + 2;
                } else if ((flags & 128) != 0) {
                    transform[0] = getS16BE(pos2);
                    int pos8 = pos2 + 2;
                    transform[1] = getS16BE(pos8);
                    int pos9 = pos8 + 2;
                    transform[2] = getS16BE(pos9);
                    int pos10 = pos9 + 2;
                    transform[3] = getS16BE(pos10);
                    pos2 = pos10 + 2;
                }
                if (glyphIndex < this.nGlyphs) {
                    int pos11 = glyphTable.offset + glyphLocations[glyphIndex];
                    int glyphLength2 = glyphLocations[glyphIndex + 1] - glyphLocations[glyphIndex];
                    if (glyphLength2 > 0) {
                        int numberOfContours2 = getS16BE(pos11);
                        int pos12 = pos11 + 10;
                        if (numberOfContours2 > 0) {
                            addSimpleGlyphToPath(pos12, numberOfContours2, path, transform);
                        }
                    }
                }
            }
        }
        if (path.isEmpty()) {
            return null;
        }
        return path;
    }

    void readPostTable() {
        try {
            int i = seekTable("post");
            if (i >= 0) {
                int tablePos = this.tables[i].offset;
                int postFmt = getU32BE(tablePos);
                if (postFmt == 65536) {
                    this.nameToGID = new Hashtable<>();
                    for (int i2 = 0; i2 < 258; i2++) {
                        this.nameToGID.put(macGlyphNames[i2], new Integer(i2));
                    }
                    return;
                }
                if (postFmt == 131072) {
                    this.nameToGID = new Hashtable<>();
                    int n = getU16BE(tablePos + 32);
                    if (n > this.nGlyphs) {
                        n = this.nGlyphs;
                    }
                    int[] index = new int[n];
                    for (int i3 = 0; i3 < n; i3++) {
                        index[i3] = getU16BE(tablePos + 34 + (i3 * 2));
                    }
                    int stringIdx = 0;
                    int stringPos = tablePos + 34 + (n * 2);
                    for (int i4 = 0; i4 < n; i4++) {
                        int j = index[i4];
                        if (j < 258) {
                            this.nameToGID.put(macGlyphNames[j], new Integer(i4));
                        } else {
                            int j2 = j - 258;
                            if (j2 != stringIdx) {
                                stringIdx = 0;
                                stringPos = tablePos + 34 + (n * 2);
                                while (stringIdx < j2) {
                                    stringIdx++;
                                    stringPos += getU8(stringPos) + 1;
                                }
                            }
                            int m = getU8(stringPos);
                            String name = makeString(stringPos + 1, m);
                            this.nameToGID.put(name, new Integer(i4));
                            stringIdx++;
                            stringPos += m + 1;
                        }
                    }
                    return;
                }
                if (postFmt == 163840) {
                    this.nameToGID = new Hashtable<>();
                    for (int i5 = 0; i5 < this.nGlyphs; i5++) {
                        int j3 = getU8(tablePos + 32 + i5);
                        if (j3 < 258) {
                            this.nameToGID.put(macGlyphNames[j3], new Integer(i5));
                        }
                    }
                }
            }
        } catch (FoFiBoundsException e) {
            this.nameToGID = null;
        }
    }

    int seekTable(String tag) {
        int tagI = ((tag.charAt(0) & 255) << 24) | ((tag.charAt(1) & 255) << 16) | ((tag.charAt(2) & 255) << 8) | (tag.charAt(3) & 255);
        for (int i = 0; i < this.nTables; i++) {
            if (this.tables[i].tag == tagI) {
                return i;
            }
        }
        return -1;
    }

    String makeString(int start, int length) throws FoFiBoundsException {
        checkRegion(start, length);
        StringBuffer buf = new StringBuffer(length);
        for (int i = 0; i < length; i++) {
            buf.append(getChar(start + i));
        }
        return buf.toString();
    }

    void addSimpleGlyphToPath(int pos, int numberOfContours, Path path, int[] transform) throws FoFiBoundsException {
        int xLocStart;
        int yLocStart;
        int[] endPtsOfContours = new int[numberOfContours];
        for (int k = 0; k < numberOfContours; k++) {
            endPtsOfContours[k] = getU16BE(pos);
            pos += 2;
        }
        int pos2 = pos + getU16BE(pos) + 2;
        int numberOfPoints = endPtsOfContours[numberOfContours - 1] + 1;
        byte[] flags = new byte[numberOfPoints];
        int k2 = 0;
        while (k2 < numberOfPoints) {
            flags[k2] = (byte) getU8(pos2);
            pos2++;
            if ((flags[k2] & 8) != 0) {
                pos2++;
                for (int repeat = getU8(pos2); repeat > 0; repeat--) {
                    k2++;
                    flags[k2] = flags[k2 - 1];
                }
            }
            k2++;
        }
        int[] xOffsets = new int[numberOfPoints];
        for (int k3 = 0; k3 < numberOfPoints; k3++) {
            int flag = flags[k3];
            if ((flag & 2) != 0) {
                xOffsets[k3] = getU8(pos2);
                pos2++;
                if ((flag & 16) == 0) {
                    xOffsets[k3] = -xOffsets[k3];
                }
            } else if ((flag & 16) != 0) {
                xOffsets[k3] = 0;
            } else {
                xOffsets[k3] = getS16BE(pos2);
                pos2 += 2;
            }
        }
        int[] yOffsets = new int[numberOfPoints];
        for (int k4 = 0; k4 < numberOfPoints; k4++) {
            int flag2 = flags[k4];
            if ((flag2 & 4) != 0) {
                yOffsets[k4] = getU8(pos2);
                pos2++;
                if ((flag2 & 32) == 0) {
                    yOffsets[k4] = -yOffsets[k4];
                }
            } else if ((flag2 & 32) != 0) {
                yOffsets[k4] = 0;
            } else {
                yOffsets[k4] = getS16BE(pos2);
                pos2 += 2;
            }
        }
        int pointNumber = 0;
        int xLoc = 0;
        int yLoc = 0;
        if (transform != null) {
            int xLoc2 = 0 + transform[4];
            int yLoc2 = 0 + transform[5];
            for (int k5 = 0; k5 < numberOfContours; k5++) {
                int endPtOfContour = endPtsOfContours[k5];
                if (pointNumber < endPtOfContour - 1) {
                    int deltaX = xOffsets[pointNumber];
                    int deltaY = yOffsets[pointNumber];
                    xLoc2 += ((transform[0] * deltaX) + (transform[2] * deltaY)) / 16384;
                    yLoc2 += ((transform[1] * deltaX) + (transform[3] * deltaY)) / 16384;
                    path.moveTo(xLoc2, yLoc2);
                    pointNumber++;
                    while (pointNumber <= endPtOfContour) {
                        int deltaX2 = xOffsets[pointNumber];
                        int deltaY2 = yOffsets[pointNumber];
                        xLoc2 += ((transform[0] * deltaX2) + (transform[2] * deltaY2)) / 16384;
                        yLoc2 += ((transform[1] * deltaX2) + (transform[3] * deltaY2)) / 16384;
                        boolean bOnCurve = (flags[pointNumber] & 1) != 0;
                        pointNumber++;
                        if (bOnCurve) {
                            path.lineTo(xLoc2, yLoc2);
                            if (pointNumber > endPtOfContour) {
                                path.lineTo(xLoc2, yLoc2);
                            }
                        } else if (pointNumber > endPtOfContour) {
                            path.quadTo(xLoc2, yLoc2, xLoc2, yLoc2);
                        } else {
                            int deltaX3 = xOffsets[pointNumber];
                            int deltaY3 = yOffsets[pointNumber];
                            int nextXLoc = xLoc2 + (((transform[0] * deltaX3) + (transform[2] * deltaY3)) / 16384);
                            int nextYLoc = yLoc2 + (((transform[1] * deltaX3) + (transform[3] * deltaY3)) / 16384);
                            if ((flags[pointNumber] & 1) != 0) {
                                path.quadTo(xLoc2, yLoc2, nextXLoc, nextYLoc);
                                xLoc2 = nextXLoc;
                                yLoc2 = nextYLoc;
                                pointNumber++;
                                if (pointNumber > endPtOfContour) {
                                    path.lineTo(xLoc2, yLoc2);
                                }
                            } else {
                                path.quadTo(xLoc2, yLoc2, (xLoc2 + nextXLoc) / 2, (yLoc2 + nextYLoc) / 2);
                            }
                        }
                    }
                } else {
                    do {
                        xLoc2 += xOffsets[pointNumber];
                        yLoc2 += yOffsets[pointNumber];
                        pointNumber++;
                    } while (pointNumber <= endPtOfContour);
                }
            }
            return;
        }
        for (int k6 = 0; k6 < numberOfContours; k6++) {
            int endPtOfContour2 = endPtsOfContours[k6];
            if (pointNumber < endPtOfContour2 - 1) {
                if ((flags[pointNumber] & 1) == 0) {
                    int xLoc3 = xLoc;
                    int yLoc3 = yLoc;
                    for (int pn = pointNumber; pn <= endPtOfContour2; pn++) {
                        xLoc3 += xOffsets[pn];
                        yLoc3 += yOffsets[pn];
                    }
                    xLocStart = xLoc3;
                    yLocStart = yLoc3;
                    path.moveTo(xLoc3, yLoc3);
                } else {
                    xLoc += xOffsets[pointNumber];
                    yLoc += yOffsets[pointNumber];
                    xLocStart = xLoc;
                    yLocStart = yLoc;
                    path.moveTo(xLoc, yLoc);
                    pointNumber++;
                }
                while (pointNumber <= endPtOfContour2) {
                    xLoc += xOffsets[pointNumber];
                    yLoc += yOffsets[pointNumber];
                    boolean bOnCurve2 = (flags[pointNumber] & 1) != 0;
                    pointNumber++;
                    if (bOnCurve2) {
                        path.lineTo(xLoc, yLoc);
                        if (pointNumber > endPtOfContour2) {
                            path.lineTo(xLocStart, yLocStart);
                        }
                    } else if (pointNumber <= endPtOfContour2) {
                        int nextXLoc2 = xLoc + xOffsets[pointNumber];
                        int nextYLoc2 = yLoc + yOffsets[pointNumber];
                        if ((flags[pointNumber] & 1) != 0) {
                            path.quadTo(xLoc, yLoc, nextXLoc2, nextYLoc2);
                            xLoc = nextXLoc2;
                            yLoc = nextYLoc2;
                            pointNumber++;
                            if (pointNumber > endPtOfContour2) {
                                path.lineTo(xLocStart, yLocStart);
                            }
                        } else {
                            path.quadTo(xLoc, yLoc, (xLoc + nextXLoc2) / 2, (yLoc + nextYLoc2) / 2);
                        }
                    } else {
                        path.quadTo(xLoc, yLoc, xLocStart, yLocStart);
                    }
                }
            } else {
                do {
                    xLoc += xOffsets[pointNumber];
                    yLoc += yOffsets[pointNumber];
                    pointNumber++;
                } while (pointNumber <= endPtOfContour2);
            }
        }
    }
}
