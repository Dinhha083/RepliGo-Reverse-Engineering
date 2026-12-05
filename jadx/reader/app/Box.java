package com.cerience.reader.app;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import com.box.boxandroidlibv2.BoxAndroidClient;
import com.box.boxandroidlibv2.activities.OAuthActivity;
import com.box.boxjavalibv2.authorization.OAuthRefreshListener;
import com.box.boxjavalibv2.dao.BoxCollection;
import com.box.boxjavalibv2.dao.BoxFile;
import com.box.boxjavalibv2.dao.BoxFolder;
import com.box.boxjavalibv2.dao.BoxItem;
import com.box.boxjavalibv2.dao.BoxOAuthToken;
import com.box.boxjavalibv2.dao.BoxTypedObject;
import com.box.boxjavalibv2.dao.BoxUser;
import com.box.boxjavalibv2.exceptions.AuthFatalFailureException;
import com.box.boxjavalibv2.interfaces.IAuthData;
import com.box.boxjavalibv2.interfaces.IFileTransferListener;
import com.box.boxjavalibv2.requests.requestobjects.BoxDefaultRequestObject;
import com.box.boxjavalibv2.requests.requestobjects.BoxFileRequestObject;
import com.box.boxjavalibv2.requests.requestobjects.BoxFileUploadRequestObject;
import com.box.boxjavalibv2.requests.requestobjects.BoxFolderRequestObject;
import com.box.restclientv2.exceptions.BoxRestException;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class Box extends Account {
    private static final String CLIENT_ID = "bjk76h7fbjkdzpujsp7z7hf8eblzpq13";
    private static final String CLIENT_SECRET = "t4irwgbg9t3bSk0qzXNtTSuBfwsT1jos";
    private BoxOAuthToken authData;
    private BoxAndroidClient boxClient;

    public Box(Context ctx, String path) {
        super(ctx, path);
        this.accountName = ctx.getString(C0180R.string.cer_account_box);
        init(ctx);
    }

    public Box(Context ctx, String[] values) {
        super(ctx, values);
        try {
            if (9 < values.length) {
                Object accessToken = new String(Base64.decode(values[6], 16));
                Object expiresIn = Integer.valueOf(values[7]);
                Object refreshToken = new String(Base64.decode(values[8], 16));
                Object tokenType = new String(Base64.decode(values[9], 16));
                HashMap<String, Object> map = new HashMap<>();
                map.put("access_token", accessToken);
                map.put("expires_in", expiresIn);
                map.put("refresh_token", refreshToken);
                map.put("token_type", tokenType);
                this.authData = new BoxOAuthToken(map);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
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
            BoxUser boxUser = this.boxClient.getUsersManager().getCurrentUser(null);
            if (this.userName == null || !this.userName.equalsIgnoreCase(boxUser.getLogin())) {
                this.userName = boxUser.getLogin();
                updated = true;
            }
            if (this.quotaUsed != boxUser.getSpaceUsed().longValue()) {
                this.quotaUsed = boxUser.getSpaceUsed().longValue();
                updated = true;
            }
            if (this.quotaTotal != boxUser.getSpaceAmount().longValue()) {
                this.quotaTotal = boxUser.getSpaceAmount().longValue();
                return true;
            }
            return updated;
        } catch (Exception e) {
            e.printStackTrace();
            return updated;
        }
    }

    @Override // com.cerience.reader.app.Account
    public int getType() {
        return 6;
    }

    private void init(final Context ctx) {
        this.boxClient = new BoxAndroidClient(CLIENT_ID, CLIENT_SECRET, null, null);
        if (this.authData != null) {
            this.boxClient.authenticate(this.authData);
        }
        this.boxClient.addOAuthRefreshListener(new OAuthRefreshListener() { // from class: com.cerience.reader.app.Box.1
            @Override // com.box.boxjavalibv2.authorization.OAuthRefreshListener
            public void onRefresh(IAuthData newAuthData) {
                Box.this.authData.put("access_token", newAuthData.getAccessToken());
                Box.this.authData.put("refresh_token", newAuthData.getRefreshToken());
                AccountManager.getInstance(ctx).update(Box.this);
            }
        });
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
            this.authData = (BoxOAuthToken) intent.getParcelableExtra(OAuthActivity.BOX_CLIENT_OAUTH);
            this.boxClient.authenticate(this.authData);
            AuthTask authTask = new AuthTask(activity, operationListener);
            authTask.execute(new Void[0]);
        }
    }

    @Override // com.cerience.reader.app.Account
    public boolean startAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        Intent intent2 = OAuthActivity.createOAuthActivityIntent(activity, CLIENT_ID, CLIENT_SECRET, false);
        activity.startActivityForResult(intent2, 10001);
        return true;
    }

    @Override // com.cerience.reader.app.Account
    public boolean upload(final SyncService syncService) {
        boolean success = false;
        try {
            try {
                syncService.broadcastProgress(0);
                String fileId = syncService.fileItem.getId();
                String name = syncService.fileItem.getName(syncService);
                BoxFileUploadRequestObject req = BoxFileUploadRequestObject.uploadNewVersionRequestObject(name, syncService.tempFile);
                req.setListener(new IFileTransferListener() { // from class: com.cerience.reader.app.Box.2
                    @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
                    public void onComplete(String status) {
                    }

                    @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
                    public void onCanceled() {
                    }

                    @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
                    public void onProgress(long bytesTransferred) {
                        syncService.broadcastProgress((int) ((100 * bytesTransferred) / syncService.fileItem.getSize()));
                    }

                    @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
                    public void onIOException(IOException e) {
                    }
                });
                BoxFile boxFile = this.boxClient.getFilesManager().uploadNewVersion(fileId, req);
                String sha1 = boxFile.getSha1();
                if (sha1 != null) {
                    syncService.metadata.put(BoxFile.FIELD_SHA1, sha1);
                    success = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return success;
        } finally {
            syncService.broadcastProgress(100);
        }
    }

    @Override // com.cerience.reader.app.Account
    public String toString() {
        String str = super.toString();
        try {
            return String.valueOf(String.valueOf(String.valueOf(String.valueOf(str) + "|" + Base64.encodeBytes(this.authData.getAccessToken().getBytes(), 16)) + "|" + this.authData.getExpiresIn()) + "|" + Base64.encodeBytes(this.authData.getRefreshToken().getBytes(), 16)) + "|" + Base64.encodeBytes(this.authData.getTokenType().getBytes(), 16);
        } catch (IOException e) {
            return str;
        }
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
                BoxUser boxUser = Box.this.boxClient.getUsersManager().getCurrentUser(null);
                Box.this.userName = boxUser.getLogin();
                Box.this.quotaUsed = boxUser.getSpaceUsed().longValue();
                Box.this.quotaTotal = boxUser.getSpaceAmount().longValue();
            } catch (AuthFatalFailureException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                e.printStackTrace();
            } catch (Exception e2) {
                if (Box.this.authData == null) {
                    this.err = C0180R.string.cer_err_authorization_required;
                } else {
                    this.err = C0180R.string.cer_err_connection_failed;
                }
                e2.printStackTrace();
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(Void result) {
            this.dlg.dismiss();
            if (this.operationListener != null) {
                if (this.err == 0) {
                    this.operationListener.onAuthenticationSucceeded(Box.this);
                } else if (this.err == C0180R.string.cer_err_authorization_required) {
                    Box.this.startAuthentication(this.activity, null, this.operationListener);
                } else {
                    this.operationListener.onAuthenticationFailed(Box.this, null, this.err);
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
                    File file = fileItem.getFile();
                    String fileId = fileItem.getId();
                    if (!fileItem.isDirectory()) {
                        Box.this.boxClient.getFilesManager().deleteFile(fileId, null);
                        if (file.exists()) {
                            file.delete();
                            File metaFile = Cache.getMetadataFile(file);
                            if (metaFile.exists()) {
                                metaFile.delete();
                            }
                        }
                    } else {
                        BoxFolderRequestObject req = BoxFolderRequestObject.deleteFolderRequestObject(true);
                        Box.this.boxClient.getFoldersManager().deleteFolder(fileId, req);
                        if (file.exists()) {
                            Device.deleteDirectory(file);
                        }
                    }
                } catch (AuthFatalFailureException e) {
                    this.err = C0180R.string.cer_err_authorization_required;
                    e.printStackTrace();
                } catch (Exception e2) {
                    if (Box.this.authData == null) {
                        this.err = C0180R.string.cer_err_authorization_required;
                    } else {
                        this.err = C0180R.string.cer_err_connection_failed;
                    }
                    e2.printStackTrace();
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
                    this.operationListener.onAuthenticationFailed(Box.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }

    private class DownloadTask extends SerialAsyncTask<Void, Void, Void> implements IFileTransferListener {
        private long bytesDownloaded;
        private long bytesLast;
        private long bytesTotal;
        private Context ctx;
        private ProgressDialog dlg;
        private int err;
        private int fileIndex;
        private FileItem[] fileItems;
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
            this.dlg.setButton(-2, this.ctx.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Box.DownloadTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    DownloadTask.this.cancel(true);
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
                String fileId = fileItem.getId();
                File cacheFile = fileItem.getFile();
                File tempFile = Cache.getTempFile(cacheFile);
                try {
                    try {
                        try {
                            Hashtable<String, String> metadata = Cache.getMetadata(cacheFile);
                            metadata.put("lastAccessed", Long.toString(System.currentTimeMillis()));
                            if (!cacheFile.exists()) {
                                BoxDefaultRequestObject req = new BoxDefaultRequestObject();
                                req.addField("name");
                                req.addField(BoxFile.FIELD_SHA1);
                                BoxFile boxFile = Box.this.boxClient.getFilesManager().getFile(fileId, null);
                                String boxFileName = boxFile.getName();
                                if (boxFileName != null && !boxFileName.equalsIgnoreCase(fileItem.getName(this.ctx))) {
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
                                String sha1 = boxFile.getSha1();
                                if (sha1 != null && sha1.length() > 0) {
                                    metadata.put(BoxFile.FIELD_SHA1, sha1);
                                }
                                needToDownload = true;
                            } else if (Cache.isModified(cacheFile)) {
                                needToDownload = false;
                            } else {
                                try {
                                    BoxDefaultRequestObject req2 = new BoxDefaultRequestObject();
                                    req2.addField("name");
                                    req2.addField(BoxFile.FIELD_SHA1);
                                    BoxFile boxFile2 = Box.this.boxClient.getFilesManager().getFile(fileId, null);
                                    String boxFileName2 = boxFile2.getName();
                                    if (boxFileName2 != null && !boxFileName2.equalsIgnoreCase(fileItem.getName(this.ctx))) {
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
                                    String remoteSha1 = boxFile2.getSha1();
                                    String localSha1 = Cache.getMetadataValue(cacheFile, BoxFile.FIELD_SHA1);
                                    if (remoteSha1 == null || remoteSha1.length() <= 0 || localSha1 == null || localSha1.equalsIgnoreCase(remoteSha1)) {
                                        needToDownload = false;
                                    } else {
                                        metadata.put(BoxFile.FIELD_SHA1, remoteSha1);
                                        needToDownload = true;
                                    }
                                } catch (BoxRestException e) {
                                    needToDownload = false;
                                }
                            }
                            if (needToDownload) {
                                File cacheDir = fileItem.getParentFile();
                                if (!cacheDir.exists()) {
                                    cacheDir.mkdirs();
                                }
                                this.bytesLast = 0L;
                                Box.this.boxClient.getFilesManager().downloadFile(fileId, tempFile, this, (BoxDefaultRequestObject) null);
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
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                        } catch (Throwable th) {
                            if (tempFile.exists()) {
                                tempFile.delete();
                            }
                            throw th;
                        }
                    } catch (AuthFatalFailureException e2) {
                        this.err = C0180R.string.cer_err_authorization_required;
                        e2.printStackTrace();
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    }
                } catch (InterruptedException e3) {
                    e3.printStackTrace();
                    if (tempFile.exists()) {
                        tempFile.delete();
                    }
                } catch (Exception e4) {
                    if (Box.this.authData == null) {
                        this.err = C0180R.string.cer_err_authorization_required;
                    } else {
                        this.err = C0180R.string.cer_err_connection_failed;
                    }
                    e4.printStackTrace();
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
                    this.operationListener.onAuthenticationFailed(Box.this, null, this.err);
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

        @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
        public void onComplete(String status) {
        }

        @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
        public void onCanceled() {
        }

        @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
        public void onProgress(long bytesTransferred) {
            this.bytesDownloaded += bytesTransferred - this.bytesLast;
            this.bytesLast = this.bytesDownloaded;
            publishProgress(new Void[0]);
        }

        @Override // com.box.boxjavalibv2.interfaces.IFileTransferListener
        public void onIOException(IOException e) {
            if (!isCancelled()) {
                this.err = C0180R.string.cer_err_connection_failed;
                e.printStackTrace();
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
            String folderId;
            File dirFile = new File(this.dir);
            FileItem[] fileItems = Cache.getFileList(Box.this.ctx, dirFile);
            publishProgress(fileItems);
            try {
                String remotePath = Box.this.getRemotePath(this.dir);
                if (remotePath.equalsIgnoreCase(Account.DIR_ROOT)) {
                    folderId = "0";
                } else {
                    folderId = Cache.getParentFileId(Box.this.ctx, dirFile);
                }
                BoxFolderRequestObject req = BoxFolderRequestObject.getFolderItemsRequestObject(1000, 0);
                req.addField("name");
                req.addField(BoxTypedObject.FIELD_MODIFIED_AT);
                req.addField(BoxItem.FIELD_SIZE);
                BoxCollection coll = Box.this.boxClient.getFoldersManager().getFolderItems(folderId, req);
                ArrayList<BoxTypedObject> list = coll.getEntries();
                Iterator<BoxTypedObject> it = list.iterator();
                while (it.hasNext()) {
                    BoxTypedObject obj = it.next();
                    if (obj instanceof BoxFile) {
                        BoxFile boxFile = (BoxFile) obj;
                        if (!boxFile.getName().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                            it.remove();
                        }
                    } else if (!(obj instanceof BoxFolder)) {
                        it.remove();
                    }
                }
                BoxTypedObject[] objs = (BoxTypedObject[]) list.toArray(new BoxTypedObject[list.size()]);
                Arrays.sort(objs, new Comparator<BoxTypedObject>() { // from class: com.cerience.reader.app.Box.ListTask.1
                    @Override // java.util.Comparator
                    public int compare(BoxTypedObject bto1, BoxTypedObject bto2) {
                        boolean isDir1 = bto1 instanceof BoxFolder;
                        boolean isDir2 = bto2 instanceof BoxFolder;
                        if (isDir1 && !isDir2) {
                            return -1;
                        }
                        if (!isDir1 && isDir2) {
                            return 1;
                        }
                        String name1 = ((BoxItem) bto1).getName();
                        String name2 = ((BoxItem) bto2).getName();
                        if (name1.endsWith(FileFilterer.EXT_PDF) && name2.endsWith(FileFilterer.EXT_PDF)) {
                            int extLength = FileFilterer.EXT_PDF.length();
                            return name1.substring(0, name1.length() - extLength).compareTo(name2.substring(0, name2.length() - extLength));
                        }
                        int retVal = name1.compareTo(name2);
                        return retVal;
                    }
                });
                fileItems = new FileItem[objs.length + 1];
                int index = 0 + 1;
                fileItems[0] = new FileItem(Box.this.ctx.getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
                int length = objs.length;
                int i = 0;
                while (i < length) {
                    BoxTypedObject obj2 = objs[i];
                    boolean isDir = obj2 instanceof BoxFolder;
                    String path = remotePath;
                    if (!path.endsWith(File.separator)) {
                        path = String.valueOf(path) + File.separator;
                    }
                    String path2 = String.valueOf(path) + ((BoxItem) obj2).getName();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
                    Date date = sdf.parse(obj2.getModifiedAt());
                    int index2 = index + 1;
                    fileItems[index] = new FileItem(Box.this.getCachePath(path2), date.getTime(), isDir ? -1L : ((BoxFile) obj2).getSize().longValue(), isDir ? 1 : 2, obj2.getId(), null);
                    i++;
                    index = index2;
                }
                Cache.prune(Box.this.ctx, dirFile, fileItems);
                Cache.storeFileList(Box.this.ctx, dirFile, null, null, fileItems);
            } catch (AuthFatalFailureException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                e.printStackTrace();
            } catch (Exception e2) {
                if (Box.this.authData == null) {
                    this.err = C0180R.string.cer_err_authorization_required;
                } else {
                    this.err = C0180R.string.cer_err_connection_status;
                }
                e2.printStackTrace();
            }
            return fileItems;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.cerience.reader.app.SerialAsyncTask
        public void onPostExecute(FileItem[] fileItems) {
            if (this.operationListener != null) {
                this.operationListener.onFilesListed(this.dir, fileItems, true);
                if (this.err == C0180R.string.cer_err_authorization_required) {
                    this.operationListener.onAuthenticationFailed(Box.this, null, this.err);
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
            String fileId = this.fileItem.getId();
            String newName = this.newPath.substring(this.newPath.lastIndexOf(Account.DIR_ROOT) + 1);
            try {
                if (this.fileItem.isDirectory()) {
                    BoxFolderRequestObject req = BoxFolderRequestObject.updateFolderInfoRequestObject();
                    req.put("name", newName);
                    Box.this.boxClient.getFoldersManager().updateFolderInfo(fileId, req);
                } else {
                    BoxFileRequestObject req2 = BoxFileRequestObject.updateFileRequestObject();
                    req2.put("name", newName);
                    Box.this.boxClient.getFilesManager().updateFileInfo(fileId, req2);
                }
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
            } catch (AuthFatalFailureException e) {
                this.err = C0180R.string.cer_err_authorization_required;
                e.printStackTrace();
                return null;
            } catch (Exception e2) {
                if (Box.this.authData == null) {
                    this.err = C0180R.string.cer_err_authorization_required;
                } else {
                    this.err = C0180R.string.cer_err_connection_failed;
                }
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
                    this.operationListener.onAuthenticationFailed(Box.this, null, this.err);
                } else {
                    this.operationListener.onOperationFailed(null, this.err);
                }
            }
        }
    }
}
