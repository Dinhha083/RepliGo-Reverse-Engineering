package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.base.Ascii;
import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
class Decrypt {
    public static final int correctOwnerPassword = 1;
    public static final int correctUserPassword = 2;
    public static final int incorrectPassword = 3;
    private static final byte[] passwordPad = {40, -65, 78, 94, 78, 117, -118, 65, 100, 0, 78, 86, -1, -6, 1, 8, 46, 46, 0, -74, -48, 104, 62, UnsignedBytes.MAX_POWER_OF_TWO, 47, Ascii.f1123FF, -87, -2, 100, 83, 105, 122};

    Decrypt() {
    }

    static int makeFileKey(int encVersion, int encRevision, int keyLength, String ownerKey, String userKey, int permissions, String fileID, String ownerPassword, String userPassword, byte[] fileKey, boolean encryptMetadata) {
        byte[] test = new byte[32];
        byte[] tmpKey = new byte[16];
        if (ownerPassword != null) {
            int len = ownerPassword.length();
            if (len < 32) {
                for (int i = 0; i < len; i++) {
                    test[i] = (byte) ownerPassword.charAt(i);
                }
                for (int i2 = len; i2 < 32; i2++) {
                    test[i2] = passwordPad[i2 - len];
                }
            } else {
                for (int i3 = 0; i3 < 32; i3++) {
                    test[i3] = (byte) ownerPassword.charAt(i3);
                }
            }
            DecryptStream.md5(test, 32, test);
            if (encRevision == 3) {
                for (int i4 = 0; i4 < 50; i4++) {
                    DecryptStream.md5(test, 16, test);
                }
            }
            DecryptStream.DecryptRC4State fState = new DecryptStream.DecryptRC4State();
            StringBuffer test2 = new StringBuffer(32);
            if (encRevision == 2) {
                DecryptStream.rc4InitKey(test, keyLength, fState);
                for (int i5 = 0; i5 < 32; i5++) {
                    test2.append((char) (DecryptStream.rc4DecryptByte(fState, (byte) ownerKey.charAt(i5)) & UnsignedBytes.MAX_VALUE));
                }
            } else {
                for (int i6 = 0; i6 < 32; i6++) {
                    test2.append(ownerKey.charAt(i6));
                }
                for (int i7 = 19; i7 >= 0; i7--) {
                    for (int j = 0; j < keyLength; j++) {
                        tmpKey[j] = (byte) (test[j] ^ i7);
                    }
                    DecryptStream.rc4InitKey(tmpKey, keyLength, fState);
                    for (int j2 = 0; j2 < 32; j2++) {
                        test2.setCharAt(j2, (char) (DecryptStream.rc4DecryptByte(fState, (byte) test2.charAt(j2)) & UnsignedBytes.MAX_VALUE));
                    }
                }
            }
            String userPassword2 = test2.toString();
            if (makeFileKey2(encVersion, encRevision, keyLength, ownerKey, userKey, permissions, fileID, userPassword2, fileKey, encryptMetadata)) {
                return 1;
            }
        }
        if (makeFileKey2(encVersion, encRevision, keyLength, ownerKey, userKey, permissions, fileID, userPassword, fileKey, encryptMetadata)) {
            return 2;
        }
        return 3;
    }

    static boolean makeFileKey2(int encVersion, int encRevision, int keyLength, String ownerKey, String userKey, int permissions, String fileID, String userPassword, byte[] fileKey, boolean encryptMetadata) {
        byte[] test = new byte[32];
        byte[] tmpKey = new byte[16];
        byte[] buf = new byte[fileID.length() + 72];
        if (userPassword != null) {
            int len = userPassword.length();
            if (len < 32) {
                for (int i = 0; i < len; i++) {
                    buf[i] = (byte) userPassword.charAt(i);
                }
                for (int i2 = len; i2 < 32; i2++) {
                    buf[i2] = passwordPad[i2 - len];
                }
            } else {
                for (int i3 = 0; i3 < 32; i3++) {
                    buf[i3] = (byte) userPassword.charAt(i3);
                }
            }
        } else {
            for (int i4 = 0; i4 < 32; i4++) {
                buf[i4] = passwordPad[i4];
            }
        }
        for (int i5 = 0; i5 < 32; i5++) {
            buf[i5 + 32] = (byte) ownerKey.charAt(i5);
        }
        buf[64] = (byte) (permissions & MotionEventCompat.ACTION_MASK);
        buf[65] = (byte) ((permissions >> 8) & MotionEventCompat.ACTION_MASK);
        buf[66] = (byte) ((permissions >> 16) & MotionEventCompat.ACTION_MASK);
        buf[67] = (byte) ((permissions >> 24) & MotionEventCompat.ACTION_MASK);
        for (int i6 = 0; i6 < fileID.length(); i6++) {
            buf[i6 + 68] = (byte) fileID.charAt(i6);
        }
        int len2 = fileID.length() + 68;
        if (!encryptMetadata) {
            int len3 = len2 + 1;
            buf[len2] = -1;
            int len4 = len3 + 1;
            buf[len3] = -1;
            int len5 = len4 + 1;
            buf[len4] = -1;
            len2 = len5 + 1;
            buf[len5] = -1;
        }
        DecryptStream.md5(buf, len2, fileKey);
        if (encRevision == 3) {
            for (int i7 = 0; i7 < 50; i7++) {
                DecryptStream.md5(fileKey, keyLength, fileKey);
            }
        }
        DecryptStream.DecryptRC4State fState = new DecryptStream.DecryptRC4State();
        if (encRevision == 2) {
            DecryptStream.rc4InitKey(fileKey, keyLength, fState);
            for (int i8 = 0; i8 < 32; i8++) {
                test[i8] = DecryptStream.rc4DecryptByte(fState, (byte) userKey.charAt(i8));
            }
            for (int i9 = 0; i9 < 32; i9++) {
                if (test[i9] != passwordPad[i9]) {
                    return false;
                }
            }
        } else if (encRevision == 3) {
            for (int i10 = 0; i10 < 32; i10++) {
                test[i10] = (byte) userKey.charAt(i10);
            }
            for (int i11 = 19; i11 >= 0; i11--) {
                for (int j = 0; j < keyLength; j++) {
                    tmpKey[j] = (byte) (fileKey[j] ^ i11);
                }
                DecryptStream.rc4InitKey(tmpKey, keyLength, fState);
                for (int j2 = 0; j2 < 32; j2++) {
                    test[j2] = DecryptStream.rc4DecryptByte(fState, test[j2]);
                }
            }
            for (int i12 = 0; i12 < 32; i12++) {
                buf[i12] = passwordPad[i12];
            }
            for (int i13 = 0; i13 < fileID.length(); i13++) {
                buf[i13 + 32] = (byte) fileID.charAt(i13);
            }
            DecryptStream.md5(buf, fileID.length() + 32, buf);
            for (int i14 = 0; i14 < 16; i14++) {
                if (test[i14] != buf[i14]) {
                    return false;
                }
            }
        } else {
            return false;
        }
        return true;
    }
}
