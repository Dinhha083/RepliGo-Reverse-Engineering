package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxAxialShading extends GfxShading {
    private boolean extend0;
    private boolean extend1;
    private Function[] funcs;
    private int nFuncs;

    /* JADX INFO: renamed from: t0 */
    private float f58t0;

    /* JADX INFO: renamed from: t1 */
    private float f59t1;

    /* JADX INFO: renamed from: x0 */
    private float f60x0;

    /* JADX INFO: renamed from: x1 */
    private float f61x1;

    /* JADX INFO: renamed from: y0 */
    private float f62y0;

    /* JADX INFO: renamed from: y1 */
    private float f63y1;

    GfxAxialShading(float x0A, float y0A, float x1A, float y1A, float t0A, float t1A, Function[] funcsA, int nFuncsA, boolean extend0A, boolean extend1A) {
        super(2);
        this.f60x0 = x0A;
        this.f62y0 = y0A;
        this.f61x1 = x1A;
        this.f63y1 = y1A;
        this.f58t0 = t0A;
        this.f59t1 = t1A;
        this.funcs = funcsA;
        this.nFuncs = nFuncsA;
        this.extend0 = extend0A;
        this.extend1 = extend1A;
    }

    static GfxAxialShading parse(PDFDict dict) {
        int nFuncsA;
        Function[] funcsA = new Function[32];
        float y1A = 0.0f;
        float x1A = 0.0f;
        float y0A = 0.0f;
        float x0A = 0.0f;
        Object obj1 = dict.lookup("/Coords");
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 4) {
            Object obj2 = ((PDFArray) obj1).get(0);
            if (obj2 instanceof Number) {
                x0A = ((Number) obj2).floatValue();
            }
            Object obj3 = ((PDFArray) obj1).get(1);
            if (obj3 instanceof Number) {
                y0A = ((Number) obj3).floatValue();
            }
            Object obj4 = ((PDFArray) obj1).get(2);
            if (obj4 instanceof Number) {
                x1A = ((Number) obj4).floatValue();
            }
            Object obj5 = ((PDFArray) obj1).get(3);
            if (obj5 instanceof Number) {
                y1A = ((Number) obj5).floatValue();
            }
            float t1A = 1.0f;
            Object obj6 = dict.lookup("/Domain");
            if ((obj6 instanceof PDFArray) && ((PDFArray) obj6).getLength() == 2) {
                Object obj7 = ((PDFArray) obj6).get(0);
                if (obj7 instanceof Number) {
                    x0A = ((Number) obj7).floatValue();
                }
                Object obj8 = ((PDFArray) obj6).get(1);
                if (obj8 instanceof Number) {
                    t1A = ((Number) obj8).floatValue();
                }
            }
            Object obj9 = dict.lookup("/Function");
            if (obj9 instanceof PDFArray) {
                nFuncsA = ((PDFArray) obj9).getLength();
                if (nFuncsA > 32) {
                    PDFError.error(-1, "Invalid Function array in shading dictionary");
                    return null;
                }
                for (int i = 0; i < nFuncsA; i++) {
                    Function function = Function.parse(((PDFArray) obj9).get(i));
                    funcsA[i] = function;
                    if (function == null) {
                        return null;
                    }
                }
            } else {
                nFuncsA = 1;
                Function function2 = Function.parse(obj9);
                funcsA[0] = function2;
                if (function2 == null) {
                    return null;
                }
            }
            boolean extend1A = false;
            boolean zBooleanValue = false;
            Object obj10 = dict.lookup("/Extend");
            if ((obj10 instanceof PDFArray) && ((PDFArray) obj10).getLength() == 2) {
                Object obj11 = ((PDFArray) obj10).get(0);
                if (obj11 instanceof Boolean) {
                    zBooleanValue = ((Boolean) obj11).booleanValue();
                }
                Object obj12 = ((PDFArray) obj10).get(1);
                if (obj12 instanceof Boolean) {
                    extend1A = ((Boolean) obj12).booleanValue();
                }
            }
            GfxAxialShading shading = new GfxAxialShading(x0A, y0A, x1A, y1A, 0.0f, t1A, funcsA, nFuncsA, zBooleanValue, extend1A);
            if (!shading.init(dict)) {
                return null;
            }
            return shading;
        }
        PDFError.error(-1, "Missing or invalid Coords in shading dictionary");
        return null;
    }

    float getCoordX0() {
        return this.f60x0;
    }

    float getCoordY0() {
        return this.f62y0;
    }

    float getCoordX1() {
        return this.f61x1;
    }

    float getCoordY1() {
        return this.f63y1;
    }

    float getDomain0() {
        return this.f58t0;
    }

    float getDomain1() {
        return this.f59t1;
    }

    boolean getExtend0() {
        return this.extend0;
    }

    boolean getExtend1() {
        return this.extend1;
    }

    int getNFuncs() {
        return this.nFuncs;
    }

    Function getFunc(int i) {
        return this.funcs[i];
    }

    GfxColor getColor(double t) {
        double[] in = new double[1];
        double[] out = new double[32];
        GfxColor color = new GfxColor();
        for (int i = 0; i < 32; i++) {
            out[i] = 0.0d;
        }
        in[0] = t;
        if (this.nFuncs == 1) {
            this.funcs[0].transform(in, out);
            for (int i2 = 0; i2 < 32; i2++) {
                color.f70c[i2] = GfxColor.dblToCol(out[i2]);
            }
        } else {
            for (int i3 = 0; i3 < this.nFuncs; i3++) {
                this.funcs[i3].transform(in, out);
                color.f70c[i3] = GfxColor.dblToCol(out[0]);
            }
        }
        return color;
    }

    GfxAxialShading() {
    }

    @Override // com.cerience.reader.pdf.GfxShading
    public Object clone() {
        GfxAxialShading newObj = new GfxAxialShading();
        super.clone(newObj);
        newObj.f60x0 = this.f60x0;
        newObj.f62y0 = this.f62y0;
        newObj.f61x1 = this.f61x1;
        newObj.f63y1 = this.f63y1;
        newObj.f58t0 = this.f58t0;
        newObj.f59t1 = this.f59t1;
        newObj.funcs = new Function[this.funcs.length];
        for (int i = this.funcs.length - 1; i >= 0; i--) {
            if (this.funcs[i] != null) {
                newObj.funcs[i] = (Function) this.funcs[i].clone();
            }
        }
        newObj.nFuncs = this.nFuncs;
        newObj.extend0 = this.extend0;
        newObj.extend1 = this.extend1;
        return newObj;
    }
}
