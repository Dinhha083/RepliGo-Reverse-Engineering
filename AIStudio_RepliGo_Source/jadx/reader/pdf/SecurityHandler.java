package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
abstract class SecurityHandler {
    PDFDoc doc;

    abstract boolean authorize(Object obj);

    abstract void freeAuthData(Object obj);

    abstract Object getAuthData();

    abstract int getEncAlgorithm();

    abstract int getEncVersion();

    abstract byte[] getFileKey();

    abstract int getFileKeyLength();

    abstract boolean getOwnerPasswordOk();

    abstract int getPermissionFlags();

    abstract Object makeAuthData(String str, String str2);

    static SecurityHandler make(PDFDoc docA, Object encryptDictA) {
        Object filterObj = ((PDFDict) encryptDictA).lookup("/Filter");
        if (filterObj == "/Standard") {
            SecurityHandler secHdlr = new StandardSecurityHandler(docA, encryptDictA);
            return secHdlr;
        }
        if ((filterObj instanceof String) && ((String) filterObj).startsWith(Account.DIR_ROOT)) {
            PDFError.nonStandardSecurityHandler = true;
            PDFError.error(-1, "Couldn't find the " + filterObj + " security handler");
            return null;
        }
        PDFError.error(-1, "Missing or invalid 'Filter' entry in encryption dictionary");
        return null;
    }

    SecurityHandler(PDFDoc docA) {
        this.doc = docA;
    }

    boolean isUnencrypted() {
        return false;
    }

    boolean checkEncryption(String ownerPassword, String userPassword) {
        Object objMakeAuthData;
        if (ownerPassword != null || userPassword != null) {
            objMakeAuthData = makeAuthData(ownerPassword, userPassword);
        } else {
            objMakeAuthData = null;
        }
        boolean ok = authorize(objMakeAuthData);
        if (objMakeAuthData != null) {
            freeAuthData(objMakeAuthData);
        }
        for (int i = 0; !ok && i < 3; i++) {
            Object authData = getAuthData();
            if (authData == null) {
                break;
            }
            ok = authorize(authData);
            if (authData != null) {
                freeAuthData(authData);
            }
        }
        if (!ok) {
            PDFError.error(-1, "Incorrect password");
        }
        return ok;
    }
}
