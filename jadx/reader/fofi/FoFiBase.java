package com.cerience.reader.fofi;

import android.graphics.Path;
import android.support.v4.internal.view.SupportMenu;
import com.cerience.reader.pdf.FastFlateStream;
import com.cerience.reader.pdf.FileStream;
import com.cerience.reader.pdf.PDFError;
import com.cerience.reader.pdf.PDFStream;
import com.google.common.primitives.UnsignedBytes;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

/* JADX INFO: loaded from: classes.dex */
public abstract class FoFiBase {
    public byte[] buffer;
    protected int bufferEnd;
    protected int bufferSize;
    int bufferStart;
    public int[] charToGlyphTable;
    public int creationDate;
    protected PDFStream embFontStr;
    public float glyphBoxHeight;
    public String[] glyphNameTable;
    public boolean[] glyphPathLoaded;
    public Path[] glyphPaths;
    public int modifiedDate;
    public int nGlyphs;
    protected int uncompressedFontSize;

    FoFiBase(byte[] bufferA, int lenA) {
        this.buffer = bufferA;
        this.bufferStart = 0;
        this.bufferEnd = this.bufferStart + lenA;
        this.bufferSize = lenA;
    }

    public FoFiBase(PDFStream embFontStrA) {
        this.embFontStr = embFontStrA;
    }

    static byte[] readFile(String fileName) {
        try {
            RandomAccessFile f = new RandomAccessFile(fileName, "r");
            try {
                byte[] buf = new byte[(int) f.length()];
                f.readFully(buf);
                f.close();
                return buf;
            } catch (IOException e) {
                return null;
            }
        } catch (FileNotFoundException e2) {
            return null;
        }
    }

    public boolean init() {
        return false;
    }

    public static byte[] readEmbFontFile(PDFStream embFontStr) {
        if (embFontStr == null) {
            PDFError.error(-1, "Embedded font file is not a stream");
            return null;
        }
        byte[] newBuf = null;
        int bufSize = 30000;
        try {
            byte[] buf = new byte[30000];
            embFontStr.reset();
            int sizeToRead = 30000;
            int totalSizeRead = 0;
            while (true) {
                int temp = embFontStr.read(buf, totalSizeRead, sizeToRead);
                if (temp > 0) {
                    totalSizeRead += temp;
                }
                if (temp < sizeToRead) {
                    newBuf = new byte[totalSizeRead];
                    System.arraycopy(buf, 0, newBuf, 0, totalSizeRead);
                    embFontStr.close();
                    return newBuf;
                }
                sizeToRead = bufSize;
                bufSize += sizeToRead;
                byte[] newBuf2 = new byte[bufSize];
                System.arraycopy(buf, 0, newBuf2, 0, totalSizeRead);
                buf = newBuf2;
            }
        } catch (IOException e) {
            return newBuf;
        }
    }

    boolean bufferEmbFontFile(PDFStream embFontStr) {
        if (embFontStr == null) {
            PDFError.error(-1, "Embedded font file is not a stream");
            return false;
        }
        if (this instanceof FoFiTrueType) {
            Object obj2 = embFontStr.getDict().lookup("/Length1");
            if (obj2 instanceof Integer) {
                int trueTypeFontSize = ((Integer) obj2).intValue();
                try {
                    if (embFontStr instanceof FileStream) {
                        this.bufferSize = 10000;
                        if (trueTypeFontSize < 150000) {
                            this.bufferSize = trueTypeFontSize;
                        }
                        this.buffer = new byte[this.bufferSize];
                        embFontStr.reset();
                        if (embFontStr.read(this.buffer, 0, this.bufferSize) == this.bufferSize) {
                            this.bufferStart = 0;
                            this.bufferEnd = this.bufferSize;
                            this.uncompressedFontSize = trueTypeFontSize;
                            if (this.bufferSize == trueTypeFontSize) {
                                byte[] buf2 = new byte[1];
                                if (embFontStr.read(buf2, 0, 1) <= 0) {
                                    return true;
                                }
                            } else {
                                return true;
                            }
                        }
                        this.buffer = null;
                        embFontStr.close();
                    } else if ((embFontStr instanceof FastFlateStream) && (embFontStr.getNextStream() instanceof FileStream)) {
                        this.bufferSize = 10000;
                        if (trueTypeFontSize < 500000) {
                            this.bufferSize = trueTypeFontSize;
                        }
                        this.buffer = new byte[this.bufferSize];
                        FastFlateStream flateStr = (FastFlateStream) embFontStr;
                        if (flateStr.bufferedReset(trueTypeFontSize) && flateStr.bufferedRead(this.buffer, 0, this.bufferSize) == this.bufferSize) {
                            this.bufferStart = 0;
                            this.bufferEnd = this.buffer.length;
                            this.uncompressedFontSize = trueTypeFontSize;
                            if (this.bufferSize == trueTypeFontSize) {
                                byte[] buf3 = new byte[1];
                                if (embFontStr.read(buf3, 0, 1) <= 0) {
                                    return true;
                                }
                            } else {
                                return true;
                            }
                        }
                        this.buffer = null;
                        embFontStr.close();
                    } else {
                        this.buffer = new byte[trueTypeFontSize];
                        embFontStr.reset();
                        if (embFontStr.read(this.buffer, 0, trueTypeFontSize) == trueTypeFontSize) {
                            byte[] buf4 = new byte[1];
                            if (embFontStr.read(buf4, 0, 1) <= 0) {
                                embFontStr.close();
                                this.bufferStart = 0;
                                this.bufferEnd = this.buffer.length;
                                this.bufferSize = this.buffer.length;
                                this.uncompressedFontSize = this.buffer.length;
                                return true;
                            }
                        }
                        this.buffer = null;
                        embFontStr.close();
                    }
                } catch (IOException e) {
                }
            }
        }
        int bufSize = 30000;
        try {
            byte[] buf = new byte[30000];
            embFontStr.reset();
            int sizeToRead = 30000;
            int totalSizeRead = 0;
            while (true) {
                int temp = embFontStr.read(buf, totalSizeRead, sizeToRead);
                if (temp > 0) {
                    totalSizeRead += temp;
                }
                if (temp < sizeToRead) {
                    byte[] newBuf = new byte[totalSizeRead];
                    System.arraycopy(buf, 0, newBuf, 0, totalSizeRead);
                    embFontStr.close();
                    this.buffer = newBuf;
                    this.bufferStart = 0;
                    this.bufferEnd = this.buffer.length;
                    this.bufferSize = this.buffer.length;
                    this.uncompressedFontSize = this.buffer.length;
                    return true;
                }
                sizeToRead = bufSize;
                bufSize += sizeToRead;
                byte[] newBuf2 = new byte[bufSize];
                System.arraycopy(buf, 0, newBuf2, 0, totalSizeRead);
                buf = newBuf2;
            }
        } catch (IOException e2) {
            return false;
        }
    }

    public void loadGlyphPath(int glyphIndex) {
    }

    public int getSize() {
        return this.bufferEnd - this.bufferStart;
    }

    int getS8(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos >= this.bufferEnd) {
            fillBuffer(pos, 1);
        }
        int x = this.buffer[pos - this.bufferStart] & UnsignedBytes.MAX_VALUE;
        if ((x & 128) != 0) {
            return x | (-256);
        }
        return x;
    }

    int getU8(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos >= this.bufferEnd) {
            fillBuffer(pos, 1);
        }
        return this.buffer[pos - this.bufferStart] & UnsignedBytes.MAX_VALUE;
    }

    char getChar(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos >= this.bufferEnd) {
            fillBuffer(pos, 1);
        }
        return (char) (this.buffer[pos - this.bufferStart] & UnsignedBytes.MAX_VALUE);
    }

    int getS16BE(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + 1 >= this.bufferEnd) {
            fillBuffer(pos, 2);
        }
        int x = ((this.buffer[pos - this.bufferStart] & UnsignedBytes.MAX_VALUE) << 8) + (this.buffer[(pos - this.bufferStart) + 1] & UnsignedBytes.MAX_VALUE);
        if ((32768 & x) != 0) {
            return x | SupportMenu.CATEGORY_MASK;
        }
        return x;
    }

    int getU16BE(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + 1 >= this.bufferEnd) {
            fillBuffer(pos, 2);
        }
        int x = this.buffer[pos - this.bufferStart] & UnsignedBytes.MAX_VALUE;
        return (x << 8) + (this.buffer[(pos - this.bufferStart) + 1] & UnsignedBytes.MAX_VALUE);
    }

    int getS32BE(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + 3 >= this.bufferEnd) {
            fillBuffer(pos, 4);
        }
        int newPos = pos - this.bufferStart;
        int x = this.buffer[newPos] & UnsignedBytes.MAX_VALUE;
        return (((((x << 8) + (this.buffer[newPos + 1] & UnsignedBytes.MAX_VALUE)) << 8) + (this.buffer[newPos + 2] & UnsignedBytes.MAX_VALUE)) << 8) + (this.buffer[newPos + 3] & UnsignedBytes.MAX_VALUE);
    }

    int getU32BE(int pos) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + 3 >= this.bufferEnd) {
            fillBuffer(pos, 4);
        }
        int newPos = pos - this.bufferStart;
        int x = this.buffer[newPos] & UnsignedBytes.MAX_VALUE;
        return (((((x << 8) + (this.buffer[newPos + 1] & UnsignedBytes.MAX_VALUE)) << 8) + (this.buffer[newPos + 2] & UnsignedBytes.MAX_VALUE)) << 8) + (this.buffer[newPos + 3] & UnsignedBytes.MAX_VALUE);
    }

    int getUVarBE(int pos, int size) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + size > this.bufferEnd) {
            fillBuffer(pos, size);
        }
        int newPos = pos - this.bufferStart;
        int x = 0;
        for (int i = 0; i < size; i++) {
            x = (x << 8) + (this.buffer[newPos + i] & UnsignedBytes.MAX_VALUE);
        }
        return x;
    }

    String getString(int pos, int strLen) throws FoFiBoundsException {
        if (pos < this.bufferStart || pos + strLen > this.bufferEnd) {
            fillBuffer(pos, strLen);
        }
        int newPos = pos - this.bufferStart;
        StringBuffer buf = new StringBuffer();
        for (int i = 0; i < strLen; i++) {
            buf.append((char) (this.buffer[newPos + i] & UnsignedBytes.MAX_VALUE));
        }
        return buf.toString();
    }

    void checkRegion(int pos, int size) throws FoFiBoundsException {
        if (pos < 0 || pos + size < pos || pos + size > this.bufferEnd) {
            fillBuffer(pos, size);
        }
    }

    void fillBuffer(int pos, int size) throws FoFiBoundsException {
        if (pos < 0 || pos + size > this.uncompressedFontSize) {
            throw new FoFiBoundsException();
        }
        if (this.embFontStr instanceof FileStream) {
            FileStream fileStr = (FileStream) this.embFontStr;
            int newEnd = Math.min(this.uncompressedFontSize, this.bufferSize + pos);
            int newStart = Math.max(0, newEnd - this.bufferSize);
            int amountToCopy = 0;
            if (newStart > this.bufferStart && newStart < this.bufferEnd) {
                amountToCopy = this.bufferEnd - newStart;
                System.arraycopy(this.buffer, newStart - this.bufferStart, this.buffer, 0, amountToCopy);
            }
            fileStr.setRelPos(newStart + amountToCopy);
            fileStr.read(this.buffer, amountToCopy, (newEnd - newStart) - amountToCopy);
            this.bufferStart = newStart;
            this.bufferEnd = newEnd;
            return;
        }
        if ((this.embFontStr instanceof FastFlateStream) && (this.embFontStr.getNextStream() instanceof FileStream)) {
            FastFlateStream flateStr = (FastFlateStream) this.embFontStr;
            int newEnd2 = Math.min(this.uncompressedFontSize, this.bufferSize + pos);
            int newStart2 = Math.max(0, newEnd2 - this.bufferSize);
            int amountToCopy2 = 0;
            if (newStart2 > this.bufferStart && newStart2 < this.bufferEnd) {
                amountToCopy2 = this.bufferEnd - newStart2;
                System.arraycopy(this.buffer, newStart2 - this.bufferStart, this.buffer, 0, amountToCopy2);
            }
            flateStr.setRelPos(newStart2 + amountToCopy2);
            flateStr.bufferedRead(this.buffer, amountToCopy2, (newEnd2 - newStart2) - amountToCopy2);
            this.bufferStart = newStart2;
            this.bufferEnd = newEnd2;
            return;
        }
        throw new FoFiBoundsException();
    }
}
