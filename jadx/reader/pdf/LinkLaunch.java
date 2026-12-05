package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class LinkLaunch extends LinkAction {
    private String fileName;
    private String params;

    LinkLaunch(PDFDict actionDict) throws SyntaxException {
        this.params = null;
        Object obj = actionDict.lookup("/F");
        if (obj != null) {
            this.fileName = LinkAction.getFileSpecName(obj);
            return;
        }
        Object obj2 = actionDict.lookup("/Unix");
        if (obj2 instanceof PDFDict) {
            PDFDict dict = (PDFDict) obj2;
            this.fileName = getFileSpecName(dict.lookup("/F"));
            Object obj3 = dict.lookup("/P");
            if (obj3 instanceof PDFString) {
                this.params = ((PDFString) obj3).getString();
                return;
            }
            return;
        }
        throw new SyntaxException("Bad launch-type link action");
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 3;
    }

    String getFileName() {
        return this.fileName;
    }

    String getParams() {
        return this.params;
    }
}
