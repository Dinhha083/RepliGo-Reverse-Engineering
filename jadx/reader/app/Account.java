package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public abstract class Account {
    public static final int ACCOUNT_VALUES = 6;
    public static final String DIR_ROOT = "/";
    public static final int QUOTA_UNKNOWN = -1;
    protected String accountName;
    protected Context ctx;
    protected String path;
    protected long quotaTotal;
    protected long quotaUsed;
    protected String userName;

    public abstract void delete(Context context, FileItem[] fileItemArr, OperationListener operationListener);

    public abstract void download(Context context, FileItem[] fileItemArr, boolean z, OperationListener operationListener);

    public abstract boolean getAccountInfo(SyncService syncService);

    public abstract int getType();

    public abstract void list(String str, OperationListener operationListener);

    public abstract void rename(Context context, FileItem fileItem, String str, OperationListener operationListener);

    public abstract void resumeAuthentication(Activity activity, Intent intent, OperationListener operationListener);

    public abstract boolean startAuthentication(Activity activity, Intent intent, OperationListener operationListener);

    public abstract boolean upload(SyncService syncService);

    public Account(Context ctx, String path) {
        this.quotaUsed = -1L;
        this.quotaTotal = -1L;
        this.ctx = ctx.getApplicationContext();
        this.path = path;
    }

    public Account(Context ctx, String[] values) {
        this.quotaUsed = -1L;
        this.quotaTotal = -1L;
        this.ctx = ctx.getApplicationContext();
        try {
            this.path = new String(Base64.decode(values[1], 16));
            this.accountName = new String(Base64.decode(values[2], 16));
            this.userName = new String(Base64.decode(values[3], 16));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.quotaUsed = Long.valueOf(values[4]).longValue();
        this.quotaTotal = Long.valueOf(values[5]).longValue();
    }

    public boolean contains(String pathName) {
        if (this.path.equalsIgnoreCase(pathName)) {
            return true;
        }
        if (this.path.length() < pathName.length()) {
            String temp = String.valueOf(this.path) + File.separator;
            return pathName.toLowerCase().startsWith(temp.toLowerCase());
        }
        return false;
    }

    public String getCachePath(String remotePath) {
        String cachePath = new String(remotePath);
        int sepCount = (cachePath.endsWith(File.separator) ? 1 : 0) + (remotePath.startsWith(File.separator) ? 1 : 0);
        if (sepCount == 0) {
            return String.valueOf(this.path) + File.separator + remotePath;
        }
        if (sepCount == 1) {
            return String.valueOf(this.path) + remotePath;
        }
        if (remotePath.length() > 1) {
            return String.valueOf(this.path) + remotePath.substring(1);
        }
        return this.path;
    }

    public String getAccountName() {
        return this.accountName;
    }

    public String getPath() {
        return this.path;
    }

    public long getQuotaTotal() {
        return this.quotaTotal;
    }

    public long getQuotaUsed() {
        return this.quotaUsed;
    }

    public String getRemotePath(String cachePath) {
        return cachePath.equalsIgnoreCase(this.path) ? DIR_ROOT : cachePath.substring(this.path.length());
    }

    public String getUserName() {
        return this.userName;
    }

    public void remove(final OperationListener operationListener) {
        new SerialAsyncTask<Void, Void, FileItem[]>() { // from class: com.cerience.reader.app.Account.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.cerience.reader.app.SerialAsyncTask
            public FileItem[] doInBackground(Void... params) {
                FileItem[] fileItems = null;
                ArrayList<File> list = new ArrayList<>();
                Cache.getFiles(new File(Account.this.path), list);
                if (list.size() > 0) {
                    fileItems = new FileItem[list.size()];
                    for (int i = 0; i < list.size(); i++) {
                        fileItems[i] = new FileItem(list.get(i));
                    }
                }
                File cacheDir = new File(Account.this.path);
                Device.deleteDirectory(cacheDir);
                return fileItems;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.cerience.reader.app.SerialAsyncTask
            public void onPostExecute(FileItem[] fileItems) {
                if (operationListener != null && fileItems != null) {
                    operationListener.onFilesDeleted(fileItems);
                }
            }
        }.execute(new Void[0]);
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public void setQuotaTotal(long quotaTotal) {
        this.quotaTotal = quotaTotal;
    }

    public void setQuotaUsed(long quotaUsed) {
        this.quotaUsed = quotaUsed;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        if (this instanceof Box) {
            sb.append(6);
        } else if (this instanceof Dropbox) {
            sb.append(4);
        } else if (this instanceof GoogleDrive) {
            sb.append(5);
        } else if (this instanceof MicrosoftSkyDrive) {
            sb.append(7);
        }
        try {
            sb.append("|");
            sb.append(Base64.encodeBytes(this.path.getBytes(), 16));
            sb.append("|");
            if (this.accountName != null) {
                sb.append(Base64.encodeBytes(this.accountName.getBytes(), 16));
            }
            sb.append("|");
            if (this.userName != null) {
                sb.append(Base64.encodeBytes(this.userName.getBytes(), 16));
            }
            sb.append("|");
            sb.append(this.quotaUsed);
            sb.append("|");
            sb.append(this.quotaTotal);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}
