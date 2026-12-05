package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFString;

/* JADX INFO: loaded from: classes.dex */
class PdfFieldCh extends PdfField {
    PdfFieldCh(PDFRef refA, int type, PdfField parentA) {
        super(refA, type, parentA);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    PdfField.FieldValue parseDictionaryValue(Object obj) {
        if (obj instanceof PDFArray) {
            PDFArray array = (PDFArray) obj;
            String[] strArray = new String[array.getLength()];
            for (int i = 0; i < strArray.length; i++) {
                Object str = array.get(i);
                if (str instanceof String) {
                    strArray[i] = (String) array.get(i);
                } else if (str instanceof PDFString) {
                    strArray[i] = ((PDFString) str).getString();
                }
            }
            PdfField.FieldValue result = new PdfField.FieldValue(strArray);
            return result;
        }
        PdfField.FieldValue result2 = super.parseDictionaryValue(obj);
        return result2;
    }

    @Override // com.cerience.reader.cpdf.PdfField
    String[] parseOptArray(PDFArray optValue) {
        if (optValue == null || optValue.getLength() == 0) {
            return null;
        }
        String[] array = new String[optValue.getLength()];
        for (int i = 0; i < optValue.getLength(); i++) {
            Object optVal = optValue.get(i);
            if (optVal instanceof PDFString) {
                array[i] = ((PDFString) optVal).getString();
            } else if (optVal instanceof PDFArray) {
                array[i] = ((PDFString) ((PDFArray) optVal).get(1)).getString();
            }
        }
        return array;
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean hasDropDown() {
        return getType() == 3 && flagIsSet(131072);
    }

    @Override // com.cerience.reader.cpdf.PdfField
    public boolean isMultiSelect() {
        return flagIsSet(2097152);
    }
}
