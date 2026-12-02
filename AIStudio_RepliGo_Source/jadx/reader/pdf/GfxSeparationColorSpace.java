package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
class GfxSeparationColorSpace extends GfxColorSpace {
    private GfxColorSpace alt;
    private Function func;
    private String name;
    private boolean nonMarking;

    GfxSeparationColorSpace(String nameA, GfxColorSpace altA, Function funcA) {
        this.name = nameA;
        this.alt = altA;
        this.func = funcA;
        this.nonMarking = this.name.equals("None");
    }

    static GfxColorSpace parse(PDFArray arr) {
        if (arr.getLength() != 4) {
            PDFError.error(-1, "Bad Separation color space");
            return null;
        }
        Object obj1 = arr.get(1);
        if (!(obj1 instanceof String) || !((String) obj1).startsWith(Account.DIR_ROOT)) {
            PDFError.error(-1, "Bad Separation color space (name)");
            return null;
        }
        String nameA = ((String) obj1).substring(1);
        GfxColorSpace altA = GfxColorSpace.parse(arr.get(2));
        if (altA == null) {
            PDFError.error(-1, "Bad Separation color space (alternate color space)");
            return null;
        }
        Function funcA = Function.parse(arr.get(3));
        if (funcA == null) {
            return null;
        }
        return new GfxSeparationColorSpace(nameA, altA, funcA);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getMode() {
        return 8;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getGray(GfxColor color) {
        double[] c = new double[32];
        double[] x = {GfxColor.colToDbl(color.f70c[0])};
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i = 0; i < this.alt.getNComps(); i++) {
            color2.f70c[i] = GfxColor.dblToCol(c[i]);
        }
        return this.alt.getGray(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxRGB getRGB(GfxColor color) {
        double[] c = new double[32];
        double[] x = {GfxColor.colToDbl(color.f70c[0])};
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i = 0; i < this.alt.getNComps(); i++) {
            color2.f70c[i] = GfxColor.dblToCol(c[i]);
        }
        return this.alt.getRGB(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxCMYK getCMYK(GfxColor color) {
        double[] c = new double[32];
        double[] x = {GfxColor.colToDbl(color.f70c[0])};
        this.func.transform(x, c);
        GfxColor color2 = new GfxColor();
        for (int i = 0; i < this.alt.getNComps(); i++) {
            color2.f70c[i] = GfxColor.dblToCol(c[i]);
        }
        return this.alt.getCMYK(color2);
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    int getNComps() {
        return 1;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    GfxColor getDefaultColor() {
        GfxColor color = new GfxColor();
        color.f70c[0] = 65536;
        return color;
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    boolean isNonMarking() {
        return this.nonMarking;
    }

    String getName() {
        return this.name;
    }

    GfxColorSpace getAlt() {
        return this.alt;
    }

    Function getFunc() {
        return this.func;
    }

    GfxSeparationColorSpace() {
    }

    @Override // com.cerience.reader.pdf.GfxColorSpace
    public Object clone() {
        GfxSeparationColorSpace newObj = new GfxSeparationColorSpace();
        newObj.name = this.name;
        newObj.alt = (GfxColorSpace) this.alt.clone();
        newObj.func = (Function) this.func.clone();
        newObj.nonMarking = this.nonMarking;
        return newObj;
    }
}
