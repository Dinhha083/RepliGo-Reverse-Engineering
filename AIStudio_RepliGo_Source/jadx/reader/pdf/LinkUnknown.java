package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class LinkUnknown extends LinkAction {
    private String action;

    LinkUnknown(String actionA) {
        this.action = actionA;
    }

    @Override // com.cerience.reader.pdf.LinkAction
    public int getKind() {
        return 7;
    }

    public String getAction() {
        return this.action;
    }
}
