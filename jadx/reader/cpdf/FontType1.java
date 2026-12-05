package com.cerience.reader.cpdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFObject;
import com.cerience.reader.render.FontObj;
import com.dropbox.client2.exception.DropboxServerException;
import java.io.DataOutputStream;

/* JADX INFO: loaded from: classes.dex */
class FontType1 extends BaseFont {
    FontType1(String name, float size, int color, String encoding, CpdfRender pdfRender) {
        super(name, size, color, encoding, pdfRender);
    }

    FontType1(FontObj fontObj, CpdfRender pdfRender) {
        super(fontObj, pdfRender);
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    public int getNumRefs() {
        return 3;
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected void renderToStream(int index, DataOutputStream dos) throws Exception {
        PDFDict dict = null;
        if (index == 0) {
            dict = makeFontDict(2);
        } else if (index == 1) {
            dict = getAssociatedDict();
        }
        dos.writeBytes(Integer.toString(this.refs.get(index).getNum()));
        dos.write(32);
        dos.writeBytes(Integer.toString(this.refs.get(index).getGen()));
        dos.writeBytes(" obj\n");
        dos.writeBytes(dict.toString());
        dos.writeBytes("\nendobj\n");
    }

    PDFDict getAssociatedDict() {
        return makeDescriptorDict();
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected PDFDict makeFontDict(int objFormat) {
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/Font";
        dict.add("/Type", obj);
        obj.obj = "/Type1";
        dict.add("/Subtype", obj);
        obj.obj = Account.DIR_ROOT + getBaseFontName();
        dict.add("/BaseFont", obj);
        obj.obj = Account.DIR_ROOT + getRsrcName();
        dict.add("/Name", obj);
        Object encoding = getEncodingObject(objFormat);
        if (encoding != null) {
            appendToDict(dict, "/Encoding", encoding);
        }
        return dict;
    }

    protected Object getEncodingObject(int objFormat) {
        return "/WinAnsiEncoding";
    }

    private PDFDict makeDescriptorDict() {
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/FontDescriptor";
        dict.add("/Type", obj);
        obj.obj = Account.DIR_ROOT + getBaseFontName();
        dict.add("/FontName", obj);
        obj.obj = "/Normal";
        dict.add("/FontStretch", obj);
        obj.type = 6;
        obj.obj = "(Droid Sans Fallback)";
        dict.add("/FontFamily", obj);
        obj.type = 1;
        obj.intNum = 60;
        dict.add("/StemV", obj);
        obj.intNum = DropboxServerException._400_BAD_REQUEST;
        dict.add("/FontWeight", obj);
        obj.intNum = 32;
        dict.add("/Flags", obj);
        obj.intNum = -265;
        dict.add("/Descent", obj);
        obj.intNum = 1042;
        dict.add("/Ascent", obj);
        obj.intNum = 535;
        dict.add("/XHeight", obj);
        obj.intNum = 714;
        dict.add("/CapHeight", obj);
        obj.intNum = 0;
        dict.add("/ItalicAngle", obj);
        PDFArray array = new PDFArray(null);
        array.add(-207);
        array.add(-265);
        array.add(1218);
        array.add(1042);
        obj.type = 7;
        obj.obj = array;
        dict.add("/FontBBox", obj);
        return dict;
    }
}
