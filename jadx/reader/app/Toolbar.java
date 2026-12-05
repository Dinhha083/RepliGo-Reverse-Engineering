package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class Toolbar extends LinearLayout {
    private boolean animating;
    private RenderView renderView;

    public Toolbar(final Context context, AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(C0180R.layout.cer_toolbar, (ViewGroup) this, true);
        View view = findViewById(C0180R.id.cer_btn_close);
        view.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.Toolbar.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prefs.setToolbarPinned(context, false);
                Toolbar.this.update();
                Toolbar.this.renderView.showOverlayBars(false);
            }
        });
        view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.cerience.reader.app.Toolbar.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Toolbar.this.showToast(v);
                return true;
            }
        });
        View view2 = findViewById(C0180R.id.cer_btn_pin);
        view2.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.Toolbar.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prefs.setToolbarPinned(context, true);
                Toolbar.this.update();
                Toolbar.this.renderView.showOverlayBars(false);
            }
        });
        view2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.cerience.reader.app.Toolbar.4
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Toolbar.this.showToast(v);
                return true;
            }
        });
        hookButton(C0180R.id.cer_btn_highlight, 8);
        hookButton(C0180R.id.cer_btn_underline, 9);
        hookButton(C0180R.id.cer_btn_crossout, 10);
        hookButton(C0180R.id.cer_btn_stickynote, 1);
        hookButton(C0180R.id.cer_btn_textbox, 7);
        hookButton(C0180R.id.cer_btn_freehand, 2);
        hookButton(C0180R.id.cer_btn_line, 5);
        hookButton(C0180R.id.cer_btn_arrow, 6);
        hookButton(C0180R.id.cer_btn_rectangle, 3);
        hookButton(C0180R.id.cer_btn_oval, 4);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        adjustLayout();
        update();
    }

    private void adjustLayout() {
        Activity activity = (Activity) getContext();
        int marginY = Utils.getBarSize(activity) + Utils.calcScaledPixelSize(activity, 8);
        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) getLayoutParams();
        mlp.setMargins(mlp.leftMargin, marginY, mlp.rightMargin, marginY);
        requestLayout();
    }

    private void hookButton(int resID, final int drawMode) {
        View view = findViewById(resID);
        view.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.Toolbar.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Toolbar.this.renderView.showOverlayBars(false);
                Toolbar.this.renderView.setDrawMode(drawMode);
            }
        });
        view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.cerience.reader.app.Toolbar.6
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Toolbar.this.showToast(v);
                return true;
            }
        });
    }

    public void init(RenderView rv) {
        this.renderView = rv;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        adjustLayout();
    }

    public boolean show(boolean show) {
        if (this.animating || (!(show && getVisibility() == 8) && (show || getVisibility() != 0))) {
            return false;
        }
        update();
        AlphaAnimation anim = new AlphaAnimation(show ? 0 : 1, show ? 1 : 0);
        anim.setDuration(300L);
        anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.cerience.reader.app.Toolbar.7
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                Toolbar.this.animating = false;
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                Toolbar.this.animating = true;
            }
        });
        startAnimation(anim);
        setVisibility(show ? 0 : 8);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(View view) {
        String tag = (String) view.getTag();
        if (tag != null && tag.length() > 0) {
            int screenWidth = getContext().getResources().getDisplayMetrics().widthPixels;
            int[] screenLoc = new int[2];
            view.getLocationOnScreen(screenLoc);
            int xOffset = (screenWidth - screenLoc[0]) + (view.getWidth() / 2);
            int yOffset = screenLoc[1];
            this.renderView.getLocationOnScreen(screenLoc);
            int yOffset2 = yOffset - screenLoc[1];
            Toast toast = Toast.makeText(getContext(), tag, 0);
            toast.setGravity(53, xOffset, yOffset2);
            toast.show();
        }
    }

    public void update() {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        Context ctx = getContext();
        if (Prefs.getCommentingTools(ctx).equals("left")) {
            layoutParams.addRule(9);
        } else {
            layoutParams.addRule(11);
        }
        layoutParams.addRule(15);
        setLayoutParams(layoutParams);
        if (Prefs.getToolbarPinned(ctx)) {
            findViewById(C0180R.id.cer_btn_close).setVisibility(0);
            findViewById(C0180R.id.cer_btn_pin).setVisibility(8);
        } else {
            findViewById(C0180R.id.cer_btn_close).setVisibility(8);
            findViewById(C0180R.id.cer_btn_pin).setVisibility(0);
        }
        if (this.renderView.isReadingView()) {
            findViewById(C0180R.id.cer_btn_stickynote).setVisibility(8);
            findViewById(C0180R.id.cer_btn_textbox).setVisibility(8);
            findViewById(C0180R.id.cer_btn_freehand).setVisibility(8);
            findViewById(C0180R.id.cer_btn_line).setVisibility(8);
            findViewById(C0180R.id.cer_btn_arrow).setVisibility(8);
            findViewById(C0180R.id.cer_btn_rectangle).setVisibility(8);
            findViewById(C0180R.id.cer_btn_oval).setVisibility(8);
        } else {
            findViewById(C0180R.id.cer_btn_stickynote).setVisibility(0);
            findViewById(C0180R.id.cer_btn_textbox).setVisibility(0);
            findViewById(C0180R.id.cer_btn_freehand).setVisibility(0);
            findViewById(C0180R.id.cer_btn_line).setVisibility(0);
            findViewById(C0180R.id.cer_btn_arrow).setVisibility(0);
            findViewById(C0180R.id.cer_btn_rectangle).setVisibility(0);
            findViewById(C0180R.id.cer_btn_oval).setVisibility(0);
        }
        requestLayout();
    }
}
