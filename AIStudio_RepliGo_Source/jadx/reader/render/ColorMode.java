package com.cerience.reader.render;

/* JADX INFO: loaded from: classes.dex */
public class ColorMode {
    public static final int NIGHT_BACK_COLOR = -16777216;
    public static final int NIGHT_FORE_COLOR = -3355444;
    public static final int NORMAL_BACK_COLOR = -1;
    public static final int NORMAL_FORE_COLOR = -16777216;
    public static final int SEPIA_BACK_COLOR = -1451846;
    public static final int SEPIA_FORE_COLOR = -10862295;
    public int backColor;
    public int foreColor;

    public ColorMode() {
        this.backColor = -1;
        this.foreColor = -16777216;
    }

    public ColorMode(int backColorA, int foreColorA) {
        this.backColor = backColorA;
        this.foreColor = foreColorA;
    }

    public boolean equals(Object o) {
        return ((ColorMode) o).backColor == this.backColor && ((ColorMode) o).foreColor == this.foreColor;
    }
}
