package com.cerience.reader.pdf;

import com.google.common.primitives.UnsignedBytes;
import java.lang.reflect.Array;
import java.util.zip.CRC32;

/* JADX INFO: loaded from: classes.dex */
class GfxImageColorMap {
    private int bits;
    private GfxColorSpace colorSpace;
    private GfxColorSpace colorSpace2;
    double[] decodeLow;
    double[] decodeRange;
    int[][] lookup;
    private int nComps;
    private int nComps2;

    GfxImageColorMap(int bitsA, Object decode, GfxColorSpace colorSpaceA) throws SyntaxException {
        this.bits = bitsA;
        int maxPixel = (1 << this.bits) - 1;
        this.colorSpace = colorSpaceA;
        if (decode == null) {
            this.nComps = this.colorSpace.getNComps();
            this.decodeLow = this.colorSpace.getDefaultDecodeLow(maxPixel);
            this.decodeRange = this.colorSpace.getDefaultDecodeRange(maxPixel);
        } else if (decode instanceof PDFArray) {
            this.nComps = ((PDFArray) decode).getLength() / 2;
            if (this.nComps != this.colorSpace.getNComps()) {
                throw new SyntaxException("Bad image parameters");
            }
            this.decodeLow = new double[this.nComps];
            this.decodeRange = new double[this.nComps];
            for (int i = 0; i < this.nComps; i++) {
                Object obj = ((PDFArray) decode).get(i * 2);
                if (!(obj instanceof Number)) {
                    throw new SyntaxException("Bad image parameters");
                }
                this.decodeLow[i] = ((Number) obj).doubleValue();
                Object obj2 = ((PDFArray) decode).get((i * 2) + 1);
                if (!(obj2 instanceof Number)) {
                    throw new SyntaxException("Bad image parameters");
                }
                this.decodeRange[i] = ((Number) obj2).doubleValue() - this.decodeLow[i];
            }
        } else {
            throw new SyntaxException("Bad image parameters");
        }
        this.colorSpace2 = null;
        this.nComps2 = 0;
        if (this.colorSpace.getMode() == 7) {
            GfxIndexedColorSpace indexedCS = (GfxIndexedColorSpace) this.colorSpace;
            this.colorSpace2 = indexedCS.getBase();
            int indexHigh = indexedCS.getIndexHigh();
            this.nComps2 = this.colorSpace2.getNComps();
            this.lookup = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.nComps2, maxPixel + 1);
            byte[] lookup2 = indexedCS.getLookup();
            double[] x = this.colorSpace2.getDefaultDecodeLow(indexHigh);
            double[] y = this.colorSpace2.getDefaultDecodeRange(indexHigh);
            for (int k = 0; k < this.nComps2; k++) {
                for (int i2 = 0; i2 <= maxPixel; i2++) {
                    int j = (int) (this.decodeLow[0] + ((((double) i2) * this.decodeRange[0]) / ((double) maxPixel)) + 0.5d);
                    if (j < 0) {
                        j = 0;
                    } else if (j > indexHigh) {
                        j = indexHigh;
                    }
                    this.lookup[k][i2] = GfxColor.dblToCol(x[k] + ((((double) (lookup2[(this.nComps2 * j) + k] & UnsignedBytes.MAX_VALUE)) / 255.0d) * y[k]));
                }
            }
            return;
        }
        if (this.colorSpace.getMode() == 8) {
            GfxSeparationColorSpace sepCS = (GfxSeparationColorSpace) this.colorSpace;
            this.colorSpace2 = sepCS.getAlt();
            this.nComps2 = this.colorSpace2.getNComps();
            this.lookup = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.nComps2, maxPixel + 1);
            Function sepFunc = sepCS.getFunc();
            double[] x2 = new double[1];
            double[] y2 = new double[this.nComps2];
            for (int k2 = 0; k2 < this.nComps2; k2++) {
                for (int i3 = 0; i3 <= maxPixel; i3++) {
                    x2[0] = this.decodeLow[0] + ((((double) i3) * this.decodeRange[0]) / ((double) maxPixel));
                    sepFunc.transform(x2, y2);
                    this.lookup[k2][i3] = GfxColor.dblToCol(y2[k2]);
                }
            }
            return;
        }
        this.lookup = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.nComps, maxPixel + 1);
        for (int k3 = 0; k3 < this.nComps; k3++) {
            for (int i4 = 0; i4 <= maxPixel; i4++) {
                this.lookup[k3][i4] = GfxColor.dblToCol(this.decodeLow[k3] + ((((double) i4) * this.decodeRange[k3]) / ((double) maxPixel)));
            }
        }
    }

    public static int makeHashCode(int maskBits, Object decode, GfxColorSpace colorSpace) {
        CRC32 crcEngine = new CRC32();
        byte[] buf = new byte[9];
        buf[0] = (byte) maskBits;
        if (decode != null) {
            int hash = decode.hashCode();
            buf[1] = (byte) (hash >> 24);
            buf[2] = (byte) (hash >> 16);
            buf[3] = (byte) (hash >> 8);
            buf[4] = (byte) hash;
        }
        if (colorSpace != null) {
            int hash2 = colorSpace.hashCode();
            buf[5] = (byte) (hash2 >> 24);
            buf[6] = (byte) (hash2 >> 16);
            buf[7] = (byte) (hash2 >> 8);
            buf[8] = (byte) hash2;
        }
        crcEngine.update(buf, 0, 9);
        int crc = (int) crcEngine.getValue();
        return crc;
    }

    GfxColorSpace getColorSpace() {
        return this.colorSpace;
    }

    int getNumPixelComps() {
        return this.nComps;
    }

    int getBits() {
        return this.bits;
    }

    double getDecodeLow(int i) {
        return this.decodeLow[i];
    }

    double getDecodeHigh(int i) {
        return this.decodeLow[i] + this.decodeRange[i];
    }

    int getGray(byte[] x) {
        GfxColor color = new GfxColor();
        if (this.colorSpace2 != null) {
            for (int i = 0; i < this.nComps2; i++) {
                color.f70c[i] = this.lookup[i][x[0] & UnsignedBytes.MAX_VALUE];
            }
            return this.colorSpace2.getGray(color);
        }
        for (int i2 = 0; i2 < this.nComps; i2++) {
            color.f70c[i2] = this.lookup[i2][x[i2] & UnsignedBytes.MAX_VALUE];
        }
        return this.colorSpace.getGray(color);
    }

    GfxRGB getRGB(byte[] x) {
        GfxColor color = new GfxColor();
        if (this.colorSpace2 != null) {
            for (int i = 0; i < this.nComps2; i++) {
                color.f70c[i] = this.lookup[i][x[0] & UnsignedBytes.MAX_VALUE];
            }
            return this.colorSpace2.getRGB(color);
        }
        for (int i2 = 0; i2 < this.nComps; i2++) {
            color.f70c[i2] = this.lookup[i2][x[i2] & UnsignedBytes.MAX_VALUE];
        }
        return this.colorSpace.getRGB(color);
    }

    GfxCMYK getCMYK(byte[] x) {
        GfxColor color = new GfxColor();
        if (this.colorSpace2 != null) {
            for (int i = 0; i < this.nComps2; i++) {
                color.f70c[i] = this.lookup[i][x[0] & UnsignedBytes.MAX_VALUE];
            }
            return this.colorSpace2.getCMYK(color);
        }
        for (int i2 = 0; i2 < this.nComps; i2++) {
            color.f70c[i2] = this.lookup[i2][x[i2] & UnsignedBytes.MAX_VALUE];
        }
        return this.colorSpace.getCMYK(color);
    }

    GfxColor getColor(byte[] x) {
        GfxColor color = new GfxColor();
        int maxPixel = (1 << this.bits) - 1;
        for (int i = 0; i < this.nComps; i++) {
            color.f70c[i] = GfxColor.dblToCol(this.decodeLow[i] + ((((double) (x[i] & UnsignedBytes.MAX_VALUE)) * this.decodeRange[i]) / ((double) maxPixel)));
        }
        return color;
    }

    int[][] getLookup() {
        return this.lookup;
    }
}
