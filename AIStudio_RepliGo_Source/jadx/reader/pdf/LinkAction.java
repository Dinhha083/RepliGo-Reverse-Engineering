package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public abstract class LinkAction {
    public static final int actionGoTo = 1;
    public static final int actionGoToR = 2;
    public static final int actionLaunch = 3;
    public static final int actionMovie = 6;
    public static final int actionNamed = 5;
    public static final int actionURI = 4;
    public static final int actionUnknown = 7;

    public abstract int getKind();

    static LinkAction parseDest(Object obj) throws SyntaxException {
        return new LinkGoTo(obj);
    }

    static LinkAction parseAction(Object obj, String baseURI) throws SyntaxException {
        if (!(obj instanceof PDFDict)) {
            throw new SyntaxException("Bad annotation action");
        }
        PDFDict dict = (PDFDict) obj;
        Object obj2 = dict.lookup("/S");
        if (obj2 == "/GoTo") {
            Object obj3 = dict.lookup("/D");
            try {
                LinkAction action = new LinkGoTo(obj3);
                return action;
            } catch (SyntaxException e) {
                return null;
            }
        }
        if (obj2 == "/GoToR") {
            Object obj4 = dict.lookup("/F");
            Object obj5 = dict.lookup("/D");
            LinkAction action2 = new LinkGoToR(obj4, obj5);
            return action2;
        }
        if (obj2 == "/Launch") {
            LinkAction action3 = new LinkLaunch(dict);
            return action3;
        }
        if (obj2 == "/URI") {
            Object obj6 = dict.lookup("/URI");
            LinkAction action4 = new LinkURI(obj6, baseURI);
            return action4;
        }
        if (obj2 == "/Named") {
            Object obj7 = dict.lookup("/N");
            LinkAction action5 = new LinkNamed(obj7);
            return action5;
        }
        if (obj2 == "Movie") {
            Object obj8 = dict.lookup("/Annot");
            Object obj9 = dict.lookup("/T");
            LinkAction action6 = new LinkMovie(obj8, obj9);
            return action6;
        }
        if ((obj2 instanceof String) && ((String) obj2).startsWith(Account.DIR_ROOT)) {
            LinkAction action7 = new LinkUnknown(((String) obj2).substring(1));
            return action7;
        }
        throw new SyntaxException("Bad annotation action");
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0051 A[PHI: r4
      0x0051: PHI (r4v2 'obj' java.lang.Object) = (r4v1 'obj' java.lang.Object), (r4v4 'obj' java.lang.Object) binds: [B:20:0x0045, B:22:0x004f] A[DONT_GENERATE, DONT_INLINE]] */
    static String getFileSpecName(Object fileSpecObj) throws SyntaxException {
        Object obj;
        String os = System.getProperty("os.name");
        boolean win = os != null && os.startsWith("Windows");
        StringBuffer name = null;
        if (fileSpecObj instanceof PDFString) {
            name = new StringBuffer(((PDFString) fileSpecObj).getString());
        } else if (fileSpecObj instanceof PDFDict) {
            PDFDict dict = (PDFDict) fileSpecObj;
            if (win) {
                obj = dict.lookup("/DOS");
            } else {
                obj = dict.lookup("/Unix");
            }
            if (!(obj instanceof PDFString)) {
                obj = dict.lookup("/F");
                if (obj instanceof PDFString) {
                    name = new StringBuffer(((PDFString) obj).getString());
                }
            } else {
                name = new StringBuffer(((PDFString) obj).getString());
            }
        }
        if (name == null) {
            throw new SyntaxException("Illegal file spec in link");
        }
        if (win) {
            int i = 0;
            if (name.charAt(0) == '/') {
                if (name.length() >= 2 && name.charAt(1) == '/') {
                    name.deleteCharAt(0);
                    i = 0;
                } else if (name.length() >= 2 && (((name.charAt(1) >= 'a' && name.charAt(1) <= 'z') || (name.charAt(1) >= 'A' && name.charAt(1) <= 'Z')) && (name.length() == 2 || name.charAt(2) == '/'))) {
                    name.setCharAt(0, name.charAt(1));
                    name.setCharAt(1, ':');
                    i = 2;
                } else {
                    int j = 2;
                    while (j < name.length() && (name.charAt(j - 1) == '\\' || name.charAt(j) != '/')) {
                        j++;
                    }
                    if (j < name.length()) {
                        name.setCharAt(0, IOUtils.DIR_SEPARATOR_WINDOWS);
                        name.insert(0, IOUtils.DIR_SEPARATOR_WINDOWS);
                        i = 2;
                    }
                }
            }
            while (i < name.length()) {
                if (name.charAt(i) == '/') {
                    name.setCharAt(i, IOUtils.DIR_SEPARATOR_WINDOWS);
                } else if (name.charAt(i) == '\\' && i + 1 < name.length() && name.charAt(i + 1) == '/') {
                    name.deleteCharAt(i);
                }
                i++;
            }
        }
        return name.toString();
    }
}
