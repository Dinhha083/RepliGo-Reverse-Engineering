package com.cerience.reader.cpdf;

import android.graphics.Path;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: compiled from: WidgetRenderer.java */
/* JADX INFO: loaded from: classes.dex */
class ChoiceRenderer extends TextRenderer {
    ChoiceRenderer(PdfWidgetAnnot widget) {
        super(widget);
        this.align = 0;
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    public XYRect getCharObjRect(int pos) {
        return this.widget.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.TextRenderer, com.cerience.reader.cpdf.WidgetRenderer
    public Vector<RenderObj> renderToObjects(XYRect devR, int rectIndex, boolean readMode) {
        String[] selected;
        Vector<RenderObj> ros = super.renderToObjects(devR, rectIndex, readMode);
        if (!this.widget.getField().hasDropDown() && (selected = PdfUtils.getFieldValues(this.widget.getField())) != null) {
            int yMin = 0;
            int yMax = 0;
            int[] textYs = new int[ros.size()];
            for (int i = 0; i < ros.size(); i++) {
                RenderObj obj = ros.elementAt(i);
                if (obj instanceof TextObj) {
                    TextObj textObj = (TextObj) obj;
                    textYs[i] = textObj.userBBox.f167y;
                    String item = new String(textObj.text);
                    for (String value : selected) {
                        if (item.startsWith(value)) {
                            if (yMin == 0) {
                                yMin = textObj.userBBox.f167y;
                            }
                            yMax = textObj.userBBox.f167y + textObj.userBBox.height;
                            break;
                        }
                    }
                }
            }
            XYRect textR = getTextRect();
            int bottom = textR.f167y + textR.height;
            int dy = 0;
            if (yMax > bottom) {
                if (yMax - yMin <= textR.height) {
                    for (int y : textYs) {
                        if (textR.height + y >= yMax) {
                            dy = textR.f167y - y;
                            break;
                        }
                    }
                } else {
                    dy = textR.f167y - yMin;
                }
            }
            TextObj curTextObj = null;
            TextObj prevTextObj = null;
            int curIndex = 0;
            int i2 = 0;
            while (i2 < ros.size()) {
                RenderObj obj2 = ros.elementAt(i2);
                if (obj2 instanceof TextObj) {
                    TextObj nextTextObj = (TextObj) obj2;
                    if (dy != 0) {
                        nextTextObj.userBBox.f167y += dy;
                        int xySize = nextTextObj.getUserPtsSize();
                        for (int j = 1; j < xySize; j += 2) {
                            int[] iArr = nextTextObj.xyUserPts;
                            iArr[j] = iArr[j] + dy;
                        }
                    }
                    if (curTextObj != null && curTextObj.userBBox.f167y < bottom && curTextObj.userBBox.f167y + curTextObj.userBBox.height > textR.f167y) {
                        String item2 = new String(curTextObj.text);
                        for (String value2 : selected) {
                            if (item2.startsWith(value2)) {
                                curTextObj.color = -1;
                                PathObj pathObj = renderHighlightObjects(curTextObj, prevTextObj, nextTextObj);
                                ros.insertElementAt(pathObj, curIndex);
                                i2++;
                                break;
                            }
                        }
                    }
                    prevTextObj = curTextObj;
                    curTextObj = nextTextObj;
                    curIndex = i2;
                }
                i2++;
            }
            if (curTextObj != null && curTextObj.userBBox.f167y < bottom && curTextObj.userBBox.f167y + curTextObj.userBBox.height > textR.f167y) {
                String item3 = new String(curTextObj.text);
                for (String value3 : selected) {
                    if (item3.startsWith(value3)) {
                        curTextObj.color = -1;
                        PathObj pathObj2 = renderHighlightObjects(curTextObj, prevTextObj, null);
                        ros.insertElementAt(pathObj2, curIndex);
                        break;
                    }
                }
            }
        }
        return ros;
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    public int getLineSpacing() {
        return (int) (this.font.getFontObj().fontSize * getLeading());
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected float getLeading() {
        return 1.156f;
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected int getHorzTextPad() {
        return (this.widget.getBorderStyle() == 4 || this.widget.getBorderStyle() == 3) ? Math.round(this.widget.getDevBorderWidthF() * 3.0f) : Math.round(this.widget.getDevBorderWidthF() * 2.0f);
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected int getVertTextPad() {
        return (this.widget.getBorderStyle() == 4 || this.widget.getBorderStyle() == 3) ? Math.round(this.widget.getDevBorderWidthF() * 2.0f) : this.widget.getDevBorderWidth();
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected void renderHighlightsStream(DataOutputStream dos) throws Exception {
        String[] selected;
        if (!this.widget.getField().hasDropDown() && (selected = PdfUtils.getFieldValues(this.widget.getField())) != null) {
            Vector<RenderObj> renderObjs = this.widget.getRenderObjs();
            boolean initFillColor = true;
            XYRect fieldR = getTextRect();
            int top = fieldR.f167y;
            int bottom = fieldR.f167y + (fieldR.height - 1);
            TextObj curTextObj = null;
            TextObj prevTextObj = null;
            for (RenderObj obj : renderObjs) {
                if (obj instanceof TextObj) {
                    TextObj nextTextObj = (TextObj) obj;
                    if (curTextObj != null && curTextObj.userBBox.f167y < bottom && curTextObj.userBBox.f167y + curTextObj.userBBox.height > top && isSelectedItem(curTextObj, selected)) {
                        if (initFillColor) {
                            dos.writeBytes("0.2 0.6 1 rg\n");
                            initFillColor = false;
                        }
                        appendHighlightStream(curTextObj, prevTextObj, nextTextObj, dos);
                    }
                    prevTextObj = curTextObj;
                    curTextObj = nextTextObj;
                }
            }
            if (curTextObj != null && isSelectedItem(curTextObj, selected) && curTextObj.userBBox.f167y < bottom && curTextObj.userBBox.f167y + curTextObj.userBBox.height > top) {
                if (initFillColor) {
                    dos.writeBytes("0.2 0.6 1 rg\n");
                }
                appendHighlightStream(curTextObj, prevTextObj, null, dos);
            }
        }
    }

    private void appendHighlightStream(TextObj curTextObj, TextObj prevTextObj, TextObj nextTextObj, DataOutputStream dos) throws Exception {
        CpdfRender pdfRender = this.widget.annotList.getPdfRender();
        XYRect fieldR = getTextRect();
        int bottom = curTextObj.userBBox.f167y + curTextObj.userBBox.height;
        if (nextTextObj != null) {
            bottom = (nextTextObj.userBBox.f167y + bottom) / 2;
        }
        XYPoint userPt1 = pdfRender.cvtDevToScaledUser(fieldR.f166x - this.widget.getDevBorderWidth(), Math.min(bottom, fieldR.f167y + (fieldR.height - 1)), this.widget.getPageNum());
        int top = curTextObj.userBBox.f167y - (getLineSpacing() - getFontHeight());
        if (prevTextObj != null) {
            top = ((prevTextObj.userBBox.f167y + (prevTextObj.userBBox.height - 1)) + top) / 2;
        }
        XYPoint userPt2 = pdfRender.cvtDevToScaledUser(fieldR.f166x + (fieldR.width - 1) + this.widget.getDevBorderWidth(), Math.max(top, fieldR.f167y), this.widget.getPageNum());
        XYRect userRect = this.widget.getUserRect();
        if (this.widget.rotate == 90) {
            dos.writeBytes(PdfWidgetAnnot.intToNumberString(userPt1.f165y - userRect.f167y, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userRect.f166x + userRect.width) - userPt1.f164x, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt2.f165y - userPt1.f165y) + 1, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt1.f164x - userPt2.f164x) + 1, 4, 100));
        } else if (this.widget.rotate == -90 || this.widget.rotate == 270) {
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userRect.f167y + userRect.height) - userPt1.f165y, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString(userPt1.f164x - userRect.f166x, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt2.f165y - userPt1.f165y) + 1, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt1.f164x - userPt2.f164x) + 1, 4, 100));
        } else {
            dos.writeBytes(PdfWidgetAnnot.intToNumberString(userPt1.f164x - userRect.f166x, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString(userPt1.f165y - userRect.f167y, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt2.f164x - userPt1.f164x) + 1, 4, 100));
            dos.write(32);
            dos.writeBytes(PdfWidgetAnnot.intToNumberString((userPt2.f165y - userPt1.f165y) + 1, 4, 100));
        }
        dos.writeBytes(" re\n");
        dos.writeBytes("f\n");
    }

    @Override // com.cerience.reader.cpdf.TextRenderer
    protected int renderTextColor(TextObj textObj, int curTextColor, DataOutputStream dos) throws Exception {
        String[] selected;
        if (!this.widget.getField().hasDropDown() && (selected = PdfUtils.getFieldValues(this.widget.getField())) != null) {
            int textColor = this.widget.getTextColor().intValue();
            if (isSelectedItem(textObj, selected)) {
                if (curTextColor != -1) {
                    dos.writeBytes("1 g\n");
                    return -1;
                }
                return curTextColor;
            }
            if (curTextColor != textColor) {
                dos.writeBytes(PdfUtils.renderColorOp(new PdfColor(textColor), false));
                dos.write(10);
                return textColor;
            }
            return curTextColor;
        }
        return curTextColor;
    }

    private boolean isSelectedItem(TextObj textObj, String[] selected) {
        String item = new String(textObj.text);
        for (String value : selected) {
            if (item.startsWith(value)) {
                return true;
            }
        }
        return false;
    }

    private PathObj renderHighlightObjects(TextObj textObj, TextObj prevTextObj, TextObj nextTextObj) {
        XYRect fieldR = getTextRect();
        XYRect userBBox = textObj.userBBox;
        int x1 = fieldR.f166x - this.widget.getDevBorderWidth();
        int x2 = fieldR.f166x + (fieldR.width - 1) + this.widget.getDevBorderWidth();
        int y1 = userBBox.f167y - (getLineSpacing() - getFontHeight());
        if (prevTextObj != null) {
            y1 = ((userBBox.f167y + (prevTextObj.userBBox.f167y + (prevTextObj.userBBox.height - 1))) + 1) / 2;
        }
        int y2 = Math.max(y1, fieldR.f167y);
        int y3 = userBBox.f167y + userBBox.height;
        if (nextTextObj != null) {
            y3 = ((nextTextObj.userBBox.f167y + y3) + 1) / 2;
        }
        int y4 = Math.min(y3, fieldR.f167y + (fieldR.height - 1));
        Path path = new Path();
        path.moveTo(x1, y2);
        path.lineTo(x1, y4);
        path.lineTo(x2, y4);
        path.lineTo(x2, y2);
        path.lineTo(x1, y2);
        path.close();
        XYRect clipBox = PdfUtils.createClipBox(x1, y2, x2, y4, 0.0f);
        PathObj pathObj = new PathObj(clipBox, -13395457, 0.0f, path, 1, 4, null, null, null);
        if (this.widget.getOpacity() != 100) {
            pathObj.setFillOpacity(((double) this.widget.getOpacity()) / 100.0d);
            pathObj.setBlendMode(0);
        }
        return pathObj;
    }
}
