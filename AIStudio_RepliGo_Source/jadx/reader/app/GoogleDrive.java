package com.cerience.reader.app;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.support.v4.app.NotificationCompat;
import com.google.android.gms.auth.UserRecoverableAuthException;
import com.google.android.gms.common.AccountPicker;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAuthIOException;
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.About;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public class GoogleDrive extends Account {
    private static final String MIME_TYPE_FOLDER = "application/vnd.google-apps.folder";
    private static final String MIME_TYPE_PDF = "application/pdf";

    public GoogleDrive(Context ctx, String path) {
        super(ctx, path);
        this.accountName = ctx.getString(C0180R.string.cer_account_google_drive);
    }

    public GoogleDrive(Context ctx, String[] values) {
        super(ctx, values);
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

    /* JADX INFO: Access modifiers changed from: private */
    public Drive getDrive(Context ctx) {
        GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(ctx, DriveScopes.DRIVE, new String[0]);
        credential.setSelectedAccountName(this.userName);
        if (ctx instanceof SyncService) {
            try {
                credential.getToken();
            } catch (UserRecoverableAuthException e) {
                NotificationManager notificationManager = (NotificationManager) ctx.getSystemService("notification");
                Intent authorizationIntent = e.getIntent();
                authorizationIntent.addFlags(268435456).addFlags(4);
                PendingIntent pendingIntent = PendingIntent.getActivity(ctx, 0, authorizationIntent, 0);
                String title = Utils.replace(ctx, C0180R.string.cer_err_sign_in_title, "%1", this.userName);
                Notification notification = new NotificationCompat.Builder(ctx).setSmallIcon(android.R.drawable.ic_dialog_alert).setTicker(title).setContentTitle(title).setContentText(ctx.getString(C0180R.string.cer_err_sign_in_text)).setContentIntent(pendingIntent).setAutoCancel(true).build();
                notificationManager.notify(0, notification);
                return null;
            } catch (Exception e2) {
                e2.printStackTrace();
                return null;
            }
        }
        Drive.Builder builder = new Drive.Builder(AndroidHttp.newCompatibleTransport(), new GsonFactory(), credential);
        String appName = String.valueOf(ctx.getString(C0180R.string.cer_app_name)) + Account.DIR_ROOT + Utils.getAppVersionName(ctx);
        builder.setApplicationName(appName);
        return builder.build();
    }

    @Override // com.cerience.reader.app.Account
    public boolean getAccountInfo(SyncService syncService) {
        boolean updated = false;
        Drive drive = getDrive(syncService);
        if (drive == null) {
            return false;
        }
        try {
            About about = drive.about().get().execute();
            if (this.quotaUsed != about.getQuotaBytesUsed().longValue()) {
                this.quotaUsed = about.getQuotaBytesUsed().longValue();
                updated = true;
            }
            if (this.quotaTotal != about.getQuotaBytesTotal().longValue()) {
                this.quotaTotal = about.getQuotaBytesTotal().longValue();
                return true;
            }
            return updated;
        } catch (IOException e) {
            e.printStackTrace();
            return updated;
        }
    }

    @Override // com.cerience.reader.app.Account
    public int getType() {
        return 5;
    }

    @Override // com.cerience.reader.app.Account
    public void list(String dir, OperationListener operationListener) {
        ListTask listTask = new ListTask(dir, operationListener);
        listTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void rename(Context ctx, FileItem fileItem, String newPath, OperationListener operationListener) {
        RenameTask renameTask = new RenameTask(ctx, fileItem, newPath, operationListener);
        renameTask.execute(new Void[0]);
    }

    @Override // com.cerience.reader.app.Account
    public void resumeAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        if (intent != null) {
            this.userName = intent.getStringExtra("authAccount");
            AuthTask authTask = new AuthTask(activity, operationListener);
            authTask.execute(new Void[0]);
        }
    }

    @Override // com.cerience.reader.app.Account
    public boolean startAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        int errorCode = GooglePlayServicesUtil.isGooglePlayServicesAvailable(activity);
        if (errorCode == 0) {
            if (intent == null) {
                intent = AccountPicker.newChooseAccountIntent(null, null, new String[]{"com.google"}, false, null, null, null, null);
            } else {
                ProgressDialog dlg = new ProgressDialog(activity) { // from class: com.cerience.reader.app.GoogleDrive.1
                    boolean hadFocus = false;

                    @Override // android.app.Dialog, android.view.Window.Callback
                    public void onWindowFocusChanged(boolean hasFocus) {
                        super.onWindowFocusChanged(hasFocus);
                        if (!this.hadFocus && hasFocus) {
                            this.hadFocus = true;
                        } else if (this.hadFocus && hasFocus) {
                            dismiss();
                        }
                    }
                };
                dlg.setIndeterminate(true);
                dlg.setMessage(activity.getString(C0180R.string.cer_misc_please_wait));
                dlg.show();
            }
            activity.startActivityForResult(intent, 10001);
            return true;
        }
        if (GooglePlayServicesUtil.isUserRecoverableError(errorCode)) {
            if (errorCode == 1) {
                try {
                    PackageManager pm = activity.getPackageManager();
                    PackageInfo pi = pm.getPackageInfo(GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE, 0);
                    CharSequence label = pi.applicationInfo.loadLabel(pm);
                    if (label != null && label.toString().equalsIgnoreCase("Market")) {
                        Utils.showAlertDlg((Context) activity, C0180R.string.cer_err_install_google_play_store, false);
                        return false;
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }
            GooglePlayServicesUtil.getErrorDialog(errorCode, activity, 10001).show();
            return true;
        }
        Utils.showAlertDlg((Context) activity, C0180R.string.cer_err_invalid_google_play_services, false);
        return false;
    }

    @Override // com.cerience.reader.app.Account
    public boolean upload(SyncService syncService) {
        File updatedFile = null;
        try {
            Drive drive = getDrive(syncService);
            if (drive != null) {
                syncService.broadcastProgress(-1);
                File file = drive.files().get(syncService.fileItem.getId()).execute();
                FileContent fileContent = new FileContent(MIME_TYPE_PDF, syncService.tempFile);
                updatedFile = drive.files().update(syncService.fileItem.getId(), file, fileContent).execute();
            }
        } catch (UserRecoverableAuthIOException e) {
            e.printStackTrace();
        } catch (GoogleAuthIOException e2) {
            e2.printStackTrace();
        } catch (IOException e3) {
            e3.printStackTrace();
        } finally {
            syncService.broadcastProgress(100);
        }
        if (updatedFile == null) {
            return false;
        }
        String remoteMd5Checksum = updatedFile.getMd5Checksum();
        if (remoteMd5Checksum != null) {
            syncService.metadata.put("md5Checksum", remoteMd5Checksum);
        }
        return true;
    }

    private class AuthTask extends SerialAsyncTask<Void, Void, Void> {
        private Activity activity;
        private ProgressDialog dlg;
        private int err;
        private Intent intent;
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
                Drive drive = GoogleDrive.this.getDrive(GoogleDrive.this.ctx);
                About about = drive.about().get().execute();
                GoogleDrive.this.quotaUsed = about.getQuotaBytesUsed().longValue();
                GoogleDrive.this.quotaTotal = about.getQuotaBytesTotal().longValue();
                return null;
            } catch (UserRecoverableAuthIOException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                this.intent = e.getIntent();
                return null;
            } catch (GoogleAuthIOException e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
                return null;
            } catch (IOException e3) {
                this.err = C0180R.string.cer_err_connection_failed;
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
                    this.operationListener.onAuthenticationSucceeded(GoogleDrive.this);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    GoogleDrive.this.startAuthentication(this.activity, this.intent, this.operationListener);
                } else {
                    this.operationListener.onAuthenticationFailed(GoogleDrive.this, null, this.err);
                }
            }
        }
    }

    private class DeleteTask extends SerialAsyncTask<Void, Void, Void> {
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private FileItem[] fileItems;
        private Intent intent;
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
                Drive drive = GoogleDrive.this.getDrive(this.ctx);
                for (int i = 0; i < this.fileItems.length && this.err == 0; i++) {
                    FileItem fileItem = this.fileItems[i];
                    drive.files().trash(fileItem.getId()).execute();
                    java.io.File file = fileItem.getFile();
                    if (file.exists()) {
                        if (file.isDirectory()) {
                            Device.deleteDirectory(file);
                        } else {
                            file.delete();
                            java.io.File metaFile = Cache.getMetadataFile(file);
                            if (metaFile.exists()) {
                                metaFile.delete();
                            }
                        }
                    }
                }
                return null;
            } catch (UserRecoverableAuthIOException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                this.intent = e.getIntent();
                return null;
            } catch (GoogleAuthIOException e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
                return null;
            } catch (IOException e3) {
                this.err = C0180R.string.cer_err_connection_failed;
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
                    this.operationListener.onFilesDeleted(this.fileItems);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(GoogleDrive.this, this.intent, this.err);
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
        private Intent intent;

        /* JADX INFO: renamed from: is */
        private InputStream f13is;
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
            this.dlg.setButton(-2, this.ctx.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.GoogleDrive.DownloadTask.1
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
            Drive drive = GoogleDrive.this.getDrive(this.ctx);
            for (int i = 0; i < this.fileItems.length && this.err == 0 && !isCancelled(); i++) {
                this.fileIndex = i;
                FileItem fileItem = this.fileItems[i];
                java.io.File cacheFile = fileItem.getFile();
                java.io.File tempFile = Cache.getTempFile(cacheFile);
                try {
                    try {
                        try {
                            try {
                                Hashtable<String, String> metadata = Cache.getMetadata(cacheFile);
                                metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                                if (!cacheFile.exists()) {
                                    Drive.Files.Get request = drive.files().get(fileItem.getId());
                                    request.setFields2("labels/trashed,md5Checksum,title");
                                    File file = request.execute();
                                    if (file.getLabels() != null && (file.getLabels().getTrashed().booleanValue() || !file.getTitle().equalsIgnoreCase(fileItem.getName(this.ctx)))) {
                                        if (this.openAfterDownload) {
                                            this.err = C0180R.string.cer_err_open_unavailable;
                                        } else {
                                            this.err = C0180R.string.cer_err_download_unavailable;
                                        }
                                        try {
                                            if (this.f13is != null) {
                                                this.f13is.close();
                                            }
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        } finally {
                                            this.f13is = null;
                                        }
                                        if (this.bos != null) {
                                            try {
                                                try {
                                                    this.bos.close();
                                                    this.bos = null;
                                                } catch (IOException e2) {
                                                    e2.printStackTrace();
                                                    this.bos = null;
                                                }
                                            } catch (Throwable th) {
                                                this.bos = null;
                                                throw th;
                                            }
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
                                    String remoteMd5Checksum = file.getMd5Checksum();
                                    if (remoteMd5Checksum != null) {
                                        metadata.put("md5Checksum", remoteMd5Checksum);
                                    }
                                    needToDownload = true;
                                } else if (Cache.isModified(cacheFile)) {
                                    needToDownload = false;
                                } else {
                                    try {
                                        Drive.Files.Get request2 = drive.files().get(fileItem.getId());
                                        request2.setFields2("labels/trashed,md5Checksum,title");
                                        File file2 = request2.execute();
                                        if (file2.getLabels() != null && (file2.getLabels().getTrashed().booleanValue() || !file2.getTitle().equalsIgnoreCase(fileItem.getName(this.ctx)))) {
                                            if (this.openAfterDownload) {
                                                this.err = C0180R.string.cer_err_open_unavailable;
                                            } else {
                                                this.err = C0180R.string.cer_err_download_unavailable;
                                            }
                                            if (this.f13is != null) {
                                                try {
                                                    try {
                                                        this.f13is.close();
                                                        this.f13is = null;
                                                    } catch (IOException e4) {
                                                        e4.printStackTrace();
                                                        this.f13is = null;
                                                    }
                                                } catch (Throwable th3) {
                                                    this.f13is = null;
                                                    throw th3;
                                                }
                                            }
                                            try {
                                                if (this.bos != null) {
                                                    this.bos.close();
                                                }
                                            } catch (IOException e5) {
                                                e5.printStackTrace();
                                            } finally {
                                                this.bos = null;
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
                                        String localMd5Checksum = Cache.getMetadataValue(cacheFile, "md5Checksum");
                                        String remoteMd5Checksum2 = file2.getMd5Checksum();
                                        if (localMd5Checksum == null || remoteMd5Checksum2 == null || !localMd5Checksum.equalsIgnoreCase(remoteMd5Checksum2)) {
                                            if (remoteMd5Checksum2 != null) {
                                                metadata.put("md5Checksum", remoteMd5Checksum2);
                                            }
                                            needToDownload = true;
                                        } else {
                                            needToDownload = false;
                                        }
                                    } catch (IOException e7) {
                                        needToDownload = false;
                                    }
                                }
                                if (needToDownload) {
                                    java.io.File cacheDir = fileItem.getParentFile();
                                    if (!cacheDir.exists()) {
                                        cacheDir.mkdirs();
                                    }
                                    HttpResponse response = drive.getRequestFactory().buildGetRequest(new GenericUrl(fileItem.getUrl())).execute();
                                    this.f13is = response.getContent();
                                    this.fos = new FileOutputStream(tempFile);
                                    this.bos = new BufferedOutputStream(this.fos);
                                    byte[] buffer = new byte[16384];
                                    while (true) {
                                        int len = this.f13is.read(buffer);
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
                                if (this.f13is != null) {
                                    try {
                                        try {
                                            this.f13is.close();
                                            this.f13is = null;
                                        } catch (IOException e8) {
                                            e8.printStackTrace();
                                            this.f13is = null;
                                        }
                                    } catch (Throwable th5) {
                                        this.f13is = null;
                                        throw th5;
                                    }
                                }
                                if (this.bos != null) {
                                    try {
                                        try {
                                            this.bos.close();
                                            this.bos = null;
                                        } catch (Throwable th6) {
                                            this.bos = null;
                                            throw th6;
                                        }
                                    } catch (IOException e9) {
                                        e9.printStackTrace();
                                        this.bos = null;
                                    }
                                }
                                if (this.fos != null) {
                                    try {
                                        try {
                                            this.fos.close();
                                            this.fos = null;
                                        } catch (IOException e10) {
                                            e10.printStackTrace();
                                            this.fos = null;
                                        }
                                    } catch (Throwable th7) {
                                        this.fos = null;
                                        throw th7;
                                    }
                                }
                                if (tempFile.exists()) {
                                    tempFile.delete();
                                }
                            } catch (IOException e11) {
                                this.err = C0180R.string.cer_err_connection_failed;
                                e11.printStackTrace();
                                if (this.f13is != null) {
                                    try {
                                        try {
                                            this.f13is.close();
                                            this.f13is = null;
                                        } catch (Throwable th8) {
                                            this.f13is = null;
                                            throw th8;
                                        }
                                    } catch (IOException e12) {
                                        e12.printStackTrace();
                                        this.f13is = null;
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
                        } catch (Throwable th11) {
                            if (this.f13is != null) {
                                try {
                                    try {
                                        this.f13is.close();
                                        this.f13is = null;
                                    } catch (IOException e15) {
                                        e15.printStackTrace();
                                        this.f13is = null;
                                    }
                                } catch (Throwable th12) {
                                    this.f13is = null;
                                    throw th12;
                                }
                            }
                            try {
                                if (this.bos != null) {
                                    this.bos.close();
                                }
                            } catch (IOException e16) {
                                e16.printStackTrace();
                            } finally {
                                this.bos = null;
                            }
                            if (this.fos != null) {
                                try {
                                    try {
                                        this.fos.close();
                                        this.fos = null;
                                    } catch (IOException e17) {
                                        e17.printStackTrace();
                                        this.fos = null;
                                    }
                                } catch (Throwable th13) {
                                    this.fos = null;
                                    throw th13;
                                }
                            }
                            if (!tempFile.exists()) {
                                throw th11;
                            }
                            tempFile.delete();
                            throw th11;
                        }
                    } catch (GoogleAuthIOException e18) {
                        this.err = C0180R.string.cer_err_connection_failed;
                        e18.printStackTrace();
                        if (this.f13is != null) {
                            try {
                                try {
                                    this.f13is.close();
                                    this.f13is = null;
                                } catch (Throwable th14) {
                                    this.f13is = null;
                                    throw th14;
                                }
                            } catch (IOException e19) {
                                e19.printStackTrace();
                                this.f13is = null;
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
                            } catch (Throwable th15) {
                                this.bos = null;
                                throw th15;
                            }
                        }
                        if (this.fos != null) {
                            try {
                                try {
                                    this.fos.close();
                                    this.fos = null;
                                } catch (IOException e21) {
                                    e21.printStackTrace();
                                    this.fos = null;
                                }
                            } catch (Throwable th16) {
                                this.fos = null;
                                throw th16;
                            }
                        }
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    }
                } catch (UserRecoverableAuthIOException e22) {
                    this.err = C0180R.string.cer_err_authorization_required;
                    this.intent = e22.getIntent();
                    if (this.f13is != null) {
                        try {
                            try {
                                this.f13is.close();
                                this.f13is = null;
                            } catch (Throwable th17) {
                                this.f13is = null;
                                throw th17;
                            }
                        } catch (IOException e23) {
                            e23.printStackTrace();
                            this.f13is = null;
                        }
                    }
                    if (this.bos != null) {
                        try {
                            try {
                                this.bos.close();
                                this.bos = null;
                            } catch (IOException e24) {
                                e24.printStackTrace();
                                this.bos = null;
                            }
                        } catch (Throwable th18) {
                            this.bos = null;
                            throw th18;
                        }
                    }
                    if (this.fos != null) {
                        try {
                            try {
                                this.fos.close();
                                this.fos = null;
                            } catch (IOException e25) {
                                e25.printStackTrace();
                                this.fos = null;
                            }
                        } catch (Throwable th19) {
                            this.fos = null;
                            throw th19;
                        }
                    }
                    if (tempFile.exists()) {
                        tempFile.delete();
                    }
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
                    this.operationListener.onAuthenticationFailed(GoogleDrive.this, this.intent, this.err);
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
            java.io.File dirFile = new java.io.File(this.dir);
            FileItem[] fileItems = Cache.getFileList(GoogleDrive.this.ctx, dirFile);
            publishProgress(fileItems);
            try {
                String remotePath = GoogleDrive.this.getRemotePath(this.dir);
                if (remotePath.equalsIgnoreCase(Account.DIR_ROOT)) {
                    id = "root";
                } else {
                    id = Cache.getParentFileId(GoogleDrive.this.ctx, dirFile);
                }
                String query = "'" + id + "' in parents";
                String query2 = String.valueOf(String.valueOf(String.valueOf(String.valueOf(String.valueOf(String.valueOf(String.valueOf(String.valueOf(query) + " AND ") + "trashed=false") + " AND ") + "(") + "mimeType='application/pdf'") + " OR ") + "mimeType='application/vnd.google-apps.folder'") + ")";
                ArrayList<File> list = new ArrayList<>();
                Drive drive = GoogleDrive.this.getDrive(GoogleDrive.this.ctx);
                Drive.Files.List request = drive.files().list();
                request.setFields2("items(downloadUrl,fileSize,id,mimeType,modifiedDate,title),nextPageToken");
                request.setQ(query2);
                do {
                    FileList files = request.execute();
                    for (File file : files.getItems()) {
                        if (file.getId() != null) {
                            list.add(file);
                        }
                    }
                    request.setPageToken(files.getNextPageToken());
                    if (request.getPageToken() == null) {
                        break;
                    }
                } while (request.getPageToken().length() > 0);
                File[] files2 = (File[]) list.toArray(new File[list.size()]);
                Arrays.sort(files2, new Comparator<File>() { // from class: com.cerience.reader.app.GoogleDrive.ListTask.1
                    @Override // java.util.Comparator
                    public int compare(File f1, File f2) {
                        int retVal;
                        boolean isDir1 = f1.getMimeType().equalsIgnoreCase(GoogleDrive.MIME_TYPE_FOLDER);
                        boolean isDir2 = f2.getMimeType().equalsIgnoreCase(GoogleDrive.MIME_TYPE_FOLDER);
                        if (isDir1 && !isDir2) {
                            return -1;
                        }
                        if (!isDir1 && isDir2) {
                            return 1;
                        }
                        if (f1.getTitle().toLowerCase().endsWith(FileFilterer.EXT_PDF) && f2.getTitle().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                            int extLength = FileFilterer.EXT_PDF.length();
                            retVal = f1.getTitle().substring(0, f1.getTitle().length() - extLength).compareToIgnoreCase(f2.getTitle().substring(0, f2.getTitle().length() - extLength));
                        } else {
                            retVal = f1.getTitle().compareToIgnoreCase(f2.getTitle());
                        }
                        if (retVal != 0) {
                            return retVal;
                        }
                        if (f1.getModifiedDate().getValue() < f2.getModifiedDate().getValue()) {
                            return -1;
                        }
                        return 1;
                    }
                });
                fileItems = new FileItem[files2.length + 1];
                fileItems[0] = new FileItem(GoogleDrive.this.ctx.getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
                int dupCounter = 0;
                for (int index = 0; index < files2.length; index++) {
                    File file2 = files2[index];
                    boolean isDir = file2.getMimeType().equalsIgnoreCase(GoogleDrive.MIME_TYPE_FOLDER);
                    String path = remotePath;
                    if (!path.endsWith(java.io.File.separator)) {
                        path = String.valueOf(path) + java.io.File.separator;
                    }
                    String path2 = String.valueOf(path) + file2.getTitle();
                    if (index > 1) {
                        if (file2.getTitle().equalsIgnoreCase(files2[index - 1].getTitle()) && file2.getMimeType().equalsIgnoreCase(files2[index - 1].getMimeType())) {
                            String suffix = " (" + (dupCounter + 2) + ")";
                            if (file2.getMimeType().equalsIgnoreCase(GoogleDrive.MIME_TYPE_PDF) && path2.toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                                int extLength = FileFilterer.EXT_PDF.length();
                                path2 = String.valueOf(path2.substring(0, path2.length() - extLength)) + suffix + path2.substring(path2.length() - extLength);
                            } else {
                                path2 = String.valueOf(path2) + suffix;
                            }
                            dupCounter++;
                        } else {
                            dupCounter = 0;
                        }
                    }
                    fileItems[index + 1] = new FileItem(GoogleDrive.this.getCachePath(path2), file2.getModifiedDate().getValue(), isDir ? -1L : file2.getFileSize().longValue(), isDir ? 1 : 2, file2.getId(), isDir ? null : file2.getDownloadUrl());
                }
                Cache.prune(GoogleDrive.this.ctx, dirFile, fileItems);
                Cache.storeFileList(GoogleDrive.this.ctx, dirFile, null, null, fileItems);
            } catch (UserRecoverableAuthIOException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                this.intent = e.getIntent();
            } catch (GoogleAuthIOException e2) {
                this.err = C0180R.string.cer_err_connection_status;
                e2.printStackTrace();
            } catch (IOException e3) {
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
                    this.operationListener.onAuthenticationFailed(GoogleDrive.this, this.intent, this.err);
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
        private Intent intent;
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
                String newTitle = this.newPath.substring(this.newPath.lastIndexOf(Account.DIR_ROOT) + 1);
                File file = new File();
                file.setTitle(newTitle);
                Drive drive = GoogleDrive.this.getDrive(this.ctx);
                drive.files().patch(this.fileItem.getId(), file).execute();
                java.io.File srcFile = this.fileItem.getFile();
                if (srcFile.exists()) {
                    java.io.File dstFile = new java.io.File(this.newPath);
                    srcFile.renameTo(dstFile);
                    if (dstFile.isFile()) {
                        Hashtable<String, String> metadata = Cache.getMetadata(srcFile);
                        java.io.File srcMetaFile = Cache.getMetadataFile(srcFile);
                        srcMetaFile.delete();
                        metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                        Cache.storeMetadata(dstFile, metadata);
                        return null;
                    }
                    return null;
                }
                return null;
            } catch (UserRecoverableAuthIOException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                this.intent = e.getIntent();
                return null;
            } catch (GoogleAuthIOException e2) {
                this.err = C0180R.string.cer_err_connection_failed;
                e2.printStackTrace();
                return null;
            } catch (IOException e3) {
                this.err = C0180R.string.cer_err_connection_failed;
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
                    this.operationListener.onAuthenticationFailed(GoogleDrive.this, this.intent, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }
}
