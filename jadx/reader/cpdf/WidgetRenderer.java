package com.cerience.reader.cpdf;

import android.graphics.Path;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class WidgetRenderer {
    protected static final int DARK_GRAY = -8355712;
    protected static final int DARK_RED = -4259840;
    protected static final int LIGHT_GRAY = -3618616;
    PdfWidgetAnnot widget;

    class RenderAppearanceResult {
        String fontName;

        RenderAppearanceResult() {
        }
    }

    WidgetRenderer(PdfWidgetAnnot widget) {
        this.widget = widget;
    }

    boolean allowTextInput() {
        return true;
    }

    protected float calcAutoFontSize() {
        return 0.0f;
    }

    String getFontRsrcName() {
        return null;
    }

    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        Vector<RenderObj> ros = new Vector<>();
        if (this.widget.getFillColor().isValid()) {
            Path path = new Path();
            path.addRect(devR.f166x, devR.f167y, (devR.f166x + devR.width) - 1, (devR.f167y + devR.height) - 1, Path.Direction.CW);
            path.close();
            PathObj pathObj = new PathObj(devR, this.widget.getFillColor().intValue(), 0.0f, path, 1, 4, null, null, null);
            ros.addElement(pathObj);
        }
        if (this.widget.getForeColor().isValid() && this.widget.getBorderStyle() != 5) {
            float strokeWidth = this.widget.getDevBorderWidthF();
            float halfStrokeWidth = strokeWidth / 2.0f;
            float x1 = devR.f166x + halfStrokeWidth;
            float y1 = devR.f167y + halfStrokeWidth;
            float x2 = ((devR.f166x + devR.width) - 1) - halfStrokeWidth;
            float y2 = ((devR.f167y + devR.height) - 1) - halfStrokeWidth;
            Path path2 = new Path();
            path2.addRect(x1, y1, x2, y2, Path.Direction.CW);
            path2.close();
            PathObj pathObj2 = new PathObj(devR, this.widget.getForeColor().intValue(), strokeWidth, path2, 2, 4, null, null, null);
            ros.addElement(pathObj2);
        }
        renderBorderStyle(devR, devR, ros);
        return ros;
    }

    public byte[] renderToStream(XYRect userRect) {
        return null;
    }

    protected void renderBorderStyle(XYRect clipBox, XYRect devR, Vector<RenderObj> ros) {
        int borderStyle = this.widget.getBorderStyle();
        if (borderStyle == 5 && this.widget.getForeColor().isValid()) {
            float strokeWidth = this.widget.getDevBorderWidthF();
            float x1 = devR.f166x;
            float x2 = (devR.f166x + devR.width) - 1;
            float y = ((devR.f167y + devR.height) - 1) - (strokeWidth / 2.0f);
            Path path = new Path();
            path.moveTo(x1, y);
            path.lineTo(x2, y);
            PathObj pathObj = new PathObj(clipBox, this.widget.getForeColor().intValue(), strokeWidth, path, 2, 1, null, null, null);
            ros.addElement(pathObj);
            return;
        }
        if (borderStyle == 4 || borderStyle == 3) {
            float strokeWidth2 = this.widget.getDevBorderWidthF();
            float x3 = devR.f166x + strokeWidth2;
            float y1 = devR.f167y + strokeWidth2;
            float x4 = ((devR.f166x + devR.width) - 1) - strokeWidth2;
            float y2 = ((devR.f167y + devR.height) - 1) - strokeWidth2;
            Path path2 = new Path();
            path2.moveTo(x3, y2);
            path2.lineTo(x3, y1);
            path2.lineTo(x4, y1);
            path2.lineTo(x4 - strokeWidth2, y1 + strokeWidth2);
            path2.lineTo(x3 + strokeWidth2, y1 + strokeWidth2);
            path2.lineTo(x3 + strokeWidth2, y2 - strokeWidth2);
            path2.close();
            int upperColor = borderStyle == 4 ? DARK_GRAY : -1;
            PathObj pathObj2 = new PathObj(clipBox, upperColor, strokeWidth2, path2, 1, 6, null, null, null);
            ros.addElement(pathObj2);
            Path path3 = new Path();
            path3.moveTo(x3, y2);
            path3.lineTo(x4, y2);
            path3.lineTo(x4, y1);
            path3.lineTo(x4 - strokeWidth2, y1 + strokeWidth2);
            path3.lineTo(x4 - strokeWidth2, y2 - strokeWidth2);
            path3.lineTo(x3 + strokeWidth2, y2 - strokeWidth2);
            path3.close();
            PathObj pathObj3 = new PathObj(clipBox, LIGHT_GRAY, strokeWidth2, path3, 1, 6, null, null, null);
            ros.addElement(pathObj3);
        }
    }

    protected RenderAppearanceResult renderAppearanceStream(DataOutputStream dos) throws Exception {
        return null;
    }

    protected void renderBorders(DataOutputStream dos) throws Exception {
        float strokeWidth = this.widget.getUserBorderWidth();
        PdfColor fillColor = this.widget.getFillColor();
        if (fillColor.isValid()) {
            dos.writeBytes(PdfUtils.renderColorOp(fillColor, false));
            dos.write(10);
        }
        PdfColor foreColor = this.widget.getForeColor();
        if (foreColor.isValid()) {
            dos.writeBytes(PdfUtils.renderColorOp(foreColor, true));
            dos.write(10);
        }
        if (strokeWidth != 1.0f) {
            dos.writeBytes(PdfUtils.fltToNumberStr(strokeWidth, 2));
            dos.writeBytes(" w\n");
        }
        XYRect userRect = this.widget.getUserRect();
        if (fillColor.isValid()) {
            dos.writeBytes("0 0 ");
            dos.writeBytes(PdfUtils.intToFloatStr(userRect.width, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfUtils.intToFloatStr(userRect.height, 4, 100));
            dos.writeBytes(" re\n");
            dos.writeBytes("f\n");
        }
        renderBorderStyle(dos, userRect);
        if (foreColor.isValid() && strokeWidth != 0.0f) {
            float halfStrokeWidth = strokeWidth / 2.0f;
            dos.writeBytes(PdfUtils.fltToNumberStr(halfStrokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToNumberStr(halfStrokeWidth, 4));
            dos.write(32);
            if (this.widget.rotate == 90 || this.widget.rotate == 270 || this.widget.rotate == -90) {
                dos.writeBytes(PdfUtils.fltToNumberStr((userRect.height / 100.0f) - strokeWidth, 4));
                dos.write(32);
                dos.writeBytes(PdfUtils.fltToNumberStr((userRect.width / 100.0f) - strokeWidth, 4));
            } else {
                dos.writeBytes(PdfUtils.fltToNumberStr((userRect.width / 100.0f) - strokeWidth, 4));
                dos.write(32);
                dos.writeBytes(PdfUtils.fltToNumberStr((userRect.height / 100.0f) - strokeWidth, 4));
            }
            dos.writeBytes(" re\n");
            dos.writeBytes("S\n");
        }
    }

    protected void renderBorderStyle(DataOutputStream dos, XYRect userR) throws Exception {
        int borderStyle = this.widget.getBorderStyle();
        if (borderStyle == 5 && this.widget.getForeColor().isValid()) {
            float y = this.widget.getDevBorderWidthF() / 2.0f;
            float x2 = userR.width / 100.0f;
            dos.writeBytes(PdfUtils.renderColorOp(this.widget.getForeColor(), false));
            dos.write(10);
            dos.writeBytes(PdfUtils.fltToFloatStr(0.0f, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y, 4));
            dos.writeBytes(" m\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x2, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y, 4));
            dos.writeBytes(" l\n");
            return;
        }
        if (borderStyle == 4 || borderStyle == 3) {
            float strokeWidth = this.widget.getUserBorderWidth();
            float x3 = (userR.width / 100.0f) - strokeWidth;
            float y2 = (userR.height / 100.0f) - strokeWidth;
            int upperColor = borderStyle == 4 ? DARK_GRAY : -1;
            dos.writeBytes(PdfUtils.renderColorOp(new PdfColor(upperColor), false));
            dos.write(10);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.writeBytes(" m\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3 - strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2 - strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2 - strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes("f\n");
            dos.writeBytes(PdfUtils.renderColorOp(new PdfColor(LIGHT_GRAY), false));
            dos.write(10);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.writeBytes(" m\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3 - strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(y2 - strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(x3 - strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.write(32);
            dos.writeBytes(PdfUtils.fltToFloatStr(strokeWidth + strokeWidth, 4));
            dos.writeBytes(" l\n");
            dos.writeBytes("f\n");
        }
    }
}
