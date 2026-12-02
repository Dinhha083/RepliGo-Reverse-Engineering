package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class CpdfInfo extends CpdfCommon {
    public CpdfInfo(String configFileName) {
        super(configFileName);
    }

    public String getInfoString(String field) {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        Object obj = this.doc.getDocInfo();
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        PDFDict info = (PDFDict) obj;
        Object val = info.lookup(Account.DIR_ROOT + field);
        if (!(val instanceof PDFString)) {
            return null;
        }
        String s = ((PDFString) val).getString();
        StringBuffer sBuf = new StringBuffer();
        if (s.startsWith("þÿ")) {
            for (int i = 2; i < s.length() - 1; i += 2) {
                sBuf.append((char) (((s.charAt(i) & 255) << 8) | (s.charAt(i + 1) & 255)));
            }
        } else {
            for (int i2 = 0; i2 < s.length(); i2++) {
                sBuf.append((char) PDFDocEncoding.enc[s.charAt(i2) & 255]);
            }
        }
        return sBuf.toString();
    }

    public String getTitle() {
        return getInfoString("Title");
    }

    public String getSubject() {
        return getInfoString("Subject");
    }

    public String getKeywords() {
        return getInfoString("Keywords");
    }

    public String getAuthor() {
        return getInfoString("Author");
    }

    public String getCreator() {
        return getInfoString("Creator");
    }

    public String getProducer() {
        return getInfoString("Producer");
    }

    public GregorianCalendar getInfoDate(String field) {
        int i;
        if (this.doc == null) {
            throw new NullPointerException();
        }
        Object obj = this.doc.getDocInfo();
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        PDFDict info = (PDFDict) obj;
        Object val = info.lookup(Account.DIR_ROOT + field);
        if (!(val instanceof PDFString)) {
            return null;
        }
        String s = ((PDFString) val).getString();
        if (s.startsWith("D:")) {
            i = 2;
        } else {
            i = 0;
        }
        if (i + 4 > s.length()) {
            return null;
        }
        try {
            int year = Integer.parseInt(s.substring(i, i + 4));
            int day = 1;
            int month = 1;
            int second = 0;
            int minute = 0;
            int hour = 0;
            if (i + 6 <= s.length()) {
                month = Integer.parseInt(s.substring(i + 4, i + 6));
                if (i + 8 <= s.length()) {
                    day = Integer.parseInt(s.substring(i + 6, i + 8));
                    if (i + 10 <= s.length()) {
                        hour = Integer.parseInt(s.substring(i + 8, i + 10));
                        if (i + 12 <= s.length()) {
                            minute = Integer.parseInt(s.substring(i + 10, i + 12));
                            if (i + 14 <= s.length()) {
                                second = Integer.parseInt(s.substring(i + 12, i + 14));
                            }
                        }
                    }
                }
            }
            return new GregorianCalendar(year, month - 1, day, hour, minute, second);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public GregorianCalendar getCreationDate() {
        return getInfoDate("CreationDate");
    }

    public GregorianCalendar getModDate() {
        return getInfoDate("ModDate");
    }

    public Vector<String> getInfoFieldNames() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        Vector<String> names = new Vector<>();
        Object obj = this.doc.getDocInfo();
        if (obj instanceof PDFDict) {
            PDFDict info = (PDFDict) obj;
            Enumeration keys = info.keys();
            while (keys.hasMoreElements()) {
                names.add(((String) keys.nextElement()).substring(1));
            }
        }
        return names;
    }

    public String getMetadata() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        return this.doc.readMetadata();
    }
}
