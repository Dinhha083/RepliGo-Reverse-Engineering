package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxShadingPattern extends GfxPattern {
    private float[] matrix;
    private GfxShading shading;

    static GfxShadingPattern parse2(Object patObj) {
        float[] matrixA = new float[6];
        if (!(patObj instanceof PDFDict)) {
            return null;
        }
        PDFDict dict = (PDFDict) patObj;
        GfxShading shadingA = GfxShading.parse(dict.lookup("/Shading"));
        if (shadingA == null) {
            return null;
        }
        matrixA[0] = 1.0f;
        matrixA[1] = 0.0f;
        matrixA[2] = 0.0f;
        matrixA[3] = 1.0f;
        matrixA[4] = 0.0f;
        matrixA[5] = 0.0f;
        Object obj1 = dict.lookup("/Matrix");
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 6) {
            for (int i = 0; i < 6; i++) {
                Object obj2 = ((PDFArray) obj1).get(i);
                if (obj2 instanceof Number) {
                    matrixA[i] = ((Number) obj2).floatValue();
                }
            }
        }
        return new GfxShadingPattern(shadingA, matrixA);
    }

    GfxShadingPattern(GfxShading shadingA, float[] matrixA) {
        super(2);
        this.matrix = new float[6];
        this.shading = shadingA;
        for (int i = 0; i < 6; i++) {
            this.matrix[i] = matrixA[i];
        }
    }

    GfxShading getShading() {
        return this.shading;
    }

    float[] getMatrix() {
        return this.matrix;
    }

    GfxShadingPattern() {
        this.matrix = new float[6];
    }

    @Override // com.cerience.reader.pdf.GfxPattern
    public Object clone() {
        GfxShadingPattern newObj = new GfxShadingPattern();
        super.clone(newObj);
        newObj.shading = (GfxShading) this.shading.clone();
        newObj.matrix = (float[]) this.matrix.clone();
        return newObj;
    }
}
