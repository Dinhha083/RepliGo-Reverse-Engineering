package com.cerience.reader.pdf;

import com.cerience.reader.render.PDFObserver;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.ref.WeakReference;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
class PDFDoc {
    private static final int headerSearchSize = 1024;
    private Catalog catalog;
    private RandomAccessFile file;
    private String fileName;
    Object guiData;
    private Outline outline;
    private double pdfVersion;
    private BaseStream str;
    private XRef xref;

    PDFDoc(String fileNameA, String ownerPassword, String userPassword, Object guiDataA) throws EncryptedException, OpenFileException, DamagedException, BadCatalogException {
        this.guiData = guiDataA;
        this.fileName = fileNameA;
        this.file = null;
        this.str = null;
        this.xref = null;
        this.catalog = null;
        this.outline = null;
        try {
            this.file = new RandomAccessFile(this.fileName, "r");
            try {
                this.str = new FileStream(this.file, 0, false, (int) this.file.length(), null);
            } catch (IOException e) {
            }
            try {
                setup(ownerPassword, userPassword);
            } catch (BadCatalogException e2) {
                close();
                throw e2;
            } catch (DamagedException e3) {
                close();
                throw e3;
            } catch (EncryptedException e4) {
                close();
                throw e4;
            }
        } catch (FileNotFoundException e5) {
            throw new OpenFileException("Couldn't open file '" + this.fileName + "'");
        }
    }

    PDFDoc(BaseStream strA, String ownerPassword, String userPassword, Object guiDataA) throws EncryptedException, DamagedException, BadCatalogException {
        this.guiData = guiDataA;
        if (strA.getFileName() != null) {
            this.fileName = strA.getFileName();
        } else {
            this.fileName = null;
        }
        this.file = null;
        this.str = strA;
        this.xref = null;
        this.catalog = null;
        this.outline = null;
        try {
            setup(ownerPassword, userPassword);
        } catch (BadCatalogException e) {
            close();
            throw e;
        } catch (DamagedException e2) {
            close();
            throw e2;
        } catch (EncryptedException e3) {
            close();
            throw e3;
        }
    }

    PDFDoc(RandomAccessFile fileA, String ownerPassword, String userPassword, Object guiDataA) throws EncryptedException, DamagedException, BadCatalogException {
        this.file = fileA;
        this.guiData = guiDataA;
        this.xref = null;
        this.catalog = null;
        this.outline = null;
        try {
            this.str = new FileStream(this.file, 0, false, (int) this.file.length(), null);
        } catch (IOException e) {
        }
        try {
            setup(ownerPassword, userPassword);
        } catch (BadCatalogException e2) {
            this.file = null;
            close();
            throw e2;
        } catch (DamagedException e3) {
            this.file = null;
            close();
            throw e3;
        } catch (EncryptedException e4) {
            this.file = null;
            close();
            throw e4;
        }
    }

    private void setup(String ownerPassword, String userPassword) throws EncryptedException, DamagedException, BadCatalogException {
        PDFObserver pdfObserver;
        this.str.reset();
        if (this.guiData instanceof PDFObserver) {
            pdfObserver = (PDFObserver) this.guiData;
        } else {
            pdfObserver = null;
        }
        checkHeader();
        if (pdfObserver != null) {
            pdfObserver.pdfUpdate(2, 10);
        }
        this.xref = new XRef(this.str, pdfObserver);
        if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
            if (!checkEncryption(ownerPassword, userPassword)) {
                throw new EncryptedException();
            }
            if (pdfObserver != null) {
                pdfObserver.pdfUpdate(2, 50);
            }
            try {
                this.catalog = new Catalog(this.xref);
                if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
                    if (pdfObserver != null) {
                        pdfObserver.pdfUpdate(2, 85);
                    }
                    this.outline = new Outline(this.catalog.getOutline(), this.xref);
                    if (pdfObserver != null) {
                        pdfObserver.pdfUpdate(2, 100);
                    }
                }
            } catch (SyntaxException exc) {
                throw new BadCatalogException(exc.getMessage());
            }
        }
    }

    boolean checkHeader() {
        this.pdfVersion = 0.0d;
        StringBuffer hdrBuf1 = new StringBuffer(1024);
        for (int i = 0; i < 1024; i++) {
            int c = this.str.getChar();
            if (c == -1) {
                break;
            }
            hdrBuf1.append((char) c);
        }
        String hdrBuf2 = hdrBuf1.toString();
        int i2 = hdrBuf2.indexOf("%PDF-");
        if (i2 < 0) {
            PDFError.error(-1, "May not be a PDF file (continuing anyway)");
            return false;
        }
        this.str.moveStart(i2);
        int j = i2 + 5;
        while (j < hdrBuf2.length() && !Lexer.isSpace(hdrBuf2.charAt(j))) {
            j++;
        }
        try {
            this.pdfVersion = Double.parseDouble(hdrBuf2.substring(i2 + 5, j));
            if (this.pdfVersion > 1.7001d) {
                PDFError.error(-1, "PDF version " + hdrBuf2.substring(i2 + 5, j) + " -- supports version 1.7 (continuing anyway)");
            }
        } catch (NumberFormatException e) {
            PDFError.error(-1, "Weird PDF version string '" + hdrBuf2.substring(i2 + 5, j) + " '(continuing anyway)");
        }
        return true;
    }

    boolean checkEncryption(String ownerPassword, String userPassword) {
        Object encrypt = this.xref.getTrailerDict().lookup("/Encrypt");
        if (encrypt instanceof PDFDict) {
            SecurityHandler secHdlr = SecurityHandler.make(this, encrypt);
            if (secHdlr != null) {
                if (secHdlr.isUnencrypted()) {
                    return true;
                }
                if (secHdlr.checkEncryption(ownerPassword, userPassword)) {
                    this.xref.setEncryption(secHdlr.getPermissionFlags(), secHdlr.getOwnerPasswordOk(), secHdlr.getFileKey(), secHdlr.getFileKeyLength(), secHdlr.getEncVersion(), secHdlr.getEncAlgorithm());
                    return true;
                }
                return false;
            }
            return false;
        }
        return true;
    }

    void close() {
        this.str.close();
        if (this.file != null) {
            try {
                this.file.close();
            } catch (IOException e) {
            }
        }
        if (this.xref != null) {
            this.xref.objCacheClear();
            this.xref = null;
        }
    }

    String getFileName() {
        return this.fileName;
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x000a, code lost:
    
        r0 = 0;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    long getFileSize() {
        /*
            r2 = this;
            java.io.RandomAccessFile r0 = r2.file     // Catch: java.io.IOException -> L17
            if (r0 == 0) goto Lb
            java.io.RandomAccessFile r0 = r2.file     // Catch: java.io.IOException -> L17
            long r0 = r0.length()     // Catch: java.io.IOException -> L17
        La:
            return r0
        Lb:
            com.cerience.reader.pdf.BaseStream r0 = r2.str     // Catch: java.io.IOException -> L17
            if (r0 == 0) goto L18
            com.cerience.reader.pdf.BaseStream r0 = r2.str     // Catch: java.io.IOException -> L17
            int r0 = r0.getLength()     // Catch: java.io.IOException -> L17
            long r0 = (long) r0
            goto La
        L17:
            r0 = move-exception
        L18:
            r0 = 0
            goto La
        */
        throw new UnsupportedOperationException("Method not decompiled: com.cerience.reader.pdf.PDFDoc.getFileSize():long");
    }

    XRef getXRef() {
        return this.xref;
    }

    Catalog getCatalog() {
        return this.catalog;
    }

    BaseStream getBaseStream() {
        return this.str;
    }

    int getPageMediaWidth(int page) {
        return this.catalog.getPage(page).getMediaWidth();
    }

    int getPageMediaHeight(int page) {
        return this.catalog.getPage(page).getMediaHeight();
    }

    int getPageCropWidth(int page) {
        return this.catalog.getPage(page).getCropWidth();
    }

    int getPageCropHeight(int page) {
        return this.catalog.getPage(page).getCropHeight();
    }

    int getPageRotate(int page) {
        return this.catalog.getPage(page).getRotate();
    }

    int getNumPages() {
        return this.catalog.getNumPages();
    }

    String readMetadata() {
        return this.catalog.readMetadata();
    }

    Object getStructTreeRoot() {
        return this.catalog.getStructTreeRoot();
    }

    synchronized void displayPage(OutputDev out, int page, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, boolean printing) {
        this.catalog.getPage(page).display(out, hDPI, vDPI, rotate, useMediaBox, crop, printing, this.catalog);
    }

    synchronized void displayPages(OutputDev out, int firstPage, int lastPage, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, boolean printing) {
        for (int page = firstPage; page <= lastPage; page++) {
            displayPage(out, page, hDPI, vDPI, rotate, useMediaBox, crop, printing);
        }
    }

    synchronized void displayPageSlice(OutputDev out, int page, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, boolean printing, int sliceX, int sliceY, int sliceW, int sliceH) {
        this.catalog.getPage(page).displaySlice(out, hDPI, vDPI, rotate, useMediaBox, crop, sliceX, sliceY, sliceW, sliceH, printing, this.catalog);
    }

    int findPage(PDFRef ref) {
        return this.catalog.findPage(ref);
    }

    Links getLinks(int page) {
        return this.catalog.getPage(page).getLinks(this.catalog);
    }

    LinkDest findDest(String name) {
        return this.catalog.findDest(name);
    }

    void processLinks(OutputDev out, int page) {
        this.catalog.getPage(page).processLinks(out, this.catalog);
    }

    Outline getOutline() {
        return this.outline;
    }

    boolean isEncrypted() {
        return this.xref.isEncrypted();
    }

    boolean okToPrint(boolean ignoreOwnerPW) {
        return this.xref.okToPrint(ignoreOwnerPW);
    }

    boolean okToChange(boolean ignoreOwnerPW) {
        return this.xref.okToChange(ignoreOwnerPW);
    }

    boolean okToCopy(boolean ignoreOwnerPW) {
        return this.xref.okToCopy(ignoreOwnerPW);
    }

    boolean okToAddNotes(boolean ignoreOwnerPW) {
        return this.xref.okToAddNotes(ignoreOwnerPW);
    }

    boolean okToFillForms(boolean ignoreOwnerPW) {
        return this.xref.okToFillForms(ignoreOwnerPW);
    }

    boolean isLinearized() {
        PDFObject obj1 = new PDFObject();
        PDFObject obj2 = new PDFObject();
        PDFObject obj3 = new PDFObject();
        PDFObject obj4 = new PDFObject();
        Parser parser = new Parser(this.xref, new Lexer(this.xref, this.str.makeSubStream(this.str.getStart(), false, 0, null)), true);
        parser.getObj(obj1);
        parser.getObj(obj2);
        parser.getObj(obj3);
        parser.getObj(obj4);
        if (obj1.type != 1 || obj2.type != 1 || obj3.type != 5 || obj3.obj != "obj" || obj4.type != 8) {
            return false;
        }
        Object obj5 = ((PDFDict) obj4.obj).lookup("/Linearized");
        if (!(obj5 instanceof Number) || ((Number) obj5).doubleValue() <= 0.0d) {
            return false;
        }
        return true;
    }

    Object getDocInfo() {
        return this.xref.getDocInfo();
    }

    Object getDocInfoNF() {
        return this.xref.getDocInfoNF();
    }

    double getPDFVersion() {
        return this.pdfVersion;
    }

    void reopenAs(String fileNameA) {
        try {
            this.file.close();
            this.file = new RandomAccessFile(fileNameA, "r");
            this.fileName = fileNameA;
            this.str = new FileStream(this.file, 0, false, (int) this.file.length(), null);
            this.xref.setBaseStream(this.str);
            Hashtable<Integer, WeakReference<Object>> objCache = this.xref.getObjCache();
            Set<Map.Entry<Integer, WeakReference<Object>>> set = objCache.entrySet();
            Iterator<Map.Entry<Integer, WeakReference<Object>>> iterator = set.iterator();
            while (iterator.hasNext()) {
                Map.Entry<Integer, WeakReference<Object>> entry = iterator.next();
                WeakReference<Object> ref = entry.getValue();
                Object obj = ref.get();
                if (obj != null && (obj instanceof PDFStream)) {
                    iterator.remove();
                }
            }
        } catch (Exception e) {
        }
    }

    Object getGUIData() {
        return this.guiData;
    }
}
