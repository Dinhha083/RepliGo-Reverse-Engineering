package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxColor implements Cloneable {
    static final int comp1 = 65536;
    static final int maxComps = 32;

    /* JADX INFO: renamed from: c */
    int[] f70c = new int[32];

    static int dblToCol(double x) {
        return (int) (65536.0d * x);
    }

    static double colToDbl(int x) {
        return ((double) x) / 65536.0d;
    }

    static int byteToCol(byte x) {
        return (x << 8) + x + (x >> 7);
    }

    static int colToByte(int x) {
        return (byte) ((((x << 8) - x) + 32768) >> 16);
    }

    GfxColor() {
    }

    void set(GfxColor color) {
        System.arraycopy(color.f70c, 0, this.f70c, 0, 32);
    }

    public Object clone() {
        GfxColor color = new GfxColor();
        color.f70c = (int[]) this.f70c.clone();
        return color;
    }
}
