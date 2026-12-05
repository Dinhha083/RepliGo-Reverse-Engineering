package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxPatternColorSpace extends GfxColorSpace {
    private GfxColorSpace under;

    GfxPatternColorSpace(GfxColorSpace underA) {
        this.under = underA;
    }

    static GfxColorSpace parse(PDFArray arr) {
        if (arr.getLength() != 1 && arr.getLength() != 2) {
            PDFError.error(-1, "Bad Pattern color space");
            return null;
        }
        GfxColorSpace underA = null;
        if (arr.getLength() == 2 && (underA = GfxColorSpace.parse(arr.get(1))) == null) {
            PDFError.error(-1, "Bad Pattern color space (underlying color space)");
            return null;
        }
        return new GfxPatternColorSpace(underA);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 10;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return 0;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        return new GfxRGB(0, 0, 0);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        return new GfxCMYK(0, 0, 0, 1);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return 0;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        return new GfxColor();
    }

    GfxColorSpace getUnder() {
        return this.under;
    }

    GfxPatternColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxPatternColorSpace newObj = new GfxPatternColorSpace();
        if (this.under != null) {
            newObj.under = (GfxColorSpace) this.under.clone();
        }
        return newObj;
    }
}
