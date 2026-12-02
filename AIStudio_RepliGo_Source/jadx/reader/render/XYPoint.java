package com.cerience.reader.render;

/* JADX INFO: loaded from: classes.dex */
public class XYPoint {

    /* JADX INFO: renamed from: x */
    public int f164x;

    /* JADX INFO: renamed from: y */
    public int f165y;

    public XYPoint() {
    }

    public XYPoint(int xA, int yA) {
        this.f164x = xA;
        this.f165y = yA;
    }

    public XYPoint(XYPoint pt) {
        this.f164x = pt.f164x;
        this.f165y = pt.f165y;
    }

    public boolean equals(XYPoint pt) {
        return pt != null && this.f164x == pt.f164x && this.f165y == pt.f165y;
    }
}
