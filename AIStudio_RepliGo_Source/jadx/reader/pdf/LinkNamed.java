package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
public class LinkNamed extends LinkAction {
    private String name;

    LinkNamed(Object nameObj) throws SyntaxException {
        if (!(nameObj instanceof String) || !((String) nameObj).startsWith(Account.DIR_ROOT)) {
            throw new SyntaxException("Illegal named-type link");
        }
        this.name = ((String) nameObj).substring(1);
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 5;
    }

    public String getName() {
        return this.name;
    }
}
