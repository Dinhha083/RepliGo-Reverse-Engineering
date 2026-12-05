package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class StitchingFunction extends Function {
    private double[] bounds;
    private double[] encode;
    private Function[] funcs;

    /* JADX INFO: renamed from: k */
    private int f154k;
    private double[] scale;

    static StitchingFunction parse(Object funcObj, PDFDict dict) {
        StitchingFunction func = new StitchingFunction();
        if (!func.init(dict)) {
            return null;
        }
        if (func.f56m != 1) {
            PDFError.error(-1, "Stitching function with more than one input");
            return null;
        }
        Object obj1 = dict.lookup("/Functions");
        if (!(obj1 instanceof PDFArray)) {
            PDFError.error(-1, "Missing 'Functions' entry in stitching function");
            return null;
        }
        PDFArray a = (PDFArray) obj1;
        func.f154k = a.getLength();
        func.funcs = new Function[func.f154k];
        func.bounds = new double[func.f154k + 1];
        func.encode = new double[func.f154k * 2];
        func.scale = new double[func.f154k];
        for (int i = 0; i < func.f154k; i++) {
            Function[] functionArr = func.funcs;
            Function function = Function.parse(a.get(i));
            functionArr[i] = function;
            if (function == null) {
                return null;
            }
            if (i > 0 && (func.funcs[i].getInputSize() != 1 || func.funcs[i].getOutputSize() != func.funcs[0].getOutputSize())) {
                PDFError.error(-1, "Incompatible subfunctions in stitching function");
                return null;
            }
        }
        Object obj2 = dict.lookup("/Bounds");
        if (!(obj2 instanceof PDFArray) || ((PDFArray) obj2).getLength() != func.f154k - 1) {
            PDFError.error(-1, "Missing or invalid 'Bounds' entry in stitching function");
            return null;
        }
        PDFArray a2 = (PDFArray) obj2;
        func.bounds[0] = func.domain[0][0];
        for (int i2 = 1; i2 < func.f154k; i2++) {
            Object obj3 = a2.get(i2 - 1);
            if (!(obj3 instanceof Number)) {
                PDFError.error(-1, "Invalid type in 'Bounds' array in stitching function");
                return null;
            }
            func.bounds[i2] = ((Number) obj3).doubleValue();
        }
        func.bounds[func.f154k] = func.domain[0][1];
        Object obj4 = dict.lookup("/Encode");
        if (!(obj4 instanceof PDFArray) || ((PDFArray) obj4).getLength() != func.f154k * 2) {
            PDFError.error(-1, "Missing or invalid 'Encode' entry in stitching function");
            return null;
        }
        PDFArray a3 = (PDFArray) obj4;
        for (int i3 = 0; i3 < func.f154k * 2; i3++) {
            Object obj5 = a3.get(i3);
            if (!(obj5 instanceof Number)) {
                PDFError.error(-1, "Invalid type in 'Encode' array in stitching function");
                return null;
            }
            func.encode[i3] = ((Number) obj5).doubleValue();
        }
        for (int i4 = 0; i4 < func.f154k; i4++) {
            if (func.bounds[i4] == func.bounds[i4 + 1]) {
                func.scale[i4] = 0.0d;
            } else {
                func.scale[i4] = (func.encode[(i4 * 2) + 1] - func.encode[i4 * 2]) / (func.bounds[i4 + 1] - func.bounds[i4]);
            }
        }
        return func;
    }

    StitchingFunction() {
    }

    @Override // com.cerience.reader.pdf.Function
    int getType() {
        return 3;
    }

    @Override // com.cerience.reader.pdf.Function
    void transform(double[] in, double[] out) {
        double[] x = new double[32];
        if (in[0] < this.domain[0][0]) {
            x[0] = this.domain[0][0];
        } else if (in[0] > this.domain[0][1]) {
            x[0] = this.domain[0][1];
        } else {
            x[0] = in[0];
        }
        int i = 0;
        while (i < this.f154k - 1 && x[0] >= this.bounds[i + 1]) {
            i++;
        }
        x[0] = this.encode[i * 2] + ((x[0] - this.bounds[i]) * this.scale[i]);
        this.funcs[i].transform(x, out);
    }

    int getNumFuncs() {
        return this.f154k;
    }

    Function getFunc(int i) {
        return this.funcs[i];
    }

    double[] getBounds() {
        return this.bounds;
    }

    double[] getEncode() {
        return this.encode;
    }

    double[] getScale() {
        return this.scale;
    }

    @Override // com.cerience.reader.pdf.Function
    public Object clone() {
        StitchingFunction newObj = new StitchingFunction();
        super.clone(newObj);
        newObj.f154k = this.f154k;
        newObj.funcs = new Function[this.funcs.length];
        for (int i = this.funcs.length - 1; i >= 0; i--) {
            if (this.funcs[i] != null) {
                newObj.funcs[i] = (Function) this.funcs[i].clone();
            }
        }
        newObj.bounds = (double[]) this.bounds.clone();
        newObj.encode = (double[]) this.encode.clone();
        newObj.scale = (double[]) this.scale.clone();
        return newObj;
    }
}
