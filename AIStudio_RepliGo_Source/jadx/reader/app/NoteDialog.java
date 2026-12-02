package com.cerience.reader.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

/* JADX INFO: loaded from: classes.dex */
public class NoteDialog extends AlertDialog {
    private EditText editText;
    private String initialNote;
    private boolean isNewNote;
    private OnNoteChangeListener listener;

    public interface OnNoteChangeListener {
        void onNoteChange(String str);
    }

    protected NoteDialog(Context context, String initialNoteA, boolean isNewNoteA, OnNoteChangeListener listenerA) {
        super(context);
        this.initialNote = initialNoteA;
        this.isNewNote = isNewNoteA;
        this.listener = listenerA;
        setTitle(C0180R.string.cer_menu_note);
        this.editText = new EditText(context);
        this.editText.setLayoutParams(new ViewGroup.LayoutParams(new ViewGroup.LayoutParams(-1, -1)));
        if (this.initialNote != null) {
            this.editText.setText(this.initialNote);
        }
        setView(this.editText, 8, 8, 8, 8);
        Resources res = context.getResources();
        setButton(-1, res.getString(C0180R.string.cer_misc_ok), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.NoteDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                String currentNote = NoteDialog.this.editText.getText().toString();
                if (NoteDialog.this.listener != null) {
                    if (NoteDialog.this.isNewNote || !currentNote.equals(NoteDialog.this.initialNote)) {
                        NoteDialog.this.listener.onNoteChange(currentNote);
                    }
                }
            }
        });
        setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.NoteDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                NoteDialog.this.cancel();
            }
        });
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        if (this.editText != null) {
            this.editText.postDelayed(new Runnable() { // from class: com.cerience.reader.app.NoteDialog.3
                @Override // java.lang.Runnable
                public void run() {
                    NoteDialog.this.editText.requestFocus();
                    InputMethodManager imm = (InputMethodManager) NoteDialog.this.getContext().getSystemService("input_method");
                    imm.showSoftInput(NoteDialog.this.editText, 1);
                }
            }, 100L);
        }
    }

    public String getNote() {
        return this.editText.getText().toString();
    }
}
