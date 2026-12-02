package com.cerience.reader.pdf;

import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfTextMarkupAnnot;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.XYRect;
import com.google.android.gms.games.GamesClient;
import com.google.android.gms.location.LocationRequest;
import com.google.common.primitives.UnsignedBytes;
import java.util.Arrays;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class JBIG2Stream extends FilterStream {
    public static final int JBIG2READERROR = Integer.MAX_VALUE;
    static final int jbig2HuffmanEOT = -1;
    static final int jbig2HuffmanOOB = -2;
    static final int jbig2SegBitmap = 0;
    static final int jbig2SegCodeTable = 3;
    static final int jbig2SegPatternDict = 2;
    static final int jbig2SegSymbolDict = 1;
    JArithmeticDecoder arithDecoder;
    boolean bRasterized;
    int curPageH;
    PDFStream curStr;
    int dataEnd;
    int dataPtr;
    int defCombOp;
    JArithmeticDecoderStats genericRegionStats;
    Vector<JBIG2Segment> globalSegments;
    Object globalsStream;
    JBIG2HuffmanDecoder huffDecoder;
    JArithmeticDecoderStats iaaiStats;
    JArithmeticDecoderStats iadhStats;
    JArithmeticDecoderStats iadsStats;
    JArithmeticDecoderStats iadtStats;
    JArithmeticDecoderStats iadwStats;
    JArithmeticDecoderStats iaexStats;
    JArithmeticDecoderStats iafsStats;
    JArithmeticDecoderStats iaidStats;
    JArithmeticDecoderStats iaitStats;
    JArithmeticDecoderStats iardhStats;
    JArithmeticDecoderStats iardwStats;
    JArithmeticDecoderStats iardxStats;
    JArithmeticDecoderStats iardyStats;
    JArithmeticDecoderStats iariStats;
    JBIG2MMRDecoder mmrDecoder;
    JBIG2Bitmap pageBitmap;
    byte[] pageData;
    int pageDefPixel;
    int pageH;
    int pageW;
    JArithmeticDecoderStats refinementRegionStats;
    short[] runBuffer;
    int runBufferSize;
    short[] runLineOne;
    int runLineSize;
    short[] runLineTwo;
    short[] runLineZero;
    Vector<JBIG2Segment> segments;
    static final int[] contextSize = {16, 13, 10, 10};
    static final int[] refContextSize = {13, 10};
    private static final JBIG2HuffmanTable[] huffTableA = {new JBIG2HuffmanTable(0, 1, 4, 0), new JBIG2HuffmanTable(16, 2, 8, 2), new JBIG2HuffmanTable(272, 3, 16, 6), new JBIG2HuffmanTable(65808, 3, 32, 7), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableB = {new JBIG2HuffmanTable(0, 1, 0, 0), new JBIG2HuffmanTable(1, 2, 0, 2), new JBIG2HuffmanTable(2, 3, 0, 6), new JBIG2HuffmanTable(3, 4, 3, 14), new JBIG2HuffmanTable(11, 5, 6, 30), new JBIG2HuffmanTable(75, 6, 32, 62), new JBIG2HuffmanTable(0, 6, -2, 63), new JBIG2HuffmanTable(0, 0, -1, 0)};
    static final int jbig2HuffmanLOW = -3;
    private static final JBIG2HuffmanTable[] huffTableC = {new JBIG2HuffmanTable(0, 1, 0, 0), new JBIG2HuffmanTable(1, 2, 0, 2), new JBIG2HuffmanTable(2, 3, 0, 6), new JBIG2HuffmanTable(3, 4, 3, 14), new JBIG2HuffmanTable(11, 5, 6, 30), new JBIG2HuffmanTable(0, 6, -2, 62), new JBIG2HuffmanTable(75, 7, 32, 254), new JBIG2HuffmanTable(-256, 8, 8, 254), new JBIG2HuffmanTable(-257, 8, jbig2HuffmanLOW, MotionEventCompat.ACTION_MASK), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableD = {new JBIG2HuffmanTable(1, 1, 0, 0), new JBIG2HuffmanTable(2, 2, 0, 2), new JBIG2HuffmanTable(3, 3, 0, 6), new JBIG2HuffmanTable(4, 4, 3, 14), new JBIG2HuffmanTable(12, 5, 6, 30), new JBIG2HuffmanTable(76, 5, 32, 31), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableE = {new JBIG2HuffmanTable(1, 1, 0, 0), new JBIG2HuffmanTable(2, 2, 0, 2), new JBIG2HuffmanTable(3, 3, 0, 6), new JBIG2HuffmanTable(4, 4, 3, 14), new JBIG2HuffmanTable(12, 5, 6, 30), new JBIG2HuffmanTable(76, 6, 32, 62), new JBIG2HuffmanTable(-255, 7, 8, TransportMediator.KEYCODE_MEDIA_PLAY), new JBIG2HuffmanTable(-256, 7, jbig2HuffmanLOW, TransportMediator.KEYCODE_MEDIA_PAUSE), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableF = {new JBIG2HuffmanTable(0, 2, 7, 0), new JBIG2HuffmanTable(128, 3, 7, 2), new JBIG2HuffmanTable(256, 3, 8, 3), new JBIG2HuffmanTable(-1024, 4, 9, 8), new JBIG2HuffmanTable(-512, 4, 8, 9), new JBIG2HuffmanTable(-256, 4, 7, 10), new JBIG2HuffmanTable(-32, 4, 5, 11), new JBIG2HuffmanTable(512, 4, 9, 12), new JBIG2HuffmanTable(1024, 4, 10, 13), new JBIG2HuffmanTable(-2048, 5, 10, 28), new JBIG2HuffmanTable(-128, 5, 6, 29), new JBIG2HuffmanTable(-64, 5, 5, 30), new JBIG2HuffmanTable(-2049, 6, jbig2HuffmanLOW, 62), new JBIG2HuffmanTable(2048, 6, 32, 63), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableG = {new JBIG2HuffmanTable(-512, 3, 8, 0), new JBIG2HuffmanTable(256, 3, 8, 1), new JBIG2HuffmanTable(512, 3, 9, 2), new JBIG2HuffmanTable(1024, 3, 10, 3), new JBIG2HuffmanTable(-1024, 4, 9, 8), new JBIG2HuffmanTable(-256, 4, 7, 9), new JBIG2HuffmanTable(-32, 4, 5, 10), new JBIG2HuffmanTable(0, 4, 5, 11), new JBIG2HuffmanTable(128, 4, 7, 12), new JBIG2HuffmanTable(-128, 5, 6, 26), new JBIG2HuffmanTable(-64, 5, 5, 27), new JBIG2HuffmanTable(32, 5, 5, 28), new JBIG2HuffmanTable(64, 5, 6, 29), new JBIG2HuffmanTable(-1025, 5, jbig2HuffmanLOW, 30), new JBIG2HuffmanTable(2048, 5, 32, 31), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableH = {new JBIG2HuffmanTable(0, 2, 1, 0), new JBIG2HuffmanTable(0, 2, -2, 1), new JBIG2HuffmanTable(4, 3, 4, 4), new JBIG2HuffmanTable(-1, 4, 0, 10), new JBIG2HuffmanTable(22, 4, 4, 11), new JBIG2HuffmanTable(38, 4, 5, 12), new JBIG2HuffmanTable(2, 5, 0, 26), new JBIG2HuffmanTable(70, 5, 6, 27), new JBIG2HuffmanTable(134, 5, 7, 28), new JBIG2HuffmanTable(3, 6, 0, 58), new JBIG2HuffmanTable(20, 6, 1, 59), new JBIG2HuffmanTable(262, 6, 7, 60), new JBIG2HuffmanTable(646, 6, 10, 61), new JBIG2HuffmanTable(-2, 7, 0, 124), new JBIG2HuffmanTable(390, 7, 8, 125), new JBIG2HuffmanTable(-15, 8, 3, 252), new JBIG2HuffmanTable(-5, 8, 1, 253), new JBIG2HuffmanTable(-7, 9, 1, 508), new JBIG2HuffmanTable(jbig2HuffmanLOW, 9, 0, 509), new JBIG2HuffmanTable(-16, 9, jbig2HuffmanLOW, 510), new JBIG2HuffmanTable(1670, 9, 32, 511), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableI = {new JBIG2HuffmanTable(0, 2, -2, 0), new JBIG2HuffmanTable(-1, 3, 1, 2), new JBIG2HuffmanTable(1, 3, 1, 3), new JBIG2HuffmanTable(7, 3, 5, 4), new JBIG2HuffmanTable(jbig2HuffmanLOW, 4, 1, 10), new JBIG2HuffmanTable(43, 4, 5, 11), new JBIG2HuffmanTable(75, 4, 6, 12), new JBIG2HuffmanTable(3, 5, 1, 26), new JBIG2HuffmanTable(139, 5, 7, 27), new JBIG2HuffmanTable(267, 5, 8, 28), new JBIG2HuffmanTable(5, 6, 1, 58), new JBIG2HuffmanTable(39, 6, 2, 59), new JBIG2HuffmanTable(523, 6, 8, 60), new JBIG2HuffmanTable(1291, 6, 11, 61), new JBIG2HuffmanTable(-5, 7, 1, 124), new JBIG2HuffmanTable(779, 7, 9, 125), new JBIG2HuffmanTable(-31, 8, 4, 252), new JBIG2HuffmanTable(-11, 8, 2, 253), new JBIG2HuffmanTable(-15, 9, 2, 508), new JBIG2HuffmanTable(-7, 9, 1, 509), new JBIG2HuffmanTable(-32, 9, jbig2HuffmanLOW, 510), new JBIG2HuffmanTable(3339, 9, 32, 511), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableJ = {new JBIG2HuffmanTable(-2, 2, 2, 0), new JBIG2HuffmanTable(6, 2, 6, 1), new JBIG2HuffmanTable(0, 2, -2, 2), new JBIG2HuffmanTable(jbig2HuffmanLOW, 5, 0, 24), new JBIG2HuffmanTable(2, 5, 0, 25), new JBIG2HuffmanTable(70, 5, 5, 26), new JBIG2HuffmanTable(3, 6, 0, 54), new JBIG2HuffmanTable(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY, 6, 5, 55), new JBIG2HuffmanTable(134, 6, 6, 56), new JBIG2HuffmanTable(198, 6, 7, 57), new JBIG2HuffmanTable(326, 6, 8, 58), new JBIG2HuffmanTable(582, 6, 9, 59), new JBIG2HuffmanTable(1094, 6, 10, 60), new JBIG2HuffmanTable(-21, 7, 4, 122), new JBIG2HuffmanTable(-4, 7, 0, 123), new JBIG2HuffmanTable(4, 7, 0, 124), new JBIG2HuffmanTable(2118, 7, 11, 125), new JBIG2HuffmanTable(-5, 8, 0, 252), new JBIG2HuffmanTable(5, 8, 0, 253), new JBIG2HuffmanTable(-22, 8, jbig2HuffmanLOW, 254), new JBIG2HuffmanTable(4166, 8, 32, MotionEventCompat.ACTION_MASK), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableK = {new JBIG2HuffmanTable(1, 1, 0, 0), new JBIG2HuffmanTable(2, 2, 1, 2), new JBIG2HuffmanTable(4, 4, 0, 12), new JBIG2HuffmanTable(5, 4, 1, 13), new JBIG2HuffmanTable(7, 5, 1, 28), new JBIG2HuffmanTable(9, 5, 2, 29), new JBIG2HuffmanTable(13, 6, 2, 60), new JBIG2HuffmanTable(17, 7, 2, 122), new JBIG2HuffmanTable(21, 7, 3, 123), new JBIG2HuffmanTable(29, 7, 4, 124), new JBIG2HuffmanTable(45, 7, 5, 125), new JBIG2HuffmanTable(77, 7, 6, TransportMediator.KEYCODE_MEDIA_PLAY), new JBIG2HuffmanTable(141, 7, 32, TransportMediator.KEYCODE_MEDIA_PAUSE), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableL = {new JBIG2HuffmanTable(1, 1, 0, 0), new JBIG2HuffmanTable(2, 2, 0, 2), new JBIG2HuffmanTable(3, 3, 1, 6), new JBIG2HuffmanTable(5, 5, 0, 28), new JBIG2HuffmanTable(6, 5, 1, 29), new JBIG2HuffmanTable(8, 6, 1, 60), new JBIG2HuffmanTable(10, 7, 0, 122), new JBIG2HuffmanTable(11, 7, 1, 123), new JBIG2HuffmanTable(13, 7, 2, 124), new JBIG2HuffmanTable(17, 7, 3, 125), new JBIG2HuffmanTable(25, 7, 4, TransportMediator.KEYCODE_MEDIA_PLAY), new JBIG2HuffmanTable(41, 8, 5, 254), new JBIG2HuffmanTable(73, 8, 32, MotionEventCompat.ACTION_MASK), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableM = {new JBIG2HuffmanTable(1, 1, 0, 0), new JBIG2HuffmanTable(2, 3, 0, 4), new JBIG2HuffmanTable(7, 3, 3, 5), new JBIG2HuffmanTable(3, 4, 0, 12), new JBIG2HuffmanTable(5, 4, 1, 13), new JBIG2HuffmanTable(4, 5, 0, 28), new JBIG2HuffmanTable(15, 6, 1, 58), new JBIG2HuffmanTable(17, 6, 2, 59), new JBIG2HuffmanTable(21, 6, 3, 60), new JBIG2HuffmanTable(29, 6, 4, 61), new JBIG2HuffmanTable(45, 6, 5, 62), new JBIG2HuffmanTable(77, 7, 6, TransportMediator.KEYCODE_MEDIA_PLAY), new JBIG2HuffmanTable(141, 7, 32, TransportMediator.KEYCODE_MEDIA_PAUSE), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableN = {new JBIG2HuffmanTable(0, 1, 0, 0), new JBIG2HuffmanTable(-2, 3, 0, 4), new JBIG2HuffmanTable(-1, 3, 0, 5), new JBIG2HuffmanTable(1, 3, 0, 6), new JBIG2HuffmanTable(2, 3, 0, 7), new JBIG2HuffmanTable(0, 0, -1, 0)};
    private static final JBIG2HuffmanTable[] huffTableO = {new JBIG2HuffmanTable(0, 1, 0, 0), new JBIG2HuffmanTable(-1, 3, 0, 4), new JBIG2HuffmanTable(1, 3, 0, 5), new JBIG2HuffmanTable(-2, 4, 0, 12), new JBIG2HuffmanTable(2, 4, 0, 13), new JBIG2HuffmanTable(-4, 5, 1, 28), new JBIG2HuffmanTable(3, 5, 1, 29), new JBIG2HuffmanTable(-8, 6, 2, 60), new JBIG2HuffmanTable(5, 6, 2, 61), new JBIG2HuffmanTable(-24, 7, 4, 124), new JBIG2HuffmanTable(9, 7, 4, 125), new JBIG2HuffmanTable(-25, 7, jbig2HuffmanLOW, TransportMediator.KEYCODE_MEDIA_PLAY), new JBIG2HuffmanTable(25, 7, 32, TransportMediator.KEYCODE_MEDIA_PAUSE), new JBIG2HuffmanTable(0, 0, -1, 0)};

    private static class JBIG2HuffmanTable {
        int prefix;
        int prefixLen;
        int rangeLen;
        int val;

        JBIG2HuffmanTable(int valA, int prefixLenA, int rangeLenA, int prefixA) {
            this.val = valA;
            this.prefixLen = prefixLenA;
            this.rangeLen = rangeLenA;
            this.prefix = prefixA;
        }
    }

    private static class JBIG2HuffmanDecoder {
        int buf;
        int bufLen;
        PDFStream str = null;

        JBIG2HuffmanDecoder() {
            reset();
        }

        void setStream(PDFStream strA) {
            this.str = strA;
        }

        void reset() {
            this.buf = 0;
            this.bufLen = 0;
        }

        int decodeInt(JBIG2HuffmanTable[] table) {
            int len = 0;
            int prefix = 0;
            for (int i = 0; table[i].rangeLen != -1; i++) {
                while (len < table[i].prefixLen) {
                    prefix = (prefix << 1) | readBit();
                    len++;
                }
                if (prefix == table[i].prefix) {
                    if (table[i].rangeLen == -2) {
                        return Integer.MAX_VALUE;
                    }
                    if (table[i].rangeLen == JBIG2Stream.jbig2HuffmanLOW) {
                        return table[i].val - readBits(32);
                    }
                    if (table[i].rangeLen > 0) {
                        return table[i].val + readBits(table[i].rangeLen);
                    }
                    return table[i].val;
                }
            }
            return Integer.MAX_VALUE;
        }

        int readBits(int n) {
            int mask = n == 32 ? -1 : (1 << n) - 1;
            if (this.bufLen >= n) {
                int x = (this.buf >> (this.bufLen - n)) & mask;
                this.bufLen -= n;
                return x;
            }
            int x2 = this.buf & ((1 << this.bufLen) - 1);
            int nLeft = n - this.bufLen;
            this.bufLen = 0;
            while (nLeft >= 8) {
                x2 = (x2 << 8) | (this.str.getChar() & MotionEventCompat.ACTION_MASK);
                nLeft -= 8;
            }
            if (nLeft > 0) {
                this.buf = this.str.getChar();
                this.bufLen = 8 - nLeft;
                return (x2 << nLeft) | ((this.buf >> this.bufLen) & ((1 << nLeft) - 1));
            }
            return x2;
        }

        int readBit() {
            if (this.bufLen == 0) {
                this.buf = this.str.getChar();
                this.bufLen = 8;
            }
            this.bufLen--;
            return (this.buf >> this.bufLen) & 1;
        }

        void buildTable(JBIG2HuffmanTable[] table, int len) {
            int i = 0;
            while (i < len) {
                int j = i;
                while (j < len && table[j].prefixLen == 0) {
                    j++;
                }
                if (j == len) {
                    break;
                }
                for (int k = j + 1; k < len; k++) {
                    if (table[k].prefixLen > 0 && table[k].prefixLen < table[j].prefixLen) {
                        j = k;
                    }
                }
                if (j != i) {
                    JBIG2HuffmanTable tab = table[j];
                    for (int k2 = j; k2 > i; k2--) {
                        table[k2] = table[k2 - 1];
                    }
                    table[i] = tab;
                }
                i++;
            }
            table[i] = table[len];
            int i2 = 0 + 1;
            int prefix = 0 + 1;
            table[0].prefix = 0;
            int prefix2 = prefix;
            int i3 = i2;
            while (table[i3].rangeLen != -1) {
                int prefix3 = prefix2 << (table[i3].prefixLen - table[i3 - 1].prefixLen);
                table[i3].prefix = prefix3;
                i3++;
                prefix2 = prefix3 + 1;
            }
        }
    }

    private static class JBIG2MMRDecoder {
        int buf;
        int bufLen;
        int nBytesRead;
        PDFStream str = null;

        JBIG2MMRDecoder() {
            reset();
        }

        void setStream(PDFStream strA) {
            this.str = strA;
        }

        void reset() {
            this.buf = 0;
            this.bufLen = 0;
            this.nBytesRead = 0;
        }

        int get2DCode() {
            short[] p;
            if (this.bufLen == 0) {
                this.buf = this.str.getChar() & MotionEventCompat.ACTION_MASK;
                this.bufLen = 8;
                this.nBytesRead++;
                p = CCITTFaxStream.twoDimTab1[(this.buf >> 1) & TransportMediator.KEYCODE_MEDIA_PAUSE];
            } else if (this.bufLen == 8) {
                p = CCITTFaxStream.twoDimTab1[(this.buf >> 1) & TransportMediator.KEYCODE_MEDIA_PAUSE];
            } else {
                p = CCITTFaxStream.twoDimTab1[(this.buf << (7 - this.bufLen)) & TransportMediator.KEYCODE_MEDIA_PAUSE];
                if (p[0] < 0 || p[0] > this.bufLen) {
                    this.buf = (this.buf << 8) | (this.str.getChar() & MotionEventCompat.ACTION_MASK);
                    this.bufLen += 8;
                    this.nBytesRead++;
                    p = CCITTFaxStream.twoDimTab1[(this.buf >> (this.bufLen - 7)) & TransportMediator.KEYCODE_MEDIA_PAUSE];
                }
            }
            if (p[0] < 0) {
                return 0;
            }
            this.bufLen -= p[0];
            return p[1];
        }

        int getWhiteCode() {
            int code;
            short[] p;
            int code2;
            if (this.bufLen == 0) {
                this.buf = this.str.getChar() & MotionEventCompat.ACTION_MASK;
                this.bufLen = 8;
                this.nBytesRead++;
            }
            while (true) {
                if (this.bufLen >= 11 && ((this.buf >> (this.bufLen - 7)) & TransportMediator.KEYCODE_MEDIA_PAUSE) == 0) {
                    if (this.bufLen <= 12) {
                        code2 = this.buf << (12 - this.bufLen);
                    } else {
                        code2 = this.buf >> (this.bufLen - 12);
                    }
                    p = CCITTFaxStream.whiteTab1[code2 & 31];
                } else {
                    if (this.bufLen <= 9) {
                        code = this.buf << (9 - this.bufLen);
                    } else {
                        code = this.buf >> (this.bufLen - 9);
                    }
                    p = CCITTFaxStream.whiteTab2[code & 511];
                }
                if (p[0] > 0 && p[0] <= this.bufLen) {
                    this.bufLen -= p[0];
                    return p[1];
                }
                if (this.bufLen < 12) {
                    this.buf = (this.buf << 8) | (this.str.getChar() & MotionEventCompat.ACTION_MASK);
                    this.bufLen += 8;
                    this.nBytesRead++;
                } else {
                    this.bufLen--;
                    return 1;
                }
            }
        }

        int getBlackCode() {
            int code;
            short[] p;
            int code2;
            int code3;
            if (this.bufLen == 0) {
                this.buf = this.str.getChar() & MotionEventCompat.ACTION_MASK;
                this.bufLen = 8;
                this.nBytesRead++;
            }
            while (true) {
                if (this.bufLen >= 10 && ((this.buf >> (this.bufLen - 6)) & 63) == 0) {
                    if (this.bufLen <= 13) {
                        code3 = this.buf << (13 - this.bufLen);
                    } else {
                        code3 = this.buf >> (this.bufLen - 13);
                    }
                    p = CCITTFaxStream.blackTab1[code3 & TransportMediator.KEYCODE_MEDIA_PAUSE];
                } else if (this.bufLen >= 7 && ((this.buf >> (this.bufLen - 4)) & 15) == 0 && ((this.buf >> (this.bufLen - 6)) & 3) != 0) {
                    if (this.bufLen <= 12) {
                        code2 = this.buf << (12 - this.bufLen);
                    } else {
                        code2 = this.buf >> (this.bufLen - 12);
                    }
                    p = CCITTFaxStream.blackTab2[(code2 & MotionEventCompat.ACTION_MASK) - 64];
                } else {
                    if (this.bufLen <= 6) {
                        code = this.buf << (6 - this.bufLen);
                    } else {
                        code = this.buf >> (this.bufLen - 6);
                    }
                    p = CCITTFaxStream.blackTab3[code & 63];
                }
                if (p[0] > 0 && p[0] <= this.bufLen) {
                    this.bufLen -= p[0];
                    return p[1];
                }
                if (this.bufLen < 13) {
                    this.buf = (this.buf << 8) | (this.str.getChar() & MotionEventCompat.ACTION_MASK);
                    this.bufLen += 8;
                    this.nBytesRead++;
                } else {
                    this.bufLen--;
                    return 1;
                }
            }
        }

        int get24Bits() {
            while (this.bufLen < 24) {
                this.buf = (this.buf << 8) | (this.str.getChar() & MotionEventCompat.ACTION_MASK);
                this.bufLen += 8;
                this.nBytesRead++;
            }
            return (this.buf >> (this.bufLen - 24)) & ViewCompat.MEASURED_SIZE_MASK;
        }

        void skipTo(int length) {
            while (this.nBytesRead < length) {
                this.str.getChar();
                this.nBytesRead++;
            }
        }
    }

    abstract class JBIG2Segment {
        private int segNum;

        abstract int getType();

        JBIG2Segment(int segNumA) {
            this.segNum = segNumA;
        }

        void setSegNum(int segNumA) {
            this.segNum = segNumA;
        }

        int getSegNum() {
            return this.segNum;
        }
    }

    private static class JBIG2BitmapPtr {

        /* JADX INFO: renamed from: p */
        int f105p;
        int shift;

        /* JADX INFO: renamed from: x */
        int f106x;

        JBIG2BitmapPtr() {
        }
    }

    class JBIG2Bitmap extends JBIG2Segment {
        byte[] data;
        int defPixel;

        /* JADX INFO: renamed from: h */
        int f103h;
        int line;
        Vector<JBIG2ReferencedBitmap> refBitmaps;
        short[] runs;
        XYRect usedArea;

        /* JADX INFO: renamed from: w */
        int f104w;

        JBIG2Bitmap(int segNumA, int wA, int hA, boolean bAllocData, int defPixelA) {
            super(segNumA);
            this.f104w = wA;
            this.f103h = hA;
            this.data = null;
            this.defPixel = defPixelA;
            this.line = (wA + 7) >> 3;
            if (this.f104w <= 0 || this.f103h <= 0 || this.line <= 0 || this.f103h >= 2147483646 / this.line) {
                this.data = null;
                return;
            }
            if (bAllocData) {
                allocData();
            }
            this.usedArea = new XYRect(0, 0, 0, 0);
        }

        JBIG2Bitmap(int segNumA, JBIG2Bitmap bitmap) {
            super(segNumA);
            this.f104w = bitmap.f104w;
            this.f103h = bitmap.f103h;
            this.line = bitmap.line;
            if (this.f104w <= 0 || this.f103h <= 0 || this.line <= 0 || this.f103h >= 2147483646 / this.line) {
                this.data = null;
                return;
            }
            if (bitmap.data != null) {
                this.data = new byte[(this.f103h * this.line) + 1];
                System.arraycopy(bitmap.data, 0, this.data, 0, this.f103h * this.line);
                this.data[this.f103h * this.line] = 0;
            } else if (bitmap.runs != null) {
                int numberRuns = bitmap.runs.length;
                this.runs = new short[numberRuns];
                System.arraycopy(bitmap.runs, 0, this.runs, 0, numberRuns);
            }
        }

        void allocData() {
            this.data = new byte[(this.f103h * this.line) + 1];
            this.data[this.f103h * this.line] = 0;
            if (this.defPixel != 0) {
                clearToOne();
            }
        }

        @Override // com.cerience.reader.pdf.JBIG2Stream.JBIG2Segment
        int getType() {
            return 0;
        }

        JBIG2Bitmap copy() {
            return JBIG2Stream.this.new JBIG2Bitmap(0, this);
        }

        int getWidth() {
            return this.f104w;
        }

        int getHeight() {
            return this.f103h;
        }

        int getPixel(int x, int y) {
            if (x < 0 || x >= this.f104w || y < 0 || y >= this.f103h) {
                return 0;
            }
            return (this.data[(this.line * y) + (x >> 3)] >> (7 - (x & 7))) & 1;
        }

        void setPixel(int x, int y) {
            byte[] bArr = this.data;
            int i = (this.line * y) + (x >> 3);
            bArr[i] = (byte) (bArr[i] | (1 << (7 - (x & 7))));
        }

        void clearPixel(int x, int y) {
            byte[] bArr = this.data;
            int i = (this.line * y) + (x >> 3);
            bArr[i] = (byte) (bArr[i] & (32639 >> (x & 7)));
        }

        byte[] getDataPtr() {
            return this.data;
        }

        int getDataSize() {
            return this.f103h * this.line;
        }

        JBIG2Bitmap getSlice(int x, int y, int wA, int hA) {
            JBIG2Bitmap slice = JBIG2Stream.this.new JBIG2Bitmap(0, wA, hA, true, 0);
            for (int yy = 0; yy < hA; yy++) {
                for (int xx = 0; xx < wA; xx++) {
                    if (getPixel(x + xx, y + yy) != 0) {
                        slice.setPixel(xx, yy);
                    }
                }
            }
            return slice;
        }

        void expand(int newH, int pixel) {
            if (newH > this.f103h && this.line > 0 && newH < 2147483646 / this.line) {
                byte[] tempData = new byte[(this.line * newH) + 1];
                System.arraycopy(this.data, 0, tempData, 0, this.data.length);
                this.data = tempData;
                if (pixel == 1) {
                    Arrays.fill(this.data, this.f103h * this.line, this.line * newH, (byte) -1);
                } else {
                    Arrays.fill(this.data, this.f103h * this.line, this.line * newH, (byte) 0);
                }
                this.f103h = newH;
                this.data[this.f103h * this.line] = 0;
            }
        }

        void clearToZero() {
            Arrays.fill(this.data, (byte) 0);
        }

        void clearToOne() {
            Arrays.fill(this.data, 0, this.f103h * this.line, (byte) -1);
        }

        void getPixelPtr(int x, int y, JBIG2BitmapPtr ptr) {
            if (y < 0 || y >= this.f103h || x >= this.f104w) {
                ptr.f105p = -1;
                return;
            }
            if (x < 0) {
                ptr.f105p = this.line * y;
                ptr.shift = 7;
                ptr.f106x = x;
            } else {
                ptr.f105p = (this.line * y) + (x >> 3);
                ptr.shift = 7 - (x & 7);
                ptr.f106x = x;
            }
        }

        int nextPixel(JBIG2BitmapPtr ptr) {
            if (ptr.f105p == -1) {
                return 0;
            }
            if (ptr.f106x < 0) {
                ptr.f106x++;
                return 0;
            }
            int pix = (this.data[ptr.f105p] >> ptr.shift) & 1;
            ptr.f106x++;
            if (ptr.f106x == this.f104w) {
                ptr.f105p = -1;
                return pix;
            }
            if (ptr.shift == 0) {
                ptr.f105p++;
                this.data[ptr.f105p] = this.data[ptr.f105p];
                ptr.shift = 7;
                return pix;
            }
            ptr.shift--;
            return pix;
        }

        void duplicateRow(int yDest, int ySrc) {
            System.arraycopy(this.data, this.line * ySrc, this.data, this.line * yDest, this.line);
        }

        void combineByRef(JBIG2Bitmap bitmap, int x, int y, int combOp) {
            if (this.refBitmaps == null) {
                this.refBitmaps = new Vector<>();
            }
            this.refBitmaps.addElement(JBIG2Stream.this.new JBIG2ReferencedBitmap(bitmap, x, y, combOp));
        }

        void combine(JBIG2Bitmap jBIG2Bitmap, int i, int i2, int i3, PDFObserver pDFObserver) {
            int i4;
            int i5;
            int i6;
            int i7;
            int i8;
            int i9;
            int i10;
            if (i2 < 0) {
                i4 = -i2;
            } else {
                i4 = 0;
            }
            if (jBIG2Bitmap.f103h + i2 > this.f103h) {
                i5 = this.f103h - i2;
            } else {
                i5 = jBIG2Bitmap.f103h;
            }
            if (i4 < i5) {
                if (i >= 0) {
                    i6 = i & (-8);
                } else {
                    i6 = 0;
                }
                int i11 = i + jBIG2Bitmap.f104w;
                if (i11 > this.f104w) {
                    i11 = this.f104w;
                }
                if (i6 < i11) {
                    boolean z = i % 8 == 0 && i >= 0;
                    boolean z2 = false;
                    if (i >= this.usedArea.f166x + this.usedArea.width || i2 >= this.usedArea.f167y + this.usedArea.height || jBIG2Bitmap.f104w + i <= this.usedArea.f166x || jBIG2Bitmap.f103h + i2 <= this.usedArea.f167y) {
                        z2 = true;
                    }
                    boolean z3 = z && z2 && JBIG2Stream.this.pageDefPixel == 0 && (i3 == 0 || i3 == 2 || i3 == 4);
                    boolean z4 = z && i3 == 0;
                    if (this.usedArea.width > 0) {
                        this.usedArea.union(i, i2, jBIG2Bitmap.f104w, jBIG2Bitmap.f103h);
                    } else {
                        this.usedArea.set(i, i2, jBIG2Bitmap.f104w, jBIG2Bitmap.f103h);
                    }
                    if (jBIG2Bitmap.refBitmaps != null) {
                        for (int i12 = 0; i12 < jBIG2Bitmap.refBitmaps.size(); i12++) {
                            JBIG2ReferencedBitmap jBIG2ReferencedBitmapElementAt = jBIG2Bitmap.refBitmaps.elementAt(i12);
                            int i13 = i + jBIG2ReferencedBitmapElementAt.f107x;
                            int iRasterizeRunLine = 0;
                            int i14 = (this.line * (i2 + jBIG2ReferencedBitmapElementAt.f108y)) + (i13 / 8);
                            int i15 = i13 % 8;
                            JBIG2Bitmap jBIG2Bitmap2 = jBIG2ReferencedBitmapElementAt.bitmap;
                            for (int i16 = 0; i16 < jBIG2Bitmap2.f103h; i16++) {
                                iRasterizeRunLine += JBIG2Stream.this.rasterizeRunLine(jBIG2Bitmap2.runs, iRasterizeRunLine, jBIG2Bitmap2.f104w, this.data, i14, i15);
                                i14 += this.line;
                            }
                        }
                        jBIG2Bitmap.refBitmaps = null;
                        return;
                    }
                    if (jBIG2Bitmap.runs != null) {
                        int iRasterizeRunLine2 = 0;
                        int i17 = (this.line * i2) + (i / 8);
                        int i18 = i % 8;
                        for (int i19 = 0; i19 < jBIG2Bitmap.f103h; i19++) {
                            iRasterizeRunLine2 += JBIG2Stream.this.rasterizeRunLine(jBIG2Bitmap.runs, iRasterizeRunLine2, jBIG2Bitmap.f104w, this.data, i17, i18);
                            i17 += this.line;
                        }
                        jBIG2Bitmap.runs = null;
                        return;
                    }
                    if (this.data == null) {
                        allocData();
                    }
                    int i20 = i & 7;
                    int i21 = 8 - i20;
                    int i22 = MotionEventCompat.ACTION_MASK >>> (i11 & 7);
                    int i23 = MotionEventCompat.ACTION_MASK << ((i11 & 7) == 0 ? 0 : 8 - (i11 & 7));
                    int i24 = (MotionEventCompat.ACTION_MASK >>> i20) & i23;
                    boolean z5 = i6 == ((i11 + (-1)) & (-8));
                    int i25 = 0;
                    for (int i26 = i4; i26 < i5; i26++) {
                        i25++;
                        if (i25 > 50) {
                            if (pDFObserver == null || !pDFObserver.pdfCancelled()) {
                                i25 = 0;
                            } else {
                                return;
                            }
                        }
                        if (z5) {
                            if (i >= 0) {
                                int i27 = ((i2 + i26) * this.line) + (i >> 3);
                                int i28 = i26 * jBIG2Bitmap.line;
                                int i29 = this.data[i27];
                                int i30 = jBIG2Bitmap.data[i28] & UnsignedBytes.MAX_VALUE;
                                switch (i3) {
                                    case 0:
                                        i29 |= (i30 >>> i20) & i23;
                                        break;
                                    case 1:
                                        i29 &= ((65280 | i30) >>> i20) | i22;
                                        break;
                                    case 2:
                                        i29 ^= (i30 >>> i20) & i23;
                                        break;
                                    case 3:
                                        i29 ^= ((i30 ^ MotionEventCompat.ACTION_MASK) >>> i20) & i23;
                                        break;
                                    case 4:
                                        i29 = (((i24 ^ (-1)) & i29) == true ? 1 : 0) | ((i30 >>> i20) & i24);
                                        break;
                                }
                                this.data[i27] = (byte) i29;
                            } else {
                                int i31 = (i2 + i26) * this.line;
                                int i32 = (jBIG2Bitmap.line * i26) + ((-i) >> 3);
                                int i33 = this.data[i31];
                                int i34 = jBIG2Bitmap.data[i32] & UnsignedBytes.MAX_VALUE;
                                switch (i3) {
                                    case 0:
                                        i33 |= i34 & i23;
                                        break;
                                    case 1:
                                        i33 &= i34 | i22;
                                        break;
                                    case 2:
                                        i33 ^= i34 & i23;
                                        break;
                                    case 3:
                                        i33 ^= (i34 ^ MotionEventCompat.ACTION_MASK) & i23;
                                        break;
                                    case 4:
                                        i33 = (i34 & i23) | (i33 & i22);
                                        break;
                                }
                                this.data[i31] = (byte) i33;
                            }
                        } else if (z3) {
                            System.arraycopy(jBIG2Bitmap.data, i26 * jBIG2Bitmap.line, this.data, ((i2 + i26) * this.line) + (i >> 3), ((i11 - i6) + 7) / 8);
                        } else if (z4) {
                            int i35 = ((i2 + i26) * this.line) + (i >> 3);
                            int i36 = i26 * jBIG2Bitmap.line;
                            byte[] bArr = jBIG2Bitmap.data;
                            int i37 = (i11 - i6) / 64;
                            int i38 = i35;
                            int i39 = i36;
                            for (int i40 = i37; i40 > 0; i40--) {
                                byte[] bArr2 = this.data;
                                int i41 = i38 + 1;
                                int i42 = i39 + 1;
                                bArr2[i38] = (byte) (bArr2[i38] | bArr[i39]);
                                byte[] bArr3 = this.data;
                                int i43 = i41 + 1;
                                int i44 = i42 + 1;
                                bArr3[i41] = (byte) (bArr3[i41] | bArr[i42]);
                                byte[] bArr4 = this.data;
                                int i45 = i43 + 1;
                                int i46 = i44 + 1;
                                bArr4[i43] = (byte) (bArr4[i43] | bArr[i44]);
                                byte[] bArr5 = this.data;
                                int i47 = i45 + 1;
                                int i48 = i46 + 1;
                                bArr5[i45] = (byte) (bArr5[i45] | bArr[i46]);
                                byte[] bArr6 = this.data;
                                int i49 = i47 + 1;
                                int i50 = i48 + 1;
                                bArr6[i47] = (byte) (bArr6[i47] | bArr[i48]);
                                byte[] bArr7 = this.data;
                                int i51 = i49 + 1;
                                int i52 = i50 + 1;
                                bArr7[i49] = (byte) (bArr7[i49] | bArr[i50]);
                                byte[] bArr8 = this.data;
                                int i53 = i51 + 1;
                                int i54 = i52 + 1;
                                bArr8[i51] = (byte) (bArr8[i51] | bArr[i52]);
                                byte[] bArr9 = this.data;
                                i38 = i53 + 1;
                                i39 = i54 + 1;
                                bArr9[i53] = (byte) (bArr9[i53] | bArr[i54]);
                            }
                            int i55 = i6 + (i37 * 64);
                            while (i55 < i11) {
                                byte[] bArr10 = this.data;
                                bArr10[i38] = (byte) (bArr10[i38] | bArr[i39]);
                                i55 += 8;
                                i38++;
                                i39++;
                            }
                        } else {
                            if (i >= 0) {
                                int i56 = ((i2 + i26) * this.line) + (i >> 3);
                                int i57 = i26 * jBIG2Bitmap.line;
                                i8 = jBIG2Bitmap.data[i57] & UnsignedBytes.MAX_VALUE;
                                i9 = i57 + 1;
                                int i58 = this.data[i56];
                                switch (i3) {
                                    case 0:
                                        i58 |= i8 >>> i20;
                                        break;
                                    case 1:
                                        i58 &= (65280 | i8) >>> i20;
                                        break;
                                    case 2:
                                        i58 ^= i8 >>> i20;
                                        break;
                                    case 3:
                                        i58 ^= (i8 ^ MotionEventCompat.ACTION_MASK) >>> i20;
                                        break;
                                    case 4:
                                        i58 = (((MotionEventCompat.ACTION_MASK << i21) & i58) == true ? 1 : 0) | (i8 >>> i20);
                                        break;
                                }
                                this.data[i56] = (byte) i58;
                                i7 = i56 + 1;
                                i10 = i6 + 8;
                            } else {
                                i7 = (i2 + i26) * this.line;
                                int i59 = (jBIG2Bitmap.line * i26) + ((-i) >> 3);
                                i8 = jBIG2Bitmap.data[i59] & UnsignedBytes.MAX_VALUE;
                                i9 = i59 + 1;
                                i10 = i6;
                            }
                            while (i10 < i11 - 8) {
                                int i60 = this.data[i7];
                                int i61 = i8;
                                i8 = jBIG2Bitmap.data[i9] & UnsignedBytes.MAX_VALUE;
                                i9++;
                                int i62 = (((i61 << 8) | i8) >>> i20) & MotionEventCompat.ACTION_MASK;
                                switch (i3) {
                                    case 0:
                                        i60 |= i62;
                                        break;
                                    case 1:
                                        i60 &= i62;
                                        break;
                                    case 2:
                                        i60 ^= i62;
                                        break;
                                    case 3:
                                        i60 ^= i62 ^ MotionEventCompat.ACTION_MASK;
                                        break;
                                    case 4:
                                        i60 = i62;
                                        break;
                                }
                                this.data[i7] = (byte) i60;
                                i7++;
                                i10 += 8;
                            }
                            int i63 = this.data[i7];
                            int i64 = jBIG2Bitmap.data[i9] & UnsignedBytes.MAX_VALUE;
                            int i65 = i9 + 1;
                            int i66 = (((i8 << 8) | i64) >>> i20) & MotionEventCompat.ACTION_MASK;
                            switch (i3) {
                                case 0:
                                    i63 |= i66 & i23;
                                    break;
                                case 1:
                                    i63 &= i66 | i22;
                                    break;
                                case 2:
                                    i63 ^= i66 & i23;
                                    break;
                                case 3:
                                    i63 ^= (i66 ^ MotionEventCompat.ACTION_MASK) & i23;
                                    break;
                                case 4:
                                    i63 = (i66 & i23) | (i63 & i22);
                                    break;
                            }
                            this.data[i7] = (byte) i63;
                        }
                    }
                }
            }
        }
    }

    class JBIG2SymbolDict extends JBIG2Segment {
        JBIG2Bitmap[] bitmaps;
        JArithmeticDecoderStats genericRegionStats;
        JArithmeticDecoderStats refinementRegionStats;
        int size;

        JBIG2SymbolDict(int segNumA, int sizeA) {
            super(segNumA);
            this.size = sizeA;
            this.bitmaps = new JBIG2Bitmap[this.size];
            this.genericRegionStats = null;
            this.refinementRegionStats = null;
        }

        @Override // com.cerience.reader.pdf.JBIG2Stream.JBIG2Segment
        int getType() {
            return 1;
        }

        int getSize() {
            return this.size;
        }

        void setBitmap(int idx, JBIG2Bitmap bitmap) {
            this.bitmaps[idx] = bitmap;
        }

        JBIG2Bitmap getBitmap(int idx) {
            return this.bitmaps[idx];
        }

        void setGenericRegionStats(JArithmeticDecoderStats stats) {
            this.genericRegionStats = stats;
        }

        void setRefinementRegionStats(JArithmeticDecoderStats stats) {
            this.refinementRegionStats = stats;
        }

        JArithmeticDecoderStats getGenericRegionStats() {
            return this.genericRegionStats;
        }

        JArithmeticDecoderStats getRefinementRegionStats() {
            return this.refinementRegionStats;
        }
    }

    class JBIG2PatternDict extends JBIG2Segment {
        JBIG2Bitmap[] bitmaps;
        int size;

        JBIG2PatternDict(int segNumA, int sizeA) {
            super(segNumA);
            this.size = sizeA;
            this.bitmaps = new JBIG2Bitmap[this.size];
        }

        @Override // com.cerience.reader.pdf.JBIG2Stream.JBIG2Segment
        int getType() {
            return 2;
        }

        int getSize() {
            return this.size;
        }

        void setBitmap(int idx, JBIG2Bitmap bitmap) {
            this.bitmaps[idx] = bitmap;
        }

        JBIG2Bitmap getBitmap(int idx) {
            return this.bitmaps[idx];
        }
    }

    class JBIG2CodeTable extends JBIG2Segment {
        JBIG2HuffmanTable[] table;

        JBIG2CodeTable(int segNumA, JBIG2HuffmanTable[] tableA) {
            super(segNumA);
            this.table = tableA;
        }

        @Override // com.cerience.reader.pdf.JBIG2Stream.JBIG2Segment
        int getType() {
            return 3;
        }

        JBIG2HuffmanTable[] getHuffTable() {
            return this.table;
        }
    }

    class JBIG2ReferencedBitmap {
        JBIG2Bitmap bitmap;
        int combOp;

        /* JADX INFO: renamed from: x */
        int f107x;

        /* JADX INFO: renamed from: y */
        int f108y;

        JBIG2ReferencedBitmap(JBIG2Bitmap bitmapA, int xA, int yA, int combOpA) {
            this.bitmap = bitmapA;
            this.f107x = xA;
            this.f108y = yA;
            this.combOp = combOpA;
        }
    }

    JBIG2Stream(PDFStream strA, Object globalsA) {
        super(strA);
        this.pageBitmap = null;
        this.globalsStream = globalsA;
        this.globalSegments = null;
        this.segments = null;
        this.curStr = null;
        this.pageData = null;
        this.dataEnd = 0;
        this.dataPtr = 0;
        this.runBuffer = null;
        this.runBufferSize = 0;
        this.runLineZero = null;
        this.runLineOne = null;
        this.runLineTwo = null;
        this.runLineSize = 0;
        this.bRasterized = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        reset(null);
    }

    void reset(PDFObserver pdfObserver) {
        this.arithDecoder = new JArithmeticDecoder();
        this.genericRegionStats = new JArithmeticDecoderStats(2);
        this.refinementRegionStats = new JArithmeticDecoderStats(2);
        this.iadhStats = new JArithmeticDecoderStats(512);
        this.iadwStats = new JArithmeticDecoderStats(512);
        this.iaexStats = new JArithmeticDecoderStats(512);
        this.iaaiStats = new JArithmeticDecoderStats(512);
        this.iadtStats = new JArithmeticDecoderStats(512);
        this.iaitStats = new JArithmeticDecoderStats(512);
        this.iafsStats = new JArithmeticDecoderStats(512);
        this.iadsStats = new JArithmeticDecoderStats(512);
        this.iardxStats = new JArithmeticDecoderStats(512);
        this.iardyStats = new JArithmeticDecoderStats(512);
        this.iardwStats = new JArithmeticDecoderStats(512);
        this.iardhStats = new JArithmeticDecoderStats(512);
        this.iariStats = new JArithmeticDecoderStats(512);
        this.iaidStats = new JArithmeticDecoderStats(2);
        this.huffDecoder = new JBIG2HuffmanDecoder();
        this.mmrDecoder = new JBIG2MMRDecoder();
        this.runBufferSize = 10000;
        this.runBuffer = new short[this.runBufferSize];
        this.runLineSize = GamesClient.STATUS_ACHIEVEMENT_UNLOCK_FAILURE;
        this.runLineZero = new short[this.runLineSize];
        this.runLineOne = new short[this.runLineSize];
        this.runLineTwo = new short[this.runLineSize];
        this.globalSegments = new Vector<>();
        if (this.globalsStream instanceof PDFStream) {
            this.segments = this.globalSegments;
            this.curStr = (PDFStream) this.globalsStream;
            this.curStr.reset();
            this.arithDecoder.setStream(this.curStr);
            this.huffDecoder.setStream(this.curStr);
            this.mmrDecoder.setStream(this.curStr);
            readSegments(pdfObserver);
            this.curStr.close();
        }
        if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
            this.segments = new Vector<>();
            this.curStr = this.str;
            this.curStr.reset();
            this.arithDecoder.setStream(this.curStr);
            this.huffDecoder.setStream(this.curStr);
            this.mmrDecoder.setStream(this.curStr);
            readSegments(pdfObserver);
            if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
                if (this.pageBitmap != null) {
                    this.pageData = this.pageBitmap.getDataPtr();
                    this.dataPtr = 0;
                    this.dataEnd = this.pageBitmap.getDataSize();
                } else {
                    this.pageData = null;
                    this.dataPtr = 0;
                    this.dataEnd = -1;
                }
            }
        }
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public void close() {
        super.close();
        this.arithDecoder = null;
        this.genericRegionStats = null;
        this.refinementRegionStats = null;
        this.iadhStats = null;
        this.iadwStats = null;
        this.iaexStats = null;
        this.iaaiStats = null;
        this.iadtStats = null;
        this.iaitStats = null;
        this.iafsStats = null;
        this.iadsStats = null;
        this.iardxStats = null;
        this.iardyStats = null;
        this.iardwStats = null;
        this.iardhStats = null;
        this.iariStats = null;
        this.iaidStats = null;
        this.huffDecoder = null;
        this.mmrDecoder = null;
        this.pageBitmap = null;
        this.segments = null;
        this.globalSegments = null;
        this.pageData = null;
        this.dataEnd = 0;
        this.dataPtr = 0;
        this.runBuffer = null;
        this.runLineZero = null;
        this.runLineOne = null;
        this.runLineTwo = null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (!this.bRasterized) {
            rasterizeBitmapToBinary(this.pageBitmap, this.defCombOp, 0, 0, 0, null, 0, 0);
            this.bRasterized = true;
        }
        if (this.pageData == null || this.dataPtr >= this.dataEnd) {
            return -1;
        }
        byte[] bArr = this.pageData;
        int i = this.dataPtr;
        this.dataPtr = i + 1;
        return (bArr[i] ^ UnsignedBytes.MAX_VALUE) & MotionEventCompat.ACTION_MASK;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (!this.bRasterized) {
            rasterizeBitmapToBinary(this.pageBitmap, this.defCombOp, 0, 0, 0, null, 0, 0);
            this.bRasterized = true;
        }
        if (this.pageData == null || this.dataPtr >= this.dataEnd) {
            return -1;
        }
        return (this.pageData[this.dataPtr] ^ UnsignedBytes.MAX_VALUE) & MotionEventCompat.ACTION_MASK;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) {
        if (!this.bRasterized) {
            rasterizeBitmapToBinary(this.pageBitmap, this.defCombOp, 0, 0, 0, null, 0, 0);
            this.bRasterized = true;
        }
        if (this.pageData == null || this.dataPtr + len > this.dataEnd) {
            return -1;
        }
        System.arraycopy(this.pageData, this.dataPtr, b, off, len);
        this.dataPtr += len;
        return len;
    }

    public int readImage(byte[] outImageData, int offsetA, int widthA, int heightA, int scaleFactor, PDFObserver pdfObserver, int startPercent, int stopPercent) {
        int curProgress = 0;
        int offset = offsetA;
        int widthBytes = (widthA + 7) / 8;
        int outImageWidth = ((scaleFactor - 1) + widthA) / scaleFactor;
        int outImageHeight = ((scaleFactor - 1) + heightA) / scaleFactor;
        int length = outImageWidth * outImageHeight;
        reset(pdfObserver);
        if (widthA / 8 != this.pageW / 8 || heightA != this.pageH) {
            return -1;
        }
        if (this.pageBitmap.refBitmaps == null || this.defCombOp != 0) {
            if (this.pageBitmap.data == null) {
                this.pageBitmap.data = new byte[widthBytes * heightA];
            }
            this.pageData = this.pageBitmap.getDataPtr();
            byte[] lineBuf = new byte[widthBytes];
            for (int i = 0; i < heightA; i++) {
                read(lineBuf, 0, widthBytes);
                EncImageObj.downsampleBinaryLineToGray(lineBuf, 0, widthA, outImageData, offset, scaleFactor, true);
                if (i % scaleFactor == scaleFactor - 1) {
                    offset += outImageWidth;
                }
                if (i % 8 == 0) {
                    curProgress = EncImageObj.updateProgress(pdfObserver, i, heightA, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        break;
                    }
                }
            }
        } else {
            rasterizeBitmapToGray(this.pageBitmap, 0, 0, outImageData, offsetA, widthA, heightA, scaleFactor, pdfObserver, startPercent, stopPercent);
        }
        close();
        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
            length = -1;
        }
        return length;
    }

    void rasterizeBitmapToGray(JBIG2Bitmap bitmap, int xOffset, int yOffset, byte[] outImageData, int offsetA, int widthA, int heightA, int scaleFactor, PDFObserver pdfObserver, int startPercent, int stopPercent) {
        if (bitmap.refBitmaps != null) {
            for (int j = 0; j < bitmap.refBitmaps.size(); j++) {
                JBIG2ReferencedBitmap refBitmap = bitmap.refBitmaps.elementAt(j);
                rasterizeBitmapToGray(refBitmap.bitmap, xOffset + refBitmap.f107x, yOffset + refBitmap.f108y, outImageData, offsetA, widthA, heightA, scaleFactor, pdfObserver, startPercent, stopPercent);
            }
        }
        if (bitmap.runs != null) {
            int outImageWidth = ((scaleFactor - 1) + widthA) / scaleFactor;
            int runPtr = 0;
            for (int i = 0; i < bitmap.f103h; i++) {
                int yy = yOffset + i;
                if (yy >= 0 && yy < heightA) {
                    int outPtr = ((yy / scaleFactor) * outImageWidth) + offsetA;
                    runPtr += rasterizeRunLineToGray(bitmap.runs, runPtr, bitmap.f104w, outImageData, outPtr, xOffset, outImageWidth, scaleFactor);
                }
                if (i % 8 == 0 && pdfObserver != null && pdfObserver.pdfCancelled()) {
                    break;
                }
            }
        }
        if (bitmap.data != null) {
            int outImageWidth2 = ((scaleFactor - 1) + widthA) / scaleFactor;
            int inPtr = 0;
            int xx = xOffset / scaleFactor;
            for (int i2 = 0; i2 < bitmap.f103h; i2++) {
                int yy2 = yOffset + i2;
                if (yy2 >= 0 && yy2 < heightA) {
                    int outPtr2 = ((yy2 / scaleFactor) * outImageWidth2) + xx + offsetA;
                    EncImageObj.downsampleBinaryLineToGray(bitmap.data, inPtr, bitmap.f104w, outImageData, outPtr2, scaleFactor, true);
                }
                inPtr += bitmap.line;
                if (i2 % 8 == 0 && pdfObserver != null && pdfObserver.pdfCancelled()) {
                    return;
                }
            }
        }
    }

    void rasterizeBitmapToBinary(JBIG2Bitmap bitmap, int combOpA, int xOffset, int yOffset, int offsetA, PDFObserver pdfObserver, int startPercent, int stopPercent) {
        if (bitmap.refBitmaps != null) {
            for (int j = 0; j < bitmap.refBitmaps.size(); j++) {
                JBIG2ReferencedBitmap refBitmap = bitmap.refBitmaps.elementAt(j);
                rasterizeBitmapToBinary(refBitmap.bitmap, refBitmap.combOp, xOffset + refBitmap.f107x, yOffset + refBitmap.f108y, offsetA, pdfObserver, startPercent, stopPercent);
            }
        }
        if (bitmap.runs != null) {
            int outImageWidth = (this.pageBitmap.f104w + 7) / 8;
            int bitmapPtr = (yOffset * outImageWidth) + (xOffset / 8) + offsetA;
            int pixOffset = xOffset % 8;
            int runPtr = 0;
            for (int i = 0; i < bitmap.f103h; i++) {
                runPtr += rasterizeRunLine(bitmap.runs, runPtr, bitmap.f104w, this.pageBitmap.data, bitmapPtr, pixOffset);
                bitmapPtr += outImageWidth;
            }
        }
        if (bitmap != this.pageBitmap && bitmap.data != null) {
            this.pageBitmap.combine(bitmap, xOffset, yOffset, combOpA, pdfObserver);
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0000 A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:104:0x0072 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:107:0x0072 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:109:0x0072 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:23:0x006c  */
    /* JADX WARN: Code duplicated, block: B:28:0x0076  */
    /* JADX WARN: Code duplicated, block: B:30:0x007f  */
    /* JADX WARN: Code duplicated, block: B:32:0x0088  */
    /* JADX WARN: Code duplicated, block: B:33:0x008b  */
    /* JADX WARN: Code duplicated, block: B:36:0x0091  */
    /* JADX WARN: Code duplicated, block: B:42:0x00a7  */
    /* JADX WARN: Code duplicated, block: B:44:0x00b2 A[LOOP:2: B:24:0x006e->B:44:0x00b2, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:45:0x00b5  */
    /* JADX WARN: Code duplicated, block: B:47:0x00b9  */
    /* JADX WARN: Code duplicated, block: B:50:0x00bf  */
    /* JADX WARN: Code duplicated, block: B:52:0x00ca A[LOOP:4: B:48:0x00bb->B:52:0x00ca, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:53:0x00cd  */
    /* JADX WARN: Code duplicated, block: B:56:0x00d3  */
    /* JADX WARN: Code duplicated, block: B:58:0x00de A[LOOP:5: B:54:0x00cf->B:58:0x00de, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:59:0x00e1  */
    /* JADX WARN: Code duplicated, block: B:62:0x00ec  */
    /* JADX WARN: Code duplicated, block: B:65:0x00f8  */
    /* JADX WARN: Code duplicated, block: B:66:0x0106  */
    /* JADX WARN: Code duplicated, block: B:67:0x0115  */
    /* JADX WARN: Code duplicated, block: B:68:0x0124  */
    /* JADX WARN: Code duplicated, block: B:69:0x012d  */
    /* JADX WARN: Code duplicated, block: B:70:0x013c  */
    /* JADX WARN: Code duplicated, block: B:71:0x014b  */
    /* JADX WARN: Code duplicated, block: B:72:0x015a  */
    /* JADX WARN: Code duplicated, block: B:73:0x0167  */
    /* JADX WARN: Code duplicated, block: B:74:0x0174  */
    /* JADX WARN: Code duplicated, block: B:75:0x0181  */
    /* JADX WARN: Code duplicated, block: B:76:0x0190  */
    /* JADX WARN: Code duplicated, block: B:77:0x019f  */
    /* JADX WARN: Code duplicated, block: B:78:0x01ae  */
    /* JADX WARN: Code duplicated, block: B:79:0x01b5  */
    /* JADX WARN: Code duplicated, block: B:80:0x01bc  */
    /* JADX WARN: Code duplicated, block: B:81:0x01c3  */
    /* JADX WARN: Code duplicated, block: B:82:0x01ca  */
    /* JADX WARN: Code duplicated, block: B:83:0x01d1  */
    /* JADX WARN: Code duplicated, block: B:85:0x01dc A[LOOP:3: B:34:0x008d->B:85:0x01dc, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:92:0x0009 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:93:0x0009 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:94:0x0094 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:95:0x0009 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:96:0x0009 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:97:0x0009 A[SYNTHETIC] */
    void readSegments(PDFObserver pdfObserver) {
        int[] refSegs;
        int i;
        int uLong;
        int i2;
        int uWord;
        int segLength;
        int i3;
        int i4;
        int uByte;
        while (true) {
            int segNum = readULong();
            if (segNum != Integer.MAX_VALUE) {
                int segFlags = readUByte();
                if (segFlags != Integer.MAX_VALUE) {
                    int segType = segFlags & 63;
                    int refFlags = readUByte();
                    if (refFlags != Integer.MAX_VALUE) {
                        int nRefSegs = refFlags >> 5;
                        if (nRefSegs == 7) {
                            int c1 = this.curStr.getChar();
                            if (c1 != -1) {
                                int c2 = this.curStr.getChar();
                                if (c2 != -1) {
                                    int c3 = this.curStr.getChar();
                                    if (c3 != -1) {
                                        nRefSegs = ((refFlags << 24) | (c1 << 16) | (c2 << 8) | c3) & 536870911;
                                        for (int i5 = 0; i5 < ((nRefSegs + 9) >> 3); i5++) {
                                            this.curStr.getChar();
                                        }
                                        refSegs = new int[nRefSegs];
                                        if (segNum <= 256) {
                                            for (i4 = 0; i4 < nRefSegs; i4++) {
                                                uByte = readUByte();
                                                refSegs[i4] = uByte;
                                                if (uByte != Integer.MAX_VALUE) {
                                                }
                                            }
                                        } else if (segNum <= 65536) {
                                            for (i2 = 0; i2 < nRefSegs; i2++) {
                                                uWord = readUWord();
                                                refSegs[i2] = uWord;
                                                if (uWord != Integer.MAX_VALUE) {
                                                }
                                            }
                                        } else {
                                            for (i = 0; i < nRefSegs; i++) {
                                                uLong = readULong();
                                                refSegs[i] = uLong;
                                                if (uLong != Integer.MAX_VALUE) {
                                                }
                                            }
                                        }
                                        if ((segFlags & 64) != 0) {
                                            if (readULong() != Integer.MAX_VALUE) {
                                                segLength = readULong();
                                                if (segLength != Integer.MAX_VALUE) {
                                                    switch (segType) {
                                                        case 0:
                                                            if (!readSymbolDictSeg(segNum, segLength, refSegs, nRefSegs, pdfObserver)) {
                                                                if (pdfObserver != null) {
                                                                }
                                                            }
                                                            break;
                                                        case 4:
                                                            readTextRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 6:
                                                            readTextRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 7:
                                                            readTextRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 16:
                                                            readPatternDictSeg(segNum, segLength, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case PdfAnnot.SOUND /* 20 */:
                                                            readHalftoneRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 22:
                                                            readHalftoneRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 23:
                                                            readHalftoneRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 36:
                                                            readGenericRegionSeg(segNum, false, false, segLength, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 38:
                                                            readGenericRegionSeg(segNum, true, false, segLength, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 39:
                                                            readGenericRegionSeg(segNum, true, true, segLength, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 40:
                                                            readGenericRefinementRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 42:
                                                            readGenericRefinementRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case PdfTextMarkupAnnot.CROSSOUT_OFFSET_PERCENT /* 43 */:
                                                            readGenericRefinementRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                            readPageInfoSeg(segLength);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 50:
                                                            readEndOfStripeSeg(segLength);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 52:
                                                            readProfilesSeg(segLength);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 53:
                                                            readCodeTableSeg(segNum, segLength);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        case 62:
                                                            readExtensionSeg(segLength);
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                        default:
                                                            for (i3 = 0; i3 < segLength; i3++) {
                                                                if (this.curStr.getChar() != -1) {
                                                                }
                                                                break;
                                                            }
                                                            if (pdfObserver != null) {
                                                            }
                                                            break;
                                                    }
                                                }
                                            }
                                        } else if (readUByte() == Integer.MAX_VALUE) {
                                            segLength = readULong();
                                            if (segLength != Integer.MAX_VALUE) {
                                                switch (segType) {
                                                    case 0:
                                                        if (!readSymbolDictSeg(segNum, segLength, refSegs, nRefSegs, pdfObserver)) {
                                                            if (pdfObserver != null) {
                                                            }
                                                        }
                                                        break;
                                                    case 4:
                                                        readTextRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 6:
                                                        readTextRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 7:
                                                        readTextRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 16:
                                                        readPatternDictSeg(segNum, segLength, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case PdfAnnot.SOUND /* 20 */:
                                                        readHalftoneRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 22:
                                                        readHalftoneRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 23:
                                                        readHalftoneRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 36:
                                                        readGenericRegionSeg(segNum, false, false, segLength, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 38:
                                                        readGenericRegionSeg(segNum, true, false, segLength, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 39:
                                                        readGenericRegionSeg(segNum, true, true, segLength, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 40:
                                                        readGenericRefinementRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 42:
                                                        readGenericRefinementRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case PdfTextMarkupAnnot.CROSSOUT_OFFSET_PERCENT /* 43 */:
                                                        readGenericRefinementRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                        readPageInfoSeg(segLength);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 50:
                                                        readEndOfStripeSeg(segLength);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 52:
                                                        readProfilesSeg(segLength);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 53:
                                                        readCodeTableSeg(segNum, segLength);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    case 62:
                                                        readExtensionSeg(segLength);
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                    default:
                                                        while (i3 < segLength) {
                                                            if (this.curStr.getChar() != -1) {
                                                            }
                                                            break;
                                                        }
                                                        if (pdfObserver != null) {
                                                        }
                                                        break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            refSegs = new int[nRefSegs];
                            if (segNum <= 256) {
                                while (i4 < nRefSegs) {
                                    uByte = readUByte();
                                    refSegs[i4] = uByte;
                                    if (uByte != Integer.MAX_VALUE) {
                                    }
                                }
                            } else if (segNum <= 65536) {
                                while (i2 < nRefSegs) {
                                    uWord = readUWord();
                                    refSegs[i2] = uWord;
                                    if (uWord != Integer.MAX_VALUE) {
                                    }
                                }
                            } else {
                                while (i < nRefSegs) {
                                    uLong = readULong();
                                    refSegs[i] = uLong;
                                    if (uLong != Integer.MAX_VALUE) {
                                    }
                                }
                            }
                            if ((segFlags & 64) != 0) {
                                if (readULong() != Integer.MAX_VALUE) {
                                    segLength = readULong();
                                    if (segLength != Integer.MAX_VALUE) {
                                        switch (segType) {
                                            case 0:
                                                if (!readSymbolDictSeg(segNum, segLength, refSegs, nRefSegs, pdfObserver)) {
                                                    if (pdfObserver != null || !pdfObserver.pdfCancelled()) {
                                                    }
                                                }
                                                break;
                                            case 4:
                                                readTextRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 6:
                                                readTextRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 7:
                                                readTextRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 16:
                                                readPatternDictSeg(segNum, segLength, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case PdfAnnot.SOUND /* 20 */:
                                                readHalftoneRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 22:
                                                readHalftoneRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 23:
                                                readHalftoneRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 36:
                                                readGenericRegionSeg(segNum, false, false, segLength, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 38:
                                                readGenericRegionSeg(segNum, true, false, segLength, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 39:
                                                readGenericRegionSeg(segNum, true, true, segLength, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 40:
                                                readGenericRefinementRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 42:
                                                readGenericRefinementRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case PdfTextMarkupAnnot.CROSSOUT_OFFSET_PERCENT /* 43 */:
                                                readGenericRefinementRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                readPageInfoSeg(segLength);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 50:
                                                readEndOfStripeSeg(segLength);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 52:
                                                readProfilesSeg(segLength);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 53:
                                                readCodeTableSeg(segNum, segLength);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            case 62:
                                                readExtensionSeg(segLength);
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                            default:
                                                while (i3 < segLength) {
                                                    if (this.curStr.getChar() != -1) {
                                                    }
                                                    break;
                                                }
                                                if (pdfObserver != null) {
                                                }
                                                break;
                                        }
                                    }
                                }
                            } else if (readUByte() == Integer.MAX_VALUE) {
                                segLength = readULong();
                                if (segLength != Integer.MAX_VALUE) {
                                    switch (segType) {
                                        case 0:
                                            if (!readSymbolDictSeg(segNum, segLength, refSegs, nRefSegs, pdfObserver)) {
                                                if (pdfObserver != null) {
                                                }
                                            }
                                            break;
                                        case 4:
                                            readTextRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 6:
                                            readTextRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 7:
                                            readTextRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 16:
                                            readPatternDictSeg(segNum, segLength, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case PdfAnnot.SOUND /* 20 */:
                                            readHalftoneRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 22:
                                            readHalftoneRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 23:
                                            readHalftoneRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 36:
                                            readGenericRegionSeg(segNum, false, false, segLength, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 38:
                                            readGenericRegionSeg(segNum, true, false, segLength, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 39:
                                            readGenericRegionSeg(segNum, true, true, segLength, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 40:
                                            readGenericRefinementRegionSeg(segNum, false, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 42:
                                            readGenericRefinementRegionSeg(segNum, true, false, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case PdfTextMarkupAnnot.CROSSOUT_OFFSET_PERCENT /* 43 */:
                                            readGenericRefinementRegionSeg(segNum, true, true, segLength, refSegs, nRefSegs, pdfObserver);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                            readPageInfoSeg(segLength);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 50:
                                            readEndOfStripeSeg(segLength);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 52:
                                            readProfilesSeg(segLength);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 53:
                                            readCodeTableSeg(segNum, segLength);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        case 62:
                                            readExtensionSeg(segLength);
                                            if (pdfObserver != null) {
                                            }
                                            break;
                                        default:
                                            while (i3 < segLength) {
                                                if (this.curStr.getChar() != -1) {
                                                }
                                                break;
                                            }
                                            if (pdfObserver != null) {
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
    }

    /* JADX WARN: Code duplicated, block: B:147:0x0364 A[PHI: r47
      0x0364: PHI (r47v1 'dw' int) = (r47v0 'dw' int), (r47v2 'dw' int) binds: [B:146:0x0362, B:133:0x030a] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:160:0x0385 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:161:0x0387  */
    /* JADX WARN: Code duplicated, block: B:165:0x039d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:166:0x039f  */
    /* JADX WARN: Code duplicated, block: B:168:0x03e3  */
    /* JADX WARN: Code duplicated, block: B:171:0x03f8  */
    /* JADX WARN: Code duplicated, block: B:172:0x041f  */
    /* JADX WARN: Code duplicated, block: B:174:0x0423  */
    /* JADX WARN: Code duplicated, block: B:176:0x045c  */
    /* JADX WARN: Code duplicated, block: B:177:0x045e  */
    /* JADX WARN: Code duplicated, block: B:179:0x0472  */
    /* JADX WARN: Code duplicated, block: B:180:0x0496  */
    /* JADX WARN: Code duplicated, block: B:224:0x030c A[EDGE_INSN: B:224:0x030c->B:134:0x030c BREAK  A[LOOP:6: B:131:0x02f9->B:181:0x04b8], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:225:0x030c A[EDGE_INSN: B:225:0x030c->B:134:0x030c BREAK  A[LOOP:6: B:131:0x02f9->B:181:0x04b8], SYNTHETIC] */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x00a5, code lost:
    
        if (r8 == Integer.MAX_VALUE) goto L25;
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x00c0, code lost:
    
        if (r8 == Integer.MAX_VALUE) goto L30;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00f7, code lost:
    
        if (r8 == Integer.MAX_VALUE) goto L41;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    boolean readSymbolDictSeg(int r82, int r83, int[] r84, int r85, com.cerience.reader.render.PDFObserver r86) {
        /*
            Method dump skipped, instruction units count: 1360
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.cerience.reader.pdf.JBIG2Stream.readSymbolDictSeg(int, int, int[], int, com.cerience.reader.render.PDFObserver):boolean");
    }

    void readTextRegionSeg(int segNum, boolean imm, boolean lossless, int length, int[] refSegs, int nRefSegs, PDFObserver pdfObserver) {
        int h;
        int x;
        JBIG2HuffmanTable[] symCodeTab;
        int i;
        int i2;
        JBIG2HuffmanTable[] runLengthTab = new JBIG2HuffmanTable[36];
        int[] atx = new int[2];
        int[] aty = new int[2];
        for (int j = 0; j < 36; j++) {
            runLengthTab[j] = new JBIG2HuffmanTable(0, 0, 0, 0);
        }
        int w = readULong();
        if (w != Integer.MAX_VALUE && (h = readULong()) != Integer.MAX_VALUE && (x = readULong()) != Integer.MAX_VALUE) {
            int y = readULong();
            if (y != Integer.MAX_VALUE) {
                int segInfoFlags = readUByte();
                if (segInfoFlags != Integer.MAX_VALUE) {
                    int extCombOp = segInfoFlags & 7;
                    int flags = readUWord();
                    if (flags != Integer.MAX_VALUE) {
                        int huff = flags & 1;
                        int refine = (flags >> 1) & 1;
                        int logStrips = (flags >> 2) & 3;
                        int refCorner = (flags >> 4) & 3;
                        int transposed = (flags >> 6) & 1;
                        int combOp = (flags >> 7) & 3;
                        int defPixel = (flags >> 9) & 1;
                        int sOffset = (flags >> 10) & 31;
                        if ((sOffset & 16) != 0) {
                            sOffset |= -16;
                        }
                        int templ = (flags >> 15) & 1;
                        int huffDT = 0;
                        int huffDS = 0;
                        int huffFS = 0;
                        int huffRSize = 0;
                        int huffRDY = 0;
                        int huffRDX = 0;
                        int huffRDH = 0;
                        int huffRDW = 0;
                        if (huff != 0) {
                            int huffFlags = readUWord();
                            if (huffFlags != Integer.MAX_VALUE) {
                                huffFS = huffFlags & 3;
                                huffDS = (huffFlags >> 2) & 3;
                                huffDT = (huffFlags >> 4) & 3;
                                huffRDW = (huffFlags >> 6) & 3;
                                huffRDH = (huffFlags >> 8) & 3;
                                huffRDX = (huffFlags >> 10) & 3;
                                huffRDY = (huffFlags >> 12) & 3;
                                huffRSize = (huffFlags >> 14) & 1;
                            } else {
                                return;
                            }
                        }
                        if (refine != 0 && templ == 0) {
                            int i3 = readByte();
                            atx[0] = i3;
                            if (i3 == Integer.MAX_VALUE) {
                                return;
                            }
                            int i4 = readByte();
                            aty[0] = i4;
                            if (i4 != Integer.MAX_VALUE) {
                                int i5 = readByte();
                                atx[1] = i5;
                                if (i5 == Integer.MAX_VALUE) {
                                    return;
                                }
                                int i6 = readByte();
                                aty[1] = i6;
                                if (i6 == Integer.MAX_VALUE) {
                                    return;
                                }
                            } else {
                                return;
                            }
                        }
                        int numInstances = readULong();
                        if (numInstances != Integer.MAX_VALUE) {
                            Vector<JBIG2Segment> codeTables = new Vector<>(50);
                            int numSyms = 0;
                            for (int i7 = 0; i7 < nRefSegs; i7++) {
                                JBIG2Segment seg = findSegment(refSegs[i7]);
                                if (seg != null) {
                                    if (seg.getType() == 1) {
                                        numSyms += ((JBIG2SymbolDict) seg).getSize();
                                    } else if (seg.getType() == 3) {
                                        codeTables.addElement(seg);
                                    }
                                }
                            }
                            int symCodeLen = 0;
                            for (int i8 = 1; i8 < numSyms; i8 <<= 1) {
                                symCodeLen++;
                            }
                            JBIG2Bitmap[] syms = new JBIG2Bitmap[numSyms];
                            int kk = 0;
                            for (int i9 = 0; i9 < nRefSegs; i9++) {
                                JBIG2Segment seg2 = findSegment(refSegs[i9]);
                                if (seg2 != null && seg2.getType() == 1) {
                                    JBIG2SymbolDict symbolDict = (JBIG2SymbolDict) seg2;
                                    int k = 0;
                                    while (k < symbolDict.getSize()) {
                                        syms[kk] = symbolDict.getBitmap(k);
                                        k++;
                                        kk++;
                                    }
                                }
                            }
                            JBIG2HuffmanTable[] huffDTTable = null;
                            JBIG2HuffmanTable[] huffDSTable = null;
                            JBIG2HuffmanTable[] huffFSTable = null;
                            JBIG2HuffmanTable[] huffRDHTable = null;
                            JBIG2HuffmanTable[] huffRDWTable = null;
                            JBIG2HuffmanTable[] huffRSizeTable = null;
                            JBIG2HuffmanTable[] huffRDYTable = null;
                            JBIG2HuffmanTable[] huffRDXTable = null;
                            if (huff != 0) {
                                if (huffFS == 0) {
                                    huffFSTable = huffTableF;
                                    i2 = 0;
                                } else if (huffFS == 1) {
                                    huffFSTable = huffTableG;
                                    i2 = 0;
                                } else {
                                    i2 = 0 + 1;
                                    huffFSTable = ((JBIG2CodeTable) codeTables.elementAt(0)).getHuffTable();
                                }
                                if (huffDS == 0) {
                                    huffDSTable = huffTableH;
                                } else if (huffDS == 1) {
                                    huffDSTable = huffTableI;
                                } else if (huffDS == 2) {
                                    huffDSTable = huffTableJ;
                                } else {
                                    huffDSTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffDT == 0) {
                                    huffDTTable = huffTableK;
                                } else if (huffDT == 1) {
                                    huffDTTable = huffTableL;
                                } else if (huffDT == 2) {
                                    huffDTTable = huffTableM;
                                } else {
                                    huffDTTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffRDW == 0) {
                                    huffRDWTable = huffTableN;
                                } else if (huffRDW == 1) {
                                    huffRDWTable = huffTableO;
                                } else {
                                    huffRDWTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffRDH == 0) {
                                    huffRDHTable = huffTableN;
                                } else if (huffRDH == 1) {
                                    huffRDHTable = huffTableO;
                                } else {
                                    huffRDHTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffRDX == 0) {
                                    huffRDXTable = huffTableN;
                                } else if (huffRDX == 1) {
                                    huffRDXTable = huffTableO;
                                } else {
                                    huffRDXTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffRDY == 0) {
                                    huffRDYTable = huffTableN;
                                } else if (huffRDY == 1) {
                                    huffRDYTable = huffTableO;
                                } else {
                                    huffRDYTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                    i2++;
                                }
                                if (huffRSize == 0) {
                                    huffRSizeTable = huffTableA;
                                } else {
                                    int i10 = i2 + 1;
                                    huffRSizeTable = ((JBIG2CodeTable) codeTables.elementAt(i2)).getHuffTable();
                                }
                            }
                            if (huff != 0) {
                                this.huffDecoder.reset();
                                for (int i11 = 0; i11 < 32; i11++) {
                                    runLengthTab[i11].val = i11;
                                    runLengthTab[i11].prefixLen = this.huffDecoder.readBits(4);
                                    runLengthTab[i11].rangeLen = 0;
                                }
                                runLengthTab[32].val = 259;
                                runLengthTab[32].prefixLen = this.huffDecoder.readBits(4);
                                runLengthTab[32].rangeLen = 2;
                                runLengthTab[33].val = 515;
                                runLengthTab[33].prefixLen = this.huffDecoder.readBits(4);
                                runLengthTab[33].rangeLen = 3;
                                runLengthTab[34].val = 523;
                                runLengthTab[34].prefixLen = this.huffDecoder.readBits(4);
                                runLengthTab[34].rangeLen = 7;
                                runLengthTab[35].prefixLen = 0;
                                runLengthTab[35].rangeLen = -1;
                                this.huffDecoder.buildTable(runLengthTab, 35);
                                symCodeTab = new JBIG2HuffmanTable[numSyms + 1];
                                for (int i12 = 0; i12 < numSyms; i12++) {
                                    symCodeTab[i12] = new JBIG2HuffmanTable(0, 0, 0, 0);
                                    symCodeTab[i12].val = i12;
                                    symCodeTab[i12].rangeLen = 0;
                                }
                                symCodeTab[numSyms] = new JBIG2HuffmanTable(0, 0, 0, 0);
                                int i13 = 0;
                                while (i13 < numSyms) {
                                    int j2 = this.huffDecoder.decodeInt(runLengthTab);
                                    if (j2 > 512) {
                                        int j3 = j2 - 512;
                                        while (j3 != 0 && i13 < numSyms) {
                                            symCodeTab[i13].prefixLen = 0;
                                            j3--;
                                            i13++;
                                        }
                                    } else {
                                        if (j2 > 256) {
                                            int j4 = j2 - 256;
                                            i = i13;
                                            while (true) {
                                                if (j4 != 0) {
                                                    if (i >= numSyms) {
                                                        i13 = i;
                                                        break;
                                                    } else {
                                                        symCodeTab[i].prefixLen = symCodeTab[i - 1].prefixLen;
                                                        i++;
                                                        j4--;
                                                    }
                                                }
                                            }
                                        } else {
                                            i = i13 + 1;
                                            symCodeTab[i13].prefixLen = j2;
                                        }
                                        i13 = i;
                                        break;
                                    }
                                }
                                symCodeTab[numSyms].prefixLen = 0;
                                symCodeTab[numSyms].rangeLen = -1;
                                this.huffDecoder.buildTable(symCodeTab, numSyms);
                                this.huffDecoder.reset();
                            } else {
                                symCodeTab = null;
                                resetIntStats(symCodeLen);
                                this.arithDecoder.start();
                            }
                            if (refine != 0) {
                                resetRefinementStats(templ, null);
                            }
                            JBIG2Bitmap bitmap = readTextRegion(huff != 0, refine != 0, w, h, numInstances, logStrips, numSyms, symCodeTab, symCodeLen, syms, defPixel, combOp, transposed, refCorner, sOffset, huffFSTable, huffDSTable, huffDTTable, huffRDWTable, huffRDHTable, huffRDXTable, huffRDYTable, huffRSizeTable, templ, atx, aty, pdfObserver);
                            if (imm) {
                                if (this.pageH == -1 && y + h > this.curPageH) {
                                    this.pageBitmap.expand(y + h, this.pageDefPixel);
                                }
                                this.pageBitmap.combineByRef(bitmap, x, y, extCombOp);
                                return;
                            }
                            bitmap.setSegNum(segNum);
                            this.segments.addElement(bitmap);
                        }
                    }
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:46:0x0123 A[PHI: r18
      0x0123: PHI (r18v3 'ds' int) = (r18v2 'ds' int), (r18v4 'ds' int) binds: [B:75:0x0251, B:45:0x0121] A[DONT_GENERATE, DONT_INLINE]] */
    JBIG2Bitmap readTextRegion(boolean huff, boolean refine, int w, int h, int numInstances, int logStrips, int numSyms, JBIG2HuffmanTable[] symCodeTab, int symCodeLen, JBIG2Bitmap[] syms, int defPixel, int combOp, int transposed, int refCorner, int sOffset, JBIG2HuffmanTable[] huffFSTable, JBIG2HuffmanTable[] huffDSTable, JBIG2HuffmanTable[] huffDTTable, JBIG2HuffmanTable[] huffRDWTable, JBIG2HuffmanTable[] huffRDHTable, JBIG2HuffmanTable[] huffRDXTable, JBIG2HuffmanTable[] huffRDYTable, JBIG2HuffmanTable[] huffRSizeTable, int templ, int[] atx, int[] aty, PDFObserver pdfObserver) {
        int t;
        int dt;
        int ds;
        int dt2;
        int symID;
        int ds2;
        int ri;
        JBIG2Bitmap symbolBitmap;
        int rdw;
        int rdh;
        int rdx;
        int rdy;
        int strips = 1 << logStrips;
        JBIG2Bitmap bitmap = new JBIG2Bitmap(0, w, h, false, defPixel);
        if (huff) {
            t = this.huffDecoder.decodeInt(huffDTTable);
        } else {
            t = this.arithDecoder.decodeInt(this.iadtStats);
        }
        int t2 = t * (-strips);
        int inst = 0;
        int sFirst = 0;
        while (inst < numInstances) {
            if (huff) {
                dt = this.huffDecoder.decodeInt(huffDTTable);
            } else {
                dt = this.arithDecoder.decodeInt(this.iadtStats);
            }
            t2 += dt * strips;
            if (huff) {
                ds = this.huffDecoder.decodeInt(huffFSTable);
            } else {
                ds = this.arithDecoder.decodeInt(this.iafsStats);
            }
            sFirst += ds;
            int s = sFirst;
            while (true) {
                if (strips == 1) {
                    dt2 = 0;
                } else if (huff) {
                    dt2 = this.huffDecoder.readBits(logStrips);
                } else {
                    dt2 = this.arithDecoder.decodeInt(this.iaitStats);
                }
                int tt = t2 + dt2;
                if (huff) {
                    if (symCodeTab != null) {
                        int j = this.huffDecoder.decodeInt(symCodeTab);
                        symID = j;
                    } else {
                        symID = this.huffDecoder.readBits(symCodeLen);
                    }
                } else {
                    symID = this.arithDecoder.decodeIAID(symCodeLen, this.iaidStats);
                }
                if (symID < numSyms) {
                    if (refine) {
                        if (huff) {
                            ri = this.huffDecoder.readBit();
                        } else {
                            ri = this.arithDecoder.decodeInt(this.iariStats);
                        }
                    } else {
                        ri = 0;
                    }
                    if (ri != 0) {
                        if (huff) {
                            rdw = this.huffDecoder.decodeInt(huffRDWTable);
                            rdh = this.huffDecoder.decodeInt(huffRDHTable);
                            rdx = this.huffDecoder.decodeInt(huffRDXTable);
                            rdy = this.huffDecoder.decodeInt(huffRDYTable);
                            this.huffDecoder.decodeInt(huffRSizeTable);
                            this.huffDecoder.reset();
                            this.arithDecoder.start();
                        } else {
                            rdw = this.arithDecoder.decodeInt(this.iardwStats);
                            rdh = this.arithDecoder.decodeInt(this.iardhStats);
                            rdx = this.arithDecoder.decodeInt(this.iardxStats);
                            rdy = this.arithDecoder.decodeInt(this.iardyStats);
                        }
                        int refDX = ((rdw >= 0 ? rdw : rdw - 1) / 2) + rdx;
                        int refDY = ((rdh >= 0 ? rdh : rdh - 1) / 2) + rdy;
                        symbolBitmap = readGenericRefinementRegion(rdw + syms[symID].getWidth(), rdh + syms[symID].getHeight(), templ, false, syms[symID], refDX, refDY, atx, aty);
                    } else {
                        symbolBitmap = syms[symID];
                    }
                    int bw = symbolBitmap.getWidth() - 1;
                    int bh = symbolBitmap.getHeight() - 1;
                    if (transposed != 0) {
                        switch (refCorner) {
                            case 0:
                                bitmap.combineByRef(symbolBitmap, tt, s, combOp);
                                break;
                            case 1:
                                bitmap.combineByRef(symbolBitmap, tt, s, combOp);
                                break;
                            case 2:
                                bitmap.combineByRef(symbolBitmap, tt - bw, s, combOp);
                                break;
                            case 3:
                                bitmap.combineByRef(symbolBitmap, tt - bw, s, combOp);
                                break;
                        }
                        s += bh;
                    } else {
                        switch (refCorner) {
                            case 0:
                                bitmap.combineByRef(symbolBitmap, s, tt - bh, combOp);
                                break;
                            case 1:
                                bitmap.combineByRef(symbolBitmap, s, tt, combOp);
                                break;
                            case 2:
                                bitmap.combineByRef(symbolBitmap, s, tt - bh, combOp);
                                break;
                            case 3:
                                bitmap.combineByRef(symbolBitmap, s, tt, combOp);
                                break;
                        }
                        s += bw;
                    }
                }
                inst++;
                if (huff) {
                    ds2 = this.huffDecoder.decodeInt(huffDSTable);
                    if (ds2 == Integer.MAX_VALUE) {
                        break;
                    }
                    s += sOffset + ds2;
                    if (pdfObserver == null && pdfObserver.pdfCancelled()) {
                        break;
                    }
                } else {
                    ds2 = this.arithDecoder.decodeInt(this.iadsStats);
                    if (ds2 == Integer.MAX_VALUE) {
                        break;
                    }
                    s += sOffset + ds2;
                    if (pdfObserver == null) {
                    }
                }
            }
        }
        return bitmap;
    }

    void readPatternDictSeg(int segNum, int length, PDFObserver pdfObserver) {
        int patternH;
        int[] atx = new int[4];
        int[] aty = new int[4];
        int flags = readUByte();
        if (flags != Integer.MAX_VALUE) {
            int patternW = readUByte();
            if (patternW == Integer.MAX_VALUE || (patternH = readUByte()) == Integer.MAX_VALUE) {
                return;
            }
            int grayMax = readULong();
            if (grayMax != Integer.MAX_VALUE) {
                int templ = (flags >> 1) & 3;
                int mmr = flags & 1;
                if (mmr == 0) {
                    resetGenericStats(templ, null);
                    this.arithDecoder.start();
                }
                atx[0] = -patternW;
                aty[0] = 0;
                atx[1] = jbig2HuffmanLOW;
                aty[1] = -1;
                atx[2] = 2;
                aty[2] = -2;
                atx[3] = -2;
                aty[3] = -2;
                JBIG2Bitmap bitmap = readGenericBitmap(mmr != 0, (grayMax + 1) * patternW, patternH, templ, false, false, null, atx, aty, length - 7, pdfObserver);
                JBIG2PatternDict patternDict = new JBIG2PatternDict(segNum, grayMax + 1);
                int x = 0;
                for (int i = 0; i <= grayMax; i++) {
                    patternDict.setBitmap(i, bitmap.getSlice(x, 0, patternW, patternH));
                    x += patternW;
                }
                this.segments.addElement(patternDict);
            }
        }
    }

    void readHalftoneRegionSeg(int segNum, boolean imm, boolean lossless, int length, int[] refSegs, int nRefSegs, PDFObserver pdfObserver) {
        int h;
        int gridH;
        int[] atx = new int[4];
        int[] aty = new int[4];
        int w = readULong();
        if (w == Integer.MAX_VALUE || (h = readULong()) == Integer.MAX_VALUE) {
            return;
        }
        int x = readULong();
        if (x != Integer.MAX_VALUE) {
            int y = readULong();
            if (y != Integer.MAX_VALUE) {
                int segInfoFlags = readUByte();
                if (segInfoFlags != Integer.MAX_VALUE) {
                    int extCombOp = segInfoFlags & 7;
                    int flags = readUByte();
                    if (flags != Integer.MAX_VALUE) {
                        boolean mmr = (flags & 1) != 0;
                        int templ = (flags >> 1) & 3;
                        boolean enableSkip = ((flags >> 3) & 1) != 0;
                        int combOp = (flags >> 4) & 7;
                        int gridW = readULong();
                        if (gridW == Integer.MAX_VALUE || (gridH = readULong()) == Integer.MAX_VALUE) {
                            return;
                        }
                        int gridX = readLong();
                        if (gridX != Integer.MAX_VALUE) {
                            int gridY = readLong();
                            if (gridY != Integer.MAX_VALUE) {
                                int stepX = readUWord();
                                if (stepX != Integer.MAX_VALUE) {
                                    int stepY = readUWord();
                                    if (stepY != Integer.MAX_VALUE && w != 0 && h != 0 && w < Integer.MAX_VALUE / h && gridH != 0 && gridW < Integer.MAX_VALUE / gridH && nRefSegs == 1) {
                                        JBIG2Segment seg = findSegment(refSegs[0]);
                                        if (seg.getType() == 2) {
                                            JBIG2PatternDict patternDict = (JBIG2PatternDict) seg;
                                            int bpp = 0;
                                            for (int i = 1; i < patternDict.getSize(); i <<= 1) {
                                                bpp++;
                                            }
                                            int patW = patternDict.getBitmap(0).getWidth();
                                            int patH = patternDict.getBitmap(0).getHeight();
                                            if (!mmr) {
                                                resetGenericStats(templ, null);
                                                this.arithDecoder.start();
                                            }
                                            JBIG2Bitmap bitmap = new JBIG2Bitmap(segNum, w, h, true, (flags & 128) != 0 ? 1 : 0);
                                            JBIG2Bitmap skipBitmap = null;
                                            if (enableSkip) {
                                                skipBitmap = new JBIG2Bitmap(0, gridW, gridH, true, 0);
                                                for (int m = 0; m < gridH; m++) {
                                                    for (int n = 0; n < gridW; n++) {
                                                        int xx = (m * stepY) + gridX + (n * stepX);
                                                        int yy = ((m * stepX) + gridY) - (n * stepY);
                                                        if (((xx + patW) >> 8) <= 0 || (xx >> 8) >= w || ((yy + patH) >> 8) <= 0 || (yy >> 8) >= h) {
                                                            skipBitmap.setPixel(n, m);
                                                        }
                                                    }
                                                }
                                            }
                                            int[] grayImg = new int[gridW * gridH];
                                            atx[0] = templ <= 1 ? 3 : 2;
                                            aty[0] = -1;
                                            atx[1] = jbig2HuffmanLOW;
                                            aty[1] = -1;
                                            atx[2] = 2;
                                            aty[2] = -2;
                                            atx[3] = -2;
                                            aty[3] = -2;
                                            for (int j = bpp - 1; j >= 0; j--) {
                                                JBIG2Bitmap grayBitmap = readGenericBitmap(mmr, gridW, gridH, templ, false, enableSkip, skipBitmap, atx, aty, -1, pdfObserver);
                                                int i2 = 0;
                                                for (int m2 = 0; m2 < gridH; m2++) {
                                                    for (int n2 = 0; n2 < gridW; n2++) {
                                                        int bit = grayBitmap.getPixel(n2, m2) ^ (grayImg[i2] & 1);
                                                        grayImg[i2] = (grayImg[i2] << 1) | bit;
                                                        i2++;
                                                    }
                                                }
                                            }
                                            int i3 = 0;
                                            for (int m3 = 0; m3 < gridH; m3++) {
                                                int xx2 = gridX + (m3 * stepY);
                                                int yy2 = gridY + (m3 * stepX);
                                                for (int n3 = 0; n3 < gridW; n3++) {
                                                    if (!enableSkip || skipBitmap.getPixel(n3, m3) == 0) {
                                                        JBIG2Bitmap patternBitmap = patternDict.getBitmap(grayImg[i3]);
                                                        bitmap.combine(patternBitmap, xx2 >> 8, yy2 >> 8, combOp, pdfObserver);
                                                    }
                                                    xx2 += stepX;
                                                    yy2 -= stepY;
                                                    i3++;
                                                }
                                            }
                                            if (imm) {
                                                if (this.pageH == -1 && y + h > this.curPageH) {
                                                    this.pageBitmap.expand(y + h, this.pageDefPixel);
                                                }
                                                this.pageBitmap.combine(bitmap, x, y, extCombOp, pdfObserver);
                                                return;
                                            }
                                            this.segments.addElement(bitmap);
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

    void readGenericRegionSeg(int segNum, boolean imm, boolean lossless, int length, PDFObserver pdfObserver) {
        int h;
        int x;
        JBIG2Bitmap bitmap;
        int[] atx = new int[4];
        int[] aty = new int[4];
        int w = readULong();
        if (w == Integer.MAX_VALUE || (h = readULong()) == Integer.MAX_VALUE || (x = readULong()) == Integer.MAX_VALUE) {
            return;
        }
        int y = readULong();
        if (y != Integer.MAX_VALUE) {
            int segInfoFlags = readUByte();
            if (segInfoFlags != Integer.MAX_VALUE) {
                int extCombOp = segInfoFlags & 7;
                int flags = readUByte();
                if (flags != Integer.MAX_VALUE) {
                    int mmr = flags & 1;
                    int templ = (flags >> 1) & 3;
                    int tpgdOn = (flags >> 3) & 1;
                    if (mmr == 0) {
                        if (templ == 0) {
                            int i = readByte();
                            atx[0] = i;
                            if (i == Integer.MAX_VALUE) {
                                return;
                            }
                            int i2 = readByte();
                            aty[0] = i2;
                            if (i2 == Integer.MAX_VALUE) {
                                return;
                            }
                            int i3 = readByte();
                            atx[1] = i3;
                            if (i3 != Integer.MAX_VALUE) {
                                int i4 = readByte();
                                aty[1] = i4;
                                if (i4 == Integer.MAX_VALUE) {
                                    return;
                                }
                                int i5 = readByte();
                                atx[2] = i5;
                                if (i5 == Integer.MAX_VALUE) {
                                    return;
                                }
                                int i6 = readByte();
                                aty[2] = i6;
                                if (i6 != Integer.MAX_VALUE) {
                                    int i7 = readByte();
                                    atx[3] = i7;
                                    if (i7 == Integer.MAX_VALUE) {
                                        return;
                                    }
                                    int i8 = readByte();
                                    aty[3] = i8;
                                    if (i8 == Integer.MAX_VALUE) {
                                        return;
                                    }
                                } else {
                                    return;
                                }
                            } else {
                                return;
                            }
                        } else {
                            int i9 = readByte();
                            atx[0] = i9;
                            if (i9 == Integer.MAX_VALUE) {
                                return;
                            }
                            int i10 = readByte();
                            aty[0] = i10;
                            if (i10 == Integer.MAX_VALUE) {
                                return;
                            }
                        }
                    }
                    if (mmr == 0) {
                        resetGenericStats(templ, null);
                        this.arithDecoder.start();
                    }
                    if (isFastDecode(mmr != 0, templ, tpgdOn != 0, false, atx, aty)) {
                        bitmap = new JBIG2Bitmap(0, w, h, false, 0);
                        readGenericBitmapFast(bitmap, templ, pdfObserver);
                    } else {
                        bitmap = readGenericBitmap(mmr != 0, w, h, templ, tpgdOn != 0, false, null, atx, aty, mmr != 0 ? 0 : length - 18, pdfObserver);
                    }
                    if (imm) {
                        if (this.pageH == -1 && y + h > this.curPageH) {
                            this.pageBitmap.expand(y + h, this.pageDefPixel);
                        }
                        this.pageBitmap.combineByRef(bitmap, x, y, extCombOp);
                        return;
                    }
                    bitmap.setSegNum(segNum);
                    this.segments.addElement(bitmap);
                }
            }
        }
    }

    boolean isFastDecode(boolean mmr, int templ, boolean tpgdOn, boolean useSkip, int[] atx, int[] aty) {
        if (mmr || tpgdOn || useSkip) {
            return false;
        }
        switch (templ) {
            case 0:
                if (atx[0] != 3 || atx[1] != jbig2HuffmanLOW || atx[2] != 2 || atx[3] != -2 || aty[0] != -1 || aty[1] != -1 || aty[2] != -2 || aty[3] != -2) {
                    return false;
                }
                return true;
            case 1:
            default:
                return false;
            case 2:
                if (atx[0] != 2 || aty[0] != -1) {
                    return false;
                }
                return true;
        }
    }

    void readGenericBitmapFast(JBIG2Bitmap bitmap, int template, PDFObserver pdfObserver) {
        int w = bitmap.f104w;
        int h = bitmap.f103h;
        if (w + 2 > this.runLineSize) {
            this.runLineSize = w + 2;
            this.runLineZero = new short[this.runLineSize];
            this.runLineOne = new short[this.runLineSize];
            this.runLineTwo = new short[this.runLineSize];
        }
        this.runLineTwo[0] = (short) (w + 8);
        this.runLineOne[0] = (short) (w + 8);
        int bitmapPtr = 0;
        int bytesPerLine = (w + 7) / 8;
        int progressCount = 0;
        int totalNumberRuns = 0;
        for (int y = 0; y < h; y++) {
            progressCount++;
            if (progressCount > 50) {
                if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                    break;
                } else {
                    progressCount = 0;
                }
            }
            int numberRuns = this.arithDecoder.decodeFastRuns(this.runLineZero, this.runLineOne, this.runLineTwo, template, w, this.genericRegionStats);
            if (totalNumberRuns + numberRuns > this.runBufferSize) {
                this.runBufferSize += 50000;
                short[] tempRunBuffer = new short[this.runBufferSize];
                System.arraycopy(this.runBuffer, 0, tempRunBuffer, 0, totalNumberRuns);
                this.runBuffer = tempRunBuffer;
            }
            System.arraycopy(this.runLineZero, 0, this.runBuffer, totalNumberRuns, numberRuns);
            totalNumberRuns += numberRuns;
            short[] temp = this.runLineTwo;
            this.runLineTwo = this.runLineOne;
            this.runLineOne = this.runLineZero;
            this.runLineZero = temp;
        }
        if (bitmap.data == null) {
            bitmap.runs = new short[totalNumberRuns];
            System.arraycopy(this.runBuffer, 0, bitmap.runs, 0, totalNumberRuns);
            return;
        }
        int runPtr = 0;
        for (int y2 = 0; y2 < h; y2++) {
            runPtr += rasterizeRunLine(this.runBuffer, runPtr, w, bitmap.data, bitmapPtr, 0);
            bitmapPtr += bytesPerLine;
        }
    }

    int rasterizeRunLine(short[] runs, int runsPtr, int width, byte[] bitmapData, int bitmapDataPtr, int pixOffset) {
        int ptr = runsPtr;
        int x = pixOffset;
        int xStop = pixOffset + width;
        while (x < xStop) {
            x += runs[ptr];
            ptr++;
            if (x < xStop) {
                short s = runs[ptr];
                ptr++;
                int startByte = x / 8;
                int endByte = ((x + s) - 1) / 8;
                int startMask = MotionEventCompat.ACTION_MASK >> (x % 8);
                int endMask = MotionEventCompat.ACTION_MASK << (7 - (((x + s) - 1) % 8));
                if (startByte == endByte) {
                    int i = bitmapDataPtr + startByte;
                    bitmapData[i] = (byte) (bitmapData[i] | ((byte) (startMask & endMask)));
                } else {
                    int i2 = bitmapDataPtr + startByte;
                    bitmapData[i2] = (byte) (bitmapData[i2] | ((byte) startMask));
                    int startByte2 = startByte + 1;
                    while (startByte2 < endByte) {
                        int i3 = bitmapDataPtr + startByte2;
                        bitmapData[i3] = (byte) (bitmapData[i3] | (-1));
                        startByte2++;
                    }
                    int i4 = bitmapDataPtr + startByte2;
                    bitmapData[i4] = (byte) (bitmapData[i4] | ((byte) endMask));
                }
                x += s;
            }
        }
        return ptr - runsPtr;
    }

    int rasterizeRunLineToGray(short[] runs, int runsPtr, int width, byte[] bitmapData, int bitmapDataPtr, int xOffset, int outWidth, int scaleFactor) {
        int multiplier = MotionEventCompat.ACTION_MASK / (scaleFactor * scaleFactor);
        int xStop = xOffset + width;
        int x = xOffset + runs[runsPtr];
        int ptr = runsPtr + 1;
        while (x < xStop) {
            short s = runs[ptr];
            ptr++;
            int startByte = x / scaleFactor;
            if (startByte < 0) {
                startByte = 0;
            }
            int endByte = ((x + s) - 1) / scaleFactor;
            if (endByte >= outWidth) {
                endByte = outWidth - 1;
            }
            int startInc = scaleFactor - (x % scaleFactor);
            int endInc = (((x + s) - 1) % scaleFactor) - (scaleFactor - 1);
            if (startByte == endByte) {
                int i = bitmapDataPtr + startByte;
                bitmapData[i] = (byte) (bitmapData[i] + ((byte) ((startInc + endInc) * multiplier)));
            } else {
                int i2 = bitmapDataPtr + startByte;
                bitmapData[i2] = (byte) (bitmapData[i2] + ((byte) (startInc * multiplier)));
                int startByte2 = startByte + 1;
                byte value = (byte) (scaleFactor * multiplier);
                while (startByte2 < endByte) {
                    int i3 = bitmapDataPtr + startByte2;
                    bitmapData[i3] = (byte) (bitmapData[i3] + value);
                    startByte2++;
                }
                int i4 = bitmapDataPtr + startByte2;
                bitmapData[i4] = (byte) (bitmapData[i4] + ((byte) ((scaleFactor + endInc) * multiplier)));
            }
            x += s;
            if (x < xStop) {
                x += runs[ptr];
                ptr++;
            }
        }
        return ptr - runsPtr;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:136:0x0248 A[PHI: r28
      0x0248: PHI (r28v2 'ltp' boolean) = (r28v1 'ltp' boolean), (r28v4 'ltp' boolean) binds: [B:123:0x0217, B:128:0x022d] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:138:0x024c  */
    /* JADX WARN: Code duplicated, block: B:141:0x02bc  */
    /* JADX WARN: Code duplicated, block: B:147:0x030e  */
    /* JADX WARN: Code duplicated, block: B:149:0x031e  */
    /* JADX WARN: Code duplicated, block: B:150:0x0326  */
    /* JADX WARN: Code duplicated, block: B:153:0x037f  */
    /* JADX WARN: Code duplicated, block: B:159:0x03bc  */
    /* JADX WARN: Code duplicated, block: B:161:0x03cc  */
    /* JADX WARN: Code duplicated, block: B:162:0x03d4  */
    /* JADX WARN: Code duplicated, block: B:165:0x0419  */
    /* JADX WARN: Code duplicated, block: B:16:0x0079 A[PHI: r10 r18 r32
      0x0079: PHI (r10v13 'a0' int) = (r10v1 'a0' int), (r10v10 'a0' int), (r10v1 'a0' int), (r10v1 'a0' int) binds: [B:15:0x0076, B:196:0x0079, B:36:0x00cd, B:25:0x0099] A[DONT_GENERATE, DONT_INLINE]
      0x0079: PHI (r18v5 'codingI' int) = (r18v1 'codingI' int), (r18v2 'codingI' int), (r18v1 'codingI' int), (r18v1 'codingI' int) binds: [B:15:0x0076, B:196:0x0079, B:36:0x00cd, B:25:0x0099] A[DONT_GENERATE, DONT_INLINE]
      0x0079: PHI (r32v31 'refI' int) = (r32v1 'refI' int), (r32v27 'refI' int), (r32v1 'refI' int), (r32v1 'refI' int) binds: [B:15:0x0076, B:196:0x0079, B:36:0x00cd, B:25:0x0099] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:171:0x0456  */
    /* JADX WARN: Code duplicated, block: B:173:0x0466  */
    /* JADX WARN: Code duplicated, block: B:174:0x046e  */
    /* JADX WARN: Code duplicated, block: B:177:0x049b  */
    /* JADX WARN: Code duplicated, block: B:183:0x04ca  */
    /* JADX WARN: Code duplicated, block: B:185:0x04da  */
    /* JADX WARN: Code duplicated, block: B:224:0x0236 A[DONT_GENERATE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:226:0x02ef A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:229:0x039d A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:232:0x0437 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:235:0x04b6 A[SYNTHETIC] */
    JBIG2Bitmap readGenericBitmap(boolean mmr, int w, int h, int templ, boolean tpgdOn, boolean useSkip, JBIG2Bitmap skip, int[] atx, int[] aty, int mmrDataLength, PDFObserver pdfObserver) {
        int cx1;
        int cx2;
        int x;
        int cx;
        int pix;
        int cx0;
        int cx3;
        int cx4;
        int x2;
        int cx5;
        int pix2;
        int cx6;
        int cx7;
        int cx8;
        int x3;
        int cx9;
        int pix3;
        int cx10;
        int cx11;
        int cx12;
        int x4;
        int cx13;
        int pix4;
        int codingI;
        int code1;
        int code3;
        int code2;
        int code4;
        int code5;
        int code6;
        JBIG2BitmapPtr cxPtr0 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr1 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr atPtr0 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr atPtr1 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr atPtr2 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr atPtr3 = new JBIG2BitmapPtr();
        JBIG2Bitmap bitmap = new JBIG2Bitmap(0, w, h, true, 0);
        if (mmr) {
            this.mmrDecoder.reset();
            int[] refLine = new int[w + 2];
            int[] codingLine = new int[w + 2];
            codingLine[1] = w;
            codingLine[0] = w;
            for (int y = 0; y < h; y++) {
                int i = 0;
                while (codingLine[i] < w) {
                    refLine[i] = codingLine[i];
                    i++;
                }
                refLine[i + 1] = w;
                refLine[i] = w;
                int refI = 0;
                int codingI2 = 0;
                int a0 = 0;
                while (true) {
                    int code7 = this.mmrDecoder.get2DCode();
                    switch (code7) {
                        case 0:
                            if (refLine[refI] < w) {
                                a0 = refLine[refI + 1];
                                refI += 2;
                                codingI = codingI2;
                            } else {
                                codingI = codingI2;
                            }
                            break;
                        case 1:
                            if ((codingI2 & 1) != 0) {
                                code1 = 0;
                                do {
                                    code5 = this.mmrDecoder.getBlackCode();
                                    code1 += code5;
                                } while (code5 >= 64);
                                code2 = 0;
                                do {
                                    code6 = this.mmrDecoder.getWhiteCode();
                                    code2 += code6;
                                } while (code6 >= 64);
                            } else {
                                code1 = 0;
                                do {
                                    code3 = this.mmrDecoder.getWhiteCode();
                                    code1 += code3;
                                } while (code3 >= 64);
                                code2 = 0;
                                do {
                                    code4 = this.mmrDecoder.getBlackCode();
                                    code2 += code4;
                                } while (code4 >= 64);
                            }
                            if (code1 <= 0 && code2 <= 0) {
                                codingI = codingI2;
                            } else {
                                int codingI3 = codingI2 + 1;
                                int a1 = a0 + code1;
                                codingLine[codingI2] = a1;
                                codingI2 = codingI3 + 1;
                                a0 = a1 + code2;
                                codingLine[codingI3] = a0;
                                while (true) {
                                    if (refLine[refI] > a0) {
                                        codingI = codingI2;
                                    } else if (refLine[refI] >= w) {
                                        codingI = codingI2;
                                    } else {
                                        refI += 2;
                                    }
                                }
                            }
                            break;
                        case 2:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI];
                            codingLine[codingI2] = a0;
                            if (refLine[refI] < w) {
                                refI++;
                            }
                            break;
                        case 3:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] + 1;
                            codingLine[codingI2] = a0;
                            if (refLine[refI] < w) {
                                refI++;
                                while (refLine[refI] <= a0 && refLine[refI] < w) {
                                    refI += 2;
                                }
                            }
                            break;
                        case 4:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] - 1;
                            codingLine[codingI2] = a0;
                            refI = refI > 0 ? refI - 1 : refI + 1;
                            while (refLine[refI] <= a0 && refLine[refI] < w) {
                                refI += 2;
                            }
                            break;
                        case 5:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] + 2;
                            codingLine[codingI2] = a0;
                            if (refLine[refI] < w) {
                                refI++;
                                while (refLine[refI] <= a0 && refLine[refI] < w) {
                                    refI += 2;
                                }
                            }
                            break;
                        case 6:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] - 2;
                            codingLine[codingI2] = a0;
                            refI = refI > 0 ? refI - 1 : refI + 1;
                            while (refLine[refI] <= a0 && refLine[refI] < w) {
                                refI += 2;
                            }
                            break;
                        case 7:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] + 3;
                            codingLine[codingI2] = a0;
                            if (refLine[refI] < w) {
                                refI++;
                                while (refLine[refI] <= a0 && refLine[refI] < w) {
                                    refI += 2;
                                }
                            }
                            break;
                        case 8:
                            codingI = codingI2 + 1;
                            a0 = refLine[refI] + jbig2HuffmanLOW;
                            codingLine[codingI2] = a0;
                            refI = refI > 0 ? refI - 1 : refI + 1;
                            while (refLine[refI] <= a0 && refLine[refI] < w) {
                                refI += 2;
                            }
                            break;
                        default:
                            codingI = codingI2;
                            break;
                    }
                    if (a0 >= w) {
                        int i2 = codingI + 1;
                        codingLine[codingI] = w;
                        for (int i3 = 0; codingLine[i3] < w; i3 += 2) {
                            for (int x5 = codingLine[i3]; x5 < codingLine[i3 + 1]; x5++) {
                                bitmap.setPixel(x5, y);
                            }
                        }
                    } else {
                        codingI2 = codingI;
                    }
                }
            }
            if (mmrDataLength >= 0) {
                this.mmrDecoder.skipTo(mmrDataLength);
            } else {
                this.mmrDecoder.get24Bits();
            }
        } else {
            int ltpCX = 0;
            if (tpgdOn) {
                switch (templ) {
                    case 0:
                        ltpCX = 14675;
                        break;
                    case 1:
                        ltpCX = 1946;
                        break;
                    case 2:
                        ltpCX = 227;
                        break;
                    case 3:
                        ltpCX = 394;
                        break;
                }
            }
            boolean ltp = false;
            int progressCount = 0;
            for (int y2 = 0; y2 < h; y2++) {
                progressCount++;
                if (progressCount > 50) {
                    if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
                        progressCount = 0;
                    }
                }
                if (!tpgdOn) {
                    switch (templ) {
                        case 0:
                            bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                            int cx14 = bitmap.nextPixel(cxPtr0);
                            cx10 = (cx14 << 1) | bitmap.nextPixel(cxPtr0);
                            bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                            int cx15 = bitmap.nextPixel(cxPtr1);
                            cx11 = (((cx15 << 1) | bitmap.nextPixel(cxPtr1)) << 1) | bitmap.nextPixel(cxPtr1);
                            cx12 = 0;
                            bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                            bitmap.getPixelPtr(atx[1], aty[1] + y2, atPtr1);
                            bitmap.getPixelPtr(atx[2], aty[2] + y2, atPtr2);
                            bitmap.getPixelPtr(atx[3], aty[3] + y2, atPtr3);
                            while (x4 < w) {
                                cx13 = (cx10 << 13) | (cx11 << 8) | (cx12 << 4) | (bitmap.nextPixel(atPtr0) << 3) | (bitmap.nextPixel(atPtr1) << 2) | (bitmap.nextPixel(atPtr2) << 1) | bitmap.nextPixel(atPtr3);
                                if (useSkip) {
                                    pix4 = this.arithDecoder.decodeBit(cx13, this.genericRegionStats);
                                    if (pix4 != 0) {
                                        bitmap.setPixel(x4, y2);
                                    }
                                } else {
                                    pix4 = this.arithDecoder.decodeBit(cx13, this.genericRegionStats);
                                    if (pix4 != 0) {
                                        bitmap.setPixel(x4, y2);
                                    }
                                }
                                cx10 = ((cx10 << 1) | bitmap.nextPixel(cxPtr0)) & 7;
                                cx11 = ((cx11 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                cx12 = ((cx12 << 1) | pix4) & 15;
                            }
                            break;
                        case 1:
                            bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                            int cx16 = bitmap.nextPixel(cxPtr0);
                            cx6 = (((cx16 << 1) | bitmap.nextPixel(cxPtr0)) << 1) | bitmap.nextPixel(cxPtr0);
                            bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                            int cx17 = bitmap.nextPixel(cxPtr1);
                            cx7 = (((cx17 << 1) | bitmap.nextPixel(cxPtr1)) << 1) | bitmap.nextPixel(cxPtr1);
                            cx8 = 0;
                            bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                            while (x3 < w) {
                                cx9 = (cx6 << 9) | (cx7 << 4) | (cx8 << 1) | bitmap.nextPixel(atPtr0);
                                if (useSkip) {
                                    pix3 = this.arithDecoder.decodeBit(cx9, this.genericRegionStats);
                                    if (pix3 != 0) {
                                        bitmap.setPixel(x3, y2);
                                    }
                                } else {
                                    pix3 = this.arithDecoder.decodeBit(cx9, this.genericRegionStats);
                                    if (pix3 != 0) {
                                        bitmap.setPixel(x3, y2);
                                    }
                                }
                                cx6 = ((cx6 << 1) | bitmap.nextPixel(cxPtr0)) & 15;
                                cx7 = ((cx7 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                cx8 = ((cx8 << 1) | pix3) & 7;
                            }
                            break;
                        case 2:
                            bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                            int cx18 = bitmap.nextPixel(cxPtr0);
                            cx0 = (cx18 << 1) | bitmap.nextPixel(cxPtr0);
                            bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                            int cx19 = bitmap.nextPixel(cxPtr1);
                            cx3 = (cx19 << 1) | bitmap.nextPixel(cxPtr1);
                            cx4 = 0;
                            bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                            while (x2 < w) {
                                cx5 = (cx0 << 7) | (cx3 << 3) | (cx4 << 1) | bitmap.nextPixel(atPtr0);
                                if (useSkip) {
                                    pix2 = this.arithDecoder.decodeBit(cx5, this.genericRegionStats);
                                    if (pix2 != 0) {
                                        bitmap.setPixel(x2, y2);
                                    }
                                } else {
                                    pix2 = this.arithDecoder.decodeBit(cx5, this.genericRegionStats);
                                    if (pix2 != 0) {
                                        bitmap.setPixel(x2, y2);
                                    }
                                }
                                cx0 = ((cx0 << 1) | bitmap.nextPixel(cxPtr0)) & 7;
                                cx3 = ((cx3 << 1) | bitmap.nextPixel(cxPtr1)) & 15;
                                cx4 = ((cx4 << 1) | pix2) & 3;
                            }
                            break;
                        case 3:
                            bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                            int cx20 = bitmap.nextPixel(cxPtr1);
                            cx1 = (cx20 << 1) | bitmap.nextPixel(cxPtr1);
                            cx2 = 0;
                            bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                            while (x < w) {
                                cx = (cx1 << 5) | (cx2 << 1) | bitmap.nextPixel(atPtr0);
                                if (useSkip) {
                                    pix = this.arithDecoder.decodeBit(cx, this.genericRegionStats);
                                    if (pix != 0) {
                                        bitmap.setPixel(x, y2);
                                    }
                                } else {
                                    pix = this.arithDecoder.decodeBit(cx, this.genericRegionStats);
                                    if (pix != 0) {
                                        bitmap.setPixel(x, y2);
                                    }
                                }
                                cx1 = ((cx1 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                cx2 = ((cx2 << 1) | pix) & 15;
                            }
                            break;
                    }
                } else {
                    if (this.arithDecoder.decodeBit(ltpCX, this.genericRegionStats) != 0) {
                        ltp = !ltp;
                    }
                    if (!ltp) {
                        switch (templ) {
                            case 0:
                                bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                                int cx110 = bitmap.nextPixel(cxPtr0);
                                cx10 = (cx110 << 1) | bitmap.nextPixel(cxPtr0);
                                bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                                int cx111 = bitmap.nextPixel(cxPtr1);
                                cx11 = (((cx111 << 1) | bitmap.nextPixel(cxPtr1)) << 1) | bitmap.nextPixel(cxPtr1);
                                cx12 = 0;
                                bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                                bitmap.getPixelPtr(atx[1], aty[1] + y2, atPtr1);
                                bitmap.getPixelPtr(atx[2], aty[2] + y2, atPtr2);
                                bitmap.getPixelPtr(atx[3], aty[3] + y2, atPtr3);
                                for (x4 = 0; x4 < w; x4++) {
                                    cx13 = (cx10 << 13) | (cx11 << 8) | (cx12 << 4) | (bitmap.nextPixel(atPtr0) << 3) | (bitmap.nextPixel(atPtr1) << 2) | (bitmap.nextPixel(atPtr2) << 1) | bitmap.nextPixel(atPtr3);
                                    if (useSkip || skip.getPixel(x4, y2) == 0) {
                                        pix4 = this.arithDecoder.decodeBit(cx13, this.genericRegionStats);
                                        if (pix4 != 0) {
                                            bitmap.setPixel(x4, y2);
                                        }
                                    } else {
                                        pix4 = 0;
                                    }
                                    cx10 = ((cx10 << 1) | bitmap.nextPixel(cxPtr0)) & 7;
                                    cx11 = ((cx11 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                    cx12 = ((cx12 << 1) | pix4) & 15;
                                }
                                break;
                            case 1:
                                bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                                int cx112 = bitmap.nextPixel(cxPtr0);
                                cx6 = (((cx112 << 1) | bitmap.nextPixel(cxPtr0)) << 1) | bitmap.nextPixel(cxPtr0);
                                bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                                int cx113 = bitmap.nextPixel(cxPtr1);
                                cx7 = (((cx113 << 1) | bitmap.nextPixel(cxPtr1)) << 1) | bitmap.nextPixel(cxPtr1);
                                cx8 = 0;
                                bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                                for (x3 = 0; x3 < w; x3++) {
                                    cx9 = (cx6 << 9) | (cx7 << 4) | (cx8 << 1) | bitmap.nextPixel(atPtr0);
                                    if (useSkip || skip.getPixel(x3, y2) == 0) {
                                        pix3 = this.arithDecoder.decodeBit(cx9, this.genericRegionStats);
                                        if (pix3 != 0) {
                                            bitmap.setPixel(x3, y2);
                                        }
                                    } else {
                                        pix3 = 0;
                                    }
                                    cx6 = ((cx6 << 1) | bitmap.nextPixel(cxPtr0)) & 15;
                                    cx7 = ((cx7 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                    cx8 = ((cx8 << 1) | pix3) & 7;
                                }
                                break;
                            case 2:
                                bitmap.getPixelPtr(0, y2 - 2, cxPtr0);
                                int cx114 = bitmap.nextPixel(cxPtr0);
                                cx0 = (cx114 << 1) | bitmap.nextPixel(cxPtr0);
                                bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                                int cx115 = bitmap.nextPixel(cxPtr1);
                                cx3 = (cx115 << 1) | bitmap.nextPixel(cxPtr1);
                                cx4 = 0;
                                bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                                for (x2 = 0; x2 < w; x2++) {
                                    cx5 = (cx0 << 7) | (cx3 << 3) | (cx4 << 1) | bitmap.nextPixel(atPtr0);
                                    if (useSkip || skip.getPixel(x2, y2) == 0) {
                                        pix2 = this.arithDecoder.decodeBit(cx5, this.genericRegionStats);
                                        if (pix2 != 0) {
                                            bitmap.setPixel(x2, y2);
                                        }
                                    } else {
                                        pix2 = 0;
                                    }
                                    cx0 = ((cx0 << 1) | bitmap.nextPixel(cxPtr0)) & 7;
                                    cx3 = ((cx3 << 1) | bitmap.nextPixel(cxPtr1)) & 15;
                                    cx4 = ((cx4 << 1) | pix2) & 3;
                                }
                                break;
                            case 3:
                                bitmap.getPixelPtr(0, y2 - 1, cxPtr1);
                                int cx21 = bitmap.nextPixel(cxPtr1);
                                cx1 = (cx21 << 1) | bitmap.nextPixel(cxPtr1);
                                cx2 = 0;
                                bitmap.getPixelPtr(atx[0], aty[0] + y2, atPtr0);
                                for (x = 0; x < w; x++) {
                                    cx = (cx1 << 5) | (cx2 << 1) | bitmap.nextPixel(atPtr0);
                                    if (useSkip || skip.getPixel(x, y2) == 0) {
                                        pix = this.arithDecoder.decodeBit(cx, this.genericRegionStats);
                                        if (pix != 0) {
                                            bitmap.setPixel(x, y2);
                                        }
                                    } else {
                                        pix = 0;
                                    }
                                    cx1 = ((cx1 << 1) | bitmap.nextPixel(cxPtr1)) & 31;
                                    cx2 = ((cx2 << 1) | pix) & 15;
                                }
                                break;
                        }
                    } else {
                        bitmap.duplicateRow(y2, y2 - 1);
                    }
                }
            }
        }
        return bitmap;
    }

    void readGenericRefinementRegionSeg(int segNum, boolean imm, boolean lossless, int length, int[] refSegs, int nRefSegs, PDFObserver pdfObserver) {
        int h;
        int x;
        int y;
        JBIG2Bitmap refBitmap;
        int[] atx = new int[2];
        int[] aty = new int[2];
        int w = readULong();
        if (w == Integer.MAX_VALUE || (h = readULong()) == Integer.MAX_VALUE || (x = readULong()) == Integer.MAX_VALUE || (y = readULong()) == Integer.MAX_VALUE) {
            return;
        }
        int segInfoFlags = readUByte();
        if (segInfoFlags != Integer.MAX_VALUE) {
            int extCombOp = segInfoFlags & 7;
            int flags = readUByte();
            if (flags != Integer.MAX_VALUE) {
                int templ = flags & 1;
                int tpgrOn = (flags >> 1) & 1;
                if (templ != 0) {
                    int i = readByte();
                    atx[0] = i;
                    if (i == Integer.MAX_VALUE) {
                        return;
                    }
                    int i2 = readByte();
                    aty[0] = i2;
                    if (i2 != Integer.MAX_VALUE) {
                        int i3 = readByte();
                        atx[1] = i3;
                        if (i3 == Integer.MAX_VALUE) {
                            return;
                        }
                        int i4 = readByte();
                        aty[1] = i4;
                        if (i4 == Integer.MAX_VALUE) {
                            return;
                        }
                    } else {
                        return;
                    }
                }
                if ((nRefSegs == 0 || imm) && this.pageH == -1 && y + h > this.curPageH) {
                    this.pageBitmap.expand(y + h, this.pageDefPixel);
                }
                if (nRefSegs <= 1) {
                    if (nRefSegs == 1) {
                        JBIG2Segment seg = findSegment(refSegs[0]);
                        if (seg.getType() == 0) {
                            refBitmap = (JBIG2Bitmap) seg;
                        } else {
                            return;
                        }
                    } else {
                        refBitmap = this.pageBitmap.getSlice(x, y, w, h);
                    }
                    resetRefinementStats(templ, null);
                    this.arithDecoder.start();
                    JBIG2Bitmap bitmap = readGenericRefinementRegion(w, h, templ, tpgrOn != 0, refBitmap, 0, 0, atx, aty);
                    if (imm) {
                        this.pageBitmap.combine(bitmap, x, y, extCombOp, pdfObserver);
                    } else {
                        bitmap.setSegNum(segNum);
                        this.segments.addElement(bitmap);
                    }
                    if (nRefSegs == 1) {
                        discardSegment(refSegs[0]);
                    }
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:43:0x0210 A[PHI: r22 r24 r25 r26
      0x0210: PHI (r22v10 'ltp' boolean) = (r22v9 'ltp' boolean), (r22v12 'ltp' boolean), (r22v12 'ltp' boolean), (r22v12 'ltp' boolean) binds: [B:25:0x01a9, B:37:0x01fc, B:39:0x0201, B:41:0x0206] A[DONT_GENERATE, DONT_INLINE]
      0x0210: PHI (r24v12 'tpgrCX0' int) = (r24v11 'tpgrCX0' int), (r24v14 'tpgrCX0' int), (r24v14 'tpgrCX0' int), (r24v14 'tpgrCX0' int) binds: [B:25:0x01a9, B:37:0x01fc, B:39:0x0201, B:41:0x0206] A[DONT_GENERATE, DONT_INLINE]
      0x0210: PHI (r25v12 'tpgrCX1' int) = (r25v11 'tpgrCX1' int), (r25v14 'tpgrCX1' int), (r25v14 'tpgrCX1' int), (r25v14 'tpgrCX1' int) binds: [B:25:0x01a9, B:37:0x01fc, B:39:0x0201, B:41:0x0206] A[DONT_GENERATE, DONT_INLINE]
      0x0210: PHI (r26v12 'tpgrCX2' int) = (r26v11 'tpgrCX2' int), (r26v14 'tpgrCX2' int), (r26v14 'tpgrCX2' int), (r26v14 'tpgrCX2' int) binds: [B:25:0x01a9, B:37:0x01fc, B:39:0x0201, B:41:0x0206] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:45:0x0239  */
    /* JADX WARN: Code duplicated, block: B:71:0x03f6 A[PHI: r22 r24 r25 r26
      0x03f6: PHI (r22v3 'ltp' boolean) = (r22v2 'ltp' boolean), (r22v5 'ltp' boolean), (r22v5 'ltp' boolean), (r22v5 'ltp' boolean) binds: [B:53:0x038e, B:65:0x03e2, B:67:0x03e7, B:69:0x03ec] A[DONT_GENERATE, DONT_INLINE]
      0x03f6: PHI (r24v3 'tpgrCX0' int) = (r24v2 'tpgrCX0' int), (r24v5 'tpgrCX0' int), (r24v5 'tpgrCX0' int), (r24v5 'tpgrCX0' int) binds: [B:53:0x038e, B:65:0x03e2, B:67:0x03e7, B:69:0x03ec] A[DONT_GENERATE, DONT_INLINE]
      0x03f6: PHI (r25v3 'tpgrCX1' int) = (r25v2 'tpgrCX1' int), (r25v5 'tpgrCX1' int), (r25v5 'tpgrCX1' int), (r25v5 'tpgrCX1' int) binds: [B:53:0x038e, B:65:0x03e2, B:67:0x03e7, B:69:0x03ec] A[DONT_GENERATE, DONT_INLINE]
      0x03f6: PHI (r26v3 'tpgrCX2' int) = (r26v2 'tpgrCX2' int), (r26v5 'tpgrCX2' int), (r26v5 'tpgrCX2' int), (r26v5 'tpgrCX2' int) binds: [B:53:0x038e, B:65:0x03e2, B:67:0x03e7, B:69:0x03ec] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:73:0x042b  */
    /* JADX WARN: Code duplicated, block: B:80:0x01f3 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:84:0x03d8 A[SYNTHETIC] */
    JBIG2Bitmap readGenericRefinementRegion(int w, int h, int templ, boolean tpgrOn, JBIG2Bitmap refBitmap, int refDX, int refDY, int[] atx, int[] aty) {
        int ltpCX;
        int cx;
        int cx2;
        JBIG2BitmapPtr cxPtr0 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr1 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr2 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr3 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr4 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr5 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr cxPtr6 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr tpgrCXPtr0 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr tpgrCXPtr1 = new JBIG2BitmapPtr();
        JBIG2BitmapPtr tpgrCXPtr2 = new JBIG2BitmapPtr();
        JBIG2Bitmap bitmap = new JBIG2Bitmap(0, w, h, true, 0);
        if (refBitmap.data == null) {
            refBitmap.data = new byte[(refBitmap.line * refBitmap.f103h) + 1];
            int bitmapPtr = 0;
            int runPtr = 0;
            for (int y = 0; y < refBitmap.f103h; y++) {
                runPtr += rasterizeRunLine(refBitmap.runs, runPtr, refBitmap.f104w, refBitmap.data, bitmapPtr, 0);
                bitmapPtr += refBitmap.line;
            }
        }
        refBitmap.runs = null;
        if (templ != 0) {
            ltpCX = 8;
        } else {
            ltpCX = 16;
        }
        boolean ltp = false;
        for (int y2 = 0; y2 < h; y2++) {
            if (templ != 0) {
                bitmap.getPixelPtr(0, y2 - 1, cxPtr0);
                int cx0 = bitmap.nextPixel(cxPtr0);
                bitmap.getPixelPtr(-1, y2, cxPtr1);
                refBitmap.getPixelPtr(-refDX, (y2 - 1) - refDY, cxPtr2);
                refBitmap.getPixelPtr((-1) - refDX, y2 - refDY, cxPtr3);
                int cx3 = refBitmap.nextPixel(cxPtr3);
                int cx4 = (cx3 << 1) | refBitmap.nextPixel(cxPtr3);
                refBitmap.getPixelPtr(-refDX, (y2 + 1) - refDY, cxPtr4);
                int cx5 = refBitmap.nextPixel(cxPtr4);
                int tpgrCX2 = 0;
                int tpgrCX1 = 0;
                int tpgrCX0 = 0;
                if (tpgrOn) {
                    refBitmap.getPixelPtr((-1) - refDX, (y2 - 1) - refDY, tpgrCXPtr0);
                    int tpgrCX3 = refBitmap.nextPixel(tpgrCXPtr0);
                    tpgrCX0 = (((tpgrCX3 << 1) | refBitmap.nextPixel(tpgrCXPtr0)) << 1) | refBitmap.nextPixel(tpgrCXPtr0);
                    refBitmap.getPixelPtr((-1) - refDX, y2 - refDY, tpgrCXPtr1);
                    int tpgrCX4 = refBitmap.nextPixel(tpgrCXPtr1);
                    tpgrCX1 = (((tpgrCX4 << 1) | refBitmap.nextPixel(tpgrCXPtr1)) << 1) | refBitmap.nextPixel(tpgrCXPtr1);
                    refBitmap.getPixelPtr((-1) - refDX, (y2 + 1) - refDY, tpgrCXPtr2);
                    int tpgrCX5 = refBitmap.nextPixel(tpgrCXPtr2);
                    tpgrCX2 = (((tpgrCX5 << 1) | refBitmap.nextPixel(tpgrCXPtr2)) << 1) | refBitmap.nextPixel(tpgrCXPtr2);
                }
                for (int x = 0; x < w; x++) {
                    cx0 = ((cx0 << 1) | bitmap.nextPixel(cxPtr0)) & 7;
                    cx4 = ((cx4 << 1) | refBitmap.nextPixel(cxPtr3)) & 7;
                    cx5 = ((cx5 << 1) | refBitmap.nextPixel(cxPtr4)) & 3;
                    if (tpgrOn) {
                        tpgrCX0 = ((tpgrCX0 << 1) | refBitmap.nextPixel(tpgrCXPtr0)) & 7;
                        tpgrCX1 = ((tpgrCX1 << 1) | refBitmap.nextPixel(tpgrCXPtr1)) & 7;
                        tpgrCX2 = ((tpgrCX2 << 1) | refBitmap.nextPixel(tpgrCXPtr2)) & 7;
                        if (this.arithDecoder.decodeBit(ltpCX, this.refinementRegionStats) != 0) {
                            ltp = !ltp;
                        }
                        if (tpgrCX0 == 0 && tpgrCX1 == 0 && tpgrCX2 == 0) {
                            bitmap.clearPixel(x, y2);
                        } else if (tpgrCX0 == 7 && tpgrCX1 == 7 && tpgrCX2 == 7) {
                            bitmap.setPixel(x, y2);
                        } else {
                            cx2 = (cx0 << 7) | (bitmap.nextPixel(cxPtr1) << 6) | (refBitmap.nextPixel(cxPtr2) << 5) | (cx4 << 2) | cx5;
                            if (this.arithDecoder.decodeBit(cx2, this.refinementRegionStats) != 0) {
                                bitmap.setPixel(x, y2);
                            }
                        }
                    } else {
                        cx2 = (cx0 << 7) | (bitmap.nextPixel(cxPtr1) << 6) | (refBitmap.nextPixel(cxPtr2) << 5) | (cx4 << 2) | cx5;
                        if (this.arithDecoder.decodeBit(cx2, this.refinementRegionStats) != 0) {
                            bitmap.setPixel(x, y2);
                        }
                    }
                }
            } else {
                bitmap.getPixelPtr(0, y2 - 1, cxPtr0);
                int cx1 = bitmap.nextPixel(cxPtr0);
                bitmap.getPixelPtr(-1, y2, cxPtr1);
                refBitmap.getPixelPtr(-refDX, (y2 - 1) - refDY, cxPtr2);
                int cx6 = refBitmap.nextPixel(cxPtr2);
                refBitmap.getPixelPtr((-1) - refDX, y2 - refDY, cxPtr3);
                int cx7 = refBitmap.nextPixel(cxPtr3);
                int cx8 = (cx7 << 1) | refBitmap.nextPixel(cxPtr3);
                refBitmap.getPixelPtr((-1) - refDX, (y2 + 1) - refDY, cxPtr4);
                int cx9 = refBitmap.nextPixel(cxPtr4);
                int cx10 = (cx9 << 1) | refBitmap.nextPixel(cxPtr4);
                bitmap.getPixelPtr(atx[0], aty[0] + y2, cxPtr5);
                refBitmap.getPixelPtr(atx[1] - refDX, (aty[1] + y2) - refDY, cxPtr6);
                int tpgrCX6 = 0;
                int tpgrCX7 = 0;
                int tpgrCX8 = 0;
                if (tpgrOn) {
                    refBitmap.getPixelPtr((-1) - refDX, (y2 - 1) - refDY, tpgrCXPtr0);
                    int tpgrCX9 = refBitmap.nextPixel(tpgrCXPtr0);
                    tpgrCX8 = (((tpgrCX9 << 1) | refBitmap.nextPixel(tpgrCXPtr0)) << 1) | refBitmap.nextPixel(tpgrCXPtr0);
                    refBitmap.getPixelPtr((-1) - refDX, y2 - refDY, tpgrCXPtr1);
                    int tpgrCX10 = refBitmap.nextPixel(tpgrCXPtr1);
                    tpgrCX7 = (((tpgrCX10 << 1) | refBitmap.nextPixel(tpgrCXPtr1)) << 1) | refBitmap.nextPixel(tpgrCXPtr1);
                    refBitmap.getPixelPtr((-1) - refDX, (y2 + 1) - refDY, tpgrCXPtr2);
                    int tpgrCX11 = refBitmap.nextPixel(tpgrCXPtr2);
                    tpgrCX6 = (((tpgrCX11 << 1) | refBitmap.nextPixel(tpgrCXPtr2)) << 1) | refBitmap.nextPixel(tpgrCXPtr2);
                }
                for (int x2 = 0; x2 < w; x2++) {
                    cx1 = ((cx1 << 1) | bitmap.nextPixel(cxPtr0)) & 3;
                    cx6 = ((cx6 << 1) | refBitmap.nextPixel(cxPtr2)) & 3;
                    cx8 = ((cx8 << 1) | refBitmap.nextPixel(cxPtr3)) & 7;
                    cx10 = ((cx10 << 1) | refBitmap.nextPixel(cxPtr4)) & 7;
                    if (tpgrOn) {
                        tpgrCX8 = ((tpgrCX8 << 1) | refBitmap.nextPixel(tpgrCXPtr0)) & 7;
                        tpgrCX7 = ((tpgrCX7 << 1) | refBitmap.nextPixel(tpgrCXPtr1)) & 7;
                        tpgrCX6 = ((tpgrCX6 << 1) | refBitmap.nextPixel(tpgrCXPtr2)) & 7;
                        if (this.arithDecoder.decodeBit(ltpCX, this.refinementRegionStats) != 0) {
                            ltp = !ltp;
                        }
                        if (tpgrCX8 == 0 && tpgrCX7 == 0 && tpgrCX6 == 0) {
                            bitmap.clearPixel(x2, y2);
                        } else if (tpgrCX8 == 7 && tpgrCX7 == 7 && tpgrCX6 == 7) {
                            bitmap.setPixel(x2, y2);
                        } else {
                            cx = (cx1 << 11) | (bitmap.nextPixel(cxPtr1) << 10) | (cx6 << 8) | (cx8 << 5) | (cx10 << 2) | (bitmap.nextPixel(cxPtr5) << 1) | refBitmap.nextPixel(cxPtr6);
                            if (this.arithDecoder.decodeBit(cx, this.refinementRegionStats) != 0) {
                                bitmap.setPixel(x2, y2);
                            }
                        }
                    } else {
                        cx = (cx1 << 11) | (bitmap.nextPixel(cxPtr1) << 10) | (cx6 << 8) | (cx8 << 5) | (cx10 << 2) | (bitmap.nextPixel(cxPtr5) << 1) | refBitmap.nextPixel(cxPtr6);
                        if (this.arithDecoder.decodeBit(cx, this.refinementRegionStats) != 0) {
                            bitmap.setPixel(x2, y2);
                        }
                    }
                }
            }
        }
        return bitmap;
    }

    void readPageInfoSeg(int length) {
        int flags;
        int striping;
        int uLong = readULong();
        this.pageW = uLong;
        if (uLong != Integer.MAX_VALUE) {
            int uLong2 = readULong();
            this.pageH = uLong2;
            if (uLong2 != Integer.MAX_VALUE) {
                int xRes = readULong();
                if (xRes != Integer.MAX_VALUE) {
                    int yRes = readULong();
                    if (yRes != Integer.MAX_VALUE && (flags = readUByte()) != Integer.MAX_VALUE && (striping = readUWord()) != Integer.MAX_VALUE) {
                        this.pageDefPixel = (flags >> 2) & 1;
                        this.defCombOp = (flags >> 3) & 3;
                        if (this.pageH == -1) {
                            this.curPageH = striping & 32767;
                        } else {
                            this.curPageH = this.pageH;
                        }
                        this.pageBitmap = new JBIG2Bitmap(0, this.pageW, this.curPageH, false, this.pageDefPixel != 0 ? 1 : 0);
                    }
                }
            }
        }
    }

    void readEndOfStripeSeg(int length) {
        for (int i = 0; i < length; i++) {
            this.curStr.getChar();
        }
    }

    void readProfilesSeg(int length) {
        for (int i = 0; i < length; i++) {
            this.curStr.getChar();
        }
    }

    void readCodeTableSeg(int segNum, int length) {
        int lowVal;
        int highVal;
        int flags = readUByte();
        if (flags != Integer.MAX_VALUE && (lowVal = readLong()) != Integer.MAX_VALUE && (highVal = readLong()) != Integer.MAX_VALUE) {
            int oob = flags & 1;
            int prefixBits = ((flags >> 1) & 7) + 1;
            int rangeBits = ((flags >> 4) & 7) + 1;
            this.huffDecoder.reset();
            int huffTabSize = 8;
            JBIG2HuffmanTable[] huffTab = new JBIG2HuffmanTable[8];
            for (int j = 0; j < 8; j++) {
                huffTab[j] = new JBIG2HuffmanTable(0, 0, 0, 0);
            }
            int i = 0;
            int val = lowVal;
            while (val < highVal) {
                if (i == huffTabSize) {
                    int newHuffTabSize = huffTabSize * 2;
                    JBIG2HuffmanTable[] newHuffTab = new JBIG2HuffmanTable[newHuffTabSize];
                    System.arraycopy(huffTab, 0, newHuffTab, 0, huffTabSize);
                    for (int j2 = huffTabSize; j2 < newHuffTabSize; j2++) {
                        newHuffTab[j2] = new JBIG2HuffmanTable(0, 0, 0, 0);
                    }
                    huffTab = newHuffTab;
                    huffTabSize = newHuffTabSize;
                }
                huffTab[i].val = val;
                huffTab[i].prefixLen = this.huffDecoder.readBits(prefixBits);
                huffTab[i].rangeLen = this.huffDecoder.readBits(rangeBits);
                val += 1 << huffTab[i].rangeLen;
                i++;
            }
            if (i + oob + 3 > huffTabSize) {
                int newHuffTabSize2 = i + oob + 3;
                JBIG2HuffmanTable[] newHuffTab2 = new JBIG2HuffmanTable[newHuffTabSize2];
                System.arraycopy(huffTab, 0, newHuffTab2, 0, huffTabSize);
                for (int j3 = huffTabSize; j3 < newHuffTabSize2; j3++) {
                    newHuffTab2[j3] = new JBIG2HuffmanTable(0, 0, 0, 0);
                }
                huffTab = newHuffTab2;
            }
            huffTab[i].val = lowVal - 1;
            huffTab[i].prefixLen = this.huffDecoder.readBits(prefixBits);
            huffTab[i].rangeLen = jbig2HuffmanLOW;
            int i2 = i + 1;
            huffTab[i2].val = highVal;
            huffTab[i2].prefixLen = this.huffDecoder.readBits(prefixBits);
            huffTab[i2].rangeLen = 32;
            int i3 = i2 + 1;
            if (oob != 0) {
                huffTab[i3].val = 0;
                huffTab[i3].prefixLen = this.huffDecoder.readBits(prefixBits);
                huffTab[i3].rangeLen = -2;
                i3++;
            }
            huffTab[i3].val = 0;
            huffTab[i3].prefixLen = 0;
            huffTab[i3].rangeLen = -1;
            this.huffDecoder.buildTable(huffTab, i3);
            this.segments.addElement(new JBIG2CodeTable(segNum, huffTab));
        }
    }

    void readExtensionSeg(int length) {
        for (int i = 0; i < length; i++) {
            this.curStr.getChar();
        }
    }

    JBIG2Segment findSegment(int segNum) {
        for (int i = 0; i < this.globalSegments.size(); i++) {
            JBIG2Segment seg = this.globalSegments.elementAt(i);
            if (seg.getSegNum() == segNum) {
                return seg;
            }
        }
        for (int i2 = 0; i2 < this.segments.size(); i2++) {
            JBIG2Segment seg2 = this.segments.elementAt(i2);
            if (seg2.getSegNum() == segNum) {
                return seg2;
            }
        }
        return null;
    }

    void discardSegment(int segNum) {
        for (int i = 0; i < this.globalSegments.size(); i++) {
            JBIG2Segment seg = this.globalSegments.elementAt(i);
            if (seg.getSegNum() == segNum) {
                this.globalSegments.removeElementAt(i);
                return;
            }
        }
        for (int i2 = 0; i2 < this.segments.size(); i2++) {
            JBIG2Segment seg2 = this.segments.elementAt(i2);
            if (seg2.getSegNum() == segNum) {
                this.segments.removeElementAt(i2);
                return;
            }
        }
    }

    void resetGenericStats(int templ, JArithmeticDecoderStats prevStats) {
        int size = contextSize[templ];
        if (prevStats != null && prevStats.getContextSize() == size) {
            if (this.genericRegionStats.getContextSize() == size) {
                this.genericRegionStats.copyFrom(prevStats);
                return;
            } else {
                this.genericRegionStats = prevStats.copy();
                return;
            }
        }
        if (this.genericRegionStats.getContextSize() == size) {
            this.genericRegionStats.reset();
        } else {
            this.genericRegionStats = new JArithmeticDecoderStats(1 << size);
        }
    }

    void resetRefinementStats(int templ, JArithmeticDecoderStats prevStats) {
        int size = refContextSize[templ];
        if (prevStats != null && prevStats.getContextSize() == size) {
            if (this.refinementRegionStats.getContextSize() == size) {
                this.refinementRegionStats.copyFrom(prevStats);
                return;
            } else {
                this.refinementRegionStats = prevStats.copy();
                return;
            }
        }
        if (this.refinementRegionStats.getContextSize() == size) {
            this.refinementRegionStats.reset();
        } else {
            this.refinementRegionStats = new JArithmeticDecoderStats(1 << size);
        }
    }

    void resetIntStats(int symCodeLen) {
        this.iadhStats.reset();
        this.iadwStats.reset();
        this.iaexStats.reset();
        this.iaaiStats.reset();
        this.iadtStats.reset();
        this.iaitStats.reset();
        this.iafsStats.reset();
        this.iadsStats.reset();
        this.iardxStats.reset();
        this.iardyStats.reset();
        this.iardwStats.reset();
        this.iardhStats.reset();
        this.iariStats.reset();
        if (this.iaidStats.getContextSize() == (1 << (symCodeLen + 1))) {
            this.iaidStats.reset();
        } else {
            this.iaidStats = new JArithmeticDecoderStats(1 << (symCodeLen + 1));
        }
    }

    int readUByte() {
        int c0 = this.curStr.getChar();
        if (c0 == -1) {
            return Integer.MAX_VALUE;
        }
        return c0;
    }

    int readByte() {
        int c0 = this.curStr.getChar();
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
        int c0 = this.curStr.getChar();
        if (c0 == -1 || (c1 = this.curStr.getChar()) == -1) {
            return Integer.MAX_VALUE;
        }
        return (c0 << 8) | c1;
    }

    int readULong() {
        int c1;
        int c2;
        int c3;
        int c0 = this.curStr.getChar();
        if (c0 == -1 || (c1 = this.curStr.getChar()) == -1 || (c2 = this.curStr.getChar()) == -1 || (c3 = this.curStr.getChar()) == -1) {
            return Integer.MAX_VALUE;
        }
        return (c0 << 24) | (c1 << 16) | (c2 << 8) | c3;
    }

    int readLong() {
        int c1;
        int c2;
        int c3;
        int c0 = this.curStr.getChar();
        if (c0 == -1 || (c1 = this.curStr.getChar()) == -1 || (c2 = this.curStr.getChar()) == -1 || (c3 = this.curStr.getChar()) == -1) {
            return Integer.MAX_VALUE;
        }
        int c = (c0 << 24) | (c1 << 16) | (c2 << 8) | c3;
        if ((c0 & 128) != 0) {
            return c | 0;
        }
        return c;
    }
}
