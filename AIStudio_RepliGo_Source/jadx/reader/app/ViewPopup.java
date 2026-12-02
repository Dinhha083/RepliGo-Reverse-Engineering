package com.cerience.reader.app;

import android.app.Activity;
import android.graphics.RectF;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.ToggleButton;
import com.cerience.reader.render.ColorMode;

/* JADX INFO: loaded from: classes.dex */
public class ViewPopup extends ActionBarPopup {
    private ToggleButton nightButton;
    private ToggleButton normalButton;
    private ToggleButton sepiaButton;

    public ViewPopup(Activity activityA, RenderView renderViewA) {
        super(activityA, renderViewA);
        LayoutInflater inflater = LayoutInflater.from(activityA);
        View view = inflater.inflate(C0180R.layout.cer_view, (ViewGroup) null);
        setContentView(view);
        RadioGroup displayGroup = (RadioGroup) view.findViewById(C0180R.id.cer_display);
        displayGroup.check(this.renderView.isReadingView() ? C0180R.id.cer_btn_reflowed_text : C0180R.id.cer_btn_original_pages);
        displayGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.cerience.reader.app.ViewPopup.1
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == C0180R.id.cer_btn_original_pages) {
                    ViewPopup.this.renderView.setReadMode(false);
                } else {
                    ViewPopup.this.renderView.setReadMode(true);
                }
            }
        });
        this.normalButton = (ToggleButton) view.findViewById(C0180R.id.cer_btn_normal);
        this.sepiaButton = (ToggleButton) view.findViewById(C0180R.id.cer_btn_sepia);
        this.nightButton = (ToggleButton) view.findViewById(C0180R.id.cer_btn_night);
        updateToggleButtons();
        this.normalButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.cerience.reader.app.ViewPopup.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    ViewPopup.this.renderView.setColorMode(-1, -16777216);
                    ViewPopup.this.updateToggleButtons();
                }
            }
        });
        this.sepiaButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.cerience.reader.app.ViewPopup.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    ViewPopup.this.renderView.setColorMode(ColorMode.SEPIA_BACK_COLOR, ColorMode.SEPIA_FORE_COLOR);
                    ViewPopup.this.updateToggleButtons();
                }
            }
        });
        this.nightButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.cerience.reader.app.ViewPopup.4
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    ViewPopup.this.renderView.setColorMode(-16777216, ColorMode.NIGHT_FORE_COLOR);
                    ViewPopup.this.updateToggleButtons();
                }
            }
        });
        final CheckBox autoCheckBox = (CheckBox) view.findViewById(C0180R.id.cer_btn_auto);
        final SeekBar brightnessSeekBar = (SeekBar) view.findViewById(C0180R.id.cer_bar_brightness);
        autoCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.cerience.reader.app.ViewPopup.5
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                brightnessSeekBar.setEnabled(!isChecked);
                int brightnessValue = brightnessSeekBar.getProgress() + 25;
                if (isChecked) {
                    brightnessValue = -brightnessValue;
                }
                Prefs.setBrightness(ViewPopup.this.activity, brightnessValue);
                Utils.setBrightness(ViewPopup.this.activity, brightnessValue);
            }
        });
        int brightnessValue = Prefs.getBrightness(this.activity);
        brightnessSeekBar.setMax(230);
        brightnessSeekBar.setProgress(Math.abs(brightnessValue));
        if (brightnessValue < 0) {
            autoCheckBox.setChecked(true);
            brightnessSeekBar.setEnabled(false);
        }
        brightnessSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.cerience.reader.app.ViewPopup.6
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int brightnessValue2 = progress + 25;
                Utils.setBrightness(ViewPopup.this.activity, brightnessValue2);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                autoCheckBox.setChecked(false);
                int brightnessValue2 = Math.abs(Prefs.getBrightness(ViewPopup.this.activity));
                Prefs.setBrightness(ViewPopup.this.activity, brightnessValue2);
                Utils.setBrightness(ViewPopup.this.activity, brightnessValue2);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                int brightnessValue2 = seekBar.getProgress() + 25;
                Prefs.setBrightness(ViewPopup.this.activity, brightnessValue2);
            }
        });
        setTouchInterceptor(new View.OnTouchListener() { // from class: com.cerience.reader.app.ViewPopup.7
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (!brightnessSeekBar.isEnabled() && event.getAction() == 0) {
                    int[] viewLoc = new int[2];
                    v.getLocationOnScreen(viewLoc);
                    int[] barLoc = new int[2];
                    brightnessSeekBar.getLocationOnScreen(barLoc);
                    float x = event.getX() + viewLoc[0];
                    float y = event.getY() + viewLoc[1];
                    RectF rect = new RectF(barLoc[0], barLoc[1], barLoc[0] + brightnessSeekBar.getWidth(), barLoc[1] + brightnessSeekBar.getHeight());
                    if (rect.contains(x, y)) {
                        autoCheckBox.setChecked(false);
                        brightnessSeekBar.setEnabled(true);
                    }
                }
                return false;
            }
        });
    }

    public void show(ActionBarHelper actionBarHelper, int anchorId) {
        setHeight(-2);
        setWidth(-2);
        View anchor = actionBarHelper.findActionItem(anchorId);
        int[] screenLoc = new int[2];
        anchor.getLocationOnScreen(screenLoc);
        showAtLocation(this.renderView, 51, screenLoc[0], getTopPosition());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateToggleButtons() {
        int backColor = Prefs.getBackColor(this.activity);
        if (backColor == -1) {
            this.normalButton.setChecked(true);
            this.normalButton.setClickable(false);
            this.sepiaButton.setChecked(false);
            this.sepiaButton.setClickable(true);
            this.nightButton.setChecked(false);
            this.nightButton.setClickable(true);
            return;
        }
        if (backColor == -1451846) {
            this.normalButton.setChecked(false);
            this.normalButton.setClickable(true);
            this.sepiaButton.setChecked(true);
            this.sepiaButton.setClickable(false);
            this.nightButton.setChecked(false);
            this.nightButton.setClickable(true);
            return;
        }
        this.normalButton.setChecked(false);
        this.normalButton.setClickable(true);
        this.sepiaButton.setChecked(false);
        this.sepiaButton.setClickable(true);
        this.nightButton.setChecked(true);
        this.nightButton.setClickable(false);
    }

    public void updateLayout(final ActionBarHelper actionBarHelper, final int anchorId, boolean delay) {
        this.renderView.postDelayed(new Runnable() { // from class: com.cerience.reader.app.ViewPopup.8
            @Override // java.lang.Runnable
            public void run() {
                View anchor = actionBarHelper.findActionItem(anchorId);
                int[] screenLoc = new int[2];
                anchor.getLocationOnScreen(screenLoc);
                ViewPopup.this.update(screenLoc[0], ViewPopup.this.getTopPosition(), -1, -1);
            }
        }, delay ? 500 : 0);
    }
}
