package com.cerience.reader.render;

/* JADX INFO: loaded from: classes.dex */
public class XYDimension {
    public int height;
    public int width;

    public XYDimension() {
    }

    public XYDimension(int widthA, int heightA) {
        this.width = widthA;
        this.height = heightA;
    }

    public boolean equals(int widthA, int heightA) {
        return this.width == widthA && this.height == heightA;
    }
}
