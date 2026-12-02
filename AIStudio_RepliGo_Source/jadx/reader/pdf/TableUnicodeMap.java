package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.StringTokenizer;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class TableUnicodeMap extends UnicodeMap {
    private Vector<UnicodeMapExt> eMaps;
    private Vector<UnicodeMapRange> ranges;
    private boolean unicodeOut;

    static class UnicodeMapRange {
        int code;
        int end;
        int nBytes;
        int start;

        UnicodeMapRange(int startA, int endA, int codeA, int nBytesA) {
            this.start = startA;
            this.end = endA;
            this.code = codeA;
            this.nBytes = nBytesA;
        }
    }

    public static class UnicodeMapExt {
        byte[] code;

        /* JADX INFO: renamed from: u */
        int f157u;

        UnicodeMapExt(int uA, byte[] codeA) {
            this.f157u = uA;
            this.code = codeA;
        }
    }

    static TableUnicodeMap parse(String encodingNameA) {
        String tok3;
        RandomAccessFile f = GlobalParams.obj.getUnicodeMapFile(encodingNameA);
        if (f == null) {
            PDFError.error(-1, "Couldn't find unicodeMap file for the '" + encodingNameA + "' encoding");
            return null;
        }
        TableUnicodeMap map = new TableUnicodeMap(encodingNameA);
        int line = 1;
        while (true) {
            try {
                String buf = f.readLine();
                if (buf != null) {
                    StringTokenizer st = new StringTokenizer(buf, " \t\r\n");
                    if (st.countTokens() >= 2) {
                        String tok1 = st.nextToken();
                        String tok2 = st.nextToken();
                        if (st.hasMoreTokens()) {
                            tok3 = st.nextToken();
                        } else {
                            tok3 = tok2;
                            tok2 = tok1;
                        }
                        int nBytes = tok3.length() / 2;
                        if (nBytes <= 4) {
                            try {
                                int start = Integer.parseInt(tok1, 16);
                                int end = Integer.parseInt(tok2, 16);
                                int code = Integer.parseInt(tok3, 16);
                                map.ranges.add(new UnicodeMapRange(start, end, code, nBytes));
                            } catch (NumberFormatException e) {
                                PDFError.error(-1, "Bad line (" + line + ") in unicodeMap file for the '" + encodingNameA + "' encoding");
                            }
                        } else if (tok2 == tok1) {
                            byte[] codeArray = new byte[nBytes];
                            int start2 = Integer.parseInt(tok1, 16);
                            for (int i = 0; i < nBytes; i++) {
                                codeArray[i] = Byte.parseByte(tok3.substring(i * 2, (i * 2) + 2), 16);
                            }
                            map.eMaps.add(new UnicodeMapExt(start2, codeArray));
                        }
                    } else {
                        PDFError.error(-1, "Bad line (" + line + ") in unicodeMap file for the '" + encodingNameA + "' encoding");
                    }
                    line++;
                } else {
                    f.close();
                    return map;
                }
            } catch (IOException exc) {
                PDFError.error(-1, exc.getMessage());
                return null;
            }
            PDFError.error(-1, exc.getMessage());
            return null;
        }
    }

    TableUnicodeMap(String encodingNameA) {
        super(encodingNameA);
        this.unicodeOut = false;
        this.ranges = new Vector<>();
        this.eMaps = new Vector<>();
    }

    TableUnicodeMap(String encodingNameA, boolean unicodeOutA, UnicodeMapRange[] rangesA) {
        super(encodingNameA);
        this.unicodeOut = unicodeOutA;
        this.ranges = new Vector<>();
        for (UnicodeMapRange unicodeMapRange : rangesA) {
            this.ranges.add(unicodeMapRange);
        }
        this.eMaps = null;
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    boolean isUnicode() {
        return this.unicodeOut;
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    byte[] mapUnicode(int u) {
        int a = 0;
        int b = this.ranges.size();
        if (u >= this.ranges.elementAt(0).start) {
            while (b - a > 1) {
                int m = (a + b) / 2;
                if (u >= this.ranges.elementAt(m).start) {
                    a = m;
                } else if (u < this.ranges.elementAt(m).start) {
                    b = m;
                }
            }
            UnicodeMapRange range = this.ranges.elementAt(a);
            if (u <= range.end) {
                byte[] buf = new byte[range.nBytes];
                int code = range.code + (u - range.start);
                for (int i = range.nBytes - 1; i >= 0; i--) {
                    buf[i] = (byte) (code & MotionEventCompat.ACTION_MASK);
                    code >>= 8;
                }
                return buf;
            }
        }
        if (this.eMaps != null) {
            for (int i2 = 0; i2 < this.eMaps.size(); i2++) {
                UnicodeMapExt eMap = this.eMaps.elementAt(i2);
                if (eMap.f157u == u) {
                    byte[] buf2 = eMap.code;
                    return buf2;
                }
            }
        }
        byte[] buf3 = new byte[0];
        return buf3;
    }
}
