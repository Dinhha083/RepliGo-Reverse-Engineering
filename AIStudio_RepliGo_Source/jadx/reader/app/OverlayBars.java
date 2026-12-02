package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.RelativeLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class OverlayBars extends RelativeLayout implements NavigationBar.OnNavigationBarChangeListener {
    private boolean animating;
    private NavigationBar navBar;
    private TextView pageNumView;
    private RenderView renderView;
    private TextView titleView;

    public OverlayBars(Context context, AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(C0180R.layout.cer_overlay_bars, (ViewGroup) this, true);
        this.titleView = (TextView) findViewById(C0180R.id.cer_title_display);
        this.titleView.setVisibility(4);
        this.pageNumView = (TextView) findViewById(C0180R.id.cer_pagenum_display);
        this.pageNumView.setVisibility(4);
        this.navBar = (NavigationBar) findViewById(C0180R.id.cer_nav_bar);
        this.navBar.setOnNavigationBarChangeListener(this);
    }

    private void adjustLayout() {
        int barSize = Utils.getBarSize((Activity) getContext());
        View view = findViewById(C0180R.id.cer_action_bar_spacer);
        RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) view.getLayoutParams();
        lp.height = Utils.getBarSize((Activity) getContext());
        view.setLayoutParams(lp);
        View view2 = findViewById(C0180R.id.cer_nav_bar);
        RelativeLayout.LayoutParams lp2 = (RelativeLayout.LayoutParams) view2.getLayoutParams();
        lp2.height = barSize;
        view2.setLayoutParams(lp2);
        requestLayout();
    }

    public NavigationBar getNavBar() {
        return this.navBar;
    }

    public void init(RenderView rv) {
        this.renderView = rv;
        this.navBar.init(rv);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        adjustLayout();
    }

    @Override // com.cerience.reader.app.NavigationBar.OnNavigationBarChangeListener
    public void onNavigationBarChanged(NavigationBar navBar, int pageNum, boolean fromUser) {
        if (fromUser) {
            this.renderView.gotoPage(pageNum, null, true, true);
        }
    }

    public boolean show(final boolean show) {
        if (this.animating || (!(show && getVisibility() == 8) && (show || getVisibility() != 0))) {
            return false;
        }
        RenderState rs = this.renderView.getRenderState();
        rs.pdfRender.setThumbnailVisibility(show);
        updateViews(false);
        AlphaAnimation anim = new AlphaAnimation(show ? 0 : 1, show ? 1 : 0);
        anim.setDuration(300L);
        anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.cerience.reader.app.OverlayBars.1
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                OverlayBars.this.animating = false;
                if (!show) {
                    OverlayBars.this.postDelayed(new Runnable() { // from class: com.cerience.reader.app.OverlayBars.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RenderState rs2 = OverlayBars.this.renderView.getRenderState();
                            if (rs2.pdfRender != null) {
                                rs2.pdfRender.setThumbnailArray(null);
                            }
                        }
                    }, 100L);
                }
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                OverlayBars.this.animating = true;
            }
        });
        startAnimation(anim);
        setVisibility(show ? 0 : 8);
        return true;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        adjustLayout();
    }

    private void updatePageNumView(int curPageNum, int totalPages) {
        Resources res = this.renderView.getContext().getResources();
        String pageMsg = Utils.replace(res.getString(C0180R.string.cer_misc_page), "%1", Integer.toString(curPageNum));
        this.pageNumView.setText(Utils.replace(pageMsg, "%2", Integer.toString(this.renderView.getNumPages())));
        if (!this.pageNumView.isShown()) {
            this.pageNumView.setVisibility(0);
        }
    }

    public void updateViews(boolean invalidateOnly) {
        if (!invalidateOnly) {
            RenderState rs = this.renderView.getRenderState();
            int curPageNum = this.renderView.isFlinging() ? rs.f22rc.getMostVisiblePage(rs.scroll) : this.renderView.getPageNum();
            int totalPages = this.renderView.getNumPages();
            this.titleView.setText(rs.docTitle);
            if (!this.titleView.isShown()) {
                this.titleView.setVisibility(0);
            }
            updatePageNumView(curPageNum, totalPages);
            this.navBar.setCurPageNum(curPageNum);
        }
        this.navBar.postInvalidate();
    }
}
