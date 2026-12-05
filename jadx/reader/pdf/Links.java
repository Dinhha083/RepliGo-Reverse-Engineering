package com.cerience.reader.pdf;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class Links {
    private Vector<Link> links = new Vector<>();

    Links(Object annots, String baseURI) {
        if (annots instanceof PDFArray) {
            PDFArray a = (PDFArray) annots;
            for (int i = 0; i < a.getLength(); i++) {
                Object obj = a.get(i);
                if (obj instanceof PDFDict) {
                    PDFDict dict = (PDFDict) obj;
                    if (dict.lookup("/Subtype") == "/Link") {
                        try {
                            this.links.addElement(new Link(dict, baseURI));
                        } catch (SyntaxException exc) {
                            PDFError.error(-1, exc.getMessage());
                        }
                    }
                }
            }
        }
    }

    public int getNumLinks() {
        return this.links.size();
    }

    public Link getLink(int i) {
        return this.links.elementAt(i);
    }

    LinkAction find(int x, int y) {
        for (int i = 0; i < this.links.size(); i++) {
            Link link = this.links.elementAt(i);
            if (link.inRect(x, y)) {
                return link.getAction();
            }
        }
        return null;
    }

    boolean onLink(int x, int y) {
        for (int i = 0; i < this.links.size(); i++) {
            Link link = this.links.elementAt(i);
            if (link.inRect(x, y)) {
                return true;
            }
        }
        return false;
    }
}
