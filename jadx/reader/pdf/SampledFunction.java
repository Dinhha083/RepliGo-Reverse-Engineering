package com.cerience.reader.pdf;

import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
class SampledFunction extends Function {
    static final int sampledFuncMaxInputs = 16;
    private double[][] decode;
    private double[][] encode;
    private int[] idxMul;
    private double[] inputMul;
    double[] sBuf;
    private int[] sampleSize;
    private double[] samples;

    static SampledFunction parse(Object funcObj, PDFDict dict) {
        int s;
        int bufferPtr;
        SampledFunction func = new SampledFunction();
        if (!func.init(dict)) {
            return null;
        }
        if (!func.hasRange) {
            PDFError.error(-1, "Type 0 function is missing range");
            return null;
        }
        if (func.f56m > 16) {
            PDFError.error(-1, "Sampled functions with more than 16 inputs are unsupported");
            return null;
        }
        func.sBuf = new double[1 << func.f56m];
        if (!(funcObj instanceof PDFStream)) {
            PDFError.error(-1, "Type 0 function isn't a stream");
            return null;
        }
        PDFStream str = (PDFStream) funcObj;
        func.sampleSize = new int[func.f56m];
        Object obj1 = dict.lookup("/Size");
        if (!(obj1 instanceof PDFArray) || ((PDFArray) obj1).getLength() != func.f56m) {
            PDFError.error(-1, "Function has missing or invalid size array");
            return null;
        }
        PDFArray a = (PDFArray) obj1;
        for (int i = 0; i < func.f56m; i++) {
            Object obj2 = a.get(i);
            if (!(obj2 instanceof Integer)) {
                PDFError.error(-1, "Illegal value in function size array");
                return null;
            }
            func.sampleSize[i] = ((Integer) obj2).intValue();
        }
        func.idxMul = new int[func.f56m];
        func.idxMul[0] = func.f57n;
        for (int i2 = 1; i2 < func.f56m; i2++) {
            func.idxMul[i2] = func.idxMul[i2 - 1] * func.sampleSize[i2 - 1];
        }
        Object obj3 = dict.lookup("/BitsPerSample");
        if (!(obj3 instanceof Integer)) {
            PDFError.error(-1, "Function has missing or invalid BitsPerSample");
            return null;
        }
        int sampleBits = ((Integer) obj3).intValue();
        double sampleMul = 1.0d / (Math.pow(2.0d, sampleBits) - 1.0d);
        func.encode = (double[][]) Array.newInstance((Class<?>) Double.TYPE, func.f56m, 2);
        Object obj4 = dict.lookup("/Encode");
        if ((obj4 instanceof PDFArray) && ((PDFArray) obj4).getLength() == func.f56m * 2) {
            PDFArray a2 = (PDFArray) obj4;
            for (int i3 = 0; i3 < func.f56m; i3++) {
                Object obj5 = a2.get(i3 * 2);
                if (!(obj5 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function encode array");
                    return null;
                }
                func.encode[i3][0] = ((Number) obj5).doubleValue();
                Object obj6 = a2.get((i3 * 2) + 1);
                if (!(obj6 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function encode array");
                    return null;
                }
                func.encode[i3][1] = ((Number) obj6).doubleValue();
            }
        } else {
            for (int i4 = 0; i4 < func.f56m; i4++) {
                func.encode[i4][0] = 0.0d;
                func.encode[i4][1] = func.sampleSize[i4] - 1;
            }
        }
        func.inputMul = new double[func.f56m];
        for (int i5 = 0; i5 < func.f56m; i5++) {
            func.inputMul[i5] = (func.encode[i5][1] - func.encode[i5][0]) / (func.domain[i5][1] - func.domain[i5][0]);
        }
        func.decode = (double[][]) Array.newInstance((Class<?>) Double.TYPE, func.f57n, 2);
        Object obj7 = dict.lookup("/Decode");
        if ((obj7 instanceof PDFArray) && ((PDFArray) obj7).getLength() == func.f57n * 2) {
            PDFArray a3 = (PDFArray) obj7;
            for (int i6 = 0; i6 < func.f57n; i6++) {
                Object obj8 = a3.get(i6 * 2);
                if (!(obj8 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function decode array");
                    return null;
                }
                func.decode[i6][0] = ((Number) obj8).doubleValue();
                Object obj9 = a3.get((i6 * 2) + 1);
                if (!(obj9 instanceof Number)) {
                    PDFError.error(-1, "Illegal value in function decode array");
                    return null;
                }
                func.decode[i6][1] = ((Number) obj9).doubleValue();
            }
        } else {
            for (int i7 = 0; i7 < func.f57n; i7++) {
                func.decode[i7][0] = func.range[i7][0];
                func.decode[i7][1] = func.range[i7][1];
            }
        }
        int nSamples = func.f57n;
        for (int i8 = 0; i8 < func.f56m; i8++) {
            nSamples *= func.sampleSize[i8];
        }
        func.samples = new double[nSamples];
        int buf = 0;
        int bits = 0;
        int bitMask = (1 << sampleBits) - 1;
        str.reset();
        int bufferSize = ((nSamples * sampleBits) + 7) / 8;
        byte[] buffer = new byte[bufferSize];
        try {
            str.read(buffer, 0, bufferSize);
        } catch (IOException e) {
        }
        int i9 = 0;
        int bufferPtr2 = 0;
        while (i9 < nSamples) {
            if (sampleBits == 8) {
                bufferPtr = bufferPtr2 + 1;
                s = buffer[bufferPtr2] & UnsignedBytes.MAX_VALUE;
            } else if (sampleBits == 16) {
                int bufferPtr3 = bufferPtr2 + 1;
                int s2 = buffer[bufferPtr2] & UnsignedBytes.MAX_VALUE;
                s = (s2 << 8) + (buffer[bufferPtr3] & UnsignedBytes.MAX_VALUE);
                bufferPtr = bufferPtr3 + 1;
            } else if (sampleBits == 32) {
                int bufferPtr4 = bufferPtr2 + 1;
                int s3 = buffer[bufferPtr2] & UnsignedBytes.MAX_VALUE;
                int bufferPtr5 = bufferPtr4 + 1;
                int s4 = (s3 << 8) + (buffer[bufferPtr4] & UnsignedBytes.MAX_VALUE);
                int bufferPtr6 = bufferPtr5 + 1;
                s = (((s4 << 8) + (buffer[bufferPtr5] & UnsignedBytes.MAX_VALUE)) << 8) + (buffer[bufferPtr6] & UnsignedBytes.MAX_VALUE);
                bufferPtr = bufferPtr6 + 1;
            } else {
                while (bits < sampleBits) {
                    buf = (buf << 8) | (buffer[bufferPtr2] & UnsignedBytes.MAX_VALUE);
                    bits += 8;
                    bufferPtr2++;
                }
                s = (buf >> (bits - sampleBits)) & bitMask;
                bits -= sampleBits;
                bufferPtr = bufferPtr2;
            }
            func.samples[i9] = ((double) s) * sampleMul;
            i9++;
            bufferPtr2 = bufferPtr;
        }
        str.close();
        return func;
    }

    SampledFunction() {
    }

    @Override // com.cerience.reader.pdf.Function
    int getType() {
        return 0;
    }

    @Override // com.cerience.reader.pdf.Function
    void transform(double[] in, double[] out) {
        int[][] e = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.f56m, 2);
        double[] efrac0 = new double[this.f56m];
        double[] efrac1 = new double[this.f56m];
        for (int i = 0; i < this.f56m; i++) {
            double x = ((in[i] - this.domain[i][0]) * this.inputMul[i]) + this.encode[i][0];
            if (x < 0.0d) {
                x = 0.0d;
            } else if (x > this.sampleSize[i] - 1) {
                x = this.sampleSize[i] - 1;
            }
            e[i][0] = (int) x;
            int[] iArr = e[i];
            int i2 = e[i][0] + 1;
            iArr[1] = i2;
            if (i2 >= this.sampleSize[i]) {
                e[i][1] = e[i][0];
            }
            efrac1[i] = x - ((double) e[i][0]);
            efrac0[i] = 1.0d - efrac1[i];
        }
        for (int i3 = 0; i3 < this.f57n; i3++) {
            for (int j = 0; j < (1 << this.f56m); j++) {
                int idx = i3;
                int k = 0;
                int t = j;
                while (k < this.f56m) {
                    idx += this.idxMul[k] * e[k][t & 1];
                    k++;
                    t >>= 1;
                }
                this.sBuf[j] = this.samples[idx];
            }
            int j2 = 0;
            int t2 = 1 << this.f56m;
            while (j2 < this.f56m) {
                for (int k2 = 0; k2 < t2; k2 += 2) {
                    this.sBuf[k2 >> 1] = (efrac0[j2] * this.sBuf[k2]) + (efrac1[j2] * this.sBuf[k2 + 1]);
                }
                j2++;
                t2 >>= 1;
            }
            out[i3] = (this.sBuf[0] * (this.decode[i3][1] - this.decode[i3][0])) + this.decode[i3][0];
            if (out[i3] < this.range[i3][0]) {
                out[i3] = this.range[i3][0];
            } else if (out[i3] > this.range[i3][1]) {
                out[i3] = this.range[i3][1];
            }
        }
    }

    int getSampleSize(int i) {
        return this.sampleSize[i];
    }

    double getEncodeMin(int i) {
        return this.encode[i][0];
    }

    double getEncodeMax(int i) {
        return this.encode[i][1];
    }

    double getDecodeMin(int i) {
        return this.decode[i][0];
    }

    double getDecodeMax(int i) {
        return this.decode[i][1];
    }

    double[] getSamples() {
        return this.samples;
    }

    @Override // com.cerience.reader.pdf.Function
    public Object clone() {
        SampledFunction newObj = new SampledFunction();
        super.clone(newObj);
        newObj.sampleSize = (int[]) this.sampleSize.clone();
        newObj.encode = (double[][]) this.encode.clone();
        newObj.decode = (double[][]) this.decode.clone();
        newObj.inputMul = (double[]) this.inputMul.clone();
        newObj.idxMul = (int[]) this.idxMul.clone();
        newObj.samples = (double[]) this.samples.clone();
        newObj.sBuf = (double[]) this.sBuf.clone();
        return newObj;
    }
}
