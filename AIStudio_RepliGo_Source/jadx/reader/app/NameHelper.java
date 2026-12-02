package com.cerience.reader.app;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/* JADX INFO: loaded from: classes.dex */
public class NameHelper {
    public static String getName(Context ctx, Uri uri) {
        String displayName;
        String attachmentName = ctx.getResources().getString(C0180R.string.cer_unknown_name);
        ContentResolver cr = ctx.getContentResolver();
        Cursor metadataCursor = null;
        try {
            try {
                metadataCursor = cr.query(uri, new String[]{"_display_name"}, null, null, null);
                if (metadataCursor != null && metadataCursor.moveToFirst() && (displayName = metadataCursor.getString(metadataCursor.getColumnIndex("_display_name"))) != null) {
                    if (metadataCursor == null) {
                        return displayName;
                    }
                    metadataCursor.close();
                    return displayName;
                }
                if (metadataCursor != null) {
                    metadataCursor.close();
                }
                try {
                    String encodedUri = uri.toString();
                    if (encodedUri.startsWith("content://mail/")) {
                        Cursor cur = cr.query(uri, null, null, null, null);
                        if (cur != null) {
                            int displayNameIndex = cur.getColumnIndex("_display_name");
                            if (displayNameIndex != -1 && cur.moveToFirst()) {
                                String value = cur.getString(displayNameIndex);
                                if (value.toLowerCase().contains(FileFilterer.EXT_PDF)) {
                                    attachmentName = value;
                                }
                            }
                            cur.close();
                        }
                    } else if (encodedUri.toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                        attachmentName = uri.getLastPathSegment();
                    }
                } catch (Exception e) {
                }
                return attachmentName;
            } catch (Exception e2) {
                e2.printStackTrace();
                if (metadataCursor != null) {
                    metadataCursor.close();
                }
            }
        } catch (Throwable th) {
            if (metadataCursor != null) {
                metadataCursor.close();
            }
            throw th;
        }
    }
}
