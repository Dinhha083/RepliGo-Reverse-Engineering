package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
class GfxDeviceNColorSpace extends GfxColorSpace {
    private GfxColorSpace alt;
    private Function func;
    int nComps;
    String[] names;
    private boolean nonMarking;

    GfxDeviceNColorSpace(int nCompsA, String[] namesA, GfxColorSpace altA, Function funcA, boolean nonMarkingA) {
        this.nComps = nCompsA;
        this.names = namesA;
        this.alt = altA;
        this.func = funcA;
        this.nonMarking = nonMarkingA;
    }

    static GfxColorSpace parse(PDFArray arr) {
        if (arr.getLength() != 4 && arr.getLength() != 5) {
            PDFError.error(-1, "Bad DeviceN color space");
            return null;
        }
        Object obj1 = arr.get(1);
        if (!(obj1 instanceof PDFArray)) {
            PDFError.error(-1, "Bad DeviceN color space (names)");
            return null;
        }
        PDFArray a2 = (PDFArray) obj1;
        int nCompsA = a2.getLength();
        if (nCompsA > 32) {
            PDFError.error(-1, "DeviceN color space with too many (" + nCompsA + " > 32) components");
            nCompsA = 32;
        }
        String[] namesA = new String[nCompsA];
        boolean nonMarkingA = true;
        for (int i = 0; i < nCompsA; i++) {
            Object obj2 = a2.get(i);
            if (!(obj2 instanceof String) || !((String) obj2).startsWith(Account.DIR_ROOT)) {
                PDFError.error(-1, "Bad DeviceN color space (names)");
                return null;
            }
            namesA[i] = ((String) obj2).substring(1);
            if (!namesA[i].equals("None")) {
                nonMarkingA = false;
            }
        }
        GfxColorSpace altA = GfxColorSpace.parse(arr.get(2));
        if (altA == null) {
            PDFError.error(-1, "Bad DeviceN color space (alternate color space)");
            return null;
        }
        Function funcA = Function.parse(arr.get(3));
        if (funcA != null) {
            return new GfxDeviceNColorSpace(nCompsA, namesA, altA, funcA, nonMarkingA);
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 9;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        double[] x = new double[32];
        double[] c = new double[32];
        for (int i = 0; i < this.nComps; i++) {
            x[i] = GfxColor.colToDbl(color.f70c[i]);
        }
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i2 = 0; i2 < this.alt.getNComps(); i2++) {
            color2.f70c[i2] = GfxColor.dblToCol(c[i2]);
        }
        return this.alt.getGray(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        double[] x = new double[32];
        double[] c = new double[32];
        for (int i = 0; i < this.nComps; i++) {
            x[i] = GfxColor.colToDbl(color.f70c[i]);
        }
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i2 = 0; i2 < this.alt.getNComps(); i2++) {
            color2.f70c[i2] = GfxColor.dblToCol(c[i2]);
        }
        return this.alt.getRGB(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        double[] x = new double[32];
        double[] c = new double[32];
        for (int i = 0; i < this.nComps; i++) {
            x[i] = GfxColor.colToDbl(color.f70c[i]);
        }
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i2 = 0; i2 < this.alt.getNComps(); i2++) {
            color2.f70c[i2] = GfxColor.dblToCol(c[i2]);
        }
        return this.alt.getCMYK(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return this.nComps;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        GfxColor color = new GfxColor();
        for (int i = 0; i < this.nComps; i++) {
            color.f70c[i] = 65536;
        }
        return color;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    boolean isNonMarking() {
        return this.nonMarking;
    }

    String getColorantName(int i) {
        return this.names[i];
    }

    GfxColorSpace getAlt() {
        return this.alt;
    }

    Function getTintTransformFunc() {
        return this.func;
    }

    GfxDeviceNColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxDeviceNColorSpace newObj = new GfxDeviceNColorSpace();
        newObj.nComps = this.nComps;
        newObj.names = (String[]) this.names.clone();
        newObj.alt = (GfxColorSpace) this.alt.clone();
        newObj.func = (Function) this.func.clone();
        newObj.nonMarking = this.nonMarking;
        return newObj;
    }
}
