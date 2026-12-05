package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.XRef;
import java.io.ByteArrayOutputStream;
import java.io.DataOutput;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class EncryptionContext {
    private int _gen;
    private int _num;
    private XRef _xref;

    EncryptionContext(XRef xref, int objNum, int objGen) {
        this._xref = xref;
        this._num = objNum;
        this._gen = objGen;
    }

    public XRef getXRef() {
        return this._xref;
    }

    public boolean isEncrypting() {
        return this._xref.isEncrypted();
    }

    public byte[] encryptData(byte[] data) {
        return this._xref.encryptData(data, this._num, this._gen);
    }

    public void writePdfString(String str, DataOutput out) throws IOException {
        byte[] parens = {40, 41};
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(parens[0]);
            byte[] encodedData = this._xref.encodeText(str, this._num, this._gen);
            baos.write(encodedData);
            baos.write(parens[1]);
            byte[] dataOut = baos.toByteArray();
            out.write(dataOut);
        } catch (IOException e) {
            out.write(parens);
        }
    }

    public void writePdfLongDate(long date, DataOutput out) throws IOException {
        byte[] parens = {40, 41};
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            String str = PdfUtils.longToPdfDate(date);
            baos.write(parens[0]);
            if (this._xref.isEncrypted()) {
                byte[] encodedData = this._xref.encodeText(str, this._num, this._gen);
                baos.write(encodedData);
            } else {
                baos.write(str.getBytes());
            }
            baos.write(parens[1]);
            byte[] dataOut = baos.toByteArray();
            out.write(dataOut);
        } catch (IOException e) {
            out.write(parens);
        }
    }
}
