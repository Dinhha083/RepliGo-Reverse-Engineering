package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class Page {
    static final int PAGEOBJSIZE = 1200;
    private Annots annotList;
    private Object annots;
    private PageAttrs attrs;
    private Object contents;
    private int num;
    private PDFRef ref;
    private XRef xref;

    Page(XRef xrefA, int numA, PDFRef refA, PDFDict pageDict, PageAttrs attrsA) throws SyntaxException {
        this.xref = xrefA;
        this.num = numA;
        this.ref = refA;
        this.attrs = attrsA;
        this.annots = pageDict.lookupNF("/Annots");
        if (!(this.annots instanceof PDFRef) && !(this.annots instanceof PDFArray) && this.annots != null) {
            throw new SyntaxException("Page annotations object (page " + this.num + ") is wrong type");
        }
        this.contents = pageDict.lookupNF("/Contents");
        if (!(this.contents instanceof PDFRef) && !(this.contents instanceof PDFArray) && this.contents != null) {
            throw new SyntaxException("Page contents object (page " + this.num + ") is wrong type");
        }
    }

    public int getNum() {
        return this.num;
    }

    PDFRectangle getMediaBox() {
        return this.attrs.getMediaBox();
    }

    PDFRectangle getCropBox() {
        return this.attrs.getCropBox();
    }

    boolean isCropped() {
        return this.attrs.isCropped();
    }

    int getMediaWidth() {
        return this.attrs.getMediaBox().f150x2 - this.attrs.getMediaBox().f149x1;
    }

    int getMediaHeight() {
        return this.attrs.getMediaBox().f152y2 - this.attrs.getMediaBox().f151y1;
    }

    int getCropWidth() {
        return this.attrs.getCropBox().f150x2 - this.attrs.getCropBox().f149x1;
    }

    int getCropHeight() {
        return this.attrs.getCropBox().f152y2 - this.attrs.getCropBox().f151y1;
    }

    PDFRectangle getBleedBox() {
        return this.attrs.getBleedBox();
    }

    PDFRectangle getTrimBox() {
        return this.attrs.getTrimBox();
    }

    PDFRectangle getArtBox() {
        return this.attrs.getArtBox();
    }

    public int getRotate() {
        return this.attrs.getRotate();
    }

    String getLastModified() {
        return this.attrs.getLastModified();
    }

    PDFDict getBoxColorInfo() {
        return this.attrs.getBoxColorInfo();
    }

    PDFDict getGroup() {
        return this.attrs.getGroup();
    }

    PDFStream getMetadata() {
        return this.attrs.getMetadata();
    }

    PDFDict getPieceInfo() {
        return this.attrs.getPieceInfo();
    }

    PDFDict getSeparationInfo() {
        return this.attrs.getSeparationInfo();
    }

    public PDFDict getResourceDict() {
        return this.attrs.getResourceDict();
    }

    PDFRef getResourceRef() {
        return this.attrs.resourceRef;
    }

    boolean inheritedResources() {
        return this.attrs.inheritedResources;
    }

    PDFRef getRef() {
        return this.ref;
    }

    PDFRef getParentRef() {
        return this.attrs.parentRef;
    }

    boolean hasStructParents() {
        return this.attrs.structParents != -1;
    }

    int getStructParents() {
        return this.attrs.structParents;
    }

    public String getTabs() {
        return this.attrs.tabs;
    }

    public Object getAnnots() {
        return this.annots instanceof PDFRef ? this.xref.fetch((PDFRef) this.annots) : this.annots;
    }

    Object getAnnotsNF() {
        return this.annots;
    }

    void setAnnotsRef(PDFRef ref) {
        this.annots = ref;
    }

    public Annots getAnnotsList() {
        return this.annotList;
    }

    public void clearAnnotsList() {
        this.annotList = null;
    }

    Links getLinks(Catalog catalog) {
        return new Links(getAnnots(), catalog.getBaseURI());
    }

    Object getContents() {
        return this.contents instanceof PDFRef ? this.xref.fetch((PDFRef) this.contents) : this.contents;
    }

    Object getContentsNF() {
        return this.contents;
    }

    void display(OutputDev out, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, boolean printing, Catalog catalog) {
        displaySlice(out, hDPI, vDPI, rotate, useMediaBox, crop, -1, -1, -1, -1, printing, catalog);
    }

    void displaySlice(OutputDev out, int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean crop, int sliceX, int sliceY, int sliceW, int sliceH, boolean printing, Catalog catalog) {
        if (out.checkPageSlice(this, hDPI, vDPI, rotate, useMediaBox, crop, sliceX, sliceY, sliceW, sliceH, printing, catalog)) {
            int rotate2 = rotate + getRotate();
            if (rotate2 >= 360) {
                rotate2 -= 360;
            } else if (rotate2 < 0) {
                rotate2 += 360;
            }
            PDFRectangle box = new PDFRectangle();
            boolean crop2 = makeBox(hDPI, vDPI, rotate2, useMediaBox, out.upsideDown(), sliceX, sliceY, sliceW, sliceH, box, crop);
            PDFRectangle cropBox = getCropBox();
            Gfx gfx = new Gfx(this.xref, out, this.num, this.attrs.getResourceDict(), hDPI, vDPI, box, crop2 ? cropBox : null, rotate2);
            if (!out.cancelled()) {
                Object obj = this.contents;
                if (obj instanceof PDFRef) {
                    obj = this.xref.fetch((PDFRef) obj);
                }
                if (obj != null) {
                    gfx.saveState();
                    gfx.display(obj);
                    gfx.restoreState();
                }
                if (out.pdfRender != null && !out.pdfRender.bLoadPageCancelled) {
                    this.annotList = new Annots(this.xref, catalog, getAnnots());
                    PDFDict acroForm = catalog.getAcroForm() instanceof PDFDict ? catalog.getAcroForm() : null;
                    if (acroForm != null) {
                        Object obj2 = acroForm.lookup("/NeedAppearances");
                        if ((obj2 instanceof Boolean) && ((Boolean) obj2).booleanValue()) {
                            this.annotList.generateAppearances(acroForm);
                        }
                    }
                    if (this.annotList.getNumAnnots() > 0) {
                        for (int i = 0; i < this.annotList.getNumAnnots(); i++) {
                            this.annotList.getAnnot(i).draw(gfx, printing);
                        }
                        out.dump();
                    }
                }
                gfx.done();
            }
        }
    }

    boolean makeBox(int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean upsideDown, int sliceX, int sliceY, int sliceW, int sliceH, PDFRectangle box, boolean crop) {
        PDFRectangle mediaBox = getMediaBox();
        PDFRectangle cropBox = getCropBox();
        if (sliceW >= 0 && sliceH >= 0) {
            PDFRectangle baseBox = useMediaBox ? mediaBox : cropBox;
            if (rotate == 90) {
                if (upsideDown) {
                    box.f149x1 = baseBox.f149x1 + ((sliceY * 72) / hDPI);
                    box.f150x2 = baseBox.f149x1 + (((sliceY + sliceH) * 72) / vDPI);
                } else {
                    box.f149x1 = baseBox.f150x2 - (((sliceY + sliceH) * 72) / vDPI);
                    box.f150x2 = baseBox.f150x2 - ((sliceY * 72) / vDPI);
                }
                box.f151y1 = baseBox.f151y1 + ((sliceX * 72) / hDPI);
                box.f152y2 = baseBox.f151y1 + (((sliceX + sliceW) * 72) / hDPI);
                return crop;
            }
            if (rotate == 180) {
                box.f149x1 = baseBox.f150x2 - (((sliceX + sliceW) * 72) / hDPI);
                box.f150x2 = baseBox.f150x2 - ((sliceX * 72) / hDPI);
                if (upsideDown) {
                    box.f151y1 = baseBox.f151y1 + ((sliceY * 72) / vDPI);
                    box.f152y2 = baseBox.f151y1 + (((sliceY + sliceH) * 72) / vDPI);
                    return crop;
                }
                box.f151y1 = baseBox.f152y2 - (((sliceY + sliceH) * 72) / vDPI);
                box.f152y2 = baseBox.f152y2 - ((sliceY * 72) / vDPI);
                return crop;
            }
            if (rotate == 270) {
                if (upsideDown) {
                    box.f149x1 = baseBox.f150x2 - (((sliceY + sliceH) * 72) / vDPI);
                    box.f150x2 = baseBox.f150x2 - ((sliceY * 72) / vDPI);
                } else {
                    box.f149x1 = baseBox.f149x1 + ((sliceY * 72) / vDPI);
                    box.f150x2 = baseBox.f149x1 + (((sliceY + sliceH) * 72) / vDPI);
                }
                box.f151y1 = baseBox.f152y2 - (((sliceX + sliceW) * 72) / hDPI);
                box.f152y2 = baseBox.f152y2 - ((sliceX * 72) / hDPI);
                return crop;
            }
            box.f149x1 = baseBox.f149x1 + ((sliceX * 72) / hDPI);
            box.f150x2 = baseBox.f149x1 + (((sliceX + sliceW) * 72) / hDPI);
            if (upsideDown) {
                box.f151y1 = baseBox.f152y2 - (((sliceY + sliceH) * 72) / vDPI);
                box.f152y2 = baseBox.f152y2 - ((sliceY * 72) / vDPI);
                return crop;
            }
            box.f151y1 = baseBox.f151y1 + ((sliceY * 72) / vDPI);
            box.f152y2 = baseBox.f151y1 + (((sliceY + sliceH) * 72) / vDPI);
            return crop;
        }
        if (useMediaBox) {
            box.f149x1 = mediaBox.f149x1;
            box.f151y1 = mediaBox.f151y1;
            box.f150x2 = mediaBox.f150x2;
            box.f152y2 = mediaBox.f152y2;
            return crop;
        }
        box.f149x1 = cropBox.f149x1;
        box.f151y1 = cropBox.f151y1;
        box.f150x2 = cropBox.f150x2;
        box.f152y2 = cropBox.f152y2;
        return false;
    }

    void processLinks(OutputDev out, Catalog catalog) {
        Links links = getLinks(catalog);
        for (int i = 0; i < links.getNumLinks(); i++) {
            out.processLink(links.getLink(i), catalog);
        }
    }

    int[] getDefaultCTM(int hDPI, int vDPI, int rotate, boolean useMediaBox, boolean upsideDown) {
        int[] ctm = new int[6];
        int rotate2 = rotate + getRotate();
        if (rotate2 >= 360) {
            rotate2 -= 360;
        } else if (rotate2 < 0) {
            rotate2 += 360;
        }
        GfxState state = new GfxState(hDPI, vDPI, useMediaBox ? getMediaBox() : getCropBox(), rotate2, upsideDown);
        for (int i = 0; i < 6; i++) {
            ctm[i] = state.getCTM()[i];
        }
        return ctm;
    }
}
