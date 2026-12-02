package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class DamagedException extends PDFException {
    private static final long serialVersionUID = 1;

    DamagedException() {
        super("PDF file is damaged and couldn't be repaired");
    }
}
