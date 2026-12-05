package com.cerience.reader.cpdf;

import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public abstract class AnnotRenderer {
    PdfAnnot annot;

    protected abstract void renderAppearanceStream(DataOutputStream dataOutputStream) throws Exception;

    public abstract Vector<RenderObj> renderToObjects(XYRect xYRect, int i, boolean z);

    static AnnotRenderer createInstance(PdfAnnot annot) {
        if (annot instanceof PdfTextBoxAnnot) {
            return new TextBoxRenderer(annot);
        }
        if (annot instanceof PdfDrawingAnnot) {
            return new DrawingRenderer(annot);
        }
        return null;
    }

    AnnotRenderer(PdfAnnot annot) {
        this.annot = annot;
    }

    public byte[] renderToStream(XYRect userRect) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            renderAppearanceStream(dos);
            dos.flush();
            dos.close();
            byte[] result = baos.toByteArray();
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}
