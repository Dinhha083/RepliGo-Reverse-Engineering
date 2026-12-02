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
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class GoToPageDialog extends AlertDialog {

    /* JADX INFO: renamed from: et */
    private EditText f12et;
    private boolean ignoreDismiss;

    protected GoToPageDialog(final Context context, final RenderView rv) {
        super(context);
        Resources res = context.getResources();
        LayoutInflater inflator = LayoutInflater.from(context);
        View view = inflator.inflate(C0180R.layout.cer_go_to_page, (ViewGroup) null);
        TextView tv = (TextView) view.findViewById(C0180R.id.cer_page_label);
        tv.setText(Utils.replace(tv.getText().toString(), "%1", Integer.toString(rv.getNumPages())));
        this.f12et = (EditText) view.findViewById(C0180R.id.cer_page_edit);
        this.f12et.setText(Integer.toString(rv.getPageNum()));
        this.f12et.selectAll();
        setTitle(C0180R.string.cer_menu_go_to_page);
        setView(view);
        setIcon(0);
        setButton(-1, res.getString(C0180R.string.cer_misc_ok), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.GoToPageDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                boolean invalidPageNum = false;
                try {
                    int newPageNum = Integer.parseInt(GoToPageDialog.this.f12et.getText().toString());
                    if (newPageNum >= 1 && newPageNum <= rv.getNumPages()) {
                        if (newPageNum != rv.getPageNum()) {
                            InputMethodManager imm = (InputMethodManager) GoToPageDialog.this.getContext().getSystemService("input_method");
                            imm.hideSoftInputFromWindow(GoToPageDialog.this.f12et.getWindowToken(), 0);
                            rv.gotoPage(newPageNum, null, true, true);
                        }
                    } else {
                        invalidPageNum = true;
                    }
                } catch (NumberFormatException e) {
                    invalidPageNum = true;
                }
                if (invalidPageNum) {
                    GoToPageDialog.this.ignoreDismiss = true;
                    Utils.showAlertDlg(context, C0180R.string.cer_err_invalid_page_num, false);
                }
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.GoToPageDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                InputMethodManager imm = (InputMethodManager) GoToPageDialog.this.getContext().getSystemService("input_method");
                imm.hideSoftInputFromWindow(GoToPageDialog.this.f12et.getWindowToken(), 0);
            }
        });
        this.f12et.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.GoToPageDialog.3
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 66) {
                    return false;
                }
                Button btn = GoToPageDialog.this.getButton(-1);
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
        if (this.f12et != null) {
            this.f12et.postDelayed(new Runnable() { // from class: com.cerience.reader.app.GoToPageDialog.4
                @Override // java.lang.Runnable
                public void run() {
                    GoToPageDialog.this.f12et.requestFocus();
                    InputMethodManager imm = (InputMethodManager) GoToPageDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(GoToPageDialog.this.f12et, 1);
                }
            }, 100L);
        }
    }
}
