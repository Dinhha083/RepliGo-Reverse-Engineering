package com.cerience.reader.pdf;

import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
class RunLengthStream extends FilterStream {
    private static final int bufSize = 256;
    private byte[] buf;
    private int bufEnd;
    private int bufPtr;
    private boolean eof;

    RunLengthStream(PDFStream strA) {
        super(strA);
        this.buf = new byte[256];
        this.bufEnd = 0;
        this.bufPtr = 0;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        this.bufEnd = 0;
        this.bufPtr = 0;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.bufPtr >= this.bufEnd && !fillBuf()) {
            return -1;
        }
        byte[] bArr = this.buf;
        int i = this.bufPtr;
        this.bufPtr = i + 1;
        return bArr[i] & UnsignedBytes.MAX_VALUE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.bufPtr < this.bufEnd || fillBuf()) {
            return this.buf[this.bufPtr] & UnsignedBytes.MAX_VALUE;
        }
        return -1;
    }

    private boolean fillBuf() {
        int n;
        if (this.eof) {
            return false;
        }
        int c = this.str.getChar();
        if (c == 128 || c == -1) {
            this.eof = true;
            return false;
        }
        if (c < 128) {
            n = c + 1;
            for (int i = 0; i < n; i++) {
                this.buf[i] = (byte) this.str.getChar();
            }
        } else {
            n = 257 - c;
            int c2 = this.str.getChar();
            for (int i2 = 0; i2 < n; i2++) {
                this.buf[i2] = (byte) c2;
            }
        }
        this.bufPtr = 0;
        this.bufEnd = n;
        return true;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel >= 2 && (s = this.str.getPSFilter(psLevel, indent)) != null) {
            return String.valueOf(s) + indent + "/RunLengthDecode filter\n";
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }
}
