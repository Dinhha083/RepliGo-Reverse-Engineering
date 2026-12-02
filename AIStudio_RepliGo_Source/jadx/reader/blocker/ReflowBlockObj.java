package com.cerience.reader.blocker;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ReflowBlockObj {
    public int backgroundColor;
    public int type;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;
    public Vector<Object> objs = new Vector<>(15, 10);
    public int scaleNumerator = 1;
    public int scaleDenominator = 1;
    public int translateX = 0;
    public int translateY = 0;

    public ReflowBlockObj(int backgroundColorA, int typeA) {
        this.backgroundColor = backgroundColorA;
        this.type = typeA;
    }

    public void AddReflowTextLine(ReflowTextLineObj reflowTextLineObj) {
        if (this.objs.isEmpty()) {
            this.xBegin = reflowTextLineObj.xBegin;
            this.yBegin = reflowTextLineObj.yBegin;
            this.xEnd = reflowTextLineObj.xEnd;
            this.yEnd = reflowTextLineObj.yEnd;
        } else {
            this.xBegin = Math.min(this.xBegin, reflowTextLineObj.xBegin);
            this.yBegin = Math.min(this.yBegin, reflowTextLineObj.yBegin);
            this.xEnd = Math.max(this.xEnd, reflowTextLineObj.xEnd);
            this.yEnd = Math.max(this.yEnd, reflowTextLineObj.yEnd);
        }
        this.objs.addElement(reflowTextLineObj);
    }

    public void AddTextLine(TextLineObj textLine) {
        for (WordObj word = textLine.firstWord; word != null; word = word.nextWord) {
            for (CharObj charObj = word.firstChar; charObj != null; charObj = charObj.nextChar) {
                charObj.reflowXBegin = ((charObj.xBegin * this.scaleNumerator) / this.scaleDenominator) + this.translateX;
                charObj.reflowYBegin = ((charObj.yBegin * this.scaleNumerator) / this.scaleDenominator) + this.translateY;
                charObj.reflowXEnd = ((charObj.xEnd * this.scaleNumerator) / this.scaleDenominator) + this.translateX;
                charObj.reflowYEnd = ((charObj.yEnd * this.scaleNumerator) / this.scaleDenominator) + this.translateY;
            }
        }
        this.objs.addElement(textLine);
    }

    public void AddPathColl(PathColl pathColl) {
        this.objs.addElement(pathColl);
    }

    public void AddImageColl(ImageColl imageColl) {
        this.objs.addElement(imageColl);
    }
}
