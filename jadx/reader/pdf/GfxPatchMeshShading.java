package com.cerience.reader.pdf;

import java.lang.reflect.Array;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class GfxPatchMeshShading extends GfxShading {
    private Function[] funcs;
    int nComps;
    private int nFuncs;
    private Vector<GfxPatch> patches;

    static class GfxPatch {

        /* JADX INFO: renamed from: x */
        float[][] f85x = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 4);

        /* JADX INFO: renamed from: y */
        float[][] f86y = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 4);
        double[][][] color = (double[][][]) Array.newInstance((Class<?>) Double.TYPE, 2, 2, 32);

        GfxPatch() {
            this.color[0][0] = new double[32];
            this.color[0][1] = new double[32];
            this.color[1][0] = new double[32];
            this.color[1][1] = new double[32];
        }
    }

    GfxPatchMeshShading(int typeA, Vector<GfxPatch> patchesA, int nCompsA, Function[] funcsA, int nFuncsA) {
        super(typeA);
        this.patches = patchesA;
        this.funcs = funcsA;
        this.nComps = nCompsA;
        this.nFuncs = nFuncsA;
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0959  */
    /* JADX WARN: Code duplicated, block: B:103:0x0b3f A[LOOP:9: B:101:0x0b3b->B:103:0x0b3f, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:104:0x0bb4  */
    /* JADX WARN: Code duplicated, block: B:106:0x0bb9  */
    /* JADX WARN: Code duplicated, block: B:109:0x0dbf A[LOOP:10: B:107:0x0dbb->B:109:0x0dbf, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:110:0x0e26  */
    /* JADX WARN: Code duplicated, block: B:113:0x108c A[LOOP:11: B:111:0x1088->B:113:0x108c, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:114:0x1101  */
    /* JADX WARN: Code duplicated, block: B:117:0x1367 A[LOOP:12: B:115:0x1363->B:117:0x1367, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:118:0x13dc  */
    /* JADX WARN: Code duplicated, block: B:121:0x1642 A[LOOP:13: B:119:0x163e->B:121:0x1642, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:129:0x01c8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:130:0x0251 A[DONT_GENERATE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:139:0x0251 A[DONT_GENERATE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:66:0x0244  */
    /* JADX WARN: Code duplicated, block: B:68:0x024e  */
    /* JADX WARN: Code duplicated, block: B:88:0x02b6  */
    /* JADX WARN: Code duplicated, block: B:91:0x043c A[LOOP:6: B:89:0x0438->B:91:0x043c, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:92:0x04a3  */
    /* JADX WARN: Code duplicated, block: B:95:0x0689 A[LOOP:7: B:93:0x0685->B:95:0x0689, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:96:0x06fe  */
    /* JADX WARN: Code duplicated, block: B:99:0x08e4 A[LOOP:8: B:97:0x08e0->B:99:0x08e4, LOOP_END] */
    static GfxPatchMeshShading parse(int typeA, PDFDict dict, PDFStream str) {
        int nFuncsA;
        int nPts;
        int nColors;
        GfxPatch patch;
        int j;
        int j2;
        int j3;
        int j4;
        int j5;
        int j6;
        int j7;
        int j8;
        Long cI;
        Long xI;
        Long yI;
        Function[] funcsA = new Function[32];
        float[] cMin = new float[32];
        float[] cMax = new float[32];
        float[] cMul = new float[32];
        float[] x = new float[16];
        float[] y = new float[16];
        float[][] c = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 32);
        Object obj1 = dict.lookup("/BitsPerCoordinate");
        if (obj1 instanceof Integer) {
            int coordBits = ((Integer) obj1).intValue();
            Object obj2 = dict.lookup("/BitsPerComponent");
            if (obj2 instanceof Integer) {
                int compBits = ((Integer) obj2).intValue();
                Object obj3 = dict.lookup("/BitsPerFlag");
                if (obj3 instanceof Integer) {
                    int flagBits = ((Integer) obj3).intValue();
                    Object obj4 = dict.lookup("/Decode");
                    if ((obj4 instanceof PDFArray) && ((PDFArray) obj4).getLength() >= 6) {
                        float xMin = ((Number) ((PDFArray) obj4).get(0)).floatValue();
                        float xMax = ((Number) ((PDFArray) obj4).get(1)).floatValue();
                        float xMul = (float) (((double) (xMax - xMin)) / (Math.pow(2.0d, coordBits) - 1.0d));
                        float yMin = ((Number) ((PDFArray) obj4).get(2)).floatValue();
                        float yMax = ((Number) ((PDFArray) obj4).get(3)).floatValue();
                        float yMul = (float) (((double) (yMax - yMin)) / (Math.pow(2.0d, coordBits) - 1.0d));
                        int i = 0;
                        while ((i * 2) + 5 < ((PDFArray) obj4).getLength() && i < 32) {
                            cMin[i] = ((Number) ((PDFArray) obj4).get((i * 2) + 4)).floatValue();
                            cMax[i] = ((Number) ((PDFArray) obj4).get((i * 2) + 5)).floatValue();
                            cMul[i] = (cMax[i] - cMin[i]) / ((1 << compBits) - 1);
                            i++;
                        }
                        int nCompsA = i;
                        Object obj5 = dict.lookup("/Function");
                        if (obj5 != null) {
                            if (obj5 instanceof PDFArray) {
                                nFuncsA = ((PDFArray) obj5).getLength();
                                if (nFuncsA > 32) {
                                    PDFError.error(-1, "Invalid Function array in shading dictionary");
                                    return null;
                                }
                                for (int i2 = 0; i2 < nFuncsA; i2++) {
                                    Object obj6 = ((PDFArray) obj5).get(i2);
                                    Function function = Function.parse(obj6);
                                    funcsA[i2] = function;
                                    if (function == null) {
                                        return null;
                                    }
                                }
                            } else {
                                nFuncsA = 1;
                                Function function2 = Function.parse(obj5);
                                funcsA[0] = function2;
                                if (function2 == null) {
                                    return null;
                                }
                            }
                        } else {
                            nFuncsA = 0;
                        }
                        Vector<GfxPatch> patchesA = new Vector<>();
                        GfxShadingBitBuf bitBuf = new GfxShadingBitBuf(str);
                        while (true) {
                            Long flagI = bitBuf.getBits(flagBits);
                            if (flagI != null) {
                                int flag = (int) flagI.longValue();
                                if (typeA == 6) {
                                    switch (flag) {
                                        case 0:
                                            nPts = 12;
                                            nColors = 4;
                                            break;
                                        default:
                                            nPts = 8;
                                            nColors = 2;
                                            break;
                                    }
                                } else {
                                    switch (flag) {
                                        case 0:
                                            nPts = 16;
                                            nColors = 4;
                                            break;
                                        default:
                                            nPts = 12;
                                            nColors = 2;
                                            break;
                                    }
                                }
                                int i3 = 0;
                                while (i3 < nPts && (xI = bitBuf.getBits(coordBits)) != null && (yI = bitBuf.getBits(coordBits)) != null) {
                                    x[i3] = (xI.floatValue() * xMul) + xMin;
                                    y[i3] = (yI.floatValue() * yMul) + yMin;
                                    i3++;
                                }
                                if (i3 >= nPts) {
                                    for (int i4 = 0; i4 < nColors; i4++) {
                                        int j9 = 0;
                                        while (j9 < nCompsA && (cI = bitBuf.getBits(compBits)) != null) {
                                            c[i4][j9] = cMin[j9] + (cMul[j9] * cI.floatValue());
                                            j9++;
                                        }
                                        if (j9 < nCompsA) {
                                            if (i4 >= nColors) {
                                                patch = new GfxPatch();
                                                if (typeA == 6) {
                                                    switch (flag) {
                                                        case 0:
                                                            patch.f85x[0][0] = x[0];
                                                            patch.f86y[0][0] = y[0];
                                                            patch.f85x[0][1] = x[1];
                                                            patch.f86y[0][1] = y[1];
                                                            patch.f85x[0][2] = x[2];
                                                            patch.f86y[0][2] = y[2];
                                                            patch.f85x[0][3] = x[3];
                                                            patch.f86y[0][3] = y[3];
                                                            patch.f85x[1][3] = x[4];
                                                            patch.f86y[1][3] = y[4];
                                                            patch.f85x[2][3] = x[5];
                                                            patch.f86y[2][3] = y[5];
                                                            patch.f85x[3][3] = x[6];
                                                            patch.f86y[3][3] = y[6];
                                                            patch.f85x[3][2] = x[7];
                                                            patch.f86y[3][2] = y[7];
                                                            patch.f85x[3][1] = x[8];
                                                            patch.f86y[3][1] = y[8];
                                                            patch.f85x[3][0] = x[9];
                                                            patch.f86y[3][0] = y[9];
                                                            patch.f85x[2][0] = x[10];
                                                            patch.f86y[2][0] = y[10];
                                                            patch.f85x[1][0] = x[11];
                                                            patch.f86y[1][0] = y[11];
                                                            for (j8 = 0; j8 < nCompsA; j8++) {
                                                                patch.color[0][0][j8] = c[0][j8];
                                                                patch.color[0][1][j8] = c[1][j8];
                                                                patch.color[1][1][j8] = c[2][j8];
                                                                patch.color[1][0][j8] = c[3][j8];
                                                            }
                                                            break;
                                                        case 1:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[0][3];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[0][3];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[1][3];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[1][3];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[2][3];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[2][3];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[3][3];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[3][3];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            for (j7 = 0; j7 < nCompsA; j7++) {
                                                                patch.color[0][0][j7] = patchesA.lastElement().color[0][1][j7];
                                                                patch.color[0][1][j7] = patchesA.lastElement().color[1][1][j7];
                                                                patch.color[1][1][j7] = c[0][j7];
                                                                patch.color[1][0][j7] = c[1][j7];
                                                            }
                                                            break;
                                                        case 2:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[3][3];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[3][3];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[3][2];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[3][2];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[3][1];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[3][1];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[3][0];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[3][0];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            for (j6 = 0; j6 < nCompsA; j6++) {
                                                                patch.color[0][0][j6] = patchesA.lastElement().color[1][1][j6];
                                                                patch.color[0][1][j6] = patchesA.lastElement().color[1][0][j6];
                                                                patch.color[1][1][j6] = c[0][j6];
                                                                patch.color[1][0][j6] = c[1][j6];
                                                            }
                                                            break;
                                                        case 3:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[3][0];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[3][0];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[2][0];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[2][0];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[1][0];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[1][0];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[0][0];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[0][0];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            for (j5 = 0; j5 < nCompsA; j5++) {
                                                                patch.color[0][1][j5] = patchesA.lastElement().color[1][0][j5];
                                                                patch.color[0][1][j5] = patchesA.lastElement().color[0][0][j5];
                                                                patch.color[1][1][j5] = c[0][j5];
                                                                patch.color[1][0][j5] = c[1][j5];
                                                            }
                                                            break;
                                                    }
                                                } else {
                                                    switch (flag) {
                                                        case 0:
                                                            patch.f85x[0][0] = x[0];
                                                            patch.f86y[0][0] = y[0];
                                                            patch.f85x[0][1] = x[1];
                                                            patch.f86y[0][1] = y[1];
                                                            patch.f85x[0][2] = x[2];
                                                            patch.f86y[0][2] = y[2];
                                                            patch.f85x[0][3] = x[3];
                                                            patch.f86y[0][3] = y[3];
                                                            patch.f85x[1][3] = x[4];
                                                            patch.f86y[1][3] = y[4];
                                                            patch.f85x[2][3] = x[5];
                                                            patch.f86y[2][3] = y[5];
                                                            patch.f85x[3][3] = x[6];
                                                            patch.f86y[3][3] = y[6];
                                                            patch.f85x[3][2] = x[7];
                                                            patch.f86y[3][2] = y[7];
                                                            patch.f85x[3][1] = x[8];
                                                            patch.f86y[3][1] = y[8];
                                                            patch.f85x[3][0] = x[9];
                                                            patch.f86y[3][0] = y[9];
                                                            patch.f85x[2][0] = x[10];
                                                            patch.f86y[2][0] = y[10];
                                                            patch.f85x[1][0] = x[11];
                                                            patch.f86y[1][0] = y[11];
                                                            patch.f85x[1][1] = x[12];
                                                            patch.f86y[1][1] = y[12];
                                                            patch.f85x[1][2] = x[13];
                                                            patch.f86y[1][2] = y[13];
                                                            patch.f85x[2][2] = x[14];
                                                            patch.f86y[2][2] = y[14];
                                                            patch.f85x[2][1] = x[15];
                                                            patch.f86y[2][1] = y[15];
                                                            for (j4 = 0; j4 < nCompsA; j4++) {
                                                                patch.color[0][0][j4] = c[0][j4];
                                                                patch.color[0][1][j4] = c[1][j4];
                                                                patch.color[1][1][j4] = c[2][j4];
                                                                patch.color[1][0][j4] = c[3][j4];
                                                            }
                                                            break;
                                                        case 1:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[0][3];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[0][3];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[1][3];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[1][3];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[2][3];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[2][3];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[3][3];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[3][3];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            patch.f85x[1][1] = x[8];
                                                            patch.f86y[1][1] = y[8];
                                                            patch.f85x[1][2] = x[9];
                                                            patch.f86y[1][2] = y[9];
                                                            patch.f85x[2][2] = x[10];
                                                            patch.f86y[2][2] = y[10];
                                                            patch.f85x[2][1] = x[11];
                                                            patch.f86y[2][1] = y[11];
                                                            for (j3 = 0; j3 < nCompsA; j3++) {
                                                                patch.color[0][0][j3] = patchesA.lastElement().color[0][1][j3];
                                                                patch.color[0][1][j3] = patchesA.lastElement().color[1][1][j3];
                                                                patch.color[1][1][j3] = c[0][j3];
                                                                patch.color[1][0][j3] = c[1][j3];
                                                            }
                                                            break;
                                                        case 2:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[3][3];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[3][3];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[3][2];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[3][2];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[3][1];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[3][1];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[3][0];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[3][0];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            patch.f85x[1][1] = x[8];
                                                            patch.f86y[1][1] = y[8];
                                                            patch.f85x[1][2] = x[9];
                                                            patch.f86y[1][2] = y[9];
                                                            patch.f85x[2][2] = x[10];
                                                            patch.f86y[2][2] = y[10];
                                                            patch.f85x[2][1] = x[11];
                                                            patch.f86y[2][1] = y[11];
                                                            for (j2 = 0; j2 < nCompsA; j2++) {
                                                                patch.color[0][0][j2] = patchesA.lastElement().color[1][1][j2];
                                                                patch.color[0][1][j2] = patchesA.lastElement().color[1][0][j2];
                                                                patch.color[1][1][j2] = c[0][j2];
                                                                patch.color[1][0][j2] = c[1][j2];
                                                            }
                                                            break;
                                                        case 3:
                                                            patch.f85x[0][0] = patchesA.lastElement().f85x[3][0];
                                                            patch.f86y[0][0] = patchesA.lastElement().f86y[3][0];
                                                            patch.f85x[0][1] = patchesA.lastElement().f85x[2][0];
                                                            patch.f86y[0][1] = patchesA.lastElement().f86y[2][0];
                                                            patch.f85x[0][2] = patchesA.lastElement().f85x[1][0];
                                                            patch.f86y[0][2] = patchesA.lastElement().f86y[1][0];
                                                            patch.f85x[0][3] = patchesA.lastElement().f85x[0][0];
                                                            patch.f86y[0][3] = patchesA.lastElement().f86y[0][0];
                                                            patch.f85x[1][3] = x[0];
                                                            patch.f86y[1][3] = y[0];
                                                            patch.f85x[2][3] = x[1];
                                                            patch.f86y[2][3] = y[1];
                                                            patch.f85x[3][3] = x[2];
                                                            patch.f86y[3][3] = y[2];
                                                            patch.f85x[3][2] = x[3];
                                                            patch.f86y[3][2] = y[3];
                                                            patch.f85x[3][1] = x[4];
                                                            patch.f86y[3][1] = y[4];
                                                            patch.f85x[3][0] = x[5];
                                                            patch.f86y[3][0] = y[5];
                                                            patch.f85x[2][0] = x[6];
                                                            patch.f86y[2][0] = y[6];
                                                            patch.f85x[1][0] = x[7];
                                                            patch.f86y[1][0] = y[7];
                                                            patch.f85x[1][1] = x[8];
                                                            patch.f86y[1][1] = y[8];
                                                            patch.f85x[1][2] = x[9];
                                                            patch.f86y[1][2] = y[9];
                                                            patch.f85x[2][2] = x[10];
                                                            patch.f86y[2][2] = y[10];
                                                            patch.f85x[2][1] = x[11];
                                                            patch.f86y[2][1] = y[11];
                                                            for (j = 0; j < nCompsA; j++) {
                                                                patch.color[0][0][j] = patchesA.lastElement().color[1][0][j];
                                                                patch.color[0][1][j] = patchesA.lastElement().color[0][0][j];
                                                                patch.color[1][1][j] = c[0][j];
                                                                patch.color[1][0][j] = c[1][j];
                                                            }
                                                            break;
                                                    }
                                                }
                                                patchesA.add(patch);
                                                bitBuf.flushBits();
                                            }
                                        }
                                    }
                                    if (i4 >= nColors) {
                                        patch = new GfxPatch();
                                        if (typeA == 6) {
                                            switch (flag) {
                                                case 0:
                                                    patch.f85x[0][0] = x[0];
                                                    patch.f86y[0][0] = y[0];
                                                    patch.f85x[0][1] = x[1];
                                                    patch.f86y[0][1] = y[1];
                                                    patch.f85x[0][2] = x[2];
                                                    patch.f86y[0][2] = y[2];
                                                    patch.f85x[0][3] = x[3];
                                                    patch.f86y[0][3] = y[3];
                                                    patch.f85x[1][3] = x[4];
                                                    patch.f86y[1][3] = y[4];
                                                    patch.f85x[2][3] = x[5];
                                                    patch.f86y[2][3] = y[5];
                                                    patch.f85x[3][3] = x[6];
                                                    patch.f86y[3][3] = y[6];
                                                    patch.f85x[3][2] = x[7];
                                                    patch.f86y[3][2] = y[7];
                                                    patch.f85x[3][1] = x[8];
                                                    patch.f86y[3][1] = y[8];
                                                    patch.f85x[3][0] = x[9];
                                                    patch.f86y[3][0] = y[9];
                                                    patch.f85x[2][0] = x[10];
                                                    patch.f86y[2][0] = y[10];
                                                    patch.f85x[1][0] = x[11];
                                                    patch.f86y[1][0] = y[11];
                                                    while (j8 < nCompsA) {
                                                        patch.color[0][0][j8] = c[0][j8];
                                                        patch.color[0][1][j8] = c[1][j8];
                                                        patch.color[1][1][j8] = c[2][j8];
                                                        patch.color[1][0][j8] = c[3][j8];
                                                    }
                                                    break;
                                                case 1:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[0][3];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[0][3];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[1][3];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[1][3];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[2][3];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[2][3];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[3][3];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[3][3];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    while (j7 < nCompsA) {
                                                        patch.color[0][0][j7] = patchesA.lastElement().color[0][1][j7];
                                                        patch.color[0][1][j7] = patchesA.lastElement().color[1][1][j7];
                                                        patch.color[1][1][j7] = c[0][j7];
                                                        patch.color[1][0][j7] = c[1][j7];
                                                    }
                                                    break;
                                                case 2:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[3][3];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[3][3];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[3][2];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[3][2];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[3][1];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[3][1];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[3][0];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[3][0];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    while (j6 < nCompsA) {
                                                        patch.color[0][0][j6] = patchesA.lastElement().color[1][1][j6];
                                                        patch.color[0][1][j6] = patchesA.lastElement().color[1][0][j6];
                                                        patch.color[1][1][j6] = c[0][j6];
                                                        patch.color[1][0][j6] = c[1][j6];
                                                    }
                                                    break;
                                                case 3:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[3][0];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[3][0];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[2][0];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[2][0];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[1][0];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[1][0];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[0][0];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[0][0];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    while (j5 < nCompsA) {
                                                        patch.color[0][1][j5] = patchesA.lastElement().color[1][0][j5];
                                                        patch.color[0][1][j5] = patchesA.lastElement().color[0][0][j5];
                                                        patch.color[1][1][j5] = c[0][j5];
                                                        patch.color[1][0][j5] = c[1][j5];
                                                    }
                                                    break;
                                            }
                                        } else {
                                            switch (flag) {
                                                case 0:
                                                    patch.f85x[0][0] = x[0];
                                                    patch.f86y[0][0] = y[0];
                                                    patch.f85x[0][1] = x[1];
                                                    patch.f86y[0][1] = y[1];
                                                    patch.f85x[0][2] = x[2];
                                                    patch.f86y[0][2] = y[2];
                                                    patch.f85x[0][3] = x[3];
                                                    patch.f86y[0][3] = y[3];
                                                    patch.f85x[1][3] = x[4];
                                                    patch.f86y[1][3] = y[4];
                                                    patch.f85x[2][3] = x[5];
                                                    patch.f86y[2][3] = y[5];
                                                    patch.f85x[3][3] = x[6];
                                                    patch.f86y[3][3] = y[6];
                                                    patch.f85x[3][2] = x[7];
                                                    patch.f86y[3][2] = y[7];
                                                    patch.f85x[3][1] = x[8];
                                                    patch.f86y[3][1] = y[8];
                                                    patch.f85x[3][0] = x[9];
                                                    patch.f86y[3][0] = y[9];
                                                    patch.f85x[2][0] = x[10];
                                                    patch.f86y[2][0] = y[10];
                                                    patch.f85x[1][0] = x[11];
                                                    patch.f86y[1][0] = y[11];
                                                    patch.f85x[1][1] = x[12];
                                                    patch.f86y[1][1] = y[12];
                                                    patch.f85x[1][2] = x[13];
                                                    patch.f86y[1][2] = y[13];
                                                    patch.f85x[2][2] = x[14];
                                                    patch.f86y[2][2] = y[14];
                                                    patch.f85x[2][1] = x[15];
                                                    patch.f86y[2][1] = y[15];
                                                    while (j4 < nCompsA) {
                                                        patch.color[0][0][j4] = c[0][j4];
                                                        patch.color[0][1][j4] = c[1][j4];
                                                        patch.color[1][1][j4] = c[2][j4];
                                                        patch.color[1][0][j4] = c[3][j4];
                                                    }
                                                    break;
                                                case 1:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[0][3];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[0][3];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[1][3];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[1][3];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[2][3];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[2][3];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[3][3];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[3][3];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    patch.f85x[1][1] = x[8];
                                                    patch.f86y[1][1] = y[8];
                                                    patch.f85x[1][2] = x[9];
                                                    patch.f86y[1][2] = y[9];
                                                    patch.f85x[2][2] = x[10];
                                                    patch.f86y[2][2] = y[10];
                                                    patch.f85x[2][1] = x[11];
                                                    patch.f86y[2][1] = y[11];
                                                    while (j3 < nCompsA) {
                                                        patch.color[0][0][j3] = patchesA.lastElement().color[0][1][j3];
                                                        patch.color[0][1][j3] = patchesA.lastElement().color[1][1][j3];
                                                        patch.color[1][1][j3] = c[0][j3];
                                                        patch.color[1][0][j3] = c[1][j3];
                                                    }
                                                    break;
                                                case 2:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[3][3];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[3][3];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[3][2];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[3][2];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[3][1];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[3][1];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[3][0];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[3][0];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    patch.f85x[1][1] = x[8];
                                                    patch.f86y[1][1] = y[8];
                                                    patch.f85x[1][2] = x[9];
                                                    patch.f86y[1][2] = y[9];
                                                    patch.f85x[2][2] = x[10];
                                                    patch.f86y[2][2] = y[10];
                                                    patch.f85x[2][1] = x[11];
                                                    patch.f86y[2][1] = y[11];
                                                    while (j2 < nCompsA) {
                                                        patch.color[0][0][j2] = patchesA.lastElement().color[1][1][j2];
                                                        patch.color[0][1][j2] = patchesA.lastElement().color[1][0][j2];
                                                        patch.color[1][1][j2] = c[0][j2];
                                                        patch.color[1][0][j2] = c[1][j2];
                                                    }
                                                    break;
                                                case 3:
                                                    patch.f85x[0][0] = patchesA.lastElement().f85x[3][0];
                                                    patch.f86y[0][0] = patchesA.lastElement().f86y[3][0];
                                                    patch.f85x[0][1] = patchesA.lastElement().f85x[2][0];
                                                    patch.f86y[0][1] = patchesA.lastElement().f86y[2][0];
                                                    patch.f85x[0][2] = patchesA.lastElement().f85x[1][0];
                                                    patch.f86y[0][2] = patchesA.lastElement().f86y[1][0];
                                                    patch.f85x[0][3] = patchesA.lastElement().f85x[0][0];
                                                    patch.f86y[0][3] = patchesA.lastElement().f86y[0][0];
                                                    patch.f85x[1][3] = x[0];
                                                    patch.f86y[1][3] = y[0];
                                                    patch.f85x[2][3] = x[1];
                                                    patch.f86y[2][3] = y[1];
                                                    patch.f85x[3][3] = x[2];
                                                    patch.f86y[3][3] = y[2];
                                                    patch.f85x[3][2] = x[3];
                                                    patch.f86y[3][2] = y[3];
                                                    patch.f85x[3][1] = x[4];
                                                    patch.f86y[3][1] = y[4];
                                                    patch.f85x[3][0] = x[5];
                                                    patch.f86y[3][0] = y[5];
                                                    patch.f85x[2][0] = x[6];
                                                    patch.f86y[2][0] = y[6];
                                                    patch.f85x[1][0] = x[7];
                                                    patch.f86y[1][0] = y[7];
                                                    patch.f85x[1][1] = x[8];
                                                    patch.f86y[1][1] = y[8];
                                                    patch.f85x[1][2] = x[9];
                                                    patch.f86y[1][2] = y[9];
                                                    patch.f85x[2][2] = x[10];
                                                    patch.f86y[2][2] = y[10];
                                                    patch.f85x[2][1] = x[11];
                                                    patch.f86y[2][1] = y[11];
                                                    while (j < nCompsA) {
                                                        patch.color[0][0][j] = patchesA.lastElement().color[1][0][j];
                                                        patch.color[0][1][j] = patchesA.lastElement().color[0][0][j];
                                                        patch.color[1][1][j] = c[0][j];
                                                        patch.color[1][0][j] = c[1][j];
                                                    }
                                                    break;
                                            }
                                        }
                                        patchesA.add(patch);
                                        bitBuf.flushBits();
                                    }
                                }
                            }
                        }
                        bitBuf.close();
                        if (typeA == 6) {
                            for (int i5 = 0; i5 < patchesA.size(); i5++) {
                                GfxPatch patch2 = patchesA.get(i5);
                                patch2.f85x[1][1] = ((((((-4.0f) * patch2.f85x[0][0]) + (6.0f * (patch2.f85x[0][1] + patch2.f85x[1][0]))) - (2.0f * (patch2.f85x[0][3] + patch2.f85x[3][0]))) + (3.0f * (patch2.f85x[3][1] + patch2.f85x[1][3]))) - patch2.f85x[3][3]) / 9.0f;
                                patch2.f86y[1][1] = ((((((-4.0f) * patch2.f86y[0][0]) + (6.0f * (patch2.f86y[0][1] + patch2.f86y[1][0]))) - (2.0f * (patch2.f86y[0][3] + patch2.f86y[3][0]))) + (3.0f * (patch2.f86y[3][1] + patch2.f86y[1][3]))) - patch2.f86y[3][3]) / 9.0f;
                                patch2.f85x[1][2] = ((((((-4.0f) * patch2.f85x[0][3]) + (6.0f * (patch2.f85x[0][2] + patch2.f85x[1][3]))) - (2.0f * (patch2.f85x[0][0] + patch2.f85x[3][3]))) + (3.0f * (patch2.f85x[3][2] + patch2.f85x[1][0]))) - patch2.f85x[3][0]) / 9.0f;
                                patch2.f86y[1][2] = ((((((-4.0f) * patch2.f86y[0][3]) + (6.0f * (patch2.f86y[0][2] + patch2.f86y[1][3]))) - (2.0f * (patch2.f86y[0][0] + patch2.f86y[3][3]))) + (3.0f * (patch2.f86y[3][2] + patch2.f86y[1][0]))) - patch2.f86y[3][0]) / 9.0f;
                                patch2.f85x[2][1] = ((((((-4.0f) * patch2.f85x[3][0]) + (6.0f * (patch2.f85x[3][1] + patch2.f85x[2][0]))) - (2.0f * (patch2.f85x[3][3] + patch2.f85x[0][0]))) + (3.0f * (patch2.f85x[0][1] + patch2.f85x[2][3]))) - patch2.f85x[0][3]) / 9.0f;
                                patch2.f86y[2][1] = ((((((-4.0f) * patch2.f86y[3][0]) + (6.0f * (patch2.f86y[3][1] + patch2.f86y[2][0]))) - (2.0f * (patch2.f86y[3][3] + patch2.f86y[0][0]))) + (3.0f * (patch2.f86y[0][1] + patch2.f86y[2][3]))) - patch2.f86y[0][3]) / 9.0f;
                                patch2.f85x[2][2] = ((((((-4.0f) * patch2.f85x[3][3]) + (6.0f * (patch2.f85x[3][2] + patch2.f85x[2][3]))) - (2.0f * (patch2.f85x[3][0] + patch2.f85x[0][3]))) + (3.0f * (patch2.f85x[0][2] + patch2.f85x[2][0]))) - patch2.f85x[0][0]) / 9.0f;
                                patch2.f86y[2][2] = ((((((-4.0f) * patch2.f86y[3][3]) + (6.0f * (patch2.f86y[3][2] + patch2.f86y[2][3]))) - (2.0f * (patch2.f86y[3][0] + patch2.f86y[0][3]))) + (3.0f * (patch2.f86y[0][2] + patch2.f86y[2][0]))) - patch2.f86y[0][0]) / 9.0f;
                            }
                        }
                        GfxPatchMeshShading shading = new GfxPatchMeshShading(typeA, patchesA, nCompsA, funcsA, nFuncsA);
                        if (!shading.init(dict)) {
                            return null;
                        }
                        return shading;
                    }
                    PDFError.error(-1, "Missing or invalid Decode array in shading dictionary");
                    return null;
                }
                PDFError.error(-1, "Missing or invalid BitsPerFlag in shading dictionary");
                return null;
            }
            PDFError.error(-1, "Missing or invalid BitsPerComponent in shading dictionary");
            return null;
        }
        PDFError.error(-1, "Missing or invalid BitsPerCoordinate in shading dictionary");
        return null;
    }

    int getNComps() {
        return this.nComps;
    }

    int getNPatches() {
        return this.patches.size();
    }

    GfxPatch getPatch(int i) {
        return this.patches.get(i);
    }

    GfxColor getColor(double[] in) {
        double[] c = new double[32];
        GfxColor out = new GfxColor();
        if (this.nFuncs > 0) {
            for (int i = 0; i < this.nFuncs; i++) {
                this.funcs[i].transform(in, c);
            }
            for (int i2 = 0; i2 < 32; i2++) {
                out.f70c[i2] = GfxColor.dblToCol(c[i2]);
            }
        } else {
            for (int i3 = 0; i3 < 32; i3++) {
                out.f70c[i3] = GfxColor.dblToCol(in[i3]);
            }
        }
        return out;
    }

    GfxPatchMeshShading() {
    }

    @Override // com.cerience.reader.pdf.GfxShading
    public Object clone() {
        GfxPatchMeshShading newObj = new GfxPatchMeshShading();
        super.clone(newObj);
        newObj.patches = new Vector<>(this.patches.capacity());
        int n = this.patches.size();
        for (int i = 0; i < n; i++) {
            GfxPatch patch = this.patches.get(i);
            GfxPatch newPatch = new GfxPatch();
            newPatch.f85x = (float[][]) patch.f85x.clone();
            newPatch.f86y = (float[][]) patch.f86y.clone();
            newPatch.color[0][0] = (double[]) patch.color[0][0].clone();
            newPatch.color[0][1] = (double[]) patch.color[0][1].clone();
            newPatch.color[1][0] = (double[]) patch.color[1][0].clone();
            newPatch.color[1][1] = (double[]) patch.color[1][1].clone();
            newObj.patches.add(newPatch);
        }
        newObj.funcs = new Function[this.funcs.length];
        for (int i2 = this.funcs.length - 1; i2 >= 0; i2--) {
            if (this.funcs[i2] != null) {
                newObj.funcs[i2] = (Function) this.funcs[i2].clone();
            }
        }
        newObj.nFuncs = this.nFuncs;
        return newObj;
    }
}
