package com.cerience.reader.pdf;

import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.PointF;
import android.os.Build;
import com.cerience.reader.app.Account;
import com.cerience.reader.blocker.BlockObj;
import com.cerience.reader.blocker.Blocker;
import com.cerience.reader.blocker.CharObj;
import com.cerience.reader.blocker.ObjRange;
import com.cerience.reader.blocker.PageRect;
import com.cerience.reader.blocker.ReflowBlockObj;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.cpdf.PdfForm;
import com.cerience.reader.fofi.FoFiBase;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.EncodedImage;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.GroupObj;
import com.cerience.reader.render.ImageObj;
import com.cerience.reader.render.MarkObj;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.PageBitmapObj;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYDimension;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.RandomAccessFile;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.locks.ReentrantLock;

/* JADX INFO: loaded from: classes.dex */
public class CpdfRender extends CpdfInfo implements PDFObserver {
    private static final int BLOCKERCMD_BLOCKPAGE = 3;
    private static final int BLOCKERCMD_SETPAGE = 2;
    private static final int BLOCKERCMD_STOP = 1;
    private static final int DEF_PAGEBITMAPSIZE = 2000000;
    private static final int DEF_PREVIEWBITMAPSIZE = 500000;
    private static final int DEF_THUMBNAILBITMAPSIZE = 2500;
    private static final int LOADERCMD_COLORMODE = 3;
    private static final int LOADERCMD_LOADPAGE = 2;
    private static final int LOADERCMD_STOP = 1;
    private static final int LOADERCMD_THUMBNAILS = 4;
    private static final int MAX_PAGES_TO_CACHE = 15;
    private static final int PREVIEW_QUALITY = 80;
    private static final int REFINERCMD_SETPAGE = 2;
    private static final int REFINERCMD_SETZOOM = 3;
    private static final int REFINERCMD_STOP = 1;
    private PdfAnnotList annotList;
    public boolean bBlockPageCancelled;
    public boolean bLoadPageCancelled;
    public boolean bRefinePageCancelled;
    private boolean bitmapCacheEnabled;
    Thread blockerThread;
    private int blockingPageNum;
    private ColorMode colorMode;
    private int focusPageNum;
    private Hashtable<Integer, WeakReference<FontObj>> fontObjCache;
    private PDFObserver loadPageTextPdfObserver;
    private Thread loadPageTextThread;
    Thread loaderThread;
    private int loadingPageNum;
    private int loadingScreenHeight;
    private int loadingScreenWidth;
    private int maxPagesToCache;
    private int numPages;
    private int pageBitmapSize;
    private PageBlockInfo pageBlockInfo;
    private PageCache pageCache;
    private int pageCacheSize;
    private PageLoadInfo pageLoadInfo;
    private PageRefineInfo pageRefineInfo;
    private PDFObserver parentPdfObserver;
    private PdfForm pdfForm;
    private int previewBitmapSize;
    Thread refinerThread;
    private int refiningPageNum;
    private ReentrantLock renderLock;
    private RenderOutputDev renderOut;
    private PageBitmapObj reusedPageBitmapObj;
    private PageBitmapObj reusedThumbnailBitmapObj;
    private PageBlockInfo savedPageBlockInfo;
    private PageLoadInfo savedPageLoadInfo;
    private PageRefineInfo savedPageRefineInfo;
    private PDFObserver savedPdfObserver;
    private int[] thumbnailArray;
    private int thumbnailBitmapSize;
    private Hashtable<Integer, Bitmap> thumbnailCache;
    private Vector<Integer> thumbnailIgnoreList;
    private boolean thumbnailsVisible;

    private class PageLoadInfo {
        boolean bBlockPage;
        boolean bNewCommand;
        boolean bReadMode;
        int command;
        int hDevDPI;
        int hUserDPI;
        int pageNum;
        int screenHeight;
        int screenWidth;
        int vDevDPI;
        int vUserDPI;

        private PageLoadInfo() {
            this.bNewCommand = false;
        }

        /* synthetic */ PageLoadInfo(CpdfRender cpdfRender, PageLoadInfo pageLoadInfo) {
            this();
        }
    }

    private class PageRefineInfo {
        boolean bNewCommand;
        boolean bReadMode;
        int command;
        int hDevDPI;
        int hUserDPI;
        int pageNum;
        int screenHeight;
        int screenWidth;
        int vDevDPI;
        int vUserDPI;

        private PageRefineInfo() {
            this.bNewCommand = false;
        }

        /* synthetic */ PageRefineInfo(CpdfRender cpdfRender, PageRefineInfo pageRefineInfo) {
            this();
        }
    }

    private class PageBlockInfo {
        boolean bNewCommand;
        boolean bReadMode;
        int command;
        int pageNum;

        private PageBlockInfo() {
            this.bNewCommand = false;
        }

        /* synthetic */ PageBlockInfo(CpdfRender cpdfRender, PageBlockInfo pageBlockInfo) {
            this();
        }
    }

    public CpdfRender(int pageCacheSizeA, int maxPagesToCacheA, int previewBitmapSizeA, int pageBitmapSizeA, boolean bitmapCacheEnabledA, ColorMode colorModeA) {
        super(null);
        this.renderLock = new ReentrantLock();
        this.thumbnailArray = new int[0];
        this.thumbnailCache = new Hashtable<>();
        this.thumbnailIgnoreList = new Vector<>();
        this.pageCacheSize = pageCacheSizeA;
        if (maxPagesToCacheA >= 1 && this.maxPagesToCache <= 15) {
            this.maxPagesToCache = maxPagesToCacheA;
        } else {
            this.maxPagesToCache = 15;
        }
        if (previewBitmapSizeA > 0) {
            this.previewBitmapSize = previewBitmapSizeA;
        } else {
            this.previewBitmapSize = DEF_PREVIEWBITMAPSIZE;
        }
        if (pageBitmapSizeA > 0) {
            this.pageBitmapSize = pageBitmapSizeA;
        } else {
            this.pageBitmapSize = DEF_PAGEBITMAPSIZE;
        }
        this.thumbnailBitmapSize = DEF_THUMBNAILBITMAPSIZE;
        this.bitmapCacheEnabled = bitmapCacheEnabledA;
        this.colorMode = colorModeA;
        this.fontObjCache = new Hashtable<>();
        this.reusedPageBitmapObj = new PageBitmapObj();
        this.reusedThumbnailBitmapObj = new PageBitmapObj();
        this.renderOut = new RenderOutputDev(this);
        this.renderOut.pdfObserver = this;
        this.focusPageNum = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addThumbnailToCache(int pageNum, Bitmap thumbnail) {
        synchronized (this.thumbnailCache) {
            this.thumbnailCache.put(Integer.valueOf(pageNum), thumbnail);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearThumbnailCache() {
        synchronized (this.thumbnailCache) {
            Enumeration<Bitmap> en = this.thumbnailCache.elements();
            while (en.hasMoreElements()) {
                Bitmap bm = en.nextElement();
                if (bm != null) {
                    bm.recycle();
                }
            }
            this.thumbnailCache.clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getNextThumbnail() {
        int nextThumbnail = 0;
        if (this.thumbnailsVisible) {
            synchronized (this.thumbnailArray) {
                for (int i = 0; i < this.thumbnailArray.length; i++) {
                    int pageNum = this.thumbnailArray[i];
                    if (!this.thumbnailCache.containsKey(Integer.valueOf(pageNum)) && !this.pageCache.getPageError(pageNum) && !this.thumbnailIgnoreList.contains(Integer.valueOf(pageNum))) {
                        nextThumbnail = pageNum;
                        break;
                    }
                }
            }
        }
        return nextThumbnail;
    }

    public Bitmap getThumbnailBitmap(int pageNum) {
        Bitmap thumbnail;
        EncodedImage previewImage;
        Bitmap previewBitmap;
        synchronized (this.thumbnailCache) {
            thumbnail = this.thumbnailCache.get(Integer.valueOf(pageNum));
            if (thumbnail == null && (previewImage = this.pageCache.getPreviewImage(pageNum)) != null && (previewBitmap = previewImage.getBitmap()) != null) {
                synchronized (previewBitmap) {
                    if (!previewBitmap.isRecycled()) {
                        int[] scaling = PageBitmapObj.calculateScaling(this.pageCache.getPageWidth(pageNum), this.pageCache.getPageHeight(pageNum), this.thumbnailBitmapSize);
                        thumbnail = Bitmap.createScaledBitmap(previewBitmap, scaling[1], scaling[2], true);
                        addThumbnailToCache(pageNum, thumbnail);
                    }
                }
            }
        }
        return thumbnail;
    }

    public int getThumbnailArrayCount() {
        return this.thumbnailArray.length;
    }

    public void setThumbnailArray(int[] thumbnailArrayA) {
        synchronized (this.thumbnailArray) {
            try {
                if (thumbnailArrayA != null) {
                    this.thumbnailArray = thumbnailArrayA;
                } else {
                    this.thumbnailArray = new int[0];
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        thumbnailStateChanged();
    }

    public void setThumbnailArray(int firstThumbPageNum, int lastThumbPageNum) {
        boolean changed = false;
        synchronized (this.thumbnailArray) {
            int numThumbnails = (lastThumbPageNum - firstThumbPageNum) + 1;
            if (this.thumbnailArray.length != numThumbnails) {
                changed = true;
            } else if (this.thumbnailArray.length > 0 && this.thumbnailArray[0] != firstThumbPageNum) {
                changed = true;
            }
            if (changed) {
                synchronized (this.thumbnailCache) {
                    Enumeration<Integer> en = this.thumbnailCache.keys();
                    while (en.hasMoreElements()) {
                        int pageNum = en.nextElement().intValue();
                        if (pageNum < firstThumbPageNum || pageNum > lastThumbPageNum) {
                            Bitmap bm = this.thumbnailCache.get(Integer.valueOf(pageNum));
                            if (bm != null) {
                                bm.recycle();
                            }
                            this.thumbnailCache.remove(Integer.valueOf(pageNum));
                        }
                    }
                }
                this.thumbnailArray = new int[numThumbnails];
                for (int i = 0; i < numThumbnails; i++) {
                    this.thumbnailArray[i] = firstThumbPageNum + i;
                }
            }
        }
        if (changed) {
            thumbnailStateChanged();
        }
    }

    public void setThumbnailBitmapSize(int thumbnailBitmapSizeA) {
        if (this.thumbnailBitmapSize != thumbnailBitmapSizeA) {
            this.thumbnailBitmapSize = thumbnailBitmapSizeA;
            clearThumbnailCache();
            thumbnailStateChanged();
        }
    }

    public void setThumbnailVisibility(boolean thumbnailsVisibleA) {
        this.thumbnailsVisible = thumbnailsVisibleA;
        thumbnailStateChanged();
    }

    private void thumbnailStateChanged() {
        if (this.pageLoadInfo != null) {
            setNewLoaderCmd(4, this.pageLoadInfo.pageNum, this.pageLoadInfo.hUserDPI, this.pageLoadInfo.vUserDPI, this.pageLoadInfo.hDevDPI, this.pageLoadInfo.vDevDPI, this.pageLoadInfo.screenWidth, this.pageLoadInfo.screenHeight, this.pageLoadInfo.bReadMode, this.pageLoadInfo.bBlockPage);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPausedPage(int pageNum) {
        return this.savedPageLoadInfo != null && this.savedPageLoadInfo.pageNum == pageNum;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void pauseLoading(PDFObserver pDFObserver) {
        PageBlockInfo pageBlockInfo = null;
        Object[] objArr = 0;
        Object[] objArr2 = 0;
        if (this.pageBlockInfo != null) {
            this.savedPageBlockInfo = new PageBlockInfo(this, pageBlockInfo);
            this.savedPageBlockInfo.command = this.pageBlockInfo.command;
            this.savedPageBlockInfo.pageNum = this.pageBlockInfo.pageNum;
            this.savedPageBlockInfo.bReadMode = this.pageBlockInfo.bReadMode;
        }
        if (this.pageRefineInfo != null) {
            this.savedPageRefineInfo = new PageRefineInfo(this, objArr2 == true ? 1 : 0);
            this.savedPageRefineInfo.command = this.pageRefineInfo.command;
            this.savedPageRefineInfo.pageNum = this.pageRefineInfo.pageNum;
            this.savedPageRefineInfo.hUserDPI = this.pageRefineInfo.hUserDPI;
            this.savedPageRefineInfo.vUserDPI = this.pageRefineInfo.vUserDPI;
            this.savedPageRefineInfo.hDevDPI = this.pageRefineInfo.hDevDPI;
            this.savedPageRefineInfo.vDevDPI = this.pageRefineInfo.vDevDPI;
            this.savedPageRefineInfo.screenWidth = this.pageRefineInfo.screenWidth;
            this.savedPageRefineInfo.screenHeight = this.pageRefineInfo.screenHeight;
            this.savedPageRefineInfo.bReadMode = this.pageRefineInfo.bReadMode;
        }
        if (this.pageLoadInfo != null) {
            this.savedPageLoadInfo = new PageLoadInfo(this, objArr == true ? 1 : 0);
            this.savedPageLoadInfo.command = this.pageLoadInfo.command;
            this.savedPageLoadInfo.pageNum = this.pageLoadInfo.pageNum;
            this.savedPageLoadInfo.hUserDPI = this.pageLoadInfo.hUserDPI;
            this.savedPageLoadInfo.vUserDPI = this.pageLoadInfo.vUserDPI;
            this.savedPageLoadInfo.hDevDPI = this.pageLoadInfo.hDevDPI;
            this.savedPageLoadInfo.vDevDPI = this.pageLoadInfo.vDevDPI;
            this.savedPageLoadInfo.screenWidth = this.pageLoadInfo.screenWidth;
            this.savedPageLoadInfo.screenHeight = this.pageLoadInfo.screenHeight;
            this.savedPageLoadInfo.bReadMode = this.pageLoadInfo.bReadMode;
            this.savedPageLoadInfo.bBlockPage = this.pageLoadInfo.bBlockPage;
        }
        this.savedPdfObserver = this.parentPdfObserver;
        this.parentPdfObserver = pDFObserver;
    }

    public void pauseLoading() {
        pauseLoading(this.parentPdfObserver);
    }

    public void resumeLoading() {
        this.parentPdfObserver = this.savedPdfObserver;
        if (this.savedPageLoadInfo != null) {
            setNewLoaderCmd(this.savedPageLoadInfo.command, this.savedPageLoadInfo.pageNum, this.savedPageLoadInfo.hUserDPI, this.savedPageLoadInfo.vUserDPI, this.savedPageLoadInfo.hDevDPI, this.savedPageLoadInfo.vDevDPI, this.savedPageLoadInfo.screenWidth, this.savedPageLoadInfo.screenHeight, this.savedPageLoadInfo.bReadMode, this.savedPageLoadInfo.bBlockPage);
            this.savedPageLoadInfo = null;
        }
        if (this.savedPageRefineInfo != null) {
            setNewRefinerCmd(this.savedPageRefineInfo.command, this.savedPageRefineInfo.pageNum, this.savedPageRefineInfo.hUserDPI, this.savedPageRefineInfo.vUserDPI, this.savedPageRefineInfo.hDevDPI, this.savedPageRefineInfo.vDevDPI, this.savedPageRefineInfo.screenWidth, this.savedPageRefineInfo.screenHeight, this.savedPageRefineInfo.bReadMode);
            this.savedPageRefineInfo = null;
        }
        if (this.savedPageBlockInfo != null) {
            setNewBlockerCmd(this.savedPageBlockInfo.command, this.savedPageBlockInfo.pageNum, this.savedPageBlockInfo.bReadMode);
            this.savedPageBlockInfo = null;
        }
    }

    private void startLoaderThread() {
        this.pageLoadInfo = new PageLoadInfo(this, null);
        this.loaderThread = new Thread() { // from class: com.cerience.reader.pdf.CpdfRender.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                int curPageNum;
                int hUserDPI;
                int vUserDPI;
                int hDevDPI;
                boolean bBlockPage;
                int[] pagesToLoad;
                EncodedImage preview;
                EncodedImage preview2;
                int pageWidth;
                int pageHeight;
                int nextPageNum;
                int priorPageNum;
                int lastLoadPageNum = 0;
                while (true) {
                    try {
                        synchronized (CpdfRender.this.pageLoadInfo) {
                            while (!CpdfRender.this.pageLoadInfo.bNewCommand) {
                                CpdfRender.this.pageLoadInfo.wait();
                            }
                            CpdfRender.this.pageLoadInfo.bNewCommand = false;
                            if (CpdfRender.this.pageLoadInfo.command != 1) {
                                if (CpdfRender.this.pageLoadInfo.command == 3) {
                                    CpdfRender.this.pageCache.clearPreviewImages();
                                    CpdfRender.this.clearThumbnailCache();
                                    CpdfRender.this.clearGlyphCaches();
                                }
                                curPageNum = CpdfRender.this.pageLoadInfo.pageNum;
                                hUserDPI = CpdfRender.this.pageLoadInfo.hUserDPI;
                                vUserDPI = CpdfRender.this.pageLoadInfo.vUserDPI;
                                hDevDPI = CpdfRender.this.pageLoadInfo.hDevDPI;
                                bBlockPage = CpdfRender.this.pageLoadInfo.bBlockPage;
                                CpdfRender.this.loadingScreenWidth = CpdfRender.this.pageLoadInfo.screenWidth;
                                CpdfRender.this.loadingScreenHeight = CpdfRender.this.pageLoadInfo.screenHeight;
                            } else {
                                return;
                            }
                            return;
                        }
                        try {
                            try {
                                try {
                                    if (curPageNum == CpdfRender.this.focusPageNum) {
                                        CpdfRender.this.reusedPageBitmapObj.setFinished(false);
                                    }
                                    if (CpdfRender.this.pageCacheSize > 0) {
                                        pagesToLoad = new int[Math.min(CpdfRender.this.maxPagesToCache, CpdfRender.this.numPages)];
                                    } else {
                                        pagesToLoad = new int[1];
                                    }
                                    pagesToLoad[0] = curPageNum;
                                    int newMinPageNum = curPageNum;
                                    int newMaxPageNum = curPageNum;
                                    int priorPageNum2 = curPageNum - 1;
                                    int nextPageNum2 = curPageNum + 1;
                                    boolean bDirectionForward = curPageNum >= lastLoadPageNum;
                                    lastLoadPageNum = curPageNum;
                                    int numPagesAhead = 0;
                                    int numPagesBehind = 0;
                                    int i = 1;
                                    int nextPageNum3 = nextPageNum2;
                                    int priorPageNum3 = priorPageNum2;
                                    while (i < pagesToLoad.length) {
                                        boolean bReadAhead = true;
                                        if (bDirectionForward) {
                                            if (i == 2 || numPagesAhead >= (numPagesBehind * 2) + 2) {
                                                bReadAhead = false;
                                            }
                                        } else {
                                            bReadAhead = false;
                                            if (numPagesBehind > numPagesAhead) {
                                                bReadAhead = true;
                                            }
                                        }
                                        if (bReadAhead) {
                                            numPagesAhead++;
                                            if (nextPageNum3 <= CpdfRender.this.numPages) {
                                                nextPageNum = nextPageNum3 + 1;
                                                pagesToLoad[i] = nextPageNum3;
                                                priorPageNum = priorPageNum3;
                                            } else {
                                                priorPageNum = priorPageNum3 - 1;
                                                pagesToLoad[i] = priorPageNum3;
                                                nextPageNum = nextPageNum3;
                                            }
                                        } else {
                                            numPagesBehind++;
                                            if (priorPageNum3 > 0) {
                                                priorPageNum = priorPageNum3 - 1;
                                                pagesToLoad[i] = priorPageNum3;
                                                nextPageNum = nextPageNum3;
                                            } else {
                                                nextPageNum = nextPageNum3 + 1;
                                                pagesToLoad[i] = nextPageNum3;
                                                priorPageNum = priorPageNum3;
                                            }
                                        }
                                        if (pagesToLoad[i] < newMinPageNum) {
                                            newMinPageNum = pagesToLoad[i];
                                        }
                                        if (pagesToLoad[i] > newMaxPageNum) {
                                            newMaxPageNum = pagesToLoad[i];
                                        }
                                        i++;
                                        nextPageNum3 = nextPageNum;
                                        priorPageNum3 = priorPageNum;
                                    }
                                    CpdfRender.this.pageCache.optimizeCache(CpdfRender.this.focusPageNum, newMinPageNum, newMaxPageNum);
                                    int pagesIndex = 0;
                                    int thumbPageNum = 0;
                                    while (true) {
                                        if ((pagesIndex >= pagesToLoad.length && thumbPageNum <= 0) || CpdfRender.this.pageLoadInfo.bNewCommand) {
                                            break;
                                        }
                                        if (thumbPageNum > 0) {
                                            setPriority(thumbPageNum == CpdfRender.this.focusPageNum ? 5 : 1);
                                            CpdfRender.this.bLoadPageCancelled = false;
                                            CpdfRender.this.loadingPageNum = thumbPageNum;
                                            if (CpdfRender.this.pageCache.optimizeCache(CpdfRender.this.focusPageNum, CpdfRender.this.pageCacheSize - 200000)) {
                                                Vector<RenderObj> objs = CpdfRender.this.pageCache.getObjs(thumbPageNum);
                                                if (objs == null && (thumbPageNum < newMinPageNum || thumbPageNum > newMaxPageNum)) {
                                                    CpdfRender.this.renderLock.lock();
                                                    try {
                                                        CpdfRender.this.doc.displayPage(CpdfRender.this.renderOut, thumbPageNum, hUserDPI, vUserDPI, 0, false, true, false);
                                                        objs = CpdfRender.this.renderOut.getObjs();
                                                        pageWidth = CpdfRender.this.renderOut.getPageWidth();
                                                        pageHeight = CpdfRender.this.renderOut.getPageHeight();
                                                        CpdfRender.this.renderLock.unlock();
                                                    } catch (Throwable th) {
                                                        CpdfRender.this.renderLock.unlock();
                                                        throw th;
                                                    }
                                                } else {
                                                    if (objs == null) {
                                                        CpdfRender.this.loadPageObjs(thumbPageNum, hUserDPI, vUserDPI);
                                                        objs = CpdfRender.this.pageCache.getObjs(thumbPageNum);
                                                    }
                                                    pageWidth = CpdfRender.this.pageCache.getPageWidth(thumbPageNum);
                                                    pageHeight = CpdfRender.this.pageCache.getPageHeight(thumbPageNum);
                                                }
                                                if (!CpdfRender.this.bLoadPageCancelled) {
                                                    CpdfRender.this.reusedThumbnailBitmapObj.adjustBitmapSize(thumbPageNum, CpdfRender.this.thumbnailBitmapSize, pageWidth, pageHeight, CpdfRender.this.colorMode);
                                                    CpdfRender.this.reusedThumbnailBitmapObj.render(objs);
                                                    Bitmap bmOrig = CpdfRender.this.reusedThumbnailBitmapObj.getPageBitmap();
                                                    Bitmap bmCopy = bmOrig.copy(Bitmap.Config.ARGB_8888, false);
                                                    CpdfRender.this.addThumbnailToCache(thumbPageNum, bmCopy);
                                                    CpdfRender.this.pdfUpdate(19, thumbPageNum);
                                                }
                                                thumbPageNum = CpdfRender.this.getNextThumbnail();
                                            }
                                        }
                                        if (pagesIndex >= pagesToLoad.length) {
                                            break;
                                        }
                                        curPageNum = pagesToLoad[pagesIndex];
                                        setPriority(curPageNum == CpdfRender.this.focusPageNum ? 5 : 1);
                                        CpdfRender.this.loadingPageNum = curPageNum;
                                        if (CpdfRender.this.pageCache.getPageError(curPageNum)) {
                                            if (curPageNum == CpdfRender.this.focusPageNum) {
                                                CpdfRender.this.pdfUpdate(5, 0);
                                            }
                                        } else {
                                            CpdfRender.this.bLoadPageCancelled = false;
                                            int free = CpdfRender.this.pageCacheSize - CpdfRender.this.pageCache.getTotalSize();
                                            boolean bLoadObjs = false;
                                            if (curPageNum != CpdfRender.this.focusPageNum && free <= CpdfRender.DEF_PREVIEWBITMAPSIZE) {
                                                if (CpdfRender.this.pageCache.getObjs(curPageNum) == null) {
                                                    int numPagesInCache = CpdfRender.this.pageCache.getNumPagesInCache();
                                                    if (numPagesInCache >= pagesIndex + 1) {
                                                        bLoadObjs = true;
                                                    }
                                                }
                                            } else {
                                                bLoadObjs = true;
                                            }
                                            if (bLoadObjs) {
                                                boolean bOptimized = CpdfRender.this.pageCache.optimizeCache(CpdfRender.this.focusPageNum, CpdfRender.this.pageCacheSize - 200000);
                                                if (bOptimized || curPageNum == CpdfRender.this.focusPageNum) {
                                                    if (CpdfRender.this.pageCache.getObjs(curPageNum) != null) {
                                                        if (CpdfRender.this.pageCache.getScreenWidth(curPageNum) != CpdfRender.this.loadingScreenWidth || CpdfRender.this.pageCache.getScreenHeight(curPageNum) != CpdfRender.this.loadingScreenHeight) {
                                                            CpdfRender.this.loadPageImages(curPageNum, hUserDPI, hDevDPI, CpdfRender.this.loadingScreenWidth, CpdfRender.this.loadingScreenHeight);
                                                            CpdfRender.this.pdfUpdate(9, curPageNum);
                                                        }
                                                    } else {
                                                        CpdfRender.this.loadPageObjs(curPageNum, hUserDPI, vUserDPI);
                                                        CpdfRender.this.pdfUpdate(7, curPageNum);
                                                    }
                                                    CpdfRender.this.pageCache.setScreenWidth(CpdfRender.this.loadingScreenWidth, curPageNum);
                                                    CpdfRender.this.pageCache.setScreenHeight(CpdfRender.this.loadingScreenHeight, curPageNum);
                                                    if (!CpdfRender.this.bLoadPageCancelled && curPageNum == CpdfRender.this.focusPageNum && bBlockPage && CpdfRender.this.loadPageBlocks(curPageNum)) {
                                                        CpdfRender.this.pdfUpdate(10, curPageNum);
                                                        if (!CpdfRender.this.bLoadPageCancelled && curPageNum == CpdfRender.this.focusPageNum) {
                                                            CpdfRender.this.loadPageLinks(curPageNum);
                                                        }
                                                    }
                                                }
                                                if (!CpdfRender.this.bLoadPageCancelled && curPageNum == CpdfRender.this.focusPageNum) {
                                                    CpdfRender.this.pdfUpdate(15, curPageNum);
                                                    if (CpdfRender.this.isBitmapCacheEnabled()) {
                                                        if (!CpdfRender.this.getDrawWithBitmap(curPageNum) && !CpdfRender.this.getUseBitmapForProgress()) {
                                                            CpdfRender.this.reusedPageBitmapObj.adjustBitmapSize(curPageNum, CpdfRender.this.previewBitmapSize, CpdfRender.this.pageCache.getPageWidth(curPageNum), CpdfRender.this.pageCache.getPageHeight(curPageNum), CpdfRender.this.colorMode);
                                                            CpdfRender.this.reusedPageBitmapObj.render(CpdfRender.this.pageCache.getObjs(curPageNum));
                                                            CpdfRender.this.reusedPageBitmapObj.setFinished(true);
                                                        }
                                                        if (CpdfRender.this.reusedPageBitmapObj.isFinished() && curPageNum == CpdfRender.this.reusedPageBitmapObj.getPageNum() && CpdfRender.this.pageCacheSize > 0 && ((preview2 = CpdfRender.this.pageCache.getPreviewImage(curPageNum)) == null || !preview2.getColorMode().equals(CpdfRender.this.colorMode))) {
                                                            CpdfRender.this.pageCache.setPreviewImage(new EncodedImage(CpdfRender.this.reusedPageBitmapObj.getPageBitmap(), Bitmap.CompressFormat.PNG, CpdfRender.PREVIEW_QUALITY, CpdfRender.this.reusedPageBitmapObj.getWidth(), CpdfRender.this.reusedPageBitmapObj.getHeight(), 1, 1, false), CpdfRender.this.reusedPageBitmapObj.getColorMode(), curPageNum);
                                                        }
                                                    }
                                                }
                                                if (!CpdfRender.this.bLoadPageCancelled && CpdfRender.this.isBitmapCacheEnabled() && CpdfRender.this.pageCacheSize > 0 && ((preview = CpdfRender.this.pageCache.getPreviewImage(curPageNum)) == null || !preview.getColorMode().equals(CpdfRender.this.colorMode))) {
                                                    CpdfRender.this.reusedPageBitmapObj.adjustBitmapSize(curPageNum, CpdfRender.this.previewBitmapSize, CpdfRender.this.pageCache.getPageWidth(curPageNum), CpdfRender.this.pageCache.getPageHeight(curPageNum), CpdfRender.this.colorMode);
                                                    CpdfRender.this.reusedPageBitmapObj.render(CpdfRender.this.pageCache.getObjs(curPageNum));
                                                    EncodedImage preview3 = new EncodedImage(CpdfRender.this.reusedPageBitmapObj.getPageBitmap(), Bitmap.CompressFormat.PNG, CpdfRender.PREVIEW_QUALITY, CpdfRender.this.reusedPageBitmapObj.getWidth(), CpdfRender.this.reusedPageBitmapObj.getHeight(), 1, 1, false);
                                                    CpdfRender.this.pageCache.setPreviewImage(preview3, CpdfRender.this.reusedPageBitmapObj.getColorMode(), curPageNum);
                                                    if (curPageNum != CpdfRender.this.focusPageNum) {
                                                        CpdfRender.this.pdfUpdate(16, curPageNum);
                                                    }
                                                }
                                            }
                                        }
                                        CpdfRender.this.loadingPageNum = 0;
                                        pagesIndex++;
                                        if (pagesIndex > 1 || pagesIndex == pagesToLoad.length) {
                                            thumbPageNum = CpdfRender.this.getNextThumbnail();
                                        }
                                    }
                                } catch (Error e) {
                                    CpdfRender.this.pdfUpdate(5, 0);
                                    CpdfRender.this.pageCache.setPageError(curPageNum);
                                    CpdfRender.this.loadingPageNum = 0;
                                }
                            } catch (Exception e2) {
                                CpdfRender.this.pdfUpdate(5, 0);
                                CpdfRender.this.pageCache.setPageError(curPageNum);
                                CpdfRender.this.loadingPageNum = 0;
                            }
                        } catch (OutOfMemoryError e3) {
                            CpdfRender.this.pdfUpdate(14, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.loadingPageNum = 0;
                        }
                    } catch (Exception e4) {
                        return;
                    }
                }
            }
        };
        this.loaderThread.setPriority(5);
        this.loaderThread.start();
    }

    private void setNewLoaderCmd(int commandA, int pageNumA, int hUserDPIA, int vUserDPIA, int hDevDPIA, int vDevDPIA, int screenWidthA, int screenHeightA, boolean bReadModeA, boolean bBlockPageA) {
        if (this.loaderThread == null && commandA != 1) {
            startLoaderThread();
        }
        if (commandA == 2) {
            if (pageNumA != this.loadingPageNum) {
                if (this.pageCache.getObjs(pageNumA) == null) {
                    this.bLoadPageCancelled = true;
                } else if ((this.pageCache.getBlocker(pageNumA) == null && bBlockPageA) || this.pageCache.getDrawWithBitmap(this.loadingPageNum)) {
                    this.bLoadPageCancelled = true;
                }
            }
        } else if (commandA == 1 || commandA == 3) {
            this.bLoadPageCancelled = true;
        }
        this.focusPageNum = pageNumA;
        synchronized (this.pageLoadInfo) {
            this.pageLoadInfo.bNewCommand = true;
            this.pageLoadInfo.command = commandA;
            this.pageLoadInfo.pageNum = pageNumA;
            this.pageLoadInfo.hUserDPI = hUserDPIA;
            this.pageLoadInfo.vUserDPI = vUserDPIA;
            this.pageLoadInfo.hDevDPI = hDevDPIA;
            this.pageLoadInfo.vDevDPI = vDevDPIA;
            this.pageLoadInfo.screenWidth = screenWidthA;
            this.pageLoadInfo.screenHeight = screenHeightA;
            this.pageLoadInfo.bReadMode = bReadModeA;
            this.pageLoadInfo.bBlockPage = bBlockPageA;
            this.pageLoadInfo.notify();
        }
    }

    private void stopLoaderThread() {
        if (this.loaderThread != null) {
            setNewLoaderCmd(1, 0, 0, 0, 0, 0, 0, 0, false, false);
            try {
                this.loaderThread.join();
            } catch (InterruptedException e) {
            }
            this.loaderThread = null;
        }
    }

    private void startRefinerThread() {
        this.pageRefineInfo = new PageRefineInfo(this, null);
        this.refinerThread = new Thread() { // from class: com.cerience.reader.pdf.CpdfRender.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                int command;
                int curPageNum;
                int hUserDPI;
                int hDevDPI;
                int screenWidth;
                int screenHeight;
                while (true) {
                    try {
                        synchronized (CpdfRender.this.pageRefineInfo) {
                            while (!CpdfRender.this.pageRefineInfo.bNewCommand) {
                                try {
                                    CpdfRender.this.pageRefineInfo.wait();
                                } catch (Throwable th) {
                                    throw th;
                                }
                            }
                            CpdfRender.this.pageRefineInfo.bNewCommand = false;
                            if (CpdfRender.this.pageRefineInfo.command != 1) {
                                command = CpdfRender.this.pageRefineInfo.command;
                                curPageNum = CpdfRender.this.pageRefineInfo.pageNum;
                                hUserDPI = CpdfRender.this.pageRefineInfo.hUserDPI;
                                hDevDPI = CpdfRender.this.pageRefineInfo.hDevDPI;
                                screenWidth = CpdfRender.this.pageRefineInfo.screenWidth;
                                screenHeight = CpdfRender.this.pageRefineInfo.screenHeight;
                            } else {
                                return;
                            }
                            return;
                        }
                        try {
                            try {
                                CpdfRender.this.refiningPageNum = curPageNum;
                                if (command == 3 && CpdfRender.this.pageCache.getObjs(CpdfRender.this.refiningPageNum) != null) {
                                    CpdfRender.this.bRefinePageCancelled = false;
                                    boolean refinedAtLeastOneImage = CpdfRender.this.loadPageImages(curPageNum, hUserDPI, hDevDPI, screenWidth, screenHeight);
                                    if (refinedAtLeastOneImage) {
                                        CpdfRender.this.pdfUpdate(9, curPageNum);
                                    }
                                }
                            } catch (Exception e) {
                                CpdfRender.this.pdfUpdate(5, 0);
                                CpdfRender.this.pageCache.setPageError(curPageNum);
                                CpdfRender.this.refiningPageNum = 0;
                            }
                        } catch (OutOfMemoryError e2) {
                            CpdfRender.this.pdfUpdate(14, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.refiningPageNum = 0;
                        } catch (Error e3) {
                            CpdfRender.this.pdfUpdate(5, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.refiningPageNum = 0;
                        }
                    } catch (Exception e4) {
                        return;
                    }
                }
            }
        };
        this.refinerThread.setPriority(5);
        this.refinerThread.start();
    }

    private void setNewRefinerCmd(int commandA, int pageNumA, int hUserDPIA, int vUserDPIA, int hDevDPIA, int vDevDPIA, int screenWidthA, int screenHeightA, boolean bReadModeA) {
        if (this.refinerThread == null && commandA != 1) {
            startRefinerThread();
        }
        if (commandA == 1) {
            this.bRefinePageCancelled = true;
        } else if (commandA == 2) {
            if (pageNumA != this.refiningPageNum) {
                this.bRefinePageCancelled = true;
            }
        } else if (commandA == 3 && pageNumA != this.refiningPageNum) {
            this.bRefinePageCancelled = true;
        }
        synchronized (this.pageRefineInfo) {
            this.pageRefineInfo.bNewCommand = true;
            this.pageRefineInfo.command = commandA;
            this.pageRefineInfo.pageNum = pageNumA;
            this.pageRefineInfo.hUserDPI = hUserDPIA;
            this.pageRefineInfo.vUserDPI = vUserDPIA;
            this.pageRefineInfo.hDevDPI = hDevDPIA;
            this.pageRefineInfo.vDevDPI = vDevDPIA;
            this.pageRefineInfo.screenWidth = screenWidthA;
            this.pageRefineInfo.screenHeight = screenHeightA;
            this.pageRefineInfo.bReadMode = bReadModeA;
            this.pageRefineInfo.notify();
        }
    }

    private void stopRefinerThread() {
        if (this.refinerThread != null) {
            setNewRefinerCmd(1, 0, 0, 0, 0, 0, 0, 0, false);
            try {
                this.refinerThread.join();
            } catch (InterruptedException e) {
            }
            this.refinerThread = null;
        }
    }

    private void startBlockerThread() {
        this.pageBlockInfo = new PageBlockInfo(this, null);
        this.blockerThread = new Thread() { // from class: com.cerience.reader.pdf.CpdfRender.3
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                int command;
                int curPageNum;
                while (true) {
                    try {
                        synchronized (CpdfRender.this.pageBlockInfo) {
                            while (!CpdfRender.this.pageBlockInfo.bNewCommand) {
                                try {
                                    CpdfRender.this.pageBlockInfo.wait();
                                } catch (Throwable th) {
                                    throw th;
                                }
                            }
                            CpdfRender.this.pageBlockInfo.bNewCommand = false;
                            if (CpdfRender.this.pageBlockInfo.command != 1) {
                                command = CpdfRender.this.pageBlockInfo.command;
                                curPageNum = CpdfRender.this.pageBlockInfo.pageNum;
                            } else {
                                return;
                            }
                            return;
                        }
                        try {
                            CpdfRender.this.blockingPageNum = curPageNum;
                            if (command == 3 && CpdfRender.this.pageCache.getObjs(CpdfRender.this.blockingPageNum) != null) {
                                CpdfRender.this.bBlockPageCancelled = false;
                                if (CpdfRender.this.loadPageBlocks(curPageNum)) {
                                    CpdfRender.this.pdfUpdate(10, curPageNum);
                                }
                                if (!CpdfRender.this.bBlockPageCancelled && curPageNum == CpdfRender.this.focusPageNum) {
                                    CpdfRender.this.loadPageLinks(curPageNum);
                                }
                            }
                        } catch (OutOfMemoryError e) {
                            CpdfRender.this.pdfUpdate(14, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.blockingPageNum = 0;
                        } catch (Error e2) {
                            CpdfRender.this.pdfUpdate(5, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.blockingPageNum = 0;
                        } catch (Exception e3) {
                            CpdfRender.this.pdfUpdate(5, 0);
                            CpdfRender.this.pageCache.setPageError(curPageNum);
                            CpdfRender.this.blockingPageNum = 0;
                        }
                    } catch (Exception e4) {
                        return;
                    }
                }
            }
        };
        this.blockerThread.setPriority(5);
        this.blockerThread.start();
    }

    private void setNewBlockerCmd(int commandA, int pageNumA, boolean bReadModeA) {
        if (this.blockerThread == null && commandA != 1) {
            startBlockerThread();
        }
        if (commandA == 1) {
            this.bBlockPageCancelled = true;
        } else if (commandA == 2) {
            if (pageNumA != this.blockingPageNum) {
                this.bBlockPageCancelled = true;
            }
        } else if (commandA == 3 && pageNumA != this.blockingPageNum) {
            this.bBlockPageCancelled = true;
        }
        synchronized (this.pageBlockInfo) {
            this.pageBlockInfo.bNewCommand = true;
            this.pageBlockInfo.command = commandA;
            this.pageBlockInfo.pageNum = pageNumA;
            this.pageBlockInfo.bReadMode = bReadModeA;
            this.pageBlockInfo.notify();
        }
    }

    public int setPriority(int priority) {
        int oldPriority = 5;
        if (this.loaderThread != null) {
            oldPriority = this.loaderThread.getPriority();
            this.loaderThread.setPriority(priority);
        }
        if (this.blockerThread != null) {
            this.blockerThread.setPriority(priority);
        }
        if (this.refinerThread != null) {
            this.refinerThread.setPriority(priority);
        }
        return oldPriority;
    }

    private void stopBlockerThread() {
        if (this.blockerThread != null) {
            setNewBlockerCmd(1, 0, false);
            try {
                this.blockerThread.join();
            } catch (InterruptedException e) {
            }
            this.blockerThread = null;
        }
    }

    @Override // com.cerience.reader.pdf.CpdfCommon
    public void close() {
        stopLoaderThread();
        stopRefinerThread();
        stopBlockerThread();
        super.close();
        clearFontObjCache();
        if (this.pageCache != null) {
            this.pageCache.clearPages();
        }
        if (this.annotList != null) {
            this.annotList.clear();
        }
        if (this.renderOut != null) {
            this.renderOut.close();
            this.renderOut = null;
        }
        this.annotList = null;
        this.colorMode = null;
        this.pageCache = null;
        this.pageLoadInfo = null;
        this.pageBlockInfo = null;
        this.pageRefineInfo = null;
        this.reusedPageBitmapObj = null;
    }

    public void clearFontObjCache() {
        if (this.fontObjCache != null) {
            clearGlyphCaches();
            this.fontObjCache.clear();
            this.fontObjCache = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearGlyphCaches() {
        if (this.fontObjCache != null) {
            Enumeration<WeakReference<FontObj>> en = this.fontObjCache.elements();
            while (en.hasMoreElements()) {
                WeakReference<FontObj> ref = en.nextElement();
                FontObj fontObj = ref.get();
                if (fontObj != null) {
                    fontObj.clearGlyphCache();
                }
            }
        }
    }

    public FontObj fontObjCacheGet(int key) {
        WeakReference<FontObj> ref = this.fontObjCache.get(Integer.valueOf(key));
        if (ref == null) {
            return null;
        }
        FontObj obj = ref.get();
        return obj;
    }

    public FontObj fontObjCacheGet(String name) {
        for (WeakReference<FontObj> obj : this.fontObjCache.values()) {
            FontObj fontObj = obj.get();
            if (fontObj != null && fontObj.gfxFont != null && fontObj.gfxFont.rsrcName.equals(name)) {
                return fontObj;
            }
        }
        return null;
    }

    public Vector<FontObj> fontObjCacheGetAll() {
        Vector<FontObj> fontObjs = new Vector<>();
        for (WeakReference<FontObj> obj : this.fontObjCache.values()) {
            FontObj fontObj = obj.get();
            if (fontObj != null) {
                fontObjs.add(fontObj);
            }
        }
        return fontObjs;
    }

    public void fontObjCachePut(int key, FontObj obj) {
        WeakReference<FontObj> ref = new WeakReference<>(obj);
        this.fontObjCache.put(Integer.valueOf(key), ref);
    }

    public PdfAnnotList getAnnotList() {
        return this.annotList;
    }

    public PdfForm getForm() {
        return this.pdfForm;
    }

    public int getCachedNumPages() {
        return this.numPages;
    }

    public int getPageCacheSize() {
        return this.pageCacheSize;
    }

    public boolean isFocusPage(int pageNumA) {
        return pageNumA == this.focusPageNum;
    }

    public int getLoadingPageNum() {
        return this.loadingPageNum;
    }

    public XYDimension getPageDimensions(int pageNum, int hDPI, int vDPI) {
        XYDimension pageDims = new XYDimension(2550, 3300);
        try {
            pageDims.width = (int) (((((long) getPageWidth(pageNum)) * ((long) hDPI)) / 72) / 100);
            pageDims.height = (int) (((((long) getPageHeight(pageNum)) * ((long) vDPI)) / 72) / 100);
            int pageRotation = getPageRotation(pageNum);
            if (pageRotation == 90 || pageRotation == 270) {
                int temp = pageDims.width;
                pageDims.width = pageDims.height;
                pageDims.height = temp;
            }
        } catch (BadPageNumException e) {
            System.err.println("BadPageNumException");
        } catch (NullPointerException e2) {
            System.err.println("NullPointerException");
        }
        return pageDims;
    }

    public boolean getUseBitmapForProgress() {
        return isBitmapCacheEnabled();
    }

    public boolean getDrawWithBitmap(int pageNumA) {
        return this.pageCache.getDrawWithBitmap(pageNumA);
    }

    public void setDrawWithBitmap(int pageNumA) {
        this.pageCache.setDrawWithBitmap(pageNumA);
    }

    public int getPreviewBitmapSize() {
        return this.previewBitmapSize;
    }

    public int getPageBitmapSize() {
        return this.pageBitmapSize;
    }

    public void setLoadPageCancelled(int pageNumA) {
        if (pageNumA > 0 && Arrays.binarySearch(this.thumbnailArray, pageNumA) >= 0 && !this.thumbnailIgnoreList.contains(Integer.valueOf(pageNumA))) {
            this.thumbnailIgnoreList.add(Integer.valueOf(pageNumA));
        }
        this.bLoadPageCancelled = true;
    }

    public Bitmap getPageBitmap(int pageNumA) {
        Bitmap bm;
        if (this.pageCache != null) {
            EncodedImage preview = this.pageCache.getPreviewImage(pageNumA);
            if (preview != null && !this.colorMode.equals(preview.getColorMode())) {
                preview = null;
            }
            if (preview == null || (bm = preview.getBitmap()) == null) {
                PageBitmapObj pageBitmapObj = null;
                if (this.focusPageNum == pageNumA && this.reusedPageBitmapObj.getPageNum() == pageNumA && this.colorMode.equals(this.reusedPageBitmapObj.getColorMode())) {
                    pageBitmapObj = this.reusedPageBitmapObj;
                }
                if (pageBitmapObj != null) {
                    return pageBitmapObj.getPageBitmap();
                }
            } else {
                return bm;
            }
        }
        return null;
    }

    public PageBitmapObj getPageBitmapObj() {
        return this.reusedPageBitmapObj;
    }

    public ColorMode getColorMode() {
        return this.colorMode;
    }

    public void setColorMode(ColorMode colorModeA) {
        this.colorMode = colorModeA;
        setNewLoaderCmd(3, this.pageLoadInfo.pageNum, this.pageLoadInfo.hUserDPI, this.pageLoadInfo.vUserDPI, this.pageLoadInfo.hDevDPI, this.pageLoadInfo.vDevDPI, this.pageLoadInfo.screenWidth, this.pageLoadInfo.screenHeight, this.pageLoadInfo.bReadMode, this.pageLoadInfo.bBlockPage);
    }

    public RenderOutputDev getRenderOutputDev() {
        return this.renderOut;
    }

    public void addToCache(ImageObj imageObj, PDFObserver pdfObserver) {
        if (!this.pageCache.getDrawWithBitmap(this.loadingPageNum)) {
            this.pageCache.addToCache(imageObj, this.loadingPageNum, this.loadingPageNum == this.focusPageNum, pdfObserver);
        }
    }

    boolean optimizeCache(int loadingObjsSize) {
        if (this.loadingPageNum == this.focusPageNum) {
            this.pageCache.optimizeCache(this.focusPageNum, 0);
            return true;
        }
        this.pageCache.optimizeCache(this.focusPageNum, (this.pageCacheSize - loadingObjsSize) - DEF_PREVIEWBITMAPSIZE);
        int size = this.pageCache.getTotalSize();
        if (size <= (this.pageCacheSize - loadingObjsSize) - DEF_PREVIEWBITMAPSIZE) {
            return true;
        }
        return false;
    }

    public LinkDest findDest(String name) {
        return this.doc.findDest(name);
    }

    public int findPage(PDFRef ref) {
        return this.doc.findPage(ref);
    }

    public Page getPage(int pageNum) {
        return this.doc.getCatalog().getPage(pageNum);
    }

    public Vector<RenderObj> getObjs(int pageNum) {
        Vector<RenderObj> objs = this.pageCache.getObjs(pageNum);
        if (objs == null && pageNum == this.loadingPageNum) {
            return this.renderOut.getObjs();
        }
        return objs;
    }

    public void recycleObjs() {
        if (this.pageCache != null) {
            this.pageCache.clearPages();
        }
    }

    public void cleanObjCache() {
        Hashtable<Integer, WeakReference<Object>> objCache = this.doc.getXRef().getObjCache();
        Set<Map.Entry<Integer, WeakReference<Object>>> set = objCache.entrySet();
        Iterator<Map.Entry<Integer, WeakReference<Object>>> iterator = set.iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, WeakReference<Object>> entry = iterator.next();
            WeakReference<Object> ref = entry.getValue();
            Object obj = ref.get();
            if (obj != null && ((obj instanceof PDFStream) || (obj instanceof GfxColorSpace))) {
                iterator.remove();
            }
        }
        this.doc.getXRef().colorMapCacheClear();
    }

    public Vector<OutlineItem> getOutline() {
        return this.doc.getOutline().getItems();
    }

    public Links getLinks() {
        return this.doc.getLinks(this.focusPageNum);
    }

    public long getFileSize() {
        return this.doc.getFileSize();
    }

    public boolean isPageBlank(int pageNum) {
        return this.pageCache.getPageBlank(pageNum) && !this.annotList.hasAnnotObjs(pageNum);
    }

    public boolean isPageCached(int pageNum) {
        return this.pageCache.isPageCached(pageNum);
    }

    public boolean isPageError(int pageNum) {
        return this.pageCache.getPageError(pageNum);
    }

    public boolean isLoadingTextOnly() {
        return this.loadPageTextThread != null && this.loadPageTextThread == Thread.currentThread();
    }

    public boolean isBitmapCacheEnabled() {
        return this.bitmapCacheEnabled;
    }

    public boolean hasCTM(int pageNum) {
        float[] ctm = this.pageCache.getDefCTM(pageNum);
        return (ctm[0] == 0.0f && ctm[1] == 0.0f && ctm[2] == 0.0f && ctm[3] == 0.0f && ctm[4] == 0.0f && ctm[5] == 0.0f) ? false : true;
    }

    public boolean allowAnnotationEdits() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (PdfAnnotList.isEnabled()) {
            return this.doc.okToAddNotes(false);
        }
        return false;
    }

    public boolean allowFormFieldEdits() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (PdfAnnotList.isEnabled() && !isUnsupportedXfa()) {
            return this.doc.okToFillForms(false);
        }
        return false;
    }

    public boolean isUnsupportedXfa() {
        return this.pdfForm != null && this.pdfForm.hasXfa() && Build.VERSION.SDK_INT < 8;
    }

    public boolean okToAddNotes() {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        if (PdfAnnotList.isEnabled()) {
            return this.doc.okToAddNotes(false);
        }
        return false;
    }

    public void enableLinks(boolean enable) {
        Blocker.setLinksEnabled(enable);
    }

    public void enableAnnotations(boolean enable) {
        PdfAnnotList.setEnabled(enable);
    }

    public Object getInfoStringNF(String field) {
        if (this.doc == null) {
            throw new NullPointerException();
        }
        Object obj = this.doc.getDocInfo();
        if (!(obj instanceof PDFDict)) {
            return null;
        }
        PDFDict info = (PDFDict) obj;
        Object val = info.lookupNF(Account.DIR_ROOT + field);
        if (val instanceof PDFString) {
            String s = ((PDFString) val).getString();
            StringBuffer sBuf = new StringBuffer();
            if (s.startsWith("þÿ")) {
                for (int i = 2; i < s.length() - 1; i += 2) {
                    sBuf.append((char) (((s.charAt(i) & 255) << 8) | (s.charAt(i + 1) & 255)));
                }
            } else {
                for (int i2 = 0; i2 < s.length(); i2++) {
                    sBuf.append((char) PDFDocEncoding.enc[s.charAt(i2) & 255]);
                }
            }
            return sBuf.toString();
        }
        if (val instanceof PDFRef) {
            return val;
        }
        return null;
    }

    public Vector<PageRect> makeSearchRects(String searchStr, boolean caseSensitive, boolean wordOnly, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.makeSearchRects(searchStr, caseSensitive, wordOnly, readMode);
        }
        return null;
    }

    public Blocker getBlocker(int pageNum) {
        return this.pageCache.getBlocker(pageNum);
    }

    public String getPageText(int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.makeCharValArray();
        }
        return null;
    }

    public Vector<ReflowBlockObj> getReflowBlocks(int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getReflowBlocks();
        }
        return null;
    }

    public Vector<ReflowBlockObj> getReflowAnnotationBlocks(int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getReflowAnnotationBlocks();
        }
        return null;
    }

    public Vector<PageRect> getLinkRects(boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getLinkRects(pageNum, readMode);
        }
        return null;
    }

    public XYPoint getReflowPoint(int x, int y, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        return pb != null ? pb.getReflowPoint(x, y) : new XYPoint();
    }

    public XYPoint getScrollOffset(XYPoint point, int pageNum, boolean readMode) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        return pb != null ? pb.getReflowPoint(point.f164x, point.f165y) : new XYPoint();
    }

    public XYPoint getScrollOffset(ObjRange range, int pageNum, boolean readMode) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        return pb != null ? pb.getScrollOffset(range, readMode) : new XYPoint();
    }

    public BlockObj getBlockObjFromPoint(Point pt, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getBlockObjFromPoint(pt, readMode);
        }
        return null;
    }

    public BlockObj getImageBlockObjFromPoint(Point pt, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getImageBlockObjFromPoint(pt, readMode);
        }
        return null;
    }

    public ObjRange getObjRangeFromPoints(Point pt1, Point pt2, boolean allInsiders, boolean readMode, boolean singleLine, boolean singleWord, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getObjRangeFromPoints(pt1, pt2, allInsiders, readMode, singleLine, singleWord);
        }
        return null;
    }

    public PageRect getPageRectFromObjRange(ObjRange range, boolean includeText, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getPageRectFromObjRange(range, includeText, readMode);
        }
        return null;
    }

    public PageRect getPageRectFromImageRects(Vector<XYRect> xyRects, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getPageRectFromImageRects(xyRects, readMode);
        }
        return null;
    }

    public PageRect getPageRectFromTextRects(Vector<XYRect> xyRects, boolean includeText, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.getPageRectFromTextRects(xyRects, includeText, readMode);
        }
        return null;
    }

    public boolean isTextAtPoint(Point pt, boolean readMode, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.isTextAtPoint(pt, readMode);
        }
        return false;
    }

    public XYPoint cvtUserToDev(float ux, float uy, int pageNum) {
        float[] defCTM = this.pageCache.getDefCTM(pageNum);
        return new XYPoint((int) (((double) ((defCTM[0] * ux) + (defCTM[2] * uy) + defCTM[4])) + 0.5d), (int) (((double) ((defCTM[1] * ux) + (defCTM[3] * uy) + defCTM[5])) + 0.5d));
    }

    public PointF cvtUserToDevF(float ux, float uy, int pageNum) {
        float[] defCTM = this.pageCache.getDefCTM(pageNum);
        return new PointF((defCTM[0] * ux) + (defCTM[2] * uy) + defCTM[4], (defCTM[1] * ux) + (defCTM[3] * uy) + defCTM[5]);
    }

    public PointF cvtDevToUserF(float ux, float uy, int pageNum) {
        float[] defICTM = getInverseCTM(pageNum);
        return new PointF((defICTM[0] * ux) + (defICTM[2] * uy) + defICTM[4], (defICTM[1] * ux) + (defICTM[3] * uy) + defICTM[5]);
    }

    public XYPoint cvtDevToScaledUser(int dx, int dy, int pageNum) {
        float[] defICTM = getInverseCTM(pageNum);
        float fx = dx;
        float fy = dy;
        float x = (defICTM[0] * fx) + (defICTM[2] * fy) + defICTM[4];
        float y = (defICTM[1] * fx) + (defICTM[3] * fy) + defICTM[5];
        return new XYPoint((int) (x * 100.0f), (int) (100.0f * y));
    }

    public XYPoint cvtScaledUserToDev(int ux, int uy, int pageNum) {
        float[] defCTM = this.pageCache.getDefCTM(pageNum);
        float fx = ux / 100.0f;
        float fy = uy / 100.0f;
        return new XYPoint((int) ((defCTM[0] * fx) + (defCTM[2] * fy) + defCTM[4] + 0.5f), (int) ((defCTM[1] * fx) + (defCTM[3] * fy) + defCTM[5] + 0.5f));
    }

    private float[] getInverseCTM(int pageNum) {
        float[] defCTM = this.pageCache.getDefCTM(pageNum);
        float det = 1.0f / ((defCTM[0] * defCTM[3]) - (defCTM[1] * defCTM[2]));
        float[] defICTM = {defCTM[3] * det, (-defCTM[1]) * det, (-defCTM[2]) * det, defCTM[0] * det, ((defCTM[2] * defCTM[5]) - (defCTM[3] * defCTM[4])) * det, ((defCTM[1] * defCTM[4]) - (defCTM[0] * defCTM[5])) * det};
        return defICTM;
    }

    public void loadFile(String pdfFileName, String password, PDFObserver pdfObserverA) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        this.parentPdfObserver = pdfObserverA;
        this.doc = null;
        this.doc = new PDFDoc(pdfFileName, password, password, this);
        if (!pdfCancelled()) {
            this.numPages = this.doc.getNumPages();
            this.pageCache = new PageCache(this);
            this.annotList = new PdfAnnotList(this);
            this.pdfForm = PdfForm.createInstance(this.doc.getCatalog().getAcroForm());
            pdfUpdate(3, 0);
        }
    }

    public void loadFile(RandomAccessFile fileA, String password, PDFObserver pdfObserverA) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        this.parentPdfObserver = pdfObserverA;
        this.doc = null;
        this.doc = new PDFDoc(fileA, password, password, this);
        if (!pdfCancelled()) {
            this.numPages = this.doc.getNumPages();
            this.pageCache = new PageCache(this);
            this.annotList = new PdfAnnotList(this);
            this.pdfForm = PdfForm.createInstance(this.doc.getCatalog().getAcroForm());
            pdfUpdate(3, 0);
        }
    }

    public void loadMem(byte[] buffer, String password, PDFObserver pdfObserverA) throws OpenFileException, EncryptedException, DamagedException, BadCatalogException {
        this.parentPdfObserver = pdfObserverA;
        this.doc = null;
        MemStream stream = new MemStream(buffer, 0, buffer.length, null);
        this.doc = new PDFDoc(stream, password, password, this);
        this.numPages = this.doc.getNumPages();
        this.pageCache = new PageCache(this);
        this.annotList = new PdfAnnotList(this);
        this.pdfForm = PdfForm.createInstance(this.doc.getCatalog().getAcroForm());
        pdfUpdate(3, 0);
    }

    public void setPdfObserver(PDFObserver pdfObserverA) {
        this.parentPdfObserver = pdfObserverA;
    }

    public void loadPdfPage(int curPageNumA, int hUserDPI, int vUserDPI, int hDevDPI, int vDevDPI, int screenWidth, int screenHeight, boolean bReadModeA, boolean bBlockPageA) {
        setNewLoaderCmd(2, curPageNumA, hUserDPI, vUserDPI, hDevDPI, vDevDPI, screenWidth, screenHeight, bReadModeA, bBlockPageA);
        setNewRefinerCmd(2, curPageNumA, hUserDPI, vUserDPI, hDevDPI, vDevDPI, screenWidth, screenHeight, bReadModeA);
        setNewBlockerCmd(2, curPageNumA, bReadModeA);
    }

    public void setPdfPageZoom(int curPageNumA, int hUserDPI, int vUserDPI, int hDevDPI, int vDevDPI, int screenWidth, int screenHeight, boolean bReadModeA) {
        setNewRefinerCmd(3, curPageNumA, hUserDPI, vUserDPI, hDevDPI, vDevDPI, screenWidth, screenHeight, bReadModeA);
    }

    public void blockPdfPage(int curPageNumA, boolean bReadModeA) {
        setNewBlockerCmd(3, curPageNumA, bReadModeA);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPageObjs(int pageNumA, int hDPI, int vDPI) {
        this.renderLock.lock();
        try {
            this.doc.displayPage(this.renderOut, pageNumA, hDPI, vDPI, 0, false, true, false);
            if (!this.bLoadPageCancelled) {
                if (!this.pageCache.getDrawWithBitmap(pageNumA)) {
                    this.pageCache.setObjs(this.renderOut.getObjs(), this.renderOut.getObjsSize(), this.renderOut.getPageWidth(), this.renderOut.getPageHeight(), pageNumA);
                } else {
                    EncodedImage pageEncImg = new EncodedImage(this.reusedPageBitmapObj.getPageBitmap(), Bitmap.CompressFormat.PNG, PREVIEW_QUALITY, this.reusedPageBitmapObj.getWidth(), this.reusedPageBitmapObj.getHeight(), 1, 1, false);
                    GfxColorSpace colorSpace = new GfxDeviceRGBColorSpace();
                    try {
                        GfxImageColorMap colorMap = new GfxImageColorMap(8, null, colorSpace);
                        EncImageObj pageEncImgObj = new EncImageObj(null, this.reusedPageBitmapObj.getWidth(), this.reusedPageBitmapObj.getHeight(), colorMap, null, false, false, 0, null, 0, 0);
                        pageEncImgObj.setEncodedImage(pageEncImg);
                        int[] ctm = {this.renderOut.getPageWidth(), 0, 0, -this.renderOut.getPageHeight(), 0, this.renderOut.getPageHeight()};
                        XYRect bbox = new XYRect(0, 0, this.renderOut.getPageWidth() / 100, this.renderOut.getPageHeight() / 100);
                        ImageObj imgObj = new ImageObj(bbox, 0.0f, 0.0f, pageEncImgObj, ctm, null, null, null);
                        Vector<RenderObj> newObjs = new Vector<>();
                        newObjs.add(imgObj);
                        this.pageCache.addToCache(imgObj, pageNumA, pageNumA == this.focusPageNum, null);
                        this.pageCache.setObjs(newObjs, 100, this.renderOut.getPageWidth(), this.renderOut.getPageHeight(), pageNumA);
                    } catch (SyntaxException e) {
                        e.printStackTrace();
                    }
                }
                this.pageCache.setDefCTM(this.renderOut.getDefCTM(), pageNumA);
                this.annotList.addPageAnnotObjs(pageNumA, this.pdfForm);
                this.renderOut.setObjs(null);
            } else {
                this.renderOut.setObjs(null);
                this.renderOut.setAnnotRenderObjs(null);
            }
            this.renderLock.unlock();
        } catch (Throwable th) {
            this.renderLock.unlock();
            throw th;
        }
    }

    public String loadPageText(int pageNum) {
        boolean interrupted = false;
        String text = null;
        try {
            this.renderLock.lockInterruptibly();
            this.loadPageTextThread = Thread.currentThread();
            this.doc.displayPage(this.renderOut, pageNum, 300, 300, 0, false, true, false);
            Vector<RenderObj> objs = this.renderOut.getObjs();
            this.loadPageTextThread = null;
            if (objs != null) {
                int w = this.renderOut.getPageWidth() / 100;
                int h = this.renderOut.getPageHeight() / 100;
                Blocker blocker = makeBlocks(objs, w, h, true);
                if (blocker != null) {
                    text = blocker.makeCharValArray();
                }
            }
        } catch (InterruptedException e) {
            interrupted = true;
        } finally {
            if (!interrupted) {
                this.renderLock.unlock();
            }
        }
        return text;
    }

    public void cleanImageCache(int pageNumA) {
        Vector<ImageObj> imageObjs = this.pageCache.getImageObjs(pageNumA);
        imageObjs.removeAllElements();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean loadPageImages(int pageNumA, int userDPI, int devDPI, int screenWidth, int screenHeight) {
        boolean loadedAtLeastOneImage = false;
        Vector<ImageObj> imageObjs = this.pageCache.getImageObjs(pageNumA);
        int numImageObjs = imageObjs.size();
        if (numImageObjs > 0) {
            int imageCount = 0;
            int startPercent = 0;
            Enumeration<ImageObj> en = imageObjs.elements();
            while (en.hasMoreElements()) {
                ImageObj imageObj = en.nextElement();
                int stopPercent = ((imageCount + 1) * 100) / numImageObjs;
                if (this.pageCache.loadImage(imageObj, this, pageNumA, userDPI, devDPI, screenWidth, screenHeight, startPercent, stopPercent)) {
                    loadedAtLeastOneImage = true;
                }
                pdfUpdate(8, stopPercent);
                if (pdfCancelled()) {
                    break;
                }
                startPercent = stopPercent;
                imageCount++;
            }
        }
        return loadedAtLeastOneImage;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPageLinks(int pageNum) {
        try {
            Blocker pageBlocker = this.pageCache.getBlocker(pageNum);
            if (pageBlocker != null) {
                pageBlocker.getPageLinks(pageNum, this);
                pdfUpdate(17, pageNum);
            }
        } catch (Throwable th) {
        }
    }

    public boolean loadPageBlocks(int pageNum) {
        Vector<RenderObj> pageObjs = this.pageCache.getObjs(pageNum);
        if (pageObjs == null) {
            return false;
        }
        int w = this.pageCache.getPageWidth(pageNum) / 100;
        int h = this.pageCache.getPageHeight(pageNum) / 100;
        Blocker pageBlocker = this.pageCache.getBlocker(pageNum);
        if (pageBlocker != null) {
            return false;
        }
        Blocker pageBlocker2 = makeBlocks(pageObjs, w, h, false);
        if (this.bLoadPageCancelled) {
            return false;
        }
        this.pageCache.setBlocker(pageBlocker2, pageNum);
        return true;
    }

    private Blocker makeBlocks(Vector<RenderObj> objs, int pageWidth, int pageHeight, boolean bTextOnly) {
        Blocker newBlocker = new Blocker(this, pageWidth, pageHeight);
        int numPaths = 0;
        int depth = 0;
        int specialBlockCount = 0;
        int specialBlockNumber = 0;
        try {
            int numObjs = objs.size();
            for (int i = 0; i < numObjs; i++) {
                RenderObj obj = objs.elementAt(i);
                if (obj instanceof TextObj) {
                    TextObj textObj = (TextObj) obj;
                    newBlocker.addTextObj(textObj, specialBlockNumber);
                } else if (obj instanceof PathObj) {
                    if (!bTextOnly && (numPaths < 500 || newBlocker.pathColls.size() < 500)) {
                        newBlocker.addPath((PathObj) obj, specialBlockNumber);
                    }
                    numPaths++;
                } else if (obj instanceof ImageObj) {
                    if (!bTextOnly) {
                        newBlocker.addImage((ImageObj) obj, specialBlockNumber);
                    }
                } else if (obj instanceof GroupObj) {
                    GroupObj groupObj = (GroupObj) obj;
                    Enumeration<RenderObj> en2 = groupObj.objs.elements();
                    while (en2.hasMoreElements()) {
                        RenderObj obj2 = en2.nextElement();
                        if (obj2 instanceof TextObj) {
                            newBlocker.addTextObj((TextObj) obj2, specialBlockNumber);
                        } else if (obj2 instanceof PathObj) {
                            if (!bTextOnly && (numPaths < 500 || newBlocker.pathColls.size() < 500)) {
                                PathObj pathObj = (PathObj) obj2;
                                if (pathObj.getBlendMode() == 0 && !pathObj.hasTransparency()) {
                                    newBlocker.addPath(pathObj, specialBlockNumber);
                                }
                            }
                            numPaths++;
                        } else if ((obj2 instanceof ImageObj) && !bTextOnly) {
                            ImageObj imageObj = (ImageObj) obj2;
                            if (imageObj.getBlendMode() == 0 && !imageObj.hasTransparency()) {
                                newBlocker.addImage(imageObj, specialBlockNumber);
                            }
                        }
                    }
                } else if (obj instanceof MarkObj) {
                    MarkObj mo = (MarkObj) obj;
                    if (mo.bFormStart) {
                        depth++;
                        if (depth == 1) {
                            specialBlockCount++;
                            specialBlockNumber = specialBlockCount;
                        }
                    } else {
                        if (depth == 1) {
                            specialBlockNumber = 0;
                        }
                        depth--;
                    }
                }
            }
            newBlocker.makeBlocks(this);
            return newBlocker;
        } catch (Exception e) {
            return null;
        }
    }

    public Vector<CharObj> makeCharObjArray(int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.makeCharObjArray();
        }
        return null;
    }

    public int makeReflowBlocks(int width, int height, int margin, int devRes, int userRes, int density, int layout, int pageNum) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            return pb.makeReflowBlocks(width, height, margin, devRes, userRes, density, layout);
        }
        return 0;
    }

    public void makeReflowAnnotationBlocks(int pageNum, int devRes, int userRes) {
        Blocker pb = this.pageCache.getBlocker(pageNum);
        if (pb != null) {
            pb.makeReflowAnnotationBlocks(pageNum, devRes, userRes);
        }
    }

    public void reopenAs(String pdfFileName) {
        this.doc.reopenAs(pdfFileName);
    }

    private static class PageCacheInfo {
        private boolean bDrawWithBitmap;
        private boolean bPageBlank;
        private boolean bPageError;
        public Blocker blocker;
        public int height;
        public Vector<RenderObj> objs;
        public int objsSize;
        private EncodedImage previewImage;
        private int screenHeight;
        private int screenWidth;
        public int width;
        private Vector<ImageObj> imageObjs = new Vector<>();
        private float[] defCTM = new float[6];

        PageCacheInfo() {
        }
    }

    private static class PageCache {
        private int maxPageNum;
        private int minPageNum;
        private PageCacheInfo[] pageCacheInfoArray;
        private CpdfRender pdfRender;
        private int totalSize = 0;

        PageCache(CpdfRender pdfRenderA) {
            this.pdfRender = pdfRenderA;
            this.pageCacheInfoArray = new PageCacheInfo[this.pdfRender.numPages + 1];
            this.totalSize += this.pdfRender.doc.getXRef().getNumObjects() * 7;
            this.totalSize += this.pdfRender.numPages * 1200;
            this.minPageNum = this.pdfRender.numPages;
            this.maxPageNum = 0;
        }

        int getTotalSize() {
            XRef xref = this.pdfRender.doc.getXRef();
            int size = this.totalSize;
            Hashtable<Integer, WeakReference<Object>> objCache = xref.getObjCache();
            Enumeration<WeakReference<Object>> en = objCache.elements();
            while (en.hasMoreElements()) {
                WeakReference<Object> ref = en.nextElement();
                Object obj = ref.get();
                if (obj != null) {
                    if (obj instanceof GfxFont) {
                        size += 10240;
                    } else if (obj instanceof FoFiBase) {
                        FoFiBase ff = (FoFiBase) obj;
                        size += ff.getSize();
                    }
                }
            }
            return size;
        }

        int getNumPagesInCache() {
            int numPages = 0;
            for (int i = this.minPageNum; i <= this.maxPageNum; i++) {
                PageCacheInfo pageCacheInfo = getPageCacheInfo(i);
                if (pageCacheInfo != null && pageCacheInfo.objsSize != 0) {
                    numPages++;
                }
            }
            return numPages;
        }

        void clearPages() {
            for (int i = this.minPageNum; i <= this.maxPageNum; i++) {
                PageCacheInfo pageCacheInfo = getPageCacheInfo(i);
                if (pageCacheInfo != null) {
                    clearPage(i);
                }
            }
        }

        void clearPreviewImages() {
            for (int i = this.minPageNum; i <= this.maxPageNum; i++) {
                PageCacheInfo pageCacheInfo = getPageCacheInfo(i);
                if (pageCacheInfo != null) {
                    clearPreviewImage(i);
                }
            }
        }

        boolean isPageCached(int pageNum) {
            if (pageNum < 1 || pageNum > this.pageCacheInfoArray.length || this.pageCacheInfoArray[pageNum] == null) {
                return false;
            }
            return getObjs(pageNum) != null;
        }

        void optimizeCache(int focusPageNumA, int minPageNumA, int maxPageNumA) {
            for (int i = this.minPageNum; i <= this.maxPageNum; i++) {
                if (!this.pdfRender.isPausedPage(i)) {
                    if (i < minPageNumA || i > maxPageNumA) {
                        PageCacheInfo pageCacheInfo = getPageCacheInfo(i);
                        if (pageCacheInfo != null) {
                            clearPage(i);
                        }
                    } else if (i != focusPageNumA) {
                        clearBlocker(i);
                    }
                }
            }
            this.minPageNum = minPageNumA;
            this.maxPageNum = maxPageNumA;
        }

        boolean optimizeCache(int focusPageNumA, int maxSizeA) {
            int distance;
            boolean bDone = false;
            int totalSize = getTotalSize();
            while (totalSize > maxSizeA && !bDone) {
                bDone = true;
                int maxDistance = 0;
                int pageToClear = 0;
                int firstPageWithObjs = focusPageNumA;
                int lastPageWithObjs = focusPageNumA;
                for (int i = this.minPageNum; i <= this.maxPageNum; i++) {
                    if (!this.pdfRender.isPausedPage(i) && this.pageCacheInfoArray[i] != null && this.pageCacheInfoArray[i].objsSize > 0) {
                        if (i - focusPageNumA >= 0) {
                            distance = i - focusPageNumA;
                        } else {
                            distance = focusPageNumA - i == 1 ? 1 : (focusPageNumA - i) * 3;
                        }
                        if (distance > maxDistance) {
                            maxDistance = distance;
                            pageToClear = i;
                        }
                        lastPageWithObjs = i;
                        if (i < firstPageWithObjs) {
                            firstPageWithObjs = i;
                        }
                    }
                }
                this.minPageNum = firstPageWithObjs;
                this.maxPageNum = lastPageWithObjs;
                if (pageToClear != 0) {
                    clearPage(pageToClear);
                    totalSize = getTotalSize();
                    bDone = false;
                }
            }
            return totalSize <= maxSizeA;
        }

        int getPageWidth(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.width;
        }

        int getPageHeight(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.height;
        }

        void clearPage(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            if (pageCacheInfo != null) {
                clearObjs(pageNum);
                clearImageObjs(pageNum);
                clearBlocker(pageNum);
                clearPreviewImage(pageNum);
            }
        }

        Vector<RenderObj> getObjs(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.objs;
        }

        void setObjs(Vector<RenderObj> objsA, int objsSizeA, int widthA, int heightA, int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            pageCacheInfo.objs = objsA;
            pageCacheInfo.objsSize = objsSizeA;
            if (objsA != null && objsSizeA == 0) {
                pageCacheInfo.bPageBlank = true;
            }
            pageCacheInfo.width = widthA;
            pageCacheInfo.height = heightA;
            this.totalSize += objsSizeA;
            if (pageNum < this.minPageNum) {
                this.minPageNum = pageNum;
            }
            if (pageNum > this.maxPageNum) {
                this.maxPageNum = pageNum;
            }
        }

        void clearObjs(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            this.pdfRender.getRenderOutputDev().recycleObjs(pageCacheInfo.objs);
            this.totalSize -= pageCacheInfo.objsSize;
            pageCacheInfo.objs = null;
            pageCacheInfo.objsSize = 0;
            pageCacheInfo.imageObjs.removeAllElements();
        }

        boolean getPageBlank(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.bPageBlank;
        }

        boolean getPageError(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.bPageError;
        }

        void setPageError(int pageNum) {
            clearObjs(pageNum);
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            pageCacheInfo.bPageError = true;
        }

        public boolean getDrawWithBitmap(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            return pageCacheInfo.bDrawWithBitmap;
        }

        public void setDrawWithBitmap(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            pageCacheInfo.bDrawWithBitmap = true;
        }

        public Vector<ImageObj> getImageObjs(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            return pageCacheInfo.imageObjs;
        }

        public int getScreenWidth(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            return pageCacheInfo.screenWidth;
        }

        public int getScreenHeight(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            return pageCacheInfo.screenHeight;
        }

        public void setScreenWidth(int screenWidthA, int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            pageCacheInfo.screenWidth = screenWidthA;
        }

        public void setScreenHeight(int screenHeightA, int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            pageCacheInfo.screenHeight = screenHeightA;
        }

        public void clearImageObjs(int pageNumA) {
            Vector<ImageObj> imageObjs = getImageObjs(pageNumA);
            Enumeration<ImageObj> en = imageObjs.elements();
            while (en.hasMoreElements()) {
                ImageObj imageObj = en.nextElement();
                imageObj.clearBitmaps();
            }
            imageObjs.removeAllElements();
        }

        public EncodedImage getPreviewImage(int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            return pageCacheInfo.previewImage;
        }

        public void setPreviewImage(EncodedImage previewA, ColorMode colorModeA, int pageNumA) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            if (pageCacheInfo.previewImage != null) {
                pageCacheInfo.previewImage.clearBitmap();
            }
            pageCacheInfo.previewImage = previewA;
            if (previewA != null) {
                previewA.setColorMode(colorModeA);
                this.totalSize += previewA.getSize();
            }
        }

        public void clearPreviewImage(int pageNumA) {
            EncodedImage preview = getPreviewImage(pageNumA);
            if (preview != null) {
                this.totalSize -= preview.getSize();
                preview.clearBitmap();
            }
            setPreviewImage(null, null, pageNumA);
        }

        float[] getDefCTM(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.defCTM;
        }

        void setDefCTM(float[] defCTMA, int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            float[] ctm = pageCacheInfo.defCTM;
            for (int i = 0; i < 6; i++) {
                ctm[i] = defCTMA[i];
            }
        }

        Blocker getBlocker(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            return pageCacheInfo.blocker;
        }

        void setBlocker(Blocker blockerA, int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            pageCacheInfo.blocker = blockerA;
        }

        void clearBlocker(int pageNum) {
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNum);
            Blocker tempBlocker = pageCacheInfo.blocker;
            if (tempBlocker != null) {
                tempBlocker.recycleObjs();
                pageCacheInfo.blocker = null;
            }
        }

        private PageCacheInfo getPageCacheInfo(int pageNum) {
            if (this.pageCacheInfoArray[pageNum] == null) {
                this.pageCacheInfoArray[pageNum] = new PageCacheInfo();
            }
            return this.pageCacheInfoArray[pageNum];
        }

        void addToCache(ImageObj imageObj, int pageNumA, boolean bIsFocusPageNum, PDFObserver pdfObserver) {
            int maxScaleFactor;
            PageCacheInfo pageCacheInfo = getPageCacheInfo(pageNumA);
            pageCacheInfo.imageObjs.addElement(imageObj);
            EncImageObj encImgObj = imageObj.encImgObj;
            if (encImgObj != null && encImgObj.getEncodedImage() == null) {
                if (!this.pdfRender.pageLoadInfo.bReadMode) {
                    int pageWidth = Math.max(this.pdfRender.renderOut.getPageWidth() / 100, 100);
                    float pageScale = this.pdfRender.loadingScreenWidth / pageWidth;
                    int scaledWidth = Math.max((int) (imageObj.userBBox.width * pageScale), 1);
                    maxScaleFactor = encImgObj.getWidth() / scaledWidth;
                } else {
                    int maxScreenDim = Math.max(this.pdfRender.loadingScreenWidth, this.pdfRender.loadingScreenHeight);
                    int minScreenDim = Math.min(this.pdfRender.loadingScreenWidth, this.pdfRender.loadingScreenHeight);
                    int maxImageDim = Math.max(encImgObj.getWidth(), encImgObj.getHeight());
                    int minImageDim = Math.min(encImgObj.getWidth(), encImgObj.getHeight());
                    maxScaleFactor = Math.min(maxImageDim / maxScreenDim, minImageDim / minScreenDim);
                }
                if (maxScaleFactor > 8) {
                    maxScaleFactor = 8;
                } else if (maxScaleFactor < 1) {
                    maxScaleFactor = 1;
                }
                int numPixels = encImgObj.getWidth() * encImgObj.getHeight();
                float pixelScaleFactor = 2500000 / numPixels;
                int minScaleFactor = (int) Math.ceil(Math.sqrt(1.0f / pixelScaleFactor));
                if (maxScaleFactor < minScaleFactor) {
                    maxScaleFactor = minScaleFactor;
                }
                try {
                    EncodedImage encImg = encImgObj.makeEncodedImage(pdfObserver, imageObj.userBBox.width, imageObj.userBBox.height, minScaleFactor, maxScaleFactor, 0, 0);
                    if (encImg != null) {
                        imageObj.encImgObj.setEncodedImage(encImg);
                    } else if (!pdfObserver.pdfCancelled()) {
                        imageObj.flags = (byte) (imageObj.flags | 1);
                    }
                } catch (Exception e) {
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean loadImage(ImageObj imageObj, PDFObserver pdfObserver, int pageNumA, int userDPI, int devDPI, int screenWidth, int screenHeight, int startPercent, int stopPercent) {
            int newScaleFactor;
            boolean bLoadedImage = false;
            EncImageObj encImgObj = imageObj.encImgObj;
            if (encImgObj == null) {
                return false;
            }
            int encImgObjWidth = encImgObj.getWidth();
            int bitmapWidth = encImgObj.getBitmapWidth();
            int curScaleFactor = bitmapWidth > 0 ? Math.round(encImgObjWidth / bitmapWidth) : 100;
            float pageScale = devDPI / userDPI;
            if (this.pdfRender.pageRefineInfo.bReadMode) {
                int maxScreenDim = Math.max(screenWidth, screenHeight);
                int minScreenDim = Math.min(screenWidth, screenHeight);
                int maxImageDim = Math.max(encImgObj.getWidth(), encImgObj.getHeight());
                int minImageDim = Math.min(encImgObj.getWidth(), encImgObj.getHeight());
                newScaleFactor = Math.min(maxImageDim / maxScreenDim, minImageDim / minScreenDim);
            } else {
                newScaleFactor = (int) Math.floor(encImgObjWidth / Math.max(imageObj.userBBox.width * pageScale, 1.0f));
            }
            if (newScaleFactor > 8) {
                newScaleFactor = 8;
            } else if (newScaleFactor < 1) {
                newScaleFactor = 1;
            }
            int numPixels = encImgObj.getWidth() * encImgObj.getHeight();
            float pixelScaleFactor = 2500000 / numPixels;
            int minScaleFactor = (int) Math.ceil(Math.sqrt(1.0f / pixelScaleFactor));
            int newScaleFactor2 = Math.max(minScaleFactor, newScaleFactor);
            if (curScaleFactor <= newScaleFactor2) {
                return false;
            }
            int oldSize = encImgObj.getSize();
            int cmpImageWidth = encImgObj.getCmpImageWidth();
            int curCmpScaleFactor = cmpImageWidth > 0 ? Math.round(encImgObjWidth / cmpImageWidth) : 100;
            if (curCmpScaleFactor <= newScaleFactor2 || curCmpScaleFactor <= encImgObj.getMinCmpImageScaleFactor()) {
                if (curScaleFactor <= curCmpScaleFactor) {
                    return false;
                }
                encImgObj.adjustBitmapSize(newScaleFactor2 / curCmpScaleFactor);
                return true;
            }
            try {
                if (encImgObj.str != null) {
                    EncodedImage encImg = encImgObj.makeEncodedImage(pdfObserver, imageObj.userBBox.width, imageObj.userBBox.height, minScaleFactor, newScaleFactor2, startPercent, stopPercent);
                    if (encImg != null) {
                        imageObj.encImgObj.setEncodedImage(encImg);
                        int encImgSize = encImg.getSize();
                        this.totalSize += encImgSize - oldSize;
                        bLoadedImage = true;
                    } else if (!pdfObserver.pdfCancelled()) {
                        imageObj.flags = (byte) (imageObj.flags | 1);
                    }
                }
                return bLoadedImage;
            } catch (Exception e) {
                return bLoadedImage;
            }
        }
    }

    @Override // com.cerience.reader.render.PDFObserver
    public boolean pdfCancelled() {
        Thread currentThread = Thread.currentThread();
        if (Thread.currentThread() != this.loadPageTextThread) {
            if (currentThread == this.loaderThread) {
                return this.bLoadPageCancelled;
            }
            if (currentThread == this.refinerThread) {
                return this.bRefinePageCancelled;
            }
            if (currentThread == this.blockerThread) {
                return this.bBlockPageCancelled;
            }
            if (this.parentPdfObserver != null) {
                return this.parentPdfObserver.pdfCancelled();
            }
        }
        return false;
    }

    @Override // com.cerience.reader.render.PDFObserver
    public void pdfUpdate(int status, int progressA) {
        if (Thread.currentThread() != this.loadPageTextThread && this.parentPdfObserver != null) {
            if (this.loadingPageNum == this.focusPageNum || status == 16 || status == 9 || status == 15 || status == 10 || status == 17 || status == 19) {
                this.parentPdfObserver.pdfUpdate(status, progressA);
            }
        }
    }
}
