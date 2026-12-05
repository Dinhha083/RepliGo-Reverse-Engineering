package com.cerience.reader.pdf;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
class IdentityFunction extends Function {
    IdentityFunction() {
        this.f56m = 32;
        this.f57n = 32;
        this.domain = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 32, 2);
        for (int i = 0; i < 32; i++) {
            this.domain[i][0] = 0.0d;
            this.domain[i][1] = 1.0d;
        }
        this.hasRange = false;
    }

    @Override // com.cerience.reader.pdf.Function
    int getType() {
        return -1;
    }

    @Override // com.cerience.reader.pdf.Function
    void transform(double[] in, double[] out) {
        for (int i = 0; i < 32; i++) {
            out[i] = in[i];
        }
    }

    @Override // com.cerience.reader.pdf.Function
    public Object clone() {
        IdentityFunction newObj = new IdentityFunction();
        super.clone(newObj);
        return newObj;
    }
}
