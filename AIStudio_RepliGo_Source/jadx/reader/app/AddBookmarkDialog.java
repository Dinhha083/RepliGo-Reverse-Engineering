package com.cerience.reader.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

/* JADX INFO: loaded from: classes.dex */
public class AddBookmarkDialog extends AlertDialog {

    /* JADX INFO: renamed from: et */
    private EditText f3et;
    private boolean ignoreDismiss;

    protected AddBookmarkDialog(final Context context, final RenderView rv) {
        super(context);
        Resources res = context.getResources();
        LayoutInflater inflator = LayoutInflater.from(context);
        View view = inflator.inflate(C0180R.layout.cer_add_bookmark, (ViewGroup) null);
        this.f3et = (EditText) view.findViewById(C0180R.id.cer_name_edit);
        this.f3et.setText(Utils.replace(context, C0180R.string.cer_misc_page_num, "%1", Integer.toString(rv.getPageNum())));
        this.f3et.selectAll();
        setTitle(C0180R.string.cer_menu_add_bookmark);
        setView(view);
        setIcon(0);
        setButton(-1, res.getString(C0180R.string.cer_misc_ok), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.AddBookmarkDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                String name = AddBookmarkDialog.this.f3et.getText().toString().trim();
                if (name.length() <= 0) {
                    AddBookmarkDialog.this.ignoreDismiss = true;
                    Utils.showAlertDlg(context, C0180R.string.cer_err_invalid_bookmark_name, false);
                    return;
                }
                RenderState rs = rv.getRenderState();
                if (rs.bookmarkInfo == null) {
                    rs.bookmarkInfo = new Bookmarks.BookmarkInfo(rs.fileItem.getPath(), rv.getNumPages());
                }
                int pageNum = rs.f22rc.getMostVisiblePage(null);
                int location = -1;
                for (int i = 0; i < rs.bookmarkInfo.pageNums.size(); i++) {
                    int pageNum2 = rs.bookmarkInfo.pageNums.elementAt(i).intValue();
                    if (pageNum < pageNum2) {
                        location = i;
                        break;
                    }
                }
                if (location >= 0) {
                    rs.bookmarkInfo.pageNums.insertElementAt(Integer.valueOf(pageNum), location);
                    rs.bookmarkInfo.names.insertElementAt(name, location);
                } else {
                    rs.bookmarkInfo.pageNums.add(Integer.valueOf(pageNum));
                    rs.bookmarkInfo.names.add(name);
                }
                Bookmarks.add(context, rs.bookmarkInfo);
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.AddBookmarkDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                InputMethodManager imm = (InputMethodManager) AddBookmarkDialog.this.getContext().getSystemService("input_method");
                imm.hideSoftInputFromWindow(AddBookmarkDialog.this.f3et.getWindowToken(), 0);
            }
        });
        this.f3et.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.AddBookmarkDialog.3
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 66) {
                    return false;
                }
                Button btn = AddBookmarkDialog.this.getButton(-1);
                if (btn == null) {
                    return true;
                }
                btn.performClick();
                return true;
            }
        });
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        if (this.ignoreDismiss) {
            this.ignoreDismiss = false;
        } else {
            super.dismiss();
        }
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        if (this.f3et != null) {
            this.f3et.postDelayed(new Runnable() { // from class: com.cerience.reader.app.AddBookmarkDialog.4
                @Override // java.lang.Runnable
                public void run() {
                    AddBookmarkDialog.this.f3et.requestFocus();
                    InputMethodManager imm = (InputMethodManager) AddBookmarkDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(AddBookmarkDialog.this.f3et, 1);
                }
            }, 100L);
        }
    }
}
