package com.cerience.reader.pdf;

import com.cerience.reader.render.RenderObj;

/* JADX INFO: loaded from: classes.dex */
class PDFRectangle {

    /* JADX INFO: renamed from: x1 */
    int f149x1;

    /* JADX INFO: renamed from: x2 */
    int f150x2;

    /* JADX INFO: renamed from: y1 */
    int f151y1;

    /* JADX INFO: renamed from: y2 */
    int f152y2;

    PDFRectangle() {
        this.f152y2 = 0;
        this.f150x2 = 0;
        this.f151y1 = 0;
        this.f149x1 = 0;
    }

    PDFRectangle(int x1A, int y1A, int x2A, int y2A) {
        this.f149x1 = x1A;
        this.f151y1 = y1A;
        this.f150x2 = x2A;
        this.f152y2 = y2A;
    }

    boolean isValid() {
        return (this.f149x1 == 0 && this.f151y1 == 0 && this.f150x2 == 0 && this.f152y2 == 0) ? false : true;
    }

    void clipTo(PDFRectangle rect) {
        if (this.f149x1 < rect.f149x1) {
            this.f149x1 = rect.f149x1;
        } else if (this.f149x1 > rect.f150x2) {
            this.f149x1 = rect.f150x2;
        }
        if (this.f150x2 < rect.f149x1) {
            this.f150x2 = rect.f149x1;
        } else if (this.f150x2 > rect.f150x2) {
            this.f150x2 = rect.f150x2;
        }
        if (this.f151y1 < rect.f151y1) {
            this.f151y1 = rect.f151y1;
        } else if (this.f151y1 > rect.f152y2) {
            this.f151y1 = rect.f152y2;
        }
        if (this.f152y2 < rect.f151y1) {
            this.f152y2 = rect.f151y1;
        } else if (this.f152y2 > rect.f152y2) {
            this.f152y2 = rect.f152y2;
        }
    }

    public boolean equals(Object obj) {
        PDFRectangle rect = (PDFRectangle) obj;
        return rect != null && this.f149x1 == rect.f149x1 && this.f151y1 == rect.f151y1 && this.f150x2 == rect.f150x2 && this.f152y2 == rect.f152y2;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append('[');
        if (this.f149x1 % 100 == 0 && this.f151y1 % 100 == 0 && this.f150x2 % 100 == 0 && this.f152y2 % 100 == 0) {
            sb.append(this.f149x1 / 100);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f151y1 / 100);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f150x2 / 100);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f152y2 / 100);
        } else {
            sb.append(this.f149x1 / 100.0f);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f151y1 / 100.0f);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f150x2 / 100.0f);
            sb.append(RenderObj.RO_LINECAPSQUARE);
            sb.append(this.f152y2 / 100.0f);
        }
        sb.append(']');
        return sb.toString();
    }
}
