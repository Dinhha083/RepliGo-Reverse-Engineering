package com.cerience.reader.pdf;

import android.support.v4.internal.view.SupportMenu;
import android.support.v4.view.MotionEventCompat;

/* JADX INFO: loaded from: classes.dex */
class CCITTFaxStream extends FilterStream {
    public static final short ccittEOL = -2;
    public static final int twoDimHoriz = 1;
    public static final int twoDimPass = 0;
    public static final int twoDimVert0 = 2;
    public static final int twoDimVertL1 = 4;
    public static final int twoDimVertL2 = 6;
    public static final int twoDimVertL3 = 8;
    public static final int twoDimVertR1 = 3;
    public static final int twoDimVertR2 = 5;
    public static final int twoDimVertR3 = 7;

    /* JADX INFO: renamed from: a0 */
    private int f34a0;

    /* JADX INFO: renamed from: b1 */
    private int f35b1;
    private boolean black;
    private int buf;
    private boolean byteAlign;
    private short[] codingLine;
    private int columns;
    private int encoding;
    private boolean endOfBlock;
    private boolean endOfLine;
    private boolean eof;
    private int inputBits;
    private int inputBuf;
    private boolean nextLine2D;
    private int outputBits;
    private short[] refLine;
    private int row;
    private int rows;
    public static final short[][] twoDimTab1 = {new short[]{-1, -1}, new short[]{-1, -1}, new short[]{7, 8}, new short[]{7, 7}, new short[]{6, 6}, new short[]{6, 6}, new short[]{6, 5}, new short[]{6, 5}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{4, 0}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{3, 3}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 2}};
    public static final short[][] whiteTab1 = {new short[]{-1, -1}, new short[]{12, -2}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{11, 1792}, new short[]{11, 1792}, new short[]{12, 1984}, new short[]{12, 2048}, new short[]{12, 2112}, new short[]{12, 2176}, new short[]{12, 2240}, new short[]{12, 2304}, new short[]{11, 1856}, new short[]{11, 1856}, new short[]{11, 1920}, new short[]{11, 1920}, new short[]{12, 2368}, new short[]{12, 2432}, new short[]{12, 2496}, new short[]{12, 2560}};
    public static final short[][] whiteTab2 = {new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{8, 29}, new short[]{8, 29}, new short[]{8, 30}, new short[]{8, 30}, new short[]{8, 45}, new short[]{8, 45}, new short[]{8, 46}, new short[]{8, 46}, new short[]{7, 22}, new short[]{7, 22}, new short[]{7, 22}, new short[]{7, 22}, new short[]{7, 23}, new short[]{7, 23}, new short[]{7, 23}, new short[]{7, 23}, new short[]{8, 47}, new short[]{8, 47}, new short[]{8, 48}, new short[]{8, 48}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{6, 13}, new short[]{7, 20}, new short[]{7, 20}, new short[]{7, 20}, new short[]{7, 20}, new short[]{8, 33}, new short[]{8, 33}, new short[]{8, 34}, new short[]{8, 34}, new short[]{8, 35}, new short[]{8, 35}, new short[]{8, 36}, new short[]{8, 36}, new short[]{8, 37}, new short[]{8, 37}, new short[]{8, 38}, new short[]{8, 38}, new short[]{7, 19}, new short[]{7, 19}, new short[]{7, 19}, new short[]{7, 19}, new short[]{8, 31}, new short[]{8, 31}, new short[]{8, 32}, new short[]{8, 32}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 1}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{6, 12}, new short[]{8, 53}, new short[]{8, 53}, new short[]{8, 54}, new short[]{8, 54}, new short[]{7, 26}, new short[]{7, 26}, new short[]{7, 26}, new short[]{7, 26}, new short[]{8, 39}, new short[]{8, 39}, new short[]{8, 40}, new short[]{8, 40}, new short[]{8, 41}, new short[]{8, 41}, new short[]{8, 42}, new short[]{8, 42}, new short[]{8, 43}, new short[]{8, 43}, new short[]{8, 44}, new short[]{8, 44}, new short[]{7, 21}, new short[]{7, 21}, new short[]{7, 21}, new short[]{7, 21}, new short[]{7, 28}, new short[]{7, 28}, new short[]{7, 28}, new short[]{7, 28}, new short[]{8, 61}, new short[]{8, 61}, new short[]{8, 62}, new short[]{8, 62}, new short[]{8, 63}, new short[]{8, 63}, new short[]{8, 0}, new short[]{8, 0}, new short[]{8, 320}, new short[]{8, 320}, new short[]{8, 384}, new short[]{8, 384}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 10}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{5, 11}, new short[]{7, 27}, new short[]{7, 27}, new short[]{7, 27}, new short[]{7, 27}, new short[]{8, 59}, new short[]{8, 59}, new short[]{8, 60}, new short[]{8, 60}, new short[]{9, 1472}, new short[]{9, 1536}, new short[]{9, 1600}, new short[]{9, 1728}, new short[]{7, 18}, new short[]{7, 18}, new short[]{7, 18}, new short[]{7, 18}, new short[]{7, 24}, new short[]{7, 24}, new short[]{7, 24}, new short[]{7, 24}, new short[]{8, 49}, new short[]{8, 49}, new short[]{8, 50}, new short[]{8, 50}, new short[]{8, 51}, new short[]{8, 51}, new short[]{8, 52}, new short[]{8, 52}, new short[]{7, 25}, new short[]{7, 25}, new short[]{7, 25}, new short[]{7, 25}, new short[]{8, 55}, new short[]{8, 55}, new short[]{8, 56}, new short[]{8, 56}, new short[]{8, 57}, new short[]{8, 57}, new short[]{8, 58}, new short[]{8, 58}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 192}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{6, 1664}, new short[]{8, 448}, new short[]{8, 448}, new short[]{8, 512}, new short[]{8, 512}, new short[]{9, 704}, new short[]{9, 768}, new short[]{8, 640}, new short[]{8, 640}, new short[]{8, 576}, new short[]{8, 576}, new short[]{9, 832}, new short[]{9, 896}, new short[]{9, 960}, new short[]{9, 1024}, new short[]{9, 1088}, new short[]{9, 1152}, new short[]{9, 1216}, new short[]{9, 1280}, new short[]{9, 1344}, new short[]{9, 1408}, new short[]{7, 256}, new short[]{7, 256}, new short[]{7, 256}, new short[]{7, 256}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 2}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{4, 3}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 128}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 8}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{5, 9}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 16}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{6, 17}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 4}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 14}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{6, 15}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{5, 64}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}, new short[]{4, 7}};
    public static final short[][] blackTab1 = {new short[]{-1, -1}, new short[]{-1, -1}, new short[]{12, -2}, new short[]{12, -2}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{11, 1792}, new short[]{11, 1792}, new short[]{11, 1792}, new short[]{11, 1792}, new short[]{12, 1984}, new short[]{12, 1984}, new short[]{12, 2048}, new short[]{12, 2048}, new short[]{12, 2112}, new short[]{12, 2112}, new short[]{12, 2176}, new short[]{12, 2176}, new short[]{12, 2240}, new short[]{12, 2240}, new short[]{12, 2304}, new short[]{12, 2304}, new short[]{11, 1856}, new short[]{11, 1856}, new short[]{11, 1856}, new short[]{11, 1856}, new short[]{11, 1920}, new short[]{11, 1920}, new short[]{11, 1920}, new short[]{11, 1920}, new short[]{12, 2368}, new short[]{12, 2368}, new short[]{12, 2432}, new short[]{12, 2432}, new short[]{12, 2496}, new short[]{12, 2496}, new short[]{12, 2560}, new short[]{12, 2560}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{10, 18}, new short[]{12, 52}, new short[]{12, 52}, new short[]{13, 640}, new short[]{13, 704}, new short[]{13, 768}, new short[]{13, 832}, new short[]{12, 55}, new short[]{12, 55}, new short[]{12, 56}, new short[]{12, 56}, new short[]{13, 1280}, new short[]{13, 1344}, new short[]{13, 1408}, new short[]{13, 1472}, new short[]{12, 59}, new short[]{12, 59}, new short[]{12, 60}, new short[]{12, 60}, new short[]{13, 1536}, new short[]{13, 1600}, new short[]{11, 24}, new short[]{11, 24}, new short[]{11, 24}, new short[]{11, 24}, new short[]{11, 25}, new short[]{11, 25}, new short[]{11, 25}, new short[]{11, 25}, new short[]{13, 1664}, new short[]{13, 1728}, new short[]{12, 320}, new short[]{12, 320}, new short[]{12, 384}, new short[]{12, 384}, new short[]{12, 448}, new short[]{12, 448}, new short[]{13, 512}, new short[]{13, 576}, new short[]{12, 53}, new short[]{12, 53}, new short[]{12, 54}, new short[]{12, 54}, new short[]{13, 896}, new short[]{13, 960}, new short[]{13, 1024}, new short[]{13, 1088}, new short[]{13, 1152}, new short[]{13, 1216}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}, new short[]{10, 64}};
    public static final short[][] blackTab2 = {new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{8, 13}, new short[]{11, 23}, new short[]{11, 23}, new short[]{12, 50}, new short[]{12, 51}, new short[]{12, 44}, new short[]{12, 45}, new short[]{12, 46}, new short[]{12, 47}, new short[]{12, 57}, new short[]{12, 58}, new short[]{12, 61}, new short[]{12, 256}, new short[]{10, 16}, new short[]{10, 16}, new short[]{10, 16}, new short[]{10, 16}, new short[]{10, 17}, new short[]{10, 17}, new short[]{10, 17}, new short[]{10, 17}, new short[]{12, 48}, new short[]{12, 49}, new short[]{12, 62}, new short[]{12, 63}, new short[]{12, 30}, new short[]{12, 31}, new short[]{12, 32}, new short[]{12, 33}, new short[]{12, 40}, new short[]{12, 41}, new short[]{11, 22}, new short[]{11, 22}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{8, 14}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 10}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{7, 11}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{9, 15}, new short[]{12, 128}, new short[]{12, 192}, new short[]{12, 26}, new short[]{12, 27}, new short[]{12, 28}, new short[]{12, 29}, new short[]{11, 19}, new short[]{11, 19}, new short[]{11, 20}, new short[]{11, 20}, new short[]{12, 34}, new short[]{12, 35}, new short[]{12, 36}, new short[]{12, 37}, new short[]{12, 38}, new short[]{12, 39}, new short[]{11, 21}, new short[]{11, 21}, new short[]{12, 42}, new short[]{12, 43}, new short[]{10, 0}, new short[]{10, 0}, new short[]{10, 0}, new short[]{10, 0}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}, new short[]{7, 12}};
    public static final short[][] blackTab3 = {new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{-1, -1}, new short[]{6, 9}, new short[]{6, 8}, new short[]{5, 7}, new short[]{5, 7}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 6}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{4, 5}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 1}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{3, 4}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 3}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}, new short[]{2, 2}};

    CCITTFaxStream(PDFStream strA, int encodingA, boolean endOfLineA, boolean byteAlignA, int columnsA, int rowsA, boolean endOfBlockA, boolean blackA) {
        super(strA);
        this.encoding = encodingA;
        this.endOfLine = endOfLineA;
        this.byteAlign = byteAlignA;
        this.columns = columnsA;
        if (this.columns < 1) {
            this.columns = 1;
        }
        if (this.columns + 4 <= 0) {
            this.columns = 2147483643;
        }
        this.rows = rowsA;
        this.endOfBlock = endOfBlockA;
        this.black = blackA;
        this.refLine = new short[this.columns + 3];
        this.codingLine = new short[this.columns + 2];
        this.eof = false;
        this.row = 0;
        this.nextLine2D = this.encoding < 0;
        this.inputBits = 0;
        this.codingLine[0] = 0;
        short[] sArr = this.codingLine;
        short[] sArr2 = this.codingLine;
        short s = (short) this.columns;
        sArr2[2] = s;
        sArr[1] = s;
        this.f34a0 = 1;
        this.buf = -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        int code1;
        this.str.reset();
        this.eof = false;
        this.row = 0;
        this.nextLine2D = this.encoding < 0;
        this.inputBits = 0;
        this.codingLine[0] = 0;
        this.codingLine[1] = (short) this.columns;
        this.f34a0 = 1;
        this.buf = -1;
        while (true) {
            code1 = lookBits(12);
            if (code1 != 0) {
                break;
            } else {
                eatBits(1);
            }
        }
        if (code1 == 1) {
            eatBits(12);
        }
        if (this.encoding > 0) {
            this.nextLine2D = lookBits(1) == 0;
            eatBits(1);
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int c = lookChar();
        this.buf = -1;
        return c;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        int ret;
        if (this.eof && this.codingLine[this.f34a0] >= this.columns) {
            return -1;
        }
        if (this.codingLine[this.f34a0] >= this.columns) {
            getNextRow();
            this.row++;
            this.f34a0 = 0;
            this.outputBits = this.codingLine[1] - this.codingLine[0];
            if (this.outputBits == 0) {
                this.f34a0 = 1;
                this.outputBits = this.codingLine[2] - this.codingLine[1];
            }
        }
        if (this.outputBits >= 8) {
            ret = (this.f34a0 & 1) == 0 ? 255 : 0;
            int i = this.outputBits - 8;
            this.outputBits = i;
            if (i == 0) {
                this.f34a0++;
                if (this.codingLine[this.f34a0] < this.columns) {
                    this.outputBits = this.codingLine[this.f34a0 + 1] - this.codingLine[this.f34a0];
                }
            }
        } else {
            int bits = 8;
            ret = 0;
            do {
                if (this.outputBits > bits) {
                    int i2 = bits;
                    bits = 0;
                    if ((this.f34a0 & 1) == 0) {
                        ret |= MotionEventCompat.ACTION_MASK >>> (8 - i2);
                    }
                    this.outputBits -= i2;
                } else {
                    int i3 = this.outputBits;
                    bits -= this.outputBits;
                    if ((this.f34a0 & 1) == 0) {
                        ret |= (MotionEventCompat.ACTION_MASK >>> (8 - i3)) << bits;
                    }
                    this.outputBits = 0;
                    this.f34a0++;
                    if (this.codingLine[this.f34a0] < this.columns) {
                        this.outputBits = this.codingLine[this.f34a0 + 1] - this.codingLine[this.f34a0];
                    }
                }
                if (bits <= 0) {
                    break;
                }
            } while (this.codingLine[this.f34a0] < this.columns);
        }
        if (this.black) {
            ret ^= MotionEventCompat.ACTION_MASK;
        }
        this.buf = ret;
        return this.buf;
    }

    int readRunLine(short[] buf) {
        int numberLocs;
        if (!this.eof && (numberLocs = getNextRow()) != -1) {
            this.row++;
            System.arraycopy(this.codingLine, 0, buf, 0, numberLocs);
            return numberLocs;
        }
        return -1;
    }

    int getNextRow() {
        short code1;
        short code3;
        short code4;
        short code2;
        short code5;
        short code6;
        short code7;
        short code8;
        boolean err = false;
        if (this.nextLine2D) {
            int i = 0;
            while (this.codingLine[i] < this.columns) {
                this.refLine[i] = this.codingLine[i];
                i++;
            }
            short[] sArr = this.refLine;
            short s = (short) this.columns;
            this.refLine[i + 1] = s;
            sArr[i] = s;
            this.f35b1 = 1;
            short[] sArr2 = this.codingLine;
            this.f34a0 = 0;
            short a0New = 0;
            sArr2[0] = 0;
            do {
                code1 = getTwoDimCode();
                switch (code1) {
                    case -1:
                        this.eof = true;
                        short[] sArr3 = this.codingLine;
                        this.f34a0 = 0;
                        sArr3[0] = (short) this.columns;
                        return -1;
                    case 0:
                        if (this.refLine[this.f35b1] < this.columns) {
                            a0New = this.refLine[this.f35b1 + 1];
                            this.f35b1 += 2;
                        }
                        break;
                    case 1:
                        if ((this.f34a0 & 1) == 0) {
                            code2 = 0;
                            code1 = 0;
                            do {
                                code7 = getWhiteCode();
                                code1 = (short) (code1 + code7);
                            } while (code7 >= 64);
                            do {
                                code8 = getBlackCode();
                                code2 = (short) (code2 + code8);
                            } while (code8 >= 64);
                        } else {
                            code2 = 0;
                            code1 = 0;
                            do {
                                code5 = getBlackCode();
                                code1 = (short) (code1 + code5);
                            } while (code5 >= 64);
                            do {
                                code6 = getWhiteCode();
                                code2 = (short) (code2 + code6);
                            } while (code6 >= 64);
                        }
                        if (code1 > 0 || code2 > 0) {
                            if (a0New + code1 <= this.columns) {
                                this.codingLine[this.f34a0 + 1] = (short) (a0New + code1);
                            } else {
                                this.codingLine[this.f34a0 + 1] = (short) this.columns;
                            }
                            this.f34a0++;
                            if (this.codingLine[this.f34a0] + code2 <= this.columns) {
                                this.codingLine[this.f34a0 + 1] = (short) (this.codingLine[this.f34a0] + code2);
                            } else {
                                this.codingLine[this.f34a0 + 1] = (short) this.columns;
                            }
                            this.f34a0++;
                            a0New = this.codingLine[this.f34a0];
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        }
                        break;
                    case 2:
                        if (this.refLine[this.f35b1] < this.columns) {
                            short[] sArr4 = this.codingLine;
                            int i2 = this.f34a0 + 1;
                            this.f34a0 = i2;
                            a0New = this.refLine[this.f35b1];
                            sArr4[i2] = a0New;
                            this.f35b1++;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        } else {
                            short[] sArr5 = this.codingLine;
                            int i3 = this.f34a0 + 1;
                            this.f34a0 = i3;
                            a0New = (short) this.columns;
                            sArr5[i3] = a0New;
                        }
                        break;
                    case 3:
                        if (this.refLine[this.f35b1] + 1 < this.columns) {
                            short[] sArr6 = this.codingLine;
                            int i4 = this.f34a0 + 1;
                            this.f34a0 = i4;
                            a0New = (short) (this.refLine[this.f35b1] + 1);
                            sArr6[i4] = a0New;
                            this.f35b1++;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        } else {
                            short[] sArr7 = this.codingLine;
                            int i5 = this.f34a0 + 1;
                            this.f34a0 = i5;
                            a0New = (short) this.columns;
                            sArr7[i5] = a0New;
                        }
                        break;
                    case 4:
                        if (this.refLine[this.f35b1] - 1 > a0New || (this.f34a0 == 0 && this.refLine[this.f35b1] == 1)) {
                            short[] sArr8 = this.codingLine;
                            int i6 = this.f34a0 + 1;
                            this.f34a0 = i6;
                            a0New = (short) (this.refLine[this.f35b1] - 1);
                            sArr8[i6] = a0New;
                            this.f35b1--;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        }
                        break;
                    case 5:
                        if (this.refLine[this.f35b1] + 2 < this.columns) {
                            short[] sArr9 = this.codingLine;
                            int i7 = this.f34a0 + 1;
                            this.f34a0 = i7;
                            a0New = (short) (this.refLine[this.f35b1] + 2);
                            sArr9[i7] = a0New;
                            this.f35b1++;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        } else {
                            short[] sArr10 = this.codingLine;
                            int i8 = this.f34a0 + 1;
                            this.f34a0 = i8;
                            a0New = (short) this.columns;
                            sArr10[i8] = a0New;
                        }
                        break;
                    case 6:
                        if (this.refLine[this.f35b1] - 2 > a0New || (this.f34a0 == 0 && this.refLine[this.f35b1] == 2)) {
                            short[] sArr11 = this.codingLine;
                            int i9 = this.f34a0 + 1;
                            this.f34a0 = i9;
                            a0New = (short) (this.refLine[this.f35b1] - 2);
                            sArr11[i9] = a0New;
                            this.f35b1--;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        }
                        break;
                    case 7:
                        if (this.refLine[this.f35b1] + 3 < this.columns) {
                            short[] sArr12 = this.codingLine;
                            int i10 = this.f34a0 + 1;
                            this.f34a0 = i10;
                            a0New = (short) (this.refLine[this.f35b1] + 3);
                            sArr12[i10] = a0New;
                            this.f35b1++;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        } else {
                            short[] sArr13 = this.codingLine;
                            int i11 = this.f34a0 + 1;
                            this.f34a0 = i11;
                            a0New = (short) this.columns;
                            sArr13[i11] = a0New;
                        }
                        break;
                    case 8:
                        if (this.refLine[this.f35b1] - 3 > a0New || (this.f34a0 == 0 && this.refLine[this.f35b1] == 3)) {
                            short[] sArr14 = this.codingLine;
                            int i12 = this.f34a0 + 1;
                            this.f34a0 = i12;
                            a0New = (short) (this.refLine[this.f35b1] - 3);
                            sArr14[i12] = a0New;
                            this.f35b1--;
                            while (this.refLine[this.f35b1] <= a0New && this.refLine[this.f35b1] < this.columns) {
                                this.f35b1 += 2;
                            }
                        }
                        break;
                    default:
                        PDFError.error(getPos(), "Bad 2D code " + Integer.toHexString(code1) + " in CCITTFax stream");
                        err = true;
                        break;
                }
            } while (this.codingLine[this.f34a0] < this.columns);
        } else {
            short[] sArr15 = this.codingLine;
            this.f34a0 = 0;
            sArr15[0] = 0;
            do {
                code1 = 0;
                do {
                    code3 = getWhiteCode();
                    code1 = (short) (code1 + code3);
                } while (code3 >= 64);
                this.codingLine[this.f34a0 + 1] = (short) (this.codingLine[this.f34a0] + code1);
                this.f34a0++;
                if (this.codingLine[this.f34a0] >= this.columns) {
                    break;
                }
                short code9 = 0;
                do {
                    code4 = getBlackCode();
                    code9 = (short) (code9 + code4);
                } while (code4 >= 64);
                this.codingLine[this.f34a0 + 1] = (short) (this.codingLine[this.f34a0] + code9);
                this.f34a0++;
            } while (this.codingLine[this.f34a0] < this.columns);
        }
        if (this.codingLine[this.f34a0] != this.columns) {
            PDFError.error(getPos(), "CCITTFax row is wrong length (" + ((int) this.codingLine[this.f34a0]) + ")");
            while (this.codingLine[this.f34a0] > this.columns) {
                this.f34a0--;
            }
            short[] sArr16 = this.codingLine;
            int i13 = this.f34a0 + 1;
            this.f34a0 = i13;
            sArr16[i13] = (short) this.columns;
            err = true;
        }
        if (this.byteAlign) {
            this.inputBits &= -8;
        }
        boolean gotEOL = false;
        if (!this.endOfBlock && this.row == this.rows - 1) {
            this.eof = true;
        } else {
            code1 = lookBits(12);
            while (code1 == 0) {
                eatBits(1);
                code1 = lookBits(12);
            }
            if (code1 == 1) {
                eatBits(12);
                gotEOL = true;
            } else if (code1 == -1) {
                this.eof = true;
            }
        }
        if (!this.eof && this.encoding > 0) {
            this.nextLine2D = lookBits(1) == 0;
            eatBits(1);
        }
        if (this.endOfBlock && gotEOL) {
            short code10 = lookBits(12);
            if (code10 == 1) {
                eatBits(12);
                if (this.encoding > 0) {
                    lookBits(1);
                    eatBits(1);
                }
                if (this.encoding >= 0) {
                    for (int i14 = 0; i14 < 4; i14++) {
                        short code11 = lookBits(12);
                        if (code11 != 1) {
                            PDFError.error(getPos(), "Bad RTC code in CCITTFax stream");
                        }
                        eatBits(12);
                        if (this.encoding > 0) {
                            lookBits(1);
                            eatBits(1);
                        }
                    }
                }
                this.eof = true;
            }
        } else if (err && this.endOfLine) {
            while (code1 != -1) {
                eatBits(1);
                code1 = lookBits(13);
                if ((code1 >> 1) == 1) {
                    eatBits(12);
                    if (this.encoding > 0) {
                        eatBits(1);
                        this.nextLine2D = (code1 & 1) == 0;
                    }
                }
            }
            this.eof = true;
            return -1;
        }
        return this.f34a0 + 1;
    }

    private short getTwoDimCode() {
        short code = 0;
        if (this.endOfBlock) {
            code = lookBits(7);
            if (twoDimTab1[code][0] > 0) {
                eatBits(twoDimTab1[code][0]);
                return twoDimTab1[code][1];
            }
        } else {
            for (int n = 1; n <= 7; n++) {
                code = lookBits(n);
                if (n < 7) {
                    code = (short) (code << (7 - n));
                }
                if (twoDimTab1[code][0] == n) {
                    eatBits(n);
                    return twoDimTab1[code][1];
                }
            }
        }
        PDFError.error(getPos(), "Bad two dim code (" + Integer.toHexString(code) + ") in CCITTFax stream");
        return (short) -1;
    }

    private short getWhiteCode() {
        short s;
        short s2;
        short code = 0;
        if (this.endOfBlock) {
            code = lookBits(12);
            if ((code >> 5) == 0) {
                s = whiteTab1[code][0];
                s2 = whiteTab1[code][1];
            } else {
                s = whiteTab2[code >> 3][0];
                s2 = whiteTab2[code >> 3][1];
            }
            if (s > 0) {
                eatBits(s);
                return s2;
            }
        } else {
            for (int n = 1; n <= 9; n++) {
                code = lookBits(n);
                if (n < 9) {
                    code = (short) (code << (9 - n));
                }
                if (whiteTab2[code][0] == n) {
                    eatBits(n);
                    return whiteTab2[code][1];
                }
            }
            for (int n2 = 11; n2 <= 12; n2++) {
                code = lookBits(n2);
                if (n2 < 12) {
                    code = (short) (code << (12 - n2));
                }
                if (whiteTab1[code][0] == n2) {
                    eatBits(n2);
                    return whiteTab1[code][1];
                }
            }
        }
        PDFError.error(getPos(), "Bad white code (" + Integer.toHexString(code) + ") in CCITTFax stream");
        eatBits(1);
        return (short) 1;
    }

    private short getBlackCode() {
        short s;
        short s2;
        short code = 0;
        if (this.endOfBlock) {
            code = lookBits(13);
            if ((code >> 7) == 0) {
                s = blackTab1[code][0];
                s2 = blackTab1[code][1];
            } else if ((code >> 9) == 0) {
                s = blackTab2[(code >> 1) - 64][0];
                s2 = blackTab2[(code >> 1) - 64][1];
            } else {
                s = blackTab3[code >> 7][0];
                s2 = blackTab3[code >> 7][1];
            }
            if (s > 0) {
                eatBits(s);
                return s2;
            }
        } else {
            for (int n = 2; n <= 6; n++) {
                code = lookBits(n);
                if (n < 6) {
                    code = (short) (code << (6 - n));
                }
                if (blackTab3[code][0] == n) {
                    eatBits(n);
                    return blackTab3[code][1];
                }
            }
            for (int n2 = 7; n2 <= 12; n2++) {
                code = lookBits(n2);
                if (n2 < 12) {
                    code = (short) (code << (12 - n2));
                }
                if (code >= 64 && blackTab2[code - 64][0] == n2) {
                    eatBits(n2);
                    return blackTab2[code - 64][1];
                }
            }
            for (int n3 = 10; n3 <= 13; n3++) {
                code = lookBits(n3);
                if (n3 < 13) {
                    code = (short) (code << (13 - n3));
                }
                if (blackTab1[code][0] == n3) {
                    eatBits(n3);
                    return blackTab1[code][1];
                }
            }
        }
        PDFError.error(getPos(), "Bad black code (" + Integer.toHexString(code) + ") in CCITTFax stream");
        eatBits(1);
        return (short) 1;
    }

    short lookBits(int n) {
        while (this.inputBits < n) {
            int c = this.str.getChar();
            if (c == -1) {
                if (this.inputBits != 0) {
                    return (short) ((this.inputBuf << (n - this.inputBits)) & (SupportMenu.USER_MASK >>> (16 - n)));
                }
                return (short) -1;
            }
            this.inputBuf = (this.inputBuf << 8) + c;
            this.inputBits += 8;
        }
        return (short) ((this.inputBuf >>> (this.inputBits - n)) & (SupportMenu.USER_MASK >>> (16 - n)));
    }

    void eatBits(int n) {
        int i = this.inputBits - n;
        this.inputBits = i;
        if (i < 0) {
            this.inputBits = 0;
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel >= 2 && (s = this.str.getPSFilter(psLevel, indent)) != null) {
            String s2 = String.valueOf(s) + indent + "<< ";
            if (this.encoding != 0) {
                s2 = String.valueOf(s2) + "/K " + this.encoding + " ";
            }
            if (this.endOfLine) {
                s2 = String.valueOf(s2) + "/EndOfLine true ";
            }
            if (this.byteAlign) {
                s2 = String.valueOf(s2) + "/EncodedByteAlign true ";
            }
            String s3 = String.valueOf(s2) + "/Columns " + this.columns + " ";
            if (this.rows != 0) {
                s3 = String.valueOf(s3) + "/Rows " + this.rows + " ";
            }
            if (!this.endOfBlock) {
                s3 = String.valueOf(s3) + "/EndOfBlock false ";
            }
            if (this.black) {
                s3 = String.valueOf(s3) + "/BlackIs1 true ";
            }
            return String.valueOf(s3) + ">> /CCITTFaxDecode filter\n";
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }

    boolean getBlackIs1() {
        return this.black;
    }

    int getColumns() {
        return this.columns;
    }

    int getEncoding() {
        return this.encoding;
    }

    int getRows() {
        return this.rows;
    }
}
