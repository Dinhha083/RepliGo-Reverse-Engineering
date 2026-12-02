package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxRadialShading extends GfxShading {
    private boolean extend0;
    private boolean extend1;
    private Function[] funcs;
    private int nFuncs;

    /* JADX INFO: renamed from: r0 */
    private float f90r0;

    /* JADX INFO: renamed from: r1 */
    private float f91r1;

    /* JADX INFO: renamed from: t0 */
    private float f92t0;

    /* JADX INFO: renamed from: t1 */
    private float f93t1;

    /* JADX INFO: renamed from: x0 */
    private float f94x0;

    /* JADX INFO: renamed from: x1 */
    private float f95x1;

    /* JADX INFO: renamed from: y0 */
    private float f96y0;

    /* JADX INFO: renamed from: y1 */
    private float f97y1;

    GfxRadialShading(float x0A, float y0A, float r0A, float x1A, float y1A, float r1A, float t0A, float t1A, Function[] funcsA, int nFuncsA, boolean extend0A, boolean extend1A) {
        super(3);
        this.f94x0 = x0A;
        this.f96y0 = y0A;
        this.f90r0 = r0A;
        this.f95x1 = x1A;
        this.f97y1 = y1A;
        this.f91r1 = r1A;
        this.f92t0 = t0A;
        this.f93t1 = t1A;
        this.funcs = funcsA;
        this.nFuncs = nFuncsA;
        this.extend0 = extend0A;
        this.extend1 = extend1A;
    }

    static GfxRadialShading parse(PDFDict dict) {
        int nFuncsA;
        Function[] funcsA = new Function[32];
        float r1A = 0.0f;
        float y1A = 0.0f;
        float x1A = 0.0f;
        float r0A = 0.0f;
        float y0A = 0.0f;
        float x0A = 0.0f;
        Object obj1 = dict.lookup("/Coords");
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 6) {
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
                r0A = ((Number) obj4).floatValue();
            }
            Object obj5 = ((PDFArray) obj1).get(3);
            if (obj5 instanceof Number) {
                x1A = ((Number) obj5).floatValue();
            }
            Object obj6 = ((PDFArray) obj1).get(4);
            if (obj6 instanceof Number) {
                y1A = ((Number) obj6).floatValue();
            }
            Object obj7 = ((PDFArray) obj1).get(5);
            if (obj7 instanceof Number) {
                r1A = ((Number) obj7).floatValue();
            }
            float t0A = 0.0f;
            float t1A = 1.0f;
            Object obj8 = dict.lookup("/Domain");
            if ((obj8 instanceof PDFArray) && ((PDFArray) obj8).getLength() == 2) {
                Object obj9 = ((PDFArray) obj8).get(0);
                if (obj9 instanceof Number) {
                    t0A = ((Number) obj9).floatValue();
                }
                Object obj10 = ((PDFArray) obj8).get(1);
                if (obj10 instanceof Number) {
                    t1A = ((Number) obj10).floatValue();
                }
            }
            Object obj11 = dict.lookup("/Function");
            if (obj11 instanceof PDFArray) {
                nFuncsA = ((PDFArray) obj11).getLength();
                if (nFuncsA > 32) {
                    PDFError.error(-1, "Invalid Function array in shading dictionary");
                    return null;
                }
                for (int i = 0; i < nFuncsA; i++) {
                    Function function = Function.parse(((PDFArray) obj11).get(i));
                    funcsA[i] = function;
                    if (function == null) {
                        return null;
                    }
                }
            } else {
                nFuncsA = 1;
                Function function2 = Function.parse(obj11);
                funcsA[0] = function2;
                if (function2 == null) {
                    return null;
                }
            }
            boolean extend1A = false;
            boolean zBooleanValue = false;
            Object obj12 = dict.lookup("/Extend");
            if ((obj12 instanceof PDFArray) && ((PDFArray) obj12).getLength() == 2) {
                Object obj13 = ((PDFArray) obj12).get(0);
                if (obj13 instanceof Boolean) {
                    zBooleanValue = ((Boolean) obj13).booleanValue();
                }
                Object obj14 = ((PDFArray) obj12).get(1);
                if (obj14 instanceof Boolean) {
                    extend1A = ((Boolean) obj14).booleanValue();
                }
            }
            GfxRadialShading shading = new GfxRadialShading(x0A, y0A, r0A, x1A, y1A, r1A, t0A, t1A, funcsA, nFuncsA, zBooleanValue, extend1A);
            if (!shading.init(dict)) {
                return null;
            }
            return shading;
        }
        PDFError.error(-1, "Missing or invalid Coords in shading dictionary");
        return null;
    }

    float getCoordX0() {
        return this.f94x0;
    }

    float getCoordY0() {
        return this.f96y0;
    }

    float getCoordR0() {
        return this.f90r0;
    }

    float getCoordX1() {
        return this.f95x1;
    }

    float getCoordY1() {
        return this.f97y1;
    }

    float getCoordR1() {
        return this.f91r1;
    }

    float getDomain0() {
        return this.f92t0;
    }

    float getDomain1() {
        return this.f93t1;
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

    GfxRadialShading() {
    }

    @Override // com.cerience.reader.pdf.GfxShading
    public Object clone() {
        GfxRadialShading newObj = new GfxRadialShading();
        super.clone(newObj);
        newObj.f94x0 = this.f94x0;
        newObj.f96y0 = this.f96y0;
        newObj.f90r0 = this.f90r0;
        newObj.f95x1 = this.f95x1;
        newObj.f97y1 = this.f97y1;
        newObj.f91r1 = this.f91r1;
        newObj.f92t0 = this.f92t0;
        newObj.f93t1 = this.f93t1;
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
