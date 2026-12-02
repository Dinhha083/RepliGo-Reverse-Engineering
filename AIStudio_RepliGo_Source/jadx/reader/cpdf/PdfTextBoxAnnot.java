package com.cerience.reader.cpdf;

import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Vector;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class PdfTextBoxAnnot extends PdfMarkupAnnot {
    protected static final int ALIGN_BOTTOM = 32;
    protected static final int ALIGN_CENTER = 1;
    protected static final int ALIGN_LEFT = 0;
    protected static final int ALIGN_MIDDLE = 16;
    protected static final int ALIGN_RIGHT = 2;
    protected static final int ALIGN_TOP = 0;
    public static final int BORDER_COLOR = 2;
    public static final int FILL_COLOR = 1;
    public static final int TEXT_COLOR = 3;
    private PdfColor fillColor;
    private String fontName;
    private float fontSize;
    private boolean inserting;
    private int leading;
    private int quadding;
    private PdfColor textColor;
    private XYRect textRect;

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ PDFRef[] getAppearanceRefs() {
        return super.getAppearanceRefs();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public /* bridge */ /* synthetic */ XYRect getDevRect() {
        return super.getDevRect();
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

    protected PdfTextBoxAnnot(int typeA, String subjectA, Vector<?> rectsA, int rotateA, int pageNumA, String authorA, int colorA, int fillColorA, float fontSizeA, float widthA, PdfAnnotList annotListA) {
        super(typeA, subjectA, rectsA, rotateA, pageNumA, authorA, colorA, widthA, annotListA);
        this.subtype = 3;
        this.textRect = getTextRect();
        setDefaults();
        this.textColor = new PdfColor(colorA);
        setForeColor(colorA);
        this.fillColor = new PdfColor(fillColorA);
        this.fontSize = fontSizeA;
        getRenderer().setDefaultFont();
        setMinRectSize();
    }

    protected PdfTextBoxAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        parseFreeTextEntries(dictA);
        getRenderer().setDefaultFont();
    }

    TextBoxRenderer getRenderer() {
        return (TextBoxRenderer) this.renderer;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setDirty(boolean dirty) {
        if (!dirty) {
            for (BaseFont font : getRenderer().getFonts()) {
                if (font.getSource() == 2) {
                    font.setDirty(false);
                }
            }
        }
        super.setDirty(dirty);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        return (this.intent == 3 || this.intent == 2) ? false : true;
    }

    public boolean allowAutoResize() {
        return this.inserting;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int getType(int subtypeA) {
        if (this.intent == 3) {
            return 8;
        }
        return this.intent == 2 ? 9 : 7;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 3;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "FreeText";
    }

    private void setMinRectSize() {
        XYRect devR = getDevRect();
        int minSize = getRenderer().getFont().getFontHeight() + Math.round(getDevBorderWidthF() * 4.0f);
        devR.width = Math.max(devR.width, minSize);
        devR.height = Math.max(devR.height, minSize);
        assignDevRect(devR);
    }

    public XYRect getTextRect() {
        XYRect devR = getDevRect();
        int pad = Math.round(getDevBorderWidthF() * 2.0f);
        return new XYRect(devR.f166x + pad, devR.f167y + pad, devR.width - (pad * 2), devR.height - (pad * 2));
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PdfColor getFillColor() {
        return this.fillColor;
    }

    public PdfColor getTextColor() {
        return this.textColor;
    }

    public float getFontSize() {
        return this.fontSize;
    }

    public int getHorzAlignment() {
        return this.quadding;
    }

    public String getDefaultFontName() {
        return this.fontName;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setBorderWidth(float newWidth) {
        this.borderWidth = newWidth;
        createRenderObjs();
        setDirty(true);
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    public void setForeColor(int newColor) {
        this.textColor = new PdfColor(newColor);
        this.opacity = (((newColor >> 24) & MotionEventCompat.ACTION_MASK) * 100) / MotionEventCompat.ACTION_MASK;
        super.setForeColor(newColor);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setFillColor(int newColor) {
        this.fillColor = new PdfColor(newColor);
        createRenderObjs();
    }

    public void setLineSpacing(int lineSpacing) {
        this.leading = lineSpacing;
        createRenderObjs();
        setDirty(true);
    }

    public void setFontSize(float fontSize) {
        this.fontSize = fontSize;
        getRenderer().setFontSize(fontSize);
        createRenderObjs();
        this.state |= 2;
        this.annotList.markAnnotsModified();
    }

    public int insertChar(char c, int pos) {
        StringBuffer sb = new StringBuffer(getContents());
        int index = (pos + 1) / 2;
        sb.insert(index, c);
        setContents(sb.toString());
        createRenderObjs();
        setDirty(true);
        return pos + 2;
    }

    public int replaceChars(int start, int count, String s) {
        StringBuffer sb = new StringBuffer(getContents());
        sb.replace(start, start + count, s);
        setContents(sb.toString());
        this.inserting = true;
        createRenderObjs();
        this.inserting = false;
        setDirty(true);
        int pos = ((s.length() + start) * 2) - 1;
        if (pos == -1) {
            return 0;
        }
        return pos;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public ArrayList<BaseFont> getFonts() {
        return getRenderer().getFonts();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public int getNumFontRefs() {
        int count = 0;
        for (BaseFont font : getRenderer().getFonts()) {
            if (font.getSource() == 2 && font.isDirty()) {
                count += font.getNumRefs();
            }
        }
        return count;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PDFRef[] getFontRefs() {
        ArrayList<PDFRef> refs = new ArrayList<>();
        for (BaseFont font : getRenderer().getFonts()) {
            if (font.getSource() == 2 && font.isDirty()) {
                for (int i = 0; i < font.getNumRefs(); i++) {
                    refs.add(font.getRef(i));
                }
            }
        }
        if (refs.isEmpty()) {
            return null;
        }
        PDFRef[] refArray = new PDFRef[refs.size()];
        return (PDFRef[]) refs.toArray(refArray);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setFontRefs(PDFRef[] refs) {
        if (refs == null) {
            for (BaseFont font : getRenderer().getFonts()) {
                if (font.getSource() == 2) {
                    font.clearRefs();
                    font.setDirty(true);
                }
            }
            return;
        }
        int i = 0;
        for (BaseFont font2 : getRenderer().getFonts()) {
            if (font2.getSource() == 2 && font2.isDirty()) {
                int num = font2.getNumRefs();
                int j = 0;
                int i2 = i;
                while (j < num) {
                    font2.addRef(refs[i2]);
                    j++;
                    i2++;
                }
                i = i2;
            }
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void addRenderObj(RenderObj renderObj) {
        super.addRenderObj(renderObj);
        if (renderObj instanceof TextObj) {
            FontObj fontObj = ((TextObj) renderObj).fontObj;
            getRenderer().addFont(fontObj);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect devR, int rectIndex, boolean readMode) {
        return this.renderer.renderToObjects(devR, rectIndex, readMode);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void updateRenderObjsColor() {
        createRenderObjs();
    }

    public int getFontHeight() {
        return getRenderer().getFont().getFontHeight();
    }

    public int getCharObjPos(int x, int y) {
        return getRenderer().getCharObjPos(x, y);
    }

    public XYRect getCharObjRect(int pos) {
        return getRenderer().getCharObjRect(pos);
    }

    public XYRect getCharRect(int pos) {
        XYRect devR = getRenderer().getCharObjRect(pos);
        return pos % 2 == 0 ? new XYRect(devR.f166x, devR.f167y, 1, devR.height) : new XYRect(devR.f166x + devR.width, devR.f167y, 1, devR.height);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String foreColorKeyword() {
        return null;
    }

    protected void parseFreeTextEntries(PDFDict dictA) {
        Object obj = dictA.lookup("/DA");
        if (obj instanceof PDFString) {
            String defTextAppearance = ((PDFString) obj).getString();
            DefaultAppearance da = new DefaultAppearance();
            da.parse(defTextAppearance);
            if (da.getFontName() != null) {
                this.fontName = da.getFontName();
            }
            if (da.getTextColor() != null) {
                this.textColor = da.getTextColor();
                this.color = this.textColor;
            }
            if (da.getFontSize() != null) {
                this.fontSize = da.getFontSize().floatValue();
            }
            if (da.getLeading() != null) {
                this.leading = da.getLeading().intValue();
            }
        }
        Object obj2 = dictA.lookup("/DS");
        if (obj2 instanceof PDFString) {
            String defTextStyle = ((PDFString) obj2).getString();
            parseDefaultStyle(defTextStyle);
        }
        Object obj3 = dictA.lookup("/Q");
        if (obj3 instanceof Integer) {
            this.quadding = ((Integer) obj3).intValue();
        }
        this.fillColor = parseColor(dictA, "/C");
        try {
            this.textRect = parseRect(dictA, "/RD");
            this.textRect = userToDevRect(this.textRect);
            this.textRect = makeScalarRect(this.textRect);
        } catch (Exception e) {
            this.textRect = getTextRect();
        }
        setDefaults();
    }

    protected void parseDefaultStyle(String style) {
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected int parseIntent(String s) {
        if (s.equals("/FreeText")) {
            return 1;
        }
        if (s.equals("/FreeTextCallout")) {
            return 2;
        }
        return s.equalsIgnoreCase("/FreeTextTypeWriter") ? 3 : 1;
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot, com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        dos.writeBytes("/DA");
        this.ectx.writePdfString(createTextAppearance(), dos);
        if (this.borderWidth != 1.0f) {
            dos.writeBytes("/BS<<");
            dos.writeBytes("/W ");
            dos.writeBytes(fltToNumberString(this.borderWidth, 3));
            dos.writeBytes(">>");
        }
        if (this.quadding != 0) {
            dos.writeBytes("/Q ");
            dos.writeBytes(Integer.toString(this.quadding));
        }
        dos.writeBytes("/DS");
        this.ectx.writePdfString(createTextStyle(), dos);
        if (this.rotate != 0) {
            dos.writeBytes("/Rotate ");
            dos.writeBytes(Integer.toString(this.rotate));
        }
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String getResourceList() {
        StringBuffer sb = new StringBuffer();
        sb.append("/ProcSet[/PDF");
        if (getContents().length() == 0) {
            sb.append(']');
        } else {
            sb.append("/Text]");
            sb.append("/Font<<");
            for (BaseFont font : getRenderer().getFonts()) {
                sb.append(IOUtils.DIR_SEPARATOR_UNIX);
                sb.append(font.getRsrcName());
                sb.append(RenderObj.RO_LINECAPSQUARE);
                sb.append(font.getRef().toString());
            }
            sb.append(">>");
        }
        return sb.toString();
    }

    @Override // com.cerience.reader.cpdf.PdfMarkupAnnot
    protected String createAppearanceStream() {
        byte[] b = this.renderer.renderToStream(getUserRect());
        return new String(b);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeForeColor(DataOutputStream dos) throws Exception {
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeFillColor(DataOutputStream dos) throws Exception {
        if (this.fillColor.isValid()) {
            dos.writeBytes("/C");
            dos.writeBytes(this.fillColor.toPDFString());
        }
    }

    private String createTextAppearance() {
        StringBuffer sb = new StringBuffer();
        sb.append(PdfUtils.formatColorOp(this.textColor, false));
        if (this.leading != 0) {
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.leading / 100.0f);
            sb.append(" TL");
        }
        sb.append(" /");
        sb.append(getRenderer().getDefaultFont().getRsrcName());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(fltToNumberString(this.fontSize, 2));
        sb.append(" Tf");
        return sb.toString();
    }

    private String createTextStyle() {
        String align;
        StringBuffer sb = new StringBuffer();
        sb.append("font: ");
        sb.append(getRenderer().getDefaultFont().getBaseFontName());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(this.fontSize);
        sb.append("pt");
        sb.append("; text-align:");
        if (this.quadding == 1) {
            align = "center";
        } else {
            align = this.quadding == 2 ? "right" : "left";
        }
        sb.append(align);
        sb.append("; color:#");
        sb.append(this.textColor.toHexString());
        return sb.toString();
    }

    private void setDefaults() {
        if (this.textColor == null) {
            this.textColor = new PdfColor(-16777216);
        }
        if (this.color == null) {
            this.color = this.textColor;
        }
        if (this.fillColor == null) {
            this.fillColor = new PdfColor(-1);
        }
        if (this.quadding == 0) {
            this.quadding = 0;
        }
        if (this.fontSize == 0.0f) {
            this.fontSize = 12.0f;
        }
        if (this.fontName == null) {
            this.fontName = "Helvetica";
        }
    }
}
