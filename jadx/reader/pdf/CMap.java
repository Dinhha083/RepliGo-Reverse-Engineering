package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class CMap {
    static final int CMAP_INC_RUN = 42;
    static final int CMAP_INC_RUN_END = 84;
    static final int CMAP_LITERAL_RUN = 85;
    static final int CMAP_LITERAL_RUN_END = 127;
    static final int CMAP_VECTOR = 0;
    static final int CMAP_ZERO_RUN = 1;
    static final int CMAP_ZERO_RUN_END = 41;
    private static final int TOKENMAXSIZE = 1024;
    private static final int[] specialChars;
    private byte[] buf;
    private int bufIndex;
    private int bufMaxIndex;
    private String cMapName;
    private String collection;
    Object vector;
    private int wMode;

    static {
        int[] iArr = new int[256];
        iArr[0] = 1;
        iArr[9] = 1;
        iArr[10] = 1;
        iArr[12] = 1;
        iArr[13] = 1;
        iArr[32] = 1;
        iArr[37] = 2;
        iArr[40] = 2;
        iArr[CMAP_ZERO_RUN_END] = 2;
        iArr[47] = 2;
        iArr[60] = 2;
        iArr[62] = 2;
        iArr[91] = 2;
        iArr[93] = 2;
        iArr[123] = 2;
        iArr[125] = 2;
        specialChars = iArr;
    }

    static class CIDMapping {
        int cid;
        int codeLength;

        CIDMapping(int codeLengthA, int cidA) {
            this.codeLength = codeLengthA;
            this.cid = cidA;
        }
    }

    static CMap parse(CMapCache cache, String collectionA, String cMapNameA) {
        CMap cmap = null;
        if (cMapNameA.equals("Identity") || cMapNameA.equals("Identity-H")) {
            return new CMap(collectionA, cMapNameA, 0);
        }
        if (cMapNameA.equals("Identity-V")) {
            return new CMap(collectionA, cMapNameA, 1);
        }
        char[][] cmapArray = null;
        if (collectionA.equals("Adobe-GB1")) {
            cmapArray = CmapToCidTableG1.getCmapToCidTable(cMapNameA);
        } else if (collectionA.equals("Adobe-CNS1")) {
            cmapArray = CmapToCidTableC1.getCmapToCidTable(cMapNameA);
        } else if (collectionA.equals("Adobe-Japan1")) {
            cmapArray = CmapToCidTableJ1.getCmapToCidTable(cMapNameA);
        } else if (collectionA.equals("Adobe-Korea1")) {
            cmapArray = CmapToCidTableK1.getCmapToCidTable(cMapNameA);
        }
        if (cmapArray != null) {
            cmap = new CMap(collectionA, cMapNameA, cmapArray);
        }
        return cmap;
    }

    static CMap parse(String collectionA, byte[] buf) {
        CMap cMap = new CMap(collectionA, null);
        cMap.parse2(buf);
        return cMap;
    }

    void parse2(byte[] bufA) {
        int tok2Len;
        int tok2Len2;
        int tok2Len3;
        int tok3Len;
        this.buf = bufA;
        this.bufIndex = 0;
        this.bufMaxIndex = this.buf.length;
        char[] tok1 = new char[1024];
        char[] tok2 = new char[1024];
        char[] tok3 = new char[1024];
        int tok1Len = getToken(tok1);
        while (true) {
            int tok2Len4 = getToken(tok2);
            if (tok2Len4 != 0) {
                if (areEqual(tok2, tok2Len4, "usecmap")) {
                    if (tok1[0] == '/') {
                        useCMap(null, new String(tok1, 1, tok1Len - 1));
                    }
                    tok1Len = getToken(tok1);
                } else if (areEqual(tok1, tok1Len, "/WMode")) {
                    this.wMode = parseInt16(tok2, 0, tok2Len4);
                    tok1Len = getToken(tok1);
                } else if (areEqual(tok2, tok2Len4, "begincodespacerange")) {
                    while (true) {
                        int tok1Len2 = getToken(tok1);
                        if (tok1Len2 == 0 || areEqual(tok1, tok1Len2, "endcodespacerange") || (tok2Len = getToken(tok2)) == 0 || areEqual(tok2, tok2Len, "endcodespacerange")) {
                            break;
                        }
                        if (tok1[0] == '<' && tok2[0] == '<' && tok1Len2 == tok2Len && tok1Len2 >= 4 && (tok1Len2 & 1) == 0) {
                            int start = parseInt16(tok1, 1, tok1Len2 - 1);
                            int end = parseInt16(tok2, 1, tok2Len - 1);
                            addCodeSpace(this.vector, start, end, (tok1Len2 - 2) / 2);
                        }
                    }
                    tok1Len = getToken(tok1);
                } else if (areEqual(tok2, tok2Len4, "begincidchar")) {
                    while (true) {
                        int tok1Len3 = getToken(tok1);
                        if (tok1Len3 == 0 || areEqual(tok1, tok1Len3, "endcidchar") || (tok2Len2 = getToken(tok2)) == 0 || areEqual(tok2, tok2Len2, "endcidchar")) {
                            break;
                        }
                        if (tok1[0] == '<' || tok1Len3 < 4 || (tok1Len3 & 1) != 0 || tok1[tok1Len3 - 1] != '>') {
                            int code = parseInt16(tok1, 1, tok1Len3 - 1);
                            addCIDs(code, code, (tok1Len3 - 2) / 2, parseInt(tok2, 0, tok2Len2));
                        }
                    }
                    tok1Len = getToken(tok1);
                } else if (areEqual(tok2, tok2Len4, "begincidrange")) {
                    while (true) {
                        int tok1Len4 = getToken(tok1);
                        if (tok1Len4 == 0 || areEqual(tok1, tok1Len4, "endcidrange") || (tok2Len3 = getToken(tok2)) == 0 || areEqual(tok2, tok2Len3, "endcidrange") || (tok3Len = getToken(tok3)) == 0 || areEqual(tok3, tok3Len, "endcidrange")) {
                            break;
                        }
                        if (tok1[0] == '<' && tok2[0] == '<' && tok1Len4 == tok2Len3 && tok1Len4 >= 4 && (tok1Len4 & 1) == 0) {
                            int start2 = parseInt16(tok1, 1, tok1Len4 - 1);
                            int end2 = parseInt16(tok2, 1, tok2Len3 - 1);
                            addCIDs(start2, end2, (tok1Len4 - 2) / 2, parseInt(tok3, 0, tok3Len));
                        }
                    }
                    tok1Len = getToken(tok1);
                } else {
                    tok1Len = tok2Len4;
                    System.arraycopy(tok2, 0, tok1, 0, tok2Len4);
                }
            } else {
                return;
            }
        }
    }

    private CMap(String collectionA, String cMapNameA) {
        this.collection = collectionA;
        this.cMapName = cMapNameA;
        this.wMode = 0;
        Object[] vec = new Object[256];
        this.vector = vec;
        Arrays.fill(vec, new Integer(0));
    }

    private CMap(String collectionA, String cMapNameA, char[][] cmapArray) {
        this.collection = collectionA;
        this.cMapName = cMapNameA;
        this.wMode = 0;
        Object[] vec = new Object[256];
        this.vector = vec;
        Arrays.fill(vec, new Integer(0));
        if (cMapNameA.endsWith("-V")) {
            this.wMode = 1;
        }
        for (char[] cArr : cmapArray) {
            parseCmapToCidTable(cArr, 1, vec);
        }
    }

    private CMap(String collectionA, String cMapNameA, int wModeA) {
        this.collection = collectionA;
        this.cMapName = cMapNameA;
        this.wMode = wModeA;
        this.vector = null;
    }

    private int parseCmapToCidTable(char[] cArr, int i, Object[] objArr) {
        Object[] objArr2;
        int i2;
        int i3;
        int i4;
        Integer num = new Integer(0);
        int i5 = 0;
        int i6 = i;
        while (i5 < 256) {
            int i7 = i6 + 1;
            char c = cArr[i6];
            if (c == 0) {
                if (objArr[i5] instanceof Object[]) {
                    objArr2 = (Object[]) objArr[i5];
                } else {
                    objArr2 = new Object[256];
                }
                int cmapToCidTable = parseCmapToCidTable(cArr, i7, objArr2);
                objArr[i5] = objArr2;
                i5++;
                i6 = cmapToCidTable;
            } else if (c >= 1 && c <= CMAP_ZERO_RUN_END) {
                if (c == 1) {
                    char c2 = cArr[i7];
                    i7++;
                    i4 = c2;
                } else {
                    i4 = c - 1;
                }
                int i8 = i5;
                for (int i9 = 0; i9 < i4; i9++) {
                    if (objArr[i8] == null) {
                        objArr[i8] = num;
                    }
                    i8++;
                }
                i5 = i8;
                i6 = i7;
            } else if (c >= CMAP_INC_RUN && c <= CMAP_INC_RUN_END) {
                if (c == CMAP_INC_RUN) {
                    char c3 = cArr[i7];
                    i7++;
                    i3 = c3;
                } else {
                    i3 = c - '*';
                }
                i6 = i7 + 1;
                int i10 = 0;
                int i11 = cArr[i7];
                while (i10 < i3) {
                    objArr[i5] = new Integer(i11);
                    i10++;
                    i11++;
                    i5++;
                }
            } else if (c < CMAP_LITERAL_RUN || c > 127) {
                i6 = i7;
            } else {
                if (c == CMAP_LITERAL_RUN) {
                    char c4 = cArr[i7];
                    i7++;
                    i2 = c4;
                } else {
                    i2 = c - 'U';
                }
                int i12 = 0;
                i6 = i7;
                while (i12 < i2) {
                    objArr[i5] = new Integer(cArr[i6]);
                    i12++;
                    i5++;
                    i6++;
                }
            }
        }
        return i6;
    }

    String getCollection() {
        return this.collection;
    }

    boolean match(String collectionA, String cMapNameA) {
        return this.collection.equals(collectionA) && this.cMapName.equals(cMapNameA);
    }

    private void useCMap(CMapCache cache, String useName) {
        CMap subCMap;
        if (cache != null) {
            subCMap = cache.getCMap(this.collection, useName);
        } else {
            subCMap = GlobalParams.obj.getCMap(this.collection, useName);
        }
        if (subCMap != null) {
            copyVector(this.vector, subCMap.vector);
        }
    }

    private void copyVector(Object dest, Object src) {
        for (int i = 0; i < 256; i++) {
            if (((Object[]) src)[i] instanceof Object[]) {
                if (!(((Object[]) dest)[i] instanceof Object[])) {
                    Object[] vec = new Object[256];
                    ((Object[]) dest)[i] = vec;
                    Arrays.fill(vec, new Integer(0));
                }
                copyVector(((Object[]) dest)[i], ((Object[]) src)[i]);
            } else if (!(((Object[]) dest)[i] instanceof Object[])) {
                ((Object[]) dest)[i] = ((Object[]) src)[i];
            }
        }
    }

    private void addCodeSpace(Object vec, int start, int end, int nBytes) {
        if (nBytes > 1) {
            int startByte = (start >> ((nBytes - 1) * 8)) & MotionEventCompat.ACTION_MASK;
            int endByte = (end >> ((nBytes - 1) * 8)) & MotionEventCompat.ACTION_MASK;
            int start2 = start & ((1 << ((nBytes - 1) * 8)) - 1);
            int end2 = end & ((1 << ((nBytes - 1) * 8)) - 1);
            for (int i = startByte; i <= endByte; i++) {
                if (!(((Object[]) vec)[i] instanceof Object[])) {
                    Object[] vec2 = new Object[256];
                    ((Object[]) vec)[i] = vec2;
                    Arrays.fill(vec2, new Integer(0));
                }
                addCodeSpace(((Object[]) vec)[i], start2, end2, nBytes - 1);
            }
        }
    }

    private void addCIDs(int start, int end, int nBytes, int firstCID) {
        Object[] vec = (Object[]) this.vector;
        for (int i = nBytes - 1; i >= 1; i--) {
            int b = (start >> (i * 8)) & MotionEventCompat.ACTION_MASK;
            if (vec[b] instanceof Object[]) {
                vec = (Object[]) vec[b];
            } else {
                return;
            }
        }
        int cid = firstCID;
        for (int b2 = start & MotionEventCompat.ACTION_MASK; b2 <= (end & MotionEventCompat.ACTION_MASK); b2++) {
            if (!(vec[b2] instanceof Object[])) {
                vec[b2] = new Integer(cid);
            }
            cid++;
        }
    }

    CIDMapping getCID(String s, int start) {
        Object vec = this.vector;
        if (vec == null) {
            if (s.length() - start < 2) {
                return new CIDMapping(s.length() - start, 0);
            }
            return new CIDMapping(2, ((s.charAt(start) & 255) << 8) + (s.charAt(start + 1) & 255));
        }
        int n = start;
        while (n < s.length()) {
            int n2 = n + 1;
            int i = s.charAt(n) & MotionEventCompat.ACTION_MASK;
            Object vec2 = ((Object[]) vec)[i];
            if (vec2 instanceof Integer) {
                return new CIDMapping(n2 - start, ((Integer) vec2).intValue());
            }
            vec = vec2;
            n = n2;
        }
        return new CIDMapping(s.length() - start, 0);
    }

    int getWMode() {
        return this.wMode;
    }

    static int parseInt(char[] cStr, int start, int end) {
        int val = 0;
        for (int i = start; i < end; i++) {
            char c = cStr[i];
            int val2 = val * 10;
            if (c >= '0' && c <= '9') {
                val = val2 + (c - '0');
            } else {
                return 0;
            }
        }
        return val;
    }

    static int parseInt16(char[] cStr, int start, int end) {
        int i;
        int val = 0;
        for (int i2 = start; i2 < end; i2++) {
            char c = cStr[i2];
            int val2 = val * 16;
            if (c >= '0' && c <= '9') {
                i = c - '0';
            } else if (c >= 'A' && c <= 'F') {
                i = (c - 'A') + 10;
            } else if (c >= 'a' && c <= 'f') {
                i = (c - 'a') + 10;
            } else {
                return 0;
            }
            val = val2 + i;
        }
        return val;
    }

    static boolean areEqual(char[] cStr, int cStrLen, String s) {
        if (s.length() != cStrLen) {
            return false;
        }
        for (int i = 0; i < cStrLen; i++) {
            char c = s.charAt(i);
            if (c != cStr[i]) {
                return false;
            }
        }
        return true;
    }

    int getToken(char[] token) {
        int tokenIndex = 0;
        boolean comment = false;
        while (this.bufIndex < this.bufMaxIndex) {
            int c = this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
            this.bufIndex++;
            if (comment) {
                if (c == 13 || c == 10) {
                    comment = false;
                }
            } else if (c == 37) {
                comment = true;
            } else if (specialChars[c] != 1) {
                if (0 < 1024) {
                    int tokenIndex2 = 0 + 1;
                    token[0] = (char) c;
                    tokenIndex = tokenIndex2;
                }
                if (c == 40) {
                    boolean backslash = false;
                    while (this.bufIndex < this.bufMaxIndex) {
                        int c2 = this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
                        this.bufIndex++;
                        if (tokenIndex < 1024) {
                            token[tokenIndex] = (char) c2;
                            tokenIndex++;
                        }
                        if (c2 != 92) {
                            if (!backslash && c2 == CMAP_ZERO_RUN_END) {
                                break;
                            }
                            backslash = false;
                        } else {
                            backslash = true;
                        }
                    }
                } else if (c == 60) {
                    while (this.bufIndex < this.bufMaxIndex) {
                        int c3 = this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
                        this.bufIndex++;
                        if (specialChars[c3] != 1 && tokenIndex < 1024) {
                            token[tokenIndex] = (char) c3;
                            tokenIndex++;
                        }
                        if (c3 == 62) {
                            break;
                        }
                    }
                } else if (c != 91 && c != 93) {
                    while (this.bufIndex < this.bufMaxIndex) {
                        int[] iArr = specialChars;
                        int c4 = this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
                        if (iArr[c4] != 0) {
                            break;
                        }
                        this.bufIndex++;
                        if (tokenIndex < 1024) {
                            token[tokenIndex] = (char) c4;
                            tokenIndex++;
                        }
                    }
                }
                return tokenIndex;
            }
        }
        return 0;
    }
}
