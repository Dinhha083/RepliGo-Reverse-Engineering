package com.cerience.reader.app;

import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.LinkDest;
import com.cerience.reader.pdf.LinkGoTo;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.render.XYPoint;

/* JADX INFO: loaded from: classes.dex */
class LinkTarget {
    private LinkDest dest;
    private int pageNum = -1;
    private CpdfRender pdfRender;
    private XYPoint scroll;

    LinkTarget(LinkGoTo gotoLink, CpdfRender pdfRender) {
        String namedDest;
        this.pdfRender = pdfRender;
        this.dest = gotoLink.getDest();
        if (this.dest == null && (namedDest = gotoLink.getNamedDest()) != null) {
            this.dest = pdfRender.findDest(namedDest);
        }
    }

    boolean isValid() {
        return this.dest != null;
    }

    int getPageNum() {
        if (this.pageNum == -1) {
            if (this.dest == null) {
                this.pageNum = 1;
            } else if (this.dest.isPageRef()) {
                PDFRef ref = this.dest.getPageRef();
                this.pageNum = this.pdfRender.findPage(ref);
            } else {
                this.pageNum = this.dest.getPageNum();
            }
        }
        return this.pageNum;
    }

    XYPoint getScrollPoint() {
        int left;
        int top = 0;
        if (this.dest == null) {
            left = 0;
            try {
                top = this.pdfRender.getPageHeight(getPageNum());
            } catch (Exception e) {
            }
        } else {
            left = (int) (this.dest.getLeft() * 100.0f);
            top = (int) (this.dest.getTop() * 100.0f);
            if (top == 0 && !this.dest.getChangeTop()) {
                try {
                    top = this.pdfRender.getPageHeight(getPageNum());
                } catch (Exception e2) {
                }
            }
        }
        return new XYPoint(left, top);
    }

    int getXScroll() {
        if (this.scroll == null) {
            this.scroll = getScrollPoint();
        }
        return this.scroll.f164x;
    }

    int getYScroll() {
        if (this.scroll == null) {
            this.scroll = getScrollPoint();
        }
        return this.scroll.f165y;
    }
}
