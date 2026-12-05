package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxLabColorSpace extends GfxColorSpace {
    private static final double[][] xyzrgb = {new double[]{3.240449d, -1.537136d, -0.498531d}, new double[]{-0.969265d, 1.876011d, 0.041556d}, new double[]{0.055643d, -0.204026d, 1.057229d}};

    /* JADX INFO: renamed from: kb */
    private double f82kb;

    /* JADX INFO: renamed from: kg */
    private double f83kg;

    /* JADX INFO: renamed from: kr */
    private double f84kr;
    private double whiteZ = 1.0d;
    private double whiteY = 1.0d;
    private double whiteX = 1.0d;
    private double blackZ = 0.0d;
    private double blackY = 0.0d;
    private double blackX = 0.0d;
    private double bMin = -100.0d;
    private double aMin = -100.0d;
    private double bMax = 100.0d;
    private double aMax = 100.0d;

    GfxLabColorSpace() {
    }

    static GfxColorSpace parse(PDFArray arr) {
        Object obj1 = arr.get(1);
        if (!(obj1 instanceof PDFDict)) {
            PDFError.error(-1, "Bad Lab color space");
            return null;
        }
        GfxLabColorSpace cs = new GfxLabColorSpace();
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
        Object obj10 = ((PDFDict) obj1).lookup("/Range");
        if ((obj10 instanceof PDFArray) && ((PDFArray) obj10).getLength() == 4) {
            PDFArray a4 = (PDFArray) obj10;
            Object obj11 = a4.get(0);
            if (obj11 instanceof Number) {
                cs.aMin = ((Number) obj11).doubleValue();
            }
            Object obj12 = a4.get(1);
            if (obj12 instanceof Number) {
                cs.aMax = ((Number) obj12).doubleValue();
            }
            Object obj13 = a4.get(2);
            if (obj13 instanceof Number) {
                cs.bMin = ((Number) obj13).doubleValue();
            }
            Object obj14 = a4.get(3);
            if (obj14 instanceof Number) {
                cs.bMax = ((Number) obj14).doubleValue();
            }
        }
        cs.f84kr = 1.0d / (((xyzrgb[0][0] * cs.whiteX) + (xyzrgb[0][1] * cs.whiteY)) + (xyzrgb[0][2] * cs.whiteZ));
        cs.f83kg = 1.0d / (((xyzrgb[1][0] * cs.whiteX) + (xyzrgb[1][1] * cs.whiteY)) + (xyzrgb[1][2] * cs.whiteZ));
        cs.f82kb = 1.0d / (((xyzrgb[2][0] * cs.whiteX) + (xyzrgb[2][1] * cs.whiteY)) + (xyzrgb[2][2] * cs.whiteZ));
        return cs;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 5;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        GfxRGB rgb = getRGB(color);
        return clip01((int) ((0.299d * ((double) rgb.f89r)) + (0.587d * ((double) rgb.f88g)) + (0.114d * ((double) rgb.f87b)) + 0.5d));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        double X;
        double Y;
        double Z;
        double t1 = (GfxColor.colToDbl(color.f70c[0]) + 16.0d) / 116.0d;
        double t2 = t1 + (GfxColor.colToDbl(color.f70c[1]) / 500.0d);
        if (t2 >= 0.20689655172413793d) {
            X = t2 * t2 * t2;
        } else {
            X = 0.12841854934601665d * (t2 - 0.13793103448275862d);
        }
        double X2 = X * this.whiteX;
        if (t1 >= 0.20689655172413793d) {
            Y = t1 * t1 * t1;
        } else {
            Y = 0.12841854934601665d * (t1 - 0.13793103448275862d);
        }
        double Y2 = Y * this.whiteY;
        double t3 = t1 - (GfxColor.colToDbl(color.f70c[2]) / 200.0d);
        if (t3 >= 0.20689655172413793d) {
            Z = t3 * t3 * t3;
        } else {
            Z = 0.12841854934601665d * (t3 - 0.13793103448275862d);
        }
        double Z2 = Z * this.whiteZ;
        double r = (xyzrgb[0][0] * X2) + (xyzrgb[0][1] * Y2) + (xyzrgb[0][2] * Z2);
        double g = (xyzrgb[1][0] * X2) + (xyzrgb[1][1] * Y2) + (xyzrgb[1][2] * Z2);
        double b = (xyzrgb[2][0] * X2) + (xyzrgb[2][1] * Y2) + (xyzrgb[2][2] * Z2);
        return new GfxRGB(GfxColor.dblToCol(Math.pow(clip01(this.f84kr * r), 0.5d)), GfxColor.dblToCol(Math.pow(clip01(this.f83kg * g), 0.5d)), GfxColor.dblToCol(Math.pow(clip01(this.f82kb * b), 0.5d)));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        GfxRGB rgb = getRGB(color);
        int c = clip01(65536 - rgb.f89r);
        int m = clip01(65536 - rgb.f88g);
        int y = clip01(65536 - rgb.f87b);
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
        GfxColor color = new GfxColor();
        if (this.aMin > 0.0d) {
            color.f70c[1] = GfxColor.dblToCol(this.aMin);
        } else if (this.aMax < 0.0d) {
            color.f70c[1] = GfxColor.dblToCol(this.aMax);
        }
        if (this.bMin > 0.0d) {
            color.f70c[2] = GfxColor.dblToCol(this.bMin);
        } else if (this.bMax < 0.0d) {
            color.f70c[2] = GfxColor.dblToCol(this.bMax);
        }
        return color;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    double[] getDefaultDecodeLow(int maxImgPixel) {
        double[] a = {0.0d, this.aMin, this.bMin};
        return a;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    double[] getDefaultDecodeRange(int maxImgPixel) {
        double[] a = {100.0d, this.aMax - this.aMin, this.bMax - this.bMin};
        return a;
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

    double getAMin() {
        return this.aMin;
    }

    double getAMax() {
        return this.aMax;
    }

    double getBMin() {
        return this.bMin;
    }

    double getBMax() {
        return this.bMax;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxLabColorSpace newObj = new GfxLabColorSpace();
        newObj.whiteX = this.whiteX;
        newObj.whiteY = this.whiteY;
        newObj.whiteZ = this.whiteZ;
        newObj.blackX = this.blackX;
        newObj.blackY = this.blackY;
        newObj.blackZ = this.blackZ;
        newObj.aMin = this.aMin;
        newObj.aMax = this.aMax;
        newObj.bMin = this.bMin;
        newObj.bMax = this.bMax;
        newObj.f84kr = this.f84kr;
        newObj.f83kg = this.f83kg;
        newObj.f82kb = this.f82kb;
        return newObj;
    }
}
