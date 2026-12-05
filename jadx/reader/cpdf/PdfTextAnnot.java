package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import com.cerience.reader.app.Utils;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PdfTextAnnot extends PdfMarkupAnnot {
    protected static final int CURVE_TO = 3;
    protected static final int LINE_TO = 2;
    protected static final int MOVE_TO = 1;
    private static final int TEXT_ANNOT_HEIGHT = 18;
    private static final int TEXT_ANNOT_WIDTH = 20;
    protected String iconName;
    protected boolean open;
    protected static String STICKY_NOTE_APPEARANCE_STREAM = "0 G\n%1 rg\n0 i\n0.60 w\n4 M\n1 j\n0 J\n[] 0 d\n19.62 7.52 m\n19.62 5.72 18.12 4.26 16.28 4.26 c\n9.07 4.25 l\n4.93 0.32 l\n6.03 4.26 l\n3.70 4.26 l\n1.86 4.26 0.36 5.72 0.36 7.52 c\n0.36 14.37 l\n0.36 16.17 1.86 17.63 3.70 17.63 c\n16.28 17.63 l\n18.12 17.63 19.62 16.17 19.62 14.37 c\n19.62 7.52 l\nh\nB\n0 g\n3.87 14.41 m\n3.70 14.41 3.57 14.28 3.57 14.11 c\n3.57 13.95 3.70 13.81 3.87 13.81 c\n16.10 13.81 l\n16.27 13.81 16.41 13.95 16.41 14.11 c\n16.41 14.28 16.27 14.41 16.10 14.41 c\n3.87 14.41 l\nh\nf\n3.87 11.23 m\n3.70 11.23 3.57 11.10 3.57 10.93 c\n3.57 10.76 3.70 10.63 3.87 10.63 c\n16.10 10.63 l\n16.27 10.63 16.41 10.76 16.41 10.93 c\n16.41 11.10 16.27 11.23 16.10 11.23 c\n3.87 11.23 l\nh\nf\n3.87 8.05 m\n3.70 8.05 3.57 7.91 3.57 7.75 c\n3.57 7.58 3.70 7.45 3.87 7.45 c\n12.84 7.45 l\n13.01 7.45 13.15 7.58 13.15 7.75 c\n13.15 7.91 13.01 8.05 12.84 8.05 c\n3.87 8.05 l\nh\nf";
    protected static final int[] opsBackground = {1, 3, 2, 2, 2, 2, 3, 2, 3, 2, 3, 2};
    protected static final int[] opsLines = {1, 3, 3, 2, 3, 3, 2};
    protected static final float[] pointsBackground = {19.62f, 7.52f, 19.62f, 5.72f, 18.12f, 4.26f, 16.28f, 4.26f, 9.07f, 4.25f, 4.93f, 0.32f, 6.03f, 4.26f, 3.7f, 4.26f, 1.86f, 4.26f, 0.36f, 5.72f, 0.36f, 7.52f, 0.36f, 14.37f, 0.36f, 16.17f, 1.86f, 17.63f, 3.7f, 17.63f, 16.28f, 17.63f, 18.12f, 17.63f, 19.62f, 16.17f, 19.62f, 14.37f, 19.62f, 7.52f};
    protected static final float[] pointsLine1 = {3.87f, 14.41f, 3.7f, 14.41f, 3.57f, 14.28f, 3.57f, 14.11f, 3.57f, 13.95f, 3.7f, 13.81f, 3.87f, 13.81f, 16.1f, 13.81f, 16.27f, 13.81f, 16.41f, 13.95f, 16.41f, 14.11f, 16.41f, 14.28f, 16.27f, 14.41f, 16.1f, 14.41f, 3.87f, 14.41f};
    protected static final float[] pointsLine2 = {3.87f, 11.23f, 3.7f, 11.23f, 3.57f, 11.1f, 3.57f, 10.93f, 3.57f, 10.76f, 3.7f, 10.63f, 3.87f, 10.63f, 16.1f, 10.63f, 16.27f, 10.63f, 16.41f, 10.76f, 16.41f, 10.93f, 16.41f, 11.1f, 16.27f, 11.23f, 16.1f, 11.23f, 3.87f, 11.23f};
    protected static final float[] pointsLine3 = {3.87f, 8.05f, 3.7f, 8.05f, 3.57f, 7.91f, 3.57f, 7.75f, 3.57f, 7.58f, 3.7f, 7.45f, 3.87f, 7.45f, 12.84f, 7.45f, 13.01f, 7.45f, 13.15f, 7.58f, 13.15f, 7.75f, 13.15f, 7.91f, 13.01f, 8.05f, 12.84f, 8.05f, 3.87f, 8.05f};
    protected static Hashtable<Integer, RefInfo> stickyAppearances = new Hashtable<>();

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ Vector getDevRects() {
        return super.getDevRects();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef getIRTRef() {
        return super.getIRTRef();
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
    public /* bridge */ /* synthetic */ void setReflowRects(Vector vector) {
        super.setReflowRects(vector);
    }

    protected PdfTextAnnot(int typeA, String subjectA, Vector<?> rectsA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, rectsA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
        this.subtype = 1;
        this.flags = 28;
        this.iconName = "Comment";
    }

    protected PdfTextAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        this.type = 1;
        Object obj = dictA.lookup("/Name");
        if (obj instanceof PDFString) {
            this.iconName = ((PDFString) obj).getString();
        }
        Object obj2 = dictA.lookup("/Open");
        if (obj2 instanceof String) {
            this.open = ((String) obj2).equals("true");
        }
        Integer c = new Integer(this.color.intValue());
        if (!stickyAppearances.containsKey(c)) {
            stickyAppearances.put(c, new RefInfo(this.appearanceRefs.getRootRef(), 1));
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        return 1;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 1;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "Text";
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean contains(int devX, int devY, boolean readMode) {
        if (!readMode) {
            return getDevRect().contains(devX, devY);
        }
        XYRect r = (XYRect) getReflowRects().firstElement();
        if (r.f167y < 0) {
            r = new XYRect(r.f166x, 0, r.width, r.height);
        }
        return r.contains(devX, devY);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public XYRect getDevRect() {
        if (!hasDevRect()) {
            if (!this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                return new XYRect();
            }
            assignDevRect(userToDevRect(this.userRect));
        }
        return super.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public XYPoint getUserPoint() {
        XYRect userR = getUserRect();
        return new XYPoint(userR.f166x, userR.f167y + userR.height);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect calcBoundingRect(Vector<?> devRects, float borderWidthA) {
        XYRect r = makeScalarRect((XYRect) devRects.elementAt(0));
        if (r.width > 1 && r.height > 1) {
            int y = (r.f167y + (r.height / 4)) - 75;
            return new XYRect(r.f166x + r.width, y, 83, 75);
        }
        int x = (r.f166x + (r.width / 2)) - 41;
        int y2 = (r.f167y + (r.height / 2)) - 37;
        return new XYRect(x, y2, 83, 75);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect userToDevRect(XYRect userRect) {
        CpdfRender pdfRender = this.annotList.getPdfRender();
        XYPoint pt1 = pdfRender.cvtScaledUserToDev(userRect.f166x, userRect.f167y + userRect.height, this.pageNum);
        return new XYRect(pt1.f164x, pt1.f165y, 83, 75);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect devToUserRect(XYRect devR) {
        CpdfRender pdfRender = this.annotList.getPdfRender();
        XYPoint pt1 = pdfRender.cvtDevToScaledUser(devR.f166x, devR.f167y, this.pageNum);
        XYRect r = new XYRect(pt1.f164x, pt1.f165y - 1800, 2000, 1800);
        return r;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public void setForeColor(int colorA) {
        super.setForeColor(colorA);
        Integer c = new Integer(this.color.intValue());
        if (stickyAppearances.containsKey(c)) {
            PDFRef[] refs = {stickyAppearances.get(c).ref};
            this.appearanceRefs.setRefs(refs);
        } else {
            this.appearanceRefs.setRefs(null);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public int getNumAppearanceRefs() {
        if (stickyAppearances.containsKey(new Integer(this.color.intValue()))) {
            return 0;
        }
        return this.appearanceRefs.getNumRequired(this.subtype);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public PDFRef[] getAppearanceRefs() {
        if (stickyAppearances.containsKey(new Integer(this.color.intValue()))) {
            return null;
        }
        return super.getAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void updateRenderObjsColor() {
        int size = this.renderObjs.size();
        if (size > 0) {
            RenderObj obj = this.renderObjs.elementAt(0);
            obj.color = this.color.intValue();
            double objOpacity = ((double) this.opacity) / 100.0d;
            for (int i = 0; i < size; i++) {
                RenderObj obj2 = this.renderObjs.elementAt(i);
                obj2.setFillOpacity(objOpacity);
            }
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect rectA, int rectIndex, boolean readMode) {
        Vector<RenderObj> pathObjs = new Vector<>();
        PointF[] points = convertToPointFs(pointsBackground);
        PointF devRotatePt = new PointF(rectA.f166x, rectA.f167y);
        userToDevPoints(points, devRotatePt);
        Path path = createPath(opsBackground, points);
        RectF rectF = new RectF();
        path.computeBounds(rectF, true);
        XYRect clipBox = createClipBox(rectF.left, rectF.top, rectF.right, rectF.bottom, 2.5f / 2.0f);
        PathObj pathObj = new PathObj(clipBox, this.color.intValue(), 2.5f, path, 1, points.length, null, null, null);
        pathObjs.addElement(pathObj);
        PathObj pathObj2 = new PathObj(clipBox, -12303292, 2.5f, path, 2, points.length, null, null, null);
        pathObjs.addElement(pathObj2);
        PointF[] points2 = convertToPointFs(pointsLine1);
        userToDevPoints(points2, devRotatePt);
        PathObj pathObj3 = new PathObj(clipBox, -12303292, 2.5f, createPath(opsLines, points2), 1, points2.length, null, null, null);
        pathObjs.addElement(pathObj3);
        PointF[] points3 = convertToPointFs(pointsLine2);
        userToDevPoints(points3, devRotatePt);
        PathObj pathObj4 = new PathObj(clipBox, -12303292, 2.5f, createPath(opsLines, points3), 1, points3.length, null, null, null);
        pathObjs.addElement(pathObj4);
        PointF[] points4 = convertToPointFs(pointsLine3);
        userToDevPoints(points4, devRotatePt);
        PathObj pathObj5 = new PathObj(clipBox, -12303292, 2.5f, createPath(opsLines, points4), 1, points4.length, null, null, null);
        pathObjs.addElement(pathObj5);
        if (this.opacity != 100) {
            int count = pathObjs.size();
            for (int i = 0; i < count; i++) {
                PathObj pathObj6 = (PathObj) pathObjs.elementAt(i);
                pathObj6.setFillOpacity(((double) this.opacity) / 100.0d);
            }
        }
        PdfAnnot.DebugPathObj.addClipBox(pathObjs, clipBox);
        return pathObjs;
    }

    protected PointF[] convertToPointFs(float[] points) {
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

    private void userToDevPoints(PointF[] points, PointF translate) {
        int length = points.length;
        for (int i = 0; i < length; i++) {
            float x = points[i].x;
            float y = 18.0f - points[i].y;
            points[i].x = (4.1666665f * x) + (0.0f * y) + translate.x;
            points[i].y = (0.0f * x) + (4.1666665f * y) + translate.y;
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected boolean doAppearanceStreamParse() {
        return false;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeSubObject(int index) throws Exception {
        if (index == 0) {
            byte[] b = writeAppearanceStream(new XYRect(0, 0, 2000, 1800));
            stickyAppearances.put(new Integer(this.color.intValue()), new RefInfo(this.appearanceRefs.getRootRef(), 2));
            return b;
        }
        byte[] b2 = new byte[0];
        return b2;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        if (this.appearanceRefs.getRootRef() == null) {
            Integer c = new Integer(this.color.intValue());
            if (stickyAppearances.containsKey(c)) {
                this.appearanceRefs.setRootRef(stickyAppearances.get(c).ref);
            }
        }
        super.writeDictEntries(dos);
        if (this.iconName != null && this.iconName.length() > 0) {
            dos.writeBytes("/Name");
            this.ectx.writePdfString(this.iconName, dos);
        }
        if (this.open) {
            dos.writeBytes("/Open true");
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        return Utils.replace(STICKY_NOTE_APPEARANCE_STREAM, "%1", this.color.toString());
    }

    public static void resetStickyNoteAppearances() {
        Iterator<RefInfo> iter = stickyAppearances.values().iterator();
        while (iter.hasNext()) {
            RefInfo ri = iter.next();
            if (ri.source == 2) {
                iter.remove();
            }
        }
    }

    static void clearStickyNoteAppearances() {
        stickyAppearances.clear();
    }

    private Path createPath(int[] ops, PointF[] points) {
        Path path = new Path();
        int length = ops.length;
        int cur = 0;
        for (int i = 0; i < length; i++) {
            if (ops[i] == 1) {
                path.moveTo(points[cur].x, points[cur].y);
                cur++;
            } else if (ops[i] == 2) {
                path.lineTo(points[cur].x, points[cur].y);
                cur++;
            } else if (ops[i] == 3) {
                path.cubicTo(points[cur].x, points[cur].y, points[cur + 1].x, points[cur + 1].y, points[cur + 2].x, points[cur + 2].y);
                cur += 3;
            }
        }
        path.close();
        return path;
    }

    public Path getOutlinePath() {
        PointF[] points = convertToPointFs(pointsBackground);
        PointF devRotatePt = new PointF(0.0f, 0.0f);
        userToDevPoints(points, devRotatePt);
        Path path = createPath(opsBackground, points);
        return path;
    }

    private class RefInfo {
        static final int SOURCE_PDF = 1;
        static final int SOURCE_USER = 2;
        PDFRef ref;
        int source;

        RefInfo(PDFRef refA, int sourceA) {
            this.ref = refA;
            this.source = sourceA;
        }
    }
}
