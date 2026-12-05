package com.cerience.reader.cpdf;

import com.cerience.reader.app.Account;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFObject;
import com.cerience.reader.pdf.PDFString;
import com.cerience.reader.render.FontObj;
import com.dropbox.client2.exception.DropboxServerException;
import java.io.DataOutputStream;

/* JADX INFO: loaded from: classes.dex */
class FontType0 extends BaseFont {
    private static String DroidSansFallbackJWidths = "1[261 269 402 644 550 824 703 226 300 300 550 550 250 320 269 375 550 550 550 550 550 550 550 550 550 550 269 269 550 550 550 425 867 609 621 601 683 527 492 691 703 339 269 578 492 871 730 742 578 742 589 519 519 699 566 882 546 527 539 304] 62[304 531 410 578 531 585 464 585 535 328 519 589 257 257 496 257 894 589 578 585 585 398 453 339 589 480 746 500 488 441 355 550 355 550] 97[375] 101[269] 107[550] 117[269] 126[425] 129[410] 134[207] 139[851 332] 142[742] 144[351 832] 148[578] 150[601 320] 154[832] 157[332 332] 160[332 738 738 738] 179[683] 192[578 531 531] 200[535 535 535] 204[257 257] 208[578] 210[578 578] 216[589 589] 219[589] 221[585] 645[578] 647[578] 694[550 550 550] 707[429] 720[484] 778[656]";
    private static String DroidSansFallbackKWidths = "1[261 269 402 644 550 824 703 226 300 300 550 550 250 320 269 375 550 550 550 550 550 550 550 550 550 550 269 269 550 550 550 425 867 609 621 601 683 527 492 691 703 339 269 578 492 871 730 742 578 742 589 519 519 699 566 882 546 527 539 304 375 304 531 410 578 531 585 464 585 535 328 519 589 257 257 496 257 894 589 578 585 585 398 453 339 589 480 746 500 488 441 355 550 355 550] 107[578] 130[550 550 550] 138[429] 155[484] 199[578] 206[207] 208[269 425] 214[550] 244[656] 666[851 683 332] 673[742] 675[351 578] 748[738] 751[738 738] 757[832] 759[578] 766[578] 768[601 585] 842[332 332 332]";

    FontType0(String name, float size, int color, String encoding, CpdfRender pdfRender) {
        super(name, size, color, encoding, pdfRender);
    }

    FontType0(FontObj fontObj, CpdfRender pdfRender) {
        super(fontObj, pdfRender);
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected String getSubtype() {
        return "Type0";
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    String getRsrcName() {
        return String.valueOf(this.name) + "-" + this.encoding;
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    int getLineSpacing(int leading) {
        return getFontHeight();
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    public int getNumRefs() {
        return 4;
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected void renderToStream(int index, DataOutputStream dos) throws Exception {
        Object obj = null;
        if (index == 0) {
            obj = makeFontDict(2);
        } else if (index == 1) {
            obj = makeDescendantDict(2);
        } else if (index == 2) {
            obj = makeDescriptorDict();
        } else if (index == 3) {
            obj = makeWidthsArray();
        }
        dos.writeBytes(Integer.toString(this.refs.get(index).getNum()));
        dos.write(32);
        dos.writeBytes(Integer.toString(this.refs.get(index).getGen()));
        dos.writeBytes(" obj\n");
        dos.writeBytes(obj.toString());
        dos.writeBytes("\nendobj\n");
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected PDFDict makeFontDict(int objFormat) {
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/Font";
        dict.add("/Type", obj);
        obj.obj = "/Type0";
        dict.add("/Subtype", obj);
        obj.obj = "/DroidSansFallback";
        dict.add("/BaseFont", obj);
        obj.obj = Account.DIR_ROOT + this.encoding;
        dict.add("/Encoding", obj);
        PDFArray descendants = makeDescendantArray(objFormat);
        appendToDict(dict, "/DescendantFonts", descendants);
        return dict;
    }

    private PDFArray makeDescendantArray(int objFormat) {
        Object descendants;
        PDFArray array = new PDFArray(null);
        if (objFormat == 1) {
            descendants = makeDescendantDict(1);
        } else {
            descendants = this.refs.get(1);
        }
        array.add(descendants);
        return array;
    }

    private PDFDict makeDescendantDict(int objFormat) {
        Object objMakeDescriptorDict;
        Object objMakeWidthsArray;
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/Font";
        dict.add("/Type", obj);
        obj.obj = "/CIDFontType0";
        dict.add("/Subtype", obj);
        obj.obj = "/DroidSansFallback";
        dict.add("/BaseFont", obj);
        obj.type = 1;
        obj.intNum = 1000;
        dict.add("/DW", obj);
        PDFDict sysInfoDict = new PDFDict(null);
        obj.intNum = 4;
        sysInfoDict.add("/Supplement", obj);
        obj.type = 6;
        if (this.encoding.equals("UniJIS-UCS2-H")) {
            obj.obj = new PDFString("Japan1");
        } else {
            obj.obj = new PDFString("Korea1");
        }
        sysInfoDict.add("/Ordering", obj);
        obj.obj = new PDFString("Adobe");
        sysInfoDict.add("/Registry", obj);
        obj.type = 8;
        obj.obj = sysInfoDict;
        dict.add("/CIDSystemInfo", obj);
        if (objFormat == 1) {
            objMakeDescriptorDict = makeDescriptorDict();
        } else {
            objMakeDescriptorDict = this.refs.get(2);
        }
        appendToDict(dict, "/FontDescriptor", objMakeDescriptorDict);
        if (objFormat == 1) {
            objMakeWidthsArray = makeWidthsArray();
        } else {
            objMakeWidthsArray = this.refs.get(3);
        }
        appendToDict(dict, "/W", objMakeWidthsArray);
        return dict;
    }

    private PDFDict makeDescriptorDict() {
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.type = 5;
        obj.obj = "/FontDescriptor";
        dict.add("/Type", obj);
        obj.obj = Account.DIR_ROOT + getBaseFontName();
        dict.add("/FontName", obj);
        obj.obj = "/Normal";
        dict.add("/FontStretch", obj);
        obj.type = 6;
        obj.obj = "(Droid Sans Fallback)";
        dict.add("/FontFamily", obj);
        obj.type = 1;
        obj.intNum = 60;
        dict.add("/StemV", obj);
        obj.intNum = DropboxServerException._400_BAD_REQUEST;
        dict.add("/FontWeight", obj);
        obj.intNum = 32;
        dict.add("/Flags", obj);
        obj.intNum = -265;
        dict.add("/Descent", obj);
        obj.intNum = 1042;
        dict.add("/Ascent", obj);
        obj.intNum = 535;
        dict.add("/XHeight", obj);
        obj.intNum = 714;
        dict.add("/CapHeight", obj);
        obj.intNum = 0;
        dict.add("/ItalicAngle", obj);
        PDFArray array = new PDFArray(null);
        array.add(-207);
        array.add(-265);
        array.add(1218);
        array.add(1042);
        obj.type = 7;
        obj.obj = array;
        dict.add("/FontBBox", obj);
        return dict;
    }

    private PDFArray makeWidthsArray() {
        PDFArray array = new PDFArray(null);
        String widths = this.encoding.equals("UniJIS-UCS2-H") ? DroidSansFallbackJWidths : DroidSansFallbackKWidths;
        PDFArray curArray = array;
        int i = 0;
        while (i < widths.length()) {
            char ch = widths.charAt(i);
            if (ch == '[') {
                PDFArray subarray = new PDFArray(null);
                curArray = subarray;
                i++;
            } else if (ch == ']') {
                array.add(curArray);
                curArray = array;
                i++;
            } else if (ch == ' ') {
                i++;
            } else {
                int nextSpace = widths.indexOf(32, i);
                if (nextSpace == -1) {
                    nextSpace = widths.length();
                }
                int nextOpenBracket = widths.indexOf(91, i);
                if (nextOpenBracket == -1) {
                    nextOpenBracket = widths.length();
                }
                int nextCloseBracket = widths.indexOf(93, i);
                if (nextCloseBracket == -1) {
                    nextCloseBracket = widths.length();
                }
                int end = Math.min(nextSpace, Math.min(nextOpenBracket, nextCloseBracket));
                curArray.add(Integer.valueOf(Integer.parseInt(widths.substring(i, end))));
                i = end;
            }
        }
        return array;
    }
}
