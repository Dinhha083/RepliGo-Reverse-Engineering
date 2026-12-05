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
public class PasswordDialog extends AlertDialog {

    /* JADX INFO: renamed from: et */
    private EditText f18et;

    protected PasswordDialog(Context context, final RenderView rv) {
        super(context);
        Resources res = context.getResources();
        LayoutInflater inflator = LayoutInflater.from(context);
        View view = inflator.inflate(C0180R.layout.cer_password, (ViewGroup) null);
        this.f18et = (EditText) view.findViewById(C0180R.id.cer_password_edit);
        setView(view);
        setButton(-1, res.getString(C0180R.string.cer_misc_ok), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.PasswordDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                rv.loadDoc(rv.getRenderState().fileItem.getPath(), PasswordDialog.this.f18et.getText().toString());
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.PasswordDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                rv.closeDoc(true);
            }
        });
        this.f18et.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.PasswordDialog.3
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == 1 && keyCode == 66) {
                    Button btn = PasswordDialog.this.getButton(-1);
                    if (btn == null) {
                        return true;
                    }
                    btn.performClick();
                    return true;
                }
                if (event.getAction() == 0 && keyCode == 4) {
                    Button btn2 = PasswordDialog.this.getButton(-2);
                    if (btn2 == null) {
                        return true;
                    }
                    btn2.performClick();
                    return true;
                }
                return false;
            }
        });
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        if (this.f18et != null) {
            this.f18et.postDelayed(new Runnable() { // from class: com.cerience.reader.app.PasswordDialog.4
                @Override // java.lang.Runnable
                public void run() {
                    PasswordDialog.this.f18et.requestFocus();
                    InputMethodManager imm = (InputMethodManager) PasswordDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(PasswordDialog.this.f18et, 1);
                }
            }, 100L);
        }
    }
}
