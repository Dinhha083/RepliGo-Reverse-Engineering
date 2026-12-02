package com.cerience.reader.pdf;

import android.support.v4.internal.view.SupportMenu;
import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.render.PDFObserver;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
class JPXStream extends FilterStream {
    public static final int JPXREADERROR = Integer.MAX_VALUE;
    static final int MAXTILESIZEMEMORY = 12000000;
    static final int fracBits = 3;
    static final double idwtAlpha = -1.586134342059924d;
    static final int idwtAlphaInt = -6497;
    static final double idwtBeta = -0.052980118572961d;
    static final int idwtBetaInt = -217;
    static final double idwtDelta = 0.443506852043971d;
    static final int idwtDeltaInt = 1817;
    static final double idwtGamma = 0.882911075530934d;
    static final int idwtGammaInt = 3616;
    static final double idwtIKappa = 0.8128930661159609d;
    static final int idwtIKappaInt = 3330;
    static final double idwtKappa = 1.230174104914001d;
    static final int idwtKappaInt = 5039;
    static final int idwtMultShift = 12;
    static final int jpxCSBiLevel = 0;
    static final int jpxCSBiLevel2 = 18;
    static final int jpxCSCIEJab = 19;
    static final int jpxCSCIELab = 14;
    static final int jpxCSCISesRGB = 20;
    static final int jpxCSCMY = 11;
    static final int jpxCSCMYK = 12;
    static final int jpxCSGrayscale = 17;
    static final int jpxCSPhotoYCC = 9;
    static final int jpxCSROMMRGB = 21;
    static final int jpxCSYCBCr3 = 4;
    static final int jpxCSYCCK = 13;
    static final int jpxCSYCbCr1 = 1;
    static final int jpxCSYCbCr2 = 3;
    static final int jpxCSYPbPr1125 = 23;
    static final int jpxCSYPbPr1250 = 24;
    static final int jpxCSsRGB = 16;
    static final int jpxCSsRGBYCbCr = 22;
    static final int jpxContextMagRef = 14;
    static final int jpxContextRunLength = 17;
    static final int jpxContextSigProp = 0;
    static final int jpxContextSign = 9;
    static final int jpxContextUniform = 18;
    static final int jpxNContexts = 19;
    static final int jpxPassCleanup = 2;
    static final int jpxPassMagRef = 1;
    static final int jpxPassSigProp = 0;
    static final int[][][][] sigPropContext = {new int[][][]{new int[][]{new int[3], new int[]{1, 1, 3}, new int[]{2, 2, 6}, new int[]{2, 2, 8}, new int[]{2, 2, 8}}, new int[][]{new int[]{5, 3, 1}, new int[]{6, 3, 4}, new int[]{6, 3, 7}, new int[]{6, 3, 8}, new int[]{6, 3, 8}}, new int[][]{new int[]{8, 4, 2}, new int[]{8, 4, 5}, new int[]{8, 4, 7}, new int[]{8, 4, 8}, new int[]{8, 4, 8}}}, new int[][][]{new int[][]{new int[]{3, 5, 1}, new int[]{3, 6, 4}, new int[]{3, 6, 7}, new int[]{3, 6, 8}, new int[]{3, 6, 8}}, new int[][]{new int[]{7, 7, 2}, new int[]{7, 7, 5}, new int[]{7, 7, 7}, new int[]{7, 7, 8}, new int[]{7, 7, 8}}, new int[][]{new int[]{8, 7, 2}, new int[]{8, 7, 5}, new int[]{8, 7, 7}, new int[]{8, 7, 8}, new int[]{8, 7, 8}}}, new int[][][]{new int[][]{new int[]{4, 8, 2}, new int[]{4, 8, 5}, new int[]{4, 8, 7}, new int[]{4, 8, 8}, new int[]{4, 8, 8}}, new int[][]{new int[]{7, 8, 2}, new int[]{7, 8, 5}, new int[]{7, 8, 7}, new int[]{7, 8, 8}, new int[]{7, 8, 8}}, new int[][]{new int[]{8, 8, 2}, new int[]{8, 8, 5}, new int[]{8, 8, 7}, new int[]{8, 8, 8}, new int[]{8, 8, 8}}}};
    static final int[][][] signContext = {new int[][]{new int[]{13, 1}, new int[]{13, 1}, new int[]{12, 1}, new int[]{11, 1}, new int[]{11, 1}}, new int[][]{new int[]{13, 1}, new int[]{13, 1}, new int[]{12, 1}, new int[]{11, 1}, new int[]{11, 1}}, new int[][]{new int[]{10, 1}, new int[]{10, 1}, new int[]{9, 0}, new int[]{10, 0}, new int[]{10, 0}}, new int[][]{new int[]{11, 0}, new int[]{11, 0}, new int[]{12, 0}, new int[]{13, 0}, new int[]{13, 0}}, new int[][]{new int[]{11, 0}, new int[]{11, 0}, new int[]{12, 0}, new int[]{13, 0}, new int[]{13, 0}}};
    boolean bIndexed;
    int bitBuf;
    int bitBufLen;
    boolean bitBufSkip;
    int[] bpc;
    BufStream bufStr;
    int byteCount;
    JPXChannelDefn channelDefn;
    JPXCompMap compMap;

    /* JADX INFO: renamed from: cs */
    JPXColorSpec f109cs;
    int curComp;
    int curX;
    int curY;
    int dsFactor;
    int dsHeight;
    int dsLevelsToSkip;
    int dsMinScaleFactor;
    int dsWidth;
    boolean haveCS;
    boolean haveChannelDefn;
    boolean haveCompMap;
    boolean haveImgHdr;
    boolean havePalette;
    int height;
    JPXImage img;
    int nComps;
    JPXPalette palette;
    int readBuf;
    int readBufLen;
    int[] stripBuf;
    int width;

    private static class BoxHdr {
        int boxType = 0;
        int dataLen = 0;

        BoxHdr() {
        }
    }

    private static class MarkerHdr {
        int segType = 0;
        int segLen = 0;

        MarkerHdr() {
        }
    }

    private static class JPXColorSpecCIELab {

        /* JADX INFO: renamed from: il */
        int f114il;

        /* JADX INFO: renamed from: oa */
        int f115oa;

        /* JADX INFO: renamed from: ob */
        int f116ob;

        /* JADX INFO: renamed from: ol */
        int f117ol;

        /* JADX INFO: renamed from: ra */
        int f118ra;

        /* JADX INFO: renamed from: rb */
        int f119rb;

        /* JADX INFO: renamed from: rl */
        int f120rl;

        private JPXColorSpecCIELab() {
        }

        /* synthetic */ JPXColorSpecCIELab(JPXColorSpecCIELab jPXColorSpecCIELab) {
            this();
        }
    }

    private static class JPXColorSpecEnumerated {
        JPXColorSpecCIELab cieLab = new JPXColorSpecCIELab(null);
        int type;

        JPXColorSpecEnumerated() {
        }
    }

    private static class JPXColorSpec {
        JPXColorSpecEnumerated enumerated = new JPXColorSpecEnumerated();
        int meth;
        int prec;

        JPXColorSpec() {
        }
    }

    private static class JPXPalette {
        int[] bpc;

        /* JADX INFO: renamed from: c */
        int[] f121c;
        int nComps;
        int nEntries;

        private JPXPalette() {
        }

        /* synthetic */ JPXPalette(JPXPalette jPXPalette) {
            this();
        }
    }

    private static class JPXCompMap {
        int[] comp;
        int nChannels;
        int[] pComp;
        int[] type;

        private JPXCompMap() {
        }

        /* synthetic */ JPXCompMap(JPXCompMap jPXCompMap) {
            this();
        }
    }

    private static class JPXChannelDefn {
        int[] assoc;
        int[] idx;
        int nChannels;
        int[] type;

        private JPXChannelDefn() {
        }

        /* synthetic */ JPXChannelDefn(JPXChannelDefn jPXChannelDefn) {
            this();
        }
    }

    private static class JPXTagTreeNode {
        boolean finished;
        int val;

        private JPXTagTreeNode() {
        }

        /* synthetic */ JPXTagTreeNode(JPXTagTreeNode jPXTagTreeNode) {
            this();
        }
    }

    private static class JPXCodeBlock {
        JArithmeticDecoder arithDecoder;
        int[] coeffs;
        int coeffsOffset;
        int[][] dataLen;
        int[] dataLenSize;
        int[] dataOffset;
        int included;
        int lBlock;
        int len;
        int[] nCodingPasses;
        int nZeroBitPlanes;
        int nextPass;
        boolean seen;
        JArithmeticDecoderStats stats;
        char[] touched;

        /* JADX INFO: renamed from: x0 */
        int f110x0;

        /* JADX INFO: renamed from: x1 */
        int f111x1;

        /* JADX INFO: renamed from: y0 */
        int f112y0;

        /* JADX INFO: renamed from: y1 */
        int f113y1;

        private JPXCodeBlock() {
        }

        /* synthetic */ JPXCodeBlock(JPXCodeBlock jPXCodeBlock) {
            this();
        }
    }

    private static class JPXSubband {
        JPXCodeBlock[] cbs;
        JPXTagTreeNode[] inclusion;
        int maxTTLevel;
        int nXCBs;
        int nYCBs;

        /* JADX INFO: renamed from: x0 */
        int f130x0;

        /* JADX INFO: renamed from: x1 */
        int f131x1;

        /* JADX INFO: renamed from: y0 */
        int f132y0;

        /* JADX INFO: renamed from: y1 */
        int f133y1;
        JPXTagTreeNode[] zeroBitPlane;

        private JPXSubband() {
        }

        /* synthetic */ JPXSubband(JPXSubband jPXSubband) {
            this();
        }
    }

    private static class JPXPrecinct {
        JPXSubband[] subbands;

        /* JADX INFO: renamed from: x0 */
        int f122x0;

        /* JADX INFO: renamed from: x1 */
        int f123x1;

        /* JADX INFO: renamed from: y0 */
        int f124y0;

        /* JADX INFO: renamed from: y1 */
        int f125y1;

        private JPXPrecinct() {
        }

        /* synthetic */ JPXPrecinct(JPXPrecinct jPXPrecinct) {
            this();
        }
    }

    private static class JPXResLevel {
        int precinctHeight;
        int precinctWidth;
        JPXPrecinct[] precincts;

        /* JADX INFO: renamed from: x0 */
        int f126x0;

        /* JADX INFO: renamed from: x1 */
        int f127x1;

        /* JADX INFO: renamed from: y0 */
        int f128y0;

        /* JADX INFO: renamed from: y1 */
        int f129y1;
        int[] bx0 = new int[3];
        int[] by0 = new int[3];
        int[] bx1 = new int[3];
        int[] by1 = new int[3];

        JPXResLevel() {
        }
    }

    private static class JPXTileComp {
        int[] buf;
        int cbH;
        int cbW;
        int codeBlockH;
        int codeBlockStyle;
        int codeBlockW;
        int[] data;
        int dsH;
        int dsW;
        int hSep;
        int nDecompLevels;
        int nQuantSteps;
        int precision;
        int[] quantSteps;
        int quantStyle;
        JPXResLevel[] resLevels;
        boolean sgned;
        int style;
        int transform;
        int vSep;

        /* JADX INFO: renamed from: w */
        int f138w;

        /* JADX INFO: renamed from: x0 */
        int f139x0;

        /* JADX INFO: renamed from: x1 */
        int f140x1;

        /* JADX INFO: renamed from: y0 */
        int f141y0;

        /* JADX INFO: renamed from: y1 */
        int f142y1;

        private JPXTileComp() {
        }

        /* synthetic */ JPXTileComp(JPXTileComp jPXTileComp) {
            this();
        }
    }

    private static class JPXTile {
        int comp;
        boolean init;
        int layer;
        int maxNDecompLevels;
        int multiComp;
        int nLayers;
        int precinct;
        int progOrder;
        int res;
        JPXTileComp[] tileComps;

        /* JADX INFO: renamed from: x0 */
        int f134x0;

        /* JADX INFO: renamed from: x1 */
        int f135x1;

        /* JADX INFO: renamed from: y0 */
        int f136y0;

        /* JADX INFO: renamed from: y1 */
        int f137y1;

        private JPXTile() {
        }

        /* synthetic */ JPXTile(JPXTile jPXTile) {
            this();
        }
    }

    private static class JPXImage {
        int nComps;
        int nXTiles;
        int nYTiles;
        JPXTile[] tiles;
        int xOffset;
        int xSize;
        int xTileOffset;
        int xTileSize;
        int yOffset;
        int ySize;
        int yTileOffset;
        int yTileSize;

        private JPXImage() {
        }

        /* synthetic */ JPXImage(JPXImage jPXImage) {
            this();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    JPXStream(PDFStream pDFStream) {
        super(pDFStream);
        this.bufStr = new BufStream(this.str);
        this.nComps = 0;
        this.bpc = null;
        this.height = 0;
        this.width = 0;
        this.f109cs = new JPXColorSpec();
        this.haveCS = false;
        this.palette = new JPXPalette(null);
        this.havePalette = false;
        this.compMap = new JPXCompMap(0 == true ? 1 : 0);
        this.haveCompMap = false;
        this.channelDefn = new JPXChannelDefn(0 == true ? 1 : 0);
        this.haveChannelDefn = false;
        this.img = new JPXImage(0 == true ? 1 : 0);
        this.img.tiles = null;
        this.bitBuf = 0;
        this.bitBufLen = 0;
        this.bitBufSkip = false;
        this.byteCount = 0;
        this.dsFactor = 1;
        this.dsMinScaleFactor = 1;
        this.bIndexed = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        reset(1, false, null);
    }

    int reset(int downsampleFactorA, boolean bIndexedA, PDFObserver pdfObserver) {
        this.dsFactor = downsampleFactorA;
        this.bIndexed = bIndexedA;
        this.bufStr.reset();
        if (readBoxes(pdfObserver)) {
            this.curY = this.img.yOffset;
        } else {
            this.curY = this.img.ySize;
        }
        this.curX = this.img.xOffset;
        this.curComp = 0;
        this.readBufLen = 0;
        return this.dsFactor;
    }

    void setDsFactor(int nDecompLevelsA) {
        int factor = this.dsFactor;
        if (!this.bIndexed) {
            factor = calcMinScaleFactor();
        }
        setMinScaleFactor(factor);
        if (factor > this.dsFactor) {
            this.dsFactor = factor;
        }
        int factor2 = 1;
        this.dsLevelsToSkip = 0;
        while (factor2 < this.dsFactor && this.dsLevelsToSkip < nDecompLevelsA) {
            this.dsLevelsToSkip++;
            factor2 <<= 1;
        }
        this.dsFactor = factor2;
        this.dsWidth = ((this.width + this.dsFactor) - 1) / this.dsFactor;
        this.dsHeight = ((this.height + this.dsFactor) - 1) / this.dsFactor;
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public void close() {
        super.close();
        this.bpc = null;
        this.havePalette = false;
        this.haveCompMap = false;
        this.haveChannelDefn = false;
        this.img.tiles = null;
        this.stripBuf = null;
        if (this.bufStr != null) {
            this.bufStr.close();
        }
    }

    int calcMinScaleFactor() {
        int factor = 1;
        boolean bDone = false;
        while (!bDone) {
            int w1 = Math.min(this.width, this.img.xTileSize);
            int h1 = Math.min(this.height, this.img.yTileSize);
            int size = (((w1 + factor) - 1) / factor) * (((h1 + factor) - 1) / factor) * this.nComps * 4;
            int compRatio = (size / 4) / this.bufStr.length;
            if (size > MAXTILESIZEMEMORY || (size > 4000000 && compRatio > 200)) {
                factor *= 2;
            } else {
                bDone = true;
            }
        }
        return factor;
    }

    int getMinScaleFactor() {
        return this.dsMinScaleFactor;
    }

    void setMinScaleFactor(int scaleFactor) {
        this.dsMinScaleFactor = scaleFactor;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        return TransportMediator.KEYCODE_MEDIA_PAUSE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        return TransportMediator.KEYCODE_MEDIA_PAUSE;
    }

    boolean readLine(int[] buf, PDFObserver pdfObserver) {
        int dataOffset;
        if (this.stripBuf == null) {
            this.stripBuf = new int[this.dsWidth * (((this.img.yTileSize + this.dsFactor) - 1) / this.dsFactor)];
        }
        if (this.curY >= this.img.ySize) {
            return false;
        }
        if ((this.curY - this.img.yTileOffset) % this.img.yTileSize == 0) {
            int tileIdx = ((this.curY - this.img.yTileOffset) / this.img.yTileSize) * this.img.nXTiles;
            int xOffset = 0;
            for (int i = 0; i < this.img.nXTiles; i++) {
                JPXTile tile = this.img.tiles[tileIdx];
                transformTile(tile, pdfObserver);
                if (this.img.nComps == 1) {
                    int[] data0 = tile.tileComps[0].data;
                    int dsW = tile.tileComps[0].dsW;
                    int dsH = tile.tileComps[0].dsH;
                    int dataOffset2 = 0;
                    int y = 0;
                    while (y < dsH) {
                        int j = (this.dsWidth * y) + xOffset;
                        int x = 0;
                        while (true) {
                            dataOffset = dataOffset2;
                            int j2 = j;
                            if (x >= dsW) {
                                break;
                            }
                            j = j2 + 1;
                            dataOffset2 = dataOffset + 1;
                            this.stripBuf[j2] = data0[dataOffset];
                            x++;
                        }
                        y++;
                        dataOffset2 = dataOffset;
                    }
                    xOffset += dsW;
                } else if (this.img.nComps == 3) {
                    int[] data1 = tile.tileComps[0].data;
                    int[] data2 = tile.tileComps[1].data;
                    int[] data3 = tile.tileComps[2].data;
                    if (tile.tileComps[0].hSep == 1 && tile.tileComps[1].hSep == 1 && tile.tileComps[2].hSep == 1 && tile.tileComps[0].vSep == 1 && tile.tileComps[1].vSep == 1 && tile.tileComps[2].vSep == 1) {
                        int dsW2 = tile.tileComps[0].dsW;
                        int dsH2 = tile.tileComps[0].dsH;
                        int dataOffset3 = 0;
                        for (int y2 = 0; y2 < dsH2; y2++) {
                            int j3 = (this.dsWidth * y2) + xOffset;
                            int x2 = 0;
                            while (true) {
                                int j4 = j3;
                                if (x2 >= dsW2) {
                                    break;
                                }
                                int pix0 = data1[dataOffset3];
                                int pix1 = data2[dataOffset3];
                                int pix2 = data3[dataOffset3];
                                j3 = j4 + 1;
                                this.stripBuf[j4] = (-16777216) | (pix0 << 16) | (pix1 << 8) | pix2;
                                dataOffset3++;
                                x2++;
                            }
                        }
                        xOffset += dsW2;
                    } else {
                        int hSep0 = tile.tileComps[0].hSep;
                        int hSep1 = tile.tileComps[1].hSep;
                        int hSep2 = tile.tileComps[2].hSep;
                        int vSep0 = tile.tileComps[0].vSep;
                        int vSep1 = tile.tileComps[1].vSep;
                        int vSep2 = tile.tileComps[2].vSep;
                        int dsW3 = Math.max(tile.tileComps[0].dsW, Math.max(tile.tileComps[1].dsW, tile.tileComps[2].dsW));
                        int dsH3 = Math.max(tile.tileComps[0].dsH, Math.max(tile.tileComps[1].dsH, tile.tileComps[2].dsH));
                        int dataOffset0 = 0;
                        int dataOffset1 = 0;
                        int dataOffset4 = 0;
                        for (int y3 = 0; y3 < dsH3; y3++) {
                            int j5 = (this.dsWidth * y3) + xOffset;
                            int x3 = 0;
                            while (true) {
                                int j6 = j5;
                                if (x3 >= dsW3) {
                                    break;
                                }
                                int pix3 = data1[(x3 / hSep0) + dataOffset0];
                                int pix4 = data2[(x3 / hSep1) + dataOffset1];
                                int pix5 = data3[(x3 / hSep2) + dataOffset4];
                                j5 = j6 + 1;
                                this.stripBuf[j6] = (-16777216) | (pix3 << 16) | (pix4 << 8) | pix5;
                                x3++;
                            }
                            if ((y3 + 1) % vSep0 == 0) {
                                dataOffset0 += ((dsW3 + hSep0) - 1) / hSep0;
                            }
                            if ((y3 + 1) % vSep1 == 0) {
                                dataOffset1 += ((dsW3 + hSep1) - 1) / hSep1;
                            }
                            if ((y3 + 1) % vSep2 == 0) {
                                dataOffset4 += ((dsW3 + hSep2) - 1) / hSep2;
                            }
                        }
                        xOffset += dsW3;
                    }
                } else if (this.img.nComps == 4) {
                    int[] data4 = tile.tileComps[0].data;
                    int[] data5 = tile.tileComps[1].data;
                    int[] data6 = tile.tileComps[2].data;
                    int[] data7 = tile.tileComps[3].data;
                    if (tile.tileComps[0].hSep == 1 && tile.tileComps[1].hSep == 1 && tile.tileComps[2].hSep == 1 && tile.tileComps[3].hSep == 1 && tile.tileComps[0].vSep == 1 && tile.tileComps[1].vSep == 1 && tile.tileComps[2].vSep == 1 && tile.tileComps[3].vSep == 1) {
                        int dsW4 = tile.tileComps[0].dsW;
                        int dsH4 = tile.tileComps[0].dsH;
                        int dataOffset5 = 0;
                        for (int y4 = 0; y4 < dsH4; y4++) {
                            int j7 = (this.dsWidth * y4) + xOffset;
                            int x4 = 0;
                            while (true) {
                                int j8 = j7;
                                if (x4 >= dsW4) {
                                    break;
                                }
                                int pix6 = data4[dataOffset5];
                                int pix7 = data5[dataOffset5];
                                int pix8 = data6[dataOffset5];
                                int pix9 = data7[dataOffset5];
                                int pix = (255 - pix6) - pix9;
                                int value = pix > 0 ? (-16777216) + (pix << 16) : -16777216;
                                int pix10 = (255 - pix7) - pix9;
                                if (pix10 > 0) {
                                    value += pix10 << 8;
                                }
                                int pix11 = (255 - pix8) - pix9;
                                if (pix11 > 0) {
                                    value += pix11;
                                }
                                j7 = j8 + 1;
                                this.stripBuf[j8] = value;
                                dataOffset5++;
                                x4++;
                            }
                        }
                        xOffset += dsW4;
                    } else {
                        int hSep3 = tile.tileComps[0].hSep;
                        int hSep4 = tile.tileComps[1].hSep;
                        int hSep5 = tile.tileComps[2].hSep;
                        int hSep6 = tile.tileComps[3].hSep;
                        int vSep3 = tile.tileComps[0].vSep;
                        int vSep4 = tile.tileComps[1].vSep;
                        int vSep5 = tile.tileComps[2].vSep;
                        int vSep6 = tile.tileComps[3].vSep;
                        int dsW5 = Math.max(tile.tileComps[0].dsW, Math.max(tile.tileComps[1].dsW, Math.max(tile.tileComps[2].dsW, tile.tileComps[3].dsW)));
                        int dsH5 = Math.max(tile.tileComps[0].dsH, Math.max(tile.tileComps[1].dsH, Math.max(tile.tileComps[2].dsH, tile.tileComps[3].dsH)));
                        int dataOffset6 = 0;
                        int dataOffset7 = 0;
                        int dataOffset8 = 0;
                        int dataOffset9 = 0;
                        for (int y5 = 0; y5 < dsH5; y5++) {
                            int j9 = (this.dsWidth * y5) + xOffset;
                            int x5 = 0;
                            while (true) {
                                int j10 = j9;
                                if (x5 >= dsW5) {
                                    break;
                                }
                                int pix12 = data4[(x5 / hSep3) + dataOffset6];
                                int pix13 = data5[(x5 / hSep4) + dataOffset7];
                                int pix14 = data6[(x5 / hSep5) + dataOffset8];
                                int pix15 = data6[(x5 / hSep6) + dataOffset9];
                                int pix16 = (255 - pix12) - pix15;
                                int value2 = pix16 > 0 ? (-16777216) + (pix16 << 16) : -16777216;
                                int pix17 = (255 - pix13) - pix15;
                                if (pix17 > 0) {
                                    value2 += pix17 << 8;
                                }
                                int pix18 = (255 - pix14) - pix15;
                                if (pix18 > 0) {
                                    value2 += pix18;
                                }
                                j9 = j10 + 1;
                                this.stripBuf[j10] = value2;
                                x5++;
                            }
                            if ((y5 + 1) % vSep3 == 0) {
                                dataOffset6 += ((dsW5 + hSep3) - 1) / hSep3;
                            }
                            if ((y5 + 1) % vSep4 == 0) {
                                dataOffset7 += ((dsW5 + hSep4) - 1) / hSep4;
                            }
                            if ((y5 + 1) % vSep5 == 0) {
                                dataOffset8 += ((dsW5 + hSep5) - 1) / hSep5;
                            }
                            if ((y5 + 1) % vSep6 == 0) {
                                dataOffset9 += ((dsW5 + hSep6) - 1) / hSep6;
                            }
                        }
                        xOffset += dsW5;
                    }
                }
                for (int comp = 0; comp < this.img.nComps; comp++) {
                    tile.tileComps[comp].data = null;
                    tile.tileComps[comp] = null;
                }
                tileIdx++;
            }
        }
        int ty = (this.curY - this.img.yTileOffset) % this.img.yTileSize;
        int stripOffset = (ty / this.dsFactor) * this.dsWidth;
        System.arraycopy(this.stripBuf, stripOffset, buf, 0, this.dsWidth);
        this.curY += this.dsFactor;
        return true;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    PDFStream.ImageParams getImageParams() {
        int bpc1;
        int csPrec1;
        PDFStream.ImageParams imageParams = new PDFStream.ImageParams();
        int csPrec = 0;
        boolean haveCSMode = false;
        boolean z = false;
        imageParams.bits = 8;
        this.bufStr.reset();
        if (this.bufStr.lookChar() != 255) {
            while (true) {
                BoxHdr boxHdr = readBoxHdr();
                if (boxHdr == null) {
                    break;
                }
                if (boxHdr.boxType != 1785737832) {
                    if (boxHdr.boxType == 1768449138) {
                        int dummy = readULong();
                        if (dummy != Integer.MAX_VALUE) {
                            int dummy2 = readULong();
                            if (dummy2 != Integer.MAX_VALUE) {
                                int uWord = readUWord();
                                this.nComps = uWord;
                                if (uWord != Integer.MAX_VALUE && (bpc1 = readUByte()) != Integer.MAX_VALUE) {
                                    int dummy3 = readUByte();
                                    if (dummy3 != Integer.MAX_VALUE) {
                                        int dummy4 = readUByte();
                                        if (dummy4 != Integer.MAX_VALUE) {
                                            int dummy5 = readUByte();
                                            if (dummy5 != Integer.MAX_VALUE) {
                                                if (bpc1 != 255) {
                                                    imageParams.bits = bpc1 + 1;
                                                }
                                                z = true;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (boxHdr.boxType == 1668246642) {
                        int csMeth = readByte();
                        if (csMeth != Integer.MAX_VALUE && (csPrec1 = readByte()) != Integer.MAX_VALUE) {
                            int dummy6 = readByte();
                            if (dummy6 != Integer.MAX_VALUE) {
                                if (csMeth == 1) {
                                    int csEnum = readULong();
                                    if (csEnum != Integer.MAX_VALUE) {
                                        int csMode1 = 0;
                                        if (csEnum == 0 || csEnum == 17) {
                                            csMode1 = 1;
                                        } else if (csEnum == 12) {
                                            csMode1 = 3;
                                        } else if (csEnum == 16 || csEnum == 20 || csEnum == 21) {
                                            csMode1 = 2;
                                        }
                                        if (csMode1 != 0 && (!haveCSMode || csPrec1 > csPrec)) {
                                            imageParams.csMode = csMode1;
                                            csPrec = csPrec1;
                                            haveCSMode = true;
                                        }
                                        for (int i = 0; i < boxHdr.dataLen - 7; i++) {
                                            this.bufStr.getChar();
                                        }
                                    }
                                } else {
                                    for (int i2 = 0; i2 < boxHdr.dataLen - 3; i2++) {
                                        this.bufStr.getChar();
                                    }
                                }
                            }
                        }
                    } else {
                        if (boxHdr.boxType == 1785737827) {
                            if (!z || !haveCSMode) {
                                getImageParams2(imageParams);
                                break;
                            }
                            break;
                        }
                        for (int i3 = 0; i3 < boxHdr.dataLen; i3++) {
                            this.bufStr.getChar();
                        }
                    }
                }
            }
        } else {
            getImageParams2(imageParams);
        }
        imageParams.bits = 8;
        this.bufStr.close();
        return imageParams;
    }

    void getImageParams2(PDFStream.ImageParams imageParams) {
        int nComps1;
        int bpc1;
        while (true) {
            MarkerHdr markerHdr = readMarkerHdr();
            if (markerHdr != null) {
                if (markerHdr.segType == 81) {
                    int dummy = readUWord();
                    if (dummy != Integer.MAX_VALUE) {
                        int dummy2 = readULong();
                        if (dummy2 != Integer.MAX_VALUE) {
                            int dummy3 = readULong();
                            if (dummy3 != Integer.MAX_VALUE) {
                                int dummy4 = readULong();
                                if (dummy4 != Integer.MAX_VALUE) {
                                    int dummy5 = readULong();
                                    if (dummy5 != Integer.MAX_VALUE) {
                                        int dummy6 = readULong();
                                        if (dummy6 != Integer.MAX_VALUE) {
                                            int dummy7 = readULong();
                                            if (dummy7 != Integer.MAX_VALUE) {
                                                int dummy8 = readULong();
                                                if (dummy8 != Integer.MAX_VALUE) {
                                                    int dummy9 = readULong();
                                                    if (dummy9 != Integer.MAX_VALUE && (nComps1 = readUWord()) != Integer.MAX_VALUE && (bpc1 = readUByte()) != Integer.MAX_VALUE) {
                                                        imageParams.bits = (bpc1 & TransportMediator.KEYCODE_MEDIA_PAUSE) + 1;
                                                        if (nComps1 == 1) {
                                                            imageParams.csMode = 1;
                                                            return;
                                                        } else if (nComps1 == 3) {
                                                            imageParams.csMode = 2;
                                                            return;
                                                        } else {
                                                            if (nComps1 == 4) {
                                                                imageParams.csMode = 3;
                                                                return;
                                                            }
                                                            return;
                                                        }
                                                    }
                                                    return;
                                                }
                                                return;
                                            }
                                            return;
                                        }
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (markerHdr.segLen > 2) {
                    for (int i = 0; i < markerHdr.segLen - 2; i++) {
                        this.bufStr.getChar();
                    }
                }
            } else {
                return;
            }
        }
    }

    boolean readBoxes(PDFObserver pdfObserver) {
        int bpc1;
        int compression;
        this.haveImgHdr = false;
        if (this.bufStr.lookChar() == 255) {
            readCodestream(0, pdfObserver);
            this.nComps = this.img.nComps;
            this.bpc = new int[this.nComps];
            for (int i = 0; i < this.nComps; i++) {
                this.bpc[i] = this.img.tiles[0].tileComps[i].precision;
            }
            this.width = this.img.xSize - this.img.xOffset;
            this.height = this.img.ySize - this.img.yOffset;
            return true;
        }
        while (true) {
            BoxHdr boxHdr = readBoxHdr();
            if (boxHdr == null) {
                return true;
            }
            switch (boxHdr.boxType) {
                case 1651532643:
                    if (!this.haveImgHdr || boxHdr.dataLen != this.nComps) {
                        return false;
                    }
                    for (int i2 = 0; i2 < this.nComps; i2++) {
                        int[] iArr = this.bpc;
                        int uByte = readUByte();
                        iArr[i2] = uByte;
                        if (uByte == Integer.MAX_VALUE) {
                            return false;
                        }
                    }
                    break;
                    break;
                case 1667523942:
                    JPXChannelDefn jPXChannelDefn = this.channelDefn;
                    int uWord = readUWord();
                    jPXChannelDefn.nChannels = uWord;
                    if (uWord == Integer.MAX_VALUE) {
                        return false;
                    }
                    this.channelDefn.idx = new int[this.channelDefn.nChannels];
                    this.channelDefn.type = new int[this.channelDefn.nChannels];
                    this.channelDefn.assoc = new int[this.channelDefn.nChannels];
                    for (int i3 = 0; i3 < this.channelDefn.nChannels; i3++) {
                        int[] iArr2 = this.channelDefn.idx;
                        int uWord2 = readUWord();
                        iArr2[i3] = uWord2;
                        if (uWord2 == Integer.MAX_VALUE) {
                            return false;
                        }
                        int[] iArr3 = this.channelDefn.type;
                        int uWord3 = readUWord();
                        iArr3[i3] = uWord3;
                        if (uWord3 == Integer.MAX_VALUE) {
                            return false;
                        }
                        int[] iArr4 = this.channelDefn.assoc;
                        int uWord4 = readUWord();
                        iArr4[i3] = uWord4;
                        if (uWord4 == Integer.MAX_VALUE) {
                            return false;
                        }
                    }
                    this.haveChannelDefn = true;
                    break;
                    break;
                case 1668112752:
                    this.compMap.nChannels = boxHdr.dataLen / 4;
                    this.compMap.comp = new int[this.compMap.nChannels];
                    this.compMap.type = new int[this.compMap.nChannels];
                    this.compMap.pComp = new int[this.compMap.nChannels];
                    for (int i4 = 0; i4 < this.compMap.nChannels; i4++) {
                        int[] iArr5 = this.compMap.comp;
                        int uWord5 = readUWord();
                        iArr5[i4] = uWord5;
                        if (uWord5 == Integer.MAX_VALUE) {
                            return false;
                        }
                        int[] iArr6 = this.compMap.type;
                        int uByte2 = readUByte();
                        iArr6[i4] = uByte2;
                        if (uByte2 == Integer.MAX_VALUE) {
                            return false;
                        }
                        int[] iArr7 = this.compMap.pComp;
                        int uByte3 = readUByte();
                        iArr7[i4] = uByte3;
                        if (uByte3 == Integer.MAX_VALUE) {
                            return false;
                        }
                    }
                    this.haveCompMap = true;
                    break;
                case 1668246642:
                    if (!readColorSpecBox(boxHdr.dataLen)) {
                        return false;
                    }
                    break;
                    break;
                case 1768449138:
                    int uLong = readULong();
                    this.height = uLong;
                    if (uLong == Integer.MAX_VALUE) {
                        return false;
                    }
                    int uLong2 = readULong();
                    this.width = uLong2;
                    if (uLong2 == Integer.MAX_VALUE) {
                        return false;
                    }
                    int uWord6 = readUWord();
                    this.nComps = uWord6;
                    if (uWord6 == Integer.MAX_VALUE || (bpc1 = readUByte()) == Integer.MAX_VALUE || (compression = readUByte()) == Integer.MAX_VALUE) {
                        return false;
                    }
                    int unknownColorspace = readUByte();
                    if (unknownColorspace == Integer.MAX_VALUE) {
                        return false;
                    }
                    int ipr = readUByte();
                    if (ipr == Integer.MAX_VALUE || compression != 7) {
                        return false;
                    }
                    this.bpc = new int[this.nComps];
                    for (int i5 = 0; i5 < this.nComps; i5++) {
                        this.bpc[i5] = bpc1;
                    }
                    this.haveImgHdr = true;
                    break;
                    break;
                case 1785737827:
                    if (!readCodestream(boxHdr.dataLen, pdfObserver)) {
                        return false;
                    }
                    break;
                    break;
                case 1785737832:
                    break;
                case 1885564018:
                    JPXPalette jPXPalette = this.palette;
                    int uWord7 = readUWord();
                    jPXPalette.nEntries = uWord7;
                    if (uWord7 == Integer.MAX_VALUE) {
                        return false;
                    }
                    JPXPalette jPXPalette2 = this.palette;
                    int uByte4 = readUByte();
                    jPXPalette2.nComps = uByte4;
                    if (uByte4 == Integer.MAX_VALUE) {
                        return false;
                    }
                    this.palette.bpc = new int[this.palette.nComps];
                    this.palette.f121c = new int[this.palette.nEntries * this.palette.nComps];
                    for (int i6 = 0; i6 < this.palette.nComps; i6++) {
                        int[] iArr8 = this.palette.bpc;
                        int uByte5 = readUByte();
                        iArr8[i6] = uByte5;
                        if (uByte5 == Integer.MAX_VALUE) {
                            return false;
                        }
                        int[] iArr9 = this.palette.bpc;
                        iArr9[i6] = iArr9[i6] + 1;
                    }
                    for (int i7 = 0; i7 < this.palette.nEntries; i7++) {
                        for (int j = 0; j < this.palette.nComps; j++) {
                            int[] iArr10 = this.palette.f121c;
                            int i8 = (this.palette.nComps * i7) + j;
                            int nBytes = readNBytes(((this.palette.bpc[j] & TransportMediator.KEYCODE_MEDIA_PAUSE) + 7) >> 3, (this.palette.bpc[j] & 128) != 0);
                            iArr10[i8] = nBytes;
                            if (nBytes == Integer.MAX_VALUE) {
                                return false;
                            }
                        }
                    }
                    this.havePalette = true;
                    break;
                    break;
                default:
                    for (int i9 = 0; i9 < boxHdr.dataLen; i9++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
            }
        }
    }

    boolean readColorSpecBox(int dataLen) {
        JPXColorSpec newCS = new JPXColorSpec();
        boolean ok = false;
        int uByte = readUByte();
        newCS.meth = uByte;
        if (uByte == Integer.MAX_VALUE) {
            return false;
        }
        int i = readByte();
        newCS.prec = i;
        if (i == Integer.MAX_VALUE) {
            return false;
        }
        int csApprox = readUByte();
        if (csApprox == Integer.MAX_VALUE) {
            return false;
        }
        switch (newCS.meth) {
            case 1:
                int csEnum = readULong();
                if (csEnum == Integer.MAX_VALUE) {
                    return false;
                }
                newCS.enumerated.type = csEnum;
                switch (newCS.enumerated.type) {
                    case 0:
                        ok = true;
                        break;
                    case 1:
                        ok = true;
                        break;
                    case 2:
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                    case 10:
                    case 15:
                    case 19:
                    default:
                        return false;
                    case 3:
                        ok = true;
                        break;
                    case 4:
                        ok = true;
                        break;
                    case 9:
                        ok = true;
                        break;
                    case 11:
                        ok = true;
                        break;
                    case 12:
                        ok = true;
                        break;
                    case 13:
                        ok = true;
                        break;
                    case 14:
                        if (dataLen == 35) {
                            JPXColorSpecCIELab jPXColorSpecCIELab = newCS.enumerated.cieLab;
                            int uLong = readULong();
                            jPXColorSpecCIELab.f120rl = uLong;
                            if (uLong == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab2 = newCS.enumerated.cieLab;
                            int uLong2 = readULong();
                            jPXColorSpecCIELab2.f117ol = uLong2;
                            if (uLong2 == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab3 = newCS.enumerated.cieLab;
                            int uLong3 = readULong();
                            jPXColorSpecCIELab3.f118ra = uLong3;
                            if (uLong3 == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab4 = newCS.enumerated.cieLab;
                            int uLong4 = readULong();
                            jPXColorSpecCIELab4.f115oa = uLong4;
                            if (uLong4 == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab5 = newCS.enumerated.cieLab;
                            int uLong5 = readULong();
                            jPXColorSpecCIELab5.f119rb = uLong5;
                            if (uLong5 == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab6 = newCS.enumerated.cieLab;
                            int uLong6 = readULong();
                            jPXColorSpecCIELab6.f116ob = uLong6;
                            if (uLong6 == Integer.MAX_VALUE) {
                                return false;
                            }
                            JPXColorSpecCIELab jPXColorSpecCIELab7 = newCS.enumerated.cieLab;
                            int uLong7 = readULong();
                            jPXColorSpecCIELab7.f114il = uLong7;
                            if (uLong7 == Integer.MAX_VALUE) {
                                return false;
                            }
                        } else {
                            if (dataLen != 7) {
                                return false;
                            }
                            newCS.enumerated.cieLab.f120rl = 100;
                            newCS.enumerated.cieLab.f117ol = 0;
                            newCS.enumerated.cieLab.f118ra = MotionEventCompat.ACTION_MASK;
                            newCS.enumerated.cieLab.f115oa = 128;
                            newCS.enumerated.cieLab.f119rb = MotionEventCompat.ACTION_MASK;
                            newCS.enumerated.cieLab.f116ob = 96;
                            newCS.enumerated.cieLab.f114il = 4470064;
                        }
                        ok = true;
                        break;
                    case 16:
                        ok = true;
                        break;
                    case 17:
                        ok = true;
                        break;
                    case 18:
                        ok = true;
                        break;
                    case 20:
                        ok = true;
                        break;
                    case 21:
                        ok = true;
                        break;
                    case jpxCSsRGBYCbCr /* 22 */:
                        ok = true;
                        break;
                    case jpxCSYPbPr1125 /* 23 */:
                        ok = true;
                        break;
                    case jpxCSYPbPr1250 /* 24 */:
                        ok = true;
                        break;
                }
                break;
            case 2:
            case 3:
            case 4:
                for (int i2 = 0; i2 < dataLen - 3; i2++) {
                    if (this.bufStr.getChar() == -1) {
                        return false;
                    }
                }
                break;
        }
        if (ok && (!this.haveCS || newCS.prec > this.f109cs.prec)) {
            this.f109cs = newCS;
            this.haveCS = true;
        }
        return true;
    }

    boolean readCodestream(int len, PDFObserver pdfObserver) {
        int style;
        MarkerHdr markerHdr;
        boolean haveSOT = false;
        int haveQCD = 0;
        int haveCOD = 0;
        boolean z = false;
        do {
            MarkerHdr markerHdr2 = readMarkerHdr();
            if (markerHdr2 == null) {
                return false;
            }
            switch (markerHdr2.segType) {
                case 79:
                    break;
                case 81:
                    if (z) {
                        return false;
                    }
                    int capabilities = readUWord();
                    if (capabilities != Integer.MAX_VALUE) {
                        JPXImage jPXImage = this.img;
                        int uLong = readULong();
                        jPXImage.xSize = uLong;
                        if (uLong != Integer.MAX_VALUE) {
                            JPXImage jPXImage2 = this.img;
                            int uLong2 = readULong();
                            jPXImage2.ySize = uLong2;
                            if (uLong2 != Integer.MAX_VALUE) {
                                JPXImage jPXImage3 = this.img;
                                int uLong3 = readULong();
                                jPXImage3.xOffset = uLong3;
                                if (uLong3 != Integer.MAX_VALUE) {
                                    JPXImage jPXImage4 = this.img;
                                    int uLong4 = readULong();
                                    jPXImage4.yOffset = uLong4;
                                    if (uLong4 != Integer.MAX_VALUE) {
                                        JPXImage jPXImage5 = this.img;
                                        int uLong5 = readULong();
                                        jPXImage5.xTileSize = uLong5;
                                        if (uLong5 != Integer.MAX_VALUE) {
                                            JPXImage jPXImage6 = this.img;
                                            int uLong6 = readULong();
                                            jPXImage6.yTileSize = uLong6;
                                            if (uLong6 != Integer.MAX_VALUE) {
                                                JPXImage jPXImage7 = this.img;
                                                int uLong7 = readULong();
                                                jPXImage7.xTileOffset = uLong7;
                                                if (uLong7 != Integer.MAX_VALUE) {
                                                    JPXImage jPXImage8 = this.img;
                                                    int uLong8 = readULong();
                                                    jPXImage8.yTileOffset = uLong8;
                                                    if (uLong8 != Integer.MAX_VALUE) {
                                                        JPXImage jPXImage9 = this.img;
                                                        int uWord = readUWord();
                                                        jPXImage9.nComps = uWord;
                                                        if (uWord != Integer.MAX_VALUE) {
                                                            if ((this.haveImgHdr && this.img.nComps != this.nComps) || this.img.xSize == 0 || this.img.ySize == 0 || this.img.xOffset >= this.img.xSize || this.img.yOffset >= this.img.ySize || this.img.xTileSize == 0 || this.img.yTileSize == 0) {
                                                                return false;
                                                            }
                                                            this.img.nXTiles = (((this.img.xSize - this.img.xTileOffset) + this.img.xTileSize) - 1) / this.img.xTileSize;
                                                            this.img.nYTiles = (((this.img.ySize - this.img.yTileOffset) + this.img.yTileSize) - 1) / this.img.yTileSize;
                                                            if (this.img.nXTiles <= 0 || this.img.nYTiles <= 0 || this.img.nXTiles >= Integer.MAX_VALUE / this.img.nYTiles) {
                                                                return false;
                                                            }
                                                            this.img.tiles = new JPXTile[this.img.nXTiles * this.img.nYTiles];
                                                            for (int i = 0; i < this.img.nXTiles * this.img.nYTiles; i++) {
                                                                this.img.tiles[i] = new JPXTile(null);
                                                                this.img.tiles[i].init = false;
                                                                this.img.tiles[i].tileComps = new JPXTileComp[this.img.nComps];
                                                                for (int comp = 0; comp < this.img.nComps; comp++) {
                                                                    this.img.tiles[i].tileComps[comp] = new JPXTileComp(null);
                                                                }
                                                            }
                                                            for (int comp2 = 0; comp2 < this.img.nComps; comp2++) {
                                                                JPXTileComp jPXTileComp = this.img.tiles[0].tileComps[comp2];
                                                                int uByte = readUByte();
                                                                jPXTileComp.precision = uByte;
                                                                if (uByte != Integer.MAX_VALUE) {
                                                                    JPXTileComp jPXTileComp2 = this.img.tiles[0].tileComps[comp2];
                                                                    int uByte2 = readUByte();
                                                                    jPXTileComp2.hSep = uByte2;
                                                                    if (uByte2 != Integer.MAX_VALUE) {
                                                                        JPXTileComp jPXTileComp3 = this.img.tiles[0].tileComps[comp2];
                                                                        int uByte3 = readUByte();
                                                                        jPXTileComp3.vSep = uByte3;
                                                                        if (uByte3 == Integer.MAX_VALUE || this.img.tiles[0].tileComps[comp2].hSep == 0 || this.img.tiles[0].tileComps[comp2].vSep == 0) {
                                                                            return false;
                                                                        }
                                                                        this.img.tiles[0].tileComps[comp2].sgned = (this.img.tiles[0].tileComps[comp2].precision & 128) != 0;
                                                                        this.img.tiles[0].tileComps[comp2].precision = (this.img.tiles[0].tileComps[comp2].precision & TransportMediator.KEYCODE_MEDIA_PAUSE) + 1;
                                                                        for (int i2 = 1; i2 < this.img.nXTiles * this.img.nYTiles; i2++) {
                                                                            this.img.tiles[i2].tileComps[comp2].sgned = this.img.tiles[0].tileComps[comp2].sgned;
                                                                            this.img.tiles[i2].tileComps[comp2].precision = this.img.tiles[0].tileComps[comp2].precision;
                                                                            this.img.tiles[i2].tileComps[comp2].hSep = this.img.tiles[0].tileComps[comp2].hSep;
                                                                            this.img.tiles[i2].tileComps[comp2].vSep = this.img.tiles[0].tileComps[comp2].vSep;
                                                                        }
                                                                    }
                                                                }
                                                                return false;
                                                            }
                                                            z = true;
                                                            break;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return false;
                case 82:
                    if (!z) {
                        return false;
                    }
                    JPXTileComp jPXTileComp4 = this.img.tiles[0].tileComps[0];
                    int uByte4 = readUByte();
                    jPXTileComp4.style = uByte4;
                    if (uByte4 != Integer.MAX_VALUE) {
                        JPXTile jPXTile = this.img.tiles[0];
                        int uByte5 = readUByte();
                        jPXTile.progOrder = uByte5;
                        if (uByte5 != Integer.MAX_VALUE) {
                            JPXTile jPXTile2 = this.img.tiles[0];
                            int uWord2 = readUWord();
                            jPXTile2.nLayers = uWord2;
                            if (uWord2 != Integer.MAX_VALUE) {
                                JPXTile jPXTile3 = this.img.tiles[0];
                                int uByte6 = readUByte();
                                jPXTile3.multiComp = uByte6;
                                if (uByte6 != Integer.MAX_VALUE) {
                                    JPXTileComp jPXTileComp5 = this.img.tiles[0].tileComps[0];
                                    int uByte7 = readUByte();
                                    jPXTileComp5.nDecompLevels = uByte7;
                                    if (uByte7 != Integer.MAX_VALUE) {
                                        JPXTileComp jPXTileComp6 = this.img.tiles[0].tileComps[0];
                                        int uByte8 = readUByte();
                                        jPXTileComp6.codeBlockW = uByte8;
                                        if (uByte8 != Integer.MAX_VALUE) {
                                            JPXTileComp jPXTileComp7 = this.img.tiles[0].tileComps[0];
                                            int uByte9 = readUByte();
                                            jPXTileComp7.codeBlockH = uByte9;
                                            if (uByte9 != Integer.MAX_VALUE) {
                                                JPXTileComp jPXTileComp8 = this.img.tiles[0].tileComps[0];
                                                int uByte10 = readUByte();
                                                jPXTileComp8.codeBlockStyle = uByte10;
                                                if (uByte10 != Integer.MAX_VALUE) {
                                                    JPXTileComp jPXTileComp9 = this.img.tiles[0].tileComps[0];
                                                    int uByte11 = readUByte();
                                                    jPXTileComp9.transform = uByte11;
                                                    if (uByte11 == Integer.MAX_VALUE || this.img.tiles[0].tileComps[0].nDecompLevels > 32 || this.img.tiles[0].tileComps[0].codeBlockW > 8 || this.img.tiles[0].tileComps[0].codeBlockH > 8) {
                                                        return false;
                                                    }
                                                    this.img.tiles[0].tileComps[0].codeBlockW += 2;
                                                    this.img.tiles[0].tileComps[0].codeBlockH += 2;
                                                    for (int i3 = 0; i3 < this.img.nXTiles * this.img.nYTiles; i3++) {
                                                        if (i3 != 0) {
                                                            this.img.tiles[i3].progOrder = this.img.tiles[0].progOrder;
                                                            this.img.tiles[i3].nLayers = this.img.tiles[0].nLayers;
                                                            this.img.tiles[i3].multiComp = this.img.tiles[0].multiComp;
                                                        }
                                                        for (int comp3 = 0; comp3 < this.img.nComps; comp3++) {
                                                            if (i3 != 0 || comp3 != 0) {
                                                                this.img.tiles[i3].tileComps[comp3].style = this.img.tiles[0].tileComps[0].style;
                                                                this.img.tiles[i3].tileComps[comp3].nDecompLevels = this.img.tiles[0].tileComps[0].nDecompLevels;
                                                                this.img.tiles[i3].tileComps[comp3].codeBlockW = this.img.tiles[0].tileComps[0].codeBlockW;
                                                                this.img.tiles[i3].tileComps[comp3].codeBlockH = this.img.tiles[0].tileComps[0].codeBlockH;
                                                                this.img.tiles[i3].tileComps[comp3].codeBlockStyle = this.img.tiles[0].tileComps[0].codeBlockStyle;
                                                                this.img.tiles[i3].tileComps[comp3].transform = this.img.tiles[0].tileComps[0].transform;
                                                            }
                                                            this.img.tiles[i3].tileComps[comp3].resLevels = new JPXResLevel[this.img.tiles[i3].tileComps[comp3].nDecompLevels + 1];
                                                            for (int r = 0; r <= this.img.tiles[i3].tileComps[comp3].nDecompLevels; r++) {
                                                                this.img.tiles[i3].tileComps[comp3].resLevels[r] = new JPXResLevel();
                                                                this.img.tiles[i3].tileComps[comp3].resLevels[r].precincts = null;
                                                            }
                                                        }
                                                    }
                                                    for (int r2 = 0; r2 <= this.img.tiles[0].tileComps[0].nDecompLevels; r2++) {
                                                        if ((this.img.tiles[0].tileComps[0].style & 1) != 0) {
                                                            int precinctSize = readUByte();
                                                            if (precinctSize == Integer.MAX_VALUE) {
                                                                return false;
                                                            }
                                                            this.img.tiles[0].tileComps[0].resLevels[r2].precinctWidth = precinctSize & 15;
                                                            this.img.tiles[0].tileComps[0].resLevels[r2].precinctHeight = (precinctSize >> 4) & 15;
                                                        } else {
                                                            this.img.tiles[0].tileComps[0].resLevels[r2].precinctWidth = 15;
                                                            this.img.tiles[0].tileComps[0].resLevels[r2].precinctHeight = 15;
                                                        }
                                                    }
                                                    for (int i4 = 0; i4 < this.img.nXTiles * this.img.nYTiles; i4++) {
                                                        for (int comp4 = 0; comp4 < this.img.nComps; comp4++) {
                                                            if (i4 != 0 || comp4 != 0) {
                                                                for (int r3 = 0; r3 <= this.img.tiles[i4].tileComps[comp4].nDecompLevels; r3++) {
                                                                    this.img.tiles[i4].tileComps[comp4].resLevels[r3].precinctWidth = this.img.tiles[0].tileComps[0].resLevels[r3].precinctWidth;
                                                                    this.img.tiles[i4].tileComps[comp4].resLevels[r3].precinctHeight = this.img.tiles[0].tileComps[0].resLevels[r3].precinctHeight;
                                                                }
                                                            }
                                                        }
                                                    }
                                                    haveCOD = 1;
                                                    setDsFactor(this.img.tiles[0].tileComps[0].nDecompLevels);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return false;
                case 83:
                    if (haveCOD == 0) {
                        return false;
                    }
                    int comp5 = 0;
                    if ((this.img.nComps <= 256 || (comp5 = readUWord()) != Integer.MAX_VALUE) && ((this.img.nComps > 256 || (comp5 = readUByte()) != Integer.MAX_VALUE) && comp5 < this.img.nComps && (style = readUByte()) != Integer.MAX_VALUE)) {
                        JPXTileComp jPXTileComp10 = this.img.tiles[0].tileComps[comp5];
                        int uByte12 = readUByte();
                        jPXTileComp10.nDecompLevels = uByte12;
                        if (uByte12 != Integer.MAX_VALUE) {
                            JPXTileComp jPXTileComp11 = this.img.tiles[0].tileComps[comp5];
                            int uByte13 = readUByte();
                            jPXTileComp11.codeBlockW = uByte13;
                            if (uByte13 != Integer.MAX_VALUE) {
                                JPXTileComp jPXTileComp12 = this.img.tiles[0].tileComps[comp5];
                                int uByte14 = readUByte();
                                jPXTileComp12.codeBlockH = uByte14;
                                if (uByte14 != Integer.MAX_VALUE) {
                                    JPXTileComp jPXTileComp13 = this.img.tiles[0].tileComps[comp5];
                                    int uByte15 = readUByte();
                                    jPXTileComp13.codeBlockStyle = uByte15;
                                    if (uByte15 != Integer.MAX_VALUE) {
                                        JPXTileComp jPXTileComp14 = this.img.tiles[0].tileComps[comp5];
                                        int uByte16 = readUByte();
                                        jPXTileComp14.transform = uByte16;
                                        if (uByte16 == Integer.MAX_VALUE || this.img.tiles[0].tileComps[comp5].nDecompLevels > 32 || this.img.tiles[0].tileComps[comp5].codeBlockW > 8 || this.img.tiles[0].tileComps[comp5].codeBlockH > 8) {
                                            return false;
                                        }
                                        this.img.tiles[0].tileComps[comp5].style = (this.img.tiles[0].tileComps[comp5].style & (-2)) | (style & 1);
                                        this.img.tiles[0].tileComps[comp5].codeBlockW += 2;
                                        this.img.tiles[0].tileComps[comp5].codeBlockH += 2;
                                        for (int i5 = 0; i5 < this.img.nXTiles * this.img.nYTiles; i5++) {
                                            if (i5 != 0) {
                                                this.img.tiles[i5].tileComps[comp5].style = this.img.tiles[0].tileComps[comp5].style;
                                                this.img.tiles[i5].tileComps[comp5].nDecompLevels = this.img.tiles[0].tileComps[comp5].nDecompLevels;
                                                this.img.tiles[i5].tileComps[comp5].codeBlockW = this.img.tiles[0].tileComps[comp5].codeBlockW;
                                                this.img.tiles[i5].tileComps[comp5].codeBlockH = this.img.tiles[0].tileComps[comp5].codeBlockH;
                                                this.img.tiles[i5].tileComps[comp5].codeBlockStyle = this.img.tiles[0].tileComps[comp5].codeBlockStyle;
                                                this.img.tiles[i5].tileComps[comp5].transform = this.img.tiles[0].tileComps[comp5].transform;
                                            }
                                            this.img.tiles[i5].tileComps[comp5].resLevels = reallocResLevelArray(this.img.tiles[i5].tileComps[comp5].resLevels, this.img.tiles[i5].tileComps[comp5].nDecompLevels + 1);
                                            for (int r4 = 0; r4 <= this.img.tiles[i5].tileComps[comp5].nDecompLevels; r4++) {
                                                this.img.tiles[i5].tileComps[comp5].resLevels[r4] = new JPXResLevel();
                                                this.img.tiles[i5].tileComps[comp5].resLevels[r4].precincts = null;
                                            }
                                        }
                                        for (int r5 = 0; r5 <= this.img.tiles[0].tileComps[comp5].nDecompLevels; r5++) {
                                            if ((this.img.tiles[0].tileComps[comp5].style & 1) != 0) {
                                                int precinctSize2 = readUByte();
                                                if (precinctSize2 == Integer.MAX_VALUE) {
                                                    return false;
                                                }
                                                this.img.tiles[0].tileComps[comp5].resLevels[r5].precinctWidth = precinctSize2 & 15;
                                                this.img.tiles[0].tileComps[comp5].resLevels[r5].precinctHeight = (precinctSize2 >> 4) & 15;
                                            } else {
                                                this.img.tiles[0].tileComps[comp5].resLevels[r5].precinctWidth = 15;
                                                this.img.tiles[0].tileComps[comp5].resLevels[r5].precinctHeight = 15;
                                            }
                                        }
                                        for (int i6 = 1; i6 < this.img.nXTiles * this.img.nYTiles; i6++) {
                                            for (int r6 = 0; r6 <= this.img.tiles[i6].tileComps[comp5].nDecompLevels; r6++) {
                                                this.img.tiles[i6].tileComps[comp5].resLevels[r6].precinctWidth = this.img.tiles[0].tileComps[comp5].resLevels[r6].precinctWidth;
                                                this.img.tiles[i6].tileComps[comp5].resLevels[r6].precinctHeight = this.img.tiles[0].tileComps[comp5].resLevels[r6].precinctHeight;
                                            }
                                        }
                                        setDsFactor(this.img.tiles[0].tileComps[0].nDecompLevels);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    return false;
                case 85:
                    for (int i7 = 0; i7 < markerHdr2.segLen - 2; i7++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 87:
                    for (int i8 = 0; i8 < markerHdr2.segLen - 2; i8++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 92:
                    if (!z) {
                        return false;
                    }
                    JPXTileComp jPXTileComp15 = this.img.tiles[0].tileComps[0];
                    int uByte17 = readUByte();
                    jPXTileComp15.quantStyle = uByte17;
                    if (uByte17 == Integer.MAX_VALUE) {
                        return false;
                    }
                    if ((this.img.tiles[0].tileComps[0].quantStyle & 31) == 0) {
                        if (markerHdr2.segLen <= 3) {
                            return false;
                        }
                        this.img.tiles[0].tileComps[0].nQuantSteps = markerHdr2.segLen - 3;
                        this.img.tiles[0].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[0].quantSteps, this.img.tiles[0].tileComps[0].nQuantSteps);
                        for (int i9 = 0; i9 < this.img.tiles[0].tileComps[0].nQuantSteps; i9++) {
                            int[] iArr = this.img.tiles[0].tileComps[0].quantSteps;
                            int uByte18 = readUByte();
                            iArr[i9] = uByte18;
                            if (uByte18 == Integer.MAX_VALUE) {
                                return false;
                            }
                        }
                    } else if ((this.img.tiles[0].tileComps[0].quantStyle & 31) == 1) {
                        this.img.tiles[0].tileComps[0].nQuantSteps = 1;
                        this.img.tiles[0].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[0].quantSteps, this.img.tiles[0].tileComps[0].nQuantSteps);
                        int[] iArr2 = this.img.tiles[0].tileComps[0].quantSteps;
                        int uWord3 = readUWord();
                        iArr2[0] = uWord3;
                        if (uWord3 == Integer.MAX_VALUE) {
                            return false;
                        }
                    } else {
                        if ((this.img.tiles[0].tileComps[0].quantStyle & 31) != 2 || markerHdr2.segLen < 5) {
                            return false;
                        }
                        this.img.tiles[0].tileComps[0].nQuantSteps = (markerHdr2.segLen - 3) / 2;
                        this.img.tiles[0].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[0].quantSteps, this.img.tiles[0].tileComps[0].nQuantSteps);
                        for (int i10 = 0; i10 < this.img.tiles[0].tileComps[0].nQuantSteps; i10++) {
                            int[] iArr3 = this.img.tiles[0].tileComps[0].quantSteps;
                            int uWord4 = readUWord();
                            iArr3[i10] = uWord4;
                            if (uWord4 == Integer.MAX_VALUE) {
                                return false;
                            }
                        }
                    }
                    for (int i11 = 0; i11 < this.img.nXTiles * this.img.nYTiles; i11++) {
                        for (int comp6 = 0; comp6 < this.img.nComps; comp6++) {
                            if (i11 != 0 || comp6 != 0) {
                                this.img.tiles[i11].tileComps[comp6].quantStyle = this.img.tiles[0].tileComps[0].quantStyle;
                                this.img.tiles[i11].tileComps[comp6].nQuantSteps = this.img.tiles[0].tileComps[0].nQuantSteps;
                                this.img.tiles[i11].tileComps[comp6].quantSteps = reallocIntArray(this.img.tiles[i11].tileComps[comp6].quantSteps, this.img.tiles[0].tileComps[0].nQuantSteps);
                                for (int j = 0; j < this.img.tiles[0].tileComps[0].nQuantSteps; j++) {
                                    this.img.tiles[i11].tileComps[comp6].quantSteps[j] = this.img.tiles[0].tileComps[0].quantSteps[j];
                                }
                            }
                        }
                    }
                    haveQCD = 1;
                    break;
                    break;
                case 93:
                    if (haveQCD == 0) {
                        return false;
                    }
                    int comp7 = 0;
                    if ((this.img.nComps <= 256 || (comp7 = readUWord()) != Integer.MAX_VALUE) && ((this.img.nComps > 256 || (comp7 = readUByte()) != Integer.MAX_VALUE) && comp7 < this.img.nComps)) {
                        JPXTileComp jPXTileComp16 = this.img.tiles[0].tileComps[comp7];
                        int uByte19 = readUByte();
                        jPXTileComp16.quantStyle = uByte19;
                        if (uByte19 != Integer.MAX_VALUE) {
                            if ((this.img.tiles[0].tileComps[comp7].quantStyle & 31) == 0) {
                                if (markerHdr2.segLen <= (this.img.nComps > 256 ? 5 : 4)) {
                                    return false;
                                }
                                this.img.tiles[0].tileComps[comp7].nQuantSteps = markerHdr2.segLen - (this.img.nComps > 256 ? 5 : 4);
                                this.img.tiles[0].tileComps[comp7].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[comp7].quantSteps, this.img.tiles[0].tileComps[comp7].nQuantSteps);
                                for (int i12 = 0; i12 < this.img.tiles[0].tileComps[comp7].nQuantSteps; i12++) {
                                    int[] iArr4 = this.img.tiles[0].tileComps[comp7].quantSteps;
                                    int uByte20 = readUByte();
                                    iArr4[i12] = uByte20;
                                    if (uByte20 == Integer.MAX_VALUE) {
                                        return false;
                                    }
                                }
                            } else if ((this.img.tiles[0].tileComps[comp7].quantStyle & 31) == 1) {
                                this.img.tiles[0].tileComps[comp7].nQuantSteps = 1;
                                this.img.tiles[0].tileComps[comp7].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[comp7].quantSteps, this.img.tiles[0].tileComps[comp7].nQuantSteps);
                                int[] iArr5 = this.img.tiles[0].tileComps[comp7].quantSteps;
                                int uWord5 = readUWord();
                                iArr5[0] = uWord5;
                                if (uWord5 == Integer.MAX_VALUE) {
                                    return false;
                                }
                            } else if ((this.img.tiles[0].tileComps[comp7].quantStyle & 31) == 2) {
                                if (markerHdr2.segLen < (this.img.nComps > 256 ? 5 : 4) + 2) {
                                    return false;
                                }
                                this.img.tiles[0].tileComps[comp7].nQuantSteps = (markerHdr2.segLen - (this.img.nComps > 256 ? 5 : 4)) / 2;
                                this.img.tiles[0].tileComps[comp7].quantSteps = reallocIntArray(this.img.tiles[0].tileComps[comp7].quantSteps, this.img.tiles[0].tileComps[comp7].nQuantSteps);
                                for (int i13 = 0; i13 < this.img.tiles[0].tileComps[comp7].nQuantSteps; i13++) {
                                    int[] iArr6 = this.img.tiles[0].tileComps[comp7].quantSteps;
                                    int uWord6 = readUWord();
                                    iArr6[i13] = uWord6;
                                    if (uWord6 == Integer.MAX_VALUE) {
                                        return false;
                                    }
                                }
                            } else {
                                return false;
                            }
                            for (int i14 = 1; i14 < this.img.nXTiles * this.img.nYTiles; i14++) {
                                this.img.tiles[i14].tileComps[comp7].quantStyle = this.img.tiles[0].tileComps[comp7].quantStyle;
                                this.img.tiles[i14].tileComps[comp7].nQuantSteps = this.img.tiles[0].tileComps[comp7].nQuantSteps;
                                this.img.tiles[i14].tileComps[comp7].quantSteps = reallocIntArray(this.img.tiles[i14].tileComps[comp7].quantSteps, this.img.tiles[0].tileComps[comp7].nQuantSteps);
                                for (int j2 = 0; j2 < this.img.tiles[0].tileComps[comp7].nQuantSteps; j2++) {
                                    this.img.tiles[i14].tileComps[comp7].quantSteps[j2] = this.img.tiles[0].tileComps[comp7].quantSteps[j2];
                                }
                            }
                            break;
                        }
                    }
                    return false;
                case 94:
                    for (int i15 = 0; i15 < markerHdr2.segLen - 2; i15++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 95:
                    for (int i16 = 0; i16 < markerHdr2.segLen - 2; i16++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 96:
                    for (int i17 = 0; i17 < markerHdr2.segLen - 2; i17++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 99:
                    for (int i18 = 0; i18 < markerHdr2.segLen - 2; i18++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 100:
                    for (int i19 = 0; i19 < markerHdr2.segLen - 2; i19++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                    break;
                case 144:
                    haveSOT = true;
                    break;
                default:
                    for (int i20 = 0; i20 < markerHdr2.segLen - 2 && this.bufStr.getChar() != -1; i20++) {
                    }
                    break;
            }
        } while (!haveSOT);
        if (!z || haveCOD == 0 || haveQCD == 0) {
            return false;
        }
        while (readTilePart(pdfObserver) && (markerHdr = readMarkerHdr()) != null) {
            if (markerHdr.segType == 144) {
                if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                    return false;
                }
            } else {
                if (markerHdr.segType != 217) {
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    boolean transformTile(JPXTile tile, PDFObserver pdfObserver) {
        if (!tile.init) {
            return false;
        }
        for (int comp = 0; comp < this.img.nComps; comp++) {
            JPXTileComp tileComp = tile.tileComps[comp];
            tileComp.data = new int[tileComp.dsW * tileComp.dsH];
            int r = 0;
            while (r <= tileComp.nDecompLevels - this.dsLevelsToSkip) {
                JPXResLevel resLevel = tileComp.resLevels[r];
                JPXPrecinct precinct = resLevel.precincts[0];
                for (int lay = 0; lay < tile.nLayers; lay++) {
                    int sb = 0;
                    while (true) {
                        if (sb >= (r == 0 ? 1 : 3)) {
                            break;
                        }
                        JPXSubband subband = precinct.subbands[sb];
                        for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
                            for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                                JPXCodeBlock cb = subband.cbs[(subband.nXCBs * cbY) + cbX];
                                if (lay == 0) {
                                    cb.touched = new char[1 << (tileComp.codeBlockW + tileComp.codeBlockH)];
                                    cb.coeffs = tileComp.data;
                                }
                                if (cb.dataOffset[lay] != 0) {
                                    this.bufStr.setPos(cb.dataOffset[lay]);
                                    if (!readCodeBlockData(tileComp, r, sb, cb, lay)) {
                                        return false;
                                    }
                                }
                            }
                        }
                        sb++;
                    }
                }
                r++;
            }
            inverseTransform(tileComp);
            if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                return false;
            }
        }
        if (!inverseMultiCompAndDC(tile)) {
            return false;
        }
        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
            return false;
        }
        return true;
    }

    boolean readTilePart(PDFObserver pdfObserver) {
        int tilePartLen;
        int tilePartIdx;
        int style;
        int tileIdx = readUWord();
        if (tileIdx != Integer.MAX_VALUE && (tilePartLen = readULong()) != Integer.MAX_VALUE && (tilePartIdx = readUByte()) != Integer.MAX_VALUE) {
            int nTileParts = readUByte();
            if (nTileParts != Integer.MAX_VALUE) {
                if ((tilePartIdx > 0 && !this.img.tiles[tileIdx].init) || tileIdx >= this.img.nXTiles * this.img.nYTiles) {
                    return false;
                }
                boolean tilePartToEOC = tilePartLen == 0;
                int tilePartLen2 = tilePartLen - 12;
                boolean haveSOD = false;
                do {
                    MarkerHdr markerHdr = readMarkerHdr();
                    if (markerHdr == null) {
                        return false;
                    }
                    tilePartLen2 -= markerHdr.segLen + 2;
                    switch (markerHdr.segType) {
                        case 82:
                            JPXTileComp jPXTileComp = this.img.tiles[tileIdx].tileComps[0];
                            int uByte = readUByte();
                            jPXTileComp.style = uByte;
                            if (uByte != Integer.MAX_VALUE) {
                                JPXTile jPXTile = this.img.tiles[tileIdx];
                                int uByte2 = readUByte();
                                jPXTile.progOrder = uByte2;
                                if (uByte2 != Integer.MAX_VALUE) {
                                    JPXTile jPXTile2 = this.img.tiles[tileIdx];
                                    int uWord = readUWord();
                                    jPXTile2.nLayers = uWord;
                                    if (uWord != Integer.MAX_VALUE) {
                                        JPXTile jPXTile3 = this.img.tiles[tileIdx];
                                        int uByte3 = readUByte();
                                        jPXTile3.multiComp = uByte3;
                                        if (uByte3 != Integer.MAX_VALUE) {
                                            JPXTileComp jPXTileComp2 = this.img.tiles[tileIdx].tileComps[0];
                                            int uByte4 = readUByte();
                                            jPXTileComp2.nDecompLevels = uByte4;
                                            if (uByte4 != Integer.MAX_VALUE) {
                                                JPXTileComp jPXTileComp3 = this.img.tiles[tileIdx].tileComps[0];
                                                int uByte5 = readUByte();
                                                jPXTileComp3.codeBlockW = uByte5;
                                                if (uByte5 != Integer.MAX_VALUE) {
                                                    JPXTileComp jPXTileComp4 = this.img.tiles[tileIdx].tileComps[0];
                                                    int uByte6 = readUByte();
                                                    jPXTileComp4.codeBlockH = uByte6;
                                                    if (uByte6 != Integer.MAX_VALUE) {
                                                        JPXTileComp jPXTileComp5 = this.img.tiles[tileIdx].tileComps[0];
                                                        int uByte7 = readUByte();
                                                        jPXTileComp5.codeBlockStyle = uByte7;
                                                        if (uByte7 != Integer.MAX_VALUE) {
                                                            JPXTileComp jPXTileComp6 = this.img.tiles[tileIdx].tileComps[0];
                                                            int uByte8 = readUByte();
                                                            jPXTileComp6.transform = uByte8;
                                                            if (uByte8 == Integer.MAX_VALUE || this.img.tiles[tileIdx].tileComps[0].nDecompLevels > 32 || this.img.tiles[tileIdx].tileComps[0].codeBlockW > 8 || this.img.tiles[tileIdx].tileComps[0].codeBlockH > 8) {
                                                                return false;
                                                            }
                                                            this.img.tiles[tileIdx].tileComps[0].codeBlockW += 2;
                                                            this.img.tiles[tileIdx].tileComps[0].codeBlockH += 2;
                                                            for (int comp = 0; comp < this.img.nComps; comp++) {
                                                                if (comp != 0) {
                                                                    this.img.tiles[tileIdx].tileComps[comp].style = this.img.tiles[tileIdx].tileComps[0].style;
                                                                    this.img.tiles[tileIdx].tileComps[comp].nDecompLevels = this.img.tiles[tileIdx].tileComps[0].nDecompLevels;
                                                                    this.img.tiles[tileIdx].tileComps[comp].codeBlockW = this.img.tiles[tileIdx].tileComps[0].codeBlockW;
                                                                    this.img.tiles[tileIdx].tileComps[comp].codeBlockH = this.img.tiles[tileIdx].tileComps[0].codeBlockH;
                                                                    this.img.tiles[tileIdx].tileComps[comp].codeBlockStyle = this.img.tiles[tileIdx].tileComps[0].codeBlockStyle;
                                                                    this.img.tiles[tileIdx].tileComps[comp].transform = this.img.tiles[tileIdx].tileComps[0].transform;
                                                                }
                                                                this.img.tiles[tileIdx].tileComps[comp].resLevels = reallocResLevelArray(this.img.tiles[tileIdx].tileComps[comp].resLevels, this.img.tiles[tileIdx].tileComps[comp].nDecompLevels + 1);
                                                                for (int r = 0; r <= this.img.tiles[tileIdx].tileComps[comp].nDecompLevels; r++) {
                                                                    this.img.tiles[tileIdx].tileComps[comp].resLevels[r] = new JPXResLevel();
                                                                    this.img.tiles[tileIdx].tileComps[comp].resLevels[r].precincts = null;
                                                                }
                                                            }
                                                            for (int r2 = 0; r2 <= this.img.tiles[tileIdx].tileComps[0].nDecompLevels; r2++) {
                                                                if ((this.img.tiles[tileIdx].tileComps[0].style & 1) != 0) {
                                                                    int precinctSize = readUByte();
                                                                    if (precinctSize == Integer.MAX_VALUE) {
                                                                        return false;
                                                                    }
                                                                    this.img.tiles[tileIdx].tileComps[0].resLevels[r2].precinctWidth = precinctSize & 15;
                                                                    this.img.tiles[tileIdx].tileComps[0].resLevels[r2].precinctHeight = (precinctSize >> 4) & 15;
                                                                } else {
                                                                    this.img.tiles[tileIdx].tileComps[0].resLevels[r2].precinctWidth = 15;
                                                                    this.img.tiles[tileIdx].tileComps[0].resLevels[r2].precinctHeight = 15;
                                                                }
                                                            }
                                                            for (int comp2 = 1; comp2 < this.img.nComps; comp2++) {
                                                                for (int r3 = 0; r3 <= this.img.tiles[tileIdx].tileComps[comp2].nDecompLevels; r3++) {
                                                                    this.img.tiles[tileIdx].tileComps[comp2].resLevels[r3].precinctWidth = this.img.tiles[tileIdx].tileComps[0].resLevels[r3].precinctWidth;
                                                                    this.img.tiles[tileIdx].tileComps[comp2].resLevels[r3].precinctHeight = this.img.tiles[tileIdx].tileComps[0].resLevels[r3].precinctHeight;
                                                                }
                                                            }
                                                            break;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            return false;
                        case 83:
                            int comp3 = 0;
                            if ((this.img.nComps <= 256 || (comp3 = readUWord()) != Integer.MAX_VALUE) && ((this.img.nComps > 256 || (comp3 = readUByte()) != Integer.MAX_VALUE) && comp3 < this.img.nComps && (style = readUByte()) != Integer.MAX_VALUE)) {
                                JPXTileComp jPXTileComp7 = this.img.tiles[tileIdx].tileComps[comp3];
                                int uByte9 = readUByte();
                                jPXTileComp7.nDecompLevels = uByte9;
                                if (uByte9 != Integer.MAX_VALUE) {
                                    JPXTileComp jPXTileComp8 = this.img.tiles[tileIdx].tileComps[comp3];
                                    int uByte10 = readUByte();
                                    jPXTileComp8.codeBlockW = uByte10;
                                    if (uByte10 != Integer.MAX_VALUE) {
                                        JPXTileComp jPXTileComp9 = this.img.tiles[tileIdx].tileComps[comp3];
                                        int uByte11 = readUByte();
                                        jPXTileComp9.codeBlockH = uByte11;
                                        if (uByte11 != Integer.MAX_VALUE) {
                                            JPXTileComp jPXTileComp10 = this.img.tiles[tileIdx].tileComps[comp3];
                                            int uByte12 = readUByte();
                                            jPXTileComp10.codeBlockStyle = uByte12;
                                            if (uByte12 != Integer.MAX_VALUE) {
                                                JPXTileComp jPXTileComp11 = this.img.tiles[tileIdx].tileComps[comp3];
                                                int uByte13 = readUByte();
                                                jPXTileComp11.transform = uByte13;
                                                if (uByte13 == Integer.MAX_VALUE || this.img.tiles[tileIdx].tileComps[comp3].nDecompLevels > 32 || this.img.tiles[tileIdx].tileComps[comp3].codeBlockW > 8 || this.img.tiles[tileIdx].tileComps[comp3].codeBlockH > 8) {
                                                    return false;
                                                }
                                                this.img.tiles[tileIdx].tileComps[comp3].style = (this.img.tiles[tileIdx].tileComps[comp3].style & (-2)) | (style & 1);
                                                this.img.tiles[tileIdx].tileComps[comp3].codeBlockW += 2;
                                                this.img.tiles[tileIdx].tileComps[comp3].codeBlockH += 2;
                                                this.img.tiles[tileIdx].tileComps[comp3].resLevels = reallocResLevelArray(this.img.tiles[tileIdx].tileComps[comp3].resLevels, this.img.tiles[tileIdx].tileComps[comp3].nDecompLevels + 1);
                                                for (int r4 = 0; r4 <= this.img.tiles[tileIdx].tileComps[comp3].nDecompLevels; r4++) {
                                                    this.img.tiles[tileIdx].tileComps[comp3].resLevels[r4] = new JPXResLevel();
                                                    this.img.tiles[tileIdx].tileComps[comp3].resLevels[r4].precincts = null;
                                                }
                                                for (int r5 = 0; r5 <= this.img.tiles[tileIdx].tileComps[comp3].nDecompLevels; r5++) {
                                                    if ((this.img.tiles[tileIdx].tileComps[comp3].style & 1) != 0) {
                                                        int precinctSize2 = readUByte();
                                                        if (precinctSize2 == Integer.MAX_VALUE) {
                                                            return false;
                                                        }
                                                        this.img.tiles[tileIdx].tileComps[comp3].resLevels[r5].precinctWidth = precinctSize2 & 15;
                                                        this.img.tiles[tileIdx].tileComps[comp3].resLevels[r5].precinctHeight = (precinctSize2 >> 4) & 15;
                                                    } else {
                                                        this.img.tiles[tileIdx].tileComps[comp3].resLevels[r5].precinctWidth = 15;
                                                        this.img.tiles[tileIdx].tileComps[comp3].resLevels[r5].precinctHeight = 15;
                                                    }
                                                }
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                            return false;
                        case 88:
                            break;
                        case 92:
                            JPXTileComp jPXTileComp12 = this.img.tiles[tileIdx].tileComps[0];
                            int uByte14 = readUByte();
                            jPXTileComp12.quantStyle = uByte14;
                            if (uByte14 == Integer.MAX_VALUE) {
                                return false;
                            }
                            if ((this.img.tiles[tileIdx].tileComps[0].quantStyle & 31) == 0) {
                                if (markerHdr.segLen <= 3) {
                                    return false;
                                }
                                this.img.tiles[tileIdx].tileComps[0].nQuantSteps = markerHdr.segLen - 3;
                                this.img.tiles[tileIdx].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[0].quantSteps, this.img.tiles[tileIdx].tileComps[0].nQuantSteps);
                                for (int i = 0; i < this.img.tiles[tileIdx].tileComps[0].nQuantSteps; i++) {
                                    int[] iArr = this.img.tiles[tileIdx].tileComps[0].quantSteps;
                                    int uByte15 = readUByte();
                                    iArr[i] = uByte15;
                                    if (uByte15 == Integer.MAX_VALUE) {
                                        return false;
                                    }
                                }
                            } else if ((this.img.tiles[tileIdx].tileComps[0].quantStyle & 31) == 1) {
                                this.img.tiles[tileIdx].tileComps[0].nQuantSteps = 1;
                                this.img.tiles[tileIdx].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[0].quantSteps, this.img.tiles[tileIdx].tileComps[0].nQuantSteps);
                                int[] iArr2 = this.img.tiles[tileIdx].tileComps[0].quantSteps;
                                int uWord2 = readUWord();
                                iArr2[0] = uWord2;
                                if (uWord2 == Integer.MAX_VALUE) {
                                    return false;
                                }
                            } else {
                                if ((this.img.tiles[tileIdx].tileComps[0].quantStyle & 31) != 2 || markerHdr.segLen < 5) {
                                    return false;
                                }
                                this.img.tiles[tileIdx].tileComps[0].nQuantSteps = (markerHdr.segLen - 3) / 2;
                                this.img.tiles[tileIdx].tileComps[0].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[0].quantSteps, this.img.tiles[tileIdx].tileComps[0].nQuantSteps);
                                for (int i2 = 0; i2 < this.img.tiles[tileIdx].tileComps[0].nQuantSteps; i2++) {
                                    int[] iArr3 = this.img.tiles[tileIdx].tileComps[0].quantSteps;
                                    int uWord3 = readUWord();
                                    iArr3[i2] = uWord3;
                                    if (uWord3 == Integer.MAX_VALUE) {
                                        return false;
                                    }
                                }
                            }
                            for (int comp4 = 1; comp4 < this.img.nComps; comp4++) {
                                this.img.tiles[tileIdx].tileComps[comp4].quantStyle = this.img.tiles[tileIdx].tileComps[0].quantStyle;
                                this.img.tiles[tileIdx].tileComps[comp4].nQuantSteps = this.img.tiles[tileIdx].tileComps[0].nQuantSteps;
                                this.img.tiles[tileIdx].tileComps[comp4].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[comp4].quantSteps, this.img.tiles[tileIdx].tileComps[0].nQuantSteps);
                                for (int j = 0; j < this.img.tiles[tileIdx].tileComps[0].nQuantSteps; j++) {
                                    this.img.tiles[tileIdx].tileComps[comp4].quantSteps[j] = this.img.tiles[tileIdx].tileComps[0].quantSteps[j];
                                }
                            }
                            break;
                            break;
                        case 93:
                            int comp5 = 0;
                            if ((this.img.nComps <= 256 || (comp5 = readUWord()) != Integer.MAX_VALUE) && ((this.img.nComps > 256 || (comp5 = readUByte()) != Integer.MAX_VALUE) && comp5 < this.img.nComps)) {
                                JPXTileComp jPXTileComp13 = this.img.tiles[tileIdx].tileComps[comp5];
                                int uByte16 = readUByte();
                                jPXTileComp13.quantStyle = uByte16;
                                if (uByte16 != Integer.MAX_VALUE) {
                                    if ((this.img.tiles[tileIdx].tileComps[comp5].quantStyle & 31) == 0) {
                                        if (markerHdr.segLen <= (this.img.nComps > 256 ? 5 : 4)) {
                                            return false;
                                        }
                                        this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps = markerHdr.segLen - (this.img.nComps > 256 ? 5 : 4);
                                        this.img.tiles[tileIdx].tileComps[comp5].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[comp5].quantSteps, this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps);
                                        for (int i3 = 0; i3 < this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps; i3++) {
                                            int[] iArr4 = this.img.tiles[tileIdx].tileComps[comp5].quantSteps;
                                            int uByte17 = readUByte();
                                            iArr4[i3] = uByte17;
                                            if (uByte17 == Integer.MAX_VALUE) {
                                                return false;
                                            }
                                        }
                                    } else if ((this.img.tiles[tileIdx].tileComps[comp5].quantStyle & 31) == 1) {
                                        this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps = 1;
                                        this.img.tiles[tileIdx].tileComps[comp5].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[comp5].quantSteps, this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps);
                                        int[] iArr5 = this.img.tiles[tileIdx].tileComps[comp5].quantSteps;
                                        int uWord4 = readUWord();
                                        iArr5[0] = uWord4;
                                        if (uWord4 == Integer.MAX_VALUE) {
                                            return false;
                                        }
                                    } else if ((this.img.tiles[tileIdx].tileComps[comp5].quantStyle & 31) == 2) {
                                        if (markerHdr.segLen < (this.img.nComps > 256 ? 5 : 4) + 2) {
                                            return false;
                                        }
                                        this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps = (markerHdr.segLen - (this.img.nComps > 256 ? 5 : 4)) / 2;
                                        this.img.tiles[tileIdx].tileComps[comp5].quantSteps = reallocIntArray(this.img.tiles[tileIdx].tileComps[comp5].quantSteps, this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps);
                                        for (int i4 = 0; i4 < this.img.tiles[tileIdx].tileComps[comp5].nQuantSteps; i4++) {
                                            int[] iArr6 = this.img.tiles[tileIdx].tileComps[comp5].quantSteps;
                                            int uWord5 = readUWord();
                                            iArr6[i4] = uWord5;
                                            if (uWord5 == Integer.MAX_VALUE) {
                                                return false;
                                            }
                                        }
                                    } else {
                                        return false;
                                    }
                                    break;
                                }
                            }
                            return false;
                        case 94:
                            for (int i5 = 0; i5 < markerHdr.segLen - 2; i5++) {
                                if (this.bufStr.getChar() == -1) {
                                    return false;
                                }
                            }
                            break;
                        case 95:
                            for (int i6 = 0; i6 < markerHdr.segLen - 2; i6++) {
                                if (this.bufStr.getChar() == -1) {
                                    return false;
                                }
                            }
                            break;
                        case 97:
                            for (int i7 = 0; i7 < markerHdr.segLen - 2; i7++) {
                                if (this.bufStr.getChar() == -1) {
                                    return false;
                                }
                            }
                            break;
                        case 100:
                            for (int i8 = 0; i8 < markerHdr.segLen - 2; i8++) {
                                if (this.bufStr.getChar() == -1) {
                                    return false;
                                }
                            }
                            break;
                        case 147:
                            haveSOD = true;
                            break;
                        default:
                            for (int i9 = 0; i9 < markerHdr.segLen - 2 && this.bufStr.getChar() != -1; i9++) {
                            }
                            break;
                    }
                    for (int i10 = 0; i10 < markerHdr.segLen - 2; i10++) {
                        if (this.bufStr.getChar() == -1) {
                            return false;
                        }
                    }
                } while (!haveSOD);
                if (tilePartIdx == 0) {
                    initializeTile(tileIdx);
                    initializeTileDsFactor(tileIdx);
                }
                return readTilePartData(tileIdx, tilePartLen2, tilePartToEOC, pdfObserver);
            }
        }
        return false;
    }

    void initializeTile(int tileIdx) {
        int n;
        JPXTile tile = this.img.tiles[tileIdx];
        tile.init = true;
        int i = tileIdx / this.img.nXTiles;
        int j = tileIdx % this.img.nXTiles;
        int i2 = this.img.xTileOffset + (this.img.xTileSize * j);
        tile.f134x0 = i2;
        if (i2 < this.img.xOffset) {
            tile.f134x0 = this.img.xOffset;
        }
        int i3 = this.img.yTileOffset + (this.img.yTileSize * i);
        tile.f136y0 = i3;
        if (i3 < this.img.yOffset) {
            tile.f136y0 = this.img.yOffset;
        }
        int i4 = this.img.xTileOffset + ((j + 1) * this.img.xTileSize);
        tile.f135x1 = i4;
        if (i4 > this.img.xSize) {
            tile.f135x1 = this.img.xSize;
        }
        int i5 = this.img.yTileOffset + ((i + 1) * this.img.yTileSize);
        tile.f137y1 = i5;
        if (i5 > this.img.ySize) {
            tile.f137y1 = this.img.ySize;
        }
        tile.comp = 0;
        tile.res = 0;
        tile.precinct = 0;
        tile.layer = 0;
        tile.maxNDecompLevels = 0;
        for (int comp = 0; comp < this.img.nComps; comp++) {
            JPXTileComp tileComp = tile.tileComps[comp];
            if (tileComp.nDecompLevels > tile.maxNDecompLevels) {
                tile.maxNDecompLevels = tileComp.nDecompLevels;
            }
            tileComp.f139x0 = ((tile.f134x0 + tileComp.hSep) - 1) / tileComp.hSep;
            tileComp.f141y0 = ((tile.f136y0 + tileComp.vSep) - 1) / tileComp.vSep;
            tileComp.f140x1 = ((tile.f135x1 + tileComp.hSep) - 1) / tileComp.hSep;
            tileComp.f142y1 = ((tile.f137y1 + tileComp.vSep) - 1) / tileComp.vSep;
            tileComp.f138w = tileComp.f140x1 - tileComp.f139x0;
            tileComp.cbW = 1 << tileComp.codeBlockW;
            tileComp.cbH = 1 << tileComp.codeBlockH;
            if (tileComp.f140x1 - tileComp.f139x0 > tileComp.f142y1 - tileComp.f141y0) {
                n = tileComp.f140x1 - tileComp.f139x0;
            } else {
                n = tileComp.f142y1 - tileComp.f141y0;
            }
            tileComp.buf = new int[n + 8];
            int r = 0;
            while (r <= tileComp.nDecompLevels) {
                JPXResLevel resLevel = tileComp.resLevels[r];
                int k = r == 0 ? tileComp.nDecompLevels : (tileComp.nDecompLevels - r) + 1;
                resLevel.f126x0 = ((tileComp.f139x0 + (1 << k)) - 1) >> k;
                resLevel.f128y0 = ((tileComp.f141y0 + (1 << k)) - 1) >> k;
                resLevel.f127x1 = ((tileComp.f140x1 + (1 << k)) - 1) >> k;
                resLevel.f129y1 = ((tileComp.f142y1 + (1 << k)) - 1) >> k;
                if (r == 0) {
                    resLevel.bx0[0] = resLevel.f126x0;
                    resLevel.by0[0] = resLevel.f128y0;
                    resLevel.bx1[0] = resLevel.f127x1;
                    resLevel.by1[0] = resLevel.f129y1;
                } else {
                    resLevel.bx0[0] = (((tileComp.f139x0 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.by0[0] = resLevel.f128y0;
                    resLevel.bx1[0] = (((tileComp.f140x1 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.by1[0] = resLevel.f129y1;
                    resLevel.bx0[1] = resLevel.f126x0;
                    resLevel.by0[1] = (((tileComp.f141y0 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.bx1[1] = resLevel.f127x1;
                    resLevel.by1[1] = (((tileComp.f142y1 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.bx0[2] = (((tileComp.f139x0 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.by0[2] = (((tileComp.f141y0 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.bx1[2] = (((tileComp.f140x1 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                    resLevel.by1[2] = (((tileComp.f142y1 - (1 << (k - 1))) + (1 << k)) - 1) >> k;
                }
                resLevel.precincts = new JPXPrecinct[1];
                for (int pre = 0; pre < 1; pre++) {
                    resLevel.precincts[pre] = new JPXPrecinct(null);
                    JPXPrecinct precinct = resLevel.precincts[pre];
                    precinct.f122x0 = resLevel.f126x0;
                    precinct.f124y0 = resLevel.f128y0;
                    precinct.f123x1 = resLevel.f127x1;
                    precinct.f125y1 = resLevel.f129y1;
                    int nSBs = r == 0 ? 1 : 3;
                    precinct.subbands = new JPXSubband[nSBs];
                    for (int sb = 0; sb < nSBs; sb++) {
                        precinct.subbands[sb] = new JPXSubband(null);
                        JPXSubband subband = precinct.subbands[sb];
                        subband.f130x0 = resLevel.bx0[sb];
                        subband.f132y0 = resLevel.by0[sb];
                        subband.f131x1 = resLevel.bx1[sb];
                        subband.f133y1 = resLevel.by1[sb];
                        subband.nXCBs = (((subband.f131x1 + (1 << tileComp.codeBlockW)) - 1) >> tileComp.codeBlockW) - (subband.f130x0 >> tileComp.codeBlockW);
                        subband.nYCBs = (((subband.f133y1 + (1 << tileComp.codeBlockH)) - 1) >> tileComp.codeBlockH) - (subband.f132y0 >> tileComp.codeBlockH);
                        int n2 = subband.nXCBs > subband.nYCBs ? subband.nXCBs : subband.nYCBs;
                        subband.maxTTLevel = 0;
                        for (int n3 = n2 - 1; n3 > 0; n3 >>= 1) {
                            subband.maxTTLevel++;
                        }
                        int n4 = 0;
                        for (int level = subband.maxTTLevel; level >= 0; level--) {
                            int nx = ((subband.nXCBs + (1 << level)) - 1) >> level;
                            int ny = ((subband.nYCBs + (1 << level)) - 1) >> level;
                            n4 += nx * ny;
                        }
                        subband.inclusion = new JPXTagTreeNode[n4];
                        subband.zeroBitPlane = new JPXTagTreeNode[n4];
                        for (int k2 = 0; k2 < n4; k2++) {
                            subband.inclusion[k2] = new JPXTagTreeNode(null);
                            subband.inclusion[k2].finished = false;
                            subband.inclusion[k2].val = 0;
                            subband.zeroBitPlane[k2] = new JPXTagTreeNode(null);
                            subband.zeroBitPlane[k2].finished = false;
                            subband.zeroBitPlane[k2].val = 0;
                        }
                        subband.cbs = new JPXCodeBlock[subband.nXCBs * subband.nYCBs];
                        int sbx0 = subband.f130x0 >> tileComp.codeBlockW;
                        int sby0 = subband.f132y0 >> tileComp.codeBlockH;
                        JPXCodeBlock[] cbArray = subband.cbs;
                        int cbOffset = 0;
                        for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
                            for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                                JPXCodeBlock cb = new JPXCodeBlock(null);
                                cbArray[cbOffset] = cb;
                                cb.f110x0 = (sbx0 + cbX) << tileComp.codeBlockW;
                                cb.f111x1 = cb.f110x0 + tileComp.cbW;
                                if (subband.f130x0 > cb.f110x0) {
                                    cb.f110x0 = subband.f130x0;
                                }
                                if (subband.f131x1 < cb.f111x1) {
                                    cb.f111x1 = subband.f131x1;
                                }
                                cb.f112y0 = (sby0 + cbY) << tileComp.codeBlockH;
                                cb.f113y1 = cb.f112y0 + tileComp.cbH;
                                if (subband.f132y0 > cb.f112y0) {
                                    cb.f112y0 = subband.f132y0;
                                }
                                if (subband.f133y1 < cb.f113y1) {
                                    cb.f113y1 = subband.f133y1;
                                }
                                cb.seen = false;
                                cb.lBlock = 3;
                                cb.nextPass = 2;
                                cb.nZeroBitPlanes = 0;
                                cb.nCodingPasses = new int[tile.nLayers];
                                cb.dataLenSize = new int[tile.nLayers];
                                for (int x = 0; x < tile.nLayers; x++) {
                                    cb.dataLenSize[x] = 1;
                                }
                                cb.dataLen = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, tile.nLayers, 1);
                                cb.dataOffset = new int[tile.nLayers];
                                cbOffset++;
                            }
                        }
                    }
                }
                r++;
            }
        }
    }

    void initializeTileDsFactor(int tileIdx) {
        int sbCoeffsOffset;
        JPXTile tile = this.img.tiles[tileIdx];
        for (int comp = 0; comp < this.img.nComps; comp++) {
            JPXTileComp tileComp = tile.tileComps[comp];
            tileComp.dsW = ((tileComp.f138w + this.dsFactor) - 1) / this.dsFactor;
            tileComp.dsH = (((tileComp.f142y1 - tileComp.f141y0) + this.dsFactor) - 1) / this.dsFactor;
            int r = 0;
            while (r <= tileComp.nDecompLevels) {
                JPXResLevel resLevel = tileComp.resLevels[r];
                for (int pre = 0; pre < 1; pre++) {
                    JPXPrecinct precinct = resLevel.precincts[pre];
                    int nSBs = r == 0 ? 1 : 3;
                    for (int sb = 0; sb < nSBs; sb++) {
                        JPXSubband subband = precinct.subbands[sb];
                        if (r == 0) {
                            sbCoeffsOffset = 0;
                        } else if (sb == 0) {
                            sbCoeffsOffset = resLevel.bx1[1] - resLevel.bx0[1];
                        } else if (sb == 1) {
                            sbCoeffsOffset = (resLevel.by1[0] - resLevel.by0[0]) * tileComp.dsW;
                        } else {
                            sbCoeffsOffset = (((resLevel.by1[0] - resLevel.by0[0]) * tileComp.dsW) + resLevel.bx1[1]) - resLevel.bx0[1];
                        }
                        JPXCodeBlock[] cbArray = subband.cbs;
                        int cbOffset = 0;
                        for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
                            for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                                JPXCodeBlock cb = cbArray[cbOffset];
                                cb.coeffsOffset = ((cb.f112y0 - subband.f132y0) * tileComp.dsW) + sbCoeffsOffset + (cb.f110x0 - subband.f130x0);
                                cbOffset++;
                            }
                        }
                    }
                }
                r++;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:105:0x0292  */
    /* JADX WARN: Code duplicated, block: B:73:0x018a  */
    boolean readTilePartData(int tileIdx, int tilePartLen, boolean tilePartToEOC, PDFObserver pdfObserver) {
        int i;
        JPXTile tile = this.img.tiles[tileIdx];
        while (true) {
            if (tilePartToEOC || tilePartLen != 0) {
                JPXTileComp tileComp = tile.tileComps[tile.comp];
                JPXResLevel resLevel = tileComp.resLevels[tile.res];
                JPXPrecinct precinct = resLevel.precincts[tile.precinct];
                startBitBuf(tilePartLen);
                if ((tileComp.style & 2) != 0) {
                    skipSOP();
                }
                int bits = readBits(1);
                if (bits == Integer.MAX_VALUE) {
                    return false;
                }
                if (bits == 0) {
                    int sb = 0;
                    while (true) {
                        if (sb < (tile.res == 0 ? 1 : 3)) {
                            JPXSubband subband = precinct.subbands[sb];
                            for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
                                for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                                    subband.cbs[(subband.nXCBs * cbY) + cbX].included = 0;
                                }
                            }
                            sb++;
                        }
                    }
                } else {
                    int sb2 = 0;
                    while (true) {
                        if (sb2 < (tile.res == 0 ? 1 : 3)) {
                            JPXSubband subband2 = precinct.subbands[sb2];
                            for (int cbY2 = 0; cbY2 < subband2.nYCBs; cbY2++) {
                                for (int cbX2 = 0; cbX2 < subband2.nXCBs; cbX2++) {
                                    JPXCodeBlock cb = subband2.cbs[(subband2.nXCBs * cbY2) + cbX2];
                                    if (cb.f110x0 >= cb.f111x1 || cb.f112y0 >= cb.f113y1) {
                                        cb.included = 0;
                                    } else {
                                        if (cb.seen) {
                                            int bits2 = readBits(1);
                                            cb.included = bits2;
                                            if (bits2 == Integer.MAX_VALUE) {
                                                return false;
                                            }
                                        } else {
                                            int ttVal = 0;
                                            int i2 = 0;
                                            for (int level = subband2.maxTTLevel; level >= 0; level--) {
                                                int nx = ((subband2.nXCBs + (1 << level)) - 1) >> level;
                                                int ny = ((subband2.nYCBs + (1 << level)) - 1) >> level;
                                                int j = ((cbY2 >> level) * nx) + i2 + (cbX2 >> level);
                                                if (!subband2.inclusion[j].finished && subband2.inclusion[j].val == 0) {
                                                    subband2.inclusion[j].val = ttVal;
                                                } else {
                                                    ttVal = subband2.inclusion[j].val;
                                                }
                                                while (!subband2.inclusion[j].finished && ttVal <= tile.layer) {
                                                    int bits3 = readBits(1);
                                                    if (bits3 == Integer.MAX_VALUE) {
                                                        return false;
                                                    }
                                                    if (bits3 == 1) {
                                                        subband2.inclusion[j].finished = true;
                                                    } else {
                                                        ttVal++;
                                                    }
                                                }
                                                subband2.inclusion[j].val = ttVal;
                                                if (ttVal <= tile.layer) {
                                                    i2 += nx * ny;
                                                } else {
                                                    if (level < 0) {
                                                        i = 1;
                                                    } else {
                                                        i = 0;
                                                    }
                                                    cb.included = i;
                                                }
                                            }
                                            if (level < 0) {
                                                i = 1;
                                            } else {
                                                i = 0;
                                            }
                                            cb.included = i;
                                        }
                                        if (cb.included == 0) {
                                            continue;
                                        } else {
                                            if (!cb.seen) {
                                                int ttVal2 = 0;
                                                int i3 = 0;
                                                for (int level2 = subband2.maxTTLevel; level2 >= 0; level2--) {
                                                    int nx2 = ((subband2.nXCBs + (1 << level2)) - 1) >> level2;
                                                    int ny2 = ((subband2.nYCBs + (1 << level2)) - 1) >> level2;
                                                    int j2 = ((cbY2 >> level2) * nx2) + i3 + (cbX2 >> level2);
                                                    if (!subband2.zeroBitPlane[j2].finished && subband2.zeroBitPlane[j2].val == 0) {
                                                        subband2.zeroBitPlane[j2].val = ttVal2;
                                                    } else {
                                                        ttVal2 = subband2.zeroBitPlane[j2].val;
                                                    }
                                                    while (!subband2.zeroBitPlane[j2].finished) {
                                                        int bits4 = readBits(1);
                                                        if (bits4 == Integer.MAX_VALUE) {
                                                            return false;
                                                        }
                                                        if (bits4 == 1) {
                                                            subband2.zeroBitPlane[j2].finished = true;
                                                        } else {
                                                            ttVal2++;
                                                        }
                                                    }
                                                    subband2.zeroBitPlane[j2].val = ttVal2;
                                                    i3 += nx2 * ny2;
                                                }
                                                cb.nZeroBitPlanes = ttVal2;
                                            }
                                            int bits5 = readBits(1);
                                            if (bits5 == Integer.MAX_VALUE) {
                                                return false;
                                            }
                                            if (bits5 == 0) {
                                                cb.nCodingPasses[tile.layer] = 1;
                                            } else {
                                                int bits6 = readBits(1);
                                                if (bits6 == Integer.MAX_VALUE) {
                                                    return false;
                                                }
                                                if (bits6 == 0) {
                                                    cb.nCodingPasses[tile.layer] = 2;
                                                } else {
                                                    int bits7 = readBits(2);
                                                    if (bits7 == Integer.MAX_VALUE) {
                                                        return false;
                                                    }
                                                    if (bits7 < 3) {
                                                        cb.nCodingPasses[tile.layer] = bits7 + 3;
                                                    } else {
                                                        int bits8 = readBits(5);
                                                        if (bits8 == Integer.MAX_VALUE) {
                                                            return false;
                                                        }
                                                        if (bits8 < 31) {
                                                            cb.nCodingPasses[tile.layer] = bits8 + 6;
                                                        } else {
                                                            int bits9 = readBits(7);
                                                            if (bits9 == Integer.MAX_VALUE) {
                                                                return false;
                                                            }
                                                            cb.nCodingPasses[tile.layer] = bits9 + 37;
                                                        }
                                                    }
                                                }
                                            }
                                            while (true) {
                                                int bits10 = readBits(1);
                                                if (bits10 == Integer.MAX_VALUE) {
                                                    return false;
                                                }
                                                if (bits10 != 0) {
                                                    cb.lBlock++;
                                                } else {
                                                    if ((tileComp.codeBlockStyle & 4) != 0) {
                                                        if (cb.nCodingPasses[tile.layer] > cb.dataLenSize[tile.layer]) {
                                                            int[] temp = new int[cb.nCodingPasses[tile.layer]];
                                                            System.arraycopy(cb.dataLen[tile.layer], 0, temp, 0, cb.dataLenSize[tile.layer]);
                                                            cb.dataLen[tile.layer] = temp;
                                                            cb.dataLenSize = cb.nCodingPasses;
                                                        }
                                                        for (int i4 = 0; i4 < cb.nCodingPasses[tile.layer]; i4++) {
                                                            int[] iArr = cb.dataLen[tile.layer];
                                                            int bits11 = readBits(cb.lBlock);
                                                            iArr[i4] = bits11;
                                                            if (bits11 == Integer.MAX_VALUE) {
                                                                return false;
                                                            }
                                                        }
                                                        break;
                                                    }
                                                    int n = cb.lBlock;
                                                    for (int i5 = cb.nCodingPasses[tile.layer] >> 1; i5 != 0; i5 >>= 1) {
                                                        n++;
                                                    }
                                                    int[] iArr2 = cb.dataLen[tile.layer];
                                                    int bits12 = readBits(n);
                                                    iArr2[0] = bits12;
                                                    if (bits12 != Integer.MAX_VALUE) {
                                                        break;
                                                    }
                                                    return false;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            sb2++;
                        }
                    }
                }
                if ((tileComp.style & 4) != 0) {
                    skipEPH();
                }
                tilePartLen = finishBitBuf();
                int sb3 = 0;
                while (true) {
                    if (sb3 < (tile.res == 0 ? 1 : 3)) {
                        JPXSubband subband3 = precinct.subbands[sb3];
                        for (int cbY3 = 0; cbY3 < subband3.nYCBs; cbY3++) {
                            for (int cbX3 = 0; cbX3 < subband3.nXCBs; cbX3++) {
                                JPXCodeBlock cb2 = subband3.cbs[(subband3.nXCBs * cbY3) + cbX3];
                                if (cb2.included != 0) {
                                    cb2.dataOffset[tile.layer] = this.bufStr.getPos();
                                    if ((tileComp.codeBlockStyle & 4) != 0) {
                                        for (int i6 = 0; i6 < cb2.nCodingPasses[tile.layer]; i6++) {
                                            tilePartLen -= cb2.dataLen[tile.layer][i6];
                                            this.bufStr.skipChars(cb2.dataLen[tile.layer][i6]);
                                        }
                                    } else {
                                        tilePartLen -= cb2.dataLen[tile.layer][0];
                                        this.bufStr.skipChars(cb2.dataLen[tile.layer][0]);
                                    }
                                    cb2.seen = true;
                                }
                            }
                        }
                        sb3++;
                    } else {
                        switch (tile.progOrder) {
                            case 0:
                                int i7 = tile.comp + 1;
                                tile.comp = i7;
                                if (i7 == this.img.nComps) {
                                    tile.comp = 0;
                                    int i8 = tile.res + 1;
                                    tile.res = i8;
                                    if (i8 == tile.maxNDecompLevels + 1) {
                                        tile.res = 0;
                                        int i9 = tile.layer + 1;
                                        tile.layer = i9;
                                        if (i9 == tile.nLayers) {
                                            tile.layer = 0;
                                        }
                                    }
                                }
                                break;
                            case 1:
                                int i10 = tile.comp + 1;
                                tile.comp = i10;
                                if (i10 == this.img.nComps) {
                                    tile.comp = 0;
                                    int i11 = tile.layer + 1;
                                    tile.layer = i11;
                                    if (i11 == tile.nLayers) {
                                        tile.layer = 0;
                                        int i12 = tile.res + 1;
                                        tile.res = i12;
                                        if (i12 == tile.maxNDecompLevels + 1) {
                                            tile.res = 0;
                                        }
                                    }
                                }
                                break;
                            case 2:
                                int i13 = tile.layer + 1;
                                tile.layer = i13;
                                if (i13 == tile.nLayers) {
                                    tile.layer = 0;
                                    int i14 = tile.comp + 1;
                                    tile.comp = i14;
                                    if (i14 == this.img.nComps) {
                                        tile.comp = 0;
                                        int i15 = tile.res + 1;
                                        tile.res = i15;
                                        if (i15 == tile.maxNDecompLevels + 1) {
                                            tile.res = 0;
                                        }
                                    }
                                }
                                break;
                            case 3:
                                int i16 = tile.layer + 1;
                                tile.layer = i16;
                                if (i16 == tile.nLayers) {
                                    tile.layer = 0;
                                    int i17 = tile.res + 1;
                                    tile.res = i17;
                                    if (i17 == tile.maxNDecompLevels + 1) {
                                        tile.res = 0;
                                        int i18 = tile.comp + 1;
                                        tile.comp = i18;
                                        if (i18 == this.img.nComps) {
                                            tile.comp = 0;
                                        }
                                    }
                                }
                                break;
                            case 4:
                                int i19 = tile.layer + 1;
                                tile.layer = i19;
                                if (i19 == tile.nLayers) {
                                    tile.layer = 0;
                                    int i20 = tile.res + 1;
                                    tile.res = i20;
                                    if (i20 == tile.maxNDecompLevels + 1) {
                                        tile.res = 0;
                                        int i21 = tile.comp + 1;
                                        tile.comp = i21;
                                        if (i21 == this.img.nComps) {
                                            tile.comp = 0;
                                        }
                                    }
                                }
                                break;
                        }
                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                            return false;
                        }
                    }
                }
            } else {
                return true;
            }
        }
    }

    boolean readCodeBlockData(JPXTileComp tileComp, int res, int sb, JPXCodeBlock cb, int layer) {
        if (cb.arithDecoder != null) {
            cb.arithDecoder.restart(cb.dataLen[layer][0]);
        } else {
            cb.arithDecoder = new JArithmeticDecoder();
            cb.arithDecoder.setStream(this.bufStr, cb.dataLen[layer][0]);
            cb.arithDecoder.start();
            cb.stats = new JArithmeticDecoderStats(19);
            cb.stats.setEntry(0, 4, 0);
            cb.stats.setEntry(17, 3, 0);
            cb.stats.setEntry(18, 46, 0);
        }
        for (int i = 0; i < cb.nCodingPasses[layer]; i++) {
            if ((tileComp.codeBlockStyle & 4) != 0 && i > 0) {
                cb.arithDecoder.setStream(this.bufStr, cb.dataLen[layer][i]);
                cb.arithDecoder.start();
            }
            switch (cb.nextPass) {
                case 0:
                    DoCodeBlockSigPropPass(tileComp, res, sb, cb);
                    cb.nextPass++;
                    break;
                case 1:
                    DoCodeBlockMagRefPass(tileComp, res, sb, cb);
                    cb.nextPass++;
                    break;
                case 2:
                    DoCodeBlockCleanupPass(tileComp, res, sb, cb);
                    cb.nextPass = 0;
                    break;
            }
            if ((tileComp.codeBlockStyle & 2) != 0) {
                cb.stats.reset();
                cb.stats.setEntry(0, 4, 0);
                cb.stats.setEntry(17, 3, 0);
                cb.stats.setEntry(18, 46, 0);
            }
            if ((tileComp.codeBlockStyle & 4) != 0) {
                cb.arithDecoder.cleanup();
            }
        }
        cb.arithDecoder.cleanup();
        return true;
    }

    void DoCodeBlockSigPropPass(JPXTileComp tileComp, int res, int sb, JPXCodeBlock cb) {
        int coeff0OffsetInc = tileComp.dsW * 4;
        int touched0OffsetInc = 4 << tileComp.codeBlockW;
        int y0 = cb.f112y0;
        int coeff0Offset = cb.coeffsOffset;
        int[] coeff = cb.coeffs;
        int touched0Offset = 0;
        char[] touched = cb.touched;
        while (y0 < cb.f113y1) {
            int x = cb.f110x0;
            int coeff1Offset = coeff0Offset;
            int touched1Offset = touched0Offset;
            while (x < cb.f111x1) {
                int y1 = 0;
                int coeffOffset = coeff1Offset;
                int touchedOffset = touched1Offset;
                while (y1 < 4 && y0 + y1 < cb.f113y1) {
                    if (coeff[coeffOffset] == 0) {
                        int diag = 0;
                        int vert = 0;
                        int horiz = 0;
                        int vertSign = 2;
                        int horizSign = 2;
                        if (x > cb.f110x0) {
                            if (coeff[coeffOffset - 1] != 0) {
                                horiz = 0 + 1;
                                horizSign = 2 + (coeff[coeffOffset + (-1)] < 0 ? -1 : 1);
                            }
                            if (y0 + y1 > cb.f112y0) {
                                diag = 0 + (coeff[(coeffOffset - tileComp.dsW) + (-1)] != 0 ? 1 : 0);
                            }
                            if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                diag += coeff[(tileComp.dsW + coeffOffset) + (-1)] != 0 ? 1 : 0;
                            }
                        }
                        if (x < cb.f111x1 - 1) {
                            if (coeff[coeffOffset + 1] != 0) {
                                horiz++;
                                horizSign += coeff[coeffOffset + 1] < 0 ? -1 : 1;
                            }
                            if (y0 + y1 > cb.f112y0) {
                                diag += coeff[(coeffOffset - tileComp.dsW) + 1] != 0 ? 1 : 0;
                            }
                            if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                diag += coeff[(tileComp.dsW + coeffOffset) + 1] != 0 ? 1 : 0;
                            }
                        }
                        if (y0 + y1 > cb.f112y0 && coeff[coeffOffset - tileComp.dsW] != 0) {
                            vert = 0 + 1;
                            vertSign = 2 + (coeff[coeffOffset - tileComp.dsW] < 0 ? -1 : 1);
                        }
                        if (y0 + y1 < cb.f113y1 - 1 && (((tileComp.codeBlockStyle & 8) == 0 || y1 < 3) && coeff[tileComp.dsW + coeffOffset] != 0)) {
                            vert++;
                            vertSign += coeff[tileComp.dsW + coeffOffset] < 0 ? -1 : 1;
                        }
                        int cx = sigPropContext[horiz][vert][diag][res == 0 ? 1 : sb];
                        if (cx != 0) {
                            if (cb.arithDecoder.decodeBit(cx, cb.stats) != 0) {
                                int cx2 = signContext[horizSign][vertSign][0];
                                int xorBit = signContext[horizSign][vertSign][1];
                                if ((cb.arithDecoder.decodeBit(cx2, cb.stats) ^ xorBit) != 0) {
                                    coeff[coeffOffset] = -1;
                                } else {
                                    coeff[coeffOffset] = 1;
                                }
                            }
                            touched[touchedOffset] = 1;
                        }
                    }
                    y1++;
                    coeffOffset += tileComp.dsW;
                    touchedOffset += tileComp.cbW;
                }
                x++;
                coeff1Offset++;
                touched1Offset++;
            }
            y0 += 4;
            coeff0Offset += coeff0OffsetInc;
            touched0Offset += touched0OffsetInc;
        }
    }

    void DoCodeBlockMagRefPass(JPXTileComp tileComp, int res, int sb, JPXCodeBlock cb) {
        int cx;
        int coeff0OffsetInc = tileComp.dsW * 4;
        int touched0OffsetInc = 4 << tileComp.codeBlockW;
        int y0 = cb.f112y0;
        int coeff0Offset = cb.coeffsOffset;
        int[] coeff = cb.coeffs;
        int touched0Offset = 0;
        char[] touched = cb.touched;
        while (y0 < cb.f113y1) {
            int x = cb.f110x0;
            int coeff1Offset = coeff0Offset;
            int touched1Offset = touched0Offset;
            while (x < cb.f111x1) {
                int y1 = 0;
                int coeffOffset = coeff1Offset;
                int touchedOffset = touched1Offset;
                while (y1 < 4 && y0 + y1 < cb.f113y1) {
                    if (coeff[coeffOffset] != 0 && touched[touchedOffset] == 0) {
                        if (coeff[coeffOffset] == 1 || coeff[coeffOffset] == -1) {
                            int all = 0;
                            if (x > cb.f110x0) {
                                all = 0 + (coeff[coeffOffset + (-1)] != 0 ? 1 : 0);
                                if (y0 + y1 > cb.f112y0) {
                                    all += coeff[(coeffOffset - tileComp.dsW) + (-1)] != 0 ? 1 : 0;
                                }
                                if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                    all += coeff[(tileComp.dsW + coeffOffset) + (-1)] != 0 ? 1 : 0;
                                }
                            }
                            if (x < cb.f111x1 - 1) {
                                all += coeff[coeffOffset + 1] != 0 ? 1 : 0;
                                if (y0 + y1 > cb.f112y0) {
                                    all += coeff[(coeffOffset - tileComp.dsW) + 1] != 0 ? 1 : 0;
                                }
                                if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                    all += coeff[(tileComp.dsW + coeffOffset) + 1] != 0 ? 1 : 0;
                                }
                            }
                            if (y0 + y1 > cb.f112y0) {
                                all += coeff[coeffOffset - tileComp.dsW] != 0 ? 1 : 0;
                            }
                            if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                all += coeff[tileComp.dsW + coeffOffset] != 0 ? 1 : 0;
                            }
                            cx = all != 0 ? 15 : 14;
                        } else {
                            cx = 16;
                        }
                        int bit = cb.arithDecoder.decodeBit(cx, cb.stats);
                        if (coeff[coeffOffset] < 0) {
                            coeff[coeffOffset] = (coeff[coeffOffset] << 1) - bit;
                        } else {
                            coeff[coeffOffset] = (coeff[coeffOffset] << 1) + bit;
                        }
                        touched[touchedOffset] = 1;
                    }
                    y1++;
                    coeffOffset += tileComp.dsW;
                    touchedOffset += tileComp.cbW;
                }
                x++;
                coeff1Offset++;
                touched1Offset++;
            }
            y0 += 4;
            coeff0Offset += coeff0OffsetInc;
            touched0Offset += touched0OffsetInc;
        }
    }

    void DoCodeBlockCleanupPass(JPXTileComp tileComp, int res, int sb, JPXCodeBlock cb) {
        int coeff0OffsetInc = tileComp.dsW * 4;
        int touched0OffsetInc = 4 << tileComp.codeBlockW;
        int y0 = cb.f112y0;
        int coeff0Offset = cb.coeffsOffset;
        int[] coeff = cb.coeffs;
        int touched0Offset = 0;
        char[] touched = cb.touched;
        while (y0 < cb.f113y1) {
            int x = cb.f110x0;
            int coeff1Offset = coeff0Offset;
            int touched1Offset = touched0Offset;
            while (x < cb.f111x1) {
                int y1 = 0;
                if (y0 + 3 < cb.f113y1 && touched[touched1Offset] == 0 && touched[tileComp.cbW + touched1Offset] == 0 && touched[(tileComp.cbW * 2) + touched1Offset] == 0 && touched[(tileComp.cbW * 3) + touched1Offset] == 0 && ((x == cb.f110x0 || y0 == cb.f112y0 || coeff[(coeff1Offset - tileComp.dsW) - 1] == 0) && ((y0 == cb.f112y0 || coeff[coeff1Offset - tileComp.dsW] == 0) && ((x == cb.f111x1 - 1 || y0 == cb.f112y0 || coeff[(coeff1Offset - tileComp.dsW) + 1] == 0) && ((x == cb.f110x0 || (coeff[coeff1Offset - 1] == 0 && coeff[(tileComp.dsW + coeff1Offset) - 1] == 0 && coeff[((tileComp.dsW * 2) + coeff1Offset) - 1] == 0 && coeff[((tileComp.dsW * 3) + coeff1Offset) - 1] == 0)) && ((x == cb.f111x1 - 1 || (coeff[coeff1Offset + 1] == 0 && coeff[tileComp.dsW + coeff1Offset + 1] == 0 && coeff[(tileComp.dsW * 2) + coeff1Offset + 1] == 0 && coeff[(tileComp.dsW * 3) + coeff1Offset + 1] == 0)) && ((tileComp.codeBlockStyle & 8) != 0 || ((x == cb.f110x0 || y0 + 4 == cb.f113y1 || coeff[((tileComp.dsW * 4) + coeff1Offset) - 1] == 0) && ((y0 + 4 == cb.f113y1 || coeff[(tileComp.dsW * 4) + coeff1Offset] == 0) && (x == cb.f111x1 - 1 || y0 + 4 == cb.f113y1 || coeff[(tileComp.dsW * 4) + coeff1Offset + 1] == 0)))))))))) {
                    if (cb.arithDecoder.decodeBit(17, cb.stats) != 0) {
                        int y2 = (cb.arithDecoder.decodeBit(18, cb.stats) << 1) | cb.arithDecoder.decodeBit(18, cb.stats);
                        int coeffOffset = coeff1Offset + (tileComp.dsW * y2);
                        int cx = signContext[2][2][0];
                        int xorBit = signContext[2][2][1];
                        if ((cb.arithDecoder.decodeBit(cx, cb.stats) ^ xorBit) != 0) {
                            coeff[coeffOffset] = -1;
                        } else {
                            coeff[coeffOffset] = 1;
                        }
                        y1 = y2 + 1;
                    } else {
                        y1 = 4;
                    }
                }
                int coeffOffset2 = coeff1Offset + (tileComp.dsW * y1);
                int touchedOffset = touched1Offset + (y1 << tileComp.codeBlockW);
                while (y1 < 4 && y0 + y1 < cb.f113y1) {
                    if (touched[touchedOffset] == 0) {
                        int diag = 0;
                        int vert = 0;
                        int horiz = 0;
                        int vertSign = 2;
                        int horizSign = 2;
                        if (x > cb.f110x0) {
                            if (coeff[coeffOffset2 - 1] != 0) {
                                horiz = 0 + 1;
                                horizSign = 2 + (coeff[coeffOffset2 + (-1)] < 0 ? -1 : 1);
                            }
                            if (y0 + y1 > cb.f112y0) {
                                diag = 0 + (coeff[(coeffOffset2 - tileComp.dsW) + (-1)] != 0 ? 1 : 0);
                            }
                            if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                diag += coeff[(tileComp.dsW + coeffOffset2) + (-1)] != 0 ? 1 : 0;
                            }
                        }
                        if (x < cb.f111x1 - 1) {
                            if (coeff[coeffOffset2 + 1] != 0) {
                                horiz++;
                                horizSign += coeff[coeffOffset2 + 1] < 0 ? -1 : 1;
                            }
                            if (y0 + y1 > cb.f112y0) {
                                diag += coeff[(coeffOffset2 - tileComp.dsW) + 1] != 0 ? 1 : 0;
                            }
                            if (y0 + y1 < cb.f113y1 - 1 && ((tileComp.codeBlockStyle & 8) == 0 || y1 < 3)) {
                                diag += coeff[(tileComp.dsW + coeffOffset2) + 1] != 0 ? 1 : 0;
                            }
                        }
                        if (y0 + y1 > cb.f112y0 && coeff[coeffOffset2 - tileComp.dsW] != 0) {
                            vert = 0 + 1;
                            vertSign = 2 + (coeff[coeffOffset2 - tileComp.dsW] < 0 ? -1 : 1);
                        }
                        if (y0 + y1 < cb.f113y1 - 1 && (((tileComp.codeBlockStyle & 8) == 0 || y1 < 3) && coeff[tileComp.dsW + coeffOffset2] != 0)) {
                            vert++;
                            vertSign += coeff[tileComp.dsW + coeffOffset2] < 0 ? -1 : 1;
                        }
                        int cx2 = sigPropContext[horiz][vert][diag][res == 0 ? 1 : sb];
                        if (cb.arithDecoder.decodeBit(cx2, cb.stats) != 0) {
                            int cx3 = signContext[horizSign][vertSign][0];
                            int xorBit2 = signContext[horizSign][vertSign][1];
                            if ((cb.arithDecoder.decodeBit(cx3, cb.stats) ^ xorBit2) != 0) {
                                coeff[coeffOffset2] = -1;
                            } else {
                                coeff[coeffOffset2] = 1;
                            }
                        }
                    } else {
                        touched[touchedOffset] = 0;
                    }
                    y1++;
                    coeffOffset2 += tileComp.dsW;
                    touchedOffset += tileComp.cbW;
                }
                x++;
                coeff1Offset++;
                touched1Offset++;
            }
            y0 += 4;
            coeff0Offset += coeff0OffsetInc;
            touched0Offset += touched0OffsetInc;
        }
        cb.len++;
        if ((tileComp.codeBlockStyle & 32) != 0) {
            int segSym = cb.arithDecoder.decodeBit(18, cb.stats) << 3;
            int iDecodeBit = cb.arithDecoder.decodeBit(18, cb.stats) | segSym | (cb.arithDecoder.decodeBit(18, cb.stats) << 2) | (cb.arithDecoder.decodeBit(18, cb.stats) << 1);
        }
    }

    void inverseTransform(JPXTileComp tileComp) {
        int shift;
        double mu;
        JPXResLevel resLevel = tileComp.resLevels[0];
        JPXPrecinct precinct = resLevel.precincts[0];
        JPXSubband subband = precinct.subbands[0];
        int qStyle = tileComp.quantStyle & 31;
        int guard = (tileComp.quantStyle >> 5) & 7;
        if (qStyle == 0) {
            int eps = (tileComp.quantSteps[0] >> 3) & 31;
            shift = (guard + eps) - 1;
            mu = 0.0d;
        } else {
            shift = (guard - 1) + tileComp.precision;
            mu = ((double) ((tileComp.quantSteps[0] & 2047) + 2048)) / 2048.0d;
        }
        if (tileComp.transform == 0) {
            shift += 3;
        }
        JPXCodeBlock[] cb = subband.cbs;
        int cbOffset = 0;
        for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
            for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                int y = cb[cbOffset].f112y0;
                int coeff0Offset = cb[cbOffset].coeffsOffset;
                int[] coeff = cb[cbOffset].coeffs;
                int touched0Offset = 0;
                char[] touched = cb[cbOffset].touched;
                while (y < cb[cbOffset].f113y1) {
                    int x = cb[cbOffset].f110x0;
                    int coeffOffset = coeff0Offset;
                    int touchedOffset = touched0Offset;
                    while (x < cb[cbOffset].f111x1) {
                        int val = coeff[coeffOffset];
                        if (val != 0) {
                            int shift2 = shift - ((cb[cbOffset].nZeroBitPlanes + cb[cbOffset].len) + touched[touchedOffset]);
                            if (shift2 > 0) {
                                if (val < 0) {
                                    val = (val << shift2) - (1 << (shift2 - 1));
                                } else {
                                    val = (val << shift2) + (1 << (shift2 - 1));
                                }
                            } else {
                                val >>= -shift2;
                            }
                            if (qStyle == 0) {
                                if (tileComp.transform == 0) {
                                    val &= -8;
                                }
                            } else {
                                val = (int) (((double) val) * mu);
                            }
                        }
                        coeff[coeffOffset] = val;
                        x++;
                        coeffOffset++;
                        touchedOffset++;
                    }
                    y++;
                    coeff0Offset += tileComp.dsW;
                    touched0Offset += tileComp.cbW;
                }
                cbOffset++;
            }
        }
        for (int r = 1; r <= tileComp.nDecompLevels - this.dsLevelsToSkip; r++) {
            JPXResLevel resLevel2 = tileComp.resLevels[r];
            inverseTransformLevel(tileComp, r, resLevel2);
        }
    }

    void inverseTransformLevel(JPXTileComp tileComp, int r, JPXResLevel resLevel) {
        int shift;
        double mu;
        int val;
        int qStyle = tileComp.quantStyle & 31;
        int guard = (tileComp.quantStyle >> 5) & 7;
        JPXPrecinct precinct = resLevel.precincts[0];
        for (int sb = 0; sb < 3; sb++) {
            if (qStyle == 0) {
                int eps = (tileComp.quantSteps[((r * 3) - 2) + sb] >> 3) & 31;
                shift = (guard + eps) - 1;
                mu = 0.0d;
            } else {
                shift = guard + tileComp.precision;
                if (sb == 2) {
                    shift++;
                }
                int t = tileComp.quantSteps[qStyle == 1 ? 0 : ((r * 3) - 2) + sb];
                mu = ((double) ((t & 2047) + 2048)) / 2048.0d;
            }
            if (tileComp.transform == 0) {
                shift += 3;
            }
            JPXSubband subband = precinct.subbands[sb];
            JPXCodeBlock[] cbs = subband.cbs;
            int cbOffset = 0;
            for (int cbY = 0; cbY < subband.nYCBs; cbY++) {
                for (int cbX = 0; cbX < subband.nXCBs; cbX++) {
                    JPXCodeBlock cb = cbs[cbOffset];
                    int[] coeff = cb.coeffs;
                    char[] touched = cb.touched;
                    int y = cb.f112y0;
                    int coeff0Offset = cb.coeffsOffset;
                    int touched0Offset = 0;
                    while (y < cb.f113y1) {
                        int x = cb.f110x0;
                        int coeffOffset = coeff0Offset;
                        int touchedOffset = touched0Offset;
                        while (x < cb.f111x1) {
                            int val2 = coeff[coeffOffset];
                            if (val2 != 0) {
                                int shift2 = shift - ((cb.nZeroBitPlanes + cb.len) + touched[touchedOffset]);
                                if (shift2 > 0) {
                                    if (val2 < 0) {
                                        val = (val2 << shift2) - (1 << (shift2 - 1));
                                    } else {
                                        val = (val2 << shift2) + (1 << (shift2 - 1));
                                    }
                                } else {
                                    val = val2 >> (-shift2);
                                }
                                if (qStyle == 0) {
                                    if (tileComp.transform == 0) {
                                        val &= -8;
                                    }
                                } else {
                                    val = (int) (((double) val) * mu);
                                }
                                coeff[coeffOffset] = val;
                            }
                            x++;
                            coeffOffset++;
                            touchedOffset++;
                        }
                        y++;
                        coeff0Offset += tileComp.dsW;
                        touched0Offset += tileComp.cbW;
                    }
                    cb.touched = null;
                    cbOffset++;
                }
            }
        }
        inverseTransformPrepareData(tileComp, r, resLevel);
    }

    void inverseTransformPrepareData(JPXTileComp tileComp, int r, JPXResLevel resLevel) {
        int offset;
        int offset2;
        JPXPrecinct precinct = resLevel.precincts[0];
        int nx1 = precinct.subbands[1].f131x1 - precinct.subbands[1].f130x0;
        int nx2 = (precinct.subbands[0].f131x1 + nx1) - precinct.subbands[0].f130x0;
        int ny1 = precinct.subbands[0].f133y1 - precinct.subbands[0].f132y0;
        int ny2 = (precinct.subbands[1].f133y1 + ny1) - precinct.subbands[1].f132y0;
        if (r == tileComp.nDecompLevels) {
            offset = (tileComp.f139x0 & 1) + 3;
        } else {
            offset = (tileComp.resLevels[r + 1].f126x0 & 1) + 3;
        }
        int[] bufPtr = tileComp.buf;
        int y = 0;
        int[] dataPtr = tileComp.data;
        int dataPtrOffset = 0;
        while (y < ny2) {
            if (precinct.subbands[0].f130x0 == precinct.subbands[1].f130x0) {
                int x = 0;
                int bufPtrOffset = offset;
                while (x < nx1) {
                    bufPtr[bufPtrOffset] = dataPtr[dataPtrOffset + x];
                    x++;
                    bufPtrOffset += 2;
                }
                int x2 = nx1;
                int bufPtrOffset2 = offset + 1;
                while (x2 < nx2) {
                    bufPtr[bufPtrOffset2] = dataPtr[dataPtrOffset + x2];
                    x2++;
                    bufPtrOffset2 += 2;
                }
            } else {
                int x3 = 0;
                int bufPtrOffset3 = offset + 1;
                while (x3 < nx1) {
                    bufPtr[bufPtrOffset3] = dataPtr[dataPtrOffset + x3];
                    x3++;
                    bufPtrOffset3 += 2;
                }
                int x4 = nx1;
                int bufPtrOffset4 = offset;
                while (x4 < nx2) {
                    bufPtr[bufPtrOffset4] = dataPtr[dataPtrOffset + x4];
                    x4++;
                    bufPtrOffset4 += 2;
                }
            }
            inverseTransform1D(tileComp, tileComp.buf, offset, nx2);
            int x5 = 0;
            int bufPtrOffset5 = offset;
            while (x5 < nx2) {
                dataPtr[dataPtrOffset + x5] = bufPtr[bufPtrOffset5];
                x5++;
                bufPtrOffset5++;
            }
            y++;
            dataPtrOffset += tileComp.dsW;
        }
        if (r == tileComp.nDecompLevels) {
            offset2 = (tileComp.f141y0 & 1) + 3;
        } else {
            offset2 = (tileComp.resLevels[r + 1].f128y0 & 1) + 3;
        }
        int x6 = 0;
        int[] dataPtr2 = tileComp.data;
        int dataPtrOffset2 = 0;
        while (x6 < nx2) {
            if (precinct.subbands[1].f132y0 == precinct.subbands[0].f132y0) {
                int dOffset = dataPtrOffset2;
                int y2 = 0;
                int bufPtrOffset6 = offset2;
                while (y2 < ny1) {
                    bufPtr[bufPtrOffset6] = dataPtr2[dOffset];
                    y2++;
                    bufPtrOffset6 += 2;
                    dOffset += tileComp.dsW;
                }
                int dOffset2 = dataPtrOffset2 + (tileComp.dsW * ny1);
                int y3 = ny1;
                int bufPtrOffset7 = offset2 + 1;
                while (y3 < ny2) {
                    bufPtr[bufPtrOffset7] = dataPtr2[dOffset2];
                    y3++;
                    bufPtrOffset7 += 2;
                    dOffset2 += tileComp.dsW;
                }
            } else {
                int dOffset3 = dataPtrOffset2;
                int y4 = 0;
                int bufPtrOffset8 = offset2 + 1;
                while (y4 < ny1) {
                    bufPtr[bufPtrOffset8] = dataPtr2[dOffset3];
                    y4++;
                    bufPtrOffset8 += 2;
                    dOffset3 += tileComp.dsW;
                }
                int dOffset4 = dataPtrOffset2 + (tileComp.dsW * ny1);
                int y5 = ny1;
                int bufPtrOffset9 = offset2;
                while (y5 < ny2) {
                    bufPtr[bufPtrOffset9] = dataPtr2[dOffset4];
                    y5++;
                    bufPtrOffset9 += 2;
                    dOffset4 += tileComp.dsW;
                }
            }
            inverseTransform1D(tileComp, tileComp.buf, offset2, ny2);
            int dOffset5 = dataPtrOffset2;
            int y6 = 0;
            int bufPtrOffset10 = offset2;
            while (y6 < ny2) {
                dataPtr2[dOffset5] = bufPtr[bufPtrOffset10];
                y6++;
                bufPtrOffset10++;
                dOffset5 += tileComp.dsW;
            }
            x6++;
            dataPtrOffset2++;
        }
    }

    void inverseTransform1D(JPXTileComp tileComp, int[] data, int offset, int n) {
        if (n == 1) {
            if (offset == 4) {
                data[0] = data[0] >> 1;
                return;
            }
            return;
        }
        int end = offset + n;
        data[end] = data[end - 2];
        if (n == 2) {
            data[end + 1] = data[offset + 1];
            data[end + 2] = data[offset];
            data[end + 3] = data[offset + 1];
        } else {
            data[end + 1] = data[end - 3];
            if (n == 3) {
                data[end + 2] = data[offset + 1];
                data[end + 3] = data[offset + 2];
            } else {
                data[end + 2] = data[end - 4];
                if (n == 4) {
                    data[end + 3] = data[offset + 1];
                } else {
                    data[end + 3] = data[end - 5];
                }
            }
        }
        data[offset - 1] = data[offset + 1];
        data[offset - 2] = data[offset + 2];
        data[offset - 3] = data[offset + 3];
        if (offset == 4) {
            data[0] = data[offset + 4];
        }
        if (tileComp.transform == 0) {
            int endLoop = end + 2;
            int i = 0;
            while (i < endLoop) {
                data[i] = (data[i] * idwtIKappaInt) >> 12;
                int i2 = i + 1;
                data[i2] = (data[i2] * idwtKappaInt) >> 12;
                i = i2 + 1;
            }
            if (i <= endLoop + 1) {
                data[i] = (data[i] * idwtIKappaInt) >> 12;
            }
            int endLoop2 = end + 2;
            for (int i3 = 1; i3 <= endLoop2; i3 += 2) {
                data[i3] = data[i3] - (((data[i3 - 1] + data[i3 + 1]) * idwtDeltaInt) >> 12);
            }
            int endLoop3 = end + 1;
            for (int i4 = 2; i4 <= endLoop3; i4 += 2) {
                data[i4] = data[i4] - (((data[i4 - 1] + data[i4 + 1]) * idwtGammaInt) >> 12);
            }
            for (int i5 = 3; i5 <= end; i5 += 2) {
                data[i5] = data[i5] - (((data[i5 - 1] + data[i5 + 1]) * idwtBetaInt) >> 12);
            }
            int endLoop4 = end - 1;
            for (int i6 = 4; i6 <= endLoop4; i6 += 2) {
                data[i6] = data[i6] - (((data[i6 - 1] + data[i6 + 1]) * idwtAlphaInt) >> 12);
            }
            return;
        }
        for (int i7 = 3; i7 <= end; i7 += 2) {
            data[i7] = data[i7] - (((data[i7 - 1] + data[i7 + 1]) + 2) >> 2);
        }
        for (int i8 = 4; i8 < end; i8 += 2) {
            data[i8] = data[i8] + ((data[i8 - 1] + data[i8 + 1]) >> 1);
        }
    }

    boolean inverseMultiCompAndDC(JPXTile tile) {
        if (tile.multiComp == 1) {
            if (this.img.nComps < 3 || tile.tileComps[0].hSep != tile.tileComps[1].hSep || tile.tileComps[0].vSep != tile.tileComps[1].vSep || tile.tileComps[1].hSep != tile.tileComps[2].hSep || tile.tileComps[1].vSep != tile.tileComps[2].vSep) {
                return false;
            }
            if (tile.tileComps[0].transform == 0) {
                int j = 0;
                int[] dataPtr0 = tile.tileComps[0].data;
                int[] dataPtr1 = tile.tileComps[1].data;
                int[] dataPtr2 = tile.tileComps[2].data;
                for (int y = 0; y < tile.tileComps[0].dsH; y++) {
                    int xEnd = tile.tileComps[0].dsW;
                    for (int x = 0; x < xEnd; x++) {
                        int d0 = dataPtr0[j];
                        int d1 = dataPtr1[j];
                        int d2 = dataPtr2[j];
                        dataPtr0[j] = (int) (((double) d0) + (1.402d * ((double) d2)) + 0.5d);
                        dataPtr1[j] = (int) (((((double) d0) - (0.34413d * ((double) d1))) - (0.71414d * ((double) d2))) + 0.5d);
                        dataPtr2[j] = (int) (((double) d0) + (1.772d * ((double) d1)) + 0.5d);
                        j++;
                    }
                }
            } else {
                int j2 = 0;
                int[] dataPtr3 = tile.tileComps[0].data;
                int[] dataPtr4 = tile.tileComps[1].data;
                int[] dataPtr5 = tile.tileComps[2].data;
                for (int y2 = 0; y2 < tile.tileComps[0].dsH; y2++) {
                    int xEnd2 = tile.tileComps[0].dsW;
                    for (int x2 = 0; x2 < xEnd2; x2++) {
                        int d3 = dataPtr3[j2];
                        int d4 = dataPtr4[j2];
                        int d5 = dataPtr5[j2];
                        int t = d3 - ((d5 + d4) >> 2);
                        dataPtr4[j2] = t;
                        dataPtr3[j2] = d5 + t;
                        dataPtr5[j2] = d4 + t;
                        j2++;
                    }
                }
            }
        }
        for (int comp = 0; comp < this.img.nComps; comp++) {
            JPXTileComp tileComp = tile.tileComps[comp];
            if (tileComp.sgned) {
                int minVal = -(1 << (tileComp.precision - 1));
                int maxVal = (1 << (tileComp.precision - 1)) - 1;
                int[] dataPtr = tileComp.data;
                int dataOffset = 0;
                for (int y3 = 0; y3 < tileComp.dsH; y3++) {
                    int xEnd3 = tileComp.dsW;
                    for (int x3 = 0; x3 < xEnd3; x3++) {
                        int coeff = dataPtr[dataOffset];
                        if (tileComp.transform == 0) {
                            coeff >>= 3;
                        }
                        if (coeff < minVal) {
                            coeff = minVal;
                        } else if (coeff > maxVal) {
                            coeff = maxVal;
                        }
                        dataPtr[dataOffset] = coeff;
                        dataOffset++;
                    }
                }
            } else {
                int maxVal2 = (1 << tileComp.precision) - 1;
                int zeroVal = 1 << (tileComp.precision - 1);
                int[] dataPtr6 = tileComp.data;
                int dataOffset2 = 0;
                for (int y4 = 0; y4 < tileComp.dsH; y4++) {
                    int xEnd4 = tileComp.dsW;
                    for (int x4 = 0; x4 < xEnd4; x4++) {
                        int coeff2 = dataPtr6[dataOffset2];
                        if (tileComp.transform == 0) {
                            coeff2 >>= 3;
                        }
                        int coeff3 = coeff2 + zeroVal;
                        if (coeff3 < 0) {
                            coeff3 = 0;
                        } else if (coeff3 > maxVal2) {
                            coeff3 = maxVal2;
                        }
                        dataPtr6[dataOffset2] = coeff3;
                        dataOffset2++;
                    }
                }
            }
        }
        return true;
    }

    BoxHdr readBoxHdr() {
        int len;
        BoxHdr boxHdr = new BoxHdr();
        int len2 = readULong();
        if (len2 != Integer.MAX_VALUE) {
            int uLong = readULong();
            boxHdr.boxType = uLong;
            if (uLong != Integer.MAX_VALUE) {
                if (len2 == 1) {
                    int lenH = readULong();
                    if (lenH == Integer.MAX_VALUE || (len = readULong()) == Integer.MAX_VALUE) {
                        return null;
                    }
                    if (lenH != 0) {
                        return null;
                    }
                    boxHdr.dataLen = len - 16;
                    return boxHdr;
                }
                if (len2 == 0) {
                    boxHdr.dataLen = 0;
                    return boxHdr;
                }
                boxHdr.dataLen = len2 - 8;
                return boxHdr;
            }
        }
        return null;
    }

    MarkerHdr readMarkerHdr() {
        int c;
        MarkerHdr markerHdr = new MarkerHdr();
        while (true) {
            int c2 = this.bufStr.getChar();
            if (c2 == -1) {
                return null;
            }
            if (c2 == 255) {
                do {
                    c = this.bufStr.getChar();
                    if (c == -1) {
                        return null;
                    }
                } while (c == 255);
                if (c != 0) {
                    markerHdr.segType = c;
                    if ((c >= 48 && c <= 63) || c == 79 || c == 146 || c == 147 || c == 217) {
                        markerHdr.segLen = 0;
                        return markerHdr;
                    }
                    markerHdr.segLen = readUWord();
                    if (markerHdr.segLen == Integer.MAX_VALUE || markerHdr.segLen == 0) {
                        return null;
                    }
                    return markerHdr;
                }
            }
        }
    }

    int readUByte() {
        int c0 = this.bufStr.getChar();
        if (c0 == -1) {
            return Integer.MAX_VALUE;
        }
        return c0;
    }

    int readByte() {
        int c0 = this.bufStr.getChar();
        if (c0 == -1) {
            return Integer.MAX_VALUE;
        }
        if ((c0 & 128) != 0) {
            c0 |= -256;
        }
        return c0;
    }

    int readUWord() {
        int c1;
        int c0 = this.bufStr.getChar();
        if (c0 == -1 || (c1 = this.bufStr.getChar()) == -1) {
            return Integer.MAX_VALUE;
        }
        return ((c0 << 8) | c1) & SupportMenu.USER_MASK;
    }

    int readULong() {
        int c1;
        int c2;
        int c3;
        int c0 = this.bufStr.getChar();
        if (c0 == -1 || (c1 = this.bufStr.getChar()) == -1 || (c2 = this.bufStr.getChar()) == -1 || (c3 = this.bufStr.getChar()) == -1) {
            return Integer.MAX_VALUE;
        }
        return (c0 << jpxCSYPbPr1250) | (c1 << 16) | (c2 << 8) | c3;
    }

    int readNBytes(int nBytes, boolean signd) {
        int y = 0;
        for (int i = 0; i < nBytes; i++) {
            int c = this.bufStr.getChar();
            if (c == -1) {
                return Integer.MAX_VALUE;
            }
            y = (y << 8) + c;
        }
        if (signd && ((1 << ((nBytes * 8) - 1)) & y) != 0) {
            y |= (-1) << (nBytes * 8);
        }
        int x = y;
        return x;
    }

    void startBitBuf(int byteCountA) {
        this.bitBufLen = 0;
        this.bitBufSkip = false;
        this.byteCount = byteCountA;
    }

    int readBits(int nBits) {
        int c;
        while (this.bitBufLen < nBits) {
            if (this.byteCount == 0 || (c = this.bufStr.getChar()) == -1) {
                return Integer.MAX_VALUE;
            }
            this.byteCount--;
            if (this.bitBufSkip) {
                this.bitBuf = (this.bitBuf << 7) | (c & TransportMediator.KEYCODE_MEDIA_PAUSE);
                this.bitBufLen += 7;
            } else {
                this.bitBuf = (this.bitBuf << 8) | (c & MotionEventCompat.ACTION_MASK);
                this.bitBufLen += 8;
            }
            this.bitBufSkip = c == 255;
        }
        int x = (this.bitBuf >>> (this.bitBufLen - nBits)) & ((1 << nBits) - 1);
        this.bitBufLen -= nBits;
        return x;
    }

    void skipSOP() {
        if (this.byteCount >= 6 && this.bufStr.lookChar(0) == 255 && this.bufStr.lookChar(1) == 145) {
            for (int i = 0; i < 6; i++) {
                this.bufStr.getChar();
            }
            this.byteCount -= 6;
            this.bitBufLen = 0;
            this.bitBufSkip = false;
        }
    }

    void skipEPH() {
        int k = this.bitBufSkip ? 1 : 0;
        if (this.byteCount >= k + 2 && this.bufStr.lookChar(k) == 255 && this.bufStr.lookChar(k + 1) == 146) {
            for (int i = 0; i < k + 2; i++) {
                this.bufStr.getChar();
            }
            this.byteCount -= k + 2;
            this.bitBufLen = 0;
            this.bitBufSkip = false;
        }
    }

    int finishBitBuf() {
        if (this.bitBufSkip) {
            this.bufStr.getChar();
            this.byteCount--;
        }
        return this.byteCount;
    }

    int[] reallocIntArray(int[] array1, int newSize) {
        if (array1 == null || newSize > array1.length) {
            int[] array2 = new int[newSize];
            if (array1 != null) {
                System.arraycopy(array1, 0, array2, 0, array1.length);
            }
            return array2;
        }
        return array1;
    }

    JPXResLevel[] reallocResLevelArray(JPXResLevel[] array1, int newSize) {
        int oldSize = array1 == null ? 0 : array1.length;
        if (newSize > oldSize) {
            JPXResLevel[] array2 = new JPXResLevel[newSize];
            if (array1 != null) {
                System.arraycopy(array1, 0, array2, 0, oldSize);
            }
            for (int i = oldSize; i < newSize; i++) {
                array2[i] = new JPXResLevel();
            }
            return array2;
        }
        return array1;
    }
}
