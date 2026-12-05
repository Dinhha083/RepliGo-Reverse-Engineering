package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxTilingPattern extends GfxPattern {
    private float[] bbox;
    private PDFStream contentStream;
    private float[] matrix;
    private int paintType;
    private PDFDict resDict;
    private int tilingType;
    private float xStep;
    private float yStep;

    static GfxTilingPattern parse2(Object patObj) {
        int paintTypeA;
        int tilingTypeA;
        float xStepA;
        float yStepA;
        PDFDict resDictA;
        float[] bboxA = new float[4];
        float[] matrixA = new float[6];
        if (!(patObj instanceof PDFStream)) {
            return null;
        }
        PDFDict dict = ((PDFStream) patObj).getDict();
        Object obj1 = dict.lookup("/PaintType");
        if (obj1 instanceof Integer) {
            paintTypeA = ((Integer) obj1).intValue();
        } else {
            paintTypeA = 1;
            PDFError.error(-1, "Invalid or missing PaintType in pattern");
        }
        Object obj2 = dict.lookup("/TilingType");
        if (obj2 instanceof Integer) {
            tilingTypeA = ((Integer) obj2).intValue();
        } else {
            tilingTypeA = 1;
            PDFError.error(-1, "Invalid or missing TilingType in pattern");
        }
        bboxA[1] = 0.0f;
        bboxA[0] = 0.0f;
        bboxA[3] = 1.0f;
        bboxA[2] = 1.0f;
        Object obj3 = dict.lookup("/BBox");
        if ((obj3 instanceof PDFArray) && ((PDFArray) obj3).getLength() == 4) {
            for (int i = 0; i < 4; i++) {
                Object obj4 = ((PDFArray) obj3).get(i);
                if (obj4 instanceof Number) {
                    bboxA[i] = ((Number) obj4).floatValue();
                }
            }
        } else {
            PDFError.error(-1, "Invalid or missing BBox in pattern");
        }
        Object obj5 = dict.lookup("/XStep");
        if (obj5 instanceof Number) {
            xStepA = ((Number) obj5).floatValue();
        } else {
            xStepA = 1.0f;
            PDFError.error(-1, "Invalid or missing XStep in pattern");
        }
        Object obj6 = dict.lookup("/YStep");
        if (obj6 instanceof Number) {
            yStepA = ((Number) obj6).floatValue();
        } else {
            yStepA = 1.0f;
            PDFError.error(-1, "Invalid or missing YStep in pattern");
        }
        Object obj7 = dict.lookup("/Resources");
        if (obj7 instanceof PDFDict) {
            resDictA = (PDFDict) obj7;
        } else {
            resDictA = null;
            PDFError.error(-1, "Invalid or missing Resources in pattern");
        }
        matrixA[0] = 1.0f;
        matrixA[1] = 0.0f;
        matrixA[2] = 0.0f;
        matrixA[3] = 1.0f;
        matrixA[4] = 0.0f;
        matrixA[5] = 0.0f;
        Object obj8 = dict.lookup("/Matrix");
        if ((obj8 instanceof PDFArray) && ((PDFArray) obj8).getLength() == 6) {
            for (int i2 = 0; i2 < 6; i2++) {
                Object obj9 = ((PDFArray) obj8).get(i2);
                if (obj9 instanceof Number) {
                    matrixA[i2] = ((Number) obj9).floatValue();
                }
            }
        }
        return new GfxTilingPattern(paintTypeA, tilingTypeA, bboxA, xStepA, yStepA, resDictA, matrixA, (PDFStream) patObj);
    }

    GfxTilingPattern(int paintTypeA, int tilingTypeA, float[] bboxA, float xStepA, float yStepA, PDFDict resDictA, float[] matrixA, PDFStream contentStreamA) {
        super(1);
        this.bbox = new float[4];
        this.matrix = new float[6];
        this.paintType = paintTypeA;
        this.tilingType = tilingTypeA;
        for (int i = 0; i < 4; i++) {
            this.bbox[i] = bboxA[i];
        }
        this.xStep = xStepA;
        this.yStep = yStepA;
        this.resDict = resDictA;
        for (int i2 = 0; i2 < 6; i2++) {
            this.matrix[i2] = matrixA[i2];
        }
        this.contentStream = contentStreamA;
    }

    int getPaintType() {
        return this.paintType;
    }

    int getTilingType() {
        return this.tilingType;
    }

    float[] getBBox() {
        return this.bbox;
    }

    float getXStep() {
        return this.xStep;
    }

    float getYStep() {
        return this.yStep;
    }

    PDFDict getResDict() {
        return this.resDict;
    }

    float[] getMatrix() {
        return this.matrix;
    }

    PDFStream getContentStream() {
        return this.contentStream;
    }

    GfxTilingPattern() {
        this.bbox = new float[4];
        this.matrix = new float[6];
    }

    @Override // com.cerience.reader.pdf.GfxPattern
    public Object clone() {
        GfxTilingPattern newObj = new GfxTilingPattern();
        super.clone(newObj);
        newObj.paintType = this.paintType;
        newObj.tilingType = this.tilingType;
        newObj.bbox = (float[]) this.bbox.clone();
        newObj.xStep = this.xStep;
        newObj.yStep = this.yStep;
        newObj.resDict = this.resDict;
        newObj.matrix = (float[]) this.matrix.clone();
        newObj.contentStream = this.contentStream;
        return newObj;
    }
}
