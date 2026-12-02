package com.cerience.reader.app;

import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.FragmentActivity;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewParent;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import com.google.android.gms.plus.PlusShare;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class RenderScreen extends FragmentActivity {

    /* JADX INFO: renamed from: rv */
    private RenderView f20rv;

    private void handleMenu(int id) {
        RenderState rs = this.f20rv.getRenderState();
        switch (id) {
            case android.R.id.home:
                this.f20rv.backPressed();
                break;
            case C0180R.id.cer_menu_cab_done /* 2131165212 */:
                this.f20rv.onActionModeDone();
                break;
            case C0180R.id.cer_menu_color /* 2131165293 */:
                this.f20rv.showColorPicker(1);
                break;
            case C0180R.id.cer_menu_note /* 2131165294 */:
                this.f20rv.showNoteDialog();
                break;
            case C0180R.id.cer_menu_delete /* 2131165295 */:
                this.f20rv.showAnnotDeleteDialog();
                break;
            case C0180R.id.cer_menu_share /* 2131165296 */:
                Uri uri = getUriForPrintingAndSharing();
                if (uri != null) {
                    startActivity(Intent.createChooser(Utils.createShareIntent(this, rs.docTitle, uri), null));
                }
                break;
            case C0180R.id.cer_menu_settings /* 2131165305 */:
                showSettings();
                break;
            case C0180R.id.cer_menu_undo /* 2131165306 */:
                this.f20rv.undoEdit();
                break;
            case C0180R.id.cer_menu_thickness /* 2131165307 */:
                this.f20rv.showThicknessPicker();
                break;
            case C0180R.id.cer_menu_open /* 2131165309 */:
                if (rs.pdfRender.getAnnotList().hasModifiedAnnots()) {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_save_to_continue, false);
                } else {
                    final FilesFragment filesFragment = new FilesFragment();
                    Bundle args = new Bundle();
                    args.putInt(FilesFragment.ARG_FRAGMENT_ID, 2);
                    args.putString(FilesFragment.ARG_CUR_DIR, Prefs.getCurrentDeviceDirectory(this));
                    filesFragment.setArguments(args);
                    filesFragment.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.cerience.reader.app.RenderScreen.1
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> parent, View v, int position, long id2) {
                            FileItem fileItem = (FileItem) parent.getItemAtPosition(position);
                            if (fileItem.isFile()) {
                                filesFragment.dismiss();
                                File file = fileItem.getFile();
                                Intent intent = new Intent("android.intent.action.VIEW", Uri.fromFile(file), RenderScreen.this, RenderScreen.class);
                                intent.putExtra("fileItem", fileItem.toString());
                                RenderScreen.this.onNewIntent(intent);
                            }
                        }
                    });
                    filesFragment.show(getSupportFragmentManager(), FilesFragment.TAG_OPEN_FILE_DIALOG);
                }
                break;
            case C0180R.id.cer_menu_save /* 2131165310 */:
                this.f20rv.doSave();
                break;
            case C0180R.id.cer_menu_save_as /* 2131165311 */:
                showSaveAs(false, false);
                break;
            case C0180R.id.cer_menu_print /* 2131165312 */:
                if (rs.pdfRender.okToPrint()) {
                    Uri uri2 = getUriForPrintingAndSharing();
                    if (uri2 != null) {
                        Intent intent = new Intent(this, (Class<?>) PrintDialog.class);
                        intent.setDataAndType(uri2, "application/pdf");
                        intent.putExtra(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_TITLE, rs.docTitle);
                        startActivity(intent);
                    }
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_print, false);
                }
                break;
            case C0180R.id.cer_menu_properties /* 2131165313 */:
                if (rs != null && rs.docLoaded) {
                    Utils.showPropertiesDlg(this, rs);
                } else {
                    Utils.showWaitPageLoad(this);
                }
                break;
            case C0180R.id.cer_menu_view /* 2131165314 */:
                this.f20rv.showViewPopup();
                break;
            case C0180R.id.cer_menu_bookmarks /* 2131165315 */:
                this.f20rv.showBookmarksPopup();
                break;
            case C0180R.id.cer_menu_comments /* 2131165316 */:
                this.f20rv.showCommentsPopup();
                break;
            case C0180R.id.cer_menu_search /* 2131165317 */:
                this.f20rv.showSearchPopup();
                break;
            case C0180R.id.cer_menu_zoom_fit_page /* 2131165319 */:
                this.f20rv.performZoom(0);
                break;
            case C0180R.id.cer_menu_zoom_fit_width /* 2131165320 */:
                this.f20rv.performZoom(1);
                break;
            case C0180R.id.cer_menu_zoom_25 /* 2131165321 */:
                this.f20rv.performZoom(2500);
                break;
            case C0180R.id.cer_menu_zoom_50 /* 2131165322 */:
                this.f20rv.performZoom(5000);
                break;
            case C0180R.id.cer_menu_zoom_66 /* 2131165323 */:
                this.f20rv.performZoom(6600);
                break;
            case C0180R.id.cer_menu_zoom_75 /* 2131165324 */:
                this.f20rv.performZoom(7500);
                break;
            case C0180R.id.cer_menu_zoom_90 /* 2131165325 */:
                this.f20rv.performZoom(9000);
                break;
            case C0180R.id.cer_menu_zoom_100 /* 2131165326 */:
                this.f20rv.performZoom(10000);
                break;
            case C0180R.id.cer_menu_zoom_125 /* 2131165327 */:
                this.f20rv.performZoom(12500);
                break;
            case C0180R.id.cer_menu_zoom_150 /* 2131165328 */:
                this.f20rv.performZoom(15000);
                break;
            case C0180R.id.cer_menu_zoom_200 /* 2131165329 */:
                this.f20rv.performZoom(20000);
                break;
            case C0180R.id.cer_menu_zoom_300 /* 2131165330 */:
                this.f20rv.performZoom(30000);
                break;
            case C0180R.id.cer_menu_zoom_400 /* 2131165331 */:
                this.f20rv.performZoom(40000);
                break;
            case C0180R.id.cer_menu_add_bookmark /* 2131165332 */:
                AddBookmarkDialog addBookmarkDlg = new AddBookmarkDialog(this, this.f20rv);
                addBookmarkDlg.show();
                break;
            case C0180R.id.cer_menu_remove_bookmark /* 2131165333 */:
                int pageNum = rs.f22rc.getMostVisiblePage(null);
                for (int i = 0; i < rs.bookmarkInfo.pageNums.size(); i++) {
                    int pageNum2 = rs.bookmarkInfo.pageNums.elementAt(i).intValue();
                    if (pageNum == pageNum2) {
                        rs.bookmarkInfo.pageNums.remove(i);
                        rs.bookmarkInfo.names.remove(i);
                        Bookmarks.add(this, rs.bookmarkInfo);
                    }
                    break;
                }
                break;
            case C0180R.id.cer_menu_go_to_page /* 2131165334 */:
                GoToPageDialog goToPageDlg = new GoToPageDialog(this, this.f20rv);
                goToPageDlg.show();
                break;
            case C0180R.id.cer_menu_read_aloud /* 2131165335 */:
                this.f20rv.showOverlayBars(false);
                this.f20rv.ttsHelper.start();
                break;
            case C0180R.id.cer_menu_rotate_left /* 2131165337 */:
                this.f20rv.rotate(-90);
                break;
            case C0180R.id.cer_menu_rotate_right /* 2131165338 */:
                this.f20rv.rotate(90);
                break;
            case C0180R.id.cer_menu_rotate_180 /* 2131165339 */:
                this.f20rv.rotate(180);
                break;
            case C0180R.id.cer_menu_select_all /* 2131165340 */:
                this.f20rv.selectAll();
                break;
            case C0180R.id.cer_menu_fill_color /* 2131165341 */:
                this.f20rv.showColorPicker(2);
                break;
            case C0180R.id.cer_menu_font_size /* 2131165342 */:
                this.f20rv.showFontSizePicker();
                break;
            case C0180R.id.cer_menu_copy /* 2131165343 */:
                if (rs.pdfRender.okToExtractText()) {
                    this.f20rv.copySelection();
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_copy, false);
                }
                this.f20rv.finishActionMode();
                break;
            case C0180R.id.cer_menu_highlight /* 2131165344 */:
            case C0180R.id.cer_menu_underline /* 2131165345 */:
            case C0180R.id.cer_menu_crossout /* 2131165346 */:
                if (id == C0180R.id.cer_menu_crossout) {
                    this.f20rv.setSelectionTool(3);
                } else if (id == C0180R.id.cer_menu_highlight) {
                    this.f20rv.setSelectionTool(1);
                } else {
                    this.f20rv.setSelectionTool(2);
                }
                this.f20rv.finishActionMode();
                break;
            case C0180R.id.cer_menu_sticky_note /* 2131165347 */:
                if (rs.pdfRender.allowAnnotationEdits()) {
                    this.f20rv.addAnnotation(1, getResources().getString(C0180R.string.cer_menu_sticky_note));
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_comments, false);
                }
                this.f20rv.finishActionMode();
                break;
            case C0180R.id.cer_menu_share_text /* 2131165348 */:
                if (rs.pdfRender.okToExtractText()) {
                    Intent intent2 = new Intent("android.intent.action.SEND");
                    intent2.setType("text/plain");
                    intent2.putExtra("android.intent.extra.TEXT", this.f20rv.getSelectedText());
                    startActivity(Intent.createChooser(intent2, null));
                    this.f20rv.finishActionMode();
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_copy, false);
                }
                break;
            case C0180R.id.cer_menu_lookup /* 2131165349 */:
                if (rs.pdfRender.okToExtractText()) {
                    Utils.showLookup(this, this.f20rv.getSelectedText());
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_copy, false);
                }
                break;
            case C0180R.id.cer_menu_web_search /* 2131165350 */:
                if (rs.pdfRender.okToExtractText()) {
                    Intent intent3 = new Intent("android.intent.action.WEB_SEARCH");
                    intent3.putExtra("query", this.f20rv.getSelectedText());
                    startActivity(Intent.createChooser(intent3, null));
                    this.f20rv.finishActionMode();
                } else {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_security_copy, false);
                }
                break;
        }
    }

    private File copyToTempFile(Uri uri, String title) throws IOException {
        ContentResolver cr = getContentResolver();
        InputStream is = cr.openInputStream(uri);
        File tempFile = Device.getTempFile(this, title);
        FileOutputStream fos = new FileOutputStream(tempFile);
        byte[] buff = new byte[16384];
        while (true) {
            int len = is.read(buff);
            if (len != -1) {
                fos.write(buff, 0, len);
            } else {
                fos.close();
                is.close();
                return tempFile;
            }
        }
    }

    private Uri getUriForPrintingAndSharing() {
        this.f20rv.autoSaveIfPreferredAndPossible();
        RenderState rs = this.f20rv.getRenderState();
        Uri uri = Uri.fromFile(new File(rs.fileItem.getPath()));
        if (rs.tempFile != null) {
            String state = Environment.getExternalStorageState();
            if ("mounted".equals(state)) {
                try {
                    File tempFile = copyToTempFile(uri, rs.docTitle);
                    this.f20rv.saveModifiedAnnots(tempFile.getPath(), true, false);
                    return Uri.fromFile(tempFile);
                } catch (Exception e) {
                    Utils.showAlertDlg((Context) this, C0180R.string.cer_err_operation_failed, false);
                    return null;
                }
            }
            Utils.showAlertDlg((Context) this, C0180R.string.cer_err_external_storage_required, false);
            return null;
        }
        if (rs.pdfRender.getAnnotList().hasModifiedAnnots()) {
            Utils.showAlertDlg((Context) this, C0180R.string.cer_save_to_continue, false);
            return null;
        }
        return uri;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 10002) {
            this.f20rv.updateLayout();
            this.f20rv.updateAnnotAuthor();
            Utils.handleStatusBarVisibility(this);
            Utils.setKeepScreenOn(this, Prefs.getKeepScreenOn(this));
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        this.f20rv.backPressed();
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (this.f20rv != null) {
            RenderState rs = this.f20rv.getRenderState();
            if (rs != null && rs.f22rc != null) {
                DisplayMetrics dm = new DisplayMetrics();
                getWindowManager().getDefaultDisplay().getMetrics(dm);
                rs.f22rc.updateDisplaySize(dm.widthPixels, dm.heightPixels);
            }
            this.f20rv.selector.onConfigurationChanged(newConfig);
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        ViewParent frame;
        super.onCreate(savedInstanceState);
        Utils.handleStatusBarVisibility(this);
        Utils.setKeepScreenOn(this, Prefs.getKeepScreenOn(this));
        setContentView(C0180R.layout.cer_render);
        this.f20rv = (RenderView) findViewById(C0180R.id.cer_render_view);
        this.f20rv.setActionBarHelper(new ActionBarHelper(this));
        String[] libNames = getPackageManager().getSystemSharedLibraryNames();
        for (String str : libNames) {
            if (str.equalsIgnoreCase("com.samsung.device")) {
                ViewParent parent = this.f20rv.getParent();
                if (parent != null && (frame = parent.getParent()) != null && (frame instanceof FrameLayout)) {
                    ((FrameLayout) frame).setForeground(null);
                    break;
                } else {
                    break;
                    break;
                    break;
                }
            }
        }
        OverlayBars overlayBars = (OverlayBars) findViewById(C0180R.id.cer_overlay_bars);
        this.f20rv.setOverlayBars(overlayBars);
        Toolbar toolbar = (Toolbar) findViewById(C0180R.id.cer_toolbar);
        this.f20rv.setToolbar(toolbar);
        onNewIntent(getIntent());
        Thread.currentThread().setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.cerience.reader.app.RenderScreen.2
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread arg0, Throwable arg1) {
                System.out.println("terminating!");
                arg1.printStackTrace();
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(C0180R.menu.cer_render, menu);
        return true;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        RenderState rs = this.f20rv.getRenderState();
        if (rs != null && rs.docLoaded) {
            if (this.f20rv.ttsHelper.isActive(false)) {
                return super.onKeyUp(keyCode, event);
            }
            if (this.f20rv.selector.isEditing()) {
                if (this.f20rv.onKeyUp(keyCode, event)) {
                    return true;
                }
                return super.onKeyUp(keyCode, event);
            }
            if (keyCode == 30) {
                this.f20rv.showBookmarksPopup();
            } else if (keyCode == 34 || keyCode == 84) {
                this.f20rv.showSearchPopup();
            } else if (keyCode == 35) {
                if (this.f20rv.getNumPages() > 1) {
                    handleMenu(C0180R.id.cer_menu_go_to_page);
                }
            } else if (keyCode == 37) {
                this.f20rv.zoomIn();
            } else if (keyCode == 43) {
                this.f20rv.zoomOut();
            } else if (keyCode == 42) {
                int numPages = this.f20rv.getNumPages();
                int curPage = this.f20rv.getPageNum();
                if (curPage < numPages) {
                    this.f20rv.gotoPage(curPage + 1, null, true, true);
                }
            } else if (keyCode == 44) {
                int curPage2 = this.f20rv.getPageNum();
                if (curPage2 > 1) {
                    this.f20rv.gotoPage(curPage2 - 1, null, true, true);
                }
            } else if (keyCode == 46) {
                this.f20rv.setReadMode(this.f20rv.isReadingView() ? false : true);
            } else if (keyCode == 51) {
                if (this.f20rv.isReadingView()) {
                    this.f20rv.setReadMode(false);
                }
                this.f20rv.performZoom(0);
            }
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        int layout;
        FileItem fileItem;
        boolean docLoaded = false;
        if (this.f20rv.getRenderState() != null && (docLoaded = this.f20rv.getRenderState().docLoaded)) {
            this.f20rv.closeDocWithSave(false);
        }
        setIntent(intent);
        String docTitle = null;
        String pathName = null;
        File tempFile = null;
        Uri uri = intent.getData();
        if (uri != null) {
            String scheme = intent.getScheme();
            String lastPathSegment = uri.getLastPathSegment();
            if (scheme.equalsIgnoreCase("content")) {
                if (lastPathSegment != null) {
                    if (lastPathSegment.toLowerCase().startsWith("file://")) {
                        pathName = lastPathSegment.substring(7);
                        docTitle = pathName.substring(pathName.lastIndexOf(File.separatorChar) + 1);
                    } else if (lastPathSegment.toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                        File file = new File(lastPathSegment);
                        if (file.exists()) {
                            pathName = lastPathSegment;
                            docTitle = pathName.substring(pathName.lastIndexOf(File.separatorChar) + 1);
                        }
                    }
                }
                if (docTitle == null) {
                    docTitle = NameHelper.getName(this, uri);
                    try {
                        tempFile = copyToTempFile(uri, docTitle);
                        pathName = tempFile.getAbsolutePath();
                    } catch (Exception e) {
                        Utils.showAlertDlg((Context) this, C0180R.string.cer_err_open_file, true);
                        return;
                    }
                }
            } else if (scheme.equalsIgnoreCase("file")) {
                pathName = uri.getPath();
                docTitle = lastPathSegment;
            }
        }
        String title = getResources().getString(C0180R.string.cer_app_name);
        if (docTitle != null) {
            title = docTitle;
        }
        setTitle(title);
        if (Prefs.getPageNavigation(this).equalsIgnoreCase("cont")) {
            layout = 131073;
        } else if (Prefs.getPageNavigation(this).equalsIgnoreCase("horz")) {
            layout = 65538;
        } else {
            layout = 131074;
        }
        String password = intent.getStringExtra("password");
        String str = intent.getStringExtra("fileItem");
        if (str != null) {
            fileItem = new FileItem(str);
        } else {
            fileItem = new FileItem(new File(pathName));
        }
        this.f20rv.initView(uri, fileItem, docTitle, password, tempFile, 0, layout, true);
        if (docLoaded) {
            this.f20rv.invalidate();
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        if (this.f20rv != null) {
            this.f20rv.ttsHelper.cancel();
        }
        super.onPause();
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem item;
        MenuItem menuItem;
        if (ActionBarHelper.isSystemMenuButtonAvailable()) {
            this.f20rv.finishActionMode();
        }
        Vector<ActionBarHelper.ActionMenuItem> items = ActionBarHelper.getActionMenuItems(this, C0180R.menu.cer_render, false);
        for (ActionBarHelper.ActionMenuItem actionItem : items) {
            if (actionItem.getShownAsAction() && (menuItem = menu.findItem(actionItem.getItemId())) != null) {
                menuItem.setVisible(false);
            }
        }
        MenuItem item2 = menu.findItem(C0180R.id.cer_menu_save);
        if (item2 != null) {
            item2.setEnabled(this.f20rv.canSave(false));
        }
        if (this.f20rv.isReadingView()) {
            MenuItem item3 = menu.findItem(C0180R.id.cer_menu_zoom_fit_page);
            if (item3 != null) {
                item3.setVisible(false);
            }
            MenuItem item4 = menu.findItem(C0180R.id.cer_menu_zoom_fit_width);
            if (item4 != null) {
                item4.setVisible(false);
            }
            MenuItem item5 = menu.findItem(C0180R.id.cer_menu_rotate);
            if (item5 != null) {
                item5.setEnabled(false);
            }
        }
        boolean found = false;
        RenderState rs = this.f20rv.getRenderState();
        int pageNum = rs.f22rc.getMostVisiblePage(null);
        if (rs.bookmarkInfo != null) {
            Enumeration<Integer> e = rs.bookmarkInfo.pageNums.elements();
            while (e.hasMoreElements()) {
                Integer pageNum2 = e.nextElement();
                if (pageNum == pageNum2.intValue()) {
                    found = true;
                    break;
                }
            }
        }
        MenuItem item6 = menu.findItem(C0180R.id.cer_menu_add_bookmark);
        if (item6 != null) {
            item6.setVisible(!found);
        }
        MenuItem item7 = menu.findItem(C0180R.id.cer_menu_remove_bookmark);
        if (item7 != null) {
            item7.setVisible(found);
        }
        MenuItem item8 = menu.findItem(C0180R.id.cer_menu_go_to_page);
        if (item8 != null) {
            item8.setEnabled(this.f20rv.getNumPages() > 1);
        }
        if (Utils.isNook() && (item = menu.findItem(C0180R.id.cer_menu_read_aloud)) != null) {
            item.setVisible(false);
        }
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        handleMenu(id);
        return true;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Utils.setBrightness(this, Prefs.getBrightness(this));
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence title) {
        super.setTitle("  " + ((Object) title));
    }

    public void showSettings() {
        Intent intent = new Intent(this, (Class<?>) SettingsScreen.class);
        intent.putExtra(SettingsScreen.EXTRA_GENERAL_SETTINGS, true);
        startActivityForResult(intent, 10002);
    }

    public void showSaveAs(boolean closeDoc, final boolean exit) {
        SaveAsDialog dlg = new SaveAsDialog(this, this.f20rv);
        if (closeDoc) {
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.cerience.reader.app.RenderScreen.3
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    RenderScreen.this.f20rv.closeDoc(exit);
                }
            });
        }
        dlg.show();
    }

    public void updateSiblingViews(boolean invalidateOnly) {
        OverlayBars overlayBars;
        if (this.f20rv != null && this.f20rv.getRenderState() != null && this.f20rv.getRenderState().docLoaded && (overlayBars = (OverlayBars) findViewById(C0180R.id.cer_overlay_bars)) != null) {
            overlayBars.updateViews(invalidateOnly);
        }
    }
}
