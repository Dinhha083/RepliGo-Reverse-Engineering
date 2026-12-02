package com.cerience.reader.cpdf;

import android.graphics.Path;
import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.app.Account;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.pdf.XRef;
import com.cerience.reader.render.GroupObj;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class PdfAnnot {
    public static final int ARROW = 11;
    public static final int BORDER_COLOR = 1;
    public static final int BS_BEVELED = 3;
    public static final int BS_DASHED = 2;
    public static final int BS_INSET = 4;
    public static final int BS_NONE = 0;
    public static final int BS_SOLID = 1;
    public static final int BS_UNDERLINE = 5;
    public static final int CALLOUT = 9;
    public static final int CLOUD = 14;
    public static final int CROSSOUT = 4;
    protected static final int DEFAULT_OPACITY = 100;
    public static final int FILE_ATTACHMENT = 19;
    public static final int FILL_COLOR = 2;
    protected static final int FLAGS_HIDDEN = 2;
    protected static final int FLAGS_LOCKED = 128;
    protected static final int FLAGS_LOCKED_CONTENTS = 512;
    protected static final int FLAGS_NO_ROTATE = 16;
    protected static final int FLAGS_NO_VIEW = 32;
    protected static final int FLAGS_NO_ZOOM = 8;
    protected static final int FLAGS_PRINTABLE = 4;
    protected static final int FLAGS_READ_ONLY = 64;
    public static final int HIGHLIGHT = 2;
    public static final int INSERTED_TEXT = 5;
    public static final int IRT_GROUP = 1;
    public static final int IRT_NONE = 0;
    public static final int IRT_REPLY = 2;
    public static final int LINE = 10;
    protected static final float LINE_WIDTH_1_POINT = 4.1666665f;
    public static final int OVAL = 13;
    public static final int PENCIL = 18;
    public static final int POLYGON = 15;
    public static final int POLYGON_LINE = 16;
    public static final int RECTANGLE = 12;
    public static final int REPLACED_TEXT = 6;
    public static final float SCALE_DEV_TO_USER = 0.24f;
    public static final float SCALE_USER_TO_DEV = 4.1666665f;
    public static final int SOUND = 20;
    public static final int STAMP = 17;
    protected static final int STATE_DELETED = 4;
    protected static final int STATE_DIRTY = 2;
    protected static final int STATE_NEW = 1;
    protected static final int STATE_NONE = 0;
    public static final int STICKY_NOTE = 1;
    protected static final int SUBTYPE_ANNOT_3D = 25;
    protected static final int SUBTYPE_CARET = 14;
    protected static final int SUBTYPE_CIRCLE = 6;
    protected static final int SUBTYPE_FILE_ATTACHMENT = 17;
    protected static final int SUBTYPE_FREETEXT = 3;
    protected static final int SUBTYPE_HIGHLIGHT = 9;
    protected static final int SUBTYPE_INK = 15;
    protected static final int SUBTYPE_LINE = 4;
    protected static final int SUBTYPE_LINK = 2;
    protected static final int SUBTYPE_MOVIE = 19;
    protected static final int SUBTYPE_POLYGON = 7;
    protected static final int SUBTYPE_POLYLINE = 8;
    protected static final int SUBTYPE_POPUP = 16;
    protected static final int SUBTYPE_PRINTER_MARK = 22;
    protected static final int SUBTYPE_REDACT = 26;
    protected static final int SUBTYPE_SCREEN = 21;
    protected static final int SUBTYPE_SOUND = 18;
    protected static final int SUBTYPE_SQUARE = 5;
    protected static final int SUBTYPE_SQUIGGLY = 11;
    protected static final int SUBTYPE_STAMP = 13;
    protected static final int SUBTYPE_STRIKEOUT = 12;
    protected static final int SUBTYPE_TEXT = 1;
    protected static final int SUBTYPE_TRAP_NET = 23;
    protected static final int SUBTYPE_UNDERLINE = 10;
    protected static final int SUBTYPE_UNKNOWN = 0;
    protected static final int SUBTYPE_WATERMARK = 24;
    protected static final int SUBTYPE_WIDGET = 20;
    public static final int TEXT_BOX = 7;
    protected static final float TEXT_MARKUP_WIDTH = 0.9f;
    public static final int TYPEWRITTEN_TEXT = 8;
    public static final int UNDERLINE = 3;
    public static final int UNKNOWN = 0;
    public static final int WIDGET = 21;
    public PdfAnnotList annotList;
    protected String annotName;
    protected String author;
    protected int borderStyle;
    protected float borderWidth;
    protected PdfColor color;
    private String contents;
    protected long creationDate;
    private XYRect devRect;
    protected EncryptionContext ectx;
    protected int flags;
    protected int groupNum;
    protected long modifiedDate;
    protected int opacity;
    protected int pageNum;
    protected PDFRef parentRef;
    protected PDFRef popupRef;
    protected PDFRef ref;
    protected Vector<RenderObj> renderObjs;
    protected int rotate;
    protected int state;
    private String subject;
    protected int subtype;
    protected int type;
    protected XYRect userRect;
    protected XRef xref;

    public static PdfAnnot createInstance(int typeA, String subjectA, String author, Vector<?> coordsA, Vector<Integer> wModesA, int pageNumA, int color, int fillColor, float fontSize, float width, PdfAnnotList annotListA) {
        int rotate = 0;
        try {
            rotate = annotListA.getPdfRender().getPageRotation(pageNumA);
        } catch (Exception e) {
        }
        switch (typeA) {
            case 1:
                PdfAnnot annot = new PdfTextAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, color, 0.0f, annotListA);
                return annot;
            case 2:
                PdfAnnot annot2 = new PdfHighlightAnnot(typeA, subjectA, coordsA, wModesA, rotate, pageNumA, author, color, 0.0f, annotListA);
                return annot2;
            case 3:
                PdfAnnot annot3 = new PdfTextMarkupAnnot(typeA, subjectA, coordsA, wModesA, rotate, pageNumA, author, color, TEXT_MARKUP_WIDTH, annotListA);
                return annot3;
            case 4:
                PdfAnnot annot4 = new PdfTextMarkupAnnot(typeA, subjectA, coordsA, wModesA, rotate, pageNumA, author, color, TEXT_MARKUP_WIDTH, annotListA);
                return annot4;
            case 5:
            case 6:
            case 8:
            case 9:
            case 14:
            case 15:
            case 16:
            case 17:
            default:
                PdfAnnot annot5 = new PdfAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, 0, width, annotListA);
                return annot5;
            case 7:
                PdfAnnot annot6 = new PdfTextBoxAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, color, fillColor, fontSize, width, annotListA);
                return annot6;
            case 10:
            case 11:
                PdfAnnot annot7 = new PdfLineAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, color, width, annotListA);
                return annot7;
            case 12:
            case 13:
                PdfAnnot annot8 = new PdfDrawingAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, color, fillColor, width, annotListA);
                return annot8;
            case 18:
                PdfAnnot annot9 = new PdfInkAnnot(typeA, subjectA, coordsA, rotate, pageNumA, author, color, width, annotListA);
                return annot9;
        }
    }

    public static PdfAnnot createInstance(PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotList) throws Exception {
        int subtype = 0;
        Object obj = dictA.lookup("/Subtype");
        if ((obj instanceof String) && ((String) obj).startsWith(Account.DIR_ROOT)) {
            subtype = parseSubtype((String) obj);
        }
        switch (subtype) {
            case 1:
                PdfAnnot annot = new PdfTextAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot;
            case 2:
            case 16:
            case 17:
            case 18:
            case 19:
            default:
                PdfAnnot annot2 = new PdfAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot2;
            case 3:
                PdfAnnot annot3 = new PdfTextBoxAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot3;
            case 4:
                PdfAnnot annot4 = new PdfLineAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot4;
            case 5:
            case 6:
            case 7:
            case 8:
                PdfAnnot annot5 = new PdfDrawingAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot5;
            case 9:
                PdfAnnot annot6 = new PdfHighlightAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot6;
            case 10:
            case 11:
            case 12:
                PdfAnnot annot7 = new PdfTextMarkupAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot7;
            case 13:
            case 14:
                PdfAnnot annot8 = new PdfMarkupAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot8;
            case 15:
                PdfAnnot annot9 = new PdfInkAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot9;
            case 20:
                PdfAnnot annot10 = new PdfWidgetAnnot(subtype, dictA, refA, rotateA, pageNumA, annotList);
                return annot10;
        }
    }

    protected PdfAnnot(int typeA, String subjectA, Vector<?> rectsA, int rotateA, int pageNumA, String authorA, int colorA, float widthA, PdfAnnotList annotListA) {
        this.renderObjs = new Vector<>();
        this.annotList = annotListA;
        this.type = typeA;
        this.subtype = getSubtype(typeA);
        this.subject = subjectA;
        this.author = authorA;
        this.contents = StringUtils.EMPTY;
        this.color = new PdfColor(colorA);
        this.opacity = 100;
        this.borderWidth = widthA;
        this.rotate = rotateA;
        this.pageNum = pageNumA;
        assignDevRect(calcBoundingRect(rectsA, this.borderWidth));
        this.creationDate = System.currentTimeMillis();
        this.modifiedDate = System.currentTimeMillis();
        this.flags = 4;
        this.state = 3;
    }

    protected PdfAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        this.renderObjs = new Vector<>();
        this.annotList = annotListA;
        this.ref = refA;
        this.xref = dictA.getXRef();
        this.ectx = new EncryptionContext(this.xref, refA.getNum(), refA.getGen());
        this.subtype = subtypeA;
        this.rotate = rotateA;
        this.pageNum = pageNumA;
        this.opacity = 100;
        this.state = 0;
        this.type = 0;
        this.groupNum = refA.getNum();
        Object obj1 = dictA.lookup("/Contents");
        if (obj1 instanceof PDFString) {
            this.contents = ((PDFString) obj1).getString();
            this.contents = PdfUtils.decodeText(this.contents);
        } else {
            this.contents = StringUtils.EMPTY;
        }
        Object obj2 = dictA.lookup("/M");
        if (obj2 instanceof PDFString) {
            this.modifiedDate = pdfDateToLong(((PDFString) obj2).getString());
        }
        Object obj3 = dictA.lookup("/Subj");
        if (obj3 instanceof PDFString) {
            this.subject = ((PDFString) obj3).getString();
            this.subject = PdfUtils.decodeText(this.subject);
        }
        this.userRect = parseRect(dictA, "/Rect");
        if (this.annotList.getPdfRender().hasCTM(this.pageNum)) {
            XYRect devR = userToDevRect(this.userRect);
            assignDevRect(makeScalarRect(devR));
        }
        this.color = parseColor(dictA, foreColorKeyword());
        Object obj4 = dictA.lookupNF("/P");
        if (obj4 instanceof PDFRef) {
            this.parentRef = (PDFRef) obj4;
        }
        Object obj5 = dictA.lookupNF("/Popup");
        if (obj5 instanceof PDFRef) {
            this.popupRef = (PDFRef) obj5;
        }
        Object obj6 = dictA.lookup("/NM");
        if (obj6 instanceof PDFString) {
            this.annotName = ((PDFString) obj6).getString();
        }
        Object obj7 = dictA.lookup("/F");
        if (obj7 instanceof Integer) {
            this.flags = ((Integer) obj7).intValue();
        }
        this.borderWidth = 1.0f;
        this.borderStyle = 1;
        Object obj8 = dictA.lookup("/BS");
        if (obj8 instanceof PDFDict) {
            PDFDict d = (PDFDict) obj8;
            Object obj9 = d.lookup("/W");
            if (obj9 instanceof Number) {
                this.borderWidth = (float) ((Number) obj9).doubleValue();
            }
            Object obj10 = d.lookup("/S");
            if (obj10 instanceof String) {
                this.borderStyle = parseBorderStyle((String) obj10);
                return;
            }
            return;
        }
        Object obj11 = dictA.lookup("/Border");
        if (obj11 instanceof PDFArray) {
            PDFArray a = (PDFArray) obj11;
            if (a.getLength() >= 3) {
                Object obj12 = a.get(2);
                if (obj12 instanceof Number) {
                    this.borderWidth = (float) ((Number) obj12).doubleValue();
                }
                if (a.getLength() >= 4 && !(a.get(3) instanceof PDFArray)) {
                    this.borderWidth = 0.0f;
                }
            }
        }
    }

    public boolean isSupported() {
        return false;
    }

    public boolean isMarkup() {
        return this.subtype == 1 || this.subtype == 3 || this.subtype == 4 || this.subtype == 5 || this.subtype == 6 || this.subtype == 7 || this.subtype == 7 || this.subtype == 9 || this.subtype == 11 || this.subtype == 12 || this.subtype == 13 || this.subtype == 14 || this.subtype == 15;
    }

    public boolean isFormField() {
        return false;
    }

    public boolean isTextMarkup() {
        return false;
    }

    public boolean isDisplayable() {
        return (this.type == 0 || isHidden() || (this.state & 4) != 0) ? false : true;
    }

    public boolean isSelectable() {
        return (this.type == 0 || isHidden() || (this.state & 4) != 0) ? false : true;
    }

    public boolean isHidden() {
        return ((this.flags & 2) == 0 && (this.flags & 32) == 0) ? false : true;
    }

    public boolean isDrawing() {
        return false;
    }

    public boolean isNew() {
        return (this.state & 1) != 0;
    }

    public boolean isDeleted() {
        return (this.state & 4) != 0;
    }

    public void markDeleted() {
        this.state |= 4;
    }

    public boolean isDirty() {
        return (this.state & 2) != 0;
    }

    public void setDirty(boolean dirty) {
        if (dirty) {
            this.state |= 2;
            this.annotList.markAnnotsModified();
        } else {
            this.state &= -4;
        }
    }

    public int getType() {
        return this.type;
    }

    protected int getSubtype(int typeA) {
        return 0;
    }

    protected String getSubtypeName() {
        return "Unknown";
    }

    public boolean contains(int devX, int devY, boolean readMode) {
        if (readMode) {
            return false;
        }
        return getDevRect().contains(devX, devY);
    }

    public XYRect getDevRect() {
        if (this.devRect == null) {
            if (!this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                return new XYRect();
            }
            CpdfRender pdfRender = this.annotList.getPdfRender();
            XYPoint pt1 = pdfRender.cvtScaledUserToDev(this.userRect.f166x, this.userRect.f167y, this.pageNum);
            XYPoint pt2 = pdfRender.cvtScaledUserToDev(this.userRect.f166x + this.userRect.width, this.userRect.f167y + this.userRect.height, this.pageNum);
            this.devRect = new XYRect(pt1.f164x, pt1.f165y, (pt2.f164x - pt1.f164x) + 1, (pt2.f165y - pt1.f165y) + 1);
            this.devRect = makeScalarRect(this.devRect);
        }
        return new XYRect(this.devRect);
    }

    public Vector<XYRect> getDevRects() {
        return null;
    }

    public EncryptionContext getEctx() {
        return this.ectx;
    }

    public XYRect getUserRect() {
        return this.devRect == null ? this.userRect : devToUserRect(this.devRect);
    }

    public Vector<XYRect> getReflowRects() {
        return null;
    }

    public XYPoint getUserPoint() {
        XYPoint userPt = new XYPoint();
        XYRect userR = getUserRect();
        userPt.f164x = userR.f166x + (userR.width / 2);
        userPt.f165y = userR.f167y + (userR.height / 2);
        return userPt;
    }

    public void setDevRect(XYRect devR) {
        assignDevRect(makeScalarRect(devR));
        createRenderObjs();
        setDirty(true);
    }

    public boolean hasDevRect() {
        return this.devRect != null;
    }

    public void assignDevRect(XYRect devR) {
        this.devRect = new XYRect(devR);
    }

    public void setReflowRects(Vector<XYRect> rects) {
    }

    protected XYRect calcBoundingRect(Vector<?> rects, float borderWidthA) {
        return makeScalarRect((XYRect) rects.elementAt(0));
    }

    protected XYRect devToUserRect(XYRect devR) {
        CpdfRender pdfRender = this.annotList.getPdfRender();
        XYPoint pt1 = pdfRender.cvtDevToScaledUser(devR.f166x, devR.f167y, this.pageNum);
        XYPoint pt2 = pdfRender.cvtDevToScaledUser(devR.f166x + devR.width, devR.f167y + devR.height, this.pageNum);
        XYRect r = new XYRect(pt1.f164x, pt1.f165y, pt2.f164x - pt1.f164x, pt2.f165y - pt1.f165y);
        return makeScalarRect(r);
    }

    protected XYRect userToDevRect(XYRect userRect) {
        CpdfRender pdfRender = this.annotList.getPdfRender();
        XYPoint pt1 = pdfRender.cvtScaledUserToDev(userRect.f166x, userRect.f167y, this.pageNum);
        XYPoint pt2 = pdfRender.cvtScaledUserToDev(userRect.f166x + userRect.width, userRect.f167y + userRect.height, this.pageNum);
        XYRect r = new XYRect(pt1.f164x, pt1.f165y, pt2.f164x - pt1.f164x, pt2.f165y - pt1.f165y);
        return makeScalarRect(r);
    }

    public XYRect makeScalarRect(XYRect r) {
        if (r.width >= 0 && r.height >= 0) {
            return new XYRect(r);
        }
        XYRect scalarRect = new XYRect();
        if (r.width >= 0) {
            scalarRect.f166x = r.f166x;
            scalarRect.width = r.width;
        } else {
            scalarRect.f166x = r.f166x + r.width;
            scalarRect.width = -r.width;
        }
        if (r.height >= 0) {
            scalarRect.f167y = r.f167y;
            scalarRect.height = r.height;
            return scalarRect;
        }
        scalarRect.f167y = r.f167y + r.height;
        scalarRect.height = -r.height;
        return scalarRect;
    }

    public XYRect makeInvertedRect(XYRect userRect) {
        return new XYRect(userRect.f166x, userRect.f167y + userRect.height, userRect.width, -userRect.height);
    }

    public PDFRef getRef() {
        return this.ref;
    }

    public PDFRef getPopupRef() {
        return this.popupRef;
    }

    public String getContents() {
        return this.contents;
    }

    public String getSubject() {
        return this.subject;
    }

    public int getPageNum() {
        return this.pageNum;
    }

    public PdfColor getForeColor() {
        return this.color;
    }

    public PdfColor getFillColor() {
        return new PdfColor(0);
    }

    public int getOpacity() {
        return this.opacity;
    }

    public int getRotate() {
        return this.rotate;
    }

    public int getDevBorderWidth() {
        return Math.round(this.borderWidth * 4.1666665f);
    }

    public float getDevBorderWidthF() {
        return this.borderWidth * 4.1666665f;
    }

    public float getUserBorderWidth() {
        return this.borderWidth;
    }

    public int getBorderStyle() {
        return this.borderStyle;
    }

    public long getCreationDate() {
        return this.creationDate;
    }

    public long getModifiedDate() {
        return this.modifiedDate;
    }

    public int getFlags() {
        return this.flags;
    }

    public int getGroupNum() {
        return this.groupNum;
    }

    public PDFRef getIRTRef() {
        return null;
    }

    public void setRef(PDFRef refA, XRef xrefA) {
        this.ref = refA;
        this.xref = xrefA;
        if (refA != null) {
            this.ectx = new EncryptionContext(this.xref, refA.getNum(), refA.getGen());
        } else {
            this.ectx = null;
        }
    }

    public String getAuthor() {
        return this.author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setContents(String newContents) {
        if ((this.flags & 512) == 0) {
            this.contents = PdfUtils.decodeText(newContents);
            if (this.contents == null) {
                this.contents = StringUtils.EMPTY;
            }
            createRenderObjs();
            setDirty(true);
        }
    }

    public void setSubject(String newSubject) {
        if ((this.flags & 512) == 0) {
            this.subject = PdfUtils.decodeText(newSubject);
            if (this.subject == null) {
                this.subject = StringUtils.EMPTY;
            }
            setDirty(true);
        }
    }

    public void setForeColor(int newColor) {
        this.color = new PdfColor(newColor);
        updateRenderObjsColor();
        setDirty(true);
    }

    public void setFillColor(int newColor) {
    }

    public void setOpacity(int newOpacity) {
        this.opacity = (newOpacity * 100) / MotionEventCompat.ACTION_MASK;
        updateRenderObjsColor();
        setDirty(true);
    }

    public void setBorderWidth(float newWidth) {
    }

    public void setModifiedDate(long dateA) {
        this.modifiedDate = dateA;
        setDirty(true);
    }

    public void setGroupNum(int num) {
        this.groupNum = num;
    }

    public int inReplyTo() {
        return 0;
    }

    public int getNumAppearanceRefs() {
        return 0;
    }

    public PDFRef[] getAppearanceRefs() {
        return null;
    }

    public void setAppearanceRefs(PDFRef[] refs) {
    }

    public ArrayList<BaseFont> getFonts() {
        return null;
    }

    public int getNumFontRefs() {
        return 0;
    }

    public PDFRef[] getFontRefs() {
        return null;
    }

    public void setFontRefs(PDFRef[] refs) {
    }

    public PDFRef[] getModifiedRefs() {
        return null;
    }

    public void addRenderObj(RenderObj renderObj) {
        this.renderObjs.addElement(renderObj);
    }

    public Vector<RenderObj> getRenderObjs() {
        if (this.renderObjs.size() == 0) {
            createRenderObjs();
        }
        return this.renderObjs;
    }

    public void clearRenderObjs() {
        this.renderObjs.clear();
    }

    public void createRenderObjs() {
        Vector<XYRect> devRects;
        CpdfRender pdfRender = this.annotList.getPdfRender();
        if (pdfRender.hasCTM(this.pageNum) && (devRects = getDevRects()) != null) {
            Vector<RenderObj> newRenderObjs = new Vector<>();
            int numRects = devRects.size();
            for (int i = 0; i < numRects; i++) {
                XYRect rect = devRects.elementAt(i);
                Vector<RenderObj> objs = createRenderObjs(rect, i, false);
                if (objs != null) {
                    int numObjs = objs.size();
                    for (int j = 0; j < numObjs; j++) {
                        RenderObj ro = objs.elementAt(j);
                        ro.setGroupNum(this.groupNum);
                        newRenderObjs.addElement(ro);
                    }
                }
            }
            this.renderObjs.removeAllElements();
            this.renderObjs = newRenderObjs;
        }
    }

    public Vector<RenderObj> createRenderObjs(XYRect pathRect, int rectIndex, boolean readMode) {
        return null;
    }

    protected void updateRenderObjsColor() {
        if (!this.color.isValid()) {
            this.renderObjs.removeAllElements();
            return;
        }
        int objColor = this.color.intValue();
        double objOpacity = ((double) this.opacity) / 100.0d;
        updateRenderObjsColor(this.renderObjs, objColor, objOpacity);
    }

    protected void updateRenderObjsColor(Vector<RenderObj> renderObjs, int color, double opacity) {
        for (RenderObj obj : renderObjs) {
            if (obj instanceof GroupObj) {
                updateRenderObjsColor(((GroupObj) obj).objs, color, opacity);
            } else if (!(obj instanceof DebugPathObj)) {
                obj.color = color;
                obj.setFillOpacity(opacity);
            }
        }
    }

    public static int parseSubtype(String s) {
        if (s.startsWith("/Text")) {
            return 1;
        }
        if (s.startsWith("/Link")) {
            return 2;
        }
        if (s.startsWith("/FreeText")) {
            return 3;
        }
        if (s.startsWith("/Line")) {
            return 4;
        }
        if (s.startsWith("/Square")) {
            return 5;
        }
        if (s.startsWith("/Circle")) {
            return 6;
        }
        if (s.startsWith("/Polygon")) {
            return 7;
        }
        if (s.startsWith("/PolyLine")) {
            return 8;
        }
        if (s.startsWith("/Highlight")) {
            return 9;
        }
        if (s.startsWith("/Underline")) {
            return 10;
        }
        if (s.startsWith("/Squiggly")) {
            return 11;
        }
        if (s.startsWith("/StrikeOut")) {
            return 12;
        }
        if (s.startsWith("/Popup")) {
            return 16;
        }
        if (s.startsWith("/Stamp")) {
            return 13;
        }
        if (s.startsWith("/Caret")) {
            return 14;
        }
        if (s.startsWith("/Ink")) {
            return 15;
        }
        if (s.startsWith("/FileAttachment")) {
            return 17;
        }
        if (s.startsWith("/Sound")) {
            return 18;
        }
        if (s.startsWith("/Movie")) {
            return 19;
        }
        if (s.startsWith("/Widget")) {
            return 20;
        }
        if (s.startsWith("/Screen")) {
            return 21;
        }
        if (s.startsWith("/PrinterMark")) {
            return SUBTYPE_PRINTER_MARK;
        }
        if (s.startsWith("/TrapNet")) {
            return SUBTYPE_TRAP_NET;
        }
        if (s.startsWith("/Watermark")) {
            return SUBTYPE_WATERMARK;
        }
        if (s.startsWith("/Redact")) {
            return SUBTYPE_REDACT;
        }
        if (s.startsWith("/3D")) {
            return 25;
        }
        return 0;
    }

    protected XYRect parseRect(PDFDict dict, String keyword) throws Exception {
        Object obj1 = dict.lookup(keyword);
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 4) {
            int yMax = 0;
            int xMax = 0;
            int yMin = 0;
            int xMin = 0;
            Object obj2 = ((PDFArray) obj1).get(0);
            if (obj2 instanceof Number) {
                xMin = (int) ((((Number) obj2).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj3 = ((PDFArray) obj1).get(1);
            if (obj3 instanceof Number) {
                yMin = (int) ((((Number) obj3).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj4 = ((PDFArray) obj1).get(2);
            if (obj4 instanceof Number) {
                xMax = (int) ((((Number) obj4).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj5 = ((PDFArray) obj1).get(3);
            if (obj5 instanceof Number) {
                yMax = (int) ((((Number) obj5).doubleValue() * 100.0d) + 0.5d);
            }
            return new XYRect(xMin, yMin, (xMax - xMin) + 1, (yMax - yMin) + 1);
        }
        throw new Exception("Bad bounding box for annotation");
    }

    protected int[] parseNumericArray(PDFDict dict, String keyword) throws Exception {
        int[] a = new int[4];
        Object obj1 = dict.lookup(keyword);
        if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() == 4) {
            Object obj2 = ((PDFArray) obj1).get(0);
            if (obj2 instanceof Number) {
                a[0] = (int) ((((Number) obj2).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj3 = ((PDFArray) obj1).get(1);
            if (obj3 instanceof Number) {
                a[1] = (int) ((((Number) obj3).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj4 = ((PDFArray) obj1).get(2);
            if (obj4 instanceof Number) {
                a[2] = (int) ((((Number) obj4).doubleValue() * 100.0d) + 0.5d);
            }
            Object obj5 = ((PDFArray) obj1).get(3);
            if (obj5 instanceof Number) {
                a[3] = (int) ((((Number) obj5).doubleValue() * 100.0d) + 0.5d);
            }
        }
        return a;
    }

    protected String foreColorKeyword() {
        return "/C";
    }

    protected PdfColor parseColor(PDFDict dict, String keyword) {
        if (keyword != null) {
            Object obj = dict.lookup(keyword);
            if (obj instanceof PDFArray) {
                double red = 0.0d;
                PDFArray a = (PDFArray) obj;
                Object obj2 = a.get(0);
                if (obj2 instanceof Number) {
                    red = ((Number) obj2).doubleValue();
                }
                Object obj3 = a.get(1);
                double green = obj3 instanceof Number ? ((Number) obj3).doubleValue() : 0.0d;
                Object obj4 = a.get(2);
                double blue = obj4 instanceof Number ? ((Number) obj4).doubleValue() : 0.0d;
                if (a.getLength() == 3) {
                    return new PdfColor(red, green, blue);
                }
                if (a.getLength() == 1) {
                    return new PdfColor(red, red, red);
                }
            }
        }
        return new PdfColor(0);
    }

    protected int parseBorderStyle(String style) {
        if (style.equals("/S") || style.equals("/D")) {
            return 1;
        }
        if (style.equals("/B")) {
            return 3;
        }
        if (style.equals("/I")) {
            return 4;
        }
        return style.equals("/U") ? 5 : 1;
    }

    public byte[] write() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeBytes(Integer.toString(this.ref.getNum()));
        dos.write(32);
        dos.writeBytes(Integer.toString(this.ref.getGen()));
        dos.writeBytes(" obj\n");
        dos.writeBytes("<<");
        writeDictEntries(dos);
        dos.writeBytes(">>\n");
        dos.writeBytes("endobj\n");
        dos.flush();
        dos.close();
        baos.flush();
        baos.close();
        return baos.toByteArray();
    }

    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        dos.writeBytes("/Type/Annot");
        dos.writeBytes("/Subtype/");
        dos.writeBytes(getSubtypeName());
        XYRect userRect = getUserRect();
        writeRect(dos, "/Rect", userRect);
        if (this.modifiedDate != 0) {
            dos.writeBytes("/M");
            this.ectx.writePdfLongDate(this.modifiedDate, dos);
        }
        if (this.annotName != null && this.annotName.length() > 0) {
            dos.writeBytes("/NM");
            this.ectx.writePdfString(this.annotName, dos);
        }
        writeForeColor(dos);
        writeFillColor(dos);
        if (this.flags != 0) {
            dos.writeBytes("/F ");
            dos.writeBytes(Integer.toString(this.flags));
        }
        String text = getContents();
        if (text.length() > 0) {
            dos.writeBytes("/Contents");
            this.ectx.writePdfString(text, dos);
        }
        if (this.parentRef != null) {
            dos.writeBytes("/P ");
            dos.writeBytes(this.parentRef.toString());
        }
        if (this.popupRef != null) {
            dos.writeBytes("/Popup ");
            dos.writeBytes(this.popupRef.toString());
        }
    }

    protected void writeObjectHeader(StringBuffer sb, PDFRef ref) {
        sb.append(ref.getNum());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append((int) ref.getGen());
        sb.append(" obj\n");
    }

    public byte[] writeSubObject(int index) throws Exception {
        return new byte[0];
    }

    public byte[] writeModifiedObject(int i) throws Exception {
        return new byte[0];
    }

    protected void writeRect(StringBuffer sb, String key, XYRect r) {
        sb.append(key);
        sb.append('[');
        sb.append(intToFloatString(r.f166x, 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f167y, 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f166x + r.width, 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f167y + r.height, 4, 100));
        sb.append(']');
    }

    protected void writeRect(DataOutputStream dos, String key, XYRect r) throws Exception {
        dos.writeBytes(key);
        dos.write(91);
        dos.writeBytes(intToFloatString(r.f166x, 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f167y, 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f166x + r.width, 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f167y + r.height, 4, 100));
        dos.write(93);
    }

    protected void writeForeColor(DataOutputStream dos) throws Exception {
        if (this.color.isValid()) {
            dos.writeBytes("/C");
            dos.writeBytes(this.color.toPDFString());
        }
    }

    protected void writeFillColor(DataOutputStream dos) throws Exception {
    }

    public static long pdfDateToLong(String pdfDate) {
        int year = Integer.parseInt(pdfDate.substring(2, 6));
        int month = Integer.parseInt(pdfDate.substring(6, 8)) - 1;
        int day = Integer.parseInt(pdfDate.substring(8, 10));
        int hour = Integer.parseInt(pdfDate.substring(10, 12));
        int minute = Integer.parseInt(pdfDate.substring(12, 14));
        int second = Integer.parseInt(pdfDate.substring(14, 16));
        GregorianCalendar cal = new GregorianCalendar(year, month, day, hour, minute, second);
        return cal.getTimeInMillis();
    }

    protected static String intToNumberString(int value, int maxDecDigits, int scale) {
        String s = intToFloatString(value, maxDecDigits, scale);
        if (s.endsWith(".0")) {
            return s.substring(0, s.indexOf(46));
        }
        return s;
    }

    protected static String intToFloatString(int value, int maxDecDigits, int scale) {
        return value == scale ? "1.0" : fltToFloatString(value / scale, maxDecDigits);
    }

    protected static String fltToNumberString(float value, int maxDecimalDigits) {
        String s = fltToFloatString(value, maxDecimalDigits);
        if (s.endsWith(".0")) {
            return s.substring(0, s.indexOf(46));
        }
        return s;
    }

    protected static String fltToFloatString(float value, int maxDecimalDigits) {
        String s = Float.toString(value);
        int len = s.length();
        int decimalIndex = s.indexOf(46);
        int firstDigit = decimalIndex + 1;
        int stopIndex = Math.min(len, firstDigit + maxDecimalDigits);
        int zeroCount = 0;
        int i = firstDigit;
        while (true) {
            if (i < stopIndex) {
                i++;
                char c = s.charAt(i);
                if (c != '0') {
                    zeroCount = 0;
                } else {
                    zeroCount++;
                    if (zeroCount == 2) {
                        break;
                    }
                }
            } else {
                i = i;
                break;
            }
        }
        int endIndex = i - zeroCount;
        if (endIndex == firstDigit) {
            endIndex++;
        }
        return s.substring(0, endIndex);
    }

    protected static XYRect createClipBox(float x1, float y1, float x2, float y2, float pad) {
        XYRect bbox = new XYRect();
        if (x1 < x2) {
            bbox.f166x = (int) (x1 - pad);
            bbox.width = (int) ((x2 - x1) + 1.0f + 0.5f + (2.0f * pad));
        } else {
            bbox.f166x = (int) (x2 - pad);
            bbox.width = (int) ((x1 - x2) + 1.0f + 0.5f + (2.0f * pad));
        }
        if (y1 < y2) {
            bbox.f167y = (int) (y1 - pad);
            bbox.height = (int) ((y2 - y1) + 1.0f + 0.5f + (2.0f * pad));
        } else {
            bbox.f167y = (int) (y2 - pad);
            bbox.height = (int) ((y1 - y2) + 1.0f + 0.5f + (2.0f * pad));
        }
        return bbox;
    }

    protected static class DebugPathObj extends PathObj {
        protected static final int TYPE_CLIP_BOX = 1;
        protected static final int TYPE_OBJECT_RECT = 2;
        private static boolean displayPath = false;

        DebugPathObj(int typeA, XYRect bboxA, int colorA, float lineWidthA, Path pathA, int pathFlagsA, int numSegmentsA) {
            super(bboxA, colorA, lineWidthA, pathA, pathFlagsA, numSegmentsA, null, null, null);
        }

        static void addClipBox(Vector<RenderObj> renderObjs, XYRect bbox) {
            if (displayPath) {
                Path path = createPath(bbox);
                DebugPathObj pathObj = new DebugPathObj(1, bbox, -7829368, 2.0833333f, path, 2, 3);
                pathObj.setFillOpacity(0.25d);
                pathObj.setBlendMode(0);
                renderObjs.addElement(pathObj);
            }
        }

        static void addObjectRect(Vector<RenderObj> renderObjs, PdfAnnot annotObj) {
        }

        void updateWidth(PdfAnnot annotObj, XYRect bbox) {
        }

        private static Path createPath(XYRect bbox) {
            Path path = new Path();
            path.moveTo(bbox.f166x, bbox.f167y);
            path.lineTo(bbox.f166x + bbox.width, bbox.f167y);
            path.lineTo(bbox.f166x + bbox.width, bbox.f167y + bbox.height);
            path.lineTo(bbox.f166x, bbox.f167y + bbox.height);
            path.close();
            return path;
        }
    }
}
