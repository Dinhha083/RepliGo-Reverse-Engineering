package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class Parser {
    private boolean allowStreams;
    private Lexer lexer;
    private XRef xref;
    private int inlineImg = 0;
    private PDFObject buf1 = new PDFObject();
    private PDFObject buf2 = new PDFObject();

    Parser(XRef xrefA, Lexer lexerA, boolean allowStreamsA) {
        this.xref = xrefA;
        this.lexer = lexerA;
        this.allowStreams = allowStreamsA;
        this.lexer.getObj(this.buf1);
        this.lexer.getObj(this.buf2);
    }

    void close() {
        this.lexer.close();
    }

    void getObj(PDFObject pdfObj) {
        getObj(pdfObj, null, 0, 0, 0, 0);
    }

    void getObj(PDFObject pdfObj, byte[] fileKey, int encAlgorithm, int keyLength, int objNum, int objGen) {
        if (this.inlineImg == 2) {
            this.lexer.getObj(this.buf1);
            this.lexer.getObj(this.buf2);
            this.inlineImg = 0;
        }
        if (this.buf1.type == 2) {
            pdfObj.type = 2;
            pdfObj.floatNum = this.buf1.floatNum;
            shift();
            return;
        }
        if (this.buf1.type == 5) {
            if (this.buf1.obj == "[") {
                shift();
                PDFArray a = new PDFArray(this.xref);
                while (this.buf1.type != 12 && (this.buf1.type != 5 || this.buf1.obj != "]")) {
                    a.add(getObj(fileKey, encAlgorithm, keyLength, objNum, objGen));
                }
                if (this.buf1.type == 12) {
                    PDFError.error(getPos(), "End of file inside arrray");
                }
                shift();
                pdfObj.type = 7;
                pdfObj.obj = a;
                return;
            }
            if (this.buf1.obj == "<<") {
                shift();
                PDFDict dict = new PDFDict(this.xref);
                while (this.buf1.type != 12 && (this.buf1.type != 5 || this.buf1.obj != ">>")) {
                    if (this.buf1.type != 4) {
                        PDFError.error(getPos(), "Dictionary key must be a name object");
                        shift();
                    } else {
                        String key = (String) this.buf1.obj;
                        shift();
                        if (this.buf1.type == 12 || this.buf1.type == 13) {
                            break;
                        }
                        getObj(pdfObj, fileKey, encAlgorithm, keyLength, objNum, objGen);
                        dict.add(key, pdfObj);
                    }
                }
                if (this.buf1.type == 12) {
                    PDFError.error(getPos(), "End of file inside dictionary");
                }
                if (this.allowStreams && this.buf2.type == 5 && this.buf2.obj == "stream") {
                    PDFStream str = makeStream(dict, fileKey, encAlgorithm, keyLength, objNum, objGen);
                    if (str != null) {
                        pdfObj.type = 9;
                        pdfObj.obj = str;
                        return;
                    } else {
                        pdfObj.type = 13;
                        return;
                    }
                }
                shift();
                pdfObj.type = 8;
                pdfObj.obj = dict;
                return;
            }
            pdfObj.type = 5;
            pdfObj.obj = this.buf1.obj;
            shift();
            return;
        }
        if (this.buf1.type == 1) {
            int num = this.buf1.intNum;
            shift();
            if (this.buf1.type == 1 && this.buf2.type == 5 && this.buf2.obj == "R") {
                pdfObj.type = 10;
                pdfObj.obj = new PDFRef(num, this.buf1.intNum);
                shift();
                shift();
                return;
            }
            pdfObj.type = 1;
            pdfObj.intNum = num;
            pdfObj.floatNum = num;
            return;
        }
        if (this.buf1.type == 6 && fileKey != null) {
            String s = ((PDFString) this.buf1.obj).getString();
            byte[] inBuf = new byte[s.length()];
            for (int i = 0; i < s.length(); i++) {
                inBuf[i] = (byte) s.charAt(i);
            }
            DecryptStream decrypt = new DecryptStream(new MemStream(inBuf, 0, s.length(), null), fileKey, encAlgorithm, keyLength, objNum, objGen);
            decrypt.reset();
            StringBuffer strBuf = new StringBuffer();
            while (true) {
                int c = decrypt.getChar();
                if (c != -1) {
                    strBuf.append((char) c);
                } else {
                    pdfObj.type = 6;
                    pdfObj.obj = new PDFString(strBuf);
                    shift();
                    return;
                }
            }
        } else {
            pdfObj.type = this.buf1.type;
            pdfObj.obj = this.buf1.obj;
            shift();
        }
    }

    Object getObj() {
        return getObj(null, 0, 0, 0, 0);
    }

    Object getObj(byte[] fileKey, int encAlgorithm, int keyLength, int objNum, int objGen) {
        if (this.inlineImg == 2) {
            this.lexer.getObj(this.buf1);
            this.lexer.getObj(this.buf2);
            this.inlineImg = 0;
        }
        if (this.buf1.type == 2) {
            Float obj = new Float(this.buf1.floatNum);
            shift();
            return obj;
        }
        if (this.buf1.type == 5) {
            if (this.buf1.obj == "[") {
                shift();
                PDFArray a = new PDFArray(this.xref);
                while (this.buf1.type != 12 && (this.buf1.type != 5 || this.buf1.obj != "]")) {
                    a.add(getObj(fileKey, encAlgorithm, keyLength, objNum, objGen));
                }
                if (this.buf1.type == 12) {
                    PDFError.error(getPos(), "End of file inside arrray");
                }
                shift();
                return a;
            }
            if (this.buf1.obj == "<<") {
                shift();
                PDFDict dict = new PDFDict(this.xref);
                while (this.buf1.type != 12 && (this.buf1.type != 5 || this.buf1.obj != ">>")) {
                    if (this.buf1.type != 4) {
                        PDFError.error(getPos(), "Dictionary key must be a name object");
                        shift();
                    } else {
                        String key = (String) this.buf1.obj;
                        shift();
                        if (this.buf1.type == 12 || this.buf1.type == 13) {
                            break;
                        }
                        dict.add(key, getObj(fileKey, encAlgorithm, keyLength, objNum, objGen));
                    }
                }
                if (this.buf1.type == 12) {
                    PDFError.error(getPos(), "End of file inside dictionary");
                }
                if (this.allowStreams && this.buf2.type == 5 && this.buf2.obj == "stream") {
                    PDFStream str = makeStream(dict, fileKey, encAlgorithm, keyLength, objNum, objGen);
                    if (str != null) {
                        return str;
                    }
                    return ErrorObj.error;
                }
                shift();
                return dict;
            }
            Object obj2 = this.buf1.obj;
            shift();
            return obj2;
        }
        if (this.buf1.type == 1) {
            int num = this.buf1.intNum;
            shift();
            if (this.buf1.type == 1 && this.buf2.type == 5 && this.buf2.obj == "R") {
                PDFRef pDFRef = new PDFRef(num, this.buf1.intNum);
                shift();
                shift();
                return pDFRef;
            }
            return new Integer(num);
        }
        if (this.buf1.type == 6 && fileKey != null) {
            String s = ((PDFString) this.buf1.obj).getString();
            byte[] inBuf = new byte[s.length()];
            for (int i = 0; i < s.length(); i++) {
                inBuf[i] = (byte) s.charAt(i);
            }
            DecryptStream decrypt = new DecryptStream(new MemStream(inBuf, 0, s.length(), null), fileKey, encAlgorithm, keyLength, objNum, objGen);
            decrypt.reset();
            StringBuffer strBuf = new StringBuffer();
            while (true) {
                int c = decrypt.getChar();
                if (c != -1) {
                    strBuf.append((char) c);
                } else {
                    PDFString pDFString = new PDFString(strBuf);
                    shift();
                    return pDFString;
                }
            }
        } else {
            Object obj3 = this.buf1.obj;
            shift();
            return obj3;
        }
    }

    private PDFStream makeStream(PDFDict dict, byte[] fileKey, int encAlgorithm, int keyLength, int objNum, int objGen) {
        int endPos;
        this.lexer.skipToNextLine();
        int pos = this.lexer.getPos();
        Object obj = dict.lookup("/Length");
        if (obj instanceof Integer) {
            int length = ((Integer) obj).intValue();
            if (this.xref != null && (endPos = this.xref.getStreamEnd(pos)) != 0) {
                length = endPos - pos;
            }
            if (this.lexer.getStream() == null) {
                return null;
            }
            BaseStream baseStr = this.lexer.getStream().getBaseStream();
            this.lexer.setPos(pos + length);
            shift();
            shift();
            if (this.buf1.type == 5 && this.buf1.obj == "endstream") {
                shift();
            } else {
                PDFError.error(getPos(), "Missing 'endstream'");
                length += 5000;
            }
            PDFStream str = baseStr.makeSubStream(pos, true, length, dict);
            return (fileKey != null ? new DecryptStream(str, fileKey, encAlgorithm, keyLength, objNum, objGen) : str).addFilters(dict);
        }
        PDFError.error(getPos(), "Bad 'Length' attribute in stream");
        return null;
    }

    private void shift() {
        if (this.inlineImg > 0) {
            if (this.inlineImg < 2) {
                this.inlineImg++;
                PDFObject temp = this.buf1;
                this.buf1 = this.buf2;
                this.buf2 = temp;
                this.buf2.type = 14;
                return;
            }
            this.inlineImg = 0;
            PDFObject temp2 = this.buf1;
            this.buf1 = this.buf2;
            this.buf2 = temp2;
            this.lexer.getObj(this.buf2);
            return;
        }
        if (this.buf2.type == 5 && this.buf2.obj == "ID") {
            this.lexer.skipChar();
            this.inlineImg = 1;
            PDFObject temp3 = this.buf1;
            this.buf1 = this.buf2;
            this.buf2 = temp3;
            this.buf2.type = 14;
            return;
        }
        PDFObject temp4 = this.buf1;
        this.buf1 = this.buf2;
        this.buf2 = temp4;
        this.lexer.getObj(this.buf2);
    }

    PDFStream getStream() {
        return this.lexer.getStream();
    }

    int getPos() {
        return this.lexer.getPos();
    }

    Object lookObj() {
        switch (this.buf1.type) {
            case 1:
                return new Integer(this.buf1.intNum);
            case 2:
                return new Float(this.buf1.floatNum);
            default:
                return this.buf1.obj;
        }
    }

    Lexer getLexer() {
        return this.lexer;
    }

    Object getXrefTableObject() {
        Object f;
        switch (this.buf1.type) {
            case 1:
                f = new Integer(this.buf1.intNum);
                break;
            case 2:
                f = new Float(this.buf1.floatNum);
                break;
            default:
                f = this.buf1.obj;
                break;
        }
        PDFObject temp = this.buf1;
        this.buf1 = this.buf2;
        this.buf2 = temp;
        this.buf2.type = 14;
        return f;
    }

    PDFStream makeXrefTableStream(int length) {
        this.lexer.skipToNextLine();
        int pos = this.lexer.getPos();
        if (this.lexer.getStream() == null) {
            return null;
        }
        BaseStream baseStr = this.lexer.getStream().getBaseStream();
        this.lexer.setPos(pos + length);
        PDFStream pDFStreamMakeSubStream = baseStr.makeSubStream(pos, true, length, null);
        shift();
        shift();
        return pDFStreamMakeSubStream;
    }

    int getProgress() {
        return this.lexer.getProgress();
    }
}
