package com.cerience.reader.fofi;

import android.graphics.Path;
import com.cerience.reader.app.Account;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.pdf.FontEncodingTables;
import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
public class FoFiType1 extends FoFiBase {

    /* JADX INFO: renamed from: c1 */
    private static final int f26c1 = 52845;

    /* JADX INFO: renamed from: c2 */
    private static final int f27c2 = 22719;
    private static final int invalidInt = -32001;
    private static final int maxStackSize = 7;
    private boolean bInFlex;
    private byte[][] charStrings;
    private String[] encoding;
    private int nOps;
    private String name;
    private boolean openPath;
    private Type1Op[] ops;
    private boolean parsed;
    private byte[][] subrs;
    private int tokEnd;
    private int tokPtr;
    private int xLoc;
    private int xLocStart;
    private int yLoc;
    private int yLocStart;

    private static class Type1Op {
        boolean isNum;
        int num;

        /* JADX INFO: renamed from: op */
        int f28op;

        private Type1Op() {
        }

        /* synthetic */ Type1Op(Type1Op type1Op) {
            this();
        }
    }

    public static FoFiType1 make(byte[] fileA, int lenA) {
        return new FoFiType1(fileA, lenA);
    }

    public static FoFiType1 load(String fileName) {
        byte[] fileA = FoFiBase.readFile(fileName);
        if (fileA == null) {
            return null;
        }
        return new FoFiType1(fileA, fileA.length);
    }

    FoFiType1(byte[] fileA, int lenA) {
        super(fileA, lenA);
        this.ops = new Type1Op[7];
        this.name = null;
        this.encoding = null;
        this.charStrings = null;
        this.parsed = false;
    }

    @Override // com.cerience.reader.fofi.FoFiBase
    public void loadGlyphPath(int glyphIndex) {
        try {
            if (glyphIndex < this.nGlyphs) {
                if (this.charStrings != null && this.charStrings[glyphIndex] != null) {
                    Path path = cvtGlyphToPath(this.charStrings[glyphIndex], this.charStrings[glyphIndex].length, this.subrs, true, false, null, 0, 0);
                    this.glyphPaths[glyphIndex] = path;
                }
                this.glyphPathLoaded[glyphIndex] = true;
            }
        } catch (Exception e) {
        }
    }

    public String getName() {
        if (!this.parsed) {
            parse();
        }
        return this.name;
    }

    public String[] getEncoding() {
        if (!this.parsed) {
            parse();
        }
        return this.encoding;
    }

    public void parse() {
        int line1;
        int code;
        String tok;
        boolean bTypePFB = false;
        this.glyphBoxHeight = 0.0f;
        int line = 0;
        try {
            if (getChar(0) == 128) {
                bTypePFB = true;
                line = 0 + 6;
            }
            for (int i = 1; i <= 100 && line < this.bufferEnd && (this.name == null || this.glyphBoxHeight == 0.0f || this.encoding == null || this.charStrings == null); i++) {
                if (this.name == null && cmpBytes(line, "/FontName")) {
                    int p = line + 9;
                    while (getChar(p) != '/') {
                        try {
                            p++;
                        } catch (FoFiBoundsException e) {
                            this.name = null;
                        }
                    }
                    int p2 = p + 1;
                    int p3 = p2;
                    while (true) {
                        char c = getChar(p3);
                        if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                            break;
                        } else {
                            p3++;
                        }
                    }
                    this.name = getString(p2, p3 - p2);
                    line = getNextLine(line);
                } else if (this.glyphBoxHeight == 0.0f && cmpBytes(line, "/FontMatrix")) {
                    int line2 = getNextLine(line);
                    try {
                        this.tokPtr = line + 11;
                        this.tokEnd = line2;
                        double matrix1 = Double.parseDouble(getToken());
                        if (matrix1 > 0.0d) {
                            this.glyphBoxHeight = (float) (1.0d / matrix1);
                        }
                    } catch (Exception e2) {
                    }
                    line = line2;
                } else if (this.encoding == null && cmpBytes(line, "/Encoding StandardEncoding def")) {
                    this.encoding = FoFiEncodings.type1StandardEncoding;
                } else if (this.encoding == null && cmpBytes(line, "/Encoding 256 array")) {
                    this.encoding = new String[256];
                    for (int j = 0; j < 256; j++) {
                        this.encoding[j] = null;
                    }
                    int j2 = 0;
                    line = getNextLine(line);
                    while (j2 < 300 && line < this.bufferEnd && (line1 = getNextLine(line)) < this.bufferEnd) {
                        try {
                            this.tokPtr = line;
                            this.tokEnd = line1;
                            String tok2 = getToken();
                            if (tok2 != null && tok2.equals("dup")) {
                                String tok3 = getToken();
                                if (tok3.length() > 2 && tok3.charAt(0) == '8' && tok3.charAt(1) == '#') {
                                    code = Integer.parseInt(tok3.substring(2), 8);
                                } else {
                                    code = Integer.parseInt(tok3);
                                }
                                if (code < 256 && (tok = getToken()) != null && tok.startsWith(Account.DIR_ROOT)) {
                                    this.encoding[code] = tok.substring(1);
                                }
                            } else {
                                String tok4 = getToken();
                                if (tok4 != null && tok4.equals("def")) {
                                    break;
                                }
                            }
                        } catch (NumberFormatException e3) {
                        }
                        j2++;
                        line = line1;
                    }
                } else if (cmpBytes(line, "currentfile eexec")) {
                    int skippedBytes = bTypePFB ? 24 : 18;
                    int encryptedDataSize = this.bufferEnd - (line + skippedBytes);
                    byte[] unencryptedData = new byte[encryptedDataSize];
                    int unencryptedDataSize = 0;
                    line += skippedBytes;
                    int r = 55665;
                    for (int j3 = 0; j3 < encryptedDataSize; j3++) {
                        try {
                            int cipher = getChar(line);
                            line++;
                            unencryptedData[unencryptedDataSize] = (byte) ((r >> 8) ^ cipher);
                            unencryptedDataSize++;
                            r = ((cipher + r) * f26c1) + f27c2;
                        } catch (FoFiBoundsException e4) {
                            unencryptedDataSize = 0;
                        }
                    }
                    if (unencryptedDataSize > 0) {
                        parseUnencrypted(unencryptedData, unencryptedDataSize);
                    }
                } else {
                    line = getNextLine(line);
                }
            }
            if (this.glyphBoxHeight == 0.0f) {
                this.glyphBoxHeight = 1000.0f;
            }
            if (this.charStrings != null) {
                convertToPaths();
            }
            this.parsed = true;
        } catch (FoFiBoundsException e5) {
        }
    }

    int getNextLine(int line) {
        while (line < this.bufferEnd && this.buffer[line] != 10 && this.buffer[line] != 13) {
            line++;
        }
        if (line < this.bufferEnd && this.buffer[line] == 13) {
            line++;
        }
        if (line < this.bufferEnd && this.buffer[line] == 10) {
            return line + 1;
        }
        return line;
    }

    String getToken() {
        StringBuffer buf = new StringBuffer();
        while (this.tokPtr < this.tokEnd && (getChar(this.tokPtr) == ' ' || getChar(this.tokPtr) == '\t')) {
            try {
                this.tokPtr++;
            } catch (FoFiBoundsException e) {
                return null;
            }
        }
        if (this.tokPtr >= this.tokEnd) {
            return null;
        }
        int tokPtrStart = this.tokPtr;
        while (this.tokPtr < this.tokEnd && getChar(this.tokPtr) != ' ' && getChar(this.tokPtr) != '\t' && getChar(this.tokPtr) != '\r' && getChar(this.tokPtr) != '\n') {
            char c = getChar(this.tokPtr);
            if (c != '[' && c != ']' && (c != '/' || this.tokPtr == tokPtrStart)) {
                buf.append(c);
            } else if (c == '/') {
                break;
            }
            this.tokPtr++;
        }
        return buf.toString();
    }

    boolean cmpBytes(int pos, String s) {
        for (int i = 0; i < s.length(); i++) {
            try {
                if (getChar(pos + i) != s.charAt(i)) {
                    return false;
                }
            } catch (FoFiBoundsException e) {
                return false;
            }
        }
        return true;
    }

    void parseUnencrypted(byte[] buf, int bufLength) {
        int rndBytes = 4;
        int index = 4;
        boolean bDone = false;
        while (!bDone) {
            if (buf[index] != 37) {
                if (this.charStrings != null && buf[index] == 101 && buf[index + 1] == 110 && buf[index + 2] == 100) {
                    bDone = true;
                } else {
                    boolean bDoneWithLine = false;
                    while (true) {
                        int tokenLength = findTokenLength(buf, index, bufLength);
                        if (tokenLength <= 0 || bDoneWithLine || bDone) {
                            break;
                        }
                        if (buf[index] == 47) {
                            if (buf[index + 1] == 108 && buf[index + 2] == 101 && buf[index + 3] == 110 && buf[index + 4] == 73 && buf[index + 5] == 86) {
                                index = findNextTokenStart(buf, index + tokenLength + 1, bufLength);
                                tokenLength = findTokenLength(buf, index, bufLength);
                                if (tokenLength > 0) {
                                    int value = getIntTokenValue(buf, index, tokenLength);
                                    if (value == invalidInt || value < 0 || value > 4) {
                                        bDone = true;
                                    } else {
                                        rndBytes = value;
                                    }
                                }
                                bDoneWithLine = true;
                            } else if (buf[index + 1] == 83 && buf[index + 2] == 117 && buf[index + 3] == 98 && buf[index + 4] == 114 && buf[index + 5] == 115) {
                                index = findNextTokenStart(buf, index + tokenLength + 1, bufLength);
                                tokenLength = findTokenLength(buf, index, bufLength);
                                if (tokenLength > 0) {
                                    int numSubrs = getIntTokenValue(buf, index, tokenLength);
                                    if (numSubrs == invalidInt || numSubrs < 0) {
                                        bDone = true;
                                    } else {
                                        this.subrs = new byte[numSubrs][];
                                        index = findNextLineStart(buf, index, bufLength);
                                        boolean bInSubrs = true;
                                        for (int subrCount = 0; subrCount < numSubrs && bInSubrs; subrCount++) {
                                            tokenLength = findTokenLength(buf, index, bufLength);
                                            if (tokenLength == 3 && buf[index] == 100 && buf[index + 1] == 117 && buf[index + 2] == 112) {
                                                int index2 = findNextTokenStart(buf, index + 3, bufLength);
                                                int tokenLength2 = findTokenLength(buf, index2, bufLength);
                                                int subrIndex = getIntTokenValue(buf, index2, tokenLength2);
                                                index = findNextTokenStart(buf, index2 + tokenLength2, bufLength);
                                                tokenLength = findTokenLength(buf, index, bufLength);
                                                int numBinaryBytes = getIntTokenValue(buf, index, tokenLength);
                                                if (numBinaryBytes == invalidInt || numBinaryBytes < 0) {
                                                    bDone = true;
                                                } else {
                                                    int index3 = findNextTokenStart(buf, index + tokenLength, bufLength);
                                                    int index4 = index3 + findTokenLength(buf, index3, bufLength) + 1;
                                                    if (subrIndex < numSubrs) {
                                                        this.subrs[subrIndex] = UnencryptBuffer(buf, index4, numBinaryBytes, rndBytes);
                                                    }
                                                    index = findNextLineStart(buf, index4 + numBinaryBytes, bufLength);
                                                    if (index == bufLength) {
                                                        bInSubrs = false;
                                                        bDone = true;
                                                    }
                                                }
                                            } else {
                                                bInSubrs = false;
                                            }
                                        }
                                    }
                                }
                                bDoneWithLine = true;
                            } else if (buf[index + 1] == 67 && buf[index + 2] == 104 && buf[index + 3] == 97 && buf[index + 4] == 114 && buf[index + 5] == 83 && buf[index + 6] == 116 && buf[index + 7] == 114 && buf[index + 8] == 105 && buf[index + 9] == 110 && buf[index + 10] == 103 && buf[index + 11] == 115) {
                                index = findNextTokenStart(buf, index + tokenLength + 1, bufLength);
                                tokenLength = findTokenLength(buf, index, bufLength);
                                int numCharStrings = getIntTokenValue(buf, index, tokenLength);
                                if (numCharStrings != invalidInt && numCharStrings >= 0 && numCharStrings <= 1000) {
                                    this.charStrings = new byte[numCharStrings][];
                                    this.glyphNameTable = new String[numCharStrings];
                                    index = findNextLineStart(buf, index, bufLength);
                                    if (index == bufLength) {
                                        bDone = true;
                                    }
                                    for (int charStringCount = 0; charStringCount < numCharStrings && !bDone; charStringCount++) {
                                        if (buf[index] == 47) {
                                            int index5 = index + 1;
                                            int tokenLength3 = findTokenLength(buf, index5, bufLength);
                                            this.glyphNameTable[charStringCount] = makeString(buf, index5, tokenLength3);
                                            index = findNextTokenStart(buf, index5 + tokenLength3, bufLength);
                                            tokenLength = findTokenLength(buf, index, bufLength);
                                            int numBinaryBytes2 = getIntTokenValue(buf, index, tokenLength);
                                            if (numBinaryBytes2 == invalidInt || numBinaryBytes2 < 0) {
                                                bDone = true;
                                            } else {
                                                int index6 = findNextTokenStart(buf, index + tokenLength, bufLength);
                                                int index7 = index6 + findTokenLength(buf, index6, bufLength) + 1;
                                                this.charStrings[charStringCount] = UnencryptBuffer(buf, index7, numBinaryBytes2, rndBytes);
                                                index = findNextLineStart(buf, index7 + numBinaryBytes2, bufLength);
                                                if (index == bufLength) {
                                                    bDone = true;
                                                }
                                            }
                                        } else {
                                            bDone = true;
                                        }
                                    }
                                }
                                bDone = true;
                            } else {
                                bDoneWithLine = true;
                            }
                        }
                        if (!bDoneWithLine) {
                            index = findNextTokenStart(buf, index + tokenLength, bufLength);
                        }
                    }
                }
            }
            index = findNextLineStart(buf, index, bufLength);
            if (index == bufLength) {
                bDone = true;
            }
        }
    }

    int findNextLineStart(byte[] buf, int bufIndex, int bufLength) {
        int newLineIndex = bufIndex;
        while (newLineIndex < bufLength && buf[newLineIndex] != 13 && buf[newLineIndex] != 10) {
            newLineIndex++;
        }
        while (newLineIndex < bufLength && (buf[newLineIndex] == 13 || buf[newLineIndex] == 10)) {
            newLineIndex++;
        }
        return newLineIndex;
    }

    int findNextTokenStart(byte[] buf, int bufIndex, int bufLength) {
        int newIndex = bufIndex;
        while (newIndex < bufLength && (buf[newIndex] == 32 || buf[newIndex] == 9)) {
            newIndex++;
        }
        return newIndex;
    }

    int findTokenLength(byte[] buf, int bufIndex, int bufLength) {
        int newIndex = bufIndex;
        while (newIndex < bufLength && buf[newIndex] != 32 && buf[newIndex] != 9 && buf[newIndex] != 13 && buf[newIndex] != 10) {
            newIndex++;
        }
        return newIndex - bufIndex;
    }

    int getIntTokenValue(byte[] buf, int index, int tokenLength) {
        int value = 0;
        int maxIndex = index + tokenLength;
        while (index < maxIndex) {
            if (buf[index] < 48 || buf[index] > 57) {
                return invalidInt;
            }
            value = (value * 10) + (buf[index] - 48);
            index++;
        }
        return value;
    }

    byte[] UnencryptBuffer(byte[] buf, int bufIndex, int bufLength, int rndBytes) {
        if (bufLength > rndBytes) {
            byte[] unencryptedBuf = new byte[bufLength - rndBytes];
            int r = 4330;
            int output = -rndBytes;
            for (int j = 0; j < bufLength; j++) {
                int cipher = buf[bufIndex + j] & UnsignedBytes.MAX_VALUE;
                if (output >= 0) {
                    unencryptedBuf[output] = (byte) ((r >> 8) ^ cipher);
                }
                output++;
                r = ((cipher + r) * f26c1) + f27c2;
            }
            return unencryptedBuf;
        }
        return null;
    }

    private int getOp(byte[] buf, int bufIndex, int bufLength) throws FoFiBoundsException {
        int newIndex;
        int newIndex2 = bufIndex + 1;
        int b0 = buf[bufIndex] & UnsignedBytes.MAX_VALUE;
        Type1Op op = new Type1Op(null);
        op.isNum = true;
        if (b0 >= 32 && b0 <= 246) {
            op.num = b0 - 139;
            newIndex = newIndex2;
        } else if (b0 >= 247 && b0 <= 250) {
            newIndex = newIndex2 + 1;
            op.num = ((b0 - 247) << 8) + (buf[newIndex2] & UnsignedBytes.MAX_VALUE) + 108;
        } else if (b0 >= 251 && b0 <= 254) {
            newIndex = newIndex2 + 1;
            op.num = ((-((b0 - 251) << 8)) - (buf[newIndex2] & UnsignedBytes.MAX_VALUE)) - 108;
        } else if (b0 == 255) {
            int newIndex3 = newIndex2 + 1;
            int x = buf[newIndex2] & UnsignedBytes.MAX_VALUE;
            int newIndex4 = newIndex3 + 1;
            int x2 = (x << 8) | (buf[newIndex3] & UnsignedBytes.MAX_VALUE);
            int newIndex5 = newIndex4 + 1;
            op.num = (((x2 << 8) | (buf[newIndex4] & UnsignedBytes.MAX_VALUE)) << 8) | (buf[newIndex5] & UnsignedBytes.MAX_VALUE);
            newIndex = newIndex5 + 1;
        } else if (b0 == 12) {
            op.isNum = false;
            newIndex = newIndex2 + 1;
            op.f28op = (buf[newIndex2] & UnsignedBytes.MAX_VALUE) + 3072;
        } else {
            op.isNum = false;
            op.f28op = b0;
            newIndex = newIndex2;
        }
        if (this.nOps < 7) {
            Type1Op[] type1OpArr = this.ops;
            int i = this.nOps;
            this.nOps = i + 1;
            type1OpArr[i] = op;
        }
        return newIndex;
    }

    String makeString(byte[] buf, int bufIndex, int bufLength) {
        StringBuffer strBuf = new StringBuffer(bufLength);
        for (int i = 0; i < bufLength; i++) {
            strBuf.append((char) (buf[bufIndex + i] & UnsignedBytes.MAX_VALUE));
        }
        return strBuf.toString();
    }

    public void convertToPaths() {
        this.nGlyphs = this.charStrings.length;
        this.charToGlyphTable = new int[Math.max(256, this.nGlyphs)];
        this.glyphPaths = new Path[this.nGlyphs];
        this.glyphPathLoaded = new boolean[this.nGlyphs];
        for (int i = 0; i < this.nGlyphs; i++) {
            this.charToGlyphTable[i] = i;
        }
    }

    private Path cvtGlyphToPath(byte[] buf, int bufLength, byte[][] subrs, boolean top, boolean inSubr, Path pathA, int xOffset, int yOffset) {
        Path path;
        if (top) {
            path = new Path();
            this.nOps = 0;
            this.openPath = false;
            this.xLoc = 0;
            this.yLoc = 0;
            this.xLocStart = this.xLoc;
            this.yLocStart = this.yLoc;
            this.bInFlex = false;
        } else {
            path = pathA;
            if (!inSubr) {
                this.nOps = 0;
                this.openPath = false;
                this.xLoc = xOffset;
                this.yLoc = yOffset;
                this.xLocStart = this.xLoc;
                this.yLocStart = this.yLoc;
                this.bInFlex = false;
            }
        }
        int index = 0;
        while (index < bufLength) {
            try {
                index = getOp(buf, index, bufLength);
                if (!this.ops[this.nOps - 1].isNum) {
                    this.nOps--;
                    switch (this.ops[this.nOps].f28op) {
                        case 1:
                            this.nOps = 0;
                            break;
                        case 3:
                            this.nOps = 0;
                            break;
                        case 4:
                            if (this.openPath && !this.bInFlex) {
                                if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                    path.lineTo(this.xLocStart, this.yLocStart);
                                }
                                this.openPath = false;
                            }
                            this.yLoc += this.ops[0].num;
                            if (!this.bInFlex) {
                                this.xLocStart = this.xLoc;
                                this.yLocStart = this.yLoc;
                            }
                            this.nOps = 0;
                            break;
                        case 5:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            this.xLoc += this.ops[0].num;
                            this.yLoc += this.ops[1].num;
                            path.lineTo(this.xLoc, this.yLoc);
                            this.nOps = 0;
                            break;
                        case 6:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            int dx = this.ops[0].num;
                            if (dx != 0) {
                                this.xLoc += dx;
                                path.lineTo(this.xLoc, this.yLoc);
                            }
                            this.nOps = 0;
                            break;
                        case 7:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            int dy = this.ops[0].num;
                            if (dy != 0) {
                                this.yLoc += dy;
                                path.lineTo(this.xLoc, this.yLoc);
                            }
                            this.nOps = 0;
                            break;
                        case 8:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            this.xLoc += this.ops[0].num;
                            this.yLoc += this.ops[1].num;
                            int x1 = this.xLoc;
                            int y1 = this.yLoc;
                            this.xLoc += this.ops[2].num;
                            this.yLoc += this.ops[3].num;
                            int x2 = this.xLoc;
                            int y2 = this.yLoc;
                            this.xLoc += this.ops[4].num;
                            this.yLoc += this.ops[5].num;
                            path.cubicTo(x1, y1, x2, y2, this.xLoc, this.yLoc);
                            this.nOps = 0;
                            break;
                        case 9:
                            if (this.openPath) {
                                if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                    path.lineTo(this.xLocStart, this.yLocStart);
                                }
                                this.openPath = false;
                            }
                            this.nOps = 0;
                            break;
                        case 10:
                            if (this.nOps >= 1) {
                                int k = this.ops[this.nOps - 1].num;
                                this.nOps--;
                                cvtGlyphToPath(subrs[k], subrs[k].length, subrs, false, true, path, 0, 0);
                            }
                            break;
                        case 11:
                            break;
                        case 13:
                            this.xLoc += this.ops[0].num;
                            this.nOps = 0;
                            break;
                        case 14:
                            if (this.openPath) {
                                if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                    path.lineTo(this.xLocStart, this.yLocStart);
                                }
                                this.openPath = false;
                            }
                            this.nOps = 0;
                            break;
                        case PdfAnnot.WIDGET /* 21 */:
                            if (this.openPath && !this.bInFlex) {
                                if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                    path.lineTo(this.xLocStart, this.yLocStart);
                                }
                                this.openPath = false;
                            }
                            this.xLoc += this.ops[0].num;
                            this.yLoc += this.ops[1].num;
                            if (!this.bInFlex) {
                                this.xLocStart = this.xLoc;
                                this.yLocStart = this.yLoc;
                            }
                            this.nOps = 0;
                            break;
                        case 22:
                            if (this.openPath && !this.bInFlex) {
                                if (this.xLoc != this.xLocStart || this.yLoc != this.yLocStart) {
                                    path.lineTo(this.xLocStart, this.yLocStart);
                                }
                                this.openPath = false;
                            }
                            this.xLoc += this.ops[0].num;
                            if (!this.bInFlex) {
                                this.xLocStart = this.xLoc;
                                this.yLocStart = this.yLoc;
                            }
                            this.nOps = 0;
                            break;
                        case 30:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            this.yLoc += this.ops[0].num;
                            int x3 = this.xLoc;
                            int y3 = this.yLoc;
                            this.xLoc += this.ops[1].num;
                            this.yLoc += this.ops[2].num;
                            int x4 = this.xLoc;
                            int y4 = this.yLoc;
                            this.xLoc += this.ops[3].num;
                            path.cubicTo(x3, y3, x4, y4, this.xLoc, this.yLoc);
                            this.nOps = 0;
                            break;
                        case 31:
                            if (!this.openPath) {
                                path.moveTo(this.xLoc, this.yLoc);
                                this.openPath = true;
                            }
                            this.xLoc += this.ops[0].num;
                            int x5 = this.xLoc;
                            int y5 = this.yLoc;
                            this.xLoc += this.ops[1].num;
                            this.yLoc += this.ops[2].num;
                            int x6 = this.xLoc;
                            int y6 = this.yLoc;
                            this.yLoc += this.ops[3].num;
                            path.cubicTo(x5, y5, x6, y6, this.xLoc, this.yLoc);
                            this.nOps = 0;
                            break;
                        case 3072:
                            this.nOps = 0;
                            break;
                        case 3073:
                        case 3074:
                            this.nOps = 0;
                            break;
                        case 3078:
                            int bsb = this.xLoc;
                            int asb = this.ops[this.nOps - 5].num;
                            int adx = this.ops[this.nOps - 4].num;
                            int ady = this.ops[this.nOps - 3].num;
                            int bchar = this.ops[this.nOps - 2].num;
                            int achar = this.ops[this.nOps - 1].num;
                            int k2 = findCharStringIndex(bchar);
                            if (k2 > 0) {
                                cvtGlyphToPath(this.charStrings[k2], this.charStrings[k2].length, subrs, false, false, path, 0, 0);
                            }
                            int k3 = findCharStringIndex(achar);
                            if (k3 > 0) {
                                cvtGlyphToPath(this.charStrings[k3], this.charStrings[k3].length, subrs, false, false, path, (bsb + adx) - asb, ady);
                            }
                            this.nOps = 0;
                            break;
                        case 3079:
                            this.xLoc += this.ops[0].num;
                            this.yLoc += this.ops[1].num;
                            this.nOps = 0;
                            break;
                        case 3084:
                            int numerator = this.ops[0].num;
                            int denominator = this.ops[1].num;
                            if (denominator != 0) {
                                this.ops[0].num = numerator / denominator;
                            } else {
                                this.ops[0].num = 0;
                            }
                            this.nOps = 1;
                            break;
                        case 3088:
                            if (this.nOps >= 5 && this.ops[this.nOps - 1].num == 0) {
                                this.nOps--;
                                this.ops[this.nOps - 4].num = this.xLoc;
                                this.ops[this.nOps - 3].num = this.yLoc;
                                path.lineTo(this.xLoc, this.yLoc);
                                this.bInFlex = false;
                            } else if (this.nOps >= 2 && this.ops[this.nOps - 1].num < 3) {
                                this.nOps -= 2;
                                this.bInFlex = true;
                            } else {
                                this.nOps -= 2;
                            }
                            break;
                        case 3089:
                            this.nOps--;
                            break;
                        case 3105:
                            this.xLoc = this.ops[0].num;
                            this.yLoc = this.ops[1].num;
                            this.nOps = 0;
                            break;
                        default:
                            this.nOps = 0;
                            break;
                    }
                }
            } catch (FoFiBoundsException e) {
            }
        }
        if (top && path.isEmpty()) {
            return null;
        }
        return path;
    }

    public int findCharStringIndex(int index) {
        String name = FontEncodingTables.standardEncoding[index];
        if (name != null) {
            for (int i = 0; i < this.glyphNameTable.length; i++) {
                if (name.compareTo(this.glyphNameTable[i]) == 0) {
                    return i;
                }
            }
        }
        return -1;
    }
}
