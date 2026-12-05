package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxBBox implements Cloneable {
    float xMax;
    float xMin;
    float yMax;
    float yMin;

    GfxBBox(float xMinA, float yMinA, float xMaxA, float yMaxA) {
        this.xMin = xMinA;
        this.yMin = yMinA;
        this.xMax = xMaxA;
        this.yMax = yMaxA;
    }

    public Object clone() {
        return new GfxBBox(this.xMin, this.yMin, this.xMax, this.yMax);
    }
}
