package com.cerience.reader.app;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import com.dropbox.client2.DropboxAPI;
import com.dropbox.client2.ProgressListener;
import com.dropbox.client2.RESTUtility;
import com.dropbox.client2.android.AndroidAuthSession;
import com.dropbox.client2.exception.DropboxException;
import com.dropbox.client2.exception.DropboxIOException;
import com.dropbox.client2.exception.DropboxPartialFileException;
import com.dropbox.client2.exception.DropboxSSLException;
import com.dropbox.client2.exception.DropboxServerException;
import com.dropbox.client2.exception.DropboxUnlinkedException;
import com.dropbox.client2.session.AccessTokenPair;
import com.dropbox.client2.session.AppKeyPair;
import com.dropbox.client2.session.Session;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public class Dropbox extends Account {
    private static final String APP_KEY = "88d1zlbx2no3o2d";
    private static final String APP_SECRET = "7m6g31a5lkbqrox";
    private DropboxAPI<AndroidAuthSession> api;
    private DropboxAPI.UploadRequest request;
    private AccessTokenPair tokens;

    public Dropbox(Context ctx, String path) {
        super(ctx, path);
        this.accountName = ctx.getString(C0180R.string.cer_account_dropbox);
        init(null, null);
    }

    public Dropbox(Context ctx, String[] values) {
        super(ctx, values);
        try {
            String tokenKey = new String(Base64.decode(values[6], 16));
            String tokenSecret = new String(Base64.decode(values[7], 16));
            init(tokenKey, tokenSecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.cerience.reader.app.Account
    public void delete(Context ctx, FileItem[] fileItems, OperationListener operationListener) {
        DeleteTask dft = new DeleteTask(ctx, fileItems, operationListener);
        dft.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void download(Context ctx, FileItem[] fileItems, boolean openAfterDownload, OperationListener operationListener) {
        DownloadTask downloadTask = new DownloadTask(ctx, fileItems, openAfterDownload, operationListener);
        downloadTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public boolean getAccountInfo(SyncService syncService) {
        boolean updated = false;
        try {
            DropboxAPI.Account account = this.api.accountInfo();
            if (this.userName == null || !this.userName.equalsIgnoreCase(account.displayName)) {
                this.userName = account.displayName;
                updated = true;
            }
            if (this.quotaUsed != account.quotaNormal) {
                this.quotaUsed = account.quotaNormal;
                updated = true;
            }
            if (this.quotaTotal != account.quota) {
                this.quotaTotal = account.quota;
                return true;
            }
            return updated;
        } catch (DropboxException e) {
            e.printStackTrace();
            return updated;
        }
    }

    @Override // com.cerience.reader.app.Account
    public int getType() {
        return 4;
    }

    private void init(String tokenKey, String tokenSecret) {
        AndroidAuthSession session;
        AppKeyPair appKeyPair = new AppKeyPair(APP_KEY, APP_SECRET);
        if (tokenKey != null && tokenSecret != null) {
            this.tokens = new AccessTokenPair(tokenKey, tokenSecret);
            session = new AndroidAuthSession(appKeyPair, Session.AccessType.DROPBOX, this.tokens);
        } else {
            this.tokens = null;
            session = new AndroidAuthSession(appKeyPair, Session.AccessType.DROPBOX);
        }
        this.api = new DropboxAPI<>(session);
    }

    @Override // com.cerience.reader.app.Account
    public void list(String dir, OperationListener operationListener) {
        ListTask listTask = new ListTask(dir, operationListener);
        listTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void remove(OperationListener operationListener) {
        ((AndroidAuthSession) this.api.getSession()).unlink();
        super.remove(operationListener);
    }

    @Override // com.cerience.reader.app.Account
    public void rename(Context ctx, FileItem fileItem, String newPath, OperationListener operationListener) {
        RenameTask renameTask = new RenameTask(ctx, fileItem, newPath, operationListener);
        renameTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void resumeAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        AndroidAuthSession session = (AndroidAuthSession) this.api.getSession();
        if (session.authenticationSuccessful()) {
            try {
                session.finishAuthentication();
                this.tokens = session.getAccessTokenPair();
                AuthTask authTask = new AuthTask(activity, operationListener);
                authTask.execute(new Void[0]);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override // com.cerience.reader.app.Account
    public boolean startAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        try {
            ((AndroidAuthSession) this.api.getSession()).startAuthentication(this.ctx);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override // com.cerience.reader.app.Account
    public String toString() {
        String str = super.toString();
        try {
            return String.valueOf(String.valueOf(str) + "|" + Base64.encodeBytes(this.tokens.key.getBytes(), 16)) + "|" + Base64.encodeBytes(this.tokens.secret.getBytes(), 16);
        } catch (IOException e) {
            e.printStackTrace();
            return str;
        }
    }

    /* JADX WARN: Code duplicated, block: B:67:0x00a7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    @Override // com.cerience.reader.app.Account
    public boolean upload(final SyncService syncService) throws Throwable {
        BufferedInputStream is;
        DropboxAPI.Entry entry = null;
        try {
            try {
                syncService.broadcastProgress(0);
                is = new BufferedInputStream(new FileInputStream(syncService.tempFile));
                try {
                    String remotePath = getRemotePath(syncService.fileItem.getPath());
                    this.request = this.api.putFileRequest(remotePath, is, syncService.tempFile.length(), syncService.metadata.get("rev"), new ProgressListener() { // from class: com.cerience.reader.app.Dropbox.1
                        @Override // com.dropbox.client2.ProgressListener
                        public void onProgress(long bytes, long total) {
                            if (!syncService.fileItem.exists() || syncService.fileItem.getFile().length() != syncService.lastSize) {
                                Dropbox.this.request.abort();
                            } else {
                                syncService.broadcastProgress((int) ((100 * bytes) / total));
                            }
                        }
                    });
                    entry = this.request.upload();
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    syncService.broadcastProgress(100);
                } catch (DropboxUnlinkedException e2) {
                    e = e2;
                    e.printStackTrace();
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e3) {
                            e3.printStackTrace();
                        }
                    }
                    syncService.broadcastProgress(100);
                } catch (DropboxException e4) {
                    e = e4;
                    e.printStackTrace();
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e5) {
                            e5.printStackTrace();
                        }
                    }
                    syncService.broadcastProgress(100);
                } catch (FileNotFoundException e6) {
                    e = e6;
                    e.printStackTrace();
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e7) {
                            e7.printStackTrace();
                        }
                    }
                    syncService.broadcastProgress(100);
                } catch (IllegalStateException e8) {
                    e = e8;
                    e.printStackTrace();
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e9) {
                            e9.printStackTrace();
                        }
                    }
                    syncService.broadcastProgress(100);
                }
            } catch (Throwable th) {
                th = th;
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException e10) {
                        e10.printStackTrace();
                    }
                }
                syncService.broadcastProgress(100);
                throw th;
            }
        } catch (DropboxUnlinkedException e11) {
            e = e11;
            is = null;
        } catch (DropboxException e12) {
            e = e12;
            is = null;
        } catch (FileNotFoundException e13) {
            e = e13;
            is = null;
        } catch (IllegalStateException e14) {
            e = e14;
            is = null;
        } catch (Throwable th2) {
            th = th2;
            is = null;
            if (is != null) {
                is.close();
            }
            syncService.broadcastProgress(100);
            throw th;
        }
        if (entry == null) {
            return false;
        }
        syncService.metadata.put("rev", entry.rev);
        return true;
    }

    private class AuthTask extends SerialAsyncTask<Void, Void, Void> {
        private Activity activity;
        private ProgressDialog dlg;
        private int err;
        private OperationListener operationListener;

        public AuthTask(Activity activity, OperationListener operationListener) {
            this.activity = activity;
            this.operationListener = operationListener;
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onPreExecute() {
            this.dlg = new ProgressDialog(this.activity);
            this.dlg.setIndeterminate(true);
            this.dlg.setMessage(this.activity.getString(C0180R.string.cer_misc_please_wait));
            this.dlg.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public Void doInBackground(Void... params) {
            try {
                DropboxAPI.Account account = Dropbox.this.api.accountInfo();
                Dropbox.this.userName = account.displayName;
                Dropbox.this.quotaUsed = account.quotaNormal;
                Dropbox.this.quotaTotal = account.quota;
                return null;
            } catch (DropboxSSLException e) {
                this.err = C0180R.string.cer_err_ssl_exception;
                e.printStackTrace();
                return null;
            } catch (DropboxIOException e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
                return null;
            } catch (DropboxUnlinkedException e3) {
                this.err = C0180R.string.cer_err_authorization_required;
                return null;
            } catch (Exception e4) {
                this.err = C0180R.string.cer_err_operation_failed;
                e4.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onAuthenticationSucceeded(Dropbox.this);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    Dropbox.this.startAuthentication(this.activity, null, this.operationListener);
                } else {
                    this.operationListener.onAuthenticationFailed(Dropbox.this, null, this.err);
                }
            }
        }
    }

    private class DeleteTask extends SerialAsyncTask<Void, Void, Void> {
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
            this.dlg.setMessage(this.ctx.getString(C0180R.string.cer_misc_please_wait));
            this.dlg.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public Void doInBackground(Void... params) {
            for (int i = 0; i < this.fileItems.length && this.err == 0; i++) {
                try {
                    FileItem fileItem = this.fileItems[i];
                    String remotePath = Dropbox.this.getRemotePath(fileItem.getPath());
                    Dropbox.this.api.delete(remotePath);
                    File file = fileItem.getFile();
                    if (file.exists()) {
                        if (file.isDirectory()) {
                            Device.deleteDirectory(file);
                        } else {
                            file.delete();
                            File metaFile = Cache.getMetadataFile(file);
                            if (metaFile.exists()) {
                                metaFile.delete();
                            }
                        }
                    }
                } catch (DropboxIOException e) {
                    this.err = C0180R.string.cer_err_connection_failed;
                    e.printStackTrace();
                    return null;
                } catch (DropboxUnlinkedException e2) {
                    this.err = C0180R.string.cer_err_authorization_required;
                    return null;
                } catch (DropboxException e3) {
                    this.err = C0180R.string.cer_err_operation_failed;
                    e3.printStackTrace();
                    return null;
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
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(Dropbox.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }

    private class DownloadTask extends SerialAsyncTask<Void, Void, Void> {
        private long bytesDownloaded;
        private long bytesLast;
        private long bytesTotal;
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private int fileIndex;
        private FileItem[] fileItems;
        private FileOutputStream fos;
        private boolean openAfterDownload;
        private OperationListener operationListener;

        public DownloadTask(Context ctx, FileItem[] fileItems, boolean openAfterDownload, OperationListener operationListener) {
            this.ctx = ctx;
            this.fileItems = fileItems;
            this.openAfterDownload = openAfterDownload;
            this.operationListener = operationListener;
            for (FileItem fileItem : fileItems) {
                this.bytesTotal += fileItem.getSize();
            }
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onPreExecute() {
            this.dlg = new ProgressDialog(this.ctx);
            if (Build.VERSION.SDK_INT >= 11) {
                this.dlg.setProgressNumberFormat(null);
            }
            this.dlg.setProgressStyle(1);
            this.dlg.setCancelable(true);
            this.dlg.setCanceledOnTouchOutside(false);
            this.dlg.setIndeterminate(true);
            this.dlg.setProgress(0);
            this.dlg.setMax(100);
            this.dlg.setButton(-2, this.ctx.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Dropbox.DownloadTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    DownloadTask.this.cancel(false);
                }
            });
            onProgressUpdate(new Void[0]);
            this.dlg.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public Void doInBackground(Void... params) {
            boolean needToDownload;
            if (this.openAfterDownload) {
                Cache.prune(this.ctx, this.bytesTotal);
            }
            for (int i = 0; i < this.fileItems.length && this.err == 0 && !isCancelled(); i++) {
                this.fileIndex = i;
                final FileItem fileItem = this.fileItems[i];
                File cacheFile = fileItem.getFile();
                File tempFile = Cache.getTempFile(cacheFile);
                try {
                    try {
                        try {
                            try {
                                Hashtable<String, String> metadata = Cache.getMetadata(cacheFile);
                                metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                                String remotePath = Dropbox.this.getRemotePath(fileItem.getPath());
                                if (!cacheFile.exists()) {
                                    if (Dropbox.this.api.metadata(remotePath, 1, null, false, null).isDeleted) {
                                        if (this.openAfterDownload) {
                                            this.err = C0180R.string.cer_err_open_unavailable;
                                        } else {
                                            this.err = C0180R.string.cer_err_download_unavailable;
                                        }
                                        if (tempFile.exists()) {
                                            tempFile.delete();
                                        }
                                        return null;
                                    }
                                    needToDownload = true;
                                } else if (Cache.isModified(cacheFile)) {
                                    needToDownload = false;
                                } else {
                                    try {
                                        DropboxAPI.Entry entry = Dropbox.this.api.metadata(remotePath, 1, null, false, null);
                                        if (entry.isDeleted) {
                                            if (this.openAfterDownload) {
                                                this.err = C0180R.string.cer_err_open_unavailable;
                                            } else {
                                                this.err = C0180R.string.cer_err_download_unavailable;
                                            }
                                            if (tempFile.exists()) {
                                                tempFile.delete();
                                            }
                                            return null;
                                        }
                                        String localRev = metadata.get("rev");
                                        needToDownload = !entry.rev.equalsIgnoreCase(localRev);
                                    } catch (DropboxIOException e) {
                                        needToDownload = false;
                                    }
                                }
                                if (needToDownload) {
                                    File cacheDir = fileItem.getParentFile();
                                    if (!cacheDir.exists()) {
                                        cacheDir.mkdirs();
                                    }
                                    this.bytesLast = 0L;
                                    this.fos = new FileOutputStream(tempFile);
                                    DropboxAPI.DropboxFileInfo info = Dropbox.this.api.getFile(remotePath, null, this.fos, new ProgressListener() { // from class: com.cerience.reader.app.Dropbox.DownloadTask.2
                                        @Override // com.dropbox.client2.ProgressListener
                                        public void onProgress(long bytes, long total) {
                                            if (DownloadTask.this.bytesLast == 0) {
                                                DownloadTask.this.bytesTotal += total - fileItem.getSize();
                                            }
                                            DownloadTask.this.bytesDownloaded += bytes - DownloadTask.this.bytesLast;
                                            DownloadTask.this.bytesLast = bytes;
                                            DownloadTask.this.publishProgress(new Void[0]);
                                        }
                                    });
                                    if (!isCancelled()) {
                                        tempFile.renameTo(cacheFile);
                                        metadata.put("rev", info.getMetadata().rev);
                                        metadata.put("lastSize", Long.toString(cacheFile.length()));
                                    }
                                } else {
                                    this.bytesDownloaded += fileItem.getSize();
                                    publishProgress(new Void[0]);
                                }
                                if (!isCancelled()) {
                                    Cache.storeMetadata(cacheFile, metadata);
                                }
                                if (tempFile.exists()) {
                                    tempFile.delete();
                                }
                            } catch (DropboxIOException e2) {
                                this.err = C0180R.string.cer_err_connection_failed;
                                e2.printStackTrace();
                                if (tempFile.exists()) {
                                    tempFile.delete();
                                }
                            }
                        } catch (DropboxPartialFileException e3) {
                            if (!isCancelled()) {
                                this.err = C0180R.string.cer_err_operation_failed;
                                e3.printStackTrace();
                            }
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                        } catch (DropboxUnlinkedException e4) {
                            this.err = C0180R.string.cer_err_authorization_required;
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                        }
                    } catch (DropboxException e5) {
                        this.err = C0180R.string.cer_err_operation_failed;
                        e5.printStackTrace();
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    } catch (FileNotFoundException e6) {
                        this.err = C0180R.string.cer_err_operation_failed;
                        e6.printStackTrace();
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    }
                } catch (Throwable th) {
                    if (tempFile.exists()) {
                        tempFile.delete();
                    }
                    throw th;
                }
            }
            return null;
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onCancelled() {
            this.dlg.dismiss();
            new Thread(new Runnable() { // from class: com.cerience.reader.app.Dropbox.DownloadTask.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (DownloadTask.this.fos != null) {
                            DownloadTask.this.fos.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    } finally {
                        DownloadTask.this.fos = null;
                    }
                }
            }).start();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onFilesDownloaded(this.fileItems, this.openAfterDownload);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(Dropbox.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(this.openAfterDownload ? this.fileItems[0] : null, this.err);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onProgressUpdate(Void... values) {
            String msg;
            this.fileItems[this.fileIndex].getName(this.ctx);
            if (this.fileItems.length > 1) {
                String msg2 = Utils.replace(this.ctx, C0180R.string.cer_misc_downloading_multiple, "%1", this.fileItems[this.fileIndex].getName(this.ctx));
                msg = Utils.replace(Utils.replace(msg2, "%2", Integer.toString(this.fileIndex + 1)), "%3", Integer.toString(this.fileItems.length));
            } else {
                msg = Utils.replace(this.ctx, C0180R.string.cer_misc_downloading_one, "%1", this.fileItems[this.fileIndex].getName(this.ctx));
            }
            if (this.bytesDownloaded > 0 && this.dlg.isIndeterminate()) {
                this.dlg.setIndeterminate(false);
            }
            this.dlg.setMessage(msg);
            if (this.bytesTotal > 0) {
                this.dlg.setProgress((int) ((this.bytesDownloaded * 100) / this.bytesTotal));
            }
        }
    }

    private class ListTask extends SerialAsyncTask<Void, FileItem[], FileItem[]> {
        private String dir;
        private int err;
        private OperationListener operationListener;

        public ListTask(String dir, OperationListener operationListener) {
            this.dir = dir;
            this.operationListener = operationListener;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public FileItem[] doInBackground(Void... params) {
            File dirFile = new File(this.dir);
            FileItem[] fileItems = Cache.getFileList(Dropbox.this.ctx, dirFile);
            publishProgress(fileItems);
            try {
                String remotePath = Dropbox.this.getRemotePath(this.dir);
                String hash = Cache.getFileListHash(dirFile);
                DropboxAPI.Entry entry = Dropbox.this.api.metadata(remotePath, 0, hash, true, null);
                ArrayList<DropboxAPI.Entry> list = new ArrayList<>();
                for (DropboxAPI.Entry ent : entry.contents) {
                    if (!ent.isDeleted && (ent.isDir || ent.fileName().toLowerCase().endsWith(FileFilterer.EXT_PDF))) {
                        list.add(ent);
                    }
                }
                DropboxAPI.Entry[] files = (DropboxAPI.Entry[]) list.toArray(new DropboxAPI.Entry[list.size()]);
                Arrays.sort(files, new Comparator<DropboxAPI.Entry>() { // from class: com.cerience.reader.app.Dropbox.ListTask.1
                    @Override // java.util.Comparator
                    public int compare(DropboxAPI.Entry e1, DropboxAPI.Entry e2) {
                        boolean isDir1 = e1.isDir;
                        boolean isDir2 = e2.isDir;
                        if (isDir1 && !isDir2) {
                            return -1;
                        }
                        if (!isDir1 && isDir2) {
                            return 1;
                        }
                        if (e1.fileName().toLowerCase().endsWith(FileFilterer.EXT_PDF) && e2.fileName().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                            int extLength = FileFilterer.EXT_PDF.length();
                            return e1.fileName().substring(0, e1.fileName().length() - extLength).compareToIgnoreCase(e2.fileName().substring(0, e2.fileName().length() - extLength));
                        }
                        return e1.fileName().compareToIgnoreCase(e2.fileName());
                    }
                });
                fileItems = new FileItem[files.length + 1];
                fileItems[0] = new FileItem(Dropbox.this.ctx.getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
                for (int index = 0; index < files.length; index++) {
                    DropboxAPI.Entry ent2 = files[index];
                    fileItems[index + 1] = new FileItem(Dropbox.this.getCachePath(ent2.path), RESTUtility.parseDate(ent2.modified).getTime(), ent2.isDir ? -1L : ent2.bytes, ent2.isDir ? 1 : 2);
                }
                Cache.prune(Dropbox.this.ctx, dirFile, fileItems);
                Cache.storeFileList(Dropbox.this.ctx, dirFile, entry.hash, null, fileItems);
            } catch (DropboxServerException e) {
                if (e.error != 304) {
                    this.err = C0180R.string.cer_err_connection_status;
                    e.printStackTrace();
                }
            } catch (DropboxUnlinkedException e2) {
                this.err = C0180R.string.cer_err_authorization_required;
            } catch (DropboxException e3) {
                this.err = C0180R.string.cer_err_connection_status;
                e3.printStackTrace();
            }
            return fileItems;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(FileItem[] fileItems) {
            if (this.operationListener != null) {
                this.operationListener.onFilesListed(this.dir, fileItems, true);
                if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(Dropbox.this, null, this.err);
                } else if (this.err != 0) {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onProgressUpdate(FileItem[]... values) {
            FileItem[] fileItems = values[0];
            this.operationListener.onFilesListed(this.dir, fileItems, false);
        }
    }

    private class RenameTask extends SerialAsyncTask<Void, Void, Void> {
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private FileItem fileItem;
        private String newPath;
        private OperationListener operationListener;

        public RenameTask(Context ctx, FileItem fileItem, String newPath, OperationListener operationListener) {
            this.ctx = ctx;
            this.fileItem = fileItem;
            this.newPath = newPath;
            this.operationListener = operationListener;
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onPreExecute() {
            this.dlg = new ProgressDialog(this.ctx);
            this.dlg.setCancelable(false);
            this.dlg.setCanceledOnTouchOutside(false);
            this.dlg.setIndeterminate(true);
            this.dlg.setMessage(this.ctx.getString(C0180R.string.cer_misc_please_wait));
            this.dlg.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public Void doInBackground(Void... params) {
            try {
                DropboxAPI.Entry entry = Dropbox.this.api.move(Dropbox.this.getRemotePath(this.fileItem.getPath()), Dropbox.this.getRemotePath(this.newPath));
                if (entry != null) {
                    File srcFile = this.fileItem.getFile();
                    if (srcFile.exists()) {
                        File dstFile = new File(this.newPath);
                        srcFile.renameTo(dstFile);
                        if (dstFile.isFile()) {
                            Hashtable<String, String> metadata = Cache.getMetadata(srcFile);
                            File srcMetaFile = Cache.getMetadataFile(srcFile);
                            srcMetaFile.delete();
                            metadata.put("rev", entry.rev);
                            metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                            Cache.storeMetadata(dstFile, metadata);
                            return null;
                        }
                        return null;
                    }
                    return null;
                }
                return null;
            } catch (DropboxIOException e) {
                this.err = C0180R.string.cer_err_connection_failed;
                e.printStackTrace();
                return null;
            } catch (DropboxUnlinkedException e2) {
                this.err = C0180R.string.cer_err_authorization_required;
                return null;
            } catch (DropboxException e3) {
                this.err = C0180R.string.cer_err_rename_failed;
                e3.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onFileRenamed(this.fileItem, this.newPath);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(Dropbox.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }
}
