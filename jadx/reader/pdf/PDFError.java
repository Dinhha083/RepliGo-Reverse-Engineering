package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
public class PDFError {
    public static boolean nonStandardSecurityHandler;

    public static void error(int pos, String msg) {
        if (GlobalParams.obj == null || !GlobalParams.obj.getErrQuiet()) {
            if (pos >= 0) {
                System.err.print("Error (" + pos + "): ");
            } else {
                System.err.print("Error: ");
            }
            System.err.println(msg);
        }
    }
}
