package com.cerience.reader.app;

import android.content.Context;
import android.util.Xml;
import com.box.boxjavalibv2.dao.BoxItem;
import com.box.boxjavalibv2.dao.BoxTypedObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Hashtable;
import org.apache.commons.lang.StringUtils;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: loaded from: classes.dex */
public class Cache {
    private static final String EXT_METADATA = ".xmd";
    private static final String EXT_TEMP = ".tmp";
    private static final String FILE_LIST = "files.xfl";

    public static synchronized FileItem[] getFileList(Context ctx, File dir) {
        ArrayList<FileItem> list;
        list = new ArrayList<>();
        File listFile = getListFile(dir);
        if (listFile.exists()) {
            try {
                FileReader reader = new FileReader(listFile);
                XmlPullParser parser = Xml.newPullParser();
                parser.setInput(reader);
                for (int eventType = parser.getEventType(); eventType != 1; eventType = parser.next()) {
                    if (eventType == 2 && parser.getName().equals("file")) {
                        try {
                            String path = String.valueOf(dir.getPath()) + File.separator + parser.getAttributeValue(StringUtils.EMPTY, "name");
                            long lastModified = Long.valueOf(parser.getAttributeValue(StringUtils.EMPTY, "lastModified")).longValue();
                            long size = Long.valueOf(parser.getAttributeValue(StringUtils.EMPTY, BoxItem.FIELD_SIZE)).longValue();
                            int type = Integer.valueOf(parser.getAttributeValue(StringUtils.EMPTY, BoxTypedObject.FIELD_TYPE)).intValue();
                            String id = parser.getAttributeValue(StringUtils.EMPTY, "id");
                            String url = parser.getAttributeValue(StringUtils.EMPTY, "url");
                            FileItem fileItem = new FileItem(path, lastModified, size, type, id, url);
                            list.add(fileItem);
                        } catch (NumberFormatException e) {
                        }
                    }
                }
                reader.close();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        } else {
            FileItem fileItem2 = new FileItem(ctx.getString(C0180R.string.cer_misc_up), -1L, -1L, 3);
            list.add(fileItem2);
        }
        return (FileItem[]) list.toArray(new FileItem[list.size()]);
    }

    public static synchronized String getFileListHash(File dir) {
        String hash;
        hash = null;
        File listFile = getListFile(dir);
        if (listFile.exists()) {
            try {
                FileReader reader = new FileReader(listFile);
                XmlPullParser parser = Xml.newPullParser();
                parser.setInput(reader);
                for (int eventType = parser.getEventType(); eventType != 1; eventType = parser.next()) {
                    if (eventType == 2 && parser.getName().equals("metadata")) {
                        hash = parser.getAttributeValue(StringUtils.EMPTY, "hash");
                        break;
                    }
                }
                reader.close();
            } catch (Exception e) {
            }
        }
        return hash;
    }

    public static synchronized String getFileListId(File dir) {
        String id;
        id = null;
        File listFile = getListFile(dir);
        if (listFile.exists()) {
            try {
                FileReader reader = new FileReader(listFile);
                XmlPullParser parser = Xml.newPullParser();
                parser.setInput(reader);
                for (int eventType = parser.getEventType(); eventType != 1; eventType = parser.next()) {
                    if (eventType == 2 && parser.getName().equals("metadata")) {
                        id = parser.getAttributeValue(StringUtils.EMPTY, "id");
                        break;
                    }
                }
                reader.close();
            } catch (Exception e) {
            }
        }
        return id;
    }

    public static synchronized void getFiles(File dir, ArrayList<File> cacheFiles) {
        File[] list = dir.listFiles();
        if (list != null) {
            for (File cacheFile : list) {
                if (cacheFile.isDirectory()) {
                    getFiles(cacheFile, cacheFiles);
                } else if (cacheFile.getName().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                    cacheFiles.add(cacheFile);
                }
            }
        }
    }

    public static synchronized File getListFile(File dir) {
        return new File(String.valueOf(dir.getPath()) + File.separator + FILE_LIST);
    }

    public static synchronized Hashtable<String, String> getMetadata(File cacheFile) {
        Hashtable<String, String> metadata;
        metadata = new Hashtable<>();
        File metaFile = getMetadataFile(cacheFile);
        if (metaFile.exists()) {
            try {
                FileReader reader = new FileReader(metaFile);
                XmlPullParser parser = Xml.newPullParser();
                parser.setInput(reader);
                for (int eventType = parser.getEventType(); eventType != 1; eventType = parser.next()) {
                    if (eventType == 2 && parser.getName().equals("metadata")) {
                        int count = parser.getAttributeCount();
                        for (int i = 0; i < count; i++) {
                            metadata.put(parser.getAttributeName(i), parser.getAttributeValue(i));
                        }
                        break;
                    }
                }
                reader.close();
            } catch (Exception e) {
            }
        }
        return metadata;
    }

    public static synchronized File getMetadataFile(File cacheFile) {
        return new File(String.valueOf(cacheFile.getPath().substring(0, cacheFile.getPath().lastIndexOf(46))) + EXT_METADATA);
    }

    public static synchronized String getMetadataValue(File cacheFile, String name) {
        Hashtable<String, String> metadata;
        metadata = getMetadata(cacheFile);
        return metadata.get(name);
    }

    public static synchronized FileItem getNextModifiedFileItem(Context ctx, File dir) {
        FileItem nextSyncFileItem;
        nextSyncFileItem = null;
        FileItem[] fileItems = getFileList(ctx, dir);
        for (FileItem fileItem : fileItems) {
            if (fileItem.isDirectory()) {
                nextSyncFileItem = getNextModifiedFileItem(ctx, fileItem.getFile());
            } else if (fileItem.isFile() && isModified(fileItem.getFile())) {
                nextSyncFileItem = fileItem;
            }
            if (nextSyncFileItem != null) {
                break;
            }
        }
        return nextSyncFileItem;
    }

    public static synchronized String getParentFileId(Context ctx, File dir) {
        String id;
        FileItem[] fileItems = getFileList(ctx, dir.getParentFile());
        for (FileItem fileItem : fileItems) {
            if (fileItem.isDirectory() && fileItem.getPath().equalsIgnoreCase(dir.getPath())) {
                id = fileItem.getId();
            }
        }
        id = null;
        return id;
    }

    public static synchronized File getTempFile(File cacheFile) {
        return new File(String.valueOf(cacheFile.getPath().substring(0, cacheFile.getPath().lastIndexOf(46))) + EXT_TEMP);
    }

    public static synchronized boolean isModified(File cacheFile) {
        boolean z = false;
        synchronized (Cache.class) {
            String value = getMetadataValue(cacheFile, "lastSize");
            if (value != null) {
                try {
                    if (cacheFile.length() != Long.valueOf(value).longValue()) {
                        z = true;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        return z;
    }

    public static synchronized void prune(Context ctx, File dir, FileItem[] fileItems) {
        File[] list = dir.listFiles();
        if (list != null) {
            for (File cacheFile : list) {
                if (cacheFile.isDirectory() || cacheFile.getName().toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                    boolean found = false;
                    for (FileItem fileItem : fileItems) {
                        if (!fileItem.isUp() && fileItem.getName(ctx).equalsIgnoreCase(cacheFile.getName())) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        if (cacheFile.isDirectory()) {
                            Device.deleteDirectory(cacheFile);
                        } else {
                            File metaFile = getMetadataFile(cacheFile);
                            metaFile.delete();
                            cacheFile.delete();
                        }
                    }
                }
            }
        }
    }

    public static synchronized long prune(Context ctx, long cacheNeeded) {
        long cacheUsed;
        long cacheOver;
        String cloudPath = Device.getCachePath(ctx, Device.CACHE_DIR_CLOUD);
        ArrayList<File> list = new ArrayList<>();
        getFiles(new File(cloudPath), list);
        File[] cacheFiles = (File[]) list.toArray(new File[list.size()]);
        cacheUsed = 0;
        for (File cacheFile : cacheFiles) {
            cacheUsed += cacheFile.length();
            File metaFile = getMetadataFile(cacheFile);
            if (metaFile.exists()) {
                cacheUsed += metaFile.length();
            }
        }
        long cacheSize = Prefs.getCacheSize(ctx);
        if (cacheNeeded == -1) {
            cacheOver = cacheUsed;
        } else {
            cacheOver = Math.max(0L, (cacheUsed + cacheNeeded) - cacheSize);
        }
        if (cacheOver > 0) {
            Arrays.sort(cacheFiles, new Comparator<File>() { // from class: com.cerience.reader.app.Cache.1
                @Override // java.util.Comparator
                public int compare(File f1, File f2) {
                    String val1 = Cache.getMetadataValue(f1, "lastAccessed");
                    String val2 = Cache.getMetadataValue(f2, "lastAccessed");
                    if (val1 != null && val2 != null) {
                        try {
                            long last1 = Long.valueOf(val1).longValue();
                            long last2 = Long.valueOf(val2).longValue();
                            if (last1 < last2) {
                                return -1;
                            }
                            if (last1 > last2) {
                                return 1;
                            }
                        } catch (NumberFormatException e) {
                            return -1;
                        }
                    }
                    return 0;
                }
            });
            for (File cacheFile2 : cacheFiles) {
                if (!isModified(cacheFile2)) {
                    File metaFile2 = getMetadataFile(cacheFile2);
                    if (metaFile2.exists()) {
                        cacheOver -= metaFile2.length();
                        cacheUsed -= metaFile2.length();
                        metaFile2.delete();
                    }
                    cacheOver -= cacheFile2.length();
                    cacheUsed -= cacheFile2.length();
                    cacheFile2.delete();
                }
                if (cacheOver <= 0) {
                    break;
                }
            }
        }
        return cacheUsed;
    }

    public static synchronized void storeFileList(Context ctx, File dir, String hash, String id, FileItem[] fileItems) {
        File listFile = getListFile(dir);
        listFile.getParentFile().mkdirs();
        try {
            FileWriter writer = new FileWriter(listFile);
            XmlSerializer serializer = Xml.newSerializer();
            serializer.setOutput(writer);
            serializer.startDocument("UTF-8", true);
            try {
                serializer.setFeature("http://xmlpull.org/v1/doc/features.html#indent-output", true);
            } catch (Exception e) {
            }
            serializer.startTag(StringUtils.EMPTY, "files");
            if (hash != null || id != null) {
                serializer.startTag(StringUtils.EMPTY, "metadata");
                if (hash != null) {
                    serializer.attribute(StringUtils.EMPTY, "hash", hash);
                }
                if (id != null) {
                    serializer.attribute(StringUtils.EMPTY, "id", id);
                }
                serializer.endTag(StringUtils.EMPTY, "metadata");
            }
            for (FileItem fileItem : fileItems) {
                serializer.startTag(StringUtils.EMPTY, "file");
                serializer.attribute(StringUtils.EMPTY, "name", fileItem.getName(null));
                String fileId = fileItem.getId();
                if (fileId != null) {
                    serializer.attribute(StringUtils.EMPTY, "id", fileId);
                }
                serializer.attribute(StringUtils.EMPTY, "lastModified", Long.toString(fileItem.getLastModified()));
                serializer.attribute(StringUtils.EMPTY, BoxItem.FIELD_SIZE, Long.toString(fileItem.getSize()));
                serializer.attribute(StringUtils.EMPTY, BoxTypedObject.FIELD_TYPE, Integer.toString(fileItem.getType()));
                String url = fileItem.getUrl();
                if (url != null) {
                    serializer.attribute(StringUtils.EMPTY, "url", url);
                }
                serializer.endTag(StringUtils.EMPTY, "file");
            }
            serializer.endTag(StringUtils.EMPTY, "files");
            serializer.endDocument();
            writer.flush();
            writer.close();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public static synchronized void storeMetadata(File cacheFile, Hashtable<String, String> metadata) {
        File metaFile = getMetadataFile(cacheFile);
        try {
            FileWriter writer = new FileWriter(metaFile);
            XmlSerializer serializer = Xml.newSerializer();
            serializer.setOutput(writer);
            serializer.startDocument("UTF-8", true);
            try {
                serializer.setFeature("http://xmlpull.org/v1/doc/features.html#indent-output", true);
            } catch (Exception e) {
            }
            serializer.startTag(StringUtils.EMPTY, "metadata");
            Enumeration<String> keys = metadata.keys();
            while (keys.hasMoreElements()) {
                String name = keys.nextElement();
                String value = metadata.get(name);
                serializer.attribute(StringUtils.EMPTY, name, value);
            }
            serializer.endTag(StringUtils.EMPTY, "metadata");
            serializer.endDocument();
            writer.flush();
            writer.close();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }
}
