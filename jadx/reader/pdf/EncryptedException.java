package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class EncryptedException extends PDFException {
    private static final long serialVersionUID = 1;

    EncryptedException() {
        super("PDF file is encrypted and password is incorrect or not given");
    }
}
