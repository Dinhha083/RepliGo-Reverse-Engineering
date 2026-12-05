package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class LinkDest {
    static final int destFit = 2;
    static final int destFitB = 6;
    static final int destFitBH = 7;
    static final int destFitBV = 8;
    static final int destFitH = 3;
    static final int destFitR = 5;
    static final int destFitV = 4;
    static final int destXYZ = 1;
    private float bottom;
    private boolean changeLeft;
    private boolean changeTop;
    private boolean changeZoom;
    private int kind;
    private float left;
    private int pageNum;
    private PDFRef pageRef;
    private float right;
    private float top;
    private float zoom;

    LinkDest(PDFArray a) throws SyntaxException {
        Object obj2;
        Object obj3;
        this.pageRef = null;
        this.pageNum = 0;
        this.zoom = 0.0f;
        this.top = 0.0f;
        this.right = 0.0f;
        this.bottom = 0.0f;
        this.left = 0.0f;
        if (a.getLength() < 2) {
            throw new SyntaxException("Annotation destination array is too short");
        }
        Object obj1 = a.getNF(0);
        if (obj1 instanceof Integer) {
            this.pageNum = ((Integer) obj1).intValue() + 1;
        } else if (obj1 instanceof PDFRef) {
            this.pageRef = (PDFRef) obj1;
        } else {
            throw new SyntaxException("Bad annotation destination");
        }
        Object obj4 = a.get(1);
        if (obj4 == "/XYZ") {
            this.kind = 1;
            if (a.getLength() < 3 || (obj2 = a.get(2)) == null) {
                this.changeLeft = false;
            } else if (obj2 instanceof Number) {
                this.changeLeft = true;
                this.left = ((Number) obj2).floatValue();
            } else {
                throw new SyntaxException("Bad annotation destination position");
            }
            if (a.getLength() < 4 || (obj3 = a.get(3)) == null) {
                this.changeTop = false;
            } else if (obj3 instanceof Number) {
                this.changeTop = true;
                this.top = ((Number) obj3).floatValue();
            } else {
                throw new SyntaxException("Bad annotation destination position");
            }
            if (a.getLength() < 5) {
                this.changeZoom = false;
                return;
            }
            Object obj5 = a.get(4);
            if (obj5 == null) {
                this.changeZoom = false;
                return;
            } else {
                if (obj5 instanceof Number) {
                    this.changeZoom = true;
                    this.zoom = ((Number) obj5).floatValue();
                    return;
                }
                throw new SyntaxException("Bad annotation destination position");
            }
        }
        if (obj4 == "/Fit") {
            if (a.getLength() < 2) {
                throw new SyntaxException("Annotation destination array is too short");
            }
            this.kind = 2;
            return;
        }
        if (obj4 == "/FitH") {
            if (a.getLength() < 3) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            }
            this.kind = 3;
            Object obj6 = a.get(2);
            if (!(obj6 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
                return;
            } else {
                this.top = ((Number) obj6).floatValue();
                return;
            }
        }
        if (obj4 == "/FitV") {
            if (a.getLength() < 3) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            }
            this.kind = 4;
            Object obj7 = a.get(2);
            if (!(obj7 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
                return;
            } else {
                this.left = ((Number) obj7).floatValue();
                return;
            }
        }
        if (obj4 == "/FitR") {
            if (a.getLength() < 6) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            }
            this.kind = 5;
            Object obj8 = a.get(2);
            if (!(obj8 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            } else {
                this.left = ((Number) obj8).floatValue();
            }
            Object obj9 = a.get(3);
            if (!(obj9 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            } else {
                this.bottom = ((Number) obj9).floatValue();
            }
            Object obj10 = a.get(4);
            if (!(obj10 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            } else {
                this.right = ((Number) obj10).floatValue();
            }
            Object obj11 = a.get(5);
            if (!(obj11 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
                return;
            } else {
                this.top = ((Number) obj11).floatValue();
                return;
            }
        }
        if (obj4 == "/FitB") {
            if (a.getLength() < 2) {
                throw new SyntaxException("Annotation destination array is too short");
            }
            this.kind = 6;
            return;
        }
        if (obj4 == "/FitBH") {
            if (a.getLength() < 3) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            }
            this.kind = 7;
            Object obj12 = a.get(2);
            if (!(obj12 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
                return;
            } else {
                this.top = ((Number) obj12).floatValue();
                return;
            }
        }
        if (obj4 == "/FitBV") {
            if (a.getLength() < 3) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
            }
            this.kind = 8;
            Object obj13 = a.get(2);
            if (!(obj13 instanceof Number)) {
                PDFError.error(-1, "Bad annotation destination position");
                this.kind = 2;
                return;
            } else {
                this.left = ((Number) obj13).floatValue();
                return;
            }
        }
        throw new SyntaxException("Unknown annotation destination type");
    }

    int getKind() {
        return this.kind;
    }

    public boolean isPageRef() {
        return this.pageRef != null;
    }

    public int getPageNum() {
        return this.pageNum;
    }

    public PDFRef getPageRef() {
        return this.pageRef;
    }

    public float getLeft() {
        return this.left;
    }

    float getBottom() {
        return this.bottom;
    }

    float getRight() {
        return this.right;
    }

    public float getTop() {
        return this.top;
    }

    float getZoom() {
        return this.zoom;
    }

    boolean getChangeLeft() {
        return this.changeLeft;
    }

    public boolean getChangeTop() {
        return this.changeTop;
    }

    boolean getChangeZoom() {
        return this.changeZoom;
    }
}
