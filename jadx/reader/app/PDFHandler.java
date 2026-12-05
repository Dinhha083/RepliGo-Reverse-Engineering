package com.cerience.reader.app;

import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import android.util.DisplayMetrics;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.RenderContext;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYPoint;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class PDFHandler extends Handler implements PDFObserver {
    private static final int MSG_WHAT = 1;
    private long lastUpdateTime;

    /* JADX INFO: renamed from: rs */
    private RenderState f16rs;

    /* JADX INFO: renamed from: rv */
    private RenderView f17rv;

    public PDFHandler(RenderView rv, RenderState rs) {
        this.f17rv = rv;
        this.f16rs = rs;
    }

    public void close() {
        removeMessages(1);
        this.f16rs = null;
        this.f17rv = null;
    }

    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        int status = msg.arg1;
        int progressOrError = msg.arg2;
        if ((status != 10 && status != 15 && status != 7 && status != 9 && status != 17 && status != 18) || progressOrError == this.f16rs.pageNum) {
            try {
                if (status == 1) {
                    this.f16rs.docError = true;
                    Utils.showAlertDlg(this.f17rv.getContext(), progressOrError, true);
                    this.f17rv.invalidate();
                    return;
                }
                if (status == 4) {
                    PasswordDialog passwordDlg = new PasswordDialog(this.f17rv.getContext(), this.f17rv);
                    passwordDlg.show();
                    return;
                }
                if (status == 5) {
                    this.f16rs.f22rc.reset(true);
                    Utils.showAlertDlg(this.f17rv.getContext(), C0180R.string.cer_err_loading_page, false);
                    this.f17rv.invalidate();
                    return;
                }
                if (status == 14) {
                    this.f16rs.f22rc.reset(true);
                    Utils.showAlertDlg(this.f17rv.getContext(), C0180R.string.cer_err_out_of_memory, false);
                    this.f17rv.invalidate();
                    return;
                }
                if (status != 2) {
                    if (status == 6) {
                        if (!this.f16rs.readMode && !this.f16rs.f22rc.isRendering()) {
                            long curTime = System.currentTimeMillis();
                            if (curTime - this.lastUpdateTime > 500) {
                                this.lastUpdateTime = curTime;
                                this.f16rs.f22rc.reset(false);
                                if (this.f16rs.pdfRender.getUseBitmapForProgress()) {
                                    this.f17rv.invalidate();
                                    return;
                                } else {
                                    this.f16rs.f22rc.drawPages(null, this.f16rs.scroll, null, true);
                                    return;
                                }
                            }
                            return;
                        }
                        return;
                    }
                    if (status == 7) {
                        this.lastUpdateTime = 0L;
                        if (!this.f16rs.readMode && this.f16rs.pdfRender.getUseBitmapForProgress()) {
                            this.f16rs.f22rc.reset(false);
                            this.f17rv.invalidate();
                            return;
                        }
                        return;
                    }
                    if (status == 3) {
                        RecentDocuments.RecentDocumentInfo rdi = null;
                        if (this.f16rs.fileItem != null && (rdi = RecentDocuments.find(this.f17rv.getContext(), this.f16rs.fileItem.getPath())) != null) {
                            if (rdi.pageNum > this.f16rs.getNumPages()) {
                                rdi = null;
                            } else {
                                this.f16rs.rotation = rdi.rotation;
                            }
                        }
                        if (this.f16rs.fileItem != null) {
                            this.f16rs.bookmarkInfo = Bookmarks.find(this.f17rv.getContext(), this.f16rs.fileItem.getPath(), this.f16rs.getNumPages());
                        }
                        if (this.f16rs.f22rc == null) {
                            DisplayMetrics dm = new DisplayMetrics();
                            ((Activity) this.f17rv.getContext()).getWindowManager().getDefaultDisplay().getMetrics(dm);
                            if (dm.heightPixels == 1232) {
                                dm.heightPixels = 1280;
                            }
                            this.f16rs.f22rc = new RenderContext(this, this.f16rs.pdfRender, dm.widthPixels, dm.heightPixels, this.f17rv.getScreenDPI(), this.f17rv.getScrollbarWH(), this.f16rs.rotation, this.f16rs.layout, this.f16rs.alignment, this.f17rv.getBackgroundColor(), this.f17rv.getBackgroundDrawable());
                            this.f16rs.f22rc.setScreenSize(this.f17rv.getWidth(), this.f17rv.getHeight());
                        }
                        this.f16rs.docLoaded = true;
                        int pageNum = this.f16rs.pageNum > 0 ? this.f16rs.pageNum : 1;
                        XYPoint zoomOffsetPt = null;
                        boolean scrollToTopLeft = true;
                        if (rdi != null) {
                            pageNum = rdi.pageNum;
                            if (rdi.readMode) {
                                this.f16rs.readMode = true;
                                this.f16rs.readingLevel = rdi.viewLevel;
                                this.f16rs.location.set(7, new XYPoint(rdi.xScroll, rdi.yScroll), 0);
                            } else {
                                this.f16rs.readMode = false;
                                if (rdi.viewLevel == 0) {
                                    this.f16rs.zoomLevel = 0;
                                } else if (rdi.viewLevel == 1) {
                                    this.f16rs.zoomLevel = 1;
                                } else if (rdi.viewLevel == 2) {
                                    this.f16rs.zoomLevel = 2;
                                } else {
                                    this.f16rs.zoomLevel = Math.max(rdi.viewLevel, this.f16rs.f22rc.calcFitPageZoomLevel());
                                }
                                zoomOffsetPt = new XYPoint(rdi.xScroll, rdi.yScroll);
                                scrollToTopLeft = false;
                            }
                        } else {
                            this.f16rs.zoomLevel = this.f17rv.getOrientationZoomLevel();
                        }
                        this.f17rv.gotoPage(pageNum, zoomOffsetPt, scrollToTopLeft, true);
                        return;
                    }
                    if (this.f16rs.docLoaded) {
                        if (status == 10) {
                            this.f16rs.pageBlocked = true;
                            if (this.f16rs.readMode) {
                                this.f17rv.calcView(true, this.f16rs.readingLevel, null, 0);
                                this.f16rs.f22rc.reset(true);
                                this.f16rs.f22rc.drawPages(null, this.f16rs.scroll, this.f17rv.getPageMsg(), true);
                            } else {
                                this.f17rv.scrollToLocation();
                                this.f17rv.calcLinks();
                            }
                            if (this.f17rv.ttsHelper.isActive(false)) {
                                this.f17rv.ttsHelper.next();
                                return;
                            }
                            return;
                        }
                        if (status == 15 || status == 9) {
                            if (status == 15) {
                                this.f16rs.pageFinished = true;
                            }
                            if (status == 9) {
                                this.f16rs.pageOptimized = true;
                            }
                            Vector<RenderObj> objs = this.f16rs.pdfRender.getObjs(this.f16rs.pageNum);
                            int numObjs = objs == null ? 0 : objs.size();
                            boolean fullRedraw = this.f16rs.pdfRender.isPageBlank(this.f16rs.pageNum) || this.f16rs.pdfRender.getDrawWithBitmap(this.f16rs.pageNum) || this.f16rs.pageOptimized;
                            if (fullRedraw || numObjs > this.f16rs.f22rc.getLastNumObjs()) {
                                this.f16rs.f22rc.reset(fullRedraw);
                                this.f16rs.f22rc.drawPages(null, this.f16rs.scroll, this.f17rv.getPageMsg(), true);
                            }
                            if (status == 15) {
                                DisplayMetrics dm2 = new DisplayMetrics();
                                ((Activity) this.f17rv.getContext()).getWindowManager().getDefaultDisplay().getMetrics(dm2);
                                this.f16rs.pdfRender.setPdfPageZoom(this.f16rs.pageNum, this.f16rs.f22rc.hUserDPI, this.f16rs.f22rc.vUserDPI, this.f16rs.f22rc.hDevDPI, this.f16rs.f22rc.vDevDPI, dm2.widthPixels, dm2.heightPixels, this.f16rs.readMode);
                            }
                            if (!this.f16rs.pageBlocked) {
                                this.f16rs.pdfRender.blockPdfPage(this.f16rs.pageNum, this.f16rs.readMode);
                                return;
                            }
                            return;
                        }
                        if (status == 16) {
                            if (!this.f16rs.readMode && this.f16rs.f22rc.isPageVisible(progressOrError)) {
                                this.f16rs.f22rc.reset(true);
                                this.f17rv.postInvalidate();
                            }
                            this.f17rv.updateSiblingViews(true);
                            return;
                        }
                        if (status == 12) {
                            this.f17rv.invalidate();
                            return;
                        }
                        if (status == 17) {
                            this.f16rs.pageLinkified = true;
                            this.f17rv.calcLinks();
                        } else if (status == 18) {
                            this.f17rv.invalidate();
                        } else if (status == 19) {
                            this.f17rv.updateSiblingViews(true);
                        }
                    }
                }
            } catch (OutOfMemoryError e) {
                this.f16rs.docError = true;
                Utils.showAlertDlg(this.f17rv.getContext(), C0180R.string.cer_err_out_of_memory, false);
                this.f17rv.invalidate();
            }
        }
    }

    @Override // com.cerience.reader.render.PDFObserver
    public boolean pdfCancelled() {
        if (this.f16rs != null) {
            return this.f16rs.docCancelled;
        }
        return false;
    }

    @Override // com.cerience.reader.render.PDFObserver
    public void pdfUpdate(int status, int progressOrError) {
        if (this.f17rv != null) {
            Message msg = new Message();
            msg.what = 1;
            msg.arg1 = status;
            msg.arg2 = progressOrError;
            sendMessage(msg);
        }
    }
}
