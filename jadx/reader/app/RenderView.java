package com.cerience.reader.app;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.CornerPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.widget.ExploreByTouchHelper;
import android.text.ClipboardManager;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.CheckBox;
import android.widget.Toast;
import com.cerience.reader.blocker.BlockObj;
import com.cerience.reader.blocker.ObjRange;
import com.cerience.reader.blocker.PageRect;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.cpdf.PdfField;
import com.cerience.reader.cpdf.PdfTextBoxAnnot;
import com.cerience.reader.cpdf.PdfWidgetAnnot;
import com.cerience.reader.pdf.AnnotObjWriter;
import com.cerience.reader.pdf.BadCatalogException;
import com.cerience.reader.pdf.BadPageNumException;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.pdf.DamagedException;
import com.cerience.reader.pdf.EncryptedException;
import com.cerience.reader.pdf.LinkGoTo;
import com.cerience.reader.pdf.LinkNamed;
import com.cerience.reader.pdf.OpenFileException;
import com.cerience.reader.pdf.PDFError;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.XYPoint;
import com.cerience.reader.render.XYRect;
import java.io.File;
import java.util.Enumeration;
import java.util.Stack;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class RenderView extends SurfaceView implements SurfaceHolder.Callback {
    public static final int CV_CENTER = 1;
    public static final int CV_NONE = 0;
    public static final int CV_OFFSET = 2;
    public static final int CV_RELATIVE = 3;
    private static final int DIR_DOWN = 4;
    private static final int DIR_LEFT = 1;
    private static final int DIR_RIGHT = 3;
    private static final int DIR_UP = 2;
    public static final int DM_ARROW = 6;
    public static final int DM_CROSSOUT = 10;
    public static final int DM_FREEHAND = 2;
    public static final int DM_HIGHLIGHT = 8;
    public static final int DM_LINE = 5;
    public static final int DM_NONE = 0;
    public static final int DM_OVAL = 4;
    public static final int DM_RECTANGLE = 3;
    public static final int DM_STICKY_NOTE = 1;
    public static final int DM_TEXT_BOX = 7;
    public static final int DM_UNDERLINE = 9;
    private static final int KEYCODE_CTRL_RIGHT = 114;
    private static final int KEYCODE_FORWARD_DEL = 112;
    private static final int MIN_FLING_VELOCITY = 500;
    private static final int MIN_LINK_VISIBLE_WH = 2;
    private static final long MIN_REFRESH_TIME = 16;
    private static final int SCROLL_DIVISOR = 10;
    private static final int SELECT_MIN_MOVE_AMOUNT = 3;
    public static final int SH_FLING_FINAL = 3;
    public static final int SH_FLING_INITIAL = 1;
    public static final int SH_FLING_SUBSEQUENT = 2;
    public static final int SH_KEYPAD = 4;
    public static final int SH_NONE = 0;
    public static final int SH_TOUCH = 5;
    public static final int SH_TRACKBALL = 6;
    public static final int SM_IMAGE_SELECTED = 1;
    public static final int SM_NONE = 0;
    public static final int SM_TEXT_SELECTED = 2;
    public static final int SM_TOUCH_SELECTING_IMAGE = 3;
    public static final int SM_TOUCH_SELECTING_TEXT = 4;
    public static final int SM_TOUCH_SELECTING_WORD = 5;
    public static final int SM_TRACKBALL_POSITIONING_CURSOR = 6;
    public static final int SM_TRACKBALL_SELECTING_TEXT = 7;
    public static final int ST_CROSSOUT = 3;
    public static final int ST_HIGHLIGHT = 1;
    public static final int ST_NONE = 0;
    public static final int ST_UNDERLINE = 2;
    private static final int TRACKBALL_IGNORE_TIME = 500;
    private static final int TRACKBALL_SLOP = 3;
    private static String UPDATES_FILE_EXT = ".pdf.tmp";
    private ActionBarHelper actionBarHelper;
    private int activeLink;
    private boolean activeLinkPressed;
    private boolean allowPageSync;
    private boolean animatePageSnapBack;
    BookmarksPopup bookmarksPopup;
    private Thread calcLinksThread;
    CommentsPopup commentsPopup;
    private Context ctx;
    private boolean doubleTapZooming;
    private FlingManager flingManager;
    private GestureDetector gestureDetector;
    private Stack<HistoryInfo> history;
    private boolean historyEnabled;
    private SurfaceHolder holder;
    private long ignoreTrackballUntilTime;
    private XYPoint initialTouchDownScrollPos;
    private Handler invalidateHandler;
    private long lastInvalidateTime;
    private LinkRects linkRects;
    private Thread loadDocThread;
    private boolean longPressActive;
    private Handler longPressHandler;
    private boolean longPressIgnore;
    private OverlayBars overlayBars;
    private boolean pageTurnActive;
    private Bitmap pageTurnBackBitmap;
    private Point pageTurnCurPt;
    private boolean pageTurnEnabled;
    private Bitmap pageTurnForeBitmap;
    private RectF pageTurnForeRect;
    private Point pageTurnStartPt;
    private boolean pageTurnTouch;
    private boolean passedReadOnlyCheck;
    private Resources res;

    /* JADX INFO: renamed from: rs */
    private RenderState f23rs;
    private ScaleGestureDetector scaleDetector;
    private boolean scrollingToPage;
    private int searchColor;
    SearchPopup searchPopup;
    private ObjRange searchRange;
    private BlockObj selectionBlockObj;
    private int selectionMode;
    private Point selectionPt0;
    private Point selectionPt1;
    private Point selectionPtEvent;
    private Point selectionPtOffset;
    private ObjRange selectionRange;
    private String selectionText;
    private int selectionTool;
    public ObjectSelector selector;
    private boolean showedBars;
    private boolean surfaceValid;
    private Toolbar toolbar;
    private int trackBallDeltaX;
    private int trackBallDeltaY;
    public TTSHelper ttsHelper;
    ViewPopup viewPopup;

    public RenderView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        this.flingManager = new FlingManager(this);
        this.allowPageSync = true;
        this.animatePageSnapBack = true;
        this.searchColor = 49152;
        this.activeLink = -1;
        this.linkRects = new LinkRects();
        this.history = new Stack<>();
        this.initialTouchDownScrollPos = new XYPoint();
        this.invalidateHandler = new Handler() { // from class: com.cerience.reader.app.RenderView.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                RenderView.this.invalidate();
            }
        };
        this.pageTurnEnabled = false;
        this.pageTurnTouch = false;
        this.pageTurnCurPt = new Point();
        this.pageTurnStartPt = new Point();
        this.selectionMode = 0;
        this.selectionTool = 0;
        this.selectionText = null;
        this.selectionPt0 = new Point();
        this.selectionPt1 = new Point();
        this.selectionPtEvent = new Point();
        this.selectionPtOffset = new Point();
        this.ttsHelper = new TTSHelper(this);
        this.longPressHandler = new Handler() { // from class: com.cerience.reader.app.RenderView.2
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                if (RenderView.this.f23rs.supportsLongPressSelections) {
                    RenderView.this.longPressActive = true;
                    MotionEvent e = (MotionEvent) msg.obj;
                    Point pagePt = RenderView.this.getPagePoint(RenderView.this.f23rs.pageNum, (int) e.getX(), (int) e.getY());
                    PdfAnnot annot = RenderView.this.getAnnotFromEvent(e);
                    if (annot != null && annot.isMarkup() && !annot.isTextMarkup()) {
                        RenderView.this.cancelSelection(false);
                        RenderView.this.selector = new AnnotSelector(RenderView.this, annot, false);
                        RenderView.this.selector.onTouchEvent(e);
                        RenderView.this.startActionMode();
                        RenderView.this.longPressActive = false;
                        RenderView.this.invalidate();
                        return;
                    }
                    if (annot == null || !annot.isFormField()) {
                        if (RenderView.this.longPressActive && RenderView.this.f23rs.pdfRender.isTextAtPoint(pagePt, RenderView.this.f23rs.readMode, RenderView.this.f23rs.pageNum)) {
                            RenderView.this.cancelSelection(false);
                            RenderView.this.selectionRange = RenderView.this.f23rs.pdfRender.getObjRangeFromPoints(pagePt, pagePt, false, RenderView.this.f23rs.readMode, false, true, RenderView.this.f23rs.pageNum);
                            RenderView.this.selectionPtOffset.set(0, 0);
                            RenderView.this.selectionMode = 5;
                            RenderView.this.longPressActive = false;
                            RenderView.this.invalidate();
                            return;
                        }
                        if (annot == null && RenderView.this.actionBarHelper.inActionMode()) {
                            RenderView.this.cancelSelection(false);
                            RenderView.this.finishActionMode();
                            RenderView.this.longPressActive = false;
                            RenderView.this.invalidate();
                            return;
                        }
                        return;
                    }
                    if (RenderView.this.selector.type() != 5) {
                        RenderView.this.selector.cancel(true);
                    }
                    RenderView.this.selector = FormTool.getInstance(RenderView.this, annot, true);
                    RenderView.this.selector.onTouchEvent(e);
                    RenderView.this.longPressActive = false;
                    RenderView.this.invalidate();
                }
            }
        };
        this.ctx = ctx;
        this.res = ctx.getApplicationContext().getResources();
        this.holder = getHolder();
        this.holder.addCallback(this);
        setScrollbarFadingEnabled(true);
        setFocusableInTouchMode(true);
        this.selector = new ObjectSelector(this);
        this.gestureDetector = new GestureDetector(ctx, new SimpleOnGestureListener());
        this.gestureDetector.setIsLongpressEnabled(false);
        this.scaleDetector = new ScaleGestureDetector(ctx, new ScaleListener(this, null));
        Utils.initMsgTextSize(ctx);
        Utils.performStartupChecks(ctx);
    }

    public void activateAnnotation(PdfAnnot annot) {
        if (!isReadingView()) {
            cancelSelection(false);
            this.selector = new AnnotSelector(this, annot, false);
            invalidate();
            startActionMode();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animatePageTurn(boolean nextPage) {
        int newPageNum = this.f23rs.pageNum;
        if (nextPage) {
            if (this.f23rs.readMode && this.f23rs.f22rc.getNextReflowPos(this.f23rs.scroll) != null) {
                this.pageTurnActive = true;
                this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                this.f23rs.scroll = this.f23rs.f22rc.getNextReflowPos(this.f23rs.scroll);
            } else if (this.f23rs.pageNum < getNumPages()) {
                this.pageTurnActive = true;
                if (this.f23rs.readMode) {
                    this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                } else {
                    this.pageTurnForeRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum).getRectF();
                    this.pageTurnForeRect.offset(-this.f23rs.scroll.f164x, -this.f23rs.scroll.f165y);
                }
                newPageNum = this.f23rs.pageNum + 1;
                XYRect devRect = this.f23rs.f22rc.getDevRect(newPageNum);
                this.f23rs.scroll.f164x = devRect.f166x - ((getClientWidth() - devRect.width) / 2);
            }
            if (this.pageTurnActive) {
                this.pageTurnBackBitmap = this.f23rs.f22rc.f161bm;
                this.pageTurnForeBitmap = this.f23rs.f22rc.f161bm.copy(this.f23rs.f22rc.f161bm.getConfig(), false);
            }
        } else {
            if (this.f23rs.readMode && this.f23rs.f22rc.getPrevReflowPos(this.f23rs.scroll) != null) {
                this.pageTurnActive = true;
                this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                this.f23rs.scroll = this.f23rs.f22rc.getPrevReflowPos(this.f23rs.scroll);
            } else if (this.f23rs.pageNum > 1) {
                this.pageTurnActive = true;
                if (this.f23rs.readMode) {
                    this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                } else {
                    this.pageTurnForeRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum).getRectF();
                    this.pageTurnForeRect.offset(-this.f23rs.scroll.f164x, -this.f23rs.scroll.f165y);
                }
                newPageNum = this.f23rs.pageNum - 1;
                XYRect devRect2 = this.f23rs.f22rc.getDevRect(newPageNum);
                this.f23rs.scroll.f164x = devRect2.f166x - ((getClientWidth() - devRect2.width) / 2);
            }
            if (this.pageTurnActive) {
                this.pageTurnBackBitmap = this.f23rs.f22rc.f161bm.copy(this.f23rs.f22rc.f161bm.getConfig(), false);
                this.pageTurnForeBitmap = this.f23rs.f22rc.f161bm;
            }
        }
        if (this.pageTurnActive) {
            showOverlayBars(false);
            this.pageTurnStartPt.set((int) this.pageTurnForeRect.right, (int) this.pageTurnForeRect.bottom);
            this.pageTurnCurPt.set((int) this.pageTurnForeRect.right, ((int) this.pageTurnForeRect.bottom) - 1);
            int curPriority = Thread.currentThread().getPriority();
            Thread.currentThread().setPriority(10);
            int pdfPriority = this.f23rs.pdfRender.setPriority(1);
            DecelerateInterpolator interpolator = new DecelerateInterpolator();
            float maxDy = this.pageTurnForeRect.height() / 3.0f;
            float multDy = (float) (((double) maxDy) / Math.pow(0.5d, 2.0d));
            long startTime = System.currentTimeMillis();
            while (this.f23rs != null && this.f23rs.pdfRender != null) {
                long curTime = System.currentTimeMillis();
                float interpValue = interpolator.getInterpolation(Math.min(1.0f, (curTime - startTime) / 750));
                if (interpValue >= 1.0f) {
                    break;
                }
                if (!nextPage) {
                    interpValue = 1.0f - interpValue;
                }
                int x = (int) (this.pageTurnForeRect.right - ((this.pageTurnForeRect.width() * 2.0f) * interpValue));
                int y = ((int) ((this.pageTurnForeRect.bottom - maxDy) + ((int) (Math.pow(interpValue - 0.5f, 2.0d) * ((double) multDy))))) - 1;
                this.pageTurnCurPt.set(x, y);
                invalidate();
            }
            this.pageTurnActive = false;
            if (newPageNum != this.f23rs.pageNum) {
                gotoPage(newPageNum, null, false, true);
            }
            Thread.currentThread().setPriority(curPriority);
            this.f23rs.pdfRender.setPriority(pdfPriority);
        }
    }

    public void autoSaveIfPreferredAndPossible() {
        if (Prefs.getAutoSave(this.ctx) && this.f23rs != null && this.f23rs.pdfRender != null && this.f23rs.tempFile == null && this.f23rs.pdfRender.getAnnotList() != null && this.f23rs.pdfRender.getAnnotList().hasModifiedAnnots()) {
            File file = new File(this.f23rs.fileItem.getPath());
            if (!Device.isReadOnly(file)) {
                try {
                    saveModifiedAnnots(file.getPath(), true, true);
                    SyncService.syncFiles(this.ctx);
                } catch (Exception e) {
                }
            }
        }
    }

    public boolean backPressed() {
        if (this.ttsHelper.cancel() || finishActionMode()) {
            return true;
        }
        if (!this.history.empty()) {
            navigateBack();
            return true;
        }
        if (this.f23rs != null && this.f23rs.docLoaded) {
            return !closeDocWithSave(true);
        }
        closeDoc(true);
        return true;
    }

    public boolean canSave(boolean includeTempFiles) {
        if (this.f23rs != null && this.f23rs.docLoaded) {
            if (includeTempFiles && this.f23rs.tempFile != null && this.f23rs.uri != null) {
                return true;
            }
            PdfAnnotList annotList = this.f23rs.pdfRender.getAnnotList();
            if (PdfAnnotList.isEnabled() && this.f23rs.pdfRender != null && annotList != null && annotList.hasModifiedAnnots()) {
                return true;
            }
        }
        return false;
    }

    public void doSave() {
        if (this.f23rs.tempFile != null) {
            ((RenderScreen) this.ctx).showSaveAs(false, false);
            return;
        }
        File file = new File(this.f23rs.fileItem.getPath());
        if (!Device.isReadOnly(file)) {
            doSaveAs(file, file);
            return;
        }
        AlertDialog.Builder dlg = new AlertDialog.Builder(this.ctx);
        dlg.setTitle(C0180R.string.cer_app_name);
        dlg.setMessage(C0180R.string.cer_err_read_only_file);
        dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                ((RenderScreen) RenderView.this.ctx).showSaveAs(false, false);
            }
        });
        dlg.setNegativeButton(C0180R.string.cer_misc_cancel, (DialogInterface.OnClickListener) null);
        dlg.show();
    }

    public void doSaveAs(File src, File dst) {
        if (src.equals(dst)) {
            try {
                saveModifiedAnnots(src.getPath(), true, true);
                SyncService.syncFiles(this.ctx);
                Toast toast = Toast.makeText(this.ctx, C0180R.string.cer_save_complete, 0);
                toast.setGravity(17, 0, 0);
                toast.show();
                return;
            } catch (Exception e) {
                Utils.showAlertDlg(this.ctx, C0180R.string.cer_err_operation_failed, false);
                return;
            }
        }
        saveRecent();
        if (Device.copy(src, dst)) {
            try {
                saveModifiedAnnots(dst.getPath(), true, true);
                Prefs.setCurrentDeviceDirectory(getContext(), dst.getParent());
                updateAfterSaveAs(src.getPath(), dst.getPath());
                Toast toast2 = Toast.makeText(this.ctx, C0180R.string.cer_save_complete, 0);
                toast2.setGravity(17, 0, 0);
                toast2.show();
                return;
            } catch (Exception e2) {
                Utils.showAlertDlg(this.ctx, C0180R.string.cer_err_operation_failed, false);
                try {
                    dst.delete();
                    return;
                } catch (SecurityException e3) {
                    return;
                }
            }
        }
        Utils.showAlertDlg(this.ctx, C0180R.string.cer_err_operation_failed, false);
    }

    private void updateAfterSaveAs(String src, String dst) {
        Bookmarks.remove(this.ctx, this.f23rs.fileItem);
        File dstFile = new File(dst);
        this.f23rs.uri = Uri.fromFile(dstFile);
        this.f23rs.fileItem.setPath(dstFile.getPath());
        this.f23rs.docTitle = dstFile.getName();
        ((RenderScreen) this.ctx).setTitle(this.f23rs.docTitle);
        if (this.f23rs.tempFile != null) {
            try {
                this.f23rs.tempFile.delete();
                this.f23rs.tempFile = null;
            } catch (SecurityException e) {
            }
        }
        if (this.f23rs.bookmarkInfo != null) {
            this.f23rs.bookmarkInfo.pathName = dstFile.getPath();
            Bookmarks.add(this.ctx, this.f23rs.bookmarkInfo);
        }
        saveRecent();
    }

    public void saveModifiedAnnots(String pathName, boolean commit, boolean reopenAs) throws Exception {
        PdfAnnotList annotList = this.f23rs.pdfRender.getAnnotList();
        if (annotList != null && annotList.hasModifiedAnnots()) {
            String[] parts = Utils.explodePathName(pathName);
            File file = new File(String.valueOf(parts[0]) + File.separator + "." + parts[1] + UPDATES_FILE_EXT);
            try {
                try {
                    AnnotObjWriter writer = new AnnotObjWriter(this.f23rs.pdfRender, getRepliGoVersion());
                    writer.writePDF(file, reopenAs);
                    if (commit) {
                        this.f23rs.pdfRender.pauseLoading();
                        synchronized (SyncService.class) {
                            Device.append(this.ctx, new File(pathName), file, true);
                        }
                        if (reopenAs) {
                            this.f23rs.pdfRender.reopenAs(pathName);
                            annotList.markAnnotsSaved();
                            writer.updateXRefTable();
                        }
                        this.f23rs.pdfRender.resumeLoading();
                    }
                    if (commit && file.exists()) {
                        try {
                            file.delete();
                        } catch (Exception e) {
                        }
                    }
                    if (!commit || !reopenAs) {
                        annotList.clearNewObjectNums();
                    }
                } catch (Exception e2) {
                    annotList.clearNewObjectNums();
                    throw e2;
                }
            } catch (Throwable th) {
                if (commit && file.exists()) {
                    try {
                        file.delete();
                    } catch (Exception e3) {
                    }
                }
                if (!commit || !reopenAs) {
                    annotList.clearNewObjectNums();
                    throw th;
                }
                throw th;
            }
        }
    }

    private String getRepliGoVersion() {
        String rrVersion = Utils.getAppVersionName(this.ctx);
        return rrVersion;
    }

    public RenderState getRenderState() {
        return this.f23rs;
    }

    public void initView(Uri uri, FileItem fileItem, String docTitle, String password, File tempFile, int maxPagesToCache, int layout, boolean supportsEditing) {
        this.f23rs = new RenderState(layout, supportsEditing);
        this.f23rs.uri = uri;
        this.f23rs.fileItem = fileItem;
        this.f23rs.docTitle = docTitle;
        this.f23rs.password = password;
        this.f23rs.tempFile = tempFile;
        this.f23rs.docPending = true;
        this.f23rs.f21ph = new PDFHandler(this, this.f23rs);
        ActivityManager am = (ActivityManager) this.ctx.getSystemService("activity");
        int memoryClass = am.getMemoryClass();
        if (memoryClass > 48) {
            memoryClass = 48;
        }
        boolean bitmapCacheEnabled = memoryClass >= 24;
        int pageCacheSize = (1000000 * memoryClass) / 3;
        int pageBitmapSize = (1000000 * memoryClass) / 6;
        ColorMode colorMode = new ColorMode();
        colorMode.backColor = Prefs.getBackColor(this.ctx);
        colorMode.foreColor = Prefs.getForeColor(this.ctx);
        this.f23rs.pdfRender = new CpdfRender(pageCacheSize, maxPagesToCache, 500000, pageBitmapSize, bitmapCacheEnabled, colorMode);
        this.f23rs.pdfRender.enableAnnotations(supportsEditing);
        this.f23rs.pdfRender.enableLinks(true);
        if (isOverlayBarsVisible()) {
            this.f23rs.pdfRender.setThumbnailVisibility(true);
        }
        this.historyEnabled = true;
        this.bookmarksPopup = null;
        this.commentsPopup = null;
        this.searchPopup = null;
        this.viewPopup = null;
    }

    public void calcView(boolean readMode, int level, XYPoint refPt, int refPtType) {
        Integer readXRef = null;
        Integer readYRef = null;
        PointF zoomRefPcnt = null;
        try {
            boolean oldReadMode = this.f23rs.readMode;
            this.f23rs.readMode = readMode;
            boolean changedZoom = oldReadMode ^ this.f23rs.readMode;
            if (this.f23rs.readMode) {
                this.f23rs.readingLevel = level;
            } else {
                if (level != this.f23rs.zoomLevel) {
                    changedZoom = true;
                }
                this.f23rs.zoomLevel = level;
            }
            this.f23rs.f22rc.reset(true);
            if (this.f23rs.readMode && oldReadMode && refPt == null) {
                XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                if (inFlingToReadMode()) {
                    if (isHorizontalLayout()) {
                        readXRef = Integer.valueOf(devRect.f166x - this.f23rs.scroll.f164x);
                    } else {
                        readYRef = Integer.valueOf(devRect.f167y - this.f23rs.scroll.f165y);
                    }
                } else {
                    int yTop = devRect.f167y - this.f23rs.scroll.f165y;
                    int yBottom = (devRect.f167y + devRect.height) - this.f23rs.scroll.f165y;
                    int clientHeight = getClientHeight();
                    if (yTop >= 0 && yTop < clientHeight) {
                        readYRef = new Integer(yTop);
                    } else if (yBottom >= 0 && yBottom < clientHeight) {
                        readYRef = new Integer(-(clientHeight - yBottom));
                    }
                }
            } else if (!this.f23rs.readMode && !oldReadMode && this.f23rs.f22rc.hDevDPI != 0 && refPt != null) {
                XYRect devRect2 = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                zoomRefPcnt = new PointF(((refPt.f164x + this.f23rs.scroll.f164x) - devRect2.f166x) / devRect2.width, ((refPt.f165y + this.f23rs.scroll.f165y) - devRect2.f167y) / devRect2.height);
            }
            this.f23rs.f22rc.setScreenSize(getWidth(), getHeight());
            if (this.f23rs.readMode) {
                int width = getWidth();
                int height = getHeight();
                if (!isOverlayingScrollBars()) {
                    if (isHorizontalLayout()) {
                        height -= getHorizontalScrollbarHeight();
                    }
                    if (isVerticalLayout()) {
                        width -= getVerticalScrollbarWidth();
                    }
                }
                this.f23rs.f22rc.calcReflow(this.f23rs.readingLevel, this.f23rs.pageNum, width, height, this.f23rs.pageBlocked);
            } else {
                this.f23rs.f22rc.calcPage(this.f23rs.zoomLevel, this.f23rs.pageNum);
            }
            if (changedZoom) {
                DisplayMetrics dm = new DisplayMetrics();
                ((Activity) this.ctx).getWindowManager().getDefaultDisplay().getMetrics(dm);
                this.f23rs.pdfRender.setPdfPageZoom(this.f23rs.pageNum, this.f23rs.f22rc.hUserDPI, this.f23rs.f22rc.vUserDPI, this.f23rs.f22rc.hDevDPI, this.f23rs.f22rc.vDevDPI, dm.widthPixels, dm.heightPixels, this.f23rs.readMode);
            }
            XYPoint scrollRange = this.f23rs.f22rc.getScrollRange();
            int screenHeight = getHeight();
            int screenWidth = getWidth();
            this.f23rs.horzScroll = scrollRange.f164x > screenWidth;
            this.f23rs.vertScroll = scrollRange.f165y > screenHeight;
            if (this.f23rs.horzScroll != this.f23rs.vertScroll) {
                if (this.f23rs.horzScroll && scrollRange.f165y > screenHeight - getScrollbarWH()) {
                    this.f23rs.vertScroll = true;
                } else if (this.f23rs.vertScroll && scrollRange.f164x > screenWidth - getScrollbarWH()) {
                    this.f23rs.horzScroll = true;
                }
            }
            XYRect devRect3 = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
            if (refPt != null && refPtType == 2) {
                this.f23rs.scroll.f164x = devRect3.f166x + refPt.f164x;
                this.f23rs.scroll.f165y = devRect3.f167y + refPt.f165y;
            } else if (this.f23rs.readMode) {
                if (this.f23rs.location.getType() != 0 && this.f23rs.pageBlocked) {
                    scrollToLocation();
                } else if (readXRef != null) {
                    this.f23rs.scroll.f164x = devRect3.f166x - readXRef.intValue();
                } else if (readYRef != null) {
                    int yRef = readYRef.intValue();
                    if (yRef >= 0) {
                        this.f23rs.scroll.f165y = devRect3.f167y - yRef;
                    } else {
                        this.f23rs.scroll.f165y = ((devRect3.f167y + devRect3.height) - yRef) - getClientHeight();
                    }
                } else if (!oldReadMode) {
                    this.f23rs.scroll.f164x = devRect3.f166x - this.f23rs.f22rc.getPagePadX();
                    this.f23rs.scroll.f165y = devRect3.f167y - this.f23rs.f22rc.getPagePadY();
                }
            } else if (this.f23rs.location.getType() != 0 && this.f23rs.pageBlocked) {
                scrollToLocation();
            } else if (zoomRefPcnt != null) {
                if (refPtType == 1) {
                    this.f23rs.scroll.f164x = (int) ((devRect3.f166x + (zoomRefPcnt.x * devRect3.width)) - (getClientWidth() / 2));
                    this.f23rs.scroll.f165y = (int) ((devRect3.f167y + (zoomRefPcnt.y * devRect3.height)) - (getClientHeight() / 2));
                } else if (refPtType == 3) {
                    this.f23rs.scroll.f164x = (int) ((devRect3.f166x + (zoomRefPcnt.x * devRect3.width)) - refPt.f164x);
                    this.f23rs.scroll.f165y = (int) ((devRect3.f167y + (zoomRefPcnt.y * devRect3.height)) - refPt.f165y);
                }
            } else if (oldReadMode) {
                this.f23rs.scroll.f164x = devRect3.f166x - this.f23rs.f22rc.getPagePadX();
                this.f23rs.scroll.f165y = devRect3.f167y - this.f23rs.f22rc.getPagePadY();
            }
            if (this.f23rs.pageLinkRected && (this.f23rs.readMode || oldReadMode != this.f23rs.readMode)) {
                this.f23rs.pageLinkRected = false;
            }
            calcLinks();
            validateScroll(null, false);
            this.f23rs.f22rc.updateScroll(this.f23rs.scroll);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean closeDocWithSave(final boolean exit) {
        autoSaveIfPreferredAndPossible();
        if (PdfAnnotList.isEnabled() && this.f23rs != null && this.f23rs.pdfRender != null && this.f23rs.pdfRender.getAnnotList().hasModifiedAnnots()) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this.ctx);
            dlg.setTitle(C0180R.string.cer_app_name);
            dlg.setMessage(C0180R.string.cer_save_changes);
            dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    if (RenderView.this.f23rs.tempFile != null) {
                        ((RenderScreen) RenderView.this.ctx).showSaveAs(true, exit);
                        return;
                    }
                    File file = new File(RenderView.this.f23rs.fileItem.getPath());
                    if (!Device.isReadOnly(file)) {
                        try {
                            RenderView.this.saveModifiedAnnots(file.getPath(), true, false);
                            SyncService.syncFiles(RenderView.this.ctx);
                            RenderView.this.closeDoc(exit);
                            return;
                        } catch (Exception e) {
                            Utils.showAlertDlg(RenderView.this.ctx, C0180R.string.cer_err_operation_failed, false);
                            return;
                        }
                    }
                    AlertDialog.Builder dlg2 = new AlertDialog.Builder(RenderView.this.ctx);
                    dlg2.setTitle(C0180R.string.cer_app_name);
                    dlg2.setMessage(C0180R.string.cer_err_read_only_file);
                    final boolean z = exit;
                    dlg2.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.4.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton2) {
                            ((RenderScreen) RenderView.this.ctx).showSaveAs(true, z);
                        }
                    });
                    final boolean z2 = exit;
                    dlg2.setNegativeButton(C0180R.string.cer_misc_cancel, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.4.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton2) {
                            RenderView.this.closeDoc(z2);
                        }
                    });
                    dlg2.show();
                }
            });
            dlg.setNeutralButton(C0180R.string.cer_misc_no, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    RenderView.this.closeDoc(exit);
                }
            });
            dlg.setNegativeButton(C0180R.string.cer_misc_cancel, (DialogInterface.OnClickListener) null);
            dlg.show();
            return false;
        }
        closeDoc(exit);
        return true;
    }

    public void closeDoc(boolean exit) {
        this.flingManager.stop();
        this.selector.cancel(false);
        if (this.loadDocThread != null) {
            this.f23rs.docCancelled = true;
            try {
                this.loadDocThread.join();
            } catch (InterruptedException e) {
            } catch (NullPointerException e2) {
            }
        }
        if (this.calcLinksThread != null) {
            try {
                this.calcLinksThread.join();
            } catch (InterruptedException e3) {
            } catch (NullPointerException e4) {
            }
        }
        saveRecent();
        if (this.f23rs != null) {
            if (this.f23rs.f22rc != null) {
                this.f23rs.f22rc.stop();
            }
            if (this.f23rs.pdfRender != null) {
                this.f23rs.pdfRender.close();
                this.f23rs.pdfRender = null;
            }
            if (this.f23rs.tempFile != null) {
                try {
                    this.f23rs.tempFile.delete();
                    this.f23rs.tempFile = null;
                } catch (SecurityException e5) {
                }
            }
            if (this.f23rs.f21ph != null) {
                this.f23rs.f21ph.close();
                this.f23rs.f21ph = null;
            }
            this.f23rs.docLoaded = false;
        }
        if (exit) {
            deleteAnnotRecoveryFile();
            Device.pruneTempFiles(this.ctx);
            Activity activity = (Activity) this.ctx;
            activity.setResult(-1);
            activity.finish();
        }
    }

    private void deleteAnnotRecoveryFile() {
        if (this.f23rs != null) {
            String[] parts = Utils.explodePathName(this.f23rs.fileItem.getPath());
            File file = new File(String.valueOf(parts[0]) + File.separator + "." + parts[1] + UPDATES_FILE_EXT);
            if (file.exists()) {
                try {
                    file.delete();
                } catch (Exception e) {
                }
            }
        }
    }

    private void drawPageRect(Canvas canvas, PageRect pageRect, int color, boolean active) {
        Rect newRect;
        Rect lastRect = null;
        Region region = new Region();
        Enumeration<XYRect> en = pageRect.rects.elements();
        while (en.hasMoreElements()) {
            Rect curRect = getScreenRect(this.f23rs.pageNum, en.nextElement());
            if (lastRect == null || curRect.right < lastRect.left || curRect.left > lastRect.right) {
                newRect = curRect;
            } else {
                int top = Math.min(curRect.top, lastRect.bottom);
                int bottom = Math.max(curRect.bottom, lastRect.top);
                newRect = new Rect(curRect.left, top, curRect.right, bottom);
            }
            region.union(newRect);
            lastRect = curRect;
        }
        Paint p = new Paint();
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
        p.setColor(color);
        p.setAlpha(MotionEventCompat.ACTION_MASK);
        int width = Utils.calcScaledPixelSize(this.ctx, 3);
        p.setPathEffect(new CornerPathEffect(width));
        p.setStyle(active ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setAntiAlias(true);
        Path path = region.getBoundaryPath();
        canvas.drawPath(path, p);
    }

    private void drawSearchResults(Canvas canvas) {
        PageRect pageRect;
        if (this.searchRange != null && (pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.searchRange, false, this.f23rs.readMode, this.f23rs.pageNum)) != null) {
            drawPageRect(canvas, pageRect, this.searchColor, true);
        }
    }

    private void drawTTSHighlight(Canvas canvas) {
        PageRect pageRect;
        ObjRange ttsRange = this.ttsHelper.getObjRange();
        if (ttsRange != null && (pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(ttsRange, false, this.f23rs.readMode, this.f23rs.pageNum)) != null) {
            drawPageRect(canvas, pageRect, this.ttsHelper.getHightlightColor(), true);
        }
    }

    public void ensureVisible(PageRect pageRect) {
        boolean scrolled;
        this.flingManager.stop();
        if (pageRect != null) {
            XYRect userRect = pageRect.rects.firstElement();
            if (pageRect.type == 1 && !isReadingView()) {
                for (int i = 1; i < pageRect.rects.size(); i++) {
                    userRect.union(pageRect.rects.elementAt(i));
                }
            }
            Rect visRect = getScreenRect(this.f23rs.pageNum, userRect);
            XYPoint oldScroll = new XYPoint(this.f23rs.scroll);
            if (inFlingToReadMode()) {
                this.f23rs.scroll.f164x += visRect.left;
                this.f23rs.scroll.f165y += visRect.top;
                validateScroll(null, false);
                scrolled = (oldScroll.f164x == this.f23rs.scroll.f164x && oldScroll.f165y == this.f23rs.scroll.f165y) ? false : true;
            } else {
                int clientWidth = getClientWidth();
                int clientHeight = getClientHeight();
                int dx = ((clientWidth - getActionBarPopupWidth()) / 2) - visRect.centerX();
                int dy = (clientHeight / 2) - visRect.centerY();
                if (inFlingToPageMode()) {
                    XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                    if (isHorizontalLayout()) {
                        if (devRect.width <= clientWidth) {
                            dx = 0;
                        } else if ((devRect.f166x + dx) - this.f23rs.scroll.f164x > 0) {
                            dx = this.f23rs.scroll.f164x - devRect.f166x;
                        } else if (((devRect.f166x + devRect.width) + dx) - this.f23rs.scroll.f164x < clientWidth) {
                            dx = clientWidth - ((devRect.f166x + devRect.width) - this.f23rs.scroll.f164x);
                        }
                    } else if (devRect.height <= clientHeight) {
                        dy = 0;
                    } else if ((devRect.f167y + dy) - this.f23rs.scroll.f165y > 0) {
                        dy = this.f23rs.scroll.f165y - devRect.f167y;
                    } else if (((devRect.f167y + devRect.height) + dy) - this.f23rs.scroll.f165y < clientHeight) {
                        dy = clientHeight - ((devRect.f167y + devRect.height) - this.f23rs.scroll.f165y);
                    }
                }
                this.f23rs.scroll.f164x -= dx;
                this.f23rs.scroll.f165y -= dy;
                validateScroll(null, false);
                scrolled = (oldScroll.f164x == this.f23rs.scroll.f164x && oldScroll.f165y == this.f23rs.scroll.f165y) ? false : true;
                this.f23rs.scroll.f164x = oldScroll.f164x;
                this.f23rs.scroll.f165y = oldScroll.f165y;
                if (scrolled) {
                    this.flingManager.start(dx, dy, 500);
                }
            }
            if (!scrolled) {
                this.f23rs.f22rc.reset(true);
                this.f23rs.f22rc.drawPages(null, this.f23rs.scroll, getPageMsg(), true);
            }
        }
    }

    public int getBackgroundColor() {
        return -7829368;
    }

    public Drawable getBackgroundDrawable() {
        Bitmap bm = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_render_background);
        BitmapDrawable backDrawable = new BitmapDrawable(this.res, bm);
        backDrawable.setBounds(0, 0, getWidth(), getHeight());
        return backDrawable;
    }

    int getClientHeight() {
        int height = getHeight();
        if (!isOverlayingScrollBars() && this.f23rs != null && this.f23rs.horzScroll) {
            height -= getHorizontalScrollbarHeight();
        }
        return height - this.selector.getSoftKeyboardSize();
    }

    int getClientWidth() {
        int width = getWidth();
        if (!isOverlayingScrollBars() && this.f23rs != null && this.f23rs.vertScroll) {
            return width - getVerticalScrollbarWidth();
        }
        return width;
    }

    int getVisibleTop() {
        Rect r = new Rect();
        getWindowVisibleDisplayFrame(r);
        int top = r.top;
        return top;
    }

    int getVisibleBottom() {
        Rect r = new Rect();
        getWindowVisibleDisplayFrame(r);
        return r.bottom;
    }

    public int getOrientationZoomLevel() {
        return this.f23rs.f22rc.calcDefaultZoomLevel();
    }

    private Matrix getMatrix(int pageNum) {
        XYRect devRect = this.f23rs.f22rc.getDevRect(pageNum);
        Matrix matrix = new Matrix();
        if (this.f23rs.readMode) {
            matrix.postTranslate(devRect.f166x - this.f23rs.scroll.f164x, devRect.f167y - this.f23rs.scroll.f165y);
        } else {
            matrix.postScale(this.f23rs.f22rc.hDevDPI / this.f23rs.f22rc.hUserDPI, this.f23rs.f22rc.vDevDPI / this.f23rs.f22rc.vUserDPI);
            matrix.postRotate(this.f23rs.rotation);
            if (this.f23rs.rotation == 0) {
                matrix.postTranslate(devRect.f166x - this.f23rs.scroll.f164x, devRect.f167y - this.f23rs.scroll.f165y);
            } else if (this.f23rs.rotation == 90) {
                matrix.postTranslate((devRect.f166x + devRect.width) - this.f23rs.scroll.f164x, devRect.f167y - this.f23rs.scroll.f165y);
            } else if (this.f23rs.rotation == 180) {
                matrix.postTranslate((devRect.f166x + devRect.width) - this.f23rs.scroll.f164x, (devRect.f167y + devRect.height) - this.f23rs.scroll.f165y);
            } else if (this.f23rs.rotation == 270) {
                matrix.postTranslate(devRect.f166x - this.f23rs.scroll.f164x, (devRect.f167y + devRect.height) - this.f23rs.scroll.f165y);
            }
        }
        return matrix;
    }

    private int getNewViewLevel(int curLevel, boolean zoomIn) {
        int[] viewLevels;
        if (this.f23rs.readMode) {
            viewLevels = this.f23rs.readingLevels;
            if (curLevel == -1) {
                curLevel = this.f23rs.readingLevel;
            }
        } else {
            viewLevels = getSortedZoomPercents();
            if (curLevel == -1) {
                curLevel = this.f23rs.zoomLevel;
            }
        }
        if (zoomIn) {
            for (int i = 1; i < viewLevels.length; i++) {
                if (viewLevels[i] > curLevel) {
                    return viewLevels[i];
                }
            }
            return -1;
        }
        for (int i2 = viewLevels.length - 2; i2 >= 0; i2--) {
            if (viewLevels[i2] < curLevel) {
                if (!this.f23rs.readMode && i2 == 0) {
                    return 0;
                }
                return viewLevels[i2];
            }
        }
        return -1;
    }

    public int getNumPages() {
        return this.f23rs.getNumPages();
    }

    public String getPageMsg() {
        int resID = -1;
        if (this.f23rs.docLoaded) {
            if (this.f23rs.pdfRender.isPageBlank(this.f23rs.pageNum)) {
                resID = C0180R.string.cer_msg_blank_page;
            } else if (this.f23rs.pdfRender.isPageError(this.f23rs.pageNum)) {
                resID = C0180R.string.cer_msg_err_loading_page;
            } else if (this.f23rs.readMode && this.f23rs.pdfRender.getDrawWithBitmap(this.f23rs.pageNum)) {
                resID = C0180R.string.cer_msg_no_read_mode;
            }
        }
        if (resID != -1) {
            return this.res.getString(resID);
        }
        return null;
    }

    public int getPageNum() {
        return this.f23rs.pageNum;
    }

    Point getPagePoint(int pageNum, MotionEvent event) {
        return getPagePoint(pageNum, event.getX(), event.getY());
    }

    public Point getPagePoint(int pageNum, float x, float y) {
        float[] pts = {x, y};
        Matrix matrix = getMatrix(pageNum);
        Matrix inverse = new Matrix();
        matrix.invert(inverse);
        inverse.mapPoints(pts);
        return new Point(Math.round(pts[0]), Math.round(pts[1]));
    }

    public Rect getPageRect(int pageNum, XYRect xyRect) {
        Matrix matrix = getMatrix(pageNum);
        Matrix inverse = new Matrix();
        matrix.invert(inverse);
        RectF rectF = xyRect.getRectF();
        inverse.mapRect(rectF);
        Rect rect = new Rect();
        rectF.round(rect);
        return rect;
    }

    public int getScreenDPI() {
        DisplayMetrics dm = new DisplayMetrics();
        ((Activity) this.ctx).getWindowManager().getDefaultDisplay().getMetrics(dm);
        return Math.round(dm.density * 160.0f);
    }

    public Point getScreenPoint(int pageNum, float x, float y) {
        float[] pts = {x, y};
        Matrix matrix = getMatrix(pageNum);
        matrix.mapPoints(pts);
        return new Point(Math.round(pts[0]), Math.round(pts[1]));
    }

    public Rect getScreenRect(int pageNum, XYRect xyRect) {
        Matrix matrix = getMatrix(pageNum);
        RectF rectF = xyRect.getRectF();
        matrix.mapRect(rectF);
        Rect rect = new Rect();
        rectF.round(rect);
        return rect;
    }

    public int getScrollbarWH() {
        if (isOverlayingScrollBars()) {
            return 0;
        }
        return getVerticalScrollbarWidth();
    }

    public ObjRange getSearchRange() {
        return this.searchRange;
    }

    private int[] getSortedZoomPercents() {
        Vector<Integer> zoomPercents = new Vector<>();
        int wpzl = this.f23rs.f22rc.calcFitPageZoomLevel();
        int fwzl = this.f23rs.f22rc.calcFitWidthZoomLevel();
        zoomPercents.addElement(Integer.valueOf(wpzl));
        if (fwzl > wpzl + 200) {
            zoomPercents.addElement(Integer.valueOf(fwzl));
        }
        int minzl = fwzl + 200;
        for (int i = 1; i < this.f23rs.zoomLevels.length; i++) {
            if (this.f23rs.zoomLevels[i] > minzl) {
                zoomPercents.addElement(Integer.valueOf(this.f23rs.zoomLevels[i]));
            }
        }
        int[] zoomArray = new int[zoomPercents.size()];
        for (int i2 = 0; i2 < zoomArray.length; i2++) {
            zoomArray[i2] = zoomPercents.elementAt(i2).intValue();
        }
        return zoomArray;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getFitZoomLevel(XYRect pageRect) {
        return Math.min(this.f23rs.f22rc.calcFitZoomLevel(pageRect.width, pageRect.height), this.f23rs.zoomLevels[this.f23rs.zoomLevels.length - 1]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getZoomLevel() {
        if (this.f23rs.zoomLevel == 0) {
            return this.f23rs.f22rc.calcFitPageZoomLevel();
        }
        if (this.f23rs.zoomLevel == 1) {
            return this.f23rs.f22rc.calcFitWidthZoomLevel();
        }
        if (this.f23rs.zoomLevel == 2) {
            return this.f23rs.f22rc.calcFitHeightZoomLevel();
        }
        if (this.f23rs.zoomLevel == 3) {
            return this.f23rs.f22rc.calcFitPortraitZoomLevel();
        }
        return this.f23rs.zoomLevel;
    }

    public void gotoPage(final int pageNum, XYPoint refPt, boolean scrollToTopLeft, boolean updateSiblingViews) {
        boolean fitNewPage = false;
        int zoomLevel = getZoomLevel();
        if (this.f23rs.pageNum != pageNum) {
            this.searchRange = null;
            finishActionMode();
            this.activeLink = -1;
            this.activeLinkPressed = false;
            this.linkRects.setRects(null);
            if (inFlingToPageMode() && this.f23rs.pageNum != 0) {
                fitNewPage = zoomLevel == this.f23rs.f22rc.calcFitPageZoomLevel(this.f23rs.pageNum) && zoomLevel != this.f23rs.f22rc.calcFitPageZoomLevel(pageNum);
            }
            this.f23rs.pageBlocked = false;
            this.f23rs.pageFinished = false;
            this.f23rs.pageOptimized = false;
            this.f23rs.pageLinkified = false;
            this.f23rs.pageLinkRected = false;
            this.f23rs.pageNum = pageNum;
        }
        if (scrollToTopLeft) {
            refPt = new XYPoint(-this.f23rs.f22rc.getPagePadX(), -this.f23rs.f22rc.getPagePadY());
        }
        calcView(this.f23rs.readMode, this.f23rs.readMode ? this.f23rs.readingLevel : this.f23rs.zoomLevel, refPt, 2);
        int locType = this.f23rs.location.getType();
        boolean blockPage = this.f23rs.readMode || locType == 2 || locType == 4 || locType == 5;
        DisplayMetrics dm = new DisplayMetrics();
        ((Activity) this.ctx).getWindowManager().getDefaultDisplay().getMetrics(dm);
        this.f23rs.pdfRender.loadPdfPage(pageNum, this.f23rs.f22rc.hUserDPI, this.f23rs.f22rc.vUserDPI, this.f23rs.f22rc.hDevDPI, this.f23rs.f22rc.vDevDPI, dm.widthPixels, dm.heightPixels, this.f23rs.readMode, blockPage);
        if (inFlingToPageMode() && (fitNewPage || zoomLevel < this.f23rs.f22rc.calcFitPageZoomLevel(pageNum))) {
            post(new Runnable() { // from class: com.cerience.reader.app.RenderView.6
                @Override // java.lang.Runnable
                public void run() {
                    RenderView.this.performZoom(RenderView.this.f23rs.f22rc.getUserRect(pageNum, true));
                }
            });
        }
        if (updateSiblingViews) {
            updateSiblingViews(false);
        }
        if (!this.showedBars) {
            if (Prefs.getShowToolbars(this.ctx)) {
                showOverlayBars(true);
            } else if (!Prefs.getCommentingTools(this.ctx).equals("hidden") && Prefs.getToolbarPinned(this.ctx)) {
                this.toolbar.show(true);
            }
            this.showedBars = true;
        }
    }

    public void gotoLocation(int destPageNum, int locType, Object locObj, int locOpt, boolean saveHistory) {
        if (saveHistory) {
            saveHistory();
        }
        this.f23rs.location.set(locType, locObj, locOpt);
        gotoPage(destPageNum, null, false, true);
        this.allowPageSync = false;
    }

    public void gotoURI(String uri) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(uri));
            this.ctx.startActivity(intent);
        } catch (Exception e) {
            Utils.showAlertDlg(this.ctx, C0180R.string.cer_err_browser_disabled, false);
        }
    }

    public boolean isReadingView() {
        return this.f23rs.readMode;
    }

    private boolean isTrackBallSlop(int hint, int dx, int dy) {
        if (hint == 6) {
            if (dx > 0) {
                if (this.trackBallDeltaX < 0) {
                    this.trackBallDeltaX = 0;
                }
                this.trackBallDeltaX++;
            } else if (dx < 0) {
                if (this.trackBallDeltaX > 0) {
                    this.trackBallDeltaX = 0;
                }
                this.trackBallDeltaX--;
            }
            if (dy > 0) {
                if (this.trackBallDeltaY < 0) {
                    this.trackBallDeltaY = 0;
                }
                this.trackBallDeltaY++;
            } else if (dy < 0) {
                if (this.trackBallDeltaY > 0) {
                    this.trackBallDeltaY = 0;
                }
                this.trackBallDeltaY--;
            }
            if ((dx != 0 && Math.abs(this.trackBallDeltaX) < 3) || (dy != 0 && Math.abs(this.trackBallDeltaY) < 3)) {
                return true;
            }
        }
        this.trackBallDeltaY = 0;
        this.trackBallDeltaX = 0;
        return false;
    }

    public void loadDoc(final String pathName, final String password) {
        if (!this.f23rs.docCancelled) {
            this.loadDocThread = new Thread() { // from class: com.cerience.reader.app.RenderView.7
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    RenderView renderView;
                    int err = -1;
                    RenderView.this.f23rs.docError = false;
                    try {
                        try {
                            try {
                                RenderView.this.f23rs.f21ph.pdfUpdate(2, 0);
                                if (pathName != null) {
                                    RenderView.this.f23rs.pdfRender.loadFile(pathName, password, RenderView.this.f23rs.f21ph);
                                } else {
                                    err = C0180R.string.cer_err_out_of_memory;
                                }
                            } catch (OpenFileException e) {
                                err = C0180R.string.cer_err_open_file;
                            } catch (Exception e2) {
                                err = RenderView.this.f23rs.pdfRender != null ? C0180R.string.cer_err_open_unknown : -1;
                            }
                        } catch (BadCatalogException e3) {
                            err = C0180R.string.cer_err_bad_catalog;
                        } catch (DamagedException e4) {
                            err = C0180R.string.cer_err_damaged_file;
                        } catch (EncryptedException e5) {
                            if (PDFError.nonStandardSecurityHandler) {
                                err = C0180R.string.cer_err_non_standard_security_handler;
                                PDFError.nonStandardSecurityHandler = false;
                            } else {
                                RenderView.this.f23rs.f21ph.pdfUpdate(4, 0);
                            }
                        } catch (OutOfMemoryError e6) {
                            err = C0180R.string.cer_err_out_of_memory;
                        }
                    } finally {
                        RenderView.this.loadDocThread = null;
                        if (-1 != -1) {
                            RenderView.this.f23rs.f21ph.pdfUpdate(1, -1);
                        }
                    }
                }
            };
            this.loadDocThread.start();
        }
    }

    public void performZoom(XYRect pageRect) {
        if (!this.f23rs.readMode) {
            int zoomLevel = getFitZoomLevel(pageRect);
            Point pagePt = new Point(pageRect.f166x + (pageRect.width / 2), pageRect.f167y + (pageRect.height / 2));
            performZoom(zoomLevel, pagePt);
        }
    }

    public void performZoom(int zoomLevel) {
        if (syncVisiblePage()) {
            if (zoomLevel == 1) {
                zoomLevel = this.f23rs.f22rc.calcFitWidthZoomLevel();
            }
            calcView(this.f23rs.readMode, zoomLevel, new XYPoint(getClientWidth() / 2, getClientHeight() / 2), 1);
            invalidate();
        }
    }

    public void performZoom(int zoomLevel, Point pagePt) {
        float interp;
        int nextZoomLevel;
        int curZoomLevel = getZoomLevel();
        long startTime = System.currentTimeMillis();
        this.doubleTapZooming = true;
        int curPriority = Thread.currentThread().getPriority();
        Thread.currentThread().setPriority(10);
        int pdfPriority = this.f23rs.pdfRender.setPriority(1);
        DecelerateInterpolator decel = new DecelerateInterpolator();
        while (this.f23rs != null && this.f23rs.pdfRender != null) {
            long curTime = System.currentTimeMillis();
            if (this.f23rs.pdfRender.isBitmapCacheEnabled()) {
                interp = Math.min(1.0f, (curTime - startTime) / 300.0f);
            } else {
                interp = 1.0f;
            }
            float interp2 = decel.getInterpolation(interp);
            if (zoomLevel > curZoomLevel) {
                nextZoomLevel = curZoomLevel + ((int) ((zoomLevel - curZoomLevel) * interp2));
            } else {
                nextZoomLevel = curZoomLevel - ((int) ((curZoomLevel - zoomLevel) * interp2));
            }
            Point screenPt = getScreenPoint(this.f23rs.pageNum, pagePt.x, pagePt.y);
            calcView(this.f23rs.readMode, nextZoomLevel, new XYPoint(screenPt.x, screenPt.y), 1);
            if (interp2 >= 1.0f) {
                break;
            } else {
                invalidate();
            }
        }
        this.doubleTapZooming = false;
        invalidate();
        Thread.currentThread().setPriority(curPriority);
        this.f23rs.pdfRender.setPriority(pdfPriority);
    }

    public void rotate(int amount) {
        this.f23rs.rotation += amount;
        if (this.f23rs.rotation < 0) {
            this.f23rs.rotation += 360;
        } else if (this.f23rs.rotation >= 360) {
            this.f23rs.rotation -= 360;
        }
        invalidate();
    }

    public void saveRecent() {
        if (this.f23rs != null && this.f23rs.docLoaded && this.f23rs.f22rc != null && this.f23rs.fileItem != null && this.f23rs.tempFile == null) {
            RecentDocuments.RecentDocumentInfo rdi = new RecentDocuments.RecentDocumentInfo();
            rdi.fileItem = this.f23rs.fileItem;
            rdi.pageNum = this.f23rs.pageNum;
            rdi.readMode = this.f23rs.readMode;
            if (this.f23rs.readMode) {
                rdi.viewLevel = this.f23rs.readingLevel;
            } else if (this.f23rs.f22rc != null && this.f23rs.zoomLevel == this.f23rs.f22rc.calcFitWidthZoomLevel()) {
                rdi.viewLevel = 1;
            } else {
                rdi.viewLevel = this.f23rs.zoomLevel;
            }
            XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
            rdi.xScroll = this.f23rs.scroll.f164x - devRect.f166x;
            rdi.yScroll = this.f23rs.scroll.f165y - devRect.f167y;
            rdi.rotation = this.f23rs.rotation;
            RecentDocuments.add(this.ctx, rdi);
        }
    }

    public boolean scrollDelta(int dx, int dy, int hint) {
        boolean scrolled = false;
        if (this.f23rs == null || this.f23rs.f22rc == null) {
            return false;
        }
        if (hint == 4 && this.flingManager.isFlinging()) {
            return false;
        }
        if (hint == 6 && (this.flingManager.isFlinging() || System.currentTimeMillis() < this.ignoreTrackballUntilTime)) {
            return false;
        }
        boolean flinging = hint == 1 || hint == 2 || hint == 3;
        if (!flinging && hint != 5 && inFlingToReadMode()) {
            boolean nextScreen = false;
            boolean prevScreen = false;
            if (isVerticalLayout()) {
                if (Math.abs(dy) > Math.abs(dx)) {
                    if (dy > 0) {
                        nextScreen = scrollScreenful(true, true);
                    } else {
                        prevScreen = scrollScreenful(false, true);
                    }
                }
            } else if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) {
                    nextScreen = scrollScreenful(true, true);
                } else {
                    prevScreen = scrollScreenful(false, true);
                }
            } else if (Math.abs(dy) > Math.abs(dx)) {
                if (dy > 0) {
                    nextScreen = scrollScreenful(true, true);
                } else {
                    prevScreen = scrollScreenful(false, true);
                }
            }
            if (nextScreen || prevScreen) {
                if (isTrackBallSlop(hint, dx, dy)) {
                    return false;
                }
                this.flingManager.stop();
                scrollScreenful(nextScreen, false);
                this.ignoreTrackballUntilTime = System.currentTimeMillis() + 500;
                return false;
            }
        }
        XYPoint oldPos = new XYPoint(this.f23rs.scroll);
        this.f23rs.scroll.f164x += dx;
        this.f23rs.scroll.f165y += dy;
        validateScroll(oldPos, flinging || hint == 5);
        if (inFlingToPageMode() && (hint == 4 || hint == 6)) {
            int newPage = -1;
            if (oldPos.f164x == this.f23rs.scroll.f164x && Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0 && this.f23rs.pageNum < getNumPages()) {
                    newPage = this.f23rs.pageNum + 1;
                } else if (dx < 0 && this.f23rs.pageNum > 1) {
                    newPage = this.f23rs.pageNum - 1;
                }
            }
            if (oldPos.f165y == this.f23rs.scroll.f165y && Math.abs(dy) > Math.abs(dx)) {
                if (dy > 0 && this.f23rs.pageNum < getNumPages()) {
                    newPage = this.f23rs.pageNum + 1;
                } else if (dy < 0 && this.f23rs.pageNum > 1) {
                    newPage = this.f23rs.pageNum - 1;
                }
            }
            if (newPage != -1) {
                if (isTrackBallSlop(hint, dx, dy)) {
                    return false;
                }
                this.flingManager.stop();
                scrollToPage(newPage, true);
                this.ignoreTrackballUntilTime = System.currentTimeMillis() + 500;
                return false;
            }
        }
        if (oldPos.f164x != this.f23rs.scroll.f164x || oldPos.f165y != this.f23rs.scroll.f165y) {
            scrolled = true;
            postInvalidate();
            if (isOverlayingScrollBars()) {
                awakenScrollBars();
            }
        }
        if ((hint == 3 || hint == 4 || hint == 6) && !inFlingToReadMode()) {
            this.allowPageSync = true;
            syncVisiblePage();
        }
        updateSiblingViews(false);
        return scrolled;
    }

    public boolean scrollScreenful(boolean nextReflowPos, boolean testOnly) {
        boolean success = false;
        XYPoint pos = nextReflowPos ? this.f23rs.f22rc.getNextReflowPos(this.f23rs.scroll) : this.f23rs.f22rc.getPrevReflowPos(this.f23rs.scroll);
        if (pos != null) {
            if (!testOnly) {
                this.flingManager.start(this.f23rs.scroll.f164x - pos.f164x, this.f23rs.scroll.f165y - pos.f165y, 500);
            }
            success = true;
        } else if (nextReflowPos && this.f23rs.pageNum < getNumPages()) {
            if (!testOnly) {
                gotoLocation(this.f23rs.pageNum + 1, 9, null, 0, false);
            }
            success = true;
        } else if (!nextReflowPos && this.f23rs.pageNum > 1) {
            if (!testOnly) {
                gotoLocation(this.f23rs.pageNum - 1, 6, null, 0, false);
            }
            success = true;
        }
        if (!testOnly && success) {
            this.activeLink = -1;
        }
        return success;
    }

    public void scrollToLocation() {
        ObjRange ttsRange;
        int type = this.f23rs.location.getType();
        int opt = this.f23rs.location.getOptions();
        if (type != 0) {
            XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
            if (type == 1 || type == 8 || type == 5) {
                XYRect locRect = this.f23rs.location.getRect();
                if (this.f23rs.readMode) {
                    Vector<XYRect> xyRects = new Vector<>();
                    xyRects.add(locRect);
                    PageRect pageRect = null;
                    if (type == 5) {
                        pageRect = this.f23rs.pdfRender.getPageRectFromTextRects(xyRects, false, this.f23rs.readMode, this.f23rs.pageNum);
                    } else if (type == 1) {
                        pageRect = this.f23rs.pdfRender.getPageRectFromImageRects(xyRects, this.f23rs.readMode, this.f23rs.pageNum);
                    }
                    if (pageRect != null && pageRect.rects != null) {
                        Rect screenRect = getScreenRect(this.f23rs.pageNum, pageRect.rects.firstElement());
                        if (isVerticalLayout()) {
                            this.f23rs.scroll.f165y = devRect.f167y + screenRect.top;
                        } else {
                            this.f23rs.scroll.f164x = devRect.f166x + screenRect.left;
                        }
                    }
                } else {
                    int pad = Utils.calcScaledPixelSize(this.ctx, 10);
                    Point screenPoint = getScreenPoint(this.f23rs.pageNum, locRect.f166x, locRect.f167y);
                    scrollDelta(screenPoint.x - pad, screenPoint.y - pad, 0);
                }
            } else if (type == 9) {
                if (isVerticalLayout()) {
                    this.f23rs.scroll.f165y = devRect.f167y;
                } else {
                    this.f23rs.scroll.f164x = devRect.f166x;
                }
            } else if (type == 6) {
                if (isVerticalLayout()) {
                    this.f23rs.scroll.f165y = (devRect.f167y + devRect.height) - getHeight();
                } else {
                    this.f23rs.scroll.f164x = (devRect.f166x + devRect.width) - getWidth();
                }
            } else if (type == 7) {
                XYPoint locPoint = this.f23rs.location.getPoint();
                this.f23rs.scroll.f164x = devRect.f166x + locPoint.f164x;
                this.f23rs.scroll.f165y = devRect.f167y + locPoint.f165y;
            } else if (type == 4) {
                ObjRange locRange = this.f23rs.location.getRange();
                XYPoint offset = this.f23rs.pdfRender.getScrollOffset(locRange, this.f23rs.pageNum, this.f23rs.readMode);
                if (this.f23rs.readMode) {
                    if (isVerticalLayout()) {
                        this.f23rs.scroll.f165y = devRect.f167y + offset.f165y;
                    } else {
                        this.f23rs.scroll.f164x = devRect.f166x + offset.f164x;
                    }
                } else {
                    Point screenPoint2 = getScreenPoint(this.f23rs.pageNum, offset.f164x, offset.f165y);
                    scrollDelta(screenPoint2.x, screenPoint2.y, 0);
                }
            } else if (type == 10) {
                XYPoint locPoint2 = this.f23rs.location.getPoint();
                XYPoint devPoint = this.f23rs.pdfRender.cvtScaledUserToDev(locPoint2.f164x, locPoint2.f165y, this.f23rs.pageNum);
                if (this.f23rs.readMode) {
                    XYPoint offset2 = this.f23rs.pdfRender.getScrollOffset(devPoint, this.f23rs.pageNum, this.f23rs.readMode);
                    if (isVerticalLayout()) {
                        this.f23rs.scroll.f165y = devRect.f167y + offset2.f165y;
                        if (opt == 1) {
                            this.f23rs.scroll.f164x -= getWidth() / 2;
                            this.f23rs.scroll.f165y -= getHeight() / 2;
                        }
                    } else {
                        this.f23rs.scroll.f164x = devRect.f166x + offset2.f164x;
                    }
                } else {
                    Point screenPoint3 = getScreenPoint(this.f23rs.pageNum, devPoint.f164x, devPoint.f165y);
                    if (opt == 1) {
                        screenPoint3.x -= getWidth() / 2;
                        screenPoint3.y -= getHeight() / 2;
                    }
                    scrollDelta(screenPoint3.x, screenPoint3.y, 0);
                }
            } else if (type == 2) {
                String searchLocation = this.f23rs.location.getString();
                int colonIndex = searchLocation.indexOf(58);
                int keywordIndex = Integer.parseInt(searchLocation.substring(0, colonIndex));
                String keyword = searchLocation.substring(colonIndex + 1);
                String pageText = this.f23rs.pdfRender.getPageText(this.f23rs.pageNum);
                if (pageText != null) {
                    Pattern p = Pattern.compile(keyword, 18);
                    Matcher m = p.matcher(pageText);
                    int index = 0;
                    while (m.find()) {
                        if (index == keywordIndex) {
                            this.searchRange = new ObjRange(m.start(), m.end() - 1);
                            PageRect pageRect2 = this.f23rs.pdfRender.getPageRectFromObjRange(this.searchRange, false, this.f23rs.readMode, this.f23rs.pageNum);
                            ensureVisible(pageRect2);
                            break;
                        }
                        index++;
                    }
                }
            } else if (type == 3 && (ttsRange = this.ttsHelper.getObjRange()) != null) {
                PageRect pageRect3 = this.f23rs.pdfRender.getPageRectFromObjRange(ttsRange, false, this.f23rs.readMode, this.f23rs.pageNum);
                ensureVisible(pageRect3);
            }
            this.allowPageSync = true;
            this.f23rs.location.reset();
            validateScroll(null, false);
        }
    }

    boolean scrollToPage(int pageNum, boolean animate) {
        int dx = 0;
        int dy = 0;
        XYRect devRect = this.f23rs.f22rc.getDevRect(pageNum);
        if (inFlingToPageMode()) {
            int clientWidth = getClientWidth();
            int clientHeight = getClientHeight();
            if (isHorizontalLayout()) {
                int leftDx = (this.f23rs.scroll.f164x - devRect.f166x) + 5;
                int rightDx = (((this.f23rs.scroll.f164x + clientWidth) - devRect.f166x) - devRect.width) - 5;
                if (devRect.width <= clientWidth) {
                    dx = this.f23rs.scroll.f164x - (devRect.f166x - ((clientWidth - devRect.width) / 2));
                } else if (pageNum < this.f23rs.pageNum) {
                    dx = rightDx;
                } else if (pageNum > this.f23rs.pageNum) {
                    dx = leftDx;
                } else if (rightDx > 0) {
                    dx = rightDx;
                } else if (leftDx < 0) {
                    dx = leftDx;
                }
                if (pageNum != this.f23rs.pageNum) {
                    if (devRect.width < clientWidth) {
                        dx = this.f23rs.scroll.f164x - (devRect.f166x - ((clientWidth - devRect.width) / 2));
                    } else if (pageNum > this.f23rs.pageNum) {
                        dx = leftDx;
                    } else {
                        dx = rightDx;
                    }
                    dy = devRect.height <= clientHeight ? this.f23rs.scroll.f165y - (devRect.f167y - ((clientHeight - devRect.height) / 2)) : (this.f23rs.scroll.f165y - devRect.f167y) + 5;
                }
            } else {
                int topDy = (this.f23rs.scroll.f165y - devRect.f167y) + 5;
                int bottomDy = (((this.f23rs.scroll.f165y + clientHeight) - devRect.f167y) - devRect.height) - 5;
                if (devRect.height <= clientHeight) {
                    dy = this.f23rs.scroll.f165y - (devRect.f167y - ((clientHeight - devRect.height) / 2));
                } else if (pageNum < this.f23rs.pageNum) {
                    dy = bottomDy;
                } else if (pageNum > this.f23rs.pageNum) {
                    dy = topDy;
                } else if (bottomDy > 0) {
                    dy = bottomDy;
                } else if (topDy < 0) {
                    dy = topDy;
                }
                if (pageNum != this.f23rs.pageNum) {
                    if (devRect.height < clientHeight) {
                        dy = this.f23rs.scroll.f165y - (devRect.f167y - ((clientHeight - devRect.height) / 2));
                    } else if (pageNum > this.f23rs.pageNum) {
                        dy = topDy;
                    } else {
                        dy = bottomDy;
                    }
                    dx = devRect.width < clientWidth ? this.f23rs.scroll.f164x - (devRect.f166x - ((clientWidth - devRect.width) / 2)) : this.f23rs.scroll.f164x;
                }
            }
        } else if (pageNum != this.f23rs.pageNum) {
            dx = (this.f23rs.scroll.f164x - devRect.f166x) + this.f23rs.f22rc.getPagePadX();
            dy = (this.f23rs.scroll.f165y - devRect.f167y) + this.f23rs.f22rc.getPagePadY();
        }
        if (dx != 0 || dy != 0) {
            if (animate) {
                this.flingManager.start(dx, dy, 500);
                this.scrollingToPage = true;
            } else {
                this.f23rs.scroll.f164x -= dx;
                this.f23rs.scroll.f164x -= dy;
                invalidate();
            }
            return true;
        }
        return false;
    }

    public void setColorMode(int backColor, int foreColor) {
        ColorMode cm = new ColorMode(backColor, foreColor);
        this.f23rs.f22rc.reset(true);
        this.f23rs.pdfRender.setColorMode(cm);
        postInvalidate();
        Prefs.setBackColor(this.ctx, backColor);
        Prefs.setForeColor(this.ctx, foreColor);
    }

    public void setReadMode(boolean readMode) {
        cancelSelection(false);
        if (!readMode) {
            this.f23rs.zoomLevel = getOrientationZoomLevel();
        }
        calcView(readMode, readMode ? this.f23rs.readingLevel : this.f23rs.zoomLevel, null, 0);
        this.toolbar.update();
        invalidate();
    }

    public void setSearchColor(int color) {
        this.searchColor = color;
    }

    public void setSearchRange(ObjRange searchRange) {
        this.searchRange = searchRange;
    }

    boolean syncVisiblePage() {
        int mostVisiblePage;
        if (this.f23rs == null || this.f23rs.f22rc == null || !this.allowPageSync || (mostVisiblePage = this.f23rs.f22rc.getMostVisiblePage(this.f23rs.scroll)) == this.f23rs.pageNum) {
            return true;
        }
        gotoPage(mostVisiblePage, null, false, true);
        return false;
    }

    public void updateLayout() {
        int layout;
        if (Prefs.getPageNavigation(this.ctx).equalsIgnoreCase("cont")) {
            layout = 131073;
        } else if (Prefs.getPageNavigation(this.ctx).equalsIgnoreCase("horz")) {
            layout = 65538;
        } else {
            layout = 131074;
        }
        if (this.f23rs != null && this.f23rs.f22rc != null && layout != this.f23rs.f22rc.getLayout()) {
            int mostVisiblePage = this.f23rs.f22rc.getMostVisiblePage(null);
            this.f23rs.layout = layout;
            this.f23rs.f22rc.setLayout(layout);
            if (this.f23rs.readMode) {
                XYPoint refPt = new XYPoint(-this.f23rs.f22rc.getPagePadX(), -this.f23rs.f22rc.getPagePadY());
                calcView(true, this.f23rs.readingLevel, refPt, 2);
            } else {
                if (mostVisiblePage != this.f23rs.pageNum) {
                    XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                    this.f23rs.scroll.f164x = (devRect.f166x + (devRect.width / 2)) - (getWidth() / 2);
                    this.f23rs.scroll.f165y = (devRect.f167y + (devRect.height / 2)) - (getHeight() / 2);
                }
                validateScroll(null, false);
                this.f23rs.f22rc.updateScroll(this.f23rs.scroll);
            }
            invalidate();
        }
        if (Prefs.getCommentingTools(this.ctx).equals("hidden")) {
            this.toolbar.show(false);
        } else if (this.overlayBars.getVisibility() == 0 && !this.toolbar.show(true)) {
            this.toolbar.update();
        }
    }

    public void updateSiblingViews(boolean invalidateOnly) {
        ((RenderScreen) this.ctx).updateSiblingViews(invalidateOnly);
    }

    @Override // android.view.View
    public void bringToFront() {
        ViewGroup layout = (ViewGroup) getParent();
        requestFocus();
        layout.bringChildToFront(this);
        View view = findViewById(C0180R.id.cer_action_bar);
        if (view != null) {
            layout.bringChildToFront(view);
        }
        layout.bringChildToFront(this.overlayBars);
        layout.bringChildToFront(this.toolbar);
    }

    private void validateScroll(XYPoint curPos, boolean scrolling) {
        XYPoint scrollRange = this.f23rs.f22rc.getScrollRange();
        int clientWidth = getClientWidth();
        int clientHeight = getClientHeight();
        int xMin = 0;
        int yMin = 0;
        int xMax = Math.max(0, scrollRange.f164x - clientWidth);
        int yMax = Math.max(0, scrollRange.f165y - clientHeight);
        if (inFlingToReadMode()) {
            XYPoint firstPos = this.f23rs.f22rc.getFirstReflowPos();
            if (scrolling) {
                XYPoint lastPos = this.f23rs.f22rc.getLastReflowPos();
                xMin = firstPos.f164x;
                yMin = firstPos.f165y;
                xMax = lastPos.f164x;
                yMax = lastPos.f165y;
            } else if (isVerticalLayout()) {
                yMax = firstPos.f165y;
                yMin = yMax;
                XYPoint pos = this.f23rs.f22rc.getNextReflowPos(firstPos);
                while (pos != null) {
                    if (pos.f165y <= this.f23rs.scroll.f165y) {
                        yMax = pos.f165y;
                        yMin = yMax;
                    }
                    pos = this.f23rs.f22rc.getNextReflowPos(pos);
                }
            } else {
                xMax = firstPos.f164x;
                xMin = xMax;
                XYPoint pos2 = this.f23rs.f22rc.getNextReflowPos(firstPos);
                while (pos2 != null) {
                    if (pos2.f164x <= this.f23rs.scroll.f164x) {
                        xMax = pos2.f164x;
                        xMin = xMax;
                    }
                    pos2 = this.f23rs.f22rc.getNextReflowPos(pos2);
                }
            }
        } else if (inFlingToPageMode()) {
            if (!scrolling) {
                XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                if (!isHorizontalLayout()) {
                    xMin = devRect.f166x - Math.max((clientWidth - devRect.width) / 2, 5);
                    xMax = ((devRect.f166x + devRect.width) + Math.max((clientWidth - devRect.width) / 2, 5)) - clientWidth;
                    if (devRect.height > clientHeight) {
                        if (devRect.f167y - 5 > this.f23rs.scroll.f165y) {
                            yMax = devRect.f167y - 5;
                            yMin = yMax;
                        } else if (devRect.f167y + devRect.height + 5 < this.f23rs.scroll.f165y + clientHeight) {
                            yMax = ((devRect.f167y + devRect.height) + 5) - clientHeight;
                            yMin = yMax;
                        }
                    } else {
                        yMax = devRect.f167y - ((clientHeight - devRect.height) / 2);
                        yMin = yMax;
                    }
                } else {
                    if (devRect.width > clientWidth) {
                        if (devRect.f166x - 5 > this.f23rs.scroll.f164x) {
                            xMax = devRect.f166x - 5;
                            xMin = xMax;
                        } else if (devRect.f166x + devRect.width + 5 < this.f23rs.scroll.f164x + clientWidth) {
                            xMax = ((devRect.f166x + devRect.width) + 5) - clientWidth;
                            xMin = xMax;
                        }
                    } else {
                        xMax = devRect.f166x - ((clientWidth - devRect.width) / 2);
                        xMin = xMax;
                    }
                    yMin = devRect.f167y - Math.max((clientHeight - devRect.height) / 2, 5);
                    yMax = ((devRect.f167y + devRect.height) + Math.max((clientHeight - devRect.height) / 2, 5)) - clientHeight;
                }
            } else if (!this.scrollingToPage) {
                XYRect devRectCur = this.f23rs.f22rc.getDevRect(this.f23rs.f22rc.getMostVisiblePage(this.f23rs.scroll));
                XYRect devRectFirst = this.f23rs.f22rc.getDevRect(1);
                XYRect devRectLast = this.f23rs.f22rc.getDevRect(getNumPages());
                if (isHorizontalLayout()) {
                    xMin = devRectFirst.f166x - Math.max((clientWidth - devRectFirst.width) / 2, 5);
                    xMax = Math.max(0, ((devRectLast.f166x + devRectLast.width) + Math.max((clientWidth - devRectLast.width) / 2, 5)) - clientWidth);
                    yMin = devRectCur.f167y - Math.max((clientHeight - devRectCur.height) / 2, 5);
                    yMax = Math.max(0, ((devRectCur.f167y + devRectCur.height) + Math.max((clientHeight - devRectCur.height) / 2, 5)) - clientHeight);
                } else {
                    xMin = devRectCur.f166x - Math.max((clientWidth - devRectCur.width) / 2, 5);
                    xMax = Math.max(0, ((devRectCur.f166x + devRectCur.width) + Math.max((clientWidth - devRectCur.width) / 2, 5)) - clientWidth);
                    yMin = devRectFirst.f167y - Math.max((clientHeight - devRectFirst.height) / 2, 5);
                    yMax = Math.max(0, ((devRectLast.f167y + devRectLast.height) + Math.max((clientHeight - devRectLast.height) / 2, 5)) - clientHeight);
                }
            }
        }
        int keyboardSize = this.selector.getSoftKeyboardSize();
        if (keyboardSize > 0 && isHorizontalLayout()) {
            XYRect devRect2 = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
            if (devRect2.height < clientHeight) {
                yMin = (getHeight() - clientHeight) / 2;
                yMax = (getHeight() - clientHeight) / 2;
            } else {
                yMin = devRect2.f167y - this.f23rs.f22rc.getPagePadY();
                yMax = (((devRect2.f167y + devRect2.height) + this.f23rs.f22rc.getPagePadY()) + 4) - clientHeight;
            }
            if (this.flingManager.isFlinging() && curPos != null) {
                yMin = Math.min(curPos.f165y, yMin);
                yMax = Math.max(curPos.f165y, yMax);
            }
        } else if (keyboardSize == 0 && isVerticalLayout() && curPos != null) {
            yMax = Math.max(curPos.f165y, yMax);
        }
        if (this.f23rs.scroll.f164x < xMin) {
            this.f23rs.scroll.f164x = xMin;
        } else if (this.f23rs.scroll.f164x > xMax) {
            this.f23rs.scroll.f164x = xMax;
        }
        if (this.f23rs.scroll.f165y < yMin) {
            this.f23rs.scroll.f165y = yMin;
        } else if (this.f23rs.scroll.f165y > yMax) {
            this.f23rs.scroll.f165y = yMax;
        }
    }

    public void zoomIn() {
        int newLevel = getNewViewLevel(-1, true);
        if (newLevel != -1) {
            performZoom(newLevel);
        }
    }

    public void zoomOut() {
        int newLevel = getNewViewLevel(-1, false);
        if (newLevel != -1) {
            performZoom(newLevel);
        }
    }

    @Override // android.view.View
    @TargetApi(8)
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (this.bookmarksPopup != null && this.bookmarksPopup.isShowing()) {
            this.bookmarksPopup.updateLayout(true);
        }
        if (this.commentsPopup != null && this.commentsPopup.isShowing()) {
            this.commentsPopup.updateLayout(true);
        }
        if (this.searchPopup != null && this.searchPopup.isShowing()) {
            this.searchPopup.updateLayout(true);
        }
        if (this.viewPopup != null && this.viewPopup.isShowing()) {
            this.viewPopup.updateLayout(this.actionBarHelper, C0180R.id.cer_menu_view, true);
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int viewLevel;
        int screenWidth = getWidth();
        int screenHeight = getHeight();
        if (screenWidth > 0 && screenHeight > 0) {
            if (this.f23rs != null && this.f23rs.docLoaded && this.f23rs.f22rc != null) {
                boolean reoriented = (this.f23rs.f22rc.getOrientation() == 0 || this.f23rs.f22rc.getOrientation() == this.res.getConfiguration().orientation) ? false : true;
                this.f23rs.f22rc.setOrientation(this.res.getConfiguration().orientation);
                int oldScreenWidth = this.f23rs.f22rc.getScreenWidth();
                int oldScreenHeight = this.f23rs.f22rc.getScreenHeight();
                boolean resized = (screenWidth == oldScreenWidth && screenHeight == oldScreenHeight) ? false : true;
                boolean rotated = this.f23rs.rotation != this.f23rs.f22rc.getRotation();
                if (reoriented || resized || rotated) {
                    XYRect oldDevRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                    XYPoint oldRefPt = new XYPoint(this.f23rs.scroll.f164x - oldDevRect.f166x, this.f23rs.scroll.f165y - oldDevRect.f167y);
                    boolean wasFitPage = false;
                    boolean wasFitWidth = false;
                    boolean wasFitHeight = false;
                    boolean wasFitPortrait = false;
                    int curZoomLevel = this.f23rs.zoomLevel;
                    if (resized) {
                        wasFitPage = isFitPageZoomLevel();
                        wasFitWidth = isFitWidthZoomLevel();
                        wasFitHeight = isFitHeightZoomLevel();
                        wasFitPortrait = isFitPortraitZoomLevel();
                    }
                    if (rotated) {
                        this.f23rs.f22rc.setRotation(this.f23rs.rotation);
                    }
                    this.f23rs.f22rc.setScreenSize(screenWidth, screenHeight);
                    this.f23rs.f22rc.setBackDrawable(getBackgroundDrawable());
                    if (this.f23rs.readMode) {
                        viewLevel = this.f23rs.readingLevel;
                    } else if (reoriented || rotated) {
                        viewLevel = getOrientationZoomLevel();
                        if (inFlingToPageMode()) {
                            viewLevel = Math.max(viewLevel, this.f23rs.f22rc.calcFitPageZoomLevel(this.f23rs.pageNum));
                        }
                    } else if (wasFitPage) {
                        viewLevel = 0;
                    } else if (wasFitWidth) {
                        viewLevel = 1;
                    } else if (wasFitHeight) {
                        viewLevel = 2;
                    } else if (wasFitPortrait) {
                        viewLevel = 3;
                    } else {
                        viewLevel = Math.max(curZoomLevel, this.f23rs.f22rc.calcFitPageZoomLevel());
                    }
                    calcView(this.f23rs.readMode, viewLevel, null, 0);
                    if (this.f23rs.f22rc.getMostVisiblePage(null) != this.f23rs.pageNum || wasFitHeight) {
                        XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                        this.f23rs.scroll.f164x = (devRect.f166x + (devRect.width / 2)) - (getClientWidth() / 2);
                        this.f23rs.scroll.f165y = (devRect.f167y + (devRect.height / 2)) - (getClientHeight() / 2);
                    } else if (this.f23rs.readMode && resized) {
                        XYRect devRect2 = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                        if (isHorizontalLayout()) {
                            this.f23rs.scroll.f164x = devRect2.f166x + ((int) ((((long) devRect2.width) * ((long) oldRefPt.f164x)) / ((long) oldDevRect.width)));
                            this.f23rs.scroll.f165y = 0;
                        } else {
                            this.f23rs.scroll.f164x = 0;
                            this.f23rs.scroll.f165y = devRect2.f167y + ((int) ((((long) devRect2.height) * ((long) oldRefPt.f165y)) / ((long) oldDevRect.height)));
                        }
                    }
                    validateScroll(null, false);
                }
                boolean drawObjects = (this.doubleTapZooming || this.scaleDetector.isInProgress() || (!this.f23rs.readMode && !this.f23rs.pageFinished && !this.f23rs.pdfRender.isPageCached(this.f23rs.pageNum) && this.f23rs.pdfRender.getUseBitmapForProgress())) ? false : true;
                if (this.pageTurnActive) {
                    drawObjects = this.f23rs.readMode;
                }
                this.f23rs.f22rc.drawPages(canvas, this.f23rs.scroll, getPageMsg(), drawObjects);
                if (this.selector.type() == 4) {
                    this.selector.draw(canvas);
                    this.f23rs.f22rc.drawPageAnnotations(canvas);
                } else {
                    this.f23rs.f22rc.drawPageAnnotations(canvas);
                    this.selector.draw(canvas);
                }
                this.selector.drawHandles(canvas);
                drawFormFieldHighlights(canvas);
                drawSearchResults(canvas);
                drawTTSHighlight(canvas);
                drawLink(canvas, this.activeLink, this.activeLinkPressed);
                drawSelection(canvas);
                drawSelectionCursor(canvas);
                drawMagnifier(canvas);
                if (this.pageTurnActive) {
                    drawPageTurn(canvas);
                    return;
                }
                return;
            }
            Paint paint = new Paint();
            paint.setColor(-16777216);
            Rect screenRect = new Rect(0, 0, screenWidth, screenHeight);
            canvas.drawRect(screenRect, paint);
            if (this.f23rs != null) {
                if (this.f23rs.docPending) {
                    this.f23rs.docPending = false;
                    if (this.f23rs.docLoaded) {
                        this.f23rs.f21ph.pdfUpdate(3, 0);
                        return;
                    } else {
                        loadDoc(this.f23rs.fileItem.getPath(), this.f23rs.password);
                        return;
                    }
                }
                if (this.f23rs.docError) {
                    Utils.drawMsg(canvas, screenRect, this.res.getString(C0180R.string.cer_msg_err_loading_file));
                }
            }
        }
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (this.f23rs != null && this.f23rs.docLoaded) {
            if (keyCode == KEYCODE_FORWARD_DEL || keyCode == KEYCODE_CTRL_RIGHT) {
                return true;
            }
            if (keyCode != 24 && keyCode != 25 && keyCode != 4) {
                if (this.ttsHelper.isActive(true)) {
                    return true;
                }
            } else {
                if (!this.ttsHelper.isActive(false) && keyCode == 24 && Prefs.getVolumeKeyNavigation(this.ctx)) {
                    if (isReadingView()) {
                        if (!scrollScreenful(false, true)) {
                            return true;
                        }
                        scrollScreenful(false, false);
                        return true;
                    }
                    if (getPageNum() <= 1) {
                        return true;
                    }
                    scrollToPage(getPageNum() - 1, true);
                    return true;
                }
                if (!this.ttsHelper.isActive(false) && keyCode == 25 && Prefs.getVolumeKeyNavigation(this.ctx)) {
                    if (isReadingView()) {
                        if (!scrollScreenful(true, true)) {
                            return true;
                        }
                        scrollScreenful(true, false);
                        return true;
                    }
                    if (getPageNum() >= getNumPages()) {
                        return true;
                    }
                    scrollToPage(getPageNum() + 1, true);
                    return true;
                }
            }
            switch (keyCode) {
                case 19:
                    if (this.selectionMode == 6 || this.selectionMode == 7) {
                        moveSelectionCursor(0, -Math.max(event.getRepeatCount(), 3));
                        return true;
                    }
                    if (activateLinkOnNonTouchEvent(0.0f, -1.0f)) {
                        return true;
                    }
                    scrollDelta(0, (-getClientHeight()) / 10, 4);
                    return true;
                case PdfAnnot.SOUND /* 20 */:
                    if (this.selectionMode == 6 || this.selectionMode == 7) {
                        moveSelectionCursor(0, Math.max(event.getRepeatCount(), 3));
                        return true;
                    }
                    if (activateLinkOnNonTouchEvent(0.0f, 1.0f)) {
                        return true;
                    }
                    scrollDelta(0, getClientHeight() / 10, 4);
                    return true;
                case PdfAnnot.WIDGET /* 21 */:
                    if (this.selectionMode == 6 || this.selectionMode == 7) {
                        moveSelectionCursor(-Math.max(event.getRepeatCount(), 3), 0);
                        return true;
                    }
                    if (activateLinkOnNonTouchEvent(-1.0f, 0.0f)) {
                        return true;
                    }
                    scrollDelta((-getClientWidth()) / 10, 0, 4);
                    return true;
                case 22:
                    if (this.selectionMode == 6 || this.selectionMode == 7) {
                        moveSelectionCursor(Math.max(event.getRepeatCount(), 3), 0);
                        return true;
                    }
                    if (activateLinkOnNonTouchEvent(1.0f, 0.0f)) {
                        return true;
                    }
                    scrollDelta(getClientWidth() / 10, 0, 4);
                    return true;
                case 23:
                case 66:
                    if (this.selectionMode == 6 || this.selectionMode == 7) {
                        clickSelectionCursor();
                        return true;
                    }
                    if (this.activeLink == -1) {
                        return true;
                    }
                    this.activeLinkPressed = true;
                    invalidate();
                    return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (this.f23rs != null) {
            if ((keyCode == 24 || keyCode == 25) && Prefs.getVolumeKeyNavigation(this.ctx)) {
                return true;
            }
            if (this.activeLink != -1) {
                if (keyCode == 66 || keyCode == 23) {
                    this.activeLinkPressed = false;
                    invalidate();
                    goToLink(this.activeLink);
                }
            } else if (keyCode == KEYCODE_FORWARD_DEL || keyCode == KEYCODE_CTRL_RIGHT) {
                return true;
            }
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        saveRecent();
        autoSaveIfPreferredAndPossible();
        return super.onSaveInstanceState();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        RectF rect;
        RectF rect2;
        XYRect hitRect0;
        XYRect hitRect1;
        if (this.f23rs == null || this.f23rs.f22rc == null || !this.f23rs.docLoaded) {
            return false;
        }
        if ((this.pageTurnActive && !this.pageTurnTouch) || this.ttsHelper.isActive(true)) {
            return true;
        }
        int x = (int) event.getX();
        int y = (int) event.getY();
        this.selectionPtEvent.set(x, y);
        if (event.getAction() == 0) {
            this.allowPageSync = false;
            this.initialTouchDownScrollPos.f164x = this.f23rs.scroll.f164x;
            this.initialTouchDownScrollPos.f165y = this.f23rs.scroll.f165y;
            if ((this.f23rs.f22rc.getLayout() & 1) == 1) {
                int pageNum = this.f23rs.f22rc.getPageFromPoint(new XYPoint(x, y));
                if (pageNum != this.f23rs.pageNum) {
                    gotoPage(pageNum, null, false, true);
                }
            }
        } else if (event.getAction() == 1) {
            this.allowPageSync = (this.f23rs.f22rc.getLayout() & 1) != 1;
            updateSiblingViews(true);
            updateActionBar();
        }
        if (this.longPressActive) {
            if (event.getAction() == 1) {
                this.longPressActive = false;
            }
            return true;
        }
        if (this.selector.onTouchEvent(event)) {
            return true;
        }
        if (this.selector.isCancelled()) {
            cancelSelection(false);
        }
        if (event.getAction() == 0) {
            if (this.selectionMode == 6 || this.selectionMode == 7) {
                this.selectionMode = 4;
                cancelSelection(false);
                invalidate();
            } else if (this.selectionMode == 2 && this.f23rs.supportsResizableSelections) {
                PageRect pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.selectionRange, false, this.f23rs.readMode, this.f23rs.pageNum);
                if (pageRect.rects.size() > 0) {
                    Bitmap bitmap = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_text_select_handle_left);
                    XYRect rect0 = pageRect.rects.firstElement();
                    boolean horz0 = this.f23rs.readMode || pageRect.wModes.firstElement().intValue() == 0;
                    if (horz0) {
                        Point pt = getScreenPoint(this.f23rs.pageNum, rect0.f166x, rect0.f167y + rect0.height);
                        hitRect0 = new XYRect(pt.x - bitmap.getWidth(), pt.y, bitmap.getWidth(), bitmap.getHeight());
                    } else {
                        Point pt2 = getScreenPoint(this.f23rs.pageNum, rect0.f166x + rect0.width, rect0.f167y);
                        hitRect0 = new XYRect(pt2.x, pt2.y - bitmap.getWidth(), bitmap.getHeight(), bitmap.getWidth());
                    }
                    XYRect rect1 = pageRect.rects.lastElement();
                    boolean horz1 = this.f23rs.readMode || pageRect.wModes.lastElement().intValue() == 0;
                    Point pt3 = getScreenPoint(this.f23rs.pageNum, rect1.f166x + rect1.width, rect1.f167y + rect1.height);
                    if (horz1) {
                        hitRect1 = new XYRect(pt3.x, pt3.y, bitmap.getWidth(), bitmap.getHeight());
                    } else {
                        hitRect1 = new XYRect(pt3.x, pt3.y, bitmap.getHeight(), bitmap.getWidth());
                    }
                    if (hitRect0.contains(x, y)) {
                        if (horz0) {
                            this.selectionPt0.x = rect1.f166x + rect1.width;
                            this.selectionPt0.y = rect1.f167y + (rect1.height / 2);
                            this.selectionPt1.x = rect0.f166x;
                            this.selectionPt1.y = rect0.f167y + (rect0.height / 2);
                        } else {
                            this.selectionPt0.x = rect1.f166x + (rect1.width / 2);
                            this.selectionPt0.y = rect1.f167y + rect1.height;
                            this.selectionPt1.x = rect0.f166x + (rect0.width / 2);
                            this.selectionPt1.y = rect0.f167y;
                        }
                        Point screenPt = getScreenPoint(this.f23rs.pageNum, this.selectionPt1.x, this.selectionPt1.y);
                        this.selectionPtOffset.x = screenPt.x - x;
                        this.selectionPtOffset.y = screenPt.y - y;
                        this.selectionMode = 4;
                        return true;
                    }
                    if (hitRect1.contains(x, y)) {
                        if (horz1) {
                            this.selectionPt0.x = rect0.f166x;
                            this.selectionPt0.y = rect0.f167y + (rect0.height / 2);
                            this.selectionPt1.x = rect1.f166x + rect1.width;
                            this.selectionPt1.y = rect1.f167y + (rect1.height / 2);
                        } else {
                            this.selectionPt0.x = rect0.f166x + (rect0.width / 2);
                            this.selectionPt0.y = rect0.f167y;
                            this.selectionPt1.x = rect1.f166x + (rect1.width / 2);
                            this.selectionPt1.y = rect1.f167y + rect1.height;
                        }
                        Point screenPt2 = getScreenPoint(this.f23rs.pageNum, this.selectionPt1.x, this.selectionPt1.y);
                        this.selectionPtOffset.x = screenPt2.x - x;
                        this.selectionPtOffset.y = screenPt2.y - y;
                        this.selectionMode = 4;
                        return true;
                    }
                }
            }
        }
        if (this.selectionMode == 3) {
            if (event.getAction() == 0) {
                this.selectionBlockObj = this.f23rs.pdfRender.getImageBlockObjFromPoint(getPagePoint(this.f23rs.pageNum, event), this.f23rs.readMode, this.f23rs.pageNum);
                if (this.selectionBlockObj != null) {
                    invalidate();
                }
            } else if (event.getAction() == 2) {
                if (this.selectionBlockObj != null) {
                    if (this.selectionBlockObj != this.f23rs.pdfRender.getImageBlockObjFromPoint(getPagePoint(this.f23rs.pageNum, event), this.f23rs.readMode, this.f23rs.pageNum)) {
                        this.selectionBlockObj = null;
                        invalidate();
                    }
                }
            } else if (event.getAction() == 1) {
                this.selectionMode = 1;
                invalidate();
                startActionMode();
            }
            return true;
        }
        if (this.selectionMode == 4) {
            if (event.getAction() == 0) {
                Point pagePt = getPagePoint(this.f23rs.pageNum, event);
                Point point = this.selectionPt0;
                Point point2 = this.selectionPt1;
                int i = pagePt.x;
                point2.x = i;
                point.x = i;
                Point point3 = this.selectionPt0;
                Point point4 = this.selectionPt1;
                int i2 = pagePt.y;
                point4.y = i2;
                point3.y = i2;
            } else if (event.getAction() == 2) {
                Point pagePt2 = getPagePoint(this.f23rs.pageNum, this.selectionPtOffset.x + x, this.selectionPtOffset.y + y);
                this.selectionPt1.x = pagePt2.x;
                this.selectionPt1.y = pagePt2.y;
                this.selectionRange = this.f23rs.pdfRender.getObjRangeFromPoints(this.selectionPt0, this.selectionPt1, false, this.f23rs.readMode, false, false, this.f23rs.pageNum);
                invalidate();
            } else if (event.getAction() == 1) {
                if (this.selectionRange != null) {
                    this.selectionMode = 2;
                    invalidate();
                    startActionMode();
                } else {
                    this.selectionMode = 0;
                    postInvalidate();
                }
            }
            return true;
        }
        if (this.selectionMode == 5) {
            if (event.getAction() == 2) {
                Point pagePt3 = getPagePoint(this.f23rs.pageNum, event);
                this.selectionRange = this.f23rs.pdfRender.getObjRangeFromPoints(pagePt3, pagePt3, false, this.f23rs.readMode, false, true, this.f23rs.pageNum);
                invalidate();
            } else if (event.getAction() == 1) {
                if (this.selectionRange != null) {
                    this.selectionMode = 2;
                    invalidate();
                    startActionMode();
                } else {
                    this.selectionMode = 0;
                    postInvalidate();
                }
            }
            return true;
        }
        if (this.pageTurnTouch) {
            if (event.getAction() == 0 && isPageTurnAnimated(this.f23rs.pageNum) && !this.pageTurnActive && this.selectionMode == 0) {
                XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
                devRect.translate(-this.f23rs.scroll.f164x, -this.f23rs.scroll.f165y);
                if (this.f23rs.readMode) {
                    rect = new RectF(getClientWidth() - 50, 0.0f, getClientWidth(), getClientHeight());
                } else {
                    rect = new RectF((devRect.f166x + devRect.width) - 50, devRect.f167y, devRect.f166x + devRect.width, devRect.f167y + devRect.height);
                }
                if (rect.contains(x, y)) {
                    if (this.f23rs.readMode && this.f23rs.f22rc.getNextReflowPos(this.f23rs.scroll) != null) {
                        this.pageTurnActive = true;
                        this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                        this.f23rs.scroll = this.f23rs.f22rc.getNextReflowPos(this.f23rs.scroll);
                    } else if (this.f23rs.pageNum < getNumPages()) {
                        this.pageTurnActive = true;
                        if (this.f23rs.readMode) {
                            this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                        } else {
                            this.pageTurnForeRect = devRect.getRectF();
                        }
                        devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum + 1);
                        this.f23rs.scroll.f164x = devRect.f166x - ((getClientWidth() - devRect.width) / 2);
                    }
                    if (this.pageTurnActive) {
                        this.pageTurnBackBitmap = this.f23rs.f22rc.f161bm;
                        this.pageTurnForeBitmap = this.f23rs.f22rc.f161bm.copy(this.f23rs.f22rc.f161bm.getConfig(), true);
                    }
                }
                if (!this.pageTurnActive) {
                    if (this.f23rs.readMode) {
                        rect2 = new RectF(0.0f, 0.0f, 50.0f, getClientHeight());
                    } else {
                        rect2 = new RectF(devRect.f166x, devRect.f167y, devRect.f166x + 50, devRect.f167y + devRect.height);
                    }
                    if (rect2.contains(x, y)) {
                        if (this.f23rs.readMode && this.f23rs.f22rc.getPrevReflowPos(this.f23rs.scroll) != null) {
                            this.pageTurnActive = true;
                            this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                            this.f23rs.scroll = this.f23rs.f22rc.getPrevReflowPos(this.f23rs.scroll);
                        } else if (this.f23rs.pageNum > 1) {
                            this.pageTurnActive = true;
                            if (this.f23rs.readMode) {
                                this.pageTurnForeRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
                            } else {
                                this.pageTurnForeRect = devRect.getRectF();
                            }
                            XYRect devRect2 = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum - 1);
                            this.f23rs.scroll.f164x = devRect2.f166x - ((getClientWidth() - devRect2.width) / 2);
                        }
                        if (this.pageTurnActive) {
                            this.pageTurnBackBitmap = this.f23rs.f22rc.f161bm.copy(this.f23rs.f22rc.f161bm.getConfig(), true);
                            this.pageTurnForeBitmap = this.f23rs.f22rc.f161bm;
                        }
                    }
                }
                if (this.pageTurnActive) {
                    this.pageTurnStartPt.set(x, y);
                    showOverlayBars(false);
                }
            }
            if (this.pageTurnActive) {
                this.pageTurnCurPt.set(x, y);
                if (event.getAction() == 1) {
                    this.pageTurnActive = false;
                    syncVisiblePage();
                }
                invalidate();
                return true;
            }
        }
        this.scaleDetector.onTouchEvent(event);
        if (!this.scaleDetector.isInProgress()) {
            this.gestureDetector.onTouchEvent(event);
        }
        if (event.getAction() == 1) {
            if (inFlingToPageMode()) {
                if (!this.flingManager.isFlinging()) {
                    int mostVisisblePage = this.f23rs.f22rc.getMostVisiblePage(this.f23rs.scroll);
                    boolean scrolled = scrollToPage(mostVisisblePage, this.animatePageSnapBack);
                    if (!scrolled && this.f23rs.pageNum != mostVisisblePage) {
                        syncVisiblePage();
                    }
                }
            } else {
                syncVisiblePage();
            }
        }
        return true;
    }

    @Override // android.view.View
    public boolean onTrackballEvent(MotionEvent event) {
        if (this.ttsHelper.isActive(true)) {
            return true;
        }
        if (this.f23rs != null && this.f23rs.docLoaded) {
            if (this.selector.isEditing()) {
                return super.onTrackballEvent(event);
            }
            int deltaX = (int) (event.getX() * event.getXPrecision());
            int deltaY = (int) (event.getY() * event.getYPrecision());
            if (event.getAction() == 2) {
                if (this.selectionMode == 6 || this.selectionMode == 7) {
                    moveSelectionCursor(deltaX, deltaY);
                    return true;
                }
                if (activateLinkOnNonTouchEvent(event.getX(), event.getY())) {
                    return true;
                }
                int scrollMultiple = Math.min(getClientWidth(), getClientHeight()) / 20;
                scrollDelta(deltaX * scrollMultiple, deltaY * scrollMultiple, 6);
                return true;
            }
            if (event.getAction() == 0 && (this.selectionMode == 6 || this.selectionMode == 7)) {
                clickSelectionCursor();
                return true;
            }
        }
        return super.onTrackballEvent(event);
    }

    @Override // android.view.View
    protected int computeHorizontalScrollExtent() {
        return getClientWidth();
    }

    @Override // android.view.View
    protected int computeHorizontalScrollOffset() {
        if (this.f23rs != null) {
            return this.f23rs.scroll.f164x;
        }
        return 0;
    }

    @Override // android.view.View
    protected int computeHorizontalScrollRange() {
        if (this.f23rs == null || !this.f23rs.docLoaded || this.f23rs.f22rc == null) {
            return 0;
        }
        return this.f23rs.f22rc.getScrollRange().f164x;
    }

    @Override // android.view.View
    protected int computeVerticalScrollExtent() {
        return getClientHeight();
    }

    @Override // android.view.View
    protected int computeVerticalScrollOffset() {
        if (this.f23rs != null) {
            return this.f23rs.scroll.f165y;
        }
        return 0;
    }

    @Override // android.view.View
    protected int computeVerticalScrollRange() {
        if (this.f23rs == null || !this.f23rs.docLoaded || this.f23rs.f22rc == null) {
            return 0;
        }
        return this.f23rs.f22rc.getScrollRange().f165y;
    }

    private boolean isOverlayingScrollBars() {
        return true;
    }

    public OverlayBars getOverlayBars() {
        return this.overlayBars;
    }

    boolean isOverlayBarsVisible() {
        return this.overlayBars.isShown();
    }

    public void setOverlayBars(OverlayBars ob) {
        this.overlayBars = ob;
        this.overlayBars.init(this);
    }

    public void showOverlayBars(boolean show) {
        boolean success = this.overlayBars.show(show);
        if (!Prefs.getCommentingTools(this.ctx).equals("hidden") && (show || !Prefs.getToolbarPinned(this.ctx))) {
            this.toolbar.show(show);
        }
        if (success) {
            if (show) {
                this.actionBarHelper.showActionBar(C0180R.menu.cer_render);
                updateActionBar();
            } else {
                this.actionBarHelper.hideActionBar();
            }
        }
    }

    public void showBookmarksPopup() {
        if (this.bookmarksPopup == null) {
            this.bookmarksPopup = new BookmarksPopup((Activity) this.ctx, this);
        }
        this.bookmarksPopup.show();
    }

    public void showCommentsPopup() {
        if (this.commentsPopup == null) {
            this.commentsPopup = new CommentsPopup((Activity) this.ctx, this);
        }
        this.commentsPopup.show();
    }

    public SearchPopup getSearchPopup() {
        return this.searchPopup;
    }

    private int getActionBarPopupWidth() {
        if (this.bookmarksPopup != null && this.bookmarksPopup.isShowing()) {
            return this.bookmarksPopup.getWidth();
        }
        if (this.commentsPopup != null && this.commentsPopup.isShowing()) {
            return this.commentsPopup.getWidth();
        }
        if (this.searchPopup != null && this.searchPopup.isShowing()) {
            return this.searchPopup.getWidth();
        }
        return 0;
    }

    public void showSearchPopup() {
        if (this.searchPopup == null) {
            this.searchPopup = new SearchPopup((Activity) this.ctx, this);
        }
        this.searchPopup.show(getSelectedText());
    }

    public void showViewPopup() {
        if (this.viewPopup == null) {
            this.viewPopup = new ViewPopup((Activity) this.ctx, this);
        }
        this.viewPopup.show(this.actionBarHelper, C0180R.id.cer_menu_view);
    }

    public Toolbar getToolbar() {
        return this.toolbar;
    }

    public void setToolbar(Toolbar tb) {
        this.toolbar = tb;
        this.toolbar.init(this);
    }

    private boolean activateLinkOnNonTouchEvent(float dx, float dy) {
        int direction;
        if (this.selector.isEditing() || !this.linkRects.haveLinks()) {
            return false;
        }
        if (!this.f23rs.readMode) {
            if (this.f23rs.rotation == 90) {
                dx = dy;
                dy = -dx;
            } else if (this.f23rs.rotation == 180) {
                dx = -dx;
                dy = -dy;
            } else if (this.f23rs.rotation == 270) {
                dx = -dy;
                dy = dx;
            }
        }
        if (Math.abs(dx) > Math.abs(dy)) {
            if (dx < 0.0f) {
                direction = 1;
            } else {
                direction = 3;
            }
        } else if (dy < 0.0f) {
            direction = 2;
        } else {
            direction = 4;
        }
        int nextLink = getNextVisibleLink(this.activeLink, direction);
        if (nextLink == -1) {
            return false;
        }
        this.activeLink = nextLink;
        this.activeLinkPressed = false;
        invalidate();
        return true;
    }

    public void calcLinks() {
        boolean calc = this.f23rs.pageLinkified && !this.f23rs.pageLinkRected;
        if (calc && this.calcLinksThread == null) {
            this.linkRects.setRects(null);
            this.calcLinksThread = new Thread() { // from class: com.cerience.reader.app.RenderView.8
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    try {
                        Vector<PageRect> tempRects = RenderView.this.f23rs.pdfRender.getLinkRects(RenderView.this.f23rs.readMode, RenderView.this.f23rs.pageNum);
                        RenderView.this.linkRects.setRects(tempRects);
                        if (RenderView.this.linkRects.haveLinks() && RenderView.this.activeLink != -1) {
                            RenderView.this.f23rs.f21ph.pdfUpdate(18, RenderView.this.f23rs.pageNum);
                        }
                        RenderView.this.f23rs.pageLinkRected = true;
                    } catch (Exception e) {
                    } catch (OutOfMemoryError e2) {
                    } finally {
                        RenderView.this.calcLinksThread = null;
                    }
                }
            };
            this.calcLinksThread.start();
        }
    }

    private void drawLink(Canvas canvas, int curLink, boolean pressed) {
        if (this.linkRects.haveLinks() && curLink != -1) {
            PageRect pageRect = this.linkRects.getRect(curLink);
            drawPageRect(canvas, pageRect, this.res.getColor(C0180R.color.cer_link_highlight), pressed);
        }
    }

    private int getFirstVisibleLink() {
        if (this.linkRects.haveLinks()) {
            int size = this.linkRects.size();
            for (int i = 0; i < size; i++) {
                if (isLinkVisible(i)) {
                    return i;
                }
            }
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getLinkFromEvent(MotionEvent event) {
        if (this.f23rs.f22rc != null) {
            float x = event.getX();
            float y = event.getY();
            Matrix matrix = getMatrix(this.f23rs.pageNum);
            RectF curRect = new RectF();
            int curLink = getFirstVisibleLink();
            while (curLink != -1) {
                PageRect pageRect = this.linkRects.getRect(curLink);
                Enumeration<XYRect> e = pageRect.rects.elements();
                while (e.hasMoreElements()) {
                    matrix.mapRect(curRect, e.nextElement().getRectF());
                    if (curRect.contains(x, y)) {
                        return curLink;
                    }
                }
                curLink = getNextVisibleLink(curLink);
            }
        }
        return -1;
    }

    private int getNextVisibleLink(int curLink) {
        if (this.linkRects.haveLinks() && curLink != -1) {
            int size = this.linkRects.size();
            for (int i = curLink + 1; i < size; i++) {
                if (isLinkVisible(i)) {
                    return i;
                }
            }
        }
        return -1;
    }

    /* JADX WARN: Code duplicated, block: B:106:0x019e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:91:0x020b  */
    /* JADX WARN: Code duplicated, block: B:93:0x0215  */
    /* JADX WARN: Code duplicated, block: B:97:0x022d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:98:0x022f  */
    private int getNextVisibleLink(int curLink, int direction) {
        int curLeft;
        int curRight;
        int curTop;
        int curBottom;
        int dist;
        int dist2;
        if (!this.linkRects.haveLinks()) {
            return -1;
        }
        int nextLink = -1;
        int nextLocalLink = -1;
        int size = this.linkRects.size();
        if (size == 0) {
            return -1;
        }
        if (curLink == -1) {
            if (direction == 3 || direction == 4) {
                curBottom = 0;
                curTop = 0;
                curRight = 0;
                curLeft = 0;
            } else {
                curBottom = Integer.MAX_VALUE;
                curTop = Integer.MAX_VALUE;
                curRight = Integer.MAX_VALUE;
                curLeft = Integer.MAX_VALUE;
            }
        } else {
            PageRect curPageRect = this.linkRects.getRect(curLink);
            Vector<XYRect> visibleRects = getVisibleRects(curPageRect);
            if (visibleRects.size() == 0) {
                if (direction == 3 || direction == 4) {
                    curBottom = 0;
                    curTop = 0;
                    curRight = 0;
                    curLeft = 0;
                } else {
                    curBottom = Integer.MAX_VALUE;
                    curTop = Integer.MAX_VALUE;
                    curRight = Integer.MAX_VALUE;
                    curLeft = Integer.MAX_VALUE;
                }
            } else {
                XYRect curUserRect = visibleRects.elementAt(0);
                curLeft = curUserRect.f166x;
                curRight = curUserRect.f166x + curUserRect.width;
                curTop = curUserRect.f167y;
                curBottom = curUserRect.f167y + curUserRect.height;
            }
        }
        int best = Integer.MAX_VALUE;
        int bestLocal = Integer.MAX_VALUE;
        if (direction == 1 || direction == 3) {
            for (int i = 0; i < size; i++) {
                if (isLinkVisible(i)) {
                    PageRect pageRect = this.linkRects.getRect(i);
                    XYRect tempRect = pageRect.rects.elementAt(0);
                    if (direction == 1) {
                        dist = curLeft - (tempRect.f166x + tempRect.width);
                    } else {
                        dist = tempRect.f166x - curRight;
                    }
                    if (dist > 0) {
                        if (tempRect.f167y < curBottom && curTop < tempRect.f167y + tempRect.height) {
                            if (dist < best) {
                                best = dist;
                                nextLink = i;
                            }
                        } else {
                            int vertDist = Math.abs(tempRect.f167y - curTop);
                            if (vertDist < dist / 2 && vertDist < 450 && (dist2 = dist + (vertDist * 2)) < bestLocal) {
                                bestLocal = dist2;
                                nextLocalLink = i;
                            }
                        }
                    }
                }
            }
        } else {
            for (int i2 = 0; i2 < size; i2++) {
                PageRect pageRect2 = this.linkRects.getRect(i2);
                Vector<XYRect> visibleRects2 = getVisibleRects(pageRect2);
                int numRects = visibleRects2.size();
                if (numRects > 0) {
                    XYRect tempRect2 = null;
                    int dist3 = ExploreByTouchHelper.INVALID_ID;
                    int tempBottom = ExploreByTouchHelper.INVALID_ID;
                    for (int j = 0; j < numRects; j++) {
                        tempRect2 = visibleRects2.elementAt(j);
                        tempBottom = tempRect2.f167y + tempRect2.height;
                        if (direction == 4) {
                            if (this.f23rs.readMode) {
                                dist3 = tempBottom - curTop;
                            } else {
                                dist3 = tempRect2.f167y - curTop;
                            }
                        } else if (this.f23rs.readMode) {
                            dist3 = curBottom - tempRect2.f167y;
                        } else {
                            dist3 = curTop - tempRect2.f167y;
                        }
                        if (dist3 > 0) {
                            break;
                        }
                    }
                    if (dist3 > 0) {
                        if (this.f23rs.readMode) {
                            if (direction == 4) {
                                if (curBottom <= tempRect2.f167y || curLeft < tempRect2.f166x) {
                                    if (tempRect2.f166x >= curRight) {
                                        if (dist3 < bestLocal) {
                                            bestLocal = dist3;
                                            nextLocalLink = i2;
                                        }
                                    } else if (dist3 < bestLocal) {
                                        bestLocal = dist3;
                                        nextLocalLink = i2;
                                    }
                                }
                            } else if (curTop >= tempBottom || curLeft > tempRect2.f166x) {
                                if (tempRect2.f166x >= curRight) {
                                    if (dist3 < bestLocal) {
                                        bestLocal = dist3;
                                        nextLocalLink = i2;
                                    }
                                } else if (dist3 < bestLocal) {
                                    bestLocal = dist3;
                                    nextLocalLink = i2;
                                }
                            }
                        } else if (tempRect2.f166x >= curRight && tempRect2.f166x + tempRect2.width > curLeft) {
                            if (dist3 < best) {
                                best = dist3;
                                nextLink = i2;
                            }
                        } else if (dist3 < bestLocal) {
                            bestLocal = dist3;
                            nextLocalLink = i2;
                        }
                    }
                }
            }
        }
        if (nextLink == -1) {
            return nextLocalLink;
        }
        return nextLink;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void goToLink(int curLink) {
        PageRect pageRect = this.linkRects.getRect(curLink);
        if (pageRect.type == 3) {
            if (pageRect.link instanceof LinkGoTo) {
                LinkTarget target = new LinkTarget((LinkGoTo) pageRect.link, this.f23rs.pdfRender);
                if (target.isValid()) {
                    int destPageNum = target.getPageNum();
                    gotoLocation(destPageNum, 10, target.getScrollPoint(), 0, true);
                    return;
                }
                return;
            }
            if (pageRect.link instanceof LinkNamed) {
                String str = ((LinkNamed) pageRect.link).getName();
                int num = this.f23rs.pageNum;
                if (str.equals("FirstPage")) {
                    num = 1;
                } else if (str.equals("PrevPage")) {
                    num = Math.max(1, this.f23rs.pageNum - 1);
                } else if (str.equals("NextPage")) {
                    num = Math.min(getNumPages(), this.f23rs.pageNum + 1);
                } else if (str.equals("LastPage")) {
                    num = getNumPages();
                }
                try {
                    XYPoint pt = new XYPoint(0, this.f23rs.pdfRender.getPageHeight(num));
                    gotoLocation(num, 10, pt, 0, true);
                    return;
                } catch (BadPageNumException e) {
                    e.printStackTrace();
                    return;
                }
            }
            return;
        }
        if (pageRect.type == 4) {
            gotoURI(pageRect.str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PdfAnnot getAnnotFromEvent(MotionEvent event) {
        if (this.f23rs != null && this.f23rs.docLoaded && this.f23rs.pdfRender != null) {
            PdfAnnotList annotList = this.f23rs.pdfRender.getAnnotList();
            if (this.f23rs.f22rc != null && PdfAnnotList.isEnabled() && annotList.hasAnnotObjs(this.f23rs.pageNum)) {
                Point pagePt = getPagePoint(this.f23rs.pageNum, event);
                Vector<PdfAnnot> annots = annotList.getAnnotObjs(this.f23rs.pageNum, true);
                int size = annots.size();
                for (int i = size - 1; i >= 0; i--) {
                    PdfAnnot annot = annots.elementAt(i);
                    if (annot.isSupported() && annot.contains(pagePt.x, pagePt.y, this.f23rs.readMode)) {
                        if (!annot.isFormField() && !this.f23rs.pdfRender.allowAnnotationEdits()) {
                            Utils.showAlertDlg(getContext(), C0180R.string.cer_security_comments, false);
                            break;
                        }
                        if (annot.isFormField() && !this.f23rs.pdfRender.allowFormFieldEdits()) {
                            int resID = this.f23rs.pdfRender.isUnsupportedXfa() ? C0180R.string.cer_xfa_os_version : C0180R.string.cer_security_form_fields;
                            Utils.showAlertDlg(getContext(), resID, false);
                            break;
                        }
                        if (!passesReadOnlyCheck()) {
                            break;
                        }
                        return annot;
                    }
                }
            }
        }
        return null;
    }

    public void addAnnotation(int type, String subject) {
        Vector<?> coords = getCoordinates();
        if (coords != null) {
            String contents = type == 1 ? getSelectedText() : this.selector.getText();
            final PdfAnnot newAnnot = createAnnotation(type, subject, contents, coords);
            if (type == 1) {
                NoteDialog dlg = new NoteDialog(getContext(), contents, false, new NoteDialog.OnNoteChangeListener() { // from class: com.cerience.reader.app.RenderView.9
                    @Override // com.cerience.reader.app.NoteDialog.OnNoteChangeListener
                    public void onNoteChange(String note) {
                        newAnnot.setContents(note);
                    }
                });
                dlg.show();
            }
        }
    }

    public void updateAnnotAuthor() {
        PdfAnnotList annotList = this.f23rs.pdfRender.getAnnotList();
        if (annotList != null && annotList.hasModifiedAnnots()) {
            Vector<PdfAnnot> annots = annotList.getAnnotObjs(this.f23rs.pageNum, true);
            if (!annots.isEmpty()) {
                PdfAnnot annot = annots.lastElement();
                if (annot.isNew() && annot.getAuthor() == null) {
                    annot.setAuthor(Prefs.getAuthor(getContext()));
                }
            }
        }
    }

    private Vector<?> getCoordinates() {
        if (this.selectionRange != null) {
            PageRect pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.selectionRange, true, false, this.f23rs.pageNum);
            Vector<?> coords = pageRect.rects;
            return coords;
        }
        if (this.selector.type() == 3) {
            Vector<Vector<XYPoint>> drawingPaths = ((FreehandTool) this.selector).getDrawingPaths();
            if (drawingPaths == null || drawingPaths.isEmpty()) {
                return null;
            }
            Vector<Vector<XYPoint>> v = new Vector<>();
            for (Vector<XYPoint> devPoints : drawingPaths) {
                v.addElement(devPoints);
            }
            return v;
        }
        if (this.selector.type() == 1) {
            Point pagePt = ((PointSelector) this.selector).getPoint();
            Vector<XYRect> v2 = new Vector<>();
            v2.addElement(new XYRect(pagePt.x, pagePt.y, 0, 0));
            return v2;
        }
        if (this.selector.type() != 2) {
            return null;
        }
        XYRect rect = ((RectSelector) this.selector).getRect();
        Vector<XYRect> v3 = new Vector<>();
        v3.addElement(rect);
        return v3;
    }

    private PdfAnnot createAnnotation(int type, String subject, String content, Vector<?> coords) {
        Vector<Integer> wModes = getWModes();
        PdfAnnot annot = PdfAnnot.createInstance(type, subject, Prefs.getAuthor(getContext()), coords, wModes, this.f23rs.pageNum, getDefaultColor(type), getDefaultFillColor(type), getDefaultFontSize(type), getDefaultWidth(type), this.f23rs.pdfRender.getAnnotList());
        this.f23rs.pdfRender.getAnnotList().addUserAnnotObj(annot);
        annot.setContents(content);
        if (this.f23rs.readMode) {
            this.f23rs.pdfRender.makeReflowAnnotationBlocks(this.f23rs.pageNum, this.f23rs.f22rc.hDevDPI, this.f23rs.f22rc.hUserDPI);
        } else if (annot.getType() != 18 && !annot.isTextMarkup()) {
            cancelSelection(false);
            this.selector = new AnnotSelector(this, annot, true);
            startActionMode();
        }
        this.f23rs.f22rc.reset(true);
        this.f23rs.f22rc.drawPages(null, this.f23rs.scroll, getPageMsg(), true);
        updateSiblingViews(true);
        return annot;
    }

    private void showAuthorPrompt() {
        if (Prefs.getAuthor(getContext()) == null) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(getContext());
            LayoutInflater inflator = LayoutInflater.from(getContext());
            View view = inflator.inflate(C0180R.layout.cer_author, (ViewGroup) null);
            dlg.setView(view);
            CheckBox cb = (CheckBox) view.findViewById(C0180R.id.cer_dont_ask_checkbox);
            cb.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.RenderView.10
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (((CheckBox) v).isChecked()) {
                        Prefs.setAuthor(RenderView.this.getContext(), StringUtils.EMPTY);
                    }
                }
            });
            dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.11
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    ((RenderScreen) RenderView.this.getContext()).showSettings();
                }
            });
            dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
            dlg.show();
        }
    }

    private Vector<Integer> getWModes() {
        if (this.selectionRange == null) {
            return null;
        }
        PageRect pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.selectionRange, true, false, this.f23rs.pageNum);
        return pageRect.wModes;
    }

    private int getDefaultColor(int type) {
        switch (type) {
            case 1:
                return Prefs.getStickyNoteColor(getContext());
            case 2:
                return Prefs.getHighlightColor(getContext());
            case 3:
                return Prefs.getUnderlineColor(getContext());
            case 4:
                return Prefs.getCrossOutColor(getContext());
            case 7:
                return Prefs.getTextBoxColor(getContext());
            case 18:
                return Prefs.getFreehandColor(getContext());
            default:
                return Prefs.getDrawingColor(getContext());
        }
    }

    private int getDefaultFillColor(int type) {
        if (type == 7) {
            return Prefs.getTextBoxFillColor(getContext());
        }
        if (type == 12 || type == 13) {
            return Prefs.getDrawingFillColor(getContext());
        }
        return 0;
    }

    private float getDefaultFontSize(int type) {
        if (type == 7) {
            return Prefs.getTextBoxFontSize(getContext());
        }
        return 0.0f;
    }

    private float getDefaultWidth(int type) {
        if (type == 7) {
            return Prefs.getTextBoxBorderWidth(getContext());
        }
        if (type == 18) {
            return Prefs.getFreehandWidth(getContext());
        }
        return Prefs.getDrawingWidth(getContext());
    }

    private Vector<XYRect> getVisibleRects(PageRect pageRect) {
        Vector<XYRect> visRects = new Vector<>();
        if (this.f23rs.f22rc != null) {
            RectF clientRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
            Matrix matrix = getMatrix(this.f23rs.pageNum);
            RectF curRect = new RectF();
            Vector<XYRect> rects = pageRect.rects;
            int numRects = rects.size();
            for (int i = 0; i < numRects; i++) {
                XYRect rect = rects.elementAt(i);
                matrix.mapRect(curRect, rect.getRectF());
                if (clientRect.intersect(curRect) && clientRect.width() > 2.0f && clientRect.height() > 2.0f) {
                    visRects.addElement(rect);
                }
            }
        }
        return visRects;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean inFlingToPageMode() {
        return (this.f23rs == null || this.f23rs.readMode || this.f23rs.f22rc == null || !this.f23rs.f22rc.isSinglePageLayout()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean inFlingToReadMode() {
        return this.f23rs != null && this.f23rs.readMode && this.f23rs.f22rc != null && this.f23rs.f22rc.isSinglePageLayout();
    }

    private boolean isFitHeightZoomLevel() {
        return (this.f23rs.readMode || this.f23rs.zoomLevel == 0 || this.f23rs.zoomLevel == 1 || this.f23rs.zoomLevel == 3 || (this.f23rs.zoomLevel != 2 && this.f23rs.zoomLevel != this.f23rs.f22rc.calcFitHeightZoomLevel())) ? false : true;
    }

    private boolean isFitPageZoomLevel() {
        return (this.f23rs.readMode || this.f23rs.zoomLevel == 1 || this.f23rs.zoomLevel == 2 || this.f23rs.zoomLevel == 3 || (this.f23rs.zoomLevel != 0 && this.f23rs.zoomLevel != this.f23rs.f22rc.calcFitPageZoomLevel())) ? false : true;
    }

    private boolean isFitPortraitZoomLevel() {
        return (this.f23rs.readMode || this.f23rs.zoomLevel == 0 || this.f23rs.zoomLevel == 1 || this.f23rs.zoomLevel == 2 || (this.f23rs.zoomLevel != 3 && this.f23rs.zoomLevel != this.f23rs.f22rc.calcFitPortraitZoomLevel())) ? false : true;
    }

    private boolean isFitWidthZoomLevel() {
        return (this.f23rs.readMode || this.f23rs.zoomLevel == 0 || this.f23rs.zoomLevel == 2 || this.f23rs.zoomLevel == 3 || (this.f23rs.zoomLevel != 1 && this.f23rs.zoomLevel != this.f23rs.f22rc.calcFitWidthZoomLevel())) ? false : true;
    }

    public boolean isFlinging() {
        return this.flingManager.isFlinging();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isHorizontalLayout() {
        return (this.f23rs == null || this.f23rs.f22rc == null || !this.f23rs.f22rc.isHorizontalLayout()) ? false : true;
    }

    private boolean isLinkVisible(int curLink) {
        if (this.f23rs.f22rc != null && this.linkRects.haveLinks() && curLink != -1) {
            RectF clientRect = new RectF(0.0f, 0.0f, getClientWidth(), getClientHeight());
            Matrix matrix = getMatrix(this.f23rs.pageNum);
            RectF curRect = new RectF();
            PageRect pageRect = this.linkRects.getRect(curLink);
            Enumeration<XYRect> e = pageRect.rects.elements();
            while (e.hasMoreElements()) {
                matrix.mapRect(curRect, e.nextElement().getRectF());
                if (clientRect.intersect(curRect) && clientRect.width() > 2.0f && clientRect.height() > 2.0f) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPageTurnAnimated(int pageNum) {
        boolean enabled = this.pageTurnEnabled;
        if (!enabled) {
            return false;
        }
        if (this.f23rs.readMode) {
            return true;
        }
        XYRect devRect = this.f23rs.f22rc.getDevRect(pageNum);
        return devRect.width <= getWidth() && devRect.height <= getHeight();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isVerticalLayout() {
        return (this.f23rs == null || this.f23rs.f22rc == null || !this.f23rs.f22rc.isVerticalLayout()) ? false : true;
    }

    public boolean finishActionMode() {
        if (!this.actionBarHelper.inActionMode()) {
            return false;
        }
        this.actionBarHelper.finishActionMode(isOverlayBarsVisible() ? false : true);
        if (this.searchPopup == null || !this.searchPopup.isShowing()) {
            return true;
        }
        this.searchPopup.updateLayout(true);
        return true;
    }

    public ActionBarHelper getActionBarHelper() {
        return this.actionBarHelper;
    }

    public boolean isActionBarVisible() {
        return this.actionBarHelper.isActionBarVisible();
    }

    public void onActionModeDone() {
        int type = 2;
        if (isOverlayBarsVisible()) {
            this.actionBarHelper.showActionBar(C0180R.menu.cer_render);
        }
        if (!Prefs.getCommentingTools(this.ctx).equals("hidden") && (Prefs.getToolbarPinned(this.ctx) || isOverlayBarsVisible())) {
            this.toolbar.show(true);
        }
        if (this.selector.type() == 3 && !this.selector.isCancelled()) {
            Vector<Vector<XYPoint>> drawingPaths = ((FreehandTool) this.selector).getDrawingPaths();
            if (!drawingPaths.isEmpty()) {
                addAnnotation(18, getResources().getString(C0180R.string.cer_misc_pencil));
                showAuthorPrompt();
            }
        } else if (this.selector.type() == 4 && !this.selector.isCancelled()) {
            AnnotSelector annotSelector = (AnnotSelector) this.selector;
            if (annotSelector.isNewAnnot() && !annotSelector.getAnnot().isDeleted()) {
                showAuthorPrompt();
            }
        } else if (this.selectionTool != 0) {
            if (this.f23rs.pdfRender.allowAnnotationEdits()) {
                if (this.selectionTool != 1) {
                    type = this.selectionTool == 2 ? 3 : 4;
                }
                String text = this.selectionText != null ? this.selectionText : getSelectedText();
                addAnnotation(type, text);
                showAuthorPrompt();
            } else {
                Utils.showAlertDlg(this.ctx, C0180R.string.cer_security_comments, false);
            }
        }
        if (!this.ttsHelper.isActive(false)) {
            cancelSelection(true);
        }
    }

    private boolean passesReadOnlyCheck() {
        File file = new File(this.f23rs.fileItem.getPath());
        if (!this.passedReadOnlyCheck) {
            if (Device.isReadOnly(file)) {
                AlertDialog.Builder dlg = new AlertDialog.Builder(this.ctx);
                dlg.setTitle(C0180R.string.cer_app_name);
                dlg.setMessage(C0180R.string.cer_save_as_needed);
                dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.12
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        ((RenderScreen) RenderView.this.ctx).showSaveAs(false, false);
                    }
                });
                dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
                dlg.show();
            } else {
                this.passedReadOnlyCheck = true;
            }
        }
        return this.passedReadOnlyCheck;
    }

    public void setActionBarHelper(ActionBarHelper actionBarHelper) {
        this.actionBarHelper = actionBarHelper;
    }

    public void startActionMode() {
        int menuResId = -1;
        if (this.selectionBlockObj == null) {
            if (this.selectionRange != null) {
                if (this.selectionTool != 0) {
                    menuResId = C0180R.menu.cer_basic_sel_actions;
                } else {
                    menuResId = this.f23rs.readMode ? C0180R.menu.cer_text_sel_actions_read_mode : C0180R.menu.cer_text_sel_actions_page_mode;
                }
            } else if (this.selector.type() == 4) {
                PdfAnnot selectedAnnot = ((AnnotSelector) this.selector).getAnnot();
                if (selectedAnnot.getType() == 7) {
                    menuResId = C0180R.menu.cer_text_box_sel_actions;
                } else if (selectedAnnot.getType() == 11 || selectedAnnot.getType() == 10 || selectedAnnot.getType() == 18) {
                    menuResId = C0180R.menu.cer_line_sel_actions;
                } else {
                    menuResId = (selectedAnnot.getType() == 12 || selectedAnnot.getType() == 13) ? C0180R.menu.cer_shape_sel_actions : C0180R.menu.cer_basic_sel_actions;
                }
            } else if (this.selector.type() == 3) {
                menuResId = C0180R.menu.cer_freehand_draw_actions;
            }
        }
        if (menuResId != -1 && (!this.actionBarHelper.inActionMode() || this.actionBarHelper.getActionModeMenuResId() != menuResId)) {
            this.actionBarHelper.startActionMode(menuResId);
        }
        this.toolbar.show(false);
    }

    public void updateActionBar() {
        if (this.actionBarHelper.isActionBarVisible()) {
            this.actionBarHelper.inActionMode();
        }
    }

    public void cancelSelection(boolean repaint) {
        if (this.selectionMode != 0) {
            this.selectionMode = 0;
            this.selectionTool = 0;
            this.selectionText = null;
            this.selectionBlockObj = null;
            this.selectionRange = null;
        }
        this.selector.cancel(false);
        this.selector = new ObjectSelector(this);
        if (repaint) {
            postInvalidate();
        }
    }

    private void clickSelectionCursor() {
        if (this.selectionMode == 6) {
            this.selectionMode = 7;
            this.selectionPt0.x = this.selectionPt1.x;
            this.selectionPt0.y = this.selectionPt1.y;
            invalidate();
            return;
        }
        if (this.selectionMode == 7) {
            copySelection();
            cancelSelection(true);
        }
    }

    public void copySelection() {
        ClipboardManager clipboardManager;
        String text = getSelectedText();
        if (text != null && (clipboardManager = (ClipboardManager) this.ctx.getSystemService("clipboard")) != null) {
            clipboardManager.setText(text);
            Toast toast = Toast.makeText(this.ctx, C0180R.string.cer_text_copied, 0);
            toast.setGravity(17, 0, getClientHeight() / 4);
            toast.show();
        }
    }

    public void pasteFromClipboard() {
        CharSequence text;
        ClipboardManager clipboardManager = (ClipboardManager) this.ctx.getSystemService("clipboard");
        if (clipboardManager != null && (text = clipboardManager.getText()) != null) {
            this.selector.setText(text.toString());
        }
    }

    private void drawMagnifier(Canvas canvas) {
        float scaleFactor;
        if (this.selectionMode == 4 || this.selectionMode == 5) {
            if (this.selectionPtEvent.x + this.selectionPtOffset.x != 0 || this.selectionPtEvent.y + this.selectionPtOffset.y != 0) {
                int zoomLevel = (this.f23rs.readMode ? this.f23rs.readingLevel : getZoomLevel()) / 100;
                if (zoomLevel < 100) {
                    scaleFactor = 100.0f / zoomLevel;
                } else {
                    scaleFactor = 1.0f;
                }
                DisplayMetrics dm = new DisplayMetrics();
                ((Activity) this.ctx).getWindowManager().getDefaultDisplay().getMetrics(dm);
                int scaledBmpWidth = Math.min(190, (int) dm.xdpi);
                int scaledBmpHeight = (int) (scaledBmpWidth * 0.5f);
                int arrowHeight = (scaledBmpHeight + 10) / 5;
                int arrowWidth = (int) (arrowHeight * 1.5f);
                Point centerPt = new Point(this.selectionPtEvent.x + this.selectionPtOffset.x, this.selectionPtEvent.y + this.selectionPtOffset.y);
                float unscaledBmpWidth = scaledBmpWidth / scaleFactor;
                float unscaledBmpHeight = scaledBmpHeight / scaleFactor;
                int unscaledBmpHalfWidth = Math.round(unscaledBmpWidth / 2.0f);
                int unscaledBmpHalfHeight = Math.round(unscaledBmpHeight / 2.0f);
                Rect srcRect = new Rect(centerPt.x - unscaledBmpHalfWidth, centerPt.y - unscaledBmpHalfHeight, centerPt.x + unscaledBmpHalfWidth, centerPt.y + unscaledBmpHalfHeight);
                RectF dstRect = new RectF(srcRect);
                dstRect.offset(0.0f, -(scaledBmpHeight + 5 + arrowHeight));
                dstRect.inset((-(scaledBmpWidth - srcRect.width())) / 2, (-(scaledBmpHeight - srcRect.height())) / 2);
                if (dstRect.top - 5 < 0.0f) {
                    dstRect.offset(0.0f, -(dstRect.top - 5));
                }
                if (srcRect.top < 0) {
                    srcRect.offset(0, -srcRect.top);
                } else if (srcRect.bottom > this.f23rs.f22rc.f161bm.getHeight()) {
                    srcRect.offset(0, this.f23rs.f22rc.f161bm.getHeight() - srcRect.bottom);
                }
                Paint paint = new Paint();
                paint.setFilterBitmap(true);
                canvas.drawBitmap(this.f23rs.f22rc.f161bm, srcRect, dstRect, paint);
                canvas.save();
                canvas.clipRect(dstRect);
                Matrix matrix = new Matrix();
                matrix.setRectToRect(new RectF(srcRect), dstRect, Matrix.ScaleToFit.FILL);
                canvas.setMatrix(matrix);
                this.f23rs.f22rc.drawPageAnnotations(canvas);
                drawSelection(canvas);
                canvas.restore();
                paint.setAntiAlias(true);
                Path path = new Path();
                path.setFillType(Path.FillType.EVEN_ODD);
                dstRect.inset(-5, -5);
                path.moveTo(dstRect.centerX(), dstRect.bottom + arrowHeight);
                path.lineTo(dstRect.centerX() - (arrowWidth / 2), dstRect.bottom);
                path.lineTo(dstRect.left + 5, dstRect.bottom);
                path.quadTo(dstRect.left, dstRect.bottom, dstRect.left, dstRect.bottom - 5);
                path.lineTo(dstRect.left, dstRect.top + 5);
                path.quadTo(dstRect.left, dstRect.top, dstRect.left + 5, dstRect.top);
                path.lineTo(dstRect.right - 5, dstRect.top);
                path.quadTo(dstRect.right, dstRect.top, dstRect.right, dstRect.top + 5);
                path.lineTo(dstRect.right, dstRect.bottom - 5);
                path.quadTo(dstRect.right, dstRect.bottom, dstRect.right - 5, dstRect.bottom);
                path.lineTo(dstRect.centerX() + (arrowWidth / 2), dstRect.bottom);
                path.close();
                dstRect.inset(5, 5);
                path.addRoundRect(dstRect, 5, 5, Path.Direction.CW);
                paint.setColor(-1);
                paint.setShadowLayer(5, 0.0f, 2, -12303292);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawPath(path, paint);
                paint.clearShadowLayer();
                paint.setColor(-16777216);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawPath(path, paint);
            }
        }
    }

    private void drawPageTurn(Canvas canvas) {
        double angle;
        if (this.pageTurnCurPt.x >= this.pageTurnForeRect.right) {
            this.pageTurnCurPt.x = ((int) this.pageTurnForeRect.right) - 1;
        }
        if (this.pageTurnCurPt.y < this.pageTurnForeRect.top) {
            this.pageTurnCurPt.y = (int) this.pageTurnForeRect.top;
        } else if (this.pageTurnCurPt.y > this.pageTurnForeRect.bottom) {
            this.pageTurnCurPt.y = (int) this.pageTurnForeRect.bottom;
        }
        Paint p = new Paint();
        p.setAntiAlias(true);
        PointF referPt = new PointF(this.pageTurnForeRect.right, this.pageTurnStartPt.y);
        PointF originPt = new PointF((referPt.x + this.pageTurnCurPt.x) / 2.0f, (referPt.y + this.pageTurnCurPt.y) / 2.0f);
        float rise = referPt.y - this.pageTurnCurPt.y;
        if (rise == 0.0f) {
            rise = 0.001f;
        }
        float run = this.pageTurnCurPt.x - referPt.x;
        if (run == 0.0f) {
            run = 0.001f;
        }
        float referSlope = rise / run;
        float symmetrySlope = (-1.0f) / referSlope;
        PointF leftIntersectPt = null;
        PointF topIntersectPt = null;
        PointF rightIntersectPt = null;
        PointF bottomIntersectPt = null;
        float topX = originPt.x + ((originPt.y - this.pageTurnForeRect.top) / symmetrySlope);
        if (topX >= this.pageTurnForeRect.left && topX <= this.pageTurnForeRect.right) {
            topIntersectPt = new PointF(topX, this.pageTurnForeRect.top);
        }
        float bottomX = originPt.x + ((originPt.y - this.pageTurnForeRect.bottom) / symmetrySlope);
        if (bottomX >= this.pageTurnForeRect.left && bottomX <= this.pageTurnForeRect.right) {
            bottomIntersectPt = new PointF(bottomX, this.pageTurnForeRect.bottom);
        }
        float leftY = originPt.y + ((originPt.x - this.pageTurnForeRect.left) * symmetrySlope);
        if (leftY >= this.pageTurnForeRect.top && leftY <= this.pageTurnForeRect.bottom) {
            leftIntersectPt = new PointF(this.pageTurnForeRect.left, leftY);
        }
        float rightY = originPt.y + ((originPt.x - this.pageTurnForeRect.right) * symmetrySlope);
        if (rightY >= this.pageTurnForeRect.top && rightY <= this.pageTurnForeRect.bottom) {
            rightIntersectPt = new PointF(this.pageTurnForeRect.right, rightY);
        }
        boolean topLeftIsReflected = false;
        boolean topRightIsReflected = false;
        boolean bottomRightIsReflected = false;
        boolean bottomLeftIsReflected = false;
        PointF closestPt = closestPoint(originPt.x, originPt.y, this.pageTurnForeRect.left, leftY, this.pageTurnForeRect.left, this.pageTurnForeRect.top);
        PointF topLeftReflectPt = new PointF(closestPt.x - (this.pageTurnForeRect.left - closestPt.x), closestPt.y + (closestPt.y - this.pageTurnForeRect.top));
        PointF closestPt2 = closestPoint(originPt.x, originPt.y, topX, this.pageTurnForeRect.top, this.pageTurnForeRect.right, this.pageTurnForeRect.top);
        PointF topRightReflectPt = new PointF(closestPt2.x - (this.pageTurnForeRect.right - closestPt2.x), closestPt2.y + (closestPt2.y - this.pageTurnForeRect.top));
        PointF closestPt3 = closestPoint(originPt.x, originPt.y, bottomX, this.pageTurnForeRect.bottom, this.pageTurnForeRect.right, this.pageTurnForeRect.bottom);
        PointF bottomRightReflectPt = new PointF(closestPt3.x - (this.pageTurnForeRect.right - closestPt3.x), closestPt3.y + (closestPt3.y - this.pageTurnForeRect.bottom));
        PointF closestPt4 = closestPoint(originPt.x, originPt.y, bottomX, this.pageTurnForeRect.bottom, this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
        PointF bottomLeftReflectPt = new PointF(closestPt4.x - (this.pageTurnForeRect.left - closestPt4.x), closestPt4.y + (closestPt4.y - this.pageTurnForeRect.bottom));
        if ((leftIntersectPt != null || topIntersectPt != null) && topRightReflectPt.x <= this.pageTurnForeRect.right) {
            topRightIsReflected = true;
        }
        if ((leftIntersectPt != null || bottomIntersectPt != null) && bottomRightReflectPt.x <= this.pageTurnForeRect.right) {
            bottomRightIsReflected = true;
        }
        if (leftIntersectPt != null) {
            if (symmetrySlope <= 0.0f) {
                topLeftIsReflected = true;
            } else {
                bottomLeftIsReflected = true;
            }
        }
        Path pathFront = null;
        Path pathBack = null;
        PointF shadowPt1 = null;
        PointF shadowPt2 = null;
        if (topIntersectPt != null && bottomIntersectPt != null) {
            pathFront = new Path();
            pathFront.moveTo(this.pageTurnForeRect.left, this.pageTurnForeRect.top);
            pathFront.lineTo(topIntersectPt.x, this.pageTurnForeRect.top);
            pathFront.lineTo(bottomIntersectPt.x, this.pageTurnForeRect.bottom);
            pathFront.lineTo(this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
            pathBack = new Path();
            pathBack.moveTo(topIntersectPt.x, topIntersectPt.y);
            pathBack.lineTo(bottomIntersectPt.x, bottomIntersectPt.y);
            shadowPt1 = topIntersectPt;
            shadowPt2 = bottomIntersectPt;
        } else if (topIntersectPt != null && rightIntersectPt != null) {
            pathFront = new Path();
            pathFront.moveTo(this.pageTurnForeRect.left, this.pageTurnForeRect.top);
            pathFront.lineTo(topIntersectPt.x, this.pageTurnForeRect.top);
            pathFront.lineTo(this.pageTurnForeRect.right, rightIntersectPt.y);
            pathFront.lineTo(this.pageTurnForeRect.right, this.pageTurnForeRect.bottom);
            pathFront.lineTo(this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
            pathBack = new Path();
            pathBack.moveTo(topIntersectPt.x, topIntersectPt.y);
            pathBack.lineTo(rightIntersectPt.x, rightIntersectPt.y);
            shadowPt1 = topIntersectPt;
            shadowPt2 = rightIntersectPt;
        } else if (topIntersectPt != null && leftIntersectPt != null) {
            pathFront = new Path();
            pathFront.moveTo(this.pageTurnForeRect.left, this.pageTurnForeRect.top);
            pathFront.lineTo(topIntersectPt.x, this.pageTurnForeRect.top);
            pathFront.lineTo(this.pageTurnForeRect.left, leftIntersectPt.y);
            pathBack = new Path();
            pathBack.moveTo(topIntersectPt.x, topIntersectPt.y);
            pathBack.lineTo(leftIntersectPt.x, leftIntersectPt.y);
            shadowPt1 = topIntersectPt;
            shadowPt2 = leftIntersectPt;
        } else if (rightIntersectPt != null && bottomIntersectPt != null) {
            pathFront = new Path();
            pathFront.moveTo(this.pageTurnForeRect.left, this.pageTurnForeRect.top);
            pathFront.lineTo(this.pageTurnForeRect.right, this.pageTurnForeRect.top);
            pathFront.lineTo(this.pageTurnForeRect.right, rightIntersectPt.y);
            pathFront.lineTo(bottomIntersectPt.x, this.pageTurnForeRect.bottom);
            pathFront.lineTo(this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
            pathBack = new Path();
            pathBack.moveTo(rightIntersectPt.x, rightIntersectPt.y);
            pathBack.lineTo(bottomIntersectPt.x, bottomIntersectPt.y);
            shadowPt1 = rightIntersectPt;
            shadowPt2 = bottomIntersectPt;
        } else if (leftIntersectPt != null && rightIntersectPt != null) {
            pathFront = new Path();
            pathBack = new Path();
            if (bottomLeftIsReflected) {
                pathFront.moveTo(this.pageTurnForeRect.left, this.pageTurnForeRect.top);
                pathFront.lineTo(this.pageTurnForeRect.right, this.pageTurnForeRect.top);
                pathFront.lineTo(this.pageTurnForeRect.right, rightIntersectPt.y);
                pathFront.lineTo(this.pageTurnForeRect.left, leftIntersectPt.y);
                pathBack.moveTo(rightIntersectPt.x, rightIntersectPt.y);
                pathBack.lineTo(leftIntersectPt.x, leftIntersectPt.y);
            } else {
                pathFront.moveTo(this.pageTurnForeRect.left, leftIntersectPt.y);
                pathFront.lineTo(this.pageTurnForeRect.right, rightIntersectPt.y);
                pathFront.lineTo(this.pageTurnForeRect.right, this.pageTurnForeRect.bottom);
                pathFront.lineTo(this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
                pathBack.moveTo(leftIntersectPt.x, leftIntersectPt.y);
                pathBack.lineTo(rightIntersectPt.x, rightIntersectPt.y);
            }
            shadowPt1 = leftIntersectPt;
            shadowPt2 = rightIntersectPt;
        } else if (leftIntersectPt != null && bottomIntersectPt != null) {
            pathFront = new Path();
            pathFront.moveTo(this.pageTurnForeRect.left, leftIntersectPt.y);
            pathFront.lineTo(bottomIntersectPt.x, this.pageTurnForeRect.bottom);
            pathFront.lineTo(this.pageTurnForeRect.left, this.pageTurnForeRect.bottom);
            pathBack = new Path();
            pathBack.moveTo(leftIntersectPt.x, leftIntersectPt.y);
            pathBack.lineTo(bottomIntersectPt.x, bottomIntersectPt.y);
            shadowPt1 = leftIntersectPt;
            shadowPt2 = bottomIntersectPt;
        }
        if (pathFront != null && pathBack != null) {
            pathFront.close();
            if (bottomLeftIsReflected) {
                pathBack.lineTo(bottomLeftReflectPt.x, bottomLeftReflectPt.y);
            }
            if (bottomRightIsReflected) {
                pathBack.lineTo(bottomRightReflectPt.x, bottomRightReflectPt.y);
            }
            if (topRightIsReflected) {
                pathBack.lineTo(topRightReflectPt.x, topRightReflectPt.y);
            }
            if (topLeftIsReflected) {
                pathBack.lineTo(topLeftReflectPt.x, topLeftReflectPt.y);
            }
            pathBack.close();
            canvas.drawBitmap(this.pageTurnBackBitmap, 0.0f, 0.0f, p);
            canvas.save();
            canvas.clipPath(pathFront);
            canvas.drawBitmap(this.pageTurnForeBitmap, 0.0f, 0.0f, p);
            canvas.restore();
            Matrix matrix = new Matrix();
            float[] src = {this.pageTurnForeRect.right, this.pageTurnForeRect.top, this.pageTurnForeRect.left, this.pageTurnForeRect.top, this.pageTurnForeRect.left, this.pageTurnForeRect.bottom, this.pageTurnForeRect.right, this.pageTurnForeRect.bottom};
            float[] dst = {topRightReflectPt.x, topRightReflectPt.y, topLeftReflectPt.x, topLeftReflectPt.y, bottomLeftReflectPt.x, bottomLeftReflectPt.y, bottomRightReflectPt.x, bottomRightReflectPt.y};
            matrix.setPolyToPoly(src, 0, dst, 0, 4);
            p.setStyle(Paint.Style.FILL);
            p.setColor(-1);
            canvas.drawPath(pathBack, p);
            p.setAlpha(48);
            canvas.save();
            canvas.clipPath(pathBack);
            canvas.drawBitmap(this.pageTurnForeBitmap, matrix, p);
            p.setAlpha(MotionEventCompat.ACTION_MASK);
            canvas.restore();
            p.setColor(-16777216);
            p.setStyle(Paint.Style.STROKE);
            canvas.drawPath(pathBack, p);
            Path pathShadow = new Path();
            float halfWidth = 16.0f / 2.0f;
            if (shadowPt1.x == shadowPt2.x) {
                angle = 3.141592653589793d;
            } else {
                angle = Math.atan((shadowPt2.y - shadowPt1.y) / (shadowPt2.x - shadowPt1.x)) + 1.5707963267948966d;
            }
            float dx = halfWidth * ((float) Math.cos(angle));
            float dy = halfWidth * ((float) Math.sin(angle));
            pathShadow.moveTo(shadowPt1.x - dx, shadowPt1.y - dy);
            pathShadow.lineTo(shadowPt2.x - dx, shadowPt2.y - dy);
            pathShadow.lineTo(shadowPt2.x + dx, shadowPt2.y + dy);
            pathShadow.lineTo(shadowPt1.x + dx, shadowPt1.y + dy);
            pathShadow.close();
            canvas.save();
            canvas.clipRect(this.pageTurnForeRect);
            canvas.clipPath(pathFront, Region.Op.DIFFERENCE);
            canvas.clipPath(pathBack, Region.Op.UNION);
            p.setColor(-7829368);
            p.setMaskFilter(new BlurMaskFilter(halfWidth, BlurMaskFilter.Blur.NORMAL));
            p.setStyle(Paint.Style.FILL);
            canvas.drawPath(pathShadow, p);
            canvas.restore();
        }
    }

    private PointF closestPoint(float x1, float y1, float x2, float y2, float x3, float y3) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float u = (((x3 - x1) * dx) + ((y3 - y1) * dy)) / ((dx * dx) + (dy * dy));
        float x = x1 + (u * dx);
        float y = y1 + (u * dy);
        return new PointF(x, y);
    }

    private void drawFormFieldHighlights(Canvas canvas) {
        if (!this.f23rs.readMode) {
            Paint p = new Paint();
            p.setStyle(Paint.Style.FILL);
            p.setAntiAlias(true);
            for (PdfWidgetAnnot widget : this.f23rs.pdfRender.getAnnotList().pageIter(this.f23rs.pageNum)) {
                PdfField field = widget.getField();
                if (widget.isSupported() && field != null && field.hasHighlight()) {
                    XYRect devR = new XYRect(widget.getDevRect());
                    devR.width--;
                    devR.height--;
                    Rect screenRect = getScreenRect(widget.getPageNum(), devR);
                    if (screenRect.left < getWidth() || screenRect.right > 0) {
                        if (screenRect.top < getHeight() || screenRect.bottom > 0) {
                            p.setColor(-2235137);
                            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
                            canvas.drawRect(screenRect, p);
                            if (field.hasDropDown()) {
                                XYRect devRect = widget.getDevRect();
                                int x2 = devRect.f166x + devRect.width;
                                int x1 = x2 - 40;
                                XYRect r = new XYRect(x1, devRect.f167y, x2 - x1, devRect.height - 1);
                                Rect screenRect2 = getScreenRect(widget.getPageNum(), r);
                                p.setColor(ColorMode.NIGHT_FORE_COLOR);
                                p.setXfermode(null);
                                canvas.drawRect(screenRect2, p);
                                int x3 = screenRect2.left + (screenRect2.width() / 4);
                                int x4 = screenRect2.right - (screenRect2.width() / 4);
                                int y2 = screenRect2.centerY() + Math.min(screenRect2.width() / 3, screenRect2.height() / 3);
                                Path path = new Path();
                                path.moveTo(x3, screenRect2.centerY());
                                path.lineTo(x4, screenRect2.centerY());
                                path.lineTo(screenRect2.centerX(), y2);
                                path.lineTo(x3, screenRect2.centerY());
                                p.setColor(-16777216);
                                canvas.drawPath(path, p);
                            }
                        }
                    }
                }
            }
        }
    }

    private void drawSelection(Canvas canvas) {
        PageRect pageRect;
        XYRect xyRect;
        if (this.selectionBlockObj != null) {
            Paint p = new Paint();
            p.setColor(this.res.getColor(C0180R.color.cer_text_selection));
            p.setStyle(Paint.Style.FILL);
            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
            if (this.f23rs.readMode) {
                xyRect = new XYRect(this.selectionBlockObj.reflowXBegin, this.selectionBlockObj.reflowYBegin, this.selectionBlockObj.reflowXEnd - this.selectionBlockObj.reflowXBegin, this.selectionBlockObj.reflowYEnd - this.selectionBlockObj.reflowYBegin);
            } else {
                xyRect = new XYRect(this.selectionBlockObj.xBegin, this.selectionBlockObj.yBegin, this.selectionBlockObj.xEnd - this.selectionBlockObj.xBegin, this.selectionBlockObj.yEnd - this.selectionBlockObj.yBegin);
            }
            canvas.drawRect(getScreenRect(this.f23rs.pageNum, xyRect), p);
            return;
        }
        if (this.selectionRange != null && (pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.selectionRange, false, this.f23rs.readMode, this.f23rs.pageNum)) != null && pageRect.type == 1) {
            Paint p2 = new Paint();
            if (this.selectionTool == 0) {
                p2.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
                Region region = new Region();
                Enumeration<XYRect> en = pageRect.rects.elements();
                while (en.hasMoreElements()) {
                    XYRect rect = en.nextElement();
                    region.union(new Rect(rect.f166x, rect.f167y, rect.f166x + rect.width, rect.f167y + rect.height));
                }
                p2.setColor(this.res.getColor(C0180R.color.cer_text_selection));
                p2.setStyle(Paint.Style.FILL);
                Path path = region.getBoundaryPath();
                path.transform(getMatrix(this.f23rs.pageNum));
                canvas.drawPath(path, p2);
                p2.setStyle(Paint.Style.STROKE);
                p2.setXfermode(null);
                canvas.drawPath(path, p2);
            } else if (this.selectionTool == 1) {
                p2.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
                p2.setColor(Prefs.getHighlightColor(this.ctx));
                p2.setStyle(Paint.Style.FILL);
                Path path2 = new Path();
                if (this.f23rs.readMode || pageRect.wModes.firstElement().intValue() == 0) {
                    for (XYRect rect2 : pageRect.rects) {
                        int offset = rect2.height / 4;
                        Rect r = rect2.getRect();
                        path2.moveTo(r.left, r.top);
                        path2.lineTo(r.right, r.top);
                        path2.cubicTo(r.right + offset, r.top + offset, r.right + offset, r.bottom - offset, r.right, r.bottom);
                        path2.lineTo(r.left, r.bottom);
                        path2.cubicTo(r.left - offset, r.bottom - offset, r.left - offset, r.top + offset, r.left, r.top);
                        path2.close();
                    }
                } else {
                    for (XYRect rect3 : pageRect.rects) {
                        int offset2 = rect3.width / 4;
                        Rect r2 = rect3.getRect();
                        path2.moveTo(r2.left, r2.bottom);
                        path2.lineTo(r2.left, r2.top);
                        path2.cubicTo(r2.left + offset2, r2.top - offset2, r2.right - offset2, r2.top - offset2, r2.right, r2.top);
                        path2.lineTo(r2.right, r2.bottom);
                        path2.cubicTo(r2.right - offset2, r2.bottom + offset2, r2.left + offset2, r2.bottom + offset2, r2.left, r2.bottom);
                        path2.close();
                    }
                }
                path2.transform(getMatrix(this.f23rs.pageNum));
                canvas.drawPath(path2, p2);
            } else {
                p2.setColor(this.selectionTool == 2 ? Prefs.getUnderlineColor(this.ctx) : Prefs.getCrossOutColor(this.ctx));
                p2.setStyle(Paint.Style.STROKE);
                p2.setStrokeWidth((Utils.calcScaledPixelSize(this.ctx, 5) * this.f23rs.f22rc.vDevDPI) / this.f23rs.f22rc.vUserDPI);
                p2.setAntiAlias(true);
                Path path3 = new Path();
                int percent = this.selectionTool == 2 ? 13 : 43;
                if (this.f23rs.readMode || pageRect.wModes.firstElement().intValue() == 0) {
                    for (XYRect rect4 : pageRect.rects) {
                        int y = ((rect4.f167y + rect4.height) - 1) - ((rect4.height * percent) / 100);
                        path3.moveTo(rect4.f166x, y);
                        path3.lineTo(rect4.f166x + rect4.width, y);
                    }
                } else {
                    for (XYRect rect5 : pageRect.rects) {
                        int x = ((rect5.f166x + rect5.width) - 1) - ((rect5.width * percent) / 100);
                        path3.moveTo(x, rect5.f167y);
                        path3.lineTo(x, rect5.f167y + rect5.height);
                    }
                }
                path3.transform(getMatrix(this.f23rs.pageNum));
                canvas.drawPath(path3, p2);
            }
            if (this.f23rs.supportsResizableSelections && this.selectionMode != 5 && this.selectionMode != 7) {
                drawSelectionHandles(canvas, pageRect);
            }
        }
    }

    private void drawSelectionCursor(Canvas canvas) {
        if (this.selectionMode == 6 || this.selectionMode == 7) {
            Bitmap bm = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_cur_select_text);
            Point pt = getScreenPoint(this.f23rs.pageNum, this.selectionPt1.x, this.selectionPt1.y);
            int width = bm.getWidth();
            int height = bm.getHeight();
            int x = pt.x - (width / 2);
            int y = pt.y - (height / 2);
            if (this.f23rs.rotation == 0 || this.f23rs.rotation == 180) {
                canvas.drawBitmap(bm, x, y, (Paint) null);
                return;
            }
            Matrix matrix = new Matrix();
            matrix.postRotate(90.0f, width / 2, height / 2);
            matrix.postTranslate(x, y);
            canvas.drawBitmap(bm, matrix, null);
        }
    }

    private void drawSelectionHandles(Canvas canvas, PageRect pageRect) {
        Paint paint = new Paint();
        int horzOffset = Utils.calcScaledPixelSize(this.ctx, 12);
        int vertOffset = Utils.calcScaledPixelSize(this.ctx, 2);
        XYRect rect = pageRect.rects.firstElement();
        if (this.f23rs.readMode || pageRect.wModes.firstElement().intValue() == 0) {
            Bitmap handle = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_text_select_handle_left);
            Point screenPt = getScreenPoint(this.f23rs.pageNum, rect.f166x, rect.f167y + rect.height);
            canvas.drawBitmap(handle, (screenPt.x - (handle.getWidth() - horzOffset)) - 1, (screenPt.y - vertOffset) + 1, paint);
        } else {
            Bitmap handle2 = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_text_select_handle_right);
            Point screenPt2 = getScreenPoint(this.f23rs.pageNum, rect.f166x + rect.width, rect.f167y);
            Matrix matrix = new Matrix();
            matrix.postRotate(-90.0f);
            matrix.postTranslate((screenPt2.x - vertOffset) + 1, (screenPt2.y + horzOffset) - 1);
            canvas.drawBitmap(handle2, matrix, paint);
        }
        XYRect rect2 = pageRect.rects.lastElement();
        Point screenPt3 = getScreenPoint(this.f23rs.pageNum, rect2.f166x + rect2.width, rect2.f167y + rect2.height);
        if (this.f23rs.readMode || pageRect.wModes.firstElement().intValue() == 0) {
            canvas.drawBitmap(BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_text_select_handle_right), (screenPt3.x - horzOffset) + 1, (screenPt3.y - vertOffset) + 1, paint);
            return;
        }
        Bitmap handle3 = BitmapFactory.decodeResource(this.res, C0180R.drawable.cer_text_select_handle_left);
        Matrix matrix2 = new Matrix();
        matrix2.postRotate(-90.0f);
        matrix2.postTranslate((screenPt3.x - vertOffset) + 1, screenPt3.y + (handle3.getWidth() - horzOffset) + 1);
        canvas.drawBitmap(handle3, matrix2, paint);
    }

    public String getSelectedText() {
        PageRect pageRect;
        if (this.selectionRange == null || (pageRect = this.f23rs.pdfRender.getPageRectFromObjRange(this.selectionRange, true, this.f23rs.readMode, this.f23rs.pageNum)) == null) {
            return null;
        }
        return pageRect.str;
    }

    public boolean isTextSelected() {
        return this.selectionMode == 2;
    }

    private void moveSelectionCursor(int deltaX, int deltaY) {
        Point screenPt = getScreenPoint(this.f23rs.pageNum, this.selectionPt1.x, this.selectionPt1.y);
        screenPt.x += deltaX;
        screenPt.y += deltaY;
        Point pagePt = getPagePoint(this.f23rs.pageNum, screenPt.x, screenPt.y);
        XYRect userRect = this.f23rs.f22rc.getUserRect(this.f23rs.pageNum, false);
        if (pagePt.x < 0) {
            pagePt.x = 0;
        }
        if (pagePt.y < 0) {
            pagePt.y = 0;
        }
        if (this.f23rs.rotation == 0 || this.f23rs.rotation == 180) {
            if (pagePt.x > userRect.width) {
                pagePt.x = userRect.width;
            }
            if (pagePt.y > userRect.height) {
                pagePt.y = userRect.height;
            }
        } else {
            if (pagePt.x > userRect.height) {
                pagePt.x = userRect.height;
            }
            if (pagePt.y > userRect.width) {
                pagePt.y = userRect.width;
            }
        }
        this.selectionPt1.x = pagePt.x;
        this.selectionPt1.y = pagePt.y;
        if (this.selectionMode == 7) {
            this.selectionRange = this.f23rs.pdfRender.getObjRangeFromPoints(this.selectionPt0, this.selectionPt1, false, this.f23rs.readMode, false, false, this.f23rs.pageNum);
        }
        if (screenPt.x < 0 || screenPt.x > getClientWidth()) {
            this.f23rs.scroll.f164x += deltaX;
        }
        if (screenPt.y < 0 || screenPt.y > getClientHeight()) {
            this.f23rs.scroll.f165y += deltaY;
        }
        validateScroll(null, false);
        invalidate();
    }

    public void selectAll() {
        Point pt1 = new Point(0, 0);
        Point pt2 = new Point(Integer.MAX_VALUE, Integer.MAX_VALUE);
        this.selectionRange = this.f23rs.pdfRender.getObjRangeFromPoints(pt1, pt2, true, this.f23rs.readMode, false, false, this.f23rs.pageNum);
        if (this.selectionRange != null) {
            invalidate();
            startActionMode();
        } else {
            Utils.showAlertDlg(this.ctx, C0180R.string.cer_misc_no_selection, false);
        }
    }

    public void showColorPicker(final int type) {
        int color = getToolColor(type);
        boolean isFillColor = type == 2;
        int titleId = isFillColor ? C0180R.string.cer_menu_fill_color : C0180R.string.cer_menu_color;
        ColorPickerDialog dlg = new ColorPickerDialog(getContext(), this.res.getString(titleId), color, isFillColor, new ColorPickerDialog.OnColorChangeListener() { // from class: com.cerience.reader.app.RenderView.13
            @Override // com.cerience.reader.app.ColorPickerDialog.OnColorChangeListener
            public void onColorChange(int color2) {
                RenderView.this.setToolColor(type, color2);
                RenderView.this.selector.refresh();
                if (RenderView.this.selector instanceof AnnotSelector) {
                    RenderView.this.redrawAnnotations();
                } else {
                    RenderView.this.invalidate();
                }
            }
        });
        dlg.show();
    }

    private int getToolColor(int type) {
        if (this.selector instanceof AnnotSelector) {
            PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
            if (type != 2) {
                int color = annot.getForeColor().intValue();
                return color;
            }
            int color2 = annot.getFillColor().intValue();
            return color2;
        }
        if (this.selector instanceof FreehandTool) {
            int color3 = Prefs.getFreehandColor(this.ctx);
            return color3;
        }
        if (this.selector instanceof RectSelector) {
            if (type != 2) {
                int color4 = Prefs.getDrawingColor(this.ctx);
                return color4;
            }
            int color5 = Prefs.getDrawingFillColor(this.ctx);
            return color5;
        }
        if (this.selectionTool == 1) {
            int color6 = Prefs.getHighlightColor(getContext());
            return color6;
        }
        if (this.selectionTool == 2) {
            int color7 = Prefs.getUnderlineColor(getContext());
            return color7;
        }
        if (this.selectionTool != 3) {
            return -16777216;
        }
        int color8 = Prefs.getCrossOutColor(getContext());
        return color8;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setToolColor(int type, int color) {
        if (this.selector instanceof AnnotSelector) {
            PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
            if (type == 2) {
                annot.setFillColor(color);
            } else {
                annot.setForeColor(color);
            }
            int annotType = annot.getType();
            if (annotType == 1) {
                Prefs.setStickyNoteColor(getContext(), color);
                return;
            }
            if (annotType == 2) {
                Prefs.setHighlightColor(getContext(), color);
                return;
            }
            if (annotType == 3) {
                Prefs.setUnderlineColor(getContext(), color);
                return;
            }
            if (annotType == 4) {
                Prefs.setCrossOutColor(getContext(), color);
                return;
            }
            if (annotType == 7) {
                if (type == 2) {
                    Prefs.setTextBoxFillColor(getContext(), color);
                    return;
                } else {
                    Prefs.setTextBoxColor(getContext(), color);
                    return;
                }
            }
            if (annotType == 18) {
                Prefs.setFreehandColor(getContext(), color);
                return;
            } else if (type == 2) {
                Prefs.setDrawingFillColor(this.ctx, color);
                return;
            } else {
                Prefs.setDrawingColor(this.ctx, color);
                return;
            }
        }
        if (this.selector instanceof FreehandTool) {
            Prefs.setFreehandColor(this.ctx, color);
            return;
        }
        if (this.selector instanceof RectSelector) {
            if (type == 2) {
                ((RectSelector) this.selector).setFillColor(color);
                Prefs.setDrawingFillColor(this.ctx, color);
                return;
            } else {
                ((RectSelector) this.selector).setColor(color);
                Prefs.setDrawingColor(this.ctx, color);
                return;
            }
        }
        if (this.selectionTool == 1) {
            Prefs.setHighlightColor(getContext(), color);
        } else if (this.selectionTool == 2) {
            Prefs.setUnderlineColor(getContext(), color);
        } else if (this.selectionTool == 3) {
            Prefs.setCrossOutColor(getContext(), color);
        }
    }

    public void showThicknessPicker() {
        final boolean allowNoBorder = allowNoBorderWidth();
        int count = allowNoBorder ? 13 : 12;
        String[] items = new String[count];
        int i = 0;
        if (allowNoBorder) {
            int i2 = 0 + 1;
            items[0] = this.res.getString(C0180R.string.cer_misc_no_border);
            i = i2;
        }
        int i3 = i + 1;
        items[i] = this.res.getString(C0180R.string.cer_misc_05_point);
        int i4 = i3 + 1;
        items[i3] = this.res.getString(C0180R.string.cer_misc_1_point);
        int i5 = i4 + 1;
        items[i4] = this.res.getString(C0180R.string.cer_misc_2_point);
        int i6 = i5 + 1;
        items[i5] = this.res.getString(C0180R.string.cer_misc_3_point);
        int i7 = i6 + 1;
        items[i6] = this.res.getString(C0180R.string.cer_misc_4_point);
        int i8 = i7 + 1;
        items[i7] = this.res.getString(C0180R.string.cer_misc_5_point);
        int i9 = i8 + 1;
        items[i8] = this.res.getString(C0180R.string.cer_misc_6_point);
        int i10 = i9 + 1;
        items[i9] = this.res.getString(C0180R.string.cer_misc_7_point);
        int i11 = i10 + 1;
        items[i10] = this.res.getString(C0180R.string.cer_misc_8_point);
        int i12 = i11 + 1;
        items[i11] = this.res.getString(C0180R.string.cer_misc_9_point);
        int i13 = i12 + 1;
        items[i12] = this.res.getString(C0180R.string.cer_misc_10_point);
        int i14 = i13 + 1;
        items[i13] = this.res.getString(C0180R.string.cer_misc_11_point);
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(C0180R.string.cer_menu_thickness);
        builder.setItems(items, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int item) {
                float lineWidth;
                if (!allowNoBorder) {
                    item++;
                }
                switch (item) {
                    case 0:
                        lineWidth = 0.0f;
                        break;
                    case 1:
                        lineWidth = 0.5f;
                        break;
                    case 2:
                        lineWidth = 1.0f;
                        break;
                    case 3:
                        lineWidth = 2.0f;
                        break;
                    case 4:
                        lineWidth = 3.0f;
                        break;
                    case 5:
                        lineWidth = 4.0f;
                        break;
                    case 6:
                        lineWidth = 5.0f;
                        break;
                    case 7:
                        lineWidth = 6.0f;
                        break;
                    case 8:
                        lineWidth = 7.0f;
                        break;
                    case 9:
                        lineWidth = 8.0f;
                        break;
                    case 10:
                        lineWidth = 9.0f;
                        break;
                    case 11:
                        lineWidth = 10.0f;
                        break;
                    case 12:
                        lineWidth = 11.0f;
                        break;
                    default:
                        lineWidth = 1.0f;
                        break;
                }
                RenderView.this.setToolLineWidth(lineWidth);
                RenderView.this.selector.refresh();
                if (RenderView.this.selector instanceof AnnotSelector) {
                    RenderView.this.redrawAnnotations();
                } else {
                    RenderView.this.invalidate();
                }
            }
        });
        AlertDialog dlg = builder.show();
        dlg.setCanceledOnTouchOutside(true);
    }

    private boolean allowNoBorderWidth() {
        if (!(this.selector instanceof AnnotSelector)) {
            return false;
        }
        PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
        return annot.getType() == 7;
    }

    void setToolLineWidth(float lineWidth) {
        if (this.selector instanceof AnnotSelector) {
            PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
            annot.setBorderWidth(lineWidth);
            if (annot.getType() == 7) {
                Prefs.setTextBoxBorderWidth(getContext(), lineWidth);
                return;
            } else if (annot.getType() == 18) {
                Prefs.setFreehandWidth(getContext(), lineWidth);
                return;
            } else {
                Prefs.setDrawingWidth(getContext(), lineWidth);
                return;
            }
        }
        if (this.selector instanceof FreehandTool) {
            Prefs.setFreehandWidth(getContext(), lineWidth);
        } else if (this.selector instanceof RectSelector) {
            Prefs.setDrawingWidth(getContext(), lineWidth);
        }
    }

    public void showFontSizePicker() {
        final PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
        if (annot instanceof PdfTextBoxAnnot) {
            String[] items = {this.res.getString(C0180R.string.cer_misc_8_point), this.res.getString(C0180R.string.cer_misc_9_point), this.res.getString(C0180R.string.cer_misc_10_point), this.res.getString(C0180R.string.cer_misc_12_point), this.res.getString(C0180R.string.cer_misc_14_point), this.res.getString(C0180R.string.cer_misc_16_point), this.res.getString(C0180R.string.cer_misc_18_point), this.res.getString(C0180R.string.cer_misc_20_point), this.res.getString(C0180R.string.cer_misc_24_point)};
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle(C0180R.string.cer_menu_font_size);
            builder.setItems(items, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.15
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int item) {
                    int size;
                    switch (item) {
                        case 0:
                            size = 8;
                            break;
                        case 1:
                            size = 9;
                            break;
                        case 2:
                            size = 10;
                            break;
                        case 3:
                            size = 12;
                            break;
                        case 4:
                            size = 14;
                            break;
                        case 5:
                            size = 16;
                            break;
                        case 6:
                            size = 18;
                            break;
                        case 7:
                            size = 20;
                            break;
                        case 8:
                            size = 24;
                            break;
                        default:
                            size = 12;
                            break;
                    }
                    Prefs.setTextBoxFontSize(RenderView.this.getContext(), size);
                    ((PdfTextBoxAnnot) annot).setFontSize(size);
                    RenderView.this.selector.refresh();
                    RenderView.this.redrawAnnotations();
                }
            });
            AlertDialog dlg = builder.show();
            dlg.setCanceledOnTouchOutside(true);
        }
    }

    public void showNoteDialog() {
        String text;
        if (this.selectionTool != 0) {
            text = this.selectionText != null ? this.selectionText : getSelectedText();
        } else {
            text = this.selector.getText();
        }
        if (text == null) {
            text = getSelectedText();
        }
        NoteDialog dlg = new NoteDialog(getContext(), text, false, new NoteDialog.OnNoteChangeListener() { // from class: com.cerience.reader.app.RenderView.16
            @Override // com.cerience.reader.app.NoteDialog.OnNoteChangeListener
            public void onNoteChange(String note) {
                if (RenderView.this.selectionTool != 0) {
                    RenderView.this.selectionText = note;
                } else {
                    RenderView.this.selector.setText(note);
                }
            }
        });
        dlg.show();
    }

    public void setSelectionTool(int tool) {
        this.selectionTool = tool;
    }

    public void setDrawMode(int mode) {
        if (!this.f23rs.pdfRender.allowAnnotationEdits()) {
            Utils.showAlertDlg(this.ctx, C0180R.string.cer_security_comments, false);
            return;
        }
        if (passesReadOnlyCheck()) {
            finishActionMode();
            this.toolbar.show(false);
            if (mode == 0) {
                this.selector = new ObjectSelector(this);
                return;
            }
            if (mode == 2) {
                this.selector = new FreehandTool(this);
                return;
            }
            if (mode == 1) {
                this.selector = new PointSelector(this, null, new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.17
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(1, RenderView.this.res.getString(C0180R.string.cer_menu_sticky_note));
                    }
                });
                return;
            }
            if (mode == 8) {
                this.selectionMode = 4;
                this.selectionTool = 1;
                this.selectionPtEvent.set(0, 0);
                this.selectionPtOffset.set(0, 0);
                return;
            }
            if (mode == 9) {
                this.selectionMode = 4;
                this.selectionTool = 2;
                this.selectionPtEvent.set(0, 0);
                this.selectionPtOffset.set(0, 0);
                return;
            }
            if (mode == 10) {
                this.selectionMode = 4;
                this.selectionTool = 3;
                this.selectionPtEvent.set(0, 0);
                this.selectionPtOffset.set(0, 0);
                return;
            }
            if (mode == 3) {
                this.selector = new RectSelector(this, 0, Prefs.getDrawingWidth(getContext()), Prefs.getDrawingColor(getContext()), Prefs.getDrawingFillColor(getContext()), new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.18
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(12, RenderView.this.getResources().getString(C0180R.string.cer_misc_rectangle));
                    }
                });
                return;
            }
            if (mode == 4) {
                this.selector = new RectSelector(this, 1, Prefs.getDrawingWidth(getContext()), Prefs.getDrawingColor(getContext()), Prefs.getDrawingFillColor(getContext()), new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.19
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(13, RenderView.this.getResources().getString(C0180R.string.cer_misc_oval));
                    }
                });
                return;
            }
            if (mode == 5) {
                this.selector = new RectSelector(this, 2, Prefs.getDrawingWidth(getContext()), Prefs.getDrawingColor(getContext()), 0, new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.20
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(10, RenderView.this.getResources().getString(C0180R.string.cer_misc_line));
                    }
                });
            } else if (mode == 6) {
                this.selector = new RectSelector(this, 3, Prefs.getDrawingWidth(getContext()), Prefs.getDrawingColor(getContext()), 0, new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.21
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(11, RenderView.this.getResources().getString(C0180R.string.cer_misc_line));
                    }
                });
            } else if (mode == 7) {
                this.selector = new RectSelector(this, 0, Prefs.getTextBoxBorderWidth(getContext()), Prefs.getTextBoxColor(getContext()), Prefs.getTextBoxFillColor(getContext()), new ObjectSelector.OnSelectedListener() { // from class: com.cerience.reader.app.RenderView.22
                    @Override // com.cerience.reader.app.ObjectSelector.OnSelectedListener
                    public void onSelected(ObjectSelector selector) {
                        RenderView.this.addAnnotation(7, RenderView.this.getResources().getString(C0180R.string.cer_misc_text_box));
                    }
                });
            }
        }
    }

    public void showAnnotDeleteDialog() {
        if (!this.f23rs.pdfRender.allowAnnotationEdits()) {
            Utils.showAlertDlg(this.ctx, C0180R.string.cer_security_comments, false);
            return;
        }
        if (this.selector.type() == 4) {
            if (Prefs.getConfirmBeforeDeletingComments(this.ctx)) {
                AlertDialog.Builder dlg = new AlertDialog.Builder(this.ctx);
                dlg.setTitle(C0180R.string.cer_app_name);
                dlg.setMessage(this.res.getString(C0180R.string.cer_confirm_delete_comment));
                dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.23
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        try {
                            PdfAnnot annot = ((AnnotSelector) RenderView.this.selector).getAnnot();
                            RenderView.this.f23rs.pdfRender.getAnnotList().removeAnnotObj(annot);
                            RenderView.this.finishActionMode();
                            RenderView.this.redrawAnnotations();
                        } catch (Exception e) {
                            Utils.showAlertDlg(RenderView.this.ctx, C0180R.string.cer_err_operation_failed, false);
                        }
                    }
                });
                dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
                dlg.show();
                return;
            }
            try {
                PdfAnnot annot = ((AnnotSelector) this.selector).getAnnot();
                this.f23rs.pdfRender.getAnnotList().removeAnnotObj(annot);
                finishActionMode();
                redrawAnnotations();
                return;
            } catch (Exception e) {
                Utils.showAlertDlg(this.ctx, C0180R.string.cer_err_operation_failed, false);
                return;
            }
        }
        if (this.selectionTool != 0 || this.selector.type() == 3) {
            if (Prefs.getConfirmBeforeDeletingComments(this.ctx)) {
                AlertDialog.Builder dlg2 = new AlertDialog.Builder(this.ctx);
                dlg2.setTitle(C0180R.string.cer_app_name);
                dlg2.setMessage(this.res.getString(C0180R.string.cer_confirm_delete_comment));
                dlg2.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenderView.24
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        RenderView.this.cancelSelection(true);
                        RenderView.this.finishActionMode();
                    }
                });
                dlg2.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
                dlg2.show();
                return;
            }
            cancelSelection(true);
            finishActionMode();
        }
    }

    private XYRect getDrawingPathBBox() {
        if (this.selector.type() == 3) {
            Vector<Vector<XYPoint>> drawingPaths = ((FreehandTool) this.selector).getDrawingPaths();
            if (!drawingPaths.isEmpty()) {
                int xMin = Integer.MAX_VALUE;
                int yMin = Integer.MAX_VALUE;
                int xMax = ExploreByTouchHelper.INVALID_ID;
                int yMax = ExploreByTouchHelper.INVALID_ID;
                for (Vector<XYPoint> v : drawingPaths) {
                    for (XYPoint point : v) {
                        if (xMin > point.f164x) {
                            xMin = point.f164x;
                        }
                        if (yMin > point.f165y) {
                            yMin = point.f165y;
                        }
                        if (xMax < point.f164x) {
                            xMax = point.f164x;
                        }
                        if (yMax < point.f165y) {
                            yMax = point.f165y;
                        }
                    }
                }
                return new XYRect(xMin, yMin, xMax - xMin, yMax - yMin);
            }
        }
        return null;
    }

    public void redrawAnnotations() {
        if (this.f23rs.readMode) {
            this.f23rs.pdfRender.makeReflowAnnotationBlocks(this.f23rs.pageNum, this.f23rs.f22rc.hDevDPI, this.f23rs.f22rc.hUserDPI);
        }
        this.f23rs.f22rc.reset(true);
        this.f23rs.f22rc.drawPages(null, this.f23rs.scroll, getPageMsg(), true);
        updateSiblingViews(true);
    }

    public void undoEdit() {
        if (this.selector.type() == 3) {
            Vector<Vector<XYPoint>> drawingPaths = ((FreehandTool) this.selector).getDrawingPaths();
            if (!drawingPaths.isEmpty()) {
                drawingPaths.removeElementAt(drawingPaths.size() - 1);
                if (drawingPaths.isEmpty()) {
                    finishActionMode();
                } else {
                    invalidate();
                }
            }
        }
    }

    private class LinkRects {
        private Vector<PageRect> rects;

        LinkRects() {
        }

        synchronized int size() {
            return this.rects == null ? 0 : this.rects.size();
        }

        synchronized boolean haveLinks() {
            boolean z = false;
            synchronized (this) {
                if (this.rects != null && !this.rects.isEmpty()) {
                    z = true;
                }
            }
            return z;
        }

        synchronized PageRect getRect(int index) {
            PageRect pageRectElementAt;
            if (this.rects == null) {
                XYRect rect = new XYRect(0, 0, 0, 0);
                Vector<XYRect> dummy = new Vector<>();
                dummy.addElement(rect);
                pageRectElementAt = new PageRect(dummy, 0);
            } else {
                if (index >= this.rects.size()) {
                    index = this.rects.size() - 1;
                }
                pageRectElementAt = this.rects.elementAt(index);
            }
            return pageRectElementAt;
        }

        synchronized void setRects(Vector<PageRect> rectsA) {
            if (this.rects != null) {
                this.rects.clear();
                this.rects = null;
            }
            this.rects = rectsA;
        }
    }

    private void saveHistory() {
        if (this.historyEnabled) {
            XYRect devRect = this.f23rs.f22rc.getDevRect(this.f23rs.pageNum);
            XYPoint scrollPt = new XYPoint(this.f23rs.scroll.f164x - devRect.f166x, this.f23rs.scroll.f165y - devRect.f167y);
            this.history.push(new HistoryInfo(this.f23rs.pageNum, this.f23rs.readMode, this.f23rs.readMode ? this.f23rs.readingLevel : this.f23rs.zoomLevel, scrollPt, this.activeLink));
        }
    }

    private void navigateBack() {
        if (this.historyEnabled) {
            HistoryInfo hi = this.history.pop();
            this.f23rs.readMode = hi.readMode;
            if (this.f23rs.readMode) {
                this.f23rs.readingLevel = hi.viewLevel;
                this.f23rs.location.set(7, new XYPoint(hi.scroll), 0);
            } else {
                this.f23rs.zoomLevel = hi.viewLevel;
            }
            gotoPage(hi.pageNum, hi.scroll, false, true);
            this.activeLink = hi.activeLink;
            invalidate();
        }
    }

    private class HistoryInfo {
        public int activeLink;
        public int pageNum;
        public boolean readMode;
        public XYPoint scroll;
        public int viewLevel;

        HistoryInfo(int pageNum, boolean readMode, int viewLevel, XYPoint scroll, int activeLink) {
            this.scroll = new XYPoint();
            this.pageNum = pageNum;
            this.readMode = readMode;
            this.viewLevel = viewLevel;
            this.scroll = scroll;
            this.activeLink = activeLink;
        }
    }

    private class SimpleOnGestureListener extends GestureDetector.SimpleOnGestureListener {
        private boolean singleTapUpHandledEvent;

        public SimpleOnGestureListener() {
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onDoubleTap(MotionEvent e) {
            if (RenderView.this.f23rs != null) {
                if (!RenderView.this.f23rs.readMode) {
                    int curZoomLevel = RenderView.this.getZoomLevel();
                    int pageNum = RenderView.this.f23rs.f22rc.getPageFromPoint(new XYPoint((int) e.getX(), (int) e.getY()));
                    Point pagePt = RenderView.this.getPagePoint(pageNum, e);
                    int zoomedOutLevel = RenderView.this.getOrientationZoomLevel();
                    int zoomedInLevel = Math.min(zoomedOutLevel * 2, RenderView.this.f23rs.zoomLevels[RenderView.this.f23rs.zoomLevels.length - 1]);
                    BlockObj blockObj = RenderView.this.f23rs.pdfRender.getBlockObjFromPoint(pagePt, false, pageNum);
                    if (blockObj != null) {
                        int pad = RenderView.this.f23rs.f22rc.hUserDPI / 8;
                        XYRect pageRect = new XYRect(blockObj.xBegin - pad, blockObj.yBegin - pad, (blockObj.xEnd - blockObj.xBegin) + (pad * 2), (blockObj.yEnd - blockObj.yBegin) + (pad * 2));
                        int zoomedFitLevel = RenderView.this.getFitZoomLevel(pageRect);
                        if (zoomedFitLevel > curZoomLevel) {
                            RenderView.this.performZoom(pageRect);
                            return true;
                        }
                    }
                    if (RenderView.this.inFlingToPageMode()) {
                        zoomedOutLevel = Math.max(zoomedOutLevel, RenderView.this.f23rs.f22rc.calcFitPageZoomLevel(RenderView.this.f23rs.pageNum));
                    }
                    if (zoomedInLevel != -1) {
                        if (pageNum != RenderView.this.f23rs.pageNum) {
                            RenderView.this.gotoPage(pageNum, null, false, true);
                        }
                        int newZoomLevel = curZoomLevel < zoomedInLevel ? zoomedInLevel : zoomedOutLevel;
                        RenderView.this.performZoom(newZoomLevel, pagePt);
                    }
                }
                return true;
            }
            return false;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onDoubleTapEvent(MotionEvent e) {
            return super.onDoubleTapEvent(e);
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onDown(MotionEvent e) {
            RenderView.this.longPressIgnore = RenderView.this.flingManager.isFlinging();
            if (!RenderView.this.inFlingToReadMode()) {
                RenderView.this.flingManager.stop();
                RenderView.this.scrollingToPage = false;
                return true;
            }
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (RenderView.this.f23rs != null && RenderView.this.f23rs.docLoaded) {
                int minX = ExploreByTouchHelper.INVALID_ID;
                int minY = ExploreByTouchHelper.INVALID_ID;
                int maxX = Integer.MAX_VALUE;
                int maxY = Integer.MAX_VALUE;
                if (RenderView.this.isPageTurnAnimated(RenderView.this.f23rs.pageNum)) {
                    RenderView.this.animatePageTurn(velocityX < 0.0f);
                    return true;
                }
                if (!RenderView.this.inFlingToReadMode()) {
                    if (RenderView.this.inFlingToPageMode()) {
                        int curMostVisiblePageNum = RenderView.this.f23rs.f22rc.getMostVisiblePage(RenderView.this.f23rs.scroll);
                        int oldMostVisiblePageNum = RenderView.this.f23rs.f22rc.getMostVisiblePage(RenderView.this.initialTouchDownScrollPos);
                        if (curMostVisiblePageNum == oldMostVisiblePageNum) {
                            XYRect devRect = RenderView.this.f23rs.f22rc.getDevRect(oldMostVisiblePageNum);
                            if (RenderView.this.isHorizontalLayout()) {
                                int clientWidth = RenderView.this.getClientWidth();
                                minX = (((RenderView.this.f23rs.scroll.f164x + clientWidth) - devRect.f166x) - devRect.width) - 5;
                                maxX = (RenderView.this.f23rs.scroll.f164x - devRect.f166x) + 5;
                                boolean hitLeftSide = RenderView.this.initialTouchDownScrollPos.f164x - devRect.f166x <= 0;
                                boolean hitRightSide = ((RenderView.this.initialTouchDownScrollPos.f164x + clientWidth) - devRect.f166x) - devRect.width >= 0;
                                if (Math.abs(velocityX) > Math.abs(velocityY) && Math.abs(velocityX) >= 500.0f) {
                                    if (hitLeftSide && velocityX > 0.0f && maxX <= 0 && oldMostVisiblePageNum > 1) {
                                        RenderView.this.scrollToPage(oldMostVisiblePageNum - 1, true);
                                        return true;
                                    }
                                    if (hitRightSide && velocityX < 0.0f && minX >= 0 && oldMostVisiblePageNum < RenderView.this.getNumPages()) {
                                        RenderView.this.scrollToPage(oldMostVisiblePageNum + 1, true);
                                        return true;
                                    }
                                }
                                if (devRect.width < clientWidth) {
                                    int dx = RenderView.this.f23rs.scroll.f164x - (devRect.f166x - ((clientWidth - devRect.width) / 2));
                                    if (dx < 0) {
                                        velocityX = Math.min(-500, dx * 5);
                                        minX = dx;
                                        maxX = Integer.MAX_VALUE;
                                    } else if (dx > 0) {
                                        velocityX = Math.max(500, dx * 5);
                                        minX = ExploreByTouchHelper.INVALID_ID;
                                        maxX = dx;
                                    } else {
                                        maxX = 0;
                                        minX = 0;
                                    }
                                } else if (minX >= 0) {
                                    velocityX = Math.max(500, minX * 5);
                                    maxX = minX;
                                    minX = ExploreByTouchHelper.INVALID_ID;
                                } else if (maxX <= 0) {
                                    velocityX = Math.min(-500, maxX * 5);
                                    minX = maxX;
                                    maxX = Integer.MAX_VALUE;
                                }
                                if (!RenderView.this.animatePageSnapBack && (minX == Integer.MIN_VALUE || maxX == Integer.MAX_VALUE)) {
                                    RenderView.this.scrollToPage(curMostVisiblePageNum, false);
                                    maxX = 0;
                                    minX = 0;
                                }
                            } else {
                                int clientHeight = RenderView.this.getClientHeight();
                                minY = (((RenderView.this.f23rs.scroll.f165y + clientHeight) - devRect.f167y) - devRect.height) - 5;
                                maxY = (RenderView.this.f23rs.scroll.f165y - devRect.f167y) + 5;
                                boolean hitTopSide = RenderView.this.initialTouchDownScrollPos.f165y - devRect.f167y <= 0;
                                boolean hitBottomSide = ((RenderView.this.initialTouchDownScrollPos.f165y + clientHeight) - devRect.f167y) - devRect.height >= 0;
                                if (Math.abs(velocityY) > Math.abs(velocityX) && Math.abs(velocityY) >= 500.0f) {
                                    if (hitTopSide && velocityY > 0.0f && maxY <= 0 && oldMostVisiblePageNum > 1) {
                                        RenderView.this.scrollToPage(oldMostVisiblePageNum - 1, true);
                                        return true;
                                    }
                                    if (hitBottomSide && velocityY < 0.0f && minY >= 0 && oldMostVisiblePageNum < RenderView.this.getNumPages()) {
                                        RenderView.this.scrollToPage(oldMostVisiblePageNum + 1, true);
                                        return true;
                                    }
                                }
                                if (devRect.height < clientHeight) {
                                    int dy = RenderView.this.f23rs.scroll.f165y - (devRect.f167y - ((clientHeight - devRect.height) / 2));
                                    if (dy < 0) {
                                        velocityY = Math.min(-500, dy * 5);
                                        minY = dy;
                                        maxY = Integer.MAX_VALUE;
                                    } else if (dy > 0) {
                                        velocityY = Math.max(500, dy * 5);
                                        minY = ExploreByTouchHelper.INVALID_ID;
                                        maxY = dy;
                                    } else {
                                        maxY = 0;
                                        minY = 0;
                                    }
                                } else if (minY >= 0) {
                                    velocityY = Math.max(500, minY * 5);
                                    maxY = minY;
                                    minY = ExploreByTouchHelper.INVALID_ID;
                                } else if (maxY <= 0) {
                                    velocityY = Math.min(-500, maxY * 5);
                                    minY = maxY;
                                    maxY = Integer.MAX_VALUE;
                                }
                                if (!RenderView.this.animatePageSnapBack && (minY == Integer.MIN_VALUE || maxY == Integer.MAX_VALUE)) {
                                    RenderView.this.scrollToPage(curMostVisiblePageNum, false);
                                    maxY = 0;
                                    minY = 0;
                                }
                            }
                        } else {
                            RenderView.this.scrollToPage(curMostVisiblePageNum, true);
                            return true;
                        }
                    }
                    RenderView.this.flingManager.start((int) velocityX, (int) velocityY, minX, maxX, minY, maxY);
                    return true;
                }
                if (!RenderView.this.isVerticalLayout() || Math.abs(velocityY) <= Math.abs(velocityX)) {
                    if (RenderView.this.isHorizontalLayout() && Math.abs(velocityX) > Math.abs(velocityY)) {
                        RenderView.this.scrollScreenful(velocityX < 0.0f, false);
                    }
                } else {
                    RenderView.this.scrollScreenful(velocityY < 0.0f, false);
                }
                return true;
            }
            return false;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public void onLongPress(MotionEvent e) {
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            RenderView.this.longPressHandler.removeMessages(0);
            if (RenderView.this.f23rs == null || RenderView.this.inFlingToReadMode()) {
                return false;
            }
            if (RenderView.this.activeLink != -1) {
                RenderView.this.activeLink = -1;
                RenderView.this.activeLinkPressed = false;
                RenderView.this.invalidate();
            }
            if (RenderView.this.isPageTurnAnimated(RenderView.this.f23rs.pageNum) || !RenderView.this.f23rs.docLoaded) {
                return true;
            }
            RenderView.this.scrollDelta((int) distanceX, (int) distanceY, 5);
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public void onShowPress(MotionEvent e) {
            boolean repaint = false;
            int hitLink = RenderView.this.getLinkFromEvent(e);
            if (hitLink != RenderView.this.activeLink) {
                RenderView.this.activeLink = hitLink;
                repaint = true;
            }
            if (RenderView.this.activeLink != -1) {
                RenderView.this.activeLinkPressed = true;
                repaint = true;
            } else if (!RenderView.this.longPressIgnore) {
                Message msg = Message.obtain();
                msg.what = 0;
                msg.obj = MotionEvent.obtain(e);
                RenderView.this.longPressHandler.sendMessageDelayed(msg, ViewConfiguration.getLongPressTimeout());
            }
            if (repaint) {
                RenderView.this.invalidate();
            }
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onSingleTapConfirmed(MotionEvent e) {
            int dx;
            int dy;
            int dy2;
            int dx2;
            int dx3;
            int dy3;
            if (RenderView.this.f23rs == null || RenderView.this.f23rs.f22rc == null || RenderView.this.f23rs.pdfRender == null) {
                return false;
            }
            if (!this.singleTapUpHandledEvent) {
                PdfAnnot annot = RenderView.this.getAnnotFromEvent(e);
                if (annot != null) {
                    if (annot.isMarkup()) {
                        RenderView.this.cancelSelection(false);
                        RenderView.this.selector = new AnnotSelector(RenderView.this, annot, false);
                        RenderView.this.selector.onTouchEvent(e);
                        RenderView.this.invalidate();
                        RenderView.this.startActionMode();
                        return true;
                    }
                    if (annot.isFormField()) {
                        RenderView.this.finishActionMode();
                        RenderView.this.selector = FormTool.getInstance(RenderView.this, annot, true);
                        RenderView.this.selector.onTouchEvent(e);
                        RenderView.this.invalidate();
                        return true;
                    }
                } else if (RenderView.this.selector.type() != 5) {
                    if (RenderView.this.actionBarHelper.inActionMode()) {
                        RenderView.this.finishActionMode();
                        return true;
                    }
                } else {
                    RenderView.this.cancelSelection(true);
                    return true;
                }
                int x = (int) e.getX();
                int y = (int) e.getY();
                int tapWH = Math.min(RenderView.this.getWidth(), RenderView.this.getHeight()) / 8;
                if (x < tapWH || y < tapWH || x > RenderView.this.getWidth() - tapWH || y > RenderView.this.getHeight() - tapWH) {
                    int curPageNum = RenderView.this.f23rs.f22rc.getMostVisiblePage(RenderView.this.f23rs.scroll);
                    int clientHeight = RenderView.this.getClientHeight();
                    int clientWidth = RenderView.this.getClientWidth();
                    XYRect devRect = RenderView.this.f23rs.f22rc.getDevRect(RenderView.this.f23rs.pageNum);
                    XYPoint scrollRange = RenderView.this.f23rs.f22rc.getScrollRange();
                    if (RenderView.this.isHorizontalLayout()) {
                        if (RenderView.this.inFlingToPageMode()) {
                            if (y < tapWH) {
                                int dy4 = Math.min(clientHeight, RenderView.this.f23rs.scroll.f165y);
                                if (dy4 > 0) {
                                    RenderView.this.flingManager.start(0, dy4, 500);
                                    return true;
                                }
                            } else if (y > RenderView.this.getHeight() - tapWH && (dy3 = Math.min(clientHeight, (scrollRange.f165y - RenderView.this.f23rs.scroll.f165y) - clientHeight)) > 0) {
                                RenderView.this.flingManager.start(0, -dy3, 500);
                                return true;
                            }
                        }
                        if (x < tapWH) {
                            if (!RenderView.this.inFlingToReadMode()) {
                                if (RenderView.this.inFlingToPageMode()) {
                                    if (devRect.width > clientWidth && (dx3 = Math.min(clientWidth, RenderView.this.f23rs.scroll.f164x - devRect.f166x)) > 0) {
                                        RenderView.this.flingManager.start(dx3, 0, 500);
                                        return true;
                                    }
                                    if (curPageNum > 1) {
                                        RenderView.this.scrollToPage(curPageNum - 1, true);
                                    }
                                }
                            } else if (RenderView.this.scrollScreenful(false, true)) {
                                RenderView.this.scrollScreenful(false, false);
                            }
                        } else if (x > RenderView.this.getWidth() - tapWH) {
                            if (!RenderView.this.inFlingToReadMode()) {
                                if (RenderView.this.inFlingToPageMode()) {
                                    if (devRect.width > clientWidth && (dx2 = Math.min(clientWidth, ((devRect.f166x + devRect.width) - RenderView.this.f23rs.scroll.f164x) - clientWidth)) > 0) {
                                        RenderView.this.flingManager.start(-dx2, 0, 500);
                                        return true;
                                    }
                                    if (curPageNum < RenderView.this.getNumPages()) {
                                        RenderView.this.scrollToPage(curPageNum + 1, true);
                                    }
                                }
                            } else if (RenderView.this.scrollScreenful(true, true)) {
                                RenderView.this.scrollScreenful(true, false);
                            }
                        }
                    } else {
                        if (x < tapWH) {
                            int dx4 = Math.min(clientWidth, RenderView.this.f23rs.scroll.f164x);
                            if (dx4 > 0) {
                                RenderView.this.flingManager.start(dx4, 0, 500);
                                return true;
                            }
                        } else if (x > RenderView.this.getWidth() - tapWH && (dx = Math.min(clientWidth, (scrollRange.f164x - RenderView.this.f23rs.scroll.f164x) - clientWidth)) > 0) {
                            RenderView.this.flingManager.start(-dx, 0, 500);
                            return true;
                        }
                        if (y < tapWH) {
                            if (!RenderView.this.inFlingToReadMode()) {
                                if (RenderView.this.inFlingToPageMode()) {
                                    if (devRect.height > clientHeight && (dy2 = Math.min(clientHeight, RenderView.this.f23rs.scroll.f165y - devRect.f167y)) > 0) {
                                        RenderView.this.flingManager.start(0, dy2, 500);
                                        return true;
                                    }
                                    if (curPageNum > 1) {
                                        RenderView.this.scrollToPage(curPageNum - 1, true);
                                    }
                                }
                            } else if (RenderView.this.scrollScreenful(false, true)) {
                                RenderView.this.scrollScreenful(false, false);
                            }
                        } else if (y > RenderView.this.getHeight() - tapWH) {
                            if (!RenderView.this.inFlingToReadMode()) {
                                if (RenderView.this.inFlingToPageMode()) {
                                    if (devRect.height > clientHeight && (dy = Math.min(clientHeight, ((devRect.f167y + devRect.height) - RenderView.this.f23rs.scroll.f165y) - clientHeight)) > 0) {
                                        RenderView.this.flingManager.start(0, -dy, 500);
                                        return true;
                                    }
                                    if (curPageNum < RenderView.this.getNumPages()) {
                                        RenderView.this.scrollToPage(curPageNum + 1, true);
                                    }
                                }
                            } else if (RenderView.this.scrollScreenful(true, true)) {
                                RenderView.this.scrollScreenful(true, false);
                            }
                        }
                    }
                    return true;
                }
                RenderView.this.showOverlayBars(!RenderView.this.isOverlayBarsVisible());
                return true;
            }
            this.singleTapUpHandledEvent = false;
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onSingleTapUp(MotionEvent e) {
            if (!RenderView.this.activeLinkPressed || RenderView.this.activeLink == -1 || RenderView.this.activeLink != RenderView.this.getLinkFromEvent(e)) {
                return super.onSingleTapUp(e);
            }
            RenderView.this.activeLinkPressed = false;
            this.singleTapUpHandledEvent = true;
            RenderView.this.invalidate();
            RenderView.this.goToLink(RenderView.this.activeLink);
            return true;
        }
    }

    @Override // android.view.View
    @SuppressLint({"WrongCall"})
    public void invalidate() {
        long now = System.currentTimeMillis();
        long diff = now - this.lastInvalidateTime;
        if (diff < MIN_REFRESH_TIME) {
            if (!this.invalidateHandler.hasMessages(0)) {
                this.invalidateHandler.sendEmptyMessageDelayed(0, MIN_REFRESH_TIME - diff);
                return;
            }
            return;
        }
        this.lastInvalidateTime = now;
        if (this.surfaceValid) {
            Canvas c = null;
            try {
                c = this.holder.lockCanvas();
                if (c != null) {
                    synchronized (this.holder) {
                        try {
                            onDraw(c);
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                }
                if (c != null) {
                    this.holder.unlockCanvasAndPost(c);
                }
            } catch (Exception e) {
                if (c != null) {
                    this.holder.unlockCanvasAndPost(c);
                }
            } catch (Throwable th2) {
                if (c != null) {
                    this.holder.unlockCanvasAndPost(c);
                }
                throw th2;
            }
        }
    }

    @Override // android.view.View
    public void postInvalidate() {
        invalidate();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        this.surfaceValid = true;
        invalidate();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        invalidate();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder holder) {
        this.surfaceValid = false;
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        private Point touchZoomCenterPt;
        private int touchZoomCurrentLevel;
        private int touchZoomMaxLevel;
        private int touchZoomMinLevel;

        private ScaleListener() {
            this.touchZoomCenterPt = new Point();
        }

        /* synthetic */ ScaleListener(RenderView renderView, ScaleListener scaleListener) {
            this();
        }

        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public boolean onScale(ScaleGestureDetector detector) {
            float scaleFactor = detector.getScaleFactor();
            this.touchZoomCurrentLevel = Math.round(this.touchZoomCurrentLevel * scaleFactor);
            if (this.touchZoomCurrentLevel < this.touchZoomMinLevel) {
                this.touchZoomCurrentLevel = this.touchZoomMinLevel;
            } else if (this.touchZoomCurrentLevel > this.touchZoomMaxLevel) {
                this.touchZoomCurrentLevel = this.touchZoomMaxLevel;
            }
            if (RenderView.this.f23rs.readMode) {
                if (this.touchZoomCurrentLevel != RenderView.this.f23rs.readingLevel) {
                    RenderView.this.calcView(true, this.touchZoomCurrentLevel, null, 0);
                    RenderView.this.f23rs.f22rc.reset(true);
                    RenderView.this.f23rs.f22rc.drawPages(null, RenderView.this.f23rs.scroll, RenderView.this.getPageMsg(), true);
                }
            } else if (this.touchZoomCurrentLevel != RenderView.this.f23rs.zoomLevel) {
                Point pt = RenderView.this.getScreenPoint(RenderView.this.f23rs.pageNum, this.touchZoomCenterPt.x, this.touchZoomCenterPt.y);
                RenderView.this.calcView(false, this.touchZoomCurrentLevel, new XYPoint(pt.x, pt.y), 3);
                RenderView.this.invalidate();
            }
            return true;
        }

        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public boolean onScaleBegin(ScaleGestureDetector detector) {
            RenderView.this.longPressHandler.removeMessages(0);
            XYPoint centerPt = new XYPoint((int) detector.getFocusX(), (int) detector.getFocusY());
            int pageNum = RenderView.this.f23rs.f22rc.getPageFromPoint(centerPt);
            if (pageNum != RenderView.this.f23rs.pageNum) {
                RenderView.this.gotoPage(pageNum, null, false, true);
            }
            this.touchZoomCenterPt = RenderView.this.getPagePoint(RenderView.this.f23rs.pageNum, centerPt.f164x, centerPt.f165y);
            if (RenderView.this.f23rs.readMode) {
                this.touchZoomMinLevel = RenderView.this.f23rs.readingLevels[0];
                this.touchZoomMaxLevel = RenderView.this.f23rs.readingLevels[RenderView.this.f23rs.readingLevels.length - 1];
                this.touchZoomCurrentLevel = RenderView.this.f23rs.readingLevel;
            } else {
                this.touchZoomMinLevel = RenderView.this.f23rs.f22rc.calcFitPageZoomLevel();
                this.touchZoomMaxLevel = RenderView.this.f23rs.zoomLevels[RenderView.this.f23rs.zoomLevels.length - 1];
                if (RenderView.this.inFlingToPageMode()) {
                    this.touchZoomMinLevel = Math.max(this.touchZoomMinLevel, RenderView.this.f23rs.f22rc.calcFitPageZoomLevel(RenderView.this.f23rs.pageNum));
                }
                this.touchZoomCurrentLevel = RenderView.this.getZoomLevel();
            }
            return true;
        }

        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public void onScaleEnd(ScaleGestureDetector detector) {
            RenderView.this.post(new Runnable() { // from class: com.cerience.reader.app.RenderView.ScaleListener.1
                @Override // java.lang.Runnable
                public void run() {
                    RenderView.this.f23rs.f22rc.reset(true);
                    RenderView.this.invalidate();
                }
            });
        }
    }
}
