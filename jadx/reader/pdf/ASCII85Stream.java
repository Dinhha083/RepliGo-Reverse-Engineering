package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;

/* JADX INFO: loaded from: classes.dex */
class ASCII85Stream extends FilterStream {
    private boolean eof;
    private int[] inBuf;
    private int[] outBuf;
    private int outBufLen;
    private int outBufPtr;

    ASCII85Stream(PDFStream strA) {
        super(strA);
        this.inBuf = new int[5];
        this.outBuf = new int[4];
        this.outBufPtr = 0;
        this.outBufLen = 0;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        this.outBufPtr = 0;
        this.outBufLen = 0;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int c = lookChar();
        this.outBufPtr++;
        return c;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.outBufPtr >= this.outBufLen) {
            if (this.eof) {
                return -1;
            }
            this.outBufPtr = 0;
            do {
                this.inBuf[0] = this.str.getChar();
            } while (Lexer.isSpace(this.inBuf[0]));
            if (this.inBuf[0] == 126 || this.inBuf[0] == -1) {
                this.eof = true;
                this.outBufLen = 0;
                return -1;
            }
            if (this.inBuf[0] == 122) {
                int[] iArr = this.outBuf;
                int[] iArr2 = this.outBuf;
                int[] iArr3 = this.outBuf;
                this.outBuf[3] = 0;
                iArr3[2] = 0;
                iArr2[1] = 0;
                iArr[0] = 0;
                this.outBufLen = 4;
            } else {
                int k = 1;
                while (k < 5) {
                    do {
                        this.inBuf[k] = this.str.getChar();
                    } while (Lexer.isSpace(this.inBuf[k]));
                    if (this.inBuf[k] == 126 || this.inBuf[k] == -1) {
                        break;
                    }
                    k++;
                }
                this.outBufLen = k - 1;
                if (k < 5 && (this.inBuf[k] == 126 || this.inBuf[k] == -1)) {
                    for (int k2 = k + 1; k2 < 5; k2++) {
                        this.inBuf[k2] = 33;
                    }
                    this.eof = true;
                }
                int t = 0;
                for (int k3 = 0; k3 < 5; k3++) {
                    t = (t * 85) + (this.inBuf[k3] - 33);
                }
                for (int k4 = 3; k4 >= 0; k4--) {
                    this.outBuf[k4] = t & MotionEventCompat.ACTION_MASK;
                    t >>>= 8;
                }
            }
        }
        return this.outBuf[this.outBufPtr];
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel >= 2 && (s = this.str.getPSFilter(psLevel, indent)) != null) {
            return String.valueOf(s) + indent + "/ASCII85Decode filter\n";
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(false);
    }
}
