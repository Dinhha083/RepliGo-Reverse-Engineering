package com.cerience.reader.cpdf;

import com.cerience.reader.render.FontObj;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
class FontCache {
    protected ArrayList<BaseFont> cache = new ArrayList<>();

    FontCache() {
    }

    BaseFont find(String name, float size, int color, String encoding) {
        Iterator<BaseFont> it = this.cache.iterator();
        while (it.hasNext()) {
            BaseFont font = it.next();
            FontObj fontObj = font.getFontObj();
            if (font.getSize() == size && fontObj.color == color && (name.equals(font.getBaseFontName()) || name.equals(font.getRsrcName()))) {
                if (!fontObj.gfxFont.isCIDFont() || font.getRsrcName().contains(encoding)) {
                    return font;
                }
            }
        }
        return null;
    }

    BaseFont find(FontObj fontObj) {
        for (BaseFont font : this.cache) {
            if (font.fontObj.hashCode == fontObj.hashCode) {
                return font;
            }
        }
        return null;
    }

    void add(BaseFont font) {
        this.cache.add(font);
    }

    void clear() {
        this.cache.clear();
    }
}
