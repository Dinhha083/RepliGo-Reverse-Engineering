package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import com.cerience.reader.app.Utils;
import com.cerience.reader.render.PDFObserver;
import com.google.common.primitives.UnsignedBytes;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Vector;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class XRef {
    private static final int MAX_STARTXREF_SCAN = 102400;
    static final int XREFENTRYSIZE = 7;
    private static final int XREF_TYPE_HYBRID = 2;
    private static final int XREF_TYPE_STANDARD = 0;
    private static final int XREF_TYPE_STREAM = 1;
    private static final int defPermFlags = 65532;
    private static final int permChange = 8;
    private static final int permCopy = 16;
    private static final int permForms = 288;
    private static final int permNotes = 32;
    private static final int permPrint = 4;
    private static final int xrefSearchSize = 1024;
    private int encAlgorithm;
    private int encVersion;
    private int keyLength;
    private int lastXRefPos;
    private PDFRef root;
    private int start;
    private BaseStream str;
    private boolean xrefOk;
    private int xrefType;
    private byte[] fileKey = new byte[16];
    private XRefEntryTable xrefEntryTable = new XRefEntryTable();
    private PDFDict trailerDict = null;
    private Vector<Integer> streamEnds = null;
    private boolean encrypted = false;
    private int permFlags = defPermFlags;
    private boolean ownerPasswordOk = false;
    private Hashtable<Integer, WeakReference<Object>> objCache = new Hashtable<>();
    private Hashtable<Integer, WeakReference<GfxImageColorMap>> colorMapCache = new Hashtable<>();

    private static class XRefEntry {
        static final int compressed = 2;
        static final int free = 0;
        static final int uncompressed = 1;
        int offset = -1;
        short gen = 0;
        byte type = 0;

        XRefEntry() {
        }
    }

    private static class XRefEntryTable {
        public short[] genArray;
        public int[] offsetArray;
        public int size = 0;
        public byte[] typeArray;

        XRefEntryTable() {
        }

        void setSize(int newSizeA) {
            int[] newOffsetArray = new int[newSizeA];
            short[] newGenArray = new short[newSizeA];
            byte[] newTypeArray = new byte[newSizeA];
            if (this.size > 0) {
                System.arraycopy(this.offsetArray, 0, newOffsetArray, 0, this.size);
                System.arraycopy(this.genArray, 0, newGenArray, 0, this.size);
                System.arraycopy(this.typeArray, 0, newTypeArray, 0, this.size);
            }
            Arrays.fill(newOffsetArray, this.size, newSizeA, -1);
            Arrays.fill(newGenArray, this.size, newSizeA, (short) 0);
            Arrays.fill(newTypeArray, this.size, newSizeA, (byte) 0);
            this.offsetArray = newOffsetArray;
            this.genArray = newGenArray;
            this.typeArray = newTypeArray;
            this.size = newSizeA;
        }

        XRefEntry get(int entryNum) {
            XRefEntry entry = new XRefEntry();
            entry.offset = this.offsetArray[entryNum];
            entry.gen = this.genArray[entryNum];
            entry.type = this.typeArray[entryNum];
            return entry;
        }
    }

    private static class ObjectStream {
        private int nObjects;
        private int[] objNums;
        private int objStrNum;
        private Object[] objs;

        ObjectStream(XRef xref, int objStrNumA) {
            int first;
            PDFStream str;
            this.objStrNum = objStrNumA;
            this.nObjects = 0;
            this.objs = null;
            this.objNums = null;
            Object objStr = xref.fetch(new PDFRef(this.objStrNum, 0));
            if (objStr instanceof PDFStream) {
                Object obj1 = ((PDFStream) objStr).getDict().lookup("/N");
                if (obj1 instanceof Integer) {
                    this.nObjects = ((Integer) obj1).intValue();
                    if (this.nObjects > 0) {
                        Object obj2 = ((PDFStream) objStr).getDict().lookup("/First");
                        if ((obj2 instanceof Integer) && (first = ((Integer) obj2).intValue()) >= 0) {
                            this.objs = new Object[this.nObjects];
                            this.objNums = new int[this.nObjects];
                            int[] offsets = new int[this.nObjects];
                            ((PDFStream) objStr).reset();
                            PDFStream str2 = new EmbedStream((PDFStream) objStr, null, null, true, first);
                            Parser parser = new Parser(xref, new Lexer(xref, str2), false);
                            for (int i = 0; i < this.nObjects; i++) {
                                Object obj3 = parser.getObj();
                                Object obj4 = parser.getObj();
                                if (!(obj3 instanceof Integer) || !(obj4 instanceof Integer)) {
                                    parser.close();
                                    ((PDFStream) objStr).close();
                                    return;
                                }
                                this.objNums[i] = ((Integer) obj3).intValue();
                                offsets[i] = ((Integer) obj4).intValue();
                                if (this.objNums[i] < 0 || offsets[i] < 0 || (i > 0 && offsets[i] < offsets[i - 1])) {
                                    parser.close();
                                    ((PDFStream) objStr).close();
                                    return;
                                }
                            }
                            while (str2.getChar() != -1) {
                            }
                            parser.close();
                            for (int i2 = first; i2 < offsets[0]; i2++) {
                                ((PDFStream) objStr).getChar();
                            }
                            for (int i3 = 0; i3 < this.nObjects; i3++) {
                                if (i3 == this.nObjects - 1) {
                                    str = new EmbedStream((PDFStream) objStr, null, null, false, 0);
                                } else {
                                    str = new EmbedStream((PDFStream) objStr, null, null, true, offsets[i3 + 1] - offsets[i3]);
                                }
                                Parser parser2 = new Parser(xref, new Lexer(xref, str), false);
                                this.objs[i3] = parser2.getObj();
                                while (str.getChar() != -1) {
                                }
                                parser2.close();
                            }
                            ((PDFStream) objStr).close();
                        }
                    }
                }
            }
        }

        Object getObject(int objIdx, int objNum) {
            if (objIdx < 0 || objIdx >= this.nObjects || objNum != this.objNums[objIdx]) {
                return null;
            }
            return this.objs[objIdx];
        }
    }

    XRef(BaseStream strA, PDFObserver pdfObserver) throws DamagedException {
        this.str = strA;
        this.start = this.str.getStart();
        int pos = getStartXref();
        if (pos == 0) {
            constructXRef();
        } else {
            do {
                pos = readXRef(pos, pdfObserver);
                if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                    return;
                }
            } while (pos != 0);
            if (!this.xrefOk) {
                constructXRef();
            }
        }
        Object obj = this.trailerDict.lookupNF("/Root");
        if (obj instanceof PDFRef) {
            this.root = (PDFRef) obj;
        } else {
            constructXRef();
        }
        this.trailerDict.setXRef(this);
    }

    int getStartXref() {
        String bufStr;
        int i;
        StringBuffer buf = new StringBuffer(1024);
        int readIndex = 1024;
        boolean found = false;
        do {
            this.str.setPos(readIndex, -1);
            for (int n = 0; n < 1024; n++) {
                int c = this.str.getChar();
                if (c == -1) {
                    break;
                }
                buf.append((char) c);
            }
            bufStr = buf.toString();
            i = bufStr.indexOf("startxref");
            while (i >= 0) {
                int j = bufStr.indexOf("startxref", i + 9);
                if (j < 0) {
                    break;
                }
                i = j;
            }
            if (i >= 0) {
                found = true;
            } else {
                if (readIndex > this.str.getLength() || readIndex > MAX_STARTXREF_SCAN) {
                    break;
                }
                readIndex += 1016;
            }
        } while (!found);
        if (i < 0) {
            return 0;
        }
        int i2 = i + 9;
        while (i2 < bufStr.length() && Lexer.isSpace(bufStr.charAt(i2))) {
            i2++;
        }
        int j2 = i2 + 1;
        while (j2 < bufStr.length() && !Lexer.isSpace(bufStr.charAt(j2))) {
            j2++;
        }
        this.lastXRefPos = Integer.parseInt(bufStr.substring(i2, j2));
        return this.lastXRefPos;
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0072 A[PHI: r1
      0x0072: PHI (r1v5 'more' int) = (r1v1 'more' int), (r1v1 'more' int), (r1v8 'more' int), (r1v8 'more' int) binds: [B:24:0x006a, B:26:0x0070, B:6:0x0027, B:8:0x002d] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:9:0x002f  */
    private int readXRef(int pos, PDFObserver pdfObserver) {
        int more;
        this.xrefOk = false;
        Parser parser = new Parser(null, new Lexer(null, this.str.makeSubStream(this.start + pos, false, 0, null)), true);
        Object obj = parser.getObj();
        try {
            if (obj == "xref") {
                this.xrefOk = true;
                more = readXRefTable(parser, pos, pdfObserver);
                if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
                    parser.close();
                } else {
                    parser.close();
                    more = 0;
                }
            } else if ((obj instanceof Integer) && (parser.getObj() instanceof Integer) && parser.getObj() == "obj") {
                Object obj2 = parser.getObj();
                if (obj2 instanceof PDFStream) {
                    this.xrefOk = true;
                    more = readXRefStream((PDFStream) obj2, pos, pdfObserver);
                    if (pdfObserver == null || !pdfObserver.pdfCancelled()) {
                        parser.close();
                    } else {
                        parser.close();
                        more = 0;
                    }
                } else {
                    parser.close();
                    more = 0;
                }
            } else {
                parser.close();
                more = 0;
            }
            return more;
        } catch (Throwable th) {
            parser.close();
            throw th;
        }
    }

    private int readXRefTable(Parser parser, int pos, PDFObserver pdfObserver) {
        int nextPos;
        int index;
        int index2;
        int type;
        this.xrefOk = false;
        while (true) {
            Object obj = parser.lookObj();
            if (obj != "trailer") {
                if (!(obj instanceof Integer)) {
                    return 0;
                }
                int first = ((Integer) parser.getXrefTableObject()).intValue();
                Object obj2 = parser.getXrefTableObject();
                if (!(obj2 instanceof Integer)) {
                    return 0;
                }
                int n = ((Integer) obj2).intValue();
                if (first < 0 || n < 0 || first + n < 0) {
                    return 0;
                }
                if (first + n > this.xrefEntryTable.size) {
                    int newSize = this.xrefEntryTable.size > 0 ? this.xrefEntryTable.size * 2 : 1024;
                    while (first + n > newSize && newSize > 0) {
                        newSize <<= 1;
                    }
                    if (newSize < 0) {
                        return 0;
                    }
                    if (newSize > first + n + 5000) {
                        newSize = first + n + 5000;
                    }
                    this.xrefEntryTable.setSize(newSize);
                }
                byte[] xrefBuf = new byte[n * 20];
                PDFStream xrefTableStream = parser.makeXrefTableStream(n * 20);
                xrefTableStream.reset();
                try {
                    xrefTableStream.read(xrefBuf, 0, n * 20);
                    xrefTableStream.close();
                    int index3 = 0;
                    int progressCount = 0;
                    int i = first;
                    while (i < first + n) {
                        boolean bError = false;
                        progressCount++;
                        if (progressCount > 30) {
                            if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                return 0;
                            }
                            progressCount = 0;
                        }
                        int offset = 0;
                        int j = 0;
                        while (true) {
                            index = index3;
                            if (j >= 10) {
                                break;
                            }
                            index3 = index + 1;
                            int c = xrefBuf[index] & UnsignedBytes.MAX_VALUE;
                            if (c < 48 || c > 57) {
                                bError = true;
                            }
                            offset = (offset * 10) + (c - 48);
                            j++;
                        }
                        int index4 = index + 1;
                        int gen = 0;
                        int j2 = 0;
                        while (true) {
                            index2 = index4;
                            if (j2 >= 5) {
                                break;
                            }
                            index4 = index2 + 1;
                            int c2 = xrefBuf[index2] & UnsignedBytes.MAX_VALUE;
                            if (c2 < 48 || c2 > 57) {
                                bError = true;
                            }
                            gen = (gen * 10) + (c2 - 48);
                            j2++;
                        }
                        int index5 = index2 + 1;
                        int index6 = index5 + 1;
                        int c3 = xrefBuf[index5] & MotionEventCompat.ACTION_MASK;
                        if (c3 == 110) {
                            if (bError) {
                                return 0;
                            }
                            type = 1;
                        } else if (c3 == 102) {
                            type = 0;
                        } else {
                            return 0;
                        }
                        index3 = index6 + 2;
                        if (this.xrefEntryTable.offsetArray[i] == -1) {
                            this.xrefEntryTable.offsetArray[i] = offset;
                            this.xrefEntryTable.genArray[i] = (short) gen;
                            this.xrefEntryTable.typeArray[i] = (byte) type;
                            if (i == 1 && first == 1 && offset == 0 && gen == 65535 && type == 0) {
                                this.xrefEntryTable.offsetArray[i] = -1;
                                first = 0;
                                i = 0;
                                this.xrefEntryTable.offsetArray[0] = offset;
                                this.xrefEntryTable.genArray[0] = (short) gen;
                                this.xrefEntryTable.typeArray[0] = (byte) type;
                            }
                        }
                        i++;
                    }
                } catch (IOException e) {
                    return 0;
                }
            } else {
                parser.getObj();
                Object obj3 = parser.getObj();
                if (!(obj3 instanceof PDFDict)) {
                    return 0;
                }
                Object obj4 = ((PDFDict) obj3).lookupNF("/Prev");
                if (obj4 instanceof Integer) {
                    nextPos = ((Integer) obj4).intValue();
                } else if (obj4 instanceof PDFRef) {
                    nextPos = ((PDFRef) obj4).getNum();
                } else {
                    nextPos = 0;
                }
                if (this.trailerDict == null) {
                    this.trailerDict = (PDFDict) obj3;
                }
                this.xrefOk = true;
                Object obj5 = ((PDFDict) obj3).lookup("/XRefStm");
                if (obj5 instanceof Integer) {
                    int pos2 = ((Integer) obj5).intValue();
                    readXRef(pos2, pdfObserver);
                    if (!this.xrefOk || (pdfObserver != null && pdfObserver.pdfCancelled())) {
                        return 0;
                    }
                    this.xrefType = 2;
                    return nextPos;
                }
                return nextPos;
            }
        }
    }

    private int readXRefStream(PDFStream xrefStr, int pos, PDFObserver pdfObserver) {
        int newSize;
        int nextPos;
        int[] w = new int[3];
        this.xrefOk = false;
        this.xrefType = 1;
        PDFDict dict = xrefStr.getDict();
        Object obj = dict.lookupNF("/Size");
        if (!(obj instanceof Integer) || (newSize = ((Integer) obj).intValue()) < 0) {
            return 0;
        }
        if (newSize > this.xrefEntryTable.size) {
            this.xrefEntryTable.setSize(newSize);
        }
        Object obj2 = dict.lookupNF("/W");
        if (!(obj2 instanceof PDFArray) || ((PDFArray) obj2).getLength() < 3) {
            return 0;
        }
        for (int i = 0; i < 3; i++) {
            Object obj3 = ((PDFArray) obj2).get(i);
            if (!(obj3 instanceof Integer)) {
                return 0;
            }
            w[i] = ((Integer) obj3).intValue();
            if (w[i] < 0 || w[i] > 4) {
                return 0;
            }
        }
        xrefStr.reset();
        Object idx = dict.lookupNF("/Index");
        if (idx instanceof PDFArray) {
            for (int i2 = 0; i2 + 1 < ((PDFArray) idx).getLength(); i2 += 2) {
                Object obj4 = ((PDFArray) idx).get(i2);
                if (!(obj4 instanceof Integer)) {
                    xrefStr.close();
                    return 0;
                }
                int first = ((Integer) obj4).intValue();
                Object obj5 = ((PDFArray) idx).get(i2 + 1);
                if (!(obj5 instanceof Integer)) {
                    xrefStr.close();
                    return 0;
                }
                int n = ((Integer) obj5).intValue();
                if (first < 0 || n < 0 || !readXRefStreamSection(xrefStr, w, first, n, pdfObserver) || (pdfObserver != null && pdfObserver.pdfCancelled())) {
                    xrefStr.close();
                    return 0;
                }
            }
        } else if (!readXRefStreamSection(xrefStr, w, 0, newSize, pdfObserver) || (pdfObserver != null && pdfObserver.pdfCancelled())) {
            xrefStr.close();
            return 0;
        }
        Object obj6 = dict.lookupNF("/Prev");
        if (obj6 instanceof Integer) {
            nextPos = ((Integer) obj6).intValue();
        } else {
            nextPos = 0;
        }
        if (this.trailerDict == null) {
            this.trailerDict = dict;
        }
        this.xrefOk = true;
        xrefStr.close();
        return nextPos;
    }

    private boolean readXRefStreamSection(PDFStream xrefStr, int[] w, int first, int n, PDFObserver pdfObserver) {
        int type;
        int offset;
        int predIndex;
        int predIndex2;
        int index;
        int gen;
        int predIndex3;
        int predIndex4;
        int predIndex5;
        int predIndex6;
        int predIndex7;
        int predIndex8;
        int predIndex9;
        int predIndex10;
        int type2;
        int type3;
        int index2;
        FlateStream flateStream = null;
        if (first + n < 0) {
            return false;
        }
        if (first + n > this.xrefEntryTable.size) {
            int newSize = this.xrefEntryTable.size > 0 ? this.xrefEntryTable.size * 2 : 1024;
            while (first + n > newSize && newSize > 0) {
                newSize <<= 1;
            }
            if (newSize < 0) {
                return false;
            }
            if (newSize > first + n + 5000) {
                newSize = first + n + 5000;
            }
            this.xrefEntryTable.setSize(newSize);
        }
        boolean bHighPred = true;
        boolean bNoPred = true;
        if (w[0] != 1 || w[1] < 2 || w[1] > 4 || w[2] != 1) {
            bHighPred = false;
        }
        if (!(xrefStr instanceof FlateStream)) {
            bHighPred = false;
        } else {
            flateStream = (FlateStream) xrefStr;
            if (flateStream.pred == null) {
                bHighPred = false;
            } else {
                if (flateStream.pred.getPredictorValue() < 10) {
                    bHighPred = false;
                }
                if (flateStream.pred.getPredictorValue() != 1) {
                    bNoPred = false;
                }
            }
            if (!(flateStream.getBaseStream() instanceof FileStream)) {
                bHighPred = false;
            }
        }
        try {
            if (!bHighPred) {
                if (bNoPred) {
                    int numTypeBytes = w[0];
                    int numOffsetBytes = w[1];
                    int numGenBytes = w[2];
                    int rowBytes = numTypeBytes + numOffsetBytes + numGenBytes;
                    int sectionBufSize = n * rowBytes;
                    byte[] sectionBuf = new byte[sectionBufSize];
                    xrefStr.read(sectionBuf, 0, sectionBufSize);
                    int progressCount = 0;
                    int index3 = 0;
                    for (int i = first; i < first + n; i++) {
                        progressCount++;
                        if (progressCount > 30) {
                            if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                return false;
                            }
                            progressCount = 0;
                        }
                        if (numTypeBytes == 1) {
                            index2 = index3 + 1;
                            type3 = sectionBuf[index3] & UnsignedBytes.MAX_VALUE;
                        } else if (numTypeBytes == 0) {
                            type3 = 1;
                            index2 = index3;
                        } else {
                            type3 = 0;
                            int j = 0;
                            while (j < numTypeBytes) {
                                type3 = (type3 << 8) + (sectionBuf[index3] & UnsignedBytes.MAX_VALUE);
                                j++;
                                index3++;
                            }
                            index2 = index3;
                        }
                        int offset2 = 0;
                        int j2 = 0;
                        index3 = index2;
                        while (j2 < numOffsetBytes) {
                            offset2 = (offset2 << 8) + (sectionBuf[index3] & UnsignedBytes.MAX_VALUE);
                            j2++;
                            index3++;
                        }
                        int gen2 = 0;
                        int j3 = 0;
                        while (j3 < numGenBytes) {
                            gen2 = (gen2 << 8) + (sectionBuf[index3] & UnsignedBytes.MAX_VALUE);
                            j3++;
                            index3++;
                        }
                        if (this.xrefEntryTable.offsetArray[i] == -1) {
                            switch (type3) {
                                case 0:
                                    this.xrefEntryTable.offsetArray[i] = offset2;
                                    this.xrefEntryTable.genArray[i] = (short) gen2;
                                    this.xrefEntryTable.typeArray[i] = 0;
                                    break;
                                case 1:
                                    this.xrefEntryTable.offsetArray[i] = offset2;
                                    this.xrefEntryTable.genArray[i] = (short) gen2;
                                    this.xrefEntryTable.typeArray[i] = 1;
                                    break;
                                case 2:
                                    this.xrefEntryTable.offsetArray[i] = offset2;
                                    this.xrefEntryTable.genArray[i] = (short) gen2;
                                    this.xrefEntryTable.typeArray[i] = 2;
                                    break;
                                default:
                                    return false;
                            }
                        }
                    }
                } else {
                    int progressCount2 = 0;
                    for (int i2 = first; i2 < first + n; i2++) {
                        progressCount2++;
                        if (progressCount2 > 30) {
                            if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                return false;
                            }
                            progressCount2 = 0;
                        }
                        if (w[0] == 0) {
                            type2 = 1;
                        } else {
                            type2 = 0;
                            for (int j4 = 0; j4 < w[0]; j4++) {
                                int c = xrefStr.getChar();
                                if (c == -1) {
                                    return false;
                                }
                                type2 = (type2 << 8) + c;
                            }
                        }
                        int offset3 = 0;
                        for (int j5 = 0; j5 < w[1]; j5++) {
                            int c2 = xrefStr.getChar();
                            if (c2 == -1) {
                                return false;
                            }
                            offset3 = (offset3 << 8) + c2;
                        }
                        int gen3 = 0;
                        for (int j6 = 0; j6 < w[2]; j6++) {
                            int c3 = xrefStr.getChar();
                            if (c3 == -1) {
                                return false;
                            }
                            gen3 = (gen3 << 8) + c3;
                        }
                        if (this.xrefEntryTable.offsetArray[i2] == -1) {
                            switch (type2) {
                                case 0:
                                    this.xrefEntryTable.offsetArray[i2] = offset3;
                                    this.xrefEntryTable.genArray[i2] = (short) gen3;
                                    this.xrefEntryTable.typeArray[i2] = 0;
                                    break;
                                case 1:
                                    this.xrefEntryTable.offsetArray[i2] = offset3;
                                    this.xrefEntryTable.genArray[i2] = (short) gen3;
                                    this.xrefEntryTable.typeArray[i2] = 1;
                                    break;
                                case 2:
                                    this.xrefEntryTable.offsetArray[i2] = offset3;
                                    this.xrefEntryTable.genArray[i2] = (short) gen3;
                                    this.xrefEntryTable.typeArray[i2] = 2;
                                    break;
                                default:
                                    return false;
                            }
                        }
                    }
                }
            } else {
                int numOffsetBytes2 = w[1];
                int rowBytes2 = numOffsetBytes2 + 2;
                int sectionBufSize2 = n * (rowBytes2 + 1);
                byte[] sectionBuf2 = new byte[sectionBufSize2];
                flateStream.read(sectionBuf2, 0, sectionBufSize2);
                int[] predLine = flateStream.pred.getPredLine();
                int progressCount3 = 0;
                int i3 = first;
                int index4 = 0;
                while (i3 < first + n) {
                    progressCount3++;
                    if (progressCount3 > 30) {
                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                            return false;
                        }
                        progressCount3 = 0;
                    }
                    int index5 = index4 + 1;
                    int filter = sectionBuf2[index4];
                    if (filter == 1) {
                        int index6 = index5 + 1;
                        predLine[0] = sectionBuf2[index5] & UnsignedBytes.MAX_VALUE;
                        type = predLine[0];
                        int index7 = index6 + 1;
                        predLine[1] = (predLine[0] + (sectionBuf2[index6] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        int offset4 = predLine[1] & MotionEventCompat.ACTION_MASK;
                        int index8 = index7 + 1;
                        predLine[2] = (predLine[1] + (sectionBuf2[index7] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        offset = (offset4 << 8) + predLine[2];
                        if (numOffsetBytes2 >= 3) {
                            predLine[3] = (predLine[2] + (sectionBuf2[index8] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex9 = 3 + 1;
                            offset = (offset << 8) + predLine[3];
                            index8++;
                        } else {
                            predIndex9 = 3;
                        }
                        if (numOffsetBytes2 >= 4) {
                            predLine[predIndex9] = (predLine[predIndex9 - 1] + (sectionBuf2[index8] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex10 = predIndex9 + 1;
                            offset = (offset << 8) + predLine[predIndex9];
                            index8++;
                        } else {
                            predIndex10 = predIndex9;
                        }
                        index = index8 + 1;
                        predLine[predIndex10] = (predLine[predIndex10 - 1] + (sectionBuf2[index8] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        gen = predLine[predIndex10];
                    } else if (filter == 2) {
                        int index9 = index5 + 1;
                        predLine[0] = (predLine[0] + (sectionBuf2[index5] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        type = predLine[0];
                        int index10 = index9 + 1;
                        predLine[1] = (predLine[1] + (sectionBuf2[index9] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        int offset5 = predLine[1] & MotionEventCompat.ACTION_MASK;
                        int index11 = index10 + 1;
                        predLine[2] = (predLine[2] + (sectionBuf2[index10] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        offset = (offset5 << 8) + predLine[2];
                        if (numOffsetBytes2 >= 3) {
                            predLine[3] = (predLine[3] + (sectionBuf2[index11] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex7 = 3 + 1;
                            offset = (offset << 8) + predLine[3];
                            index11++;
                        } else {
                            predIndex7 = 3;
                        }
                        if (numOffsetBytes2 >= 4) {
                            predLine[predIndex7] = (predLine[predIndex7] + (sectionBuf2[index11] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex8 = predIndex7 + 1;
                            offset = (offset << 8) + predLine[predIndex7];
                            index11++;
                        } else {
                            predIndex8 = predIndex7;
                        }
                        index = index11 + 1;
                        predLine[predIndex8] = (predLine[predIndex8] + (sectionBuf2[index11] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        gen = predLine[predIndex8];
                    } else if (filter == 3) {
                        int index12 = index5 + 1;
                        predLine[0] = ((predLine[0] >>> 1) + (sectionBuf2[index5] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        type = predLine[0];
                        int index13 = index12 + 1;
                        predLine[1] = (((predLine[0] + predLine[1]) >>> 1) + (sectionBuf2[index12] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        int offset6 = predLine[1] & MotionEventCompat.ACTION_MASK;
                        int index14 = index13 + 1;
                        predLine[2] = (((predLine[1] + predLine[2]) >>> 1) + (sectionBuf2[index13] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        offset = (offset6 << 8) + predLine[2];
                        if (numOffsetBytes2 >= 3) {
                            predLine[3] = (((predLine[2] + predLine[3]) >>> 1) + (sectionBuf2[index14] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex5 = 3 + 1;
                            offset = (offset << 8) + predLine[3];
                            index14++;
                        } else {
                            predIndex5 = 3;
                        }
                        if (numOffsetBytes2 >= 4) {
                            predLine[predIndex5] = (((predLine[predIndex5 - 1] + predLine[predIndex5]) >>> 1) + (sectionBuf2[index14] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                            predIndex6 = predIndex5 + 1;
                            offset = (offset << 8) + predLine[predIndex5];
                            index14++;
                        } else {
                            predIndex6 = predIndex5;
                        }
                        index = index14 + 1;
                        predLine[predIndex6] = (((predLine[predIndex6 - 1] + predLine[predIndex6]) >>> 1) + (sectionBuf2[index14] & UnsignedBytes.MAX_VALUE)) & MotionEventCompat.ACTION_MASK;
                        gen = predLine[predIndex6];
                    } else if (filter == 4) {
                        int numBytes = w[0] + w[1] + w[2];
                        int upLeft = 0;
                        int left = 0;
                        int k = 0;
                        int index15 = index5;
                        while (k < numBytes) {
                            int index16 = index15 + 1;
                            int c4 = sectionBuf2[index15] & UnsignedBytes.MAX_VALUE;
                            int up = predLine[k];
                            int p = (left + up) - upLeft;
                            int pa = p - left;
                            if (pa < 0) {
                                pa = -pa;
                            }
                            int pb = p - up;
                            if (pb < 0) {
                                pb = -pb;
                            }
                            int pc = p - upLeft;
                            if (pc < 0) {
                                pc = -pc;
                            }
                            if (pa <= pb && pa <= pc) {
                                predLine[k] = (left + c4) & MotionEventCompat.ACTION_MASK;
                            } else if (pb <= pc) {
                                predLine[k] = (up + c4) & MotionEventCompat.ACTION_MASK;
                            } else {
                                predLine[k] = (upLeft + c4) & MotionEventCompat.ACTION_MASK;
                            }
                            upLeft = up;
                            left = predLine[k];
                            k++;
                            index15 = index16;
                        }
                        type = predLine[0];
                        int offset7 = predLine[1];
                        offset = (offset7 << 8) + predLine[2];
                        if (numOffsetBytes2 >= 3) {
                            predIndex3 = 3 + 1;
                            offset = (offset << 8) + predLine[3];
                        } else {
                            predIndex3 = 3;
                        }
                        if (numOffsetBytes2 >= 4) {
                            predIndex4 = predIndex3 + 1;
                            offset = (offset << 8) + predLine[predIndex3];
                        } else {
                            predIndex4 = predIndex3;
                        }
                        gen = predLine[predIndex4];
                        index = index15;
                    } else {
                        int index17 = index5 + 1;
                        predLine[0] = sectionBuf2[index5] & UnsignedBytes.MAX_VALUE;
                        type = predLine[0];
                        int index18 = index17 + 1;
                        predLine[1] = sectionBuf2[index17] & UnsignedBytes.MAX_VALUE;
                        int offset8 = predLine[1];
                        int index19 = index18 + 1;
                        predLine[2] = sectionBuf2[index18] & UnsignedBytes.MAX_VALUE;
                        offset = (offset8 << 8) + predLine[2];
                        if (numOffsetBytes2 >= 3) {
                            predLine[3] = sectionBuf2[index19] & UnsignedBytes.MAX_VALUE;
                            predIndex = 3 + 1;
                            offset = (offset << 8) + predLine[3];
                            index19++;
                        } else {
                            predIndex = 3;
                        }
                        if (numOffsetBytes2 >= 4) {
                            predLine[predIndex] = sectionBuf2[index19] & UnsignedBytes.MAX_VALUE;
                            predIndex2 = predIndex + 1;
                            offset = (offset << 8) + predLine[predIndex];
                            index19++;
                        } else {
                            predIndex2 = predIndex;
                        }
                        index = index19 + 1;
                        predLine[predIndex2] = sectionBuf2[index19] & UnsignedBytes.MAX_VALUE;
                        gen = predLine[predIndex2];
                    }
                    if (this.xrefEntryTable.offsetArray[i3] == -1) {
                        switch (type) {
                            case 0:
                                this.xrefEntryTable.offsetArray[i3] = offset;
                                this.xrefEntryTable.genArray[i3] = (short) gen;
                                this.xrefEntryTable.typeArray[i3] = 0;
                                break;
                            case 1:
                                this.xrefEntryTable.offsetArray[i3] = offset;
                                this.xrefEntryTable.genArray[i3] = (short) gen;
                                this.xrefEntryTable.typeArray[i3] = 1;
                                break;
                            case 2:
                                this.xrefEntryTable.offsetArray[i3] = offset;
                                this.xrefEntryTable.genArray[i3] = (short) gen;
                                this.xrefEntryTable.typeArray[i3] = 2;
                                break;
                            default:
                                return false;
                        }
                    }
                    i3++;
                    index4 = index;
                }
            }
        } catch (IOException e) {
        }
        return true;
    }

    private void constructXRef() throws DamagedException {
        PDFError.error(-1, "PDF file is damaged - attempting to reconstruct xref table...");
        boolean gotRoot = false;
        this.xrefEntryTable = new XRefEntryTable();
        this.streamEnds = new Vector<>();
        char[] charBuf = new char[1024];
        this.str.reset();
        while (true) {
            int pos = this.str.getPos();
            int len = this.str.getLine(charBuf);
            if (len >= 0) {
                String buf = new String(charBuf, 0, len);
                int i = 0;
                while (i < buf.length() && Lexer.isSpace(buf.charAt(i) & 255)) {
                    i++;
                }
                if (i > 0) {
                    buf = buf.substring(i, buf.length());
                }
                if (buf.startsWith("trailer")) {
                    Parser parser = new Parser(null, new Lexer(null, this.str.makeSubStream(pos + 7, false, 0, null)), false);
                    Object obj = parser.getObj();
                    if (obj instanceof PDFDict) {
                        PDFDict newTrailerDict = (PDFDict) obj;
                        Object obj2 = newTrailerDict.lookupNF("/Root");
                        if (obj2 instanceof PDFRef) {
                            this.root = (PDFRef) obj2;
                            this.trailerDict = newTrailerDict;
                            gotRoot = true;
                        }
                    }
                    parser.close();
                } else if (buf.length() > 0 && buf.charAt(0) >= '0' && buf.charAt(0) <= '9') {
                    int j = 0;
                    do {
                        j++;
                        if (j >= buf.length() || buf.charAt(j) < '0') {
                            break;
                            break;
                        }
                    } while (buf.charAt(j) <= '9');
                    try {
                        int num = Integer.parseInt(buf.substring(0, j));
                        int i2 = j;
                        if (i2 < buf.length() && Lexer.isSpace(buf.charAt(i2))) {
                            do {
                                i2++;
                                if (i2 >= buf.length()) {
                                    break;
                                }
                            } while (Lexer.isSpace(buf.charAt(i2)));
                            if (i2 < buf.length() && buf.charAt(i2) >= '0' && buf.charAt(i2) <= '9') {
                                int j2 = i2;
                                do {
                                    j2++;
                                    if (j2 >= buf.length() || buf.charAt(j2) < '0') {
                                        break;
                                        break;
                                    }
                                } while (buf.charAt(j2) <= '9');
                                try {
                                    int gen = Integer.parseInt(buf.substring(i2, j2));
                                    int i3 = j2;
                                    if (i3 < buf.length() && Lexer.isSpace(buf.charAt(i3))) {
                                        do {
                                            i3++;
                                            if (i3 >= buf.length()) {
                                                break;
                                            }
                                        } while (Lexer.isSpace(buf.charAt(i3)));
                                        if (buf.startsWith("obj", i3)) {
                                            if (num >= this.xrefEntryTable.size) {
                                                int i4 = this.xrefEntryTable.size;
                                                int newSize = (num + 1 + MotionEventCompat.ACTION_MASK) & (-256);
                                                if (newSize < 0) {
                                                    PDFError.error(-1, "Bad object number");
                                                    throw new DamagedException();
                                                }
                                                this.xrefEntryTable.setSize(newSize);
                                            }
                                            if (this.xrefEntryTable.typeArray[num] == 0 || gen >= this.xrefEntryTable.genArray[num]) {
                                                this.xrefEntryTable.offsetArray[num] = pos - this.start;
                                                this.xrefEntryTable.genArray[num] = (short) gen;
                                                this.xrefEntryTable.typeArray[num] = 1;
                                            }
                                        } else {
                                            continue;
                                        }
                                    }
                                } catch (NumberFormatException e) {
                                }
                            }
                        }
                    } catch (NumberFormatException e2) {
                    }
                } else if (buf.startsWith("endstream")) {
                    this.streamEnds.addElement(new Integer(pos));
                }
            } else {
                if (!gotRoot) {
                    PDFError.error(-1, "Couldn't find trailer dictionary");
                    throw new DamagedException();
                }
                return;
            }
        }
    }

    void setEncryption(int permFlagsA, boolean ownerPasswordOkA, byte[] fileKeyA, int keyLengthA, int encVersionA, int encAlgorithmA) {
        this.encrypted = true;
        this.permFlags = permFlagsA;
        this.ownerPasswordOk = ownerPasswordOkA;
        if (keyLengthA <= 16) {
            this.keyLength = keyLengthA;
        } else {
            this.keyLength = 16;
        }
        for (int i = 0; i < this.keyLength; i++) {
            this.fileKey[i] = fileKeyA[i];
        }
        this.encVersion = encVersionA;
        this.encAlgorithm = encAlgorithmA;
    }

    public boolean isEncrypted() {
        return this.encrypted;
    }

    boolean okToPrint(boolean ignoreOwnerPW) {
        return (!ignoreOwnerPW && this.ownerPasswordOk) || (this.permFlags & 4) != 0;
    }

    boolean okToChange(boolean ignoreOwnerPW) {
        return (!ignoreOwnerPW && this.ownerPasswordOk) || (this.permFlags & 8) != 0;
    }

    boolean okToCopy(boolean ignoreOwnerPW) {
        return (!ignoreOwnerPW && this.ownerPasswordOk) || (this.permFlags & 16) != 0;
    }

    boolean okToAddNotes(boolean ignoreOwnerPW) {
        return (!ignoreOwnerPW && this.ownerPasswordOk) || (this.permFlags & 32) != 0;
    }

    boolean okToFillForms(boolean ignoreOwnerPW) {
        return (!ignoreOwnerPW && this.ownerPasswordOk) || (this.permFlags & permForms) != 0;
    }

    Object getCatalog() {
        return fetch(this.root);
    }

    public Object fetch(PDFRef ref) {
        if (ref.getNum() < 0 || ref.getNum() >= this.xrefEntryTable.size) {
            return null;
        }
        XRefEntry e = this.xrefEntryTable.get(ref.getNum());
        switch (e.type) {
            case 1:
                if (e.gen != ref.getGen()) {
                    return null;
                }
                Parser parser = new Parser(this, new Lexer(this, this.str.makeSubStream(this.start + e.offset, false, 0, null)), true);
                try {
                    Object obj1 = parser.getObj();
                    Object obj2 = parser.getObj();
                    Object obj3 = parser.getObj();
                    if ((obj1 instanceof Integer) && ((Integer) obj1).intValue() == ref.getNum() && (obj2 instanceof Integer) && ((Integer) obj2).intValue() == ref.getGen() && obj3 == "obj") {
                        return parser.getObj(this.encrypted ? this.fileKey : null, this.encAlgorithm, this.keyLength, ref.getNum(), ref.getGen());
                    }
                    return null;
                } finally {
                    parser.close();
                }
            case 2:
                if (ref.getGen() != 0) {
                    return null;
                }
                ObjectStream objStr = (ObjectStream) objCacheGet(e.offset + this.xrefEntryTable.size);
                if (objStr == null) {
                    objStr = new ObjectStream(this, e.offset);
                    objCachePut(e.offset + this.xrefEntryTable.size, objStr);
                }
                return objStr.getObject(e.gen, ref.getNum());
            default:
                return null;
        }
    }

    public Object getDocInfo() {
        return this.trailerDict.lookup("/Info");
    }

    public Object getDocInfoNF() {
        return this.trailerDict.lookupNF("/Info");
    }

    int getNumObjects() {
        return this.xrefEntryTable.size;
    }

    int getLastXRefPos() {
        return this.lastXRefPos;
    }

    void setLastXRefPos(int pos) {
        this.lastXRefPos = pos;
    }

    PDFRef getRoot() {
        return this.root;
    }

    int getStreamEnd(int streamStart) {
        if (this.streamEnds == null || this.streamEnds.isEmpty() || streamStart > this.streamEnds.lastElement().intValue()) {
            return 0;
        }
        int a = -1;
        int b = this.streamEnds.size() - 1;
        while (b - a > 1) {
            int m = (a + b) / 2;
            if (streamStart <= this.streamEnds.get(m).intValue()) {
                b = m;
            } else {
                a = m;
            }
        }
        return this.streamEnds.get(b).intValue();
    }

    PDFDict getTrailerDict() {
        return this.trailerDict;
    }

    boolean isXRefStream() {
        return this.xrefType == 1;
    }

    boolean isXRefHybird() {
        return this.xrefType == 2;
    }

    public byte[] encodeText(String text, int num, int gen) {
        byte[] buf = formatContentString(text);
        if (this.encrypted) {
            return escapeEncryptedData(encryptData(buf, num, gen));
        }
        return buf;
    }

    public byte[] encryptData(byte[] data, int num, int gen) {
        DecryptStream encrypt = new DecryptStream(new MemStream(data, 0, data.length, null), this.fileKey, this.encAlgorithm, this.keyLength, num, gen);
        encrypt.setEncrypting(true);
        encrypt.reset();
        byte[] result = encrypt.readFully();
        return result;
    }

    private byte[] escapeEncryptedData(byte[] data) {
        byte[] buf = new byte[(data.length * 3) + 2];
        int len = 0;
        for (byte c : data) {
            if (c == 40 || c == 41 || c == 92) {
                int len2 = len + 1;
                buf[len] = 92;
                len = len2 + 1;
                buf[len2] = c;
            } else if (c == 10) {
                int len3 = len + 1;
                buf[len] = 92;
                len = len3 + 1;
                buf[len3] = 110;
            } else if (c == 13) {
                int len4 = len + 1;
                buf[len] = 92;
                len = len4 + 1;
                buf[len4] = 114;
            } else if (c == 9) {
                int len5 = len + 1;
                buf[len] = 92;
                len = len5 + 1;
                buf[len5] = 116;
            } else if (c == 8) {
                int len6 = len + 1;
                buf[len] = 92;
                len = len6 + 1;
                buf[len6] = 98;
            } else if (c == 255) {
                int len7 = len + 1;
                buf[len] = 92;
                len = len7 + 1;
                buf[len7] = 102;
            } else {
                buf[len] = c;
                len++;
            }
        }
        byte[] result = new byte[len];
        System.arraycopy(buf, 0, result, 0, len);
        return result;
    }

    private static byte[] formatContentString(String content) {
        int len;
        if (Utils.hasNonASCIIChars(content)) {
            byte[] data = new byte[(content.length() * 3) + 2];
            try {
                byte[] src = content.getBytes("UTF-16BE");
                int len2 = 0 + 1;
                try {
                    data[0] = -2;
                    int len3 = len2 + 1;
                    data[len2] = -1;
                    int srcLength = src.length;
                    int i = 0;
                    len2 = len3;
                    while (i < srcLength) {
                        byte hiByte = src[i];
                        byte lowByte = src[i + 1];
                        if (hiByte == 40 || hiByte == 41 || hiByte == 92) {
                            int len4 = len2 + 1;
                            data[len2] = 92;
                            len2 = len4;
                        }
                        int len5 = len2 + 1;
                        data[len2] = hiByte;
                        if (lowByte == 40 || lowByte == 41 || lowByte == 92) {
                            len = len5 + 1;
                            data[len5] = 92;
                        } else {
                            len = len5;
                        }
                        int len6 = len + 1;
                        data[len] = lowByte;
                        i += 2;
                        len2 = len6;
                    }
                    byte[] out = new byte[len2];
                    System.arraycopy(data, 0, out, 0, len2);
                    return out;
                } catch (Exception e) {
                }
            } catch (Exception e2) {
            }
        }
        return Utils.replace(Utils.replace(Utils.replace(Utils.replace(content, "\\", "\\\\"), "(", "\\("), ")", "\\)"), IOUtils.LINE_SEPARATOR_UNIX, "\\r").getBytes();
    }

    void setBaseStream(BaseStream strA) {
        this.str = strA;
    }

    PDFRef getRef(int num) {
        if (num >= this.xrefEntryTable.size) {
            this.xrefEntryTable.setSize(num + 100);
        }
        return new PDFRef(num, this.xrefEntryTable.genArray[num]);
    }

    PDFRef getNextFreeRef() {
        int num = this.xrefEntryTable.size - 1;
        while (this.xrefEntryTable.typeArray[num] == 0 && this.xrefEntryTable.genArray[num] == 0) {
            num--;
        }
        int num2 = num + 1;
        if (num2 == this.xrefEntryTable.size) {
            this.xrefEntryTable.setSize(this.xrefEntryTable.size + 100);
        }
        return new PDFRef(num2, 0);
    }

    void setRefEntry(int num, int gen, int offset) {
        if (num >= this.xrefEntryTable.size) {
            this.xrefEntryTable.setSize(num + 100);
        }
        this.xrefEntryTable.typeArray[num] = 1;
        this.xrefEntryTable.genArray[num] = (short) gen;
        this.xrefEntryTable.offsetArray[num] = offset;
    }

    int getXRefSize() {
        int lastNum = this.xrefEntryTable.size - 1;
        while (this.xrefEntryTable.typeArray[lastNum] == 0 && this.xrefEntryTable.genArray[lastNum] == 0) {
            lastNum--;
        }
        return lastNum + 1;
    }

    Hashtable<Integer, WeakReference<Object>> getObjCache() {
        return this.objCache;
    }

    Object objCacheGet(int key) {
        WeakReference<Object> ref = this.objCache.get(Integer.valueOf(key));
        if (ref == null) {
            return null;
        }
        Object obj = ref.get();
        return obj;
    }

    void objCachePut(int key, Object value) {
        WeakReference<Object> ref = new WeakReference<>(value);
        this.objCache.put(Integer.valueOf(key), ref);
    }

    void objCacheClear() {
        if (this.objCache != null) {
            this.objCache.clear();
        }
    }

    GfxImageColorMap colorMapCacheGet(int key) {
        WeakReference<GfxImageColorMap> ref = this.colorMapCache.get(Integer.valueOf(key));
        if (ref == null) {
            return null;
        }
        GfxImageColorMap obj = ref.get();
        return obj;
    }

    void colorMapCachePut(int key, GfxImageColorMap colorMap) {
        WeakReference<GfxImageColorMap> ref = new WeakReference<>(colorMap);
        this.colorMapCache.put(Integer.valueOf(key), ref);
    }

    void colorMapCacheClear() {
        if (this.colorMapCache != null) {
            this.colorMapCache.clear();
        }
    }
}
