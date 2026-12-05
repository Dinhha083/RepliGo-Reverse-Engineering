package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class DCTStream extends FilterStream {
    private static final int bitBufSize = 4096;
    private static final int dctCbToB = 116130;
    private static final int dctCbToG = -22553;
    private static final int dctClipOffset = 256;
    private static final int dctCos1 = 4017;
    private static final int dctCos3 = 3406;
    private static final int dctCos6 = 1567;
    private static final int dctCrToG = -46802;
    private static final int dctCrToR = 91881;
    private static final int dctSin1 = 799;
    private static final int dctSin3 = 2276;
    private static final int dctSin6 = 3784;
    private static final int dctSqrt1d2 = 2896;
    private static final int dctSqrt2 = 5793;
    private static final int lookupSize = 8;
    private HuffTable[] acHuffTables;
    private byte[] bitBuf;
    private int bitBufIndex;
    private int bitBufMaxIndex;
    private int bitShifter;
    private int bufHeight;
    private int bufWidth;
    private int colorXform;
    private int comp;
    private CompInfo[] compInfo;
    private int[] dataCopyBuf64;
    private HuffTable[] dcHuffTables;

    /* JADX INFO: renamed from: dy */
    private int f40dy;
    private int eobRun;
    private int[][] frameBuf;
    private boolean gotJFIFMarker;
    private int height;
    boolean interleaved;
    private int mcuHeight;
    private int mcuWidth;
    private int numACHuffTables;
    private int numBitsInShifter;
    private int numComps;
    private int numDCHuffTables;
    private int numQuantTables;
    boolean progressive;
    private short[][] quantTables;
    private int restartCtr;
    private int restartInterval;
    private int restartMarker;
    private int[][][] rowBuf;
    private int[][] rowBuf0;
    private int[][] rowBuf1;
    private int[][] rowBuf2;
    private int[][] rowBuf3;
    private int savedMarker;
    private ScanInfo scanInfo;
    private int width;

    /* JADX INFO: renamed from: x */
    private int f41x;

    /* JADX INFO: renamed from: y */
    private int f42y;
    private static int[] dctClip = new int[768];
    private static boolean dctClipInit = false;
    private static final int[] dctZigZag = {0, 1, 8, 16, 9, 2, 3, 10, 17, 24, 32, 25, 18, 11, 4, 5, 12, 19, 26, 33, 40, 48, 41, 34, 27, 20, 13, 6, 7, 14, 21, 28, 35, 42, 49, 56, 57, 50, 43, 36, 29, 22, 15, 23, 30, 37, 44, 51, 58, 59, 52, 45, 38, 31, 39, 46, 53, 60, 61, 54, 47, 55, 62, 63};
    private static final int[] dctZigZagDownsampleRead = {64, 64, 25, 25, 5, 5, 5, 5, 1};

    private static class CompInfo {
        int hSample;

        /* JADX INFO: renamed from: id */
        int f43id;
        int prevDC;
        int quantTable;
        int vSample;

        private CompInfo() {
        }

        /* synthetic */ CompInfo(CompInfo compInfo) {
            this();
        }
    }

    private static class ScanInfo {
        int[] acHuffTable;

        /* JADX INFO: renamed from: ah */
        int f44ah;

        /* JADX INFO: renamed from: al */
        int f45al;
        boolean[] comp;
        int[] dcHuffTable;
        int firstCoeff;
        int lastCoeff;
        int numComps;

        private ScanInfo() {
            this.comp = new boolean[4];
            this.dcHuffTable = new int[4];
            this.acHuffTable = new int[4];
        }

        /* synthetic */ ScanInfo(ScanInfo scanInfo) {
            this();
        }
    }

    private static class HuffTable {
        short[] diffCode;
        short[] firstCode;
        byte[] firstSym;
        int[] lengthLookup;
        short[] numCodes;
        byte[] sym;
        int[] valueLookup;

        private HuffTable() {
            this.firstSym = new byte[17];
            this.firstCode = new short[17];
            this.numCodes = new short[17];
            this.diffCode = new short[17];
            this.sym = new byte[256];
            this.lengthLookup = null;
            this.valueLookup = null;
        }

        /* synthetic */ HuffTable(HuffTable huffTable) {
            this();
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    DCTStream(PDFStream pDFStream, int i) {
        super(pDFStream);
        Object[] objArr = 0;
        Object[] objArr2 = 0;
        Object[] objArr3 = 0;
        this.compInfo = new CompInfo[4];
        this.scanInfo = new ScanInfo(null);
        this.quantTables = (short[][]) Array.newInstance((Class<?>) Short.TYPE, 4, 64);
        this.dcHuffTables = new HuffTable[4];
        this.acHuffTables = new HuffTable[4];
        this.rowBuf = (int[][][]) Array.newInstance((Class<?>) int[].class, 4, 32);
        this.rowBuf0 = this.rowBuf[0];
        this.rowBuf1 = this.rowBuf[1];
        this.rowBuf2 = this.rowBuf[2];
        this.rowBuf3 = this.rowBuf[3];
        this.frameBuf = new int[4][];
        this.dataCopyBuf64 = new int[64];
        this.colorXform = i;
        this.interleaved = false;
        this.progressive = false;
        this.height = 0;
        this.width = 0;
        this.mcuHeight = 0;
        this.mcuWidth = 0;
        this.numComps = 0;
        this.comp = 0;
        this.f40dy = 0;
        this.f42y = 0;
        this.f41x = 0;
        for (int i2 = 0; i2 < 4; i2++) {
            this.compInfo[i2] = new CompInfo(objArr3 == true ? 1 : 0);
            this.dcHuffTables[i2] = new HuffTable(objArr2 == true ? 1 : 0);
            this.acHuffTables[i2] = new HuffTable(objArr == true ? 1 : 0);
            for (int i3 = 0; i3 < 32; i3++) {
                this.rowBuf[i2][i3] = null;
            }
            this.frameBuf[i2] = null;
        }
        if (!dctClipInit) {
            for (int i4 = -256; i4 < 0; i4++) {
                dctClip[i4 + 256] = 0;
            }
            for (int i5 = 0; i5 < 256; i5++) {
                dctClip[i5 + 256] = i5;
            }
            for (int i6 = 256; i6 < 512; i6++) {
                dctClip[i6 + 256] = 255;
            }
            dctClipInit = true;
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        this.interleaved = false;
        this.progressive = false;
        this.height = 0;
        this.width = 0;
        this.numComps = 0;
        this.numQuantTables = 0;
        this.numDCHuffTables = 0;
        this.numACHuffTables = 0;
        this.gotJFIFMarker = false;
        this.restartInterval = 0;
        if (!readHeader()) {
            this.f42y = this.height;
            return;
        }
        if (this.numComps == 1) {
            CompInfo compInfo = this.compInfo[0];
            this.compInfo[0].vSample = 1;
            compInfo.hSample = 1;
        }
        this.mcuWidth = this.compInfo[0].hSample;
        this.mcuHeight = this.compInfo[0].vSample;
        for (int i = 1; i < this.numComps; i++) {
            if (this.compInfo[i].hSample > this.mcuWidth) {
                this.mcuWidth = this.compInfo[i].hSample;
            }
            if (this.compInfo[i].vSample > this.mcuHeight) {
                this.mcuHeight = this.compInfo[i].vSample;
            }
        }
        this.mcuWidth *= 8;
        this.mcuHeight *= 8;
        if (this.colorXform == -1) {
            if (this.numComps == 3) {
                if (!this.gotJFIFMarker && this.compInfo[0].f43id == 82 && this.compInfo[1].f43id == 71 && this.compInfo[2].f43id == 66) {
                    this.colorXform = 0;
                } else {
                    this.colorXform = 1;
                }
            } else {
                this.colorXform = 0;
            }
        }
        if (this.progressive || !this.interleaved) {
            this.bufWidth = (((this.width + this.mcuWidth) - 1) / this.mcuWidth) * this.mcuWidth;
            this.bufHeight = (((this.height + this.mcuHeight) - 1) / this.mcuHeight) * this.mcuHeight;
            for (int i2 = 0; i2 < this.numComps; i2++) {
                this.frameBuf[i2] = new int[this.bufWidth * this.bufHeight];
                Arrays.fill(this.frameBuf[i2], 0);
            }
            do {
                this.restartMarker = 208;
                restart();
                readScan();
            } while (readHeader());
            decodeImage();
            this.comp = 0;
            this.f41x = 0;
            this.f42y = 0;
            return;
        }
        this.bufWidth = (((this.width + this.mcuWidth) - 1) / this.mcuWidth) * this.mcuWidth;
        for (int i3 = 0; i3 < this.numComps; i3++) {
            for (int j = 0; j < this.mcuHeight; j++) {
                this.rowBuf[i3][j] = new int[this.bufWidth];
            }
        }
        this.comp = 0;
        this.f41x = 0;
        this.f42y = 0;
        this.f40dy = this.mcuHeight;
        this.restartMarker = 208;
        restart();
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0074  */
    /* JADX WARN: Code duplicated, block: B:24:0x0080  */
    /* JADX WARN: Code duplicated, block: B:26:0x0094  */
    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int i;
        int i2;
        int i3 = -1;
        if (this.f42y < this.height) {
            if (this.progressive || !this.interleaved) {
                i3 = this.frameBuf[this.comp][(this.f42y * this.bufWidth) + this.f41x] & MotionEventCompat.ACTION_MASK;
                int i4 = this.comp + 1;
                this.comp = i4;
                if (i4 == this.numComps) {
                    this.comp = 0;
                    int i5 = this.f41x + 1;
                    this.f41x = i5;
                    if (i5 == this.width) {
                        this.f41x = 0;
                        this.f42y++;
                    }
                }
            } else if (this.f40dy >= this.mcuHeight) {
                if (!readMCURow(false, 1)) {
                    this.f42y = this.height;
                } else {
                    this.comp = 0;
                    this.f41x = 0;
                    this.f40dy = 0;
                    i3 = this.rowBuf[this.comp][this.f40dy][this.f41x] & MotionEventCompat.ACTION_MASK;
                    i = this.comp + 1;
                    this.comp = i;
                    if (i == this.numComps) {
                        this.comp = 0;
                        i2 = this.f41x + 1;
                        this.f41x = i2;
                        if (i2 == this.width) {
                            this.f41x = 0;
                            this.f42y++;
                            this.f40dy++;
                            if (this.f42y == this.height) {
                                readTrailer();
                            }
                        }
                    }
                }
            } else {
                i3 = this.rowBuf[this.comp][this.f40dy][this.f41x] & MotionEventCompat.ACTION_MASK;
                i = this.comp + 1;
                this.comp = i;
                if (i == this.numComps) {
                    this.comp = 0;
                    i2 = this.f41x + 1;
                    this.f41x = i2;
                    if (i2 == this.width) {
                        this.f41x = 0;
                        this.f42y++;
                        this.f40dy++;
                        if (this.f42y == this.height) {
                            readTrailer();
                        }
                    }
                }
            }
        }
        return i3;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.f42y >= this.height) {
            return -1;
        }
        if (this.progressive || !this.interleaved) {
            return this.frameBuf[this.comp][(this.f42y * this.bufWidth) + this.f41x];
        }
        if (this.f40dy >= this.mcuHeight) {
            if (!readMCURow(false, 1)) {
                this.f42y = this.height;
                return -1;
            }
            this.comp = 0;
            this.f41x = 0;
            this.f40dy = 0;
        }
        return this.rowBuf[this.comp][this.f40dy][this.f41x] & MotionEventCompat.ACTION_MASK;
    }

    int readGrayLine(byte[] buf, int offset) {
        int count = offset;
        if (this.f42y >= this.height) {
            return -1;
        }
        if (this.progressive || !this.interleaved) {
            int k = this.f42y * this.bufWidth;
            int i = 0;
            while (i < this.width) {
                buf[count] = (byte) this.frameBuf[0][k + i];
                i++;
                count++;
            }
            this.f42y++;
        } else {
            if (this.f40dy >= this.mcuHeight) {
                if (!readMCURow(false, 1)) {
                    this.f42y = this.height;
                    return -1;
                }
                this.comp = 0;
                this.f41x = 0;
                this.f40dy = 0;
            }
            int[] rowBufPtr = this.rowBuf[0][this.f40dy];
            int i2 = 0;
            while (i2 < this.width) {
                buf[count] = (byte) rowBufPtr[i2];
                i2++;
                count++;
            }
            this.f42y++;
            this.f40dy++;
            if (this.f42y == this.height) {
                readTrailer();
            }
        }
        return this.width;
    }

    void readLine(int[] buf, boolean bInverted, int downsampleFactor) {
        if (this.f42y < this.height && !this.progressive && this.interleaved) {
            if (this.f40dy >= this.mcuHeight) {
                if (!readMCURowFast(bInverted, downsampleFactor)) {
                    this.f42y = this.height;
                    return;
                }
                this.f40dy = 0;
            }
            int j = 0;
            int[] rowBuf0_dy = this.rowBuf0[this.f40dy];
            int[] rowBuf1_dy = this.rowBuf1[this.f40dy];
            int[] rowBuf2_dy = this.rowBuf2[this.f40dy];
            int i = 0;
            while (i < this.width) {
                buf[j] = (-16777216) | (rowBuf0_dy[i] << 16) | (rowBuf1_dy[i] << 8) | rowBuf2_dy[i];
                i += downsampleFactor;
                j++;
            }
            this.f42y += downsampleFactor;
            this.f40dy += downsampleFactor;
            if (this.f42y >= this.height) {
                readTrailerFast();
            }
        }
    }

    private void restart() {
        this.numBitsInShifter = 0;
        this.restartCtr = this.restartInterval;
        for (int i = 0; i < this.numComps; i++) {
            this.compInfo[i].prevDC = 0;
        }
        this.eobRun = 0;
    }

    private boolean readMCURow(boolean bInverted, int downsampleFactor) {
        int[] data1 = new int[64];
        int[] data2 = new int[64];
        int x1 = 0;
        while (x1 < this.width) {
            if (this.restartInterval > 0 && this.restartCtr == 0) {
                int c = readMarker();
                if (c != this.restartMarker) {
                    PDFError.error(getPos(), "Bad DCT data: incorrect restart marker");
                    return false;
                }
                int i = this.restartMarker + 1;
                this.restartMarker = i;
                if (i == 216) {
                    this.restartMarker = 208;
                }
                restart();
            }
            for (int cc = 0; cc < this.numComps; cc++) {
                int[][] rowBuf_cc = this.rowBuf[cc];
                int h = this.compInfo[cc].hSample;
                int v = this.compInfo[cc].vSample;
                int horiz = this.mcuWidth / h;
                int vert = this.mcuHeight / v;
                int hSub = horiz / 8;
                int vSub = vert / 8;
                for (int y2 = 0; y2 < this.mcuHeight; y2 += vert) {
                    for (int x2 = 0; x2 < this.mcuWidth; x2 += horiz) {
                        if (!readDataUnit(this.dcHuffTables[this.scanInfo.dcHuffTable[cc]], this.acHuffTables[this.scanInfo.acHuffTable[cc]], this.compInfo[cc], data1, 1)) {
                            return false;
                        }
                        transformDataUnit(this.quantTables[this.compInfo[cc].quantTable], data1, data2, downsampleFactor);
                        transferDataUnit(data2, rowBuf_cc, hSub, vSub, x1 + x2, y2, downsampleFactor);
                    }
                }
            }
            this.restartCtr--;
            convertDataUnit(x1, bInverted, downsampleFactor);
            x1 += this.mcuWidth;
        }
        return true;
    }

    private boolean readMCURowFast(boolean bInverted, int downsampleFactor) {
        int[] data1 = new int[64];
        int[] data2 = new int[64];
        if (this.bitBuf == null) {
            this.bitBuf = new byte[4096];
            this.bitBufIndex = 0;
            this.bitBufMaxIndex = 0;
            this.savedMarker = -1;
        }
        for (int cc = 0; cc < this.numComps; cc++) {
            HuffTable table = this.dcHuffTables[this.scanInfo.dcHuffTable[cc]];
            loadLookupTable(table);
            HuffTable table2 = this.acHuffTables[this.scanInfo.acHuffTable[cc]];
            loadLookupTable(table2);
        }
        int x1 = 0;
        while (x1 < this.width) {
            if (this.restartInterval > 0 && this.restartCtr == 0) {
                int c = readMarkerFast();
                if (c != this.restartMarker) {
                    PDFError.error(getPos(), "Bad DCT data: incorrect restart marker");
                    return false;
                }
                int i = this.restartMarker + 1;
                this.restartMarker = i;
                if (i == 216) {
                    this.restartMarker = 208;
                }
                restart();
            }
            for (int cc2 = 0; cc2 < this.numComps; cc2++) {
                int[][] rowBuf_cc = this.rowBuf[cc2];
                HuffTable dcTable = this.dcHuffTables[this.scanInfo.dcHuffTable[cc2]];
                HuffTable acTable = this.acHuffTables[this.scanInfo.acHuffTable[cc2]];
                CompInfo compInfo_cc = this.compInfo[cc2];
                short[] quantTable = this.quantTables[compInfo_cc.quantTable];
                int h = compInfo_cc.hSample;
                int v = compInfo_cc.vSample;
                int horiz = this.mcuWidth / h;
                int vert = this.mcuHeight / v;
                int hSub = horiz / 8;
                int vSub = vert / 8;
                for (int y2 = 0; y2 < this.mcuHeight; y2 += vert) {
                    for (int x2 = 0; x2 < this.mcuWidth; x2 += horiz) {
                        if (!readDataUnitFast(dcTable, acTable, compInfo_cc, data1, downsampleFactor)) {
                            return false;
                        }
                        transformDataUnit(quantTable, data1, data2, downsampleFactor);
                        transferDataUnit(data2, rowBuf_cc, hSub, vSub, x1 + x2, y2, downsampleFactor);
                    }
                }
            }
            this.restartCtr--;
            convertDataUnit(x1, bInverted, downsampleFactor);
            x1 += this.mcuWidth;
        }
        return true;
    }

    private void readScan() {
        int dx1;
        int dy1;
        int i;
        int i2;
        int[] data = new int[64];
        if (this.scanInfo.numComps == 1) {
            int cc = 0;
            while (cc < this.numComps && !this.scanInfo.comp[cc]) {
                cc++;
            }
            dx1 = this.mcuWidth / this.compInfo[cc].hSample;
            dy1 = this.mcuHeight / this.compInfo[cc].vSample;
        } else {
            dx1 = this.mcuWidth;
            dy1 = this.mcuHeight;
        }
        for (int y1 = 0; y1 < this.height; y1 += dy1) {
            for (int x1 = 0; x1 < this.width; x1 += dx1) {
                if (this.restartInterval > 0 && this.restartCtr == 0) {
                    int c = readMarker();
                    if (c != this.restartMarker) {
                        PDFError.error(getPos(), "Bad DCT data: incorrect restart marker");
                        return;
                    }
                    int i3 = this.restartMarker + 1;
                    this.restartMarker = i3;
                    if (i3 == 216) {
                        this.restartMarker = 208;
                    }
                    restart();
                }
                for (int cc2 = 0; cc2 < this.numComps; cc2++) {
                    if (this.scanInfo.comp[cc2]) {
                        int h = this.compInfo[cc2].hSample;
                        int v = this.compInfo[cc2].vSample;
                        int horiz = this.mcuWidth / h;
                        int vert = this.mcuHeight / v;
                        int vSub = vert / 8;
                        for (int y2 = 0; y2 < dy1; y2 += vert) {
                            for (int x2 = 0; x2 < dx1; x2 += horiz) {
                                int i4 = 0;
                                int y3 = 0;
                                while (y3 < 8) {
                                    int x3 = 0;
                                    while (true) {
                                        i2 = i4;
                                        if (x3 >= 8) {
                                            break;
                                        }
                                        i4 = i2 + 1;
                                        data[i2] = this.frameBuf[cc2][((y1 + y2 + (y3 * vSub)) * this.bufWidth) + x1 + x2 + x3];
                                        x3++;
                                    }
                                    y3++;
                                    i4 = i2;
                                }
                                if (this.progressive) {
                                    if (!readProgressiveDataUnit(this.dcHuffTables[this.scanInfo.dcHuffTable[cc2]], this.acHuffTables[this.scanInfo.acHuffTable[cc2]], this.compInfo[cc2], data)) {
                                        return;
                                    }
                                } else if (!readDataUnit(this.dcHuffTables[this.scanInfo.dcHuffTable[cc2]], this.acHuffTables[this.scanInfo.acHuffTable[cc2]], this.compInfo[cc2], data, 1)) {
                                    return;
                                }
                                int i5 = 0;
                                int y4 = 0;
                                while (y4 < 8) {
                                    int x4 = 0;
                                    while (true) {
                                        i = i5;
                                        if (x4 >= 8) {
                                            break;
                                        }
                                        i5 = i + 1;
                                        this.frameBuf[cc2][((y1 + y2 + (y4 * vSub)) * this.bufWidth) + x1 + x2 + x4] = data[i];
                                        x4++;
                                    }
                                    y4++;
                                    i5 = i;
                                }
                            }
                        }
                    }
                }
                this.restartCtr--;
            }
        }
    }

    private boolean readDataUnit(HuffTable dcHuffTable, HuffTable acHuffTable, CompInfo comp, int[] data, int downsampleFactor) {
        int amp;
        int c;
        if (downsampleFactor < 8) {
            System.arraycopy(this.dataCopyBuf64, 0, data, 0, 64);
        }
        int[] dctZigZagPtr = dctZigZag;
        int size = readHuffSym(dcHuffTable);
        if (size == 9999) {
            return false;
        }
        if (size > 0) {
            amp = readAmp(size);
            if (amp == 9999) {
                return false;
            }
        } else {
            amp = 0;
        }
        int i = comp.prevDC + amp;
        comp.prevDC = i;
        data[0] = i;
        int entriesToRead = dctZigZagDownsampleRead[downsampleFactor];
        int i2 = 1;
        while (i2 < 64) {
            int run = 0;
            while (true) {
                c = readHuffSym(acHuffTable);
                if (c != 240 || run >= 48) {
                    break;
                }
                run += 16;
            }
            if (c == 9999) {
                return false;
            }
            if (c == 0) {
                break;
            }
            int run2 = run + ((c >> 4) & 15);
            int size2 = c & 15;
            if (i2 < entriesToRead) {
                amp = readAmp(size2);
                if (amp == 9999) {
                    return false;
                }
            } else if (skipBits(size2) == -1) {
                return false;
            }
            i2 += run2;
            if (i2 < 64) {
                int j = dctZigZagPtr[i2];
                data[j] = amp;
                i2++;
            }
        }
        return true;
    }

    private boolean readDataUnitFast(HuffTable dcHuffTable, HuffTable acHuffTable, CompInfo comp, int[] data, int downsampleFactor) {
        int size;
        int amp;
        int size2;
        int amp2;
        if (downsampleFactor < 8) {
            System.arraycopy(this.dataCopyBuf64, 0, data, 0, 64);
        }
        int[] dctZigZagPtr = dctZigZag;
        if (this.numBitsInShifter < 8 && fillBitShifter() == -1) {
            return false;
        }
        int bits = (this.bitShifter >>> (this.numBitsInShifter - 8)) & MotionEventCompat.ACTION_MASK;
        int length = dcHuffTable.lengthLookup[bits];
        if (length <= 8) {
            this.numBitsInShifter -= length;
            size = dcHuffTable.valueLookup[bits];
        } else {
            size = readHuffSymFast(dcHuffTable);
            if (size == 9999) {
                return false;
            }
        }
        if (size > 0) {
            if (this.numBitsInShifter < size && fillBitShifter() < size) {
                return false;
            }
            this.numBitsInShifter -= size;
            amp = (this.bitShifter >>> this.numBitsInShifter) & ((-1) >>> (32 - size));
            if (amp < (1 << (size - 1))) {
                amp -= (1 << size) - 1;
            }
        } else {
            amp = 0;
        }
        int i = comp.prevDC + amp;
        comp.prevDC = i;
        data[0] = i;
        int entriesToRead = dctZigZagDownsampleRead[downsampleFactor];
        int i2 = 1;
        while (i2 < 64) {
            int run = 0;
            while (true) {
                if (this.numBitsInShifter < 8 && fillBitShifter() == -1) {
                    return false;
                }
                int bits2 = (this.bitShifter >>> (this.numBitsInShifter - 8)) & MotionEventCompat.ACTION_MASK;
                int length2 = acHuffTable.lengthLookup[bits2];
                if (length2 <= 8) {
                    this.numBitsInShifter -= length2;
                    size2 = acHuffTable.valueLookup[bits2];
                } else {
                    size2 = readHuffSymFast(acHuffTable);
                    if (size2 == 9999) {
                        return false;
                    }
                }
                if (size2 != 240 || run >= 48) {
                    break;
                }
                run += 16;
            }
            if (size2 == 9999) {
                return false;
            }
            if (size2 == 0) {
                break;
            }
            int run2 = run + ((size2 >> 4) & 15);
            int size3 = size2 & 15;
            if (this.numBitsInShifter < size3 && fillBitShifter() < size3) {
                return false;
            }
            if (i2 < entriesToRead) {
                if (size3 > 0) {
                    this.numBitsInShifter -= size3;
                    amp2 = (this.bitShifter >>> this.numBitsInShifter) & ((-1) >>> (32 - size3));
                    if (amp2 < (1 << (size3 - 1))) {
                        amp2 -= (1 << size3) - 1;
                    }
                } else {
                    amp2 = 0;
                }
                i2 += run2;
                if (i2 < 64) {
                    int j = dctZigZagPtr[i2];
                    data[j] = amp2;
                    i2++;
                }
            } else {
                this.numBitsInShifter -= size3;
                i2 += run2 + 1;
            }
        }
        return true;
    }

    private boolean readProgressiveDataUnit(HuffTable dcHuffTable, HuffTable acHuffTable, CompInfo comp, int[] data) {
        int j;
        int amp;
        int i = this.scanInfo.firstCoeff;
        if (i == 0) {
            if (this.scanInfo.f44ah == 0) {
                int size = readHuffSym(dcHuffTable);
                if (size == 9999) {
                    return false;
                }
                if (size > 0) {
                    amp = readAmp(size);
                    if (amp == 9999) {
                        return false;
                    }
                } else {
                    amp = 0;
                }
                int i2 = data[0];
                int i3 = comp.prevDC + amp;
                comp.prevDC = i3;
                data[0] = i2 + (i3 << this.scanInfo.f45al);
            } else {
                int bit = readBit();
                if (bit == 9999) {
                    return false;
                }
                data[0] = data[0] + (bit << this.scanInfo.f45al);
            }
            i++;
        }
        if (this.scanInfo.lastCoeff == 0) {
            return true;
        }
        if (this.eobRun > 0) {
            while (i <= this.scanInfo.lastCoeff) {
                int i4 = i + 1;
                int j2 = dctZigZag[i];
                if (data[j2] != 0) {
                    int bit2 = readBit();
                    if (bit2 == -1) {
                        return false;
                    }
                    if (bit2 != 0) {
                        data[j2] = data[j2] + (1 << this.scanInfo.f45al);
                    }
                }
                i = i4;
            }
            this.eobRun--;
            return true;
        }
        while (i <= this.scanInfo.lastCoeff) {
            int c = readHuffSym(acHuffTable);
            if (c == 9999) {
                return false;
            }
            if (c == 240) {
                int k = 0;
                while (true) {
                    int i5 = i;
                    if (k >= 16) {
                        i = i5;
                        break;
                    }
                    i = i5 + 1;
                    int j3 = dctZigZag[i5];
                    if (data[j3] == 0) {
                        k++;
                    } else {
                        int bit3 = readBit();
                        if (bit3 == -1) {
                            return false;
                        }
                        if (bit3 != 0) {
                            data[j3] = data[j3] + (1 << this.scanInfo.f45al);
                        }
                    }
                }
            } else {
                if ((c & 15) == 0) {
                    int j4 = c >> 4;
                    this.eobRun = 0;
                    for (int k2 = 0; k2 < j4; k2++) {
                        int bit4 = readBit();
                        if (bit4 == -1) {
                            return false;
                        }
                        this.eobRun = (this.eobRun << 1) | bit4;
                    }
                    this.eobRun += 1 << j4;
                    while (i <= this.scanInfo.lastCoeff) {
                        int i6 = i + 1;
                        int j5 = dctZigZag[i];
                        if (data[j5] != 0) {
                            int bit5 = readBit();
                            if (bit5 == -1) {
                                return false;
                            }
                            if (bit5 != 0) {
                                data[j5] = data[j5] + (1 << this.scanInfo.f45al);
                            }
                        }
                        i = i6;
                    }
                    this.eobRun--;
                    break;
                }
                int run = (c >> 4) & 15;
                int amp2 = readAmp(c & 15);
                if (amp2 == 9999) {
                    return false;
                }
                int k3 = 0;
                do {
                    int i7 = i + 1;
                    j = dctZigZag[i];
                    while (true) {
                        i = i7;
                        if (data[j] == 0) {
                            break;
                        }
                        int bit6 = readBit();
                        if (bit6 == -1) {
                            return false;
                        }
                        if (bit6 != 0) {
                            data[j] = data[j] + (1 << this.scanInfo.f45al);
                        }
                        i7 = i + 1;
                        j = dctZigZag[i];
                    }
                    k3++;
                } while (k3 <= run);
                data[j] = amp2 << this.scanInfo.f45al;
            }
        }
        return true;
    }

    private void decodeImage() {
        int i;
        int i2;
        int[] dataIn = new int[64];
        int[] dataOut = new int[64];
        int y1 = 0;
        while (y1 < this.bufHeight) {
            int x1 = 0;
            while (x1 < this.bufWidth) {
                for (int cc = 0; cc < this.numComps; cc++) {
                    short[] quantTable = this.quantTables[this.compInfo[cc].quantTable];
                    int h = this.compInfo[cc].hSample;
                    int v = this.compInfo[cc].vSample;
                    int horiz = this.mcuWidth / h;
                    int vert = this.mcuHeight / v;
                    int hSub = horiz / 8;
                    int vSub = vert / 8;
                    for (int y2 = 0; y2 < this.mcuHeight; y2 += vert) {
                        for (int x2 = 0; x2 < this.mcuWidth; x2 += horiz) {
                            int i3 = 0;
                            int y3 = 0;
                            while (y3 < 8) {
                                int x3 = 0;
                                while (true) {
                                    i2 = i3;
                                    if (x3 >= 8) {
                                        break;
                                    }
                                    i3 = i2 + 1;
                                    dataIn[i2] = this.frameBuf[cc][((y1 + y2 + (y3 * vSub)) * this.bufWidth) + x1 + x2 + x3];
                                    x3++;
                                }
                                y3++;
                                i3 = i2;
                            }
                            transformDataUnit(quantTable, dataIn, dataOut, 1);
                            if (hSub == 1 && vSub == 1) {
                                int i4 = 0;
                                int y4 = 0;
                                while (y4 < 8) {
                                    int x4 = 0;
                                    while (true) {
                                        i = i4;
                                        if (x4 >= 8) {
                                            break;
                                        }
                                        i4 = i + 1;
                                        this.frameBuf[cc][((y1 + y2 + y4) * this.bufWidth) + x1 + x2 + x4] = dataOut[i] & MotionEventCompat.ACTION_MASK;
                                        x4++;
                                    }
                                    y4++;
                                    i4 = i;
                                }
                            } else {
                                int i5 = 0;
                                int y5 = 0;
                                int y6 = 0;
                                while (y5 < 8) {
                                    int x5 = 0;
                                    int x6 = 0;
                                    while (x5 < 8) {
                                        for (int y7 = 0; y7 < vSub; y7++) {
                                            for (int x7 = 0; x7 < hSub; x7++) {
                                                this.frameBuf[cc][((y1 + y2 + y6 + y7) * this.bufWidth) + x1 + x2 + x6 + x7] = dataOut[i5] & MotionEventCompat.ACTION_MASK;
                                            }
                                        }
                                        i5++;
                                        x5++;
                                        x6 += hSub;
                                    }
                                    y5++;
                                    y6 += vSub;
                                }
                            }
                        }
                    }
                }
                if (this.colorXform != 0) {
                    if (this.numComps == 3) {
                        for (int y8 = 0; y8 < this.mcuHeight; y8++) {
                            for (int x8 = 0; x8 < this.mcuWidth; x8++) {
                                int pY = this.frameBuf[0][((y1 + y8) * this.bufWidth) + x1 + x8];
                                int pCb = this.frameBuf[1][((y1 + y8) * this.bufWidth) + (x1 + x8)] - 128;
                                int pCr = this.frameBuf[2][((y1 + y8) * this.bufWidth) + (x1 + x8)] - 128;
                                int pR = (((pY << 16) + (dctCrToR * pCr)) + 32768) >> 16;
                                this.frameBuf[0][((y1 + y8) * this.bufWidth) + x1 + x8] = dctClip[pR + 256];
                                int pG = ((((pY << 16) + (pCb * dctCbToG)) + (dctCrToG * pCr)) + 32768) >> 16;
                                this.frameBuf[1][((y1 + y8) * this.bufWidth) + x1 + x8] = dctClip[pG + 256];
                                int pB = (((pY << 16) + (dctCbToB * pCb)) + 32768) >> 16;
                                this.frameBuf[2][((y1 + y8) * this.bufWidth) + x1 + x8] = dctClip[pB + 256];
                            }
                        }
                    } else if (this.numComps == 4) {
                        for (int y9 = 0; y9 < this.mcuHeight; y9++) {
                            for (int x9 = 0; x9 < this.mcuWidth; x9++) {
                                int pY2 = this.frameBuf[0][((y1 + y9) * this.bufWidth) + x1 + x9];
                                int pCb2 = this.frameBuf[1][((y1 + y9) * this.bufWidth) + (x1 + x9)] - 128;
                                int pCr2 = this.frameBuf[2][((y1 + y9) * this.bufWidth) + (x1 + x9)] - 128;
                                int pR2 = (((pY2 << 16) + (dctCrToR * pCr2)) + 32768) >> 16;
                                this.frameBuf[0][((y1 + y9) * this.bufWidth) + x1 + x9] = 255 - dctClip[pR2 + 256];
                                int pG2 = ((((pY2 << 16) + (pCb2 * dctCbToG)) + (dctCrToG * pCr2)) + 32768) >> 16;
                                this.frameBuf[1][((y1 + y9) * this.bufWidth) + x1 + x9] = 255 - dctClip[pG2 + 256];
                                int pB2 = (((pY2 << 16) + (dctCbToB * pCb2)) + 32768) >> 16;
                                this.frameBuf[2][((y1 + y9) * this.bufWidth) + x1 + x9] = 255 - dctClip[pB2 + 256];
                            }
                        }
                    }
                }
                x1 += this.mcuWidth;
            }
            y1 += this.mcuHeight;
        }
    }

    private void transformDataUnit(short[] quantTable, int[] dataIn, int[] dataOut, int downsampleFactor) {
        if (downsampleFactor == 1) {
            transformDataUnitDown1(quantTable, dataIn, dataOut);
            return;
        }
        if (downsampleFactor == 2) {
            transformDataUnitDown2(quantTable, dataIn, dataOut);
        } else if (downsampleFactor == 4) {
            transformDataUnitDown4(quantTable, dataIn, dataOut);
        } else if (downsampleFactor == 8) {
            transformDataUnitDown8(quantTable, dataIn, dataOut);
        }
    }

    private void transformDataUnitDown1(short[] quantTable, int[] dataIn, int[] dataOut) {
        int[] dctClipPtr = dctClip;
        for (int i = 0; i < 64; i += 8) {
            if (dataIn[i + 1] == 0 && dataIn[i + 2] == 0 && dataIn[i + 3] == 0) {
                int t = (((dataIn[i] * dctSqrt2) * quantTable[i]) + 512) >> 10;
                dataIn[i] = t;
                dataIn[i + 1] = t;
                dataIn[i + 2] = t;
                dataIn[i + 3] = t;
                dataIn[i + 4] = t;
                dataIn[i + 5] = t;
                dataIn[i + 6] = t;
                dataIn[i + 7] = t;
            } else {
                int v0 = (((dataIn[i] * dctSqrt2) * quantTable[i]) + 128) >> 8;
                int v1 = (((dataIn[i + 4] * dctSqrt2) * quantTable[i + 4]) + 128) >> 8;
                int v2 = dataIn[i + 2] * quantTable[i + 2];
                int v3 = dataIn[i + 6] * quantTable[i + 6];
                int d1 = dataIn[i + 1] * quantTable[i + 1];
                int d7 = dataIn[i + 7] * quantTable[i + 7];
                int v4 = (((d1 - d7) * dctSqrt1d2) + 128) >> 8;
                int v7 = (((d1 + d7) * dctSqrt1d2) + 128) >> 8;
                int v5 = (dataIn[i + 3] * quantTable[i + 3]) << 4;
                int v6 = (dataIn[i + 5] * quantTable[i + 5]) << 4;
                int t2 = ((v0 - v1) + 1) >> 1;
                int v8 = ((v0 + v1) + 1) >> 1;
                int t3 = (((v2 * dctSin6) + (v3 * dctCos6)) + 128) >> 8;
                int v9 = (((v2 * dctCos6) - (v3 * dctSin6)) + 128) >> 8;
                int t4 = ((v4 - v6) + 1) >> 1;
                int v10 = ((v4 + v6) + 1) >> 1;
                int t5 = ((v7 + v5) + 1) >> 1;
                int v11 = ((v7 - v5) + 1) >> 1;
                int t6 = ((v8 - t3) + 1) >> 1;
                int v12 = ((v8 + t3) + 1) >> 1;
                int t7 = ((t2 - v9) + 1) >> 1;
                int v13 = ((t2 + v9) + 1) >> 1;
                int t8 = (((v10 * dctSin3) + (t5 * dctCos3)) + 2048) >> 12;
                int v14 = (((v10 * dctCos3) - (t5 * dctSin3)) + 2048) >> 12;
                int t9 = (((v11 * dctSin1) + (t4 * dctCos1)) + 2048) >> 12;
                int v15 = (((v11 * dctCos1) - (t4 * dctSin1)) + 2048) >> 12;
                dataIn[i] = v12 + t8;
                dataIn[i + 7] = v12 - t8;
                dataIn[i + 1] = v13 + t9;
                dataIn[i + 6] = v13 - t9;
                dataIn[i + 2] = t7 + v15;
                dataIn[i + 5] = t7 - v15;
                dataIn[i + 3] = t6 + v14;
                dataIn[i + 4] = t6 - v14;
            }
        }
        for (int i2 = 0; i2 < 8; i2++) {
            if (dataIn[i2 + 8] == 0 && dataIn[i2 + 16] == 0 && dataIn[i2 + 24] == 0 && dataIn[i2 + 32] == 0 && dataIn[i2 + 40] == 0 && dataIn[i2 + 48] == 0 && dataIn[i2 + 56] == 0) {
                int t10 = dctClipPtr[(((((dataIn[i2] * dctSqrt2) + 8192) >> 14) + 8) >> 4) + 384];
                dataOut[i2] = t10;
                dataOut[i2 + 8] = t10;
                dataOut[i2 + 16] = t10;
                dataOut[i2 + 24] = t10;
                dataOut[i2 + 32] = t10;
                dataOut[i2 + 40] = t10;
                dataOut[i2 + 48] = t10;
                dataOut[i2 + 56] = t10;
            } else {
                int v16 = ((dataIn[i2] * dctSqrt2) + 2048) >> 12;
                int v17 = ((dataIn[i2 + 32] * dctSqrt2) + 2048) >> 12;
                int v18 = dataIn[i2 + 16];
                int v19 = dataIn[i2 + 48];
                int v20 = (((dataIn[i2 + 8] - dataIn[i2 + 56]) * dctSqrt1d2) + 2048) >> 12;
                int v21 = (((dataIn[i2 + 8] + dataIn[i2 + 56]) * dctSqrt1d2) + 2048) >> 12;
                int v22 = dataIn[i2 + 24];
                int v23 = dataIn[i2 + 40];
                int t11 = ((v16 - v17) + 1) >> 1;
                int v24 = ((v16 + v17) + 1) >> 1;
                int t12 = (((v18 * dctSin6) + (v19 * dctCos6)) + 2048) >> 12;
                int v25 = (((v18 * dctCos6) - (v19 * dctSin6)) + 2048) >> 12;
                int t13 = ((v20 - v23) + 1) >> 1;
                int v26 = ((v20 + v23) + 1) >> 1;
                int t14 = ((v21 + v22) + 1) >> 1;
                int v27 = ((v21 - v22) + 1) >> 1;
                int t15 = ((v24 - t12) + 1) >> 1;
                int v28 = ((v24 + t12) + 1) >> 1;
                int t16 = ((t11 - v25) + 1) >> 1;
                int v29 = ((t11 + v25) + 1) >> 1;
                int t17 = (((v26 * dctSin3) + (t14 * dctCos3)) + 2048) >> 12;
                int v30 = (((v26 * dctCos3) - (t14 * dctSin3)) + 2048) >> 12;
                int t18 = (((v27 * dctSin1) + (t13 * dctCos1)) + 2048) >> 12;
                int v31 = (((v27 * dctCos1) - (t13 * dctSin1)) + 2048) >> 12;
                dataOut[i2] = dctClipPtr[(((v28 + t17) + 8) >> 4) + 384];
                dataOut[i2 + 56] = dctClipPtr[(((v28 - t17) + 8) >> 4) + 384];
                dataOut[i2 + 8] = dctClipPtr[(((v29 + t18) + 8) >> 4) + 384];
                dataOut[i2 + 48] = dctClipPtr[(((v29 - t18) + 8) >> 4) + 384];
                dataOut[i2 + 16] = dctClipPtr[(((t16 + v31) + 8) >> 4) + 384];
                dataOut[i2 + 40] = dctClipPtr[(((t16 - v31) + 8) >> 4) + 384];
                dataOut[i2 + 24] = dctClipPtr[(((t15 + v30) + 8) >> 4) + 384];
                dataOut[i2 + 32] = dctClipPtr[(((t15 - v30) + 8) >> 4) + 384];
            }
        }
    }

    private void transformDataUnitDown2(short[] quantTable, int[] dataIn, int[] dataOut) {
        int[] dctClipPtr = dctClip;
        for (int i = 0; i < 4; i++) {
            int tmp0 = dataIn[i] * quantTable[i];
            int tmp2 = dataIn[i + 16] * quantTable[i + 16];
            int tmp10 = (tmp0 + tmp2) << 2;
            int tmp12 = (tmp0 - tmp2) << 2;
            int z2 = dataIn[i + 8] * quantTable[i + 8];
            int z3 = dataIn[i + 24] * quantTable[i + 24];
            int z1 = ((z2 + z3) * 4433) + 2048;
            int tmp1 = ((z2 * 6270) + z1) >> 11;
            int tmp3 = (z1 - (z3 * 15137)) >> 11;
            dataIn[i] = tmp10 + tmp1;
            dataIn[i + 24] = tmp10 - tmp1;
            dataIn[i + 8] = tmp12 + tmp3;
            dataIn[i + 16] = tmp12 - tmp3;
        }
        for (int i2 = 0; i2 < 32; i2 += 8) {
            int tmp4 = dataIn[i2] + 32;
            int tmp5 = dataIn[i2 + 2];
            int tmp11 = (tmp4 + tmp5) << 13;
            int tmp13 = (tmp4 - tmp5) << 13;
            int z4 = dataIn[i2 + 1];
            int z5 = dataIn[i2 + 3];
            int z6 = (z4 + z5) * 4433;
            int tmp6 = z6 + (z4 * 6270);
            int tmp7 = z6 - (z5 * 15137);
            int offset = i2 * 2;
            dataOut[offset] = dctClipPtr[((tmp11 + tmp6) >> 18) + 384];
            dataOut[offset + 6] = dctClipPtr[((tmp11 - tmp6) >> 18) + 384];
            dataOut[offset + 2] = dctClipPtr[((tmp13 + tmp7) >> 18) + 384];
            dataOut[offset + 4] = dctClipPtr[((tmp13 - tmp7) >> 18) + 384];
        }
    }

    private void transformDataUnitDown4(short[] quantTable, int[] dataIn, int[] dataOut) {
        int tmp4 = dataIn[0] * quantTable[0];
        int tmp5 = dataIn[8] * quantTable[8];
        int tmp6 = tmp4 + 4;
        int tmp0 = tmp6 + tmp5;
        int tmp2 = tmp6 - tmp5;
        int tmp7 = dataIn[1] * quantTable[1];
        int tmp8 = dataIn[9] * quantTable[9];
        int tmp1 = tmp7 + tmp8;
        int tmp3 = tmp7 - tmp8;
        dataOut[0] = dctClip[((tmp0 + tmp1) >> 3) + 384];
        dataOut[4] = dctClip[((tmp0 - tmp1) >> 3) + 384];
        dataOut[32] = dctClip[((tmp2 + tmp3) >> 3) + 384];
        dataOut[36] = dctClip[((tmp2 - tmp3) >> 3) + 384];
    }

    private void transformDataUnitDown8(short[] quantTable, int[] dataIn, int[] dataOut) {
        dataOut[0] = dctClip[(((dataIn[0] * quantTable[0]) + 8) >> 3) + 384];
    }

    private void transferDataUnit(int[] data, int[][] rowBuf, int hSub, int vSub, int xOffsetA, int yOffsetA, int downsampleFactor) {
        if (downsampleFactor == 1) {
            transferDataUnitDown1(data, rowBuf, hSub, vSub, xOffsetA, yOffsetA);
            return;
        }
        if (downsampleFactor == 2) {
            transferDataUnitDown2(data, rowBuf, hSub, vSub, xOffsetA, yOffsetA);
        } else if (downsampleFactor == 4) {
            transferDataUnitDown4(data, rowBuf, hSub, vSub, xOffsetA, yOffsetA);
        } else if (downsampleFactor == 8) {
            transferDataUnitDown8(data, rowBuf, hSub, vSub, xOffsetA, yOffsetA);
        }
    }

    private void transferDataUnitDown1(int[] data, int[][] rowBuf, int hSub, int vSub, int xOffsetA, int yOffsetA) {
        if (hSub == 1 && vSub == 1) {
            int i = 0;
            for (int y3 = 0; y3 < 8; y3++) {
                int[] rowBufPtr = rowBuf[yOffsetA + y3];
                int offset = xOffsetA + 1;
                int i2 = i + 1;
                rowBufPtr[xOffsetA] = data[i];
                int offset2 = offset + 1;
                int i3 = i2 + 1;
                rowBufPtr[offset] = data[i2];
                int offset3 = offset2 + 1;
                int i4 = i3 + 1;
                rowBufPtr[offset2] = data[i3];
                int offset4 = offset3 + 1;
                int i5 = i4 + 1;
                rowBufPtr[offset3] = data[i4];
                int offset5 = offset4 + 1;
                int i6 = i5 + 1;
                rowBufPtr[offset4] = data[i5];
                int offset6 = offset5 + 1;
                int i7 = i6 + 1;
                rowBufPtr[offset5] = data[i6];
                int offset7 = offset6 + 1;
                int i8 = i7 + 1;
                rowBufPtr[offset6] = data[i7];
                int i9 = offset7 + 1;
                i = i8 + 1;
                rowBufPtr[offset7] = data[i8];
            }
            return;
        }
        int i10 = 0;
        if (vSub == 2 && hSub == 2) {
            int y4 = 0;
            int y5 = 0;
            while (y4 < 8) {
                int x3 = 0;
                int x4 = 0;
                while (x3 < 8) {
                    int yOffset = yOffsetA + y5;
                    int xOffset = xOffsetA + x4;
                    int datai = data[i10];
                    rowBuf[yOffset][xOffset] = datai;
                    rowBuf[yOffset][xOffset + 1] = datai;
                    int yOffset2 = yOffset + 1;
                    rowBuf[yOffset2][xOffset] = datai;
                    rowBuf[yOffset2][xOffset + 1] = datai;
                    i10++;
                    x3++;
                    x4 += hSub;
                }
                y4++;
                y5 += vSub;
            }
            return;
        }
        int y6 = 0;
        int y7 = 0;
        while (y6 < 8) {
            int x5 = 0;
            int x6 = 0;
            while (x5 < 8) {
                int yOffset3 = yOffsetA + y7;
                int xOffset2 = xOffsetA + x6;
                int datai2 = data[i10];
                for (int y8 = 0; y8 < vSub; y8++) {
                    for (int x7 = 0; x7 < hSub; x7++) {
                        rowBuf[yOffset3 + y8][xOffset2 + x7] = datai2;
                    }
                }
                i10++;
                x5++;
                x6 += hSub;
            }
            y6++;
            y7 += vSub;
        }
    }

    private void transferDataUnitDown2(int[] data, int[][] rowBuf, int hSub, int vSub, int xOffsetA, int yOffsetA) {
        if (hSub == 1 && vSub == 1) {
            int i = 0;
            for (int y3 = 0; y3 < 8; y3 += 2) {
                int[] rowBufPtr = rowBuf[yOffsetA + y3];
                rowBufPtr[xOffsetA] = data[i];
                rowBufPtr[xOffsetA + 2] = data[i + 2];
                rowBufPtr[xOffsetA + 4] = data[i + 4];
                rowBufPtr[xOffsetA + 6] = data[i + 6];
                i += 16;
            }
            return;
        }
        if (vSub == 2 && hSub == 2) {
            int y4 = 0;
            int y5 = 0;
            while (y4 < 8) {
                int x3 = 0;
                int x4 = 0;
                while (x3 < 8) {
                    int yOffset = yOffsetA + y5;
                    int xOffset = xOffsetA + x4;
                    int datai = data[(y4 * 8) + x3];
                    rowBuf[yOffset][xOffset] = datai;
                    rowBuf[yOffset][xOffset + 2] = datai;
                    int yOffset2 = yOffset + 2;
                    rowBuf[yOffset2][xOffset] = datai;
                    rowBuf[yOffset2][xOffset + 2] = datai;
                    x3 += 2;
                    x4 += hSub * 2;
                }
                y4 += 2;
                y5 += vSub * 2;
            }
            return;
        }
        int y6 = 0;
        int y7 = 0;
        while (y6 < 8) {
            int x5 = 0;
            int x6 = 0;
            while (x5 < 8) {
                int yOffset3 = yOffsetA + y7;
                int xOffset2 = xOffsetA + x6;
                int datai2 = data[(y6 * 8) + x5];
                for (int y8 = 0; y8 < vSub; y8++) {
                    for (int x7 = 0; x7 < hSub; x7++) {
                        rowBuf[(y8 * 2) + yOffset3][(x7 * 2) + xOffset2] = datai2;
                    }
                }
                x5 += 2;
                x6 += hSub * 2;
            }
            y6 += 2;
            y7 += vSub * 2;
        }
    }

    private void transferDataUnitDown4(int[] data, int[][] rowBuf, int hSub, int vSub, int xOffsetA, int yOffsetA) {
        if (hSub == 1 && vSub == 1) {
            int[] rowBufPtr = rowBuf[yOffsetA];
            rowBufPtr[xOffsetA] = data[0];
            rowBufPtr[xOffsetA + 4] = data[4];
            int[] rowBufPtr2 = rowBuf[yOffsetA + 4];
            rowBufPtr2[xOffsetA] = data[32];
            rowBufPtr2[xOffsetA + 4] = data[36];
            return;
        }
        int y3 = 0;
        int y4 = 0;
        while (y3 < 8) {
            int x3 = 0;
            int x4 = 0;
            while (x3 < 8) {
                int yOffset = yOffsetA + y4;
                int xOffset = xOffsetA + x4;
                int datai = data[(y3 * 8) + x3];
                for (int y5 = 0; y5 < vSub; y5++) {
                    for (int x5 = 0; x5 < hSub; x5++) {
                        rowBuf[(y5 * 4) + yOffset][(x5 * 4) + xOffset] = datai;
                    }
                }
                x3 += 4;
                x4 += hSub * 4;
            }
            y3 += 4;
            y4 += vSub * 4;
        }
    }

    private void transferDataUnitDown8(int[] data, int[][] rowBuf, int hSub, int vSub, int xOffsetA, int yOffsetA) {
        if (hSub == 1 && vSub == 1) {
            rowBuf[yOffsetA][xOffsetA] = data[0];
            return;
        }
        int data_0 = data[0];
        int yOffset = yOffsetA;
        for (int y5 = 0; y5 < vSub; y5++) {
            int xOffset = xOffsetA;
            for (int x5 = 0; x5 < hSub; x5++) {
                rowBuf[yOffset][xOffset] = data_0;
                xOffset += 8;
            }
            yOffset += 8;
        }
    }

    private void convertDataUnit(int xOffset, boolean bInverted, int downsampleFactor) {
        int c1;
        int m1;
        int y1;
        int k1;
        int c;
        int m;
        int y;
        int k;
        if (this.numComps == 3) {
            if (this.colorXform != 0) {
                int y2 = 0;
                while (y2 < this.mcuHeight) {
                    int x2 = 0;
                    while (x2 < this.mcuWidth) {
                        int pY = this.rowBuf0[y2][xOffset + x2];
                        int pCb = this.rowBuf1[y2][xOffset + x2] - 128;
                        int pCr = this.rowBuf2[y2][xOffset + x2] - 128;
                        this.rowBuf0[y2][xOffset + x2] = dctClip[((((pY << 16) + (dctCrToR * pCr)) + 32768) >> 16) + 256];
                        this.rowBuf1[y2][xOffset + x2] = dctClip[(((((pY << 16) + (pCb * dctCbToG)) + (dctCrToG * pCr)) + 32768) >> 16) + 256];
                        this.rowBuf2[y2][xOffset + x2] = dctClip[((((pY << 16) + (dctCbToB * pCb)) + 32768) >> 16) + 256];
                        x2 += downsampleFactor;
                    }
                    y2 += downsampleFactor;
                }
                return;
            }
            return;
        }
        if (this.numComps == 4) {
            int y3 = 0;
            while (y3 < this.mcuHeight) {
                int[] rowBuf0y2 = this.rowBuf0[y3];
                int[] rowBuf1y2 = this.rowBuf1[y3];
                int[] rowBuf2y2 = this.rowBuf2[y3];
                int[] rowBuf3y2 = this.rowBuf3[y3];
                int x3 = 0;
                while (x3 < this.mcuWidth) {
                    int offset = xOffset + x3;
                    if (this.colorXform != 0) {
                        int pY2 = rowBuf0y2[offset];
                        int pCb2 = rowBuf1y2[offset] - 128;
                        int pCr2 = rowBuf2y2[offset] - 128;
                        int pK = rowBuf3y2[offset];
                        int pY_shift16 = pY2 << 16;
                        int c2 = (((dctCrToR * pCr2) + pY_shift16) + 32768) >> 16;
                        c1 = dctClip[c2 + 256];
                        int m2 = ((((pCb2 * dctCbToG) + pY_shift16) + (dctCrToG * pCr2)) + 32768) >> 16;
                        m1 = dctClip[m2 + 256];
                        int y4 = (((dctCbToB * pCb2) + pY_shift16) + 32768) >> 16;
                        y1 = dctClip[y4 + 256];
                        k1 = 255 - pK;
                    } else {
                        c1 = 255 - rowBuf0y2[offset];
                        m1 = 255 - rowBuf1y2[offset];
                        y1 = 255 - rowBuf2y2[offset];
                        k1 = 255 - rowBuf3y2[offset];
                    }
                    if (!bInverted) {
                        c = 255 - c1;
                        m = 255 - m1;
                        y = 255 - y1;
                        k = 255 - k1;
                    } else {
                        c = c1;
                        c1 = 255 - c1;
                        m = m1;
                        m1 = 255 - m1;
                        y = y1;
                        y1 = 255 - y1;
                        k = k1;
                        k1 = 255 - k1;
                    }
                    int yk = (y1 * k1) >> 2;
                    int x = ((c1 * m1) * yk) >> 2;
                    int x4 = ((c1 * m) * yk) >> 18;
                    int r = x + (60654 * x4);
                    int b = x + (35979 * x4);
                    int x5 = ((c * m1) * yk) >> 18;
                    int g = x + (44460 * x5);
                    int b2 = b + (61427 * x5);
                    int x6 = ((c * m) * yk) >> 18;
                    int r2 = r + (x6 * 11823);
                    int g2 = g + (x6 * 12596);
                    int b3 = b2 + (37519 * x6);
                    int yk2 = (y1 * k) >> 2;
                    if (yk2 > 63) {
                        int x7 = ((c1 * m1) * yk2) >> 18;
                        int g3 = g2 + (x7 * 7969);
                        int b4 = b3 + (x7 * 8225);
                        r2 = r2 + (x7 * 8998) + ((((c1 * m) * yk2) >> 18) * 9254);
                        int x8 = ((c * m1) * yk2) >> 18;
                        g2 = g3 + (x8 * 3854);
                        b3 = b4 + (x8 * 9254) + ((((c * m) * yk2) >> 18) * 511);
                    }
                    int yk3 = (y * k1) >> 2;
                    int x9 = ((c1 * m1) * yk3) >> 18;
                    int r3 = r2 + (65536 * x9);
                    int g4 = g2 + (62194 * x9);
                    int x10 = ((c1 * m) * yk3) >> 18;
                    int r4 = r3 + (60909 * x10);
                    int g5 = g4 + (x10 * 7196);
                    int b5 = b3 + (x10 * 9254);
                    int x11 = ((c * m1) * yk3) >> 18;
                    int g6 = g5 + (42664 * x11);
                    int b6 = b5 + (x11 * 20559);
                    int x12 = ((c * m) * yk3) >> 18;
                    int r5 = r4 + (x12 * 13881);
                    int g7 = g6 + (x12 * 13887);
                    int b7 = b6 + (x12 * 14647);
                    int yk4 = (y * k) >> 2;
                    if (yk4 > 63) {
                        int x13 = ((c1 * m1) * yk4) >> 18;
                        r5 = r5 + (x13 * 7196) + ((((c1 * m) * yk4) >> 18) * 8736);
                        g7 = g7 + (x13 * 6685) + ((((c * m1) * yk4) >> 18) * 4882);
                    }
                    int pR = r5 >> 20;
                    int pG = g7 >> 20;
                    int pB = b7 >> 20;
                    if (pR > 255) {
                        pR = MotionEventCompat.ACTION_MASK;
                    }
                    rowBuf0y2[offset] = pR;
                    if (pG > 255) {
                        pG = MotionEventCompat.ACTION_MASK;
                    }
                    rowBuf1y2[offset] = pG;
                    if (pB > 255) {
                        pB = MotionEventCompat.ACTION_MASK;
                    }
                    rowBuf2y2[offset] = pB;
                    x3 += downsampleFactor;
                }
                y3 += downsampleFactor;
            }
        }
    }

    private int readHuffSym(HuffTable table) {
        int c2;
        short code = 0;
        int codeBits = 0;
        do {
            if (this.numBitsInShifter == 0) {
                int c = this.str.getChar();
                if (c == -1) {
                    return 9999;
                }
                if (c == 255) {
                    do {
                        c2 = this.str.getChar();
                    } while (c2 == 255);
                    if (c2 != 0) {
                        PDFError.error(getPos(), "Bad DCT data: missing 00 after ff");
                        return 9999;
                    }
                }
                this.bitShifter = c;
                this.numBitsInShifter = 8;
            }
            int bit = (this.bitShifter >>> (this.numBitsInShifter - 1)) & 1;
            this.numBitsInShifter--;
            code = (short) ((code << 1) + bit);
            codeBits++;
            if (code < table.diffCode[codeBits]) {
                return table.sym[table.firstSym[codeBits] + ((short) (code - table.firstCode[codeBits]))];
            }
        } while (codeBits < 16);
        PDFError.error(getPos(), "Bad Huffman code in DCT stream");
        return 9999;
    }

    private int readAmp(int size) {
        int c2;
        int amp = 0;
        int remainingBits = size;
        while (remainingBits > 0) {
            if (this.numBitsInShifter == 0) {
                int c = this.str.getChar();
                if (c == -1) {
                    return 9999;
                }
                if (c == 255) {
                    do {
                        c2 = this.str.getChar();
                    } while (c2 == 255);
                    if (c2 != 0) {
                        PDFError.error(getPos(), "Bad DCT data: missing 00 after ff");
                        return 9999;
                    }
                }
                this.bitShifter = c;
                this.numBitsInShifter = 8;
            }
            if (this.numBitsInShifter > remainingBits) {
                this.numBitsInShifter -= remainingBits;
                amp = (amp << remainingBits) + ((this.bitShifter >>> this.numBitsInShifter) & (MotionEventCompat.ACTION_MASK >> (8 - remainingBits)));
                remainingBits = 0;
            } else {
                amp = (amp << this.numBitsInShifter) + (this.bitShifter & (MotionEventCompat.ACTION_MASK >> (8 - this.numBitsInShifter)));
                remainingBits -= this.numBitsInShifter;
                this.numBitsInShifter = 0;
            }
        }
        if (amp < (1 << (size - 1))) {
            amp -= (1 << size) - 1;
        }
        return amp;
    }

    private int skipBits(int size) {
        int c2;
        if (this.numBitsInShifter >= size) {
            this.numBitsInShifter -= size;
            return 0;
        }
        int remaining = size - this.numBitsInShifter;
        do {
            int c = this.str.getChar();
            if (c == -1) {
                return -1;
            }
            if (c == 255) {
                do {
                    c2 = this.str.getChar();
                } while (c2 == 255);
                if (c2 != 0) {
                    PDFError.error(getPos(), "Bad DCT data: missing 00 after ff");
                    return -1;
                }
            }
            if (remaining <= 8) {
                this.bitShifter = c;
                this.numBitsInShifter = 8 - remaining;
                return 0;
            }
            remaining -= 8;
        } while (remaining > 0);
        return 0;
    }

    private int readHuffSymFast(HuffTable table) {
        this.numBitsInShifter -= 8;
        short code = (short) ((this.bitShifter >>> this.numBitsInShifter) & MotionEventCompat.ACTION_MASK);
        int codeBits = 8;
        do {
            if (this.numBitsInShifter < 8 && fillBitShifter() == -1) {
                return 9999;
            }
            int bit = (this.bitShifter >>> (this.numBitsInShifter - 1)) & 1;
            this.numBitsInShifter--;
            code = (short) ((code << 1) + bit);
            codeBits++;
            if (code < table.diffCode[codeBits]) {
                return table.sym[table.firstSym[codeBits] + ((short) (code - table.firstCode[codeBits]))];
            }
        } while (codeBits < 16);
        PDFError.error(getPos(), "Bad Huffman code in DCT stream");
        return 9999;
    }

    private int readBit() {
        int c2;
        if (this.numBitsInShifter == 0) {
            int c = this.str.getChar();
            if (c == -1) {
                return -1;
            }
            if (c == 255) {
                do {
                    c2 = this.str.getChar();
                } while (c2 == 255);
                if (c2 != 0) {
                    PDFError.error(getPos(), "Bad DCT data: missing 00 after ff");
                    return -1;
                }
            }
            this.bitShifter = c;
            this.numBitsInShifter = 8;
        }
        int i = (this.bitShifter >>> (this.numBitsInShifter - 1)) & 1;
        this.numBitsInShifter--;
        return i;
    }

    private boolean readHeader() {
        boolean doScan = false;
        while (!doScan) {
            int c = readMarker();
            switch (c) {
                case -1:
                    PDFError.error(getPos(), "Bad DCT header");
                    return false;
                case 192:
                case 193:
                    if (!readBaselineSOF()) {
                        return false;
                    }
                    break;
                    break;
                case 194:
                    if (!readProgressiveSOF()) {
                        return false;
                    }
                    break;
                    break;
                case 196:
                    if (!readHuffmanTables()) {
                        return false;
                    }
                    break;
                    break;
                case 216:
                    break;
                case 217:
                    return false;
                case 218:
                    if (!readScanInfo()) {
                        return false;
                    }
                    doScan = true;
                    break;
                    break;
                case 219:
                    if (!readQuantTables()) {
                        return false;
                    }
                    break;
                    break;
                case 221:
                    if (!readRestartInterval()) {
                        return false;
                    }
                    break;
                    break;
                case 224:
                    if (!readJFIFMarker()) {
                        return false;
                    }
                    break;
                    break;
                case 238:
                    if (!readAdobeMarker()) {
                        return false;
                    }
                    break;
                    break;
                default:
                    if (c >= 224) {
                        int n = read16() - 2;
                        for (int i = 0; i < n; i++) {
                            this.str.getChar();
                        }
                    } else {
                        PDFError.error(getPos(), "Unknown DCT marker <" + Integer.toHexString(c) + ">");
                        return false;
                    }
                    break;
            }
        }
        return true;
    }

    private boolean readBaselineSOF() {
        int i = read16() - 2;
        int prec = this.str.getChar();
        this.height = read16();
        this.width = read16();
        this.numComps = this.str.getChar();
        if (this.numComps <= 0 || this.numComps > 4) {
            PDFError.error(getPos(), "Bad number of components in DCT stream");
            this.numComps = 0;
            return false;
        }
        if (prec != 8) {
            PDFError.error(getPos(), "Bad DCT precision " + prec);
            return false;
        }
        for (int i2 = 0; i2 < this.numComps; i2++) {
            this.compInfo[i2].f43id = this.str.getChar();
            int c = this.str.getChar();
            this.compInfo[i2].hSample = (c >>> 4) & 15;
            this.compInfo[i2].vSample = c & 15;
            this.compInfo[i2].quantTable = this.str.getChar();
        }
        this.progressive = false;
        return true;
    }

    private boolean readProgressiveSOF() {
        read16();
        int prec = this.str.getChar();
        this.height = read16();
        this.width = read16();
        this.numComps = this.str.getChar();
        if (this.numComps <= 0 || this.numComps > 4) {
            PDFError.error(getPos(), "Bad number of components in DCT stream");
            this.numComps = 0;
            return false;
        }
        if (prec != 8) {
            PDFError.error(getPos(), "Bad DCT precision " + prec);
            return false;
        }
        for (int i = 0; i < this.numComps; i++) {
            this.compInfo[i].f43id = this.str.getChar();
            int c = this.str.getChar();
            this.compInfo[i].hSample = (c >>> 4) & 15;
            this.compInfo[i].vSample = c & 15;
            this.compInfo[i].quantTable = this.str.getChar();
        }
        this.progressive = true;
        return true;
    }

    private boolean readScanInfo() {
        int j;
        int length = read16() - 2;
        this.scanInfo.numComps = this.str.getChar();
        if (this.scanInfo.numComps <= 0 || this.scanInfo.numComps > 4) {
            PDFError.error(getPos(), "Bad number of components in DCT stream");
            this.scanInfo.numComps = 0;
            return false;
        }
        if (length - 1 != (this.scanInfo.numComps * 2) + 3) {
            PDFError.error(getPos(), "Bad DCT scan info block");
            return false;
        }
        this.interleaved = this.scanInfo.numComps == this.numComps;
        for (int j2 = 0; j2 < this.numComps; j2++) {
            this.scanInfo.comp[j2] = false;
        }
        for (int i = 0; i < this.scanInfo.numComps; i++) {
            int id = this.str.getChar();
            if (id == this.compInfo[i].f43id) {
                j = i;
            } else {
                j = 0;
                while (j < this.numComps && id != this.compInfo[j].f43id) {
                    j++;
                }
                if (j == this.numComps) {
                    PDFError.error(getPos(), "Bad DCT component ID in scan info block");
                    return false;
                }
            }
            this.scanInfo.comp[j] = true;
            int c = this.str.getChar();
            this.scanInfo.dcHuffTable[j] = (c >>> 4) & 15;
            this.scanInfo.acHuffTable[j] = c & 15;
        }
        this.scanInfo.firstCoeff = this.str.getChar();
        this.scanInfo.lastCoeff = this.str.getChar();
        int c2 = this.str.getChar();
        this.scanInfo.f44ah = (c2 >>> 4) & 15;
        this.scanInfo.f45al = c2 & 15;
        return true;
    }

    private boolean readQuantTables() {
        int length = read16() - 2;
        while (length > 0) {
            int index = this.str.getChar();
            int prec = (index >> 4) & 15;
            int index2 = index & 15;
            if (prec > 1 || index2 >= 4) {
                PDFError.error(getPos(), "Bad DCT quantization table");
                return false;
            }
            if (index2 == this.numQuantTables) {
                this.numQuantTables = index2 + 1;
            }
            for (int i = 0; i < 64; i++) {
                if (prec != 0) {
                    this.quantTables[index2][dctZigZag[i]] = (short) read16();
                } else {
                    this.quantTables[index2][dctZigZag[i]] = (short) this.str.getChar();
                }
            }
            if (prec != 0) {
                length -= 129;
            } else {
                length -= 65;
            }
        }
        return true;
    }

    private boolean readHuffmanTables() {
        HuffTable tbl;
        int length = read16() - 2;
        while (length > 0) {
            int index = this.str.getChar();
            int length2 = length - 1;
            if ((index & 15) >= 4) {
                PDFError.error(getPos(), "Bad DCT Huffman table");
                return false;
            }
            if ((index & 16) != 0) {
                int index2 = index & 15;
                if (index2 >= this.numACHuffTables) {
                    this.numACHuffTables = index2 + 1;
                }
                tbl = this.acHuffTables[index2];
            } else {
                int index3 = index & 15;
                if (index3 >= this.numDCHuffTables) {
                    this.numDCHuffTables = index3 + 1;
                }
                tbl = this.dcHuffTables[index3];
            }
            int sym = 0;
            short code = 0;
            for (int i = 1; i <= 16; i++) {
                int c = this.str.getChar();
                tbl.firstSym[i] = (byte) sym;
                tbl.firstCode[i] = code;
                tbl.numCodes[i] = (short) c;
                tbl.diffCode[i] = (short) (code + c);
                sym += c;
                code = (short) ((code + c) << 1);
            }
            int length3 = length2 - 16;
            for (int i2 = 0; i2 < sym; i2++) {
                tbl.sym[i2] = (byte) this.str.getChar();
            }
            length = length3 - sym;
        }
        return true;
    }

    private boolean readRestartInterval() {
        int length = read16();
        if (length != 4) {
            PDFError.error(getPos(), "Bad DCT restart interval");
            return false;
        }
        this.restartInterval = read16();
        return true;
    }

    private boolean readJFIFMarker() {
        byte[] buf = new byte[5];
        int length = read16() - 2;
        if (length >= 5) {
            for (int i = 0; i < 5; i++) {
                int c = this.str.getChar();
                if (c == -1) {
                    PDFError.error(getPos(), "Bad DCT APP0 marker");
                    return false;
                }
                buf[i] = (byte) c;
            }
            length -= 5;
            if (buf[0] == 74 && buf[1] == 70 && buf[2] == 73 && buf[3] == 70 && buf[4] == 0) {
                this.gotJFIFMarker = true;
            }
        }
        while (length > 0) {
            if (this.str.getChar() == -1) {
                PDFError.error(getPos(), "Bad DCT APP0 marker");
                return false;
            }
            length--;
        }
        return true;
    }

    private boolean readAdobeMarker() {
        byte[] buf = new byte[12];
        int length = read16();
        if (length < 14) {
            PDFError.error(getPos(), "Bad DCT Adobe APP14 marker");
            return false;
        }
        for (int i = 0; i < 12; i++) {
            int c = this.str.getChar();
            if (c == -1) {
                PDFError.error(getPos(), "Bad DCT Adobe APP14 marker");
                return false;
            }
            buf[i] = (byte) c;
        }
        if (buf[0] != 65 || buf[1] != 100 || buf[2] != 111 || buf[3] != 98 || buf[4] != 101) {
            PDFError.error(getPos(), "Bad DCT Adobe APP14 marker");
            return false;
        }
        this.colorXform = buf[11] & UnsignedBytes.MAX_VALUE;
        for (int i2 = 14; i2 < length; i2++) {
            if (this.str.getChar() == -1) {
                PDFError.error(getPos(), "Bad DCT Adobe APP14 marker");
                return false;
            }
        }
        return true;
    }

    private boolean readTrailer() {
        int c = readMarker();
        if (c == 217) {
            return true;
        }
        PDFError.error(getPos(), "Bad DCT trailer");
        return false;
    }

    private boolean readTrailerFast() {
        int c = readMarkerFast();
        if (c == 217) {
            return true;
        }
        PDFError.error(getPos(), "Bad DCT trailer");
        return false;
    }

    private int readMarker() {
        int c;
        while (true) {
            int c2 = this.str.getChar();
            if (c2 == 255 || c2 == -1) {
                do {
                    c = this.str.getChar();
                } while (c == 255);
                if (c != 0) {
                    return c;
                }
            }
        }
    }

    private int readMarkerFast() {
        int c;
        this.numBitsInShifter = 0;
        if (this.savedMarker != -1) {
            int c2 = this.savedMarker;
            this.savedMarker = -1;
            return c2;
        }
        while (true) {
            int c3 = getNextBitBufByte();
            if (c3 == 255 || c3 == -1) {
                do {
                    c = getNextBitBufByte();
                } while (c == 255);
                if (c != 0) {
                    return c;
                }
            }
        }
    }

    private int read16() {
        int c2;
        int c1 = this.str.getChar();
        if (c1 == -1 || (c2 = this.str.getChar()) == -1) {
            return -1;
        }
        return (c1 << 8) + c2;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel >= 2 && (s = this.str.getPSFilter(psLevel, indent)) != null) {
            return String.valueOf(s) + indent + "<< >> /DCTDecode filter\n";
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }

    PDFStream getRawStream() {
        return this.str;
    }

    int readInfo() {
        this.str.reset();
        this.interleaved = false;
        this.progressive = false;
        this.height = 0;
        this.width = 0;
        this.numComps = 0;
        this.numQuantTables = 0;
        this.numDCHuffTables = 0;
        this.numACHuffTables = 0;
        this.gotJFIFMarker = false;
        this.restartInterval = 0;
        if (!readHeader()) {
            this.f42y = this.height;
            return -1;
        }
        if (this.numComps == 1) {
            CompInfo compInfo = this.compInfo[0];
            this.compInfo[0].vSample = 1;
            compInfo.hSample = 1;
        }
        this.mcuWidth = this.compInfo[0].hSample;
        this.mcuHeight = this.compInfo[0].vSample;
        for (int i = 1; i < this.numComps; i++) {
            if (this.compInfo[i].hSample > this.mcuWidth) {
                this.mcuWidth = this.compInfo[i].hSample;
            }
            if (this.compInfo[i].vSample > this.mcuHeight) {
                this.mcuHeight = this.compInfo[i].vSample;
            }
        }
        this.mcuWidth *= 8;
        this.mcuHeight *= 8;
        if (this.colorXform == -1) {
            if (this.numComps == 3) {
                if (!this.gotJFIFMarker && this.compInfo[0].f43id == 82 && this.compInfo[1].f43id == 71 && this.compInfo[2].f43id == 66) {
                    this.colorXform = 0;
                } else {
                    this.colorXform = 1;
                }
            } else {
                this.colorXform = 0;
            }
        }
        this.str.reset();
        return this.colorXform;
    }

    private void loadLookupTable(HuffTable table) {
        if (table.lengthLookup == null) {
            int[] lengthLookup = new int[256];
            int[] valueLookup = new int[256];
            table.lengthLookup = lengthLookup;
            table.valueLookup = valueLookup;
            for (int i = 0; i < 256; i++) {
                int length = 1;
                int value = 0;
                while (length <= 8) {
                    int code = i >>> (8 - length);
                    if (code < table.diffCode[length]) {
                        value = table.sym[table.firstSym[length] + (code - table.firstCode[length])];
                        break;
                    }
                    length++;
                }
                lengthLookup[i] = length;
                valueLookup[i] = value;
            }
        }
    }

    private int fillBitBuf() {
        try {
            this.bitBufMaxIndex = this.str.read(this.bitBuf, 0, 4096);
        } catch (IOException e) {
            this.bitBufMaxIndex = -1;
        }
        this.bitBufIndex = 0;
        return this.bitBufMaxIndex;
    }

    private int fillBitShifter() {
        int c2;
        if (this.savedMarker == -1) {
            while (this.numBitsInShifter <= 24) {
                if (this.bitBufIndex >= this.bitBufMaxIndex && fillBitBuf() <= 0) {
                    return -1;
                }
                byte[] bArr = this.bitBuf;
                int i = this.bitBufIndex;
                this.bitBufIndex = i + 1;
                int c = bArr[i] & UnsignedBytes.MAX_VALUE;
                if (c == 255) {
                    do {
                        if (this.bitBufIndex >= this.bitBufMaxIndex && fillBitBuf() <= 0) {
                            return -1;
                        }
                        byte[] bArr2 = this.bitBuf;
                        int i2 = this.bitBufIndex;
                        this.bitBufIndex = i2 + 1;
                        c2 = bArr2[i2] & UnsignedBytes.MAX_VALUE;
                    } while (c2 == 255);
                    if (c2 != 0) {
                        this.savedMarker = c2;
                        this.bitShifter <<= 32 - this.numBitsInShifter;
                        this.numBitsInShifter = 32;
                        break;
                    }
                }
                this.bitShifter = (this.bitShifter << 8) | c;
                this.numBitsInShifter += 8;
            }
            return this.numBitsInShifter;
        }
        PDFError.error(getPos(), "Bad DCT data: missing 00 after ff");
        return -1;
    }

    private int getNextBitBufByte() {
        if (this.bitBufIndex >= this.bitBufMaxIndex) {
            int size = fillBitBuf();
            if (size <= 0) {
                return -1;
            }
            byte[] bArr = this.bitBuf;
            int i = this.bitBufIndex;
            this.bitBufIndex = i + 1;
            int c = bArr[i] & UnsignedBytes.MAX_VALUE;
            return c;
        }
        byte[] bArr2 = this.bitBuf;
        int i2 = this.bitBufIndex;
        this.bitBufIndex = i2 + 1;
        int c2 = bArr2[i2] & UnsignedBytes.MAX_VALUE;
        return c2;
    }
}
