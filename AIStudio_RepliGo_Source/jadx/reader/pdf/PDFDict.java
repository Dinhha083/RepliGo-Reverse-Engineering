package com.cerience.reader.pdf;

import com.cerience.reader.render.RenderObj;
import java.util.Enumeration;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public class PDFDict extends Hashtable {
    private static final long serialVersionUID = 1;
    private XRef xref;

    public PDFDict(XRef xrefA) {
        super(8);
        this.xref = xrefA;
    }

    public void add(String key, PDFObject val) {
        if (key != null && val.type != 14) {
            if (val.type == 2) {
                put(key, new Float(val.floatNum));
            } else if (val.type == 1) {
                put(key, new Integer(val.intNum));
            } else {
                put(key, val.obj);
            }
        }
    }

    void add(String key, Object val) {
        if (key != null && val != null) {
            put(key, val);
        }
    }

    /* JADX INFO: renamed from: is */
    boolean m3is(String type) {
        return get("/Type") == type;
    }

    public Object lookup(String key) {
        Object obj = get(key);
        if (obj instanceof PDFRef) {
            return this.xref.fetch((PDFRef) obj);
        }
        return obj;
    }

    public Object lookupNF(String key) {
        return get(key);
    }

    void setXRef(XRef xrefA) {
        this.xref = xrefA;
    }

    public XRef getXRef() {
        return this.xref;
    }

    @Override // java.util.Hashtable
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("<<");
        Enumeration keys = keys();
        while (keys.hasMoreElements()) {
            String key = (String) keys.nextElement();
            sb.append(key);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(lookupNF(key));
        }
        sb.append(">>");
        return sb.toString();
    }
}
