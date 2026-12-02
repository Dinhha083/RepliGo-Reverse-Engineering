package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class BuiltinFontWidth {
    private String name;
    short width;

    BuiltinFontWidth(String nameA, int widthA) {
        this.name = nameA;
        this.width = (short) widthA;
    }

    String getName() {
        return this.name;
    }
}
