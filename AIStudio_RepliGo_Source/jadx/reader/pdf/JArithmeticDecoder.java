package com.cerience.reader.pdf;

import android.support.v4.internal.view.SupportMenu;
import android.support.v4.view.MotionEventCompat;
import com.google.common.base.Ascii;

/* JADX INFO: loaded from: classes.dex */
public class JArithmeticDecoder {
    private static final int aThreshold = 8388608;
    private static final int[] switchTab;

    /* JADX INFO: renamed from: a */
    int f100a;
    int buf0;
    int buf1;

    /* JADX INFO: renamed from: c */
    int f101c;

    /* JADX INFO: renamed from: ct */
    int f102ct;
    int prev;
    private static final int[] qeTab = {5636352, 3408128, 1573120, 704768, 336128, 139520, 5636352, 5505280, 4718848, 3670272, 3145984, 2359552, 1835264, 1442048, 5636352, 5505280, 5308672, 4718848, 3670272, 3408128, 3145984, 2621696, 2359552, 2228480, 1835264, 1573120, 1442048, 1310976, 1179904, 1114368, 704768, 639232, 565504, 336128, 278784, 172288, 139520, 82176, 69888, 34048, 18688, 9472, 5376, 2304, 1280, 256, 5636352};
    private static final byte[] nmpsTab = {1, 2, 3, 4, 5, 38, 7, 8, 9, 10, Ascii.f1134VT, Ascii.f1123FF, Ascii.f1121CR, Ascii.f1125GS, Ascii.f1130SI, Ascii.DLE, 17, Ascii.DC2, 19, Ascii.DC4, Ascii.NAK, Ascii.SYN, Ascii.ETB, Ascii.CAN, Ascii.f1122EM, Ascii.SUB, Ascii.ESC, Ascii.f1124FS, Ascii.f1125GS, Ascii.f1129RS, Ascii.f1133US, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 45, 46};
    private static final byte[] nlpsTab = {1, 6, 9, Ascii.f1123FF, Ascii.f1125GS, 33, 6, Ascii.f1131SO, Ascii.f1131SO, Ascii.f1131SO, 17, Ascii.DC2, Ascii.DC4, Ascii.NAK, Ascii.f1131SO, Ascii.f1131SO, Ascii.f1130SI, Ascii.DLE, 17, Ascii.DC2, 19, 19, Ascii.DC4, Ascii.NAK, Ascii.SYN, Ascii.ETB, Ascii.CAN, Ascii.f1122EM, Ascii.SUB, Ascii.ESC, Ascii.f1124FS, Ascii.f1125GS, Ascii.f1129RS, Ascii.f1133US, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 46};
    PDFStream str = null;
    int dataLen = 0;
    boolean limitStream = false;

    static {
        int[] iArr = new int[47];
        iArr[0] = 1;
        iArr[6] = 1;
        iArr[14] = 1;
        switchTab = iArr;
    }

    JArithmeticDecoder() {
    }

    void setStream(PDFStream strA) {
        this.str = strA;
        this.dataLen = 0;
        this.limitStream = false;
    }

    void setStream(PDFStream strA, int dataLenA) {
        this.str = strA;
        this.dataLen = dataLenA;
        this.limitStream = true;
    }

    int readByte() {
        if (this.limitStream) {
            this.dataLen--;
            if (this.dataLen < 0) {
                return MotionEventCompat.ACTION_MASK;
            }
        }
        return this.str.getChar();
    }

    void start() {
        this.buf0 = readByte();
        this.buf1 = readByte();
        this.f101c = (this.buf0 ^ MotionEventCompat.ACTION_MASK) << 8;
        byteIn();
        this.f101c <<= 7;
        this.f102ct -= 7;
        this.f100a = 8388608;
    }

    void restart(int dataLenA) {
        int oldDataLen = this.dataLen;
        this.dataLen = dataLenA;
        if (oldDataLen == -1) {
            this.buf1 = readByte();
        } else if (oldDataLen <= -2) {
            this.buf0 = readByte();
            this.buf1 = readByte();
        }
    }

    void cleanup() {
        if (this.limitStream) {
            while (this.dataLen > 0) {
                this.buf0 = this.buf1;
                this.buf1 = readByte();
            }
        }
    }

    int decodeBit(int context, JArithmeticDecoderStats stats) {
        int bit;
        int bit2;
        int iCX = stats.iCxTab[context];
        int mpsCX = stats.mpsCxTab[context];
        int qe = qeTab[iCX];
        this.f100a -= qe;
        if (this.f101c < this.f100a) {
            if (this.f100a >= 8388608) {
                return mpsCX;
            }
            if (this.f100a < qe) {
                bit2 = 1 - mpsCX;
                stats.iCxTab[context] = nlpsTab[iCX];
                if (switchTab[iCX] != 0) {
                    stats.mpsCxTab[context] = (byte) (1 - mpsCX);
                } else {
                    stats.mpsCxTab[context] = (byte) mpsCX;
                }
            } else {
                bit2 = mpsCX;
                stats.iCxTab[context] = nmpsTab[iCX];
                stats.mpsCxTab[context] = (byte) mpsCX;
            }
            do {
                if (this.f102ct == 0) {
                    byteIn();
                }
                this.f100a <<= 1;
                this.f101c <<= 1;
                this.f102ct--;
            } while (this.f100a < 8388608);
            return bit2;
        }
        this.f101c -= this.f100a;
        if (this.f100a < qe) {
            bit = mpsCX;
            stats.iCxTab[context] = nmpsTab[iCX];
            stats.mpsCxTab[context] = (byte) mpsCX;
        } else {
            bit = 1 - mpsCX;
            stats.iCxTab[context] = nlpsTab[iCX];
            if (switchTab[iCX] != 0) {
                stats.mpsCxTab[context] = (byte) (1 - mpsCX);
            } else {
                stats.mpsCxTab[context] = (byte) mpsCX;
            }
        }
        this.f100a = qe;
        do {
            if (this.f102ct == 0) {
                byteIn();
            }
            this.f100a <<= 1;
            this.f101c <<= 1;
            this.f102ct--;
        } while (this.f100a < 8388608);
        return bit;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v10 */
    /* JADX WARN: Type inference failed for: r12v0 */
    /* JADX WARN: Type inference failed for: r12v1, types: [int] */
    /* JADX WARN: Type inference failed for: r12v10, types: [int] */
    /* JADX WARN: Type inference failed for: r12v11, types: [int] */
    /* JADX WARN: Type inference failed for: r12v12, types: [int] */
    /* JADX WARN: Type inference failed for: r12v13 */
    /* JADX WARN: Type inference failed for: r12v14, types: [int] */
    /* JADX WARN: Type inference failed for: r12v15, types: [int] */
    /* JADX WARN: Type inference failed for: r12v16, types: [int] */
    /* JADX WARN: Type inference failed for: r12v17, types: [int] */
    /* JADX WARN: Type inference failed for: r12v2 */
    /* JADX WARN: Type inference failed for: r12v3, types: [int] */
    /* JADX WARN: Type inference failed for: r12v4, types: [int] */
    /* JADX WARN: Type inference failed for: r12v5, types: [int] */
    /* JADX WARN: Type inference failed for: r12v6 */
    /* JADX WARN: Type inference failed for: r12v7, types: [int] */
    /* JADX WARN: Type inference failed for: r12v8, types: [int] */
    /* JADX WARN: Type inference failed for: r12v9, types: [int] */
    /* JADX WARN: Type inference failed for: r16v0 */
    /* JADX WARN: Type inference failed for: r16v1 */
    /* JADX WARN: Type inference failed for: r16v2, types: [int] */
    /* JADX WARN: Type inference failed for: r16v3 */
    /* JADX WARN: Type inference failed for: r16v4 */
    /* JADX WARN: Type inference failed for: r16v6 */
    /* JADX WARN: Type inference failed for: r16v7 */
    /* JADX WARN: Type inference failed for: r18v1 */
    /* JADX WARN: Type inference failed for: r18v10 */
    /* JADX WARN: Type inference failed for: r18v11 */
    /* JADX WARN: Type inference failed for: r18v12 */
    /* JADX WARN: Type inference failed for: r18v2, types: [int] */
    /* JADX WARN: Type inference failed for: r18v3, types: [int] */
    /* JADX WARN: Type inference failed for: r18v4 */
    /* JADX WARN: Type inference failed for: r18v5, types: [short] */
    /* JADX WARN: Type inference failed for: r18v6, types: [int] */
    /* JADX WARN: Type inference failed for: r18v8, types: [short] */
    /* JADX WARN: Type inference failed for: r18v9 */
    /* JADX WARN: Type inference failed for: r21v1 */
    /* JADX WARN: Type inference failed for: r21v10 */
    /* JADX WARN: Type inference failed for: r21v11 */
    /* JADX WARN: Type inference failed for: r21v12 */
    /* JADX WARN: Type inference failed for: r21v2, types: [int] */
    /* JADX WARN: Type inference failed for: r21v6, types: [int] */
    /* JADX WARN: Type inference failed for: r21v8, types: [short] */
    /* JADX WARN: Type inference failed for: r21v9 */
    /* JADX WARN: Type inference failed for: r24v12, types: [int] */
    /* JADX WARN: Type inference failed for: r24v19, types: [int] */
    /* JADX WARN: Type inference failed for: r30v10 */
    /* JADX WARN: Type inference failed for: r30v16 */
    /* JADX WARN: Type inference failed for: r30v19 */
    /* JADX WARN: Type inference failed for: r30v3, types: [int] */
    /* JADX WARN: Type inference failed for: r30v4 */
    /* JADX WARN: Type inference failed for: r30v9, types: [int] */
    /* JADX WARN: Type inference failed for: r33v13, types: [int] */
    /* JADX WARN: Type inference failed for: r33v8, types: [int] */
    int decodeFastRuns(short[] sArr, short[] sArr2, short[] sArr3, int i, int i2, JArithmeticDecoderStats jArithmeticDecoderStats) {
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        byte[] bArr = jArithmeticDecoderStats.iCxTab;
        byte[] bArr2 = jArithmeticDecoderStats.mpsCxTab;
        int[] iArr = qeTab;
        if (i == 0) {
            i3 = 63470;
            i4 = 2048;
            i5 = 16;
            i6 = 2064;
            i7 = SupportMenu.USER_MASK;
        } else {
            i3 = 890;
            i4 = 128;
            i5 = 4;
            i6 = 132;
            i7 = 1023;
        }
        int i14 = 0;
        int i15 = 0;
        short s = sArr3[0];
        int i16 = 0;
        int i17 = 0;
        short s2 = sArr2[0];
        int i18 = 0;
        int i19 = 0;
        int i20 = 0;
        int i21 = i == 0 ? 3 : 2;
        int i22 = 0;
        short s3 = s;
        while (i22 < i21) {
            int i23 = i20 << 1;
            if (s3 == 0) {
                i14 = 1 - i14;
                i15++;
                s3 = sArr3[i15];
            }
            i20 = i23 | i14;
            i22++;
            s3--;
        }
        if (i == 0) {
            i8 = i20 << 3;
            i9 = 4;
        } else {
            i8 = i20 << 2;
            i9 = 3;
        }
        int i24 = 0;
        short s4 = s2;
        while (i24 < i9) {
            int i25 = i8 << 1;
            if (s4 == 0) {
                i16 = 1 - i16;
                i17++;
                s4 = sArr2[i17];
            }
            i8 = i25 | i16;
            i24++;
            s4--;
        }
        int i26 = i == 0 ? i8 << 4 : i8 << 2;
        int i27 = i2;
        int i28 = 0;
        ?? r18 = s4;
        ?? r21 = s3;
        while (i27 > 0) {
            ?? r16 = r21;
            ?? r17 = r16;
            if (r18 < r16) {
                r17 = r18;
            }
            int i29 = r17 == true ? 1 : 0;
            ?? r19 = r17;
            if (i29 > i27) {
                r19 = i27;
            }
            if (i14 == 0) {
                i10 = i16 == 0 ? 0 : i5;
            } else {
                i10 = i16 == 0 ? i4 : i6;
            }
            ?? r12 = r19;
            int i30 = i28;
            while (r12 > 0) {
                byte b = bArr[i26];
                byte b2 = bArr2[i26];
                int i31 = iArr[b];
                this.f100a -= i31;
                if (this.f101c < this.f100a && this.f100a >= 8388608) {
                    if (b2 == 0) {
                        if (i18 == 0) {
                            i19++;
                            r12--;
                            if (i26 == 0 && i10 == 0) {
                                while (r12 > 0) {
                                    int i32 = this.f100a - i31;
                                    if (this.f101c < i32 && i32 >= 8388608 && b2 == 0) {
                                        if (this.f101c < 8388608) {
                                            i12 = (this.f100a - 8388608) / i31;
                                        } else {
                                            i12 = ((this.f100a - this.f101c) - 1) / i31;
                                        }
                                        char c = i12 == true ? 1 : 0;
                                        ?? r30 = i12;
                                        if (c > r12) {
                                            r30 = r12;
                                        }
                                        this.f100a -= i31 * r30;
                                        i19 += r30;
                                        r12 -= r30;
                                    } else if (decodeBit(i26, jArithmeticDecoderStats) == 0) {
                                        i19++;
                                        r12--;
                                        byte b3 = bArr[0];
                                        b2 = bArr2[0];
                                        i31 = iArr[b3];
                                    } else {
                                        sArr[i30] = (short) i19;
                                        i30++;
                                        i18 = 1;
                                        i19 = 1;
                                        r12--;
                                        i26++;
                                        break;
                                    }
                                }
                            } else {
                                i26 = ((i26 << 1) & i3) | i10;
                            }
                        } else {
                            sArr[i30] = (short) i19;
                            i30++;
                            i18 = 0;
                            i19 = 1;
                            r12--;
                            i26 = ((i26 << 1) & i3) | i10;
                        }
                    } else if (i18 == 1) {
                        i19++;
                        r12--;
                        if (i26 == i7 && i10 == i6) {
                            while (r12 > 0) {
                                int i33 = this.f100a - i31;
                                if (this.f101c < i33 && i33 >= 8388608 && b2 == 1) {
                                    if (this.f101c < 8388608) {
                                        i13 = (this.f100a - 8388608) / i31;
                                    } else {
                                        i13 = ((this.f100a - this.f101c) - 1) / i31;
                                    }
                                    char c2 = i13 == true ? 1 : 0;
                                    ?? r31 = i13;
                                    if (c2 > r12) {
                                        r31 = r12;
                                    }
                                    this.f100a -= i31 * r31;
                                    i19 += r31;
                                    r12 -= r31;
                                } else if (decodeBit(i26, jArithmeticDecoderStats) == 1) {
                                    i19++;
                                    r12--;
                                    byte b4 = bArr[i26];
                                    b2 = bArr2[i26];
                                    i31 = iArr[b4];
                                } else {
                                    sArr[i30] = (short) i19;
                                    i30++;
                                    i18 = 0;
                                    i19 = 1;
                                    r12--;
                                    i26 = i7 & 65534;
                                    break;
                                }
                            }
                        } else {
                            i26 = (((i26 << 1) & i3) | i10) + 1;
                        }
                    } else {
                        sArr[i30] = (short) i19;
                        i30++;
                        i18 = 1;
                        i19 = 1;
                        r12--;
                        i26 = (((i26 << 1) & i3) | i10) + 1;
                    }
                } else {
                    if (this.f101c < this.f100a) {
                        if (this.f100a < i31) {
                            i11 = 1 - b2;
                            bArr[i26] = nlpsTab[b];
                            if (switchTab[b] != 0) {
                                bArr2[i26] = (byte) (1 - b2);
                            } else {
                                bArr2[i26] = b2;
                            }
                        } else {
                            i11 = b2;
                            bArr[i26] = nmpsTab[b];
                            bArr2[i26] = b2;
                        }
                        do {
                            if (this.f102ct == 0) {
                                byteIn();
                            }
                            this.f100a <<= 1;
                            this.f101c <<= 1;
                            this.f102ct--;
                        } while (this.f100a < 8388608);
                    } else {
                        this.f101c -= this.f100a;
                        if (this.f100a < i31) {
                            i11 = b2;
                            bArr[i26] = nmpsTab[b];
                            bArr2[i26] = b2;
                        } else {
                            i11 = 1 - b2;
                            bArr[i26] = nlpsTab[b];
                            if (switchTab[b] != 0) {
                                bArr2[i26] = (byte) (1 - b2);
                            } else {
                                bArr2[i26] = b2;
                            }
                        }
                        this.f100a = i31;
                        do {
                            if (this.f102ct == 0) {
                                byteIn();
                            }
                            this.f100a <<= 1;
                            this.f101c <<= 1;
                            this.f102ct--;
                        } while (this.f100a < 8388608);
                    }
                    if (i11 == i18) {
                        i19++;
                    } else {
                        sArr[i30] = (short) i19;
                        i30++;
                        i18 = i11;
                        i19 = 1;
                    }
                    r12--;
                    i26 = (((i26 << 1) & i3) | i10) + i11;
                }
            }
            int i34 = r21 - r19;
            int i35 = i34;
            if (i34 == 0) {
                i14 = 1 - i14;
                i15++;
                i35 = sArr3[i15];
            }
            short s5 = r18 - r19;
            if (s5 == 0) {
                i16 = 1 - i16;
                i17++;
                s5 = sArr2[i17];
            }
            i27 -= r19;
            i28 = i30;
            r18 = s5;
            r21 = i35;
        }
        if (i18 == 0) {
            int i36 = i28 + 1;
            sArr[i28] = (short) (i19 + 8);
            return i36;
        }
        int i37 = i28 + 1;
        sArr[i28] = (short) i19;
        sArr[i37] = 8;
        return i37;
    }

    int decodeByte(int context, JArithmeticDecoderStats stats) {
        int bite = 0;
        for (int i = 0; i < 8; i++) {
            bite = (bite << 1) | decodeBit(context, stats);
        }
        return bite;
    }

    int decodeInt(JArithmeticDecoderStats stats) {
        long v;
        this.prev = 1;
        int s = decodeIntBit(stats);
        if (decodeIntBit(stats) != 0) {
            if (decodeIntBit(stats) != 0) {
                if (decodeIntBit(stats) != 0) {
                    if (decodeIntBit(stats) != 0) {
                        if (decodeIntBit(stats) != 0) {
                            long v2 = 0;
                            for (int i = 0; i < 32; i++) {
                                v2 = (v2 << 1) | ((long) decodeIntBit(stats));
                            }
                            v = v2 + 4436;
                        } else {
                            long v3 = 0;
                            for (int i2 = 0; i2 < 12; i2++) {
                                v3 = (v3 << 1) | ((long) decodeIntBit(stats));
                            }
                            v = v3 + 340;
                        }
                    } else {
                        long v4 = 0;
                        for (int i3 = 0; i3 < 8; i3++) {
                            v4 = (v4 << 1) | ((long) decodeIntBit(stats));
                        }
                        v = v4 + 84;
                    }
                } else {
                    long v5 = 0;
                    for (int i4 = 0; i4 < 6; i4++) {
                        v5 = (v5 << 1) | ((long) decodeIntBit(stats));
                    }
                    v = v5 + 20;
                }
            } else {
                long v6 = decodeIntBit(stats);
                v = ((((((v6 << 1) | ((long) decodeIntBit(stats))) << 1) | ((long) decodeIntBit(stats))) << 1) | ((long) decodeIntBit(stats))) + 4;
            }
        } else {
            long v7 = decodeIntBit(stats);
            v = (v7 << 1) | ((long) decodeIntBit(stats));
        }
        if (s == 0) {
            int x = (int) v;
            return x;
        }
        if (v == 0) {
            return Integer.MAX_VALUE;
        }
        return -((int) v);
    }

    int decodeIntBit(JArithmeticDecoderStats stats) {
        int bit = decodeBit(this.prev, stats);
        if (this.prev < 256) {
            this.prev = (this.prev << 1) | bit;
        } else {
            this.prev = (((this.prev << 1) | bit) & 511) | 256;
        }
        return bit;
    }

    int decodeIAID(int codeLen, JArithmeticDecoderStats stats) {
        this.prev = 1;
        for (int i = 0; i < codeLen; i++) {
            int bit = decodeBit(this.prev, stats);
            this.prev = (this.prev << 1) | bit;
        }
        return this.prev - (1 << codeLen);
    }

    void byteIn() {
        if (this.buf0 == 255) {
            if (this.buf1 > 143) {
                this.f102ct = 8;
                return;
            }
            this.buf0 = this.buf1;
            this.buf1 = readByte();
            this.f101c = (this.f101c + 254) - (this.buf0 << 1);
            this.f102ct = 7;
            return;
        }
        this.buf0 = this.buf1;
        this.buf1 = readByte();
        this.f101c = (this.f101c + MotionEventCompat.ACTION_MASK) - this.buf0;
        this.f102ct = 8;
    }
}
