package com.cerience.reader.fofi;

import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/* JADX INFO: loaded from: classes.dex */
public abstract class FoFiFontArray {
    String fontString;
    int uncompressedSize;

    public FoFiFontArray(String stringA, int uncompressedSizeA) {
        this.fontString = stringA;
        this.uncompressedSize = uncompressedSizeA;
    }

    public byte[] getFont() {
        char[] c = this.fontString.toCharArray();
        int length = c.length;
        byte[] b1 = new byte[length * 2];
        int k = 0;
        for (char c1 : c) {
            int k2 = k + 1;
            b1[k] = (byte) (c1 >>> '\b');
            k = k2 + 1;
            b1[k2] = (byte) (c1 & 255);
        }
        Inflater inflater = new Inflater();
        inflater.setInput(b1, 0, b1.length);
        byte[] b2 = new byte[this.uncompressedSize];
        try {
            inflater.inflate(b2);
        } catch (DataFormatException e) {
            b2 = null;
        }
        inflater.end();
        return b2;
    }
}
