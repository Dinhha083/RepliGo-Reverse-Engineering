package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Arrays;
import java.util.StringTokenizer;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class CharCodeToUnicode {
    private static final int TOKENMAXSIZE = 1024;
    private static final int maxUnicodeString = 8;
    private static final int[] specialChars;
    private byte[] buf;
    private int bufIndex;
    private int bufMaxIndex;
    private int[] map;
    private PDFRef ref;
    private Vector<CharCodeToUnicodeString> sMap;
    private String tag;

    public static class CharCodeToUnicodeString {

        /* JADX INFO: renamed from: c */
        int f36c;
        int len;

        /* JADX INFO: renamed from: u */
        int[] f37u = new int[8];
    }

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
        iArr[41] = 2;
        iArr[47] = 2;
        iArr[60] = 2;
        iArr[62] = 2;
        iArr[91] = 2;
        iArr[93] = 2;
        iArr[123] = 2;
        iArr[125] = 2;
        specialChars = iArr;
    }

    static CharCodeToUnicode parseCIDToUnicode(String fileName, String collection) {
        try {
            RandomAccessFile f = new RandomAccessFile(fileName, "r");
            int[] map1 = new int[32768];
            int mapLen = 0;
            while (true) {
                try {
                    String buf = f.readLine();
                    if (buf != null) {
                        if (mapLen == map1.length) {
                            int[] map2 = new int[map1.length * 2];
                            System.arraycopy(map1, 0, map2, 0, map1.length);
                            map1 = map2;
                        }
                        try {
                            map1[mapLen] = parseInt16(buf.toCharArray(), 0, buf.length());
                        } catch (NumberFormatException e) {
                            PDFError.error(-1, "Bad line (" + (mapLen + 1) + ") in cidToUnicode file '" + fileName + "'");
                            map1[mapLen] = 0;
                        }
                        mapLen++;
                    } else {
                        f.close();
                        int[] map3 = new int[mapLen];
                        System.arraycopy(map1, 0, map3, 0, mapLen);
                        return new CharCodeToUnicode(collection, map3, null);
                    }
                } catch (IOException exc) {
                    PDFError.error(-1, exc.getMessage());
                    return null;
                }
                PDFError.error(-1, exc.getMessage());
                return null;
            }
        } catch (FileNotFoundException e2) {
            PDFError.error(-1, "Couldn't open cidToUnicode file '" + fileName + "'");
            return null;
        }
    }

    static CharCodeToUnicode parseUnicodeToUnicode(String fileName) {
        int[] uBuf = new int[8];
        try {
            RandomAccessFile f = new RandomAccessFile(fileName, "r");
            int[] map1 = new int[4096];
            Arrays.fill(map1, 0);
            int len = 0;
            Vector<CharCodeToUnicodeString> sMapA = new Vector<>();
            int line = 0;
            while (true) {
                try {
                    String buf = f.readLine();
                    if (buf != null) {
                        line++;
                        StringTokenizer tokBuf = new StringTokenizer(buf, " \t\r\n");
                        if (!tokBuf.hasMoreTokens()) {
                            PDFError.error(-1, "Bad line (" + line + ") in unicodeToUnicode file '" + fileName + "'");
                        } else {
                            try {
                                String nextTok = tokBuf.nextToken();
                                int u0 = parseInt16(nextTok.toCharArray(), 0, nextTok.length());
                                int n = 0;
                                while (n < 8 && tokBuf.hasMoreTokens()) {
                                    String nextTok2 = tokBuf.nextToken();
                                    uBuf[n] = parseInt16(nextTok2.toCharArray(), 0, nextTok2.length());
                                    n++;
                                }
                                if (n < 1) {
                                    PDFError.error(-1, "Bad line (" + line + ") in unicodeToUnicode file '" + fileName + "'");
                                } else {
                                    if (u0 >= map1.length) {
                                        int newSize = map1.length;
                                        while (u0 >= newSize) {
                                            newSize *= 2;
                                        }
                                        int[] map2 = new int[newSize];
                                        System.arraycopy(map1, 0, map2, 0, map1.length);
                                        Arrays.fill(map2, map1.length, map2.length, 0);
                                        map1 = map2;
                                    }
                                    if (n == 1) {
                                        map1[u0] = uBuf[0];
                                    } else {
                                        map1[u0] = 0;
                                        CharCodeToUnicodeString ctus = new CharCodeToUnicodeString();
                                        ctus.f36c = u0;
                                        for (int i = 0; i < n; i++) {
                                            ctus.f37u[i] = uBuf[i];
                                        }
                                        ctus.len = n;
                                        sMapA.add(ctus);
                                    }
                                    if (u0 >= len) {
                                        len = u0 + 1;
                                    }
                                }
                            } catch (NumberFormatException e) {
                                PDFError.error(-1, "Bad line (" + line + ") in unicodeToUnicode file '" + fileName + "'");
                            }
                        }
                    } else {
                        f.close();
                        return new CharCodeToUnicode(fileName, map1, sMapA);
                    }
                } catch (IOException exc) {
                    PDFError.error(-1, exc.getMessage());
                    return null;
                }
                PDFError.error(-1, exc.getMessage());
                return null;
            }
        } catch (FileNotFoundException e2) {
            PDFError.error(-1, "Couldn't open unicodeToUnicode file '" + fileName + "'");
            return null;
        }
    }

    static CharCodeToUnicode make8BitToUnicode(int[] toUnicode) {
        return new CharCodeToUnicode(null, toUnicode, null);
    }

    static CharCodeToUnicode parseCMap(PDFRef ref, byte[] buf, int nBits) {
        CharCodeToUnicode ctu = new CharCodeToUnicode(null, ref);
        ctu.parseCMap1(buf, nBits);
        return ctu;
    }

    void mergeCMap(byte[] buf, int nBits) {
        parseCMap1(buf, nBits);
    }

    private void parseCMap1(byte[] bufA, int nBits) {
        int i;
        int c;
        int i2;
        int tok3Len;
        int nDigits = nBits / 4;
        this.buf = bufA;
        this.bufIndex = 0;
        this.bufMaxIndex = this.buf.length;
        char[] tok1 = new char[1024];
        char[] tok2 = new char[1024];
        char[] tok3 = new char[1024];
        int tok1Len = getToken(tok1);
        while (true) {
            int tok2Len = getToken(tok2);
            if (tok2Len != 0) {
                if (areEqual(tok2, tok2Len, "usecmap")) {
                    CharCodeToUnicode ctuToUse = null;
                    if (tok1Len >= 13 && areEqual(tok1, 10, "/Adobe-GB1")) {
                        ctuToUse = CidToUnicodeTableK1.getCidToUnicodeTable("Adobe-GB1");
                    } else if (tok1Len >= 11 && areEqual(tok1, 11, "/Adobe-CNS1")) {
                        ctuToUse = CidToUnicodeTableK1.getCidToUnicodeTable("Adobe-CNS1");
                    } else if (tok1Len >= 13 && areEqual(tok1, 13, "/Adobe-Japan1")) {
                        ctuToUse = CidToUnicodeTableK1.getCidToUnicodeTable("Adobe-Japan1");
                    } else if (tok1Len >= 13 && areEqual(tok1, 13, "/Adobe-Korea1")) {
                        ctuToUse = CidToUnicodeTableK1.getCidToUnicodeTable("Adobe-Korea1");
                    }
                    if (ctuToUse != null) {
                        this.map = ctuToUse.map;
                    }
                } else if (areEqual(tok2, tok2Len, "beginbfchar")) {
                    while (true) {
                        int code1 = -1;
                        if (this.bufIndex < this.bufMaxIndex - 8) {
                            boolean comment = false;
                            while (true) {
                                if (this.bufIndex >= this.bufMaxIndex) {
                                    c = 32;
                                    break;
                                }
                                c = this.buf[this.bufIndex] & MotionEventCompat.ACTION_MASK;
                                if (comment) {
                                    this.bufIndex++;
                                    if (c == 13 || c == 10) {
                                        comment = false;
                                    }
                                } else if (c == 37) {
                                    this.bufIndex++;
                                    comment = true;
                                } else if (specialChars[c] != 1) {
                                    break;
                                } else {
                                    this.bufIndex++;
                                }
                            }
                            if (c == 60 && this.buf[this.bufIndex + nDigits + 1] == 62) {
                                code1 = 0;
                                int end = nDigits + 1;
                                for (int j = 1; j < end; j++) {
                                    int ch = this.buf[this.bufIndex + j];
                                    int code2 = code1 * 16;
                                    if (ch >= 48 && ch <= 57) {
                                        i2 = ch - 48;
                                    } else if (ch < 65 || ch > 70) {
                                        if (ch >= 97 && ch <= 102) {
                                            i2 = (ch - 97) + 10;
                                        } else {
                                            code1 = -1;
                                            break;
                                        }
                                    } else {
                                        i2 = (ch - 65) + 10;
                                    }
                                    code1 = code2 + i2;
                                }
                                if (code1 != -1) {
                                    this.bufIndex += nDigits + 2;
                                }
                            }
                        }
                        if (code1 == -1) {
                            int tok1Len2 = getToken(tok1);
                            if (tok1Len2 == 0 || areEqual(tok1, tok1Len2, "endbfchar")) {
                                break;
                            }
                            if (tok1Len2 != nDigits + 2 || tok1[0] != '<' || tok1[tok1Len2 - 1] != '>') {
                                PDFError.error(-1, "Illegal entry in bfchar block in ToUnicode CMap");
                            } else {
                                try {
                                    code1 = parseInt16(tok1, 1, tok1Len2 - 1);
                                } catch (NumberFormatException e) {
                                    PDFError.error(-1, "Illegal entry in bfchar block in ToUnicode CMap");
                                }
                            }
                        }
                        int code3 = -1;
                        if (this.bufIndex < this.bufMaxIndex - 8) {
                            int c2 = this.buf[this.bufIndex] & MotionEventCompat.ACTION_MASK;
                            if (specialChars[c2] == 1) {
                                this.bufIndex++;
                                c2 = this.buf[this.bufIndex] & MotionEventCompat.ACTION_MASK;
                                if (specialChars[c2] == 1) {
                                    this.bufIndex++;
                                    c2 = this.buf[this.bufIndex] & MotionEventCompat.ACTION_MASK;
                                }
                            }
                            if (c2 == 60 && this.buf[this.bufIndex + 5] == 62) {
                                code3 = 0;
                                for (int j2 = 1; j2 < 5; j2++) {
                                    int ch2 = this.buf[this.bufIndex + j2];
                                    int code4 = code3 * 16;
                                    if (ch2 >= 48 && ch2 <= 57) {
                                        i = ch2 - 48;
                                    } else if (ch2 < 65 || ch2 > 70) {
                                        if (ch2 >= 97 && ch2 <= 102) {
                                            i = (ch2 - 97) + 10;
                                        } else {
                                            code3 = -1;
                                            break;
                                        }
                                    } else {
                                        i = (ch2 - 65) + 10;
                                    }
                                    code3 = code4 + i;
                                }
                                if (code3 != -1) {
                                    addMapping(code1, code3);
                                    this.bufIndex += 6;
                                }
                            }
                        }
                        if (code3 != -1) {
                            continue;
                        } else {
                            int tok2Len2 = getToken(tok2);
                            if (tok2Len2 == 0 || areEqual(tok2, tok2Len2, "endbfchar")) {
                                PDFError.error(-1, "Illegal entry in bfchar block in ToUnicode CMap");
                                break;
                            } else if (tok2[0] != '<' || tok2[tok2Len2 - 1] != '>') {
                                PDFError.error(-1, "Illegal entry in bfchar block in ToUnicode CMap");
                            } else {
                                addMapping(code1, tok2, 1, tok2Len2 - 1, 0);
                            }
                        }
                    }
                    tok1Len = getToken(tok1);
                } else if (areEqual(tok2, tok2Len, "beginbfrange")) {
                    while (true) {
                        int tok1Len3 = getToken(tok1);
                        if (tok1Len3 == 0 || areEqual(tok1, tok1Len3, "endbfrange")) {
                            break;
                        }
                        int tok2Len3 = getToken(tok2);
                        if (tok2Len3 == 0 || areEqual(tok2, tok2Len3, "endbfrange") || (tok3Len = getToken(tok3)) == 0 || areEqual(tok3, tok3Len, "endbfrange")) {
                            PDFError.error(-1, "Illegal entry in bfrange block in ToUnicode CMap");
                            break;
                        }
                        if (tok1Len3 != nDigits + 2 || tok1[0] != '<' || tok1[tok1Len3 - 1] != '>' || tok2Len3 != nDigits + 2 || tok2[0] != '<' || tok2[tok2Len3 - 1] != '>') {
                            PDFError.error(-1, "Illegal entry in bfrange block in ToUnicode CMap");
                        } else {
                            try {
                                int code5 = parseInt16(tok1, 1, tok1Len3 - 1);
                                int code6 = parseInt16(tok2, 1, tok2Len3 - 1);
                                if (tok3Len == 1 && tok3[0] == '[') {
                                    int i3 = 0;
                                    while (true) {
                                        int i4 = i3;
                                        int tok1Len4 = getToken(tok1);
                                        if (tok1Len4 == 0 || code5 + i4 > code6 || (tok1Len4 == 1 && tok1[0] == ']')) {
                                            break;
                                        }
                                        if (tok1[0] == '<' && tok1[tok1Len4 - 1] == '>') {
                                            addMapping(code5 + i4, tok1, 1, tok1Len4 - 1, 0);
                                        } else {
                                            PDFError.error(-1, "Illegal entry in bfrange block in ToUnicode CMap");
                                        }
                                        i3 = i4 + 1;
                                    }
                                } else if (tok3[0] == '<' && tok3[tok3Len - 1] == '>') {
                                    if (tok3Len - 2 <= 4) {
                                        addContMapping(code5, code6, tok3, 1, tok3Len - 1);
                                    } else {
                                        int i5 = 0;
                                        while (code5 <= code6) {
                                            addMapping(code5, tok3, 1, tok3Len - 1, i5);
                                            code5++;
                                            i5++;
                                        }
                                    }
                                } else {
                                    PDFError.error(-1, "Illegal entry in bfrange block in ToUnicode CMap");
                                }
                            } catch (NumberFormatException e2) {
                                PDFError.error(-1, "Illegal entry in bfrange block in ToUnicode CMap");
                            }
                        }
                    }
                    tok1Len = getToken(tok1);
                } else {
                    tok1Len = tok2Len;
                    System.arraycopy(tok2, 0, tok1, 0, tok2Len);
                }
            } else {
                return;
            }
        }
    }

    void addMapping(int code, char[] uStr, int start, int end, int offset) {
        if (code >= this.map.length) {
            int newLength = this.map.length * 2;
            while (newLength <= code) {
                newLength *= 2;
            }
            int[] newMap = new int[newLength];
            System.arraycopy(this.map, 0, newMap, 0, this.map.length);
            for (int i = this.map.length; i < newMap.length; i++) {
                newMap[i] = 0;
            }
            this.map = newMap;
        }
        if (end - start <= 4) {
            try {
                this.map[code] = parseInt16(uStr, start, end) + offset;
                return;
            } catch (NumberFormatException e) {
                PDFError.error(-1, "Illegal entry in ToUnicode CMap");
                return;
            }
        }
        this.map[code] = 0;
        CharCodeToUnicodeString ctus = new CharCodeToUnicodeString();
        ctus.f36c = code;
        ctus.len = Math.min((end - start) / 4, 8);
        for (int j = 0; j < ctus.len && j < 8; j++) {
            try {
                ctus.f37u[j] = parseInt16(uStr, (j * 4) + start, (j * 4) + start + 4);
            } catch (NumberFormatException e2) {
                PDFError.error(-1, "Illegal entry in ToUnicode CMap");
            }
        }
        int[] iArr = ctus.f37u;
        int i2 = ctus.len - 1;
        iArr[i2] = iArr[i2] + offset;
        if (this.sMap == null) {
            this.sMap = new Vector<>();
        }
        this.sMap.add(ctus);
    }

    void addMapping(int code1, int code2) {
        if (code1 >= this.map.length) {
            int newLength = this.map.length * 2;
            while (newLength <= code1) {
                newLength *= 2;
            }
            int[] newMap = new int[newLength];
            System.arraycopy(this.map, 0, newMap, 0, this.map.length);
            for (int i = this.map.length; i < newMap.length; i++) {
                newMap[i] = 0;
            }
            this.map = newMap;
        }
        this.map[code1] = code2;
    }

    void addContMapping(int startCode, int endCode, char[] uStr, int start, int end) {
        int newLength;
        int code = 0;
        try {
            code = parseInt16(uStr, start, end);
        } catch (NumberFormatException e) {
            PDFError.error(-1, "Illegal entry in ToUnicode CMap");
        }
        if (endCode > this.map.length - 1) {
            if (endCode - startCode > 256) {
                newLength = endCode + 1;
            } else {
                int newLength2 = this.map.length * 2;
                while (newLength2 < endCode + 1) {
                    newLength2 *= 2;
                }
                newLength = Math.min(newLength2, 65536);
            }
            int[] newMap = new int[newLength];
            System.arraycopy(this.map, 0, newMap, 0, this.map.length);
            for (int i = this.map.length; i < newMap.length; i++) {
                newMap[i] = 0;
            }
            this.map = newMap;
        }
        int j = 0;
        int i2 = startCode;
        while (i2 <= endCode) {
            this.map[i2] = code + j;
            i2++;
            j++;
        }
    }

    CharCodeToUnicode(String tagA, PDFRef refA) {
        this.tag = tagA;
        this.ref = refA;
        this.map = new int[256];
        this.sMap = new Vector<>();
    }

    CharCodeToUnicode(String tagA, int[] mapA, Vector<CharCodeToUnicodeString> sMapA) {
        this.tag = tagA;
        this.map = mapA;
        this.sMap = sMapA;
    }

    boolean match(String tagA, PDFRef refA) {
        if ((!(tagA != null) || !(this.tag != null)) || !this.tag.equals(tagA)) {
            return (this.ref == null || refA == null || !this.ref.equals(refA)) ? false : true;
        }
        return true;
    }

    void setMapping(int c, int[] u, int len) {
        if (len == 1) {
            this.map[c] = u[0];
            return;
        }
        this.map[c] = 0;
        if (this.sMap != null) {
            for (int i = 0; i < this.sMap.size(); i++) {
                CharCodeToUnicodeString ctus = this.sMap.elementAt(i);
                if (ctus.f36c == c) {
                    ctus.len = len;
                    for (int j = 0; j < len && j < 8; j++) {
                        ctus.f37u[j] = u[j];
                    }
                    return;
                }
            }
        }
        CharCodeToUnicodeString ctus2 = new CharCodeToUnicodeString();
        ctus2.f36c = c;
        ctus2.len = len;
        for (int i2 = 0; i2 < len && i2 < 8; i2++) {
            ctus2.f37u[i2] = u[i2];
        }
        if (this.sMap == null) {
            this.sMap = new Vector<>();
        }
        this.sMap.add(ctus2);
    }

    int mapToUnicode(int c, int[] u) {
        if (c >= this.map.length) {
            return 0;
        }
        if (this.map[c] != 0) {
            u[0] = this.map[c];
            return 1;
        }
        if (this.sMap == null) {
            return 0;
        }
        for (int i = 0; i < this.sMap.size(); i++) {
            CharCodeToUnicodeString ctus = this.sMap.elementAt(i);
            if (ctus.f36c == c) {
                int j = 0;
                while (j < ctus.len && j < u.length) {
                    u[j] = ctus.f37u[j];
                    j++;
                }
                return j;
            }
        }
        return 0;
    }

    int getLength() {
        return this.map.length;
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
                            if (!backslash && c2 == 41) {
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

    public int mapToCharCode(int c) {
        if (c >= 255) {
            for (int i = 0; i < this.map.length; i++) {
                if (this.map[i] == c) {
                    return i;
                }
            }
            return 0;
        }
        return c;
    }
}
