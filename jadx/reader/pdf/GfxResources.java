package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class GfxResources {
    private boolean bNoImages;
    private PDFDict colorSpaceDict;
    private GfxDeviceCMYKColorSpace deviceCMYKColorSpace;
    private GfxDeviceGrayColorSpace deviceGrayColorSpace;
    private GfxDeviceRGBColorSpace deviceRGBColorSpace;
    private GfxFontDict fonts;
    private PDFDict gStateDict;
    private GfxResources next;
    private PDFDict patternDict;
    private PDFDict shadingDict;
    private PDFDict xObjDict;
    private XRef xref;

    GfxResources(XRef xrefA, PDFDict resDict, GfxResources nextA, OutputDev out, int startPercent, int stopPercent) {
        this.xref = xrefA;
        this.fonts = null;
        this.xObjDict = null;
        this.colorSpaceDict = null;
        this.patternDict = null;
        this.shadingDict = null;
        this.gStateDict = null;
        this.bNoImages = false;
        if (resDict != null) {
            if (out != null && stopPercent > 0) {
                out.updateProgress(6, startPercent + 3);
            }
            Object obj1 = resDict.lookupNF("/Font");
            if (obj1 instanceof PDFRef) {
                Object obj2 = this.xref.fetch((PDFRef) obj1);
                if (obj2 instanceof PDFDict) {
                    this.fonts = new GfxFontDict(this.xref, (PDFRef) obj1, (PDFDict) obj2, out, Math.min(startPercent + 3, stopPercent), stopPercent);
                }
            } else if (obj1 instanceof PDFDict) {
                this.fonts = new GfxFontDict(this.xref, null, (PDFDict) obj1, out, Math.min(startPercent + 3, stopPercent), stopPercent);
            }
            Object obj3 = resDict.lookup("/XObject");
            if (obj3 instanceof PDFDict) {
                this.xObjDict = (PDFDict) obj3;
                if (this.xObjDict.size() >= 50) {
                    this.bNoImages = true;
                }
            }
            Object obj4 = resDict.lookup("/ColorSpace");
            if (obj4 instanceof PDFDict) {
                this.colorSpaceDict = (PDFDict) obj4;
            }
            Object obj5 = resDict.lookup("/Pattern");
            if (obj5 instanceof PDFDict) {
                this.patternDict = (PDFDict) obj5;
            }
            Object obj6 = resDict.lookup("/Shading");
            if (obj6 instanceof PDFDict) {
                this.shadingDict = (PDFDict) obj6;
            }
            Object obj7 = resDict.lookup("/ExtGState");
            if (obj7 instanceof PDFDict) {
                this.gStateDict = (PDFDict) obj7;
            }
        }
        this.next = nextA;
    }

    GfxFont lookupFont(String name) {
        GfxFont font;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.fonts != null && (font = resPtr.fonts.lookup(name)) != null) {
                return font;
            }
        }
        PDFError.error(-1, "Unknown font tag '" + name + "'");
        return null;
    }

    Object lookupXObject(String name) {
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.xObjDict != null) {
                Object obj1 = resPtr.xObjDict.lookupNF(name);
                if (obj1 instanceof PDFRef) {
                    PDFRef r = (PDFRef) obj1;
                    Object xObj = this.xref.objCacheGet(r.getNum());
                    if (xObj != null) {
                        return xObj;
                    }
                    Object xObj2 = this.xref.fetch(r);
                    this.xref.objCachePut(r.getNum(), xObj2);
                    return xObj2;
                }
            }
        }
        PDFError.error(-1, "XObject '" + name + "' is unknown");
        return null;
    }

    Object lookupXObjectNF(String name) {
        Object xObj;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.xObjDict != null && (xObj = resPtr.xObjDict.lookupNF(name)) != null) {
                return xObj;
            }
        }
        PDFError.error(-1, "XObject '" + name + "' is unknown");
        return null;
    }

    Object lookupColorSpace(String name) {
        Object cs;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.colorSpaceDict != null && (cs = resPtr.colorSpaceDict.lookup(name)) != null) {
                return cs;
            }
        }
        return null;
    }

    Object lookupColorSpaceNF(String name) {
        Object cs;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.colorSpaceDict != null && (cs = resPtr.colorSpaceDict.lookupNF(name)) != null) {
                return cs;
            }
        }
        return null;
    }

    GfxColorSpace getColorSpaceViaRefCache(PDFRef ref) {
        GfxColorSpace cs = null;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.colorSpaceDict != null) {
                cs = (GfxColorSpace) this.xref.objCacheGet(ref.getNum());
                if (cs == null && (cs = GfxColorSpace.parse(this.xref.fetch(ref))) != null) {
                    this.xref.objCachePut(ref.getNum(), cs);
                }
                if (cs != null) {
                    return cs;
                }
            }
        }
        if (cs == null) {
            cs = GfxColorSpace.parse(this.xref.fetch(ref));
        }
        return cs;
    }

    GfxColorSpace getColorSpaceViaNameCache(Object csObj) {
        GfxColorSpace cs = GfxColorSpace.parse(csObj);
        if (cs instanceof GfxDeviceGrayColorSpace) {
            if (this.deviceGrayColorSpace == null) {
                this.deviceGrayColorSpace = (GfxDeviceGrayColorSpace) cs;
                return cs;
            }
            return this.deviceGrayColorSpace;
        }
        if (cs instanceof GfxDeviceRGBColorSpace) {
            if (this.deviceRGBColorSpace == null) {
                this.deviceRGBColorSpace = (GfxDeviceRGBColorSpace) cs;
                return cs;
            }
            return this.deviceRGBColorSpace;
        }
        if (cs instanceof GfxDeviceCMYKColorSpace) {
            if (this.deviceCMYKColorSpace == null) {
                this.deviceCMYKColorSpace = (GfxDeviceCMYKColorSpace) cs;
                return cs;
            }
            return this.deviceCMYKColorSpace;
        }
        return cs;
    }

    GfxPattern lookupPattern(String name) {
        Object obj;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.patternDict != null && (obj = resPtr.patternDict.lookup(name)) != null) {
                return GfxPattern.parse(obj);
            }
        }
        PDFError.error(-1, "Unknown pattern '" + name + "'");
        return null;
    }

    GfxShading lookupShading(String name) {
        Object obj;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.shadingDict != null && (obj = resPtr.shadingDict.lookup(name)) != null) {
                return GfxShading.parse(obj);
            }
        }
        PDFError.error(-1, "Unknown shading '" + name + "'");
        return null;
    }

    Object lookupGState(String name) {
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.gStateDict != null) {
                Object obj1 = resPtr.gStateDict.lookupNF(name);
                if (!(obj1 instanceof PDFRef)) {
                    return obj1;
                }
                PDFRef r = (PDFRef) obj1;
                Object gState = this.xref.objCacheGet(r.getNum());
                if (gState != null) {
                    return gState;
                }
                Object gState2 = this.xref.fetch(r);
                this.xref.objCachePut(r.getNum(), gState2);
                return gState2;
            }
        }
        PDFError.error(-1, "ExtGState '" + name + "' is unknown");
        return null;
    }

    GfxResources getNext() {
        return this.next;
    }

    int getXObjectDictSize() {
        int size = 0;
        for (GfxResources resPtr = this; resPtr != null; resPtr = resPtr.next) {
            if (resPtr.xObjDict != null) {
                size += resPtr.xObjDict.size();
            }
        }
        return size;
    }

    boolean showImages() {
        return !this.bNoImages;
    }
}
