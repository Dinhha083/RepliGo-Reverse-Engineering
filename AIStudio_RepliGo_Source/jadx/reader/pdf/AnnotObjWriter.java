package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.app.Account;
import com.cerience.reader.cpdf.BaseFont;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.cpdf.PdfField;
import com.cerience.reader.cpdf.PdfForm;
import com.cerience.reader.cpdf.PdfTextAnnot;
import com.cerience.reader.cpdf.PdfUtils;
import com.cerience.reader.cpdf.PdfWidgetAnnot;
import com.cerience.reader.render.RenderObj;
import com.google.common.primitives.UnsignedBytes;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;
import java.util.zip.Deflater;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class AnnotObjWriter {
    private static byte[] BOM_BE = {-2, -1};
    private static final int MAX_XREF_STREAM_SIZE = 10000;
    private PdfAnnotList annotList;
    private String appVersion;
    private PDFDoc doc;

    /* JADX INFO: renamed from: dw */
    private DataWriter f33dw;
    private CpdfRender pdfRender;
    private XRefEntryList xrefEntries;
    private int xrefStart;

    public interface AllocRefCallback {
        PDFRef allocRef();
    }

    public AnnotObjWriter(CpdfRender pdfRender, String appVersion) {
        this.pdfRender = pdfRender;
        this.appVersion = appVersion;
        this.annotList = pdfRender.getAnnotList();
        this.doc = pdfRender.doc;
    }

    public void writePDF(File file, boolean mergeRefs) throws Exception {
        byte[] xfaObj;
        PDFRef arrayRef;
        FileOutputStream fos = null;
        final XRef xref = this.doc.getXRef();
        try {
            this.f33dw = new DataWriter();
            List<PdfField> dirtyFields = new ArrayList<>();
            Vector modifiedAnnotRefs = new Vector();
            this.xrefEntries = new XRefEntryList(xref.getNextFreeRef().getNum());
            int numPages = this.doc.getNumPages();
            for (int i = 1; i <= numPages; i++) {
                if (this.annotList.hasModifiedAnnots(i)) {
                    modifiedAnnotRefs.removeAllElements();
                    int numOnPage = 0;
                    Vector<PdfAnnot> annotObjs = this.annotList.getAnnotObjs(i, false);
                    int numAnnots = annotObjs.size();
                    for (int j = 0; j < numAnnots; j++) {
                        PdfAnnot annot = annotObjs.elementAt(j);
                        if (!annot.isDeleted()) {
                            numOnPage++;
                            if (annot.isDirty()) {
                                writeAnnot(annot, modifiedAnnotRefs, xref, this.xrefEntries);
                                if (annot instanceof PdfWidgetAnnot) {
                                    dirtyFields.add(((PdfWidgetAnnot) annot).getField());
                                }
                            } else if (annot.getRef() == null) {
                                writeAnnot(annot, modifiedAnnotRefs, xref, this.xrefEntries);
                            }
                        }
                    }
                    Page page = this.doc.getCatalog().getPage(i);
                    if (numOnPage == 0) {
                        writePageObject(page, null, this.xrefEntries);
                        if (mergeRefs) {
                            page.setAnnotsRef(null);
                        }
                    } else if (requiresArrayUpdate(page, annotObjs, numOnPage)) {
                        Object obj = page.getAnnotsNF();
                        if (obj instanceof PDFRef) {
                            arrayRef = (PDFRef) obj;
                        } else {
                            arrayRef = xref.getRef(xref.getNextFreeRef().getNum() + this.xrefEntries.getNumNewObjects());
                            writePageObject(page, arrayRef, this.xrefEntries);
                            if (mergeRefs) {
                                page.setAnnotsRef(arrayRef);
                            }
                        }
                        writeAnnotsArray(arrayRef, annotObjs, this.xrefEntries);
                    }
                }
            }
            PdfForm pdfForm = this.pdfRender.getForm();
            if (pdfForm != null) {
                PdfField.DepthFirstIterator.FieldFilter filter = new PdfField.DepthFirstIterator.FieldFilter() { // from class: com.cerience.reader.pdf.AnnotObjWriter.1
                    @Override // com.cerience.reader.cpdf.PdfField.DepthFirstIterator.FieldFilter
                    public boolean accept(PdfField field) {
                        return field.isDirty() && !field.isMerged();
                    }
                };
                for (PdfField field : pdfForm.depthIterator(filter)) {
                    PDFRef ref = field.getRef();
                    this.xrefEntries.addElement(new CerXRefEntry(2, ref.getNum(), ref.getGen(), ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
                    this.f33dw.writeBytes(field.write());
                    dirtyFields.add(field);
                }
                PDFRef ref2 = pdfForm.getXfaObjRef(new AllocRefCallback() { // from class: com.cerience.reader.pdf.AnnotObjWriter.2
                    @Override // com.cerience.reader.pdf.AnnotObjWriter.AllocRefCallback
                    public PDFRef allocRef() {
                        return xref.getRef(xref.getNextFreeRef().getNum() + AnnotObjWriter.this.xrefEntries.getNumNewObjects());
                    }
                });
                if (ref2 != null && dirtyFields.size() > 0 && (xfaObj = pdfForm.writeXfaObj(ref2, dirtyFields)) != null) {
                    if (!pdfForm.omitXfa()) {
                        this.xrefEntries.addElement(new CerXRefEntry(2, ref2.getNum(), ref2.getGen(), ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
                        this.f33dw.writeBytes(xfaObj);
                    }
                    if (pdfForm.needsRewrite()) {
                        if (pdfForm.isIndirect()) {
                            PDFRef ref3 = pdfForm.getRef();
                            this.xrefEntries.addElement(new CerXRefEntry(2, ref3.getNum(), ref3.getGen(), ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
                            this.f33dw.writeBytes(pdfForm.writeFormDictionary());
                        } else if (!pdfForm.isXfaIndirect()) {
                            PDFRef ref4 = xref.getRoot();
                            this.xrefEntries.addElement(new CerXRefEntry(2, ref4.getNum(), ref4.getGen(), ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
                            this.f33dw.writeBytes(pdfForm.writeDocCatalog(ref4));
                        }
                    }
                }
            }
            PDFRef infoRef = null;
            Object obj2 = xref.getDocInfoNF();
            if (obj2 instanceof PDFRef) {
                infoRef = (PDFRef) obj2;
                writeDocInfo(infoRef, this.xrefEntries);
            }
            sortXRefEntries(this.xrefEntries);
            int fileSize = (int) this.doc.getFileSize();
            if (xref.isXRefHybird()) {
                int xrefStm = fileSize + this.f33dw.getLength();
                writeXRefStream(xref, infoRef, xrefStm, this.xrefEntries);
                this.xrefStart = this.f33dw.getLength() + fileSize;
                writeXRefTable(xref, infoRef, this.xrefEntries);
                writeEOF(this.xrefStart);
                int xrefUpdateTable = fileSize + this.f33dw.getLength();
                writeXRefHybridUpdate(xref, infoRef, xrefStm, this.xrefStart);
                this.xrefStart = xrefUpdateTable;
            } else if (xref.isXRefStream()) {
                this.xrefStart = this.f33dw.getLength() + fileSize;
                writeXRefStream(xref, infoRef, this.xrefStart, this.xrefEntries);
            } else {
                this.xrefStart = this.f33dw.getLength() + fileSize;
                writeXRefTable(xref, infoRef, this.xrefEntries);
            }
            writeEOF(this.xrefStart);
            FileOutputStream fos2 = new FileOutputStream(file);
            try {
                this.f33dw.commit(fos2);
                if (!mergeRefs) {
                    PdfTextAnnot.resetStickyNoteAppearances();
                }
                if (fos2 != null) {
                    try {
                        fos2.close();
                    } catch (Throwable th) {
                    }
                }
                if (1 == 0) {
                    file.delete();
                }
            } catch (Throwable th2) {
                th = th2;
                fos = fos2;
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (Throwable th3) {
                    }
                }
                if (0 == 0) {
                    file.delete();
                    throw th;
                }
                throw th;
            }
        } catch (Throwable th4) {
            th = th4;
        }
    }

    public void updateXRefTable() {
        XRef xref = this.doc.getXRef();
        xref.setLastXRefPos(this.xrefStart);
        int numEntries = this.xrefEntries.size();
        for (int i = 0; i < numEntries; i++) {
            CerXRefEntry entry = (CerXRefEntry) this.xrefEntries.elementAt(i);
            xref.setRefEntry(entry.num, entry.gen, entry.offset);
        }
        this.xrefEntries.clear();
        this.xrefEntries = null;
    }

    private void writeAnnot(PdfAnnot annot, Vector annotRefs, XRef xref, XRefEntryList xrefEntries) throws Exception {
        PDFRef ref = annot.getRef();
        int baseObjNum = xref.getNextFreeRef().getNum() + xrefEntries.getNumNewObjects();
        if (ref == null) {
            ref = xref.getRef(baseObjNum);
            baseObjNum++;
            annot.setRef(ref, xref);
        }
        int numSubRefs = annot.getNumAppearanceRefs();
        if (numSubRefs > 0) {
            PDFRef[] subRefs = new PDFRef[numSubRefs];
            int i = 0;
            int baseObjNum2 = baseObjNum;
            while (i < numSubRefs) {
                int newObjNum = baseObjNum2;
                subRefs[i] = xref.getRef(newObjNum);
                i++;
                baseObjNum2++;
            }
            annot.setAppearanceRefs(subRefs);
            baseObjNum = baseObjNum2;
        }
        int numFontRefs = annot.getNumFontRefs();
        if (numFontRefs > 0) {
            PDFRef[] fontRefs = new PDFRef[numFontRefs];
            int i2 = 0;
            int baseObjNum3 = baseObjNum;
            while (i2 < numFontRefs) {
                int newObjNum2 = baseObjNum3;
                fontRefs[i2] = xref.getRef(newObjNum2);
                i2++;
                baseObjNum3++;
            }
            annot.setFontRefs(fontRefs);
        }
        int fileSize = (int) this.doc.getFileSize();
        annotRefs.addElement(ref);
        xrefEntries.addElement(new CerXRefEntry(2, ref.getNum(), ref.getGen(), this.f33dw.getLength() + fileSize));
        this.f33dw.writeBytes(annot.write());
        PDFRef[] appearanceRefs = annot.getAppearanceRefs();
        if (appearanceRefs != null) {
            int numSubRefs2 = appearanceRefs.length;
            for (int i3 = 0; i3 < numSubRefs2; i3++) {
                xrefEntries.addElement(new CerXRefEntry(2, appearanceRefs[i3].getNum(), appearanceRefs[i3].getGen(), this.f33dw.getLength() + fileSize));
                this.f33dw.writeBytes(annot.writeSubObject(i3));
            }
        }
        ArrayList<BaseFont> fonts = annot.getFonts();
        if (fonts != null) {
            for (BaseFont font : fonts) {
                if (font.isDirty()) {
                    int numFontRefs2 = font.getNumRefs();
                    for (int i4 = 0; i4 < numFontRefs2; i4++) {
                        xrefEntries.addElement(new CerXRefEntry(2, font.getRef(i4).getNum(), font.getRef(i4).getGen(), this.f33dw.getLength() + fileSize));
                        this.f33dw.writeBytes(font.renderToBytes(i4));
                    }
                    font.setDirty(false);
                }
            }
        }
        PDFRef[] modRefs = annot.getModifiedRefs();
        if (modRefs != null) {
            int numSubRefs3 = modRefs.length;
            for (int i5 = 0; i5 < numSubRefs3; i5++) {
                if (xrefEntries.findElementNumbered(modRefs[i5].getNum()) == null) {
                    xrefEntries.addElement(new CerXRefEntry(2, modRefs[i5].getNum(), modRefs[i5].getGen(), this.f33dw.getLength() + fileSize));
                    this.f33dw.writeBytes(annot.writeModifiedObject(i5));
                }
            }
        }
    }

    private boolean requiresArrayUpdate(Page page, Vector annots, int numOnPage) {
        Annots fileAnnots;
        int j;
        if (!(page.getAnnotsNF() instanceof PDFRef) || (fileAnnots = page.getAnnotsList()) == null || numOnPage != fileAnnots.getNumAnnots()) {
            return true;
        }
        int size = annots.size();
        int i = 0;
        int j2 = 0;
        while (i < size) {
            PdfAnnot annot = (PdfAnnot) annots.elementAt(i);
            if (annot.isDeleted()) {
                j = j2;
            } else {
                j = j2 + 1;
                Annot fileAnnot = fileAnnots.getAnnot(j2);
                if (!annot.getRef().equals(fileAnnot.getRef())) {
                    return true;
                }
            }
            i++;
            j2 = j;
        }
        return false;
    }

    private void writeAnnotsArray(PDFRef arrayRef, Vector elementRefs, XRefEntryList xrefEntries) throws Exception {
        int numElements = elementRefs.size();
        if (numElements > 0) {
            StringBuffer sb = new StringBuffer();
            int count = 0;
            for (int i = 0; i < numElements; i++) {
                PdfAnnot annot = (PdfAnnot) elementRefs.elementAt(i);
                if (!annot.isDeleted()) {
                    PDFRef ref = annot.getRef();
                    if (count != 0) {
                        sb.append(RenderObj.RO_LINECAPSQUARE);
                    }
                    sb.append(ref.toString());
                    count++;
                }
            }
            if (count > 0) {
                int num = arrayRef.getNum();
                int gen = arrayRef.getGen();
                xrefEntries.addElement(new CerXRefEntry(2, num, gen, ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
                this.f33dw.writeInt(num);
                this.f33dw.writeChar(32);
                this.f33dw.writeInt(gen);
                this.f33dw.writeString(" obj\n[");
                this.f33dw.writeString(sb.toString());
                this.f33dw.writeString("]\n");
                this.f33dw.writeString("endobj\n");
            }
        }
    }

    private void writePageObject(Page page, PDFRef annotsArrayRef, XRefEntryList xrefEntries) throws Exception {
        PDFRef ref = page.getRef();
        int num = ref.getNum();
        int gen = ref.getGen();
        xrefEntries.addElement(new CerXRefEntry(2, num, gen, ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
        this.f33dw.writeInt(num);
        this.f33dw.writeChar(32);
        this.f33dw.writeInt(gen);
        this.f33dw.writeString(" obj\n<<");
        this.f33dw.writeString("/Type/Page");
        this.f33dw.writeString("/Parent ");
        this.f33dw.writeString(page.getParentRef().toString());
        Object obj = page.getContentsNF();
        if (obj != null) {
            if (obj instanceof PDFRef) {
                this.f33dw.writeString("/Contents ");
                this.f33dw.writeString(((PDFRef) obj).toString());
            } else if (obj instanceof PDFArray) {
                this.f33dw.writeString("/Contents");
                this.f33dw.writeString(((PDFArray) obj).toString());
            }
        }
        if (annotsArrayRef != null) {
            this.f33dw.writeString("/Annots ");
            this.f33dw.writeString(annotsArrayRef.toString());
        }
        if (page.getLastModified() != null) {
            this.f33dw.writeString("/LastModified");
            this.f33dw.writeString(page.getLastModified());
        }
        int rotate = page.getRotate();
        if (rotate != 0) {
            this.f33dw.writeString("/Rotate ");
            this.f33dw.writeInt(rotate);
        }
        PDFRectangle mediaBox = page.getMediaBox();
        if (mediaBox != null) {
            this.f33dw.writeString("/MediaBox");
            this.f33dw.writeString(mediaBox.toString());
        }
        PDFRectangle box = page.getCropBox();
        if (box != null) {
            this.f33dw.writeString("/CropBox");
            this.f33dw.writeString(box.toString());
        }
        PDFRectangle box2 = page.getBleedBox();
        if (box2 != null && !box2.equals(mediaBox)) {
            this.f33dw.writeString("/BleedBox");
            this.f33dw.writeString(box2.toString());
        }
        PDFRectangle box3 = page.getTrimBox();
        if (box3 != null && !box3.equals(mediaBox)) {
            this.f33dw.writeString("/TrimBox");
            this.f33dw.writeString(box3.toString());
        }
        PDFRectangle box4 = page.getArtBox();
        if (box4 != null && !box4.equals(mediaBox)) {
            this.f33dw.writeString("/ArtBox");
            this.f33dw.writeString(box4.toString());
        }
        if (!page.inheritedResources()) {
            if (page.getResourceRef() != null) {
                this.f33dw.writeString("/Resources ");
                this.f33dw.writeString(page.getResourceRef().toString());
            } else if (page.getResourceDict() != null) {
                this.f33dw.writeString("/Resources");
                this.f33dw.writeString(page.getResourceDict().toString());
            }
        }
        if (page.hasStructParents()) {
            this.f33dw.writeString("/StructParents ");
            this.f33dw.writeInt(page.getStructParents());
        }
        if (page.getTabs() != null) {
            this.f33dw.writeString("/Tabs");
            this.f33dw.writeString(page.getTabs());
        }
        if (page.getBoxColorInfo() != null) {
            this.f33dw.writeString("/BoxColorInfo");
            this.f33dw.writeString(page.getBoxColorInfo().toString());
        }
        if (page.getGroup() != null) {
            this.f33dw.writeString("/Group");
            this.f33dw.writeString(page.getGroup().toString());
        }
        if (page.getPieceInfo() != null) {
            this.f33dw.writeString("/PieceInfo");
            this.f33dw.writeString(page.getPieceInfo().toString());
        }
        Object metadata = page.getMetadata();
        if (metadata instanceof PDFRef) {
            this.f33dw.writeString("/Metadata ");
            this.f33dw.writeString(((PDFRef) metadata).toString());
        }
        this.f33dw.writeString(">>\n");
        this.f33dw.writeString("endobj\n");
    }

    private void writeDocInfo(PDFRef ref, XRefEntryList xrefEntries) throws Exception {
        xrefEntries.addElement(new CerXRefEntry(2, ref.getNum(), ref.getGen(), ((int) this.doc.getFileSize()) + this.f33dw.getLength()));
        this.f33dw.writeInt(ref.getNum());
        this.f33dw.writeChar(32);
        this.f33dw.writeInt(ref.getGen());
        this.f33dw.writeString(" obj\n<<");
        writeInfoField("Producer", ref, true);
        writeInfoField("Keywords", ref, true);
        writeInfoField("Subject", ref, true);
        writeInfoField("Author", ref, true);
        writeInfoField("Title", ref, true);
        writeInfoField("Creator", ref, true);
        writeInfoField("CreationDate", ref, false);
        if (this.appVersion != null) {
            writeInfoField("RepliGoReaderInfo", "RepliGo Reader " + this.appVersion, false);
        }
        this.f33dw.writeString("/ModDate");
        String mod = PdfUtils.longToPdfDate(System.currentTimeMillis());
        if (this.doc.getXRef().isEncrypted()) {
            this.f33dw.writeChar(40);
            this.f33dw.writeBytes(this.doc.getXRef().encodeText(mod, ref.getNum(), ref.getGen()));
            this.f33dw.writeChar(41);
        } else {
            this.f33dw.writeString(PdfUtils.encodeText(mod, null, false));
        }
        this.f33dw.writeString(">>\n");
        this.f33dw.writeString("endobj\n");
    }

    private String makeFileIdentifier(String pathName, int fileSize) {
        byte[] digest;
        StringBuffer sb = new StringBuffer();
        sb.append("RepliGo Reader");
        sb.append(pathName);
        sb.append(fileSize);
        sb.append(System.currentTimeMillis());
        sb.append(getInfoField("Producer"));
        sb.append(getInfoField("Keywords"));
        sb.append(getInfoField("Subject"));
        sb.append(getInfoField("Author"));
        sb.append(getInfoField("Title"));
        sb.append(getInfoField("Creator"));
        sb.append(getInfoField("CreationDate"));
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(sb.toString().getBytes());
            digest = md5.digest();
        } catch (Exception e) {
            digest = Integer.toHexString(sb.toString().hashCode()).getBytes();
        }
        sb.setLength(0);
        for (int i = 0; i < digest.length; i++) {
            String temp = Integer.toHexString(digest[i] & UnsignedBytes.MAX_VALUE).toUpperCase();
            if ((digest[i] & UnsignedBytes.MAX_VALUE) < 16) {
                sb.append('0');
            }
            sb.append(temp);
        }
        return sb.toString();
    }

    private void writeXRefTableSection(XRefEntryList xrefEntries, int startIndex, int endIndex) throws Exception {
        StringBuffer sb2 = new StringBuffer();
        this.f33dw.writeInt(((CerXRefEntry) xrefEntries.elementAt(startIndex)).num);
        this.f33dw.writeChar(32);
        this.f33dw.writeInt(endIndex - startIndex);
        this.f33dw.writeString(IOUtils.LINE_SEPARATOR_UNIX);
        for (int i = startIndex; i < endIndex; i++) {
            CerXRefEntry xre = (CerXRefEntry) xrefEntries.elementAt(i);
            sb2.setLength(0);
            sb2.append("0000000000");
            String temp = Integer.toString(xre.offset);
            sb2.setLength(10 - temp.length());
            sb2.append(temp);
            sb2.append(RenderObj.RO_LINECAPSQUARE);
            sb2.append("00000");
            String temp2 = Integer.toString(xre.gen);
            sb2.setLength(16 - temp2.length());
            sb2.append(temp2);
            sb2.append(" n\r\n");
            this.f33dw.writeString(sb2.toString());
        }
    }

    private void writeXRefTable(XRef xref, PDFRef infoRef, XRefEntryList xrefEntries) throws Exception {
        this.f33dw.writeString("xref\n");
        int[] sectionRanges = makeXRefSectionRanges(xrefEntries);
        int numEntries = xrefEntries.size();
        for (int i = 0; sectionRanges[i] < numEntries; i++) {
            writeXRefTableSection(xrefEntries, sectionRanges[i], sectionRanges[i + 1]);
        }
        this.f33dw.writeString("trailer\n");
        this.f33dw.writeString("<<");
        writeTrailerDictValues(xref, infoRef, this.doc.getFileName(), xref.getLastXRefPos());
        this.f33dw.writeString(">>\n");
    }

    private void writeXRefStreamSection(XRefEntryList xrefEntries, int startIndex, int endIndex, int[] entryBytes, byte[] b, int offset) {
        int i = offset;
        for (int index = startIndex; index < endIndex; index++) {
            CerXRefEntry xre = (CerXRefEntry) xrefEntries.elementAt(index);
            b[i] = 1;
            int temp = xre.offset;
            int count = entryBytes[0];
            int j = (count - 1) * 8;
            i++;
            while (j >= 0) {
                b[i] = (byte) ((temp >> j) & MotionEventCompat.ACTION_MASK);
                j -= 8;
                i++;
            }
            int temp2 = xre.gen;
            int count2 = entryBytes[1];
            int j2 = (count2 - 1) * 8;
            while (j2 >= 0) {
                b[i] = (byte) ((temp2 >> j2) & MotionEventCompat.ACTION_MASK);
                j2 -= 8;
                i++;
            }
        }
    }

    private void writeXRefStream(XRef xref, PDFRef infoRef, int xrefStm, XRefEntryList xrefEntries) throws Exception {
        int xrefObjNum = xref.getNextFreeRef().getNum() + xrefEntries.getNumNewObjects();
        PDFRef ref = xref.getRef(xrefObjNum);
        int gen = ref.getGen();
        xrefEntries.addElement(new CerXRefEntry(2, xrefObjNum, gen, xrefStm));
        this.f33dw.writeInt(xrefObjNum);
        this.f33dw.writeChar(32);
        this.f33dw.writeInt(gen);
        this.f33dw.writeString(" obj\n");
        int[] entrySizes = calcEntrySizes(xrefEntries);
        int[] sectionRanges = makeXRefSectionRanges(xrefEntries);
        int totalEntrySize = entrySizes[0] + 1 + entrySizes[1];
        int numEntries = xrefEntries.size();
        int size = numEntries * totalEntrySize;
        byte[] b = new byte[size];
        int index = 0;
        for (int i = 0; sectionRanges[i] < numEntries; i++) {
            int start = sectionRanges[i];
            int end = sectionRanges[i + 1];
            writeXRefStreamSection(xrefEntries, start, end, entrySizes, b, index);
            index += (end - start) * totalEntrySize;
        }
        byte[] stream = deflateStream(b);
        this.f33dw.writeString("<<");
        writeXRefStreamDictValues(xrefEntries, sectionRanges, entrySizes, stream.length);
        writeTrailerDictValues(xref, infoRef, this.doc.getFileName(), xref.getLastXRefPos());
        this.f33dw.writeString(">>\n");
        this.f33dw.writeString("stream\n");
        this.f33dw.writeBytes(stream);
        this.f33dw.writeString(IOUtils.LINE_SEPARATOR_UNIX);
        this.f33dw.writeString("endstream\n");
        this.f33dw.writeString("endobj\n");
    }

    private void writeXRefHybridUpdate(XRef xref, PDFRef infoRef, int xrefStmStart, int xrefTableStart) throws Exception {
        this.f33dw.writeString("xref\n");
        this.f33dw.writeString("0 0\n");
        this.f33dw.writeString("trailer\n");
        this.f33dw.writeString("<<");
        writeTrailerDictValues(xref, infoRef, this.doc.getFileName(), xrefTableStart);
        this.f33dw.writeString("/XRefStm ");
        this.f33dw.writeInt(xrefStmStart);
        this.f33dw.writeString(">>\n");
    }

    private void writeEOF(int xrefTableStart) throws Exception {
        this.f33dw.writeString("startxref\n");
        this.f33dw.writeInt(xrefTableStart);
        this.f33dw.writeChar(10);
        this.f33dw.writeString("%%EOF\n");
    }

    private int[] makeXRefSectionRanges(XRefEntryList xrefEntries) {
        int listIndex;
        int numEntries = xrefEntries.size();
        int[] list = new int[numEntries + 1];
        int firstIndex = 0;
        int prevNum = ((CerXRefEntry) xrefEntries.elementAt(0)).num;
        int i = 0;
        int listIndex2 = 0;
        while (i < numEntries) {
            CerXRefEntry entry = (CerXRefEntry) xrefEntries.elementAt(i);
            if (prevNum + 1 < entry.num) {
                listIndex = listIndex2 + 1;
                list[listIndex2] = firstIndex;
                firstIndex = i;
            } else {
                listIndex = listIndex2;
            }
            prevNum = entry.num;
            i++;
            listIndex2 = listIndex;
        }
        list[listIndex2] = firstIndex;
        list[listIndex2 + 1] = numEntries;
        return list;
    }

    private int[] calcEntrySizes(XRefEntryList xrefEntries) {
        int i = 2;
        int[] entrySizes = new int[2];
        int maxSize = ((int) this.doc.getFileSize()) + this.f33dw.getLength() + 10000;
        if (maxSize < 128) {
            entrySizes[0] = 1;
        } else if (maxSize < 32768) {
            entrySizes[0] = 2;
        } else if (maxSize < 8388608) {
            entrySizes[0] = 3;
        } else {
            entrySizes[0] = 4;
        }
        int maxGen = 0;
        int numEntries = xrefEntries.size();
        for (int i2 = 0; i2 < numEntries; i2++) {
            CerXRefEntry entry = (CerXRefEntry) xrefEntries.elementAt(i2);
            if (maxGen < entry.gen) {
                maxGen = entry.gen;
            }
        }
        if (maxGen < 128) {
            i = 1;
        } else if (maxGen >= 32767) {
            i = 3;
        }
        entrySizes[1] = i;
        return entrySizes;
    }

    private void writeXRefStreamDictValues(XRefEntryList xrefEntries, int[] sectionRanges, int[] entrySizes, int xrefStreamLength) throws Exception {
        this.f33dw.writeString("/Type/XRef");
        this.f33dw.writeString("/W[1 ");
        this.f33dw.writeInt(entrySizes[0]);
        this.f33dw.writeChar(32);
        this.f33dw.writeInt(entrySizes[1]);
        this.f33dw.writeChar(93);
        this.f33dw.writeString("/Filter/FlateDecode");
        this.f33dw.writeString("/Index[");
        int numEntries = xrefEntries.size();
        for (int i = 0; sectionRanges[i] < numEntries; i++) {
            if (i != 0) {
                this.f33dw.writeChar(32);
            }
            int first = sectionRanges[i];
            CerXRefEntry entry = (CerXRefEntry) xrefEntries.elementAt(first);
            this.f33dw.writeInt(entry.num);
            this.f33dw.writeChar(32);
            int numObjects = sectionRanges[i + 1] - first;
            this.f33dw.writeInt(numObjects);
        }
        this.f33dw.writeString("]");
        this.f33dw.writeString("/Length ");
        this.f33dw.writeInt(xrefStreamLength);
    }

    private void writeTrailerDictValues(XRef xref, PDFRef infoRef, String pathName, int prevXRefStart) throws Exception {
        Object crypt;
        this.f33dw.writeString("/Size ");
        this.f33dw.writeInt(xref.getXRefSize() + this.xrefEntries.getNumNewObjects());
        this.f33dw.writeString("/Prev ");
        this.f33dw.writeInt(prevXRefStart);
        this.f33dw.writeString("/Root ");
        this.f33dw.writeString(xref.getRoot().toString());
        if (infoRef != null) {
            this.f33dw.writeString("/Info ");
            this.f33dw.writeString(infoRef.toString());
        }
        if (xref.isEncrypted() && (crypt = xref.getTrailerDict().lookupNF("/Encrypt")) != null && (crypt instanceof PDFRef)) {
            PDFRef cryptRef = (PDFRef) crypt;
            this.f33dw.writeString("/Encrypt " + cryptRef);
        }
        Object obj = xref.getTrailerDict().lookup("/ID");
        if (obj instanceof PDFArray) {
            PDFArray a = (PDFArray) obj;
            Object tempObj = a.get(0);
            if (tempObj instanceof PDFString) {
                this.f33dw.writeString("/ID[");
                this.f33dw.writeString("<");
                this.f33dw.writeString(hexStrToString(((PDFString) tempObj).getString()));
                this.f33dw.writeString(">");
                this.f33dw.writeString("<");
                this.f33dw.writeString(makeFileIdentifier(pathName, (int) this.doc.getFileSize()));
                this.f33dw.writeString(">");
                this.f33dw.writeString("]");
            }
        }
    }

    private byte[] deflateStream(byte[] stream) throws Exception {
        Deflater deflater = new Deflater();
        deflater.setInput(stream);
        deflater.finish();
        ByteArrayOutputStream bos = new ByteArrayOutputStream(stream.length);
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int bytesCompressed = deflater.deflate(buffer);
            bos.write(buffer, 0, bytesCompressed);
        }
        bos.close();
        return bos.toByteArray();
    }

    private String getInfoField(String field) {
        String s = this.pdfRender.getInfoString(field);
        return s != null ? s : StringUtils.EMPTY;
    }

    private void writeInfoField(String field, Object obj, boolean includeBOM) throws Exception {
        String value = null;
        PDFRef ref = null;
        if (obj instanceof PDFRef) {
            ref = (PDFRef) obj;
            Object data = this.pdfRender.getInfoStringNF(field);
            if (data != null) {
                if (data instanceof String) {
                    value = (String) data;
                } else if (data instanceof PDFRef) {
                    StringBuffer sb = new StringBuffer();
                    sb.append(RenderObj.RO_LINECAPSQUARE);
                    sb.append(((PDFRef) data).toString());
                    value = sb.toString();
                }
            }
        } else if (obj instanceof String) {
            value = (String) obj;
        }
        if (value != null && value.length() > 0) {
            this.f33dw.writeString(Account.DIR_ROOT);
            this.f33dw.writeString(field);
            if (this.doc.getXRef().isEncrypted() && ref != null) {
                this.f33dw.writeChar(40);
                this.f33dw.writeBytes(this.doc.getXRef().encodeText(value, ref.getNum(), ref.getGen()));
                this.f33dw.writeChar(41);
                return;
            }
            this.f33dw.writeString(PdfUtils.encodeText(value, null, includeBOM));
        }
    }

    private String hexStrToString(String hexStr) {
        char cOut;
        int i;
        StringBuffer sb = new StringBuffer();
        int length = hexStr.length();
        for (int i2 = 0; i2 < length; i2++) {
            char c = hexStr.charAt(i2);
            byte b = (byte) (c >> 4);
            if (b < 10) {
                cOut = (char) (b + 48);
            } else {
                cOut = (char) ((b - 10) + 65);
            }
            sb.append(cOut);
            byte b2 = (byte) (c & 15);
            if (b2 < 10) {
                i = b2 + 48;
            } else {
                i = (b2 - 10) + 65;
            }
            char cOut2 = (char) i;
            sb.append(cOut2);
        }
        return sb.toString();
    }

    public void sortXRefEntries(XRefEntryList list) {
        Object[] items = list.toArray();
        Arrays.sort(items, new XRefComparator(this, null));
        list.removeAllElements();
        for (Object obj : items) {
            list.addElement(obj);
        }
    }

    private class DataWriter {
        private ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private DataOutputStream dos = new DataOutputStream(this.baos);
        private int length = 0;

        DataWriter() {
        }

        int getLength() {
            return this.length;
        }

        void writeChar(int c) throws Exception {
            this.dos.writeByte(c);
            this.length++;
        }

        void writeInt(int num) throws Exception {
            String s = Integer.toString(num);
            this.dos.writeBytes(s);
            this.length += s.length();
        }

        void writeBytes(byte[] b) throws Exception {
            this.dos.write(b);
            this.length += b.length;
        }

        void writeString(String s) throws Exception {
            this.dos.writeBytes(s);
            this.length += s.length();
        }

        void commit(FileOutputStream fos) throws Exception {
            this.dos.flush();
            this.dos.close();
            this.baos.flush();
            this.baos.close();
            fos.write(this.baos.toByteArray());
            fos.flush();
            fos.getFD().sync();
        }
    }

    private class XRefEntryList extends Vector {
        private static final long serialVersionUID = 1;
        private int numNewObjects;
        private int numXRefEntries;

        XRefEntryList(int numXRefEntriesA) {
            this.numXRefEntries = numXRefEntriesA;
        }

        public void addElement(CerXRefEntry xre) {
            super.addElement(xre);
            if (xre.num >= this.numXRefEntries) {
                this.numNewObjects++;
            }
        }

        CerXRefEntry findElementNumbered(int num) {
            Enumeration e = elements();
            while (e.hasMoreElements()) {
                CerXRefEntry entry = (CerXRefEntry) e.nextElement();
                if (entry.num == num) {
                    return entry;
                }
            }
            return null;
        }

        int getNumNewObjects() {
            return this.numNewObjects;
        }
    }

    private static class CerXRefEntry {
        static final int ALLOCATED = 2;
        static final int FREE = 1;
        int gen;
        int num;
        int offset;
        int type;

        CerXRefEntry(int typeA, int numA, int genA, int offsetA) {
            this.type = typeA;
            this.num = numA;
            this.gen = genA;
            this.offset = offsetA;
        }
    }

    private class XRefComparator implements Comparator {
        private XRefComparator() {
        }

        /* synthetic */ XRefComparator(AnnotObjWriter annotObjWriter, XRefComparator xRefComparator) {
            this();
        }

        @Override // java.util.Comparator
        public int compare(Object o1, Object o2) {
            return ((CerXRefEntry) o1).num - ((CerXRefEntry) o2).num;
        }
    }
}
