package com.cerience.reader.pdf;

import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class CharCodeToUnicodeCache {
    CharCodeToUnicode[] cache;
    int size;

    CharCodeToUnicodeCache(int sizeA) {
        this.size = sizeA;
        this.cache = new CharCodeToUnicode[this.size];
        Arrays.fill(this.cache, (Object) null);
    }

    CharCodeToUnicode getCharCodeToUnicode(String tag, PDFRef ref) {
        if (this.cache[0] != null && this.cache[0].match(tag, ref)) {
            return this.cache[0];
        }
        for (int i = 1; i < this.size; i++) {
            if (this.cache[i] != null && this.cache[i].match(tag, ref)) {
                CharCodeToUnicode ctu = this.cache[i];
                for (int j = i; j >= 1; j--) {
                    this.cache[j] = this.cache[j - 1];
                }
                this.cache[0] = ctu;
                return ctu;
            }
        }
        return null;
    }

    void add(CharCodeToUnicode ctu) {
        for (int i = this.size - 1; i >= 1; i--) {
            this.cache[i] = this.cache[i - 1];
        }
        this.cache[0] = ctu;
    }
}
