package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.ActionProvider;
import android.view.ContextMenu;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import java.io.IOException;
import java.util.Vector;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes.dex */
public class ActionBarHelper {
    private static final String MENU_ATTR_ICON = "icon";
    private static final String MENU_ATTR_ID = "id";
    private static final String MENU_ATTR_SHOW_AS_ACTION = "showAsAction";
    private static final String MENU_ATTR_TITLE = "title";
    private static final String MENU_RES_NAMESPACE = "http://schemas.android.com/apk/res/android";
    private static int actionItemWidth;
    private ActionBarCompat actionBarCompat;
    private int actionModeMenuResId = -1;
    private Activity activity;

    public ActionBarHelper(Activity activity) {
        this.activity = activity;
        this.actionBarCompat = (ActionBarCompat) LayoutInflater.from(activity).inflate(C0180R.layout.cer_action_bar, (ViewGroup) null);
        activity.addContentView(this.actionBarCompat, new ViewGroup.LayoutParams(-1, Utils.getBarSize(activity)));
    }

    public ImageButton findActionItem(int itemId) {
        int count = this.actionBarCompat.getChildCount();
        for (int i = 0; i < count; i++) {
            View view = this.actionBarCompat.getChildAt(i);
            if (itemId == view.getId()) {
                return (ImageButton) view;
            }
        }
        return null;
    }

    public void finishActionMode(boolean hideActionBar) {
        if (this.actionBarCompat != null && this.actionBarCompat.inActionMode()) {
            if (hideActionBar) {
                hideActionBar();
            }
            ActionMenuItem item = new ActionMenuItem(this.activity, C0180R.id.cer_menu_cab_done, -1, -1, -1);
            this.activity.onOptionsItemSelected(item);
        }
        this.actionModeMenuResId = -1;
    }

    public int getActionModeMenuResId() {
        return this.actionModeMenuResId;
    }

    public static int getAvailableWidth(Activity activity) {
        DisplayMetrics metrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
        return metrics.widthPixels;
    }

    public static int getActionItemWidth(Activity activity) {
        if (actionItemWidth == 0) {
            Drawable icon = activity.getResources().getDrawable(C0180R.drawable.cer_ic_cab_done_holo_dark);
            ImageButton btn = (ImageButton) LayoutInflater.from(activity).inflate(C0180R.layout.cer_action_item, (ViewGroup) null, false);
            actionItemWidth = btn.getPaddingLeft() + icon.getIntrinsicWidth() + btn.getPaddingRight();
        }
        return actionItemWidth;
    }

    public boolean inActionMode() {
        return this.actionBarCompat != null && this.actionBarCompat.inActionMode();
    }

    public boolean isActionBarVisible() {
        return this.actionBarCompat != null && this.actionBarCompat.isShown();
    }

    public static boolean isBackButtonDesireable() {
        return true;
    }

    public static boolean isOverflowMenuAvailable(boolean actionMode) {
        return actionMode || Build.VERSION.SDK_INT >= 11;
    }

    public static boolean isSystemMenuButtonAvailable() {
        return Build.VERSION.SDK_INT < 11;
    }

    public static Vector<ActionMenuItem> getActionMenuItems(Activity activity, int menuResId, boolean actionMode) {
        int itemId;
        Vector<ActionMenuItem> items = new Vector<>();
        XmlResourceParser parser = null;
        try {
            try {
                parser = activity.getResources().getXml(menuResId);
                int eventType = parser.getEventType();
                boolean eof = false;
                while (!eof) {
                    switch (eventType) {
                        case 1:
                            eof = true;
                            break;
                        case 2:
                            if (parser.getName().equals("item") && (itemId = parser.getAttributeResourceValue(MENU_RES_NAMESPACE, "id", 0)) != 0) {
                                int iconResId = parser.getAttributeResourceValue(MENU_RES_NAMESPACE, MENU_ATTR_ICON, 0);
                                int titleResId = parser.getAttributeResourceValue(MENU_RES_NAMESPACE, "title", 0);
                                int actionEnum = parser.getAttributeIntValue(MENU_RES_NAMESPACE, MENU_ATTR_SHOW_AS_ACTION, -1);
                                items.add(new ActionMenuItem(activity, itemId, iconResId, titleResId, actionEnum));
                            }
                            break;
                    }
                    eventType = parser.next();
                }
                if (parser != null) {
                    parser.close();
                }
                int availWidth = getAvailableWidth(activity);
                int itemWidth = getActionItemWidth(activity);
                if (actionMode || isBackButtonDesireable()) {
                    availWidth = (availWidth - itemWidth) - Utils.calcScaledPixelSize(activity, 1);
                }
                int alwaysCount = 0;
                int ifRoomCount = 0;
                int neverCount = 0;
                for (int i = 0; i < items.size(); i++) {
                    ActionMenuItem item = items.elementAt(i);
                    int showAsAction = item.getShowAsAction();
                    if (showAsAction == 2) {
                        item.setShownAsAction(true);
                        alwaysCount++;
                    } else {
                        item.setShownAsAction(false);
                        if (showAsAction == 1) {
                            ifRoomCount++;
                        } else {
                            neverCount++;
                        }
                    }
                }
                int roomLeftCount = Math.max(0, (availWidth / itemWidth) - alwaysCount);
                if (isOverflowMenuAvailable(actionMode) && roomLeftCount > 0 && (ifRoomCount > roomLeftCount || neverCount > 0)) {
                    roomLeftCount--;
                }
                if (ifRoomCount > 0) {
                    for (int i2 = 0; i2 < items.size() && roomLeftCount > 0; i2++) {
                        ActionMenuItem item2 = items.elementAt(i2);
                        if (item2.getShowAsAction() == 1) {
                            item2.setShownAsAction(true);
                            roomLeftCount--;
                        }
                    }
                }
                return items;
            } catch (IOException e) {
                throw new InflateException("Error inflating menu XML", e);
            } catch (XmlPullParserException e2) {
                throw new InflateException("Error inflating menu XML", e2);
            }
        } catch (Throwable th) {
            if (parser != null) {
                parser.close();
            }
            throw th;
        }
    }

    public void hideActionBar() {
        if (this.actionBarCompat != null) {
            this.actionBarCompat.show(false);
        }
    }

    public void showActionBar(int menuResId) {
        this.actionBarCompat.loadMenu(this.activity, menuResId, false);
        this.actionBarCompat.show(true);
    }

    public void startActionMode(int menuResId) {
        this.actionModeMenuResId = menuResId;
        this.actionBarCompat.loadMenu(this.activity, menuResId, true);
        this.actionBarCompat.show(true);
    }

    public static class ActionMenuItem implements MenuItem {
        private int actionEnum;
        private Context ctx;
        private Drawable iconDrawable;
        private int iconResId;
        private int itemId;
        private boolean shownAsAction;
        private CharSequence title;
        private int titleResId;

        ActionMenuItem(Context ctx, int itemId, int iconResId, int titleResId, int actionEnum) {
            this.ctx = ctx;
            this.itemId = itemId;
            this.iconResId = iconResId;
            this.titleResId = titleResId;
            this.actionEnum = actionEnum;
        }

        @Override // android.view.MenuItem
        public boolean collapseActionView() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean expandActionView() {
            return false;
        }

        @Override // android.view.MenuItem
        public ActionProvider getActionProvider() {
            return null;
        }

        @Override // android.view.MenuItem
        public View getActionView() {
            return null;
        }

        @Override // android.view.MenuItem
        public char getAlphabeticShortcut() {
            return (char) 0;
        }

        @Override // android.view.MenuItem
        public int getGroupId() {
            return 0;
        }

        @Override // android.view.MenuItem
        public Drawable getIcon() {
            if (this.iconDrawable == null && this.iconResId != 0) {
                this.iconDrawable = this.ctx.getResources().getDrawable(this.iconResId);
            }
            return this.iconDrawable;
        }

        @Override // android.view.MenuItem
        public Intent getIntent() {
            return null;
        }

        @Override // android.view.MenuItem
        public int getItemId() {
            return this.itemId;
        }

        @Override // android.view.MenuItem
        public ContextMenu.ContextMenuInfo getMenuInfo() {
            return null;
        }

        @Override // android.view.MenuItem
        public char getNumericShortcut() {
            return (char) 0;
        }

        @Override // android.view.MenuItem
        public int getOrder() {
            return 0;
        }

        @Override // android.view.MenuItem
        public SubMenu getSubMenu() {
            return null;
        }

        public int getShowAsAction() {
            return this.actionEnum;
        }

        public boolean getShownAsAction() {
            return this.shownAsAction;
        }

        @Override // android.view.MenuItem
        public CharSequence getTitle() {
            if (this.title == null && this.titleResId != 0) {
                this.title = this.ctx.getResources().getString(this.titleResId);
            }
            return this.title;
        }

        @Override // android.view.MenuItem
        public CharSequence getTitleCondensed() {
            return null;
        }

        @Override // android.view.MenuItem
        public boolean hasSubMenu() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean isActionViewExpanded() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean isCheckable() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean isChecked() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean isEnabled() {
            return false;
        }

        @Override // android.view.MenuItem
        public boolean isVisible() {
            return false;
        }

        @Override // android.view.MenuItem
        public MenuItem setActionProvider(ActionProvider actionProvider) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setActionView(View view) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setActionView(int resId) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setAlphabeticShortcut(char alphaChar) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setCheckable(boolean checkable) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setChecked(boolean checked) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setEnabled(boolean enabled) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setIcon(Drawable icon) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setIcon(int iconRes) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setIntent(Intent intent) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setNumericShortcut(char numericChar) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setOnActionExpandListener(MenuItem.OnActionExpandListener listener) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setOnMenuItemClickListener(MenuItem.OnMenuItemClickListener menuItemClickListener) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setShortcut(char numericChar, char alphaChar) {
            return null;
        }

        @Override // android.view.MenuItem
        public void setShowAsAction(int actionEnum) {
        }

        public void setShownAsAction(boolean shown) {
            this.shownAsAction = shown;
        }

        @Override // android.view.MenuItem
        public MenuItem setShowAsActionFlags(int actionEnum) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setTitle(CharSequence title) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setTitle(int title) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setTitleCondensed(CharSequence title) {
            return null;
        }

        @Override // android.view.MenuItem
        public MenuItem setVisible(boolean visible) {
            return null;
        }
    }
}
