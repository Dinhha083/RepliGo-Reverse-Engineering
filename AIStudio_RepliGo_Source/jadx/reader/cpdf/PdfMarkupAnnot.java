package com.cerience.reader.cpdf;

import android.graphics.PointF;
import com.cerience.reader.app.Account;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFStream;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
class PdfMarkupAnnot extends PdfAnnot {
    protected static final int INTENT_ARROW = 5;
    protected static final int INTENT_CALLOUT = 2;
    protected static final int INTENT_CLOUD = 7;
    protected static final int INTENT_DIMENSION = 6;
    protected static final int INTENT_FREETEXT = 1;
    protected static final int INTENT_NONE = 0;
    protected static final int INTENT_REPLACE = 4;
    protected static final int INTENT_TEXTEDIT = 8;
    protected static final int INTENT_TYPEWRITER = 3;
    protected AppearanceRefs appearanceRefs;
    protected int intent;
    protected PDFRef irtRef;
    protected Vector<XYRect> reflowRects;
    protected AnnotRenderer renderer;
    protected int replyType;

    protected PdfMarkupAnnot(int typeA, String subjectA, Vector<?> rectsA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, rectsA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
        this.renderer = AnnotRenderer.createInstance(this);
        this.appearanceRefs = new AppearanceRefs();
    }

    protected PdfMarkupAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        parseMarkupEntries(dictA);
        this.type = getType(subtypeA);
        this.renderer = AnnotRenderer.createInstance(this);
        if (isSupported()) {
            this.appearanceRefs = new AppearanceRefs();
            this.appearanceRefs.parseRootRef(dictA);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isMarkup() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isDisplayable() {
        return this.replyType == 0 && super.isDisplayable();
    }

    protected int getType(int subType) {
        switch (this.subtype) {
            case 13:
                return 17;
            case 14:
                return this.intent == 4 ? 6 : 5;
            case 15:
            case 16:
            default:
                return 0;
            case 17:
                return 19;
            case 18:
                return 20;
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public XYRect getDevRect() {
        PdfAnnot annot;
        return (this.intent != 4 || (annot = this.annotList.getReplyAnnot(this)) == null) ? super.getDevRect() : annot.getDevRect();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<XYRect> getDevRects() {
        Vector<XYRect> v = new Vector<>(1);
        v.addElement(getDevRect());
        return v;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<XYRect> getReflowRects() {
        return this.reflowRects;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setReflowRects(Vector<XYRect> rects) {
        this.reflowRects = rects;
    }

    protected void updateBoundingRect(float oldWidth, float newWidth) {
        XYRect devR = getDevRect();
        int offset = (int) ((newWidth - oldWidth) * 4.1666665f);
        devR.f166x -= offset;
        devR.f167y -= offset;
        devR.width += offset * 2;
        devR.height += offset * 2;
        super.setDevRect(devR);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setForeColor(int colorA) {
        super.setForeColor(colorA);
        if (doAppearanceStreamParse()) {
            this.appearanceRefs.parseStreamRef();
        }
    }

    public boolean isInReplyTo() {
        return this.replyType == 2;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public int inReplyTo() {
        return this.replyType;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PDFRef getIRTRef() {
        return this.irtRef;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PDFRef[] getAppearanceRefs() {
        return this.appearanceRefs.getRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public int getNumAppearanceRefs() {
        if ((this.state & 1) != 0) {
            return this.appearanceRefs.getNumRequired(this.subtype);
        }
        return 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setAppearanceRefs(PDFRef[] refs) {
        this.appearanceRefs.setRefs(refs);
    }

    protected boolean doAppearanceStreamParse() {
        return (this.state & 1) == 0;
    }

    protected void parseMarkupEntries(PDFDict dictA) {
        Object obj = dictA.lookup("/T");
        if (obj instanceof PDFString) {
            this.author = ((PDFString) obj).getString();
        }
        Object obj2 = dictA.lookup("/CreationDate");
        if (obj2 instanceof PDFString) {
            this.creationDate = pdfDateToLong(((PDFString) obj2).getString());
        }
        Object obj3 = dictA.lookup("/CA");
        if (obj3 instanceof Number) {
            double num = ((Number) obj3).doubleValue();
            this.opacity = (int) (100.0d * num);
        }
        Object obj4 = dictA.lookup("/RT");
        if (obj4 instanceof String) {
            this.replyType = parseReplyType((String) obj4);
        } else if (dictA.lookup("/IRT") instanceof PDFDict) {
            this.replyType = 2;
        }
        Object obj5 = dictA.lookup("/IT");
        if (obj5 instanceof String) {
            this.intent = parseIntent((String) obj5);
        }
        if (this.intent == 8) {
            Object obj6 = dictA.lookupNF("/IRT");
            if (obj6 instanceof PDFRef) {
                this.irtRef = (PDFRef) obj6;
            }
        }
    }

    protected int parseIntent(String s) {
        if (s.equals("/Replace")) {
            return 4;
        }
        if (s.equals("/StrikeOutTextEdit")) {
            return 8;
        }
        if (s.equals("/PolygonCloud")) {
            return 7;
        }
        return (s.equals("/PolyLineDimension") || s.equals("/PolygonDimension")) ? 6 : 0;
    }

    private int parseReplyType(String s) {
        if (s.equals("/Group")) {
            return 1;
        }
        if (s.equals("/R")) {
            return 2;
        }
        return 0;
    }

    protected PDFRef parseAppearanceRef(PDFDict dictA) {
        Object apObj = dictA.lookup("/AP");
        if (apObj instanceof PDFDict) {
            Object asObj = dictA.lookup("/AS");
            if ((asObj instanceof String) && ((String) asObj).startsWith(Account.DIR_ROOT)) {
                Object obj1 = ((PDFDict) apObj).lookup("/N");
                if (obj1 instanceof PDFDict) {
                    Object obj2 = ((PDFDict) obj1).lookupNF((String) asObj);
                    if (obj2 instanceof PDFRef) {
                        return (PDFRef) obj2;
                    }
                }
            } else {
                Object obj3 = ((PDFDict) apObj).lookupNF("/N");
                if (obj3 instanceof PDFRef) {
                    return (PDFRef) obj3;
                }
            }
        }
        return null;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeSubObject(int index) throws Exception {
        XYRect userRect = getUserRect();
        return writeAppearanceStream(userRect);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        if (this.author != null && this.author.length() > 0) {
            dos.writeBytes("/T");
            this.ectx.writePdfString(this.author, dos);
        }
        if (this.creationDate != 0) {
            dos.writeBytes("/CreationDate");
            this.ectx.writePdfLongDate(this.creationDate, dos);
        }
        String subject = getSubject();
        if (subject != null && subject.length() > 0) {
            dos.writeBytes("/Subj");
            this.ectx.writePdfString(subject, dos);
        }
        if (this.opacity != 100) {
            dos.writeBytes("/CA ");
            dos.writeBytes(intToFloatString(this.opacity, 10, 100));
        }
        if (this.appearanceRefs.rootRef != null) {
            dos.writeBytes("/AP<</N ");
            dos.writeBytes(this.appearanceRefs.rootRef.toString());
            dos.writeBytes(">>");
        }
    }

    protected byte[] writeAppearanceStream(XYRect userRect) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        PDFRef apRef = this.appearanceRefs.getStreamRef();
        dos.writeBytes(Integer.toString(apRef.getNum()));
        dos.write(32);
        dos.writeBytes(Integer.toString(apRef.getGen()));
        dos.writeBytes(" obj\n");
        dos.writeBytes("<<");
        dos.writeBytes("/Type/XObject");
        dos.writeBytes("/Subtype/Form");
        dos.writeBytes("/FormType 1");
        dos.writeBytes("/Matrix");
        dos.write(91);
        dos.writeBytes("1.0 0.0 0.0 1.0 ");
        dos.writeBytes(intToFloatString(-userRect.f166x, 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(-userRect.f167y, 4, 100));
        dos.write(93);
        dos.writeBytes("/Resources");
        dos.writeBytes("<<");
        dos.writeBytes(getResourceList());
        if (this.opacity != 100) {
            dos.writeBytes("/ExtGState");
            dos.writeBytes("<<");
            dos.writeBytes("/R0");
            dos.writeBytes("<<");
            dos.writeBytes("/CA ");
            dos.writeBytes(intToFloatString(this.opacity, 10, 100));
            dos.writeBytes("/ca ");
            dos.writeBytes(intToFloatString(this.opacity, 10, 100));
            dos.writeBytes("/AIS false");
            dos.writeBytes("/Type/ExtGState");
            dos.writeBytes(">>");
            dos.writeBytes(">>");
        }
        dos.writeBytes(">>");
        if (this.opacity != 100) {
            dos.writeBytes("/Group<</S/Transparency>>");
        }
        writeRect(dos, "/BBox", userRect);
        dos.writeBytes("/Filter/FlateDecode");
        String appearances = createAppearanceStream();
        byte[] stream = PdfUtils.deflate(appearances.getBytes());
        if (this.xref.isEncrypted()) {
            stream = this.xref.encryptData(stream, apRef.getNum(), apRef.getGen());
        }
        dos.writeBytes("/Length ");
        dos.writeBytes(Integer.toString(stream.length));
        dos.writeBytes(">>");
        dos.writeBytes("stream\n");
        dos.write(stream);
        dos.write(10);
        dos.writeBytes("endstream\n");
        dos.writeBytes("endobj\n");
        dos.flush();
        dos.close();
        baos.flush();
        baos.close();
        return baos.toByteArray();
    }

    protected String getResourceList() {
        return "/ProcSet[/PDF]";
    }

    protected String createAppearanceStream() {
        return StringUtils.EMPTY;
    }

    protected float[] calcTranslation(PointF[] points, int x, int y) {
        float[] translate = new float[2];
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        int size = points.length;
        for (int i = 0; i < size; i++) {
            if (points[i].x < minX) {
                minX = points[i].x;
            }
            if (points[i].y < minY) {
                minY = points[i].y;
            }
        }
        translate[0] = x - minX;
        translate[1] = y - minY;
        return translate;
    }

    protected void translatePoints(PointF[] points, float xTranslate, float yTranslate) {
        int length = points.length;
        for (int i = 0; i < length; i++) {
            points[i].x += xTranslate;
            points[i].y += yTranslate;
        }
    }

    protected class AppearanceRefs {
        private PDFRef[] refs;
        private PDFRef rootRef;

        AppearanceRefs() {
        }

        int getNumRequired(int type) {
            if (this.refs != null) {
                return 0;
            }
            if (PdfMarkupAnnot.this.subtype == 9) {
                return 3;
            }
            return 1;
        }

        PDFRef[] getRefs() {
            if (this.refs == null) {
                parseStreamRef();
            }
            return this.refs;
        }

        PDFRef getStreamRef() {
            if (this.refs == null) {
                return null;
            }
            return this.refs[this.refs.length - 1];
        }

        PDFRef getRootRef() {
            return this.rootRef;
        }

        PDFRef getRRFormRef() {
            if (this.refs == null) {
                return null;
            }
            return this.refs[1];
        }

        void setRootRef(PDFRef ref) {
            this.rootRef = ref;
        }

        void setRefs(PDFRef[] refsA) {
            this.refs = refsA;
            if (refsA != null) {
                this.rootRef = refsA[0];
            } else {
                this.rootRef = null;
            }
        }

        boolean isStreamRef(int index) {
            return this.refs != null && index == this.refs.length + (-1);
        }

        void parseRootRef(PDFDict dict) {
            Object apObj = dict.lookup("/AP");
            if (apObj instanceof PDFDict) {
                Object asObj = dict.lookup("/AS");
                if ((asObj instanceof String) && ((String) asObj).startsWith(Account.DIR_ROOT)) {
                    Object obj1 = ((PDFDict) apObj).lookup("/N");
                    if (obj1 instanceof PDFDict) {
                        Object obj2 = ((PDFDict) obj1).lookupNF((String) asObj);
                        if (obj2 instanceof PDFRef) {
                            this.rootRef = (PDFRef) obj2;
                            return;
                        }
                        return;
                    }
                    return;
                }
                Object obj3 = ((PDFDict) apObj).lookupNF("/N");
                if (obj3 instanceof PDFRef) {
                    this.rootRef = (PDFRef) obj3;
                }
            }
        }

        void parseStreamRef() {
            if (this.rootRef != null && this.refs == null) {
                PDFRef tempRef = this.rootRef;
                PDFRef streamRef = null;
                while (true) {
                    Object obj1 = PdfMarkupAnnot.this.xref.fetch(tempRef);
                    if (!(obj1 instanceof PDFStream)) {
                        break;
                    }
                    PDFDict dict = ((PDFStream) obj1).getDict();
                    Object obj2 = dict.lookup("/Resources");
                    if (!(obj2 instanceof PDFDict)) {
                        break;
                    }
                    Object obj3 = ((PDFDict) obj2).lookup("/XObject");
                    if (obj3 instanceof PDFDict) {
                        Object obj4 = ((PDFDict) obj3).elements().nextElement();
                        if (!(obj4 instanceof PDFRef)) {
                            break;
                        } else {
                            tempRef = (PDFRef) obj4;
                        }
                    } else {
                        streamRef = tempRef;
                        break;
                    }
                }
                if (streamRef != null) {
                    this.refs = new PDFRef[1];
                    this.refs[0] = streamRef;
                }
            }
        }

        void removeFormObjectRefs() {
            if (this.refs != null && this.refs.length > 1) {
                PDFRef[] temp = {this.refs[2]};
                this.refs = temp;
            }
        }
    }
}
