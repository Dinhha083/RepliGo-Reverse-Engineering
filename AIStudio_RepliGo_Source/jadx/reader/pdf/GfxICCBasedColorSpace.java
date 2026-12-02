package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxICCBasedColorSpace extends GfxColorSpace {
    private GfxColorSpace alt;
    private PDFRef iccProfileStream;
    private int nComps;
    private double[] rangeMax;
    private double[] rangeMin;

    GfxICCBasedColorSpace(int nCompsA, GfxColorSpace altA, PDFRef iccProfileStreamA) {
        this.rangeMin = new double[4];
        this.rangeMax = new double[4];
        this.nComps = nCompsA;
        this.alt = altA;
        this.iccProfileStream = iccProfileStreamA;
        double[] dArr = this.rangeMin;
        double[] dArr2 = this.rangeMin;
        double[] dArr3 = this.rangeMin;
        this.rangeMin[3] = 0.0d;
        dArr3[2] = 0.0d;
        dArr2[1] = 0.0d;
        dArr[0] = 0.0d;
        double[] dArr4 = this.rangeMax;
        double[] dArr5 = this.rangeMax;
        double[] dArr6 = this.rangeMax;
        this.rangeMax[3] = 1.0d;
        dArr6[2] = 1.0d;
        dArr5[1] = 1.0d;
        dArr4[0] = 1.0d;
    }

    /* JADX WARN: Code duplicated, block: B:25:0x0092  */
    /* JADX WARN: Code duplicated, block: B:29:0x00a3  */
    /* JADX WARN: Code duplicated, block: B:31:0x00ad  */
    /* JADX WARN: Code duplicated, block: B:34:0x00c3  */
    /* JADX WARN: Code duplicated, block: B:40:0x00ce A[SYNTHETIC] */
    static GfxColorSpace parse(PDFArray arr) {
        PDFRef iccProfileStreamA;
        GfxColorSpace altA;
        Object obj2;
        PDFArray a2;
        int i;
        Object obj3;
        Object obj4;
        GfxICCBasedColorSpace cs = null;
        Object obj1 = arr.getNF(1);
        if (obj1 instanceof PDFRef) {
            iccProfileStreamA = (PDFRef) obj1;
        } else {
            iccProfileStreamA = new PDFRef(0, 0);
        }
        Object obj5 = arr.get(1);
        if (!(obj5 instanceof PDFStream)) {
            PDFError.error(-1, "Bad ICCBased color space (stream)");
        } else {
            PDFDict dict = ((PDFStream) obj5).getDict();
            Object obj6 = dict.lookup("/N");
            if (!(obj6 instanceof Integer)) {
                PDFError.error(-1, "Bad ICCBased color space (N)");
            } else {
                int nCompsA = ((Integer) obj6).intValue();
                if (nCompsA > 32) {
                    PDFError.error(-1, "ICCBased color space with too many (" + nCompsA + " > 32) components");
                    nCompsA = 32;
                }
                Object obj7 = dict.lookup("/Alternate");
                if (obj7 == null || (altA = GfxColorSpace.parse(obj7)) == null) {
                    switch (nCompsA) {
                        case 1:
                            altA = new GfxDeviceGrayColorSpace();
                            cs = new GfxICCBasedColorSpace(nCompsA, altA, iccProfileStreamA);
                            obj2 = dict.lookup("/Range");
                            if ((obj2 instanceof PDFArray) && ((PDFArray) obj2).getLength() == nCompsA * 2) {
                                a2 = (PDFArray) obj2;
                                for (i = 0; i < nCompsA; i++) {
                                    obj3 = a2.get(i * 2);
                                    if (obj3 instanceof Number) {
                                        cs.rangeMin[i] = ((Number) obj3).doubleValue();
                                    }
                                    obj4 = a2.get((i * 2) + 1);
                                    if (obj4 instanceof Number) {
                                        cs.rangeMax[i] = ((Number) obj4).doubleValue();
                                    }
                                }
                            }
                            break;
                        case 2:
                        default:
                            PDFError.error(-1, "Bad ICCBased color space - invalid N");
                            break;
                        case 3:
                            altA = new GfxDeviceRGBColorSpace();
                            cs = new GfxICCBasedColorSpace(nCompsA, altA, iccProfileStreamA);
                            obj2 = dict.lookup("/Range");
                            if (obj2 instanceof PDFArray) {
                                a2 = (PDFArray) obj2;
                                while (i < nCompsA) {
                                    obj3 = a2.get(i * 2);
                                    if (obj3 instanceof Number) {
                                        cs.rangeMin[i] = ((Number) obj3).doubleValue();
                                    }
                                    obj4 = a2.get((i * 2) + 1);
                                    if (obj4 instanceof Number) {
                                        cs.rangeMax[i] = ((Number) obj4).doubleValue();
                                    }
                                }
                            }
                            break;
                        case 4:
                            altA = new GfxDeviceCMYKColorSpace();
                            cs = new GfxICCBasedColorSpace(nCompsA, altA, iccProfileStreamA);
                            obj2 = dict.lookup("/Range");
                            if (obj2 instanceof PDFArray) {
                                a2 = (PDFArray) obj2;
                                while (i < nCompsA) {
                                    obj3 = a2.get(i * 2);
                                    if (obj3 instanceof Number) {
                                        cs.rangeMin[i] = ((Number) obj3).doubleValue();
                                    }
                                    obj4 = a2.get((i * 2) + 1);
                                    if (obj4 instanceof Number) {
                                        cs.rangeMax[i] = ((Number) obj4).doubleValue();
                                    }
                                }
                            }
                            break;
                    }
                } else {
                    cs = new GfxICCBasedColorSpace(nCompsA, altA, iccProfileStreamA);
                    obj2 = dict.lookup("/Range");
                    if (obj2 instanceof PDFArray) {
                        a2 = (PDFArray) obj2;
                        while (i < nCompsA) {
                            obj3 = a2.get(i * 2);
                            if (obj3 instanceof Number) {
                                cs.rangeMin[i] = ((Number) obj3).doubleValue();
                            }
                            obj4 = a2.get((i * 2) + 1);
                            if (obj4 instanceof Number) {
                                cs.rangeMax[i] = ((Number) obj4).doubleValue();
                            }
                        }
                    }
                }
            }
        }
        return cs;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 6;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        return this.alt.getGray(color);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        return this.alt.getRGB(color);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        return this.alt.getCMYK(color);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return this.nComps;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        GfxColor color = new GfxColor();
        for (int i = 0; i < this.nComps; i++) {
            if (this.rangeMin[i] > 0.0d) {
                color.f70c[i] = GfxColor.dblToCol(this.rangeMin[i]);
            } else if (this.rangeMax[i] < 0.0d) {
                color.f70c[i] = GfxColor.dblToCol(this.rangeMax[i]);
            }
        }
        return color;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    double[] getDefaultDecodeLow(int maxImgPixel) {
        return this.alt.getDefaultDecodeLow(maxImgPixel);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    double[] getDefaultDecodeRange(int maxImgPixel) {
        return this.alt.getDefaultDecodeRange(maxImgPixel);
    }

    GfxColorSpace getAlt() {
        return this.alt;
    }

    GfxICCBasedColorSpace() {
        this.rangeMin = new double[4];
        this.rangeMax = new double[4];
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxICCBasedColorSpace newObj = new GfxICCBasedColorSpace();
        newObj.nComps = this.nComps;
        newObj.alt = (GfxColorSpace) this.alt.clone();
        newObj.rangeMin = (double[]) this.rangeMin.clone();
        newObj.rangeMax = (double[]) this.rangeMax.clone();
        newObj.iccProfileStream = new PDFRef(this.iccProfileStream.getNum(), this.iccProfileStream.getGen());
        return newObj;
    }
}
