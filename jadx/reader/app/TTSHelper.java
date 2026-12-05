package com.cerience.reader.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Point;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import com.cerience.reader.blocker.ObjRange;
import com.cerience.reader.blocker.PageRect;
import com.cerience.reader.render.XYRect;
import com.dropbox.client2.android.AuthActivity;
import java.util.HashMap;
import java.util.Locale;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class TTSHelper implements TextToSpeech.OnInitListener, TextToSpeech.OnUtteranceCompletedListener {
    private boolean active;
    private int highlightColor;
    private ObjRange objRange;
    private int orientation;
    private boolean orientationLocked;
    private String pageText;
    private RenderView renderView;
    private String selectedText;
    private SentenceBreaker sentenceBreaker;
    private TextToSpeech textToSpeech;
    private Toast toast;

    public TTSHelper(RenderView renderViewA) {
        this.renderView = renderViewA;
        this.highlightColor = this.renderView.getContext().getResources().getColor(C0180R.color.cer_tts_highlight);
    }

    public boolean cancel() {
        synchronized (this) {
            if (!this.active) {
                return false;
            }
            this.active = false;
            if (this.toast != null) {
                this.toast.cancel();
                this.toast = null;
            }
            if (this.textToSpeech != null) {
                this.textToSpeech.stop();
                this.textToSpeech.shutdown();
                this.textToSpeech = null;
            }
            if (this.orientationLocked) {
                ((Activity) this.renderView.getContext()).setRequestedOrientation(this.orientation);
                this.orientationLocked = false;
            }
            Activity activity = (Activity) this.renderView.getContext();
            Utils.setKeepScreenOn(activity, Prefs.getKeepScreenOn(activity));
            this.objRange = null;
            this.pageText = null;
            if (this.selectedText != null) {
                this.renderView.startActionMode();
                this.selectedText = null;
            }
            if (!Prefs.getCommentingTools(this.renderView.getContext()).equals("hidden") && Prefs.getToolbarPinned(this.renderView.getContext())) {
                this.renderView.getToolbar().show(true);
            }
            this.renderView.postInvalidate();
            return true;
        }
    }

    public int getHightlightColor() {
        return this.highlightColor;
    }

    public ObjRange getObjRange() {
        if (this.active) {
            return this.objRange;
        }
        return null;
    }

    public boolean isActive(boolean showToast) {
        if (!this.active) {
            return false;
        }
        if (!showToast) {
            return true;
        }
        if (this.toast == null) {
            this.toast = Toast.makeText(this.renderView.getContext(), this.renderView.getContext().getResources().getString(C0180R.string.cer_misc_cancel_read_aloud), 1);
            this.toast.setGravity(16, 0, 0);
        }
        this.toast.show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isVisible(int pos) {
        ObjRange range = new ObjRange(pos, pos);
        PageRect pageRect = this.renderView.getRenderState().pdfRender.getPageRectFromObjRange(range, false, this.renderView.isReadingView(), this.renderView.getPageNum());
        if (pageRect == null || pageRect.rects.size() <= 0) {
            return false;
        }
        XYRect userRect = pageRect.rects.firstElement();
        Point screenPt = this.renderView.getScreenPoint(this.renderView.getPageNum(), userRect.f166x + (userRect.width / 2), userRect.f167y + (userRect.height / 2));
        return screenPt.x >= 0 && screenPt.x <= this.renderView.getWidth() && screenPt.y >= 0 && screenPt.y <= this.renderView.getHeight();
    }

    @Override // android.speech.tts.TextToSpeech.OnInitListener
    public void onInit(int status) {
        if (status == 0) {
            final Activity activity = (Activity) this.renderView.getContext();
            Locale locale = Prefs.getReadAloudLang(activity);
            int langAvail = this.textToSpeech.isLanguageAvailable(locale);
            if (langAvail == 0 || langAvail == 1 || langAvail == 2) {
                this.active = true;
                this.textToSpeech.setOnUtteranceCompletedListener(this);
                this.textToSpeech.setLanguage(Prefs.getReadAloudLang(activity));
                Utils.setKeepScreenOn(activity, true);
                this.orientation = activity.getRequestedOrientation();
                int curOrientation = activity.getResources().getConfiguration().orientation;
                if (curOrientation == 2) {
                    activity.setRequestedOrientation(0);
                    this.orientationLocked = true;
                } else if (curOrientation == 1) {
                    activity.setRequestedOrientation(1);
                    this.orientationLocked = true;
                }
                if (this.renderView.getRenderState().pageBlocked) {
                    next();
                    return;
                }
                return;
            }
            if (langAvail == -1) {
                AlertDialog.Builder dlg = new AlertDialog.Builder(activity);
                dlg.setTitle(C0180R.string.cer_app_name);
                dlg.setMessage(C0180R.string.cer_err_read_aloud_lang_install);
                dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.TTSHelper.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        Intent intent = new Intent();
                        intent.setAction("android.speech.tts.engine.INSTALL_TTS_DATA");
                        activity.startActivity(intent);
                    }
                });
                dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
                dlg.show();
                return;
            }
            Utils.showAlertDlg((Context) activity, C0180R.string.cer_err_read_aloud_error, false);
        }
    }

    @Override // android.speech.tts.TextToSpeech.OnUtteranceCompletedListener
    public void onUtteranceCompleted(String utteranceId) {
        if (this.active) {
            next();
        }
    }

    public void next() {
        ((Activity) this.renderView.getContext()).runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.TTSHelper.2
            @Override // java.lang.Runnable
            public void run() {
                synchronized (TTSHelper.this) {
                    if (TTSHelper.this.active) {
                        if (TTSHelper.this.selectedText == null) {
                            TTSHelper.this.selectedText = TTSHelper.this.renderView.getSelectedText();
                            if (TTSHelper.this.selectedText != null) {
                                TTSHelper.this.renderView.finishActionMode();
                                HashMap<String, String> params = new HashMap<>();
                                params.put("utteranceId", AuthActivity.EXTRA_UID);
                                TTSHelper.this.textToSpeech.speak(TTSHelper.this.selectedText, 0, params);
                                return;
                            }
                            if (TTSHelper.this.objRange != null) {
                                TTSHelper.this.objRange.start = TTSHelper.this.objRange.end + 1;
                            } else {
                                TTSHelper.this.pageText = TTSHelper.this.renderView.getRenderState().pdfRender.getPageText(TTSHelper.this.renderView.getPageNum());
                                TTSHelper.this.sentenceBreaker = TTSHelper.this.new SentenceBreaker(TTSHelper.this.pageText);
                                TTSHelper.this.objRange = new ObjRange(0, 0);
                                if (TTSHelper.this.renderView.isReadingView()) {
                                    while (TTSHelper.this.objRange.start != -1 && !TTSHelper.this.isVisible(TTSHelper.this.objRange.start)) {
                                        TTSHelper.this.objRange.start = TTSHelper.this.sentenceBreaker.next();
                                    }
                                }
                            }
                            ObjRange objRange = TTSHelper.this.objRange;
                            int next = TTSHelper.this.sentenceBreaker.next();
                            objRange.end = next;
                            if (next != -1) {
                                String text = TTSHelper.this.pageText.substring(TTSHelper.this.objRange.start, TTSHelper.this.objRange.end);
                                TTSHelper.this.objRange.end--;
                                TTSHelper.this.renderView.gotoLocation(TTSHelper.this.renderView.getPageNum(), 3, null, 0, false);
                                HashMap<String, String> params2 = new HashMap<>();
                                params2.put("utteranceId", AuthActivity.EXTRA_UID);
                                TTSHelper.this.textToSpeech.speak(text, 0, params2);
                            } else {
                                TTSHelper.this.objRange = null;
                                if (TTSHelper.this.renderView.getPageNum() < TTSHelper.this.renderView.getNumPages()) {
                                    TTSHelper.this.renderView.gotoPage(TTSHelper.this.renderView.getPageNum() + 1, null, true, true);
                                } else {
                                    TTSHelper.this.cancel();
                                }
                            }
                        } else {
                            TTSHelper.this.cancel();
                        }
                    }
                }
            }
        });
    }

    public void start() {
        this.renderView.getToolbar().show(false);
        if (this.textToSpeech == null) {
            this.textToSpeech = new TextToSpeech(this.renderView.getContext(), this);
        } else {
            onInit(0);
        }
    }

    private class SentenceBreaker {
        private int len;
        private int pos;
        private String text;

        public SentenceBreaker(String textA) {
            this.text = textA;
            this.len = this.text.length();
        }

        public int next() {
            int index = this.len;
            while (this.pos < index && (this.text.charAt(this.pos) == ' ' || this.text.charAt(this.pos) == '\n')) {
                this.pos++;
            }
            if (this.pos == index) {
                return -1;
            }
            int temp = this.text.indexOf(". ", this.pos);
            if (temp != -1 && temp < index) {
                index = temp + 1;
            }
            int temp2 = this.text.indexOf("? ", this.pos);
            if (temp2 != -1 && temp2 < index) {
                index = temp2 + 1;
            }
            int temp3 = this.text.indexOf("! ", this.pos);
            if (temp3 != -1 && temp3 < index) {
                index = temp3 + 1;
            }
            int temp4 = this.text.indexOf(IOUtils.LINE_SEPARATOR_UNIX, this.pos);
            if (temp4 != -1 && temp4 < index) {
                index = temp4;
            }
            this.pos = index;
            return this.pos;
        }
    }
}
