package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PdfDrawingAnnot extends PdfMarkupAnnot {
    protected PdfColor fillColor;
    private int[] rectDiffs;

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef[] getAppearanceRefs() {
        return super.getAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ Vector getDevRects() {
        return super.getDevRects();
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
    public /* bridge */ /* synthetic */ void setReflowRects(Vector vector) {
        super.setReflowRects(vector);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ byte[] writeSubObject(int i) throws Exception {
        return super.writeSubObject(i);
    }

    protected PdfDrawingAnnot(int typeA, String subjectA, Vector<?> coordsA, int rotateA, int pageNumA, String authorA, int colorA, int fillColorA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, coordsA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
        this.rectDiffs = new int[4];
        if (this.subtype == 5 || this.subtype == 6) {
            this.fillColor = new PdfColor(fillColorA);
            int[] iArr = this.rectDiffs;
            int[] iArr2 = this.rectDiffs;
            int[] iArr3 = this.rectDiffs;
            int i = (int) ((100.0f * widthA) / 2.0f);
            this.rectDiffs[3] = i;
            iArr3[2] = i;
            iArr2[1] = i;
            iArr[0] = i;
        }
    }

    protected PdfDrawingAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        parseDrawingEntries(dictA);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return this.subtype == 5 || this.subtype == 6;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isDrawing() {
        return true;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        if (subtypeA == 5) {
            return 12;
        }
        if (subtypeA == 6) {
            return 13;
        }
        if (subtypeA == 7) {
            return this.intent == 7 ? 14 : 15;
        }
        if (subtypeA == 8) {
            return 16;
        }
        return 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        if (typeA == 12) {
            return 5;
        }
        if (typeA == 13) {
            return 6;
        }
        return 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        if (this.subtype == 5) {
            return "Square";
        }
        if (this.subtype == 6) {
            return "Circle";
        }
        if (this.subtype == 7) {
            return "Polygon";
        }
        if (this.subtype == 8) {
            return "PolyLine";
        }
        return super.getSubtypeName();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public XYRect getDevRect() {
        return makeScalarRect(super.getDevRect());
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PdfColor getFillColor() {
        return this.fillColor;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected void updateBoundingRect(float oldWidth, float newWidth) {
        if (this.subtype == 5 || this.subtype == 6) {
            int[] iArr = this.rectDiffs;
            int[] iArr2 = this.rectDiffs;
            int[] iArr3 = this.rectDiffs;
            int i = (int) ((100.0f * newWidth) / 2.0f);
            this.rectDiffs[3] = i;
            iArr3[2] = i;
            iArr2[1] = i;
            iArr[0] = i;
            return;
        }
        super.updateBoundingRect(oldWidth, newWidth);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public void setForeColor(int newColor) {
        this.color = new PdfColor(newColor);
        createRenderObjs();
        setDirty(true);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setFillColor(int newColor) {
        this.fillColor = new PdfColor(newColor);
        createRenderObjs();
        setDirty(true);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setBorderWidth(float newWidth) {
        updateBoundingRect(this.borderWidth, newWidth);
        this.borderWidth = newWidth;
        createRenderObjs();
        setDirty(true);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect devR, int rectIndex, boolean readMode) {
        return this.renderer.renderToObjects(devR, rectIndex, readMode);
    }

    protected void parseDrawingEntries(PDFDict dictA) throws Exception {
        this.rectDiffs = new int[4];
        if (this.subtype == 5 || this.subtype == 6) {
            try {
                this.rectDiffs = parseNumericArray(dictA, "/RD");
                this.userRect.f166x += this.rectDiffs[0];
                this.userRect.f167y += this.rectDiffs[3];
                this.userRect.width -= this.rectDiffs[0] + this.rectDiffs[2];
                this.userRect.height -= this.rectDiffs[1] + this.rectDiffs[3];
                if (this.annotList.getPdfRender().hasCTM(this.pageNum)) {
                    XYRect devR = userToDevRect(this.userRect);
                    assignDevRect(makeScalarRect(devR));
                }
                this.fillColor = parseColor(dictA, "/IC");
            } catch (Exception e) {
            }
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeRect(StringBuffer sb, String key, XYRect r) {
        sb.append(key);
        sb.append('[');
        sb.append(intToFloatString(r.f166x - this.rectDiffs[0], 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f167y - this.rectDiffs[3], 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f166x + r.width + this.rectDiffs[2], 4, 100));
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(intToFloatString(r.f167y + r.height + this.rectDiffs[1], 4, 100));
        sb.append(']');
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeRect(DataOutputStream dos, String key, XYRect r) throws Exception {
        dos.writeBytes(key);
        dos.write(91);
        dos.writeBytes(intToFloatString(r.f166x - this.rectDiffs[0], 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f167y - this.rectDiffs[3], 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f166x + r.width + this.rectDiffs[2], 4, 100));
        dos.write(32);
        dos.writeBytes(intToFloatString(r.f167y + r.height + this.rectDiffs[1], 4, 100));
        dos.write(93);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        if (this.borderWidth != 1.0f) {
            dos.writeBytes("/BS<<");
            dos.writeBytes("/W ");
            dos.writeBytes(fltToNumberString(this.borderWidth, 3));
            dos.writeBytes(">>");
        }
        if (this.subtype == 5 || this.subtype == 6) {
            String halfWidth = fltToNumberString(this.borderWidth / 2.0f, 3);
            dos.writeBytes("/RD[");
            dos.writeBytes(halfWidth);
            dos.write(32);
            dos.writeBytes(halfWidth);
            dos.write(32);
            dos.writeBytes(halfWidth);
            dos.write(32);
            dos.writeBytes(halfWidth);
            dos.writeBytes("]");
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        byte[] b = this.renderer.renderToStream(getUserRect());
        return new String(b);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeFillColor(DataOutputStream dos) throws Exception {
        if ((this.subtype == 5 || this.subtype == 6) && this.fillColor.isValid()) {
            dos.writeBytes("/IC");
            dos.writeBytes(this.fillColor.toPDFString());
        }
    }
}
