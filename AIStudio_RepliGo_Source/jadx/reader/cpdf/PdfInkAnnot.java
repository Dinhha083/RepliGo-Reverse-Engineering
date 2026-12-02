package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.support.v4.widget.ExploreByTouchHelper;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Iterator;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PdfInkAnnot extends PdfDrawingAnnot {
    private static final float MIN_INK_POINT_DIST = 3.0f;
    protected Vector<float[]> devInkList;
    protected float unscaledBorderWidth;
    protected Vector<float[]> unscaledDevInkList;
    protected XYRect unscaledDevRect;
    protected Vector<float[]> userInkList;

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef[] getAppearanceRefs() {
        return super.getAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ Vector getDevRects() {
        return super.getDevRects();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef getIRTRef() {
        return super.getIRTRef();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ int getNumAppearanceRefs() {
        return super.getNumAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ Vector getReflowRects() {
        return super.getReflowRects();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ int inReplyTo() {
        return super.inReplyTo();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ boolean isDisplayable() {
        return super.isDisplayable();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    public /* bridge */ /* synthetic */ boolean isInReplyTo() {
        return super.isInReplyTo();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ boolean isMarkup() {
        return super.isMarkup();
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ void setAppearanceRefs(PDFRef[] pDFRefArr) {
        super.setAppearanceRefs(pDFRefArr);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ void setReflowRects(Vector vector) {
        super.setReflowRects(vector);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ byte[] writeSubObject(int i) throws Exception {
        return super.writeSubObject(i);
    }

    protected PdfInkAnnot(int typeA, String subjectA, Vector<?> coordsA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, coordsA, rotateA, pageNumA, authorA, colorA, 0, widthA, annotListA);
        this.devInkList = convertToDevInkList(coordsA);
    }

    protected PdfInkAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        this.userInkList = parseInkList(dictA);
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 15;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        return 18;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "Ink";
    }

    XYRect getUnscaledDevRect() {
        if (this.unscaledDevRect == null) {
            this.unscaledDevRect = new XYRect(getDevRect());
            this.unscaledBorderWidth = this.borderWidth;
        }
        return this.unscaledDevRect;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setDevRect(XYRect devR) {
        XYRect r = makeScalarRect(devR);
        updateInkList(r);
        super.setDevRect(r);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect calcBoundingRect(Vector<?> coords, float borderWidthA) {
        int xMin = Integer.MAX_VALUE;
        int yMin = Integer.MAX_VALUE;
        int xMax = ExploreByTouchHelper.INVALID_ID;
        int yMax = ExploreByTouchHelper.INVALID_ID;
        Iterator<?> iterPaths = coords.iterator();
        while (iterPaths.hasNext()) {
            Vector<XYPoint> xyPoints = (Vector) iterPaths.next();
            for (XYPoint pt : xyPoints) {
                xMin = Math.min(xMin, pt.f164x);
                yMin = Math.min(yMin, pt.f165y);
                xMax = Math.max(xMax, pt.f164x);
                yMax = Math.max(yMax, pt.f165y);
            }
        }
        int offset = (int) (4.1666665f * borderWidthA);
        int xMin2 = xMin - offset;
        int yMin2 = yMin - offset;
        return new XYRect(xMin2, yMin2, (xMax + offset) - xMin2, (yMax + offset) - yMin2);
    }

    protected void updateInkList(XYRect devR) {
        Vector<float[]> unscaledDevInks = getUnscaledDevInkList();
        if (!unscaledDevInks.isEmpty()) {
            this.devInkList.removeAllElements();
            XYRect unscaledRect = getUnscaledDevRect();
            float strokePad = this.borderWidth * 4.1666665f * 2.0f;
            float unscaledStrokePad = this.unscaledBorderWidth * 4.1666665f * 2.0f;
            float xTranslate = (devR.f166x + (strokePad / 2.0f)) - (unscaledRect.f166x + (unscaledStrokePad / 2.0f));
            float yTranslate = (devR.f167y + (strokePad / 2.0f)) - (unscaledRect.f167y + (unscaledStrokePad / 2.0f));
            if (devR.width == unscaledRect.width && devR.height == unscaledRect.height) {
                for (float[] points : unscaledDevInks) {
                    int count = points.length;
                    float[] devPts = new float[count];
                    for (int i = 0; i < count; i += 2) {
                        devPts[i] = points[i] + xTranslate;
                        devPts[i + 1] = points[i + 1] + yTranslate;
                    }
                    this.devInkList.addElement(devPts);
                }
            } else {
                float unscaledWidth = unscaledRect.width - unscaledStrokePad;
                if (unscaledWidth == 0.0f) {
                    unscaledWidth = 1.0f;
                }
                float unscaledHeight = unscaledRect.height - unscaledStrokePad;
                if (unscaledHeight == 0.0f) {
                    unscaledHeight = 1.0f;
                }
                float xScale = (devR.width - strokePad) / unscaledWidth;
                float yScale = (devR.height - strokePad) / unscaledHeight;
                float xOrigin = unscaledRect.f166x + (unscaledStrokePad / 2.0f);
                float yOrigin = unscaledRect.f167y + (unscaledStrokePad / 2.0f);
                for (float[] points2 : unscaledDevInks) {
                    int count2 = points2.length;
                    float[] devPts2 = new float[count2];
                    int i2 = 0;
                    while (i2 < count2) {
                        float x = points2[i2];
                        int i3 = i2 + 1;
                        devPts2[i2] = ((x - xOrigin) * xScale) + xOrigin + xTranslate;
                        float y = points2[i3];
                        i2 = i3 + 1;
                        devPts2[i3] = ((y - yOrigin) * yScale) + yOrigin + yTranslate;
                    }
                    this.devInkList.addElement(devPts2);
                }
            }
        }
        this.userInkList = null;
    }

    @Override // com.cerience.reader.cpdf.PdfDrawingAnnot, com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect pathRect, int rectIndex, boolean readMode) {
        Vector<RenderObj> pathObjs = new Vector<>();
        float strokeWidth = this.borderWidth * 4.1666665f;
        Vector<float[]> bezierPaths = createBezierFromInkList(getDevInkList());
        int numPaths = bezierPaths.size();
        for (int i = 0; i < numPaths; i++) {
            float[] pointsArray = bezierPaths.elementAt(i);
            int numValues = pointsArray.length;
            if (numValues >= 8 && numValues % 6 == 2) {
                PointF[] points = convertPoints(pointsArray);
                int numPoints = points.length;
                Path path = new Path();
                path.moveTo(points[0].x, points[0].y);
                for (int j = 1; j < numPoints; j += 3) {
                    path.cubicTo(points[j].x, points[j].y, points[j + 1].x, points[j + 1].y, points[j + 2].x, points[j + 2].y);
                }
                RectF bounds = new RectF();
                path.computeBounds(bounds, true);
                XYRect clipBox = createClipBox(bounds.left, bounds.top, bounds.right, bounds.bottom, 0.0f);
                PathObj pathObj = new PathObj(clipBox, this.color.intValue(), strokeWidth, path, 10, numPoints, null, null, null);
                if (this.opacity != 100) {
                    pathObj.setFillOpacity(((double) this.opacity) / 100.0d);
                    pathObj.setBlendMode(0);
                }
                pathObjs.addElement(pathObj);
                PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox);
            }
        }
        PdfAnnot.DebugPathObj.addObjectRect(pathObjs, this);
        return pathObjs;
    }

    protected PointF[] convertPoints(float[] points) {
        this.annotList.getPdfRender();
        int length = points.length / 2;
        PointF[] out = new PointF[length];
        int cur = 0;
        for (int i = 0; i < length; i++) {
            int cur2 = cur + 1;
            float f = points[cur];
            cur = cur2 + 1;
            out[i] = new PointF(f, points[cur2]);
        }
        return out;
    }

    protected Vector<float[]> parseInkList(PDFDict dictA) throws Exception {
        Object obj = dictA.lookup("/InkList");
        if (!(obj instanceof PDFArray)) {
            throw new Exception("Malformed ink list array");
        }
        Vector<float[]> userInks = new Vector<>();
        PDFArray a = (PDFArray) obj;
        int length = a.getLength();
        for (int i = 0; i < length; i++) {
            Object obj2 = a.get(i);
            if (!(obj2 instanceof PDFArray)) {
                throw new Exception("Malformed ink list array");
            }
            PDFArray a2 = (PDFArray) obj2;
            int length2 = a2.getLength();
            float[] points = new float[length2];
            for (int j = 0; j < length2; j++) {
                Object obj3 = a2.get(j);
                if (!(obj3 instanceof Number)) {
                    throw new Exception("Malformed ink list array");
                }
                points[j] = ((Number) obj3).floatValue();
            }
            userInks.addElement(points);
        }
        return userInks;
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
        writeInkList(dos);
    }

    protected void writeInkList(DataOutputStream dos) throws Exception {
        Vector<float[]> userInks = getUserInkList();
        if (!userInks.isEmpty()) {
            dos.writeBytes("/InkList[");
            for (float[] points : userInks) {
                dos.writeBytes("[");
                int count = points.length;
                for (int i = 0; i < count; i += 2) {
                    if (i != 0) {
                        dos.write(32);
                    }
                    dos.writeBytes(fltToFloatString(points[i], 3));
                    dos.write(32);
                    dos.writeBytes(fltToFloatString(points[i + 1], 3));
                }
                dos.writeBytes("]");
            }
            dos.writeBytes("]");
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
        Vector<float[]> userInks = getUserInkList();
        Vector<float[]> bezierPaths = createBezierFromInkList(userInks);
        for (float[] points : bezierPaths) {
            int count = points.length;
            int i = 0 + 1;
            sb.append(fltToFloatString(points[0], 4));
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(fltToFloatString(points[i], 4));
            sb.append(" m\n");
            int i2 = i + 1;
            while (i2 < count) {
                int i3 = i2 + 1;
                sb.append(fltToFloatString(points[i2], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                int i4 = i3 + 1;
                sb.append(fltToFloatString(points[i3], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                int i5 = i4 + 1;
                sb.append(fltToFloatString(points[i4], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                int i6 = i5 + 1;
                sb.append(fltToFloatString(points[i5], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                int i7 = i6 + 1;
                sb.append(fltToFloatString(points[i6], 4));
                sb.append(RenderObj.RO_LINECAPSQUARE);
                i2 = i7 + 1;
                sb.append(fltToFloatString(points[i7], 4));
                sb.append(" c\n");
            }
            sb.append("S\n");
        }
        return sb.toString();
    }

    protected Vector<float[]> getUserInkList() {
        if (this.userInkList == null) {
            this.userInkList = new Vector<>(this.devInkList.size());
            if (!this.devInkList.isEmpty()) {
                for (float[] points : this.devInkList) {
                    int count = points.length;
                    float[] userPts = new float[count];
                    for (int i = 0; i < count; i += 2) {
                        PointF userPoint = this.annotList.getPdfRender().cvtDevToUserF(points[i], points[i + 1], this.pageNum);
                        userPts[i] = userPoint.x;
                        userPts[i + 1] = userPoint.y;
                    }
                    this.userInkList.addElement(userPts);
                }
            }
        }
        return this.userInkList;
    }

    protected Vector<float[]> getDevInkList() {
        if (this.devInkList == null) {
            this.devInkList = new Vector<>(this.userInkList.size());
            if (this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                if (!this.userInkList.isEmpty()) {
                    for (float[] points : this.userInkList) {
                        int count = points.length;
                        float[] devPts = new float[count];
                        for (int i = 0; i < count; i += 2) {
                            PointF devPoint = this.annotList.getPdfRender().cvtUserToDevF(points[i], points[i + 1], this.pageNum);
                            devPts[i] = devPoint.x;
                            devPts[i + 1] = devPoint.y;
                        }
                        this.devInkList.addElement(devPts);
                    }
                }
                this.userInkList = null;
            }
        }
        return this.devInkList;
    }

    protected Vector<float[]> getUnscaledDevInkList() {
        if (this.unscaledDevInkList == null) {
            Vector<float[]> devInks = getDevInkList();
            this.unscaledDevInkList = new Vector<>(devInks.size());
            for (float[] points : devInks) {
                int count = points.length;
                float[] devPts = new float[count];
                for (int i = 0; i < count; i += 2) {
                    devPts[i] = points[i];
                    devPts[i + 1] = points[i + 1];
                }
                this.unscaledDevInkList.addElement(devPts);
            }
        }
        return this.unscaledDevInkList;
    }

    private Vector<float[]> convertToDevInkList(Vector coordsA) {
        Vector<float[]> list = new Vector<>();
        Iterator iter = coordsA.iterator();
        while (iter.hasNext()) {
            Vector<XYPoint> xyPoints = (Vector) iter.next();
            int size = xyPoints.size();
            float[] points = new float[size * 2];
            XYPoint prevPt = xyPoints.elementAt(0);
            int cnt = 0 + 1;
            points[0] = prevPt.f164x;
            points[cnt] = prevPt.f165y;
            int i = 1;
            int cnt2 = cnt + 1;
            while (i < size) {
                XYPoint pt = xyPoints.elementAt(i);
                int dx = Math.abs(pt.f164x - prevPt.f164x);
                int dy = Math.abs(pt.f165y - prevPt.f165y);
                if (dx > MIN_INK_POINT_DIST || dy > MIN_INK_POINT_DIST) {
                    int cnt3 = cnt2 + 1;
                    points[cnt2] = pt.f164x;
                    cnt2 = cnt3 + 1;
                    points[cnt3] = pt.f165y;
                    prevPt = pt;
                }
                i++;
                cnt2 = cnt2;
            }
            if (cnt2 == 2) {
                int cnt4 = cnt2 + 1;
                points[cnt2] = prevPt.f164x;
                cnt2 = cnt4 + 1;
                points[cnt4] = prevPt.f165y;
            }
            int cnt5 = cnt2;
            if (cnt5 < points.length) {
                float[] newPoints = new float[cnt5];
                System.arraycopy(points, 0, newPoints, 0, cnt5);
                points = newPoints;
            }
            list.addElement(points);
        }
        return list;
    }

    private Vector<float[]> createBezierFromInkList(Vector<float[]> list) {
        Vector<float[]> beziers = new Vector<>();
        for (float[] points : list) {
            int numXYs = points.length;
            int numPoints = numXYs / 2;
            int numBezierPts = (numPoints * 3) + 1;
            int numBezierXYs = numBezierPts * 2;
            float[] bezierPts = new float[numBezierXYs];
            float startX = points[0];
            float startY = points[1];
            float curX = startX;
            float curY = startY;
            float endX = 0.0f;
            float endY = 0.0f;
            bezierPts[0] = curX;
            bezierPts[1] = curY;
            int di = 2;
            int si = 2;
            while (si < numXYs) {
                int si2 = si + 1;
                float nextX = points[si];
                si = si2 + 1;
                float nextY = points[si2];
                endX = (nextX + curX) / 2.0f;
                endY = (nextY + curY) / 2.0f;
                int di2 = di + 1;
                bezierPts[di] = (startX + curX) / 2.0f;
                int di3 = di2 + 1;
                bezierPts[di2] = (startY + curY) / 2.0f;
                int di4 = di3 + 1;
                bezierPts[di3] = (endX + curX) / 2.0f;
                int di5 = di4 + 1;
                bezierPts[di4] = (endY + curY) / 2.0f;
                int di6 = di5 + 1;
                bezierPts[di5] = endX;
                di = di6 + 1;
                bezierPts[di6] = endY;
                startX = endX;
                startY = endY;
                curX = nextX;
                curY = nextY;
            }
            int di7 = di + 1;
            bezierPts[di] = (startX + curX) / 2.0f;
            int di8 = di7 + 1;
            bezierPts[di7] = (startY + curY) / 2.0f;
            int di9 = di8 + 1;
            bezierPts[di8] = (endX + curX) / 2.0f;
            int di10 = di9 + 1;
            bezierPts[di9] = (endY + curY) / 2.0f;
            bezierPts[di10] = curX;
            bezierPts[di10 + 1] = curY;
            beziers.addElement(bezierPts);
        }
        return beziers;
    }
}
