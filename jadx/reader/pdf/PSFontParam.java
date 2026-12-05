package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class PSFontParam {
    String encoding;
    String pdfFontName;
    String psFontName;
    int wMode;

    PSFontParam(String pdfFontNameA, int wModeA, String psFontNameA, String encodingA) {
        this.pdfFontName = pdfFontNameA;
        this.wMode = wModeA;
        this.psFontName = psFontNameA;
        this.encoding = encodingA;
    }
}
