package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
abstract class BaseStream extends PDFStream {
    private PDFDict dict;

    abstract int getStart();

    abstract PDFStream makeSubStream(int i, boolean z, int i2, PDFDict pDFDict);

    abstract void moveStart(int i);

    BaseStream(PDFDict dictA) {
        this.dict = dictA;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return last;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    BaseStream getBaseStream() {
        return this;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    PDFStream getUndecodedStream() {
        return this;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public PDFDict getDict() {
        return this.dict;
    }

    String getFileName() {
        return null;
    }
}
