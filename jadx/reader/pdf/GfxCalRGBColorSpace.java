package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxCalRGBColorSpace extends GfxColorSpace {
    private double[] mat = new double[9];
    private double whiteZ = 1.0d;
    private double whiteY = 1.0d;
    private double whiteX = 1.0d;
    private double blackZ = 0.0d;
    private double blackY = 0.0d;
    private double blackX = 0.0d;
    private double gammaB = 1.0d;
    private double gammaG = 1.0d;
    private double gammaR = 1.0d;

    GfxCalRGBColorSpace() {
        this.mat[0] = 1.0d;
        this.mat[1] = 0.0d;
        this.mat[2] = 0.0d;
        this.mat[3] = 0.0d;
        this.mat[4] = 1.0d;
        this.mat[5] = 0.0d;
        this.mat[6] = 0.0d;
        this.mat[7] = 0.0d;
        this.mat[8] = 1.0d;
    }

    static GfxColorSpace parse(PDFArray arr) {
        Object obj1 = arr.get(1);
        if (!(obj1 instanceof PDFDict)) {
            PDFError.error(-1, "Bad CalRGB color space");
            return null;
        }
        GfxCalRGBColorSpace cs = new GfxCalRGBColorSpace();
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
        if ((obj10 instanceof PDFArray) && ((PDFArray) obj10).getLength() == 3) {
            PDFArray a4 = (PDFArray) obj10;
            Object obj11 = a4.get(0);
            if (obj11 instanceof Number) {
                cs.gammaR = ((Number) obj11).doubleValue();
            }
            Object obj12 = a4.get(1);
            if (obj12 instanceof Number) {
                cs.gammaG = ((Number) obj12).doubleValue();
            }
            Object obj13 = a4.get(2);
            if (obj13 instanceof Number) {
                cs.gammaB = ((Number) obj13).doubleValue();
            }
        }
        Object obj14 = ((PDFDict) obj1).lookup("/Matrix");
        if ((obj14 instanceof PDFArray) && ((PDFArray) obj14).getLength() == 9) {
            PDFArray a5 = (PDFArray) obj14;
            for (int i = 0; i < 9; i++) {
                Object obj15 = a5.get(i);
                if (obj15 instanceof Number) {
                    cs.mat[i] = ((Number) obj15).doubleValue();
                }
            }
            return cs;
        }
        return cs;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 3;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return clip01((int) ((0.299d * ((double) color.f70c[0])) + (0.587d * ((double) color.f70c[1])) + (0.114d * ((double) color.f70c[2])) + 0.5d));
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

    double getGammaR() {
        return this.gammaR;
    }

    double getGammaG() {
        return this.gammaG;
    }

    double getGammaB() {
        return this.gammaB;
    }

    double[] getMatrix() {
        return this.mat;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxCalRGBColorSpace newObj = new GfxCalRGBColorSpace();
        newObj.whiteX = this.whiteX;
        newObj.whiteY = this.whiteY;
        newObj.whiteZ = this.whiteZ;
        newObj.blackX = this.blackX;
        newObj.blackY = this.blackY;
        newObj.blackZ = this.blackZ;
        newObj.gammaR = this.gammaR;
        newObj.gammaG = this.gammaG;
        newObj.gammaB = this.gammaB;
        newObj.mat = (double[]) this.mat.clone();
        return newObj;
    }
}
