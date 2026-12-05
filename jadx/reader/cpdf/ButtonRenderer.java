package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.graphics.RectF;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import java.util.Vector;

/* JADX INFO: compiled from: WidgetRenderer.java */
/* JADX INFO: loaded from: classes.dex */
class ButtonRenderer extends TextRenderer {
    ButtonRenderer(PdfWidgetAnnot widget) {
        super(widget);
        this.align = 17;
    }

    private boolean isRoundRadioButton() {
        return this.widget.field.flagIsSet(32768) && (this.widget.caption == null || this.widget.caption.equals("l"));
    }

    private boolean isCrossMark() {
        return this.widget.caption != null && this.widget.caption.equals("8") && this.widget.field.flagIsClear(65536);
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    PdfFont createFont(String name, float fontSize, int color) {
        return super.createFont("ZapfDingbats", fontSize, -16777216);
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    public XYRect getCharObjRect(int pos) {
        return this.widget.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.TextRenderer, com.cerience.reader.cpdf.WidgetRenderer
    protected float calcAutoFontSize() {
        XYRect userR = this.widget.getUserRect();
        int count = this.widget.getBorderStyle() == 1 ? 4 : 6;
        float fontSize = (userR.height / 100.0f) - (count * this.widget.getUserBorderWidth());
        if (fontSize < 4.0f) {
            return 4.0f;
        }
        return fontSize;
    }

    @Override // com.cerience.reader.cpdf.TextRenderer, com.cerience.reader.cpdf.WidgetRenderer
    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        float strokeWidth = this.widget.getDevBorderWidthF();
        float halfStrokeWidth = strokeWidth / 2.0f;
        float x2 = (devR.f166x + devR.width) - 1;
        float y2 = (devR.f167y + devR.height) - 1;
        float xMid = (devR.f166x + x2) / 2.0f;
        float yMid = (devR.f167y + y2) / 2.0f;
        XYRect clipBox = PdfUtils.createClipBox(devR.f166x, devR.f167y, x2, y2, strokeWidth / 2.0f);
        if (isRoundRadioButton()) {
            Vector<RenderObj> ros = new Vector<>();
            float radius = (Math.min(devR.width, devR.height) / 2.0f) - halfStrokeWidth;
            PdfColor fillColor = this.widget.getFillColor();
            PdfColor foreColor = this.widget.getForeColor();
            if (fillColor.intValue() != 0) {
                Path path = new Path();
                path.addCircle(xMid, yMid, radius, Path.Direction.CW);
                path.close();
                PathObj pathObj = new PathObj(clipBox, fillColor.intValue(), 0.0f, path, 1, 1, null, null, null);
                ros.addElement(pathObj);
            }
            if (foreColor.intValue() != 0) {
                Path path2 = new Path();
                path2.addCircle(xMid, yMid, radius, Path.Direction.CW);
                path2.close();
                PathObj pathObj2 = new PathObj(clipBox, foreColor.intValue(), strokeWidth, path2, 2, 1, null, null, null);
                ros.addElement(pathObj2);
            }
            renderBorderStyle(clipBox, devR, ros);
            PdfField.FieldValue fv = this.widget.field.getValue();
            if (fv != null && fv.isName() && fv.getName().equals(this.widget.onState.getName())) {
                Path path3 = new Path();
                path3.addCircle(xMid, yMid, radius / 2.0f, Path.Direction.CW);
                path3.close();
                PathObj pathObj3 = new PathObj(clipBox, -16777216, 0.0f, path3, 1, 1, null, null, null);
                ros.addElement(pathObj3);
                return ros;
            }
            return ros;
        }
        if (isCrossMark()) {
            Vector<RenderObj> ros2 = super.renderToObjects(devR, rectIndex, readMode);
            PdfField.FieldValue fv2 = this.widget.field.getValue();
            if (fv2 != null && fv2.isName() && fv2.getName().equals(this.widget.onState.getName())) {
                float fullBorderWidth = strokeWidth;
                if (this.widget.getBorderStyle() == 4 || this.widget.getBorderStyle() == 3) {
                    fullBorderWidth += strokeWidth;
                }
                int minWidth = (int) ((devR.width - (2.0f * fullBorderWidth)) - 6.25f);
                int minHeight = (int) ((devR.height - (2.0f * fullBorderWidth)) - 6.25f);
                float minDim = Math.min(minWidth, minHeight) / 2.0f;
                Path path4 = new Path();
                path4.moveTo(xMid - minDim, yMid - minDim);
                path4.lineTo(xMid + minDim, yMid + minDim);
                path4.moveTo(xMid - minDim, yMid + minDim);
                path4.lineTo(xMid + minDim, yMid - minDim);
                PathObj pathObj4 = new PathObj(clipBox, this.widget.getTextColor().intValue(), 4.1666665f, path4, 2, 2, null, null, null);
                ros2.addElement(pathObj4);
                return ros2;
            }
            return ros2;
        }
        return super.renderToObjects(devR, rectIndex, readMode);
    }

    @Override // com.cerience.reader.cpdf.TextRenderer, com.cerience.reader.cpdf.WidgetRenderer
    public byte[] renderToStream(XYRect userRect) {
        return null;
    }

    @Override // com.cerience.reader.cpdf.WidgetRenderer
    protected void renderBorderStyle(XYRect clipBox, XYRect devR, Vector<RenderObj> ros) {
        int upperColor;
        int lowerColor;
        if (isRoundRadioButton()) {
            int borderStyle = this.widget.getBorderStyle();
            if (borderStyle == 4 || borderStyle == 3) {
                float strokeWidth = this.widget.getDevBorderWidthF();
                float x2 = (devR.f166x + devR.width) - 1;
                float y2 = (devR.f167y + devR.height) - 1;
                float xMid = (devR.f166x + x2) / 2.0f;
                float yMid = (devR.f167y + y2) / 2.0f;
                float radius = (Math.min(devR.width, devR.height) / 2.0f) - ((3.0f * strokeWidth) / 2.0f);
                RectF r = new RectF(xMid - radius, yMid - radius, xMid + radius, yMid + radius);
                if (borderStyle == 4) {
                    upperColor = -8355712;
                    lowerColor = -3618616;
                } else {
                    upperColor = -1;
                    lowerColor = -4259840;
                }
                Path path = new Path();
                path.addArc(r, 135.0f, 180.0f);
                PathObj pathObj = new PathObj(clipBox, upperColor, strokeWidth, path, 2, 1, null, null, null);
                ros.addElement(pathObj);
                Path path2 = new Path();
                path2.addArc(r, 315.0f, 180.0f);
                PathObj pathObj2 = new PathObj(clipBox, lowerColor, strokeWidth, path2, 2, 1, null, null, null);
                ros.addElement(pathObj2);
                return;
            }
            return;
        }
        super.renderBorderStyle(clipBox, devR, ros);
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected void adjustVertAlignment(Vector<TextObj> textObjs, XYRect textRect, float curY) {
        TextObj textObj = textObjs.elementAt(0);
        int ascent = this.font.getAscent();
        int baseline = ascent + ((textRect.height - ascent) / 2);
        int y = textRect.f167y + baseline;
        int yOffset = y - textObj.xyUserPts[1];
        textObj.xyUserPts[1] = y;
        translateCharObjs(0, yOffset);
    }
}
