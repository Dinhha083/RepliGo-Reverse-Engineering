package com.cerience.reader.pdf;

import java.io.IOException;
import java.io.RandomAccessFile;

/* JADX INFO: loaded from: classes.dex */
class FileGetCharFunc extends GetCharFunc {

    /* JADX INFO: renamed from: f */
    private RandomAccessFile f54f;

    FileGetCharFunc(RandomAccessFile fA) {
        this.f54f = fA;
    }

    @Override // com.cerience.reader.pdf.GetCharFunc
    int getChar() {
        try {
            return this.f54f.read();
        } catch (IOException exc) {
            throw new PDFIOException(exc.getMessage());
        }
    }
}
