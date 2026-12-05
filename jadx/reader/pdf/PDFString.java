package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class PDFString {
    private String str;

    PDFString(StringBuffer sBuf) {
        this.str = sBuf.toString();
    }

    public PDFString(String str) {
        this.str = str;
    }

    PDFString(char[] buf, int length) {
        this.str = new String(buf, 0, length);
    }

    public String getString() {
        return this.str;
    }

    public String toString() {
        return "(" + this.str + ")";
    }
}
