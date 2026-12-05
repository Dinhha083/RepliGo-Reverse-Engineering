package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.PDFDict;
import java.io.DataOutput;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class Appearance {
    PDFDict apDict;
    ParseObject down;
    ParseObject normal;
    ParseObject rollover;

    public Appearance(PDFDict dict) {
        Object obj;
        Object obj2;
        Object obj3;
        if (dict != null) {
            this.apDict = dict;
        }
        if (dict != null && (obj3 = dict.lookupNF("/N")) != null) {
            this.normal = ParseObject.createObject(obj3);
        }
        if (dict != null && (obj2 = dict.lookupNF("/R")) != null) {
            this.rollover = ParseObject.createObject(obj2);
        }
        if (dict != null && (obj = dict.lookupNF("/D")) != null) {
            this.down = ParseObject.createObject(obj);
        }
    }

    PDFDict getAppearanceDictionary() {
        return this.apDict;
    }

    ParseObject getNormal() {
        return this.normal;
    }

    ParseObject getRollover() {
        return this.rollover;
    }

    ParseObject getDown() {
        return this.down;
    }

    void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
        if (this.normal != null) {
            out.writeBytes("<</N ");
            this.normal.writePdf(out, ec);
        }
        if (this.rollover != null) {
            out.writeBytes(" /R ");
            this.rollover.writePdf(out, ec);
        }
        if (this.down != null) {
            out.writeBytes(" /D ");
            this.down.writePdf(out, ec);
        }
        out.writeBytes(" >>");
    }
}
