package com.cerience.reader.blocker;

import com.cerience.reader.render.ImageObj;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ImageColl {
    public int area;
    public int height;
    public Vector<ImageObj> imageObjs = new Vector<>(1, 10);
    public int layer;
    public int width;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;

    public ImageColl(ImageObj imageObjA, int layerA) {
        this.imageObjs.addElement(imageObjA);
        if (imageObjA.userClipBox != null) {
            this.xBegin = Math.max(imageObjA.userBBox.f166x, imageObjA.userClipBox.f166x);
            this.yBegin = Math.max(imageObjA.userBBox.f167y, imageObjA.userClipBox.f167y);
            this.xEnd = Math.min(imageObjA.userBBox.f166x + imageObjA.userBBox.width, imageObjA.userClipBox.f166x + imageObjA.userClipBox.width);
            this.yEnd = Math.min(imageObjA.userBBox.f167y + imageObjA.userBBox.height, imageObjA.userClipBox.f167y + imageObjA.userClipBox.height);
        } else {
            this.xBegin = imageObjA.userBBox.f166x;
            this.yBegin = imageObjA.userBBox.f167y;
            this.xEnd = imageObjA.userBBox.f166x + imageObjA.userBBox.width;
            this.yEnd = imageObjA.userBBox.f167y + imageObjA.userBBox.height;
        }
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
    }

    public void addImageObj(ImageObj imageObjA) {
        this.imageObjs.addElement(imageObjA);
        if (imageObjA.userClipBox != null) {
            this.xBegin = Math.min(Math.max(imageObjA.userBBox.f166x, imageObjA.userClipBox.f166x), this.xBegin);
            this.yBegin = Math.min(Math.max(imageObjA.userBBox.f167y, imageObjA.userClipBox.f167y), this.yBegin);
            this.xEnd = Math.max(Math.min(imageObjA.userBBox.f166x + imageObjA.userBBox.width, imageObjA.userClipBox.f166x + imageObjA.userClipBox.width), this.xEnd);
            this.yEnd = Math.max(Math.min(imageObjA.userBBox.f167y + imageObjA.userBBox.height, imageObjA.userClipBox.f167y + imageObjA.userClipBox.height), this.yEnd);
        } else {
            this.xBegin = Math.min(imageObjA.userBBox.f166x, this.xBegin);
            this.yBegin = Math.min(imageObjA.userBBox.f167y, this.yBegin);
            this.xEnd = Math.max(imageObjA.userBBox.f166x + imageObjA.userBBox.width, this.xEnd);
            this.yEnd = Math.max(imageObjA.userBBox.f167y + imageObjA.userBBox.height, this.yEnd);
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
}
