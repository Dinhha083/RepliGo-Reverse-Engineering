package com.cerience.reader.pdf;

import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class UnicodeMapCache {
    private static final int size = 4;
    UnicodeMap[] cache = new UnicodeMap[4];

    UnicodeMapCache() {
        Arrays.fill(this.cache, (Object) null);
    }

    UnicodeMap getUnicodeMap(String encodingName) {
        if (this.cache[0] != null && this.cache[0].match(encodingName)) {
            return this.cache[0];
        }
        for (int i = 1; i < 4; i++) {
            if (this.cache[i] != null && this.cache[i].match(encodingName)) {
                UnicodeMap map = this.cache[i];
                for (int j = i; j >= 1; j--) {
                    this.cache[j] = this.cache[j - 1];
                }
                this.cache[0] = map;
                return map;
            }
        }
        UnicodeMap map2 = TableUnicodeMap.parse(encodingName);
        if (map2 != null) {
            for (int j2 = 3; j2 >= 1; j2--) {
                this.cache[j2] = this.cache[j2 - 1];
            }
            this.cache[0] = map2;
            return map2;
        }
        return null;
    }
}
