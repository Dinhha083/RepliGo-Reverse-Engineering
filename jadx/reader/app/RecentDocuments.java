package com.cerience.reader.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Vector;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class RecentDocuments {
    public static void add(Context ctx, RecentDocumentInfo rdi) {
        Vector<RecentDocumentInfo> recent = load(ctx);
        RecentDocumentInfo rdi2 = find(recent, rdi.fileItem.getPath());
        if (rdi2 != null) {
            recent.remove(rdi2);
        }
        recent.insertElementAt(rdi, 0);
        int numRecentDocs = Prefs.getNumRecentDocs(ctx);
        if (recent.size() > numRecentDocs) {
            recent.removeElementAt(recent.size() - 1);
        }
        save(ctx, recent);
    }

    public static RecentDocumentInfo find(Context ctx, String pathName) {
        Vector<RecentDocumentInfo> recent = load(ctx);
        return find(recent, pathName);
    }

    private static RecentDocumentInfo find(Vector<RecentDocumentInfo> recent, String pathName) {
        Enumeration<RecentDocumentInfo> e = recent.elements();
        while (e.hasMoreElements()) {
            RecentDocumentInfo rdi = e.nextElement();
            if (rdi.fileItem.getPath().equalsIgnoreCase(pathName)) {
                return rdi;
            }
        }
        return null;
    }

    public static FileItem[] getFileItems(Context ctx) {
        Vector<RecentDocumentInfo> recent = load(ctx);
        FileItem[] fileItems = new FileItem[recent.size()];
        int i = 0;
        Enumeration<RecentDocumentInfo> e = recent.elements();
        while (e.hasMoreElements()) {
            RecentDocumentInfo rdi = e.nextElement();
            fileItems[i] = rdi.fileItem;
            i++;
        }
        return fileItems;
    }

    private static Vector<RecentDocumentInfo> load(Context ctx) {
        Vector<RecentDocumentInfo> recent = new Vector<>();
        SharedPreferences sp = Prefs.getSharedPreferences(ctx);
        String cloudPath = Device.getCachePath(ctx, Device.CACHE_DIR_CLOUD).toLowerCase();
        int i = 1;
        while (true) {
            String key = Prefs.KEY_RECENT_DOC_INFO_PREFIX + i;
            if (sp.contains(key)) {
                RecentDocumentInfo rdi = new RecentDocumentInfo(sp.getString(key, StringUtils.EMPTY));
                if (!rdi.fileItem.getPath().toLowerCase().startsWith(cloudPath)) {
                    File file = new File(rdi.fileItem.getPath());
                    if (file.exists()) {
                        rdi.fileItem = new FileItem(file);
                    }
                }
                recent.add(rdi);
                i++;
            } else {
                return recent;
            }
        }
    }

    public static void remove(Context ctx, FileItem fileItem) {
        FileItem[] fileItems = {fileItem};
        remove(ctx, fileItems);
    }

    public static void remove(Context ctx, FileItem[] fileItems) {
        Vector<RecentDocumentInfo> recent = load(ctx);
        removeAll(ctx);
        for (FileItem fileItem : fileItems) {
            String pathName = fileItem.getPath().toLowerCase();
            if (fileItem.isDirectory() && !pathName.endsWith(File.separator)) {
                pathName = String.valueOf(pathName) + File.separator;
            }
            Iterator<RecentDocumentInfo> it = recent.iterator();
            while (it.hasNext()) {
                RecentDocumentInfo rdi = it.next();
                if (fileItem.isDirectory()) {
                    if (rdi.fileItem.getPath().toLowerCase().startsWith(pathName)) {
                        it.remove();
                    }
                } else if (rdi.fileItem.getPath().equalsIgnoreCase(pathName)) {
                    it.remove();
                    break;
                }
            }
        }
        save(ctx, recent);
    }

    public static void removeAll(Context ctx) {
        SharedPreferences sp = Prefs.getSharedPreferences(ctx);
        SharedPreferences.Editor spe = sp.edit();
        int i = 1;
        while (true) {
            String key = Prefs.KEY_RECENT_DOC_INFO_PREFIX + i;
            if (sp.contains(key)) {
                spe.remove(key);
                i++;
            } else {
                spe.commit();
                return;
            }
        }
    }

    public static void rename(Context ctx, FileItem fileItem, String newName) {
        Vector<RecentDocumentInfo> recent = load(ctx);
        removeAll(ctx);
        String oldName = fileItem.getPath();
        if (fileItem.isDirectory()) {
            if (!oldName.endsWith(File.separator)) {
                oldName = String.valueOf(oldName) + File.separator;
            }
            if (!newName.endsWith(File.separator)) {
                newName = String.valueOf(newName) + File.separator;
            }
        }
        for (RecentDocumentInfo rdi : recent) {
            if (fileItem.isDirectory()) {
                if (rdi.fileItem.getPath().toLowerCase().startsWith(oldName.toLowerCase())) {
                    rdi.fileItem.setPath(String.valueOf(newName) + rdi.fileItem.getPath().substring(oldName.length()));
                }
            } else if (rdi.fileItem.getPath().equalsIgnoreCase(oldName)) {
                rdi.fileItem.setPath(newName);
                break;
            }
        }
        save(ctx, recent);
    }

    private static void save(Context ctx, Vector<RecentDocumentInfo> recent) {
        SharedPreferences.Editor spe = Prefs.getSharedPreferences(ctx).edit();
        int i = 1;
        Enumeration<RecentDocumentInfo> e = recent.elements();
        while (e.hasMoreElements()) {
            RecentDocumentInfo rdi = e.nextElement();
            String key = Prefs.KEY_RECENT_DOC_INFO_PREFIX + i;
            String value = rdi.toString();
            spe.putString(key, value);
            i++;
        }
        spe.commit();
    }

    public static final class RecentDocumentInfo {
        public FileItem fileItem;
        public int pageNum;
        public boolean readMode;
        public int rotation;
        public int viewLevel;
        public int xScroll;
        public int yScroll;

        public RecentDocumentInfo() {
        }

        public RecentDocumentInfo(String str) {
            Pattern pattern = Pattern.compile("[|]");
            String[] values = pattern.split(str);
            if (values.length <= 8) {
                try {
                    String path = new String(Base64.decode(values[0], 16));
                    this.fileItem = new FileItem(new File(path));
                } catch (IOException e) {
                }
                this.pageNum = Integer.parseInt(values[1]);
                this.readMode = Boolean.parseBoolean(values[2]);
                this.viewLevel = Integer.parseInt(values[3]);
                this.xScroll = Integer.parseInt(values[5]);
                this.yScroll = Integer.parseInt(values[6]);
                if (values.length > 7) {
                    this.rotation = Integer.parseInt(values[7]);
                    return;
                }
                return;
            }
            this.fileItem = new FileItem(str);
            int index = Integer.parseInt(values[0]);
            int index2 = index + 1;
            this.pageNum = Integer.parseInt(values[index]);
            int index3 = index2 + 1;
            this.readMode = Boolean.parseBoolean(values[index2]);
            int index4 = index3 + 1;
            this.viewLevel = Integer.parseInt(values[index3]);
            int index5 = index4 + 1;
            this.xScroll = Integer.parseInt(values[index4]);
            int index6 = index5 + 1;
            this.yScroll = Integer.parseInt(values[index5]);
            int i = index6 + 1;
            this.rotation = Integer.parseInt(values[index6]);
        }

        public String toString() {
            StringBuffer sb = new StringBuffer();
            sb.append(this.fileItem.toString());
            sb.append("|");
            sb.append(this.pageNum);
            sb.append("|");
            sb.append(this.readMode);
            sb.append("|");
            sb.append(this.viewLevel);
            sb.append("|");
            sb.append(this.xScroll);
            sb.append("|");
            sb.append(this.yScroll);
            sb.append("|");
            sb.append(this.rotation);
            return sb.toString();
        }
    }
}
