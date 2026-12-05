package com.cerience.reader.pdf;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class Annots {
    private Vector<Annot> annots = new Vector<>();

    Annots(XRef xref, Catalog catalog, Object annotsObj) {
        PDFRef ref;
        PDFDict acroForm = catalog.getAcroForm() instanceof PDFDict ? catalog.getAcroForm() : null;
        if (annotsObj instanceof PDFArray) {
            for (int i = 0; i < ((PDFArray) annotsObj).getLength(); i++) {
                Object obj1 = ((PDFArray) annotsObj).getNF(i);
                if (obj1 instanceof PDFRef) {
                    ref = (PDFRef) obj1;
                    obj1 = ((PDFArray) annotsObj).get(i);
                } else {
                    ref = new PDFRef(-1, -1);
                }
                if (obj1 instanceof PDFDict) {
                    try {
                        Annot annot = new Annot(xref, acroForm, (PDFDict) obj1, ref);
                        this.annots.add(annot);
                    } catch (SyntaxException exc) {
                        PDFError.error(-1, exc.getMessage());
                    }
                }
            }
        }
    }

    public int getNumAnnots() {
        return this.annots.size();
    }

    public Annot getAnnot(int i) {
        return this.annots.elementAt(i);
    }

    void generateAppearances(PDFDict acroForm) {
        PDFRef ref;
        Object obj1 = acroForm.lookup("/Fields");
        if (obj1 instanceof PDFArray) {
            for (int i = 0; i < ((PDFArray) obj1).getLength(); i++) {
                Object obj2 = ((PDFArray) obj1).getNF(i);
                if (obj2 instanceof PDFRef) {
                    ref = (PDFRef) obj2;
                    obj2 = ((PDFArray) obj1).get(i);
                } else {
                    ref = new PDFRef(-1, -1);
                }
                if (obj2 instanceof PDFDict) {
                    scanFieldAppearances((PDFDict) obj2, ref, null, acroForm);
                }
            }
        }
    }

    void scanFieldAppearances(PDFDict node, PDFRef ref, PDFDict parent, PDFDict acroForm) {
        PDFRef ref2;
        Object obj1 = node.lookup("/Kids");
        if (obj1 instanceof PDFArray) {
            for (int i = 0; i < ((PDFArray) obj1).getLength(); i++) {
                Object obj2 = ((PDFArray) obj1).getNF(i);
                if (obj2 instanceof PDFRef) {
                    ref2 = (PDFRef) obj2;
                    obj2 = ((PDFArray) obj1).get(i);
                } else {
                    ref2 = new PDFRef(-1, -1);
                }
                if (obj2 instanceof PDFDict) {
                    scanFieldAppearances((PDFDict) obj2, ref2, node, acroForm);
                }
            }
            return;
        }
        Annot annot = findAnnot(ref);
        if (annot != null) {
            Object obj3 = node.lookupNF("/Parent");
            if (parent == null || obj3 != null) {
                annot.generateFieldAppearance(node, node, acroForm);
            } else {
                annot.generateFieldAppearance(parent, node, acroForm);
            }
        }
    }

    Annot findAnnot(PDFRef ref) {
        for (int i = 0; i < this.annots.size(); i++) {
            Annot annot = this.annots.get(i);
            if (annot.match(ref)) {
                return annot;
            }
        }
        return null;
    }
}
