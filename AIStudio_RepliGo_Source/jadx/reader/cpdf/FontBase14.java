package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFObject;
import com.cerience.reader.render.FontObj;

/* JADX INFO: loaded from: classes.dex */
class FontBase14 extends FontType1 {
    private static String[] fontNames = {"Courier", "Courier-Bold", "Courier-Oblique", "Courier-BoldOblique", "Helvetica", "Helvetica-Bold", "Helvetica-Oblique", "Helvetica-BoldOblique", "Times", "Times-Bold", "Times-Italic", "Times-BoldItalic", "Symbol", "ZapfDingbats"};
    public static String[] rsrcNames = {"Cour", "CoBl", "CoOb", "CoBO", "Helv", "HeBl", "HeOb", "HeBO", "Times", "TiBl", "TiIt", "TiBI", "Symb", "ZaDb"};
    private static String[] differences = {"24", "/breve", "/caron", "/circumflex", "/dotaccent", "/hungarumlaut", "/ogonek", "/ring", "/tilde", "39", "/quotesingle", "96", "/grave", "128", "/bullet", "/dagger", "/daggerdbl", "/ellipsis", "/emdash", "/endash", "/florin", "/fraction", "/guilsinglleft", "/guilsinglright", "/minus", "/perthousand", "/quotedblbase", "/quotedblleft", "/quotedblright", "/quoteleft", "/quoteright", "/quotesinglbase", "/trademark", "/fi", "/fl", "/Lslash", "/OE", "/Scaron", "/Ydieresis", "/Zcaron", "/dotlessi", "/lslash", "/oe", "/scaron", "/zcaron", "160", "/Euro", "164", "/currency", "166", "/brokenbar", "168", "/dieresis", "/copyright", "/ordfeminine", "172", "/logicalnot", "/.notdef", "/registered", "/macron", "/degree", "/plusminus", "/twosuperior", "/threesuperior", "/acute", "/mu", "183", "/periodcentered", "/cedilla", "/onesuperior", "/ordmasculine", "188", "/onequarter", "/onehalf", "/threequarters", "192", "/Agrave", "/Aacute", "/Acircumflex", "/Atilde", "/Adieresis", "/Aring", "/AE", "/Ccedilla", "/Egrave", "/Eacute", "/Ecircumflex", "/Edieresis", "/Igrave", "/Iacute", "/Icircumflex", "/Idieresis", "/Eth", "/Ntilde", "/Ograve", "/Oacute", "/Ocircumflex", "/Otilde", "/Odieresis", "/multiply", "/Oslash", "/Ugrave", "/Uacute", "/Ucircumflex", "/Udieresis", "/Yacute", "/Thorn", "/germandbls", "/agrave", "/aacute", "/acircumflex", "/atilde", "/adieresis", "/aring", "/ae", "/ccedilla", "/egrave", "/eacute", "/ecircumflex", "/edieresis", "/igrave", "/iacute", "/icircumflex", "/idieresis", "/eth", "/ntilde", "/ograve", "/oacute", "/ocircumflex", "/otilde", "/odieresis", "/divide", "/oslash", "/ugrave", "/uacute", "/ucircumflex", "/udieresis", "/yacute", "/thorn", "/ydieresis"};

    FontBase14(String name, float size, int color, String encoding, CpdfRender pdfRender) {
        super(name, size, color, null, pdfRender);
    }

    FontBase14(FontObj fontObj, CpdfRender pdfRender) {
        super(fontObj, pdfRender);
    }

    static boolean isBase14Font(String name) {
        return base14Index(name) != -1;
    }

    private static int base14Index(String name) {
        int i = 0;
        while (i < 14) {
            if (name.equals(fontNames[i]) || name.equals(rsrcNames[i])) {
                return i;
            }
            i++;
        }
        return -1;
    }

    @Override // com.cerience.reader.cpdf.FontType1, com.cerience.reader.cpdf.BaseFont
    public int getNumRefs() {
        return (this.name.equals("Symbol") || this.name.equals("ZapfDingbats")) ? 1 : 2;
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    String getBaseFontName() {
        return fontNames[base14Index(this.name)];
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    String getRsrcName() {
        return rsrcNames[base14Index(this.name)];
    }

    int getGlyphHeight() {
        return this.fontObj.fontSize;
    }

    @Override // com.cerience.reader.cpdf.FontType1
    PDFDict getAssociatedDict() {
        return makeEncodingDict();
    }

    @Override // com.cerience.reader.cpdf.FontType1
    protected Object getEncodingObject(int objFormat) {
        if (this.name.equals("Symbol") || this.name.equals("ZapfDingbats")) {
            return null;
        }
        if (objFormat == 1) {
            return makeEncodingDict();
        }
        return this.refs.get(1);
    }

    @Override // com.cerience.reader.cpdf.BaseFont
    protected String getBaseEncoding() {
        return "StandardEncoding";
    }

    protected PDFDict makeEncodingDict() {
        PDFArray diffs = getDifferencesArray();
        if (diffs == null) {
            return null;
        }
        PDFDict dict = new PDFDict(null);
        PDFObject obj = new PDFObject();
        obj.obj = "/Encoding";
        dict.add("/Type", obj);
        obj.type = 7;
        obj.obj = diffs;
        dict.add("/Differences", obj);
        obj.type = 8;
        return dict;
    }

    PDFArray getDifferencesArray() {
        if (this.name.equals("Symbol") || this.name.equals("ZapfDingbats")) {
            return null;
        }
        PDFArray array = new PDFArray(null);
        for (String s : differences) {
            if (Character.isDigit(s.charAt(0))) {
                array.add(new Integer(s));
            } else {
                array.add(s);
            }
        }
        return array;
    }
}
