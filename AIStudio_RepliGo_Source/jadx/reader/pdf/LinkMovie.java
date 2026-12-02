package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class LinkMovie extends LinkAction {
    private PDFRef annotRef;
    private String title;

    LinkMovie(Object annotObj, Object titleObj) throws SyntaxException {
        this.annotRef = null;
        this.title = null;
        if (annotObj instanceof PDFRef) {
            this.annotRef = (PDFRef) annotObj;
        } else {
            if (titleObj instanceof PDFString) {
                this.title = ((PDFString) titleObj).getString();
                return;
            }
            throw new SyntaxException("Movie action is missing both the Annot and T keys");
        }
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 6;
    }

    boolean hasAnnotRef() {
        return this.annotRef != null;
    }

    PDFRef getAnnotRef() {
        return this.annotRef;
    }

    String getTitle() {
        return this.title;
    }
}
