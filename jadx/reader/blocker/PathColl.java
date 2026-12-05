package com.cerience.reader.blocker;

import com.cerience.reader.render.PathObj;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PathColl {
    public int area;
    boolean bFilled;
    boolean bHorLine;
    boolean bInBlock;
    boolean bVertLine;
    public int height;
    public int layer;
    public Vector<PathObj> pathObjs;
    public int width;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;

    public PathColl(PathObj pathObjA, boolean bHorLineA, boolean bVertLineA, int layerA) {
        this.pathObjs = new Vector<>(25, 15);
        this.pathObjs.addElement(pathObjA);
        if (pathObjA.userClipBox != null) {
            this.xBegin = Math.max(pathObjA.userBBox.f166x, pathObjA.userClipBox.f166x);
            this.yBegin = Math.max(pathObjA.userBBox.f167y, pathObjA.userClipBox.f167y);
            this.xEnd = Math.min(pathObjA.userBBox.f166x + pathObjA.userBBox.width, pathObjA.userClipBox.f166x + pathObjA.userClipBox.width);
            this.yEnd = Math.min(pathObjA.userBBox.f167y + pathObjA.userBBox.height, pathObjA.userClipBox.f167y + pathObjA.userClipBox.height);
        } else {
            this.xBegin = pathObjA.userBBox.f166x;
            this.yBegin = pathObjA.userBBox.f167y;
            this.xEnd = pathObjA.userBBox.f166x + pathObjA.userBBox.width;
            this.yEnd = pathObjA.userBBox.f167y + pathObjA.userBBox.height;
        }
        this.bHorLine = bHorLineA;
        this.bVertLine = bVertLineA;
        this.layer = layerA;
        this.width = this.xEnd - this.xBegin;
        if (this.width <= 0) {
            this.width = 1;
        }
        this.height = this.yEnd - this.yBegin;
        if (this.height <= 0) {
            this.height = 1;
        }
        this.area = this.width * this.height;
        if ((pathObjA.pathFlags & 1) != 0 && ((pathObjA.pathFlags & 4) == 0 || pathObjA.numSegments <= 5)) {
            this.bFilled = true;
        }
        this.bInBlock = false;
    }

    public PathColl(Vector<PathObj> pathObjsA, boolean bHorLineA, boolean bVertLineA, int layerA) {
        this.pathObjs = pathObjsA;
        PathObj pathObj = this.pathObjs.elementAt(0);
        this.xBegin = pathObj.userBBox.f166x;
        this.yBegin = pathObj.userBBox.f167y;
        this.xEnd = pathObj.userBBox.f166x + pathObj.userBBox.width;
        this.yEnd = pathObj.userBBox.f167y + pathObj.userBBox.height;
        this.bHorLine = bHorLineA;
        this.bVertLine = bVertLineA;
        this.layer = layerA;
        this.width = this.xEnd - this.xBegin;
        if (this.width <= 0) {
            this.width = 1;
        }
        this.height = this.yEnd - this.yBegin;
        if (this.height <= 0) {
            this.height = 1;
        }
        this.area = this.width * this.height;
        if ((pathObj.pathFlags & 1) != 0 && ((pathObj.pathFlags & 4) == 0 || pathObj.numSegments <= 5)) {
            this.bFilled = true;
        }
        this.bInBlock = false;
    }

    public void addPathObj(PathObj pathObjA) {
        this.pathObjs.addElement(pathObjA);
        if (pathObjA.userClipBox != null) {
            this.xBegin = Math.min(Math.max(pathObjA.userBBox.f166x, pathObjA.userClipBox.f166x), this.xBegin);
            this.yBegin = Math.min(Math.max(pathObjA.userBBox.f167y, pathObjA.userClipBox.f167y), this.yBegin);
            this.xEnd = Math.max(Math.min(pathObjA.userBBox.f166x + pathObjA.userBBox.width, pathObjA.userClipBox.f166x + pathObjA.userClipBox.width), this.xEnd);
            this.yEnd = Math.max(Math.min(pathObjA.userBBox.f167y + pathObjA.userBBox.height, pathObjA.userClipBox.f167y + pathObjA.userClipBox.height), this.yEnd);
        } else {
            this.xBegin = Math.min(pathObjA.userBBox.f166x, this.xBegin);
            this.yBegin = Math.min(pathObjA.userBBox.f167y, this.yBegin);
            this.xEnd = Math.max(pathObjA.userBBox.f166x + pathObjA.userBBox.width, this.xEnd);
            this.yEnd = Math.max(pathObjA.userBBox.f167y + pathObjA.userBBox.height, this.yEnd);
        }
        this.width = this.xEnd - this.xBegin;
        if (this.width <= 0) {
            this.width = 1;
        }
        this.height = this.yEnd - this.yBegin;
        if (this.height <= 0) {
            this.height = 1;
        }
        this.area = this.width * this.height;
    }

    public void append(Vector<PathObj> newPathObjs) {
        this.pathObjs.addAll(newPathObjs);
    }
}
