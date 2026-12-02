package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class Link {
    LinkAction action;

    /* JADX INFO: renamed from: x1 */
    private float f143x1;

    /* JADX INFO: renamed from: x2 */
    private float f144x2;

    /* JADX INFO: renamed from: y1 */
    private float f145y1;

    /* JADX INFO: renamed from: y2 */
    private float f146y2;

    Link(PDFDict dict, String baseURI) throws SyntaxException {
        Object obj = dict.lookup("/Rect");
        if (!(obj instanceof PDFArray)) {
            throw new SyntaxException("Annotation rectangle is wrong type");
        }
        PDFArray a = (PDFArray) obj;
        Object obj2 = a.get(0);
        if (!(obj2 instanceof Number)) {
            throw new SyntaxException("Bad annotation rectangle");
        }
        this.f143x1 = ((Number) obj2).floatValue();
        Object obj3 = a.get(1);
        if (!(obj3 instanceof Number)) {
            throw new SyntaxException("Bad annotation rectangle");
        }
        this.f145y1 = ((Number) obj3).floatValue();
        Object obj4 = a.get(2);
        if (!(obj4 instanceof Number)) {
            throw new SyntaxException("Bad annotation rectangle");
        }
        this.f144x2 = ((Number) obj4).floatValue();
        Object obj5 = a.get(3);
        if (!(obj5 instanceof Number)) {
            throw new SyntaxException("Bad annotation rectangle");
        }
        this.f146y2 = ((Number) obj5).floatValue();
        if (this.f143x1 > this.f144x2) {
            float t = this.f143x1;
            this.f143x1 = this.f144x2;
            this.f144x2 = t;
        }
        if (this.f145y1 > this.f146y2) {
            float t2 = this.f145y1;
            this.f145y1 = this.f146y2;
            this.f146y2 = t2;
        }
        Object obj6 = dict.lookup("/Dest");
        if (obj6 != null) {
            this.action = LinkAction.parseDest(obj6);
            return;
        }
        Object obj7 = dict.lookup("/A");
        if (obj7 != null) {
            this.action = LinkAction.parseAction(obj7, baseURI);
            return;
        }
        throw new SyntaxException("Missing link action");
    }

    boolean inRect(float x, float y) {
        return this.f143x1 <= x && x <= this.f144x2 && this.f145y1 <= y && y <= this.f146y2;
    }

    public LinkAction getAction() {
        return this.action;
    }

    public float getX1() {
        return this.f143x1;
    }

    public float getY1() {
        return this.f145y1;
    }

    public float getX2() {
        return this.f144x2;
    }

    public float getY2() {
        return this.f146y2;
    }
}
