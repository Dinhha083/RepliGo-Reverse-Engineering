package com.cerience.reader.pdf;

import com.google.common.primitives.UnsignedBytes;
import java.io.ByteArrayOutputStream;

/* JADX INFO: loaded from: classes.dex */
class BufStream extends FilterStream {
    byte[] buf;
    int bufEnd;
    int bufPtr;
    int length;
    int start;

    BufStream(PDFStream strA) {
        super(strA);
        this.start = 0;
        this.length = this.str.getLength();
        this.bufEnd = this.start + this.length;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.bufPtr = 0;
        this.str.reset();
        PDFStream pdfStr = this.str;
        this.buf = null;
        if (pdfStr instanceof FileStream) {
            FileStream fileStr = (FileStream) pdfStr;
            this.buf = fileStr.readFully();
        } else if (pdfStr instanceof DecryptStream) {
            DecryptStream decryptStr = (DecryptStream) pdfStr;
            this.buf = decryptStr.readFully();
        } else {
            ByteArrayOutputStream os = new ByteArrayOutputStream(1024);
            while (true) {
                int ch = pdfStr.getChar();
                if (ch == -1) {
                    break;
                } else {
                    os.write((byte) ch);
                }
            }
            this.buf = os.toByteArray();
        }
        this.str.close();
        this.length = this.buf.length;
        this.bufEnd = this.start + this.length;
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public void close() {
        this.buf = null;
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.bufPtr - this.start;
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        this.bufPtr = this.start + pos;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.bufPtr >= this.bufEnd) {
            return -1;
        }
        byte[] bArr = this.buf;
        int i = this.bufPtr;
        this.bufPtr = i + 1;
        return bArr[i] & UnsignedBytes.MAX_VALUE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.bufPtr >= this.bufEnd) {
            return -1;
        }
        return this.buf[this.bufPtr] & UnsignedBytes.MAX_VALUE;
    }

    int lookChar(int idx) {
        if (this.bufPtr >= this.bufEnd - 1) {
            return -1;
        }
        return this.buf[this.bufPtr + idx] & UnsignedBytes.MAX_VALUE;
    }

    void skipChars(int numChars) {
        this.bufPtr += numChars;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }
}
