package com.cerience.reader.pdf;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
abstract class Function implements Cloneable {
    static final int maxInputs = 32;
    static final int maxOutputs = 32;
    protected double[][] domain;
    protected boolean hasRange;

    /* JADX INFO: renamed from: m */
    protected int f56m;

    /* JADX INFO: renamed from: n */
    protected int f57n;
    protected double[][] range;

    abstract int getType();

    abstract void transform(double[] dArr, double[] dArr2);

    Function() {
    }

    protected static Function parse(Object funcObj) {
        PDFDict dict;
        if (funcObj instanceof PDFStream) {
            dict = ((PDFStream) funcObj).getDict();
        } else {
            if (!(funcObj instanceof PDFDict)) {
                if (funcObj == "/Identity") {
                    return new IdentityFunction();
                }
                PDFError.error(-1, "Expected function dictionary or stream");
                return null;
            }
            dict = (PDFDict) funcObj;
        }
        Object obj1 = dict.lookup("/FunctionType");
        if (!(obj1 instanceof Integer)) {
            PDFError.error(-1, "Function type is missing or wrong type");
            return null;
        }
        int funcType = ((Integer) obj1).intValue();
        if (funcType == 0) {
            return SampledFunction.parse(funcObj, dict);
        }
        if (funcType == 2) {
            return ExponentialFunction.parse(funcObj, dict);
        }
        if (funcType == 3) {
            return StitchingFunction.parse(funcObj, dict);
        }
        if (funcType == 4) {
            return PostScriptFunction.parse(funcObj, dict);
        }
        PDFError.error(-1, "Unimplemented function type (" + funcType + ")");
        return null;
    }

    protected boolean init(PDFDict dict) {
        this.domain = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 32, 2);
        Object obj1 = dict.lookup("/Domain");
        if (!(obj1 instanceof PDFArray)) {
            PDFError.error(-1, "Function is missing domain");
            return false;
        }
        PDFArray a = (PDFArray) obj1;
        this.f56m = a.getLength() / 2;
        if (this.f56m > 32) {
            PDFError.error(-1, "Functions with more than 32 inputs are unsupported");
            return false;
        }
        for (int i = 0; i < this.f56m; i++) {
            Object obj2 = a.get(i * 2);
            if (!(obj2 instanceof Number)) {
                PDFError.error(-1, "Illegal value in function domain array");
                return false;
            }
            this.domain[i][0] = ((Number) obj2).doubleValue();
            Object obj3 = a.get((i * 2) + 1);
            if (!(obj3 instanceof Number)) {
                PDFError.error(-1, "Illegal value in function domain array");
                return false;
            }
            this.domain[i][1] = ((Number) obj3).doubleValue();
        }
        this.hasRange = false;
        this.f57n = 0;
        Object obj4 = dict.lookup("/Range");
        if (obj4 instanceof PDFArray) {
            this.range = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 32, 2);
            this.hasRange = true;
            PDFArray a2 = (PDFArray) obj4;
            this.f57n = a2.getLength() / 2;
            if (this.f57n > 32) {
                PDFError.error(-1, "Functions with more than 32 outputs are unsupported");
                return false;
            }
            for (int i2 = 0; i2 < this.f57n; i2++) {
                Object obj5 = a2.get(i2 * 2);
                if (!(obj5 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function range array");
                    return false;
                }
                this.range[i2][0] = ((Number) obj5).doubleValue();
                Object obj6 = a2.get((i2 * 2) + 1);
                if (!(obj6 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function range array");
                    return false;
                }
                this.range[i2][1] = ((Number) obj6).doubleValue();
            }
        }
        return true;
    }

    public Object clone() {
        return null;
    }

    protected void clone(Function newObj) {
        newObj.f56m = this.f56m;
        newObj.f57n = this.f57n;
        if (this.domain != null) {
            newObj.domain = (double[][]) this.domain.clone();
        }
        if (this.range != null) {
            newObj.range = (double[][]) this.range.clone();
        }
        newObj.hasRange = this.hasRange;
    }

    int getInputSize() {
        return this.f56m;
    }

    int getOutputSize() {
        return this.f57n;
    }

    double getDomainMin(int i) {
        return this.domain[i][0];
    }

    double getDomainMax(int i) {
        return this.domain[i][1];
    }

    double getRangeMin(int i) {
        return this.range[i][0];
    }

    double getRangeMax(int i) {
        return this.range[i][1];
    }

    boolean getHasRange() {
        return this.hasRange;
    }
}
