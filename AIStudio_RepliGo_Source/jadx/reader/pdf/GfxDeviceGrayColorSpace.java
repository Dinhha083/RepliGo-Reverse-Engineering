package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxDeviceGrayColorSpace extends GfxColorSpace {
    GfxDeviceGrayColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 0;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return clip01(color.f70c[0]);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        int x = clip01(color.f70c[0]);
        return new GfxRGB(x, x, x);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        return new GfxCMYK(0, 0, 0, clip01(65536 - color.f70c[0]));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return 1;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        return new GfxColor();
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxDeviceGrayColorSpace newObj = new GfxDeviceGrayColorSpace();
        return newObj;
    }
}
