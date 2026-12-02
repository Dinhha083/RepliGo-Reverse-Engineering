package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxDeviceCMYKColorSpace extends GfxColorSpace {
    GfxDeviceCMYKColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 4;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return clip01((int) ((((((double) (1 - color.f70c[3])) - (0.3d * ((double) color.f70c[0]))) - (0.59d * ((double) color.f70c[1]))) - (0.11d * ((double) color.f70c[2]))) + 0.5d));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        double c = GfxColor.colToDbl(color.f70c[0]);
        double m = GfxColor.colToDbl(color.f70c[1]);
        double y = GfxColor.colToDbl(color.f70c[2]);
        double k = GfxColor.colToDbl(color.f70c[3]);
        double c1 = 1.0d - c;
        double m1 = 1.0d - m;
        double y1 = 1.0d - y;
        double k1 = 1.0d - k;
        double x = c1 * m1 * y1 * k1;
        double x2 = c1 * m1 * y1 * k;
        double r = x + (0.1373d * x2);
        double g = x + (0.1216d * x2);
        double b = x + (0.1255d * x2);
        double x3 = c1 * m1 * y * k1;
        double r2 = r + x3;
        double g2 = g + (0.949d * x3);
        double x4 = c1 * m1 * y * k;
        double r3 = r2 + (0.1098d * x4);
        double g3 = g2 + (0.102d * x4);
        double x5 = c1 * m * y1 * k1;
        double b2 = b + (0.549d * x5);
        double r4 = r3 + (0.9255d * x5) + (0.1412d * c1 * m * y1 * k);
        double x6 = c1 * m * y * k1;
        double g4 = g3 + (0.1098d * x6);
        double b3 = b2 + (0.1412d * x6);
        double r5 = r4 + (0.9294d * x6) + (0.1333d * c1 * m * y * k);
        double x7 = c * m1 * y1 * k1;
        double g5 = g4 + (0.6784d * x7);
        double b4 = b3 + (0.9373d * x7);
        double x8 = c * m1 * y1 * k;
        double g6 = g5 + (0.0588d * x8);
        double b5 = b4 + (0.1412d * x8);
        double x9 = c * m1 * y * k1;
        double b6 = b5 + (0.3137d * x9);
        double g7 = g6 + (0.651d * x9) + (0.0745d * c * m1 * y * k);
        double x10 = c * m * y1 * k1;
        double r6 = r5 + (0.1804d * x10);
        double g8 = g7 + (0.1922d * x10);
        double b7 = b6 + (0.5725d * x10) + (0.0078d * c * m * y1 * k);
        double x11 = c * m * y * k1;
        return new GfxRGB(clip01(GfxColor.dblToCol(r6 + (0.2118d * x11))), clip01(GfxColor.dblToCol(g8 + (0.2119d * x11))), clip01(GfxColor.dblToCol(b7 + (0.2235d * x11))));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        return new GfxCMYK(clip01(color.f70c[0]), clip01(color.f70c[1]), clip01(color.f70c[2]), clip01(color.f70c[3]));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return 4;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        GfxColor color = new GfxColor();
        color.f70c[3] = 65536;
        return color;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxDeviceCMYKColorSpace newObj = new GfxDeviceCMYKColorSpace();
        return newObj;
    }
}
