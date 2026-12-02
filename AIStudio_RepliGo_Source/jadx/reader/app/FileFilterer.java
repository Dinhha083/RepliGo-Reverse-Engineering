package com.cerience.reader.app;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class FileFilterer implements FileFilter {
    public static final String EXT_PDF = ".pdf";
    private String ext;

    public FileFilterer() {
    }

    public FileFilterer(String ext) {
        this.ext = ext;
    }

    @Override // java.io.FileFilter
    public boolean accept(File file) {
        if (this.ext == null) {
            return isValidDirectory(file);
        }
        return isValidDirectory(file) || (file.isFile() && file.getName().toLowerCase().endsWith(this.ext));
    }

    private boolean isSymbolicLink(File file) {
        try {
            return !file.getAbsolutePath().equals(file.getCanonicalPath());
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isValidDirectory(File file) {
        if (!file.isDirectory() || file.isHidden() || isSymbolicLink(file)) {
            return false;
        }
        String path = file.getPath().toLowerCase();
        if (path.indexOf("/mnt") == 0) {
            return (path.indexOf("/mnt/asec") == 0 || path.indexOf("/mnt/obb") == 0 || path.indexOf("/mnt/secure") == 0) ? false : true;
        }
        return (path.indexOf("/acct") == 0 || path.indexOf("/cache") == 0 || path.indexOf("/config") == 0 || path.indexOf("/d") == 0 || path.indexOf("/data") == 0 || path.indexOf("/dev") == 0 || path.indexOf("/efs") == 0 || path.indexOf("/etc") == 0 || path.indexOf("/factory") == 0 || path.indexOf("/lib") == 0 || path.indexOf("/modules") == 0 || path.indexOf("/pds") == 0 || path.indexOf("/persist") == 0 || path.indexOf("/preload") == 0 || path.indexOf("/proc") == 0 || path.indexOf("/res") == 0 || path.indexOf("/rom") == 0 || path.indexOf("/root") == 0 || path.indexOf("/sbin") == 0 || path.indexOf("/sys") == 0 || path.indexOf("/system") == 0 || path.indexOf("/tombstone") == 0 || path.indexOf("/vendor") == 0) ? false : true;
    }
}
