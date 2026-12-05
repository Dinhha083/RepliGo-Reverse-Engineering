package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
abstract class FilterStream extends PDFStream {
    protected PDFStream str;

    FilterStream(PDFStream strA) {
        this.str = strA;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void close() {
        this.str.close();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.str.getPos();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        throw new InternalException("called setPos() on FilterStream");
    }

    @Override // com.cerience.reader.pdf.PDFStream
    BaseStream getBaseStream() {
        return this.str.getBaseStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    PDFStream getUndecodedStream() {
        return this.str.getUndecodedStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public PDFDict getDict() {
        return this.str.getDict();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public PDFStream getNextStream() {
        return this.str;
    }
}
