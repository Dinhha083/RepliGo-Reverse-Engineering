package com.cerience.reader.pdf;

import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class JArithmeticDecoderStats {
    private int contextSize;
    byte[] iCxTab;
    byte[] mpsCxTab;

    JArithmeticDecoderStats(int contextSizeA) {
        this.contextSize = contextSizeA;
        this.iCxTab = new byte[this.contextSize];
        this.mpsCxTab = new byte[this.contextSize];
        reset();
    }

    JArithmeticDecoderStats copy() {
        JArithmeticDecoderStats stats = new JArithmeticDecoderStats(this.contextSize);
        System.arraycopy(this.iCxTab, 0, stats.iCxTab, 0, this.contextSize);
        System.arraycopy(this.mpsCxTab, 0, stats.mpsCxTab, 0, this.contextSize);
        return stats;
    }

    void reset() {
        Arrays.fill(this.iCxTab, (byte) 0);
        Arrays.fill(this.mpsCxTab, (byte) 0);
    }

    int getContextSize() {
        return this.contextSize;
    }

    void copyFrom(JArithmeticDecoderStats stats) {
        System.arraycopy(stats.iCxTab, 0, this.iCxTab, 0, this.contextSize);
        System.arraycopy(stats.mpsCxTab, 0, this.mpsCxTab, 0, this.contextSize);
    }

    void setEntry(int cx, int i, int mps) {
        this.iCxTab[cx] = (byte) i;
        this.mpsCxTab[cx] = (byte) mps;
    }
}
