package com.cerience.reader.pdf;

import android.support.v4.widget.ExploreByTouchHelper;
import com.cerience.reader.app.Account;
import com.cerience.reader.render.RenderObj;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class Annot {
    private static final int annotFlagHidden = 2;
    private static final int annotFlagNoRotate = 16;
    private static final int annotFlagNoView = 32;
    private static final int annotFlagPrint = 4;
    private static final double bezierCircle = 0.55228475d;
    private static final int fieldFlagComb = 16777216;
    private static final int fieldFlagCombo = 131072;
    private static final int fieldFlagCommitOnSelChange = 67108864;
    private static final int fieldFlagDoNotScroll = 8388608;
    private static final int fieldFlagDoNotSpellCheck = 4194304;
    private static final int fieldFlagEdit = 262144;
    private static final int fieldFlagFileSelect = 1048576;
    private static final int fieldFlagMultiSelect = 2097152;
    private static final int fieldFlagMultiline = 4096;
    private static final int fieldFlagNoExport = 4;
    private static final int fieldFlagNoToggleToOff = 16384;
    private static final int fieldFlagPassword = 8192;
    private static final int fieldFlagPushbutton = 65536;
    private static final int fieldFlagRadio = 32768;
    private static final int fieldFlagRadiosInUnison = 33554432;
    private static final int fieldFlagReadOnly = 1;
    private static final int fieldFlagRequired = 2;
    private static final int fieldFlagRichText = 33554432;
    private static final int fieldFlagSort = 524288;
    private static final int fieldQuadCenter = 1;
    private static final int fieldQuadLeft = 0;
    private static final int fieldQuadRight = 2;
    private PDFDict annotDict;
    private StringBuffer appearBuf = null;
    private Object appearance;
    private AnnotBorderStyle borderStyle;
    private int flags;
    private Vector<PDFRectangle> quadPoints;
    private PDFRef ref;
    private String type;
    private float xMax;
    private float xMin;
    private XRef xref;
    private float yMax;
    private float yMin;

    private static class NextLineParams {
        int end;
        int next;
        double width;

        NextLineParams(int endA, double widthA, int nextA) {
            this.end = endA;
            this.width = widthA;
            this.next = nextA;
        }
    }

    Annot(XRef xrefA, PDFDict acroForm, PDFDict dict, PDFRef refA) throws SyntaxException {
        int i;
        this.xref = xrefA;
        this.ref = refA;
        this.type = null;
        this.borderStyle = null;
        Object obj1 = dict.lookup("/Subtype");
        if ((obj1 instanceof String) && ((String) obj1).startsWith(Account.DIR_ROOT)) {
            this.type = (String) obj1;
        }
        Object obj2 = dict.lookup("/Rect");
        if ((obj2 instanceof PDFArray) && ((PDFArray) obj2).getLength() == 4) {
            this.yMax = 0.0f;
            this.xMax = 0.0f;
            this.yMin = 0.0f;
            this.xMin = 0.0f;
            Object obj3 = ((PDFArray) obj2).get(0);
            if (obj3 instanceof Number) {
                this.xMin = ((Number) obj3).floatValue();
            }
            Object obj4 = ((PDFArray) obj2).get(1);
            if (obj4 instanceof Number) {
                this.yMin = ((Number) obj4).floatValue();
            }
            Object obj5 = ((PDFArray) obj2).get(2);
            if (obj5 instanceof Number) {
                this.xMax = ((Number) obj5).floatValue();
            }
            Object obj6 = ((PDFArray) obj2).get(3);
            if (obj6 instanceof Number) {
                this.yMax = ((Number) obj6).floatValue();
            }
            if (this.xMin > this.xMax) {
                float t = this.xMin;
                this.xMin = this.xMax;
                this.xMax = t;
            }
            if (this.yMin > this.yMax) {
                float t2 = this.yMin;
                this.yMin = this.yMax;
                this.yMax = t2;
            }
            Object obj7 = dict.lookup("/F");
            if (obj7 instanceof Integer) {
                this.flags = ((Integer) obj7).intValue();
            } else {
                this.flags = 0;
            }
            int borderType = 1;
            double borderWidth = 1.0d;
            double[] borderDash = null;
            double borderR = 0.0d;
            double borderG = 0.0d;
            double borderB = 1.0d;
            Object obj8 = dict.lookup("/BS");
            if (obj8 instanceof PDFDict) {
                PDFDict d = (PDFDict) obj8;
                Object obj9 = d.lookup("/S");
                if (obj9 instanceof String) {
                    if (obj9 == "/S") {
                        borderType = 1;
                    } else if (obj9 == "/D") {
                        borderType = 2;
                    } else if (obj9 == "/B") {
                        borderType = 3;
                    } else if (obj9 == "/I") {
                        borderType = 4;
                    } else if (obj9 == "/U") {
                        borderType = 5;
                    }
                }
                Object obj10 = d.lookup("/W");
                borderWidth = obj10 instanceof Number ? ((Number) obj10).doubleValue() : 1.0d;
                Object obj11 = d.lookup("/D");
                if (obj11 instanceof PDFArray) {
                    PDFArray a = (PDFArray) obj11;
                    borderDash = new double[a.getLength()];
                    for (int i2 = 0; i2 < a.getLength(); i2++) {
                        Object obj12 = a.get(i2);
                        if (obj12 instanceof Number) {
                            borderDash[i2] = ((Number) obj12).doubleValue();
                        } else {
                            borderDash[i2] = 1.0d;
                        }
                    }
                }
            } else {
                Object obj13 = dict.lookup("/Border");
                if (obj13 instanceof PDFArray) {
                    PDFArray a2 = (PDFArray) obj13;
                    if (a2.getLength() >= 3) {
                        Object obj14 = a2.get(2);
                        borderWidth = obj14 instanceof Number ? ((Number) obj14).doubleValue() : 1.0d;
                        if (a2.getLength() >= 4) {
                            if (a2.get(3) instanceof PDFArray) {
                                borderType = 2;
                                borderDash = new double[a2.getLength()];
                                for (int i3 = 0; i3 < a2.getLength(); i3++) {
                                    Object obj15 = a2.get(i3);
                                    if (obj15 instanceof Number) {
                                        borderDash[i3] = ((Number) obj15).doubleValue();
                                    } else {
                                        borderDash[i3] = 1.0d;
                                    }
                                }
                            } else {
                                borderWidth = 0.0d;
                            }
                        }
                    }
                }
            }
            Object obj16 = dict.lookup("/C");
            if ((obj16 instanceof PDFArray) && ((PDFArray) obj16).getLength() == 3) {
                PDFArray a3 = (PDFArray) obj16;
                Object obj17 = a3.get(0);
                borderR = obj17 instanceof Number ? ((Number) obj17).doubleValue() : 0.0d;
                Object obj18 = a3.get(1);
                borderG = obj18 instanceof Number ? ((Number) obj18).doubleValue() : 0.0d;
                Object obj19 = a3.get(2);
                if (obj19 instanceof Number) {
                    borderB = ((Number) obj19).doubleValue();
                }
            }
            this.borderStyle = new AnnotBorderStyle(borderType, borderWidth, borderDash, borderR, borderG, borderB);
            this.appearance = null;
            Object apObj = dict.lookup("/AP");
            if (apObj instanceof PDFDict) {
                Object asObj = dict.lookup("/AS");
                if ((asObj instanceof String) && ((String) asObj).startsWith(Account.DIR_ROOT)) {
                    Object obj20 = ((PDFDict) apObj).lookup("/N");
                    if (obj20 instanceof PDFDict) {
                        Object obj21 = ((PDFDict) obj20).lookupNF((String) asObj);
                        if (obj21 instanceof PDFRef) {
                            this.appearance = obj21;
                        }
                    }
                } else {
                    Object obj22 = ((PDFDict) apObj).lookupNF("/N");
                    if (obj22 instanceof PDFRef) {
                        this.appearance = obj22;
                    }
                }
            }
            Object obj23 = dict.lookup("/QuadPoints");
            if ((obj23 instanceof PDFArray) && ((PDFArray) obj23).getLength() % 8 == 0) {
                this.quadPoints = new Vector<>();
                PDFArray a4 = (PDFArray) obj23;
                int length = a4.getLength();
                for (int i4 = 0; i4 < length; i4 = i) {
                    int yMin = Integer.MAX_VALUE;
                    int xMin = Integer.MAX_VALUE;
                    int yMax = ExploreByTouchHelper.INVALID_ID;
                    int xMax = Integer.MIN_VALUE;
                    int y = 0;
                    int x = 0;
                    i = i4;
                    for (int pt = 0; pt < 4; pt++) {
                        int i5 = i + 1;
                        Object obj24 = a4.get(i);
                        x = obj24 instanceof Number ? (int) (((Number) obj24).doubleValue() * 100.0d) : x;
                        i = i5 + 1;
                        Object obj25 = a4.get(i5);
                        y = obj25 instanceof Number ? (int) (((Number) obj25).doubleValue() * 100.0d) : y;
                        xMin = x < xMin ? x : xMin;
                        xMax = x > xMax ? x : xMax;
                        yMin = y < yMin ? y : yMin;
                        if (y > yMax) {
                            yMax = y;
                        }
                    }
                    PDFRectangle rect = new PDFRectangle(xMin, yMin, xMax, yMax);
                    this.quadPoints.addElement(rect);
                }
            }
            this.annotDict = dict;
            return;
        }
        throw new SyntaxException("Bad bounding box for annotation");
    }

    /* JADX WARN: Code duplicated, block: B:111:0x06bc  */
    void generateFieldAppearance(PDFDict field, PDFDict annot, PDFDict acroForm) {
        PDFDict mkDict;
        int ff;
        GfxFontDict fontDict;
        String da;
        int quadding;
        int topIdx;
        int quadding2;
        if (this.type.equals("/Widget")) {
            this.appearBuf = new StringBuffer();
            Object mkObj = annot.lookup("/MK");
            if (mkObj instanceof PDFDict) {
                mkDict = (PDFDict) mkObj;
            } else {
                mkDict = null;
            }
            if (mkDict != null) {
                Object obj1 = mkDict.lookup("/BG");
                if ((obj1 instanceof PDFArray) && ((PDFArray) obj1).getLength() > 0) {
                    setColor((PDFArray) obj1, true, 0);
                    this.appearBuf.append("0 0 " + (this.xMax - this.xMin) + " " + (this.yMax - this.yMin) + " re f\n");
                }
            }
            Object ftObj = fieldLookup(field, "/FT");
            Object obj2 = fieldLookup(field, "/Ff");
            if (obj2 instanceof Integer) {
                ff = ((Integer) obj2).intValue();
            } else {
                ff = 0;
            }
            if (mkDict != null) {
                double w = this.borderStyle.getWidth();
                if (w > 0.0d) {
                    Object obj3 = mkDict.lookup("/BC");
                    if (!(obj3 instanceof PDFArray) || ((PDFArray) obj3).getLength() <= 0) {
                        obj3 = mkDict.lookup("/BG");
                    }
                    if ((obj3 instanceof PDFArray) && ((PDFArray) obj3).getLength() > 0) {
                        double dx = this.xMax - this.xMin;
                        double dy = this.yMax - this.yMin;
                        boolean hasCaption = mkDict.lookup("/CA") instanceof PDFString;
                        if (ftObj == "/Btn" && (32768 & ff) != 0 && !hasCaption) {
                            double r = 0.5d * (dx < dy ? dx : dy);
                            switch (this.borderStyle.getType()) {
                                case 2:
                                    this.appearBuf.append("[");
                                    for (double d : this.borderStyle.getDash()) {
                                        this.appearBuf.append(" " + d);
                                    }
                                    this.appearBuf.append("] 0 d\n");
                                case 1:
                                case 5:
                                    this.appearBuf.append(String.valueOf(w) + " w\n");
                                    setColor((PDFArray) obj3, false, 0);
                                    drawCircle(0.5d * dx, 0.5d * dy, r - (0.5d * w), false);
                                    break;
                                case 3:
                                case 4:
                                    this.appearBuf.append(String.valueOf(0.5d * w) + " w\n");
                                    setColor((PDFArray) obj3, false, 0);
                                    drawCircle(0.5d * dx, 0.5d * dy, r - (0.25d * w), false);
                                    setColor((PDFArray) obj3, false, this.borderStyle.getType() == 3 ? 1 : -1);
                                    drawCircleTopLeft(0.5d * dx, 0.5d * dy, r - (0.75d * w));
                                    setColor((PDFArray) obj3, false, this.borderStyle.getType() == 3 ? -1 : 1);
                                    drawCircleBottomRight(0.5d * dx, 0.5d * dy, r - (0.75d * w));
                                    break;
                            }
                        } else {
                            switch (this.borderStyle.getType()) {
                                case 2:
                                    this.appearBuf.append("[");
                                    double[] dash = this.borderStyle.getDash();
                                    for (double d2 : dash) {
                                        this.appearBuf.append(" " + d2);
                                    }
                                    this.appearBuf.append("] 0 d\n");
                                case 1:
                                    this.appearBuf.append(String.valueOf(w) + " w\n");
                                    setColor((PDFArray) obj3, false, 0);
                                    this.appearBuf.append(String.valueOf(0.5d * w) + " " + (0.5d * w) + " " + (dx - w) + " " + (dy - w) + " re s\n");
                                    break;
                                case 3:
                                case 4:
                                    setColor((PDFArray) obj3, true, this.borderStyle.getType() == 3 ? 1 : -1);
                                    this.appearBuf.append("0 0 m\n");
                                    this.appearBuf.append("0 " + dy + " l\n");
                                    this.appearBuf.append(String.valueOf(dx) + " " + dy + " l\n");
                                    this.appearBuf.append(String.valueOf(dx - w) + " " + (dy - w) + " l\n");
                                    this.appearBuf.append(String.valueOf(w) + " " + (dy - w) + " l\n");
                                    this.appearBuf.append(String.valueOf(w) + " " + w + " l\n");
                                    this.appearBuf.append("f\n");
                                    setColor((PDFArray) obj3, true, this.borderStyle.getType() == 3 ? -1 : 1);
                                    this.appearBuf.append("0 0 m\n");
                                    this.appearBuf.append(String.valueOf(dx) + " 0 l\n");
                                    this.appearBuf.append(String.valueOf(dx) + " " + dy + " l\n");
                                    this.appearBuf.append(String.valueOf(dx - w) + " " + (dy - w) + " l\n");
                                    this.appearBuf.append(String.valueOf(dx - w) + " " + w + " l\n");
                                    this.appearBuf.append(String.valueOf(w) + " " + w + " l\n");
                                    this.appearBuf.append("f\n");
                                    break;
                                case 5:
                                    this.appearBuf.append(String.valueOf(w) + " w\n");
                                    setColor((PDFArray) obj3, false, 0);
                                    this.appearBuf.append("0 0 m " + dx + " 0 l s\n");
                                    break;
                            }
                            this.appearBuf.append(String.valueOf(w) + " " + w + " " + (dx - (2.0d * w)) + " " + (dy - (2.0d * w)) + " re W n\n");
                        }
                    }
                }
            }
            Object drObj = acroForm.lookup("/DR");
            if (drObj instanceof PDFDict) {
                Object obj4 = ((PDFDict) drObj).lookup("/Font");
                if (obj4 instanceof PDFDict) {
                    fontDict = new GfxFontDict(this.xref, null, (PDFDict) obj4, null, 0, 0);
                } else {
                    fontDict = null;
                }
            } else {
                fontDict = null;
            }
            Object obj5 = fieldLookup(field, "/DA");
            if (obj5 == null) {
                obj5 = acroForm.lookup("/DA");
            }
            if (obj5 instanceof PDFString) {
                da = ((PDFString) obj5).getString();
            } else {
                da = null;
            }
            if (ftObj == "/Btn") {
                String caption = null;
                if (mkDict != null) {
                    Object obj6 = mkDict.lookup("/CA");
                    if (obj6 instanceof PDFString) {
                        caption = ((PDFString) obj6).getString();
                    }
                }
                if ((32768 & ff) != 0) {
                    Object obj7 = fieldLookup(field, "/V");
                    if ((obj7 instanceof String) && ((String) obj7).startsWith(Account.DIR_ROOT) && annot.lookup("/AS") == obj7) {
                        if (caption != null) {
                            drawText(caption, da, fontDict, false, 0, 1, false, true);
                        } else if (mkDict != null) {
                            Object obj8 = mkDict.lookup("/BC");
                            if ((obj8 instanceof PDFArray) && ((PDFArray) obj8).getLength() > 0) {
                                double dx2 = this.xMax - this.xMin;
                                double dy2 = this.yMax - this.yMin;
                                setColor((PDFArray) obj8, true, 0);
                                double d3 = 0.5d * dx2;
                                double d4 = 0.5d * dy2;
                                if (dx2 >= dy2) {
                                    dx2 = dy2;
                                }
                                drawCircle(d3, d4, 0.2d * dx2, true);
                            }
                        }
                    }
                } else if ((65536 & ff) != 0) {
                    if (caption != null) {
                        drawText(caption, da, fontDict, false, 0, 1, false, false);
                    }
                } else if (fieldLookup(field, "/V") == "/Yes") {
                    if (caption == null) {
                        caption = "3";
                    }
                    drawText(caption, da, fontDict, false, 0, 1, false, true);
                }
            } else if (ftObj == "/Tx") {
                Object obj9 = fieldLookup(field, "/V");
                if (obj9 instanceof PDFString) {
                    Object obj10 = fieldLookup(field, "/Q");
                    if (obj10 instanceof Integer) {
                        quadding2 = ((Integer) obj10).intValue();
                    } else {
                        quadding2 = 0;
                    }
                    int comb = 0;
                    if ((16777216 & ff) != 0) {
                        Object obj11 = fieldLookup(field, "/MaxLen");
                        if (obj11 instanceof Integer) {
                            comb = ((Integer) obj11).intValue();
                        }
                    }
                    drawText(((PDFString) obj9).getString(), da, fontDict, (ff & 4096) != 0, comb, quadding2, true, false);
                }
            } else if (ftObj == "/Ch") {
                Object obj12 = fieldLookup(field, "/Q");
                if (obj12 instanceof Integer) {
                    quadding = ((Integer) obj12).intValue();
                } else {
                    quadding = 0;
                }
                if ((131072 & ff) != 0) {
                    Object obj13 = fieldLookup(field, "/V");
                    if (obj13 instanceof PDFString) {
                        drawText(((PDFString) obj13).getString(), da, fontDict, false, 0, quadding, true, false);
                    }
                } else {
                    Object obj14 = field.lookup("/Opt");
                    if (obj14 instanceof PDFArray) {
                        int nOptions = ((PDFArray) obj14).getLength();
                        String[] text = new String[nOptions];
                        for (int i = 0; i < nOptions; i++) {
                            text[i] = null;
                            Object obj15 = ((PDFArray) obj14).get(i);
                            if (obj15 instanceof PDFString) {
                                text[i] = ((PDFString) obj15).getString();
                            } else if ((obj15 instanceof PDFArray) && ((PDFArray) obj15).getLength() == 2) {
                                Object obj16 = ((PDFArray) obj15).get(1);
                                if (obj16 instanceof PDFString) {
                                    text[i] = ((PDFString) obj16).getString();
                                }
                            }
                            if (text[i] == null) {
                                text[i] = StringUtils.EMPTY;
                            }
                        }
                        boolean[] selection = new boolean[nOptions];
                        Object obj17 = fieldLookup(field, "/V");
                        for (int i2 = 0; i2 < nOptions; i2++) {
                            selection[i2] = false;
                            if (obj17 instanceof PDFString) {
                                if (((PDFString) obj17).getString().equals(text[i2])) {
                                    selection[i2] = true;
                                }
                            } else if (obj17 instanceof PDFArray) {
                                for (int j = 0; j < ((PDFArray) obj17).getLength(); j++) {
                                    Object obj18 = ((PDFArray) obj17).get(j);
                                    if ((obj18 instanceof PDFString) && ((PDFString) obj18).getString().equals(text[i2])) {
                                        selection[i2] = true;
                                    }
                                }
                            }
                        }
                        Object obj19 = field.lookup("/TI");
                        if (obj19 instanceof Integer) {
                            topIdx = ((Integer) obj19).intValue();
                        } else {
                            topIdx = 0;
                        }
                        drawListBox(text, selection, nOptions, topIdx, da, fontDict, quadding);
                    }
                }
            } else if (ftObj != "/Sig") {
                PDFError.error(-1, "Unknown field type");
            }
            PDFDict appearDict = new PDFDict(this.xref);
            appearDict.add("/Length", new Integer(this.appearBuf.length()));
            appearDict.add("/Subtype", "/Form");
            PDFArray a = new PDFArray(this.xref);
            a.add(new Double(0.0d));
            a.add(new Double(0.0d));
            a.add(new Double(this.xMax - this.xMin));
            a.add(new Double(this.yMax - this.yMin));
            appearDict.add("/BBox", a);
            if (drObj instanceof PDFDict) {
                appearDict.add("/Resources", drObj);
            }
            byte[] appearBuf2 = new byte[this.appearBuf.length()];
            for (int i3 = 0; i3 < this.appearBuf.length(); i3++) {
                appearBuf2[i3] = (byte) this.appearBuf.charAt(i3);
            }
            this.appearance = new MemStream(appearBuf2, 0, this.appearBuf.length(), appearDict);
        }
    }

    void setColor(PDFArray a, boolean fill, int adjust) {
        String buf;
        double[] color = new double[4];
        int nComps = a.getLength();
        if (nComps > 4) {
            nComps = 4;
        }
        for (int i = 0; i < nComps && i < 4; i++) {
            Object obj1 = a.get(i);
            if (obj1 instanceof Number) {
                color[i] = ((Number) obj1).doubleValue();
            } else {
                color[i] = 0.0d;
            }
        }
        if (nComps == 4) {
            adjust = -adjust;
        }
        if (adjust > 0) {
            for (int i2 = 0; i2 < nComps; i2++) {
                color[i2] = (0.5d * color[i2]) + 0.5d;
            }
        } else if (adjust < 0) {
            for (int i3 = 0; i3 < nComps; i3++) {
                color[i3] = 0.5d * color[i3];
            }
        }
        if (nComps == 4) {
            buf = String.valueOf(color[0]) + " " + color[1] + " " + color[2] + " " + color[3] + " " + (fill ? "k" : "K") + IOUtils.LINE_SEPARATOR_UNIX;
        } else if (nComps == 3) {
            buf = String.valueOf(color[0]) + " " + color[1] + " " + color[2] + " " + (fill ? "rg" : "RG") + IOUtils.LINE_SEPARATOR_UNIX;
        } else {
            buf = String.valueOf(color[0]) + " " + (fill ? "g" : "G") + IOUtils.LINE_SEPARATOR_UNIX;
        }
        this.appearBuf.append(buf);
    }

    void drawText(String text, String da, GfxFontDict fontDict, boolean multiline, int comb, int quadding, boolean txField, boolean forceZapfDingbats) {
        Vector<String> daToks;
        double w;
        double x;
        double x2;
        double x3;
        int tmPos = -1;
        int tfPos = -1;
        if (da != null) {
            daToks = new Vector<>();
            int i = 0;
            while (i < da.length()) {
                while (i < da.length() && Lexer.isSpace(da.charAt(i))) {
                    i++;
                }
                if (i < da.length()) {
                    int j = i + 1;
                    while (j < da.length() && !Lexer.isSpace(da.charAt(j))) {
                        j++;
                    }
                    daToks.add(da.substring(i, j));
                    i = j;
                }
            }
            for (int i2 = 2; i2 < daToks.size(); i2++) {
                if (i2 >= 2 && daToks.get(i2).equals("Tf")) {
                    tfPos = i2 - 2;
                } else if (i2 >= 6 && daToks.get(i2).equals("Tm")) {
                    tmPos = i2 - 6;
                }
            }
        } else {
            daToks = null;
        }
        if (forceZapfDingbats && tfPos >= 0 && !daToks.get(tfPos).equals("/ZaDb")) {
            daToks.set(tfPos, "/ZaDb");
        }
        GfxFont font = null;
        double fontSize = 0.0d;
        if (tfPos >= 0) {
            String tok = daToks.get(tfPos);
            if (tok.startsWith(Account.DIR_ROOT)) {
                if (fontDict == null || (font = fontDict.lookup(tok)) == null) {
                    PDFError.error(-1, "Unknown font in field's DA string");
                }
            } else {
                PDFError.error(-1, "Invalid font name in 'Tf' operator in field's DA string");
            }
            try {
                fontSize = Double.parseDouble(daToks.get(tfPos + 1));
            } catch (NumberFormatException e) {
                fontSize = 0.0d;
            }
        } else {
            PDFError.error(-1, "Missing 'Tf' operator in field's DA string");
        }
        double border = this.borderStyle.getWidth();
        if (txField) {
            this.appearBuf.append("/Tx BMC\n");
        }
        this.appearBuf.append("q\n");
        this.appearBuf.append("BT\n");
        if (multiline) {
            double wMax = (((double) (this.xMax - this.xMin)) - (2.0d * border)) - 4.0d;
            if (fontSize == 0.0d) {
                fontSize = 20.0d;
                while (fontSize > 1.0d) {
                    double y = this.yMax - this.yMin;
                    double w2 = 0.0d;
                    int i3 = 0;
                    while (i3 < text.length()) {
                        NextLineParams nextLine = getNextLine(text, i3, font, fontSize, wMax);
                        if (nextLine.width > w2) {
                            w2 = nextLine.width;
                        }
                        i3 = nextLine.next;
                        y -= fontSize;
                    }
                    if (y >= 0.33d * fontSize) {
                        break;
                    } else {
                        fontSize -= 1.0d;
                    }
                }
                if (tfPos >= 0) {
                    daToks.set(tfPos + 1, Double.toString(fontSize));
                }
            }
            double y2 = this.yMax - this.yMin;
            if (tmPos >= 0) {
                daToks.set(tmPos + 4, "0");
                daToks.set(tmPos + 5, Double.toString(y2));
            }
            if (daToks != null) {
                for (int i4 = 0; i4 < daToks.size(); i4++) {
                    this.appearBuf.append(daToks.get(i4));
                    this.appearBuf.append(RenderObj.RO_LINECAPSQUARE);
                }
            }
            if (tmPos < 0) {
                this.appearBuf.append("1 0 0 1 0 " + y2 + " Tm\n");
            }
            int i5 = 0;
            double xPrev = 0.0d;
            while (i5 < text.length()) {
                NextLineParams nextLine2 = getNextLine(text, i5, font, fontSize, wMax);
                switch (quadding) {
                    case 1:
                        x3 = (((double) (this.xMax - this.xMin)) - nextLine2.width) / 2.0d;
                        break;
                    case 2:
                        x3 = ((((double) (this.xMax - this.xMin)) - border) - 2.0d) - nextLine2.width;
                        break;
                    default:
                        x3 = border + 2.0d;
                        break;
                }
                this.appearBuf.append(String.valueOf(x3 - xPrev) + " " + (-fontSize) + " Td\n");
                this.appearBuf.append('(');
                while (i5 < nextLine2.end) {
                    char c = text.charAt(i5);
                    if (c == '(' || c == ')' || c == '\\') {
                        this.appearBuf.append(IOUtils.DIR_SEPARATOR_WINDOWS);
                        this.appearBuf.append(c);
                    } else if (c < ' ' || c >= 128) {
                        String buf = Integer.toOctalString(c & 255);
                        this.appearBuf.append(String.valueOf("000".substring(0, 3 - buf.length())) + buf);
                    } else {
                        this.appearBuf.append(c);
                    }
                    i5++;
                }
                this.appearBuf.append(") Tj\n");
                i5 = nextLine2.next;
                xPrev = x3;
            }
        } else if (comb > 0) {
            double w3 = (((double) (this.xMax - this.xMin)) - (2.0d * border)) / ((double) comb);
            if (fontSize == 0.0d) {
                double fontSize2 = ((double) (this.yMax - this.yMin)) - (2.0d * border);
                if (w3 < fontSize2) {
                    fontSize2 = w3;
                }
                fontSize = Math.floor(fontSize2);
                if (tfPos >= 0) {
                    daToks.set(tfPos + 1, Double.toString(fontSize));
                }
            }
            switch (quadding) {
                case 1:
                    x2 = 2.0d + border + (0.5d * ((double) (comb - text.length())) * w3);
                    break;
                case 2:
                    x2 = 2.0d + border + (((double) (comb - text.length())) * w3);
                    break;
                default:
                    x2 = border + 2.0d;
                    break;
            }
            double y3 = (0.5d * ((double) (this.yMax - this.yMin))) - (0.4d * fontSize);
            if (tmPos >= 0) {
                daToks.set(tmPos + 4, Double.toString(x2));
                daToks.set(tmPos + 5, Double.toString(y3));
            }
            if (daToks != null) {
                for (int i6 = 0; i6 < daToks.size(); i6++) {
                    this.appearBuf.append(daToks.get(i6));
                    this.appearBuf.append(RenderObj.RO_LINECAPSQUARE);
                }
            }
            if (tmPos < 0) {
                this.appearBuf.append("1 0 0 1 " + x2 + " " + y3 + " Tm\n");
            }
            String buf2 = String.valueOf(w3) + " 0 Td\n";
            for (int i7 = 0; i7 < text.length(); i7++) {
                if (i7 > 0) {
                    this.appearBuf.append(buf2);
                }
                this.appearBuf.append('(');
                char c2 = text.charAt(i7);
                if (c2 == '(' || c2 == ')' || c2 == '\\') {
                    this.appearBuf.append(IOUtils.DIR_SEPARATOR_WINDOWS);
                    this.appearBuf.append(c2);
                } else if (c2 < ' ' || c2 >= 128) {
                    String buf3 = Integer.toOctalString(c2 & 255);
                    buf2 = String.valueOf("000".substring(0, 3 - buf3.length())) + buf3;
                    this.appearBuf.append(buf2);
                } else {
                    this.appearBuf.append(c2);
                }
                this.appearBuf.append(") Tj\n");
            }
        } else {
            if (font != null && !font.isCIDFont()) {
                w = 0.0d;
                for (int i8 = 0; i8 < text.length(); i8++) {
                    w += ((double) ((Gfx8BitFont) font).getWidth(text.charAt(i8))) / 1000.0d;
                }
            } else {
                w = ((double) text.length()) * 0.5d;
            }
            if (fontSize == 0.0d) {
                double fontSize3 = ((double) (this.yMax - this.yMin)) - (2.0d * border);
                double fontSize4 = (((double) ((this.xMax - this.xMin) - 4.0f)) - (2.0d * border)) / w;
                if (fontSize4 < fontSize3) {
                    fontSize3 = fontSize4;
                }
                fontSize = Math.floor(fontSize3);
                if (tfPos >= 0) {
                    daToks.set(tfPos + 1, Double.toString(fontSize));
                }
            }
            double w4 = w * fontSize;
            switch (quadding) {
                case 1:
                    x = (((double) (this.xMax - this.xMin)) - w4) / 2.0d;
                    break;
                case 2:
                    x = ((((double) (this.xMax - this.xMin)) - border) - 2.0d) - w4;
                    break;
                default:
                    x = border + 2.0d;
                    break;
            }
            double y4 = (0.5d * ((double) (this.yMax - this.yMin))) - (0.4d * fontSize);
            if (tmPos >= 0) {
                daToks.set(tmPos + 4, Double.toString(x));
                daToks.set(tmPos + 5, Double.toString(y4));
            }
            if (daToks != null) {
                for (int i9 = 0; i9 < daToks.size(); i9++) {
                    this.appearBuf.append(daToks.get(i9));
                    this.appearBuf.append(RenderObj.RO_LINECAPSQUARE);
                }
            }
            if (tmPos < 0) {
                this.appearBuf.append("1 0 0 1 " + x + " " + y4 + " Tm\n");
            }
            this.appearBuf.append('(');
            for (int i10 = 0; i10 < text.length(); i10++) {
                char c3 = text.charAt(i10);
                if (c3 == '(' || c3 == ')' || c3 == '\\') {
                    this.appearBuf.append(IOUtils.DIR_SEPARATOR_WINDOWS);
                    this.appearBuf.append(c3);
                } else if (c3 < ' ' || c3 >= 128) {
                    String buf4 = Integer.toOctalString(c3 & 255);
                    this.appearBuf.append(String.valueOf("000".substring(0, 3 - buf4.length())) + buf4);
                } else {
                    this.appearBuf.append(c3);
                }
            }
            this.appearBuf.append(") Tj\n");
        }
        this.appearBuf.append("ET\n");
        this.appearBuf.append("Q\n");
        if (txField) {
            this.appearBuf.append("EMC\n");
        }
    }

    void drawListBox(String[] text, boolean[] selection, int nOptions, int topIdx, String da, GfxFontDict fontDict, int quadding) {
        Vector<String> daToks;
        double w;
        double x;
        double w2;
        int tmPos = -1;
        int tfPos = -1;
        if (da != null) {
            daToks = new Vector<>();
            int i = 0;
            while (i < da.length()) {
                while (i < da.length() && Lexer.isSpace(da.charAt(i))) {
                    i++;
                }
                if (i < da.length()) {
                    int j = i + 1;
                    while (j < da.length() && !Lexer.isSpace(da.charAt(j))) {
                        j++;
                    }
                    daToks.add(da.substring(i, j));
                    i = j;
                }
            }
            for (int i2 = 2; i2 < daToks.size(); i2++) {
                if (i2 >= 2 && daToks.get(i2).equals("Tf")) {
                    tfPos = i2 - 2;
                } else if (i2 >= 6 && daToks.get(i2).equals("Tm")) {
                    tmPos = i2 - 6;
                }
            }
        } else {
            daToks = null;
        }
        GfxFont font = null;
        double fontSize = 0.0d;
        if (tfPos >= 0) {
            String tok = daToks.get(tfPos);
            if (tok.length() >= 1 && tok.charAt(0) == '/') {
                if (fontDict == null || (font = fontDict.lookup(tok)) == null) {
                    PDFError.error(-1, "Unknown font in field's DA string");
                }
            } else {
                PDFError.error(-1, "Invalid font name in 'Tf' operator in field's DA string");
            }
            fontSize = Double.parseDouble(daToks.get(tfPos + 1));
        } else {
            PDFError.error(-1, "Missing 'Tf' operator in field's DA string");
        }
        double border = this.borderStyle.getWidth();
        if (fontSize == 0.0d) {
            double wMax = 0.0d;
            for (int i3 = 0; i3 < nOptions; i3++) {
                if (font != null && !font.isCIDFont()) {
                    w2 = 0.0d;
                    for (int j2 = 0; j2 < text[i3].length(); j2++) {
                        w2 += ((double) ((Gfx8BitFont) font).getWidth(text[i3].charAt(j2))) / 1000.0d;
                    }
                } else {
                    w2 = ((double) text[i3].length()) * 0.5d;
                }
                if (w2 > wMax) {
                    wMax = w2;
                }
            }
            double fontSize2 = ((double) (this.yMax - this.yMin)) - (2.0d * border);
            double fontSize3 = (((double) ((this.xMax - this.xMin) - 4.0f)) - (2.0d * border)) / wMax;
            if (fontSize3 < fontSize2) {
                fontSize2 = fontSize3;
            }
            fontSize = Math.floor(fontSize2);
            if (tfPos >= 0) {
                daToks.set(tfPos + 1, Double.toString(fontSize));
            }
        }
        double y = ((double) (this.yMax - this.yMin)) - (1.1d * fontSize);
        for (int i4 = topIdx; i4 < nOptions; i4++) {
            this.appearBuf.append("q\n");
            if (selection[i4]) {
                this.appearBuf.append("0 g f\n");
                this.appearBuf.append(String.valueOf(border) + " " + (y - (0.2d * fontSize)) + " " + (((double) (this.xMax - this.xMin)) - (2.0d * border)) + " " + (1.1d * fontSize) + " re f\n");
            }
            this.appearBuf.append("BT\n");
            if (font != null && !font.isCIDFont()) {
                w = 0.0d;
                for (int j3 = 0; j3 < text[i4].length(); j3++) {
                    w += ((double) ((Gfx8BitFont) font).getWidth(text[i4].charAt(j3))) / 1000.0d;
                }
            } else {
                w = ((double) text[i4].length()) * 0.5d;
            }
            double w3 = w * fontSize;
            switch (quadding) {
                case 1:
                    x = (((double) (this.xMax - this.xMin)) - w3) / 2.0d;
                    break;
                case 2:
                    x = ((((double) (this.xMax - this.xMin)) - border) - 2.0d) - w3;
                    break;
                default:
                    x = border + 2.0d;
                    break;
            }
            if (tmPos >= 0) {
                daToks.set(tmPos + 4, Double.toString(x));
                daToks.set(tmPos + 5, Double.toString(y));
            }
            if (daToks != null) {
                for (int j4 = 0; j4 < daToks.size(); j4++) {
                    this.appearBuf.append(daToks.get(j4));
                    this.appearBuf.append(RenderObj.RO_LINECAPSQUARE);
                }
            }
            if (tmPos < 0) {
                this.appearBuf.append("1 0 0 1 " + x + " " + y + " Tm\n");
            }
            if (selection[i4]) {
                this.appearBuf.append("1 g\n");
            }
            this.appearBuf.append('(');
            for (int j5 = 0; j5 < text[i4].length(); j5++) {
                char c = text[i4].charAt(j5);
                if (c == '(' || c == ')' || c == '\\') {
                    this.appearBuf.append(IOUtils.DIR_SEPARATOR_WINDOWS);
                    this.appearBuf.append(c);
                } else if (c < ' ' || c >= 128) {
                    String buf = Integer.toOctalString(c & 255);
                    this.appearBuf.append(String.valueOf("000".substring(0, 3 - buf.length())) + buf);
                } else {
                    this.appearBuf.append(c);
                }
            }
            this.appearBuf.append(") Tj\n");
            this.appearBuf.append("ET\n");
            this.appearBuf.append("Q\n");
            y -= 1.1d * fontSize;
        }
    }

    NextLineParams getNextLine(String text, int start, GfxFont font, double fontSize, double wMax) {
        double width;
        char c;
        double width2;
        double w = 0.0d;
        int j = start;
        while (j < text.length() && w <= wMax && (c = text.charAt(j)) != '\n' && c != '\r') {
            if (font != null && !font.isCIDFont()) {
                width2 = ((double) ((Gfx8BitFont) font).getWidth(c)) / 1000.0d;
            } else {
                width2 = 0.5d;
            }
            double dw = width2 * fontSize;
            w += dw;
            j++;
        }
        if (w > wMax) {
            int k = j;
            while (k > start && text.charAt(k - 1) != ' ') {
                k--;
            }
            while (k > start && text.charAt(k - 1) == ' ') {
                k--;
            }
            if (k > start) {
                j = k;
            }
            if (j == start) {
                j = start + 1;
            }
        }
        int end = j;
        double w2 = 0.0d;
        for (int k2 = start; k2 < j; k2++) {
            if (font != null && !font.isCIDFont()) {
                width = ((double) ((Gfx8BitFont) font).getWidth(text.charAt(k2))) / 1000.0d;
            } else {
                width = 0.5d;
            }
            double dw2 = width * fontSize;
            w2 += dw2;
        }
        while (j < text.length() && text.charAt(j) == ' ') {
            j++;
        }
        if (j < text.length() && text.charAt(j) == '\r') {
            j++;
        }
        if (j < text.length() && text.charAt(j) == '\n') {
            j++;
        }
        return new NextLineParams(end, w2, j);
    }

    void drawCircle(double cx, double cy, double r, boolean fill) {
        this.appearBuf.append(String.valueOf(cx + r) + " " + cy + " m\n");
        this.appearBuf.append(String.valueOf(cx + r) + " " + ((bezierCircle * r) + cy) + " " + ((bezierCircle * r) + cx) + " " + (cy + r) + " " + cx + " " + (cy + r) + " c\n");
        this.appearBuf.append(String.valueOf(cx - (bezierCircle * r)) + " " + (cy + r) + " " + (cx - r) + " " + ((bezierCircle * r) + cy) + " " + (cx - r) + " " + cy + " c\n");
        this.appearBuf.append(String.valueOf(cx - r) + " " + (cy - (bezierCircle * r)) + " " + (cx - (bezierCircle * r)) + " " + (cy - r) + " " + cx + " " + (cy - r) + " c\n");
        this.appearBuf.append(String.valueOf((bezierCircle * r) + cx) + " " + (cy - r) + " " + (cx + r) + " " + (cy - (bezierCircle * r)) + " " + (cx + r) + " " + cy + " c\n");
        this.appearBuf.append(fill ? "f\n" : "s\n");
    }

    void drawCircleTopLeft(double cx, double cy, double r) {
        double r2 = r / Math.sqrt(2.0d);
        this.appearBuf.append(String.valueOf(cx + r2) + " " + (cy + r2) + " m\n");
        this.appearBuf.append(String.valueOf((0.44771525d * r2) + cx) + " " + ((1.55228475d * r2) + cy) + " " + (cx - (0.44771525d * r2)) + " " + ((1.55228475d * r2) + cy) + " " + (cx - r2) + " " + (cy + r2) + " c\n");
        this.appearBuf.append(String.valueOf(cx - (1.55228475d * r2)) + " " + ((0.44771525d * r2) + cy) + " " + (cx - (1.55228475d * r2)) + " " + (cy - (0.44771525d * r2)) + " " + (cx - r2) + " " + (cy - r2) + " c\n");
        this.appearBuf.append("S\n");
    }

    void drawCircleBottomRight(double cx, double cy, double r) {
        double r2 = r / Math.sqrt(2.0d);
        this.appearBuf.append(String.valueOf(cx - r2) + " " + (cy - r2) + " m\n");
        this.appearBuf.append(String.valueOf(cx - (0.44771525d * r2)) + " " + (cy - (1.55228475d * r2)) + " " + ((0.44771525d * r2) + cx) + " " + (cy - (1.55228475d * r2)) + " " + (cx + r2) + " " + (cy - r2) + " c\n");
        this.appearBuf.append(String.valueOf((1.55228475d * r2) + cx) + " " + (cy - (0.44771525d * r2)) + " " + ((1.55228475d * r2) + cx) + " " + ((0.44771525d * r2) + cy) + " " + (cx + r2) + " " + (cy + r2) + " c\n");
        this.appearBuf.append("S\n");
    }

    Object fieldLookup(PDFDict field, String key) {
        Object obj = field.lookup(key);
        if (obj == null) {
            Object parent = field.lookup("/Parent");
            if (parent instanceof PDFDict) {
                return fieldLookup((PDFDict) parent, key);
            }
            return null;
        }
        return obj;
    }

    void draw(Gfx gfx, boolean printing) {
        Object obj;
        if ((this.flags & 2) == 0) {
            if (printing && (this.flags & 4) == 0) {
                return;
            }
            if (printing || (this.flags & 32) == 0) {
                boolean isLink = this.type.equals("/Link");
                if (!isLink) {
                    if (this.appearance instanceof PDFRef) {
                        obj = this.xref.fetch((PDFRef) this.appearance);
                    } else {
                        obj = this.appearance;
                    }
                    if (obj == null) {
                        obj = this.quadPoints;
                    }
                    gfx.drawAnnot(obj, this.type, this.borderStyle, this.xMin, this.yMin, this.xMax, this.yMax, this.ref.getNum());
                }
            }
        }
    }

    Object getAppearance() {
        return this.appearance instanceof PDFRef ? this.xref.fetch((PDFRef) this.appearance) : this.appearance;
    }

    AnnotBorderStyle getBorderStyle() {
        return this.borderStyle;
    }

    boolean match(PDFRef refA) {
        return this.ref.equals(refA);
    }

    public PDFDict getDict() {
        return this.annotDict;
    }

    public PDFRef getRef() {
        return this.ref;
    }
}
