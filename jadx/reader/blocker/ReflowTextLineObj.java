package com.cerience.reader.blocker;

import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ReflowTextLineObj {
    public Vector<TextObj> textObjs = new Vector<>(5, 5);
    public Vector<XYRect> underlines;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;

    public void AddTextObj(TextObj textObj) {
        if (this.textObjs.isEmpty()) {
            this.xBegin = textObj.userBBox.f166x;
            this.yBegin = textObj.userBBox.f167y;
            this.xEnd = textObj.userBBox.f166x + textObj.userBBox.width;
            this.yEnd = textObj.userBBox.f167y + textObj.userBBox.height;
        } else {
            this.xBegin = Math.min(this.xBegin, textObj.userBBox.f166x);
            this.yBegin = Math.min(this.yBegin, textObj.userBBox.f167y);
            this.xEnd = Math.max(this.xEnd, textObj.userBBox.f166x + textObj.userBBox.width);
            this.yEnd = Math.max(this.yEnd, textObj.userBBox.f167y + textObj.userBBox.height);
        }
        this.textObjs.addElement(textObj);
    }

    public void AddUnderline(int xBeginA, int xEndA, int baselineA) {
        if (this.underlines == null) {
            this.underlines = new Vector<>(3, 3);
        }
        XYRect bbox = new XYRect(xBeginA, baselineA + 1, xEndA - xBeginA, 2);
        this.underlines.addElement(bbox);
    }
}
