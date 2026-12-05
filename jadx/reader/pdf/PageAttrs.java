package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
class PageAttrs {
    private PDFRectangle artBox;
    private PDFRectangle bleedBox;
    private PDFDict boxColorInfo;
    private PDFRectangle cropBox;
    private PDFDict group;
    private boolean haveCropBox;
    public boolean inheritedResources;
    private String lastModified;
    private PDFRectangle mediaBox;
    private PDFStream metadata;
    public PDFRef parentRef;
    private PDFDict pieceInfo;
    public PDFRef resourceRef;
    private PDFDict resources;
    private int rotate;
    private PDFDict separationInfo;
    public int structParents;
    public String tabs;
    private PDFRectangle trimBox;

    PageAttrs(PageAttrs attrs, PDFDict dict) {
        if (attrs != null) {
            this.mediaBox = attrs.mediaBox;
            this.cropBox = attrs.cropBox;
            this.haveCropBox = attrs.haveCropBox;
            this.rotate = attrs.rotate;
            this.resources = attrs.resources;
            this.structParents = -1;
            this.inheritedResources = true;
        } else {
            this.mediaBox = new PDFRectangle(0, 0, 61200, 79200);
            this.cropBox = new PDFRectangle();
            this.haveCropBox = false;
            this.rotate = 0;
            this.resources = null;
        }
        PDFRectangle tmpBox = readBox(dict, "/MediaBox");
        if (tmpBox != null) {
            this.mediaBox = tmpBox;
        }
        PDFRectangle tmpBox2 = readBox(dict, "/CropBox");
        if (tmpBox2 != null) {
            this.cropBox = tmpBox2;
            this.haveCropBox = true;
        }
        if (!this.haveCropBox) {
            this.cropBox = this.mediaBox;
        }
        PDFRectangle box = readBox(dict, "/BleedBox");
        this.bleedBox = box;
        if (box == null) {
            this.bleedBox = this.cropBox;
        }
        PDFRectangle box2 = readBox(dict, "/TrimBox");
        this.trimBox = box2;
        if (box2 == null) {
            this.trimBox = this.cropBox;
        }
        PDFRectangle box3 = readBox(dict, "/ArtBox");
        this.artBox = box3;
        if (box3 == null) {
            this.artBox = this.cropBox;
        }
        this.cropBox.clipTo(this.mediaBox);
        this.bleedBox.clipTo(this.mediaBox);
        this.trimBox.clipTo(this.mediaBox);
        this.artBox.clipTo(this.mediaBox);
        Object obj = dict.lookup("/Rotate");
        if (obj instanceof Integer) {
            this.rotate = ((Integer) obj).intValue();
        }
        while (this.rotate < 0) {
            this.rotate += 360;
        }
        while (this.rotate >= 360) {
            this.rotate -= 360;
        }
        Object obj2 = dict.lookup("/LastModified");
        if (obj2 instanceof String) {
            this.lastModified = (String) obj2;
        }
        Object obj3 = dict.lookup("/BoxColorInfo");
        if (obj3 instanceof PDFDict) {
            this.boxColorInfo = (PDFDict) obj3;
        }
        Object obj4 = dict.lookup("/Group");
        if (obj4 instanceof PDFDict) {
            this.group = (PDFDict) obj4;
        }
        Object obj5 = dict.lookup("/Metadata");
        if (obj5 instanceof PDFStream) {
            this.metadata = (PDFStream) obj5;
        }
        Object obj6 = dict.lookup("/PieceInfo");
        if (obj6 instanceof PDFDict) {
            this.pieceInfo = (PDFDict) obj6;
        }
        Object obj7 = dict.lookup("/SeparationInfo");
        if (obj7 instanceof PDFDict) {
            this.separationInfo = (PDFDict) obj7;
        }
        Object obj8 = dict.lookup("/Resources");
        if (obj8 instanceof PDFDict) {
            this.resources = (PDFDict) obj8;
            this.inheritedResources = false;
            Object obj9 = dict.lookupNF("/Resources");
            if (obj9 instanceof PDFRef) {
                this.resourceRef = (PDFRef) obj9;
            }
        }
        Object obj10 = dict.lookupNF("/Parent");
        if (obj10 instanceof PDFRef) {
            this.parentRef = (PDFRef) obj10;
        }
        Object obj11 = dict.lookup("/StructParents");
        if (obj11 instanceof Integer) {
            this.structParents = ((Integer) obj11).intValue();
        }
        Object obj12 = dict.lookup("/Tabs");
        if ((obj12 instanceof String) && ((String) obj12).startsWith(Account.DIR_ROOT)) {
            this.tabs = (String) obj12;
        }
    }

    PDFRectangle readBox(PDFDict dict, String key) {
        Object obj = dict.lookup(key);
        if (!(obj instanceof PDFArray)) {
            return null;
        }
        PDFArray a = (PDFArray) obj;
        if (a.getLength() != 4) {
            return null;
        }
        Object obj2 = a.get(0);
        if (!(obj2 instanceof Number)) {
            return null;
        }
        int x1 = (int) (((Number) obj2).doubleValue() * 100.0d);
        Object obj3 = a.get(1);
        if (!(obj3 instanceof Number)) {
            return null;
        }
        int y1 = (int) (((Number) obj3).doubleValue() * 100.0d);
        Object obj4 = a.get(2);
        if (!(obj4 instanceof Number)) {
            return null;
        }
        int x2 = (int) (((Number) obj4).doubleValue() * 100.0d);
        Object obj5 = a.get(3);
        if (!(obj5 instanceof Number)) {
            return null;
        }
        int y2 = (int) (((Number) obj5).doubleValue() * 100.0d);
        if (x1 > x2) {
            x1 = x2;
            x2 = x1;
        }
        if (y1 > y2) {
            y1 = y2;
            y2 = y1;
        }
        return new PDFRectangle(x1, y1, x2, y2);
    }

    PDFRectangle getMediaBox() {
        return this.mediaBox;
    }

    PDFRectangle getCropBox() {
        return this.cropBox;
    }

    boolean isCropped() {
        return this.haveCropBox;
    }

    PDFRectangle getBleedBox() {
        return this.bleedBox;
    }

    PDFRectangle getTrimBox() {
        return this.trimBox;
    }

    PDFRectangle getArtBox() {
        return this.artBox;
    }

    int getRotate() {
        return this.rotate;
    }

    String getLastModified() {
        return this.lastModified;
    }

    PDFDict getBoxColorInfo() {
        return this.boxColorInfo;
    }

    PDFDict getGroup() {
        return this.group;
    }

    PDFStream getMetadata() {
        return this.metadata;
    }

    PDFDict getPieceInfo() {
        return this.pieceInfo;
    }

    PDFDict getSeparationInfo() {
        return this.separationInfo;
    }

    PDFDict getResourceDict() {
        return this.resources;
    }
}
