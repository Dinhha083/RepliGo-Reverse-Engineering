package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class UTF8UnicodeMap extends UnicodeMap {
    UTF8UnicodeMap() {
        super("UTF-8");
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    boolean isUnicode() {
        return true;
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    byte[] mapUnicode(int u) {
        if (u <= 127) {
            byte[] buf = {(byte) u};
            return buf;
        }
        if (u <= 2047) {
            byte[] buf2 = {(byte) ((u >> 6) + 192), (byte) ((u & 63) + 128)};
            return buf2;
        }
        if (u <= 65535) {
            byte[] buf3 = {(byte) ((u >> 12) + 224), (byte) (((u >> 6) & 63) + 128), (byte) ((u & 63) + 128)};
            return buf3;
        }
        if (u <= 1114111) {
            byte[] buf4 = {(byte) ((u >> 18) + 240), (byte) (((u >> 12) & 63) + 128), (byte) (((u >> 6) & 63) + 128), (byte) ((u & 63) + 128)};
            return buf4;
        }
        return new byte[0];
    }
}
