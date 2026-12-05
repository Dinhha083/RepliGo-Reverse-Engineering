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
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class RenameDialog extends AlertDialog {

    /* JADX INFO: renamed from: et */
    private EditText f19et;
    private boolean ignoreDismiss;

    protected RenameDialog(final Context context, final OperationListener operationListener, final FileItem fileItem) {
        super(context);
        Resources res = context.getResources();
        LayoutInflater inflator = LayoutInflater.from(context);
        View view = inflator.inflate(C0180R.layout.cer_rename, (ViewGroup) null);
        this.f19et = (EditText) view.findViewById(C0180R.id.cer_rename_edit);
        this.f19et.setText(fileItem.getName(context));
        if (fileItem.isFile()) {
            this.f19et.setSelection(0, fileItem.getName(context).lastIndexOf(46));
        } else {
            this.f19et.selectAll();
        }
        setView(view);
        setButton(-1, res.getString(C0180R.string.cer_misc_ok), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenameDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                String newName = RenameDialog.this.f19et.getText().toString().trim();
                String sanitizedName = Device.sanitizeFilename(newName);
                if (newName.length() == 0 || !newName.equalsIgnoreCase(sanitizedName)) {
                    RenameDialog.this.ignoreDismiss = true;
                    Utils.showAlertDlg(context, C0180R.string.cer_err_invalid_file_name, false);
                    return;
                }
                if (fileItem.isFile() && !newName.toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                    newName = String.valueOf(newName) + FileFilterer.EXT_PDF;
                }
                if (fileItem.isAccount()) {
                    operationListener.onFileRename(fileItem, newName);
                } else {
                    String newPath = String.valueOf(fileItem.getParent()) + File.separator + newName;
                    operationListener.onFileRename(fileItem, newPath);
                }
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.RenameDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                InputMethodManager imm = (InputMethodManager) RenameDialog.this.getContext().getSystemService("input_method");
                imm.hideSoftInputFromWindow(RenameDialog.this.f19et.getWindowToken(), 0);
            }
        });
        this.f19et.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.RenameDialog.3
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 66) {
                    return false;
                }
                Button btn = RenameDialog.this.getButton(-1);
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
        if (this.f19et != null) {
            this.f19et.postDelayed(new Runnable() { // from class: com.cerience.reader.app.RenameDialog.4
                @Override // java.lang.Runnable
                public void run() {
                    RenameDialog.this.f19et.requestFocus();
                    InputMethodManager imm = (InputMethodManager) RenameDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(RenameDialog.this.f19et, 1);
                }
            }, 100L);
        }
    }
}
