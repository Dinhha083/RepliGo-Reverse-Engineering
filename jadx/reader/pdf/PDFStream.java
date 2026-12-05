package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import java.io.IOException;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public abstract class PDFStream {
    abstract BaseStream getBaseStream();

    abstract int getChar();

    public abstract PDFDict getDict();

    abstract int getPos();

    abstract PDFStream getUndecodedStream();

    abstract boolean isBinary(boolean z);

    abstract int lookChar();

    public abstract void reset();

    abstract void setPos(int i, int i2);

    static class ImageParams {
        static final int csDeviceCMYK = 3;
        static final int csDeviceGray = 1;
        static final int csDeviceRGB = 2;
        static final int csNone = 0;
        int bits = 0;
        int csMode = 0;

        ImageParams() {
        }
    }

    public void close() {
    }

    public int read(byte[] b, int off, int len) throws IOException {
        int size = 0;
        int offset = off;
        while (size < len) {
            int c = getChar();
            if (c == -1) {
                if (size == 0) {
                    return -1;
                }
                return size;
            }
            b[offset] = (byte) c;
            size++;
            offset++;
        }
        return size;
    }

    int getRawChar() {
        throw new InternalException("called getRawChar() on non-predictor stream");
    }

    int getLine(char[] buf) {
        if (lookChar() == -1) {
            return -1;
        }
        int count = 0;
        int size = buf.length;
        while (true) {
            int c = getChar();
            if (c == -1 || c == 10) {
                break;
            }
            if (c == 13) {
                if (lookChar() != 10) {
                    break;
                }
                getChar();
                break;
            }
            if (count < size) {
                buf[count] = (char) c;
            }
            count++;
        }
        return count >= size ? size : count;
    }

    public void setPos(int pos) {
        setPos(pos, 0);
    }

    int getLength() {
        return 0;
    }

    String getPSFilter(int psLevel, String indent) {
        return StringUtils.EMPTY;
    }

    boolean isBinary() {
        return isBinary(true);
    }

    boolean isEncoder() {
        return false;
    }

    ImageParams getImageParams() {
        return new ImageParams();
    }

    public PDFStream getNextStream() {
        return null;
    }

    PDFStream addFilters(PDFDict dict) {
        Object obj;
        PDFStream str = this;
        Object obj2 = dict.lookup("/Filter");
        if (obj2 == null) {
            obj2 = dict.lookup("/F");
        }
        Object params = dict.lookup("/DecodeParms");
        if (params == null) {
            params = dict.lookup("/DP");
        }
        if ((obj2 instanceof String) && ((String) obj2).startsWith(Account.DIR_ROOT)) {
            return makeFilter((String) obj2, str, params);
        }
        if (obj2 instanceof PDFArray) {
            PDFArray filters = (PDFArray) obj2;
            for (int i = 0; i < filters.getLength(); i++) {
                Object obj3 = filters.get(i);
                if (params instanceof PDFArray) {
                    obj = ((PDFArray) params).get(i);
                } else {
                    obj = null;
                }
                if ((obj3 instanceof String) && ((String) obj3).startsWith(Account.DIR_ROOT)) {
                    str = makeFilter((String) obj3, str, obj);
                } else {
                    PDFError.error(getPos(), "Bad filter name");
                    str = new EOFStream(str);
                }
            }
            return str;
        }
        if (obj2 != null) {
            PDFError.error(getPos(), "Bad 'Filter' attribute in stream");
            return str;
        }
        return str;
    }

    private PDFStream makeFilter(String name, PDFStream str, Object params) {
        if (name == "/ASCIIHexDecode" || name == "/AHx") {
            return new ASCIIHexStream(str);
        }
        if (name == "/ASCII85Decode" || name == "/A85") {
            return new ASCII85Stream(str);
        }
        if (name == "/LZWDecode" || name == "/LZW") {
            int pred = 1;
            int columns = 1;
            int colors = 1;
            int bits = 8;
            int early = 1;
            if (params instanceof PDFDict) {
                PDFDict paramDict = (PDFDict) params;
                Object obj = paramDict.lookup("/Predictor");
                if (obj instanceof Integer) {
                    pred = ((Integer) obj).intValue();
                }
                Object obj2 = paramDict.lookup("/Columns");
                if (obj2 instanceof Integer) {
                    columns = ((Integer) obj2).intValue();
                }
                Object obj3 = paramDict.lookup("/Colors");
                if (obj3 instanceof Integer) {
                    colors = ((Integer) obj3).intValue();
                }
                Object obj4 = paramDict.lookup("/BitsPerComponent");
                if (obj4 instanceof Integer) {
                    bits = ((Integer) obj4).intValue();
                }
                Object obj5 = paramDict.lookup("/EarlyChange");
                if (obj5 instanceof Integer) {
                    early = ((Integer) obj5).intValue();
                }
            }
            return new LZWStream(str, pred, columns, colors, bits, early);
        }
        if (name == "/RunLengthDecode" || name == "/RL") {
            return new RunLengthStream(str);
        }
        if (name == "/CCITTFaxDecode" || name == "/CCF") {
            int encoding = 0;
            boolean endOfLine = false;
            boolean byteAlign = false;
            int columns2 = 1728;
            int rows = 0;
            boolean black = false;
            if (params instanceof PDFDict) {
                PDFDict paramDict2 = (PDFDict) params;
                Object obj6 = paramDict2.lookup("/K");
                if (obj6 instanceof Integer) {
                    encoding = ((Integer) obj6).intValue();
                }
                Object obj7 = paramDict2.lookup("/EndOfLine");
                if (obj7 instanceof Boolean) {
                    endOfLine = ((Boolean) obj7).booleanValue();
                }
                Object obj8 = paramDict2.lookup("/EncodedByteAlign");
                if (obj8 instanceof Boolean) {
                    byteAlign = ((Boolean) obj8).booleanValue();
                }
                Object obj9 = paramDict2.lookup("/Columns");
                if (obj9 instanceof Integer) {
                    columns2 = ((Integer) obj9).intValue();
                }
                Object obj10 = paramDict2.lookup("/Rows");
                if (obj10 instanceof Integer) {
                    rows = ((Integer) obj10).intValue();
                }
                Object obj11 = paramDict2.lookup("/EndOfBlock");
                if (obj11 instanceof Boolean) {
                    endOfLine = ((Boolean) obj11).booleanValue();
                }
                Object obj12 = paramDict2.lookup("/BlackIs1");
                if (obj12 instanceof Boolean) {
                    black = ((Boolean) obj12).booleanValue();
                }
            }
            return new CCITTFaxStream(str, encoding, endOfLine, byteAlign, columns2, rows, true, black);
        }
        if (name == "/DCTDecode" || name == "/DCT") {
            int colorXform = -1;
            if (params instanceof PDFDict) {
                Object obj13 = ((PDFDict) params).lookup("/ColorTransform");
                if (obj13 instanceof Integer) {
                    colorXform = ((Integer) obj13).intValue();
                }
            }
            return new DCTStream(str, colorXform);
        }
        if (name != "/FlateDecode" && name != "/Fl") {
            if (name == "/JBIG2Decode") {
                Object globals = null;
                if (params instanceof PDFDict) {
                    globals = ((PDFDict) params).lookup("/JBIG2Globals");
                }
                return new JBIG2Stream(str, globals);
            }
            if (name == "/JPXDecode") {
                return new JPXStream(str);
            }
            PDFError.error(getPos(), "Unknown filter '" + name + "'");
            return new EOFStream(str);
        }
        int pred2 = 1;
        int columns3 = 1;
        int colors2 = 1;
        int bits2 = 8;
        if (params instanceof PDFDict) {
            PDFDict paramDict3 = (PDFDict) params;
            Object obj14 = paramDict3.lookup("/Predictor");
            if (obj14 instanceof Integer) {
                pred2 = ((Integer) obj14).intValue();
            }
            Object obj15 = paramDict3.lookup("/Columns");
            if (obj15 instanceof Integer) {
                columns3 = ((Integer) obj15).intValue();
            }
            Object obj16 = paramDict3.lookup("/Colors");
            if (obj16 instanceof Integer) {
                colors2 = ((Integer) obj16).intValue();
            }
            Object obj17 = paramDict3.lookup("/BitsPerComponent");
            if (obj17 instanceof Integer) {
                bits2 = ((Integer) obj17).intValue();
            } else {
                Object obj18 = paramDict3.lookup("/BPC");
                if (obj18 instanceof Integer) {
                    bits2 = ((Integer) obj18).intValue();
                }
            }
        }
        if (pred2 != 1 && pred2 != 2 && colors2 != 4) {
            return new FlateStream(str, pred2, columns3, colors2, bits2);
        }
        return new FastFlateStream(str, pred2, columns3, colors2, bits2);
    }

    public String toString() {
        return "<stream>";
    }
}
