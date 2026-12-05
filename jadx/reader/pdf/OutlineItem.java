package com.cerience.reader.pdf;

import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class OutlineItem {
    private LinkAction action;
    private Object firstRef;
    private Vector<OutlineItem> kids = null;
    private Object lastRef;
    private Object nextRef;
    private boolean startsOpen;
    private String title;
    private XRef xref;

    OutlineItem(PDFDict dict, XRef xrefA) throws SyntaxException {
        this.xref = xrefA;
        this.title = null;
        this.action = null;
        Object obj1 = dict.lookup("/Title");
        if (obj1 instanceof PDFString) {
            String s = ((PDFString) obj1).getString();
            StringBuffer buf = new StringBuffer();
            if (s.startsWith("þÿ")) {
                int titleLen = (s.length() - 2) / 2;
                for (int i = 0; i < titleLen; i++) {
                    buf.append((char) (((s.charAt((i * 2) + 2) & 255) << 8) | (s.charAt((i * 2) + 3) & 255)));
                }
            } else {
                int titleLen2 = s.length();
                for (int i2 = 0; i2 < titleLen2; i2++) {
                    buf.append((char) PDFDocEncoding.enc[s.charAt(i2) & 255]);
                }
            }
            this.title = buf.toString();
        } else {
            this.title = StringUtils.EMPTY;
        }
        Object obj2 = dict.lookup("/Dest");
        if (obj2 != null) {
            this.action = LinkAction.parseDest(obj2);
        } else {
            Object obj3 = dict.lookup("/A");
            if (obj3 != null) {
                this.action = LinkAction.parseAction(obj3, null);
            }
        }
        this.firstRef = dict.lookupNF("/First");
        this.lastRef = dict.lookupNF("/Last");
        this.nextRef = dict.lookupNF("/Next");
        this.startsOpen = false;
        Object obj4 = dict.lookup("/Count");
        if ((obj4 instanceof Integer) && ((Integer) obj4).intValue() > 0) {
            this.startsOpen = true;
        }
    }

    static Vector<OutlineItem> readItemList(Object firstItemRef, Object lastItemRef, XRef xrefA) {
        Vector<OutlineItem> items = new Vector<>();
        Object p = firstItemRef;
        while (p instanceof PDFRef) {
            Object obj = xrefA.fetch((PDFRef) p);
            if (!(obj instanceof PDFDict)) {
                break;
            }
            try {
                OutlineItem item = new OutlineItem((PDFDict) obj, xrefA);
                items.add(item);
                if (((PDFRef) p).equals((PDFRef) lastItemRef)) {
                    break;
                }
                p = item.nextRef;
            } catch (SyntaxException exc) {
                PDFError.error(-1, exc.getMessage());
            }
        }
        return items;
    }

    public void open() {
        if (this.kids == null) {
            this.kids = readItemList(this.firstRef, this.lastRef, this.xref);
        }
    }

    public void close() {
        this.kids = null;
    }

    public String getTitle() {
        return this.title;
    }

    public LinkAction getAction() {
        return this.action;
    }

    boolean isOpen() {
        return this.startsOpen;
    }

    public boolean hasKids() {
        return this.firstRef instanceof PDFRef;
    }

    public Vector<OutlineItem> getKids() {
        return this.kids;
    }
}
