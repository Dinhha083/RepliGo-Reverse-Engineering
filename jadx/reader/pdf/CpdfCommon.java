package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class CpdfCommon {
    protected PDFDoc doc;

    public CpdfCommon(String configFileName) {
        GlobalParams.init(configFileName);
        BuiltinFontTables.init();
    }

    void pdfSetConfig(String command) {
        GlobalParams.obj.parseLine(command, "(none)", 1);
    }

    public void loadFile(String pdfFileName) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        loadFileWithPassword(pdfFileName, null);
    }

    public void loadFileWithPassword(String pdfFileName, String password) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        this.doc = null;
        this.doc = new PDFDoc(pdfFileName, password, password, (Object) null);
    }

    public void loadMem(byte[] buffer, int offset, int length) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        loadMemWithPassword(buffer, offset, length, null);
    }

    public void loadMemWithPassword(byte[] buffer, int offset, int length, String password) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        this.doc = null;
        MemStream stream = new MemStream(buffer, offset, length, null);
        this.doc = new PDFDoc(stream, password, password, (Object) null);
    }

    public void close() {
        if (this.doc != null) {
            this.doc.close();
            this.doc = null;
        }
    }

    public int getNumPages() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        return this.doc.getNumPages();
    }

    PDFRectangle getPageBox(int page, String box) {
        if (box.equalsIgnoreCase("media")) {
            return this.doc.getCatalog().getPage(page).getMediaBox();
        }
        if (box.equalsIgnoreCase("crop")) {
            return this.doc.getCatalog().getPage(page).getCropBox();
        }
        if (box.equalsIgnoreCase("bleed")) {
            return this.doc.getCatalog().getPage(page).getBleedBox();
        }
        if (box.equalsIgnoreCase("trim")) {
            return this.doc.getCatalog().getPage(page).getTrimBox();
        }
        if (box.equalsIgnoreCase("art")) {
            return this.doc.getCatalog().getPage(page).getArtBox();
        }
        return null;
    }

    public int getPageBoxXMin(int page, String box) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        PDFRectangle b = getPageBox(page, box);
        if (b == null) {
            return 0;
        }
        return b.f149x1;
    }

    public int getPageBoxYMin(int page, String box) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        PDFRectangle b = getPageBox(page, box);
        if (b == null) {
            return 0;
        }
        return b.f151y1;
    }

    public int getPageBoxXMax(int page, String box) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        PDFRectangle b = getPageBox(page, box);
        if (b == null) {
            return 0;
        }
        return b.f150x2;
    }

    public int getPageBoxYMax(int page, String box) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        PDFRectangle b = getPageBox(page, box);
        if (b == null) {
            return 0;
        }
        return b.f152y2;
    }

    public int getPageWidth(int page) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        return this.doc.getPageCropWidth(page);
    }

    public int getPageHeight(int page) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        return this.doc.getPageCropHeight(page);
    }

    public int getPageRotation(int page) throws BadPageNumException {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (page < 1 || page > this.doc.getNumPages()) {
            throw new BadPageNumException();
        }
        return this.doc.getPageRotate(page);
    }

    public boolean okToExtractText() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        return this.doc.okToCopy(false);
    }

    public boolean okToPrint() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        return this.doc.okToPrint(false);
    }

    public void setTextEncoding(String encodingName) {
        GlobalParams.obj.setTextEncoding(encodingName);
    }
}
