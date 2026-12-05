package com.cerience.reader.pdf;

import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
public class MemStream extends BaseStream {
    byte[] buf;
    int bufEnd;
    int bufPtr;
    int length;
    int start;

    @Override // com.cerience.reader.pdf.BaseStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFDict getDict() {
        return super.getDict();
    }

    public MemStream(byte[] bufA, int startA, int lengthA, PDFDict dictA) {
        super(dictA);
        this.buf = bufA;
        this.start = startA;
        this.length = lengthA;
        this.bufEnd = this.start + this.length;
        if (this.start > this.buf.length) {
            this.start = this.buf.length;
        }
        if (this.bufEnd > this.buf.length) {
            this.bufEnd = this.buf.length;
        }
        this.bufPtr = this.start;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    PDFStream makeSubStream(int startA, boolean limited, int lengthA, PDFDict dictA) {
        int newLength;
        if (!limited || startA + lengthA > this.start + this.length) {
            newLength = (this.start + this.length) - startA;
        } else {
            newLength = lengthA;
        }
        return new MemStream(this.buf, startA, newLength, dictA);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.bufPtr = this.start;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void close() {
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

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) {
        int size = 0;
        if (this.bufPtr < this.bufEnd) {
            int copySize = Math.min(len, this.bufEnd - this.bufPtr);
            System.arraycopy(this.buf, this.bufPtr, b, off, copySize);
            size = copySize;
            this.bufPtr += copySize;
        }
        if (size > 0 || len == 0) {
            return size;
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.bufPtr;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        if (dir >= 0) {
            this.bufPtr = pos;
        } else {
            this.bufPtr = (this.start + this.length) - pos;
        }
        if (this.bufPtr < this.start) {
            this.bufPtr = this.start;
        } else if (this.bufPtr > this.start + this.length) {
            this.bufPtr = this.start + this.length;
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getLength() {
        return this.length;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    int getStart() {
        return this.start;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    void moveStart(int delta) {
        this.start += delta;
        this.length -= delta;
        this.bufPtr = this.start;
    }

    byte[] readFully() {
        byte[] outBuf = new byte[this.length];
        System.arraycopy(this.buf, this.start, outBuf, 0, this.length);
        return outBuf;
    }
}
