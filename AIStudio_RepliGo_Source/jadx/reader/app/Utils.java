package com.cerience.reader.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.cerience.reader.render.ColorMode;
import com.google.android.gms.common.GooglePlayServicesUtil;
import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.p004io.FileUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class Utils {
    private static int msgTextSize;

    public static int calcScaledPixelSize(Context ctx, int size) {
        DisplayMetrics dm = new DisplayMetrics();
        ((Activity) ctx).getWindowManager().getDefaultDisplay().getMetrics(dm);
        return Math.round(TypedValue.applyDimension(2, size, dm));
    }

    public static Intent createShareIntent(Context ctx, Uri[] uris) {
        Intent intent = new Intent("android.intent.action.SEND_MULTIPLE");
        ArrayList<Uri> list = new ArrayList<>();
        for (Uri uri : uris) {
            list.add(uri);
        }
        intent.putParcelableArrayListExtra("android.intent.extra.STREAM", list);
        intent.setFlags(1);
        intent.setType("application/pdf");
        return intent;
    }

    public static Intent createShareIntent(Context ctx, String docTitle, Uri uri) {
        Intent intent = new Intent("android.intent.action.SEND");
        String subject = replace(ctx, C0180R.string.cer_misc_emailing, "%1", docTitle);
        intent.putExtra("android.intent.extra.SUBJECT", subject);
        intent.putExtra("android.intent.extra.STREAM", uri);
        intent.setFlags(1);
        intent.setType("application/pdf");
        return intent;
    }

    public static Intent createShareIntent(Context ctx, String docTitle, Uri[] uris) {
        if (uris.length == 1) {
            Intent intent = new Intent("android.intent.action.SEND");
            String subject = replace(ctx, C0180R.string.cer_misc_emailing, "%1", docTitle);
            intent.putExtra("android.intent.extra.SUBJECT", subject);
            intent.putExtra("android.intent.extra.STREAM", uris[0]);
            intent.setFlags(1);
            intent.setType("application/pdf");
            ctx.startActivity(Intent.createChooser(intent, null));
            return intent;
        }
        Intent intent2 = new Intent("android.intent.action.SEND_MULTIPLE");
        ArrayList<Uri> list = new ArrayList<>();
        for (Uri uri : uris) {
            list.add(uri);
        }
        intent2.putParcelableArrayListExtra("android.intent.extra.STREAM", list);
        intent2.setFlags(1);
        intent2.setType("application/pdf");
        ctx.startActivity(Intent.createChooser(intent2, null));
        return intent2;
    }

    public static void drawMsg(Canvas canvas, Rect rect, String msg) {
        Pattern pattern = Pattern.compile(IOUtils.LINE_SEPARATOR_UNIX);
        String[] lines = pattern.split(msg);
        Paint paint = new Paint();
        paint.setColor(ColorMode.NIGHT_FORE_COLOR);
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        if (msgTextSize > 0) {
            paint.setTextSize(msgTextSize);
        }
        float spacing = paint.getFontSpacing();
        float x = rect.centerX();
        float y = rect.centerY() - ((lines.length * spacing) / 2.0f);
        for (int i = 0; i < lines.length; i++) {
            canvas.drawText(lines[i], x, (i * spacing) + y, paint);
        }
    }

    public static void ensureLicenseAccepted(final Context ctx) {
        if (!Prefs.getAcceptedLicense(ctx)) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(ctx);
            dlg.setTitle(C0180R.string.cer_app_name);
            Resources res = ctx.getResources();
            String msg = res.getString(C0180R.string.cer_misc_license);
            dlg.setCancelable(false);
            dlg.setMessage(msg);
            dlg.setPositiveButton(C0180R.string.cer_misc_accept, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    Prefs.setAcceptedLicense(ctx, true);
                }
            });
            dlg.setNegativeButton(C0180R.string.cer_misc_decline, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    ((Activity) ctx).finish();
                }
            });
            dlg.show();
        }
    }

    public static String[] explodePathName(String pathName) {
        String[] parts = new String[3];
        int slash = pathName.lastIndexOf(File.separatorChar);
        if (slash != -1) {
            parts[0] = pathName.substring(0, slash);
        } else {
            parts[0] = StringUtils.EMPTY;
        }
        int dot = pathName.lastIndexOf(46);
        if (dot > slash + 1) {
            parts[1] = pathName.substring(slash + 1, dot);
            parts[2] = pathName.substring(dot + 1);
        } else {
            parts[1] = pathName.substring(slash + 1);
            parts[2] = StringUtils.EMPTY;
        }
        return parts;
    }

    public static int getAppVersionCode(Context ctx) {
        try {
            return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            return 1;
        }
    }

    public static String getAppVersionName(Context ctx) {
        try {
            return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "?";
        }
    }

    public static int getBarSize(Activity activity) {
        if (Build.VERSION.SDK_INT >= 11) {
            TypedValue value = new TypedValue();
            activity.getTheme().resolveAttribute(android.R.attr.actionBarSize, value, true);
            DisplayMetrics metrics = new DisplayMetrics();
            activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
            int size = TypedValue.complexToDimensionPixelSize(value.data, metrics);
            return size;
        }
        int size2 = activity.getResources().getDimensionPixelSize(C0180R.dimen.cer_bar_size);
        return size2;
    }

    public static String getHumanReadableSize(long size, boolean precise) {
        if (size < FileUtils.ONE_KB) {
            String str = String.valueOf(size) + " bytes";
            return str;
        }
        int exp = (int) (Math.log(size) / Math.log(1024.0d));
        char pre = "KMGTPE".charAt(exp - 1);
        if (precise) {
            String str2 = String.format("%.1f %cB", Double.valueOf(size / Math.pow(1024.0d, exp)), Character.valueOf(pre));
            return str2;
        }
        String str3 = String.format("%.0f %cB", Double.valueOf(size / Math.pow(1024.0d, exp)), Character.valueOf(pre));
        return str3;
    }

    public static int getThumbSize(Activity activity) {
        TypedValue value = new TypedValue();
        activity.getResources().getValue(C0180R.dimen.cer_file_item_size, value, true);
        DisplayMetrics metrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
        int size = TypedValue.complexToDimensionPixelSize(value.data, metrics);
        return size;
    }

    public static void handleStatusBarVisibility(Activity activity) {
        if (isNook() || Prefs.getShowStatusBar(activity)) {
            activity.getWindow().setFlags(2048, 3072);
        } else {
            activity.getWindow().setFlags(1024, 3072);
        }
    }

    public static boolean hasNonASCIIChars(String s) {
        int length = s.length();
        for (int i = 0; i < length; i++) {
            if (s.charAt(i) > 127) {
                return true;
            }
        }
        return false;
    }

    public static void initMsgTextSize(Context context) {
        msgTextSize = calcScaledPixelSize(context, 14);
    }

    public static boolean isMarketAvailable(Context ctx) {
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=dummy"));
        List<ResolveInfo> list = ctx.getPackageManager().queryIntentActivities(intent, 0);
        if (list != null && list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).activityInfo.packageName.startsWith(GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isMultitouchSupported(Context ctx) {
        if (Build.VERSION.SDK_INT >= 7) {
            return ctx.getPackageManager().hasSystemFeature("android.hardware.touchscreen.multitouch");
        }
        return true;
    }

    public static boolean isNook() {
        return Build.BRAND.toLowerCase().startsWith("nook");
    }

    public static void performStartupChecks(Context ctx) {
        ensureLicenseAccepted(ctx);
    }

    public static String replace(Context ctx, int resID, String pattern, String replace) {
        return replace(ctx.getResources().getString(resID), pattern, replace);
    }

    public static String replace(String source, String pattern, String replace) {
        if (source != null) {
            int len = pattern.length();
            StringBuffer sb = new StringBuffer();
            int start = 0;
            while (true) {
                int found = source.indexOf(pattern, start);
                if (found != -1) {
                    sb.append(source.substring(start, found));
                    sb.append(replace);
                    start = found + len;
                } else {
                    sb.append(source.substring(start));
                    return sb.toString();
                }
            }
        } else {
            return StringUtils.EMPTY;
        }
    }

    public static void showAccountDetailsDlg(Context ctx, Account account) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        AlertDialog dlg = builder.create();
        LayoutInflater inflator = LayoutInflater.from(ctx);
        View view = inflator.inflate(C0180R.layout.cer_account_details, (ViewGroup) null);
        TableLayout tl = (TableLayout) view.findViewById(C0180R.id.cer_prop_table);
        tl.setColumnShrinkable(1, true);
        TextView tv = (TextView) view.findViewById(C0180R.id.cer_details_name);
        if (account.accountName != null) {
            tv.setText(account.accountName);
        }
        TextView tv2 = (TextView) view.findViewById(C0180R.id.cer_details_user);
        if (account.userName != null) {
            tv2.setText(account.userName);
        }
        TextView tv3 = (TextView) view.findViewById(C0180R.id.cer_details_storage);
        if (account.quotaUsed != -1 && account.quotaTotal != -1) {
            String used = getHumanReadableSize(account.quotaUsed, true);
            String total = getHumanReadableSize(account.quotaTotal, true);
            String storage = replace(ctx, C0180R.string.cer_misc_storage, "%1", used);
            tv3.setText(replace(storage, "%2", total));
        } else {
            tv3.setText(C0180R.string.cer_misc_unknown);
        }
        dlg.setTitle(C0180R.string.cer_menu_details);
        dlg.setIcon(android.R.drawable.ic_menu_info_details);
        dlg.setView(view);
        dlg.setButton(-2, ctx.getString(C0180R.string.cer_misc_close), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        dlg.show();
    }

    public static void showAboutDlg(Context ctx) {
        Resources res = ctx.getResources();
        String msg = res.getString(C0180R.string.cer_misc_about_info);
        String msg2 = replace(replace(msg, "%1", getAppVersionName(ctx)), "%2", Integer.toString(Calendar.getInstance().get(1)));
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        LayoutInflater inflator = LayoutInflater.from(ctx);
        View view = inflator.inflate(C0180R.layout.cer_about, (ViewGroup) null);
        TextView tv = (TextView) view.findViewById(C0180R.id.cer_about_view);
        tv.setText(Html.fromHtml(msg2));
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        builder.setView(view);
        builder.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                dialog.cancel();
            }
        });
        AlertDialog dlg = builder.show();
        dlg.setCanceledOnTouchOutside(true);
    }

    public static void showAlertDlg(Context ctx, int msgID, boolean finishActivity) {
        showAlertDlg(ctx, ctx.getResources().getString(msgID), finishActivity);
    }

    public static void showAlertDlg(final Context ctx, String msg, boolean finishActivity) {
        AlertDialog.Builder dlg = new AlertDialog.Builder(ctx);
        dlg.setTitle(C0180R.string.cer_app_name);
        dlg.setMessage(msg);
        dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                dialog.cancel();
            }
        });
        if (finishActivity) {
            dlg.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.cerience.reader.app.Utils.6
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    ((Activity) ctx).finish();
                }
            });
        }
        dlg.show();
    }

    public static void showFileDetailsDlg(final Context ctx, final FileItem fileItem) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        AlertDialog dlg = builder.create();
        LayoutInflater inflator = LayoutInflater.from(ctx);
        final View view = inflator.inflate(C0180R.layout.cer_file_details, (ViewGroup) null);
        TableLayout tl = (TableLayout) view.findViewById(C0180R.id.cer_prop_table);
        tl.setColumnShrinkable(1, true);
        ((TextView) view.findViewById(C0180R.id.cer_details_name)).setText(fileItem.getName(ctx));
        TextView tv = (TextView) view.findViewById(C0180R.id.cer_details_location);
        final Account account = AccountManager.getInstance(ctx).find(fileItem.getPath());
        if (account != null) {
            String str = account.getAccountName();
            if (account.getUserName() != null) {
                str = String.valueOf(str) + " (" + account.getUserName() + ")";
            }
            String path = account.getRemotePath(fileItem.getParent());
            if (!path.equalsIgnoreCase(Account.DIR_ROOT)) {
                str = String.valueOf(str) + path;
            }
            tv.setText(str);
        } else {
            tv.setText(fileItem.getParent());
        }
        new Thread(new Runnable() { // from class: com.cerience.reader.app.Utils.7
            @Override // java.lang.Runnable
            public void run() {
                Activity activity = (Activity) ctx;
                final View view2 = view;
                final FileItem fileItem2 = fileItem;
                final Account account2 = account;
                final Context context = ctx;
                activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.Utils.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String size;
                        TextView tv2 = (TextView) view2.findViewById(C0180R.id.cer_details_size);
                        if (fileItem2.isDirectory() && account2 != null) {
                            size = context.getString(C0180R.string.cer_misc_unknown);
                        } else {
                            size = fileItem2.getHumanReadableSize();
                        }
                        tv2.setText(size);
                    }
                });
            }
        }).start();
        ((TextView) view.findViewById(C0180R.id.cer_details_modified)).setText(fileItem.getDate());
        dlg.setTitle(C0180R.string.cer_menu_details);
        dlg.setIcon(android.R.drawable.ic_menu_info_details);
        dlg.setView(view);
        dlg.setButton(-2, ctx.getString(C0180R.string.cer_misc_close), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        dlg.show();
    }

    public static void showLookup(final Activity activity, String query) {
        Intent intent = new Intent("colordict.intent.action.SEARCH");
        intent.putExtra("EXTRA_QUERY", query);
        DisplayMetrics dm = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(dm);
        if (dm.widthPixels <= dm.heightPixels) {
            intent.putExtra("EXTRA_GRAVITY", 80);
            intent.putExtra("EXTRA_WIDTH", dm.widthPixels);
            intent.putExtra("EXTRA_HEIGHT", dm.heightPixels / 2);
        } else {
            intent.putExtra("EXTRA_GRAVITY", 5);
            intent.putExtra("EXTRA_WIDTH", dm.widthPixels / 2);
            intent.putExtra("EXTRA_HEIGHT", dm.heightPixels);
        }
        List<ResolveInfo> list = activity.getPackageManager().queryIntentActivities(intent, 65536);
        if (list != null && list.size() > 0) {
            activity.startActivity(intent);
            return;
        }
        AlertDialog.Builder dlg = new AlertDialog.Builder(activity);
        dlg.setTitle(C0180R.string.cer_app_name);
        if (isMarketAvailable(activity)) {
            dlg.setMessage(C0180R.string.cer_misc_colordict_prompt_install);
            dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.9
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=com.socialnmobile.colordict"));
                    intent2.addFlags(1074266112);
                    activity.startActivity(intent2);
                }
            });
            dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
        } else {
            dlg.setMessage(C0180R.string.cer_misc_colordict_not_installed);
            dlg.setNegativeButton(C0180R.string.cer_misc_ok, (DialogInterface.OnClickListener) null);
        }
        dlg.show();
    }

    public static void showPropertiesDlg(Context ctx, RenderState rs) {
        String str;
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        AlertDialog dlg = builder.create();
        LayoutInflater inflator = LayoutInflater.from(ctx);
        View view = inflator.inflate(C0180R.layout.cer_properties, (ViewGroup) null);
        TableLayout tl = (TableLayout) view.findViewById(C0180R.id.cer_prop_table);
        tl.setColumnShrinkable(1, true);
        File file = new File(rs.fileItem.getPath());
        TextView tv = (TextView) view.findViewById(C0180R.id.cer_prop_file);
        String str2 = file.getName();
        if (str2 != null) {
            tv.setText(str2);
        }
        TextView tv2 = (TextView) view.findViewById(C0180R.id.cer_prop_location);
        Account account = AccountManager.getInstance(ctx).find(rs.fileItem.getPath());
        if (account != null) {
            String str3 = account.getRemotePath(file.getParent());
            if (str3.equalsIgnoreCase(Account.DIR_ROOT)) {
                str = account.getAccountName();
            } else {
                str = String.valueOf(account.getAccountName()) + str3;
            }
        } else {
            str = file.getParent();
        }
        if (str != null) {
            tv2.setText(str);
        }
        TextView tv3 = (TextView) view.findViewById(C0180R.id.cer_prop_title);
        String str4 = rs.pdfRender.getTitle();
        if (str4 != null) {
            tv3.setText(str4);
        }
        TextView tv4 = (TextView) view.findViewById(C0180R.id.cer_prop_author);
        String str5 = rs.pdfRender.getAuthor();
        if (str5 != null) {
            tv4.setText(str5);
        }
        TextView tv5 = (TextView) view.findViewById(C0180R.id.cer_prop_subject);
        String str6 = rs.pdfRender.getSubject();
        if (str6 != null) {
            tv5.setText(str6);
        }
        TextView tv6 = (TextView) view.findViewById(C0180R.id.cer_prop_keywords);
        String str7 = rs.pdfRender.getKeywords();
        if (str7 != null) {
            tv6.setText(str7);
        }
        TextView tv7 = (TextView) view.findViewById(C0180R.id.cer_prop_modified);
        GregorianCalendar gc = rs.pdfRender.getModDate();
        if (gc != null) {
            Date date = new Date(gc.getTimeInMillis());
            tv7.setText(DateFormat.getDateTimeInstance(3, 2).format(date));
        }
        dlg.setTitle(C0180R.string.cer_menu_properties);
        dlg.setIcon(android.R.drawable.ic_dialog_info);
        dlg.setView(view);
        Resources res = ctx.getResources();
        dlg.setButton(-2, res.getString(C0180R.string.cer_misc_close), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        dlg.show();
    }

    public static void showWaitPageLoad(Context ctx) {
        Toast toast = Toast.makeText(ctx, C0180R.string.cer_wait_page_load, 0);
        toast.setGravity(17, 0, 0);
        toast.show();
    }

    public static String verifyURIScheme(String uri) {
        String uriLC = uri.toLowerCase();
        if (!uriLC.startsWith("http:") && !uriLC.startsWith("https:") && !uriLC.startsWith("mailto:") && !uriLC.startsWith("tel:")) {
            String newURI = null;
            if (uri.indexOf(58) == -1) {
                if (uri.indexOf(64) != -1) {
                    newURI = "mailto:" + uri;
                } else {
                    boolean phoneNum = true;
                    int len = uri.length();
                    for (int i = 0; i < len; i++) {
                        char c = uri.charAt(i);
                        if (!Character.isDigit(c) && c != ' ' && c != '-' && c != '.' && c != '(' && c != ')') {
                            phoneNum = false;
                            break;
                        }
                    }
                    if (phoneNum) {
                        newURI = "tel:" + uri;
                    } else {
                        newURI = "http://" + uri;
                    }
                }
            }
            return newURI;
        }
        return uri;
    }

    public static void setBrightness(Activity activity, int brightness) {
        Window w = activity.getWindow();
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.screenBrightness = brightness / 255.0f;
        w.setAttributes(lp);
    }

    public static void setKeepScreenOn(Activity activity, boolean keepScreenOn) {
        if (keepScreenOn) {
            activity.getWindow().addFlags(128);
        } else {
            activity.getWindow().clearFlags(128);
        }
    }

    public static void showRegisterDlg(final Context ctx) {
        AlertDialog.Builder dlg = new AlertDialog.Builder(ctx);
        LayoutInflater inflator = LayoutInflater.from(ctx);
        View view = inflator.inflate(C0180R.layout.cer_register, (ViewGroup) null);
        final EditText firstName = (EditText) view.findViewById(C0180R.id.cer_first_name_edit);
        final EditText lastName = (EditText) view.findViewById(C0180R.id.cer_last_name_edit);
        final EditText email = (EditText) view.findViewById(C0180R.id.cer_email_edit);
        dlg.setView(view);
        dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.Utils.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                if (firstName.getText().toString().length() == 0 || lastName.getText().toString().length() == 0 || email.getText().toString().length() == 0) {
                    Utils.showAlertDlg(ctx, C0180R.string.cer_err_complete_all_fields, false);
                } else {
                    ServiceRequest sr = new ServiceRequest();
                    sr.register(ctx, firstName.getText().toString(), lastName.getText().toString(), email.getText().toString());
                }
            }
        });
        dlg.setNegativeButton(C0180R.string.cer_misc_cancel, (DialogInterface.OnClickListener) null);
        dlg.show();
        firstName.postDelayed(new Runnable() { // from class: com.cerience.reader.app.Utils.12
            @Override // java.lang.Runnable
            public void run() {
                firstName.requestFocus();
                InputMethodManager imm = (InputMethodManager) ctx.getSystemService("input_method");
                imm.showSoftInput(firstName, 1);
            }
        }, 100L);
    }
}
