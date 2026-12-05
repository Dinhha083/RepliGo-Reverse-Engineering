package com.cerience.reader.pdf;

import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
class EmbedStream extends BaseStream {
    private int length;
    private Lexer lexer;
    private boolean limited;
    private PDFStream str;

    EmbedStream(PDFStream strA, Lexer lexerA, PDFDict dict, boolean limitedA, int lengthA) {
        super(dict);
        this.str = strA;
        this.lexer = lexerA;
        this.limited = limitedA;
        this.length = lengthA;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    PDFStream makeSubStream(int start, boolean limitedA, int lengthA, PDFDict dict) {
        throw new InternalException("called makeSubStream() on EmbedStream");
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void close() {
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.lexer != null) {
            return this.lexer.getRawChar();
        }
        if (this.limited && this.length == 0) {
            return -1;
        }
        this.length--;
        return this.str.getChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.lexer != null) {
            return this.lexer.lookRawChar();
        }
        if (this.limited && this.length == 0) {
            return -1;
        }
        return this.str.lookChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) throws IOException {
        int size = 0;
        if (this.lexer != null) {
            int off2 = off;
            while (size < len) {
                int c = this.lexer.getRawChar();
                if (c == -1) {
                    if (size != 0) {
                        break;
                    }
                    return -1;
                }
                b[off2] = (byte) c;
                size++;
                off2++;
            }
        } else {
            int sizeToRead = len;
            if (this.limited && this.length < sizeToRead) {
                sizeToRead = this.length;
            }
            size = this.str.read(b, off, sizeToRead);
            this.length -= size;
        }
        return size;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.lexer != null ? this.lexer.getPos() : this.str.getPos();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        throw new InternalException("called setPos() on EmbedStream");
    }

    @Override // com.cerience.reader.pdf.BaseStream
    int getStart() {
        throw new InternalException("called getStart() on EmbedStream");
    }

    @Override // com.cerience.reader.pdf.BaseStream
    void moveStart(int delta) {
        throw new InternalException("called moveStart() on EmbedStream");
    }
}
