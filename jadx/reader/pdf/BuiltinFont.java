package com.cerience.reader.pdf;

import com.cerience.reader.fofi.FoFiFontArray;
import com.cerience.reader.fofi.FoFiTrueType;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
class BuiltinFont {
    short ascent;
    FoFiTrueType baseTrueTypeFont;
    short[] bbox = new short[4];
    String[] defaultBaseEnc;
    short descent;
    int flags;
    String name;
    private Hashtable<String, BuiltinFontWidth> widths;

    BuiltinFont(String nameA, String[] defaultBaseEncA, int ascentA, int descentA, int xMin, int yMin, int xMax, int yMax, BuiltinFontWidth[] widthsA, int flagsA, FoFiFontArray fofiFontArray) {
        this.name = nameA;
        this.defaultBaseEnc = defaultBaseEncA;
        this.ascent = (short) ascentA;
        this.descent = (short) descentA;
        this.bbox[0] = (short) xMin;
        this.bbox[1] = (short) yMin;
        this.bbox[2] = (short) xMax;
        this.bbox[3] = (short) yMax;
        this.widths = new Hashtable<>(300);
        for (int i = 0; i < widthsA.length; i++) {
            this.widths.put(widthsA[i].getName(), widthsA[i]);
        }
        this.flags = flagsA;
        byte[] fontBytes = fofiFontArray.getFont();
        this.baseTrueTypeFont = FoFiTrueType.make(fontBytes, fontBytes.length);
    }

    BuiltinFontWidth getWidth(String name) {
        return this.widths.get(name);
    }
}
