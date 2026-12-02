package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class EOFStream extends FilterStream {
    EOFStream(PDFStream strA) {
        super(strA);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return false;
    }
}
