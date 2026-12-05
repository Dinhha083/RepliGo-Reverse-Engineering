package com.cerience.reader.app;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Comparator;

/* JADX INFO: loaded from: classes.dex */
public class Device {
    public static final String CACHE_DIR_CLOUD = "cloud";
    public static final String CACHE_DIR_TEMP = "temp";
    private static final long CACHE_TIMEOUT_TEMP = 259200000;
    private static String cacheRoot;
    private static String storageRoot;

    public static boolean copy(File src, File dst) {
        boolean z = false;
        try {
            InputStream in = new FileInputStream(src);
            OutputStream out = new FileOutputStream(dst);
            byte[] buf = new byte[4096];
            while (true) {
                int len = in.read(buf);
                if (len > 0) {
                    out.write(buf, 0, len);
                } else {
                    in.close();
                    out.close();
                    z = true;
                    return true;
                }
            }
        } catch (Exception e) {
            if (dst.exists()) {
                try {
                    dst.delete();
                    return z;
                } catch (SecurityException e2) {
                    return z;
                }
            }
            return z;
        }
    }

    public static void append(Context ctx, File file1, File file2, boolean displayErrors) {
        try {
            OutputStream out = new FileOutputStream(file1, true);
            InputStream in = new FileInputStream(file2);
            byte[] buf = new byte[1024];
            while (true) {
                int len = in.read(buf);
                if (len > 0) {
                    out.write(buf, 0, len);
                } else {
                    in.close();
                    out.close();
                    return;
                }
            }
        } catch (Exception e) {
            if (displayErrors) {
                Utils.showAlertDlg(ctx, C0180R.string.cer_err_operation_failed, false);
            }
        }
    }

    public static void delete(Context ctx, FileItem[] fileItems, OperationListener operationListener) {
        DeleteTask dft = new DeleteTask(ctx, fileItems, operationListener);
        dft.execute(new Void[0]);
    }

    public static boolean deleteDirectory(File dir) {
        File[] list;
        if (dir.exists() && (list = dir.listFiles()) != null) {
            for (int i = 0; i < list.length; i++) {
                if (list[i].isDirectory()) {
                    deleteDirectory(list[i]);
                } else {
                    list[i].delete();
                }
            }
        }
        return dir.delete();
    }

    public static String getCachePath(Context ctx, String subDir) {
        File externalStorageDir;
        if (cacheRoot == null) {
            if (Build.VERSION.SDK_INT >= 8) {
                File externalCacheDir = ctx.getExternalCacheDir();
                if (externalCacheDir != null) {
                    cacheRoot = externalCacheDir.getAbsolutePath();
                }
            } else {
                String state = Environment.getExternalStorageState();
                if ("mounted".equals(state) && (externalStorageDir = Environment.getExternalStorageDirectory()) != null) {
                    cacheRoot = externalStorageDir.getAbsolutePath();
                    if (!cacheRoot.endsWith(File.separator)) {
                        cacheRoot = String.valueOf(cacheRoot) + File.separator;
                    }
                    cacheRoot = String.valueOf(cacheRoot) + "Android/data/" + ctx.getPackageName() + "/files";
                }
            }
            if (cacheRoot == null) {
                cacheRoot = ctx.getCacheDir().getAbsolutePath();
            }
        }
        String cachePath = new String(cacheRoot);
        if (subDir != null) {
            if (!cachePath.endsWith(File.separator)) {
                cachePath = String.valueOf(cachePath) + File.separator;
            }
            return String.valueOf(cachePath) + subDir;
        }
        return cachePath;
    }

    public static String getStorageRoot() {
        if (storageRoot == null) {
            storageRoot = Environment.getExternalStorageDirectory().getAbsolutePath();
        }
        return storageRoot;
    }

    public static File getTempFile(Context ctx, String name) {
        long curTime = System.currentTimeMillis();
        String tempPath = getCachePath(ctx, CACHE_DIR_TEMP + File.separator + Long.toString(curTime));
        File tempDir = new File(tempPath);
        tempDir.mkdirs();
        tempDir.mkdir();
        return new File(String.valueOf(tempPath) + File.separator + sanitizeFilename(name));
    }

    public static boolean isReadOnly(File file) {
        if (!file.canWrite()) {
            return true;
        }
        File temp = new File(String.valueOf(file.getPath()) + ".tmp");
        try {
            FileOutputStream fos = new FileOutputStream(temp);
            fos.close();
            temp.delete();
            return false;
        } catch (Throwable th) {
            return true;
        }
    }

    public static void list(Context ctx, String dir, String ext, OperationListener operationListener) {
        ListTask listTask = new ListTask(ctx, dir, ext, operationListener);
        listTask.execute(new Void[0]);
    }

    public static void pruneTempFiles(final Context ctx) {
        new Thread(new Runnable() { // from class: com.cerience.reader.app.Device.1
            @Override // java.lang.Runnable
            public void run() {
                File[] list;
                long curTime = System.currentTimeMillis();
                File tempDir = new File(Device.getCachePath(ctx, Device.CACHE_DIR_TEMP));
                if (tempDir.exists() && (list = tempDir.listFiles()) != null) {
                    for (File file : list) {
                        if (file.isDirectory() && curTime - file.lastModified() > Device.CACHE_TIMEOUT_TEMP) {
                            Device.deleteDirectory(file);
                        }
                    }
                }
            }
        }).start();
    }

    public static void rename(FileItem fileItem, String newPath, OperationListener operationListener) {
        boolean success = false;
        File srcFile = fileItem.getFile();
        File dstFile = new File(newPath);
        if (!dstFile.exists()) {
            success = srcFile.renameTo(dstFile);
        }
        if (operationListener != null) {
            if (success) {
                operationListener.onFileRenamed(fileItem, newPath);
            } else {
                operationListener.onOperationFailed(null, C0180R.string.cer_err_rename_failed);
            }
        }
    }

    public static String sanitizeFilename(String name) {
        return name.replaceAll("[:\\\\/*?|<>]", "_");
    }

    private static class DeleteTask extends SerialAsyncTask<Void, Void, Void> {
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private FileItem[] fileItems;
        private OperationListener operationListener;

        public DeleteTask(Context ctx, FileItem[] fileItems, OperationListener operationListener) {
            this.ctx = ctx;
            this.fileItems = fileItems;
            this.operationListener = operationListener;
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onPreExecute() {
            this.dlg = new ProgressDialog(this.ctx);
            this.dlg.setCancelable(false);
            this.dlg.setCanceledOnTouchOutside(false);
            this.dlg.setIndeterminate(true);
            this.dlg.setMessage(this.ctx.getResources().getString(C0180R.string.cer_misc_please_wait));
            this.dlg.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public Void doInBackground(Void... params) {
            for (int i = 0; i < this.fileItems.length && this.err == 0; i++) {
                File file = this.fileItems[i].getFile();
                try {
                    if (file.exists()) {
                        if (file.isFile()) {
                            if (!file.delete()) {
                                this.err = C0180R.string.cer_err_operation_failed;
                            }
                        } else if (file.isDirectory() && Device.deleteDirectory(file)) {
                            this.err = C0180R.string.cer_err_operation_failed;
                        }
                    }
                } catch (Throwable th) {
                    this.err = C0180R.string.cer_err_operation_failed;
                }
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onFilesDeleted(this.fileItems);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }

    private static class ListTask extends SerialAsyncTask<Void, Void, FileItem[]> {
        private Context ctx;
        private String dir;
        private String ext;
        private OperationListener operationListener;

        public ListTask(Context ctx, String dir, String ext, OperationListener operationListener) {
            this.ctx = ctx;
            this.dir = dir;
            this.ext = ext;
            this.operationListener = operationListener;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public FileItem[] doInBackground(Void... params) {
            FileItem[] fileItems;
            FileFilterer filterer = new FileFilterer(this.ext);
            File file = new File(this.dir);
            File[] files = file.listFiles(filterer);
            int index = 0;
            if (this.dir.equalsIgnoreCase(Device.getStorageRoot())) {
                fileItems = new FileItem[files != null ? files.length : 0];
            } else {
                fileItems = new FileItem[(files != null ? files.length : 0) + 1];
                fileItems[0] = new FileItem(this.ctx.getResources().getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
                index = 0 + 1;
            }
            if (files != null) {
                Arrays.sort(files, new Comparator<File>() { // from class: com.cerience.reader.app.Device.ListTask.1
                    @Override // java.util.Comparator
                    public int compare(File f1, File f2) {
                        boolean isDir1 = f1.isDirectory();
                        boolean isDir2 = f2.isDirectory();
                        if (isDir1 && !isDir2) {
                            return -1;
                        }
                        if (!isDir1 && isDir2) {
                            return 1;
                        }
                        if (f1.getName().toLowerCase().endsWith(FileFilterer.EXT_PDF) && f2.getName().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                            int extLength = FileFilterer.EXT_PDF.length();
                            return f1.getName().substring(0, f1.getName().length() - extLength).compareToIgnoreCase(f2.getName().substring(0, f2.getName().length() - extLength));
                        }
                        return f1.getName().compareToIgnoreCase(f2.getName());
                    }
                });
                int j = 0;
                while (j < files.length) {
                    File file2 = files[j];
                    fileItems[index] = new FileItem(file2);
                    j++;
                    index++;
                }
            }
            return fileItems;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(FileItem[] fileItems) {
            if (this.operationListener != null) {
                this.operationListener.onFilesListed(this.dir, fileItems, true);
            }
        }
    }
}
