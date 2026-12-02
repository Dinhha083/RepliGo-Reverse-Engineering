package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
abstract class GfxColorSpace implements Cloneable {
    static final int csCalGray = 1;
    static final int csCalRGB = 3;
    static final int csDeviceCMYK = 4;
    static final int csDeviceGray = 0;
    static final int csDeviceN = 9;
    static final int csDeviceRGB = 2;
    static final int csICCBased = 6;
    static final int csIndexed = 7;
    static final int csLab = 5;
    static final int csPattern = 10;
    static final int csSeparation = 8;
    private static final String[] modeNames = {"DeviceGray", "CalGray", "DeviceRGB", "CalRGB", "DeviceCMYK", "Lab", "ICCBased", "Indexed", "Separation", "DeviceN", "Pattern"};
    static final int nModes = 11;

    abstract GfxCMYK getCMYK(GfxColor gfxColor);

    abstract GfxColor getDefaultColor();

    abstract int getGray(GfxColor gfxColor);

    abstract int getMode();

    abstract int getNComps();

    abstract GfxRGB getRGB(GfxColor gfxColor);

    GfxColorSpace() {
    }

    static GfxColorSpace parse(Object csObj) {
        if ((csObj instanceof String) && ((String) csObj).startsWith(Account.DIR_ROOT)) {
            if (csObj == "/DeviceGray" || csObj == "/G") {
                GfxColorSpace cs = new GfxDeviceGrayColorSpace();
                return cs;
            }
            if (csObj == "/DeviceRGB" || csObj == "/RGB") {
                GfxColorSpace cs2 = new GfxDeviceRGBColorSpace();
                return cs2;
            }
            if (csObj == "/DeviceCMYK" || csObj == "/CMYK") {
                GfxColorSpace cs3 = new GfxDeviceCMYKColorSpace();
                return cs3;
            }
            if (csObj == "/Pattern") {
                GfxColorSpace cs4 = new GfxPatternColorSpace(null);
                return cs4;
            }
            PDFError.error(-1, "Bad color space '" + ((String) csObj) + "'");
            return null;
        }
        if (csObj instanceof PDFArray) {
            PDFArray a = (PDFArray) csObj;
            Object obj1 = a.get(0);
            if (obj1 == "/DeviceGray" || obj1 == "/G") {
                GfxColorSpace cs5 = new GfxDeviceGrayColorSpace();
                return cs5;
            }
            if (obj1 == "/DeviceRGB" || obj1 == "/RGB") {
                GfxColorSpace cs6 = new GfxDeviceRGBColorSpace();
                return cs6;
            }
            if (obj1 == "/DeviceCMYK" || obj1 == "/CMYK") {
                GfxColorSpace cs7 = new GfxDeviceCMYKColorSpace();
                return cs7;
            }
            if (obj1 == "/CalGray") {
                GfxColorSpace cs8 = GfxCalGrayColorSpace.parse(a);
                return cs8;
            }
            if (obj1 == "/CalRGB") {
                GfxColorSpace cs9 = GfxCalRGBColorSpace.parse(a);
                return cs9;
            }
            if (obj1 == "/Lab") {
                GfxColorSpace cs10 = GfxLabColorSpace.parse(a);
                return cs10;
            }
            if (obj1 == "/ICCBased") {
                GfxColorSpace cs11 = GfxICCBasedColorSpace.parse(a);
                return cs11;
            }
            if (obj1 == "/Indexed" || obj1 == "/I") {
                GfxColorSpace cs12 = GfxIndexedColorSpace.parse(a);
                return cs12;
            }
            if (obj1 == "/Separation") {
                GfxColorSpace cs13 = GfxSeparationColorSpace.parse(a);
                return cs13;
            }
            if (obj1 == "/DeviceN") {
                GfxColorSpace cs14 = GfxDeviceNColorSpace.parse(a);
                return cs14;
            }
            if (obj1 == "/Pattern") {
                GfxColorSpace cs15 = GfxPatternColorSpace.parse(a);
                return cs15;
            }
            PDFError.error(-1, "Bad color space");
            return null;
        }
        PDFError.error(-1, "Bad color space - expected name or array");
        return null;
    }

    public Object clone() {
        return null;
    }

    double[] getDefaultDecodeLow(int maxImgPixel) {
        double[] a = new double[getNComps()];
        for (int i = 0; i < getNComps(); i++) {
            a[i] = 0.0d;
        }
        return a;
    }

    double[] getDefaultDecodeRange(int maxImgPixel) {
        double[] a = new double[getNComps()];
        for (int i = 0; i < getNComps(); i++) {
            a[i] = 1.0d;
        }
        return a;
    }

    boolean isNonMarking() {
        return false;
    }

    static int getNumColorSpaceModes() {
        return 11;
    }

    static String getColorSpaceModeName(int idx) {
        return modeNames[idx];
    }

    protected int clip01(int x) {
        if (x < 0) {
            return 0;
        }
        if (x > 65536) {
            return 65536;
        }
        return x;
    }

    protected double clip01(double x) {
        if (x < 0.0d) {
            return 0.0d;
        }
        if (x > 1.0d) {
            return 1.0d;
        }
        return x;
    }
}
