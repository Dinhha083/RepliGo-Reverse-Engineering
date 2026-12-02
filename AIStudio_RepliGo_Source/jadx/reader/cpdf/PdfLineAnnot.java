package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.graphics.RectF;
import android.support.v4.widget.ExploreByTouchHelper;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class PdfLineAnnot extends PdfDrawingAnnot {
    private static final int END_POINT = 2;
    protected static final int LINE_ENDING_ARROW = 1;
    protected static final int LINE_ENDING_CLOSED_ARROW = 2;
    protected static final int LINE_ENDING_NONE = 0;
    private static final int START_POINT = 1;
    private XYPoint devEndPt;
    private XYPoint devStartPt;
    protected int[] lineEndings;
    private XYRect userLineRect;

    protected PdfLineAnnot(int typeA, String subjectA, Vector<?> coordsA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, coordsA, rotateA, pageNumA, authorA, colorA, 0, widthA, annotListA);
        if (this.type == 11) {
            setLineEndings(1, 0);
        }
    }

    protected PdfLineAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        parseLinePoints(dictA);
        this.lineEndings = parseLineEndings(dictA);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        return this.intent == 5 ? 11 : 10;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 4;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "Line";
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean contains(int devX, int devY, boolean readMode) {
        if (readMode) {
            return false;
        }
        XYRect devR = super.getDevRect();
        if (!devR.contains(devX, devY)) {
            return false;
        }
        int maxDist = (int) (((this.borderWidth / 2.0f) + 9.0f) * 4.1666665f);
        XYPoint startPt = getDevPoint(1);
        XYPoint endPt = getDevPoint(2);
        return closeToLine(startPt.f164x, startPt.f165y, endPt.f164x, endPt.f165y, devX, devY, maxDist);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public XYRect getDevRect() {
        XYPoint startPt = getDevPoint(1);
        XYPoint endPt = getDevPoint(2);
        return new XYRect(startPt.f164x, startPt.f165y, (endPt.f164x - startPt.f164x) + 1, (endPt.f165y - startPt.f165y) + 1);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public Vector<XYRect> getDevRects() {
        Vector<XYRect> v = new Vector<>(1);
        v.addElement(getDevRect());
        return v;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setDevRect(XYRect devR) {
        XYPoint startPt = setDevPoint(1, devR.f166x, devR.f167y);
        XYPoint endPt = setDevPoint(2, devR.f166x + devR.width, devR.f167y + devR.height);
        XYRect padRect = new XYRect(makeScalarRect(devR));
        if (this.intent == 5) {
            float strokeWidth = Math.max(this.borderWidth, 1.0f) * 4.1666665f;
            int width = (endPt.f164x - startPt.f164x) + 1;
            int height = (endPt.f165y - startPt.f165y) + 1;
            if (this.lineEndings[0] != 0) {
                float[] points = calcArrow(startPt.f164x, startPt.f165y, width, height, strokeWidth, false);
                XYRect arrowRect = getArrowRect(points);
                padRect.union(arrowRect);
            }
            if (this.lineEndings[1] != 0) {
                float[] points2 = calcArrow(endPt.f164x, endPt.f165y, width, height, strokeWidth, true);
                XYRect arrowRect2 = getArrowRect(points2);
                padRect.union(arrowRect2);
            }
        }
        int pad = (((int) (this.borderWidth * 4.1666665f)) / 2) + 5;
        padRect.f166x -= pad;
        padRect.f167y -= pad;
        padRect.width += pad * 2;
        padRect.height += pad * 2;
        super.setDevRect(padRect);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect calcBoundingRect(Vector<?> rects, float borderWidthA) {
        XYRect devR = (XYRect) rects.elementAt(0);
        XYPoint startPt = setDevPoint(1, devR.f166x, devR.f167y);
        XYPoint endPt = setDevPoint(2, devR.f166x + devR.width, devR.f167y + devR.height);
        XYRect devR2 = makeScalarRect(devR);
        if (this.type == 11) {
            float strokeWidth = Math.max(this.borderWidth, 1.0f) * 4.1666665f;
            float[] points = calcArrow(startPt.f164x, startPt.f165y, (endPt.f164x - startPt.f164x) + 1, (endPt.f165y - startPt.f165y) + 1, strokeWidth, false);
            XYRect arrowRect = getArrowRect(points);
            devR2.union(arrowRect);
        }
        int pad = (((int) (4.1666665f * borderWidthA)) / 2) + 5;
        devR2.f166x -= pad;
        devR2.f167y -= pad;
        devR2.width += pad * 2;
        devR2.height += pad * 2;
        return devR2;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected void updateBoundingRect(float oldWidth, float newWidth) {
        XYRect devR = makeScalarRect(getDevRect());
        if (this.type == 11) {
            float strokeWidth = Math.max(newWidth, 1.0f) * 4.1666665f;
            XYPoint startPt = getDevPoint(1);
            XYPoint endPt = getDevPoint(2);
            int width = (endPt.f164x - startPt.f164x) + 1;
            int height = (endPt.f165y - startPt.f165y) + 1;
            if (this.lineEndings[0] != 0) {
                float[] points = calcArrow(startPt.f164x, startPt.f165y, width, height, strokeWidth, false);
                XYRect arrowRect = getArrowRect(points);
                devR.union(arrowRect);
            }
            if (this.lineEndings[1] != 0) {
                float[] points2 = calcArrow(endPt.f164x, endPt.f165y, width, height, strokeWidth, true);
                XYRect arrowRect2 = getArrowRect(points2);
                devR.union(arrowRect2);
            }
        }
        int pad = (((int) (4.1666665f * newWidth)) / 2) + 5;
        devR.f166x -= pad;
        devR.f167y -= pad;
        devR.width += pad * 2;
        devR.height += pad * 2;
        super.setDevRect(devR);
    }

    private XYPoint getDevPoint(int type) {
        if (this.devStartPt == null) {
            if (!this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                return new XYPoint(0, 0);
            }
            CpdfRender pdfRender = this.annotList.getPdfRender();
            XYPoint pt1 = pdfRender.cvtScaledUserToDev(this.userLineRect.f166x, this.userLineRect.f167y, this.pageNum);
            XYPoint pt2 = pdfRender.cvtScaledUserToDev(this.userLineRect.f166x + this.userLineRect.width, this.userLineRect.f167y + this.userLineRect.height, this.pageNum);
            setDevPoint(1, pt1.f164x, pt1.f165y);
            setDevPoint(2, pt2.f164x, pt2.f165y);
        }
        return type == 1 ? this.devStartPt : this.devEndPt;
    }

    private XYPoint getUserPoint(int type) {
        if (this.annotList.getPdfRender().hasCTM(this.pageNum)) {
            XYPoint devPt = getDevPoint(type);
            XYPoint userPt = this.annotList.getPdfRender().cvtDevToScaledUser(devPt.f164x, devPt.f165y, this.pageNum);
            return userPt;
        }
        if (type == 1) {
            XYPoint userPt2 = new XYPoint(this.userLineRect.f166x, this.userLineRect.f167y);
            return userPt2;
        }
        XYPoint userPt3 = new XYPoint(this.userLineRect.f166x + this.userLineRect.width, this.userLineRect.f167y + this.userLineRect.height);
        return userPt3;
    }

    private XYPoint setDevPoint(int type, int x, int y) {
        if (type == 1) {
            if (this.devStartPt == null) {
                this.devStartPt = new XYPoint(x, y);
            } else {
                this.devStartPt.f164x = x;
                this.devStartPt.f165y = y;
            }
            return this.devStartPt;
        }
        if (this.devEndPt == null) {
            this.devEndPt = new XYPoint(x, y);
        } else {
            this.devEndPt.f164x = x;
            this.devEndPt.f165y = y;
        }
        return this.devEndPt;
    }

    protected XYPoint userToDevPoint(int userX, int userY) {
        return this.annotList.getPdfRender().cvtUserToDev(userX, userY, this.pageNum);
    }

    public void setLineEndings(int start, int stop) {
        if (this.lineEndings == null) {
            this.lineEndings = new int[2];
        }
        this.lineEndings[0] = start;
        this.lineEndings[1] = stop;
        this.intent = (start == 0 && stop == 0) ? 0 : 5;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect devRect, int rectIndex, boolean readMode) {
        Vector<RenderObj> pathObjs = new Vector<>();
        float strokeWidth = this.borderWidth * 4.1666665f;
        XYRect tempRect = new XYRect(devRect);
        float x1 = tempRect.f166x;
        float y1 = tempRect.f167y;
        float x2 = (tempRect.f166x + tempRect.width) - 1;
        float y2 = (tempRect.f167y + tempRect.height) - 1;
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.close();
        XYRect clipBox = createClipBox(x1, y1, x2, y2, strokeWidth / 2.0f);
        PathObj pathObj = new PathObj(clipBox, this.color.intValue(), strokeWidth, path, 2, 1, null, null, null);
        if (this.opacity != 100) {
            pathObj.setFillOpacity(((double) this.opacity) / 100.0d);
            pathObj.setBlendMode(0);
        }
        pathObjs.addElement(pathObj);
        PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox);
        if (this.lineEndings != null) {
            if (this.lineEndings[0] != 0) {
                float[] points = calcArrow(x1, y1, tempRect.width, tempRect.height, strokeWidth, false);
                int numSegments = 2;
                Path path2 = new Path();
                path2.moveTo(points[0], points[1]);
                path2.lineTo(points[2], points[3]);
                path2.lineTo(points[4], points[5]);
                if (this.lineEndings[1] == 2) {
                    path2.close();
                    numSegments = 2 + 1;
                }
                RectF rectF = new RectF();
                path2.computeBounds(rectF, true);
                XYRect clipBox2 = createClipBox(rectF.left, rectF.top, rectF.right, rectF.bottom, strokeWidth / 2.0f);
                PathObj pathObj2 = new PathObj(clipBox2, this.color.intValue(), strokeWidth, path2, 2, numSegments, null, null, null);
                if (this.opacity != 100) {
                    pathObj2.setFillOpacity(((double) this.opacity) / 100.0d);
                    pathObj2.setBlendMode(0);
                }
                pathObjs.addElement(pathObj2);
                PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox2);
            }
            if (this.lineEndings[1] != 0) {
                float[] points2 = calcArrow(x2, y2, tempRect.width, tempRect.height, strokeWidth, true);
                int numSegments2 = 2;
                Path path3 = new Path();
                path3.moveTo(points2[0], points2[1]);
                path3.lineTo(points2[2], points2[3]);
                path3.lineTo(points2[4], points2[5]);
                if (this.lineEndings[1] == 2) {
                    path3.close();
                    numSegments2 = 2 + 1;
                }
                RectF rectF2 = new RectF();
                path3.computeBounds(rectF2, true);
                XYRect clipBox3 = createClipBox(rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, strokeWidth / 2.0f);
                PathObj pathObj3 = new PathObj(clipBox3, this.color.intValue(), strokeWidth, path3, 2, numSegments2, null, null, null);
                if (this.opacity != 100) {
                    pathObj3.setFillOpacity(((double) this.opacity) / 100.0d);
                    pathObj3.setBlendMode(0);
                }
                pathObjs.addElement(pathObj3);
                PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox3);
            }
        }
        return pathObjs;
    }

    private float[] calcArrow(float x, float y, float width, float height, float strokeWidth, boolean invert) {
        float xOffset = 7.7942f * strokeWidth;
        float yOffset = 4.5f * strokeWidth;
        if (invert) {
            xOffset = -xOffset;
            strokeWidth = -strokeWidth;
        }
        float theta = (float) Math.atan2(height, width);
        float sin = (float) Math.sin(theta);
        float cos = (float) Math.cos(theta);
        float x1 = (cos * xOffset) + ((-sin) * yOffset) + x;
        float y1 = (sin * xOffset) + (cos * yOffset) + y;
        float x2 = (cos * xOffset) + ((-sin) * (-yOffset)) + x;
        float y2 = (sin * xOffset) + ((-yOffset) * cos) + y;
        float xOrigin = (cos * strokeWidth) + x;
        float yOrigin = (sin * strokeWidth) + y;
        float[] points = {x1, y1, xOrigin, yOrigin, x2, y2};
        return points;
    }

    public void parseLinePoints(PDFDict dictA) throws Exception {
        this.userLineRect = parseRect(dictA, "/L");
        if (this.annotList.getPdfRender().hasCTM(this.pageNum)) {
            CpdfRender pdfRender = this.annotList.getPdfRender();
            XYPoint pt1 = pdfRender.cvtScaledUserToDev(this.userLineRect.f166x, this.userLineRect.f167y, this.pageNum);
            XYPoint pt2 = pdfRender.cvtScaledUserToDev(this.userLineRect.f166x + this.userLineRect.width, this.userLineRect.f167y + this.userLineRect.height, this.pageNum);
            setDevPoint(1, pt1.f164x, pt1.f165y);
            setDevPoint(2, pt2.f164x, pt2.f165y);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int parseIntent(String s) {
        if (s.equals("/LineArrow")) {
            return 5;
        }
        if (s.equals("/LineDimension")) {
        }
        return 6;
    }

    protected int[] parseLineEndings(PDFDict dictA) throws Exception {
        Object obj = dictA.lookup("/LE");
        if (obj instanceof PDFArray) {
            PDFArray a = (PDFArray) obj;
            int length = a.getLength();
            if (length != 2) {
                throw new Exception("Bad line ending array for annotation");
            }
            int[] endings = new int[2];
            Object obj2 = a.get(0);
            if (!(obj2 instanceof String)) {
                throw new Exception("Bad line ending for annotation");
            }
            String s = (String) obj2;
            if (s.equals("/OpenArrow")) {
                endings[0] = 1;
            } else if (s.equals("/ClosedArrow")) {
                endings[0] = 2;
            } else {
                endings[0] = 0;
            }
            Object obj3 = a.get(1);
            if (!(obj3 instanceof String)) {
                throw new Exception("Bad line ending for annotation");
            }
            String s2 = (String) obj3;
            if (s2.equals("/OpenArrow")) {
                endings[1] = 1;
            } else if (s2.equals("/ClosedArrow")) {
                endings[1] = 2;
            } else {
                endings[1] = 0;
            }
            this.intent = 5;
            return endings;
        }
        return null;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        if (this.borderWidth != 1.0f) {
            dos.writeBytes("/BS<<");
            dos.writeBytes("/W ");
            dos.writeBytes(fltToNumberString(this.borderWidth, 3));
            dos.writeBytes(">>");
        }
        XYPoint pt1 = getUserPoint(1);
        XYPoint pt2 = getUserPoint(2);
        dos.writeBytes("/L[");
        dos.writeBytes(intToFloatString(pt1.f164x, 4, 100));
        dos.writeByte(32);
        dos.writeBytes(intToFloatString(pt1.f165y, 4, 100));
        dos.writeByte(32);
        dos.writeBytes(intToFloatString(pt2.f164x, 4, 100));
        dos.writeByte(32);
        dos.writeBytes(intToFloatString(pt2.f165y, 4, 100));
        dos.writeByte(93);
        if (this.intent == 5) {
            dos.writeBytes("/IT/LineArrow");
            dos.writeBytes("/LE[");
            for (int i = 0; i < 2; i++) {
                if (this.lineEndings[i] == 1) {
                    dos.writeBytes("/OpenArrow");
                } else if (this.lineEndings[i] == 2) {
                    dos.writeBytes("/ClosedArrow");
                } else {
                    dos.writeBytes("/None");
                }
            }
            dos.writeByte(93);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        StringBuffer sb = new StringBuffer();
        if (this.color.isValid()) {
            sb.append(this.color.toString());
            sb.append(" RG\n");
        }
        sb.append(this.borderWidth);
        sb.append(" w\n");
        if (this.opacity != 100) {
            sb.append("/R0 gs\n");
        }
        XYPoint userStartPt = getUserPoint(1);
        XYPoint userEndPt = getUserPoint(2);
        sb.append(intToFloatString(userStartPt.f164x, 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(userStartPt.f165y, 4, 100));
        sb.append(" m\n");
        sb.append(intToFloatString(userEndPt.f164x, 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(userEndPt.f165y, 4, 100));
        sb.append(" l\n");
        sb.append("S\n");
        if (this.intent == 5) {
            float strokeWidth = Math.max(this.borderWidth, 1.0f);
            float width = (userEndPt.f164x - userStartPt.f164x) / 100.0f;
            float height = (userEndPt.f165y - userStartPt.f165y) / 100.0f;
            if (this.lineEndings[0] != 0) {
                float[] points = calcArrow(userStartPt.f164x / 100.0f, userStartPt.f165y / 100.0f, width, height, strokeWidth, false);
                sb.append(fltToFloatString(points[0], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(fltToFloatString(points[1], 4));
                sb.append(" m\n");
                for (int i = 2; i < points.length; i += 2) {
                    sb.append(fltToFloatString(points[i], 4));
                    sb.append(RenderObj.RO_LINECAPSQUARE);
                    sb.append(fltToFloatString(points[i + 1], 4));
                    sb.append(" l\n");
                }
                sb.append("S\n");
            }
            if (this.lineEndings[1] != 0) {
                float[] points2 = calcArrow(userEndPt.f164x / 100.0f, userEndPt.f165y / 100.0f, width, height, strokeWidth, true);
                sb.append(fltToFloatString(points2[0], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(fltToFloatString(points2[1], 4));
                sb.append(" m\n");
                for (int i2 = 2; i2 < points2.length; i2 += 2) {
                    sb.append(fltToFloatString(points2[i2], 4));
                    sb.append(RenderObj.RO_LINECAPSQUARE);
                    sb.append(fltToFloatString(points2[i2 + 1], 4));
                    sb.append(" l\n");
                }
                sb.append("S\n");
            }
        }
        return sb.toString();
    }

    private XYRect getArrowRect(float[] points) {
        int xMin = Integer.MAX_VALUE;
        int yMin = Integer.MAX_VALUE;
        int xMax = ExploreByTouchHelper.INVALID_ID;
        int yMax = ExploreByTouchHelper.INVALID_ID;
        int i = 0;
        while (i < 6) {
            int i2 = i + 1;
            int x = (int) points[i];
            i = i2 + 1;
            int y = (int) points[i2];
            xMin = Math.min(xMin, x);
            yMin = Math.min(yMin, y);
            xMax = Math.max(xMax, x);
            yMax = Math.max(yMax, y);
        }
        return new XYRect(xMin, yMin, (xMax - xMin) + 1, (yMax - yMin) + 1);
    }

    private boolean closeToLine(float x1, float y1, float x2, float y2, float x, float y, float maxDist) {
        float xClosest;
        float yClosest;
        float xDelta = x2 - x1;
        float yDelta = y2 - y1;
        if (xDelta == 0.0f && yDelta == 0.0f) {
            xClosest = x1;
            yClosest = y1;
        } else {
            float u = (((x - x1) * xDelta) + ((y - y1) * yDelta)) / ((xDelta * xDelta) + (yDelta * yDelta));
            if (u < 0.0f) {
                xClosest = x1;
                yClosest = y1;
            } else if (u > 1.0f) {
                xClosest = x2;
                yClosest = y2;
            } else {
                xClosest = x1 + (u * xDelta);
                yClosest = y1 + (u * yDelta);
            }
        }
        float distSquared = ((xClosest - x) * (xClosest - x)) + ((yClosest - y) * (yClosest - y));
        return distSquared < maxDist * maxDist;
    }
}
