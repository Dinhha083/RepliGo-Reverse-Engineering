package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.Drawable;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.app.Utils;
import com.cerience.reader.blocker.CharObj;
import com.cerience.reader.blocker.ImageColl;
import com.cerience.reader.blocker.PathColl;
import com.cerience.reader.blocker.ReflowBlockObj;
import com.cerience.reader.blocker.ReflowTextLineObj;
import com.cerience.reader.blocker.TextLineObj;
import com.cerience.reader.blocker.WordObj;
import com.cerience.reader.pdf.CpdfRender;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class RenderContext implements Runnable {
    public static final int ALIGN_HCENTER = 2;
    public static final int ALIGN_LEFT = 1;
    public static final int ALIGN_RIGHT = 4;
    private static final int IMAGESCROLLAMOUNT = 20;
    public static final int LAYOUT_CONTINUOUS = 1;
    public static final int LAYOUT_HORIZONTAL = 65536;
    public static final int LAYOUT_SINGLEPAGE = 2;
    public static final int LAYOUT_VERTICAL = 131072;
    private static final int MARGIN = 5;
    public static final int MINPAGEPAD = 5;
    private static final int STATE_PAUSED = 0;
    private static final int STATE_RUNNING = 1;
    private static final int STATE_STOPPED = 2;
    public static final int ZOOMSCALE = 100;
    private int alignment;
    private Drawable backDrawable;

    /* JADX INFO: renamed from: bm */
    public Bitmap f161bm;

    /* JADX INFO: renamed from: c */
    private Canvas f162c;
    private boolean cancelled;
    private int curPageNum;
    private int curPageReflowSize;
    private int defPageHeight;
    private int defPageWidth;
    private int displayHeight;
    private int displayWidth;
    public int hDevDPI;
    private int lastDevDPI;
    private int lastNumObjs;
    private int lastPageNum;
    private int layout;
    public Vector<LineLocation> lineLocs;
    private int maxPageHeight;
    private int maxPageWidth;
    private int minPageHeight;
    private int minPageWidth;
    private int numPages;

    /* JADX INFO: renamed from: p */
    private Paint f163p;
    private int pagePadX;
    private int pagePadY;
    private PDFObserver pdfObserver;
    private CpdfRender pdfRender;
    public boolean readMode;
    private int rotation;
    private int screenHeight;
    private int screenRes;
    private int screenWidth;
    private int scrollBarWH;
    private int state;
    private Thread thread;
    private XYRect[] userRects;
    public int vDevDPI;
    private XYPoint scroll = new XYPoint();
    private XYPoint scrollRange = new XYPoint();
    private int margin = 5;
    private int orientation = 0;
    private XYRect validRect = new XYRect();
    private Vector<XYRect> clipAreas = new Vector<>();
    private int backColor = -7829368;
    public int vUserDPI = 300;
    public int hUserDPI = 300;

    public RenderContext(PDFObserver pdfObserverA, CpdfRender pdfRenderA, int displayWidthA, int displayHeightA, int screenResA, int scrollBarWHA, int rotationA, int layoutA, int alignmentA, int backColorA, Drawable backDrawableA) {
        this.alignment = 2;
        this.pdfObserver = pdfObserverA;
        this.pdfRender = pdfRenderA;
        this.displayWidth = displayWidthA;
        this.displayHeight = displayHeightA;
        this.screenRes = screenResA;
        this.scrollBarWH = scrollBarWHA;
        this.rotation = rotationA;
        this.layout = layoutA;
        this.alignment = alignmentA;
        reset(true);
        int maxWH = Math.max(this.displayWidth, this.displayHeight);
        this.f161bm = Bitmap.createBitmap(maxWH, maxWH, Bitmap.Config.RGB_565);
        this.f162c = new Canvas(this.f161bm);
        this.f163p = new Paint();
        this.f163p.setAntiAlias(true);
        this.f163p.setFilterBitmap(true);
        this.numPages = this.pdfRender.getCachedNumPages();
        initUserRects();
        calcPagePadding();
        if (backColorA != 0) {
            setBackColor(backColorA);
        }
        if (backDrawableA != null) {
            setBackDrawable(backDrawableA);
        }
        start();
    }

    private int calcDefaultDPI() {
        return calcDPI(calcDefaultZoomLevel());
    }

    public int calcDefaultZoomLevel() {
        int zoomLevel = calcFitPageZoomLevel();
        if (this.screenWidth <= this.screenHeight || this.maxPageWidth <= this.maxPageHeight) {
            int zoomLevel2 = calcFitWidthZoomLevel();
            return zoomLevel2;
        }
        return zoomLevel;
    }

    private int calcDPI(int zoomLevel) {
        if (zoomLevel == 0) {
            zoomLevel = calcFitPageZoomLevel();
        } else if (zoomLevel == 1) {
            zoomLevel = calcFitWidthZoomLevel();
        } else if (zoomLevel == 2) {
            zoomLevel = calcFitHeightZoomLevel();
        } else if (zoomLevel == 3) {
            zoomLevel = calcFitPortraitZoomLevel();
        }
        int dpi = (this.screenRes * zoomLevel) / 10000;
        return dpi;
    }

    public int calcFitHeightZoomLevel() {
        int usableHeight = (this.screenHeight - 10) - this.scrollBarWH;
        int dpi = ((this.vUserDPI * usableHeight) * 100) / this.maxPageHeight;
        if ((this.maxPageWidth * dpi) / (this.vUserDPI * 100) > this.screenWidth) {
            dpi = (((usableHeight - this.scrollBarWH) * this.vUserDPI) * 100) / this.maxPageHeight;
        }
        return (dpi * 100) / this.screenRes;
    }

    public int calcFitPageZoomLevel() {
        int dpi = Math.min(((((this.screenWidth - 10) - this.scrollBarWH) * this.hUserDPI) * 100) / this.maxPageWidth, ((((this.screenHeight - 10) - this.scrollBarWH) * this.vUserDPI) * 100) / this.maxPageHeight);
        return (dpi * 100) / this.screenRes;
    }

    public int calcFitPageZoomLevel(int pageNum) {
        XYRect userRect = getUserRect(pageNum, true);
        int dpi = Math.min(((((this.screenWidth - 10) - this.scrollBarWH) * this.hUserDPI) * 100) / userRect.width, ((((this.screenHeight - 10) - this.scrollBarWH) * this.vUserDPI) * 100) / userRect.height);
        return (dpi * 100) / this.screenRes;
    }

    public int calcFitPortraitZoomLevel() {
        int width = Math.min(this.displayWidth, this.displayHeight);
        int height = Math.max(this.displayWidth, this.displayHeight);
        int dpi = Math.min(((((width - 10) - this.scrollBarWH) * this.hUserDPI) * 100) / this.maxPageWidth, ((((height - 10) - this.scrollBarWH) * this.vUserDPI) * 100) / this.maxPageHeight);
        return (dpi * 100) / this.screenRes;
    }

    public int calcFitWidthZoomLevel() {
        int usableWidth = (this.screenWidth - 10) - this.scrollBarWH;
        int dpi = ((this.hUserDPI * usableWidth) * 100) / this.maxPageWidth;
        if ((this.maxPageHeight * dpi) / (this.hUserDPI * 100) > this.screenHeight) {
            dpi = (((usableWidth - this.scrollBarWH) * this.hUserDPI) * 100) / this.maxPageWidth;
        }
        return (dpi * 100) / this.screenRes;
    }

    public int calcFitZoomLevel(int width, int height) {
        int usableWidth = (this.screenWidth - 10) - this.scrollBarWH;
        int dpiWidth = ((this.hUserDPI * usableWidth) * 100) / width;
        if ((height * dpiWidth) / (this.hUserDPI * 100) > this.screenHeight) {
            dpiWidth = (((usableWidth - this.scrollBarWH) * this.hUserDPI) * 100) / width;
        }
        int usableHeight = (this.screenHeight - 10) - this.scrollBarWH;
        int dpiHeight = ((this.vUserDPI * usableHeight) * 100) / height;
        if ((width * dpiHeight) / (this.vUserDPI * 100) > this.screenWidth) {
            dpiHeight = (((usableHeight - this.scrollBarWH) * this.vUserDPI) * 100) / height;
        }
        return Math.min((dpiWidth * 100) / this.screenRes, (dpiHeight * 100) / this.screenRes);
    }

    public void calcPage(int zoomLevel, int pageNum) {
        this.readMode = false;
        this.curPageNum = pageNum;
        int iCalcDPI = calcDPI(zoomLevel);
        this.vDevDPI = iCalcDPI;
        this.hDevDPI = iCalcDPI;
        calcPagePadding();
        invalidateScrollRange();
    }

    private void calcPagePadding() {
        if (this.readMode) {
            this.pagePadX = 0;
            if (isSinglePageLayout()) {
                this.pagePadY = 0;
            } else {
                this.pagePadY = 5;
            }
        } else if (isSinglePageLayout()) {
            int devDPI = calcDPI(0);
            if (isHorizontalLayout()) {
                int minDevRectWidth = (this.minPageWidth * devDPI) / this.hUserDPI;
                this.pagePadX = ((this.screenWidth - minDevRectWidth) / 2) + 4;
                this.pagePadX = Math.max(this.pagePadX, 40);
                this.pagePadY = 5;
            } else {
                int minDevRectHeight = (this.minPageHeight * devDPI) / this.vUserDPI;
                this.pagePadY = ((this.screenHeight - minDevRectHeight) / 2) + 4;
                this.pagePadY = Math.max(this.pagePadY, 40);
                this.pagePadX = 5;
            }
        } else {
            this.pagePadY = 5;
            this.pagePadX = 5;
        }
        if (this.backColor == 0 && this.backDrawable == null) {
            this.pagePadY = 0;
        }
    }

    public void calcReflow(int readingLevel, int pageNum, int width, int height, boolean pageBlocked) {
        this.readMode = true;
        this.curPageNum = pageNum;
        int i = (this.screenRes * readingLevel) / 10000;
        this.vDevDPI = i;
        this.hDevDPI = i;
        calcPagePadding();
        if (!pageBlocked) {
            this.curPageReflowSize = 0;
            this.lineLocs = null;
        } else {
            this.curPageReflowSize = this.pdfRender.makeReflowBlocks(width, height, this.margin, this.hDevDPI, this.hUserDPI, this.screenRes, this.layout, pageNum);
            this.pdfRender.makeReflowAnnotationBlocks(pageNum, this.hDevDPI, this.hUserDPI);
        }
        boolean continuousLayout = isContinuousLayout();
        boolean verticalLayout = isVerticalLayout();
        if (this.curPageReflowSize > 0) {
            Vector<ReflowBlockObj> reflowBlocks = this.pdfRender.getReflowBlocks(pageNum);
            this.lineLocs = new Vector<>(100, 50);
            int blockNumber = 0;
            Enumeration<ReflowBlockObj> en1 = reflowBlocks.elements();
            while (en1.hasMoreElements()) {
                ReflowBlockObj reflowBlock = en1.nextElement();
                if (reflowBlock.type == 1) {
                    int textLineNumber = 0;
                    Enumeration<Object> en2 = reflowBlock.objs.elements();
                    while (en2.hasMoreElements()) {
                        Object obj = en2.nextElement();
                        if (obj instanceof ReflowTextLineObj) {
                            ReflowTextLineObj reflowTextLine = (ReflowTextLineObj) obj;
                            LineLocation lineLoc = new LineLocation(reflowTextLine.xBegin, reflowTextLine.yBegin, reflowTextLine.xEnd, reflowTextLine.yEnd, 0, blockNumber, textLineNumber);
                            this.lineLocs.addElement(lineLoc);
                            textLineNumber++;
                        }
                    }
                } else if (reflowBlock.type == 2 || reflowBlock.type == 3) {
                    if (continuousLayout && verticalLayout) {
                        int spaces = (((reflowBlock.yEnd - reflowBlock.yBegin) + 20) - 1) / 20;
                        int yLoc = reflowBlock.yBegin;
                        for (int lineNumber = 0; lineNumber < spaces; lineNumber++) {
                            LineLocation lineLoc2 = new LineLocation(reflowBlock.xBegin, yLoc, reflowBlock.xEnd, yLoc + 20, 1, blockNumber, lineNumber);
                            this.lineLocs.addElement(lineLoc2);
                            yLoc += 20;
                        }
                    } else {
                        LineLocation lineLoc3 = new LineLocation(reflowBlock.xBegin, reflowBlock.yBegin, reflowBlock.xEnd, reflowBlock.yEnd, 1, blockNumber, 0);
                        this.lineLocs.addElement(lineLoc3);
                    }
                }
                blockNumber++;
            }
        }
        if (continuousLayout) {
            if (verticalLayout) {
                this.curPageReflowSize = Math.max(this.curPageReflowSize, height - (this.pagePadY * 2));
            } else {
                int numScreens = Math.max(1, ((this.curPageReflowSize + width) - 1) / width);
                this.curPageReflowSize = numScreens * width;
            }
        } else {
            XYPoint firstPos = getFirstReflowPos();
            XYPoint lastPos = getLastReflowPos();
            if (verticalLayout) {
                this.curPageReflowSize = (lastPos.f165y - firstPos.f165y) + height;
            } else {
                this.curPageReflowSize = (lastPos.f164x - firstPos.f164x) + width;
            }
        }
        invalidateScrollRange();
    }

    private boolean copyArea(XYRect region, int dx, int dy) {
        Rect src = region.getRect();
        Rect dst = new Rect(src);
        dst.offset(dx, dy);
        if (dy < 0 || (dy == 0 && dx < 0)) {
            this.f162c.drawBitmap(this.f161bm, src, dst, (Paint) null);
            return true;
        }
        if (dy == 0 && dx >= 0) {
            src.left = src.right;
            dst.left = dst.right;
            do {
                int w = Math.min(dx, src.left - region.f166x);
                src.left -= w;
                dst.left -= w;
                this.f162c.drawBitmap(this.f161bm, src, dst, (Paint) null);
                src.right = src.left;
                dst.right = dst.left;
            } while (src.left > region.f166x);
            return true;
        }
        src.top = src.bottom;
        dst.top = dst.bottom;
        do {
            int h = Math.min(dy, src.top - region.f167y);
            src.top -= h;
            dst.top -= h;
            this.f162c.drawBitmap(this.f161bm, src, dst, (Paint) null);
            src.bottom = src.top;
            dst.bottom = dst.top;
        } while (src.top > region.f167y);
        return true;
    }

    private void drawBackground(Canvas canvas, int startPageNum, int endPageNum) {
        if (isPagePadded()) {
            Path backPath = new Path();
            for (int pageNum = startPageNum; pageNum <= endPageNum; pageNum++) {
                RectF devRectF = getDevRect(pageNum).getRectF();
                devRectF.right += 1.0f;
                devRectF.bottom += 1.0f;
                backPath.addRect(devRectF, Path.Direction.CW);
            }
            canvas.save();
            backPath.offset(-this.scroll.f164x, -this.scroll.f165y);
            canvas.clipPath(backPath, Region.Op.DIFFERENCE);
            if (this.backDrawable != null) {
                this.backDrawable.draw(canvas);
            } else {
                canvas.drawColor(this.backColor);
            }
            canvas.restore();
        }
    }

    private void drawBorder(Canvas canvas, XYRect devRect, boolean active) {
        if (isPagePadded()) {
            Paint p1 = new Paint();
            canvas.save();
            canvas.translate(-this.scroll.f164x, -this.scroll.f165y);
            p1.setColor(-16777216);
            int right = devRect.f166x + devRect.width;
            int bottom = devRect.f167y + devRect.height;
            canvas.drawLine(devRect.f166x, devRect.f167y, right, devRect.f167y, p1);
            canvas.drawLine(right, devRect.f167y, right, bottom + 1, p1);
            canvas.drawLine(devRect.f166x, bottom, right, bottom, p1);
            canvas.drawLine(devRect.f166x, devRect.f167y, devRect.f166x, bottom + 1, p1);
            canvas.restore();
        }
    }

    public void drawPageAnnotations(Canvas canvas) {
        if (!this.readMode) {
            Paint p = new Paint();
            RenderComps renderComps = new RenderComps(canvas, p, null);
            XYRect dummyRect = new XYRect(0, 0, Math.max((this.maxPageWidth * this.hDevDPI) / this.hUserDPI, 10000), Math.max((this.maxPageHeight * this.hDevDPI) / this.hUserDPI, 10000));
            int startPageNum = getFirstVisiblePage(null);
            int endPageNum = getLastVisiblePage(startPageNum, null);
            for (int pageNum = startPageNum; pageNum <= endPageNum; pageNum++) {
                Vector<RenderObj> annotObjs = this.pdfRender.getAnnotList().getRenderObjs(pageNum);
                int numObjs = annotObjs.size();
                if (numObjs > 0) {
                    XYRect devRect = getDevRect(pageNum);
                    canvas.save();
                    if (this.rotation == 0) {
                        int dx = devRect.f166x - this.scroll.f164x;
                        int dy = devRect.f167y - this.scroll.f165y;
                        canvas.translate(dx, dy);
                    } else if (this.rotation == 90) {
                        canvas.translate((devRect.f166x + devRect.width) - this.scroll.f164x, devRect.f167y - this.scroll.f165y);
                        canvas.rotate(90.0f);
                    } else if (this.rotation == 180) {
                        canvas.translate((devRect.f166x + devRect.width) - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                        canvas.rotate(180.0f);
                    } else if (this.rotation == 270) {
                        canvas.translate(devRect.f166x - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                        canvas.rotate(270.0f);
                    }
                    renderComps.setParms(this.hDevDPI, this.hUserDPI, 0, 0, dummyRect, new ColorMode());
                    for (int i = 0; i < numObjs; i++) {
                        RenderObj ro = annotObjs.elementAt(i);
                        ro.render(renderComps);
                    }
                    canvas.restore();
                }
            }
        }
    }

    public void drawPages(Canvas canvas, XYPoint scrollA, String pageMsg, boolean drawObjects) {
        if (this.curPageNum != 0) {
            pause();
            synchronized (this.clipAreas) {
                int dx = this.scroll.f164x - scrollA.f164x;
                int dy = this.scroll.f165y - scrollA.f165y;
                scroll(dx, dy);
                this.scroll.f164x = scrollA.f164x;
                this.scroll.f165y = scrollA.f165y;
                int diffX = 0;
                int diffY = 0;
                int mostVisiblePage = getMostVisiblePage(null);
                XYRect devRectPre = getDevRect(mostVisiblePage);
                int startPageNum = Math.max(1, mostVisiblePage - 2);
                int endPageNum = Math.min(this.numPages, mostVisiblePage + 2);
                for (int pageNum = startPageNum; pageNum <= endPageNum; pageNum++) {
                    getDevRect(pageNum, true);
                }
                XYRect devRectPost = getDevRect(mostVisiblePage);
                if (isVerticalLayout()) {
                    diffY = devRectPost.f167y - devRectPre.f167y;
                    if (devRectPre.height != devRectPost.height && devRectPre.height < this.screenHeight) {
                        diffY -= (devRectPre.height - devRectPost.height) / 2;
                    }
                } else {
                    diffX = devRectPost.f166x - devRectPre.f166x;
                    if (devRectPre.width != devRectPost.width && devRectPre.width < this.screenWidth) {
                        diffX -= (devRectPre.width - devRectPost.width) / 2;
                    }
                }
                if (diffX != 0 || diffY != 0) {
                    this.scroll.f164x += diffX;
                    this.scroll.f165y += diffY;
                    scrollA.f164x += diffX;
                    scrollA.f165y += diffY;
                    reset(true);
                }
                if (this.clipAreas.size() > 0 && (dx != 0 || dy != 0 || this.hDevDPI != this.lastDevDPI || this.curPageNum != this.lastPageNum || this.lastNumObjs == 0 || diffX != 0 || diffY != 0)) {
                    this.lastNumObjs = 0;
                    int startPageNum2 = getFirstVisiblePage(null);
                    int endPageNum2 = getLastVisiblePage(startPageNum2, null);
                    drawBackground(this.f162c, startPageNum2, endPageNum2);
                    int pageNum2 = startPageNum2;
                    while (pageNum2 <= endPageNum2) {
                        boolean active = pageNum2 == this.curPageNum;
                        XYRect devRect = getDevRect(pageNum2);
                        drawPaper(this.f162c, devRect, pageNum2, pageMsg);
                        drawBorder(this.f162c, devRect, active);
                        pageNum2++;
                    }
                }
            }
            this.lastDevDPI = this.hDevDPI;
            this.lastPageNum = this.curPageNum;
            if (this.readMode && isSinglePageLayout() && this.clipAreas.size() > 0) {
                render();
            }
            if (canvas != null) {
                canvas.drawBitmap(this.f161bm, 0.0f, 0.0f, (Paint) null);
            }
            if (this.clipAreas.size() > 0) {
                if (drawObjects) {
                    synchronized (this) {
                        this.state = 1;
                        notify();
                    }
                } else {
                    this.clipAreas.removeAllElements();
                    this.validRect.set(0, 0, this.screenWidth, this.screenHeight);
                }
            }
        }
    }

    public void drawPaper(Canvas canvas, XYRect devRect, int pageNum, String pageMsg) {
        Paint p1 = new Paint();
        p1.setStyle(Paint.Style.FILL);
        Rect pageRect = devRect.getRect();
        Bitmap bitmap = this.readMode ? null : this.pdfRender.getPageBitmap(pageNum);
        boolean pageBlank = this.pdfRender.isPageBlank(pageNum);
        boolean pageError = this.pdfRender.isPageError(pageNum);
        boolean pageNoRead = this.readMode && this.pdfRender.getDrawWithBitmap(pageNum);
        Enumeration<XYRect> en = this.clipAreas.elements();
        while (en.hasMoreElements()) {
            canvas.save();
            Rect clipRect = en.nextElement().getRect();
            canvas.clipRect(clipRect);
            if (bitmap != null && !pageBlank && !pageError) {
                RectF dstRect = null;
                if (this.rotation == 0) {
                    dstRect = new RectF(0.0f, 0.0f, devRect.width, devRect.height);
                    int dx = devRect.f166x - this.scroll.f164x;
                    int dy = devRect.f167y - this.scroll.f165y;
                    canvas.translate(dx, dy);
                } else if (this.rotation == 90) {
                    dstRect = new RectF(0.0f, 0.0f, devRect.height, devRect.width);
                    canvas.translate((devRect.f166x + devRect.width) - this.scroll.f164x, devRect.f167y - this.scroll.f165y);
                    canvas.rotate(90.0f);
                } else if (this.rotation == 180) {
                    dstRect = new RectF(0.0f, 0.0f, devRect.width, devRect.height);
                    canvas.translate((devRect.f166x + devRect.width) - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                    canvas.rotate(180.0f);
                } else if (this.rotation == 270) {
                    dstRect = new RectF(0.0f, 0.0f, devRect.height, devRect.width);
                    canvas.translate(devRect.f166x - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                    canvas.rotate(270.0f);
                }
                RectF srcRect = new RectF(0.0f, 0.0f, bitmap.getWidth(), bitmap.getHeight());
                Matrix matrix = new Matrix();
                matrix.setRectToRect(srcRect, dstRect, Matrix.ScaleToFit.FILL);
                synchronized (bitmap) {
                    if (!bitmap.isRecycled()) {
                        canvas.drawBitmap(bitmap, matrix, null);
                    }
                }
            } else {
                p1.setColor(this.pdfRender.getColorMode().backColor);
                canvas.translate(-this.scroll.f164x, -this.scroll.f165y);
                canvas.drawRect(pageRect, p1);
                if (pageMsg != null && (pageBlank || pageError || pageNoRead)) {
                    Utils.drawMsg(canvas, pageRect, pageMsg);
                }
            }
            canvas.restore();
        }
    }

    private void drawReflowAnnotations(XYRect clipRect, XYRect devRect) {
        Vector<ReflowBlockObj> reflowBlocks = this.pdfRender.getReflowAnnotationBlocks(this.curPageNum);
        if (reflowBlocks.size() > 0) {
            RenderComps renderComps = new RenderComps(this.f162c, this.f163p, this.f161bm);
            int numBlocks = reflowBlocks.size();
            for (int i = 0; i < numBlocks; i++) {
                ReflowBlockObj reflowBlock = reflowBlocks.elementAt(i);
                renderComps.setParms(reflowBlock.scaleNumerator, reflowBlock.scaleDenominator, reflowBlock.translateX, reflowBlock.translateY, clipRect, new ColorMode());
                Enumeration<Object> en2 = reflowBlock.objs.elements();
                while (en2.hasMoreElements()) {
                    Object obj = en2.nextElement();
                    if (obj instanceof ReflowTextLineObj) {
                        ReflowTextLineObj reflowTextLine = (ReflowTextLineObj) obj;
                        Enumeration<TextObj> textObjects = reflowTextLine.textObjs.elements();
                        while (textObjects.hasMoreElements()) {
                            textObjects.nextElement().render(renderComps);
                        }
                    } else if (obj instanceof TextLineObj) {
                        TextLineObj textLine = (TextLineObj) obj;
                        TextObj curTextObj = null;
                        for (WordObj word = textLine.firstWord; word != null; word = word.nextWord) {
                            for (CharObj charObj = word.firstChar; charObj != null; charObj = charObj.nextChar) {
                                if (charObj.textObj != curTextObj) {
                                    charObj.textObj.render(renderComps);
                                    curTextObj = charObj.textObj;
                                }
                            }
                        }
                    } else if (obj instanceof PathColl) {
                        PathColl pathColl = (PathColl) obj;
                        Enumeration<PathObj> en3 = pathColl.pathObjs.elements();
                        while (en3.hasMoreElements()) {
                            PathObj pathObj = en3.nextElement();
                            pathObj.render(renderComps);
                        }
                    } else if (obj instanceof ImageColl) {
                        ImageColl imageColl = (ImageColl) obj;
                        Enumeration<ImageObj> en4 = imageColl.imageObjs.elements();
                        while (en4.hasMoreElements()) {
                            ImageObj imageObj = en4.nextElement();
                            imageObj.render(renderComps);
                        }
                    }
                }
            }
        }
    }

    public int getBackColor() {
        return this.backColor;
    }

    public XYRect getDevRect(int pageNum) {
        return getDevRect(pageNum, false);
    }

    public XYRect getDevRect(int pageNum, boolean needAccuracy) {
        XYRect devRect = new XYRect();
        if (this.readMode) {
            if (isVerticalLayout()) {
                devRect.width = this.screenWidth;
                int curHeight = this.curPageReflowSize > 0 ? this.curPageReflowSize : this.screenHeight;
                if (pageNum == this.curPageNum) {
                    devRect.height = curHeight;
                } else {
                    devRect.height = this.screenHeight;
                }
                devRect.f166x = 0;
                int pagePadY = getPagePadY();
                devRect.f167y = ((this.screenHeight + pagePadY) * (pageNum - 1)) + pagePadY;
                if (pageNum > this.curPageNum) {
                    devRect.f167y += curHeight - this.screenHeight;
                }
            } else {
                devRect.height = this.screenHeight;
                int curWidth = this.curPageReflowSize > 0 ? this.curPageReflowSize : this.screenWidth;
                if (pageNum == this.curPageNum) {
                    devRect.width = curWidth;
                } else {
                    devRect.width = this.screenWidth;
                }
                int pagePadX = getPagePadX();
                devRect.f166x = ((this.screenWidth + pagePadX) * (pageNum - 1)) + pagePadX;
                devRect.f167y = 0;
                if (pageNum > this.curPageNum) {
                    devRect.f166x += curWidth - this.screenWidth;
                }
            }
        } else {
            XYRect userRect = getUserRect(pageNum, needAccuracy);
            devRect.width = (userRect.width * this.hDevDPI) / this.hUserDPI;
            devRect.height = (userRect.height * this.vDevDPI) / this.vUserDPI;
            if (isVerticalLayout()) {
                if (this.alignment == 1) {
                    devRect.f166x = this.pagePadX;
                } else if (this.alignment == 2) {
                    devRect.f166x = Math.max(((((this.maxPageWidth - userRect.width) / 2) * this.hDevDPI) / this.hUserDPI) + this.pagePadX, ((this.screenWidth - this.scrollBarWH) - devRect.width) / 2);
                } else {
                    devRect.f166x = Math.max(this.pagePadX, ((this.screenWidth - this.scrollBarWH) - devRect.width) - this.pagePadX);
                }
                devRect.f167y = ((int) ((((long) userRect.f167y) * ((long) this.hDevDPI)) / ((long) this.hUserDPI))) + (this.pagePadY * pageNum);
                if ((isSinglePageLayout() || this.numPages == 1) && devRect.height + (this.pagePadY * 2) < this.screenHeight) {
                    devRect.f167y += (this.screenHeight - (devRect.height + (this.pagePadY * 2))) / 2;
                    if (this.numPages == 1 && devRect.width + (this.pagePadX * 2) < this.screenWidth && this.alignment == 2) {
                        devRect.f166x = (this.screenWidth - devRect.width) / 2;
                    }
                }
            } else {
                devRect.f166x = ((int) ((((long) userRect.f166x) * ((long) this.hDevDPI)) / ((long) this.hUserDPI))) + (this.pagePadX * pageNum);
                devRect.f167y = Math.max(((((this.maxPageHeight - userRect.height) / 2) * this.vDevDPI) / this.vUserDPI) + this.pagePadY, ((this.screenHeight - this.scrollBarWH) - devRect.height) / 2);
            }
        }
        return devRect;
    }

    public XYPoint getFirstReflowPos() {
        XYRect devRect = getDevRect(this.curPageNum);
        return new XYPoint(devRect.f166x, devRect.f167y);
    }

    public int getFirstVisiblePage(XYPoint scrollA) {
        int mostVisiblePage = getMostVisiblePage(null);
        int minPage = 1;
        if (isVerticalLayout()) {
            int y = scrollA == null ? this.scroll.f165y : scrollA.f165y;
            for (int i = mostVisiblePage; i >= 1; i--) {
                XYRect devRect = getDevRect(i);
                if (devRect.f167y + devRect.height <= y) {
                    minPage = i;
                    break;
                }
            }
            for (int i2 = minPage; i2 <= this.numPages; i2++) {
                XYRect devRect2 = getDevRect(i2);
                if (devRect2.f167y + devRect2.height > y) {
                    return i2;
                }
            }
            return 1;
        }
        int x = scrollA == null ? this.scroll.f164x : scrollA.f164x;
        for (int i3 = mostVisiblePage; i3 >= 1; i3--) {
            XYRect devRect3 = getDevRect(i3);
            if (devRect3.f166x + devRect3.width <= x) {
                minPage = i3;
                break;
            }
        }
        for (int i4 = minPage; i4 <= this.numPages; i4++) {
            XYRect devRect4 = getDevRect(i4);
            if (devRect4.f166x + devRect4.width > x) {
                return i4;
            }
        }
        return 1;
    }

    public int getLastNumObjs() {
        return this.lastNumObjs;
    }

    public XYPoint getLastReflowPos() {
        XYPoint pos = getFirstReflowPos();
        while (true) {
            XYPoint tempPos = getNextReflowPos(pos);
            if (tempPos != null) {
                pos = tempPos;
            } else {
                return pos;
            }
        }
    }

    public int getLastVisiblePage(int firstVisiblePage, XYPoint scrollA) {
        int lastVisiblePage = firstVisiblePage;
        if (isVerticalLayout()) {
            int y = (scrollA == null ? this.scroll.f165y : scrollA.f165y) + this.screenHeight;
            for (int i = firstVisiblePage + 1; i <= this.numPages; i++) {
                XYRect devRect = getDevRect(i);
                if (devRect.f167y >= y) {
                    break;
                }
                lastVisiblePage = i;
            }
        } else {
            int x = (scrollA == null ? this.scroll.f164x : scrollA.f164x) + this.screenWidth;
            for (int i2 = firstVisiblePage + 1; i2 <= this.numPages; i2++) {
                XYRect devRect2 = getDevRect(i2);
                if (devRect2.f166x >= x) {
                    break;
                }
                lastVisiblePage = i2;
            }
        }
        return lastVisiblePage;
    }

    public int getLayout() {
        return this.layout;
    }

    public int getMostVisiblePage(XYPoint scrollA) {
        if (isVerticalLayout()) {
            int y = scrollA == null ? this.scroll.f165y : scrollA.f165y;
            if (y <= this.pagePadY) {
                return 1;
            }
            if (y >= (getScrollRange().f165y - this.screenHeight) - this.pagePadY) {
                return this.numPages;
            }
            int centerY = (this.screenHeight / 2) + y;
            int halfPagePadY = this.pagePadY / 2;
            int minPage = 1;
            for (int i = this.curPageNum; i >= 1; i--) {
                XYRect devRect = getDevRect(i);
                if (devRect.f167y + devRect.height + halfPagePadY <= y) {
                    minPage = i;
                    break;
                }
            }
            for (int i2 = minPage; i2 <= this.numPages; i2++) {
                XYRect devRect2 = getDevRect(i2);
                if (centerY >= devRect2.f167y - halfPagePadY && centerY <= devRect2.f167y + devRect2.height + halfPagePadY) {
                    return i2;
                }
            }
        } else {
            int x = scrollA == null ? this.scroll.f164x : scrollA.f164x;
            if (x <= this.pagePadX) {
                return 1;
            }
            if (x >= (getScrollRange().f164x - this.screenWidth) - this.pagePadX) {
                return this.numPages;
            }
            int centerX = (this.screenWidth / 2) + x;
            int halfPagePadX = this.pagePadX / 2;
            int minPage2 = 1;
            for (int i3 = this.curPageNum; i3 >= 1; i3--) {
                XYRect devRect3 = getDevRect(i3);
                if (devRect3.f166x + devRect3.width + halfPagePadX <= x) {
                    minPage2 = i3;
                    break;
                }
            }
            for (int i4 = minPage2; i4 <= this.numPages; i4++) {
                XYRect devRect4 = getDevRect(i4);
                if (centerX >= devRect4.f166x - halfPagePadX && centerX <= devRect4.f166x + devRect4.width + halfPagePadX) {
                    return i4;
                }
            }
        }
        int i5 = this.curPageNum;
        return i5;
    }

    public XYPoint getNextReflowPos(XYPoint curPos) {
        if (this.lineLocs != null && this.lineLocs.size() > 0) {
            XYRect devRect = getDevRect(this.curPageNum);
            if (isVerticalLayout()) {
                int yCompare = curPos.f165y + this.screenHeight;
                int numberLineLocs = this.lineLocs.size();
                for (int index = 0; index < numberLineLocs; index++) {
                    LineLocation lineLoc = this.lineLocs.elementAt(index);
                    if (lineLoc.yEnd + devRect.f167y > yCompare) {
                        return new XYPoint(devRect.f166x, (lineLoc.yBegin + devRect.f167y) - (this.margin * 2));
                    }
                }
            } else {
                int xCompare = curPos.f164x + this.screenWidth;
                int numberLineLocs2 = this.lineLocs.size();
                for (int index2 = 0; index2 < numberLineLocs2; index2++) {
                    LineLocation lineLoc2 = this.lineLocs.elementAt(index2);
                    if (lineLoc2.xBegin + devRect.f166x > xCompare) {
                        return new XYPoint((lineLoc2.xBegin + devRect.f166x) - this.margin, devRect.f167y);
                    }
                }
            }
        }
        return null;
    }

    public int getPageFromPoint(XYPoint ptScreen) {
        int startPageNum = getFirstVisiblePage(null);
        if (isVerticalLayout()) {
            int y = ptScreen.f165y + this.scroll.f165y;
            for (int i = startPageNum; i <= this.numPages; i++) {
                XYRect devRect = getDevRect(i);
                if (y >= devRect.f167y - this.pagePadY && y <= devRect.f167y + devRect.height + this.pagePadY) {
                    return i;
                }
            }
        } else {
            int x = ptScreen.f164x + this.scroll.f164x;
            for (int i2 = startPageNum; i2 <= this.numPages; i2++) {
                XYRect devRect2 = getDevRect(i2);
                if (x >= devRect2.f166x - this.pagePadX && x <= devRect2.f166x + devRect2.width + this.pagePadX) {
                    return i2;
                }
            }
        }
        return 1;
    }

    public int getPagePadX() {
        return this.pagePadX;
    }

    public int getPagePadY() {
        return this.pagePadY;
    }

    public XYPoint getPrevReflowPos(XYPoint curPos) {
        XYPoint prevPos = null;
        if (this.lineLocs != null && this.lineLocs.size() > 0) {
            XYPoint tempPos = getFirstReflowPos();
            if (isVerticalLayout()) {
                while (tempPos != null && tempPos.f165y < curPos.f165y) {
                    prevPos = tempPos;
                    tempPos = getNextReflowPos(tempPos);
                }
            } else {
                while (tempPos != null && tempPos.f164x < curPos.f164x) {
                    prevPos = tempPos;
                    tempPos = getNextReflowPos(tempPos);
                }
            }
        }
        return prevPos;
    }

    public int getOrientation() {
        return this.orientation;
    }

    public int getRotation() {
        return this.rotation;
    }

    public int getScreenHeight() {
        return this.screenHeight;
    }

    public int getScreenWidth() {
        return this.screenWidth;
    }

    public XYPoint getScrollRange() {
        if (!isScrollRangeValid()) {
            XYRect devRect = getDevRect(this.numPages);
            if (isVerticalLayout()) {
                if (this.readMode) {
                    this.scrollRange.f164x = 0;
                } else {
                    this.scrollRange.f164x = ((this.maxPageWidth * this.hDevDPI) / this.hUserDPI) + (getPagePadX() * 2);
                }
                this.scrollRange.f165y = devRect.f167y + devRect.height + getPagePadY();
            } else {
                if (this.readMode) {
                    this.scrollRange.f165y = 0;
                } else {
                    this.scrollRange.f165y = ((this.maxPageHeight * this.hDevDPI) / this.hUserDPI) + (getPagePadY() * 2);
                }
                this.scrollRange.f164x = devRect.f166x + devRect.width + getPagePadX();
            }
        }
        return this.scrollRange;
    }

    public XYRect getUserRect(int pageNum, boolean needAccuracy) {
        int i;
        int i2;
        if (this.userRects[pageNum] != null) {
            return this.userRects[pageNum];
        }
        XYRect userRect = new XYRect();
        if (needAccuracy) {
            XYDimension userDim = this.pdfRender.getPageDimensions(pageNum, this.hUserDPI, this.vUserDPI);
            userRect.width = userDim.width;
            userRect.height = userDim.height;
            if (this.rotation == 90 || this.rotation == 270) {
                int temp = userRect.width;
                userRect.width = userRect.height;
                userRect.height = temp;
            }
            this.userRects[pageNum] = userRect;
        } else {
            userRect.width = this.defPageWidth;
            userRect.height = this.defPageHeight;
        }
        if (isVerticalLayout()) {
            if (this.userRects[pageNum - 1] != null) {
                XYRect prevPageRect = this.userRects[pageNum - 1];
                userRect.f167y = prevPageRect.f167y + prevPageRect.height;
            } else {
                for (int i3 = 1; i3 < pageNum; i3++) {
                    XYRect pageRect = this.userRects[i3];
                    if (pageRect != null) {
                        userRect.f167y = pageRect.f167y + pageRect.height;
                    } else {
                        userRect.f167y += this.defPageHeight;
                    }
                }
            }
            if (userRect.height != this.defPageHeight) {
                int y = userRect.f167y + userRect.height;
                for (int i4 = pageNum + 1; i4 < this.userRects.length; i4++) {
                    XYRect pageRect2 = this.userRects[i4];
                    if (pageRect2 != null) {
                        pageRect2.f167y = y;
                        i2 = pageRect2.height;
                    } else {
                        i2 = this.defPageHeight;
                    }
                    y += i2;
                }
            }
        } else {
            if (this.userRects[pageNum - 1] != null) {
                XYRect prevPageRect2 = this.userRects[pageNum - 1];
                userRect.f166x = prevPageRect2.f166x + prevPageRect2.width;
            } else {
                for (int i5 = 1; i5 < pageNum; i5++) {
                    XYRect pageRect3 = this.userRects[i5];
                    if (pageRect3 != null) {
                        userRect.f166x = pageRect3.f166x + pageRect3.width;
                    } else {
                        userRect.f166x += this.defPageWidth;
                    }
                }
            }
            if (userRect.width != this.defPageWidth) {
                int x = userRect.f166x + userRect.width;
                for (int i6 = pageNum + 1; i6 < this.userRects.length; i6++) {
                    XYRect pageRect4 = this.userRects[i6];
                    if (pageRect4 != null) {
                        pageRect4.f166x = x;
                        i = pageRect4.width;
                    } else {
                        i = this.defPageWidth;
                    }
                    x += i;
                }
            }
        }
        if (userRect.width != this.defPageWidth || userRect.height != this.defPageHeight || userRect.width < this.minPageWidth || userRect.width > this.maxPageWidth || userRect.height < this.minPageHeight || userRect.height > this.maxPageHeight) {
            invalidateScrollRange();
            if (userRect.width < this.minPageWidth) {
                this.minPageWidth = userRect.width;
                calcPagePadding();
            } else if (userRect.width > this.maxPageWidth) {
                this.maxPageWidth = userRect.width;
            }
            if (userRect.height < this.minPageHeight) {
                this.minPageHeight = userRect.height;
                return userRect;
            }
            if (userRect.height > this.maxPageHeight) {
                this.maxPageHeight = userRect.height;
                return userRect;
            }
            return userRect;
        }
        return userRect;
    }

    private void initUserRects() {
        this.userRects = new XYRect[this.numPages + 1];
        XYRect userRect = getUserRect(1, true);
        int i = userRect.width;
        this.maxPageWidth = i;
        this.minPageWidth = i;
        this.defPageWidth = i;
        int i2 = userRect.height;
        this.maxPageHeight = i2;
        this.minPageHeight = i2;
        this.defPageHeight = i2;
        int lastPage = Math.min(10, this.numPages);
        for (int i3 = 2; i3 <= lastPage; i3++) {
            getUserRect(i3, true);
        }
    }

    private void invalidateScrollRange() {
        XYPoint xYPoint = this.scrollRange;
        this.scrollRange.f165y = 0;
        xYPoint.f164x = 0;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public boolean isContinuousLayout() {
        return (this.layout & 1) == 1;
    }

    public boolean isHorizontalLayout() {
        return (this.layout & 65536) == 65536;
    }

    private boolean isPagePadded() {
        return getPagePadX() > 0 || getPagePadY() > 0;
    }

    public boolean isPageVisible(int pageNum) {
        if (pageNum == this.curPageNum) {
            return true;
        }
        XYRect visibleRect = new XYRect(this.scroll.f164x, this.scroll.f165y, this.screenWidth, this.screenHeight);
        XYRect devRect = getDevRect(pageNum);
        if (isVerticalLayout()) {
            return devRect.f167y <= visibleRect.f167y + visibleRect.height && devRect.f167y + devRect.height >= visibleRect.f167y;
        }
        return devRect.f166x <= visibleRect.f166x + visibleRect.width && devRect.f166x + devRect.width >= visibleRect.f166x;
    }

    public boolean isRendering() {
        return this.state == 1;
    }

    private boolean isScrollRangeValid() {
        return (this.scrollRange.f164x == 0 && this.scrollRange.f165y == 0) ? false : true;
    }

    public boolean isSinglePageLayout() {
        return (this.layout & 2) == 2;
    }

    public boolean isVerticalLayout() {
        return (this.layout & 131072) == 131072;
    }

    private void pause() {
        this.cancelled = true;
        synchronized (this) {
            this.state = 0;
            notify();
        }
    }

    private void render() {
        this.cancelled = false;
        int numObjs = 0;
        int startPageNum = this.readMode ? this.curPageNum : getFirstVisiblePage(null);
        int endPageNum = this.readMode ? this.curPageNum : getLastVisiblePage(startPageNum, null);
        int pageNum = startPageNum;
        while (pageNum <= endPageNum) {
            XYRect devRect = getDevRect(pageNum);
            Rect pageClipRect = devRect.getRect();
            if (isPagePadded()) {
                pageClipRect.inset(1, 1);
            }
            pageClipRect.offset(-this.scroll.f164x, -this.scroll.f165y);
            RenderComps renderComps = new RenderComps(this.f162c, this.f163p, this.f161bm, this);
            Enumeration<XYRect> en = this.clipAreas.elements();
            while (en.hasMoreElements() && !this.cancelled) {
                int saveCount = this.f162c.getSaveCount();
                try {
                    try {
                        try {
                            this.f162c.save();
                            XYRect devClipRect = new XYRect(en.nextElement());
                            this.f162c.clipRect(devClipRect.getRect());
                            this.f162c.clipRect(pageClipRect);
                            if (this.rotation == 0 || this.readMode) {
                                int dx = devRect.f166x - this.scroll.f164x;
                                int dy = devRect.f167y - this.scroll.f165y;
                                this.f162c.translate(dx, dy);
                                devClipRect.translate(-dx, -dy);
                            } else if (this.rotation == 90) {
                                this.f162c.translate((devRect.f166x + devRect.width) - this.scroll.f164x, devRect.f167y - this.scroll.f165y);
                                this.f162c.rotate(90.0f);
                                int temp = devClipRect.f166x;
                                devClipRect.f166x = (devClipRect.f167y - devRect.f167y) + this.scroll.f165y;
                                devClipRect.f167y = (((devRect.f166x + devRect.width) - this.scroll.f164x) - temp) - devClipRect.width;
                                int temp2 = devClipRect.width;
                                devClipRect.width = devClipRect.height;
                                devClipRect.height = temp2;
                            } else if (this.rotation == 180) {
                                this.f162c.translate((devRect.f166x + devRect.width) - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                                this.f162c.rotate(180.0f);
                                devClipRect.f166x = (((devRect.f166x - this.scroll.f164x) + devRect.width) - devClipRect.f166x) - devClipRect.width;
                                devClipRect.f167y = (((devRect.f167y - this.scroll.f165y) + devRect.height) - devClipRect.f167y) - devClipRect.height;
                            } else if (this.rotation == 270) {
                                this.f162c.translate(devRect.f166x - this.scroll.f164x, (devRect.f167y + devRect.height) - this.scroll.f165y);
                                this.f162c.rotate(270.0f);
                                int temp3 = devClipRect.f166x;
                                devClipRect.f166x = (((devRect.f167y + devRect.height) - this.scroll.f165y) - devClipRect.f167y) - devClipRect.height;
                                devClipRect.f167y = (temp3 - devRect.f166x) + this.scroll.f164x;
                                int temp4 = devClipRect.width;
                                devClipRect.width = devClipRect.height;
                                devClipRect.height = temp4;
                            }
                            if (this.readMode) {
                                int backgroundBlockNumber = -1;
                                int lastGraphicBlockNumber = -1;
                                int xMax = devClipRect.f166x + devClipRect.width;
                                int yMax = devClipRect.f167y + devClipRect.height;
                                Vector<ReflowBlockObj> reflowBlocks = this.pdfRender.getReflowBlocks(pageNum);
                                if (reflowBlocks != null) {
                                    int numLineLocs = this.lineLocs.size();
                                    for (int i = 0; i < numLineLocs && !this.cancelled; i++) {
                                        LineLocation lineLoc = this.lineLocs.elementAt(i);
                                        ReflowBlockObj reflowBlock = reflowBlocks.elementAt(lineLoc.blockNumber);
                                        if (this.pdfRender.getColorMode().backColor == -1 && lineLoc.blockNumber > backgroundBlockNumber) {
                                            backgroundBlockNumber = lineLoc.blockNumber;
                                            if ((reflowBlock.backgroundColor & ViewCompat.MEASURED_SIZE_MASK) != 16777215) {
                                                Paint p2 = new Paint();
                                                p2.setColor(reflowBlock.backgroundColor | (-16777216));
                                                p2.setStyle(Paint.Style.FILL);
                                                int left = lineLoc.xBegin;
                                                int top = lineLoc.yBegin;
                                                int bottom = lineLoc.yEnd;
                                                for (int j = i + 1; j < numLineLocs; j++) {
                                                    LineLocation lineLoc2 = this.lineLocs.elementAt(j);
                                                    if (lineLoc2.blockNumber != backgroundBlockNumber) {
                                                        ReflowBlockObj reflowBlock2 = reflowBlocks.elementAt(lineLoc2.blockNumber);
                                                        if (reflowBlock2.backgroundColor != reflowBlock.backgroundColor) {
                                                            break;
                                                        } else {
                                                            backgroundBlockNumber = lineLoc2.blockNumber;
                                                        }
                                                    }
                                                    if (lineLoc2.xBegin == left) {
                                                        bottom = lineLoc2.yEnd;
                                                    } else {
                                                        this.f162c.drawRect(left - this.margin, top, (left - this.margin) + this.screenWidth, bottom, p2);
                                                        left = lineLoc2.xBegin;
                                                        top = lineLoc2.yBegin;
                                                        bottom = lineLoc2.yEnd;
                                                    }
                                                }
                                                this.f162c.drawRect(left - this.margin, top, (left - this.margin) + this.screenWidth, bottom, p2);
                                            }
                                        }
                                        if (lineLoc.xEnd >= devClipRect.f166x && lineLoc.yEnd >= devClipRect.f167y && lineLoc.xBegin <= xMax && lineLoc.yBegin <= yMax) {
                                            if (lineLoc.type == 0) {
                                                renderComps.setParms(1, 1, 0, 0, devClipRect, this.pdfRender.getColorMode());
                                                ReflowTextLineObj reflowTextLine = (ReflowTextLineObj) reflowBlock.objs.elementAt(lineLoc.lineNumber);
                                                Enumeration<TextObj> en2 = reflowTextLine.textObjs.elements();
                                                while (en2.hasMoreElements()) {
                                                    TextObj to = en2.nextElement();
                                                    to.render(renderComps);
                                                }
                                                if (reflowTextLine.underlines != null) {
                                                    TextObj textObj = reflowTextLine.textObjs.firstElement();
                                                    this.f163p.setColor(textObj.color | (-16777216));
                                                    Enumeration<XYRect> en3 = reflowTextLine.underlines.elements();
                                                    while (en3.hasMoreElements()) {
                                                        XYRect underline = en3.nextElement();
                                                        this.f162c.drawRect(underline.f166x, underline.f167y, underline.f166x + underline.width, underline.f167y + underline.height, this.f163p);
                                                    }
                                                }
                                            } else if (lineLoc.type == 1 && lineLoc.blockNumber > lastGraphicBlockNumber) {
                                                lastGraphicBlockNumber = lineLoc.blockNumber;
                                                renderComps.setParms(reflowBlock.scaleNumerator, reflowBlock.scaleDenominator, reflowBlock.translateX, reflowBlock.translateY, devClipRect, this.pdfRender.getColorMode());
                                                Enumeration<Object> en4 = reflowBlock.objs.elements();
                                                while (en4.hasMoreElements()) {
                                                    Object obj = en4.nextElement();
                                                    if (obj instanceof TextLineObj) {
                                                        TextLineObj textLine = (TextLineObj) obj;
                                                        TextObj curTextObj = null;
                                                        for (WordObj word = textLine.firstWord; word != null; word = word.nextWord) {
                                                            for (CharObj charObj = word.firstChar; charObj != null; charObj = charObj.nextChar) {
                                                                if (charObj.textObj != curTextObj) {
                                                                    charObj.textObj.render(renderComps);
                                                                    curTextObj = charObj.textObj;
                                                                }
                                                            }
                                                        }
                                                    } else if (obj instanceof PathColl) {
                                                        PathColl pathColl = (PathColl) obj;
                                                        Enumeration<PathObj> en5 = pathColl.pathObjs.elements();
                                                        while (en5.hasMoreElements()) {
                                                            PathObj pathObj = en5.nextElement();
                                                            pathObj.render(renderComps);
                                                        }
                                                    } else if (obj instanceof ImageColl) {
                                                        ImageColl imageColl = (ImageColl) obj;
                                                        Enumeration<ImageObj> en6 = imageColl.imageObjs.elements();
                                                        while (en6.hasMoreElements()) {
                                                            ImageObj imageObj = en6.nextElement();
                                                            imageObj.render(renderComps);
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    drawReflowAnnotations(devClipRect, devRect);
                                }
                            } else if (!this.pdfRender.getDrawWithBitmap(pageNum)) {
                                renderComps.setParms(this.hDevDPI, this.hUserDPI, 0, 0, devClipRect, this.pdfRender.getColorMode());
                                Vector<RenderObj> objs = this.pdfRender.getObjs(pageNum);
                                if (objs != null && objs.size() > 0) {
                                    numObjs = objs.size();
                                    int startIndex = pageNum == this.curPageNum ? this.lastNumObjs : 0;
                                    if (startIndex == 0 && this.pdfRender.getPageBitmap(pageNum) != null) {
                                        this.f162c.drawColor(this.pdfRender.getColorMode().backColor);
                                    }
                                    if (numObjs > 0) {
                                        RenderObj lastObj = objs.lastElement();
                                        if (lastObj instanceof ImageObj) {
                                            ImageObj lastImageObj = (ImageObj) lastObj;
                                            if ((lastImageObj.flags & 4) == 4) {
                                                lastImageObj.flags = (byte) (lastImageObj.flags & (-5));
                                                numObjs--;
                                            }
                                        }
                                    }
                                    for (int i2 = startIndex; i2 < numObjs && !this.cancelled; i2++) {
                                        RenderObj ro = objs.elementAt(i2);
                                        ro.render(renderComps);
                                    }
                                }
                            }
                            this.f162c.restoreToCount(saveCount);
                        } catch (Exception e) {
                            System.out.println("RenderContext: Rendering Exception");
                            this.f162c.restoreToCount(saveCount);
                        }
                    } catch (Error e2) {
                        System.out.println("RenderContext: Rendering Error");
                        this.f162c.restoreToCount(saveCount);
                    }
                } catch (Throwable th) {
                    this.f162c.restoreToCount(saveCount);
                    throw th;
                }
            }
            if (pageNum == this.curPageNum) {
                if (this.cancelled) {
                    this.lastNumObjs = 0;
                } else {
                    this.lastNumObjs = numObjs;
                }
            }
            pageNum++;
        }
        if (this.cancelled) {
            return;
        }
        this.clipAreas.removeAllElements();
        this.validRect.set(0, 0, this.screenWidth, this.screenHeight);
        if (this.pdfObserver != null) {
            this.pdfObserver.pdfUpdate(12, 0);
        }
    }

    public void reset(boolean totalReset) {
        pause();
        synchronized (this.clipAreas) {
            if (totalReset) {
                this.lastNumObjs = 0;
                this.clipAreas.removeAllElements();
                this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth, this.screenHeight));
                this.validRect.set(0, 0, 0, 0);
            } else {
                this.clipAreas.removeAllElements();
                this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth, this.screenHeight));
                this.validRect.set(0, 0, 0, 0);
            }
            throw th;
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        while (true) {
            synchronized (this) {
                while (this.state == 0) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        if (this.state != 2) {
                            this.state = 0;
                        } else {
                            return;
                        }
                    } catch (Throwable th) {
                        if (this.state != 2) {
                            this.state = 0;
                            throw th;
                        }
                        return;
                    }
                }
                if (this.state == 1) {
                    render();
                }
                if (this.state != 2) {
                    this.state = 0;
                } else {
                    return;
                }
            }
        }
    }

    private void scroll(int dx, int dy) {
        if ((dx != 0 || dy != 0) && this.validRect.width != 0 && this.validRect.height != 0) {
            XYRect screenRect = new XYRect(0, 0, this.screenWidth, this.screenHeight);
            if (this.validRect.width != 0 && this.validRect.height != 0) {
                copyArea(this.validRect, dx, dy);
                this.validRect.translate(dx, dy);
                this.validRect.intersect(screenRect);
            }
            if (this.validRect.f166x == 0 && this.validRect.f167y == 0) {
                this.clipAreas.removeAllElements();
                if (this.validRect.width < this.screenWidth) {
                    this.clipAreas.addElement(new XYRect(this.validRect.width, 0, this.screenWidth - this.validRect.width, this.validRect.height));
                }
                if (this.validRect.height < this.screenHeight) {
                    this.clipAreas.addElement(new XYRect(0, this.validRect.height, this.screenWidth, this.screenHeight - this.validRect.height));
                    return;
                }
                return;
            }
            if (this.validRect.f166x > 0 && this.validRect.f167y == 0 && this.validRect.f166x + this.validRect.width == this.screenWidth) {
                this.clipAreas.removeAllElements();
                if (this.validRect.width < this.screenWidth) {
                    this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth - this.validRect.width, this.validRect.height));
                }
                if (this.validRect.height < this.screenHeight) {
                    this.clipAreas.addElement(new XYRect(0, this.validRect.height, this.screenWidth, this.screenHeight - this.validRect.height));
                    return;
                }
                return;
            }
            if (this.validRect.f166x > 0 && this.validRect.f167y > 0 && this.validRect.f166x + this.validRect.width == this.screenWidth && this.validRect.f167y + this.validRect.height == this.screenHeight) {
                this.clipAreas.removeAllElements();
                if (this.validRect.width < this.screenWidth) {
                    this.clipAreas.addElement(new XYRect(0, this.validRect.f167y, this.screenWidth - this.validRect.width, this.validRect.height));
                }
                if (this.validRect.height < this.screenHeight) {
                    this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth, this.screenHeight - this.validRect.height));
                    return;
                }
                return;
            }
            if (this.validRect.f166x == 0 && this.validRect.f167y > 0 && this.validRect.f167y + this.validRect.height == this.screenHeight) {
                this.clipAreas.removeAllElements();
                if (this.validRect.width < this.screenWidth) {
                    this.clipAreas.addElement(new XYRect(this.validRect.width, this.validRect.f167y, this.screenWidth - this.validRect.width, this.validRect.height));
                }
                if (this.validRect.height < this.screenHeight) {
                    this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth, this.screenHeight - this.validRect.height));
                    return;
                }
                return;
            }
            Enumeration<XYRect> en = this.clipAreas.elements();
            while (en.hasMoreElements()) {
                XYRect rect = en.nextElement();
                rect.translate(dx, dy);
                rect.intersect(screenRect);
            }
            if (dx < 0) {
                this.clipAreas.addElement(new XYRect(this.screenWidth + dx, 0, -dx, this.screenHeight));
            } else if (dx > 0) {
                this.clipAreas.addElement(new XYRect(0, 0, dx, this.screenHeight));
            }
            if (dy < 0) {
                this.clipAreas.addElement(new XYRect(0, this.screenHeight + dy, this.screenWidth, -dy));
            } else if (dy > 0) {
                this.clipAreas.addElement(new XYRect(0, 0, this.screenWidth, dy));
            }
        }
    }

    public void setAlignment(int alignmentA) {
        reset(true);
        this.alignment = alignmentA;
    }

    public void setBackColor(int backColorA) {
        this.backColor = backColorA;
    }

    public void setBackDrawable(Drawable backDrawableA) {
        this.backDrawable = backDrawableA;
    }

    public void setLayout(int layoutA) {
        if (this.layout != layoutA) {
            reset(true);
            this.layout = layoutA;
            initUserRects();
            calcPagePadding();
            invalidateScrollRange();
        }
    }

    public void setOrientation(int orientationA) {
        this.orientation = orientationA;
    }

    public void setRotation(int rotationA) {
        if (this.rotation != rotationA) {
            reset(true);
            this.rotation = rotationA;
            initUserRects();
            calcPagePadding();
            invalidateScrollRange();
        }
    }

    public void setScreenSize(int screenWidthA, int screenHeightA) {
        this.screenWidth = screenWidthA;
        this.screenHeight = screenHeightA;
    }

    private void start() {
        this.state = 0;
        this.thread = new Thread(this);
        this.thread.setPriority(5);
        this.thread.start();
    }

    public void stop() {
        this.cancelled = true;
        synchronized (this) {
            this.state = 2;
            notify();
        }
        if (this.thread != null) {
            try {
                this.thread.join();
            } catch (InterruptedException e) {
            }
            this.thread = null;
        }
        if (this.f161bm != null) {
            this.f161bm.recycle();
            this.f161bm = null;
        }
        this.f162c = null;
        this.pdfRender = null;
        this.pdfObserver = null;
        if (this.backDrawable != null) {
            this.backDrawable.setCallback(null);
            this.backDrawable = null;
        }
    }

    public void updateDisplaySize(int displayWidth, int displayHeight) {
        int maxWH = Math.max(displayWidth, displayHeight);
        if (this.f161bm != null) {
            if (this.f161bm.getWidth() < maxWH || this.f161bm.getHeight() < maxWH) {
                reset(true);
                this.f161bm.recycle();
                this.f161bm = Bitmap.createBitmap(maxWH, maxWH, Bitmap.Config.RGB_565);
                this.f162c.setBitmap(this.f161bm);
            }
        }
    }

    public void updateScroll(XYPoint newScroll) {
        this.scroll.f164x = newScroll.f164x;
        this.scroll.f165y = newScroll.f165y;
    }
}
