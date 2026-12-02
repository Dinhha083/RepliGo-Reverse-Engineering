package com.cerience.reader.blocker;

import com.cerience.reader.pdf.LinkAction;
import com.cerience.reader.render.XYRect;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PageRect {
    public static final int GOTO = 3;
    public static final int NONE = 0;
    public static final int SEARCH = 2;
    public static final int SELECTION = 1;
    public static final int URL = 4;
    public Vector<Integer> baselines;
    public int charEnd;
    public int charStart;
    public LinkAction link;
    public Vector<XYRect> rects;
    public String str;
    public int type;
    public Vector<Integer> wModes;

    public PageRect() {
        this.rects = new Vector<>();
        this.type = 0;
    }

    public PageRect(Vector<XYRect> rectsA, int typeA) {
        this.rects = rectsA;
        this.type = typeA;
    }

    public PageRect(Vector<XYRect> rectsA, LinkAction linkA, int typeA, int charStartA, int charEndA) {
        this.rects = rectsA;
        this.link = linkA;
        this.type = typeA;
        this.charStart = charStartA;
        this.charEnd = charEndA;
    }

    public PageRect(Vector<XYRect> rectsA, String uriA, int typeA, int charStartA, int charEndA) {
        this.rects = rectsA;
        this.str = uriA;
        this.type = typeA;
        this.charStart = charStartA;
        this.charEnd = charEndA;
    }

    public PageRect(Vector<XYRect> rectsA, Vector<Integer> baselinesA, Vector<Integer> wModesA, String strA, int typeA) {
        this.rects = rectsA;
        this.baselines = baselinesA;
        this.wModes = wModesA;
        this.str = strA;
        this.type = typeA;
    }
}
