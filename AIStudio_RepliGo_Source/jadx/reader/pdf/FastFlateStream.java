package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.google.common.primitives.UnsignedBytes;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/* JADX INFO: loaded from: classes.dex */
public class FastFlateStream extends FilterStream {
    private static final int bufSize = 1024;
    boolean bLookedChar;
    int bitsPerComponent;
    private byte[] buf;
    private int bufEnd;
    private int bufPos;
    private int bufPtr;
    int bytesInInputBuffer;
    int colors;
    int columns;
    private int curPos;
    Inflater inflater;
    byte[] inputBuffer;
    int inputBufferSize;
    int inputFilePosition;
    int inputFileSize;
    private int length;
    private boolean limited;
    int lookedChar;
    int predictor;

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFDict getDict() {
        return super.getDict();
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFStream getNextStream() {
        return super.getNextStream();
    }

    FastFlateStream(PDFStream strA, int predictorA, int columnsA, int colorsA, int bitsPerComponentA) {
        super(strA);
        this.bLookedChar = false;
        this.limited = false;
        this.length = 0;
        this.buf = new byte[1024];
        this.predictor = predictorA;
        this.columns = columnsA;
        this.colors = colorsA;
        this.bitsPerComponent = bitsPerComponentA;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        byte[] inBuf;
        this.bLookedChar = false;
        PDFStream pdfStr = this.str;
        if (pdfStr instanceof FileStream) {
            FileStream fileStr = (FileStream) pdfStr;
            fileStr.reset();
            inBuf = fileStr.readFully();
            fileStr.close();
        } else if (pdfStr instanceof DecryptStream) {
            DecryptStream decryptStr = (DecryptStream) pdfStr;
            decryptStr.reset();
            inBuf = decryptStr.readFully();
            decryptStr.close();
        } else {
            pdfStr.reset();
            ByteArrayOutputStream os = new ByteArrayOutputStream(1024);
            while (true) {
                int ch = pdfStr.getChar();
                if (ch == -1) {
                    break;
                } else {
                    os.write((byte) ch);
                }
            }
            pdfStr.close();
            inBuf = os.toByteArray();
        }
        this.inflater = new Inflater();
        this.inflater.setInput(inBuf);
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public void close() {
        super.close();
        if (this.inflater != null) {
            this.inflater.end();
        }
        this.inflater = null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int length = 0;
        if (this.bLookedChar) {
            this.bLookedChar = false;
            return this.lookedChar & MotionEventCompat.ACTION_MASK;
        }
        while (length < 1 && !this.inflater.finished()) {
            try {
                byte[] buf = new byte[1];
                length = this.inflater.inflate(buf);
                if (length == 1) {
                    return buf[0] & UnsignedBytes.MAX_VALUE;
                }
            } catch (DataFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        int length = 0;
        if (this.bLookedChar) {
            return this.lookedChar & MotionEventCompat.ACTION_MASK;
        }
        while (length < 1 && !this.inflater.finished()) {
            try {
                byte[] buf = new byte[1];
                length = this.inflater.inflate(buf);
                if (length == 1) {
                    this.lookedChar = buf[0];
                    this.bLookedChar = true;
                    return buf[0] & UnsignedBytes.MAX_VALUE;
                }
            } catch (DataFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] outBuf, int offset, int outLen) throws IOException {
        int len = 0;
        while (len < outLen && !this.inflater.finished()) {
            try {
                len = this.inflater.inflate(outBuf, offset, outLen);
                if (len == 0) {
                    break;
                }
            } catch (DataFormatException e) {
                throw new IOException("Invalid flate stream.");
            }
        }
        return len;
    }

    public boolean bufferedReset(int outputLengthA) throws IOException {
        this.curPos = 0;
        if (this.length > 0) {
            this.limited = true;
            this.length = outputLengthA;
        }
        this.inputBufferSize = 10240;
        this.inputBuffer = new byte[this.inputBufferSize];
        this.inputFilePosition = 0;
        this.str.reset();
        this.inputFileSize = this.str.getLength();
        this.bytesInInputBuffer = Math.min(this.inputFileSize - this.inputFilePosition, this.inputBufferSize);
        int bytesRead = this.str.read(this.inputBuffer, 0, this.bytesInInputBuffer);
        if (bytesRead <= 0) {
            return false;
        }
        this.bytesInInputBuffer = bytesRead;
        this.inputFilePosition += bytesRead;
        this.inflater = new Inflater();
        this.inflater.setInput(this.inputBuffer, 0, this.bytesInInputBuffer);
        return true;
    }

    public void setRelPos(int pos) {
        if (pos >= this.bufPos && pos < this.bufPos + this.bufEnd) {
            this.bufPtr = pos - this.bufPos;
            return;
        }
        this.bufPos = pos;
        this.bufEnd = 0;
        this.bufPtr = 0;
    }

    public int bufferedRead(byte[] b, int off, int len) {
        int size = 0;
        boolean eof = false;
        while (size < len && !eof) {
            if (this.bufPtr >= this.bufEnd) {
                eof = !bufferedFillBuf();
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

    private boolean bufferedFillBuf() {
        int n;
        this.bufPos += this.bufEnd;
        this.bufEnd = 0;
        this.bufPtr = 0;
        if (this.limited && this.bufPos >= this.length) {
            return false;
        }
        if (this.limited && this.bufPos + 1024 >= this.length) {
            n = this.length - this.bufPos;
        } else {
            n = 1024;
        }
        try {
            int n2 = bufferedSeekRead(this.buf, 0, n);
            if (n2 == -1) {
                return false;
            }
            this.bufEnd += n2;
            return this.bufPtr < this.bufEnd;
        } catch (IOException e) {
            return false;
        }
    }

    public int bufferedSeekRead(byte[] b, int off, int len) throws IOException {
        int size = 0;
        if (this.curPos > this.bufPos) {
            this.inputFilePosition = 0;
            this.str.reset();
            this.bytesInInputBuffer = Math.min(this.inputFileSize - this.inputFilePosition, this.inputBufferSize);
            int bytesRead = this.str.read(this.inputBuffer, 0, this.bytesInInputBuffer);
            if (bytesRead > 0) {
                this.bytesInInputBuffer = bytesRead;
                this.inputFilePosition += bytesRead;
                this.inflater.reset();
                this.inflater.setInput(this.inputBuffer, 0, this.bytesInInputBuffer);
                this.curPos = 0;
            } else {
                return -1;
            }
        }
        if (this.curPos < this.bufPos) {
            byte[] skipBuffer = new byte[1024];
            while (this.curPos < this.bufPos) {
                int n = Math.min(1024, this.bufPos - this.curPos);
                try {
                    int bytesInflated = this.inflater.inflate(skipBuffer, 0, n);
                    if (bytesInflated != 0 || !this.inflater.finished()) {
                        this.curPos += bytesInflated;
                        if (this.curPos < this.bufPos && this.inflater.needsInput() && this.inputFilePosition < this.inputFileSize) {
                            this.bytesInInputBuffer = Math.min(this.inputFileSize - this.inputFilePosition, this.inputBufferSize);
                            int bytesRead2 = this.str.read(this.inputBuffer, 0, this.bytesInInputBuffer);
                            if (bytesRead2 <= 0) {
                                break;
                            }
                            this.inputFilePosition += bytesRead2;
                            this.inflater.setInput(this.inputBuffer, 0, this.bytesInInputBuffer);
                        }
                    } else {
                        break;
                    }
                } catch (DataFormatException e) {
                    throw new IOException("Invalid flate stream.");
                }
            }
        }
        if (this.curPos == this.bufPos) {
            while (size < len) {
                try {
                    int bytesInflated2 = this.inflater.inflate(b, off + size, len - size);
                    if (bytesInflated2 != 0 || !this.inflater.finished()) {
                        size += bytesInflated2;
                        this.curPos += bytesInflated2;
                        if (size < len && this.inflater.needsInput()) {
                            if (this.inputFilePosition >= this.inputFileSize) {
                                break;
                            }
                            this.bytesInInputBuffer = Math.min(this.inputFileSize - this.inputFilePosition, this.inputBufferSize);
                            int bytesRead3 = this.str.read(this.inputBuffer, 0, this.bytesInInputBuffer);
                            if (bytesRead3 <= 0) {
                                break;
                            }
                            this.inputFilePosition += bytesRead3;
                            this.inflater.setInput(this.inputBuffer, 0, this.bytesInInputBuffer);
                        }
                    } else {
                        break;
                    }
                } catch (DataFormatException e2) {
                    throw new IOException("Invalid flate stream.");
                }
            }
        }
        return size;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return false;
    }
}
