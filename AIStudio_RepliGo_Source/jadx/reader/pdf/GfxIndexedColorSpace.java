package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxIndexedColorSpace extends GfxColorSpace {
    private GfxColorSpace base;
    private int indexHigh;
    private byte[] lookup;

    GfxIndexedColorSpace(GfxColorSpace baseA, int indexHighA) {
        this.base = baseA;
        this.indexHigh = indexHighA;
        this.lookup = new byte[(this.indexHigh + 1) * this.base.getNComps()];
    }

    static GfxColorSpace parse(PDFArray arr) {
        if (arr.getLength() != 4) {
            PDFError.error(-1, "Bad Indexed color space");
            return null;
        }
        GfxColorSpace baseA = GfxColorSpace.parse(arr.get(1));
        if (baseA == null) {
            PDFError.error(-1, "Bad Indexed color space (base color space)");
            return null;
        }
        Object obj1 = arr.get(2);
        if (!(obj1 instanceof Integer)) {
            PDFError.error(-1, "Bad Indexed color space (hival)");
            return null;
        }
        int indexHighA = ((Integer) obj1).intValue();
        if (indexHighA < 0 || indexHighA > 255) {
            PDFError.error(-1, "Bad Indexed color space (invalid indexHigh value)");
            return null;
        }
        GfxIndexedColorSpace cs = new GfxIndexedColorSpace(baseA, indexHighA);
        Object obj2 = arr.get(3);
        int n = baseA.getNComps();
        if (obj2 instanceof PDFStream) {
            PDFStream stream = (PDFStream) obj2;
            stream.reset();
            for (int i = 0; i <= indexHighA; i++) {
                for (int j = 0; j < n; j++) {
                    int x = stream.getChar();
                    if (x == -1) {
                        PDFError.error(-1, "Bad Indexed color space (lookup table stream too short)");
                        return null;
                    }
                    cs.lookup[(i * n) + j] = (byte) x;
                }
            }
            stream.close();
            return cs;
        }
        if (obj2 instanceof PDFString) {
            String s = ((PDFString) obj2).getString();
            if (s.length() < (indexHighA + 1) * n) {
                PDFError.error(-1, "Bad Indexed color space (lookup table string too short)");
                return null;
            }
            int k = 0;
            int i2 = 0;
            while (i2 <= indexHighA) {
                int j2 = 0;
                int k2 = k;
                while (j2 < n) {
                    cs.lookup[(i2 * n) + j2] = (byte) s.charAt(k2);
                    j2++;
                    k2++;
                }
                i2++;
                k = k2;
            }
            return cs;
        }
        PDFError.error(-1, "Bad Indexed color space (lookup table)");
        return null;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 7;
    }

    GfxColor mapColorToBase(GfxColor color) {
        int n = this.base.getNComps();
        double[] low = this.base.getDefaultDecodeLow(this.indexHigh);
        double[] range = this.base.getDefaultDecodeRange(this.indexHigh);
        int idx = ((int) (GfxColor.colToDbl(color.f70c[0]) + 0.5d)) * n;
        GfxColor baseColor = new GfxColor();
        for (int i = 0; i < n; i++) {
            baseColor.f70c[i] = GfxColor.dblToCol(low[i] + ((((double) this.lookup[idx + i]) / 255.0d) * range[i]));
        }
        return baseColor;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return this.base.getGray(mapColorToBase(color));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        return this.base.getRGB(mapColorToBase(color));
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        return this.base.getCMYK(mapColorToBase(color));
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
    double[] getDefaultDecodeLow(int maxImgPixel) {
        double[] a = {0.0d};
        return a;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    double[] getDefaultDecodeRange(int maxImgPixel) {
        double[] a = {maxImgPixel};
        return a;
    }

    GfxColorSpace getBase() {
        return this.base;
    }

    int getIndexHigh() {
        return this.indexHigh;
    }

    byte[] getLookup() {
        return this.lookup;
    }

    GfxIndexedColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxIndexedColorSpace newObj = new GfxIndexedColorSpace();
        newObj.base = (GfxColorSpace) this.base.clone();
        newObj.indexHigh = this.indexHigh;
        newObj.lookup = (byte[]) this.lookup.clone();
        return newObj;
    }
}
