package com.cerience.reader.cpdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.pdf.DecryptStream;
import com.cerience.reader.pdf.FastFlateStream;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFStream;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.pdf.WrapDecryptStream;
import com.cerience.reader.pdf.WrapFastFlateStream;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class ParseObject {
    Object xpdfObj;

    public abstract void writePdf(DataOutput dataOutput, EncryptionContext encryptionContext) throws IOException;

    ParseObject(Object obj) {
        this.xpdfObj = obj;
    }

    Object getXpdfObj() {
        return this.xpdfObj;
    }

    public String toString() {
        return this.xpdfObj.toString();
    }

    public static ParseObject createObject(Object obj) {
        if (obj instanceof Boolean) {
            return new ParseBoolean(obj);
        }
        if ((obj instanceof Integer) || (obj instanceof Long)) {
            return new ParseInteger(obj);
        }
        if ((obj instanceof Float) || (obj instanceof Double)) {
            return new ParseFloat(obj);
        }
        if ((obj instanceof String) || (obj instanceof PDFString)) {
            String str = obj instanceof PDFString ? ((PDFString) obj).getString() : (String) obj;
            if ((obj instanceof String) && str.charAt(0) == '/') {
                return new ParseName(str);
            }
            return new ParseString(str);
        }
        if ((obj instanceof PDFArray) || (obj instanceof PDFDict)) {
            return ParseContainer.createObject(obj);
        }
        if (obj instanceof PDFStream) {
            PDFStream s = (PDFStream) obj;
            if (s instanceof FastFlateStream) {
                s = new WrapFastFlateStream((FastFlateStream) obj);
            } else if (s instanceof DecryptStream) {
                s = new WrapDecryptStream((DecryptStream) obj);
            }
            return new ParseStream(s);
        }
        if (obj instanceof PDFRef) {
            return new ParseIndirect(obj);
        }
        return null;
    }

    public static class ParseBoolean extends ParseObject {
        boolean flag;

        ParseBoolean(Object obj) {
            super(obj);
            if (obj instanceof Boolean) {
                this.flag = ((Boolean) obj).booleanValue();
            }
        }

        boolean isSet() {
            return this.flag;
        }

        boolean isClear() {
            return !this.flag;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return this.flag ? "true" : "false";
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes(this.flag ? "true" : "false");
        }
    }

    public static class ParseInteger extends ParseObject {
        long value;

        ParseInteger(Object obj) {
            super(obj);
            if (obj instanceof Integer) {
                this.value = ((Integer) obj).intValue();
            } else if (obj instanceof Long) {
                this.value = ((Long) obj).longValue();
            }
        }

        ParseInteger(long v) {
            super(null);
            this.value = v;
        }

        long getInt() {
            return this.value;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return Long.toString(this.value);
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes(Long.toString(this.value));
        }
    }

    public static class ParseFloat extends ParseObject {
        double value;

        ParseFloat(Object obj) {
            super(obj);
            if (obj instanceof Float) {
                this.value = ((Float) obj).floatValue();
            } else if (obj instanceof Double) {
                this.value = ((Double) obj).doubleValue();
            }
        }

        double getFloat() {
            return this.value;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return Double.toString(this.value);
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes(PdfUtils.fltToFloatStr((float) this.value, 4));
        }
    }

    public static class ParseString extends ParseObject {
        String str;

        ParseString(Object obj) {
            super(obj);
            if (obj instanceof String) {
                this.str = (String) obj;
            } else if (obj instanceof PDFString) {
                this.str = ((PDFString) obj).getString();
            }
        }

        public String getString() {
            return this.str;
        }

        public void setString(String s) {
            this.str = s;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return this.str;
        }

        public boolean equals(Object o) {
            if (o instanceof String) {
                return this.str.equals(o);
            }
            return false;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            if (ec != null) {
                ec.writePdfString(this.str, out);
            } else {
                out.writeBytes(PdfUtils.encodeText(this.str, null, false));
            }
        }
    }

    public static class ParseName extends ParseString {
        ParseName(Object obj) {
            super(obj);
            if (this.str.charAt(0) == '/') {
                this.str = this.str.substring(1);
            }
        }

        public String getName() {
            return Account.DIR_ROOT + getString();
        }

        boolean equals(String s) {
            if (s == null) {
                return false;
            }
            if (s.charAt(0) == '/') {
                s = s.substring(1);
            }
            return this.str.equals(s);
        }

        boolean equals(ParseName n) {
            if (n == null) {
                return false;
            }
            return this.str.equals(n.str);
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseString, com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return getName();
        }

        public int hashCode() {
            return this.str.hashCode();
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseString, com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes(Account.DIR_ROOT + PdfUtils.encodeName(this.str));
        }
    }

    public static abstract class ParseContainer extends ParseObject implements Iterable<ParseObject> {
        abstract void addChild(ParseName parseName, ParseObject parseObject);

        abstract int size();

        ParseContainer(Object obj) {
            super(obj);
        }

        public static ParseObject createObject(Object obj) {
            if (obj instanceof PDFArray) {
                return new ParseArray(obj);
            }
            if (obj instanceof PDFDict) {
                return new ParseDictionary(obj);
            }
            return null;
        }
    }

    public static class ParseArray extends ParseContainer {
        List<ParseObject> elements;

        ParseArray(Object obj) {
            super(obj);
            this.elements = new ArrayList();
            if (obj instanceof PDFArray) {
                PDFArray a = (PDFArray) obj;
                for (int i = 0; i < a.getLength(); i++) {
                    addChild(null, ParseObject.createObject(a.getNF(i)));
                }
            }
        }

        ParseArray(ParseObject[] items) {
            super(null);
            this.elements = new ArrayList();
            for (ParseObject item : items) {
                addChild(null, item);
            }
        }

        ParseObject get(int i) {
            return this.elements.get(i);
        }

        void set(int i, ParseObject obj) {
            this.elements.set(i, obj);
        }

        void remove(int i) {
            this.elements.remove(i);
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            return PdfUtils.Separator.wrap("[", "]", this.elements, ", ");
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseContainer
        int size() {
            return this.elements.size();
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseContainer
        void addChild(ParseName key, ParseObject obj) {
            this.elements.add(obj);
        }

        @Override // java.lang.Iterable
        public Iterator<ParseObject> iterator() {
            return this.elements.iterator();
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes("[");
            for (int i = 0; i < this.elements.size(); i++) {
                ParseObject obj = this.elements.get(i);
                if (i > 0) {
                    out.write(32);
                }
                obj.writePdf(out, ec);
            }
            out.writeBytes("]");
        }
    }

    public static class ParseDictionary extends ParseContainer {
        Map<String, ParseObject> map;

        ParseDictionary(Object obj) {
            super(obj);
            this.map = new HashMap();
            if (obj instanceof PDFDict) {
                PDFDict d = (PDFDict) obj;
                for (String dkey : d.keySet()) {
                    ParseName key = new ParseName(dkey);
                    ParseObject dchild = ParseObject.createObject(d.get(dkey));
                    addChild(key, dchild);
                }
            }
        }

        ParseObject getValue(String name) {
            ParseName n = new ParseName(name);
            return this.map.get(n.str);
        }

        void setValue(String key, ParseObject value) {
            ParseName k = new ParseName(key);
            this.map.put(k.str, value);
        }

        void removeValue(String key) {
            ParseName k = new ParseName(key);
            this.map.remove(k.str);
        }

        Iterable<String> keys() {
            return this.map.keySet();
        }

        Iterable<Map.Entry<String, ParseObject>> entries() {
            return this.map.entrySet();
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            StringBuffer buf = new StringBuffer("{");
            PdfUtils.Separator s = new PdfUtils.Separator(", ");
            for (String key : this.map.keySet()) {
                buf.append(s);
                buf.append(key);
                buf.append(":");
                buf.append(this.map.get(key).toString());
            }
            buf.append("}");
            return buf.toString();
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseContainer
        int size() {
            return this.map.size();
        }

        @Override // com.cerience.reader.cpdf.ParseObject.ParseContainer
        void addChild(ParseName key, ParseObject obj) {
            this.map.put(key.str, obj);
        }

        @Override // java.lang.Iterable
        public Iterator<ParseObject> iterator() {
            return this.map.values().iterator();
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes("<<");
            for (String key : this.map.keySet()) {
                new ParseName(key).writePdf(out, ec);
                out.writeBytes(" ");
                this.map.get(key).writePdf(out, ec);
            }
            out.writeBytes(" >>");
        }
    }

    public static class ParseStream extends ParseObject {
        long readLen;
        byte[] streamData;
        ParseDictionary streamMap;

        ParseStream(Object obj) {
            super(obj);
            this.readLen = 0L;
            if (obj == null) {
                this.streamMap = new ParseDictionary(null);
                return;
            }
            if (obj instanceof PDFStream) {
                PDFStream s = (PDFStream) obj;
                this.streamMap = new ParseDictionary(s.getDict());
                Object lenObj = s.getDict().lookup("/Length");
                int len = lenObj instanceof Integer ? ((Integer) lenObj).intValue() : 0;
                if (len > 0) {
                    this.streamData = new byte[len];
                    try {
                        s.read(this.streamData, 0, len);
                    } catch (IOException e) {
                    }
                }
            }
        }

        ParseDictionary getDictionary() {
            return this.streamMap;
        }

        byte[] getData() {
            return this.streamData;
        }

        void setData(byte[] data) {
            this.streamData = data;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public String toString() {
            if (this.streamData == null || this.streamData.length <= 0) {
                return null;
            }
            try {
                String result = new String(this.streamData, "UTF-8").toString();
                return result;
            } catch (Exception e) {
                return null;
            }
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            if (ec.isEncrypting()) {
                this.streamData = ec.encryptData(this.streamData);
                this.streamMap.setValue("/Length", new ParseInteger(this.streamData.length));
            }
            this.streamMap.writePdf(out, ec);
            out.writeBytes("\nstream\n");
            out.write(this.streamData, 0, this.streamData.length);
            out.writeBytes("\nendstream\n");
        }
    }

    public static class ParseIndirect extends ParseObject {
        int gen;
        int num;

        public interface WriteBody {
            void writeBody(DataOutput dataOutput, EncryptionContext encryptionContext) throws Exception;
        }

        ParseIndirect(Object obj) {
            super(obj);
            if (obj instanceof PDFRef) {
                this.num = ((PDFRef) obj).getNum();
                this.gen = ((PDFRef) obj).getGen();
            }
        }

        void set(int n, int g) {
            this.num = n;
            this.gen = g;
        }

        int getNum() {
            return this.num;
        }

        int getGen() {
            return this.gen;
        }

        @Override // com.cerience.reader.cpdf.ParseObject
        public void writePdf(DataOutput out, EncryptionContext ec) throws IOException {
            out.writeBytes(String.format("%d %d R", Integer.valueOf(this.num), Integer.valueOf(this.gen)));
        }

        public void writePdfDefine(DataOutput out, EncryptionContext ec, ParseObject parseObj) throws IOException {
            out.writeBytes(String.format("%d %d obj\n", Integer.valueOf(this.num), Integer.valueOf(this.gen)));
            parseObj.writePdf(out, ec);
            if (!(parseObj instanceof ParseStream)) {
                out.write(10);
            }
            out.writeBytes("endobj\n");
        }

        public void writePdfDefine(DataOutput out, EncryptionContext ec, WriteBody bodyWriter) throws Exception {
            out.writeBytes(String.format("%d %d obj\n", Integer.valueOf(this.num), Integer.valueOf(this.gen)));
            bodyWriter.writeBody(out, ec);
            out.writeBytes("\nendobj\n");
        }
    }
}
