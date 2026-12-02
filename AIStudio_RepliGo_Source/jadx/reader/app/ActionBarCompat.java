package com.cerience.reader.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.Toast;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ActionBarCompat extends RelativeLayout {
    private boolean actionMode;
    private Activity activity;
    private AlphaAnimation anim;
    private Vector<ActionBarHelper.ActionMenuItem> items;
    private int menuResId;
    private int overflowCount;
    private AlertDialog overflowDialog;
    private PopupMenu overflowMenu;

    public ActionBarCompat(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    private void clear() {
        int count = getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View view = getChildAt(i);
            int id = view.getId();
            if (id != C0180R.id.cer_menu_back && id != C0180R.id.cer_title && id != C0180R.id.cer_menu_cab_done && id != C0180R.id.cer_bar_separator && id != C0180R.id.cer_menu_moreoverflow) {
                removeViewAt(i);
            }
        }
    }

    public boolean inActionMode() {
        return this.actionMode;
    }

    public void loadMenu(Activity activityA, int menuResIdA, boolean actionModeA) {
        this.activity = activityA;
        this.menuResId = menuResIdA;
        this.actionMode = actionModeA;
        Resources res = this.activity.getResources();
        if (this.actionMode) {
            setBackgroundDrawable(res.getDrawable(C0180R.drawable.cer_cab_background_top_holo_dark));
        } else {
            setBackgroundColor(res.getColor(C0180R.color.cer_bar_background));
        }
        clear();
        this.items = ActionBarHelper.getActionMenuItems(this.activity, this.menuResId, this.actionMode);
        Vector<ImageButton> btns = new Vector<>();
        boolean canOverflow = ActionBarHelper.isOverflowMenuAvailable(this.actionMode);
        this.overflowCount = 0;
        for (int i = 0; i < this.items.size(); i++) {
            final ActionBarHelper.ActionMenuItem item = this.items.elementAt(i);
            if (item.getShownAsAction()) {
                final ImageButton btn = (ImageButton) LayoutInflater.from(this.activity).inflate(C0180R.layout.cer_action_item, (ViewGroup) this, false);
                btn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        ActionBarCompat.this.activity.onOptionsItemSelected(item);
                    }
                });
                btn.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.2
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        int screenWidth = ActionBarCompat.this.getContext().getResources().getDisplayMetrics().widthPixels;
                        int[] screenLoc = new int[2];
                        btn.getLocationOnScreen(screenLoc);
                        Toast toast = Toast.makeText(ActionBarCompat.this.getContext(), item.getTitle(), 0);
                        toast.setGravity(53, (screenWidth - screenLoc[0]) - (btn.getWidth() / 2), btn.getHeight());
                        toast.show();
                        return true;
                    }
                });
                btn.setId(item.getItemId());
                btn.setImageDrawable(item.getIcon());
                addView(btn);
                btns.add(btn);
            } else if (canOverflow) {
                this.overflowCount++;
            }
        }
        View backBtn = findViewById(C0180R.id.cer_menu_back);
        backBtn.setVisibility((this.actionMode || !ActionBarHelper.isBackButtonDesireable()) ? 8 : 0);
        backBtn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActionBarHelper.ActionMenuItem item2 = new ActionBarHelper.ActionMenuItem(ActionBarCompat.this.activity, android.R.id.home, -1, -1, -1);
                ActionBarCompat.this.activity.onOptionsItemSelected(item2);
            }
        });
        ImageButton doneBtn = (ImageButton) findViewById(C0180R.id.cer_menu_cab_done);
        View sepView = findViewById(C0180R.id.cer_bar_separator);
        doneBtn.setVisibility(this.actionMode ? 0 : 8);
        sepView.setVisibility(this.actionMode ? 0 : 8);
        doneBtn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActionBarCompat.this.show(false);
                ActionBarHelper.ActionMenuItem item2 = new ActionBarHelper.ActionMenuItem(ActionBarCompat.this.activity, C0180R.id.cer_menu_cab_done, -1, -1, -1);
                ActionBarCompat.this.activity.onOptionsItemSelected(item2);
            }
        });
        ImageButton overflowBtn = (ImageButton) findViewById(C0180R.id.cer_menu_moreoverflow);
        overflowBtn.setVisibility(this.overflowCount > 0 ? 0 : 8);
        overflowBtn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActionBarCompat.this.showOverflowMenu(ActionBarCompat.this.activity, ActionBarCompat.this.menuResId);
            }
        });
        int lastId = C0180R.id.cer_menu_moreoverflow;
        for (int i2 = btns.size() - 1; i2 >= 0; i2--) {
            ImageButton btn2 = btns.elementAt(i2);
            RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) btn2.getLayoutParams();
            if (i2 == btns.size() - 1 && this.overflowCount == 0) {
                lp.addRule(11);
            } else {
                lp.addRule(0, lastId);
            }
            btn2.setLayoutParams(lp);
            lastId = btn2.getId();
        }
        requestLayout();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ViewGroup.LayoutParams lp = getLayoutParams();
        lp.height = Utils.getBarSize((Activity) getContext());
        setLayoutParams(lp);
        if (isShown()) {
            if (this.overflowMenu != null) {
                this.overflowMenu.dismiss();
            }
            if (this.overflowDialog != null) {
                this.overflowDialog.dismiss();
            }
            loadMenu(this.activity, this.menuResId, this.actionMode);
        }
    }

    @Override // android.widget.RelativeLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        View titleView = findViewById(C0180R.id.cer_title);
        if (this.actionMode) {
            titleView.setVisibility(4);
            return;
        }
        int itemCount = (getChildCount() - indexOfChild(titleView)) - 1;
        int availWidth = ActionBarHelper.getAvailableWidth(this.activity);
        int itemWidth = ActionBarHelper.getActionItemWidth(this.activity);
        if (titleView.getRight() >= availWidth - (itemWidth * itemCount)) {
            titleView.setVisibility(4);
        } else {
            titleView.setVisibility(0);
        }
    }

    public boolean show(boolean show) {
        if (!show) {
            this.actionMode = false;
        }
        if (this.anim != null) {
            this.anim.cancel();
        }
        if (!(show && getVisibility() == 8) && (show || getVisibility() != 0)) {
            return false;
        }
        this.anim = new AlphaAnimation(show ? 0 : 1, show ? 1 : 0);
        this.anim.setDuration(300L);
        this.anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.cerience.reader.app.ActionBarCompat.6
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                ActionBarCompat.this.anim = null;
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
            }
        });
        startAnimation(this.anim);
        setVisibility(show ? 0 : 8);
        return true;
    }

    public void showOverflowMenu(final Activity activity, int menuResId) {
        if (this.overflowCount > 0) {
            if (Build.VERSION.SDK_INT >= 11) {
                this.overflowMenu = new PopupMenu(activity, findViewById(C0180R.id.cer_menu_moreoverflow));
                this.overflowMenu.getMenuInflater().inflate(menuResId, this.overflowMenu.getMenu());
                for (ActionBarHelper.ActionMenuItem item : this.items) {
                    if (item.getShownAsAction()) {
                        this.overflowMenu.getMenu().findItem(item.getItemId()).setVisible(false);
                    }
                }
                activity.onPrepareOptionsMenu(this.overflowMenu.getMenu());
                this.overflowMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.7
                    @Override // android.widget.PopupMenu.OnMenuItemClickListener
                    public boolean onMenuItemClick(MenuItem item2) {
                        return activity.onOptionsItemSelected(item2);
                    }
                });
                this.overflowMenu.show();
                return;
            }
            final int[] ids = new int[this.overflowCount];
            CharSequence[] titles = new CharSequence[this.overflowCount];
            int i = 0;
            for (ActionBarHelper.ActionMenuItem item2 : this.items) {
                if (!item2.getShownAsAction()) {
                    ids[i] = item2.getItemId();
                    titles[i] = item2.getTitle();
                    i++;
                }
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setItems(titles, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.ActionBarCompat.8
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int item3) {
                    ActionBarHelper.ActionMenuItem actionItem = new ActionBarHelper.ActionMenuItem(activity, ids[item3], -1, -1, -1);
                    activity.onOptionsItemSelected(actionItem);
                }
            });
            this.overflowDialog = builder.show();
            this.overflowDialog.setCanceledOnTouchOutside(true);
        }
    }
}
