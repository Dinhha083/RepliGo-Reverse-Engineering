package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxFunctionShading extends GfxShading {
    private Function[] funcs;
    private float[] matrix;
    private int nFuncs;

    /* JADX INFO: renamed from: x0 */
    private float f76x0;

    /* JADX INFO: renamed from: x1 */
    private float f77x1;

    /* JADX INFO: renamed from: y0 */
    private float f78y0;

    /* JADX INFO: renamed from: y1 */
    private float f79y1;

    GfxFunctionShading(float x0A, float y0A, float x1A, float y1A, float[] matrixA, Function[] funcsA, int nFuncsA) {
        super(1);
        this.f76x0 = x0A;
        this.f78y0 = y0A;
        this.f77x1 = x1A;
        this.f79y1 = y1A;
        this.matrix = matrixA;
        this.funcs = funcsA;
        this.nFuncs = nFuncsA;
    }

    static GfxFunctionShading parse(PDFDict dict) {
        int nFuncsA;
        float[] matrixA = new float[6];
        Function[] funcsA = new Function[32];
        float y0A = 0.0f;
        float x0A = 0.0f;
        float y1A = 1.0f;
        float x1A = 1.0f;
        Object obj1 = dict.lookup("/Domain");
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 4) {
            Object obj2 = ((PDFArray) obj1).get(0);
            if (obj2 instanceof Number) {
                x0A = ((Number) obj2).floatValue();
            }
            Object obj3 = ((PDFArray) obj1).get(1);
            if (obj3 instanceof Number) {
                x1A = ((Number) obj3).floatValue();
            }
            Object obj4 = ((PDFArray) obj1).get(2);
            if (obj4 instanceof Number) {
                y0A = ((Number) obj4).floatValue();
            }
            Object obj5 = ((PDFArray) obj1).get(3);
            if (obj5 instanceof Number) {
                y1A = ((Number) obj5).floatValue();
            }
        }
        matrixA[0] = 1.0f;
        matrixA[1] = 0.0f;
        matrixA[2] = 0.0f;
        matrixA[3] = 1.0f;
        matrixA[4] = 0.0f;
        matrixA[5] = 0.0f;
        Object obj6 = dict.lookup("/Matrix");
        if ((obj6 instanceof PDFArray) && ((PDFArray) obj6).getLength() == 6) {
            for (int i = 0; i < 6; i++) {
                Object obj7 = ((PDFArray) obj6).get(i);
                if (obj7 instanceof Number) {
                    matrixA[i] = ((Number) obj7).floatValue();
                }
            }
        }
        Object obj8 = dict.lookup("/Function");
        if (obj8 instanceof PDFArray) {
            nFuncsA = ((PDFArray) obj8).getLength();
            if (nFuncsA > 32) {
                PDFError.error(-1, "Invalid Function array in shading dictionary");
                return null;
            }
            for (int i2 = 0; i2 < nFuncsA; i2++) {
                Function function = Function.parse(((PDFArray) obj8).get(i2));
                funcsA[i2] = function;
                if (function == null) {
                    return null;
                }
            }
        } else {
            nFuncsA = 1;
            Function function2 = Function.parse(obj8);
            funcsA[0] = function2;
            if (function2 == null) {
                return null;
            }
        }
        GfxFunctionShading shading = new GfxFunctionShading(x0A, y0A, x1A, y1A, matrixA, funcsA, nFuncsA);
        if (!shading.init(dict)) {
            return null;
        }
        return shading;
    }

    float getDomainX0() {
        return this.f76x0;
    }

    float getDomainY0() {
        return this.f78y0;
    }

    float getDomainX1() {
        return this.f77x1;
    }

    float getDomainY1() {
        return this.f79y1;
    }

    float[] getMatrix() {
        return this.matrix;
    }

    int getNFuncs() {
        return this.nFuncs;
    }

    Function getFunc(int i) {
        return this.funcs[i];
    }

    GfxColor getColor(double x, double y) {
        double[] in = new double[2];
        double[] out = new double[32];
        GfxColor color = new GfxColor();
        for (int i = 0; i < 32; i++) {
            out[i] = 0.0d;
        }
        in[0] = x;
        in[1] = y;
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

    GfxFunctionShading() {
    }

    @Override // com.cerience.reader.pdf.GfxShading
    public Object clone() {
        GfxFunctionShading newObj = new GfxFunctionShading();
        super.clone(newObj);
        newObj.f76x0 = this.f76x0;
        newObj.f78y0 = this.f78y0;
        newObj.f77x1 = this.f77x1;
        newObj.f79y1 = this.f79y1;
        newObj.matrix = (float[]) this.matrix.clone();
        newObj.funcs = new Function[this.funcs.length];
        for (int i = this.funcs.length - 1; i >= 0; i--) {
            if (this.funcs[i] != null) {
                newObj.funcs[i] = (Function) this.funcs[i].clone();
            }
        }
        newObj.nFuncs = this.nFuncs;
        return newObj;
    }
}
