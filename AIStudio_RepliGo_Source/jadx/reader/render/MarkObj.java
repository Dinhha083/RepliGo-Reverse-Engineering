package com.cerience.reader.render;

/* JADX INFO: loaded from: classes.dex */
public class MarkObj extends RenderObj {
    public boolean bFormStart;
    public int formDepth;

    public MarkObj(XYRect bboxA, boolean bFormStartA, int formDepthA) {
        super(bboxA, -1, null, null, null);
        this.bFormStart = bFormStartA;
        this.formDepth = formDepthA;
    }

    @Override // com.cerience.reader.render.RenderObj
    public int getObjSize() {
        int size = super.getObjSize();
        return size + 4;
    }

    @Override // com.cerience.reader.render.RenderObj
    public void render(RenderComps renderComps) {
    }
}
