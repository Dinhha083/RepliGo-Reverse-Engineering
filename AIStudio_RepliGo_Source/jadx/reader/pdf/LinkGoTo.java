package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
public class LinkGoTo extends LinkAction {
    private LinkDest dest;
    private String namedDest;

    LinkGoTo(Object destObj) throws SyntaxException {
        this.dest = null;
        this.namedDest = null;
        if ((destObj instanceof String) && ((String) destObj).startsWith(Account.DIR_ROOT)) {
            this.namedDest = ((String) destObj).substring(1);
        } else if (destObj instanceof PDFString) {
            this.namedDest = ((PDFString) destObj).getString();
        } else {
            if (destObj instanceof PDFArray) {
                this.dest = new LinkDest((PDFArray) destObj);
                return;
            }
            throw new SyntaxException("Illegal annotation destination");
        }
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 1;
    }

    public LinkDest getDest() {
        return this.dest;
    }

    public String getNamedDest() {
        return this.namedDest;
    }
}
