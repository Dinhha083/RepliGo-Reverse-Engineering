package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class ExponentialFunction extends Function {

    /* JADX INFO: renamed from: c0 */
    private double[] f49c0;

    /* JADX INFO: renamed from: c1 */
    private double[] f50c1;

    /* JADX INFO: renamed from: e */
    private double f51e;

    static ExponentialFunction parse(Object funcObj, PDFDict dict) {
        ExponentialFunction func = new ExponentialFunction();
        if (!func.init(dict)) {
            return null;
        }
        if (func.f56m != 1) {
            PDFError.error(-1, "Exponential function with more than one input");
            return null;
        }
        Object obj1 = dict.lookup("/C0");
        if (obj1 instanceof PDFArray) {
            PDFArray a = (PDFArray) obj1;
            if (func.hasRange && a.getLength() != func.f57n) {
                PDFError.error(-1, "Function's C0 array is wrong length");
                return null;
            }
            func.f57n = a.getLength();
            func.f49c0 = new double[func.f57n];
            for (int i = 0; i < func.f57n; i++) {
                Object obj2 = a.get(i);
                if (!(obj2 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function C0 array");
                    return null;
                }
                func.f49c0[i] = ((Number) obj2).doubleValue();
            }
        } else {
            if (func.hasRange && func.f57n != 1) {
                PDFError.error(-1, "Function's C0 array is wrong length");
                return null;
            }
            func.f57n = 1;
            func.f49c0 = new double[func.f57n];
            func.f49c0[0] = 0.0d;
        }
        func.f50c1 = new double[func.f57n];
        Object obj3 = dict.lookup("/C1");
        if (obj3 instanceof PDFArray) {
            PDFArray a2 = (PDFArray) obj3;
            if (a2.getLength() != func.f57n) {
                PDFError.error(-1, "Function's C1 array is wrong length");
                return null;
            }
            for (int i2 = 0; i2 < func.f57n; i2++) {
                Object obj4 = a2.get(i2);
                if (!(obj4 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function C1 array");
                    return null;
                }
                func.f50c1[i2] = ((Number) obj4).doubleValue();
            }
        } else {
            if (func.f57n != 1) {
                PDFError.error(-1, "Function's C1 array is wrong length");
                return null;
            }
            func.f50c1[0] = 1.0d;
        }
        Object obj5 = dict.lookup("/N");
        if (!(obj5 instanceof Number)) {
            PDFError.error(-1, "Function has missing or invalid N");
            return null;
        }
        func.f51e = ((Number) obj5).doubleValue();
        return func;
    }

    ExponentialFunction() {
    }

    @Override // com.cerience.reader.pdf.Function
    int getType() {
        return 2;
    }

    @Override // com.cerience.reader.pdf.Function
    void transform(double[] in, double[] out) {
        double x;
        if (in[0] < this.domain[0][0]) {
            x = this.domain[0][0];
        } else if (in[0] > this.domain[0][1]) {
            x = this.domain[0][1];
        } else {
            x = in[0];
        }
        for (int i = 0; i < this.f57n; i++) {
            out[i] = this.f49c0[i] + (Math.pow(x, this.f51e) * (this.f50c1[i] - this.f49c0[i]));
            if (this.hasRange) {
                if (out[i] < this.range[i][0]) {
                    out[i] = this.range[i][0];
                } else if (out[i] > this.range[i][1]) {
                    out[i] = this.range[i][1];
                }
            }
        }
    }

    double[] getC0() {
        return this.f49c0;
    }

    double[] getC1() {
        return this.f50c1;
    }

    double getE() {
        return this.f51e;
    }

    @Override // com.cerience.reader.pdf.Function
    public Object clone() {
        ExponentialFunction newObj = new ExponentialFunction();
        super.clone(newObj);
        newObj.f49c0 = (double[]) this.f49c0.clone();
        newObj.f50c1 = (double[]) this.f50c1.clone();
        newObj.f51e = this.f51e;
        return newObj;
    }
}
