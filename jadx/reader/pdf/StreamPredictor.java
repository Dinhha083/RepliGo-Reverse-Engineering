package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class StreamPredictor {
    private int nBits;
    private int nComps;
    private int nVals;

    /* JADX INFO: renamed from: ok */
    private boolean f155ok;
    private int pixBytes;
    private int predIdx;
    private int[] predLine;
    private int predictor;
    private int rowBytes;
    private PDFStream str;
    private int width;

    StreamPredictor(PDFStream strA, int predictorA, int widthA, int nCompsA, int nBitsA) {
        this.str = strA;
        this.predictor = predictorA;
        this.width = widthA;
        this.nComps = nCompsA;
        this.nBits = nBitsA;
        this.f155ok = false;
        this.nVals = this.width * this.nComps;
        if (this.width > 0 && this.nComps > 0 && this.nBits > 0 && this.nComps < Integer.MAX_VALUE / this.nBits && this.width < (Integer.MAX_VALUE / this.nComps) / this.nBits && (this.nVals * this.nBits) + 7 >= 0) {
            this.pixBytes = ((this.nComps * this.nBits) + 7) >> 3;
            this.rowBytes = (((this.nVals * this.nBits) + 7) >> 3) + this.pixBytes;
            if (this.rowBytes > 0) {
                this.predLine = new int[this.rowBytes];
                this.predIdx = this.rowBytes;
                this.f155ok = true;
            }
        }
    }

    boolean isOk() {
        return this.f155ok;
    }

    int lookChar() {
        if (this.predIdx < this.rowBytes || getNextLine()) {
            return this.predLine[this.predIdx];
        }
        return -1;
    }

    int getChar() {
        if (this.predIdx >= this.rowBytes && !getNextLine()) {
            return -1;
        }
        int[] iArr = this.predLine;
        int i = this.predIdx;
        this.predIdx = i + 1;
        return iArr[i];
    }

    /* JADX WARN: Code duplicated, block: B:14:0x004c  */
    /* JADX WARN: Code duplicated, block: B:16:0x005a  */
    /* JADX WARN: Code duplicated, block: B:53:0x01c2 A[LOOP:2: B:17:0x006e->B:53:0x01c2, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:54:0x01e6  */
    /* JADX WARN: Code duplicated, block: B:56:0x01f4  */
    /* JADX WARN: Code duplicated, block: B:59:0x0202 A[LOOP:3: B:57:0x01f8->B:59:0x0202, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:60:0x022d  */
    /* JADX WARN: Code duplicated, block: B:64:0x0254  */
    /* JADX WARN: Code duplicated, block: B:65:0x0276  */
    /* JADX WARN: Code duplicated, block: B:69:0x0284  */
    /* JADX WARN: Code duplicated, block: B:71:0x028e  */
    /* JADX WARN: Code duplicated, block: B:74:0x02df  */
    /* JADX WARN: Code duplicated, block: B:91:0x02f6 A[SYNTHETIC] */
    private boolean getNextLine() {
        int curPred;
        int bitMask;
        int outBuf;
        int inBuf;
        int outBits;
        int inBits;
        int k;
        int j;
        int i;
        int kk;
        int i2;
        int inBuf2;
        int i3;
        int[] upLeftBuf = new int[65];
        if (this.predictor >= 10) {
            int curPred2 = this.str.getRawChar();
            if (curPred2 == -1) {
                return false;
            }
            curPred = curPred2 + 10;
        } else {
            curPred = this.predictor;
        }
        Arrays.fill(upLeftBuf, 0);
        for (int i4 = this.pixBytes; i4 < this.rowBytes; i4++) {
            for (int j2 = this.pixBytes; j2 > 0; j2--) {
                upLeftBuf[j2] = upLeftBuf[j2 - 1];
            }
            upLeftBuf[0] = this.predLine[i4];
            int c = this.str.getRawChar();
            if (c == -1) {
                if (i4 <= this.pixBytes) {
                    return false;
                }
                if (this.predictor == 2) {
                    if (this.nBits == 1) {
                        inBuf2 = this.predLine[this.pixBytes - 1];
                        for (i3 = this.pixBytes; i3 < this.rowBytes; i3 += 8) {
                            inBuf2 = (inBuf2 << 8) | this.predLine[i3];
                            int[] iArr = this.predLine;
                            iArr[i3] = iArr[i3] ^ (inBuf2 >>> this.nComps);
                        }
                    } else if (this.nBits == 8) {
                        for (i2 = this.pixBytes; i2 < this.rowBytes; i2++) {
                            this.predLine[i2] = (this.predLine[i2] + this.predLine[i2 - this.nComps]) & MotionEventCompat.ACTION_MASK;
                        }
                    } else {
                        Arrays.fill(upLeftBuf, 0);
                        bitMask = (1 << this.nBits) - 1;
                        outBuf = 0;
                        inBuf = 0;
                        outBits = 0;
                        inBits = 0;
                        k = this.pixBytes;
                        j = k;
                        for (i = 0; i < this.width; i++) {
                            for (kk = 0; kk < this.nComps; kk++) {
                                if (inBits < this.nBits) {
                                    inBuf = (inBuf << 8) | (this.predLine[j] & MotionEventCompat.ACTION_MASK);
                                    inBits += 8;
                                    j++;
                                }
                                upLeftBuf[kk] = (upLeftBuf[kk] + (inBuf >> (inBits - this.nBits))) & bitMask & MotionEventCompat.ACTION_MASK;
                                inBits -= this.nBits;
                                outBuf = (outBuf << this.nBits) | upLeftBuf[kk];
                                outBits += this.nBits;
                                if (outBits >= 8) {
                                    this.predLine[k] = (outBuf >> (outBits - 8)) & MotionEventCompat.ACTION_MASK;
                                    outBits -= 8;
                                    k++;
                                }
                            }
                        }
                        if (outBits > 0) {
                            int i5 = k + 1;
                            this.predLine[k] = ((outBuf << (8 - outBits)) + (((1 << (8 - outBits)) - 1) & inBuf)) & MotionEventCompat.ACTION_MASK;
                        }
                    }
                }
                this.predIdx = this.pixBytes;
                return true;
            }
            switch (curPred) {
                case 11:
                    this.predLine[i4] = (this.predLine[i4 - this.pixBytes] + c) & MotionEventCompat.ACTION_MASK;
                    break;
                case 12:
                    this.predLine[i4] = (this.predLine[i4] + c) & MotionEventCompat.ACTION_MASK;
                    break;
                case 13:
                    this.predLine[i4] = (((this.predLine[i4 - this.pixBytes] + this.predLine[i4]) >>> 1) + c) & MotionEventCompat.ACTION_MASK;
                    break;
                case 14:
                    int left = this.predLine[i4 - this.pixBytes];
                    int up = this.predLine[i4];
                    int upLeft = upLeftBuf[this.pixBytes];
                    int p = (left + up) - upLeft;
                    int pa = p - left;
                    if (pa < 0) {
                        pa = -pa;
                    }
                    int pb = p - up;
                    if (pb < 0) {
                        pb = -pb;
                    }
                    int pc = p - upLeft;
                    if (pc < 0) {
                        pc = -pc;
                    }
                    if (pa <= pb && pa <= pc) {
                        this.predLine[i4] = (left + c) & MotionEventCompat.ACTION_MASK;
                    } else if (pb <= pc) {
                        this.predLine[i4] = (up + c) & MotionEventCompat.ACTION_MASK;
                    } else {
                        this.predLine[i4] = (upLeft + c) & MotionEventCompat.ACTION_MASK;
                    }
                    break;
                default:
                    this.predLine[i4] = c;
                    break;
            }
        }
        if (this.predictor == 2) {
            if (this.nBits == 1) {
                inBuf2 = this.predLine[this.pixBytes - 1];
                while (i3 < this.rowBytes) {
                    inBuf2 = (inBuf2 << 8) | this.predLine[i3];
                    int[] iArr2 = this.predLine;
                    iArr2[i3] = iArr2[i3] ^ (inBuf2 >>> this.nComps);
                }
            } else if (this.nBits == 8) {
                while (i2 < this.rowBytes) {
                    this.predLine[i2] = (this.predLine[i2] + this.predLine[i2 - this.nComps]) & MotionEventCompat.ACTION_MASK;
                }
            } else {
                Arrays.fill(upLeftBuf, 0);
                bitMask = (1 << this.nBits) - 1;
                outBuf = 0;
                inBuf = 0;
                outBits = 0;
                inBits = 0;
                k = this.pixBytes;
                j = k;
                while (i < this.width) {
                    while (kk < this.nComps) {
                        if (inBits < this.nBits) {
                            inBuf = (inBuf << 8) | (this.predLine[j] & MotionEventCompat.ACTION_MASK);
                            inBits += 8;
                            j++;
                        }
                        upLeftBuf[kk] = (upLeftBuf[kk] + (inBuf >> (inBits - this.nBits))) & bitMask & MotionEventCompat.ACTION_MASK;
                        inBits -= this.nBits;
                        outBuf = (outBuf << this.nBits) | upLeftBuf[kk];
                        outBits += this.nBits;
                        if (outBits >= 8) {
                            this.predLine[k] = (outBuf >> (outBits - 8)) & MotionEventCompat.ACTION_MASK;
                            outBits -= 8;
                            k++;
                        }
                    }
                }
                if (outBits > 0) {
                    int i6 = k + 1;
                    this.predLine[k] = ((outBuf << (8 - outBits)) + (((1 << (8 - outBits)) - 1) & inBuf)) & MotionEventCompat.ACTION_MASK;
                }
            }
        }
        this.predIdx = this.pixBytes;
        return true;
    }

    int getPredictorValue() {
        return this.predictor;
    }

    int getBits() {
        return this.nBits;
    }

    int[] getPredLine() {
        return this.predLine;
    }
}
