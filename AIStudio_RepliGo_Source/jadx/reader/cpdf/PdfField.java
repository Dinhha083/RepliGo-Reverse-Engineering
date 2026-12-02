package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFDocEncoding;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.RenderObj;
import java.io.ByteArrayOutputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* JADX INFO: loaded from: classes.dex */
public class PdfField {
    public static final int FLAG_COMB = 16777216;
    public static final int FLAG_COMBO = 131072;
    public static final int FLAG_COMMITONSELCHANGE = 8388608;
    public static final int FLAG_DONOTSCROLL = 8388608;
    public static final int FLAG_DONOTSPELLCHECK = 4194304;
    public static final int FLAG_EDIT = 262144;
    public static final int FLAG_FILESELECT = 1048576;
    public static final int FLAG_MULTILINE = 4096;
    public static final int FLAG_MULTISELECT = 2097152;
    public static final int FLAG_NOEXPORT = 4;
    public static final int FLAG_PASSWORD = 8192;
    public static final int FLAG_PUSHBUTTON = 65536;
    public static final int FLAG_RADIOBUTTON = 32768;
    public static final int FLAG_RADIOSINUNISON = 33554432;
    public static final int FLAG_READONLY = 1;
    public static final int FLAG_REQUIRED = 2;
    public static final int FLAG_RICHTEXT = 4194304;
    public static final int FLAG_SORT = 1048576;
    public static final int FLAG_UNINITIALIZED = 0;
    public static final int FORMAT_DATE = 3;
    public static final int FORMAT_DEFAULT = 0;
    public static final int FORMAT_NONE = -1;
    public static final int FORMAT_NUMBER = 1;
    public static final int FORMAT_PERCENT = 2;
    public static final int FORMAT_PHONE = 7;
    public static final int FORMAT_SSN = 8;
    public static final int FORMAT_TIME = 4;
    public static final int FORMAT_ZIP = 5;
    public static final int FORMAT_ZIP4 = 6;
    public static final int TYPE_BUTTON = 1;
    public static final int TYPE_CHOICE = 3;
    public static final int TYPE_SIGNATURE = 4;
    public static final int TYPE_TEXT = 2;
    public static final int TYPE_UNINITIALIZED = 0;
    ParseObject.ParseDictionary aaDict;
    private String alternateName;
    private boolean calcAction;
    private ParseObject.ParseBoolean combFlag;
    private DefaultAppearance defaultAppearance;
    private FieldValue defaultValue;
    private EncryptionContext ectx;
    private PDFDict fieldDictionary;
    private int fieldType;
    private DefaultAppearance formDefaultAppearance;
    private ParseObject.ParseDictionary formResourceDictionary;
    private int formatType;
    private String mappingName;
    private Integer maxLength;
    private Object[] optArray;
    private String[] optExport;
    private PdfField parent;
    private String partialName;
    private PDFRef ref;
    private FieldValue value;
    private int quadding = -1;
    private int fieldFlags = 0;
    private Map<String, FieldOrWidget> kids = new LinkedHashMap();
    private Passthru passthru = new Passthru(this, null);

    public class FieldOrWidget {
        private PdfField field;
        private PdfWidgetAnnot widget;

        public FieldOrWidget(Object fieldOrWidget) {
            if (fieldOrWidget instanceof PdfField) {
                this.field = (PdfField) fieldOrWidget;
            } else if (fieldOrWidget instanceof PdfWidgetAnnot) {
                this.widget = (PdfWidgetAnnot) fieldOrWidget;
            }
        }

        public boolean isField() {
            return this.field != null;
        }

        public boolean isWidget() {
            return this.widget != null;
        }

        public PdfField getField() {
            return this.field;
        }

        public PdfWidgetAnnot getWidget() {
            return this.widget;
        }
    }

    public class FieldValue {
        private ParseObject.ParseName apName;
        private boolean dirty;
        private String[] strArray;
        private String strValue;

        protected FieldValue(String str) {
            if (str != null) {
                this.strValue = new String(str);
            }
            this.dirty = false;
        }

        protected FieldValue(String[] array) {
            if (array != null) {
                this.strArray = new String[array.length];
                System.arraycopy(array, 0, this.strArray, 0, array.length);
            }
            this.dirty = false;
        }

        protected FieldValue(ParseObject.ParseName name) {
            this.apName = name;
            this.dirty = false;
        }

        public boolean isDirty() {
            return this.dirty;
        }

        public void setDirty(boolean flag) {
            this.dirty = flag;
        }

        public boolean isString() {
            return this.strValue != null;
        }

        public boolean isArray() {
            return this.strArray != null;
        }

        public boolean isName() {
            return this.apName != null;
        }

        public String getString() {
            return this.strValue;
        }

        public String[] getArray() {
            return this.strArray;
        }

        public ParseObject.ParseName getName() {
            return this.apName;
        }

        public void setString(String val) {
            if (this.strValue == null || (this.strValue != null && !this.strValue.equals(val))) {
                this.dirty = true;
            }
            clearValue();
            this.strValue = val;
        }

        public void setArray(String[] val) {
            String[] prev = null;
            if (this.strArray != null) {
                prev = new String[this.strArray.length];
                System.arraycopy(prev, 0, this.strArray, 0, this.strArray.length);
            }
            clearValue();
            this.strArray = val;
            if (prev != null) {
                if (prev.length != this.strArray.length) {
                    this.dirty = true;
                    return;
                }
                for (int i = 0; i < prev.length; i++) {
                    if (prev[i] != null && !prev[i].equals(this.strArray[i])) {
                        this.dirty = true;
                        return;
                    }
                }
                return;
            }
            if (val != null) {
                this.dirty = true;
            }
        }

        public void setName(ParseObject.ParseName name) {
            ParseObject.ParseName prev = this.apName;
            clearValue();
            this.apName = name;
            if (prev == null || (prev != null && !prev.equals(this.apName))) {
                this.dirty = true;
            }
        }

        public void setName(String name) {
            setName(new ParseObject.ParseName(name));
        }

        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            if (isString()) {
                if (ec != null) {
                    ec.writePdfString(this.strValue, out);
                    return;
                } else {
                    out.writeBytes(PdfUtils.encodeText(this.strValue, null, false));
                    return;
                }
            }
            if (isName()) {
                this.apName.writePdf(out, null);
                return;
            }
            if (isArray()) {
                if (this.strArray.length > 0) {
                    String[] array = new String[this.strArray.length];
                    String[] strArr = this.strArray;
                    int length = strArr.length;
                    int i = 0;
                    int i2 = 0;
                    while (i < length) {
                        String s = strArr[i];
                        array[i2] = PdfUtils.encodeText(s, null, false);
                        i++;
                        i2++;
                    }
                    out.writeBytes(PdfUtils.Separator.wrap("[", "]", array, " "));
                    return;
                }
                out.writeBytes("[]");
            }
        }

        public void updateXfaNode(Document doc, Node node, PdfField field) {
            if (isString()) {
                node.setTextContent(getString());
                return;
            }
            if (isName()) {
                ParseObject.ParseName n = getName();
                if (field.isRadioButton() && !field.isMerged()) {
                    String strVal = n.getString();
                    int intVal = Integer.parseInt(strVal);
                    node.setTextContent(Integer.toString(intVal + 1));
                    return;
                } else if (n.equals("/Off")) {
                    node.setTextContent("0");
                    return;
                } else {
                    node.setTextContent("1");
                    return;
                }
            }
            if (isArray() && getArray().length > 0) {
                for (String str : getArray()) {
                    Element el = doc.createElement("value");
                    el.setTextContent(str);
                    node.appendChild(el);
                }
            }
        }

        public void updateXfaAttribute(Document doc, Element el, String key, PdfField field) {
            if (isString()) {
                el.setAttribute(key, getString());
                return;
            }
            if (isName()) {
                ParseObject.ParseName n = getName();
                el.setAttribute(key, n.getString());
            } else if (isArray() && getArray().length > 0) {
                el.setAttribute(key, PdfUtils.Separator.wrap(StringUtils.EMPTY, StringUtils.EMPTY, getArray(), " "));
            }
        }

        private void clearValue() {
            this.strValue = null;
            this.strArray = null;
            this.apName = null;
        }
    }

    private class Passthru {
        private PDFArray kidArray;
        private PDFRef parentRef;
        private String parsedFieldType;

        private Passthru() {
        }

        /* synthetic */ Passthru(PdfField pdfField, Passthru passthru) {
            this();
        }
    }

    public static PdfField createInstance(PDFRef refA, PDFDict fieldDict, PdfField parentA) {
        PdfField field;
        int type = 0;
        Object obj = null;
        if (fieldDict != null) {
            obj = fieldDict.lookup("/FT");
            if (obj instanceof String) {
                type = parseFieldType((String) obj);
            }
        }
        switch (type) {
            case 1:
                field = new PdfFieldBtn(refA, type, parentA);
                break;
            case 2:
            default:
                field = new PdfField(refA, type, parentA);
                break;
            case 3:
                field = new PdfFieldCh(refA, type, parentA);
                break;
        }
        field.passthru.parsedFieldType = (String) obj;
        field.parseFieldDictionary(fieldDict);
        return field;
    }

    PdfField(PDFRef refA, int type, PdfField parentA) {
        this.ref = refA;
        this.fieldType = type;
        this.parent = parentA;
    }

    public PDFRef getRef() {
        return this.ref;
    }

    public int getType() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.fieldType != 0) {
                return fieldOrAncestor.fieldType;
            }
        }
        return 0;
    }

    public int getFormatType() {
        return this.formatType;
    }

    public ParseObject.ParseDictionary getActions() {
        return this.aaDict;
    }

    public ParseObject.ParseDictionary getFormResources() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.formResourceDictionary != null) {
                return fieldOrAncestor.formResourceDictionary;
            }
        }
        return null;
    }

    public DefaultAppearance getDefaultAppearance() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.defaultAppearance != null) {
                return fieldOrAncestor.defaultAppearance;
            }
        }
        return this.formDefaultAppearance;
    }

    public int getQuadding() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.quadding != -1) {
                return fieldOrAncestor.quadding;
            }
        }
        return -1;
    }

    public String getPartialName() {
        return this.partialName;
    }

    public String getAlternateName() {
        return this.alternateName;
    }

    public String getMappingName() {
        return this.mappingName;
    }

    public int getFlags() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.fieldFlags != 0) {
                return fieldOrAncestor.fieldFlags;
            }
        }
        return 0;
    }

    public int getMaxLength() {
        if (this.maxLength == null) {
            return 0;
        }
        return this.maxLength.intValue();
    }

    public FieldValue getValue() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.value != null) {
                return fieldOrAncestor.value;
            }
        }
        return getDefaultValue();
    }

    public void updateXfaNode(Document doc, Node node) {
        if (this.value != null) {
            this.value.updateXfaNode(doc, node, this);
        }
    }

    public void updateXfaAttribute(Document doc, Element el, String key) {
        if (this.value != null) {
            this.value.updateXfaAttribute(doc, el, key, this);
        }
    }

    public void setStringValue(String str) {
        boolean dirty = false;
        FieldValue prev = getValue();
        if (prev != null && str != null && !prev.equals(str)) {
            dirty = true;
        }
        if (str == null) {
            this.value = null;
        } else if (this.value == null) {
            this.value = new FieldValue(str);
        } else {
            this.value.setString(str);
        }
        if (dirty) {
            this.value.setDirty(true);
        }
    }

    public void setNameValue(ParseObject.ParseName name) {
        boolean dirty = false;
        FieldValue prev = getValue();
        if ((name == null && prev != null) || (name != null && prev == null)) {
            dirty = true;
        } else if (prev != null && (!prev.isName() || !prev.equals(name))) {
            dirty = true;
        }
        if (name == null) {
            this.value = null;
        } else if (this.value == null) {
            this.value = new FieldValue(name);
        } else {
            this.value.setName(name);
        }
        if (dirty && this.value != null) {
            this.value.setDirty(true);
        }
    }

    public void setNameValue(String nameStr) {
        setNameValue(new ParseObject.ParseName(nameStr));
    }

    public void setArrayValue(String[] array) {
        boolean dirty = false;
        FieldValue prev = getValue();
        if ((array == null && prev != null) || ((array != null && prev == null) || !prev.isArray() || (prev != null && !Arrays.deepEquals(array, prev.getArray())))) {
            dirty = true;
        }
        if (this.value == null) {
            this.value = new FieldValue(array);
        } else {
            this.value.setArray(array);
        }
        if (dirty) {
            this.value.setDirty(true);
        }
    }

    public FieldValue getDefaultValue() {
        for (PdfField fieldOrAncestor : ancestors()) {
            if (fieldOrAncestor.defaultValue != null) {
                return fieldOrAncestor.defaultValue;
            }
        }
        return null;
    }

    public Object[] getOptArray() {
        return this.optArray;
    }

    public String[] getOptExport() {
        return this.optExport;
    }

    public PdfField getParent() {
        return this.parent;
    }

    public Iterable<FieldOrWidget> kids() {
        return this.kids.values();
    }

    public String fullyQualifiedName() {
        String result = null;
        for (PdfField fieldOrAncestor : ancestors()) {
            String fieldName = fieldOrAncestor.getPartialName();
            if (fieldName != null && fieldName.length() > 0) {
                Pattern p = Pattern.compile("(.+)\\[[0-9]+\\]$");
                Matcher m = p.matcher(fieldName);
                if (m.matches()) {
                    fieldName = m.group(1);
                }
                if (result == null) {
                    if (!fieldName.equals("#subform")) {
                        result = fieldName;
                    }
                } else if (!fieldName.equals("#subform")) {
                    result = String.valueOf(fieldName) + "." + result;
                }
            }
        }
        return result;
    }

    public boolean flagIsSet(int mask) {
        return (getFlags() & mask) != 0;
    }

    public boolean flagIsClear(int mask) {
        return (getFlags() & mask) == 0;
    }

    public boolean hasHighlight() {
        return (getType() == 1 && flagIsSet(65536)) ? false : true;
    }

    public boolean hasDropDown() {
        return false;
    }

    public boolean isDirty() {
        return this.value != null && this.value.isDirty();
    }

    public boolean isMerged() {
        FieldOrWidget fow;
        if (this.kids.size() != 1 || (fow = kids().iterator().next()) == null || !fow.isWidget() || !fow.getWidget().getRef().equals((Object) this.ref)) {
            return false;
        }
        return true;
    }

    public boolean isReadOnly() {
        return flagIsSet(1);
    }

    public boolean isRequired() {
        return flagIsSet(2);
    }

    public boolean isMultiSelect() {
        return false;
    }

    public boolean isRadiosInUnison() {
        return false;
    }

    public boolean isPushButton() {
        return false;
    }

    public boolean isCheckBox() {
        return false;
    }

    public boolean isRadioButton() {
        return false;
    }

    public boolean isCombField() {
        return flagIsSet(16777216) || (this.combFlag != null && this.combFlag.isSet());
    }

    public boolean isCalculatedField() {
        return this.calcAction;
    }

    private void parseFieldDictionary(PDFDict fieldDict) {
        this.fieldDictionary = fieldDict;
        this.ectx = new EncryptionContext(this.fieldDictionary.getXRef(), this.ref.getNum(), this.ref.getGen());
        Object obj = fieldDict.lookupNF("/Parent");
        if (obj instanceof PDFRef) {
            this.passthru.parentRef = (PDFRef) obj;
        }
        Object obj2 = fieldDict.lookup("/T");
        if (obj2 instanceof PDFString) {
            this.partialName = decodeFieldName(((PDFString) obj2).getString());
        }
        Object obj3 = fieldDict.lookup("/TU");
        if (obj3 instanceof PDFString) {
            this.alternateName = ((PDFString) obj3).getString();
        }
        Object obj4 = fieldDict.lookup("/TM");
        if (obj4 instanceof PDFString) {
            this.mappingName = ((PDFString) obj4).getString();
        }
        Object obj5 = fieldDict.lookup("/V");
        if (obj5 != null) {
            this.value = parseDictionaryValue(obj5);
        }
        Object obj6 = fieldDict.lookup("/DV");
        if (obj6 != null) {
            this.defaultValue = parseDictionaryValue(obj6);
        }
        Object obj7 = fieldDict.lookup("/AA");
        if (obj7 instanceof PDFDict) {
            this.aaDict = (ParseObject.ParseDictionary) ParseObject.createObject(obj7);
            String jsFunc = parseFormatAction((PDFDict) obj7);
            if (jsFunc != null && jsFunc.length() > 0) {
                this.formatType = parseFormatType(jsFunc);
            }
            String jsFunc2 = parseCalculateAction((PDFDict) obj7);
            if (jsFunc2 != null && jsFunc2.length() > 0) {
                this.calcAction = parseCalculation(jsFunc2);
            }
        }
        Object obj8 = fieldDict.lookup("/Ff");
        if (obj8 instanceof Integer) {
            this.fieldFlags = ((Integer) obj8).intValue();
        }
        Object obj9 = fieldDict.lookup("/Opt");
        if (obj9 instanceof PDFArray) {
            this.optArray = parseOptArray((PDFArray) obj9);
            this.optExport = parseOptExport((PDFArray) obj9);
        }
        Object obj10 = fieldDict.lookup("/DA");
        if (obj10 instanceof PDFString) {
            this.defaultAppearance = new DefaultAppearance();
            this.defaultAppearance.parse(((PDFString) obj10).getString());
        }
        Object obj11 = fieldDict.lookup("/Q");
        if (obj11 instanceof Integer) {
            this.quadding = ((Integer) obj11).intValue();
        }
        Object obj12 = fieldDict.lookup("/MaxLen");
        if (obj12 instanceof Integer) {
            this.maxLength = new Integer(((Integer) obj12).intValue());
        }
        Object obj13 = fieldDict.lookup("/comb");
        if (obj13 instanceof Boolean) {
            this.combFlag = new ParseObject.ParseBoolean((Boolean) obj13);
        }
        if (this.kids != null) {
            Object obj14 = fieldDict.lookup("/Kids");
            if (obj14 instanceof PDFArray) {
                PDFArray array = (PDFArray) obj14;
                for (int i = 0; i < array.getLength(); i++) {
                    Object obj15 = array.getNF(i);
                    if (obj15 instanceof PDFRef) {
                        Object dict = array.get(i);
                        if (dict instanceof PDFDict) {
                            boolean dictIsWidget = ((PDFDict) dict).lookup("/Subtype") instanceof String;
                            boolean dictIsField = ((PDFDict) dict).lookup("/FT") instanceof String;
                            if (!dictIsWidget || (dictIsWidget && dictIsField)) {
                                PdfField child = createInstance((PDFRef) obj15, (PDFDict) dict, this);
                                this.kids.put(((PDFRef) obj15).toString(), new FieldOrWidget(child));
                            }
                        }
                    }
                }
                this.passthru.kidArray = array;
            }
        }
    }

    public static String parseFormatAction(PDFDict eventsDict) {
        Object obj = eventsDict.lookup("/F");
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        PDFDict fmtDict = (PDFDict) obj;
        PDFString jsStr = (PDFString) fmtDict.lookup("/JS");
        if (jsStr == null) {
            return null;
        }
        String result = jsStr.getString();
        return result;
    }

    public static String parseCalculateAction(PDFDict eventsDict) {
        Object obj = eventsDict.lookup("/C");
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        PDFDict fmtDict = (PDFDict) obj;
        Object obj2 = fmtDict.lookup("/JS");
        if (!(obj2 instanceof PDFString)) {
            return null;
        }
        String result = ((PDFString) obj2).getString();
        return result;
    }

    public static int parseFormatType(String jsFunc) {
        if (jsFunc.indexOf("AFNumber") != -1) {
            return 1;
        }
        if (jsFunc.indexOf("AFPercent") != -1) {
            return 2;
        }
        if (jsFunc.indexOf("AFDate") != -1) {
            return 3;
        }
        if (jsFunc.indexOf("AFTime") != -1) {
            return 4;
        }
        if (jsFunc.indexOf("AFPercent") != -1) {
            return 2;
        }
        String arg = null;
        Pattern p = Pattern.compile("AFSpecial_Format\\(([0-3])\\);");
        Matcher m = p.matcher(jsFunc);
        if (m.matches()) {
            arg = m.group(1);
        }
        if (arg == null || arg.length() <= 0) {
            return 0;
        }
        switch (arg.charAt(0)) {
            case FontObj.FONTOBJ_FILL_STROKE /* 48 */:
                return 5;
            case '1':
                return 6;
            case '2':
                return 7;
            case '3':
                return 8;
            default:
                return 0;
        }
    }

    public static boolean parseCalculation(String jsFunc) {
        Pattern p = Pattern.compile("AFSimple_Calculate\\(.*\\);");
        Matcher m = p.matcher(jsFunc);
        return m.matches();
    }

    FieldValue parseDictionaryValue(Object obj) {
        if (obj instanceof String) {
            String str = (String) obj;
            if (str.charAt(0) == '/') {
                return new FieldValue(new ParseObject.ParseName(PdfUtils.decodeText(str)));
            }
            return new FieldValue((String) obj);
        }
        if (obj instanceof PDFString) {
            String str2 = ((PDFString) obj).getString();
            if (str2.length() == 0 || str2.charAt(0) != '/') {
                return new FieldValue(PdfUtils.decodeText(str2));
            }
            return new FieldValue(new ParseObject.ParseName(PdfUtils.decodeText(str2)));
        }
        return null;
    }

    public byte[] write() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeBytes(String.format("%d %d obj\n", Integer.valueOf(this.ref.getNum()), Short.valueOf(this.ref.getGen())));
        dos.writeBytes("<<");
        writeFieldDictionary(dos);
        dos.writeBytes(">>\n");
        dos.writeBytes("endobj\n");
        dos.flush();
        return baos.toByteArray();
    }

    public void writeFieldDictionary(DataOutput out) throws Exception {
        if (this.passthru.parsedFieldType != null) {
            out.writeBytes(String.format("/FT %s ", this.passthru.parsedFieldType));
        }
        if (this.passthru.parentRef != null) {
            out.writeBytes(String.format("/Parent %s ", this.passthru.parentRef.toString()));
        }
        if (this.passthru.kidArray != null && this.kids.size() > 0) {
            out.writeBytes(String.format("/Kids %s ", this.passthru.kidArray.toString()));
        }
        if (this.defaultAppearance != null) {
            out.writeBytes("/DA ");
            this.ectx.writePdfString(this.defaultAppearance.getParsedString(), out);
        }
        if (this.quadding != -1 && this.quadding != 0) {
            out.writeBytes(String.format("/Q %d ", Integer.valueOf(this.quadding)));
        }
        if (this.partialName != null && this.partialName.length() > 0) {
            out.writeBytes("/T ");
            this.ectx.writePdfString(this.partialName, out);
        }
        if (this.alternateName != null && this.alternateName.length() > 0) {
            out.writeBytes("/TU ");
            this.ectx.writePdfString(this.alternateName, out);
        }
        if (this.mappingName != null && this.mappingName.length() > 0) {
            out.writeBytes("/TM ");
            this.ectx.writePdfString(this.mappingName, out);
        }
        if (this.fieldFlags != 0) {
            out.writeBytes(String.format("/Ff %d ", Integer.valueOf(this.fieldFlags)));
        }
        if (this.value != null) {
            out.writeBytes("/V ");
            this.value.writePdf(out, this.ectx);
        }
        if (this.defaultValue != null) {
            out.writeBytes("/DV ");
            this.defaultValue.writePdf(out, this.ectx);
        }
        if (this.formatType != 0 && this.aaDict != null) {
            out.writeBytes("/AA");
            this.aaDict.writePdf(out, null);
        }
        if (this.optArray != null && this.optArray.length > 0) {
            out.writeBytes("/Opt[");
            writeFieldOptArray(out, (String[]) this.optArray, this.optExport);
            out.writeBytes("] ");
            if (this.value != null && this.value.isArray()) {
                writeFieldOptIArray(out, (String[]) this.optArray, this.optExport);
            }
        }
        if (this.maxLength != null) {
            out.writeBytes("/MaxLen ");
            out.writeBytes(Integer.toString(this.maxLength.intValue()));
        }
        if (this.combFlag != null) {
            out.writeBytes("/comb ");
            this.combFlag.writePdf(out, this.ectx);
        }
    }

    protected void writeFieldOptArray(DataOutput out, String[] array, String[] export) throws Exception {
        int i = 0;
        while (i < array.length) {
            boolean exp = export != null && export.length > i && export[i] != null && export[i].length() > 0;
            if (exp) {
                out.writeBytes("[");
                this.ectx.writePdfString(export[i], out);
            }
            this.ectx.writePdfString(array[i], out);
            if (exp) {
                out.writeByte(93);
            }
            i++;
        }
    }

    protected void writeFieldOptIArray(DataOutput out, String[] array, String[] export) throws Exception {
        ArrayList<Integer> iNums = new ArrayList<>();
        for (String val : this.value.getArray()) {
            for (int i = 0; i < array.length; i++) {
                if (array[i].equals(val)) {
                    iNums.add(Integer.valueOf(i));
                    break;
                }
            }
        }
        if (iNums.size() > 0) {
            out.writeBytes("/I [");
            PdfUtils.Separator sep = new PdfUtils.Separator(RenderObj.RO_LINECAPSQUARE);
            for (Integer index : iNums) {
                out.writeBytes(sep + Integer.toString(index.intValue()));
            }
            out.writeBytes("]");
        }
    }

    void parseFormDictionary(PDFDict acroForm) {
        Object obj = acroForm.lookup("/Fields");
        if (obj != null && (obj instanceof PDFArray)) {
            PDFArray fields = (PDFArray) obj;
            for (int i = 0; i < fields.getLength(); i++) {
                Object obj2 = fields.getNF(i);
                if (obj2 instanceof PDFRef) {
                    Object dict = fields.get(i);
                    if (dict instanceof PDFDict) {
                        PdfField field = createInstance((PDFRef) obj2, (PDFDict) dict, this);
                        this.kids.put(((PDFRef) obj2).toString(), new FieldOrWidget(field));
                    }
                }
            }
        }
        Object obj3 = acroForm.lookup("/DA");
        if (obj3 instanceof PDFString) {
            this.formDefaultAppearance = new DefaultAppearance();
            this.formDefaultAppearance.parse(((PDFString) obj3).getString());
        }
        Object obj4 = acroForm.lookup("/DR");
        if (obj4 instanceof PDFDict) {
            this.formResourceDictionary = new ParseObject.ParseDictionary(obj4);
        }
    }

    boolean connectPageWidgets(PdfForm pdfForm) {
        Object obj2;
        PdfForm.RegisteredWidget rw;
        PdfForm.RegisteredWidget rw2 = pdfForm.lookupWidget(this.ref);
        if (rw2 != null && !rw2.isConnected()) {
            this.kids.put(this.ref.toString(), new FieldOrWidget(rw2.widget()));
            rw2.widget().setField(this);
            rw2.setConnected(true);
            return true;
        }
        boolean fieldsArray = false;
        for (FieldOrWidget kid : kids()) {
            if (kid.isField()) {
                kid.getField().connectPageWidgets(pdfForm);
                fieldsArray = true;
            }
        }
        if (!fieldsArray) {
            Object obj = this.fieldDictionary.lookup("/Kids");
            if (obj instanceof PDFArray) {
                PDFArray kidArray = (PDFArray) obj;
                for (int i = 0; i < kidArray.getLength(); i++) {
                    Object obj3 = kidArray.getNF(i);
                    if (obj3 instanceof PDFRef) {
                        Object dict = kidArray.get(i);
                        if ((dict instanceof PDFDict) && (obj2 = ((PDFDict) dict).lookup("/Subtype")) != null && (obj2 instanceof String) && ((String) obj2).equals("/Widget") && (rw = pdfForm.lookupWidget((PDFRef) obj3)) != null && !rw.isConnected()) {
                            this.kids.put(rw.widget().getRef().toString(), new FieldOrWidget(rw.widget()));
                            rw.widget().setField(this);
                            rw.setConnected(true);
                        }
                    }
                }
            }
        }
        return false;
    }

    String decodeFieldName(String s) {
        StringBuffer sBuf = new StringBuffer();
        if (s.startsWith("þÿ")) {
            for (int i = 2; i < s.length() - 1; i += 2) {
                sBuf.append((char) (((s.charAt(i) & 255) << 8) | (s.charAt(i + 1) & 255)));
            }
        } else {
            for (int i2 = 0; i2 < s.length(); i2++) {
                sBuf.append((char) PDFDocEncoding.enc[s.charAt(i2) & 255]);
            }
        }
        return sBuf.toString();
    }

    String[] parseOptArray(PDFArray optValue) {
        return optArrayToStrings(optValue);
    }

    String[] parseOptExport(PDFArray optValue) {
        if (optValue == null || optValue.getLength() == 0) {
            return null;
        }
        String[] array = new String[optValue.getLength()];
        for (int i = 0; i < optValue.getLength(); i++) {
            Object optVal = optValue.get(i);
            if (optVal instanceof PDFArray) {
                array[i] = ((PDFString) ((PDFArray) optVal).get(0)).getString();
            }
        }
        return array;
    }

    String[] optArrayToStrings(PDFArray optValue) {
        if (optValue == null || optValue.getLength() == 0) {
            return null;
        }
        String[] array = new String[optValue.getLength()];
        for (int i = 0; i < optValue.getLength(); i++) {
            array[i] = ((PDFString) optValue.get(i)).getString();
        }
        return array;
    }

    private static int parseFieldType(String s) {
        if (s.startsWith("/Btn")) {
            return 1;
        }
        if (s.startsWith("/Tx")) {
            return 2;
        }
        if (s.startsWith("/Ch")) {
            return 3;
        }
        if (s.startsWith("/Sig")) {
            return 4;
        }
        return 0;
    }

    Iterable<PdfField> ancestors() {
        return new AncestorIterator(this);
    }

    public class AncestorIterator implements Iterator<PdfField>, Iterable<PdfField> {
        private PdfField _next;

        public AncestorIterator(PdfField field) {
            this._next = field;
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this._next != null;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.util.Iterator
        public PdfField next() {
            PdfField result = this._next;
            this._next = result.getParent();
            return result;
        }

        @Override // java.util.Iterator
        public void remove() {
        }

        @Override // java.lang.Iterable
        public Iterator<PdfField> iterator() {
            return this;
        }
    }

    public static class DepthFirstIterator implements Iterator<PdfField>, Iterable<PdfField> {
        private FieldFilter _filter;
        private Iterator<PdfField> _iter;
        private List<PdfField> _list = new ArrayList();

        public interface FieldFilter {
            boolean accept(PdfField pdfField);
        }

        public DepthFirstIterator(PdfField field, FieldFilter filter) {
            this._filter = filter;
            depthFirst(field, this._list);
            this._iter = this._list.iterator();
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this._iter.hasNext();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.util.Iterator
        public PdfField next() {
            return this._iter.next();
        }

        @Override // java.util.Iterator
        public void remove() {
        }

        @Override // java.lang.Iterable
        public Iterator<PdfField> iterator() {
            return this;
        }

        private void depthFirst(PdfField field, List<PdfField> list) {
            if (this._filter == null || (this._filter != null && this._filter.accept(field))) {
                list.add(field);
            }
            for (FieldOrWidget fow : field.kids()) {
                if (fow.isField()) {
                    depthFirst(fow.getField(), list);
                }
            }
        }
    }

    public static class RequiredUnfilledIterator extends DepthFirstIterator {
        public RequiredUnfilledIterator(PdfField field, final DepthFirstIterator.FieldFilter filter) {
            super(field, new DepthFirstIterator.FieldFilter() { // from class: com.cerience.reader.cpdf.PdfField.RequiredUnfilledIterator.1
                @Override // com.cerience.reader.cpdf.PdfField.DepthFirstIterator.FieldFilter
                public boolean accept(PdfField field2) {
                    return field2.isRequired() && field2.getValue() == null && (filter == null || filter.accept(field2));
                }
            });
        }
    }
}
