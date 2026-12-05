package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxShadingBitBuf {
    private int bitBuf;
    private int nBits;
    private PDFStream str;

    GfxShadingBitBuf(PDFStream strA) {
        this.str = strA;
        this.str.reset();
        this.bitBuf = 0;
        this.nBits = 0;
    }

    void close() {
        this.str.close();
    }

    Long getBits(int n) {
        long x;
        if (this.nBits >= n) {
            x = (this.bitBuf >> (this.nBits - n)) & ((1 << n) - 1);
            this.nBits -= n;
        } else {
            x = 0;
            if (this.nBits > 0) {
                x = this.bitBuf & ((1 << this.nBits) - 1);
                n -= this.nBits;
                this.nBits = 0;
            }
            while (n > 0) {
                int i = this.str.getChar();
                this.bitBuf = i;
                if (i == -1) {
                    this.nBits = 0;
                    return null;
                }
                if (n >= 8) {
                    x = (x << 8) | ((long) this.bitBuf);
                    n -= 8;
                } else {
                    x = (x << n) | ((long) (this.bitBuf >> (8 - n)));
                    this.nBits = 8 - n;
                    n = 0;
                }
            }
        }
        return new Long(4294967295L & x);
    }

    void flushBits() {
        this.bitBuf = 0;
        this.nBits = 0;
    }
}
