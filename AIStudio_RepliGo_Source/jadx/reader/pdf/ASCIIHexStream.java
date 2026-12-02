package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;

/* JADX INFO: loaded from: classes.dex */
class ASCIIHexStream extends FilterStream {
    private int buf;
    private boolean eof;

    ASCIIHexStream(PDFStream strA) {
        super(strA);
        this.buf = -1;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.str.reset();
        this.buf = -1;
        this.eof = false;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        int c = lookChar();
        this.buf = -1;
        return c;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        int c1;
        int c2;
        if (this.buf != -1) {
            return this.buf;
        }
        if (this.eof) {
            this.buf = -1;
            return this.buf;
        }
        do {
            c1 = this.str.getChar();
        } while (Lexer.isSpace(c1));
        if (c1 == 62) {
            this.eof = true;
            this.buf = -1;
            return this.buf;
        }
        do {
            c2 = this.str.getChar();
        } while (Lexer.isSpace(c2));
        if (c2 == 62) {
            this.eof = true;
            c2 = 48;
        }
        if (c1 >= 48 && c1 <= 57) {
            this.buf = (c1 - 48) << 4;
        } else if (c1 >= 65 && c1 <= 70) {
            this.buf = ((c1 - 65) + 10) << 4;
        } else if (c1 >= 97 && c1 <= 102) {
            this.buf = ((c1 - 97) + 10) << 4;
        } else if (c1 == -1) {
            this.eof = true;
            this.buf = 0;
        } else {
            PDFError.error(getPos(), "Illegal character '" + ((char) c1) + "' in ASCIIHex stream");
            this.buf = 0;
        }
        if (c2 >= 48 && c2 <= 57) {
            this.buf += c2 - 48;
        } else if (c2 >= 65 && c2 <= 70) {
            this.buf += (c2 - 65) + 10;
        } else if (c2 >= 97 && c2 <= 102) {
            this.buf += (c2 - 97) + 10;
        } else if (c2 == -1) {
            this.eof = true;
            this.buf = 0;
        } else {
            PDFError.error(getPos(), "Illegal character '" + ((char) c2) + "' in ASCIIHex stream");
        }
        this.buf &= MotionEventCompat.ACTION_MASK;
        return this.buf;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel >= 2 && (s = this.str.getPSFilter(psLevel, indent)) != null) {
            return String.valueOf(s) + indent + "/ASCIIHexDecode filter\n";
        }
        return null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(false);
    }
}
