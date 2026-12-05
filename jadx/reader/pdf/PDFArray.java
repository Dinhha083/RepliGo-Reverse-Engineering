package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.render.RenderObj;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PDFArray {

    /* JADX INFO: renamed from: v */
    private Vector<Object> f148v = new Vector<>(4);
    private XRef xref;

    public PDFArray(XRef xrefA) {
        this.xref = xrefA;
    }

    public int getLength() {
        return this.f148v.size();
    }

    public void add(Object elem) {
        this.f148v.addElement(elem);
    }

    public Object get(int i) {
        if (i < 0 || i >= this.f148v.size()) {
            return null;
        }
        Object obj = this.f148v.elementAt(i);
        if (obj instanceof PDFRef) {
            return this.xref.fetch((PDFRef) obj);
        }
        return obj;
    }

    public Object getNF(int i) {
        if (i < 0 || i >= this.f148v.size()) {
            return null;
        }
        return this.f148v.elementAt(i);
    }

    Object getFast(int i) {
        return this.f148v.elementAt(i);
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append('[');
        boolean firstItem = true;
        Enumeration<Object> en = this.f148v.elements();
        while (en.hasMoreElements()) {
            Object elem = en.nextElement();
            String s = elem.toString();
            if (!firstItem && !s.startsWith(Account.DIR_ROOT) && !s.startsWith("<")) {
                sb.append(RenderObj.RO_LINECAPSQUARE);
            }
            sb.append(s);
            firstItem = false;
        }
        sb.append(']');
        return sb.toString();
    }
}
