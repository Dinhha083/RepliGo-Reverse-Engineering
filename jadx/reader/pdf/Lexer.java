package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.render.FontObj;
import com.google.android.gms.location.LocationRequest;
import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import org.apache.http.impl.client.cache.CacheConfig;

/* JADX INFO: loaded from: classes.dex */
class Lexer {
    private static final int bufSize = 256;
    private static final int[] specialChars;
    private BaseStream baseStr;
    private byte[] buf;
    private int bufDataRead;
    private int bufIndex;
    private int bufMaxIndex;
    private PDFStream curStr;
    private int curStrPos;
    private int curStrRead;
    private int numStrs;
    private int prevProgPercent;
    private char[] sbuf;
    private int sbufIndex;
    private int sbufSize;
    private int[] strLength;
    private int strPtr;
    private int strTotalRead;
    private int strTotalSize;
    private PDFArray streams;

    static {
        int[] iArr = new int[256];
        iArr[0] = 1;
        iArr[9] = 1;
        iArr[10] = 1;
        iArr[12] = 1;
        iArr[13] = 1;
        iArr[32] = 1;
        iArr[37] = 2;
        iArr[40] = 2;
        iArr[41] = 2;
        iArr[47] = 2;
        iArr[60] = 2;
        iArr[62] = 2;
        iArr[91] = 2;
        iArr[93] = 2;
        iArr[123] = 2;
        iArr[125] = 2;
        specialChars = iArr;
    }

    Lexer(XRef xref, Object obj) {
        this.streams = new PDFArray(xref);
        if (obj instanceof PDFStream) {
            this.streams.add(obj);
            this.strTotalSize += ((PDFStream) obj).getBaseStream().getLength();
            this.numStrs = 1;
            this.strLength = new int[1];
            this.strLength[0] = this.strTotalSize;
        } else if (obj instanceof PDFArray) {
            PDFArray inputStreamArray = (PDFArray) obj;
            this.numStrs = inputStreamArray.getLength();
            this.strLength = new int[this.numStrs];
            for (int i = 0; i < this.numStrs; i++) {
                Object obj2 = inputStreamArray.get(i);
                if (obj2 instanceof PDFStream) {
                    this.streams.add(obj2);
                    this.strLength[i] = ((PDFStream) obj2).getBaseStream().getLength();
                    this.strTotalSize += this.strLength[i];
                } else {
                    PDFError.error(-1, "Bad content object");
                }
            }
        } else {
            PDFError.error(-1, "Bad content object");
        }
        this.strPtr = 0;
        this.curStr = null;
        if (this.streams.getLength() > 0) {
            this.curStr = (PDFStream) this.streams.get(this.strPtr);
            this.baseStr = this.curStr.getBaseStream();
            this.curStr.reset();
            this.curStrPos = this.curStr.getPos();
            this.buf = new byte[256];
            try {
                this.bufMaxIndex = this.curStr.read(this.buf, 0, 256);
            } catch (IOException e) {
            }
            if (this.bufMaxIndex == 0) {
                getNextBuf(true);
            }
        }
        this.sbufSize = 256;
        this.sbuf = new char[this.sbufSize];
        this.sbufIndex = 0;
    }

    void close() {
        if (this.curStr != null) {
            this.curStr.close();
        }
        this.buf = null;
    }

    private int getChar() {
        if (this.bufIndex < this.bufMaxIndex) {
            byte[] bArr = this.buf;
            int i = this.bufIndex;
            this.bufIndex = i + 1;
            return bArr[i] & UnsignedBytes.MAX_VALUE;
        }
        if (getNextBuf(true) > 0) {
            byte[] bArr2 = this.buf;
            int i2 = this.bufIndex;
            this.bufIndex = i2 + 1;
            return bArr2[i2] & UnsignedBytes.MAX_VALUE;
        }
        return -1;
    }

    private int lookChar() {
        if (this.bufIndex < this.bufMaxIndex) {
            return this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
        }
        if (getNextBuf(true) > 0) {
            return this.buf[this.bufIndex] & UnsignedBytes.MAX_VALUE;
        }
        return -1;
    }

    private int getNextBuf(boolean bGetNextStream) {
        this.bufIndex = 0;
        if (this.curStr != null) {
            if (this.bufMaxIndex == 256) {
                this.curStrRead = 256;
                try {
                    this.bufMaxIndex = this.curStr.read(this.buf, 0, 256);
                    if (this.bufMaxIndex > 0) {
                        this.bufDataRead += 256;
                        return this.bufMaxIndex;
                    }
                    if (!bGetNextStream) {
                        return -1;
                    }
                } catch (IOException exc) {
                    throw new PDFIOException(exc.getMessage());
                }
            } else if (!bGetNextStream) {
                return -1;
            }
            this.strTotalRead += this.strLength[this.strPtr];
            this.curStr.close();
            this.curStr = null;
            this.bufMaxIndex = -1;
            this.curStrRead = 0;
            while (this.bufMaxIndex <= 0 && this.strPtr < this.streams.getLength() - 1) {
                this.strPtr++;
                this.curStr = (PDFStream) this.streams.get(this.strPtr);
                this.baseStr = this.curStr.getBaseStream();
                this.curStr.reset();
                this.curStrPos = this.curStr.getPos();
                this.bufDataRead = 0;
                this.bufIndex = 0;
                this.bufMaxIndex = -1;
                try {
                    this.bufMaxIndex = this.curStr.read(this.buf, 0, 256);
                } catch (IOException exc2) {
                    throw new PDFIOException(exc2.getMessage());
                }
            }
        }
        return this.bufMaxIndex;
    }

    /* JADX WARN: Code duplicated, block: B:163:0x0436  */
    /* JADX WARN: Code duplicated, block: B:23:0x0092  */
    /* JADX WARN: Code duplicated, block: B:291:0x0884  */
    /* JADX WARN: Code duplicated, block: B:293:0x088c  */
    /* JADX WARN: Code duplicated, block: B:294:0x089e  */
    /* JADX WARN: Code duplicated, block: B:296:0x08a6  */
    /* JADX WARN: Code duplicated, block: B:297:0x08b8  */
    /* JADX WARN: Code duplicated, block: B:302:0x08d4 A[PHI: r9
      0x08d4: PHI (r9v13 'c2' int) = (r9v12 'c2' int), (r9v14 'c2' int) binds: [B:143:0x0398, B:122:0x0326] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:333:0x0193 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:334:0x010e A[DONT_GENERATE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:336:0x0186 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:337:0x019c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:339:0x00ee A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:344:0x0237 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:347:0x01d3 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:43:0x00ec  */
    /* JADX WARN: Code duplicated, block: B:53:0x011f  */
    /* JADX WARN: Code duplicated, block: B:69:0x017a A[PHI: r6
      0x017a: PHI (r6v100 'bufIndexLocal' int) = (r6v99 'bufIndexLocal' int), (r6v106 'bufIndexLocal' int) binds: [B:45:0x00f6, B:49:0x0108] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:76:0x01a6 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:77:0x01a8  */
    /* JADX WARN: Code duplicated, block: B:95:0x0249  */
    void getObj(PDFObject pdfObj) {
        int bufIndexLocal;
        int bufIndexLocal2;
        byte b;
        int xi;
        int dec;
        int decScale;
        byte b2;
        float xf;
        Object obj;
        int bufIndexLocal3 = this.bufIndex;
        while (true) {
            if (bufIndexLocal3 < this.bufMaxIndex || (getNextBuf(true) > 0 && (bufIndexLocal3 = this.bufIndex) == 0)) {
                int bufIndexLocal4 = bufIndexLocal3 + 1;
                byte b3 = this.buf[bufIndexLocal3];
                switch (b3) {
                    case 0:
                    case 9:
                    case 10:
                    case 12:
                    case 13:
                    case 32:
                        bufIndexLocal3 = bufIndexLocal4;
                        break;
                    case 37:
                        while (true) {
                            bufIndexLocal3 = bufIndexLocal4;
                            if (bufIndexLocal3 >= this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal3 = this.bufIndex) != 0)) {
                            }
                            bufIndexLocal4 = bufIndexLocal3 + 1;
                            byte b4 = this.buf[bufIndexLocal3];
                            if (b4 == 13) {
                                bufIndexLocal3 = bufIndexLocal4;
                            } else if (b4 == 10) {
                                bufIndexLocal3 = bufIndexLocal4;
                            }
                            break;
                            break;
                        }
                        break;
                    default:
                        switch (b3) {
                            case 40:
                                this.sbufIndex = 0;
                                int numParen = 1;
                                int bufIndexLocal5 = bufIndexLocal4;
                                while (true) {
                                    int c2 = -1;
                                    if (bufIndexLocal5 >= this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal5 = this.bufIndex) != 0)) {
                                        bufIndexLocal4 = this.bufIndex;
                                        PDFError.error(getPos(), "Unterminated string");
                                    } else {
                                        int bufIndexLocal6 = bufIndexLocal5 + 1;
                                        int c = this.buf[bufIndexLocal5] & UnsignedBytes.MAX_VALUE;
                                        switch (c) {
                                            case 40:
                                                numParen++;
                                                c2 = c;
                                                bufIndexLocal5 = bufIndexLocal6;
                                                if (c2 != -1) {
                                                    if (this.sbufIndex >= this.sbufSize) {
                                                        char[] tempBuf = new char[this.sbufSize * 2];
                                                        System.arraycopy(this.sbuf, 0, tempBuf, 0, this.sbufSize);
                                                        this.sbuf = tempBuf;
                                                        this.sbufSize *= 2;
                                                    }
                                                    char[] cArr = this.sbuf;
                                                    int i = this.sbufIndex;
                                                    this.sbufIndex = i + 1;
                                                    cArr[i] = (char) c2;
                                                }
                                                break;
                                            case 41:
                                                numParen--;
                                                if (numParen != 0) {
                                                    c2 = c;
                                                    bufIndexLocal5 = bufIndexLocal6;
                                                    if (c2 != -1) {
                                                        if (this.sbufIndex >= this.sbufSize) {
                                                            char[] tempBuf2 = new char[this.sbufSize * 2];
                                                            System.arraycopy(this.sbuf, 0, tempBuf2, 0, this.sbufSize);
                                                            this.sbuf = tempBuf2;
                                                            this.sbufSize *= 2;
                                                        }
                                                        char[] cArr2 = this.sbuf;
                                                        int i2 = this.sbufIndex;
                                                        this.sbufIndex = i2 + 1;
                                                        cArr2[i2] = (char) c2;
                                                    }
                                                } else {
                                                    bufIndexLocal4 = bufIndexLocal6;
                                                }
                                                break;
                                            case 92:
                                                if (bufIndexLocal6 >= this.bufMaxIndex) {
                                                    if (getNextBuf(true) <= 0 || (bufIndexLocal2 = this.bufIndex) != 0) {
                                                        bufIndexLocal5 = this.bufIndex;
                                                        PDFError.error(getPos(), "Unterminated string");
                                                    }
                                                    if (c2 != -1) {
                                                        if (this.sbufIndex >= this.sbufSize) {
                                                            char[] tempBuf3 = new char[this.sbufSize * 2];
                                                            System.arraycopy(this.sbuf, 0, tempBuf3, 0, this.sbufSize);
                                                            this.sbuf = tempBuf3;
                                                            this.sbufSize *= 2;
                                                        }
                                                        char[] cArr3 = this.sbuf;
                                                        int i3 = this.sbufIndex;
                                                        this.sbufIndex = i3 + 1;
                                                        cArr3[i3] = (char) c2;
                                                    }
                                                } else {
                                                    bufIndexLocal2 = bufIndexLocal6;
                                                }
                                                int bufIndexLocal7 = bufIndexLocal2 + 1;
                                                int c3 = this.buf[bufIndexLocal2] & UnsignedBytes.MAX_VALUE;
                                                switch (c3) {
                                                    case 10:
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case 13:
                                                        if (bufIndexLocal7 < this.bufMaxIndex) {
                                                            bufIndexLocal5 = bufIndexLocal7;
                                                        } else if (getNextBuf(true) <= 0) {
                                                            bufIndexLocal5 = bufIndexLocal7;
                                                            break;
                                                        } else {
                                                            bufIndexLocal5 = this.bufIndex;
                                                            if (bufIndexLocal5 == 0) {
                                                            }
                                                        }
                                                        if (this.buf[bufIndexLocal5] == 10) {
                                                            bufIndexLocal5++;
                                                        }
                                                        break;
                                                    case 40:
                                                    case 41:
                                                    case 92:
                                                        c2 = c3;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                    case 49:
                                                    case 50:
                                                    case 51:
                                                    case 52:
                                                    case 53:
                                                    case 54:
                                                    case 55:
                                                        c2 = c3 - 48;
                                                        if (bufIndexLocal7 < this.bufMaxIndex) {
                                                            bufIndexLocal5 = bufIndexLocal7;
                                                        } else if (getNextBuf(true) <= 0) {
                                                            bufIndexLocal5 = bufIndexLocal7;
                                                            break;
                                                        } else {
                                                            bufIndexLocal5 = this.bufIndex;
                                                            if (bufIndexLocal5 == 0) {
                                                            }
                                                        }
                                                        byte b5 = this.buf[bufIndexLocal5];
                                                        if (b5 >= 48 && b5 <= 55) {
                                                            bufIndexLocal5++;
                                                            c2 = (c2 << 3) + (b5 - 48);
                                                            if ((bufIndexLocal5 < this.bufMaxIndex || (getNextBuf(true) > 0 && (bufIndexLocal5 = this.bufIndex) == 0)) && (b = this.buf[bufIndexLocal5]) >= 48 && b <= 55) {
                                                                bufIndexLocal5++;
                                                                c2 = (c2 << 3) + (b - 48);
                                                            }
                                                        }
                                                        break;
                                                    case 98:
                                                        c2 = 8;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY /* 102 */:
                                                        c2 = 12;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case 110:
                                                        c2 = 10;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case 114:
                                                        c2 = 13;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    case 116:
                                                        c2 = 9;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                    default:
                                                        c2 = c3;
                                                        bufIndexLocal5 = bufIndexLocal7;
                                                        break;
                                                }
                                                if (c2 != -1) {
                                                    if (this.sbufIndex >= this.sbufSize) {
                                                        char[] tempBuf4 = new char[this.sbufSize * 2];
                                                        System.arraycopy(this.sbuf, 0, tempBuf4, 0, this.sbufSize);
                                                        this.sbuf = tempBuf4;
                                                        this.sbufSize *= 2;
                                                    }
                                                    char[] cArr4 = this.sbuf;
                                                    int i4 = this.sbufIndex;
                                                    this.sbufIndex = i4 + 1;
                                                    cArr4[i4] = (char) c2;
                                                }
                                                break;
                                            default:
                                                c2 = c;
                                                bufIndexLocal5 = bufIndexLocal6;
                                                if (c2 != -1) {
                                                    if (this.sbufIndex >= this.sbufSize) {
                                                        char[] tempBuf5 = new char[this.sbufSize * 2];
                                                        System.arraycopy(this.sbuf, 0, tempBuf5, 0, this.sbufSize);
                                                        this.sbuf = tempBuf5;
                                                        this.sbufSize *= 2;
                                                    }
                                                    char[] cArr5 = this.sbuf;
                                                    int i5 = this.sbufIndex;
                                                    this.sbufIndex = i5 + 1;
                                                    cArr5[i5] = (char) c2;
                                                }
                                                break;
                                        }
                                    }
                                }
                                pdfObj.type = 6;
                                pdfObj.obj = new PDFString(this.sbuf, this.sbufIndex);
                                break;
                            case 41:
                            case 123:
                            case 125:
                                PDFError.error(getPos(), "Illegal character '" + ((int) b3) + "'");
                                pdfObj.type = 13;
                                pdfObj.obj = ErrorObj.error;
                                bufIndexLocal4 = bufIndexLocal4;
                                break;
                            case 45:
                            case 46:
                            case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                            case 49:
                            case 50:
                            case 51:
                            case 52:
                            case 53:
                            case 54:
                            case 55:
                            case 56:
                            case 57:
                                boolean isNeg = false;
                                boolean isReal = false;
                                switch (b3) {
                                    case 45:
                                        xi = 0;
                                        isNeg = true;
                                        break;
                                    case 46:
                                        xi = 0;
                                        isReal = true;
                                        break;
                                    default:
                                        xi = b3 - 48;
                                        break;
                                }
                                while (!isReal) {
                                    if (bufIndexLocal4 >= this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal4 = this.bufIndex) != 0)) {
                                        bufIndexLocal4 = this.bufIndex;
                                    } else {
                                        byte b6 = this.buf[bufIndexLocal4];
                                        switch (b6) {
                                            case 46:
                                                bufIndexLocal4++;
                                                isReal = true;
                                                break;
                                            case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                            case 49:
                                            case 50:
                                            case 51:
                                            case 52:
                                            case 53:
                                            case 54:
                                            case 55:
                                            case 56:
                                            case 57:
                                                bufIndexLocal4++;
                                                xi = (xi * 10) + (b6 - 48);
                                                break;
                                        }
                                    }
                                    if (isReal) {
                                        dec = 0;
                                        decScale = 1;
                                        while (true) {
                                            if (bufIndexLocal4 < this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal4 = this.bufIndex) != 0)) {
                                                bufIndexLocal4 = this.bufIndex;
                                            } else {
                                                b2 = this.buf[bufIndexLocal4];
                                                switch (b2) {
                                                    case 45:
                                                        PDFError.error(getPos(), "Badly formatted number");
                                                        bufIndexLocal4++;
                                                        continue;
                                                        continue;
                                                        continue;
                                                    case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                    case 49:
                                                    case 50:
                                                    case 51:
                                                    case 52:
                                                    case 53:
                                                    case 54:
                                                    case 55:
                                                    case 56:
                                                    case 57:
                                                        bufIndexLocal4++;
                                                        if (decScale < 1000000) {
                                                            dec = (dec * 10) + (b2 - 48);
                                                            decScale *= 10;
                                                        } else {
                                                            continue;
                                                            continue;
                                                            continue;
                                                        }
                                                        break;
                                                }
                                            }
                                        }
                                        xf = (dec / decScale) + xi;
                                        if (isNeg) {
                                            xf = -xf;
                                        }
                                        pdfObj.type = 2;
                                        pdfObj.floatNum = xf;
                                    } else {
                                        if (isNeg) {
                                            xi = -xi;
                                        }
                                        pdfObj.type = 1;
                                        pdfObj.intNum = xi;
                                        pdfObj.floatNum = xi;
                                    }
                                    break;
                                }
                                if (isReal) {
                                    dec = 0;
                                    decScale = 1;
                                    while (true) {
                                        if (bufIndexLocal4 < this.bufMaxIndex) {
                                            b2 = this.buf[bufIndexLocal4];
                                            switch (b2) {
                                                case 45:
                                                    PDFError.error(getPos(), "Badly formatted number");
                                                    bufIndexLocal4++;
                                                    continue;
                                                    continue;
                                                    continue;
                                                case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                case 49:
                                                case 50:
                                                case 51:
                                                case 52:
                                                case 53:
                                                case 54:
                                                case 55:
                                                case 56:
                                                case 57:
                                                    bufIndexLocal4++;
                                                    if (decScale < 1000000) {
                                                        dec = (dec * 10) + (b2 - 48);
                                                        decScale *= 10;
                                                    } else {
                                                        continue;
                                                        continue;
                                                        continue;
                                                    }
                                                    break;
                                            }
                                        } else {
                                            b2 = this.buf[bufIndexLocal4];
                                            switch (b2) {
                                                case 45:
                                                    PDFError.error(getPos(), "Badly formatted number");
                                                    bufIndexLocal4++;
                                                    continue;
                                                    continue;
                                                    continue;
                                                case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                                                case 49:
                                                case 50:
                                                case 51:
                                                case 52:
                                                case 53:
                                                case 54:
                                                case 55:
                                                case 56:
                                                case 57:
                                                    bufIndexLocal4++;
                                                    if (decScale < 1000000) {
                                                        dec = (dec * 10) + (b2 - 48);
                                                        decScale *= 10;
                                                    } else {
                                                        continue;
                                                        continue;
                                                        continue;
                                                    }
                                                    break;
                                            }
                                        }
                                    }
                                    xf = (dec / decScale) + xi;
                                    if (isNeg) {
                                        xf = -xf;
                                    }
                                    pdfObj.type = 2;
                                    pdfObj.floatNum = xf;
                                } else {
                                    if (isNeg) {
                                        xi = -xi;
                                    }
                                    pdfObj.type = 1;
                                    pdfObj.intNum = xi;
                                    pdfObj.floatNum = xi;
                                }
                                break;
                            case 47:
                                this.sbuf[0] = (char) (b3 & UnsignedBytes.MAX_VALUE);
                                this.sbufIndex = 1;
                                bufIndexLocal4 = bufIndexLocal4;
                                while (true) {
                                    if (bufIndexLocal4 < this.bufMaxIndex || (getNextBuf(true) > 0 && (bufIndexLocal4 = this.bufIndex) == 0)) {
                                        int bufIndexLocal8 = bufIndexLocal4 + 1;
                                        byte b7 = this.buf[bufIndexLocal4];
                                        switch (b7) {
                                            case 0:
                                            case 9:
                                            case 10:
                                            case 12:
                                            case 13:
                                            case 32:
                                            case 37:
                                            case 40:
                                            case 41:
                                            case 47:
                                            case CacheConfig.DEFAULT_ASYNCHRONOUS_WORKER_IDLE_LIFETIME_SECS /* 60 */:
                                            case 62:
                                            case 91:
                                            case 93:
                                            case 123:
                                            case 125:
                                                bufIndexLocal4 = bufIndexLocal8 - 1;
                                                break;
                                            case 35:
                                                int c4 = b7;
                                                boolean isEsc = true;
                                                if (bufIndexLocal8 < this.bufMaxIndex) {
                                                    bufIndexLocal4 = bufIndexLocal8;
                                                } else if (getNextBuf(true) <= 0 || (bufIndexLocal4 = this.bufIndex) != 0) {
                                                    bufIndexLocal4 = this.bufIndex;
                                                }
                                                int c5 = this.buf[bufIndexLocal4] & UnsignedBytes.MAX_VALUE;
                                                if (c5 >= 48 && c5 <= 57) {
                                                    c4 = c5 - 48;
                                                } else if (c5 >= 65 && c5 <= 70) {
                                                    c4 = (c5 - 65) + 10;
                                                } else if (c5 >= 97 && c5 <= 102) {
                                                    c4 = (c5 - 97) + 10;
                                                } else {
                                                    isEsc = false;
                                                }
                                                if (isEsc) {
                                                    int bufIndexLocal9 = bufIndexLocal4 + 1;
                                                    c4 <<= 4;
                                                    if (bufIndexLocal9 >= this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal9 = this.bufIndex) != 0)) {
                                                        bufIndexLocal4 = this.bufIndex;
                                                        break;
                                                    } else {
                                                        int bufIndexLocal10 = bufIndexLocal9 + 1;
                                                        int c6 = this.buf[bufIndexLocal9] & UnsignedBytes.MAX_VALUE;
                                                        if (c6 >= 48 && c6 <= 57) {
                                                            c4 += c6 - 48;
                                                            bufIndexLocal4 = bufIndexLocal10;
                                                        } else if (c6 >= 65 && c6 <= 70) {
                                                            c4 += (c6 - 65) + 10;
                                                            bufIndexLocal4 = bufIndexLocal10;
                                                        } else if (c6 >= 97 && c6 <= 102) {
                                                            c4 += (c6 - 97) + 10;
                                                            bufIndexLocal4 = bufIndexLocal10;
                                                        } else {
                                                            PDFError.error(getPos(), "Illegal digit in hex char in name");
                                                            bufIndexLocal4 = bufIndexLocal10;
                                                        }
                                                    }
                                                }
                                                b7 = (byte) c4;
                                                if (this.sbufIndex >= this.sbufSize) {
                                                    char[] tempBuf6 = new char[this.sbufSize * 2];
                                                    System.arraycopy(this.sbuf, 0, tempBuf6, 0, this.sbufSize);
                                                    this.sbuf = tempBuf6;
                                                    this.sbufSize *= 2;
                                                }
                                                char[] cArr6 = this.sbuf;
                                                int i6 = this.sbufIndex;
                                                this.sbufIndex = i6 + 1;
                                                cArr6[i6] = (char) (b7 & UnsignedBytes.MAX_VALUE);
                                                break;
                                            default:
                                                bufIndexLocal4 = bufIndexLocal8;
                                                if (this.sbufIndex >= this.sbufSize) {
                                                    char[] tempBuf7 = new char[this.sbufSize * 2];
                                                    System.arraycopy(this.sbuf, 0, tempBuf7, 0, this.sbufSize);
                                                    this.sbuf = tempBuf7;
                                                    this.sbufSize *= 2;
                                                }
                                                char[] cArr7 = this.sbuf;
                                                int i7 = this.sbufIndex;
                                                this.sbufIndex = i7 + 1;
                                                cArr7[i7] = (char) (b7 & UnsignedBytes.MAX_VALUE);
                                                break;
                                        }
                                    }
                                }
                                pdfObj.type = 4;
                                pdfObj.obj = new String(this.sbuf, 0, this.sbufIndex).intern();
                                break;
                            case CacheConfig.DEFAULT_ASYNCHRONOUS_WORKER_IDLE_LIFETIME_SECS /* 60 */:
                                if (bufIndexLocal4 < this.bufMaxIndex) {
                                    bufIndexLocal = bufIndexLocal4;
                                } else if (getNextBuf(true) <= 0 || (bufIndexLocal = this.bufIndex) != 0) {
                                    bufIndexLocal4 = this.bufIndex;
                                }
                                int c7 = this.buf[bufIndexLocal] & MotionEventCompat.ACTION_MASK;
                                if (c7 == 60) {
                                    bufIndexLocal4 = bufIndexLocal + 1;
                                    pdfObj.type = 5;
                                    pdfObj.obj = "<<";
                                } else {
                                    this.sbufIndex = 0;
                                    int numDigits = 0;
                                    int c8 = 0;
                                    while (true) {
                                        if (bufIndexLocal >= this.bufMaxIndex && (getNextBuf(true) <= 0 || (bufIndexLocal = this.bufIndex) != 0)) {
                                            bufIndexLocal4 = this.bufIndex;
                                        } else {
                                            bufIndexLocal++;
                                            int c9 = this.buf[bufIndexLocal] & UnsignedBytes.MAX_VALUE;
                                            if (c9 == 62) {
                                                bufIndexLocal4 = bufIndexLocal;
                                            } else if (c9 == -1) {
                                                PDFError.error(getPos(), "Unterminated hex string");
                                                bufIndexLocal4 = bufIndexLocal;
                                            } else if (specialChars[c9] != 1) {
                                                c8 <<= 4;
                                                if (c9 >= 48 && c9 <= 57) {
                                                    c8 += c9 - 48;
                                                } else if (c9 >= 65 && c9 <= 70) {
                                                    c8 += (c9 - 65) + 10;
                                                } else if (c9 >= 97 && c9 <= 102) {
                                                    c8 += (c9 - 97) + 10;
                                                } else {
                                                    PDFError.error(getPos(), "Illegal character '" + ((char) c9) + "' in hex string");
                                                }
                                                numDigits++;
                                                if (numDigits == 2) {
                                                    if (this.sbufIndex >= this.sbufSize) {
                                                        char[] tempBuf8 = new char[this.sbufSize * 2];
                                                        System.arraycopy(this.sbuf, 0, tempBuf8, 0, this.sbufSize);
                                                        this.sbuf = tempBuf8;
                                                        this.sbufSize *= 2;
                                                    }
                                                    char[] cArr8 = this.sbuf;
                                                    int i8 = this.sbufIndex;
                                                    this.sbufIndex = i8 + 1;
                                                    cArr8[i8] = (char) c8;
                                                    numDigits = 0;
                                                    c8 = 0;
                                                }
                                            }
                                        }
                                    }
                                    if (numDigits == 1) {
                                        if (this.sbufIndex >= this.sbufSize) {
                                            char[] tempBuf9 = new char[this.sbufSize * 2];
                                            System.arraycopy(this.sbuf, 0, tempBuf9, 0, this.sbufSize);
                                            this.sbuf = tempBuf9;
                                            this.sbufSize *= 2;
                                        }
                                        char[] cArr9 = this.sbuf;
                                        int i9 = this.sbufIndex;
                                        this.sbufIndex = i9 + 1;
                                        cArr9[i9] = (char) (c8 << 4);
                                    }
                                    pdfObj.type = 6;
                                    pdfObj.obj = new PDFString(this.sbuf, this.sbufIndex);
                                }
                                break;
                            case 62:
                                if (bufIndexLocal4 < this.bufMaxIndex) {
                                    bufIndexLocal4 = bufIndexLocal4;
                                } else if (getNextBuf(true) <= 0 || (bufIndexLocal4 = this.bufIndex) != 0) {
                                    bufIndexLocal4 = this.bufIndex;
                                }
                                int c10 = this.buf[bufIndexLocal4] & MotionEventCompat.ACTION_MASK;
                                if (c10 == 62) {
                                    bufIndexLocal4++;
                                    pdfObj.type = 5;
                                    pdfObj.obj = ">>";
                                } else {
                                    PDFError.error(getPos(), "Illegal character '>'");
                                    pdfObj.type = 13;
                                    pdfObj.obj = ErrorObj.error;
                                }
                                break;
                            case 91:
                                pdfObj.type = 5;
                                pdfObj.obj = "[";
                                bufIndexLocal4 = bufIndexLocal4;
                                break;
                            case 93:
                                pdfObj.type = 5;
                                pdfObj.obj = "]";
                                bufIndexLocal4 = bufIndexLocal4;
                                break;
                            default:
                                this.sbuf[0] = (char) (b3 & UnsignedBytes.MAX_VALUE);
                                this.sbufIndex = 1;
                                bufIndexLocal4 = bufIndexLocal4;
                                do {
                                    if (bufIndexLocal4 < this.bufMaxIndex || (getNextBuf(false) > 0 && (bufIndexLocal4 = this.bufIndex) == 0)) {
                                        byte b8 = this.buf[bufIndexLocal4];
                                        switch (b8) {
                                            case 0:
                                            case 9:
                                            case 10:
                                            case 12:
                                            case 13:
                                            case 32:
                                            case 37:
                                            case 40:
                                            case 41:
                                            case 47:
                                            case CacheConfig.DEFAULT_ASYNCHRONOUS_WORKER_IDLE_LIFETIME_SECS /* 60 */:
                                            case 62:
                                            case 91:
                                            case 93:
                                            case 123:
                                            case 125:
                                                break;
                                            default:
                                                bufIndexLocal4++;
                                                char[] cArr10 = this.sbuf;
                                                int i10 = this.sbufIndex;
                                                this.sbufIndex = i10 + 1;
                                                cArr10[i10] = (char) (b8 & UnsignedBytes.MAX_VALUE);
                                                break;
                                        }
                                    }
                                    obj = new String(this.sbuf, 0, this.sbufIndex).intern();
                                    if (obj == "true") {
                                        pdfObj.type = 11;
                                        pdfObj.obj = Boolean.TRUE;
                                    } else if (obj == "false") {
                                        pdfObj.type = 11;
                                        pdfObj.obj = Boolean.FALSE;
                                    } else if (obj == "null") {
                                        pdfObj.type = 14;
                                        pdfObj.obj = null;
                                    } else {
                                        pdfObj.type = 5;
                                        pdfObj.obj = obj;
                                    }
                                    break;
                                } while (this.sbufIndex < this.sbufSize);
                                obj = new String(this.sbuf, 0, this.sbufIndex).intern();
                                if (obj == "true") {
                                    pdfObj.type = 11;
                                    pdfObj.obj = Boolean.TRUE;
                                } else if (obj == "false") {
                                    pdfObj.type = 11;
                                    pdfObj.obj = Boolean.FALSE;
                                } else if (obj == "null") {
                                    pdfObj.type = 14;
                                    pdfObj.obj = null;
                                } else {
                                    pdfObj.type = 5;
                                    pdfObj.obj = obj;
                                }
                                break;
                        }
                        this.bufIndex = bufIndexLocal4;
                        return;
                }
            }
        }
        pdfObj.type = 12;
    }

    void skipToNextLine() {
        int c;
        do {
            c = getChar();
            if (c == -1 || c == 10) {
                return;
            }
        } while (c != 13);
        if (lookChar() == 10) {
            getChar();
        }
    }

    void skipChar() {
        getChar();
    }

    PDFStream getStream() {
        return this.curStr;
    }

    int getPos() {
        if (this.curStr == null) {
            return -1;
        }
        return this.curStrPos + this.bufDataRead + this.bufIndex;
    }

    void setPos(int pos) {
        if (this.curStr != null) {
            int bytesToSkip = (pos - this.curStrPos) - (this.bufDataRead + this.bufIndex);
            if (this.bufIndex + bytesToSkip <= this.bufMaxIndex) {
                this.bufIndex += bytesToSkip;
                return;
            }
            int bytesToSkip2 = bytesToSkip - (this.bufMaxIndex - this.bufIndex);
            this.bufIndex = this.bufMaxIndex;
            this.curStr.setPos(pos);
            getNextBuf(true);
            this.bufDataRead += bytesToSkip2;
        }
    }

    int getRawChar() {
        return getChar();
    }

    int lookRawChar() {
        return lookChar();
    }

    static boolean isSpace(int c) {
        return c >= 0 && c <= 255 && specialChars[c] == 1;
    }

    int getProgress() {
        int percent = 100;
        if (this.strPtr < this.numStrs) {
            int basePercent = 100;
            if (this.curStr instanceof FastFlateStream) {
                FastFlateStream fastStr = (FastFlateStream) this.curStr;
                int totalIn = fastStr.inflater.getTotalIn();
                int totalSize = totalIn + fastStr.inflater.getRemaining();
                if (totalSize > 0) {
                    basePercent = Math.min(100, (totalIn * 100) / totalSize);
                }
            } else {
                int length = this.baseStr.getLength();
                if (length > 0) {
                    basePercent = Math.min(100, ((this.baseStr.getPos() - this.baseStr.getStart()) * 100) / length);
                }
            }
            percent = 100;
            if (this.curStrRead + this.bufMaxIndex > 0 && this.strTotalSize > 0) {
                int curStrPercent = ((this.curStrRead + this.bufIndex) * basePercent) / (this.curStrRead + this.bufMaxIndex);
                percent = Math.max(this.prevProgPercent, ((this.strTotalRead * 100) + (this.strLength[this.strPtr] * curStrPercent)) / this.strTotalSize);
            }
            this.prevProgPercent = percent;
        }
        return percent;
    }
}
