package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.support.v4.widget.ExploreByTouchHelper;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class PdfHighlightAnnot extends PdfTextMarkupAnnot {
    protected static String HIGHLIGHT_APPEARANCE_FORM = "/R0 gs\n/RRForm Do\n";
    protected static String HIGHLIGHT_APPEARANCE_RRFORM = "/Form Do\n";

    protected PdfHighlightAnnot(int typeA, String subjectA, Vector<?> rectsA, Vector<Integer> wModesA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, rectsA, wModesA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
    }

    protected PdfHighlightAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        this.type = 2;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setDirty(boolean dirty) {
        this.appearanceRefs.removeFormObjectRefs();
        super.setDirty(dirty);
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        return 2;
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 9;
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "Highlight";
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public XYRect getDevRect() {
        if (!hasDevRect()) {
            if (!this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                return new XYRect();
            }
            int x1 = Integer.MAX_VALUE;
            int y1 = Integer.MAX_VALUE;
            int x2 = ExploreByTouchHelper.INVALID_ID;
            int y2 = ExploreByTouchHelper.INVALID_ID;
            Vector<XYRect> qp = getQuadPoints();
            int numRects = qp.size();
            for (int i = 0; i < numRects; i++) {
                XYRect r = qp.elementAt(i);
                if (x1 > r.f166x) {
                    x1 = r.f166x;
                }
                if (y1 > r.f167y) {
                    y1 = r.f167y;
                }
                if (x2 < r.f166x + r.width) {
                    x2 = r.f166x + r.width;
                }
                if (y2 < r.f167y + r.height) {
                    y2 = r.f167y + r.height;
                }
            }
            XYRect userR = new XYRect(x1, y1, (x2 - x1) + 1, (y2 - y1) + 1);
            XYRect devR = userToDevRect(userR);
            assignDevRect(devR);
        }
        return super.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect devToUserRect(XYRect devR) {
        if (!devR.equals(getDevRect())) {
            return super.devToUserRect(devR);
        }
        XYRect r = expandDevRect(devR);
        return super.devToUserRect(r);
    }

    protected XYRect expandDevRect(XYRect devR) {
        Vector<XYRect> devRs = getDevRects();
        int numRects = devRs.size();
        int maxWidth = ExploreByTouchHelper.INVALID_ID;
        int maxHeight = ExploreByTouchHelper.INVALID_ID;
        int width = 0;
        int height = 0;
        int textDir = 0;
        for (int i = 0; i < numRects; i++) {
            XYRect tempRect = devRs.elementAt(i);
            int wMode = this.wModes == null ? 0 : this.wModes.elementAt(i).intValue();
            if (wMode == 1) {
                width = tempRect.width;
                textDir |= 2;
            } else {
                height = tempRect.height;
                textDir |= 1;
            }
            maxWidth = Math.max(maxWidth, width);
            maxHeight = Math.max(maxHeight, height);
        }
        int xPad = 0;
        if ((textDir & 1) != 0) {
            xPad = maxHeight / 4;
        }
        int yPad = (textDir & 2) != 0 ? maxWidth / 4 : 0;
        return new XYRect(devR.f166x - xPad, devR.f167y - yPad, devR.width + (xPad * 2), devR.height + (yPad * 2));
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect userRect, int rectIndex, boolean readMode) {
        XYRect clipBox;
        Vector<RenderObj> pathObjs = new Vector<>();
        float x1 = userRect.f166x;
        float y1 = userRect.f167y;
        float x2 = (userRect.f166x + userRect.width) - 1;
        float y2 = (userRect.f167y + userRect.height) - 1;
        Path path = new Path();
        int wMode = (readMode || this.wModes == null) ? 0 : this.wModes.elementAt(rectIndex).intValue();
        if (wMode == 0 || readMode) {
            int xOffset = userRect.height / 4;
            int yOffset = userRect.height / 4;
            clipBox = createClipBox(userRect.f166x - xOffset, userRect.f167y - yOffset, userRect.f166x + userRect.width + (xOffset * 2), userRect.f167y + userRect.height + (yOffset * 2), 1.0f / 2.0f);
            path.moveTo(x1, y1);
            path.lineTo(x2, y1);
            path.cubicTo(xOffset + x2, yOffset + y1, xOffset + x2, y2 - yOffset, x2, y2);
            path.lineTo(x1, y2);
            path.cubicTo(x1 - xOffset, y2 - yOffset, x1 - xOffset, y1 + yOffset, x1, y1);
        } else {
            int xOffset2 = userRect.width / 4;
            int yOffset2 = userRect.width / 4;
            XYRect clipBox2 = createClipBox(userRect.f166x - xOffset2, userRect.f167y - yOffset2, userRect.f166x + userRect.width + (xOffset2 * 2), userRect.f167y + userRect.height + (yOffset2 * 2), 1.0f / 2.0f);
            path.moveTo(x1, y1);
            path.cubicTo(x1 + xOffset2, y1 - yOffset2, x2 - xOffset2, y1 - yOffset2, x2, y1);
            path.lineTo(x2, y2);
            path.cubicTo(x2 - xOffset2, y2 + yOffset2, x1 + xOffset2, y2 + yOffset2, x1, y2);
            path.lineTo(x1, y1);
            clipBox = clipBox2;
        }
        path.close();
        PathObj pathObj = new PathObj(clipBox, this.color.intValue(), 1.0f, path, 1, 8, null, null, null);
        pathObj.setBlendMode(1);
        if (this.opacity != 100) {
            pathObj.setFillOpacity(((double) this.opacity) / 100.0d);
            pathObj.setBlendMode(0);
        }
        pathObjs.addElement(pathObj);
        PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox);
        return pathObjs;
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeSubObject(int index) throws Exception {
        if (this.appearanceRefs.isStreamRef(index)) {
            return writeAppearanceStream(getUserRect());
        }
        if ((this.state & 1) != 0) {
            if (index == 0) {
                return writeAppearanceForm().getBytes();
            }
            if (index == 1) {
                return writeAppearanceRRForm().getBytes();
            }
        }
        return new byte[0];
    }

    public String writeAppearanceForm() {
        StringBuffer sb = new StringBuffer();
        PDFRef ref = this.appearanceRefs.getRootRef();
        sb.append(ref.getNum());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append((int) ref.getGen());
        sb.append(" obj\n");
        sb.append("<<");
        sb.append("/Type/XObject");
        sb.append("/Subtype/Form");
        sb.append("/FormType 1");
        sb.append("/Matrix[1.0 0.0 0.0 1.0 0.0 0.0]");
        sb.append("/Resources");
        sb.append("<<");
        sb.append("/XObject");
        sb.append("<<");
        sb.append("/RRForm ");
        sb.append(this.appearanceRefs.getRRFormRef());
        sb.append(">>");
        sb.append("/ProcSet[/PDF]");
        sb.append("/ExtGState");
        sb.append("<<");
        sb.append("/R0");
        sb.append("<<");
        sb.append("/BM/Multiply");
        sb.append("/AIS false");
        sb.append("/Type/ExtGState");
        sb.append(">>");
        sb.append(">>");
        sb.append(">>");
        XYRect userRect = getUserRect();
        userRect.f166x = 0;
        userRect.f167y = 0;
        writeRect(sb, "/BBox", userRect);
        sb.append("/Length ");
        sb.append(HIGHLIGHT_APPEARANCE_FORM.length() - 1);
        sb.append(">>");
        sb.append("stream\n");
        sb.append(HIGHLIGHT_APPEARANCE_FORM);
        sb.append("endstream\n");
        sb.append("endobj\n");
        return sb.toString();
    }

    public String writeAppearanceRRForm() {
        StringBuffer sb = new StringBuffer();
        PDFRef ref = this.appearanceRefs.getRRFormRef();
        sb.append(ref.getNum());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append((int) ref.getGen());
        sb.append(" obj\n");
        sb.append("<<");
        sb.append("/Type/XObject");
        sb.append("/Subtype/Form");
        sb.append("/FormType 1");
        sb.append("/Matrix[1.0 0.0 0.0 1.0 0.0 0.0]");
        sb.append("/Group");
        sb.append("<<");
        sb.append("/S/Transparency");
        sb.append(">>");
        sb.append("/Resources");
        sb.append("<<");
        sb.append("/XObject");
        sb.append("<<");
        sb.append("/Form ");
        sb.append(this.appearanceRefs.getStreamRef());
        sb.append(">>");
        sb.append("/ProcSet[/PDF]");
        sb.append(">>");
        XYRect userRect = getUserRect();
        userRect.f166x = 0;
        userRect.f167y = 0;
        writeRect(sb, "/BBox", userRect);
        sb.append("/Length ");
        sb.append(HIGHLIGHT_APPEARANCE_RRFORM.length() - 1);
        sb.append(">>");
        sb.append("stream\n");
        sb.append(HIGHLIGHT_APPEARANCE_RRFORM);
        sb.append("endstream\n");
        sb.append("endobj\n");
        return sb.toString();
    }

    @Override // com.cerience.reader.cpdf.PdfTextMarkupAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        int offset;
        StringBuffer sb = new StringBuffer();
        Vector<XYRect> userRs = getQuadPoints();
        int size = userRs.size();
        if (this.color.isValid()) {
            sb.append(this.color.toString());
            sb.append(" rg\n");
        }
        sb.append("0.9568");
        sb.append(" w\n");
        for (int i = 0; i < size; i++) {
            XYRect rect = userRs.elementAt(i);
            int wMode = this.wModes == null ? 0 : this.wModes.elementAt(i).intValue();
            int dir = getTextBaseline(wMode);
            int x1 = rect.f166x;
            int y1 = rect.f167y;
            int x2 = rect.f166x + rect.width;
            int y2 = rect.f167y + rect.height;
            if (dir == 2 || dir == 3) {
                offset = rect.width / 4;
            } else {
                offset = rect.height / 4;
            }
            String xBegin = intToFloatString(x1, 4, 100);
            String yBegin = intToFloatString(y1, 4, 100);
            String xEnd = intToFloatString(x2, 4, 100);
            String yEnd = intToFloatString(y2, 4, 100);
            if (dir == 0 || dir == 1) {
                sb.append(xBegin);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yBegin);
                sb.append(" m\n");
                sb.append(intToFloatString(x1 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y1 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(x1 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y2 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(xBegin);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yEnd);
                sb.append(" c\n");
                sb.append(xEnd);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yEnd);
                sb.append(" l\n");
                sb.append(intToFloatString(x2 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y2 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(x2 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y1 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(xEnd);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yBegin);
                sb.append(" c\n");
            } else {
                sb.append(xEnd);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yBegin);
                sb.append(" m\n");
                sb.append(intToFloatString(x2 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y1 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(x1 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y1 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(xBegin);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yBegin);
                sb.append(" c\n");
                sb.append(xBegin);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yEnd);
                sb.append(" l\n");
                sb.append(intToFloatString(x1 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y2 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(x2 - offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(intToFloatString(y2 + offset, 4, 100));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(xEnd);
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(yEnd);
                sb.append(" c\n");
            }
            sb.append("f\n");
        }
        return sb.toString();
    }
}
