package com.cerience.reader.render;

import android.graphics.Rect;
import android.graphics.RectF;

/* JADX INFO: loaded from: classes.dex */
public class XYRect {
    public int height;
    public int width;

    /* JADX INFO: renamed from: x */
    public int f166x;

    /* JADX INFO: renamed from: y */
    public int f167y;

    public XYRect() {
    }

    public XYRect(int xA, int yA, int widthA, int heightA) {
        this.f166x = xA;
        this.f167y = yA;
        this.width = widthA;
        this.height = heightA;
    }

    public XYRect(XYRect rectA) {
        this.f166x = rectA.f166x;
        this.f167y = rectA.f167y;
        this.width = rectA.width;
        this.height = rectA.height;
    }

    public Rect getRect() {
        Rect rect = new Rect();
        rect.left = this.f166x;
        rect.top = this.f167y;
        rect.right = this.f166x + this.width;
        rect.bottom = this.f167y + this.height;
        return rect;
    }

    public RectF getRectF() {
        RectF rect = new RectF();
        rect.left = this.f166x;
        rect.top = this.f167y;
        rect.right = this.f166x + this.width;
        rect.bottom = this.f167y + this.height;
        return rect;
    }

    public boolean equals(XYRect rect) {
        return rect.f166x == this.f166x && rect.width == this.width && rect.f167y == this.f167y && rect.height == this.height;
    }

    public boolean adjoins(XYRect rect) {
        if (rect.f167y == this.f167y && rect.height == this.height) {
            int x2 = this.f166x + this.width + 1;
            return rect.f166x <= x2 && rect.f166x + rect.width >= x2;
        }
        if (rect.f166x != this.f166x || rect.width != this.width) {
            return false;
        }
        int y2 = this.f167y + this.height + 1;
        return rect.f167y <= y2 && rect.f167y + rect.height >= y2;
    }

    public boolean contains(int xA, int yA) {
        return xA >= this.f166x && xA <= this.f166x + this.width && yA >= this.f167y && yA <= this.f167y + this.height;
    }

    public boolean contains(XYRect rect) {
        return rect.f166x >= this.f166x && rect.f167y >= this.f167y && rect.f166x + rect.width <= this.f166x + this.width && rect.f167y + rect.height <= this.f167y + this.height;
    }

    public void intersect(XYRect rect) {
        if (rect.f166x >= this.f166x) {
            int right = this.f166x + this.width;
            this.f166x = Math.min(rect.f166x, this.f166x + this.width);
            this.width = right - this.f166x;
        }
        if (rect.f167y >= this.f167y) {
            int bottom = this.f167y + this.height;
            this.f167y = Math.min(rect.f167y, this.f167y + this.height);
            this.height = bottom - this.f167y;
        }
        if (rect.f166x + rect.width <= this.f166x + this.width) {
            this.width = Math.max(0, (rect.f166x + rect.width) - this.f166x);
        }
        if (rect.f167y + rect.height <= this.f167y + this.height) {
            this.height = Math.max(0, (rect.f167y + rect.height) - this.f167y);
        }
    }

    public static boolean intersects(XYRect rectA, XYRect rectB) {
        return rectB.f166x <= rectA.f166x + rectA.width && rectB.f167y <= rectA.f167y + rectA.height && rectB.f166x + rectB.width >= rectA.f166x && rectB.f167y + rectB.height >= rectA.f167y;
    }

    public void set(int x, int y, int width, int height) {
        this.f166x = x;
        this.f167y = y;
        this.width = width;
        this.height = height;
    }

    public void translate(int horizontal, int vertical) {
        this.f166x += horizontal;
        this.f167y += vertical;
    }

    public void union(XYRect rect) {
        int x1 = Math.min(this.f166x, rect.f166x);
        int y1 = Math.min(this.f167y, rect.f167y);
        int x2 = Math.max(this.f166x + this.width, rect.f166x + rect.width);
        int y2 = Math.max(this.f167y + this.height, rect.f167y + rect.height);
        this.f166x = x1;
        this.f167y = y1;
        this.width = x2 - x1;
        this.height = y2 - y1;
    }

    public void union(int x, int y, int width, int height) {
        int x1 = Math.min(x, x);
        int y1 = Math.min(y, y);
        int x2 = Math.max(x + width, x + width);
        int y2 = Math.max(y + height, y + height);
        int width2 = x2 - x1;
        int height2 = y2 - y1;
    }
}
