package com.cerience.reader.app;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import com.box.boxjavalibv2.dao.BoxItem;
import com.box.boxjavalibv2.dao.BoxTypedObject;
import com.microsoft.live.ErrorMessages;
import com.microsoft.live.LiveAuthClient;
import com.microsoft.live.LiveAuthException;
import com.microsoft.live.LiveAuthListener;
import com.microsoft.live.LiveConnectClient;
import com.microsoft.live.LiveConnectSession;
import com.microsoft.live.LiveDownloadOperation;
import com.microsoft.live.LiveStatus;
import com.microsoft.live.OverwriteOption;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Hashtable;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MicrosoftSkyDrive extends Account {
    private static final String CLIENT_ID = "000000004C0E2E94";
    private static final Iterable<String> scopes = Arrays.asList("wl.emails", "wl.offline_access", "wl.skydrive_update");
    private LiveAuthClient auth;
    private LiveConnectClient connect;

    public MicrosoftSkyDrive(Context ctx, String path) {
        super(ctx, path);
        this.accountName = ctx.getString(C0180R.string.cer_account_microsoft_skydrive);
        init(ctx);
    }

    public MicrosoftSkyDrive(Context ctx, String[] values) {
        super(ctx, values);
        init(ctx);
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
            LiveConnectClient client = getClient();
            JSONObject result = client.get("me").getResult();
            if (result.has("error")) {
                return false;
            }
            JSONObject emails = result.optJSONObject("emails");
            String account = emails.optString("account");
            if (this.userName == null || !this.userName.equalsIgnoreCase(account)) {
                this.userName = account;
                updated = true;
            }
            JSONObject result2 = client.get("me/skydrive/quota").getResult();
            if (!result2.has("error")) {
                long value = result2.optLong("quota", 0L);
                if (this.quotaTotal != value) {
                    this.quotaTotal = value;
                    updated = true;
                }
                long value2 = this.quotaTotal - result2.optLong("available", 0L);
                if (this.quotaUsed != value2) {
                    this.quotaUsed = value2;
                    return true;
                }
                return updated;
            }
            return updated;
        } catch (AuthException e) {
            e.printStackTrace();
            return updated;
        } catch (Exception e2) {
            e2.printStackTrace();
            return updated;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized LiveConnectClient getClient() throws AuthException, IOException {
        if (this.connect == null) {
            try {
                LiveConnectSession session = this.auth.initialize(scopes);
                this.connect = new LiveConnectClient(session);
            } catch (LiveAuthException e) {
                if (e.getCause() != null && (e.getCause() instanceof IOException)) {
                    throw ((IOException) e.getCause());
                }
                throw new AuthException(this, null);
            }
        }
        return this.connect;
    }

    @Override // com.cerience.reader.app.Account
    public int getType() {
        return 7;
    }

    private void init(Context ctx) {
        this.auth = new LiveAuthClient(ctx.getApplicationContext(), CLIENT_ID);
    }

    @Override // com.cerience.reader.app.Account
    public void list(String dir, OperationListener operationListener) {
        ListTask listTask = new ListTask(dir, operationListener);
        listTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void remove(OperationListener operationListener) {
        super.remove(operationListener);
        this.auth.logout(null);
    }

    @Override // com.cerience.reader.app.Account
    public void rename(Context ctx, FileItem fileItem, String newPath, OperationListener operationListener) {
        RenameTask renameTask = new RenameTask(ctx, fileItem, newPath, operationListener);
        renameTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void resumeAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
    }

    @Override // com.cerience.reader.app.Account
    public boolean startAuthentication(Activity activity, Intent intent, final OperationListener operationListener) {
        this.auth.logout(null);
        this.auth.login(activity, scopes, new LiveAuthListener() { // from class: com.cerience.reader.app.MicrosoftSkyDrive.1
            @Override // com.microsoft.live.LiveAuthListener
            public void onAuthComplete(LiveStatus status, LiveConnectSession session, Object userState) {
                if (status != LiveStatus.CONNECTED) {
                    MicrosoftSkyDrive.this.auth.logout(null);
                    operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, null, C0180R.string.cer_err_connection_failed);
                } else {
                    MicrosoftSkyDrive.this.connect = new LiveConnectClient(session);
                    operationListener.onAuthenticationSucceeded(MicrosoftSkyDrive.this);
                }
            }

            @Override // com.microsoft.live.LiveAuthListener
            public void onAuthError(LiveAuthException exception, Object userState) {
                MicrosoftSkyDrive.this.auth.logout(null);
                if (exception.getError() == null || !exception.getError().equals("access_denied")) {
                    if (exception.getMessage() == null || !exception.getMessage().equals(ErrorMessages.SIGNIN_CANCEL)) {
                        operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, null, C0180R.string.cer_err_connection_failed);
                    }
                }
            }
        });
        return true;
    }

    @Override // com.cerience.reader.app.Account
    public boolean upload(SyncService syncService) {
        boolean success = false;
        try {
            syncService.broadcastProgress(-1);
            LiveConnectClient client = getClient();
            File cacheDir = syncService.fileItem.getParentFile();
            String localParentId = Cache.getFileListId(cacheDir);
            client.upload(localParentId, syncService.fileItem.getName(syncService), syncService.tempFile, OverwriteOption.Overwrite);
            success = true;
        } catch (AuthException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        } finally {
            syncService.broadcastProgress(100);
        }
        return success;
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
            try {
                LiveConnectClient client = MicrosoftSkyDrive.this.getClient();
                for (int i = 0; i < this.fileItems.length && this.err == 0; i++) {
                    FileItem fileItem = this.fileItems[i];
                    client.delete(fileItem.getId());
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
                }
                return null;
            } catch (AuthException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                return null;
            } catch (Exception e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onFilesDeleted(this.fileItems);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }

    private class DownloadTask extends SerialAsyncTask<Void, Void, Void> {
        private BufferedOutputStream bos;
        private long bytesDownloaded;
        private long bytesTotal;
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private int fileIndex;
        private FileItem[] fileItems;
        private FileOutputStream fos;

        /* JADX INFO: renamed from: is */
        private InputStream f14is;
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
            this.dlg.setButton(-2, this.ctx.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.MicrosoftSkyDrive.DownloadTask.1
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
                FileItem fileItem = this.fileItems[i];
                File cacheDir = fileItem.getParentFile();
                File cacheFile = fileItem.getFile();
                File tempFile = Cache.getTempFile(cacheFile);
                try {
                    try {
                        try {
                            Hashtable<String, String> metadata = Cache.getMetadata(cacheFile);
                            metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                            if (!cacheFile.exists()) {
                                JSONObject result = MicrosoftSkyDrive.this.getClient().get(fileItem.getId()).getResult();
                                if (result.has("error")) {
                                    throw new Exception();
                                }
                                String name = result.optString("name");
                                String localParentId = Cache.getFileListId(cacheDir);
                                String remoteParentId = result.optString("parent_id");
                                if (!name.equalsIgnoreCase(fileItem.getName(this.ctx)) || !localParentId.equalsIgnoreCase(remoteParentId)) {
                                    if (this.openAfterDownload) {
                                        this.err = C0180R.string.cer_err_open_unavailable;
                                    } else {
                                        this.err = C0180R.string.cer_err_download_unavailable;
                                    }
                                    if (this.f14is != null) {
                                        try {
                                            try {
                                                this.f14is.close();
                                                this.f14is = null;
                                            } catch (IOException e) {
                                                e.printStackTrace();
                                                this.f14is = null;
                                            }
                                        } catch (Throwable th) {
                                            this.f14is = null;
                                            throw th;
                                        }
                                    }
                                    try {
                                        if (this.bos != null) {
                                            this.bos.close();
                                        }
                                    } catch (IOException e2) {
                                        e2.printStackTrace();
                                    } finally {
                                        this.bos = null;
                                    }
                                    if (this.fos != null) {
                                        try {
                                            try {
                                                this.fos.close();
                                                this.fos = null;
                                            } catch (IOException e3) {
                                                e3.printStackTrace();
                                                this.fos = null;
                                            }
                                        } catch (Throwable th2) {
                                            this.fos = null;
                                            throw th2;
                                        }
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
                                    JSONObject result2 = MicrosoftSkyDrive.this.getClient().get(fileItem.getId()).getResult();
                                    if (result2.has("error")) {
                                        throw new Exception();
                                    }
                                    String name2 = result2.optString("name");
                                    String localParentId2 = Cache.getFileListId(cacheDir);
                                    String remoteParentId2 = result2.optString("parent_id");
                                    if (!name2.equalsIgnoreCase(fileItem.getName(this.ctx)) || !localParentId2.equalsIgnoreCase(remoteParentId2)) {
                                        if (this.openAfterDownload) {
                                            this.err = C0180R.string.cer_err_open_unavailable;
                                        } else {
                                            this.err = C0180R.string.cer_err_download_unavailable;
                                        }
                                        try {
                                            if (this.f14is != null) {
                                                this.f14is.close();
                                            }
                                        } catch (IOException e4) {
                                            e4.printStackTrace();
                                        } finally {
                                            this.f14is = null;
                                        }
                                        if (this.bos != null) {
                                            try {
                                                try {
                                                    this.bos.close();
                                                    this.bos = null;
                                                } catch (IOException e5) {
                                                    e5.printStackTrace();
                                                    this.bos = null;
                                                }
                                            } catch (Throwable th3) {
                                                this.bos = null;
                                                throw th3;
                                            }
                                        }
                                        if (this.fos != null) {
                                            try {
                                                try {
                                                    this.fos.close();
                                                    this.fos = null;
                                                } catch (IOException e6) {
                                                    e6.printStackTrace();
                                                    this.fos = null;
                                                }
                                            } catch (Throwable th4) {
                                                this.fos = null;
                                                throw th4;
                                            }
                                        }
                                        if (tempFile.exists()) {
                                            tempFile.delete();
                                        }
                                        return null;
                                    }
                                    String localSize = metadata.get("lastSize");
                                    String remoteSize = result2.optString(BoxItem.FIELD_SIZE);
                                    needToDownload = !localSize.equalsIgnoreCase(remoteSize);
                                } catch (Exception e7) {
                                    needToDownload = false;
                                }
                            }
                            if (needToDownload) {
                                if (!cacheDir.exists()) {
                                    cacheDir.mkdirs();
                                }
                                LiveDownloadOperation op = MicrosoftSkyDrive.this.getClient().download(String.valueOf(fileItem.getId()) + "/content");
                                this.f14is = op.getStream();
                                this.fos = new FileOutputStream(tempFile);
                                this.bos = new BufferedOutputStream(this.fos);
                                byte[] buffer = new byte[16384];
                                while (true) {
                                    int len = this.f14is.read(buffer);
                                    if (len < 0) {
                                        break;
                                    }
                                    this.bos.write(buffer, 0, len);
                                    if (isCancelled()) {
                                        break;
                                    }
                                    this.bytesDownloaded += (long) len;
                                    publishProgress(new Void[0]);
                                }
                                this.bos.flush();
                                this.fos.getFD().sync();
                                this.bos.close();
                                this.bos = null;
                                this.fos.close();
                                this.fos = null;
                                if (!isCancelled()) {
                                    tempFile.renameTo(cacheFile);
                                    metadata.put("lastSize", Long.toString(cacheFile.length()));
                                }
                            } else {
                                this.bytesDownloaded += fileItem.getSize();
                                publishProgress(new Void[0]);
                            }
                            if (!isCancelled()) {
                                Cache.storeMetadata(cacheFile, metadata);
                            }
                            if (this.f14is != null) {
                                try {
                                    try {
                                        this.f14is.close();
                                        this.f14is = null;
                                    } catch (IOException e8) {
                                        e8.printStackTrace();
                                        this.f14is = null;
                                    }
                                } catch (Throwable th5) {
                                    this.f14is = null;
                                    throw th5;
                                }
                            }
                            if (this.bos != null) {
                                try {
                                    try {
                                        this.bos.close();
                                        this.bos = null;
                                    } catch (IOException e9) {
                                        e9.printStackTrace();
                                        this.bos = null;
                                    }
                                } catch (Throwable th6) {
                                    this.bos = null;
                                    throw th6;
                                }
                            }
                            if (this.fos != null) {
                                try {
                                    try {
                                        this.fos.close();
                                        this.fos = null;
                                    } catch (Throwable th7) {
                                        this.fos = null;
                                        throw th7;
                                    }
                                } catch (IOException e10) {
                                    e10.printStackTrace();
                                    this.fos = null;
                                }
                            }
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                        } catch (Exception e11) {
                            this.err = C0180R.string.cer_err_connection_failed;
                            e11.printStackTrace();
                            if (this.f14is != null) {
                                try {
                                    try {
                                        this.f14is.close();
                                        this.f14is = null;
                                    } catch (Throwable th8) {
                                        this.f14is = null;
                                        throw th8;
                                    }
                                } catch (IOException e12) {
                                    e12.printStackTrace();
                                    this.f14is = null;
                                }
                            }
                            if (this.bos != null) {
                                try {
                                    try {
                                        this.bos.close();
                                        this.bos = null;
                                    } catch (IOException e13) {
                                        e13.printStackTrace();
                                        this.bos = null;
                                    }
                                } catch (Throwable th9) {
                                    this.bos = null;
                                    throw th9;
                                }
                            }
                            if (this.fos != null) {
                                try {
                                    try {
                                        this.fos.close();
                                        this.fos = null;
                                    } catch (Throwable th10) {
                                        this.fos = null;
                                        throw th10;
                                    }
                                } catch (IOException e14) {
                                    e14.printStackTrace();
                                    this.fos = null;
                                }
                            }
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                        }
                    } catch (AuthException e15) {
                        this.err = C0180R.string.cer_err_authorization_required;
                        if (this.f14is != null) {
                            try {
                                try {
                                    this.f14is.close();
                                    this.f14is = null;
                                } catch (Throwable th11) {
                                    this.f14is = null;
                                    throw th11;
                                }
                            } catch (IOException e16) {
                                e16.printStackTrace();
                                this.f14is = null;
                            }
                        }
                        if (this.bos != null) {
                            try {
                                try {
                                    this.bos.close();
                                    this.bos = null;
                                } catch (IOException e17) {
                                    e17.printStackTrace();
                                    this.bos = null;
                                }
                            } catch (Throwable th12) {
                                this.bos = null;
                                throw th12;
                            }
                        }
                        if (this.fos != null) {
                            try {
                                try {
                                    this.fos.close();
                                    this.fos = null;
                                } catch (IOException e18) {
                                    e18.printStackTrace();
                                    this.fos = null;
                                }
                            } catch (Throwable th13) {
                                this.fos = null;
                                throw th13;
                            }
                        }
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    }
                } catch (Throwable th14) {
                    if (this.f14is != null) {
                        try {
                            try {
                                this.f14is.close();
                                this.f14is = null;
                            } catch (IOException e19) {
                                e19.printStackTrace();
                                this.f14is = null;
                            }
                        } catch (Throwable th15) {
                            this.f14is = null;
                            throw th15;
                        }
                    }
                    if (this.bos != null) {
                        try {
                            try {
                                this.bos.close();
                                this.bos = null;
                            } catch (IOException e20) {
                                e20.printStackTrace();
                                this.bos = null;
                            }
                        } catch (Throwable th16) {
                            this.bos = null;
                            throw th16;
                        }
                    }
                    try {
                        if (this.fos != null) {
                            this.fos.close();
                        }
                    } catch (IOException e21) {
                        e21.printStackTrace();
                    } finally {
                        this.fos = null;
                    }
                    if (!tempFile.exists()) {
                        throw th14;
                    }
                    tempFile.delete();
                    throw th14;
                }
            }
            return null;
        }

        @Override // com.cerience.reader.app.SerialAsyncTask
        protected void onCancelled() {
            this.dlg.dismiss();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onFilesDownloaded(this.fileItems, this.openAfterDownload);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, null, this.err);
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
        private Intent intent;
        private OperationListener operationListener;

        public ListTask(String dir, OperationListener operationListener) {
            this.dir = dir;
            this.operationListener = operationListener;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public FileItem[] doInBackground(Void... params) {
            String id;
            File dirFile = new File(this.dir);
            FileItem[] fileItems = Cache.getFileList(MicrosoftSkyDrive.this.ctx, dirFile);
            publishProgress(fileItems);
            try {
                String remotePath = MicrosoftSkyDrive.this.getRemotePath(this.dir);
                LiveConnectClient client = MicrosoftSkyDrive.this.getClient();
                if (remotePath.equalsIgnoreCase(Account.DIR_ROOT)) {
                    JSONObject result = client.get("me/skydrive").getResult();
                    if (result.has("error")) {
                        this.err = C0180R.string.cer_err_connection_status;
                        return fileItems;
                    }
                    id = result.optString("id");
                } else {
                    id = Cache.getParentFileId(MicrosoftSkyDrive.this.ctx, dirFile);
                }
                JSONObject result2 = client.get(String.valueOf(id) + "/files").getResult();
                if (result2.has("error")) {
                    this.err = C0180R.string.cer_err_connection_status;
                    return fileItems;
                }
                ArrayList<JSONObject> list = new ArrayList<>();
                JSONArray data = result2.optJSONArray("data");
                for (int index = 0; index < data.length(); index++) {
                    JSONObject obj = data.optJSONObject(index);
                    String name = obj.optString("name");
                    String type = obj.optString(BoxTypedObject.FIELD_TYPE);
                    if ((type.equals("file") && name.toLowerCase().endsWith(FileFilterer.EXT_PDF)) || type.equals("folder")) {
                        list.add(obj);
                    }
                }
                JSONObject[] files = (JSONObject[]) list.toArray(new JSONObject[list.size()]);
                Arrays.sort(files, new Comparator<JSONObject>() { // from class: com.cerience.reader.app.MicrosoftSkyDrive.ListTask.1
                    @Override // java.util.Comparator
                    public int compare(JSONObject jo1, JSONObject jo2) {
                        boolean isDir1 = jo1.optString(BoxTypedObject.FIELD_TYPE).equals("folder");
                        boolean isDir2 = jo2.optString(BoxTypedObject.FIELD_TYPE).equals("folder");
                        if (isDir1 && !isDir2) {
                            return -1;
                        }
                        if (!isDir1 && isDir2) {
                            return 1;
                        }
                        String name1 = jo1.optString("name").toLowerCase();
                        String name2 = jo2.optString("name").toLowerCase();
                        if (name1.endsWith(FileFilterer.EXT_PDF) && name2.endsWith(FileFilterer.EXT_PDF)) {
                            int extLength = FileFilterer.EXT_PDF.length();
                            return name1.substring(0, name1.length() - extLength).compareTo(name2.substring(0, name2.length() - extLength));
                        }
                        int retVal = name1.compareTo(name2);
                        return retVal;
                    }
                });
                fileItems = new FileItem[files.length + 1];
                fileItems[0] = new FileItem(MicrosoftSkyDrive.this.ctx.getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
                for (int index2 = 0; index2 < files.length; index2++) {
                    JSONObject jo = files[index2];
                    boolean isDir = jo.optString(BoxTypedObject.FIELD_TYPE).equals("folder");
                    String path = remotePath;
                    if (!path.endsWith(File.separator)) {
                        path = String.valueOf(path) + File.separator;
                    }
                    String path2 = String.valueOf(path) + jo.optString("name");
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
                    Date date = sdf.parse(jo.optString("updated_time"));
                    fileItems[index2 + 1] = new FileItem(MicrosoftSkyDrive.this.getCachePath(path2), date.getTime(), isDir ? -1L : jo.optLong(BoxItem.FIELD_SIZE), isDir ? 1 : 2, jo.optString("id"), null);
                }
                Cache.prune(MicrosoftSkyDrive.this.ctx, dirFile, fileItems);
                Cache.storeFileList(MicrosoftSkyDrive.this.ctx, dirFile, null, id, fileItems);
                return fileItems;
            } catch (AuthException e) {
                this.err = C0180R.string.cer_err_authorization_required;
            } catch (Exception e2) {
                this.err = C0180R.string.cer_err_connection_status;
                e2.printStackTrace();
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(FileItem[] fileItems) {
            if (this.operationListener != null) {
                this.operationListener.onFilesListed(this.dir, fileItems, true);
                if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, this.intent, this.err);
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
                String newName = this.newPath.substring(this.newPath.lastIndexOf(Account.DIR_ROOT) + 1);
                JSONObject body = new JSONObject();
                body.put("name", newName);
                MicrosoftSkyDrive.this.getClient().put(this.fileItem.getId(), body);
                File srcFile = this.fileItem.getFile();
                if (srcFile.exists()) {
                    File dstFile = new File(this.newPath);
                    srcFile.renameTo(dstFile);
                    if (dstFile.isFile()) {
                        Hashtable<String, String> metadata = Cache.getMetadata(srcFile);
                        File srcMetaFile = Cache.getMetadataFile(srcFile);
                        srcMetaFile.delete();
                        metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                        Cache.storeMetadata(dstFile, metadata);
                        return null;
                    }
                    return null;
                }
                return null;
            } catch (AuthException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                return null;
            } catch (Exception e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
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
                    this.operationListener.onAuthenticationFailed(MicrosoftSkyDrive.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }

    private class AuthException extends Exception {
        private AuthException() {
        }

        /* synthetic */ AuthException(MicrosoftSkyDrive microsoftSkyDrive, AuthException authException) {
            this();
        }
    }
}
