package com.cerience.reader.blocker;

import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;

/* JADX INFO: loaded from: classes.dex */
public class Location {
    public static final int OPT_CENTER = 1;
    public static final int OPT_NONE = 0;
    public static final int TYPE_IMAGE_RECT = 1;
    public static final int TYPE_NONE = 0;
    public static final int TYPE_PAGE_BOTTOM = 6;
    public static final int TYPE_PAGE_OFFSET = 7;
    public static final int TYPE_PAGE_RECT = 8;
    public static final int TYPE_PAGE_TOP = 9;
    public static final int TYPE_PDF_POINT = 10;
    public static final int TYPE_TEXT_RANGE = 4;
    public static final int TYPE_TEXT_RECT = 5;
    public static final int TYPE_TEXT_SEARCH = 2;
    public static final int TYPE_TEXT_TTS = 3;
    private Object object;
    private int opt;
    private int type;

    public Location() {
        reset();
    }

    public int getType() {
        return this.type;
    }

    public int getOptions() {
        return this.opt;
    }

    public XYPoint getPoint() {
        return (XYPoint) this.object;
    }

    public ObjRange getRange() {
        return (ObjRange) this.object;
    }

    public XYRect getRect() {
        return (XYRect) this.object;
    }

    public String getString() {
        return (String) this.object;
    }

    public void reset() {
        this.type = 0;
        this.object = null;
    }

    public void set(int typeA, Object objectA, int optA) {
        this.type = typeA;
        this.object = objectA;
        this.opt = optA;
    }
}
