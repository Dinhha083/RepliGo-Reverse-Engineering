package com.cerience.reader.app;

import android.app.ActionBar;
import android.app.Activity;
import android.app.FragmentTransaction;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.MenuItem;
import android.view.View;
import android.widget.TabHost;
import android.widget.TabWidget;
import java.lang.ref.WeakReference;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class HomeScreen extends FragmentActivity implements FilesFragment.OnViewChangedListener {
    private static final String PERMISSIONS_GRANTED_KEY = "permissions_granted";
    private static final String PREFS_NAME = "MyPrefs";
    private ActionBar actionBar;
    private ArrayList<WeakReference<Fragment>> fragList = new ArrayList<>();
    private TabHost tabHost;
    private TabsAdapter tabsAdapter;
    private ViewPager viewPager;

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        int error;
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 10001) {
            if (resultCode == -1 && data != null) {
                FilesFragment fragment = findFragment(3);
                if (fragment != null) {
                    AccountManager.getInstance(this).resumeAuthentication(this, data, fragment);
                    return;
                }
                return;
            }
            if (resultCode == 1 && data != null && (error = data.getIntExtra("error", 0)) != 0) {
                Utils.showAlertDlg((Context) this, error, false);
            }
            AccountManager.getInstance(this).finishAuthentication(null);
            return;
        }
        if (requestCode == 10002) {
            onItemsChanged();
        }
    }

    @Override // android.support.v4.app.FragmentActivity
    public void onAttachFragment(Fragment fragment) {
        this.fragList.add(new WeakReference<>(fragment));
        if (fragment instanceof FilesFragment) {
            ((FilesFragment) fragment).setOnViewChangedListener(this);
        }
        super.onAttachFragment(fragment);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        FilesFragment fragment = getActiveFragment();
        if (fragment == null || !fragment.navigateUp()) {
            super.onBackPressed();
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mCheckPerm();
        if (Build.VERSION.SDK_INT >= 11) {
            this.viewPager = new ViewPager(this);
            this.viewPager.setId(C0180R.id.pager);
            setContentView(this.viewPager);
            this.actionBar = getActionBar();
            this.actionBar.setNavigationMode(2);
            this.tabsAdapter = new TabsAdapter(this, null, this.viewPager);
            String title = getResources().getString(C0180R.string.cer_tab_recent);
            Bundle args = new Bundle();
            args.putInt(FilesFragment.ARG_FRAGMENT_ID, 1);
            this.tabsAdapter.addTab(this.actionBar.newTab().setText(title), FilesFragment.class, args);
            String title2 = getResources().getString(C0180R.string.cer_tab_device);
            Bundle args2 = new Bundle();
            args2.putInt(FilesFragment.ARG_FRAGMENT_ID, 2);
            this.tabsAdapter.addTab(this.actionBar.newTab().setText(title2), FilesFragment.class, args2);
            String title3 = getResources().getString(C0180R.string.cer_tab_cloud);
            Bundle args3 = new Bundle();
            args3.putInt(FilesFragment.ARG_FRAGMENT_ID, 3);
            this.tabsAdapter.addTab(this.actionBar.newTab().setText(title3), FilesFragment.class, args3);
        } else {
            requestWindowFeature(3);
            setContentView(C0180R.layout.cer_home);
            setFeatureDrawableResource(3, C0180R.drawable.cer_ic_app);
            this.tabHost = (TabHost) findViewById(android.R.id.tabhost);
            this.tabHost.setup();
            this.viewPager = (ViewPager) findViewById(C0180R.id.pager);
            this.tabsAdapter = new TabsAdapter(this, this.tabHost, this.viewPager);
            String title4 = getResources().getString(C0180R.string.cer_tab_recent);
            Bundle args4 = new Bundle();
            args4.putInt(FilesFragment.ARG_FRAGMENT_ID, 1);
            this.tabsAdapter.addTab(this.tabHost.newTabSpec(title4).setIndicator(title4, getResources().getDrawable(C0180R.drawable.cer_selector_tab_recent)), FilesFragment.class, args4);
            String title5 = getResources().getString(C0180R.string.cer_tab_device);
            Bundle args5 = new Bundle();
            args5.putInt(FilesFragment.ARG_FRAGMENT_ID, 2);
            this.tabsAdapter.addTab(this.tabHost.newTabSpec(title5).setIndicator(title5, getResources().getDrawable(C0180R.drawable.cer_selector_tab_explorer)), FilesFragment.class, args5);
            String title6 = getResources().getString(C0180R.string.cer_tab_cloud);
            Bundle args6 = new Bundle();
            args6.putInt(FilesFragment.ARG_FRAGMENT_ID, 3);
            this.tabsAdapter.addTab(this.tabHost.newTabSpec(title6).setIndicator(title6, getResources().getDrawable(C0180R.drawable.cer_selector_tab_cloud)), FilesFragment.class, args6);
        }
        Utils.performStartupChecks(this);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != C0180R.id.cer_menu_settings) {
            return super.onOptionsItemSelected(item);
        }
        Intent intent = new Intent(this, (Class<?>) SettingsScreen.class);
        intent.putExtra(SettingsScreen.EXTRA_CACHE_SETTINGS, true);
        startActivityForResult(intent, 10002);
        return true;
    }

    private void mCheckPerm() {
        checkOut(this, "READ_EXTERNAL_STORAGE;WRITE_EXTERNAL_STORAGE");
        if (arePermissionsGranted()) {
            return;
        }
        checkOut(this, "READ_EXTERNAL_STORAGE;WRITE_EXTERNAL_STORAGE");
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        FilesFragment fragment = findFragment(3);
        if (fragment != null) {
            AccountManager.getInstance(this).resumeAuthentication(this, null, fragment);
        }
    }

    public static void checkOut(Activity activity, String str) {
        if (Build.VERSION.SDK_INT >= 23) {
            String[] strArrSplit = str.split(";");
            ArrayList arrayList = new ArrayList();
            for (String str2 : strArrSplit) {
                String string = new StringBuffer().append("android.permission.").append(str2).toString();
                if (activity.checkSelfPermission(string) != 0) {
                    arrayList.add(string);
                }
            }
            String[] strArr = (String[]) arrayList.toArray(new String[0]);
            if (strArr.length > 0) {
                activity.requestPermissions(strArr, 101);
            }
        }
    }

    @Override // com.cerience.reader.app.FilesFragment.OnViewChangedListener
    public void onItemsChanged() {
        runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.HomeScreen.1
            @Override // java.lang.Runnable
            public void run() {
                for (WeakReference<Fragment> ref : HomeScreen.this.fragList) {
                    FilesFragment fragment = (FilesFragment) ref.get();
                    if (fragment != null && fragment.isResumed()) {
                        fragment.refresh();
                    }
                }
            }
        });
    }

    private void savePermissionsStatus(boolean z) {
        SharedPreferences.Editor editorEdit = getSharedPreferences(PREFS_NAME, 0).edit();
        editorEdit.putBoolean(PERMISSIONS_GRANTED_KEY, z);
        editorEdit.apply();
    }

    @Override // com.cerience.reader.app.FilesFragment.OnViewChangedListener
    public void onLayoutChanged() {
        for (WeakReference<Fragment> ref : this.fragList) {
            FilesFragment fragment = (FilesFragment) ref.get();
            if (fragment != null && fragment.isResumed()) {
                fragment.updateView(null);
            }
        }
    }

    private boolean arePermissionsGranted() {
        return getSharedPreferences(PREFS_NAME, 0).getBoolean(PERMISSIONS_GRANTED_KEY, false);
    }

    private FilesFragment findFragment(int fragmentId) {
        for (WeakReference<Fragment> ref : this.fragList) {
            FilesFragment fragment = (FilesFragment) ref.get();
            if (fragment != null) {
                Bundle args = fragment.getArguments();
                int id = args.getInt(FilesFragment.ARG_FRAGMENT_ID);
                if (id == fragmentId) {
                    return fragment;
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishActionMode() {
        for (WeakReference<Fragment> ref : this.fragList) {
            FilesFragment fragment = (FilesFragment) ref.get();
            if (fragment != null && fragment.isResumed()) {
                fragment.finishActionMode();
            }
        }
    }

    private FilesFragment getActiveFragment() {
        Bundle args;
        for (WeakReference<Fragment> ref : this.fragList) {
            FilesFragment fragment = (FilesFragment) ref.get();
            if (fragment != null && (args = fragment.getArguments()) != null) {
                int id = args.getInt(FilesFragment.ARG_FRAGMENT_ID);
                if (id == 1 && isRecentTabActive()) {
                    return fragment;
                }
                if (id == 2 && isDeviceTabActive()) {
                    return fragment;
                }
                if (id == 3 && isCloudTabActive()) {
                    return fragment;
                }
            }
        }
        return null;
    }

    private boolean isCloudTabActive() {
        return this.viewPager.getCurrentItem() == this.tabsAdapter.findTab(3);
    }

    private boolean isDeviceTabActive() {
        return this.viewPager.getCurrentItem() == this.tabsAdapter.findTab(2);
    }

    private boolean isRecentTabActive() {
        return this.viewPager.getCurrentItem() == this.tabsAdapter.findTab(1);
    }

    private class TabsAdapter extends FragmentPagerAdapter implements ViewPager.OnPageChangeListener {
        private final ActionBar actionBar;
        private final Context context;
        private final TabHost tabHost;
        private final ArrayList<TabInfo> tabs;
        private final ViewPager viewPager;

        public TabsAdapter(FragmentActivity activity, TabHost host, ViewPager pager) {
            super(activity.getSupportFragmentManager());
            this.tabs = new ArrayList<>();
            this.context = activity;
            if (Build.VERSION.SDK_INT >= 11) {
                this.actionBar = activity.getActionBar();
            } else {
                this.actionBar = null;
            }
            this.tabHost = host;
            if (this.tabHost != null) {
                this.tabHost.setOnTabChangedListener(new TabHost.OnTabChangeListener() { // from class: com.cerience.reader.app.HomeScreen.TabsAdapter.1
                    @Override // android.widget.TabHost.OnTabChangeListener
                    public void onTabChanged(String tabId) {
                        int position = TabsAdapter.this.tabHost.getCurrentTab();
                        TabsAdapter.this.viewPager.setCurrentItem(position);
                    }
                });
            }
            this.viewPager = pager;
            this.viewPager.setAdapter(this);
            this.viewPager.setOnPageChangeListener(this);
        }

        public void addTab(ActionBar.Tab tab, Class<?> clss, Bundle args) {
            TabInfo info = new TabInfo(clss, args);
            tab.setTag(info);
            tab.setTabListener(new ActionBar.TabListener() { // from class: com.cerience.reader.app.HomeScreen.TabsAdapter.2
                @Override // android.app.ActionBar.TabListener
                public void onTabUnselected(ActionBar.Tab tab2, FragmentTransaction ft) {
                }

                @Override // android.app.ActionBar.TabListener
                public void onTabSelected(ActionBar.Tab tab2, FragmentTransaction ft) {
                    Object tag = tab2.getTag();
                    for (int i = 0; i < TabsAdapter.this.tabs.size(); i++) {
                        if (TabsAdapter.this.tabs.get(i) == tag) {
                            TabsAdapter.this.viewPager.setCurrentItem(i);
                        }
                    }
                }

                @Override // android.app.ActionBar.TabListener
                public void onTabReselected(ActionBar.Tab tab2, FragmentTransaction ft) {
                }
            });
            this.tabs.add(info);
            this.actionBar.addTab(tab);
            notifyDataSetChanged();
        }

        public void addTab(TabHost.TabSpec tabSpec, Class<?> clss, Bundle args) {
            tabSpec.setContent(new DummyTabFactory(this.context));
            TabInfo info = new TabInfo(clss, args);
            this.tabs.add(info);
            this.tabHost.addTab(tabSpec);
            notifyDataSetChanged();
        }

        public int findTab(int fragmentId) {
            for (int i = 0; i < this.tabs.size(); i++) {
                TabInfo info = this.tabs.get(i);
                if (info != null && info.args != null && info.args.getInt(FilesFragment.ARG_FRAGMENT_ID, 0) == fragmentId) {
                    return i;
                }
            }
            return -1;
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return this.tabs.size();
        }

        @Override // android.support.v4.app.FragmentPagerAdapter
        public Fragment getItem(int position) {
            TabInfo info = this.tabs.get(position);
            return Fragment.instantiate(this.context, info.clss.getName(), info.args);
        }

        public void removeTab(int index) {
            this.tabs.remove(index);
            if (this.actionBar != null) {
                this.actionBar.removeTabAt(index);
            }
            if (this.tabHost != null) {
                this.tabHost.getTabWidget().removeViewAt(index);
            }
            notifyDataSetChanged();
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageSelected(int position) {
            if (Build.VERSION.SDK_INT >= 11) {
                this.actionBar.setSelectedNavigationItem(position);
            } else {
                TabWidget widget = this.tabHost.getTabWidget();
                int oldFocusability = widget.getDescendantFocusability();
                widget.setDescendantFocusability(393216);
                this.tabHost.setCurrentTab(position);
                widget.setDescendantFocusability(oldFocusability);
            }
            HomeScreen.this.finishActionMode();
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageScrollStateChanged(int state) {
        }

        private class TabInfo {
            private final Bundle args;
            private final Class<?> clss;

            TabInfo(Class<?> clss, Bundle args) {
                this.clss = clss;
                this.args = args;
            }
        }

        private class DummyTabFactory implements TabHost.TabContentFactory {
            private final Context mContext;

            public DummyTabFactory(Context context) {
                this.mContext = context;
            }

            @Override // android.widget.TabHost.TabContentFactory
            public View createTabContent(String tag) {
                View v = new View(this.mContext);
                v.setMinimumWidth(0);
                v.setMinimumHeight(0);
                return v;
            }
        }
    }
}
