package com.cerience.reader.cpdf;

import com.cerience.reader.app.Account;

/* JADX INFO: loaded from: classes.dex */
class DefaultAppearance {
    private String fontName;
    private Float fontSize;
    private Integer leading;
    private String parsedString;
    private PdfColor textColor;

    DefaultAppearance() {
    }

    String getParsedString() {
        return this.parsedString;
    }

    String getFontName() {
        return this.fontName;
    }

    PdfColor getTextColor() {
        return this.textColor;
    }

    Float getFontSize() {
        return this.fontSize;
    }

    Integer getLeading() {
        return this.leading;
    }

    void parse(String appearances) {
        this.parsedString = appearances;
        try {
            GraphicsParser parser = new GraphicsParser(appearances);
            for (GraphicsCommand cmd = parser.getNextCommand(); cmd != null; cmd = parser.getNextCommand()) {
                String op = cmd.getOperation();
                if (op.equals("rg")) {
                    Object blue = cmd.getPrevOperand();
                    Object green = cmd.getPrevOperand();
                    Object red = cmd.getPrevOperand();
                    this.textColor = new PdfColor(red instanceof Integer ? ((Integer) red).intValue() : ((Float) red).floatValue(), green instanceof Integer ? ((Integer) green).intValue() : ((Float) green).floatValue(), blue instanceof Integer ? ((Integer) blue).intValue() : ((Float) blue).floatValue());
                } else if (op.equals("g")) {
                    Object obj = cmd.getPrevOperand();
                    int gray = (int) ((obj instanceof Integer ? ((Integer) obj).intValue() : ((Float) obj).floatValue()) * 255.0f);
                    this.textColor = new PdfColor((-16777216) | (gray << 16) | (gray << 8) | gray);
                } else if (op.equals("Tf")) {
                    Object size = cmd.getPrevOperand();
                    this.fontSize = Float.valueOf(size instanceof Integer ? ((Integer) size).intValue() : ((Float) size).floatValue());
                    String name = (String) cmd.getPrevOperand();
                    if (name.startsWith(Account.DIR_ROOT)) {
                        this.fontName = name.substring(1);
                    }
                } else if (op.equals("TL")) {
                    Object size2 = cmd.getPrevOperand();
                    this.leading = Integer.valueOf((int) ((size2 instanceof Integer ? ((Integer) size2).intValue() : ((Float) size2).floatValue()) * 100.0f));
                }
            }
            if (this.textColor == null) {
                this.textColor = new PdfColor(-16777216);
            }
        } catch (Exception e) {
            setDefaults();
        }
    }

    private void setDefaults() {
        if (this.textColor == null) {
            this.textColor = new PdfColor(0);
        }
        if (this.fontSize.floatValue() == 0.0f) {
            this.fontSize = Float.valueOf(12.0f);
        }
        if (this.fontName == null) {
            this.fontName = "Helvetica";
        }
        if (this.leading == null) {
            this.leading = new Integer(0);
        }
    }
}
