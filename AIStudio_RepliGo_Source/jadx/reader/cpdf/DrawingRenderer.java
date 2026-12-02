package com.cerience.reader.cpdf;

import android.graphics.Path;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class DrawingRenderer extends AnnotRenderer {
    private static final int SHAPE_NONE = 1;
    private static final int SHAPE_OVAL = 2;
    private static final int SHAPE_RECT = 1;

    DrawingRenderer(PdfAnnot annot) {
        super(annot);
    }

    @Override // com.cerience.reader.cpdf.AnnotRenderer
    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        Vector<RenderObj> ros = new Vector<>();
        float strokeWidth = this.annot.getDevBorderWidthF();
        PdfColor fillColor = this.annot.getFillColor();
        if (fillColor.isValid()) {
            Path path = renderPath(devR, 2.0f * strokeWidth);
            PathObj pathObj = new PathObj(devR, fillColor.intValue(), 0.0f, path, 1, getPathSegmentCount(), null, null, null);
            pathObj.setNoAntialiasMode(true);
            renderOpacity(pathObj);
            ros.addElement(pathObj);
        }
        if (this.annot.getForeColor().isValid() && this.annot.getBorderStyle() != 5 && strokeWidth != 0.0f) {
            Path path2 = renderPath(devR, strokeWidth);
            PathObj pathObj2 = new PathObj(devR, this.annot.getForeColor().intValue(), strokeWidth, path2, 2, getPathSegmentCount(), null, null, null);
            pathObj2.setNoAntialiasMode(fillColor.isValid());
            renderOpacity(pathObj2);
            ros.addElement(pathObj2);
        }
        renderBorderStyle(devR, devR, ros);
        return ros;
    }

    protected void renderOpacity(RenderObj obj) {
        if (this.annot.getOpacity() != 100) {
            obj.setFillOpacity(((double) this.annot.getOpacity()) / 100.0d);
            obj.setBlendMode(0);
        }
    }

    protected int getShape() {
        return (this.annot.getType() != 12 && this.annot.getType() == 13) ? 2 : 1;
    }

    protected int getPathSegmentCount() {
        if (this.annot.getType() == 12) {
            return 4;
        }
        return this.annot.getType() != 13 ? 0 : 12;
    }

    protected Path renderPath(XYRect devR, float strokeWidth) {
        float halfStrokeWidth = strokeWidth / 2.0f;
        float x1 = devR.f166x + halfStrokeWidth;
        float y1 = devR.f167y + halfStrokeWidth;
        float x2 = ((devR.f166x + devR.width) - 1) - halfStrokeWidth;
        float y2 = ((devR.f167y + devR.height) - 1) - halfStrokeWidth;
        Path path = new Path();
        int shape = getShape();
        if (shape == 1) {
            path.addRect(x1, y1, x2, y2, Path.Direction.CW);
            path.close();
        } else if (shape == 2) {
            float xMidpt = (x1 + x2) / 2.0f;
            float yMidpt = (y1 + y2) / 2.0f;
            float xOffset = devR.width * 0.27f;
            float yOffset = devR.height * 0.27f;
            path.moveTo(xMidpt, y1);
            path.cubicTo(xMidpt + xOffset, y1, x2, yMidpt - yOffset, x2, yMidpt);
            path.cubicTo(x2, yMidpt + yOffset, xMidpt + xOffset, y2, xMidpt, y2);
            path.cubicTo(xMidpt - xOffset, y2, x1, yMidpt + yOffset, x1, yMidpt);
            path.cubicTo(x1, yMidpt - yOffset, xMidpt - xOffset, y1, xMidpt, y1);
            path.close();
        }
        return path;
    }

    protected void renderBorderStyle(XYRect devR, XYRect clipBox, Vector<RenderObj> ros) {
    }

    @Override // com.cerience.reader.cpdf.AnnotRenderer
    protected void renderAppearanceStream(DataOutputStream dos) throws Exception {
        float borderWidth = this.annot.getUserBorderWidth();
        PdfColor fillColor = this.annot.getFillColor();
        if (fillColor.isValid()) {
            dos.writeBytes(PdfUtils.renderColorOp(fillColor, false));
            dos.write(10);
        }
        PdfColor foreColor = this.annot.getForeColor();
        if (foreColor.isValid()) {
            dos.writeBytes(PdfUtils.renderColorOp(foreColor, true));
            dos.write(10);
        }
        if (borderWidth != 1.0f) {
            dos.writeBytes(PdfUtils.fltToNumberStr(borderWidth, 2));
            dos.writeBytes(" w\n");
        }
        renderOpacity(dos);
        int strokeWidth = (int) (100.0f * borderWidth);
        int halfStrokeWidth = strokeWidth / 2;
        XYRect userRect = this.annot.getUserRect();
        userRect.f166x += halfStrokeWidth;
        userRect.f167y += halfStrokeWidth;
        userRect.width -= strokeWidth;
        userRect.height -= strokeWidth;
        if (fillColor.isValid()) {
            renderShape(dos, userRect);
            dos.writeBytes("f\n");
        }
        renderBorderStyle(dos, userRect);
        if (foreColor.isValid() && strokeWidth != 0.0f) {
            renderShape(dos, userRect);
            dos.writeBytes("S\n");
        }
    }

    protected void renderShape(DataOutputStream dos, XYRect userRect) throws Exception {
        int shape = getShape();
        if (shape == 1) {
            dos.writeBytes(PdfUtils.intToNumberStr(userRect.f166x, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfUtils.intToNumberStr(userRect.f167y, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfUtils.intToNumberStr(userRect.width, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfUtils.intToNumberStr(userRect.height, 4, 100));
            dos.writeBytes(" re\n");
            return;
        }
        if (shape == 2) {
            float borderWidth = this.annot.getUserBorderWidth();
            float x1 = (userRect.f166x / 100.0f) + (borderWidth / 2.0f);
            float y1 = (userRect.f167y / 100.0f) + (borderWidth / 2.0f);
            float x2 = (((userRect.f166x + userRect.width) - 1) / 100.0f) - (borderWidth / 2.0f);
            float y2 = (((userRect.f167y + userRect.height) - 1) / 100.0f) - (borderWidth / 2.0f);
            float xMidpt = (x1 + x2) / 2.0f;
            float yMidpt = (y1 + y2) / 2.0f;
            float xOffset = (userRect.width / 100.0f) * 0.27f;
            float yOffset = (userRect.height / 100.0f) * 0.27f;
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y1, 4));
            dos.writeBytes(" m\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt + xOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y1, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(x2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt - yOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(x2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt, 4));
            dos.writeBytes(" c\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt + yOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt + xOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.writeBytes(" c\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt - xOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(x1, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt + yOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(x1, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt, 4));
            dos.writeBytes(" c\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x1, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(yMidpt - yOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt - xOffset, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y1, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(xMidpt, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y1, 4));
            dos.writeBytes(" c\n");
            dos.writeBytes("h\n");
        }
    }

    protected void renderOpacity(DataOutputStream dos) throws Exception {
        if (this.annot.getOpacity() != 100) {
            dos.writeBytes("/R0 gs\n");
        }
    }

    protected void renderBorderStyle(DataOutputStream dos, XYRect userR) throws Exception {
    }
}
