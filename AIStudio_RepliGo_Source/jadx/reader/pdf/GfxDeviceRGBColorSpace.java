package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxDeviceRGBColorSpace extends GfxColorSpace {
    GfxDeviceRGBColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 2;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return clip01((int) ((0.3d * ((double) color.f70c[0])) + (0.59d * ((double) color.f70c[1])) + (0.11d * ((double) color.f70c[2])) + 0.5d));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        return new GfxRGB(clip01(color.f70c[0]), clip01(color.f70c[1]), clip01(color.f70c[2]));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        int c = clip01(65536 - color.f70c[0]);
        int m = clip01(65536 - color.f70c[1]);
        int y = clip01(65536 - color.f70c[2]);
        int k = c;
        if (m < k) {
            k = m;
        }
        if (y < k) {
            k = y;
        }
        return new GfxCMYK(c - k, m - k, y - k, k);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return 3;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        return new GfxColor();
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxDeviceRGBColorSpace newObj = new GfxDeviceRGBColorSpace();
        return newObj;
    }
}
