package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
public class LinkURI extends LinkAction {
    private String uri;

    LinkURI(Object uriObj, String baseURI) throws SyntaxException {
        if (!(uriObj instanceof PDFString)) {
            throw new SyntaxException("Illegal URI-type link");
        }
        String s = ((PDFString) uriObj).getString();
        if (baseURI != null && baseURI.length() > 0) {
            int i = 0;
            while (i < s.length() && s.charAt(i) != ':' && s.charAt(i) != '/') {
                i++;
            }
            if (i == s.length() || s.charAt(i) == '/') {
                if (baseURI.endsWith(Account.DIR_ROOT) || baseURI.endsWith("?")) {
                    if (s.startsWith(Account.DIR_ROOT)) {
                        this.uri = String.valueOf(baseURI) + s.substring(1);
                        return;
                    } else {
                        this.uri = String.valueOf(baseURI) + s;
                        return;
                    }
                }
                if (s.startsWith(Account.DIR_ROOT)) {
                    this.uri = String.valueOf(baseURI) + s;
                    return;
                } else {
                    this.uri = String.valueOf(baseURI) + Account.DIR_ROOT + s;
                    return;
                }
            }
            this.uri = s;
            return;
        }
        this.uri = s;
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 4;
    }

    public String getURI() {
        return this.uri;
    }
}
