package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class PDFRef {
    private short gen;
    private int num;

    PDFRef(int num, int gen) {
        this.num = num;
        this.gen = (short) gen;
    }

    public int getNum() {
        return this.num;
    }

    public short getGen() {
        return this.gen;
    }

    boolean equals(PDFRef ref) {
        return ref.num == this.num && ref.gen == this.gen;
    }

    public boolean equals(Object obj) {
        return (obj instanceof PDFRef) && ((PDFRef) obj).num == this.num && ((PDFRef) obj).gen == this.gen;
    }

    public String toString() {
        return String.valueOf(this.num) + " " + ((int) this.gen) + " R";
    }

    void setRef(int num, short gen) {
        this.num = num;
        this.gen = gen;
    }
}
