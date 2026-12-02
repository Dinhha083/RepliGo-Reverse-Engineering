package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxCalGrayColorSpace extends GfxColorSpace {
    private double whiteZ = 1.0d;
    private double whiteY = 1.0d;
    private double whiteX = 1.0d;
    private double blackZ = 0.0d;
    private double blackY = 0.0d;
    private double blackX = 0.0d;
    private double gamma = 1.0d;

    GfxCalGrayColorSpace() {
    }

    static GfxColorSpace parse(PDFArray arr) {
        Object obj1 = arr.get(1);
        if (!(obj1 instanceof PDFDict)) {
            PDFError.error(-1, "Bad CalGray color space");
            return null;
        }
        GfxCalGrayColorSpace cs = new GfxCalGrayColorSpace();
        Object obj2 = ((PDFDict) obj1).lookup("/WhitePoint");
        if ((obj2 instanceof PDFArray) && ((PDFArray) obj2).getLength() == 3) {
            PDFArray a2 = (PDFArray) obj2;
            Object obj3 = a2.get(0);
            if (obj3 instanceof Number) {
                cs.whiteX = ((Number) obj3).doubleValue();
            }
            Object obj4 = a2.get(1);
            if (obj4 instanceof Number) {
                cs.whiteY = ((Number) obj4).doubleValue();
            }
            Object obj5 = a2.get(2);
            if (obj5 instanceof Number) {
                cs.whiteZ = ((Number) obj5).doubleValue();
            }
        }
        Object obj6 = ((PDFDict) obj1).lookup("/BlackPoint");
        if ((obj6 instanceof PDFArray) && ((PDFArray) obj6).getLength() == 3) {
            PDFArray a3 = (PDFArray) obj6;
            Object obj7 = a3.get(0);
            if (obj7 instanceof Number) {
                cs.blackX = ((Number) obj7).doubleValue();
            }
            Object obj8 = a3.get(1);
            if (obj8 instanceof Number) {
                cs.blackY = ((Number) obj8).doubleValue();
            }
            Object obj9 = a3.get(2);
            if (obj9 instanceof Number) {
                cs.blackZ = ((Number) obj9).doubleValue();
            }
        }
        Object obj10 = ((PDFDict) obj1).lookup("/Gamma");
        if (obj10 instanceof Number) {
            cs.gamma = ((Number) obj10).doubleValue();
            return cs;
        }
        return cs;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 1;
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

    double getWhiteX() {
        return this.whiteX;
    }

    double getWhiteY() {
        return this.whiteY;
    }

    double getWhiteZ() {
        return this.whiteZ;
    }

    double getBlackX() {
        return this.blackX;
    }

    double getBlackY() {
        return this.blackY;
    }

    double getBlackZ() {
        return this.blackZ;
    }

    double getGamma() {
        return this.gamma;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxCalGrayColorSpace newObj = new GfxCalGrayColorSpace();
        newObj.whiteX = this.whiteX;
        newObj.whiteY = this.whiteY;
        newObj.whiteZ = this.whiteZ;
        newObj.blackX = this.blackX;
        newObj.blackY = this.blackY;
        newObj.blackZ = this.blackZ;
        newObj.gamma = this.gamma;
        return newObj;
    }
}
