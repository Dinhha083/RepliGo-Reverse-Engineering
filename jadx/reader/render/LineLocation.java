package com.cerience.reader.render;

/* JADX INFO: loaded from: classes.dex */
public class LineLocation {
    public static final int LOCTYPEGRAPHIC = 1;
    public static final int LOCTYPETABLE = 2;
    public static final int LOCTYPETEXTLINE = 0;
    public int blockNumber;
    public int lineNumber;
    public int type;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;

    LineLocation(int xBeginA, int yBeginA, int xEndA, int yEndA, int typeA, int blockNumberA, int lineNumberA) {
        this.xBegin = xBeginA;
        this.yBegin = yBeginA;
        this.xEnd = xEndA;
        this.yEnd = yEndA;
        this.type = typeA;
        this.blockNumber = blockNumberA;
        this.lineNumber = lineNumberA;
    }
}
