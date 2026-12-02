package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.PDFRef;

/* JADX INFO: loaded from: classes.dex */
public class PdfFieldBtn extends PdfField {
    PdfFieldBtn(PDFRef refA, int type, PdfField parentA) {
        super(refA, type, parentA);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public PdfField.FieldValue getValue() {
        PdfField.FieldValue fv = super.getValue();
        return fv;
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean isPushButton() {
        return getType() == 1 && flagIsSet(65536);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean isCheckBox() {
        return getType() == 1 && flagIsClear(65536) && flagIsClear(32768);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean isRadioButton() {
        return getType() == 1 && flagIsClear(65536) && flagIsSet(32768);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean isRadiosInUnison() {
        return flagIsSet(33554432);
    }
}
