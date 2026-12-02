package com.cerience.reader.blocker;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class LineArray {
    public int height;
    public Vector<PathColl>[] horLines;
    public Vector<PathColl>[] vertLines;
    public int width;

    public LineArray(int widthA, int heightA) {
        this.width = widthA;
        this.height = heightA;
        this.horLines = new Vector[this.height];
        this.vertLines = new Vector[this.width];
    }
}
