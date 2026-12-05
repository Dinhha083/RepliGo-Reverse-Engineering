package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;

/* JADX INFO: loaded from: classes.dex */
class UCS2UnicodeMap extends UnicodeMap {
    UCS2UnicodeMap() {
        super("UCS-2");
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    boolean isUnicode() {
        return true;
    }

    @Override // com.cerience.reader.pdf.UnicodeMap
    byte[] mapUnicode(int u) {
        byte[] buf = {(byte) ((u >> 8) & MotionEventCompat.ACTION_MASK), (byte) (u & MotionEventCompat.ACTION_MASK)};
        return buf;
    }
}
