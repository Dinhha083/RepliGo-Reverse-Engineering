package com.cerience.reader.pdf;

import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
class CMapCache {
    private static final int size = 4;
    CMap[] cache = new CMap[4];

    CMapCache() {
        Arrays.fill(this.cache, (Object) null);
    }

    CMap getCMap(String collection, String cMapName) {
        if (this.cache[0] != null && this.cache[0].match(collection, cMapName)) {
            return this.cache[0];
        }
        for (int i = 1; i < 4; i++) {
            if (this.cache[i] != null && this.cache[i].match(collection, cMapName)) {
                CMap cmap = this.cache[i];
                for (int j = i; j >= 1; j--) {
                    this.cache[j] = this.cache[j - 1];
                }
                this.cache[0] = cmap;
                return cmap;
            }
        }
        CMap cmap2 = CMap.parse(this, collection, cMapName);
        if (cmap2 != null) {
            for (int j2 = 3; j2 >= 1; j2--) {
                this.cache[j2] = this.cache[j2 - 1];
            }
            this.cache[0] = cmap2;
            return cmap2;
        }
        return null;
    }
}
