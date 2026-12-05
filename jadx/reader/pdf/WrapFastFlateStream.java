package com.cerience.reader.pdf;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class WrapFastFlateStream extends PDFStream {
    ByteArrayInputStream bais;
    PDFDict dict;

    /* JADX INFO: renamed from: s */
    FastFlateStream f159s;
    byte[] streamData;

    public WrapFastFlateStream(FastFlateStream str) {
        this.f159s = str;
        this.dict = new PDFDict(this.f159s.getDict().getXRef());
        for (Object key : this.f159s.getDict().keySet()) {
            this.dict.put(key, this.f159s.getDict().get(key));
        }
    }

    private void inflate() {
        try {
            byte[] buf = new byte[64];
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            this.f159s.reset();
            while (true) {
                int len = this.f159s.read(buf, 0, buf.length);
                if (len > 0) {
                    baos.write(buf, 0, len);
                } else {
                    baos.flush();
                    baos.close();
                    this.streamData = new byte[baos.size()];
                    System.arraycopy(baos.toByteArray(), 0, this.streamData, 0, baos.size());
                    this.bais = new ByteArrayInputStream(this.streamData);
                    this.dict.put("/Length", Integer.valueOf(this.streamData.length));
                    return;
                }
            }
        } catch (IOException e) {
        }
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getLength() {
        if (this.streamData == null) {
            inflate();
        }
        if (this.streamData == null) {
            return 0;
        }
        return this.streamData.length;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] b, int off, int len) throws IOException {
        if (this.streamData == null) {
            inflate();
        }
        if (this.streamData == null) {
            return 0;
        }
        return this.bais.read(b, off, len);
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public PDFDict getDict() {
        if (this.streamData == null) {
            inflate();
        }
        return this.dict;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    BaseStream getBaseStream() {
        return this.f159s.getBaseStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        return this.f159s.getChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getPos() {
        return this.f159s.getPos();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    PDFStream getUndecodedStream() {
        return this.f159s.getUndecodedStream();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.f159s.isBinary();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        return this.f159s.lookChar();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.f159s.reset();
    }

    @Override // com.cerience.reader.pdf.PDFStream
    void setPos(int pos, int dir) {
        this.f159s.setPos(pos, dir);
    }
}
