package com.cerience.reader.app;

import android.app.Activity;
import android.widget.PopupWindow;
import com.cerience.reader.pdf.CpdfRender;

/* JADX INFO: loaded from: classes.dex */
public class ActionBarPopup extends PopupWindow {
    protected Activity activity;
    protected CpdfRender pdfRender;
    protected RenderView renderView;
    protected int totalPages;

    public ActionBarPopup(Activity activityA, RenderView renderViewA) {
        super(activityA);
        this.activity = activityA;
        this.renderView = renderViewA;
        this.pdfRender = renderViewA.getRenderState().pdfRender;
        this.totalPages = this.pdfRender.getNumPages();
        setAnimationStyle(android.R.style.Animation.Dialog);
        setFocusable(true);
        setSoftInputMode(48);
    }

    protected int getAvailableHeight() {
        int height = this.renderView.getHeight();
        int barSize = Utils.getBarSize(this.activity);
        if (this.renderView.isActionBarVisible()) {
            height -= barSize;
        }
        if (this.renderView.isOverlayBarsVisible()) {
            return height - barSize;
        }
        return height;
    }

    protected int getIdealWidth() {
        return Utils.calcScaledPixelSize(this.activity, 240);
    }

    protected int getTopPosition() {
        int[] screenLoc = new int[2];
        this.renderView.getLocationOnScreen(screenLoc);
        if (this.renderView.isActionBarVisible()) {
            screenLoc[1] = screenLoc[1] + Utils.getBarSize(this.activity);
        }
        return screenLoc[1];
    }

    public void updateLayout(boolean delay) {
        this.renderView.postDelayed(new Runnable() { // from class: com.cerience.reader.app.ActionBarPopup.1
            @Override // java.lang.Runnable
            public void run() {
                int[] screenLoc = new int[2];
                ActionBarPopup.this.renderView.getLocationOnScreen(screenLoc);
                ActionBarPopup.this.update(0, ActionBarPopup.this.getTopPosition(), -1, ActionBarPopup.this.getAvailableHeight());
            }
        }, delay ? 500 : 0);
    }
}
