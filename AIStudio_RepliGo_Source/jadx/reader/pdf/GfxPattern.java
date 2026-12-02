package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
abstract class GfxPattern implements Cloneable {
    private int type;

    GfxPattern(int typeA) {
        this.type = typeA;
    }

    static GfxPattern parse(Object obj) {
        Object obj1;
        if (obj instanceof PDFDict) {
            obj1 = ((PDFDict) obj).lookup("/PatternType");
        } else if (obj instanceof PDFStream) {
            obj1 = ((PDFStream) obj).getDict().lookup("/PatternType");
        } else {
            return null;
        }
        if ((obj1 instanceof Integer) && ((Integer) obj1).intValue() == 1) {
            GfxPattern pattern = GfxTilingPattern.parse2(obj);
            return pattern;
        }
        if (!(obj1 instanceof Integer) || ((Integer) obj1).intValue() != 2) {
            return null;
        }
        GfxPattern pattern2 = GfxShadingPattern.parse2(obj);
        return pattern2;
    }

    public Object clone() {
        return null;
    }

    GfxPattern() {
    }

    protected void clone(GfxPattern newObj) {
        newObj.type = this.type;
    }

    int getType() {
        return this.type;
    }
}
