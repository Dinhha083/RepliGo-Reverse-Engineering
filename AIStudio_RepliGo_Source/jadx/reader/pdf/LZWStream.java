package com.cerience.reader.pdf;

import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
class LZWStream extends FilterStream {
    private int early;
    private boolean eof;
    private boolean first;
    private int inputBits;
    private int inputBuf;
    private byte newChar;
    private int nextBits;
    private int nextCode;
    private StreamPredictor pred;
    private int prevCode;
    private byte[] seqBuf;
    private int seqIndex;
    private int seqLength;
    private LZWDecodeTab table;

    private static class LZWDecodeTab {
        int[] head;
        int[] length;
        byte[] tail;

        private LZWDecodeTab() {
            this.length = new int[FragmentTransaction.TRANSIT_FRAGMENT_OPEN];
            this.head = new int[FragmentTransaction.TRANSIT_FRAGMENT_OPEN];
            this.tail = new byte[FragmentTransaction.TRANSIT_FRAGMENT_OPEN];
        }

        /* synthetic */ LZWDecodeTab(LZWDecodeTab lZWDecodeTab) {
            this();
        }
    }

    LZWStream(PDFStream strA, int predictor, int columns, int colors, int bits, int earlyA) {
        super(strA);
        this.table = new LZWDecodeTab(null);
        this.seqBuf = new byte[FragmentTransaction.TRANSIT_FRAGMENT_OPEN];
        if (predictor != 1) {
            this.pred = new StreamPredictor(this, predictor, columns, colors, bits);
            if (!this.pred.isOk()) {
                this.pred = null;
            }
        } else {
            this.pred = null;
        }
        this.early = earlyA;
        this.eof = false;
        this.inputBits = 0;
        clearTable();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        this.eof = false;
        this.inputBits = 0;
        clearTable();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.pred != null) {
            return this.pred.getChar();
        }
        if (this.eof) {
            return -1;
        }
        if (this.seqIndex >= this.seqLength && !processNextCode()) {
            return -1;
        }
        byte[] bArr = this.seqBuf;
        int i = this.seqIndex;
        this.seqIndex = i + 1;
        return bArr[i] & UnsignedBytes.MAX_VALUE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.pred != null) {
            return this.pred.lookChar();
        }
        if (this.eof) {
            return -1;
        }
        if (this.seqIndex < this.seqLength || processNextCode()) {
            return this.seqBuf[this.seqIndex] & UnsignedBytes.MAX_VALUE;
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getRawChar() {
        if (this.eof) {
            return -1;
        }
        if (this.seqIndex >= this.seqLength && !processNextCode()) {
            return -1;
        }
        byte[] bArr = this.seqBuf;
        int i = this.seqIndex;
        this.seqIndex = i + 1;
        return bArr[i] & UnsignedBytes.MAX_VALUE;
    }

    private boolean processNextCode() {
        while (true) {
            int code = getCode();
            if (code == -1 || code == 257) {
                break;
            }
            if (code == 256) {
                clearTable();
            } else {
                if (this.nextCode >= 4097) {
                    PDFError.error(getPos(), "Bad LZW stream - expected clear-table code");
                    clearTable();
                }
                int nextLength = this.seqLength + 1;
                if (code < 256) {
                    this.seqBuf[0] = (byte) code;
                    this.seqLength = 1;
                } else if (code < this.nextCode) {
                    this.seqLength = this.table.length[code];
                    int j = code;
                    for (int i = this.seqLength - 1; i > 0; i--) {
                        this.seqBuf[i] = this.table.tail[j];
                        j = this.table.head[j];
                    }
                    this.seqBuf[0] = (byte) j;
                } else if (code == this.nextCode) {
                    this.seqBuf[this.seqLength] = this.newChar;
                    this.seqLength++;
                } else {
                    PDFError.error(getPos(), "Bad LZW stream - unexpected code");
                    this.eof = true;
                    return false;
                }
                this.newChar = this.seqBuf[0];
                if (this.first) {
                    this.first = false;
                } else {
                    this.table.length[this.nextCode] = nextLength;
                    this.table.head[this.nextCode] = this.prevCode;
                    this.table.tail[this.nextCode] = this.newChar;
                    this.nextCode++;
                    if (this.nextCode + this.early == 512) {
                        this.nextBits = 10;
                    } else if (this.nextCode + this.early == 1024) {
                        this.nextBits = 11;
                    } else if (this.nextCode + this.early == 2048) {
                        this.nextBits = 12;
                    }
                }
                this.prevCode = code;
                this.seqIndex = 0;
                return true;
            }
        }
        this.eof = true;
        return false;
    }

    private void clearTable() {
        this.nextCode = 258;
        this.nextBits = 9;
        this.seqLength = 0;
        this.seqIndex = 0;
        this.first = true;
    }

    private int getCode() {
        while (this.inputBits < this.nextBits) {
            int c = this.str.getChar();
            if (c == -1) {
                return -1;
            }
            this.inputBuf = (this.inputBuf << 8) | (c & MotionEventCompat.ACTION_MASK);
            this.inputBits += 8;
        }
        int code = (this.inputBuf >>> (this.inputBits - this.nextBits)) & ((1 << this.nextBits) - 1);
        this.inputBits -= this.nextBits;
        return code;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        if (psLevel < 2 || this.pred != null) {
            return null;
        }
        String s = this.str.getPSFilter(psLevel, indent);
        if (s == null) {
            return null;
        }
        String s2 = String.valueOf(s) + indent + "<< ";
        if (this.early == 0) {
            s2 = String.valueOf(s2) + "/EarlyChange 0 ";
        }
        return String.valueOf(s2) + ">> /LZWDecode filter\n";
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }
}
