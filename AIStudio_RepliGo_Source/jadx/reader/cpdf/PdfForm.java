package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.AnnotObjWriter;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class PdfForm {
    private PDFDict acroForm;
    private ParseObject.ParseDictionary acroFormDict;
    private PDFRef acroFormRef;
    private EncryptionContext ectx;
    private PDFRef freshDatasetsRef;
    private boolean matchedHierarchy;
    private PdfField rootField;
    private Map<String, RegisteredWidget> widgetLookup;
    private XfaForm xfaForm;
    private PDFRef xfaRef;

    class RegisteredWidget {
        private boolean connected;
        private PdfWidgetAnnot widget;

        RegisteredWidget(PdfWidgetAnnot annot) {
            this.widget = annot;
        }

        boolean isConnected() {
            return this.connected;
        }

        void setConnected(boolean flag) {
            this.connected = flag;
        }

        PdfWidgetAnnot widget() {
            return this.widget;
        }
    }

    public static PdfForm createInstance(PDFDict acroFormA) {
        if (acroFormA == null) {
            return null;
        }
        Object obj = acroFormA.lookup("/Fields");
        if (!(obj instanceof PDFArray) || ((PDFArray) obj).getLength() <= 0) {
            return null;
        }
        PdfForm form = new PdfForm(acroFormA);
        form.rootField = new PdfField(null, 0, null);
        form.rootField.parseFormDictionary(acroFormA);
        if (form.rootField != null && form.xfaForm != null) {
            form.checkFieldHierarchy();
        }
        return form;
    }

    public PdfForm(PDFDict acroFormA) {
        this.acroForm = acroFormA;
        this.acroFormRef = (PDFRef) acroFormA.lookupNF("AcroFormRef");
        if (this.acroFormRef != null) {
            acroFormA.remove("AcroFormRef");
            this.ectx = new EncryptionContext(this.acroForm.getXRef(), this.acroFormRef.getNum(), this.acroFormRef.getGen());
        }
        this.acroFormDict = (ParseObject.ParseDictionary) ParseObject.createObject(acroFormA);
        Object obj = acroFormA.lookupNF("/XFA");
        if (obj instanceof PDFRef) {
            this.xfaRef = (PDFRef) obj;
        }
        Object obj2 = acroFormA.lookup("/XFA");
        if ((obj2 instanceof PDFArray) || (obj2 instanceof PDFStream)) {
            this.xfaForm = new XfaForm(this, obj2);
        }
    }

    public Iterable<PdfField> depthIterator(final PdfField.DepthFirstIterator.FieldFilter filter) {
        PdfField.DepthFirstIterator.FieldFilter rootFilter = new PdfField.DepthFirstIterator.FieldFilter() { // from class: com.cerience.reader.cpdf.PdfForm.1
            @Override // com.cerience.reader.cpdf.PdfField.DepthFirstIterator.FieldFilter
            public boolean accept(PdfField field) {
                return field != PdfForm.this.rootField && (filter == null || filter.accept(field));
            }
        };
        return new PdfField.DepthFirstIterator(this.rootField, rootFilter);
    }

    public Iterable<PdfField> requiredUnfilledFields() {
        PdfField.DepthFirstIterator.FieldFilter rootFilter = new PdfField.DepthFirstIterator.FieldFilter() { // from class: com.cerience.reader.cpdf.PdfForm.2
            @Override // com.cerience.reader.cpdf.PdfField.DepthFirstIterator.FieldFilter
            public boolean accept(PdfField field) {
                return field != PdfForm.this.rootField;
            }
        };
        return new PdfField.RequiredUnfilledIterator(this.rootField, rootFilter);
    }

    public void registerWidget(PDFRef ref, PdfWidgetAnnot annot) {
        if (this.widgetLookup == null) {
            this.widgetLookup = new HashMap();
        }
        this.widgetLookup.put(ref.toString(), new RegisteredWidget(annot));
    }

    public void finishPageRegistration() {
        for (PdfField.FieldOrWidget formRootField : this.rootField.kids()) {
            formRootField.getField().connectPageWidgets(this);
        }
    }

    RegisteredWidget lookupWidget(PDFRef ref) {
        if (this.widgetLookup == null) {
            return null;
        }
        RegisteredWidget rw = this.widgetLookup.get(ref.toString());
        if (rw == null || rw.isConnected()) {
            rw = null;
        }
        return rw;
    }

    public PDFRef getXfaObjRef(AnnotObjWriter.AllocRefCallback allocCallback) {
        this.freshDatasetsRef = null;
        if (this.xfaForm == null) {
            return null;
        }
        PDFRef result = this.xfaForm.getPacketRef("datasets");
        if (result == null) {
            PDFRef result2 = allocCallback.allocRef();
            this.freshDatasetsRef = result2;
            return result2;
        }
        return result;
    }

    public byte[] writeXfaObj(PDFRef ref, List<PdfField> dirtyFields) throws Exception {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            if (this.xfaForm != null) {
                this.xfaForm.write(dos, depthIterator(null), dirtyFields, ref);
            }
            byte[] result = baos.toByteArray();
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isIndirect() {
        return this.acroFormRef != null;
    }

    public boolean hasXfa() {
        return this.xfaForm != null;
    }

    public boolean omitXfa() {
        return (this.rootField == null || !hasXfa() || this.matchedHierarchy) ? false : true;
    }

    public boolean isXfaIndirect() {
        return this.xfaRef != null;
    }

    public boolean needsRewrite() {
        return hasXfa() && !isXfaIndirect() && isIndirect() && (this.xfaForm.getRenameHeaderFooter() || omitXfa());
    }

    public PDFDict getAcroFormDict() {
        return this.acroForm;
    }

    public PDFRef getRef() {
        return this.acroFormRef;
    }

    public byte[] writeFormDictionary() throws IOException {
        ByteArrayOutputStream formStream = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(formStream);
        if (omitXfa()) {
            this.acroFormDict.removeValue("/XFA");
        } else {
            updateXfaDictionary();
        }
        new ParseObject.ParseIndirect(this.acroFormRef).writePdfDefine(dos, this.ectx, this.acroFormDict);
        dos.flush();
        return formStream.toByteArray();
    }

    public byte[] writeDocCatalog(PDFRef ref) throws IOException {
        ByteArrayOutputStream formStream = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(formStream);
        PDFDict rootDict = (PDFDict) this.acroForm.getXRef().fetch(ref);
        ParseObject.ParseDictionary catalog = (ParseObject.ParseDictionary) ParseObject.createObject(rootDict);
        if (omitXfa()) {
            this.acroFormDict.removeValue("/XFA");
        } else {
            updateXfaDictionary();
        }
        catalog.setValue("/AcroForm", this.acroFormDict);
        EncryptionContext ec = new EncryptionContext(this.acroForm.getXRef(), ref.getNum(), ref.getGen());
        new ParseObject.ParseIndirect(ref).writePdfDefine(dos, ec, catalog);
        dos.flush();
        return formStream.toByteArray();
    }

    private void updateXfaDictionary() {
        int index = 0;
        int formPacketIndex = -1;
        ParseObject.ParseArray xfaArray = (ParseObject.ParseArray) this.acroFormDict.getValue("/XFA");
        for (ParseObject xfaEntry : xfaArray) {
            if (xfaEntry instanceof ParseObject.ParseString) {
                ParseObject.ParseString xfaStr = (ParseObject.ParseString) xfaEntry;
                if (xfaStr.equals("preamble")) {
                    xfaStr.setString("xdp:xdp");
                } else if (xfaStr.equals("postamble")) {
                    xfaStr.setString("</xdp:xdp>");
                } else if (xfaStr.equals("form")) {
                    formPacketIndex = index;
                } else if (xfaStr.equals("datasets") && this.freshDatasetsRef != null) {
                    ParseObject.ParseIndirect datasetsRef = (ParseObject.ParseIndirect) xfaArray.get(index + 1);
                    datasetsRef.set(this.freshDatasetsRef.getNum(), this.freshDatasetsRef.getGen());
                }
            }
            index++;
        }
        if (formPacketIndex != -1) {
            xfaArray.remove(formPacketIndex);
            xfaArray.remove(formPacketIndex);
        }
    }

    private void checkFieldHierarchy() {
        this.matchedHierarchy = false;
        List<String> fieldNames = new ArrayList<>();
        for (PdfField field : new PdfField.DepthFirstIterator(this.rootField, null)) {
            if (field.getType() != 0 && !field.isPushButton()) {
                fieldNames.add(field.fullyQualifiedName());
            }
        }
        fieldNames.remove(0);
        Set<String> xfaNames = new HashSet<>();
        Set<String> xfaUniqueNames = new HashSet<>();
        this.xfaForm.makeXfaNames(xfaNames, xfaUniqueNames);
        for (String acroName : fieldNames) {
            if (!xfaNames.contains(acroName) && !xfaUniqueNames.contains(extractBasename(acroName))) {
                return;
            }
        }
        this.matchedHierarchy = true;
    }

    private static String extractBasename(String name) {
        String lastName;
        String[] parts = name.split("\\.");
        if (parts.length > 1) {
            lastName = parts[parts.length - 1];
        } else {
            lastName = name;
        }
        Pattern p = Pattern.compile("(.+)\\[[0-9]+\\]$");
        Matcher m = p.matcher(lastName);
        if (m.matches()) {
            String result = m.group(1);
            return result;
        }
        String result2 = lastName;
        return result2;
    }
}
