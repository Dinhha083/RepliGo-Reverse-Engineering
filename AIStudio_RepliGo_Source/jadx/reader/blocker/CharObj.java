package com.cerience.reader.blocker;

import com.cerience.reader.render.TextObj;

/* JADX INFO: loaded from: classes.dex */
public class CharObj {
    public static final int CHARFLAG_ENDUNDERLINE = 32;
    public static final int CHARFLAG_HYPEN = 64;
    public static final int CHARFLAG_STARTUNDERLINE = 1;
    public int baseline;
    public int flags;
    public int fontSize;
    public char glyphValue;
    public int index;
    public CharObj nextChar = null;
    public CharObj prevChar = null;
    public int reflowXBegin;
    public int reflowXEnd;
    public int reflowYBegin;
    public int reflowYEnd;
    public TextObj textObj;
    public char unicodeValue;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;

    public CharObj(int xBeginA, int yBeginA, int xEndA, int yEndA, int baselineA, char unicodeValueA, char glyphValueA, TextObj textObjA) {
        this.xBegin = xBeginA;
        this.yBegin = yBeginA;
        this.xEnd = xEndA;
        this.yEnd = yEndA;
        this.baseline = baselineA;
        this.unicodeValue = unicodeValueA;
        this.glyphValue = glyphValueA;
        this.textObj = textObjA;
        this.fontSize = textObjA.getFontSize();
    }
}
