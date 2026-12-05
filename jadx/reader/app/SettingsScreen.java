package com.cerience.reader.app;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.preference.CheckBoxPreference;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.speech.tts.TextToSpeech;
import android.view.MenuItem;
import java.util.Locale;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class SettingsScreen extends PreferenceActivity implements TextToSpeech.OnInitListener {
    public static final String EXTRA_CACHE_SETTINGS = "cache_settings";
    public static final String EXTRA_GENERAL_SETTINGS = "general_settings";
    private ListPreference readAloudLangPref;
    private TextToSpeech textToSpeech;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    @SuppressLint({"NewApi"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 11) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }
        PreferenceManager prefManager = getPreferenceManager();
        prefManager.setSharedPreferencesMode(4);
        prefManager.setSharedPreferencesName(Prefs.PREFS_FILE_NAME);
        PreferenceScreen preferenceScreenCreatePreferenceScreen = prefManager.createPreferenceScreen(this);
        preferenceScreenCreatePreferenceScreen.setTitle(C0180R.string.cer_menu_settings);
        setPreferenceScreen(preferenceScreenCreatePreferenceScreen);
        preferenceScreenCreatePreferenceScreen.setOrderingAsAdded(false);
        Preference aboutPref = new Preference(this);
        preferenceScreenCreatePreferenceScreen.addPreference(aboutPref);
        aboutPref.setTitle(C0180R.string.cer_pref_about_title);
        aboutPref.setSummary(C0180R.string.cer_pref_about_sum);
        aboutPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.cerience.reader.app.SettingsScreen.1
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Utils.showAboutDlg(SettingsScreen.this);
                return true;
            }
        });
        Preference registerPref = new Preference(this);
        preferenceScreenCreatePreferenceScreen.addPreference(registerPref);
        registerPref.setTitle(C0180R.string.cer_pref_register_title);
        registerPref.setSummary(C0180R.string.cer_pref_register_sum);
        registerPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.cerience.reader.app.SettingsScreen.2
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Utils.showRegisterDlg(SettingsScreen.this);
                return true;
            }
        });
        if (getIntent().getBooleanExtra(EXTRA_CACHE_SETTINGS, false)) {
            final ListPreference cacheSizePref = new ListPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(cacheSizePref);
            cacheSizePref.setKey(Prefs.KEY_CACHE_SIZE);
            cacheSizePref.setTitle(C0180R.string.cer_pref_cache_size_title);
            cacheSizePref.setValue(Long.toString(Prefs.getCacheSize(this)));
            updateCache(cacheSizePref, 0L);
            cacheSizePref.setDialogTitle(C0180R.string.cer_pref_cache_size_title);
            cacheSizePref.setEntries(C0180R.array.cer_pref_cache_size_entries);
            cacheSizePref.setEntryValues(C0180R.array.cer_pref_cache_size_values);
            cacheSizePref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.cerience.reader.app.SettingsScreen.3
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    SettingsScreen.this.updateCache(cacheSizePref, 0L);
                    return true;
                }
            });
            Preference clearCachePref = new Preference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(clearCachePref);
            clearCachePref.setTitle(C0180R.string.cer_pref_clear_cache_title);
            clearCachePref.setSummary(C0180R.string.cer_pref_clear_cache_sum);
            clearCachePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.cerience.reader.app.SettingsScreen.4
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    AlertDialog.Builder dlg = new AlertDialog.Builder(SettingsScreen.this);
                    dlg.setIcon(android.R.drawable.ic_dialog_alert);
                    dlg.setTitle(C0180R.string.cer_pref_clear_cache_title);
                    dlg.setMessage(C0180R.string.cer_misc_clear_cache);
                    final ListPreference listPreference = cacheSizePref;
                    dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SettingsScreen.4.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int whichButton) {
                            SettingsScreen.this.updateCache(listPreference, -1L);
                        }
                    });
                    dlg.setNegativeButton(C0180R.string.cer_misc_cancel, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.SettingsScreen.4.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int whichButton) {
                            dialog.cancel();
                        }
                    });
                    dlg.setCancelable(false);
                    dlg.show();
                    return true;
                }
            });
        }
        if (getIntent().getBooleanExtra(EXTRA_GENERAL_SETTINGS, false)) {
            EditTextPreference authorPref = new EditTextPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(authorPref);
            authorPref.getEditText().setInputType(8192);
            authorPref.setKey(Prefs.KEY_AUTHOR);
            authorPref.setTitle(C0180R.string.cer_pref_comments_author_title);
            String author = Prefs.getAuthor(this);
            if (author != null && author.length() > 0) {
                authorPref.setSummary(author);
                authorPref.setText(author);
            } else {
                authorPref.setSummary(C0180R.string.cer_pref_comments_author_sum);
            }
            authorPref.setDialogTitle(C0180R.string.cer_pref_comments_author_title);
            authorPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.cerience.reader.app.SettingsScreen.5
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    String author2 = newValue.toString();
                    if (author2.length() > 0) {
                        preference.setSummary(author2);
                        return true;
                    }
                    preference.setSummary(C0180R.string.cer_pref_comments_author_sum);
                    return true;
                }
            });
            CheckBoxPreference autoSavePref = new CheckBoxPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(autoSavePref);
            autoSavePref.setKey(Prefs.KEY_AUTO_SAVE);
            autoSavePref.setTitle(C0180R.string.cer_pref_auto_save_title);
            autoSavePref.setSummary(C0180R.string.cer_pref_auto_save_sum);
            autoSavePref.setChecked(Prefs.getAutoSave(this));
            ListPreference commentingToolsPref = new ListPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(commentingToolsPref);
            commentingToolsPref.setKey(Prefs.KEY_COMMENTING_TOOLS);
            commentingToolsPref.setTitle(C0180R.string.cer_pref_commenting_tools_title);
            String value = Prefs.getCommentingTools(this);
            if (value.equals("right")) {
                commentingToolsPref.setSummary(C0180R.string.cer_pref_commenting_tools_right_sum);
            } else if (value.equals("left")) {
                commentingToolsPref.setSummary(C0180R.string.cer_pref_commenting_tools_left_sum);
            } else {
                commentingToolsPref.setSummary(C0180R.string.cer_pref_commenting_tools_hidden_sum);
            }
            commentingToolsPref.setValue(value);
            commentingToolsPref.setDialogTitle(C0180R.string.cer_pref_commenting_tools_title);
            commentingToolsPref.setEntries(C0180R.array.cer_pref_commenting_tools_entries);
            commentingToolsPref.setEntryValues(C0180R.array.cer_pref_commenting_tools_values);
            commentingToolsPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.cerience.reader.app.SettingsScreen.6
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    if (newValue.equals("right")) {
                        preference.setSummary(C0180R.string.cer_pref_commenting_tools_right_sum);
                        return true;
                    }
                    if (newValue.equals("left")) {
                        preference.setSummary(C0180R.string.cer_pref_commenting_tools_left_sum);
                        return true;
                    }
                    preference.setSummary(C0180R.string.cer_pref_commenting_tools_hidden_sum);
                    return true;
                }
            });
            CheckBoxPreference confirmPref = new CheckBoxPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(confirmPref);
            confirmPref.setKey(Prefs.KEY_CONFIRM_BEFORE_DELETING_COMMENTS);
            confirmPref.setTitle(C0180R.string.cer_pref_confirm_before_deleting_comments_title);
            confirmPref.setSummary(C0180R.string.cer_pref_confirm_before_deleting_comments_sum);
            confirmPref.setChecked(Prefs.getConfirmBeforeDeletingComments(this));
            CheckBoxPreference keepScreenOnPref = new CheckBoxPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(keepScreenOnPref);
            keepScreenOnPref.setKey(Prefs.KEY_KEEP_SCREEN_ON);
            keepScreenOnPref.setTitle(C0180R.string.cer_pref_keep_screen_on_title);
            keepScreenOnPref.setSummary(C0180R.string.cer_pref_keep_screen_on_sum);
            keepScreenOnPref.setChecked(Prefs.getKeepScreenOn(this));
            ListPreference pageNavPref = new ListPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(pageNavPref);
            pageNavPref.setKey(Prefs.KEY_PAGE_NAVIGATION);
            pageNavPref.setTitle(C0180R.string.cer_pref_page_nav_title);
            if (Prefs.getPageNavigation(this).equalsIgnoreCase("cont")) {
                pageNavPref.setSummary(C0180R.string.cer_pref_page_nav_cont_sum);
                pageNavPref.setValue("cont");
            } else if (Prefs.getPageNavigation(this).equalsIgnoreCase("horz")) {
                pageNavPref.setSummary(C0180R.string.cer_pref_page_nav_horz_sum);
                pageNavPref.setValue("horz");
            } else {
                pageNavPref.setSummary(C0180R.string.cer_pref_page_nav_vert_sum);
                pageNavPref.setValue("vert");
            }
            pageNavPref.setDialogTitle(C0180R.string.cer_pref_page_nav_title);
            pageNavPref.setEntries(C0180R.array.cer_pref_page_nav_entries);
            pageNavPref.setEntryValues(C0180R.array.cer_pref_page_nav_values);
            pageNavPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.cerience.reader.app.SettingsScreen.7
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    if (newValue.equals("cont")) {
                        preference.setSummary(C0180R.string.cer_pref_page_nav_cont_sum);
                        return true;
                    }
                    if (newValue.equals("horz")) {
                        preference.setSummary(C0180R.string.cer_pref_page_nav_horz_sum);
                        return true;
                    }
                    preference.setSummary(C0180R.string.cer_pref_page_nav_vert_sum);
                    return true;
                }
            });
            if (!Utils.isNook()) {
                this.readAloudLangPref = new ListPreference(this);
                preferenceScreenCreatePreferenceScreen.addPreference(this.readAloudLangPref);
                this.readAloudLangPref.setKey(Prefs.KEY_READ_ALOUD_LANG);
                this.readAloudLangPref.setTitle(C0180R.string.cer_pref_read_aloud_lang_title);
                Locale locale = Prefs.getReadAloudLang(this);
                this.readAloudLangPref.setSummary(locale.getDisplayName(locale));
                this.readAloudLangPref.setValue(String.valueOf(locale.getLanguage()) + "|" + locale.getCountry());
                this.readAloudLangPref.setDialogTitle(C0180R.string.cer_pref_read_aloud_lang_title);
                this.textToSpeech = new TextToSpeech(this, this);
            }
            if (!Utils.isNook()) {
                CheckBoxPreference showStatusBarPref = new CheckBoxPreference(this);
                preferenceScreenCreatePreferenceScreen.addPreference(showStatusBarPref);
                showStatusBarPref.setKey(Prefs.KEY_SHOW_STATUS_BAR);
                showStatusBarPref.setTitle(C0180R.string.cer_pref_show_status_bar_title);
                showStatusBarPref.setSummary(C0180R.string.cer_pref_show_status_bar_sum);
                showStatusBarPref.setChecked(Prefs.getShowStatusBar(this));
            }
            CheckBoxPreference showToolbarsOnOpenPref = new CheckBoxPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(showToolbarsOnOpenPref);
            showToolbarsOnOpenPref.setKey(Prefs.KEY_SHOW_TOOLBARS);
            showToolbarsOnOpenPref.setTitle(C0180R.string.cer_pref_show_toolbars_title);
            showToolbarsOnOpenPref.setSummary(C0180R.string.cer_pref_show_toolbars_sum);
            showToolbarsOnOpenPref.setChecked(Prefs.getShowToolbars(this));
            CheckBoxPreference volumeKeyNavigationPref = new CheckBoxPreference(this);
            preferenceScreenCreatePreferenceScreen.addPreference(volumeKeyNavigationPref);
            volumeKeyNavigationPref.setKey(Prefs.KEY_VOLUME_KEY_NAVIGATION);
            volumeKeyNavigationPref.setTitle(C0180R.string.cer_pref_volume_key_nav_title);
            volumeKeyNavigationPref.setSummary(C0180R.string.cer_pref_volume_key_nav_sum);
            volumeKeyNavigationPref.setChecked(Prefs.getVolumeKeyNavigation(this));
        }
    }

    @Override // android.speech.tts.TextToSpeech.OnInitListener
    public void onInit(int status) {
        if (status == 0) {
            Locale[] availableLocales = Locale.getAvailableLocales();
            Vector<CharSequence> entriesVector = new Vector<>();
            Vector<CharSequence> valuesVector = new Vector<>();
            for (int i = 0; i < availableLocales.length; i++) {
                try {
                    int langAvailable = this.textToSpeech.isLanguageAvailable(availableLocales[i]);
                    if (langAvailable == 1) {
                        Locale locale = availableLocales[i];
                        if (locale.getVariant().length() == 0) {
                            entriesVector.add(locale.getDisplayName(locale));
                            valuesVector.add(String.valueOf(locale.getLanguage()) + "|" + locale.getCountry());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            int size = entriesVector.size();
            if (size > 0) {
                CharSequence[] entriesArray = new CharSequence[size];
                CharSequence[] valuesArray = new CharSequence[size];
                for (int i2 = 0; i2 < size; i2++) {
                    entriesArray[i2] = entriesVector.elementAt(i2);
                    valuesArray[i2] = valuesVector.elementAt(i2);
                }
                this.readAloudLangPref.setEntries(entriesArray);
                this.readAloudLangPref.setEntryValues(valuesArray);
                this.readAloudLangPref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.cerience.reader.app.SettingsScreen.8
                    @Override // android.preference.Preference.OnPreferenceChangeListener
                    public boolean onPreferenceChange(Preference preference, Object newValue) {
                        String temp = newValue.toString();
                        int sepIndex = temp.indexOf(124);
                        String language = temp.substring(0, sepIndex);
                        String country = temp.substring(sepIndex + 1);
                        Locale locale2 = new Locale(language, country);
                        preference.setSummary(locale2.getDisplayName(locale2));
                        return true;
                    }
                });
            } else {
                PreferenceScreen prefScreen = getPreferenceScreen();
                prefScreen.removePreference(this.readAloudLangPref);
                Preference installTTSPref = new Preference(this);
                prefScreen.addPreference(installTTSPref);
                installTTSPref.setTitle(C0180R.string.cer_pref_read_aloud_lang_title);
                installTTSPref.setSummary(C0180R.string.cer_pref_read_aloud_lang_sum);
                installTTSPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.cerience.reader.app.SettingsScreen.9
                    @Override // android.preference.Preference.OnPreferenceClickListener
                    public boolean onPreferenceClick(Preference preference) {
                        Intent intent = new Intent();
                        intent.setAction("android.speech.tts.engine.INSTALL_TTS_DATA");
                        SettingsScreen.this.startActivity(intent);
                        return true;
                    }
                });
            }
            this.textToSpeech.shutdown();
        }
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        finish();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCache(final ListPreference cacheSizePref, final long cacheNeeded) {
        new SerialAsyncTask<Void, Void, Void>() { // from class: com.cerience.reader.app.SettingsScreen.10
            private long cacheUsed;
            private long spaceAvailable;
            private long spaceTotal;

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.cerience.reader.app.SerialAsyncTask
            public Void doInBackground(Void... params) {
                this.cacheUsed = Cache.prune(SettingsScreen.this, cacheNeeded);
                try {
                    String cachePath = Device.getCachePath(SettingsScreen.this, null);
                    StatFs stats = new StatFs(cachePath);
                    this.spaceAvailable = ((long) stats.getAvailableBlocks()) * ((long) stats.getBlockSize());
                    this.spaceTotal = ((long) stats.getBlockCount()) * ((long) stats.getBlockSize());
                } catch (IllegalArgumentException e) {
                    e.printStackTrace();
                }
                return null;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.cerience.reader.app.SerialAsyncTask
            public void onPostExecute(Void result) {
                if (SettingsScreen.this.getWindow() != null) {
                    long cacheSize = Prefs.getCacheSize(SettingsScreen.this);
                    String summary = Utils.replace(SettingsScreen.this, C0180R.string.cer_pref_cache_size_sum, "%1", Utils.getHumanReadableSize(this.cacheUsed, true));
                    cacheSizePref.setSummary(Utils.replace(Utils.replace(Utils.replace(summary, "%2", Utils.getHumanReadableSize(cacheSize, false)), "%3", Utils.getHumanReadableSize(this.spaceAvailable, true)), "%4", Utils.getHumanReadableSize(this.spaceTotal, true)));
                }
            }
        }.execute(new Void[0]);
    }
}
