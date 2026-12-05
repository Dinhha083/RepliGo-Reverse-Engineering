package com.cerience.reader.blocker;

/* JADX INFO: loaded from: classes.dex */
public class WordObj {
    public int baseline;
    public int fontSize;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;
    public WordObj nextWord = null;
    public WordObj prevWord = null;
    public CharObj firstChar = null;
    public CharObj lastChar = null;

    public WordObj(int xBeginA, int yBeginA, int xEndA, int yEndA, int baselineA, int fontSizeA) {
        this.xBegin = xBeginA;
        this.yBegin = yBeginA;
        this.xEnd = xEndA;
        this.yEnd = yEndA;
        this.baseline = baselineA;
        this.fontSize = fontSizeA;
    }

    public void AddChar(CharObj charObj) {
        if (this.firstChar == null) {
            this.firstChar = charObj;
            this.lastChar = charObj;
            return;
        }
        this.lastChar.nextChar = charObj;
        charObj.prevChar = this.lastChar;
        this.lastChar = charObj;
        if (charObj.yBegin < this.yBegin) {
            this.yBegin = charObj.yBegin;
        }
        this.xEnd = this.lastChar.xEnd;
        if (charObj.yEnd > this.yEnd) {
            this.yEnd = charObj.yEnd;
        }
    }
}
