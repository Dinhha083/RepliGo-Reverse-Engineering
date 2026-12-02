package com.cerience.reader.app;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class FileItem {
    public static final int MODIFIED_UNKNOWN = -1;
    public static final int SIZE_UNKNOWN = -1;
    public static final int TYPE_BOX = 6;
    public static final int TYPE_DIR = 1;
    public static final int TYPE_DROPBOX = 4;
    public static final int TYPE_FILE = 2;
    public static final int TYPE_GOOGLE_DRIVE = 5;
    public static final int TYPE_MICROSOFT_SKYDRIVE = 7;
    public static final int TYPE_NONE = 0;
    public static final int TYPE_UP = 3;

    /* JADX INFO: renamed from: id */
    private String f8id;
    private long lastModified;
    private String path;
    private long size;
    private int type;
    private String url;

    public FileItem(File file) {
        this.lastModified = -1L;
        this.size = -1L;
        this.path = file.getAbsolutePath();
        this.lastModified = file.lastModified();
        this.size = file.length();
        this.type = file.isDirectory() ? 1 : 2;
    }

    public FileItem(String str) {
        this.lastModified = -1L;
        this.size = -1L;
        Pattern pattern = Pattern.compile("[|]");
        String[] values = pattern.split(str);
        try {
            this.path = new String(Base64.decode(values[1], 16));
            this.lastModified = Long.parseLong(values[2]);
            this.size = Long.parseLong(values[3]);
            this.type = Integer.parseInt(values[4]);
            if (values.length > 5 && values[5].length() > 0) {
                this.f8id = new String(Base64.decode(values[5], 16));
            }
            if (values.length > 6 && values[6].length() > 0) {
                this.url = new String(Base64.decode(values[6], 16));
            }
        } catch (IOException e) {
        }
    }

    public FileItem(String path, long lastModified, long size, int type) {
        this.lastModified = -1L;
        this.size = -1L;
        this.path = path;
        this.lastModified = lastModified;
        this.size = size;
        this.type = type;
    }

    public FileItem(String path, long lastModified, long size, int type, String id, String url) {
        this.lastModified = -1L;
        this.size = -1L;
        this.path = path;
        this.lastModified = lastModified;
        this.size = size;
        this.type = type;
        this.f8id = id;
        this.url = url;
    }

    private long calcDirSize(File dir) {
        long size = 0;
        File[] list = dir.listFiles();
        if (list != null) {
            for (File file : list) {
                if (file.exists()) {
                    if (file.isDirectory()) {
                        size += calcDirSize(file);
                    } else {
                        size += file.length();
                    }
                }
            }
        }
        return size;
    }

    public boolean exists() {
        if (this.path == null) {
            return false;
        }
        File file = new File(this.path);
        return file.exists();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj != null && getClass() == obj.getClass()) {
            FileItem other = (FileItem) obj;
            if (this.f8id == null) {
                if (other.f8id != null) {
                    return false;
                }
            } else if (!this.f8id.equals(other.f8id)) {
                return false;
            }
            if (this.path == null) {
                if (other.path != null) {
                    return false;
                }
            } else if (!this.path.equals(other.path)) {
                return false;
            }
            if (this.type != other.type) {
                return false;
            }
            if (this.url == null) {
                return other.url == null;
            }
            return this.url.equals(other.url);
        }
        return false;
    }

    public int hashCode() {
        int result = (this.f8id == null ? 0 : this.f8id.hashCode()) + 31;
        return (((((result * 31) + (this.path == null ? 0 : this.path.hashCode())) * 31) + this.type) * 31) + (this.url != null ? this.url.hashCode() : 0);
    }

    public String getDate() {
        return this.lastModified != -1 ? DateFormat.getDateTimeInstance(3, 2).format(new Date(this.lastModified)) : StringUtils.EMPTY;
    }

    public String getDetails(Context ctx) {
        String userName;
        if (isAccount()) {
            Account account = AccountManager.getInstance(ctx).find(this.path);
            if (account != null && (userName = account.getUserName()) != null && userName.length() > 0) {
                return userName;
            }
        } else {
            if (isDirectory()) {
                return getDate();
            }
            if (isFile()) {
                String str = getHumanReadableSize();
                if (str.length() > 0) {
                    str = String.valueOf(str) + ", ";
                }
                return String.valueOf(str) + getDate();
            }
        }
        return StringUtils.EMPTY;
    }

    public File getFile() {
        return new File(this.path);
    }

    public String getHumanReadableSize() {
        if (this.type == 1) {
            this.size = calcDirSize(new File(this.path));
        }
        return Utils.getHumanReadableSize(this.size, true);
    }

    public String getId() {
        return this.f8id;
    }

    public long getLastModified() {
        return this.lastModified;
    }

    public String getName(Context ctx) {
        String accountName;
        if (isAccount()) {
            Account account = AccountManager.getInstance(ctx).find(this.path);
            if (account == null || (accountName = account.getAccountName()) == null || accountName.length() <= 0) {
                if (this.type == 6) {
                    String accountName2 = ctx.getString(C0180R.string.cer_account_box);
                    return accountName2;
                }
                if (this.type == 4) {
                    String accountName3 = ctx.getString(C0180R.string.cer_account_dropbox);
                    return accountName3;
                }
                if (this.type == 5) {
                    String accountName4 = ctx.getString(C0180R.string.cer_account_google_drive);
                    return accountName4;
                }
                if (this.type == 7) {
                    String accountName5 = ctx.getString(C0180R.string.cer_account_microsoft_skydrive);
                    return accountName5;
                }
                return StringUtils.EMPTY;
            }
            return accountName;
        }
        int index = this.path.lastIndexOf(Account.DIR_ROOT);
        if (index >= 0) {
            String accountName6 = this.path.substring(this.path.lastIndexOf(Account.DIR_ROOT) + 1);
            return accountName6;
        }
        String accountName7 = this.path;
        return accountName7;
    }

    public String getPath() {
        return this.path;
    }

    public String getParent() {
        return getParent(this.path);
    }

    public static String getParent(String path) {
        if (path != null) {
            int index = path.lastIndexOf(Account.DIR_ROOT);
            if (index == 0) {
                return Account.DIR_ROOT;
            }
            if (index > 0) {
                return path.substring(0, index);
            }
        }
        return null;
    }

    public File getParentFile() {
        return new File(getParent());
    }

    public long getSize() {
        return this.size;
    }

    public int getType() {
        return this.type;
    }

    public String getUrl() {
        return this.url;
    }

    public boolean isAccount() {
        return this.type == 6 || this.type == 4 || this.type == 5 || this.type == 7;
    }

    public boolean isDirectory() {
        return this.type == 1;
    }

    public boolean isFile() {
        return this.type == 2;
    }

    public boolean isUp() {
        return this.type == 3;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        try {
            sb.append(7);
            sb.append("|");
            sb.append(Base64.encodeBytes(this.path.getBytes(), 16));
            sb.append("|");
            sb.append(this.lastModified);
            sb.append("|");
            sb.append(this.size);
            sb.append("|");
            sb.append(this.type);
            sb.append("|");
            if (this.f8id != null) {
                sb.append(Base64.encodeBytes(this.f8id.getBytes(), 16));
            }
            sb.append("|");
            if (this.url != null) {
                sb.append(Base64.encodeBytes(this.url.getBytes(), 16));
            }
        } catch (IOException e) {
        }
        return sb.toString();
    }
}
