package com.cerience.reader.pdf;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class GfxGouraudTriangleShading extends GfxShading {
    private Function[] funcs;
    private int nFuncs;
    private Vector<Integer>[] triangles;
    private Vector<GfxGouraudVertex> vertices;

    public static class GfxGouraudVertex {
        GfxColor color;

        /* JADX INFO: renamed from: x */
        float f80x;

        /* JADX INFO: renamed from: y */
        float f81y;
    }

    GfxGouraudTriangleShading(int typeA, Vector<GfxGouraudVertex> verticesA, Vector<Integer>[] vectorArr, Function[] funcsA, int nFuncsA) {
        super(typeA);
        this.vertices = verticesA;
        this.triangles = vectorArr;
        this.funcs = funcsA;
        this.nFuncs = nFuncsA;
    }

    static GfxGouraudTriangleShading parse(int typeA, PDFDict dict, PDFStream str) {
        int nFuncsA;
        Long xI;
        Long yI;
        Long cI;
        Function[] funcsA = new Function[32];
        float[] cMin = new float[32];
        float[] cMax = new float[32];
        float[] cMul = new float[32];
        Vector[] trianglesA = new Vector[3];
        int[] c = new int[32];
        Object obj1 = dict.lookup("/BitsPerCoordinate");
        if (obj1 instanceof Integer) {
            int coordBits = ((Integer) obj1).intValue();
            Object obj2 = dict.lookup("/BitsPerComponent");
            if (obj2 instanceof Integer) {
                int compBits = ((Integer) obj2).intValue();
                int vertsPerRow = 0;
                int flagBits = 0;
                if (typeA == 4) {
                    Object obj3 = dict.lookup("/BitsPerFlag");
                    if (obj3 instanceof Integer) {
                        flagBits = ((Integer) obj3).intValue();
                    } else {
                        PDFError.error(-1, "Missing or invalid BitsPerFlag in shading dictionary");
                        return null;
                    }
                } else {
                    Object obj4 = dict.lookup("/VerticesPerRow");
                    if (obj4 instanceof Integer) {
                        vertsPerRow = ((Integer) obj4).intValue();
                    } else {
                        PDFError.error(-1, "Missing or invalid VerticesPerRow in shading dictionary");
                        return null;
                    }
                }
                Object obj5 = dict.lookup("/Decode");
                if ((obj5 instanceof PDFArray) && ((PDFArray) obj5).getLength() >= 6) {
                    float xMin = ((Number) ((PDFArray) obj5).get(0)).floatValue();
                    float xMax = ((Number) ((PDFArray) obj5).get(1)).floatValue();
                    float xMul = (float) (((double) (xMax - xMin)) / (Math.pow(2.0d, coordBits) - 1.0d));
                    float yMin = ((Number) ((PDFArray) obj5).get(2)).floatValue();
                    float yMax = ((Number) ((PDFArray) obj5).get(3)).floatValue();
                    float yMul = (float) (((double) (yMax - yMin)) / (Math.pow(2.0d, coordBits) - 1.0d));
                    int i = 0;
                    while ((i * 2) + 5 < ((PDFArray) obj5).getLength() && i < 32) {
                        cMin[i] = ((Number) ((PDFArray) obj5).get((i * 2) + 4)).floatValue();
                        cMax[i] = ((Number) ((PDFArray) obj5).get((i * 2) + 5)).floatValue();
                        cMul[i] = (cMax[i] - cMin[i]) / ((1 << compBits) - 1);
                        i++;
                    }
                    int nComps = i;
                    Object obj6 = dict.lookup("/Function");
                    if (obj6 != null) {
                        if (obj6 instanceof PDFArray) {
                            nFuncsA = ((PDFArray) obj6).getLength();
                            if (nFuncsA > 32) {
                                PDFError.error(-1, "Invalid Function array in shading dictionary");
                                return null;
                            }
                            for (int i2 = 0; i2 < nFuncsA; i2++) {
                                Object obj7 = ((PDFArray) obj6).get(i2);
                                Function function = Function.parse(obj7);
                                funcsA[i2] = function;
                                if (function == null) {
                                    return null;
                                }
                            }
                        } else {
                            nFuncsA = 1;
                            Function function2 = Function.parse(obj6);
                            funcsA[0] = function2;
                            if (function2 == null) {
                                return null;
                            }
                        }
                    } else {
                        nFuncsA = 0;
                    }
                    Vector<GfxGouraudVertex> verticesA = new Vector<>();
                    trianglesA[0] = new Vector();
                    trianglesA[1] = new Vector();
                    trianglesA[2] = new Vector();
                    int state = 0;
                    int flag = 0;
                    GfxShadingBitBuf bitBuf = new GfxShadingBitBuf(str);
                    while (true) {
                        if (typeA == 4) {
                            Long flagI = bitBuf.getBits(flagBits);
                            if (flagI != null) {
                                flag = (int) flagI.longValue();
                                xI = bitBuf.getBits(coordBits);
                                if (xI == null) {
                                    break;
                                }
                                break;
                                break;
                            }
                            break;
                        }
                        xI = bitBuf.getBits(coordBits);
                        if (xI == null || (yI = bitBuf.getBits(coordBits)) == null) {
                            break;
                        }
                        int i3 = 0;
                        while (i3 < nComps && (cI = bitBuf.getBits(compBits)) != null) {
                            c[i3] = (int) cI.longValue();
                            i3++;
                        }
                        if (i3 < nComps) {
                            break;
                        }
                        GfxGouraudVertex v = new GfxGouraudVertex();
                        v.f80x = (xI.floatValue() * xMul) + xMin;
                        v.f81y = (yI.floatValue() * yMul) + yMin;
                        v.color = new GfxColor();
                        for (int i4 = 0; i4 < nComps; i4++) {
                            v.color.f70c[i4] = GfxColor.dblToCol(((double) cMin[i4]) + (((double) cMul[i4]) * ((double) c[i4])));
                        }
                        verticesA.add(v);
                        bitBuf.flushBits();
                        if (typeA == 4) {
                            if (state == 0 || state == 1) {
                                state++;
                            } else if (state == 2 || flag > 0) {
                                if (state == 2) {
                                    trianglesA[0].add(new Integer(verticesA.size() - 3));
                                    trianglesA[1].add(new Integer(verticesA.size() - 2));
                                    trianglesA[2].add(new Integer(verticesA.size() - 1));
                                    state++;
                                } else if (flag == 1) {
                                    trianglesA[0].add((Integer) trianglesA[1].get(trianglesA[2].size() - 1));
                                    trianglesA[1].add((Integer) trianglesA[2].get(trianglesA[2].size() - 1));
                                    trianglesA[2].add(new Integer(verticesA.size() - 1));
                                } else {
                                    trianglesA[0].add((Integer) trianglesA[0].get(trianglesA[2].size() - 1));
                                    trianglesA[1].add((Integer) trianglesA[2].get(trianglesA[2].size() - 1));
                                    trianglesA[2].add(new Integer(verticesA.size() - 1));
                                }
                            } else {
                                state = 1;
                            }
                        }
                    }
                    bitBuf.close();
                    if (typeA == 5) {
                        int nRows = verticesA.size() / vertsPerRow;
                        for (int i5 = 0; i5 < nRows - 1; i5++) {
                            for (int j = 0; j < vertsPerRow - 1; j++) {
                                trianglesA[0].add(new Integer((i5 * vertsPerRow) + j));
                                trianglesA[1].add(new Integer((i5 * vertsPerRow) + j + 1));
                                trianglesA[2].add(new Integer(((i5 + 1) * vertsPerRow) + j));
                                trianglesA[0].add(new Integer((i5 * vertsPerRow) + j + 1));
                                trianglesA[1].add(new Integer(((i5 + 1) * vertsPerRow) + j));
                                trianglesA[2].add(new Integer(((i5 + 1) * vertsPerRow) + j + 1));
                            }
                        }
                    }
                    GfxGouraudTriangleShading shading = new GfxGouraudTriangleShading(typeA, verticesA, trianglesA, funcsA, nFuncsA);
                    if (!shading.init(dict)) {
                        return null;
                    }
                    return shading;
                }
                PDFError.error(-1, "Missing or invalid Decode array in shading dictionary");
                return null;
            }
            PDFError.error(-1, "Missing or invalid BitsPerComponent in shading dictionary");
            return null;
        }
        PDFError.error(-1, "Missing or invalid BitsPerCoordinate in shading dictionary");
        return null;
    }

    int getNTriangles() {
        return this.triangles[0].size();
    }

    float getTriangleX(int tri, int vtx) {
        int i = this.triangles[vtx].get(tri).intValue();
        return this.vertices.get(i).f80x;
    }

    float getTriangleY(int tri, int vtx) {
        int i = this.triangles[vtx].get(tri).intValue();
        return this.vertices.get(i).f81y;
    }

    GfxColor getTriangleColor(int tri, int vtx) {
        double[] in = new double[1];
        double[] out = new double[32];
        int i = this.triangles[vtx].get(tri).intValue();
        GfxColor col1 = this.vertices.get(i).color;
        if (this.nFuncs == 0) {
            return col1;
        }
        if (this.nFuncs == 1) {
            in[0] = GfxColor.colToDbl(col1.f70c[0]);
            this.funcs[0].transform(in, out);
            GfxColor col2 = new GfxColor();
            for (int i2 = 0; i2 < 32; i2++) {
                col2.f70c[i2] = GfxColor.dblToCol(out[i2]);
            }
            return col2;
        }
        in[0] = GfxColor.colToDbl(col1.f70c[0]);
        GfxColor col3 = new GfxColor();
        for (int i3 = 0; i3 < this.nFuncs; i3++) {
            this.funcs[i3].transform(in, out);
            col3.f70c[i3] = GfxColor.dblToCol(out[0]);
        }
        return col3;
    }

    GfxGouraudTriangleShading() {
    }

    @Override // com.cerience.reader.pdf.GfxShading
    public Object clone() {
        GfxGouraudTriangleShading newObj = new GfxGouraudTriangleShading();
        super.clone(newObj);
        newObj.vertices = new Vector<>(this.vertices.capacity());
        int n = this.vertices.size();
        for (int i = 0; i < n; i++) {
            newObj.vertices.add(this.vertices.get(i));
        }
        newObj.triangles = new Vector[this.triangles.length];
        for (int i2 = 0; i2 < this.triangles.length; i2++) {
            Vector<Integer> v1 = this.triangles[i2];
            Vector<Integer> v2 = new Vector<>(v1.capacity());
            int n2 = v1.size();
            for (int j = 0; j < n2; j++) {
                Integer temp = v1.elementAt(j);
                v2.add(new Integer(temp.intValue()));
            }
            newObj.triangles[i2] = v2;
        }
        newObj.funcs = new Function[this.funcs.length];
        for (int i3 = this.funcs.length - 1; i3 >= 0; i3--) {
            if (this.funcs[i3] != null) {
                newObj.funcs[i3] = (Function) this.funcs[i3].clone();
            }
        }
        newObj.nFuncs = this.nFuncs;
        return newObj;
    }
}
