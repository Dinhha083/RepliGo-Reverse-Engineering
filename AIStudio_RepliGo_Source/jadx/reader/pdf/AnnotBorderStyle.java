package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class AnnotBorderStyle {
    static final int borderBeveled = 3;
    static final int borderDashed = 2;
    static final int borderInset = 4;
    static final int borderSolid = 1;
    static final int borderUnderlined = 5;

    /* JADX INFO: renamed from: b */
    private double f30b;
    private double[] dash;

    /* JADX INFO: renamed from: g */
    private double f31g;

    /* JADX INFO: renamed from: r */
    private double f32r;
    private int type;
    private double width;

    AnnotBorderStyle(int typeA, double widthA, double[] dashA, double rA, double gA, double bA) {
        this.type = typeA;
        this.width = widthA;
        this.dash = dashA;
        this.f32r = rA;
        this.f31g = gA;
        this.f30b = bA;
        if (this.type == 2 && this.dash == null) {
            this.dash = new double[1];
            this.dash[0] = 3.0d;
        }
    }

    int getType() {
        return this.type;
    }

    double getWidth() {
        return this.width;
    }

    double[] getDash() {
        return this.dash;
    }

    double getColorR() {
        return this.f32r;
    }

    double getColorG() {
        return this.f31g;
    }

    double getColorB() {
        return this.f30b;
    }
}
