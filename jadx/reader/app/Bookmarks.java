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
public class Bookmarks {
    public static void add(Context ctx, BookmarkInfo bi) {
        Vector<BookmarkInfo> bookmarks = load(ctx);
        BookmarkInfo bi2 = find(bookmarks, bi.pathName, bi.numPages);
        if (bi2 != null) {
            bookmarks.remove(bi2);
        }
        bookmarks.insertElementAt(bi, 0);
        int numBookmarks = Prefs.getNumBookmarks(ctx);
        if (bookmarks.size() > numBookmarks) {
            bookmarks.removeElementAt(bookmarks.size() - 1);
        }
        save(ctx, bookmarks);
    }

    public static BookmarkInfo find(Context ctx, String pathName, int numPages) {
        Vector<BookmarkInfo> bookmarks = load(ctx);
        return find(bookmarks, pathName, numPages);
    }

    private static BookmarkInfo find(Vector<BookmarkInfo> bookmarks, String pathName, int numPages) {
        Enumeration<BookmarkInfo> e = bookmarks.elements();
        while (e.hasMoreElements()) {
            BookmarkInfo bi = e.nextElement();
            if (bi.pathName.equalsIgnoreCase(pathName) && (numPages == 0 || bi.numPages == numPages)) {
                return bi;
            }
        }
        return null;
    }

    private static Vector<BookmarkInfo> load(Context ctx) {
        Vector<BookmarkInfo> bookmarks = new Vector<>();
        SharedPreferences sp = Prefs.getSharedPreferences(ctx);
        int i = 1;
        while (true) {
            String key = Prefs.KEY_BOOKMARK_INFO_PREFIX + i;
            if (sp.contains(key)) {
                bookmarks.add(new BookmarkInfo(sp.getString(key, StringUtils.EMPTY)));
                i++;
            } else {
                return bookmarks;
            }
        }
    }

    public static void remove(Context ctx, FileItem fileItem) {
        FileItem[] fileItems = {fileItem};
        remove(ctx, fileItems);
    }

    public static void remove(Context ctx, FileItem[] fileItems) {
        Vector<BookmarkInfo> bookmarks = load(ctx);
        removeAll(ctx);
        for (FileItem fileItem : fileItems) {
            String pathName = fileItem.getPath().toLowerCase();
            if (fileItem.isDirectory() && !pathName.endsWith(File.separator)) {
                pathName = String.valueOf(pathName) + File.separator;
            }
            Iterator<BookmarkInfo> it = bookmarks.iterator();
            while (it.hasNext()) {
                BookmarkInfo bi = it.next();
                if (fileItem.isDirectory()) {
                    if (bi.pathName.toLowerCase().startsWith(pathName)) {
                        it.remove();
                    }
                } else if (bi.pathName.equalsIgnoreCase(pathName)) {
                    it.remove();
                    break;
                }
            }
        }
        save(ctx, bookmarks);
    }

    private static void removeAll(Context ctx) {
        SharedPreferences sp = Prefs.getSharedPreferences(ctx);
        SharedPreferences.Editor spe = sp.edit();
        int i = 1;
        while (true) {
            String key = Prefs.KEY_BOOKMARK_INFO_PREFIX + i;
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
        Vector<BookmarkInfo> bookmarks = load(ctx);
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
        for (BookmarkInfo bi : bookmarks) {
            if (fileItem.isDirectory()) {
                if (bi.pathName.toLowerCase().startsWith(oldName.toLowerCase())) {
                    bi.pathName = String.valueOf(newName) + bi.pathName.substring(oldName.length());
                }
            } else if (bi.pathName.equalsIgnoreCase(oldName)) {
                bi.pathName = newName;
                break;
            }
        }
        save(ctx, bookmarks);
    }

    private static void save(Context ctx, Vector<BookmarkInfo> bookmarks) {
        SharedPreferences.Editor spe = Prefs.getSharedPreferences(ctx).edit();
        int i = 1;
        Enumeration<BookmarkInfo> e = bookmarks.elements();
        while (e.hasMoreElements()) {
            BookmarkInfo bi = e.nextElement();
            String key = Prefs.KEY_BOOKMARK_INFO_PREFIX + i;
            String value = bi.toString();
            spe.putString(key, value);
            i++;
        }
        spe.commit();
    }

    public static final class BookmarkInfo {
        public int numPages;
        public String pathName;
        public Vector<Integer> pageNums = new Vector<>();
        public Vector<String> names = new Vector<>();

        public BookmarkInfo(String pathName, int numPages) {
            this.pathName = pathName;
            this.numPages = numPages;
        }

        public BookmarkInfo(String str) {
            Pattern pattern = Pattern.compile("[|]");
            String[] values = pattern.split(str);
            this.pathName = StringUtils.EMPTY;
            try {
                this.pathName = new String(Base64.decode(values[0], 16));
            } catch (IOException e) {
            }
            this.numPages = Integer.parseInt(values[1]);
            int i = 2;
            while (i < values.length) {
                int i2 = i + 1;
                this.pageNums.add(Integer.decode(values[i]));
                try {
                    i = i2 + 1;
                    try {
                        this.names.add(new String(Base64.decode(values[i2], 16)));
                    } catch (IOException e2) {
                    }
                } catch (IOException e3) {
                    i = i2;
                }
            }
        }

        public String toString() {
            String str = StringUtils.EMPTY;
            try {
                str = Base64.encodeBytes(this.pathName.getBytes(), 16);
            } catch (IOException e) {
            }
            String str2 = String.valueOf(str) + "|" + this.numPages;
            for (int i = 0; i < this.pageNums.size(); i++) {
                str2 = String.valueOf(str2) + "|" + this.pageNums.elementAt(i);
                try {
                    str2 = String.valueOf(str2) + "|" + Base64.encodeBytes(this.names.elementAt(i).getBytes(), 16);
                } catch (IOException e2) {
                }
            }
            return str2;
        }
    }
}
