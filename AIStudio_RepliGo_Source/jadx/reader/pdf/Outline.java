package com.cerience.reader.pdf;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class Outline {
    private Vector<OutlineItem> items;

    Outline(Object outlineObj, XRef xref) {
        this.items = null;
        if (outlineObj instanceof PDFDict) {
            this.items = OutlineItem.readItemList(((PDFDict) outlineObj).lookupNF("/First"), ((PDFDict) outlineObj).lookupNF("/Last"), xref);
        }
    }

    Vector<OutlineItem> getItems() {
        return this.items;
    }
}
