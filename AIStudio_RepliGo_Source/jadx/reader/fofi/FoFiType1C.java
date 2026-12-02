package com.cerience.reader.fofi;

import android.graphics.Matrix;
import android.graphics.Path;
import android.support.v4.internal.view.SupportMenu;
import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.app.Prefs;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.render.RenderObj;
import com.google.common.primitives.UnsignedBytes;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class FoFiType1C extends FoFiBase {
    private static final char[] nybChars = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '.', 'e', 'e', RenderObj.RO_LINECAPSQUARE, '-'};
    private Type1CIndex charStringsIdx;
    private int[] charset;
    private String[] encoding;
    private int[] fdSelect;
    private boolean firstOp;
    private int gsubrBias;
    private Type1CIndex gsubrIdx;
    private int nFDs;
    private int nHints;
    private int nOps;
    private String name;
    private Type1CIndex nameIdx;
    private boolean openPath;
    private Type1COp[] ops;
    private Type1CPrivateDict[] privateDicts;
    private Type1CIndex stringIdx;
    private Type1CTopDict topDict;
    private Type1CIndex topDictIdx;
    private int xLoc;
    private int xLocStart;
    private int yLoc;
    private int yLocStart;

    private static class Type1CIndex {
        int endPos;
        int len;
        int offSize;
        int pos = -1;
        int startPos;

        Type1CIndex() {
        }
    }

    private static class Type1CIndexVal {
        int len;
        int pos;

        private Type1CIndexVal() {
        }

        /* synthetic */ Type1CIndexVal(Type1CIndexVal type1CIndexVal) {
            this();
        }
    }

    private static class Type1CTopDict {
        int charStringsOffset;
        int charsetOffset;
        int encodingOffset;
        int fdArrayOffset;
        int fdSelectOffset;
        int firstOp;
        double[] fontBBox;
        double[] fontMatrix;
        int privateOffset;
        int privateSize;

        private Type1CTopDict() {
            this.fontMatrix = new double[6];
            this.fontBBox = new double[4];
        }

        /* synthetic */ Type1CTopDict(Type1CTopDict type1CTopDict) {
            this();
        }
    }

    private static class Type1CPrivateDict {
        double[] fontMatrix;
        int subrsOffset;

        private Type1CPrivateDict() {
            this.fontMatrix = new double[6];
        }

        /* synthetic */ Type1CPrivateDict(Type1CPrivateDict type1CPrivateDict) {
            this();
        }
    }

    private static class Type1COp {
        boolean isFP;
        boolean isNum;
        float num;

        /* JADX INFO: renamed from: op */
        int f29op;

        private Type1COp() {
        }

        /* synthetic */ Type1COp(Type1COp type1COp) {
            this();
        }
    }

    public static FoFiType1C make(byte[] fileA, int lenA) {
        FoFiType1C ff = new FoFiType1C(fileA, lenA);
        if (!ff.parse()) {
            return null;
        }
        return ff;
    }

    public static FoFiType1C load(String fileName) {
        byte[] fileA = FoFiBase.readFile(fileName);
        if (fileA == null) {
            return null;
        }
        FoFiType1C ff = new FoFiType1C(fileA, fileA.length);
        if (ff.parse()) {
            return ff;
        }
        return null;
    }

    private FoFiType1C(byte[] fileA, int lenA) {
        super(fileA, lenA);
        this.ops = new Type1COp[49];
        this.name = null;
        this.encoding = null;
        this.privateDicts = null;
        this.fdSelect = null;
        this.charset = null;
    }

    @Override // com.cerience.reader.fofi.FoFiBase
    public void loadGlyphPath(int glyphIndex) {
        Type1CIndex subrIdx;
        if (glyphIndex < this.nGlyphs) {
            try {
                try {
                    if (this.fdSelect != null) {
                        if (this.privateDicts[this.fdSelect[glyphIndex]].subrsOffset != 0) {
                            subrIdx = getIndex(this.privateDicts[this.fdSelect[glyphIndex]].subrsOffset);
                        } else {
                            subrIdx = new Type1CIndex();
                        }
                    } else if (this.privateDicts[0].subrsOffset != 0) {
                        subrIdx = getIndex(this.privateDicts[0].subrsOffset);
                    } else {
                        subrIdx = new Type1CIndex();
                    }
                } catch (FoFiBoundsException e) {
                    subrIdx = new Type1CIndex();
                }
                Type1CIndexVal val = getIndexVal(this.charStringsIdx, glyphIndex);
                Path path = cvtGlyphToPath(val.pos, val.len, subrIdx, true, false, null, 0, 0);
                if (path != null && this.topDict.fontMatrix[3] < 0.0d) {
                    Matrix mat = new Matrix();
                    mat.setScale(1.0f, -1.0f);
                    path.transform(mat);
                }
                this.glyphPaths[glyphIndex] = path;
            } catch (FoFiBoundsException e2) {
            }
            this.glyphPathLoaded[glyphIndex] = true;
        }
    }

    public String getName() {
        return this.name;
    }

    public String[] getEncoding() {
        return this.encoding;
    }

    public int[] getCIDToGIDMap() {
        if (this.topDict.firstOp != 3102) {
            return null;
        }
        int n = 0;
        for (int i = 0; i < this.nGlyphs; i++) {
            if (this.charset[i] > n) {
                n = this.charset[i];
            }
        }
        int[] map = new int[n + 1];
        Arrays.fill(map, 0);
        for (int i2 = 0; i2 < this.nGlyphs; i2++) {
            map[this.charset[i2]] = i2;
        }
        return map;
    }

    private boolean parse() {
        int i;
        for (int i2 = 0; i2 < 49; i2++) {
            this.ops[i2] = new Type1COp(null);
        }
        if (this.bufferEnd > 0 && this.buffer[0] != 1) {
            System.arraycopy(this.buffer, 1, this.buffer, 0, (this.bufferEnd - this.bufferStart) - 1);
            this.bufferEnd--;
        }
        try {
            this.nameIdx = getIndex(getU8(2));
            this.topDictIdx = getIndex(this.nameIdx.endPos);
            this.stringIdx = getIndex(this.topDictIdx.endPos);
            this.gsubrIdx = getIndex(this.stringIdx.endPos);
            if (this.gsubrIdx.len < 1240) {
                i = 107;
            } else {
                i = this.gsubrIdx.len < 33900 ? 1131 : 32768;
            }
            this.gsubrBias = i;
            this.name = makeString(getIndexVal(this.nameIdx, 0));
            readTopDict();
            if (this.topDict.firstOp == 3102) {
                if (this.topDict.fdArrayOffset == 0) {
                    this.nFDs = 1;
                    this.privateDicts = new Type1CPrivateDict[1];
                    this.privateDicts[0] = readPrivateDict(0, 0);
                } else {
                    Type1CIndex fdIdx = getIndex(this.topDict.fdArrayOffset);
                    this.nFDs = fdIdx.len;
                    this.privateDicts = new Type1CPrivateDict[this.nFDs];
                    for (int i3 = 0; i3 < this.nFDs; i3++) {
                        Type1CIndexVal val = getIndexVal(fdIdx, i3);
                        this.privateDicts[i3] = readFD(val.pos, val.len);
                    }
                }
            } else {
                this.privateDicts = new Type1CPrivateDict[1];
                this.privateDicts[0] = readPrivateDict(this.topDict.privateOffset, this.topDict.privateSize);
            }
            if (this.topDict.charStringsOffset <= 0) {
                return false;
            }
            this.charStringsIdx = getIndex(this.topDict.charStringsOffset);
            this.nGlyphs = this.charStringsIdx.len;
            if (this.topDict.firstOp == 3102) {
                readFDSelect();
            }
            readCharset();
            if (this.topDict.firstOp != 3092 && this.topDict.firstOp != 3102) {
                buildEncoding();
            }
            if (this.topDict.fontMatrix[0] > 0.0d) {
                this.glyphBoxHeight = (float) (1.0d / this.topDict.fontMatrix[0]);
            } else {
                this.glyphBoxHeight = 1000.0f;
            }
            convertToPaths();
            return true;
        } catch (FoFiBoundsException e) {
            return false;
        }
    }

    private void readTopDict() throws FoFiBoundsException {
        this.topDict = new Type1CTopDict(null);
        this.topDict.firstOp = -1;
        this.topDict.fontMatrix[0] = 0.001d;
        this.topDict.fontMatrix[1] = 0.0d;
        this.topDict.fontMatrix[2] = 0.0d;
        this.topDict.fontMatrix[3] = 0.001d;
        this.topDict.fontMatrix[4] = 0.0d;
        this.topDict.fontMatrix[5] = 0.0d;
        this.topDict.fontBBox[0] = 0.0d;
        this.topDict.fontBBox[1] = 0.0d;
        this.topDict.fontBBox[2] = 0.0d;
        this.topDict.fontBBox[3] = 0.0d;
        this.topDict.charsetOffset = 0;
        this.topDict.encodingOffset = 0;
        this.topDict.charStringsOffset = 0;
        this.topDict.privateSize = 0;
        this.topDict.privateOffset = 0;
        this.topDict.fdArrayOffset = 0;
        this.topDict.fdSelectOffset = 0;
        Type1CIndexVal topDictPtr = getIndexVal(this.topDictIdx, 0);
        int pos = topDictPtr.pos;
        this.nOps = 0;
        while (pos < topDictPtr.pos + topDictPtr.len) {
            pos = getOp(pos, false);
            if (!this.ops[this.nOps - 1].isNum) {
                this.nOps--;
                if (this.topDict.firstOp < 0) {
                    this.topDict.firstOp = this.ops[this.nOps].f29op;
                }
                switch (this.ops[this.nOps].f29op) {
                    case 5:
                        this.topDict.fontBBox[0] = this.ops[0].num;
                        this.topDict.fontBBox[1] = this.ops[1].num;
                        this.topDict.fontBBox[2] = this.ops[2].num;
                        this.topDict.fontBBox[3] = this.ops[3].num;
                        break;
                    case 15:
                        this.topDict.charsetOffset = (int) this.ops[0].num;
                        break;
                    case 16:
                        this.topDict.encodingOffset = (int) this.ops[0].num;
                        break;
                    case 17:
                        this.topDict.charStringsOffset = (int) this.ops[0].num;
                        break;
                    case 18:
                        this.topDict.privateSize = (int) this.ops[0].num;
                        this.topDict.privateOffset = (int) this.ops[1].num;
                        break;
                    case 3079:
                        this.topDict.fontMatrix[0] = this.ops[0].num;
                        this.topDict.fontMatrix[1] = this.ops[1].num;
                        this.topDict.fontMatrix[2] = this.ops[2].num;
                        this.topDict.fontMatrix[3] = this.ops[3].num;
                        this.topDict.fontMatrix[4] = this.ops[4].num;
                        this.topDict.fontMatrix[5] = this.ops[5].num;
                        break;
                    case 3108:
                        this.topDict.fdArrayOffset = (int) this.ops[0].num;
                        break;
                    case 3109:
                        this.topDict.fdSelectOffset = (int) this.ops[0].num;
                        break;
                }
                this.nOps = 0;
            }
        }
    }

    private Type1CPrivateDict readFD(int offset, int length) throws FoFiBoundsException {
        double[] fontMatrix = new double[6];
        boolean hasFontMatrix = false;
        int pOffset = 0;
        int pSize = 0;
        int pos = offset;
        this.nOps = 0;
        while (pos < offset + length) {
            pos = getOp(pos, false);
            if (!this.ops[this.nOps - 1].isNum) {
                if (this.ops[this.nOps - 1].f29op == 18) {
                    if (this.nOps < 3) {
                        throw new FoFiBoundsException();
                    }
                    pSize = (int) this.ops[0].num;
                    pOffset = (int) this.ops[1].num;
                    break;
                }
                if (this.ops[this.nOps - 1].f29op == 3079) {
                    fontMatrix[0] = this.ops[0].num;
                    fontMatrix[1] = this.ops[1].num;
                    fontMatrix[2] = this.ops[2].num;
                    fontMatrix[3] = this.ops[3].num;
                    fontMatrix[4] = this.ops[4].num;
                    fontMatrix[5] = this.ops[5].num;
                    hasFontMatrix = true;
                }
                this.nOps = 0;
            }
        }
        Type1CPrivateDict pDict = readPrivateDict(pOffset, pSize);
        if (hasFontMatrix) {
            pDict.fontMatrix[0] = fontMatrix[0];
            pDict.fontMatrix[1] = fontMatrix[1];
            pDict.fontMatrix[2] = fontMatrix[2];
            pDict.fontMatrix[3] = fontMatrix[3];
            pDict.fontMatrix[4] = fontMatrix[4];
            pDict.fontMatrix[5] = fontMatrix[5];
        }
        return pDict;
    }

    private Type1CPrivateDict readPrivateDict(int offset, int length) throws FoFiBoundsException {
        Type1CPrivateDict pDict = new Type1CPrivateDict(null);
        pDict.subrsOffset = 0;
        if (offset != 0 && length != 0) {
            int pos = offset;
            this.nOps = 0;
            while (pos < offset + length) {
                pos = getOp(pos, false);
                if (!this.ops[this.nOps - 1].isNum) {
                    this.nOps--;
                    switch (this.ops[this.nOps].f29op) {
                        case 19:
                            pDict.subrsOffset = ((int) this.ops[0].num) + offset;
                            break;
                    }
                    this.nOps = 0;
                }
            }
        }
        return pDict;
    }

    private void readFDSelect() throws FoFiBoundsException {
        this.fdSelect = new int[this.nGlyphs];
        if (this.topDict.fdSelectOffset == 0) {
            for (int i = 0; i < this.nGlyphs; i++) {
                this.fdSelect[i] = 0;
            }
            return;
        }
        int pos = this.topDict.fdSelectOffset;
        int pos2 = pos + 1;
        int fdSelectFmt = getU8(pos);
        if (fdSelectFmt == 0) {
            checkRegion(pos2, this.nGlyphs);
            for (int i2 = 0; i2 < this.nGlyphs; i2++) {
                this.fdSelect[i2] = getU8(pos2 + i2);
            }
            return;
        }
        if (fdSelectFmt == 3) {
            int nRanges = getU16BE(pos2);
            int pos3 = pos2 + 2;
            int gid0 = getU16BE(pos3);
            int i3 = 1;
            int pos4 = pos3 + 2;
            while (i3 <= nRanges) {
                int pos5 = pos4 + 1;
                int fd = getU8(pos4);
                int gid1 = getU16BE(pos5);
                int pos6 = pos5 + 2;
                if (gid0 > gid1 || gid1 > this.nGlyphs) {
                    throw new FoFiBoundsException();
                }
                for (int j = gid0; j < gid1; j++) {
                    this.fdSelect[j] = fd;
                }
                gid0 = gid1;
                i3++;
                pos4 = pos6;
            }
            return;
        }
        for (int i4 = 0; i4 < this.nGlyphs; i4++) {
            this.fdSelect[i4] = 0;
        }
    }

    private void buildEncoding() throws FoFiBoundsException {
        if (this.topDict.encodingOffset == 0) {
            this.encoding = FoFiEncodings.type1StandardEncoding;
            return;
        }
        if (this.topDict.encodingOffset == 1) {
            this.encoding = FoFiEncodings.type1ExpertEncoding;
            return;
        }
        this.encoding = new String[256];
        for (int i = 0; i < 256; i++) {
            this.encoding[i] = null;
        }
        int pos = this.topDict.encodingOffset;
        int pos2 = pos + 1;
        int encFormat = getU8(pos);
        if ((encFormat & TransportMediator.KEYCODE_MEDIA_PAUSE) == 0) {
            int pos3 = pos2 + 1;
            int nCodes = getU8(pos2) + 1;
            if (nCodes > this.nGlyphs) {
                nCodes = this.nGlyphs;
            }
            int i2 = 1;
            pos2 = pos3;
            while (i2 < nCodes) {
                int c = getU8(pos2);
                this.encoding[c] = getString(this.charset[i2]);
                i2++;
                pos2++;
            }
        } else if ((encFormat & TransportMediator.KEYCODE_MEDIA_PAUSE) == 1) {
            int nRanges = getU8(pos2);
            int nCodes2 = 1;
            pos2++;
            for (int i3 = 0; i3 < nRanges; i3++) {
                int pos4 = pos2 + 1;
                int c2 = getU8(pos2);
                pos2 = pos4 + 1;
                int nLeft = getU8(pos4);
                for (int j = 0; j <= nLeft && nCodes2 < this.nGlyphs; j++) {
                    if (c2 < 256) {
                        this.encoding[c2] = getString(this.charset[nCodes2]);
                    }
                    nCodes2++;
                    c2++;
                }
            }
        }
        if ((encFormat & 128) != 0) {
            int nSups = getU8(pos2);
            int i4 = 0;
            int pos5 = pos2 + 1;
            while (i4 < nSups) {
                int pos6 = pos5 + 1;
                int c3 = getU8(pos5);
                int sid = getU16BE(pos6);
                this.encoding[c3] = getString(sid);
                i4++;
                pos5 = pos6 + 2;
            }
        }
    }

    private void readCharset() throws FoFiBoundsException {
        if (this.topDict.charsetOffset == 0) {
            this.charset = FoFiEncodings.type1CISOAdobeCharset;
            return;
        }
        if (this.topDict.charsetOffset == 1) {
            this.charset = FoFiEncodings.type1CExpertCharset;
            return;
        }
        if (this.topDict.charsetOffset == 2) {
            this.charset = FoFiEncodings.type1CExpertSubsetCharset;
            return;
        }
        this.charset = new int[this.nGlyphs];
        for (int i = 0; i < this.nGlyphs; i++) {
            this.charset[i] = 0;
        }
        int pos = this.topDict.charsetOffset;
        int pos2 = pos + 1;
        int charsetFormat = getU8(pos);
        if (charsetFormat == 0) {
            int pos3 = pos2;
            for (int i2 = 1; i2 < this.nGlyphs; i2++) {
                this.charset[i2] = getU16BE(pos3);
                pos3 += 2;
            }
            return;
        }
        if (charsetFormat == 1) {
            int i3 = 1;
            while (true) {
                int pos4 = pos2;
                if (i3 < this.nGlyphs) {
                    int c = getU16BE(pos4);
                    int pos5 = pos4 + 2;
                    pos2 = pos5 + 1;
                    int nLeft = getU8(pos5);
                    int j = 0;
                    int i4 = i3;
                    int c2 = c;
                    while (j <= nLeft && i4 < this.nGlyphs) {
                        this.charset[i4] = c2;
                        j++;
                        i4++;
                        c2++;
                    }
                    i3 = i4;
                } else {
                    return;
                }
            }
        } else if (charsetFormat == 2) {
            int i5 = 1;
            int pos6 = pos2;
            while (i5 < this.nGlyphs) {
                int c3 = getU16BE(pos6);
                int pos7 = pos6 + 2;
                int nLeft2 = getU16BE(pos7);
                pos6 = pos7 + 2;
                int j2 = 0;
                int i6 = i5;
                int c4 = c3;
                while (j2 <= nLeft2 && i6 < this.nGlyphs) {
                    this.charset[i6] = c4;
                    j2++;
                    i6++;
                    c4++;
                }
                i5 = i6;
            }
        }
    }

    private int getOp(int pos, boolean charstring) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos >= this.bufferEnd) {
            throw new FoFiBoundsException();
        }
        int b0 = this.buffer[pos] & UnsignedBytes.MAX_VALUE;
        int pos2 = pos + 1;
        Type1COp op = this.ops[this.nOps];
        op.isNum = true;
        op.isFP = false;
        if (b0 == 28) {
            if (pos2 < this.bufferStart || pos2 + 1 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            int x = this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
            int pos3 = pos2 + 1;
            int x2 = (x << 8) | (this.buffer[pos3] & UnsignedBytes.MAX_VALUE);
            pos2 = pos3 + 1;
            if ((32768 & x2) != 0) {
                x2 |= SupportMenu.CATEGORY_MASK;
            }
            op.num = x2;
        } else if (!charstring && b0 == 29) {
            if (pos2 < this.bufferStart || pos2 + 3 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            int x3 = this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
            int pos4 = pos2 + 1;
            int x4 = (x3 << 8) | (this.buffer[pos4] & UnsignedBytes.MAX_VALUE);
            int pos5 = pos4 + 1;
            int x5 = (x4 << 8) | (this.buffer[pos5] & UnsignedBytes.MAX_VALUE);
            int pos6 = pos5 + 1;
            int x6 = (x5 << 8) | (this.buffer[pos6] & UnsignedBytes.MAX_VALUE);
            pos2 = pos6 + 1;
            op.num = x6;
        } else if (!charstring && b0 == 30) {
            StringBuffer buf = new StringBuffer();
            do {
                if (pos2 < this.bufferStart || pos2 >= this.bufferEnd) {
                    throw new FoFiBoundsException();
                }
                int b1 = this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
                pos2++;
                int nyb0 = b1 >> 4;
                int nyb1 = b1 & 15;
                if (nyb0 == 15) {
                    break;
                }
                buf.append(nybChars[nyb0]);
                if (nyb0 == 12) {
                    buf.append('-');
                }
                if (nyb1 == 15) {
                    break;
                }
                buf.append(nybChars[nyb1]);
                if (nyb1 == 12) {
                    buf.append('-');
                }
            } while (buf.length() < 64);
            try {
                op.num = Float.parseFloat(buf.toString());
            } catch (NumberFormatException e) {
                op.num = 0.0f;
            }
            op.isFP = true;
        } else if (b0 >= 32 && b0 <= 246) {
            op.num = b0 - 139;
        } else if (b0 >= 247 && b0 <= 250) {
            op.num = ((b0 - 247) << 8) + 108;
            if (pos2 < this.bufferStart || pos2 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            op.num += this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
            pos2++;
        } else if (b0 >= 251 && b0 <= 254) {
            op.num = (-((b0 - 251) << 8)) - 108;
            if (pos2 < this.bufferStart || pos2 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            op.num -= this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
            pos2++;
        } else if (charstring && b0 == 255) {
            if (pos2 < this.bufferStart || pos2 + 3 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            int x7 = this.buffer[pos2] & UnsignedBytes.MAX_VALUE;
            int pos7 = pos2 + 1;
            int x8 = (x7 << 8) | (this.buffer[pos7] & UnsignedBytes.MAX_VALUE);
            int pos8 = pos7 + 1;
            int x9 = (x8 << 8) | (this.buffer[pos8] & UnsignedBytes.MAX_VALUE);
            int pos9 = pos8 + 1;
            int x10 = (x9 << 8) | (this.buffer[pos9] & UnsignedBytes.MAX_VALUE);
            pos2 = pos9 + 1;
            op.num = (float) (((double) x10) / 65536.0d);
            op.isFP = true;
        } else if (b0 == 12) {
            op.isNum = false;
            if (pos2 < this.bufferStart || pos2 >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            op.f29op = (this.buffer[pos2] & UnsignedBytes.MAX_VALUE) + 3072;
            pos2++;
        } else {
            op.isNum = false;
            op.f29op = b0;
        }
        if (this.nOps < 49) {
            this.nOps++;
        }
        return pos2;
    }

    private Type1CIndex getIndex(int pos) throws FoFiBoundsException {
        Type1CIndex idx = new Type1CIndex();
        idx.pos = pos;
        idx.len = getU16BE(pos);
        if (idx.len == 0) {
            idx.offSize = 0;
            int i = pos + 2;
            idx.endPos = i;
            idx.startPos = i;
        } else {
            idx.offSize = getU8(pos + 2);
            if (idx.offSize < 1 || idx.offSize > 4) {
                throw new FoFiBoundsException();
            }
            idx.startPos = ((pos + 3) + ((idx.len + 1) * idx.offSize)) - 1;
            if (idx.startPos < 0 || idx.startPos >= this.bufferEnd) {
                throw new FoFiBoundsException();
            }
            idx.endPos = idx.startPos + getUVarBE(pos + 3 + (idx.len * idx.offSize), idx.offSize);
            if (idx.endPos < idx.startPos || idx.endPos > this.bufferEnd) {
                throw new FoFiBoundsException();
            }
        }
        return idx;
    }

    private Type1CIndexVal getIndexVal(Type1CIndex idx, int i) throws FoFiBoundsException {
        Type1CIndexVal val = new Type1CIndexVal(null);
        if (i < 0 || i >= idx.len) {
            throw new FoFiBoundsException();
        }
        int pos0 = idx.startPos + getUVarBE(idx.pos + 3 + (idx.offSize * i), idx.offSize);
        int pos1 = idx.startPos + getUVarBE(idx.pos + 3 + ((i + 1) * idx.offSize), idx.offSize);
        if (pos0 < idx.startPos || pos0 > idx.endPos || pos1 <= idx.startPos || pos1 > idx.endPos || pos1 < pos0) {
            throw new FoFiBoundsException();
        }
        val.pos = pos0;
        val.len = pos1 - pos0;
        return val;
    }

    private String getString(int sid) throws FoFiBoundsException {
        if (sid < 391) {
            return FoFiEncodings.type1CStdStrings[sid];
        }
        Type1CIndexVal val = getIndexVal(this.stringIdx, sid - 391);
        return makeString(val);
    }

    String makeString(Type1CIndexVal val) throws FoFiBoundsException {
        StringBuffer buf = new StringBuffer(val.len);
        for (int i = 0; i < val.len; i++) {
            buf.append(getChar(val.pos + i));
        }
        return buf.toString();
    }

    public void convertToPaths() {
        this.glyphNameTable = new String[this.nGlyphs];
        for (int i = 1; i < this.nGlyphs; i++) {
            try {
                this.glyphNameTable[i] = getString(this.charset[i]);
            } catch (FoFiBoundsException e) {
            }
        }
        int maxCharSet = MotionEventCompat.ACTION_MASK;
        for (int i2 = 1; i2 < this.nGlyphs; i2++) {
            if (this.charset[i2] > maxCharSet) {
                maxCharSet = this.charset[i2];
            }
        }
        this.charToGlyphTable = new int[maxCharSet + 1];
        for (int i3 = 1; i3 < this.nGlyphs; i3++) {
            this.charToGlyphTable[this.charset[i3]] = i3;
        }
        this.glyphPaths = new Path[this.nGlyphs];
        this.glyphPathLoaded = new boolean[this.nGlyphs];
    }

    /* JADX WARN: Code duplicated, block: B:12:0x004d  */
    /* JADX WARN: Code duplicated, block: B:520:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    private Path cvtGlyphToPath(int offset, int nBytes, Type1CIndex subrIdx, boolean top, boolean inSubr, Path pathA, int xOffset, int yOffset) {
        Path path;
        int k;
        int k2;
        int subrBias;
        if (top) {
            path = new Path();
            this.nOps = 0;
            this.nHints = 0;
            this.firstOp = true;
            this.openPath = false;
            this.xLoc = 0;
            this.yLoc = 0;
            this.xLocStart = 0;
            this.yLocStart = 0;
        } else {
            path = pathA;
            if (!inSubr) {
                this.nOps = 0;
                this.nHints = 0;
                this.openPath = false;
                this.xLoc = xOffset;
                this.yLoc = yOffset;
                this.xLocStart = this.xLoc;
                this.yLocStart = this.yLoc;
            }
        }
        int pos = offset;
        int endPos = offset + nBytes;
        if (pos < this.bufferStart || endPos > this.bufferEnd) {
            endPos = pos;
        }
        while (pos < endPos) {
            int b0 = this.buffer[pos] & UnsignedBytes.MAX_VALUE;
            if (b0 >= 32 && b0 <= 246) {
                pos++;
                Type1COp op = this.ops[this.nOps];
                op.num = b0 - 139;
                if (this.nOps < 49) {
                    this.nOps++;
                }
            } else if (b0 < 32 && b0 != 28) {
                pos++;
                if (b0 == 12) {
                    if (pos < endPos) {
                        b0 = (this.buffer[pos] & UnsignedBytes.MAX_VALUE) + 3072;
                        pos++;
                    } else {
                        if (!top) {
                            return path;
                        }
                        return path;
                    }
                }
                switch (b0) {
                    case 1:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        this.nOps = 0;
                        break;
                    case 3:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        this.nOps = 0;
                        break;
                    case 4:
                        if (this.firstOp) {
                            skipGlyphWidth(this.nOps == 2);
                            this.firstOp = false;
                        }
                        if (this.openPath) {
                            if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                path.lineTo(this.xLocStart, this.yLocStart);
                            }
                            this.openPath = false;
                        }
                        this.yLoc = (int) (this.yLoc + this.ops[0].num);
                        this.xLocStart = this.xLoc;
                        this.yLocStart = this.yLoc;
                        this.nOps = 0;
                        break;
                    case 5:
                        if (this.nOps >= 2) {
                            int i = this.nOps % 2;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        for (int k3 = 0; k3 < this.nOps; k3 += 2) {
                            this.xLoc = (int) (this.xLoc + this.ops[k3].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k3 + 1].num);
                            path.lineTo(this.xLoc, this.yLoc);
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 6:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        for (int k4 = 0; k4 < this.nOps; k4++) {
                            if ((k4 & 1) == 0) {
                                float dx = this.ops[k4].num;
                                if (dx != 0.0f) {
                                    this.xLoc = (int) (this.xLoc + dx);
                                    path.lineTo(this.xLoc, this.yLoc);
                                }
                            } else {
                                float dy = this.ops[k4].num;
                                if (dy != 0.0f) {
                                    this.yLoc = (int) (this.yLoc + dy);
                                    path.lineTo(this.xLoc, this.yLoc);
                                }
                            }
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 7:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        for (int k5 = 0; k5 < this.nOps; k5++) {
                            if ((k5 & 1) == 0) {
                                float dy2 = this.ops[k5].num;
                                if (dy2 != 0.0f) {
                                    this.yLoc = (int) (this.yLoc + dy2);
                                    path.lineTo(this.xLoc, this.yLoc);
                                }
                            } else {
                                float dx2 = this.ops[k5].num;
                                if (dx2 != 0.0f) {
                                    this.xLoc = (int) (this.xLoc + dx2);
                                    path.lineTo(this.xLoc, this.yLoc);
                                }
                            }
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 8:
                        if (this.nOps >= 6) {
                            int i2 = this.nOps % 6;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        for (int k6 = 0; k6 < this.nOps; k6 += 6) {
                            this.xLoc = (int) (this.xLoc + this.ops[k6].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k6 + 1].num);
                            float x1 = this.xLoc;
                            float y1 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k6 + 2].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k6 + 3].num);
                            float x2 = this.xLoc;
                            float y2 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k6 + 4].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k6 + 5].num);
                            path.cubicTo(x1, y1, x2, y2, this.xLoc, this.yLoc);
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 10:
                        if (this.nOps >= 1) {
                            if (subrIdx.len < 1240) {
                                subrBias = 107;
                            } else {
                                subrBias = subrIdx.len < 33900 ? 1131 : 32768;
                            }
                            int k7 = subrBias + ((int) this.ops[this.nOps - 1].num);
                            this.nOps--;
                            try {
                                Type1CIndexVal val = getIndexVal(subrIdx, k7);
                                cvtGlyphToPath(val.pos, val.len, subrIdx, false, true, path, 0, 0);
                            } catch (Exception e) {
                            }
                        }
                        break;
                    case 11:
                        break;
                    case 14:
                        if (this.firstOp) {
                            skipGlyphWidth(this.nOps == 1 || this.nOps == 5);
                            this.firstOp = false;
                        }
                        if (this.openPath) {
                            if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                path.lineTo(this.xLocStart, this.yLocStart);
                            }
                            this.openPath = false;
                        }
                        if (this.nOps == 4) {
                            try {
                                int adx = (int) this.ops[this.nOps - 4].num;
                                int ady = (int) this.ops[this.nOps - 3].num;
                                int bchar = (int) this.ops[this.nOps - 2].num;
                                int achar = (int) this.ops[this.nOps - 1].num;
                                int index = findStdCharStringIndex(bchar);
                                Type1CIndexVal val2 = getIndexVal(this.charStringsIdx, index);
                                cvtGlyphToPath(val2.pos, val2.len, subrIdx, false, false, path, 0, 0);
                                int index2 = findStdCharStringIndex(achar);
                                Type1CIndexVal val3 = getIndexVal(this.charStringsIdx, index2);
                                cvtGlyphToPath(val3.pos, val3.len, subrIdx, false, false, path, adx, ady);
                                break;
                            } catch (Exception e2) {
                            }
                        }
                        this.nOps = 0;
                        break;
                    case 15:
                        if (this.firstOp) {
                            skipGlyphWidth(this.nOps > 0);
                            this.firstOp = false;
                        }
                        this.nOps = 0;
                        break;
                    case 16:
                        this.nOps = 0;
                        break;
                    case 18:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        this.nOps = 0;
                        break;
                    case 19:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        pos += (this.nHints + 7) >> 3;
                        this.nOps = 0;
                        break;
                    case PdfAnnot.SOUND /* 20 */:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        pos += (this.nHints + 7) >> 3;
                        this.nOps = 0;
                        break;
                    case PdfAnnot.WIDGET /* 21 */:
                        if (this.firstOp) {
                            skipGlyphWidth(this.nOps == 3);
                            this.firstOp = false;
                        }
                        if (this.openPath) {
                            if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                path.lineTo(this.xLocStart, this.yLocStart);
                            }
                            this.openPath = false;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        this.yLoc = (int) (this.yLoc + this.ops[1].num);
                        this.xLocStart = this.xLoc;
                        this.yLocStart = this.yLoc;
                        this.nOps = 0;
                        break;
                    case 22:
                        if (this.firstOp) {
                            skipGlyphWidth(this.nOps == 2);
                            this.firstOp = false;
                        }
                        if (this.openPath) {
                            if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                path.lineTo(this.xLocStart, this.yLocStart);
                            }
                            this.openPath = false;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        this.xLocStart = this.xLoc;
                        this.yLocStart = this.yLoc;
                        this.nOps = 0;
                        break;
                    case 23:
                        if (this.firstOp) {
                            skipGlyphWidth((this.nOps & 1) != 0);
                            this.firstOp = false;
                        }
                        this.nHints += this.nOps / 2;
                        this.nOps = 0;
                        break;
                    case 24:
                        if (this.nOps >= 8) {
                            int i3 = (this.nOps - 2) % 6;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        int k8 = 0;
                        while (k8 < this.nOps - 2) {
                            this.xLoc = (int) (this.xLoc + this.ops[k8].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k8 + 1].num);
                            float x3 = this.xLoc;
                            float y3 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k8 + 2].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k8 + 3].num);
                            float x4 = this.xLoc;
                            float y4 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k8 + 4].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k8 + 5].num);
                            path.cubicTo(x3, y3, x4, y4, this.xLoc, this.yLoc);
                            k8 += 6;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[k8].num);
                        this.yLoc = (int) (this.yLoc + this.ops[k8 + 1].num);
                        path.lineTo(this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case Prefs.MIN_BRIGHTNESS_VAL /* 25 */:
                        if (this.nOps >= 8) {
                            int i4 = (this.nOps - 6) % 2;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        int k9 = 0;
                        while (k9 < this.nOps - 6) {
                            this.xLoc = (int) (this.xLoc + this.ops[k9].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k9 + 1].num);
                            path.lineTo(this.xLoc, this.yLoc);
                            k9 += 2;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[k9].num);
                        this.yLoc = (int) (this.yLoc + this.ops[k9 + 1].num);
                        float x5 = this.xLoc;
                        float y5 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[k9 + 2].num);
                        this.yLoc = (int) (this.yLoc + this.ops[k9 + 3].num);
                        float x6 = this.xLoc;
                        float y6 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[k9 + 4].num);
                        this.yLoc = (int) (this.yLoc + this.ops[k9 + 5].num);
                        path.cubicTo(x5, y5, x6, y6, this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 26:
                        if (this.nOps >= 4 && this.nOps % 4 != 0) {
                            int i5 = (this.nOps - 1) % 4;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        if (this.nOps % 2 == 1) {
                            this.xLoc = (int) (this.xLoc + this.ops[0].num);
                            this.yLoc = (int) (this.yLoc + this.ops[1].num);
                            float x7 = this.xLoc;
                            float y7 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[2].num);
                            this.yLoc = (int) (this.yLoc + this.ops[3].num);
                            float x8 = this.xLoc;
                            float y8 = this.yLoc;
                            this.yLoc = (int) (this.yLoc + this.ops[4].num);
                            path.cubicTo(x7, y7, x8, y8, this.xLoc, this.yLoc);
                            k2 = 5;
                        } else {
                            k2 = 0;
                        }
                        while (k2 < this.nOps) {
                            this.yLoc = (int) (this.yLoc + this.ops[k2].num);
                            float x9 = this.xLoc;
                            float y9 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k2 + 1].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k2 + 2].num);
                            float x10 = this.xLoc;
                            float y10 = this.yLoc;
                            this.yLoc = (int) (this.yLoc + this.ops[k2 + 3].num);
                            path.cubicTo(x9, y9, x10, y10, this.xLoc, this.yLoc);
                            k2 += 4;
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 27:
                        if (this.nOps >= 4 && this.nOps % 4 != 0) {
                            int i6 = (this.nOps - 1) % 4;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        if (this.nOps % 2 == 1) {
                            this.yLoc = (int) (this.yLoc + this.ops[0].num);
                            this.xLoc = (int) (this.xLoc + this.ops[1].num);
                            float x11 = this.xLoc;
                            float y11 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[2].num);
                            this.yLoc = (int) (this.yLoc + this.ops[3].num);
                            float x12 = this.xLoc;
                            float y12 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[4].num);
                            path.cubicTo(x11, y11, x12, y12, this.xLoc, this.yLoc);
                            k = 5;
                        } else {
                            k = 0;
                        }
                        while (k < this.nOps) {
                            this.xLoc = (int) (this.xLoc + this.ops[k].num);
                            float x13 = this.xLoc;
                            float y13 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k + 1].num);
                            this.yLoc = (int) (this.yLoc + this.ops[k + 2].num);
                            float x14 = this.xLoc;
                            float y14 = this.yLoc;
                            this.xLoc = (int) (this.xLoc + this.ops[k + 3].num);
                            path.cubicTo(x13, y13, x14, y14, this.xLoc, this.yLoc);
                            k += 4;
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 29:
                        if (this.nOps >= 1) {
                            int k10 = this.gsubrBias + ((int) this.ops[this.nOps - 1].num);
                            this.nOps--;
                            try {
                                Type1CIndexVal val4 = getIndexVal(this.gsubrIdx, k10);
                                cvtGlyphToPath(val4.pos, val4.len, subrIdx, false, true, path, 0, 0);
                            } catch (FoFiBoundsException e3) {
                            }
                        }
                        break;
                    case 30:
                        if (this.nOps >= 4 && this.nOps % 4 != 0) {
                            int i7 = (this.nOps - 1) % 4;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        int k11 = 0;
                        while (k11 < this.nOps && k11 != this.nOps - 5) {
                            if (k11 % 8 == 0) {
                                this.yLoc = (int) (this.yLoc + this.ops[k11].num);
                                float x15 = this.xLoc;
                                float y15 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 2].num);
                                float x16 = this.xLoc;
                                float y16 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 3].num);
                                path.cubicTo(x15, y15, x16, y16, this.xLoc, this.yLoc);
                            } else {
                                this.xLoc = (int) (this.xLoc + this.ops[k11].num);
                                float x17 = this.xLoc;
                                float y17 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 2].num);
                                float x18 = this.xLoc;
                                float y18 = this.yLoc;
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 3].num);
                                path.cubicTo(x17, y17, x18, y18, this.xLoc, this.yLoc);
                            }
                            k11 += 4;
                        }
                        if (k11 == this.nOps - 5) {
                            if (k11 % 8 == 0) {
                                this.yLoc = (int) (this.yLoc + this.ops[k11].num);
                                float x19 = this.xLoc;
                                float y19 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 2].num);
                                float x20 = this.xLoc;
                                float y20 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 3].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 4].num);
                                path.cubicTo(x19, y19, x20, y20, this.xLoc, this.yLoc);
                            } else {
                                this.xLoc = (int) (this.xLoc + this.ops[k11].num);
                                float x21 = this.xLoc;
                                float y21 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 2].num);
                                float x22 = this.xLoc;
                                float y22 = this.yLoc;
                                this.yLoc = (int) (this.yLoc + this.ops[k11 + 3].num);
                                this.xLoc = (int) (this.xLoc + this.ops[k11 + 4].num);
                                path.cubicTo(x21, y21, x22, y22, this.xLoc, this.yLoc);
                            }
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 31:
                        if (this.nOps >= 4 && this.nOps % 4 != 0) {
                            int i8 = (this.nOps - 1) % 4;
                        }
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        int k12 = 0;
                        while (k12 < this.nOps && k12 != this.nOps - 5) {
                            if (k12 % 8 == 0) {
                                this.xLoc = (int) (this.xLoc + this.ops[k12].num);
                                float x23 = this.xLoc;
                                float y23 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 2].num);
                                float x24 = this.xLoc;
                                float y24 = this.yLoc;
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 3].num);
                                path.cubicTo(x23, y23, x24, y24, this.xLoc, this.yLoc);
                            } else {
                                this.yLoc = (int) (this.yLoc + this.ops[k12].num);
                                float x25 = this.xLoc;
                                float y25 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 2].num);
                                float x26 = this.xLoc;
                                float y26 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 3].num);
                                path.cubicTo(x25, y25, x26, y26, this.xLoc, this.yLoc);
                            }
                            k12 += 4;
                        }
                        if (k12 == this.nOps - 5) {
                            if (k12 % 8 == 0) {
                                this.xLoc = (int) (this.xLoc + this.ops[k12].num);
                                float x27 = this.xLoc;
                                float y27 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 2].num);
                                float x28 = this.xLoc;
                                float y28 = this.yLoc;
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 3].num);
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 4].num);
                                path.cubicTo(x27, y27, x28, y28, this.xLoc, this.yLoc);
                            } else {
                                this.yLoc = (int) (this.yLoc + this.ops[k12].num);
                                float x29 = this.xLoc;
                                float y29 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 1].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 2].num);
                                float x30 = this.xLoc;
                                float y30 = this.yLoc;
                                this.xLoc = (int) (this.xLoc + this.ops[k12 + 3].num);
                                this.yLoc = (int) (this.yLoc + this.ops[k12 + 4].num);
                                path.cubicTo(x29, y29, x30, y30, this.xLoc, this.yLoc);
                            }
                        }
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 3072:
                        this.nOps = 0;
                        break;
                    case 3075:
                    case 3076:
                    case 3077:
                    case 3080:
                    case 3081:
                    case 3082:
                    case 3083:
                    case 3084:
                    case 3085:
                    case 3086:
                    case 3087:
                    case 3090:
                    case 3092:
                    case 3093:
                    case 3094:
                    case 3095:
                    case 3096:
                    case 3098:
                    case 3099:
                    case 3100:
                    case 3101:
                    case 3102:
                        this.nOps = 0;
                        break;
                    case 3106:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        float x31 = this.xLoc;
                        float y31 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[1].num);
                        this.yLoc = (int) (this.yLoc + this.ops[2].num);
                        float x32 = this.xLoc;
                        float y32 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[3].num);
                        path.cubicTo(x31, y31, x32, y32, this.xLoc, this.yLoc);
                        this.xLoc = (int) (this.xLoc + this.ops[4].num);
                        float x33 = this.xLoc;
                        float y33 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[5].num);
                        this.yLoc = (int) (this.yLoc - this.ops[2].num);
                        float x34 = this.xLoc;
                        float y34 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[6].num);
                        path.cubicTo(x33, y33, x34, y34, this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 3107:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        this.yLoc = (int) (this.yLoc + this.ops[1].num);
                        float x35 = this.xLoc;
                        float y35 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[2].num);
                        this.yLoc = (int) (this.yLoc + this.ops[3].num);
                        float x36 = this.xLoc;
                        float y36 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[4].num);
                        this.yLoc = (int) (this.yLoc + this.ops[5].num);
                        path.cubicTo(x35, y35, x36, y36, this.xLoc, this.yLoc);
                        this.xLoc = (int) (this.xLoc + this.ops[6].num);
                        this.yLoc = (int) (this.yLoc + this.ops[7].num);
                        float x37 = this.xLoc;
                        float y37 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[8].num);
                        this.yLoc = (int) (this.yLoc + this.ops[9].num);
                        float x38 = this.xLoc;
                        float y38 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[10].num);
                        this.yLoc = (int) (this.yLoc + this.ops[11].num);
                        path.cubicTo(x37, y37, x38, y38, this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 3108:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        this.yLoc = (int) (this.yLoc + this.ops[1].num);
                        float x39 = this.xLoc;
                        float y39 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[2].num);
                        this.yLoc = (int) (this.yLoc + this.ops[3].num);
                        float x40 = this.xLoc;
                        float y40 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[4].num);
                        path.cubicTo(x39, y39, x40, y40, this.xLoc, this.yLoc);
                        this.xLoc = (int) (this.xLoc + this.ops[5].num);
                        float x41 = this.xLoc;
                        float y41 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[6].num);
                        this.yLoc = (int) (this.yLoc + this.ops[7].num);
                        float x42 = this.xLoc;
                        float y42 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[8].num);
                        this.yLoc = (int) (this.yLoc - ((this.ops[1].num + this.ops[3].num) + this.ops[7].num));
                        path.cubicTo(x41, y41, x42, y42, this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    case 3109:
                        if (!this.openPath) {
                            path.moveTo(this.xLoc, this.yLoc);
                            this.openPath = true;
                        }
                        this.xLoc = (int) (this.xLoc + this.ops[0].num);
                        this.yLoc = (int) (this.yLoc + this.ops[1].num);
                        float x43 = this.xLoc;
                        float y43 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[2].num);
                        this.yLoc = (int) (this.yLoc + this.ops[3].num);
                        float x44 = this.xLoc;
                        float y44 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[4].num);
                        this.yLoc = (int) (this.yLoc + this.ops[5].num);
                        path.cubicTo(x43, y43, x44, y44, this.xLoc, this.yLoc);
                        this.xLoc = (int) (this.xLoc + this.ops[6].num);
                        this.yLoc = (int) (this.yLoc + this.ops[7].num);
                        float x45 = this.xLoc;
                        float y45 = this.yLoc;
                        this.xLoc = (int) (this.xLoc + this.ops[8].num);
                        this.yLoc = (int) (this.yLoc + this.ops[9].num);
                        float x46 = this.xLoc;
                        float y46 = this.yLoc;
                        float dx3 = this.ops[0].num + this.ops[2].num + this.ops[4].num + this.ops[6].num + this.ops[8].num;
                        float dy3 = this.ops[1].num + this.ops[3].num + this.ops[5].num + this.ops[7].num + this.ops[9].num;
                        if (Math.abs(dx3) > Math.abs(dy3)) {
                            this.xLoc = (int) (this.xLoc + this.ops[10].num);
                            this.yLoc = (int) (this.yLoc - dy3);
                        } else {
                            this.xLoc = (int) (this.xLoc - dx3);
                            this.yLoc = (int) (this.yLoc + this.ops[10].num);
                        }
                        path.cubicTo(x45, y45, x46, y46, this.xLoc, this.yLoc);
                        this.nOps = 0;
                        this.openPath = true;
                        break;
                    default:
                        this.nOps = 0;
                        break;
                }
            } else if (b0 >= 247 && b0 <= 250) {
                int pos2 = pos + 1;
                Type1COp op2 = this.ops[this.nOps];
                int b1 = ((b0 - 247) << 8) + 108;
                if (pos2 < endPos) {
                    op2.num = (this.buffer[pos2] & UnsignedBytes.MAX_VALUE) + b1;
                    pos = pos2 + 1;
                    if (this.nOps < 49) {
                        this.nOps++;
                    }
                } else {
                    if (!top) {
                        return path;
                    }
                    return path;
                }
            } else if (b0 >= 251 && b0 <= 254) {
                int pos3 = pos + 1;
                Type1COp op3 = this.ops[this.nOps];
                int b2 = (-((b0 - 251) << 8)) - 108;
                if (pos3 < endPos) {
                    op3.num = b2 - (this.buffer[pos3] & UnsignedBytes.MAX_VALUE);
                    pos = pos3 + 1;
                    if (this.nOps < 49) {
                        this.nOps++;
                    }
                } else {
                    if (!top && path.isEmpty()) {
                        return null;
                    }
                    return path;
                }
            } else {
                try {
                    pos = getOp(pos, true);
                } catch (FoFiBoundsException e4) {
                }
            }
        }
        if (!top) {
            return path;
        }
        return path;
    }

    private void skipGlyphWidth(boolean useOp) {
        if (useOp) {
            for (int i = 1; i < this.nOps; i++) {
                Type1COp op1 = this.ops[i - 1];
                Type1COp op2 = this.ops[i];
                op1.isNum = op2.isNum;
                op1.isFP = op2.isFP;
                op1.num = op2.num;
                op1.f29op = op2.f29op;
            }
            this.nOps--;
        }
    }

    public int findStdCharStringIndex(int index) {
        String name = FoFiEncodings.type1StandardEncoding[index];
        for (int i = 0; i < this.glyphNameTable.length; i++) {
            try {
                if (name.compareTo(getString(this.charset[i])) == 0) {
                    return i;
                }
            } catch (FoFiBoundsException e) {
            }
        }
        return -1;
    }
}
