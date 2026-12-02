package com.cerience.reader.cpdf;

import com.cerience.reader.pdf.Annot;
import com.cerience.reader.pdf.Annots;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.Page;
import com.cerience.reader.pdf.RenderOutputDev;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PdfAnnotList implements Iterable<PdfWidgetAnnot> {
    private static boolean enabled = false;
    private boolean modified;
    private int pageIteratorNum;
    private CpdfRender pdfRender;
    private int userGroupNum;
    private Hashtable<Integer, Vector<PdfAnnot>> hashtable = new Hashtable<>();
    private Vector<PdfAnnot> emptyVector = new Vector<>();

    public PdfAnnotList(CpdfRender pdfRenderA) {
        this.pdfRender = pdfRenderA;
    }

    public CpdfRender getPdfRender() {
        return this.pdfRender;
    }

    public void clear() {
        this.hashtable.clear();
        BaseFont.clearFontCache();
        PdfTextAnnot.clearStickyNoteAppearances();
    }

    public static void setEnabled(boolean enabledA) {
        enabled = enabledA;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public boolean hasModifiedAnnots(int pageNum) {
        Vector<PdfAnnot> annots;
        if (!this.modified || (annots = this.hashtable.get(new Integer(pageNum))) == null) {
            return false;
        }
        int numAnnots = annots.size();
        for (int i = 0; i < numAnnots; i++) {
            PdfAnnot annot = annots.elementAt(i);
            if (annot.isDirty() || annot.isDeleted()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasModifiedAnnots() {
        if (enabled) {
            return this.modified;
        }
        return false;
    }

    public void markAnnotsModified() {
        this.modified = true;
    }

    public void markAnnotsSaved() {
        try {
            Enumeration<Integer> e = this.hashtable.keys();
            while (e.hasMoreElements()) {
                Integer pageNumber = e.nextElement();
                Vector<PdfAnnot> annots = this.hashtable.get(pageNumber);
                List<PdfAnnot> list = annots.subList(0, annots.size());
                Iterator<PdfAnnot> iter = list.iterator();
                while (iter.hasNext()) {
                    PdfAnnot annot = iter.next();
                    if (annot.isDeleted()) {
                        iter.remove();
                    } else if (annot.isDirty()) {
                        annot.setDirty(false);
                    }
                }
            }
            this.modified = false;
        } catch (Exception e2) {
        }
    }

    public void clearNewObjectNums() {
        try {
            Enumeration<Integer> e = this.hashtable.keys();
            while (e.hasMoreElements()) {
                Integer pageNumber = e.nextElement();
                Vector<PdfAnnot> annots = this.hashtable.get(pageNumber);
                int numAnnots = annots.size();
                for (int i = 0; i < numAnnots; i++) {
                    PdfAnnot annot = annots.elementAt(i);
                    if (annot.isNew()) {
                        annot.setRef(null, null);
                        annot.setAppearanceRefs(null);
                        annot.setFontRefs(null);
                    } else if (annot.isDirty()) {
                        annot.setFontRefs(null);
                    }
                }
            }
        } catch (Exception e2) {
        }
    }

    @Override // java.lang.Iterable
    public Iterator<PdfWidgetAnnot> iterator() {
        return new WidgetIterator(this.pageIteratorNum);
    }

    public PdfAnnotList pageIter(int pageNum) {
        this.pageIteratorNum = pageNum;
        return this;
    }

    public boolean hasAnnotObjs(int pageNum) {
        if (enabled) {
            return this.hashtable.containsKey(new Integer(pageNum));
        }
        return false;
    }

    public Vector<PdfAnnot> getAnnotObjs(int pageNum, boolean displayOnly) {
        if (!enabled) {
            return this.emptyVector;
        }
        Integer pageNumber = new Integer(pageNum);
        Vector<PdfAnnot> pageAnnots = this.hashtable.get(pageNumber);
        if (pageAnnots == null) {
            Page page = this.pdfRender.getPage(pageNum);
            PDFArray annotRefs = (PDFArray) page.getAnnots();
            if (annotRefs == null) {
                pageAnnots = this.emptyVector;
            } else {
                Vector<PdfAnnot> annotObjs = new Vector<>();
                int numAnnots = annotRefs.getLength();
                for (int a = 0; a < numAnnots; a++) {
                    Object obj = annotRefs.getNF(a);
                    if (obj instanceof PDFRef) {
                        PDFRef ref = (PDFRef) obj;
                        Object obj2 = annotRefs.get(a);
                        if (obj2 instanceof PDFDict) {
                            try {
                                PdfAnnot annot = PdfAnnot.createInstance((PDFDict) obj2, ref, page.getRotate(), pageNum, this);
                                annotObjs.addElement(annot);
                            } catch (Exception e) {
                            }
                        }
                    }
                }
                pageAnnots = annotObjs.size() > 0 ? annotObjs : this.emptyVector;
            }
            this.hashtable.put(pageNumber, pageAnnots);
        }
        if (displayOnly) {
            return filterDisplayAnnots(pageAnnots);
        }
        return pageAnnots;
    }

    public Vector<RenderObj> getRenderObjs(int pageNum) {
        if (!enabled) {
            return new Vector<>();
        }
        Vector<RenderObj> renderObjs = new Vector<>();
        Vector<PdfAnnot> annots = this.hashtable.get(new Integer(pageNum));
        if (annots != null) {
            int numAnnots = annots.size();
            for (int i = 0; i < numAnnots; i++) {
                PdfAnnot annot = annots.elementAt(i);
                if (annot.isDisplayable()) {
                    Vector<RenderObj> objs = annot.getRenderObjs();
                    int numObjs = objs.size();
                    for (int j = 0; j < numObjs; j++) {
                        RenderObj ro = objs.elementAt(j);
                        renderObjs.addElement(ro);
                    }
                }
            }
            return renderObjs;
        }
        return renderObjs;
    }

    public void addUserAnnotObj(PdfAnnot annot) {
        if (enabled) {
            Integer pageNumber = new Integer(annot.getPageNum());
            Vector<PdfAnnot> annots = this.hashtable.get(pageNumber);
            if (annots == null || annots == this.emptyVector) {
                annots = new Vector<>();
                this.hashtable.put(pageNumber, annots);
            }
            this.userGroupNum--;
            annot.setGroupNum(this.userGroupNum);
            annot.createRenderObjs();
            annots.addElement(annot);
            this.modified = true;
        }
    }

    public void removeAnnotObj(PdfAnnot annot) {
        if (enabled) {
            Integer pageNumber = new Integer(annot.getPageNum());
            Vector<PdfAnnot> annots = this.hashtable.get(pageNumber);
            if (annots != null) {
                annot.markDeleted();
                PDFRef popupRef = annot.getPopupRef();
                if (popupRef != null) {
                    int size = annots.size();
                    for (int i = 0; i < size; i++) {
                        PdfAnnot tempAnnot = annots.elementAt(i);
                        if (tempAnnot.getRef().equals((Object) popupRef)) {
                            tempAnnot.markDeleted();
                            break;
                        }
                    }
                }
            }
            this.modified = true;
        }
    }

    public void removePageAnnotObjs(int pageNum) {
        if (enabled) {
            this.hashtable.remove(Integer.valueOf(pageNum));
        }
    }

    public void addPageAnnotObjs(int pageNum, PdfForm pdfForm) {
        Annots xpdfAnnots;
        int groupNum;
        if (enabled) {
            try {
                Page page = this.pdfRender.getPage(pageNum);
                Integer pageNumObj = new Integer(pageNum);
                if (this.hashtable.get(pageNumObj) == null && (xpdfAnnots = page.getAnnotsList()) != null && xpdfAnnots.getNumAnnots() > 0) {
                    int numAnnots = xpdfAnnots.getNumAnnots();
                    Vector<PdfAnnot> annotObjs = new Vector<>(numAnnots);
                    for (int i = 0; i < numAnnots; i++) {
                        Annot xpdfAnnot = xpdfAnnots.getAnnot(i);
                        PdfAnnot annot = PdfAnnot.createInstance(xpdfAnnot.getDict(), xpdfAnnot.getRef(), page.getRotate(), pageNum, this);
                        annotObjs.addElement(annot);
                        if (pdfForm != null && (annot instanceof PdfWidgetAnnot)) {
                            pdfForm.registerWidget(xpdfAnnot.getRef(), (PdfWidgetAnnot) annot);
                        }
                    }
                    if (pdfForm != null) {
                        pdfForm.finishPageRegistration();
                    }
                    this.hashtable.put(pageNumObj, annotObjs);
                    RenderOutputDev outputDev = this.pdfRender.getRenderOutputDev();
                    Vector<RenderObj> renderObjs = outputDev.getAnnotRenderObjs();
                    int numObjs = renderObjs.size();
                    for (int i2 = 0; i2 < numAnnots; i2++) {
                        PdfAnnot annot2 = annotObjs.elementAt(i2);
                        if ((annot2.isMarkup() || annot2.isFormField()) && (groupNum = annot2.getGroupNum()) > 0) {
                            boolean found = false;
                            if (annot2.getType() != 1 && (!annot2.isFormField() || !annot2.isSupported())) {
                                for (int j = 0; j < numObjs; j++) {
                                    RenderObj obj = renderObjs.elementAt(j);
                                    if (obj.getGroupNum() == groupNum) {
                                        annot2.addRenderObj(obj);
                                        found = true;
                                    }
                                }
                            }
                            if (!found) {
                                annot2.createRenderObjs();
                            }
                        }
                    }
                    for (int i3 = 0; i3 < numAnnots; i3++) {
                        PdfAnnot annot3 = annotObjs.elementAt(i3);
                        if (annot3.inReplyTo() != 0) {
                            if (annot3.inReplyTo() == 1) {
                                PdfAnnot irtAnnot = getInReplyToAnnot(annot3);
                                Vector<RenderObj> ros = annot3.getRenderObjs();
                                int numObjs2 = ros.size();
                                for (int j2 = 0; j2 < numObjs2; j2++) {
                                    irtAnnot.addRenderObj(ros.elementAt(j2));
                                }
                            }
                            annot3.clearRenderObjs();
                        } else if (annot3.getType() == 18) {
                            Vector<RenderObj> ros2 = annot3.getRenderObjs();
                            int numObjs3 = ros2.size();
                            for (int j3 = 0; j3 < numObjs3; j3++) {
                                PathObj obj2 = (PathObj) ros2.elementAt(j3);
                                obj2.pathFlags = (short) (obj2.pathFlags | 8);
                            }
                        }
                    }
                }
            } catch (Exception e) {
            }
        }
    }

    public PdfAnnot getReplyAnnot(PdfAnnot annot) {
        Vector<PdfAnnot> annots = this.hashtable.get(new Integer(annot.getPageNum()));
        if (annots != null) {
            PDFRef ref = annot.getRef();
            int size = annots.size();
            for (int i = 0; i < size; i++) {
                PdfAnnot temp = annots.elementAt(i);
                PDFRef irtRef = temp.getIRTRef();
                if (irtRef != null && ref.equals((Object) irtRef)) {
                    return temp;
                }
            }
        }
        return null;
    }

    public PdfAnnot getInReplyToAnnot(PdfAnnot annot) {
        Vector<PdfAnnot> annots;
        PDFRef irtRef = annot.getIRTRef();
        if (irtRef != null && (annots = this.hashtable.get(new Integer(annot.getPageNum()))) != null) {
            int size = annots.size();
            for (int i = 0; i < size; i++) {
                PdfAnnot temp = annots.elementAt(i);
                PDFRef ref = temp.getRef();
                if (ref.equals((Object) irtRef)) {
                    return temp;
                }
            }
        }
        return null;
    }

    private Vector<PdfAnnot> filterDisplayAnnots(Vector<PdfAnnot> annots) {
        Vector<PdfAnnot> displayables = new Vector<>();
        int count = annots.size();
        for (int i = 0; i < count; i++) {
            PdfAnnot annot = annots.elementAt(i);
            if (annot.isDisplayable()) {
                displayables.addElement(annot);
            }
        }
        return displayables;
    }

    public class WidgetIterator implements Iterator<PdfWidgetAnnot> {
        private Vector<PdfAnnot> _annots;
        private int _count;
        private int _index;
        private PdfAnnot _next;

        public WidgetIterator(int pageNum) {
            this._annots = (Vector) PdfAnnotList.this.hashtable.get(Integer.valueOf(pageNum));
            if (this._annots != null) {
                this._count = this._annots.size();
                next();
            }
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this._next != null;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.util.Iterator
        public PdfWidgetAnnot next() {
            PdfWidgetAnnot result = (PdfWidgetAnnot) this._next;
            this._next = null;
            while (this._index < this._count) {
                Vector<PdfAnnot> vector = this._annots;
                int i = this._index;
                this._index = i + 1;
                PdfAnnot annot = vector.elementAt(i);
                if (annot.getType() == 21) {
                    this._next = annot;
                    break;
                }
            }
            return result;
        }

        @Override // java.util.Iterator
        public void remove() {
        }
    }
}
