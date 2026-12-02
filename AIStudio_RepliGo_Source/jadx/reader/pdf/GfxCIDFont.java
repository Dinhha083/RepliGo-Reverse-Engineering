package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

/* JADX INFO: loaded from: classes.dex */
class GfxCIDFont extends GfxFont {
    private CMap cMap;
    private int[] cidToGID;
    private int cidToGIDLen;
    private CIDWidths widths;

    private static class WidthExcep {
        int first;
        int last;
        int width;

        WidthExcep(int firstA, int lastA, int widthA) {
            this.first = firstA;
            this.last = lastA;
            this.width = widthA;
        }
    }

    private static class CmpWidthExcep implements Comparator {
        private CmpWidthExcep() {
        }

        /* synthetic */ CmpWidthExcep(CmpWidthExcep cmpWidthExcep) {
            this();
        }

        @Override // java.util.Comparator
        public int compare(Object o1, Object o2) {
            WidthExcep w1 = (WidthExcep) o1;
            WidthExcep w2 = (WidthExcep) o2;
            return w1.first - w2.first;
        }
    }

    private static class WidthExcepV {
        int first;
        int height;
        int last;

        /* JADX INFO: renamed from: vx */
        int f64vx;

        /* JADX INFO: renamed from: vy */
        int f65vy;

        WidthExcepV(int firstA, int lastA, int heightA, int vxA, int vyA) {
            this.first = firstA;
            this.last = lastA;
            this.height = heightA;
            this.f64vx = vxA;
            this.f65vy = vyA;
        }
    }

    private static class CmpWidthExcepV implements Comparator {
        private CmpWidthExcepV() {
        }

        /* synthetic */ CmpWidthExcepV(CmpWidthExcepV cmpWidthExcepV) {
            this();
        }

        @Override // java.util.Comparator
        public int compare(Object o1, Object o2) {
            WidthExcepV w1 = (WidthExcepV) o1;
            WidthExcepV w2 = (WidthExcepV) o2;
            return w1.first - w2.first;
        }
    }

    private static class CIDWidths {
        int defWidth = 1000;
        int defHeight = -1000;
        int defVY = 880;
        WidthExcep[] exceps = null;
        int nExceps = 0;
        WidthExcepV[] excepsV = null;
        int nExcepsV = 0;

        CIDWidths() {
        }
    }

    /* JADX WARN: Code duplicated, block: B:187:0x05d4  */
    /* JADX WARN: Code duplicated, block: B:210:0x06a3  */
    GfxCIDFont(XRef xref, PDFRef idA, String nameA, PDFDict fontDict) throws SyntaxException {
        CharCodeToUnicode utu;
        int n;
        super(idA, nameA);
        int[] uBuf = new int[8];
        this.ascent = 950;
        this.descent = -350;
        float[] fArr = this.fontBBox;
        float[] fArr2 = this.fontBBox;
        float[] fArr3 = this.fontBBox;
        this.fontBBox[3] = 0.0f;
        fArr3[2] = 0.0f;
        fArr2[1] = 0.0f;
        fArr[0] = 0.0f;
        this.cMap = null;
        this.widths = new CIDWidths();
        this.cidToGID = null;
        this.cidToGIDLen = 0;
        Object obj1 = fontDict.lookup("/DescendantFonts");
        if (!(obj1 instanceof PDFArray)) {
            throw new SyntaxException("Missing DescendantFonts entry in Type 0 font");
        }
        Object obj2 = ((PDFArray) obj1).get(0);
        if (!(obj2 instanceof PDFDict)) {
            throw new SyntaxException("Bad descendant font in Type 0 font");
        }
        PDFDict desFontDict = (PDFDict) obj2;
        Object obj3 = desFontDict.lookup("/Subtype");
        if (obj3 == null) {
            throw new SyntaxException("Missing Subtype entry in Type 0 descendant font");
        }
        if (obj3 == "/CIDFontType0") {
            this.type = 8;
        } else if (obj3 == "/CIDFontType2") {
            this.type = 11;
        } else {
            throw new SyntaxException("Unknown Type 0 descendant font type '" + (obj3 instanceof String ? (String) obj3 : "???") + "'");
        }
        readFontDescriptor(xref, desFontDict);
        findExtFontFile();
        Object obj4 = desFontDict.lookup("/CIDSystemInfo");
        if (!(obj4 instanceof PDFDict)) {
            throw new SyntaxException("Missing CIDSystemInfo dictionary in Type 0 descendant font");
        }
        Object obj5 = ((PDFDict) obj4).lookup("/Registry");
        Object obj6 = ((PDFDict) obj4).lookup("/Ordering");
        if (!(obj5 instanceof PDFString) || !(obj6 instanceof PDFString)) {
            throw new SyntaxException("Invalid CIDSystemInfo dictionary in Type 0 descendant font");
        }
        String collection = (String.valueOf(((PDFString) obj5).getString()) + "-" + ((PDFString) obj6).getString()).intern();
        CharCodeToUnicode toUnicodeCMap = readToUnicodeCMap(fontDict, 16, null);
        this.ctu = toUnicodeCMap;
        if (toUnicodeCMap == null && collection != "Adobe-Identity" && collection != "Adobe-UCS") {
            this.ctu = GlobalParams.obj.getCIDToUnicode(collection, null);
        }
        if (this.name != null && (utu = GlobalParams.obj.getUnicodeToUnicode(this.name)) != null) {
            if (this.ctu != null) {
                for (int c = 0; c < this.ctu.getLength(); c++) {
                    if (this.ctu.mapToUnicode(c, uBuf) >= 1 && (n = utu.mapToUnicode(uBuf[0], uBuf)) >= 1) {
                        this.ctu.setMapping(c, uBuf, n);
                    }
                }
            } else {
                this.ctu = utu;
            }
        }
        Object obj7 = fontDict.lookup("/Encoding");
        if ((obj7 instanceof String) && ((String) obj7).startsWith(Account.DIR_ROOT)) {
            String cMapName = ((String) obj7).substring(1);
            CMap cMap = GlobalParams.obj.getCMap(collection, cMapName);
            this.cMap = cMap;
            if (cMap == null) {
                this.cMap = GlobalParams.obj.getCMap(collection, "Identity-H");
            }
        } else if (obj7 instanceof PDFStream) {
            PDFStream stream = (PDFStream) obj7;
            stream.reset();
            byte[] buf = null;
            int totalSizeRead = 0;
            int bufSize = 2048;
            try {
                buf = new byte[2048];
                int sizeToRead = 2048;
                while (true) {
                    int temp = stream.read(buf, totalSizeRead, sizeToRead);
                    totalSizeRead = temp > 0 ? totalSizeRead + temp : totalSizeRead;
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
            this.cMap = CMap.parse(collection, cmapBuf);
        }
        if (this.type == 11) {
            Object obj8 = desFontDict.lookup("/CIDToGIDMap");
            if (obj8 instanceof PDFStream) {
                PDFStream stream2 = (PDFStream) obj8;
                stream2.reset();
                byte[] buf2 = null;
                int totalSizeRead2 = 0;
                int bufSize2 = 1024;
                try {
                    buf2 = new byte[1024];
                    int sizeToRead2 = 1024;
                    while (true) {
                        int temp2 = stream2.read(buf2, totalSizeRead2, sizeToRead2);
                        totalSizeRead2 = temp2 > 0 ? totalSizeRead2 + temp2 : totalSizeRead2;
                        if (temp2 < sizeToRead2) {
                            break;
                        }
                        sizeToRead2 = bufSize2;
                        bufSize2 += sizeToRead2;
                        byte[] newBuf2 = new byte[bufSize2];
                        System.arraycopy(buf2, 0, newBuf2, 0, totalSizeRead2);
                        buf2 = newBuf2;
                    }
                } catch (IOException e2) {
                }
                this.cidToGID = new int[totalSizeRead2 / 2];
                for (int i = 0; i < totalSizeRead2; i += 2) {
                    int[] iArr = this.cidToGID;
                    int i2 = this.cidToGIDLen;
                    this.cidToGIDLen = i2 + 1;
                    iArr[i2] = ((buf2[i] & UnsignedBytes.MAX_VALUE) << 8) + (buf2[i + 1] & UnsignedBytes.MAX_VALUE);
                }
                stream2.close();
            } else if (obj8 != "/Identity" && obj8 != null) {
                PDFError.error(-1, "Invalid CIDToGIDMap entry in CID font");
            }
        }
        Object obj9 = desFontDict.lookup("/DW");
        if (obj9 instanceof Integer) {
            this.widths.defWidth = ((Integer) obj9).intValue();
        }
        Object obj10 = desFontDict.lookup("/W");
        if (obj10 instanceof PDFArray) {
            PDFArray arr = (PDFArray) obj10;
            int excepsSize = 0;
            int i3 = 0;
            while (i3 + 1 < arr.getLength()) {
                Object obj11 = arr.get(i3);
                Object obj12 = arr.get(i3 + 1);
                if ((obj11 instanceof Integer) && (obj12 instanceof Integer) && i3 + 2 < arr.getLength()) {
                    Object obj13 = arr.get(i3 + 2);
                    if (obj13 instanceof Number) {
                        if (this.widths.nExceps == excepsSize) {
                            excepsSize += 16;
                            WidthExcep[] newExceps = new WidthExcep[excepsSize];
                            if (this.widths.nExceps > 0) {
                                System.arraycopy(this.widths.exceps, 0, newExceps, 0, this.widths.nExceps);
                            }
                            this.widths.exceps = newExceps;
                        }
                        WidthExcep[] widthExcepArr = this.widths.exceps;
                        CIDWidths cIDWidths = this.widths;
                        int i4 = cIDWidths.nExceps;
                        cIDWidths.nExceps = i4 + 1;
                        widthExcepArr[i4] = new WidthExcep(((Integer) obj11).intValue(), ((Integer) obj12).intValue(), ((Number) obj13).intValue());
                    } else {
                        PDFError.error(-1, "Bad widths array in Type 0 font");
                    }
                    i3 += 3;
                } else if ((obj11 instanceof Integer) && (obj12 instanceof PDFArray)) {
                    PDFArray arr2 = (PDFArray) obj12;
                    if (this.widths.nExceps + arr2.getLength() > excepsSize) {
                        excepsSize = (this.widths.nExceps + arr2.getLength() + 15) & (-16);
                        WidthExcep[] newExceps2 = new WidthExcep[excepsSize];
                        if (this.widths.nExceps > 0) {
                            System.arraycopy(this.widths.exceps, 0, newExceps2, 0, this.widths.nExceps);
                        }
                        this.widths.exceps = newExceps2;
                    }
                    int j = ((Integer) obj11).intValue();
                    for (int k = 0; k < arr2.getLength(); k++) {
                        Object obj14 = arr2.get(k);
                        if (obj14 instanceof Number) {
                            WidthExcep[] widthExcepArr2 = this.widths.exceps;
                            CIDWidths cIDWidths2 = this.widths;
                            int i5 = cIDWidths2.nExceps;
                            cIDWidths2.nExceps = i5 + 1;
                            widthExcepArr2[i5] = new WidthExcep(j, j, ((Number) obj14).intValue());
                            j++;
                        } else {
                            PDFError.error(-1, "Bad widths array in Type 0 font");
                        }
                    }
                    i3 += 2;
                } else {
                    PDFError.error(-1, "Bad widths array in Type 0 font");
                    i3++;
                }
            }
            if (this.widths.nExceps > 0) {
                Arrays.sort(this.widths.exceps, 0, this.widths.nExceps, new CmpWidthExcep(null));
            }
        }
        Object obj15 = desFontDict.lookup("/DW2");
        if ((obj15 instanceof PDFArray) && ((PDFArray) obj15).getLength() == 2) {
            PDFArray arr3 = (PDFArray) obj15;
            Object obj16 = arr3.get(0);
            if (obj16 instanceof Number) {
                this.widths.defVY = ((Number) obj16).intValue();
            }
            Object obj17 = arr3.get(1);
            if (obj17 instanceof Number) {
                this.widths.defHeight = ((Number) obj17).intValue();
            }
        }
        Object obj18 = desFontDict.lookup("/W2");
        if (obj18 instanceof PDFArray) {
            PDFArray arr4 = (PDFArray) obj18;
            int excepsSize2 = 0;
            int i6 = 0;
            while (i6 + 1 < arr4.getLength()) {
                Object obj19 = arr4.get(i6);
                Object obj20 = arr4.get(i6 + 1);
                if ((obj19 instanceof Integer) && (obj20 instanceof Integer) && i6 + 4 < arr4.getLength()) {
                    Object obj21 = arr4.get(i6 + 2);
                    if (obj21 instanceof Number) {
                        Object obj22 = arr4.get(i6 + 3);
                        if (obj22 instanceof Number) {
                            Object obj23 = arr4.get(i6 + 4);
                            if (obj23 instanceof Number) {
                                if (this.widths.nExcepsV == excepsSize2) {
                                    excepsSize2 += 16;
                                    WidthExcepV[] newExcepsV = new WidthExcepV[excepsSize2];
                                    if (this.widths.nExcepsV > 0) {
                                        System.arraycopy(this.widths.excepsV, 0, newExcepsV, 0, this.widths.nExcepsV);
                                    }
                                    this.widths.excepsV = newExcepsV;
                                }
                                WidthExcepV[] widthExcepVArr = this.widths.excepsV;
                                CIDWidths cIDWidths3 = this.widths;
                                int i7 = cIDWidths3.nExcepsV;
                                cIDWidths3.nExcepsV = i7 + 1;
                                widthExcepVArr[i7] = new WidthExcepV(((Integer) obj19).intValue(), ((Integer) obj20).intValue(), ((Number) obj21).intValue(), ((Number) obj22).intValue(), ((Number) obj23).intValue());
                            } else {
                                PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                            }
                        } else {
                            PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                        }
                    } else {
                        PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                    }
                    i6 += 5;
                } else if ((obj19 instanceof Integer) && (obj20 instanceof PDFArray)) {
                    PDFArray arr5 = (PDFArray) obj20;
                    if (this.widths.nExcepsV + (arr5.getLength() / 3) > excepsSize2) {
                        excepsSize2 = (this.widths.nExcepsV + (arr5.getLength() / 3) + 15) & (-16);
                        WidthExcepV[] newExcepsV2 = new WidthExcepV[excepsSize2];
                        if (this.widths.nExcepsV > 0) {
                            System.arraycopy(this.widths.excepsV, 0, newExcepsV2, 0, this.widths.nExcepsV);
                        }
                        this.widths.excepsV = newExcepsV2;
                    }
                    int j2 = ((Integer) obj19).intValue();
                    for (int k2 = 0; k2 < arr5.getLength(); k2 += 3) {
                        Object obj24 = arr5.get(k2);
                        if (obj24 instanceof Number) {
                            Object obj25 = arr5.get(k2 + 1);
                            if (obj25 instanceof Number) {
                                Object obj26 = arr5.get(k2 + 2);
                                if (obj26 instanceof Number) {
                                    WidthExcepV[] widthExcepVArr2 = this.widths.excepsV;
                                    CIDWidths cIDWidths4 = this.widths;
                                    int i8 = cIDWidths4.nExcepsV;
                                    cIDWidths4.nExcepsV = i8 + 1;
                                    widthExcepVArr2[i8] = new WidthExcepV(j2, j2, ((Number) obj24).intValue(), ((Number) obj25).intValue(), ((Number) obj26).intValue());
                                    j2++;
                                } else {
                                    PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                                }
                            } else {
                                PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                            }
                        } else {
                            PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                        }
                    }
                    i6 += 2;
                } else {
                    PDFError.error(-1, "Bad widths (W2) array in Type 0 font");
                    i6++;
                }
            }
            Arrays.sort(this.widths.excepsV, 0, this.widths.nExcepsV, new CmpWidthExcepV(null));
        }
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public boolean isCIDFont() {
        return true;
    }

    @Override // com.cerience.reader.pdf.GfxFont
    void getNextChar(GfxFontChar ch, String s, int start, int len) {
        int mode;
        int widthIndex;
        int w;
        int h;
        int vx;
        int vy;
        if (this.cMap == null) {
            if (len >= 2) {
                ch.f74n = 2;
                ch.code = ((s.charAt(start) & 255) << 8) + (s.charAt(start + 1) & 255);
            } else {
                ch.f74n = len;
                ch.code = 0;
            }
            ch.f75u[0] = ch.code;
            ch.uLen = 1;
            ch.f72dx = this.widths.defWidth;
            ch.originY = 0;
            ch.originX = 0;
            ch.f73dy = 0;
            mode = 0;
            widthIndex = ch.code - 31;
        } else {
            CMap.CIDMapping cm = this.cMap.getCID(s, start);
            ch.code = cm.cid;
            ch.f74n = cm.codeLength;
            if (this.ctu != null) {
                ch.uLen = this.ctu.mapToUnicode(cm.cid, ch.f75u);
            } else {
                ch.uLen = 0;
            }
            mode = this.cMap.getWMode();
            widthIndex = ch.code;
        }
        if (mode == 0) {
            w = this.widths.defWidth;
            vy = 0;
            vx = 0;
            h = 0;
            if (this.widths.nExceps > 0 && widthIndex >= this.widths.exceps[0].first) {
                int a = 0;
                int b = this.widths.nExceps;
                while (b - a > 1) {
                    int m = (a + b) / 2;
                    if (this.widths.exceps[m].first <= widthIndex) {
                        a = m;
                    } else {
                        b = m;
                    }
                }
                if (widthIndex <= this.widths.exceps[a].last) {
                    w = this.widths.exceps[a].width;
                }
            }
        } else {
            w = 0;
            h = this.widths.defHeight;
            vx = this.widths.defWidth / 2;
            vy = this.widths.defVY;
            if (this.widths.nExcepsV > 0 && widthIndex >= this.widths.excepsV[0].first) {
                int a2 = 0;
                int b2 = this.widths.nExcepsV;
                while (b2 - a2 > 1) {
                    int m2 = (a2 + b2) / 2;
                    if (this.widths.excepsV[m2].last <= widthIndex) {
                        a2 = m2;
                    } else {
                        b2 = m2;
                    }
                }
                if (widthIndex <= this.widths.excepsV[a2].last) {
                    h = this.widths.excepsV[a2].height;
                    vx = this.widths.excepsV[a2].f64vx;
                    vy = this.widths.excepsV[a2].f65vy;
                }
            }
        }
        ch.f72dx = w;
        ch.f73dy = h;
        ch.originX = vx;
        ch.originY = vy;
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public void getGlyphWidths(char[] cArr, int i, int i2, int i3, float[] fArr) {
        int wMode;
        int i4;
        int i5;
        for (int i6 = i; i6 < i + i2; i6++) {
            if (this.cMap == null) {
                wMode = 0;
                i4 = cArr[i6] - 31;
            } else {
                char c = cArr[i6];
                wMode = this.cMap.getWMode();
                i4 = c;
            }
            if (wMode == 0) {
                i5 = this.widths.defWidth;
                if (this.widths.nExceps > 0 && i4 >= this.widths.exceps[0].first) {
                    int i7 = 0;
                    int i8 = this.widths.nExceps;
                    while (i8 - i7 > 1) {
                        int i9 = (i7 + i8) / 2;
                        if (this.widths.exceps[i9].first <= i4) {
                            i7 = i9;
                        } else {
                            i8 = i9;
                        }
                    }
                    if (i4 <= this.widths.exceps[i7].last) {
                        i5 = this.widths.exceps[i7].width;
                    }
                }
            } else {
                i5 = 1000;
            }
            fArr[i6] = (i5 * i3) / 1000.0f;
        }
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public int getWMode() {
        if (this.cMap != null) {
            return this.cMap.getWMode();
        }
        return 0;
    }

    String getCollection() {
        if (this.cMap != null) {
            return this.cMap.getCollection();
        }
        return null;
    }

    int[] getCIDToGID() {
        return this.cidToGID;
    }

    int getCIDToGIDLen() {
        return this.cidToGIDLen;
    }

    GfxCIDFont() {
    }

    @Override // com.cerience.reader.pdf.GfxFont
    public Object clone() {
        GfxCIDFont newObj = new GfxCIDFont();
        super.clone(newObj);
        newObj.cMap = this.cMap;
        newObj.ctu = this.ctu;
        newObj.widths = this.widths;
        newObj.cidToGID = (int[]) this.cidToGID.clone();
        newObj.cidToGIDLen = this.cidToGIDLen;
        return newObj;
    }
}
