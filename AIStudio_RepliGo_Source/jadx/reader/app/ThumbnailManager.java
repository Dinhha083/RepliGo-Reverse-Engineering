package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Environment;
import android.os.StatFs;
import android.support.v4.util.LruCache;
import android.util.DisplayMetrics;
import android.view.View;
import com.cerience.reader.pdf.CpdfRender;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.RenderComps;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYDimension;
import com.cerience.reader.render.XYRect;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ThumbnailManager {
    public static final int NUMBER_CACHED_SCREENS = 7;
    private static LruCache<String, Bitmap> lruCache;
    private CachedThread cacheThread;
    private ThumbnailCache fileCache;
    private RenderThread renderThread;

    public interface ThumbnailListener {
        void onThumbnailComplete(FileItem fileItem, int i, Bitmap bitmap);
    }

    public ThumbnailManager(Activity activity) {
        lruCache = getLruCacheInstance(activity);
        this.fileCache = new ThumbnailCache(activity);
        this.renderThread = new RenderThread(activity);
        this.cacheThread = new CachedThread(activity);
        this.renderThread.start();
        this.cacheThread.start();
    }

    public void loadThumbnail(final FileItem fileItem, final int pos, View view, final ThumbnailListener listener) {
        final Bitmap bitmap = lruCache.get(fileItem.getPath());
        if (bitmap != null) {
            if (listener != null) {
                view.post(new Runnable() { // from class: com.cerience.reader.app.ThumbnailManager.1
                    @Override // java.lang.Runnable
                    public void run() {
                        listener.onThumbnailComplete(fileItem, pos, bitmap);
                    }
                });
            }
        } else if (this.fileCache.contains(fileItem)) {
            this.cacheThread.get(fileItem, pos, listener);
        } else {
            this.renderThread.get(fileItem, pos, listener);
        }
    }

    public Bitmap getThumbnail(FileItem fileItem) {
        return lruCache.get(fileItem.getPath());
    }

    public void verifyThumbnail(FileItem fileItem) {
        if (!this.fileCache.contains(fileItem)) {
            lruCache.remove(fileItem.getPath());
        }
    }

    public void deleteThumbnail(FileItem fileItem) {
        this.fileCache.remove(fileItem);
    }

    public boolean inCache(FileItem fileItem) {
        return this.fileCache.contains(fileItem);
    }

    public int cacheAvailable() {
        return this.fileCache.availableSpace();
    }

    public void stop() {
        this.renderThread.stop();
        this.cacheThread.stop();
    }

    public void cancelAll() {
        this.renderThread.cancelAll();
        this.cacheThread.cancelAll();
    }

    public void cancel(int pos, boolean error) {
        this.renderThread.cancel(pos, error);
    }

    private synchronized LruCache<String, Bitmap> getLruCacheInstance(Activity activity) {
        if (lruCache == null) {
            int thumbSize = Utils.getThumbSize(activity);
            DisplayMetrics metrics = new DisplayMetrics();
            activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
            int cacheSize = (metrics.heightPixels / thumbSize) * 7 * (metrics.widthPixels / thumbSize);
            lruCache = new LruCache<>(cacheSize);
        }
        return lruCache;
    }

    abstract class ThumbnailThread implements Runnable {
        protected static final int STATE_IDLE = 0;
        protected static final int STATE_STOPPED = 1;
        protected Activity activity;
        protected ThumbnailRequest curRequest;
        protected LinkedList<ThumbnailRequest> requests = new LinkedList<>();
        protected int state = 0;
        protected Thread thread;

        protected abstract void process();

        ThumbnailThread(Activity activity) {
            this.activity = activity;
        }

        void start() {
            this.thread = new Thread(this);
            this.thread.setPriority(1);
            this.thread.start();
        }

        void get(FileItem fileItem, int pos, ThumbnailListener listener) {
            synchronized (this) {
                this.requests.add(ThumbnailManager.this.new ThumbnailRequest(fileItem, pos, listener));
                notify();
            }
        }

        void stop() {
            if (this.thread != null) {
                this.state = 1;
                synchronized (this) {
                    notify();
                }
                try {
                    this.thread.join();
                } catch (InterruptedException e) {
                }
                this.thread = null;
                stopProcess();
            }
        }

        void cancelAll() {
            synchronized (this) {
                boolean cancel = false;
                if (this.curRequest != null) {
                    cancel = true;
                    this.curRequest.setStatus(1);
                    cancelProcess();
                }
                if (!this.requests.isEmpty()) {
                    cancel = true;
                    this.requests.clear();
                }
                if (cancel) {
                    notify();
                }
            }
        }

        void cancel(int pos, boolean error) {
            synchronized (this) {
                boolean cancel = false;
                if (this.curRequest != null && this.curRequest.pos == pos) {
                    cancel = true;
                    this.curRequest.setStatus(2);
                } else if (!this.requests.isEmpty()) {
                    for (ThumbnailRequest req : this.requests) {
                        if (req.pos == pos) {
                            cancel = true;
                            req.setStatus(2);
                            this.requests.remove(req);
                            break;
                        }
                    }
                }
                if (cancel) {
                    cancelProcess();
                    notify();
                }
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            while (true) {
                try {
                    synchronized (this) {
                        while (this.state != 1 && this.requests.isEmpty()) {
                            try {
                                wait();
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                    }
                    if (this.state != 1 && !this.requests.isEmpty()) {
                        process();
                    }
                    if (this.state == 1) {
                        return;
                    }
                } catch (InterruptedException e) {
                    if (this.state == 1) {
                        return;
                    }
                } catch (Throwable th2) {
                    if (this.state != 1) {
                        throw th2;
                    }
                    return;
                }
            }
        }

        protected void cancelProcess() {
        }

        protected void stopProcess() {
        }
    }

    class RenderThread extends ThumbnailThread implements PDFObserver {
        private static final int USER_DPI = 300;
        private boolean loading;
        private CpdfRender pdfRender;
        private int thumbSize;
        private RenderWatcher watcher;

        RenderThread(Activity activity) {
            super(activity);
            this.thumbSize = Utils.getThumbSize(activity);
        }

        @Override // com.cerience.reader.app.ThumbnailManager.ThumbnailThread
        protected void cancelProcess() {
            if (this.pdfRender != null) {
                this.pdfRender.setLoadPageCancelled(0);
            }
        }

        @Override // com.cerience.reader.app.ThumbnailManager.ThumbnailThread
        protected void stopProcess() {
            this.pdfRender = null;
        }

        @Override // com.cerience.reader.app.ThumbnailManager.ThumbnailThread
        protected void process() throws Throwable {
            try {
                this.curRequest = this.requests.removeFirst();
            } catch (Exception e) {
            }
            if (this.curRequest != null && this.curRequest.isValid()) {
                this.watcher = ThumbnailManager.this.new RenderWatcher();
                Bitmap bitmap = ThumbnailManager.this.fileCache.get(this.curRequest.fileItem);
                try {
                    if (bitmap == null) {
                        try {
                            synchronized (this) {
                                if (this.curRequest.isValid()) {
                                    this.loading = true;
                                    this.watcher.start(this);
                                    this.pdfRender = new CpdfRender(0, 0, 0, 0, false, new ColorMode());
                                    this.pdfRender.loadFile(this.curRequest.fileItem.getFile().getPath(), (String) null, this);
                                    this.pdfRender.loadPdfPage(1, 300, 300, 300, 300, this.thumbSize, this.thumbSize, false, false);
                                    while (this.loading && this.curRequest.isValid()) {
                                        wait();
                                    }
                                    this.watcher.cancel();
                                }
                            }
                            if (this.curRequest.isValid()) {
                                XYDimension pageDims = this.pdfRender.getPageDimensions(1, 300, 300);
                                int scaleNum = Math.max(1, Math.min((this.thumbSize * 300) / pageDims.width, (this.thumbSize * 300) / pageDims.height));
                                int width = (pageDims.width * scaleNum) / 300;
                                int height = (pageDims.height * scaleNum) / 300;
                                bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                                Canvas canvas = new Canvas(bitmap);
                                Paint paint = new Paint();
                                paint.setAntiAlias(true);
                                paint.setFilterBitmap(true);
                                ColorMode colorMode = this.pdfRender.getColorMode();
                                canvas.drawColor(colorMode.backColor);
                                RenderComps renderComps = new RenderComps(canvas, paint, bitmap);
                                renderComps.setParms(scaleNum, 300, 0, 0, new XYRect(0, 0, 10000, 10000), colorMode);
                                Vector<RenderObj> objs = this.pdfRender.getObjs(1);
                                if (this.curRequest.isValid()) {
                                    if (objs != null) {
                                        for (RenderObj ro : objs) {
                                            ro.render(renderComps);
                                        }
                                    }
                                    Vector<RenderObj> annotObjs = this.pdfRender.getAnnotList().getRenderObjs(1);
                                    for (RenderObj ro2 : annotObjs) {
                                        ro2.render(renderComps);
                                    }
                                }
                            }
                            if (!this.curRequest.isValid() && bitmap != null) {
                                bitmap.recycle();
                                bitmap = null;
                            }
                            if (this.pdfRender != null) {
                                this.pdfRender.close();
                                this.pdfRender = null;
                            }
                        } catch (Throwable th) {
                            this.curRequest.setStatus(2);
                            this.watcher.cancel();
                            if (!this.curRequest.isValid() && bitmap != null) {
                                bitmap.recycle();
                                bitmap = null;
                            }
                            if (this.pdfRender != null) {
                                this.pdfRender.close();
                                this.pdfRender = null;
                            }
                        }
                    }
                    if (!this.curRequest.isCanceled()) {
                        ThumbnailManager.this.fileCache.put(this.curRequest.fileItem, bitmap);
                        if (bitmap != null) {
                            String key = this.curRequest.fileItem.getPath();
                            synchronized (ThumbnailManager.lruCache) {
                                if (ThumbnailManager.lruCache.get(key) == null) {
                                    ThumbnailManager.lruCache.put(key, bitmap);
                                }
                            }
                        }
                        if (this.curRequest.listener != null) {
                            final Bitmap bmp = bitmap;
                            final ThumbnailRequest request = this.curRequest;
                            this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.ThumbnailManager.RenderThread.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    request.listener.onThumbnailComplete(request.fileItem, request.pos, bmp);
                                }
                            });
                        }
                    }
                } catch (Throwable th2) {
                    if (!this.curRequest.isValid() && bitmap != null) {
                        bitmap.recycle();
                    }
                    if (this.pdfRender != null) {
                        this.pdfRender.close();
                        this.pdfRender = null;
                    }
                    throw th2;
                }
            }
            this.curRequest = null;
        }

        @Override // com.cerience.reader.render.PDFObserver
        public boolean pdfCancelled() {
            this.watcher.updateCurTime();
            return this.curRequest.hasError() || this.curRequest.isCanceled();
        }

        @Override // com.cerience.reader.render.PDFObserver
        public void pdfUpdate(int status, int progressOrError) {
            this.watcher.updateCurTime();
            if (status == 1 || status == 4 || status == 15 || status == 5 || status == 14) {
                synchronized (this) {
                    if (status != 15) {
                        this.curRequest.setStatus(2);
                        this.loading = false;
                        notify();
                    } else {
                        this.loading = false;
                        notify();
                    }
                    throw th;
                }
            }
        }
    }

    class CachedThread extends ThumbnailThread {
        CachedThread(Activity activity) {
            super(activity);
        }

        @Override // com.cerience.reader.app.ThumbnailManager.ThumbnailThread
        protected void process() {
            try {
                this.curRequest = this.requests.removeFirst();
            } catch (Exception e) {
            }
            if (this.curRequest != null && this.curRequest.isValid()) {
                final Bitmap bitmap = ThumbnailManager.this.fileCache.get(this.curRequest.fileItem);
                if (bitmap != null) {
                    String key = this.curRequest.fileItem.getPath();
                    synchronized (ThumbnailManager.lruCache) {
                        if (ThumbnailManager.lruCache.get(key) == null) {
                            ThumbnailManager.lruCache.put(key, bitmap);
                        }
                    }
                }
                if (this.curRequest.listener != null && !this.curRequest.isCanceled()) {
                    final ThumbnailRequest request = this.curRequest;
                    this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.ThumbnailManager.CachedThread.1
                        @Override // java.lang.Runnable
                        public void run() {
                            request.listener.onThumbnailComplete(request.fileItem, request.pos, bitmap);
                        }
                    });
                }
            }
            this.curRequest = null;
        }
    }

    private class ThumbnailRequest {
        static final int CANCELLED = 1;
        static final int ERROR = 2;
        static final int PROCESSING = 0;
        FileItem fileItem;
        ThumbnailListener listener;
        int pos;
        int status = 0;

        ThumbnailRequest(FileItem fileItem, int pos, ThumbnailListener listener) {
            this.listener = listener;
            this.fileItem = fileItem;
            this.pos = pos;
        }

        void setStatus(int status) {
            this.status |= status;
        }

        boolean isValid() {
            return this.status == 0;
        }

        boolean hasError() {
            return (this.status & 2) != 0;
        }

        boolean isCanceled() {
            return (this.status & 1) != 0;
        }
    }

    private class ThumbnailCache {
        private Bitmap bmpPDF;
        private String cachePath;
        private int cacheSize;
        private final int maxCacheSize;

        ThumbnailCache(Context context) {
            this.cachePath = getCachePath(context);
            File file = new File(this.cachePath);
            file.mkdirs();
            this.cacheSize = getCacheSize();
            this.maxCacheSize = getMaxCacheSize();
            this.bmpPDF = BitmapFactory.decodeResource(context.getResources(), C0180R.drawable.cer_ic_list_pdf);
        }

        boolean contains(FileItem fileItem) {
            File file = new File(getFileName(fileItem));
            return file.exists();
        }

        int availableSpace() {
            return this.maxCacheSize - this.cacheSize;
        }

        Bitmap get(FileItem fileItem) {
            File file = new File(getFileName(fileItem));
            if (file.exists()) {
                if (file.length() == 0) {
                    return this.bmpPDF;
                }
                try {
                    return BitmapFactory.decodeFile(file.getAbsolutePath());
                } catch (Exception e) {
                } catch (OutOfMemoryError e2) {
                }
            }
            return null;
        }

        void put(FileItem fileItem, Bitmap bitmap) throws Throwable {
            File file = new File(getFileName(fileItem));
            if (bitmap == null) {
                try {
                    file.createNewFile();
                    return;
                } catch (Exception e) {
                    return;
                }
            }
            boolean success = false;
            FileOutputStream fos = null;
            try {
                FileOutputStream fos2 = new FileOutputStream(file);
                try {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos2);
                    fos2.flush();
                    success = true;
                    try {
                        fos2.getFD().sync();
                        fos2.close();
                    } catch (Exception e2) {
                    }
                } catch (Exception e3) {
                    fos = fos2;
                    try {
                        fos.getFD().sync();
                        fos.close();
                    } catch (Exception e4) {
                    }
                } catch (Throwable th) {
                    th = th;
                    fos = fos2;
                    try {
                        fos.getFD().sync();
                        fos.close();
                    } catch (Exception e5) {
                    }
                    throw th;
                }
            } catch (Exception e6) {
            } catch (Throwable th2) {
                th = th2;
            }
            if (success) {
                this.cacheSize = (int) (((long) this.cacheSize) + file.length());
                if (this.cacheSize > this.maxCacheSize) {
                    purge();
                }
            }
        }

        void remove(FileItem fileItem) {
            if (fileItem.isDirectory()) {
                File dir = fileItem.getFile();
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        remove(new FileItem(file));
                    }
                    return;
                }
                return;
            }
            File file2 = new File(getFileName(fileItem));
            if (file2.exists()) {
                this.cacheSize = (int) (((long) this.cacheSize) - file2.length());
                file2.delete();
            }
        }

        private int getCacheSize() {
            File cacheRoot = new File(this.cachePath);
            File[] files = cacheRoot.listFiles();
            int totalSize = 0;
            for (File file : files) {
                totalSize = (int) (((long) totalSize) + file.length());
            }
            return totalSize;
        }

        private void purge() {
            int targetSize = (this.maxCacheSize * 8) / 10;
            File cacheRoot = new File(this.cachePath);
            File[] files = cacheRoot.listFiles();
            List<File> list = sortByDate(Arrays.asList(files));
            for (File file : list) {
                if (file.length() > 0) {
                    this.cacheSize = (int) (((long) this.cacheSize) - file.length());
                    file.delete();
                }
                if (this.cacheSize < targetSize) {
                    return;
                }
            }
        }

        private int getMaxCacheSize() {
            StatFs statFs = new StatFs(Environment.getRootDirectory().getAbsolutePath());
            long totalInternalStorage = ((long) statFs.getBlockCount()) * ((long) statFs.getBlockSize());
            int maxSize = (int) (totalInternalStorage / 100);
            return maxSize;
        }

        private String getCachePath(Context context) {
            StringBuffer sb = new StringBuffer();
            sb.append(context.getFilesDir().getAbsolutePath());
            sb.append("/cache");
            return sb.toString();
        }

        private String getFileName(FileItem fileItem) {
            StringBuffer sb = new StringBuffer();
            sb.append(this.cachePath);
            sb.append(File.separator);
            sb.append(Long.toHexString(fileItem.getPath().hashCode()));
            File file = fileItem.getFile();
            if (file.exists()) {
                sb.append(Long.toHexString(fileItem.getFile().lastModified()));
            }
            sb.append(".jpg");
            return sb.toString();
        }

        private List<File> sortByDate(List<File> files) {
            Collections.sort(files, new Comparator<File>() { // from class: com.cerience.reader.app.ThumbnailManager.ThumbnailCache.1
                @Override // java.util.Comparator
                public int compare(File object1, File object2) {
                    long diff = object1.lastModified() - object2.lastModified();
                    if (diff < 0) {
                        return -1;
                    }
                    return diff > 0 ? 1 : 0;
                }
            });
            return files;
        }
    }

    public class RenderWatcher extends Timer {
        private static final int MAX_TOTAL_TIME = 30000;
        private static final int PAGE_UPDATE_TIME = 15000;
        private static final int TIME_INTERVAL = 1000;
        long curTime;
        long startTime;
        RenderThread taskToWatch;
        WatcherTask watcherTask;

        RenderWatcher() {
        }

        void start(RenderThread taskToWatch) {
            this.taskToWatch = taskToWatch;
            this.startTime = System.currentTimeMillis();
            this.curTime = this.startTime;
            this.watcherTask = ThumbnailManager.this.new WatcherTask(this);
            schedule(this.watcherTask, 1000L, 1000L);
        }

        void updateCurTime() {
            this.curTime = System.currentTimeMillis();
        }

        void checkTimeout() {
            long time = System.currentTimeMillis();
            if (time - this.startTime > 30000) {
                this.taskToWatch.cancel(this.taskToWatch.curRequest.pos, true);
            } else if (time - this.curTime > 15000) {
                this.taskToWatch.cancel(this.taskToWatch.curRequest.pos, true);
            }
        }
    }

    public class WatcherTask extends TimerTask {
        RenderWatcher watcher;

        WatcherTask(RenderWatcher watcher) {
            this.watcher = watcher;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            try {
                this.watcher.checkTimeout();
            } catch (Exception e) {
            }
        }
    }
}
