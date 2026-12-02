package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class Catalog {
    private PDFDict acroForm;
    private String baseURI;
    private PDFDict dests;
    private PDFStream metadata;
    private PDFDict nameTree;
    private PDFDict outline;
    private Vector<Page> pages;
    PDFDict pagesDict;
    private PDFDict structTreeRoot;
    private XRef xref;

    Catalog(XRef xrefA) throws SyntaxException {
        this.xref = xrefA;
        Object obj = this.xref.getCatalog();
        if (!(obj instanceof PDFDict)) {
            throw new SyntaxException("Catalog object is wrong type");
        }
        PDFDict catDict = (PDFDict) obj;
        Object obj2 = catDict.lookup("/Pages");
        if (!(obj2 instanceof PDFDict)) {
            throw new SyntaxException("Top-level pages object is wrong type");
        }
        this.pagesDict = (PDFDict) obj2;
        Object obj3 = this.pagesDict.lookup("/Count");
        if (!(obj3 instanceof Number)) {
            throw new SyntaxException("Page count in top-level pages object is wrong type");
        }
        int numPages0 = ((Number) obj3).intValue();
        this.pages = new Vector<>(numPages0);
        this.pages.setSize(numPages0);
        this.dests = null;
        Object obj4 = catDict.lookup("/Dests");
        if (obj4 instanceof PDFDict) {
            this.dests = (PDFDict) obj4;
        }
        this.nameTree = null;
        Object obj5 = catDict.lookup("/Names");
        if (obj5 instanceof PDFDict) {
            Object obj6 = ((PDFDict) obj5).lookup("/Dests");
            if (obj6 instanceof PDFDict) {
                this.nameTree = (PDFDict) obj6;
            }
        }
        this.baseURI = null;
        Object obj7 = catDict.lookup("/URI");
        if (obj7 instanceof PDFDict) {
            Object obj8 = ((PDFDict) obj7).lookup("/Base");
            if (obj8 instanceof PDFString) {
                this.baseURI = ((PDFString) obj8).getString();
            }
        }
        this.metadata = null;
        Object obj9 = catDict.lookup("/Metadata");
        if (obj9 instanceof PDFStream) {
            this.metadata = (PDFStream) obj9;
        }
        this.outline = null;
        Object obj10 = catDict.lookup("/Outlines");
        if (obj10 instanceof PDFDict) {
            this.outline = (PDFDict) obj10;
        }
        this.acroForm = null;
        Object obj11 = catDict.lookup("/AcroForm");
        if (obj11 instanceof PDFDict) {
            this.acroForm = (PDFDict) obj11;
            PDFObject pdfObj = new PDFObject();
            pdfObj.obj = catDict.lookupNF("/AcroForm");
            if (pdfObj.obj instanceof PDFRef) {
                this.acroForm.add("AcroFormRef", pdfObj);
            }
        }
    }

    int getNumPages() {
        return this.pages.size();
    }

    Page getPage(int i) {
        if (this.pages.size() >= i && this.pages.elementAt(i - 1) == null) {
            try {
                readPageInfo(this.pagesDict, null, i, 0);
            } catch (SyntaxException exc) {
                PDFError.error(-1, exc.getMessage());
            }
        }
        return this.pages.elementAt(i - 1);
    }

    String getBaseURI() {
        return this.baseURI;
    }

    String readMetadata() {
        if (!(this.metadata instanceof PDFStream)) {
            return null;
        }
        PDFStream str = this.metadata;
        PDFDict dict = str.getDict();
        Object obj = dict.lookup("/Subtype");
        if (obj != "/XML") {
            PDFError.error(-1, "Unknown Metadata type: '" + (obj instanceof String ? (String) obj : "???") + "'");
        }
        StringBuffer s = new StringBuffer();
        str.reset();
        while (true) {
            int c = str.getChar();
            if (c != -1) {
                s.append((char) c);
            } else {
                str.close();
                return s.toString();
            }
        }
    }

    Object getStructTreeRoot() {
        return this.structTreeRoot;
    }

    int findPage(PDFRef ref) {
        try {
            int pageNumber = calcPrevPages(ref) + 1;
            return pageNumber;
        } catch (SyntaxException exc) {
            PDFError.error(-1, exc.getMessage());
            return 0;
        }
    }

    int calcPrevPages(PDFRef ref) throws SyntaxException {
        int pageCount = 0;
        Object obj = this.xref.fetch(ref);
        if (!(obj instanceof PDFDict)) {
            return 0;
        }
        PDFDict dict = (PDFDict) obj;
        Object obj2 = dict.lookupNF("/Parent");
        if (obj2 instanceof PDFRef) {
            pageCount = 0 + calcPrevPages((PDFRef) obj2);
            Object obj3 = dict.lookup("/Parent");
            if (obj3 instanceof PDFDict) {
                PDFDict dict2 = (PDFDict) obj3;
                PDFArray kids = (PDFArray) dict2.lookup("/Kids");
                int numLeafNodes = ((Number) dict2.lookup("/Count")).intValue();
                int numKids = kids.getLength();
                if (numKids == numLeafNodes) {
                    for (int i = 0; i < numKids; i++) {
                        PDFRef kidRef = (PDFRef) kids.getNF(i);
                        if (kidRef.equals(ref)) {
                            return pageCount;
                        }
                        pageCount++;
                    }
                } else {
                    for (int i2 = 0; i2 < numKids; i2++) {
                        PDFRef kidRef2 = (PDFRef) kids.getNF(i2);
                        if (kidRef2.equals(ref)) {
                            return pageCount;
                        }
                        Object obj4 = kids.get(i2);
                        if (obj4 instanceof PDFDict) {
                            PDFDict kid = (PDFDict) obj4;
                            if (kid.m3is("/Page")) {
                                pageCount++;
                            } else {
                                Object obj5 = kid.lookup("/Count");
                                if (!(obj5 instanceof Number)) {
                                    throw new SyntaxException("Page count in page kids object is wrong type");
                                }
                                pageCount += ((Number) obj5).intValue();
                            }
                        }
                    }
                }
            }
        }
        return pageCount;
    }

    LinkDest findDest(String name) {
        Object obj;
        String name1;
        Object obj2 = null;
        if (this.dests != null) {
            if (name.startsWith(Account.DIR_ROOT)) {
                name1 = name;
            } else {
                name1 = (Account.DIR_ROOT + name).intern();
            }
            obj2 = this.dests.lookup(name1);
        }
        if (obj2 != null || this.nameTree == null) {
            obj = obj2;
        } else {
            Object obj3 = findDestInTree(this.nameTree, name);
            obj = obj3;
        }
        if (obj == null) {
            return null;
        }
        LinkDest linkDest = null;
        try {
            if (obj instanceof PDFArray) {
                linkDest = new LinkDest((PDFArray) obj);
            } else if (obj instanceof PDFDict) {
                Object obj4 = ((PDFDict) obj).lookup("/D");
                if (obj4 instanceof PDFArray) {
                    linkDest = new LinkDest((PDFArray) obj4);
                } else {
                    PDFError.error(-1, "Bad named destination value");
                }
            } else {
                PDFError.error(-1, "Bad named destination value");
            }
            return linkDest;
        } catch (SyntaxException exc) {
            PDFError.error(-1, exc.getMessage());
            return null;
        }
    }

    private Object findDestInTree(PDFDict tree, String name) {
        Object obj = tree.lookup("/Names");
        if (obj instanceof PDFArray) {
            PDFArray names = (PDFArray) obj;
            for (int i = 0; i < names.getLength(); i += 2) {
                Object obj2 = names.get(i);
                if (obj2 instanceof PDFString) {
                    int cmp = name.compareTo(((PDFString) obj2).getString());
                    if (cmp == 0) {
                        return names.get(i + 1);
                    }
                    if (cmp < 0) {
                        return null;
                    }
                }
            }
            return null;
        }
        Object obj3 = tree.lookup("/Kids");
        if (obj3 instanceof PDFArray) {
            PDFArray kids = (PDFArray) obj3;
            for (int i2 = 0; i2 < kids.getLength(); i2++) {
                Object obj4 = kids.get(i2);
                if (obj4 instanceof PDFDict) {
                    PDFDict kid = (PDFDict) obj4;
                    Object obj5 = kid.lookup("/Limits");
                    if (obj5 instanceof PDFArray) {
                        PDFArray limits = (PDFArray) obj5;
                        Object obj6 = limits.get(0);
                        if ((obj6 instanceof PDFString) && name.compareTo(((PDFString) obj6).getString()) >= 0) {
                            Object obj7 = limits.get(1);
                            if ((obj7 instanceof PDFString) && name.compareTo(((PDFString) obj7).getString()) <= 0) {
                                return findDestInTree(kid, name);
                            }
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        return null;
    }

    PDFDict getDests() {
        return this.dests;
    }

    PDFDict getNameTree() {
        return this.nameTree;
    }

    PDFDict getOutline() {
        return this.outline;
    }

    PDFDict getAcroForm() {
        return this.acroForm;
    }

    private void readPageInfo(PDFDict pagesDict, PageAttrs attrs, int pageNumber, int offset) throws SyntaxException {
        PageAttrs attrs1 = new PageAttrs(attrs, pagesDict);
        Object obj = pagesDict.lookup("/Kids");
        if (!(obj instanceof PDFArray)) {
            throw new SyntaxException("Kids object (page " + (offset + 1) + ") is wrong type");
        }
        PDFArray kids = (PDFArray) obj;
        int numLeafNodes = ((Number) pagesDict.lookup("/Count")).intValue();
        int numKids = kids.getLength();
        if (numKids == numLeafNodes) {
            Object obj2 = kids.get((pageNumber - offset) - 1);
            if (obj2 instanceof PDFDict) {
                PDFDict kid = (PDFDict) obj2;
                if (kid.m3is("/Page")) {
                    PageAttrs attrs2 = new PageAttrs(attrs1, kid);
                    Object kidRef = kids.getNF((pageNumber - offset) - 1);
                    this.pages.setElementAt(new Page(this.xref, pageNumber, (PDFRef) kidRef, kid, attrs2), pageNumber - 1);
                    return;
                }
                readPageInfo(kid, attrs1, pageNumber, pageNumber - 1);
                return;
            }
            return;
        }
        int pageCount = 0;
        boolean doOuterLoop = true;
        while (doOuterLoop) {
            doOuterLoop = false;
            for (int i = 0; i < kids.getLength(); i++) {
                Object obj3 = kids.get(i);
                if (obj3 instanceof PDFDict) {
                    PDFDict kid2 = (PDFDict) obj3;
                    if (kid2.m3is("/Page")) {
                        pageCount++;
                        if (pageCount == pageNumber) {
                            PageAttrs attrs3 = new PageAttrs(attrs1, kid2);
                            PDFRef kidRef2 = (PDFRef) kids.getNF(i);
                            this.pages.setElementAt(new Page(this.xref, pageNumber, kidRef2, kid2, attrs3), pageNumber - 1);
                            break;
                        }
                    } else {
                        Object obj4 = kid2.lookup("/Count");
                        if (!(obj4 instanceof Number)) {
                            throw new SyntaxException("Page count in page kids object is wrong type");
                        }
                        int numPages = ((Number) obj4).intValue();
                        if (pageCount + numPages >= pageNumber) {
                            Object obj5 = kid2.lookup("/Kids");
                            if (obj5 instanceof PDFArray) {
                                kids = (PDFArray) obj5;
                                doOuterLoop = true;
                                break;
                            }
                            throw new SyntaxException("Kids object (page " + (pageCount + 1) + ") is wrong type");
                        }
                        pageCount += numPages;
                    }
                } else {
                    PDFError.error(-1, "Kid object (page " + (pageCount + 1) + ") is wrong type");
                }
            }
        }
    }
}
