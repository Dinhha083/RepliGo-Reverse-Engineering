package com.cerience.reader.blocker;

/* JADX INFO: loaded from: classes.dex */
public class TextLineObj {
    public int baseline;
    public int direction;
    public int fontSize;
    public int layer;
    public int wMode;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;
    public TextLineObj nextTextLine = null;
    public TextLineObj prevTextLine = null;
    public WordObj firstWord = null;
    public WordObj lastWord = null;
    public TextLineObj aboveTextLine = null;
    public TextLineObj belowTextLine = null;
    boolean bInBlock = false;

    public TextLineObj(int xBeginA, int yBeginA, int xEndA, int yEndA, int baselineA, int layerA, int fontSizeA, int directionA, int wModeA) {
        this.xBegin = xBeginA;
        this.yBegin = yBeginA;
        this.xEnd = xEndA;
        this.yEnd = yEndA;
        this.layer = layerA;
        this.baseline = baselineA;
        this.fontSize = fontSizeA;
        this.direction = directionA;
        this.wMode = wModeA;
    }

    public void AddWord(WordObj word) {
        if (this.firstWord == null) {
            this.firstWord = word;
            this.lastWord = word;
            this.xBegin = word.xBegin;
            this.yBegin = word.yBegin;
            this.xEnd = word.xEnd;
            this.yEnd = word.yEnd;
            return;
        }
        this.lastWord.nextWord = word;
        word.prevWord = this.lastWord;
        this.lastWord = word;
        this.yBegin = Math.min(this.yBegin, word.yBegin);
        this.xEnd = this.lastWord.xEnd;
        this.yEnd = Math.max(this.yEnd, word.yEnd);
    }

    public void AddUnderline(PathColl pathColl) {
        boolean foundStart = false;
        boolean foundEnd = false;
        for (WordObj word = this.firstWord; word != null && !foundEnd; word = word.nextWord) {
            if (!foundStart && word.xEnd > pathColl.xBegin) {
                for (CharObj charObj = word.firstChar; charObj != null; charObj = charObj.nextChar) {
                    if (charObj.xEnd > pathColl.xBegin && (charObj.xBegin + charObj.xEnd) / 2 >= pathColl.xBegin) {
                        charObj.flags |= 1;
                        foundStart = true;
                        break;
                    }
                }
            }
            if (foundStart && word.xEnd + 10 > pathColl.xEnd) {
                for (CharObj charObj2 = word.lastChar; charObj2 != null; charObj2 = charObj2.prevChar) {
                    if (charObj2.xBegin < pathColl.xEnd && (charObj2.xBegin + charObj2.xEnd) / 2 <= pathColl.xEnd) {
                        charObj2.flags |= 32;
                        foundEnd = true;
                        break;
                    }
                }
                if (!foundEnd) {
                    if (word.prevWord != null) {
                        word.prevWord.lastChar.flags |= 32;
                    } else {
                        word.firstChar.flags |= 32;
                    }
                    foundEnd = true;
                }
            }
        }
        if (foundStart && !foundEnd) {
            this.lastWord.lastChar.flags |= 32;
        }
    }
}
