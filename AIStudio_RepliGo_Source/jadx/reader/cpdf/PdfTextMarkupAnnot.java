package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.support.v4.widget.ExploreByTouchHelper;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PdfTextMarkupAnnot extends PdfMarkupAnnot {
    public static final int CROSSOUT_OFFSET_PERCENT = 43;
    protected static final int TEXT_BASELINE_BOTTOM = 0;
    protected static final int TEXT_BASELINE_LEFT = 3;
    protected static final int TEXT_BASELINE_RIGHT = 2;
    protected static final int TEXT_BASELINE_TOP = 1;
    public static final int UNDERLINE_OFFSET_PERCENT = 13;
    public Vector<XYRect> devRects;
    public Vector<XYRect> quadPoints;
    public Vector<Integer> wModes;

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef[] getAppearanceRefs() {
        return super.getAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ XYRect getDevRect() {
        return super.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef getIRTRef() {
        return super.getIRTRef();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ int getNumAppearanceRefs() {
        return super.getNumAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ Vector getReflowRects() {
        return super.getReflowRects();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ int inReplyTo() {
        return super.inReplyTo();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ boolean isDisplayable() {
        return super.isDisplayable();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    public /* bridge */ /* synthetic */ boolean isInReplyTo() {
        return super.isInReplyTo();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ boolean isMarkup() {
        return super.isMarkup();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ void setAppearanceRefs(PDFRef[] pDFRefArr) {
        super.setAppearanceRefs(pDFRefArr);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ void setForeColor(int i) {
        super.setForeColor(i);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ void setReflowRects(Vector vector) {
        super.setReflowRects(vector);
    }

    protected PdfTextMarkupAnnot(int typeA, String subjectA, Vector<?> rectsA, Vector<Integer> wModesA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, rectsA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
        this.devRects = makeScalarRects(rectsA);
        this.wModes = wModesA;
    }

    protected PdfTextMarkupAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        this.quadPoints = parseQuadPoints(dictA);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isTextMarkup() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        if (this.subtype == 10 || this.subtype == 11) {
            return 3;
        }
        if (this.subtype == 12) {
            return 4;
        }
        return 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        if (typeA == 3) {
            return 10;
        }
        if (typeA == 4) {
            return 12;
        }
        return 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        if (this.subtype == 10) {
            return "Underline";
        }
        if (this.subtype == 11) {
            return "Squiggly";
        }
        if (this.subtype == 12) {
            return "StrikeOut";
        }
        return super.getSubtypeName();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean contains(int x, int y, boolean readMode) {
        Vector<XYRect> annotRects = readMode ? getReflowRects() : getDevRects();
        for (XYRect r : annotRects) {
            if (r.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public Vector<XYRect> getDevRects() {
        if (this.devRects == null) {
            if (!this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                return new Vector<>();
            }
            Vector<XYRect> qp = getQuadPoints();
            int size = qp.size();
            this.devRects = new Vector<>(size);
            for (int i = 0; i < size; i++) {
                XYRect userR = qp.elementAt(i);
                XYRect devR = userToDevRect(userR);
                this.devRects.addElement(devR);
            }
        }
        return this.devRects;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public XYRect getUserRect() {
        return this.userRect != null ? this.userRect : devToUserRect(getDevRect());
    }

    public Vector<XYRect> getQuadPoints() {
        if (this.quadPoints == null) {
            this.quadPoints = new Vector<>();
            if (this.devRects != null && this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                int size = this.devRects.size();
                for (int i = 0; i < size; i++) {
                    XYRect devR = this.devRects.elementAt(i);
                    XYRect userR = super.devToUserRect(devR);
                    this.quadPoints.addElement(userR);
                }
            }
        }
        return this.quadPoints;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect calcBoundingRect(Vector<?> rects, float borderWidthA) {
        int numRects = rects.size();
        int xMin = Integer.MAX_VALUE;
        int yMin = Integer.MAX_VALUE;
        int xMax = ExploreByTouchHelper.INVALID_ID;
        int yMax = ExploreByTouchHelper.INVALID_ID;
        for (int i = 0; i < numRects; i++) {
            XYRect tempRect = makeScalarRect((XYRect) rects.elementAt(i));
            xMin = Math.min(xMin, tempRect.f166x);
            yMin = Math.min(yMin, tempRect.f167y);
            xMax = Math.max(xMax, tempRect.f166x + tempRect.width);
            yMax = Math.max(yMax, tempRect.f167y + tempRect.height);
        }
        return new XYRect(xMin, yMin, xMax - xMin, yMax - yMin);
    }

    protected Vector<XYRect> makeScalarRects(Vector<XYRect> rectsA) {
        int size = rectsA.size();
        Vector<XYRect> scalerRects = new Vector<>(size);
        for (int i = 0; i < size; i++) {
            XYRect scalarRect = makeScalarRect(rectsA.elementAt(i));
            scalerRects.addElement(scalarRect);
        }
        return scalerRects;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect pathRect, int rectIndex, boolean readMode) {
        int percent;
        Vector<RenderObj> pathObjs = new Vector<>();
        float x1 = pathRect.f166x;
        float y1 = pathRect.f167y;
        float x2 = (pathRect.f166x + pathRect.width) - 1;
        float y2 = (pathRect.f167y + pathRect.height) - 1;
        Path path = new Path();
        int wMode = (readMode || this.wModes == null) ? 0 : this.wModes.elementAt(rectIndex).intValue();
        XYRect clipBox = createClipBox(pathRect.f166x, pathRect.f167y, pathRect.f166x + pathRect.width, pathRect.f167y + pathRect.height, 4.1666665f / 2.0f);
        if (this.subtype == 12) {
            percent = 43;
        } else {
            percent = 13;
        }
        if (wMode == 0 || readMode) {
            int offset = (pathRect.height * percent) / 100;
            path.moveTo(x1, y2 - offset);
            path.lineTo(x2, y2 - offset);
        } else {
            int offset2 = (pathRect.width * percent) / 100;
            path.moveTo(x2 - offset2, y1);
            path.lineTo(x2 - offset2, y2);
        }
        path.close();
        PathObj pathObj = new PathObj(clipBox, this.color.intValue(), 4.1666665f, path, 2, 1, null, null, null);
        if (this.opacity != 100) {
            pathObj.setFillOpacity(((double) this.opacity) / 100.0d);
            pathObj.setBlendMode(0);
        }
        pathObjs.addElement(pathObj);
        PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox);
        return pathObjs;
    }

    protected Vector<XYRect> parseQuadPoints(PDFDict dictA) throws Exception {
        int i;
        Vector<XYRect> userRs = new Vector<>();
        Object obj = dictA.lookup("/QuadPoints");
        if (obj instanceof PDFArray) {
            if (((PDFArray) obj).getLength() % 8 == 0) {
                PDFArray a = (PDFArray) obj;
                int length = a.getLength();
                for (int i2 = 0; i2 < length; i2 = i) {
                    int yMin = Integer.MAX_VALUE;
                    int xMin = Integer.MAX_VALUE;
                    int yMax = ExploreByTouchHelper.INVALID_ID;
                    int xMax = Integer.MIN_VALUE;
                    int y = 0;
                    int x = 0;
                    i = i2;
                    for (int pt = 0; pt < 4; pt++) {
                        int i3 = i + 1;
                        Object obj2 = a.get(i);
                        if (obj2 instanceof Number) {
                            x = (int) (((Number) obj2).doubleValue() * 100.0d);
                        }
                        i = i3 + 1;
                        Object obj3 = a.get(i3);
                        if (obj3 instanceof Number) {
                            y = (int) (((Number) obj3).doubleValue() * 100.0d);
                        }
                        if (x < xMin) {
                            xMin = x;
                        }
                        if (x > xMax) {
                            xMax = x;
                        }
                        if (y < yMin) {
                            yMin = y;
                        }
                        if (y > yMax) {
                            yMax = y;
                        }
                    }
                    XYRect userR = new XYRect(xMin, yMin, xMax - xMin, yMax - yMin);
                    userRs.addElement(userR);
                }
            } else {
                throw new Exception("Bad quadpoints for annotation");
            }
        }
        return userRs;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeSubObject(int index) throws Exception {
        if (!this.appearanceRefs.isStreamRef(index)) {
            return new byte[0];
        }
        XYRect userRect = getUserRect();
        return writeAppearanceStream(userRect);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        writeQuadPoints(dos);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        StringBuffer sb = new StringBuffer();
        Vector<XYRect> userRs = getQuadPoints();
        int size = userRs.size();
        if (this.color.isValid()) {
            sb.append(this.color.toString());
            sb.append(" RG\n");
        }
        sb.append(this.borderWidth);
        sb.append(" w\n");
        if (this.opacity != 100) {
            sb.append("/R0 gs\n");
        }
        for (int i = 0; i < size; i++) {
            XYRect userR = userRs.elementAt(i);
            int wMode = this.wModes == null ? 0 : this.wModes.elementAt(i).intValue();
            XYRect r = getTextMarkupLine(userR, wMode);
            sb.append(intToFloatString(r.f166x, 4, 100));
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(intToFloatString(r.f167y, 4, 100));
            sb.append(" m\n");
            sb.append(intToFloatString(r.f166x + r.width, 4, 100));
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(intToFloatString(r.f167y + r.height, 4, 100));
            sb.append(" l\n");
            sb.append("S\n");
        }
        return sb.toString();
    }

    protected void writeQuadPoints(DataOutputStream dos) throws Exception {
        Vector<XYRect> userRs = getQuadPoints();
        if (userRs != null) {
            dos.writeBytes("/QuadPoints");
            dos.write(91);
            this.annotList.getPdfRender();
            int numRects = userRs.size();
            for (int i = 0; i < numRects; i++) {
                XYRect rect = userRs.elementAt(i);
                int x1 = rect.f166x;
                int y1 = rect.f167y + rect.height;
                int x2 = rect.f166x + rect.width;
                int y2 = rect.f167y;
                int wMode = this.wModes == null ? 0 : this.wModes.elementAt(i).intValue();
                int dir = getTextBaseline(wMode);
                if (i > 0) {
                    dos.write(32);
                }
                dos.writeBytes(intToFloatString(x1, 4, 100));
                dos.write(32);
                dos.writeBytes(intToFloatString(y1, 4, 100));
                dos.write(32);
                if (dir == 2 || dir == 3) {
                    dos.writeBytes(intToFloatString(x1, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(y2, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(x2, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(y1, 4, 100));
                } else {
                    dos.writeBytes(intToFloatString(x2, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(y1, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(x1, 4, 100));
                    dos.write(32);
                    dos.writeBytes(intToFloatString(y2, 4, 100));
                }
                dos.write(32);
                dos.writeBytes(intToFloatString(x2, 4, 100));
                dos.write(32);
                dos.writeBytes(intToFloatString(y2, 4, 100));
            }
            dos.write(93);
        }
    }

    private XYRect getTextMarkupLine(XYRect rect, int wMode) {
        int offset;
        int xOffset;
        int yOffset;
        int x1 = 0;
        int x2 = 0;
        int y1 = 0;
        int y2 = 0;
        int offset2 = 0;
        int dir = getTextBaseline(wMode);
        if (dir == 0) {
            x1 = rect.f166x;
            x2 = x1 + rect.width;
            y2 = rect.f167y;
            y1 = y2;
            offset2 = rect.height;
        } else if (dir == 1) {
            x1 = rect.f166x;
            x2 = x1 + rect.width;
            y2 = rect.f167y + rect.height;
            y1 = y2;
            offset2 = -rect.height;
        } else if (dir == 2) {
            x2 = rect.f166x + rect.width;
            x1 = x2;
            y1 = rect.f167y;
            y2 = y1 + rect.height;
            offset2 = -rect.width;
        } else if (dir == 3) {
            x2 = rect.f166x;
            x1 = x2;
            y1 = rect.f167y;
            y2 = y1 + rect.height;
            offset2 = rect.width;
        }
        if (this.subtype == 12) {
            offset = (offset2 * 43) / 100;
        } else {
            offset = (offset2 * 13) / 100;
        }
        if (dir == 2 || dir == 3) {
            xOffset = offset;
            yOffset = 0;
        } else {
            xOffset = 0;
            yOffset = offset;
        }
        return new XYRect(x1 + xOffset, y1 + yOffset, x2 - x1, y2 - y1);
    }

    protected int getTextBaseline(int wMode) {
        if ((wMode == 0 && this.rotate == 0) || (wMode == 1 && this.rotate == 270)) {
            return 0;
        }
        if ((wMode == 0 && this.rotate == 180) || (wMode == 1 && this.rotate == 90)) {
            return 1;
        }
        if ((wMode == 0 && this.rotate == 90) || (wMode == 1 && this.rotate == 0)) {
            return 2;
        }
        if ((wMode != 0 || this.rotate != 270) && (wMode != 1 || this.rotate != 180)) {
            return 0;
        }
        return 3;
    }
}
