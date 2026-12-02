package com.cerience.reader.pdf;

import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class WrapDecryptStream extends PDFStream {

    /* JADX INFO: renamed from: s */
    DecryptStream f158s;

    public WrapDecryptStream(DecryptStream str) {
        this.f158s = str;
        this.f158s.reset();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getLength() {
        return this.f158s.getLength();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) throws IOException {
        return this.f158s.read(b, off, len);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public PDFDict getDict() {
        return this.f158s.getDict();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    BaseStream getBaseStream() {
        return this.f158s.getBaseStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        return this.f158s.getChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.f158s.getPos();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    PDFStream getUndecodedStream() {
        return this.f158s.getUndecodedStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.f158s.isBinary();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        return this.f158s.lookChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.f158s.reset();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        this.f158s.setPos(pos, dir);
    }
}
