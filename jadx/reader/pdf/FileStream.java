package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import java.io.RandomAccessFile;

/* JADX INFO: loaded from: classes.dex */
public class FileStream extends BaseStream {
    private static final int bufSize = 1024;
    private byte[] buf;
    private int bufEnd;
    private int bufPos;
    private int bufPtr;

    /* JADX INFO: renamed from: f */
    private RandomAccessFile f55f;
    private int length;
    private boolean limited;
    private int start;

    @Override // com.cerience.reader.pdf.BaseStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFDict getDict() {
        return super.getDict();
    }

    FileStream(RandomAccessFile fA, int startA, boolean limitedA, int lengthA, PDFDict dictA) {
        super(dictA);
        this.buf = new byte[1024];
        this.f55f = fA;
        this.start = startA;
        this.limited = limitedA;
        this.length = lengthA;
        this.bufEnd = 0;
        this.bufPtr = 0;
        this.bufPos = this.start;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    PDFStream makeSubStream(int startA, boolean limitedA, int lengthA, PDFDict dictA) {
        return new FileStream(this.f55f, startA, limitedA, lengthA, dictA);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.bufEnd = 0;
        this.bufPtr = 0;
        this.bufPos = this.start;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void close() {
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.bufPtr >= this.bufEnd && !fillBuf()) {
            return -1;
        }
        byte[] bArr = this.buf;
        int i = this.bufPtr;
        this.bufPtr = i + 1;
        return bArr[i] & UnsignedBytes.MAX_VALUE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.bufPtr < this.bufEnd || fillBuf()) {
            return this.buf[this.bufPtr] & UnsignedBytes.MAX_VALUE;
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) {
        int size = 0;
        boolean eof = false;
        while (size < len && !eof) {
            if (this.bufPtr >= this.bufEnd) {
                eof = !fillBuf();
            }
            if (this.bufPtr < this.bufEnd) {
                int copySize = Math.min(len - size, this.bufEnd - this.bufPtr);
                System.arraycopy(this.buf, this.bufPtr, b, off, copySize);
                size += copySize;
                this.bufPtr += copySize;
                off += copySize;
            }
        }
        if (size > 0 || len == 0) {
            return size;
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getLine(char[] outBuf) {
        int c;
        int c2;
        if (this.bufPtr >= this.bufEnd && !fillBuf()) {
            return -1;
        }
        int count = 0;
        int size = outBuf.length;
        while (true) {
            if (this.bufPtr >= this.bufEnd && !fillBuf()) {
                c = -1;
            } else {
                byte[] bArr = this.buf;
                int i = this.bufPtr;
                this.bufPtr = i + 1;
                c = bArr[i] & UnsignedBytes.MAX_VALUE;
            }
            if (c == -1 || c == 10) {
                break;
            }
            if (c == 13) {
                if (this.bufPtr >= this.bufEnd && !fillBuf()) {
                    c2 = -1;
                } else {
                    c2 = this.buf[this.bufPtr] & MotionEventCompat.ACTION_MASK;
                }
                if (c2 != 10) {
                    break;
                }
                this.bufPtr++;
                break;
            }
            if (count < size) {
                outBuf[count] = (char) c;
            }
            count++;
        }
        return count >= size ? size : count;
    }

    private boolean fillBuf() {
        int n;
        this.bufPos += this.bufEnd;
        this.bufEnd = 0;
        this.bufPtr = 0;
        if (this.limited && this.bufPos >= this.start + this.length) {
            return false;
        }
        if (this.limited && this.bufPos + 1024 >= this.start + this.length) {
            n = (this.start + this.length) - this.bufPos;
        } else {
            n = 1024;
        }
        int n2 = synchSeekRead(this.buf, 0, n);
        if (n2 == -1) {
            return false;
        }
        this.bufEnd += n2;
        return this.bufPtr < this.bufEnd;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.bufPos + this.bufPtr;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        if (dir < 0 && (pos = (this.start + this.length) - pos) < 0) {
            pos = 0;
        }
        if (pos >= this.bufPos && pos < this.bufPos + this.bufEnd) {
            this.bufPtr = pos - this.bufPos;
            return;
        }
        this.bufPos = pos;
        this.bufEnd = 0;
        this.bufPtr = 0;
    }

    public void setRelPos(int pos) {
        if (this.start + pos >= this.bufPos && this.start + pos < this.bufPos + this.bufEnd) {
            this.bufPtr = (this.start + pos) - this.bufPos;
            return;
        }
        this.bufPos = this.start + pos;
        this.bufEnd = 0;
        this.bufPtr = 0;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    int getStart() {
        return this.start;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getLength() {
        return this.length;
    }

    @Override // com.cerience.reader.pdf.BaseStream
    void moveStart(int delta) {
        this.start += delta;
        if (!this.limited) {
            this.length -= this.start;
        }
        this.bufEnd = 0;
        this.bufPtr = 0;
        this.bufPos = this.start;
    }

    byte[] readFully() {
        byte[] buf = new byte[this.length];
        synchSeekRead(buf, 0, this.length);
        return buf;
    }

    private int synchSeekRead(byte[] b, int off, int len) {
        int n;
        synchronized (this.f55f) {
            try {
                this.f55f.seek(this.bufPos);
                n = this.f55f.read(b, off, len);
            } catch (IOException exc) {
                throw new PDFIOException(exc.getMessage());
            }
        }
        return n;
    }
}
