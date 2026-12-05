package com.cerience.reader.blocker;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class BlockObj {
    public static final int BLOCKTYPEANNOTATION = 4;
    public static final int BLOCKTYPEGRAPHIC = 2;
    public static final int BLOCKTYPETABLE = 3;
    public static final int BLOCKTYPETEXT = 1;
    public int backgroundColor;
    public int direction;
    public int layer;
    public int reflowXBegin;
    public int reflowXEnd;
    public int reflowYBegin;
    public int reflowYEnd;
    public int type;
    public int wMode;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;
    public BlockObj nextBlock = null;
    public BlockObj prevBlock = null;
    public Vector<Object> objs = new Vector<>(15, 10);

    public BlockObj(int xBeginA, int yBeginA, int xEndA, int yEndA, int layerA, int backgroundColorA, int typeA, int directionA, int wModeA) {
        this.xBegin = xBeginA;
        this.yBegin = yBeginA;
        this.xEnd = xEndA;
        this.yEnd = yEndA;
        this.layer = layerA;
        this.type = typeA;
        this.direction = directionA;
        this.wMode = wModeA;
        this.backgroundColor = backgroundColorA;
    }

    public void AddTextLine(TextLineObj textLineObj) {
        if (this.objs.isEmpty()) {
            this.xBegin = textLineObj.xBegin;
            this.yBegin = textLineObj.yBegin;
            this.xEnd = textLineObj.xEnd;
            this.yEnd = textLineObj.yEnd;
        } else {
            this.xBegin = Math.min(this.xBegin, textLineObj.xBegin);
            this.xEnd = Math.max(this.xEnd, textLineObj.xEnd);
            this.yBegin = Math.min(this.yBegin, textLineObj.yBegin);
            this.yEnd = Math.max(this.yEnd, textLineObj.yEnd);
        }
        this.objs.addElement(textLineObj);
    }

    public void AddPathColl(PathColl pathCollA) {
        if (this.objs.isEmpty()) {
            this.xBegin = pathCollA.xBegin;
            this.yBegin = pathCollA.yBegin;
            this.xEnd = pathCollA.xEnd;
            this.yEnd = pathCollA.yEnd;
        } else {
            this.xBegin = Math.min(this.xBegin, pathCollA.xBegin);
            this.yBegin = Math.min(this.yBegin, pathCollA.yBegin);
            this.xEnd = Math.max(this.xEnd, pathCollA.xEnd);
            this.yEnd = Math.max(this.yEnd, pathCollA.yEnd);
        }
        this.objs.addElement(pathCollA);
    }

    public void AddImageColl(ImageColl imageCollA) {
        if (this.objs.isEmpty()) {
            this.xBegin = imageCollA.xBegin;
            this.yBegin = imageCollA.yBegin;
            this.xEnd = imageCollA.xEnd;
            this.yEnd = imageCollA.yEnd;
        } else {
            this.xBegin = Math.min(this.xBegin, imageCollA.xBegin);
            this.yBegin = Math.min(this.yBegin, imageCollA.yBegin);
            this.xEnd = Math.max(this.xEnd, imageCollA.xEnd);
            this.yEnd = Math.max(this.yEnd, imageCollA.yEnd);
        }
        this.objs.addElement(imageCollA);
    }

    public void AddObj(Object obj) {
        this.objs.addElement(obj);
    }
}
