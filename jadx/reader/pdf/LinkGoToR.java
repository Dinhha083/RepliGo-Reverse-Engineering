package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
class LinkGoToR extends LinkAction {
    private LinkDest dest;
    private String fileName;
    private String namedDest;

    LinkGoToR(Object fileSpecObj, Object destObj) throws SyntaxException {
        this.dest = null;
        this.namedDest = null;
        this.fileName = LinkAction.getFileSpecName(fileSpecObj);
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
        return 2;
    }

    String getFileName() {
        return this.fileName;
    }

    LinkDest getDest() {
        return this.dest;
    }

    String getNamedDest() {
        return this.namedDest;
    }
}
