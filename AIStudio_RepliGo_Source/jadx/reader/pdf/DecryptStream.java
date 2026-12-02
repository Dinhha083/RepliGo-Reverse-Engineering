package com.cerience.reader.pdf;

import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.widget.ExploreByTouchHelper;
import com.dropbox.client2.exception.DropboxServerException;
import com.google.android.gms.location.LocationRequest;
import com.google.api.client.http.HttpStatusCodes;
import com.google.common.primitives.Ints;
import com.google.common.primitives.UnsignedBytes;
import java.io.ByteArrayOutputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class DecryptStream extends FilterStream {
    static final int cryptAES = 1;
    static final int cryptRC4 = 0;
    private DecryptAESState aesState;
    private int algo;
    byte[] cryptBuf;
    int cryptPtr;
    private boolean encrypting;
    private byte[] objKey;
    private int objKeyLength;
    private DecryptRC4State rc4State;
    private static final int[] sbox = {99, 124, 119, 123, 242, 107, 111, 197, 48, 1, 103, 43, 254, 215, 171, 118, 202, TransportMediator.KEYCODE_MEDIA_RECORD, 201, 125, 250, 89, 71, 240, 173, 212, 162, 175, 156, 164, 114, 192, 183, 253, 147, 38, 54, 63, 247, HttpStatusCodes.STATUS_CODE_NO_CONTENT, 52, 165, 229, 241, 113, 216, 49, 21, 4, 199, 35, 195, 24, 150, 5, 154, 7, 18, 128, 226, 235, 39, 178, 117, 9, 131, 44, 26, 27, 110, 90, 160, 82, 59, 214, 179, 41, 227, 47, 132, 83, 209, 0, 237, 32, 252, 177, 91, 106, 203, 190, 57, 74, 76, 88, 207, 208, 239, 170, 251, 67, 77, 51, 133, 69, 249, 2, TransportMediator.KEYCODE_MEDIA_PAUSE, 80, 60, 159, 168, 81, 163, 64, 143, 146, 157, 56, 245, 188, 182, 218, 33, 16, MotionEventCompat.ACTION_MASK, 243, 210, 205, 12, 19, 236, 95, 151, 68, 23, 196, 167, TransportMediator.KEYCODE_MEDIA_PLAY, 61, 100, 93, 25, 115, 96, 129, 79, 220, 34, 42, 144, 136, 70, 238, 184, 20, 222, 94, 11, 219, 224, 50, 58, 10, 73, 6, 36, 92, 194, 211, 172, 98, 145, 149, 228, 121, 231, 200, 55, 109, 141, 213, 78, 169, 108, 86, 244, 234, 101, 122, 174, 8, 186, 120, 37, 46, 28, 166, 180, 198, 232, 221, 116, 31, 75, 189, 139, 138, 112, 62, 181, LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY, 72, 3, 246, 14, 97, 53, 87, 185, 134, 193, 29, 158, 225, 248, 152, 17, LocationRequest.PRIORITY_NO_POWER, 217, 142, 148, 155, 30, 135, 233, DropboxServerException._206_PARTIAL_CONTENT, 85, 40, 223, 140, 161, 137, 13, 191, 230, 66, 104, 65, 153, 45, 15, 176, 84, 187, 22};
    private static final int[] invSbox = {82, 9, 106, 213, 48, 54, 165, 56, 191, 64, 163, 158, 129, 243, 215, 251, 124, 227, 57, TransportMediator.KEYCODE_MEDIA_RECORD, 155, 47, MotionEventCompat.ACTION_MASK, 135, 52, 142, 67, 68, 196, 222, 233, 203, 84, 123, 148, 50, 166, 194, 35, 61, 238, 76, 149, 11, 66, 250, 195, 78, 8, 46, 161, LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY, 40, 217, 36, 178, 118, 91, 162, 73, 109, 139, 209, 37, 114, 248, 246, 100, 134, 104, 152, 22, 212, 164, 92, HttpStatusCodes.STATUS_CODE_NO_CONTENT, 93, 101, 182, 146, 108, 112, 72, 80, 253, 237, 185, 218, 94, 21, 70, 87, 167, 141, 157, 132, 144, 216, 171, 0, 140, 188, 211, 10, 247, 228, 88, 5, 184, 179, 69, 6, 208, 44, 30, 143, 202, 63, 15, 2, 193, 175, 189, 3, 1, 19, 138, 107, 58, 145, 17, 65, 79, 103, 220, 234, 151, 242, 207, DropboxServerException._206_PARTIAL_CONTENT, 240, 180, 230, 115, 150, 172, 116, 34, 231, 173, 53, 133, 226, 249, 55, 232, 28, 117, 223, 110, 71, 241, 26, 113, 29, 41, 197, 137, 111, 183, 98, 14, 170, 24, 190, 27, 252, 86, 62, 75, 198, 210, 121, 32, 154, 219, 192, 254, 120, 205, 90, 244, 31, 221, 168, 51, 136, 7, 199, 49, 177, 18, 16, 89, 39, 128, 236, 95, 96, 81, TransportMediator.KEYCODE_MEDIA_PAUSE, 169, 25, 181, 74, 13, 45, 229, 122, 159, 147, 201, 156, 239, 160, 224, 59, 77, 174, 42, 245, 176, 200, 235, 187, 60, 131, 83, 153, 97, 23, 43, 4, TransportMediator.KEYCODE_MEDIA_PLAY, 186, 119, 214, 38, 225, LocationRequest.PRIORITY_NO_POWER, 20, 99, 85, 33, 12, 125};
    private static final int[] rcon = {0, 16777216, 33554432, 67108864, 134217728, 268435456, 536870912, Ints.MAX_POWER_OF_TWO, ExploreByTouchHelper.INVALID_ID, 452984832, 905969664};

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ void close() {
        super.close();
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFDict getDict() {
        return super.getDict();
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFStream getNextStream() {
        return super.getNextStream();
    }

    static class DecryptRC4State {
        private int buf;
        private int[] state = new int[256];

        /* JADX INFO: renamed from: x */
        private int f47x;

        /* JADX INFO: renamed from: y */
        private int f48y;

        DecryptRC4State() {
        }
    }

    static class DecryptAESState {
        private int bufIdx;

        /* JADX INFO: renamed from: w */
        private int[] f46w = new int[44];
        private byte[] state = new byte[16];
        private byte[] cbc = new byte[16];
        private byte[] buf = new byte[16];

        DecryptAESState() {
        }
    }

    DecryptStream(PDFStream strA, byte[] fileKey, int algoA, int keyLength, int objNum, int objGen) {
        int n;
        super(strA);
        this.objKey = new byte[25];
        this.algo = algoA;
        for (int i = 0; i < keyLength; i++) {
            this.objKey[i] = fileKey[i];
        }
        this.objKey[keyLength] = (byte) (objNum & MotionEventCompat.ACTION_MASK);
        this.objKey[keyLength + 1] = (byte) ((objNum >> 8) & MotionEventCompat.ACTION_MASK);
        this.objKey[keyLength + 2] = (byte) ((objNum >> 16) & MotionEventCompat.ACTION_MASK);
        this.objKey[keyLength + 3] = (byte) (objGen & MotionEventCompat.ACTION_MASK);
        this.objKey[keyLength + 4] = (byte) ((objGen >> 8) & MotionEventCompat.ACTION_MASK);
        if (this.algo == 1) {
            this.objKey[keyLength + 5] = 115;
            this.objKey[keyLength + 6] = 65;
            this.objKey[keyLength + 7] = 108;
            this.objKey[keyLength + 8] = 84;
            n = keyLength + 9;
        } else {
            n = keyLength + 5;
        }
        md5(this.objKey, n, this.objKey);
        int i2 = keyLength + 5;
        this.objKeyLength = i2;
        if (i2 > 16) {
            this.objKeyLength = 16;
        }
    }

    void setEncrypting(boolean flag) {
        this.encrypting = flag;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        switch (this.algo) {
            case 0:
                this.rc4State = new DecryptRC4State();
                DecryptRC4State decryptRC4State = this.rc4State;
                this.rc4State.f48y = 0;
                decryptRC4State.f47x = 0;
                rc4InitKey(this.objKey, this.objKeyLength, this.rc4State);
                this.rc4State.buf = -1;
                break;
            case 1:
                this.aesState = new DecryptAESState();
                aesKeyExpansion(this.aesState, this.objKey, this.objKeyLength);
                for (int i = 0; i < 16; i++) {
                    this.aesState.cbc[i] = (byte) this.str.getChar();
                }
                this.aesState.bufIdx = 16;
                if (this.encrypting) {
                    this.cryptPtr = 0;
                }
                break;
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int i;
        byte[] bArr = new byte[16];
        int i2 = -1;
        switch (this.algo) {
            case 0:
                if (this.rc4State.buf == -1 && (i = this.str.getChar()) != -1) {
                    this.rc4State.buf = rc4DecryptByte(this.rc4State, (byte) i) & UnsignedBytes.MAX_VALUE;
                }
                i2 = this.rc4State.buf;
                this.rc4State.buf = -1;
                break;
            case 1:
                if (!this.encrypting) {
                    if (this.aesState.bufIdx == 16) {
                        for (int i3 = 0; i3 < 16; i3++) {
                            int i4 = this.str.getChar();
                            if (i4 == -1) {
                                return -1;
                            }
                            bArr[i3] = (byte) i4;
                        }
                        aesDecryptBlock(this.aesState, bArr, this.str.lookChar() == -1, this.encrypting);
                    }
                    if (this.aesState.bufIdx != 16) {
                        byte[] bArr2 = this.aesState.buf;
                        DecryptAESState decryptAESState = this.aesState;
                        int i5 = decryptAESState.bufIdx;
                        decryptAESState.bufIdx = i5 + 1;
                        i2 = bArr2[i5] & UnsignedBytes.MAX_VALUE;
                    } else {
                        i2 = -1;
                    }
                } else {
                    if (this.cryptBuf == null) {
                        this.cryptBuf = encryptAes();
                    }
                    if (this.cryptBuf == null || this.cryptPtr >= this.cryptBuf.length) {
                        i2 = -1;
                    } else {
                        byte[] bArr3 = this.cryptBuf;
                        int i6 = this.cryptPtr;
                        this.cryptPtr = i6 + 1;
                        i2 = bArr3[i6];
                    }
                }
                break;
        }
        return i2 == true ? 1 : 0;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        int i;
        byte[] bArr = new byte[16];
        int i2 = -1;
        switch (this.algo) {
            case 0:
                if (this.rc4State.buf == -1 && (i = this.str.getChar()) != -1) {
                    this.rc4State.buf = rc4DecryptByte(this.rc4State, (byte) i) & UnsignedBytes.MAX_VALUE;
                }
                i2 = this.rc4State.buf;
                break;
            case 1:
                if (!this.encrypting) {
                    if (this.aesState.bufIdx == 16) {
                        for (int i3 = 0; i3 < 16; i3++) {
                            int i4 = this.str.getChar();
                            if (i4 == -1) {
                                return -1;
                            }
                            bArr[i3] = (byte) i4;
                        }
                        aesDecryptBlock(this.aesState, bArr, this.str.lookChar() == -1, this.encrypting);
                    }
                    if (this.aesState.bufIdx != 16) {
                        i2 = this.aesState.buf[this.aesState.bufIdx] & UnsignedBytes.MAX_VALUE;
                    } else {
                        i2 = -1;
                    }
                } else {
                    if (this.cryptBuf == null) {
                        this.cryptBuf = encryptAes();
                    }
                    if (this.cryptBuf == null || this.cryptPtr >= this.cryptBuf.length) {
                        i2 = -1;
                    } else {
                        i2 = this.cryptBuf[this.cryptPtr];
                    }
                }
                break;
        }
        return i2 == true ? 1 : 0;
    }

    byte[] readFully() {
        byte[] outBuf;
        switch (this.algo) {
            case 0:
                if (this.str instanceof FileStream) {
                    FileStream fileStr = (FileStream) this.str;
                    fileStr.reset();
                    outBuf = fileStr.readFully();
                    fileStr.close();
                } else {
                    this.str.reset();
                    ByteArrayOutputStream os = new ByteArrayOutputStream(1024);
                    while (true) {
                        int ch = this.str.getChar();
                        if (ch != -1) {
                            os.write((byte) ch);
                        } else {
                            this.str.close();
                            outBuf = os.toByteArray();
                        }
                    }
                }
                int len = outBuf.length;
                int stateX = this.rc4State.f47x;
                int stateY = this.rc4State.f48y;
                int[] state = this.rc4State.state;
                for (int i = 0; i < len; i++) {
                    stateX = (stateX + 1) % 256;
                    stateY = (state[stateX] + stateY) % 256;
                    int tx = state[stateX];
                    int ty = state[stateY];
                    state[stateX] = ty;
                    state[stateY] = tx;
                    outBuf[i] = (byte) (outBuf[i] ^ state[(tx + ty) % 256]);
                }
                return outBuf;
            case 1:
                if (this.encrypting) {
                    byte[] outBuf2 = encryptAes();
                    return outBuf2;
                }
                ByteArrayOutputStream os2 = new ByteArrayOutputStream(1024);
                while (true) {
                    int ch2 = getChar();
                    if (ch2 != -1) {
                        os2.write((byte) ch2);
                    } else {
                        byte[] outBuf3 = os2.toByteArray();
                        return outBuf3;
                    }
                }
                break;
            default:
                return null;
        }
    }

    byte[] encryptAes() {
        byte[] result = null;
        try {
            byte[] objKeyCopy = new byte[16];
            System.arraycopy(this.objKey, 0, objKeyCopy, 0, 16);
            SecretKeySpec skeySpec = new SecretKeySpec(objKeyCopy, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(1, skeySpec);
            this.str.reset();
            ByteArrayOutputStream os = new ByteArrayOutputStream(1024);
            while (true) {
                int ch = this.str.getChar();
                if (ch != -1) {
                    os.write((byte) ch);
                } else {
                    this.str.close();
                    byte[] clear = os.toByteArray();
                    byte[] iv = cipher.getIV();
                    byte[] input = new byte[iv.length + clear.length];
                    System.arraycopy(iv, 0, input, 0, iv.length);
                    System.arraycopy(clear, 0, input, iv.length, clear.length);
                    result = cipher.doFinal(input);
                    return result;
                }
            }
        } catch (Exception e) {
            return result;
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(last);
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    PDFStream getUndecodedStream() {
        return this;
    }

    static void rc4InitKey(byte[] key, int keyLen, DecryptRC4State state) {
        for (int i = 0; i < 256; i++) {
            state.state[i] = i;
        }
        int index2 = 0;
        int index1 = 0;
        for (int i2 = 0; i2 < 256; i2++) {
            index2 = (key[index1] + state.state[i2] + index2) & MotionEventCompat.ACTION_MASK;
            int t = state.state[i2];
            state.state[i2] = state.state[index2];
            state.state[index2] = t;
            index1 = (index1 + 1) % keyLen;
        }
        state.f48y = 0;
        state.f47x = 0;
    }

    static byte rc4DecryptByte(DecryptRC4State state, byte c) {
        int x1 = (state.f47x + 1) % 256;
        state.f47x = x1;
        int y1 = (state.state[state.f47x] + state.f48y) % 256;
        state.f48y = y1;
        int tx = state.state[x1];
        int ty = state.state[y1];
        state.state[x1] = ty;
        state.state[y1] = tx;
        return (byte) (state.state[(tx + ty) % 256] ^ c);
    }

    private static int subWord(int x) {
        return (sbox[x >>> 24] << 24) | (sbox[(x >>> 16) & MotionEventCompat.ACTION_MASK] << 16) | (sbox[(x >>> 8) & MotionEventCompat.ACTION_MASK] << 8) | sbox[x & MotionEventCompat.ACTION_MASK];
    }

    private static int rotWord(int x) {
        return ((x << 8) & (-1)) | (x >>> 24);
    }

    private static void invSubBytes(byte[] state) {
        for (int i = 0; i < 16; i++) {
            state[i] = (byte) invSbox[state[i] & UnsignedBytes.MAX_VALUE];
        }
    }

    private static void invShiftRows(byte[] state) {
        byte t = state[7];
        state[7] = state[6];
        state[6] = state[5];
        state[5] = state[4];
        state[4] = t;
        byte t2 = state[8];
        state[8] = state[10];
        state[10] = t2;
        byte t3 = state[9];
        state[9] = state[11];
        state[11] = t3;
        byte t4 = state[12];
        state[12] = state[13];
        state[13] = state[14];
        state[14] = state[15];
        state[15] = t4;
    }

    private static byte mul09(byte s) {
        byte s2 = (byte) ((s & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s << 1) ^ 27 : s << 1);
        byte s4 = (byte) ((s2 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s2 << 1) ^ 27 : s2 << 1);
        byte s8 = (byte) ((s4 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s4 << 1) ^ 27 : s4 << 1);
        return (byte) (s ^ s8);
    }

    private static byte mul0b(byte s) {
        byte s2 = (byte) ((s & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s << 1) ^ 27 : s << 1);
        byte s4 = (byte) ((s2 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s2 << 1) ^ 27 : s2 << 1);
        byte s8 = (byte) ((s4 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s4 << 1) ^ 27 : s4 << 1);
        return (byte) ((s ^ s2) ^ s8);
    }

    private static byte mul0d(byte s) {
        byte s2 = (byte) ((s & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s << 1) ^ 27 : s << 1);
        byte s4 = (byte) ((s2 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s2 << 1) ^ 27 : s2 << 1);
        byte s8 = (byte) ((s4 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s4 << 1) ^ 27 : s4 << 1);
        return (byte) ((s ^ s4) ^ s8);
    }

    private static byte mul0e(byte s) {
        byte s2 = (byte) ((s & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s << 1) ^ 27 : s << 1);
        byte s4 = (byte) ((s2 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s2 << 1) ^ 27 : s2 << 1);
        byte s8 = (byte) ((s4 & UnsignedBytes.MAX_POWER_OF_TWO) != 0 ? (s4 << 1) ^ 27 : s4 << 1);
        return (byte) ((s2 ^ s4) ^ s8);
    }

    private static void invMixColumns(byte[] state) {
        for (int c = 0; c < 4; c++) {
            byte s0 = state[c];
            byte s1 = state[c + 4];
            byte s2 = state[c + 8];
            byte s3 = state[c + 12];
            state[c] = (byte) (((mul0e(s0) ^ mul0b(s1)) ^ mul0d(s2)) ^ mul09(s3));
            state[c + 4] = (byte) (((mul09(s0) ^ mul0e(s1)) ^ mul0b(s2)) ^ mul0d(s3));
            state[c + 8] = (byte) (((mul0d(s0) ^ mul09(s1)) ^ mul0e(s2)) ^ mul0b(s3));
            state[c + 12] = (byte) (((mul0b(s0) ^ mul0d(s1)) ^ mul09(s2)) ^ mul0e(s3));
        }
    }

    private static void invMixColumnsW(int[] w, int offset) {
        for (int c = 0; c < 4; c++) {
            byte s0 = (byte) (w[offset + c] >>> 24);
            byte s1 = (byte) (w[offset + c] >>> 16);
            byte s2 = (byte) (w[offset + c] >>> 8);
            byte s3 = (byte) w[offset + c];
            w[offset + c] = (((((mul0e(s0) ^ mul0b(s1)) ^ mul0d(s2)) ^ mul09(s3)) & MotionEventCompat.ACTION_MASK) << 24) | (((((mul09(s0) ^ mul0e(s1)) ^ mul0b(s2)) ^ mul0d(s3)) & MotionEventCompat.ACTION_MASK) << 16) | (((((mul0d(s0) ^ mul09(s1)) ^ mul0e(s2)) ^ mul0b(s3)) & MotionEventCompat.ACTION_MASK) << 8) | ((((mul0b(s0) ^ mul0d(s1)) ^ mul09(s2)) ^ mul0e(s3)) & MotionEventCompat.ACTION_MASK);
        }
    }

    private static void addRoundKey(byte[] state, int[] w, int offset) {
        for (int c = 0; c < 4; c++) {
            state[c] = (byte) (state[c] ^ (w[offset + c] >>> 24));
            int i = c + 4;
            state[i] = (byte) (state[i] ^ (w[offset + c] >>> 16));
            int i2 = c + 8;
            state[i2] = (byte) (state[i2] ^ (w[offset + c] >>> 8));
            int i3 = c + 12;
            state[i3] = (byte) (state[i3] ^ w[offset + c]);
        }
    }

    private static void aesKeyExpansion(DecryptAESState s, byte[] objKey, int objKeyLen) {
        for (int i = 0; i < 4; i++) {
            s.f46w[i] = ((objKey[i * 4] & UnsignedBytes.MAX_VALUE) << 24) + ((objKey[(i * 4) + 1] & UnsignedBytes.MAX_VALUE) << 16) + ((objKey[(i * 4) + 2] & UnsignedBytes.MAX_VALUE) << 8) + (objKey[(i * 4) + 3] & UnsignedBytes.MAX_VALUE);
        }
        for (int i2 = 4; i2 < 44; i2++) {
            int temp = s.f46w[i2 - 1];
            if ((i2 & 3) == 0) {
                temp = subWord(rotWord(temp)) ^ rcon[i2 / 4];
            }
            s.f46w[i2] = s.f46w[i2 - 4] ^ temp;
        }
        for (int round = 1; round <= 9; round++) {
            invMixColumnsW(s.f46w, round * 4);
        }
    }

    private static void aesDecryptBlock(DecryptAESState s, byte[] in, boolean last, boolean encrypting) {
        for (int c = 0; c < 4; c++) {
            s.state[c] = in[c * 4];
            s.state[c + 4] = in[(c * 4) + 1];
            s.state[c + 8] = in[(c * 4) + 2];
            s.state[c + 12] = in[(c * 4) + 3];
        }
        addRoundKey(s.state, s.f46w, 40);
        for (int round = 9; round >= 1; round--) {
            invSubBytes(s.state);
            invShiftRows(s.state);
            invMixColumns(s.state);
            addRoundKey(s.state, s.f46w, round * 4);
        }
        invSubBytes(s.state);
        invShiftRows(s.state);
        addRoundKey(s.state, s.f46w, 0);
        for (int c2 = 0; c2 < 4; c2++) {
            s.buf[c2 * 4] = (byte) (s.state[c2] ^ s.cbc[c2 * 4]);
            s.buf[(c2 * 4) + 1] = (byte) (s.state[c2 + 4] ^ s.cbc[(c2 * 4) + 1]);
            s.buf[(c2 * 4) + 2] = (byte) (s.state[c2 + 8] ^ s.cbc[(c2 * 4) + 2]);
            s.buf[(c2 * 4) + 3] = (byte) (s.state[c2 + 12] ^ s.cbc[(c2 * 4) + 3]);
        }
        for (int i = 0; i < 16; i++) {
            s.cbc[i] = in[i];
        }
        s.bufIdx = 0;
        if (last && !encrypting) {
            int n = s.buf[15] & UnsignedBytes.MAX_VALUE;
            if (n < 1 || n > 16) {
                n = 16;
            }
            for (int i2 = 15; i2 >= n; i2--) {
                s.buf[i2] = s.buf[i2 - n];
            }
            s.bufIdx = n;
        }
    }

    private static int rotateLeft(int x, int r) {
        return (x << r) | (x >>> (32 - r));
    }

    private static int md5Round1(int a, int b, int c, int d, int Xk, int s, int Ti) {
        return rotateLeft(((b & c) | ((b ^ (-1)) & d)) + a + Xk + Ti, s) + b;
    }

    private static int md5Round2(int a, int b, int c, int d, int Xk, int s, int Ti) {
        return rotateLeft(((b & d) | ((d ^ (-1)) & c)) + a + Xk + Ti, s) + b;
    }

    private static int md5Round3(int a, int b, int c, int d, int Xk, int s, int Ti) {
        return rotateLeft(((b ^ c) ^ d) + a + Xk + Ti, s) + b;
    }

    private static int md5Round4(int a, int b, int c, int d, int Xk, int s, int Ti) {
        return rotateLeft((((d ^ (-1)) | b) ^ c) + a + Xk + Ti, s) + b;
    }

    static void md5(byte[] msg, int msgLen, byte[] digest) {
        int[] x = new int[16];
        int n64 = (((msgLen + 1) + 8) + 63) / 64;
        int a = 1732584193;
        int b = -271733879;
        int c = -1732584194;
        int d = 271733878;
        int k = 0;
        for (int i = 0; i < n64; i++) {
            int j = 0;
            while (j < 16 && k < msgLen - 3) {
                x[j] = ((((((msg[k + 3] & UnsignedBytes.MAX_VALUE) << 8) + (msg[k + 2] & UnsignedBytes.MAX_VALUE)) << 8) + (msg[k + 1] & UnsignedBytes.MAX_VALUE)) << 8) + (msg[k] & UnsignedBytes.MAX_VALUE);
                j++;
                k += 4;
            }
            if (i == n64 - 1) {
                if (k == msgLen - 3) {
                    x[j] = ExploreByTouchHelper.INVALID_ID + ((((msg[k + 2] & UnsignedBytes.MAX_VALUE) << 8) + (msg[k + 1] & UnsignedBytes.MAX_VALUE)) << 8) + (msg[k] & UnsignedBytes.MAX_VALUE);
                } else if (k == msgLen - 2) {
                    x[j] = 8388608 + ((msg[k + 1] & UnsignedBytes.MAX_VALUE) << 8) + (msg[k] & UnsignedBytes.MAX_VALUE);
                } else if (k == msgLen - 1) {
                    x[j] = 32768 + (msg[k] & UnsignedBytes.MAX_VALUE);
                } else {
                    x[j] = 128;
                }
                int j2 = j + 1;
                while (true) {
                    int j3 = j2;
                    if (j3 >= 16) {
                        break;
                    }
                    j2 = j3 + 1;
                    x[j3] = 0;
                }
                x[14] = msgLen << 3;
            }
            int aa = a;
            int bb = b;
            int cc = c;
            int dd = d;
            int a2 = md5Round1(a, b, c, d, x[0], 7, -680876936);
            int d2 = md5Round1(d, a2, b, c, x[1], 12, -389564586);
            int c2 = md5Round1(c, d2, a2, b, x[2], 17, 606105819);
            int b2 = md5Round1(b, c2, d2, a2, x[3], 22, -1044525330);
            int a3 = md5Round1(a2, b2, c2, d2, x[4], 7, -176418897);
            int d3 = md5Round1(d2, a3, b2, c2, x[5], 12, 1200080426);
            int c3 = md5Round1(c2, d3, a3, b2, x[6], 17, -1473231341);
            int b3 = md5Round1(b2, c3, d3, a3, x[7], 22, -45705983);
            int a4 = md5Round1(a3, b3, c3, d3, x[8], 7, 1770035416);
            int d4 = md5Round1(d3, a4, b3, c3, x[9], 12, -1958414417);
            int c4 = md5Round1(c3, d4, a4, b3, x[10], 17, -42063);
            int b4 = md5Round1(b3, c4, d4, a4, x[11], 22, -1990404162);
            int a5 = md5Round1(a4, b4, c4, d4, x[12], 7, 1804603682);
            int d5 = md5Round1(d4, a5, b4, c4, x[13], 12, -40341101);
            int c5 = md5Round1(c4, d5, a5, b4, x[14], 17, -1502002290);
            int b5 = md5Round1(b4, c5, d5, a5, x[15], 22, 1236535329);
            int a6 = md5Round2(a5, b5, c5, d5, x[1], 5, -165796510);
            int d6 = md5Round2(d5, a6, b5, c5, x[6], 9, -1069501632);
            int c6 = md5Round2(c5, d6, a6, b5, x[11], 14, 643717713);
            int b6 = md5Round2(b5, c6, d6, a6, x[0], 20, -373897302);
            int a7 = md5Round2(a6, b6, c6, d6, x[5], 5, -701558691);
            int d7 = md5Round2(d6, a7, b6, c6, x[10], 9, 38016083);
            int c7 = md5Round2(c6, d7, a7, b6, x[15], 14, -660478335);
            int b7 = md5Round2(b6, c7, d7, a7, x[4], 20, -405537848);
            int a8 = md5Round2(a7, b7, c7, d7, x[9], 5, 568446438);
            int d8 = md5Round2(d7, a8, b7, c7, x[14], 9, -1019803690);
            int c8 = md5Round2(c7, d8, a8, b7, x[3], 14, -187363961);
            int b8 = md5Round2(b7, c8, d8, a8, x[8], 20, 1163531501);
            int a9 = md5Round2(a8, b8, c8, d8, x[13], 5, -1444681467);
            int d9 = md5Round2(d8, a9, b8, c8, x[2], 9, -51403784);
            int c9 = md5Round2(c8, d9, a9, b8, x[7], 14, 1735328473);
            int b9 = md5Round2(b8, c9, d9, a9, x[12], 20, -1926607734);
            int a10 = md5Round3(a9, b9, c9, d9, x[5], 4, -378558);
            int d10 = md5Round3(d9, a10, b9, c9, x[8], 11, -2022574463);
            int c10 = md5Round3(c9, d10, a10, b9, x[11], 16, 1839030562);
            int b10 = md5Round3(b9, c10, d10, a10, x[14], 23, -35309556);
            int a11 = md5Round3(a10, b10, c10, d10, x[1], 4, -1530992060);
            int d11 = md5Round3(d10, a11, b10, c10, x[4], 11, 1272893353);
            int c11 = md5Round3(c10, d11, a11, b10, x[7], 16, -155497632);
            int b11 = md5Round3(b10, c11, d11, a11, x[10], 23, -1094730640);
            int a12 = md5Round3(a11, b11, c11, d11, x[13], 4, 681279174);
            int d12 = md5Round3(d11, a12, b11, c11, x[0], 11, -358537222);
            int c12 = md5Round3(c11, d12, a12, b11, x[3], 16, -722521979);
            int b12 = md5Round3(b11, c12, d12, a12, x[6], 23, 76029189);
            int a13 = md5Round3(a12, b12, c12, d12, x[9], 4, -640364487);
            int d13 = md5Round3(d12, a13, b12, c12, x[12], 11, -421815835);
            int c13 = md5Round3(c12, d13, a13, b12, x[15], 16, 530742520);
            int b13 = md5Round3(b12, c13, d13, a13, x[2], 23, -995338651);
            int a14 = md5Round4(a13, b13, c13, d13, x[0], 6, -198630844);
            int d14 = md5Round4(d13, a14, b13, c13, x[7], 10, 1126891415);
            int c14 = md5Round4(c13, d14, a14, b13, x[14], 15, -1416354905);
            int b14 = md5Round4(b13, c14, d14, a14, x[5], 21, -57434055);
            int a15 = md5Round4(a14, b14, c14, d14, x[12], 6, 1700485571);
            int d15 = md5Round4(d14, a15, b14, c14, x[3], 10, -1894986606);
            int c15 = md5Round4(c14, d15, a15, b14, x[10], 15, -1051523);
            int b15 = md5Round4(b14, c15, d15, a15, x[1], 21, -2054922799);
            int a16 = md5Round4(a15, b15, c15, d15, x[8], 6, 1873313359);
            int d16 = md5Round4(d15, a16, b15, c15, x[15], 10, -30611744);
            int c16 = md5Round4(c15, d16, a16, b15, x[6], 15, -1560198380);
            int b16 = md5Round4(b15, c16, d16, a16, x[13], 21, 1309151649);
            int a17 = md5Round4(a16, b16, c16, d16, x[4], 6, -145523070);
            int d17 = md5Round4(d16, a17, b16, c16, x[11], 10, -1120210379);
            int c17 = md5Round4(c16, d17, a17, b16, x[2], 15, 718787259);
            int b17 = md5Round4(b16, c17, d17, a17, x[9], 21, -343485551);
            a = a17 + aa;
            b = b17 + bb;
            c = c17 + cc;
            d = d17 + dd;
        }
        digest[0] = (byte) (a & MotionEventCompat.ACTION_MASK);
        int a18 = a >> 8;
        digest[1] = (byte) (a18 & MotionEventCompat.ACTION_MASK);
        int a19 = a18 >> 8;
        digest[2] = (byte) (a19 & MotionEventCompat.ACTION_MASK);
        digest[3] = (byte) ((a19 >> 8) & MotionEventCompat.ACTION_MASK);
        digest[4] = (byte) (b & MotionEventCompat.ACTION_MASK);
        int b18 = b >> 8;
        digest[5] = (byte) (b18 & MotionEventCompat.ACTION_MASK);
        int b19 = b18 >> 8;
        digest[6] = (byte) (b19 & MotionEventCompat.ACTION_MASK);
        digest[7] = (byte) ((b19 >> 8) & MotionEventCompat.ACTION_MASK);
        digest[8] = (byte) (c & MotionEventCompat.ACTION_MASK);
        int c18 = c >> 8;
        digest[9] = (byte) (c18 & MotionEventCompat.ACTION_MASK);
        int c19 = c18 >> 8;
        digest[10] = (byte) (c19 & MotionEventCompat.ACTION_MASK);
        digest[11] = (byte) ((c19 >> 8) & MotionEventCompat.ACTION_MASK);
        digest[12] = (byte) (d & MotionEventCompat.ACTION_MASK);
        int d18 = d >> 8;
        digest[13] = (byte) (d18 & MotionEventCompat.ACTION_MASK);
        int d19 = d18 >> 8;
        digest[14] = (byte) (d19 & MotionEventCompat.ACTION_MASK);
        digest[15] = (byte) ((d19 >> 8) & MotionEventCompat.ACTION_MASK);
    }
}
