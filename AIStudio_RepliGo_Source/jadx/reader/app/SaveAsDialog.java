package com.cerience.reader.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.FragmentActivity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class SaveAsDialog extends AlertDialog {
    private Context ctx;
    private boolean ignoreDismiss;
    private Button pathBtn;
    private EditText renameEdit;

    protected SaveAsDialog(final Context context, final RenderView rv) {
        String path;
        super(context);
        this.ctx = context;
        Resources res = context.getResources();
        LayoutInflater inflator = LayoutInflater.from(context);
        View view = inflator.inflate(C0180R.layout.cer_save_as, (ViewGroup) null);
        this.pathBtn = (Button) view.findViewById(C0180R.id.cer_path_btn);
        String path2 = rv.getRenderState().fileItem.getPath();
        if (path2.startsWith(Device.getCachePath(this.ctx, null))) {
            path = Device.getStorageRoot();
        } else {
            path = path2.substring(0, path2.lastIndexOf(File.separatorChar));
        }
        this.pathBtn.setText(path);
        this.pathBtn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                final FilesFragment filesFragment = new FilesFragment();
                Bundle args = new Bundle();
                args.putInt(FilesFragment.ARG_FRAGMENT_ID, 2);
                args.putString(FilesFragment.ARG_CUR_DIR, SaveAsDialog.this.pathBtn.getText().toString());
                filesFragment.setArguments(args);
                filesFragment.show(((FragmentActivity) SaveAsDialog.this.ctx).getSupportFragmentManager(), FilesFragment.TAG_SELECT_FOLDER_DIALOG);
                filesFragment.setOnClickListener(new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        String dir;
                        if (which == -1 && (dir = filesFragment.getCurDir()) != null) {
                            SaveAsDialog.this.pathBtn.setText(dir);
                            SaveAsDialog.this.pathBtn.requestFocus();
                        }
                    }
                });
            }
        });
        this.renameEdit = (EditText) view.findViewById(C0180R.id.cer_rename_edit);
        this.renameEdit.setText(rv.getRenderState().docTitle);
        this.renameEdit.setSelection(0, rv.getRenderState().docTitle.lastIndexOf(46));
        setTitle(C0180R.string.cer_menu_save_as);
        setView(view);
        setButton(-1, res.getString(C0180R.string.cer_menu_save), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                final File src;
                String msg;
                String fileName = SaveAsDialog.this.renameEdit.getText().toString();
                if (fileName.length() <= 0) {
                    SaveAsDialog.this.ignoreDismiss = true;
                    Utils.showAlertDlg(SaveAsDialog.this.getContext(), C0180R.string.cer_err_invalid_file_name, false);
                    Handler handler = new Handler();
                    final RenderView renderView = rv;
                    handler.post(new Runnable() { // from class: com.cerience.reader.app.SaveAsDialog.2.4
                        @Override // java.lang.Runnable
                        public void run() {
                            SaveAsDialog.this.renameEdit.setText(renderView.getRenderState().docTitle);
                        }
                    });
                    return;
                }
                if (!fileName.toLowerCase().endsWith(FileFilterer.EXT_PDF)) {
                    fileName = String.valueOf(fileName) + FileFilterer.EXT_PDF;
                }
                if (rv.getRenderState().tempFile != null) {
                    src = rv.getRenderState().tempFile;
                } else {
                    src = new File(rv.getRenderState().fileItem.getPath());
                }
                final File dst = new File(SaveAsDialog.this.pathBtn.getText().toString(), fileName);
                if (dst.exists()) {
                    SaveAsDialog.this.ignoreDismiss = true;
                    final AlertDialog saveAsDlg = (AlertDialog) dialog;
                    final boolean readOnly = Device.isReadOnly(dst);
                    if (readOnly) {
                        msg = context.getResources().getString(C0180R.string.cer_err_read_only_file);
                    } else {
                        msg = Utils.replace(context, C0180R.string.cer_confirm_save_overwrite, "%1", dst.getName());
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle(C0180R.string.cer_app_name);
                    builder.setMessage(msg);
                    final RenderView renderView2 = rv;
                    builder.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.2.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton2) {
                            if (readOnly) {
                                SaveAsDialog.this.ignoreDismiss = true;
                                return;
                            }
                            InputMethodManager imm = (InputMethodManager) SaveAsDialog.this.getContext().getSystemService("input_method");
                            imm.hideSoftInputFromWindow(SaveAsDialog.this.renameEdit.getWindowToken(), 0);
                            renderView2.doSaveAs(src, dst);
                        }
                    });
                    builder.setNegativeButton(C0180R.string.cer_misc_cancel, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.2.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton2) {
                            SaveAsDialog.this.ignoreDismiss = true;
                        }
                    });
                    AlertDialog dlg = builder.create();
                    dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.cerience.reader.app.SaveAsDialog.2.3
                        @Override // android.content.DialogInterface.OnDismissListener
                        public void onDismiss(DialogInterface dialog2) {
                            saveAsDlg.dismiss();
                        }
                    });
                    dlg.show();
                    return;
                }
                InputMethodManager imm = (InputMethodManager) SaveAsDialog.this.getContext().getSystemService("input_method");
                imm.hideSoftInputFromWindow(SaveAsDialog.this.renameEdit.getWindowToken(), 0);
                try {
                    dst.createNewFile();
                    rv.doSaveAs(src, dst);
                } catch (Exception e) {
                    Utils.showAlertDlg(SaveAsDialog.this.getContext(), C0180R.string.cer_err_operation_failed, false);
                }
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SaveAsDialog.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                InputMethodManager imm = (InputMethodManager) SaveAsDialog.this.getContext().getSystemService("input_method");
                imm.hideSoftInputFromWindow(SaveAsDialog.this.renameEdit.getWindowToken(), 0);
            }
        });
        this.renameEdit.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.SaveAsDialog.4
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 66) {
                    return false;
                }
                Button btn = SaveAsDialog.this.getButton(-1);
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
        if (this.renameEdit != null) {
            this.renameEdit.postDelayed(new Runnable() { // from class: com.cerience.reader.app.SaveAsDialog.5
                @Override // java.lang.Runnable
                public void run() {
                    SaveAsDialog.this.renameEdit.requestFocus();
                    InputMethodManager imm = (InputMethodManager) SaveAsDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(SaveAsDialog.this.renameEdit, 1);
                }
            }, 100L);
        }
    }
}
