package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
abstract class UnicodeMap {
    private String encodingName;

    abstract boolean isUnicode();

    abstract byte[] mapUnicode(int i);

    UnicodeMap(String encodingNameA) {
        this.encodingName = encodingNameA;
    }

    String getEncodingName() {
        return this.encodingName;
    }

    boolean match(String encodingNameA) {
        return this.encodingName.equals(encodingNameA);
    }
}
