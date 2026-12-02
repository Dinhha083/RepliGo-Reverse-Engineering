package com.cerience.reader.cpdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.blocker.CharObj;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.pdf.XRef;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class PdfWidgetAnnot extends PdfAnnot {
    ParseObject.ParseDictionary aaDict;
    Appearance appear;
    ParseObject.ParseName appearState;
    PDFRef[] appearanceRefs;
    AnnotAppearanceWriter appearanceWriter;
    boolean calcAction;
    String caption;
    DefaultAppearance defaultAppearance;
    PdfField field;
    PdfColor fillColor;
    int formatType;
    ParseObject.ParseName onState;
    WidgetRenderer renderer;
    ParseObject.ParseIndirect widgetParent;
    int widgetType;
    XRef xref;

    protected PdfWidgetAnnot(int subtypeA, PDFDict dictA, PDFRef refA, int rotateA, int pageNumA, PdfAnnotList annotListA) throws Exception {
        super(subtypeA, dictA, refA, rotateA, pageNumA, annotListA);
        this.type = 21;
        this.xref = dictA.getXRef();
        this.formatType = -1;
        parseWidgetEntries(dictA);
    }

    void setField(PdfField field) {
        this.field = field;
        if (field.getType() == 1) {
            this.renderer = new ButtonRenderer(this);
            this.appearanceWriter = new AnnotAppearanceWriter(this);
            if (this.caption == null) {
                if (field.flagIsSet(32768)) {
                    this.caption = "l";
                    return;
                } else {
                    if (field.flagIsClear(65536)) {
                        this.caption = "4";
                        return;
                    }
                    return;
                }
            }
            return;
        }
        if (field.getType() == 2) {
            this.renderer = new TextRenderer(this);
            this.appearanceWriter = new TextAppearanceWriter(this);
        } else if (field.getType() == 3) {
            this.renderer = new ChoiceRenderer(this);
            this.appearanceWriter = new TextAppearanceWriter(this);
        } else {
            this.renderer = new WidgetRenderer(this);
            this.appearanceWriter = new AnnotAppearanceWriter(this);
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isSupported() {
        if (this.field == null || this.field.flagIsSet(1) || (this.flags & 2) != 0 || this.field.flagIsSet(1048576) || this.field.flagIsSet(8192)) {
            return false;
        }
        if (this.field.getType() == 2 || this.field.getType() == 3) {
            return true;
        }
        return this.field.getType() == 1 && this.field.flagIsClear(65536);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public boolean isFormField() {
        return true;
    }

    public boolean isTextField() {
        return this.field != null && this.field.getType() == 2;
    }

    public boolean isCalculatedField() {
        PdfField f = getField();
        return f != null ? f.isCalculatedField() : this.calcAction;
    }

    public PdfField getField() {
        return this.field;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected int getSubtype(int typeA) {
        return 20;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected String getSubtypeName() {
        return "Widget";
    }

    public int getWidgetType() {
        return this.widgetType;
    }

    public int getFormatType() {
        if (this.formatType != -1) {
            return this.formatType;
        }
        if (this.field != null) {
            return this.field.getFormatType();
        }
        return 0;
    }

    public WidgetRenderer getRenderer() {
        return this.renderer;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<XYRect> getDevRects() {
        Vector<XYRect> v = new Vector<>(1);
        v.addElement(getDevRect());
        return v;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public XYRect getUserRect() {
        return new XYRect(this.userRect);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PdfColor getFillColor() {
        return this.fillColor;
    }

    protected PdfColor getTextColor() {
        DefaultAppearance da;
        PdfColor textColor = null;
        if (this.defaultAppearance != null) {
            textColor = this.defaultAppearance.getTextColor();
        }
        if (textColor == null && (da = this.field.getDefaultAppearance()) != null) {
            textColor = da.getTextColor();
        }
        if (textColor != null) {
            return textColor;
        }
        PdfColor textColor2 = new PdfColor(0);
        return textColor2;
    }

    String getFontName() {
        DefaultAppearance da;
        String fontName = null;
        if (this.defaultAppearance != null) {
            fontName = this.defaultAppearance.getFontName();
        }
        if (fontName == null && (da = this.field.getDefaultAppearance()) != null) {
            fontName = da.getFontName();
        }
        return fontName != null ? fontName : "Helv";
    }

    protected float getFontSize() {
        DefaultAppearance da;
        Float fontSize = null;
        if (this.defaultAppearance != null) {
            fontSize = this.defaultAppearance.getFontSize();
        }
        if (fontSize == null && (da = this.field.getDefaultAppearance()) != null) {
            fontSize = da.getFontSize();
        }
        if (fontSize != null) {
            return fontSize.floatValue();
        }
        return 0.0f;
    }

    public boolean isAutoFontSizing() {
        return getFontSize() == 0.0f;
    }

    protected int getLeading() {
        DefaultAppearance da;
        Integer leading = null;
        if (this.defaultAppearance != null) {
            leading = this.defaultAppearance.getLeading();
        }
        if (leading == null && (da = this.field.getDefaultAppearance()) != null) {
            leading = da.getLeading();
        }
        if (leading != null) {
            return leading.intValue();
        }
        return 0;
    }

    public boolean allowTextInput(String text) {
        if (!isSupported()) {
            return false;
        }
        if (isAutoFontSizing() || text.length() == 0 || this.field.getType() != 2 || this.field.flagIsClear(8388608)) {
            return true;
        }
        int size = this.renderObjs.size();
        if (size > 0) {
            TextRenderer textRenderer = (TextRenderer) this.renderer;
            XYRect textR = textRenderer.getTextRect();
            Object obj = this.renderObjs.elementAt(size - 1);
            if (obj instanceof TextObj) {
                TextObj textObj = (TextObj) obj;
                int textWidth = (int) textRenderer.font.getTextWidth(text);
                if (this.field.flagIsSet(4096)) {
                    int maxY = textR.f167y + (textR.height - 1);
                    int lineSpacing = textRenderer.getLineSpacing();
                    int y2 = textObj.userBBox.f167y + (textObj.userBBox.height - 1);
                    while (textWidth > textR.width) {
                        y2 += lineSpacing;
                        textWidth -= textR.width;
                    }
                    boolean startOfTextLine = false;
                    Vector<CharObj> charObjs = textRenderer.getCharObjs();
                    if (charObjs.size() > 0) {
                        CharObj chObj = charObjs.lastElement();
                        if (chObj.unicodeValue == '\n') {
                            startOfTextLine = true;
                            y2 += lineSpacing;
                        }
                    }
                    if (y2 >= maxY) {
                        return false;
                    }
                    if (y2 + lineSpacing >= maxY) {
                        if (text.indexOf(10) != -1) {
                            return false;
                        }
                        if (startOfTextLine) {
                            if (textWidth > textR.width) {
                                return false;
                            }
                        } else if (textObj.userBBox.f166x + (textObj.userBBox.width - 1) + textWidth >= textR.f166x + (textR.width - 1)) {
                            return false;
                        }
                    }
                } else if (textObj.userBBox.f166x + textObj.userBBox.width + textWidth + 5 >= textR.f166x + textR.width) {
                    return false;
                }
            }
        } else if (this.field.flagIsSet(4096) && text.indexOf(10) != -1) {
            TextRenderer textRenderer2 = (TextRenderer) this.renderer;
            if (textRenderer2.getFontHeight() * 2 >= textRenderer2.getTextRect().height) {
                return false;
            }
        }
        return true;
    }

    public String getDisplayText() {
        int i;
        int i2 = 0;
        if (this.field.getType() == 1) {
            PdfField.FieldValue fv = this.field.getValue();
            if (this.caption == null || fv == null) {
                return null;
            }
            if (fv.isName() && (this.onState == null || !fv.getName().equals(this.onState.getName()))) {
                return null;
            }
            if (fv.isString() && fv.getString().length() == 0) {
                return null;
            }
            if ((this.field.isRadioButton() && this.caption.equals("l")) || this.caption.equals("8")) {
                return null;
            }
            return this.caption;
        }
        if (this.field.getType() == 2) {
            PdfField.FieldValue fv2 = this.field.getValue();
            if (fv2 == null || !fv2.isString()) {
                return null;
            }
            String s = fv2.getString();
            if (this.field.flagIsSet(8192)) {
                return s.replaceAll(".", "*");
            }
            return s;
        }
        if (this.field.getType() != 3) {
            return null;
        }
        if (this.field.hasDropDown()) {
            PdfField.FieldValue fv3 = this.field.getValue();
            if (fv3 == null) {
                return null;
            }
            String text = null;
            if (fv3.isName()) {
                text = fv3.getName().getName();
            } else if (fv3.isString()) {
                text = fv3.getString();
            }
            if (text == null) {
                return null;
            }
            Object[] options = this.field.getOptArray();
            Object[] optExports = this.field.getOptExport();
            if (options == null || optExports == null || optExports[0] == null) {
                return text;
            }
            int index = 0;
            int length = optExports.length;
            while (i2 < length) {
                Object obj = optExports[i2];
                if (obj != null && ((String) obj).equals(text)) {
                    break;
                }
                index++;
                i2++;
            }
            if (index < optExports.length) {
                return (String) options[index];
            }
            return null;
        }
        Object[] options2 = this.field.getOptArray();
        if (options2 == null) {
            return null;
        }
        String items = new String();
        int length2 = options2.length;
        int i3 = 0;
        while (i2 < length2) {
            Object obj2 = options2[i2];
            if (obj2 instanceof String) {
                i = i3 + 1;
                if (i3 > 0) {
                    items = String.valueOf(items) + IOUtils.LINE_SEPARATOR_UNIX;
                }
                items = String.valueOf(items) + ((String) obj2);
            } else {
                i = i3;
            }
            i2++;
            i3 = i;
        }
        return items;
    }

    public ParseObject.ParseName getAppearanceText() {
        return this.onState;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public int getNumAppearanceRefs() {
        PdfField.FieldValue fv;
        return ((this.field.getType() == 2 || this.field.getType() == 3) && this.appear == null && (fv = this.field.getValue()) != null && (fv.isString() || fv.isDirty())) ? 1 : 0;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void setAppearanceRefs(PDFRef[] refs) {
        if (refs != null && refs.length != 0) {
            this.appearanceRefs = refs;
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PDFRef[] getAppearanceRefs() {
        return this.appearanceRefs;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeSubObject(int index) throws Exception {
        XYRect r;
        PDFRef ref = this.appearanceRefs[0];
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeBytes(String.format("%d %d obj\n", Integer.valueOf(ref.getNum()), Short.valueOf(ref.getGen())));
        dos.writeBytes("<<");
        dos.writeBytes("/Type/XObject");
        dos.writeBytes("/Subtype/Form");
        dos.writeBytes("/FormType 1");
        dos.writeBytes("/Matrix");
        if (this.rotate == 90) {
            dos.writeBytes("[0.0 1.0 -1.0 0.0 ");
            dos.writeBytes(intToFloatString(this.userRect.width, 4, 100));
            dos.writeBytes(" 0.0]");
        } else if (this.rotate == 270 || this.rotate == -90) {
            dos.writeBytes("[0.0 -1.0 1.0 0.0 0.0 ");
            dos.writeBytes(intToFloatString(this.userRect.height, 4, 100));
            dos.writeBytes("]");
        } else {
            dos.writeBytes("[1.0 0.0 0.0 1.0 0.0 0.0]");
        }
        dos.writeBytes("/Resources ");
        ParseObject.ParseDictionary apDictRsrcs = new ParseObject.ParseDictionary(null);
        String fontName = "Helv";
        DefaultAppearance da = this.field.getDefaultAppearance();
        if (da != null) {
            fontName = da.getFontName();
        }
        ParseObject.ParseIndirect fontRsrcs = findFormFontResource(fontName);
        if (fontRsrcs != null) {
            ParseObject.ParseDictionary fontDict = new ParseObject.ParseDictionary(null);
            fontDict.setValue(Account.DIR_ROOT + fontName, fontRsrcs);
            apDictRsrcs.setValue("/Font", fontDict);
        }
        ParseObject.ParseArray procSet = (ParseObject.ParseArray) apDictRsrcs.getValue("/ProcSet");
        if (procSet == null) {
            ParseObject[] objArray = {new ParseObject.ParseName("/PDF"), new ParseObject.ParseName("/Text")};
            apDictRsrcs.setValue("/ProcSet", new ParseObject.ParseArray(objArray));
        } else if (!nameArrayContains(procSet, "Text")) {
            procSet.addChild(null, new ParseObject.ParseName("/Text"));
        }
        apDictRsrcs.writePdf(dos, null);
        if (this.rotate == 90 || this.rotate == 270 || this.rotate == -90) {
            r = new XYRect(0, 0, this.userRect.height, this.userRect.width);
        } else {
            r = new XYRect(0, 0, this.userRect.width, this.userRect.height);
        }
        writeRect(dos, "/BBox", r);
        dos.writeBytes("/Filter/FlateDecode");
        ByteArrayOutputStream apByteStr = new ByteArrayOutputStream();
        DataOutputStream apDataStr = new DataOutputStream(apByteStr);
        this.renderer.renderAppearanceStream(apDataStr);
        apDataStr.flush();
        apDataStr.close();
        byte[] apStr = apByteStr.toByteArray();
        if (apStr == null) {
            apStr = new byte[0];
        }
        byte[] stream = PdfUtils.deflate(apStr);
        if (this.xref.isEncrypted()) {
            stream = this.xref.encryptData(stream, ref.getNum(), ref.getGen());
        }
        dos.writeBytes("/Length ");
        dos.writeBytes(Integer.toString(stream.length));
        dos.writeBytes(">>\n");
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

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public PDFRef[] getModifiedRefs() {
        PdfField.FieldValue fv;
        PDFRef[] result = null;
        if ((this.field.getType() == 2 || this.field.getType() == 3) && this.appear != null && (fv = this.field.getValue()) != null && (fv.isString() || fv.isDirty())) {
            result = new PDFRef[1];
            Object pdfObj = this.appear.getNormal().getXpdfObj();
            if (pdfObj instanceof PDFDict) {
                PDFDict dict = (PDFDict) pdfObj;
                if (dict.size() > 0) {
                    result[0] = (PDFRef) dict.values().iterator().next();
                }
            } else if (pdfObj instanceof PDFRef) {
                result[0] = (PDFRef) pdfObj;
            }
        }
        return result;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public byte[] writeModifiedObject(int i) throws Exception {
        if (i != 0) {
            return super.writeModifiedObject(i);
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        replaceStreamAppearanceObject(dos);
        dos.flush();
        return baos.toByteArray();
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public void createRenderObjs() {
        if (isSupported()) {
            if ((this.borderWidth != 0.0f && this.color.isValid()) || this.fillColor.isValid() || this.field.getValue() != null) {
                super.createRenderObjs();
            }
        }
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    public Vector<RenderObj> createRenderObjs(XYRect devR, int rectIndex, boolean readMode) {
        return this.renderer.renderToObjects(devR, rectIndex, readMode);
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected XYRect parseRect(PDFDict dict, String keyword) throws Exception {
        XYRect r = super.parseRect(dict, keyword);
        return makeScalarRect(r);
    }

    protected void parseWidgetEntries(PDFDict dictA) {
        Object obj = dictA.lookup("/AP");
        if (obj instanceof PDFDict) {
            this.appear = new Appearance((PDFDict) obj);
            if (this.appear.getNormal() == null) {
                this.appear = null;
            }
        }
        Object obj2 = dictA.lookup("/MK");
        if (obj2 instanceof PDFDict) {
            PDFDict subDict = (PDFDict) obj2;
            this.color = parseColor(subDict, "/BC");
            this.fillColor = parseColor(subDict, "/BG");
            Object obj3 = subDict.lookup("/CA");
            if (obj3 instanceof PDFString) {
                this.caption = ((PDFString) obj3).getString();
            }
            Object obj4 = subDict.lookup("/R");
            if (obj4 instanceof Integer) {
                this.rotate = ((Integer) obj4).intValue();
            }
        }
        if (this.color == null) {
            this.color = new PdfColor(0);
        }
        if (this.fillColor == null) {
            this.fillColor = new PdfColor(0);
        }
        Object obj5 = dictA.lookup("/DA");
        if (obj5 instanceof PDFString) {
            String defTextAppearance = ((PDFString) obj5).getString();
            this.defaultAppearance = new DefaultAppearance();
            this.defaultAppearance.parse(defTextAppearance);
        }
        Object obj6 = dictA.lookup("/AS");
        if (obj6 instanceof String) {
            this.appearState = new ParseObject.ParseName(obj6);
        }
        Object obj7 = dictA.lookup("/AA");
        if (obj7 instanceof PDFDict) {
            this.aaDict = (ParseObject.ParseDictionary) ParseObject.createObject(obj7);
            String jsFunc = PdfField.parseFormatAction((PDFDict) obj7);
            if (jsFunc != null && jsFunc.length() > 0) {
                this.formatType = PdfField.parseFormatType(jsFunc);
            }
            String jsFunc2 = PdfField.parseCalculateAction((PDFDict) obj7);
            if (jsFunc2 != null && jsFunc2.length() > 0) {
                this.calcAction = PdfField.parseCalculation(jsFunc2);
            }
        }
        Object obj8 = dictA.lookupNF("/Parent");
        if (obj8 instanceof PDFRef) {
            this.widgetParent = new ParseObject.ParseIndirect((PDFRef) obj8);
        }
        parseAppearanceOnState(dictA);
    }

    private void replaceStreamAppearanceObject(DataOutputStream dos) throws Exception {
        ParseObject.ParseDictionary apDictRsrcs;
        PDFRef normalRef = null;
        Object pdfObj = this.appear.getNormal().getXpdfObj();
        if (pdfObj instanceof PDFDict) {
            normalRef = (PDFRef) ((PDFDict) pdfObj).values().iterator().next();
        } else if (pdfObj instanceof PDFRef) {
            normalRef = (PDFRef) pdfObj;
        }
        Object obj = this.appear.getAppearanceDictionary().getXRef().fetch(normalRef);
        ParseObject.ParseStream apStream = (ParseObject.ParseStream) ParseObject.createObject(obj);
        ByteArrayOutputStream apByteStr = new ByteArrayOutputStream();
        DataOutputStream apDataStr = new DataOutputStream(apByteStr);
        WidgetRenderer.RenderAppearanceResult appearResult = this.renderer.renderAppearanceStream(apDataStr);
        apDataStr.flush();
        apDataStr.close();
        byte[] apStr = apByteStr.toByteArray();
        if (apStr == null) {
            apStr = new byte[0];
        }
        byte[] streamData = PdfUtils.deflate(apStr);
        apStream.setData(streamData);
        ParseObject.ParseDictionary apDict = apStream.getDictionary();
        apDict.setValue("/Filter", new ParseObject.ParseName("/FlateDecode"));
        apDict.setValue("/Length", new ParseObject.ParseInteger(streamData.length));
        ParseObject pobj = apDict.getValue("/Resources");
        if (pobj instanceof ParseObject.ParseDictionary) {
            apDictRsrcs = (ParseObject.ParseDictionary) pobj;
        } else {
            Object obj2 = this.appear.getAppearanceDictionary().getXRef().fetch((PDFRef) pobj.getXpdfObj());
            apDictRsrcs = new ParseObject.ParseDictionary(obj2);
        }
        if (apDictRsrcs == null) {
            apDictRsrcs = new ParseObject.ParseDictionary(null);
        }
        ParseObject.ParseIndirect fontRsrcs = findFormFontResource(appearResult.fontName);
        if (fontRsrcs != null) {
            ParseObject.ParseDictionary fontDict = new ParseObject.ParseDictionary(null);
            fontDict.setValue(Account.DIR_ROOT + appearResult.fontName, fontRsrcs);
            apDictRsrcs.setValue("/Font", fontDict);
        }
        ParseObject.ParseArray procSet = (ParseObject.ParseArray) apDictRsrcs.getValue("/ProcSet");
        if (procSet == null) {
            ParseObject[] objArray = {new ParseObject.ParseName("/PDF"), new ParseObject.ParseName("/Text")};
            apDictRsrcs.setValue("/ProcSet", new ParseObject.ParseArray(objArray));
        } else if (!nameArrayContains(procSet, "Text")) {
            procSet.addChild(null, new ParseObject.ParseName("/Text"));
        }
        EncryptionContext ec = new EncryptionContext(this.ectx.getXRef(), normalRef.getNum(), normalRef.getGen());
        new ParseObject.ParseIndirect(normalRef).writePdfDefine(dos, ec, apStream);
    }

    private boolean nameArrayContains(ParseObject.ParseArray array, String name) {
        if (array == null || array.size() <= 0 || name == null || name.length() <= 0) {
            return false;
        }
        for (ParseObject pobj : array) {
            if (((ParseObject.ParseName) pobj).getString().equals(name)) {
                return true;
            }
        }
        return false;
    }

    protected ParseObject.ParseIndirect findFormFontResource(String fontName) {
        ParseObject.ParseDictionary formResources = this.field.getFormResources();
        if (formResources == null) {
            return null;
        }
        ParseObject.ParseDictionary fontResources = null;
        ParseObject obj = formResources.getValue("/Font");
        if (obj != null) {
            if (obj instanceof ParseObject.ParseIndirect) {
                PDFRef ref = (PDFRef) obj.getXpdfObj();
                PDFDict dictObj = (PDFDict) formResources.getXpdfObj();
                Object obj2 = dictObj.getXRef().fetch(ref);
                if (obj2 != null && (obj2 instanceof PDFDict)) {
                    fontResources = new ParseObject.ParseDictionary(obj2);
                }
            } else if (obj instanceof ParseObject.ParseDictionary) {
                fontResources = (ParseObject.ParseDictionary) obj;
            }
        }
        if (fontResources == null) {
            return null;
        }
        ParseObject.ParseIndirect result = (ParseObject.ParseIndirect) fontResources.getValue(Account.DIR_ROOT + fontName);
        return result;
    }

    @Override // com.cerience.reader.cpdf.PdfAnnot
    protected void writeDictEntries(DataOutputStream dos) throws Exception {
        super.writeDictEntries(dos);
        writeBorderEntries(dos);
        if (this.appearanceWriter != null) {
            this.appearanceWriter.writeAnnotAppearance(dos);
        }
        dos.writeBytes("/MK <<");
        writeMKEntries(dos);
        dos.writeBytes(">> ");
        if (this.field != null && this.field.isMerged()) {
            this.field.writeFieldDictionary(dos);
        } else if (this.defaultAppearance != null) {
            dos.writeBytes("/DA");
            this.ectx.writePdfString(createTextAppearance(), dos);
        }
        if (this.formatType != -1 && this.aaDict != null) {
            dos.writeBytes("/AA");
            this.aaDict.writePdf(dos, this.ectx);
        }
        if (this.widgetParent != null && !this.field.isMerged()) {
            dos.writeBytes("/Parent ");
            this.widgetParent.writePdf(dos, null);
        }
    }

    private void writeBorderEntries(DataOutputStream dos) throws Exception {
        if (this.borderWidth != 1.0f || this.borderStyle != 1) {
            dos.writeBytes("/BS<<");
            if (this.borderWidth != 1.0f) {
                dos.writeBytes("/W ");
                dos.writeBytes(fltToNumberString(this.borderWidth, 3));
            }
            if (this.borderStyle != 1) {
                dos.writeBytes("/S");
                dos.writeBytes(getBorderStyleName());
            }
            dos.writeBytes(">>");
        }
    }

    private String getBorderStyleName() {
        if (this.borderStyle == 3) {
            return "/B";
        }
        if (this.borderStyle == 4) {
            return "/I";
        }
        if (this.borderStyle == 5) {
            return "/U";
        }
        if (this.borderStyle == 2) {
            return "/D";
        }
        return "/S";
    }

    private String createTextAppearance() {
        StringBuffer sb = new StringBuffer();
        sb.append(PdfUtils.formatColorOp(getTextColor(), false));
        int leading = getLeading();
        if (leading != 0) {
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(leading / 100.0f);
            sb.append(" TL");
        }
        sb.append(" /");
        sb.append(this.renderer.getFontRsrcName());
        sb.append(RenderObj.RO_LINECAPSQUARE);
        sb.append(fltToNumberString(getFontSize(), 2));
        sb.append(" Tf");
        return sb.toString();
    }

    private String createAppearanceStream() {
        return StringUtils.EMPTY;
    }

    private void writeMKEntries(DataOutputStream dos) throws IOException {
        if (this.color.isValid()) {
            dos.writeBytes(String.format("/BC %s", this.color.toPDFString()));
        }
        if (this.fillColor.isValid()) {
            dos.writeBytes(String.format("/BG %s ", this.fillColor.toPDFString()));
        }
        if (this.caption != null && this.caption.length() > 0) {
            dos.writeBytes("/CA");
            this.ectx.writePdfString(this.caption, dos);
        }
        if (this.rotate != 0) {
            dos.writeBytes(String.format("/R %d ", Integer.valueOf(this.rotate)));
        }
    }

    protected void parseAppearanceOnState(PDFDict dict) {
        if (this.appear != null) {
            ParseObject apObj = this.appear.getNormal();
            if (apObj instanceof ParseObject.ParseDictionary) {
                for (String key : ((ParseObject.ParseDictionary) apObj).keys()) {
                    if (!key.equals("Off")) {
                        this.onState = new ParseObject.ParseName(key);
                        return;
                    }
                }
                return;
            }
            PDFDict appearDict = null;
            Object obj = dict.lookup("/AP");
            if (obj instanceof PDFDict) {
                Object obj2 = ((PDFDict) obj).lookup("/N");
                if (obj2 instanceof PDFDict) {
                    appearDict = (PDFDict) obj2;
                } else if (obj2 instanceof PDFRef) {
                    appearDict = (PDFDict) this.xref.fetch((PDFRef) obj2);
                }
                if (appearDict != null) {
                    for (String key2 : appearDict.keySet()) {
                        if (!key2.equals("/Off")) {
                            this.onState = new ParseObject.ParseName(key2);
                            return;
                        }
                    }
                }
            }
        }
    }

    private class AnnotAppearanceWriter {
        PdfWidgetAnnot widget;

        AnnotAppearanceWriter(PdfWidgetAnnot w) {
            this.widget = w;
        }

        void writeAnnotAppearance(DataOutputStream dos) throws Exception {
            if (this.widget.appear != null) {
                dos.writeBytes("/AP");
                this.widget.appear.writePdf(dos, this.widget.getEctx());
            }
            PdfField.FieldValue fv = this.widget.field.getValue();
            if (fv != null && fv.isName()) {
                dos.writeBytes("/AS ");
                ParseObject.ParseName nameValue = fv.getName();
                if (nameValue.equals(this.widget.getAppearanceText())) {
                    nameValue.writePdf(dos, null);
                    return;
                } else {
                    new ParseObject.ParseName("/Off").writePdf(dos, null);
                    return;
                }
            }
            if (this.widget.appearState != null) {
                dos.writeBytes("/AS ");
                this.widget.appearState.writePdf(dos, null);
            }
        }
    }

    private class TextAppearanceWriter extends AnnotAppearanceWriter {
        TextAppearanceWriter(PdfWidgetAnnot w) {
            super(w);
        }

        @Override // com.cerience.reader.cpdf.PdfWidgetAnnot.AnnotAppearanceWriter
        void writeAnnotAppearance(DataOutputStream dos) throws Exception {
            if (this.widget.appear != null) {
                dos.writeBytes("/AP");
                this.widget.appear.writePdf(dos, this.widget.getEctx());
                return;
            }
            PdfField.FieldValue fv = PdfWidgetAnnot.this.field.getValue();
            if (fv != null) {
                if ((fv.isString() || fv.isDirty()) && this.widget.appear == null) {
                    dos.writeBytes("/AP");
                    Appearance vtAppear = new VartextAppearance(PdfWidgetAnnot.this.appearanceRefs[0]);
                    vtAppear.writePdf(dos, this.widget.getEctx());
                }
            }
        }

        private class VartextAppearance extends Appearance {
            VartextAppearance(PDFRef apRef) {
                super(null);
                this.normal = new ParseObject.ParseIndirect(apRef);
            }
        }
    }
}
