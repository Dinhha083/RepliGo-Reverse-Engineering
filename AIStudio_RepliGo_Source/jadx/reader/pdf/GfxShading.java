package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
abstract class GfxShading implements Cloneable {
    private GfxColor background;
    private GfxBBox bbox;
    private GfxColorSpace colorSpace;
    private boolean hasBBox;
    private boolean hasBackground;
    private int type;

    GfxShading(int typeA) {
        this.type = typeA;
    }

    static GfxShading parse(Object obj) {
        PDFDict dict;
        if (obj instanceof PDFDict) {
            dict = (PDFDict) obj;
        } else {
            if (!(obj instanceof PDFStream)) {
                return null;
            }
            dict = ((PDFStream) obj).getDict();
        }
        Object obj1 = dict.lookup("/ShadingType");
        if (!(obj1 instanceof Integer)) {
            PDFError.error(-1, "Invalid ShadingType in shading dictionary");
            return null;
        }
        int typeA = ((Integer) obj1).intValue();
        switch (typeA) {
            case 1:
                return GfxFunctionShading.parse(dict);
            case 2:
                GfxShading shading = GfxAxialShading.parse(dict);
                return shading;
            case 3:
                GfxShading shading2 = GfxRadialShading.parse(dict);
                return shading2;
            case 4:
                if (obj instanceof PDFStream) {
                    return GfxGouraudTriangleShading.parse(4, dict, (PDFStream) obj);
                }
                PDFError.error(-1, "Invalid Type 4 shading object");
                return null;
            case 5:
                if (obj instanceof PDFStream) {
                    return GfxGouraudTriangleShading.parse(5, dict, (PDFStream) obj);
                }
                PDFError.error(-1, "Invalid Type 5 shading object");
                return null;
            case 6:
                if (obj instanceof PDFStream) {
                    return GfxPatchMeshShading.parse(6, dict, (PDFStream) obj);
                }
                PDFError.error(-1, "Invalid Type 6 shading object");
                return null;
            case 7:
                if (obj instanceof PDFStream) {
                    return GfxPatchMeshShading.parse(7, dict, (PDFStream) obj);
                }
                PDFError.error(-1, "Invalid Type 7 shading object");
                return null;
            default:
                PDFError.error(-1, "Unimplemented shading type " + typeA);
                return null;
        }
    }

    boolean init(PDFDict dict) {
        GfxColorSpace gfxColorSpace = GfxColorSpace.parse(dict.lookup("/ColorSpace"));
        this.colorSpace = gfxColorSpace;
        if (gfxColorSpace == null) {
            PDFError.error(-1, "Bad color space in shading dictionary");
            return false;
        }
        this.background = new GfxColor();
        this.hasBackground = false;
        Object obj1 = dict.lookup("/Background");
        if (obj1 instanceof PDFArray) {
            PDFArray a = (PDFArray) obj1;
            if (a.getLength() == this.colorSpace.getNComps()) {
                this.hasBackground = true;
                for (int i = 0; i < this.colorSpace.getNComps(); i++) {
                    Object obj2 = a.get(i);
                    if (obj2 instanceof Number) {
                        this.background.f70c[i] = GfxColor.dblToCol(((Number) obj2).doubleValue());
                    }
                }
            } else {
                PDFError.error(-1, "Bad Background in shading dictionary");
            }
        }
        float yMax = 0.0f;
        float xMax = 0.0f;
        float yMin = 0.0f;
        float xMin = 0.0f;
        this.hasBBox = false;
        Object obj3 = dict.lookup("/BBox");
        if (obj3 instanceof PDFArray) {
            PDFArray a2 = (PDFArray) obj3;
            if (a2.getLength() == 4) {
                Object obj4 = a2.get(0);
                if (obj4 instanceof Number) {
                    xMin = ((Number) obj4).floatValue();
                }
                Object obj5 = a2.get(1);
                if (obj5 instanceof Number) {
                    yMin = ((Number) obj5).floatValue();
                }
                Object obj6 = a2.get(2);
                if (obj6 instanceof Number) {
                    xMax = ((Number) obj6).floatValue();
                }
                Object obj7 = a2.get(3);
                if (obj7 instanceof Number) {
                    yMax = ((Number) obj7).floatValue();
                }
                this.hasBBox = true;
                this.bbox = new GfxBBox(xMin, yMin, xMax, yMax);
            } else {
                PDFError.error(-1, "Bad BBox in shading dictionary");
            }
        }
        return true;
    }

    public Object clone() {
        return null;
    }

    GfxShading() {
    }

    protected void clone(GfxShading newObj) {
        newObj.type = this.type;
        newObj.colorSpace = (GfxColorSpace) this.colorSpace.clone();
        newObj.background = (GfxColor) this.background.clone();
        newObj.hasBackground = this.hasBackground;
        if (this.bbox != null) {
            newObj.bbox = (GfxBBox) this.bbox.clone();
        }
        newObj.hasBBox = this.hasBBox;
    }

    int getType() {
        return this.type;
    }

    GfxColorSpace getColorSpace() {
        return this.colorSpace;
    }

    GfxColor getBackground() {
        return this.background;
    }

    boolean getHasBackground() {
        return this.hasBackground;
    }

    GfxBBox getBBox() {
        return this.bbox;
    }

    boolean getHasBBox() {
        return this.hasBBox;
    }
}
