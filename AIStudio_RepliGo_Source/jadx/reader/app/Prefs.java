package com.cerience.reader.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.StatFs;
import android.support.v4.internal.view.SupportMenu;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class Prefs {
    private static final String KEY_ACCEPTED_LICENSE = "cer_accepted_license";
    public static final String KEY_ACCOUNT_PREFIX = "cer_account_";
    private static final String KEY_APP_VERSION_NAME = "cer_app_version_name";
    public static final String KEY_AUTHOR = "cer_author";
    public static final String KEY_AUTO_SAVE = "cer_auto_save";
    public static final String KEY_BACK_COLOR = "cer_back_color";
    public static final String KEY_BOOKMARK_INFO_PREFIX = "cer_bookmark_info_";
    private static final String KEY_BRIGHTNESS = "cer_brightness";
    public static final String KEY_CACHE_SIZE = "cer_cache_size";
    public static final String KEY_COMMENTING_TOOLS = "cer_commenting_tools";
    public static final String KEY_CONFIRM_BEFORE_DELETING_COMMENTS = "cer_confirm_before_deleting_comments";
    private static final String KEY_CROSS_OUT_COLOR = "cer_cross_out_color";
    private static final String KEY_CURRENT_CLOUD_DIRECTORY = "cer_current_cloud_directory";
    private static final String KEY_CURRENT_DEVICE_DIRECTORY = "cer_current_device_directory";
    private static final String KEY_DRAWING_COLOR = "cer_drawing_color";
    private static final String KEY_DRAWING_FILL_COLOR = "cer_drawing_fill_color";
    private static final String KEY_DRAWING_WIDTH = "cer_drawing_width";
    private static final String KEY_FILE_VIEW_LAYOUT = "cer_file_view_layout";
    public static final String KEY_FORE_COLOR = "cer_fore_color";
    private static final String KEY_FREEHAND_COLOR = "cer_freehand_color";
    private static final String KEY_FREEHAND_WIDTH = "cer_freehand_width";
    private static final String KEY_HIGHLIGHT_COLOR = "cer_highlight_color";
    public static final String KEY_KEEP_SCREEN_ON = "cer_keep_screen_on";
    private static final String KEY_NUM_BOOKMARKS = "cer_num_bookmarks";
    private static final String KEY_NUM_RECENT_DOCS = "cer_num_recent_docs";
    public static final String KEY_PAGE_NAVIGATION = "cer_page_navigation";
    public static final String KEY_READ_ALOUD_LANG = "cer_read_aloud_lang";
    public static final String KEY_RECENT_DOC_INFO_PREFIX = "cer_recent_doc_info_";
    private static final String KEY_RECENT_FIND_INFO = "cer_recent_find_info";
    public static final String KEY_SHOW_COMMENTING_TOOLS = "cer_show_commenting_tools";
    public static final String KEY_SHOW_STATUS_BAR = "cer_show_status_bar";
    public static final String KEY_SHOW_TOOLBARS = "cer_show_toolbars";
    private static final String KEY_STICKY_NOTE_COLOR = "cer_sticky_note_color";
    private static final String KEY_TEXT_BOX_BORDER_WIDTH = "cer_text_box_border_width";
    private static final String KEY_TEXT_BOX_COLOR = "cer_text_box_text_color";
    private static final String KEY_TEXT_BOX_FILL_COLOR = "cer_text_box_fill_color";
    private static final String KEY_TEXT_BOX_FONT_SIZE = "cer_text_box_font_size";
    private static final String KEY_TOOLBAR_PINNED = "cer_toolbar_pinned";
    private static final String KEY_TRIAL_START_TIME = "cer_trial_start_time";
    private static final String KEY_TRIAL_VERSION_CODE = "cer_trial_verson_code";
    private static final String KEY_TRIAL_WARN_TIME = "cer_trial_warn_time";
    private static final String KEY_UNDERLINE_COLOR = "cer_underline_color";
    private static final String KEY_VERIFIED_LICENSE = "cer_verified_license";
    public static final String KEY_VOLUME_KEY_NAVIGATION = "cer_volume_key_navigation";
    public static final int MIN_BRIGHTNESS_VAL = 25;
    public static final String PREFS_FILE_NAME = "com.cerience.reader.app_preferences";

    public static SharedPreferences getSharedPreferences(Context ctx) {
        return ctx.getSharedPreferences(PREFS_FILE_NAME, 4);
    }

    public static int getNumBookmarks(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_NUM_BOOKMARKS, 25);
    }

    public static int getNumRecentDocs(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_NUM_RECENT_DOCS, 25);
    }

    public static String getRecentFindInfo(Context ctx) {
        return getSharedPreferences(ctx).getString(KEY_RECENT_FIND_INFO, null);
    }

    public static void setRecentFindInfo(Context ctx, String recent) {
        getSharedPreferences(ctx).edit().putString(KEY_RECENT_FIND_INFO, recent).commit();
    }

    public static boolean getAcceptedLicense(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_ACCEPTED_LICENSE, false);
    }

    public static String getAppVersionName(Context ctx) {
        return getSharedPreferences(ctx).getString(KEY_APP_VERSION_NAME, "0.0.0");
    }

    public static boolean getAutoSave(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_AUTO_SAVE, true);
    }

    public static String getCurrentCloudDirectory(Context ctx) {
        String dir = getSharedPreferences(ctx).getString(KEY_CURRENT_CLOUD_DIRECTORY, StringUtils.EMPTY);
        String cloudPath = Device.getCachePath(ctx, Device.CACHE_DIR_CLOUD);
        if (dir.length() > 0) {
            try {
                String dir2 = new String(Base64.decode(dir, 16));
                try {
                    return !dir2.startsWith(cloudPath) ? cloudPath : dir2;
                } catch (IOException e) {
                    return cloudPath;
                }
            } catch (IOException e2) {
            }
        } else {
            return cloudPath;
        }
    }

    public static String getCurrentDeviceDirectory(Context ctx) {
        String dir;
        String dir2 = getSharedPreferences(ctx).getString(KEY_CURRENT_DEVICE_DIRECTORY, StringUtils.EMPTY);
        String root = Device.getStorageRoot();
        if (dir2.length() > 0) {
            try {
                dir = new String(Base64.decode(dir2, 16));
            } catch (IOException e) {
                dir = root;
            }
        } else {
            dir = root;
        }
        File file = new File(dir);
        return (!file.exists() || dir.indexOf(root) == -1) ? root : dir;
    }

    public static int getBackColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_BACK_COLOR, -1);
    }

    public static int getBrightness(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_BRIGHTNESS, -115);
    }

    public static long getCacheSize(Context ctx) {
        String value = getSharedPreferences(ctx).getString(KEY_CACHE_SIZE, null);
        if (value == null) {
            value = "26214400";
            try {
                String cachePath = Device.getCachePath(ctx, null);
                StatFs stats = new StatFs(cachePath);
                long spaceAvailable = ((long) stats.getAvailableBlocks()) * ((long) stats.getBlockSize());
                long reasonableSize = spaceAvailable / 2;
                if (reasonableSize > 104857600) {
                    value = "104857600";
                } else if (reasonableSize > 52428800) {
                    value = "52428800";
                }
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            } finally {
                getSharedPreferences(ctx).edit().putString(KEY_CACHE_SIZE, "26214400").commit();
            }
        }
        return Long.parseLong(value);
    }

    public static int getFileViewLayout(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_FILE_VIEW_LAYOUT, 1);
    }

    public static int getForeColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_FORE_COLOR, -16777216);
    }

    public static boolean getKeepScreenOn(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_KEEP_SCREEN_ON, false);
    }

    public static String getPageNavigation(Context ctx) {
        return getSharedPreferences(ctx).getString(KEY_PAGE_NAVIGATION, "cont");
    }

    public static Locale getReadAloudLang(Context ctx) {
        String value = getSharedPreferences(ctx).getString(KEY_READ_ALOUD_LANG, null);
        if (value == null) {
            Locale locale = Locale.US;
            return locale;
        }
        int sepIndex = value.indexOf(124);
        String language = value.substring(0, sepIndex);
        String country = value.substring(sepIndex + 1);
        Locale locale2 = new Locale(language, country);
        return locale2;
    }

    public static String getCommentingTools(Context ctx) {
        String value = getSharedPreferences(ctx).getString(KEY_COMMENTING_TOOLS, null);
        if (value == null) {
            if (getSharedPreferences(ctx).getBoolean(KEY_SHOW_COMMENTING_TOOLS, true)) {
                return "right";
            }
            return "hidden";
        }
        return value;
    }

    public static boolean getShowStatusBar(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_SHOW_STATUS_BAR, false);
    }

    public static boolean getShowToolbars(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_SHOW_TOOLBARS, true);
    }

    public static boolean getToolbarPinned(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_TOOLBAR_PINNED, false);
    }

    public static long getTrialStartTime(Context ctx) {
        long curTimeMillis = System.currentTimeMillis();
        long prefStartTime = getSharedPreferences(ctx).getLong(KEY_TRIAL_START_TIME, curTimeMillis);
        long sysPropStartTime = Long.valueOf(System.getProperty("com.cerience.reader.tst", Long.toString(curTimeMillis))).longValue();
        long trialStartTime = Math.min(prefStartTime, sysPropStartTime);
        if (trialStartTime > curTimeMillis) {
            trialStartTime = curTimeMillis;
        }
        if (trialStartTime == curTimeMillis || prefStartTime != sysPropStartTime) {
            getSharedPreferences(ctx).edit().putLong(KEY_TRIAL_START_TIME, trialStartTime).commit();
            System.setProperty("com.cerience.reader.tst", Long.toString(trialStartTime));
        }
        return trialStartTime;
    }

    public static long getTrialWarnTime(Context ctx) {
        return getSharedPreferences(ctx).getLong(KEY_TRIAL_WARN_TIME, 0L);
    }

    public static boolean getVerifiedLicense(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_VERIFIED_LICENSE, false);
    }

    public static boolean getVolumeKeyNavigation(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_VOLUME_KEY_NAVIGATION, false);
    }

    public static void resetTrialOnNewVersion(Context ctx, int currentVersionCode) {
        int savedVersionCode = getSharedPreferences(ctx).getInt(KEY_TRIAL_VERSION_CODE, 0);
        if (savedVersionCode < currentVersionCode) {
            long curTimeMillis = System.currentTimeMillis();
            getSharedPreferences(ctx).edit().putLong(KEY_TRIAL_START_TIME, curTimeMillis).commit();
            System.setProperty("com.cerience.reader.tst", Long.toString(curTimeMillis));
            getSharedPreferences(ctx).edit().putLong(KEY_TRIAL_WARN_TIME, 0L).commit();
            getSharedPreferences(ctx).edit().putInt(KEY_TRIAL_VERSION_CODE, currentVersionCode).commit();
        }
    }

    public static void setAcceptedLicense(Context ctx, boolean accepted) {
        getSharedPreferences(ctx).edit().putBoolean(KEY_ACCEPTED_LICENSE, accepted).commit();
    }

    public static void setAppVersionName(Context ctx, String version) {
        getSharedPreferences(ctx).edit().putString(KEY_APP_VERSION_NAME, version).commit();
    }

    public static void setBackColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_BACK_COLOR, color).commit();
    }

    public static void setBrightness(Context ctx, int brightness) {
        getSharedPreferences(ctx).edit().putInt(KEY_BRIGHTNESS, brightness).commit();
    }

    public static void setCurrentCloudDirectory(Context ctx, String dir) {
        if (dir != null) {
            try {
                String path = Base64.encodeBytes(dir.getBytes(), 16);
                getSharedPreferences(ctx).edit().putString(KEY_CURRENT_CLOUD_DIRECTORY, path).commit();
                return;
            } catch (IOException e) {
                return;
            }
        }
        getSharedPreferences(ctx).edit().remove(KEY_CURRENT_CLOUD_DIRECTORY).commit();
    }

    public static void setCurrentDeviceDirectory(Context ctx, String dir) {
        try {
            String path = Base64.encodeBytes(dir.getBytes(), 16);
            getSharedPreferences(ctx).edit().putString(KEY_CURRENT_DEVICE_DIRECTORY, path).commit();
        } catch (IOException e) {
        }
    }

    public static void setFileViewLayout(Context ctx, int style) {
        getSharedPreferences(ctx).edit().putInt(KEY_FILE_VIEW_LAYOUT, style).commit();
    }

    public static void setForeColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_FORE_COLOR, color).commit();
    }

    public static void setToolbarPinned(Context ctx, boolean pinned) {
        getSharedPreferences(ctx).edit().putBoolean(KEY_TOOLBAR_PINNED, pinned).commit();
    }

    public static void setTrialWarnTime(Context ctx, long time) {
        getSharedPreferences(ctx).edit().putLong(KEY_TRIAL_WARN_TIME, time).commit();
    }

    public static void setVerifiedLicense(Context ctx, boolean verified) {
        getSharedPreferences(ctx).edit().putBoolean(KEY_VERIFIED_LICENSE, verified).commit();
    }

    public static String getAuthor(Context ctx) {
        return getSharedPreferences(ctx).getString(KEY_AUTHOR, null);
    }

    public static void setAuthor(Context ctx, String author) {
        getSharedPreferences(ctx).edit().putString(KEY_AUTHOR, author).commit();
    }

    public static boolean getConfirmBeforeDeletingComments(Context ctx) {
        return getSharedPreferences(ctx).getBoolean(KEY_CONFIRM_BEFORE_DELETING_COMMENTS, true);
    }

    public static void setConfirmBeforeDeletingComments(Context ctx, Boolean confirm) {
        getSharedPreferences(ctx).edit().putBoolean(KEY_CONFIRM_BEFORE_DELETING_COMMENTS, confirm.booleanValue()).commit();
    }

    public static int getStickyNoteColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_STICKY_NOTE_COLOR, -256);
    }

    public static void setStickyNoteColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_STICKY_NOTE_COLOR, color).commit();
    }

    public static int getHighlightColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_HIGHLIGHT_COLOR, -256);
    }

    public static void setHighlightColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_HIGHLIGHT_COLOR, color).commit();
    }

    public static int getUnderlineColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_UNDERLINE_COLOR, -16711936);
    }

    public static void setUnderlineColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_UNDERLINE_COLOR, color).commit();
    }

    public static int getCrossOutColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_CROSS_OUT_COLOR, SupportMenu.CATEGORY_MASK);
    }

    public static void setCrossOutColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_CROSS_OUT_COLOR, color).commit();
    }

    public static int getDrawingColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_DRAWING_COLOR, -16776961);
    }

    public static int getDrawingFillColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_DRAWING_FILL_COLOR, 0);
    }

    public static void setDrawingColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_DRAWING_COLOR, color).commit();
    }

    public static void setDrawingFillColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_DRAWING_FILL_COLOR, color).commit();
    }

    public static float getDrawingWidth(Context ctx) {
        return getSharedPreferences(ctx).getFloat(KEY_DRAWING_WIDTH, 3.0f);
    }

    public static void setDrawingWidth(Context ctx, float width) {
        getSharedPreferences(ctx).edit().putFloat(KEY_DRAWING_WIDTH, width).commit();
    }

    public static int getFreehandColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_FREEHAND_COLOR, -16776961);
    }

    public static void setFreehandColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_FREEHAND_COLOR, color).commit();
    }

    public static float getFreehandWidth(Context ctx) {
        return getSharedPreferences(ctx).getFloat(KEY_FREEHAND_WIDTH, 2.0f);
    }

    public static void setFreehandWidth(Context ctx, float width) {
        getSharedPreferences(ctx).edit().putFloat(KEY_FREEHAND_WIDTH, width).commit();
    }

    public static float getTextBoxFontSize(Context ctx) {
        return getSharedPreferences(ctx).getFloat(KEY_TEXT_BOX_FONT_SIZE, 12.0f);
    }

    public static void setTextBoxFontSize(Context ctx, float size) {
        getSharedPreferences(ctx).edit().putFloat(KEY_TEXT_BOX_FONT_SIZE, size).commit();
    }

    public static int getTextBoxColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_TEXT_BOX_COLOR, SupportMenu.CATEGORY_MASK);
    }

    public static void setTextBoxColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_TEXT_BOX_COLOR, color).commit();
    }

    public static int getTextBoxFillColor(Context ctx) {
        return getSharedPreferences(ctx).getInt(KEY_TEXT_BOX_FILL_COLOR, -1);
    }

    public static void setTextBoxFillColor(Context ctx, int color) {
        getSharedPreferences(ctx).edit().putInt(KEY_TEXT_BOX_FILL_COLOR, color).commit();
    }

    public static float getTextBoxBorderWidth(Context ctx) {
        return getSharedPreferences(ctx).getFloat(KEY_TEXT_BOX_BORDER_WIDTH, 5.0f);
    }

    public static void setTextBoxBorderWidth(Context ctx, float width) {
        getSharedPreferences(ctx).edit().putFloat(KEY_TEXT_BOX_BORDER_WIDTH, width).commit();
    }
}
