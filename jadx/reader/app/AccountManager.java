package com.cerience.reader.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Vector;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class AccountManager {
    private static AccountManager instance;
    private Vector<Account> accounts = load();
    private Account authenticatingAccount;
    private Context ctx;

    protected AccountManager(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    public static AccountManager getInstance(Context ctx) {
        if (instance == null) {
            instance = new AccountManager(ctx);
        }
        return instance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Account create(int type) {
        Account account = null;
        String name = null;
        if (type == 6) {
            name = this.ctx.getString(C0180R.string.cer_account_box);
        } else if (type == 4) {
            name = this.ctx.getString(C0180R.string.cer_account_dropbox);
        } else if (type == 5) {
            name = this.ctx.getString(C0180R.string.cer_account_google_drive);
        } else if (type == 7) {
            name = this.ctx.getString(C0180R.string.cer_account_microsoft_skydrive);
        }
        if (name != null) {
            int attempt = 1;
            String cloudPath = Device.getCachePath(this.ctx, Device.CACHE_DIR_CLOUD);
            do {
                String pathName = String.valueOf(cloudPath) + File.separator + name;
                if (attempt > 1) {
                    pathName = String.valueOf(pathName) + " (" + attempt + ")";
                }
                if (find(pathName) == null) {
                    if (type == 6) {
                        account = new Box(this.ctx, pathName);
                    } else if (type != 4) {
                        if (type != 5) {
                            if (type != 7) {
                                break;
                            }
                            account = new MicrosoftSkyDrive(this.ctx, pathName);
                        } else {
                            account = new GoogleDrive(this.ctx, pathName);
                        }
                    } else {
                        account = new Dropbox(this.ctx, pathName);
                    }
                    attempt++;
                } else {
                    attempt++;
                }
            } while (account == null);
        }
        return account;
    }

    public Account find(String pathName) {
        synchronized (this.accounts) {
            for (Account account : this.accounts) {
                if (account.contains(pathName)) {
                    return account;
                }
            }
            return null;
        }
    }

    public void finishAuthentication(Account account) {
        if (account != null && this.authenticatingAccount != null && account.equals(this.authenticatingAccount)) {
            synchronized (this.accounts) {
                boolean replaced = false;
                for (int i = 0; i < this.accounts.size(); i++) {
                    Account existingAccount = this.accounts.elementAt(i);
                    if (existingAccount.contains(account.getPath())) {
                        this.accounts.setElementAt(account, i);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    this.accounts.add(account);
                }
                save();
            }
        }
        this.authenticatingAccount = null;
    }

    public Vector<Account> getAccounts() {
        Vector<Account> vector;
        synchronized (this.accounts) {
            vector = (Vector) this.accounts.clone();
        }
        return vector;
    }

    public FileItem[] getFileItems(boolean addable) {
        FileItem[] fileItems;
        if (addable) {
            boolean marketAvailable = Utils.isMarketAvailable(this.ctx);
            fileItems = new FileItem[marketAvailable ? 4 : 3];
            int index = 0 + 1;
            fileItems[0] = new FileItem(this.ctx.getString(C0180R.string.cer_account_box), -1L, -1L, 6);
            int index2 = index + 1;
            fileItems[index] = new FileItem(this.ctx.getString(C0180R.string.cer_account_dropbox), -1L, -1L, 4);
            if (marketAvailable) {
                fileItems[index2] = new FileItem(this.ctx.getString(C0180R.string.cer_account_google_drive), -1L, -1L, 5);
                index2++;
            }
            int index3 = index2 + 1;
            fileItems[index2] = new FileItem(this.ctx.getString(C0180R.string.cer_account_microsoft_skydrive), -1L, -1L, 7);
        } else {
            synchronized (this.accounts) {
                fileItems = new FileItem[this.accounts.size()];
                for (int i = 0; i < fileItems.length; i++) {
                    Account account = this.accounts.get(i);
                    fileItems[i] = new FileItem(account.getPath(), -1L, -1L, account.getType());
                }
            }
        }
        Arrays.sort(fileItems, new Comparator<FileItem>() { // from class: com.cerience.reader.app.AccountManager.1
            @Override // java.util.Comparator
            public int compare(FileItem f1, FileItem f2) {
                int retVal = f1.getName(AccountManager.this.ctx).compareToIgnoreCase(f2.getName(AccountManager.this.ctx));
                if (retVal == 0) {
                    return f1.getDetails(AccountManager.this.ctx).compareToIgnoreCase(f2.getDetails(AccountManager.this.ctx));
                }
                return retVal;
            }
        });
        return fileItems;
    }

    private Vector<Account> load() {
        Vector<Account> accounts = new Vector<>();
        synchronized (accounts) {
            SharedPreferences sp = Prefs.getSharedPreferences(this.ctx);
            int i = 1;
            while (true) {
                String key = Prefs.KEY_ACCOUNT_PREFIX + i;
                if (sp.contains(key)) {
                    String str = sp.getString(key, StringUtils.EMPTY);
                    Pattern pattern = Pattern.compile("[|]");
                    String[] values = pattern.split(str);
                    int type = Integer.valueOf(values[0]).intValue();
                    if (type == 6) {
                        accounts.add(new Box(this.ctx, values));
                    } else if (type == 4) {
                        accounts.add(new Dropbox(this.ctx, values));
                    } else if (type == 5) {
                        accounts.add(new GoogleDrive(this.ctx, values));
                    } else if (type == 7) {
                        accounts.add(new MicrosoftSkyDrive(this.ctx, values));
                    }
                    i++;
                }
            }
        }
        return accounts;
    }

    public void remove(String pathName, OperationListener operationListener) {
        synchronized (this.accounts) {
            Account account = find(pathName);
            if (account != null) {
                this.accounts.remove(account);
                account.remove(operationListener);
                save();
            }
        }
    }

    public void resumeAuthentication(Activity activity, Intent intent, OperationListener operationListener) {
        if (this.authenticatingAccount != null) {
            if (this.authenticatingAccount instanceof Dropbox) {
                this.authenticatingAccount.resumeAuthentication(activity, intent, operationListener);
            } else if (((this.authenticatingAccount instanceof Box) || (this.authenticatingAccount instanceof GoogleDrive)) && intent != null) {
                this.authenticatingAccount.resumeAuthentication(activity, intent, operationListener);
            }
        }
    }

    private void save() {
        SharedPreferences sp = Prefs.getSharedPreferences(this.ctx);
        SharedPreferences.Editor spe = sp.edit();
        int i = 1;
        while (true) {
            String key = Prefs.KEY_ACCOUNT_PREFIX + i;
            if (!sp.contains(key)) {
                break;
            }
            spe.remove(key);
            i++;
        }
        synchronized (this.accounts) {
            int i2 = 1;
            for (Account account : this.accounts) {
                String key2 = Prefs.KEY_ACCOUNT_PREFIX + i2;
                String value = account.toString();
                spe.putString(key2, value);
                i2++;
            }
        }
        spe.commit();
    }

    public void showAddAccountDialog(Activity activity, OperationListener operationListener) {
        AddAccountDialog dlg = new AddAccountDialog(activity, operationListener);
        dlg.show();
    }

    public boolean startAuthentication(Activity activity, Account account, Intent intent, OperationListener operationListener) {
        if (!account.startAuthentication(activity, intent, operationListener)) {
            return false;
        }
        this.authenticatingAccount = account;
        return true;
    }

    public void update(Account account) {
        synchronized (this.accounts) {
            for (int i = 0; i < this.accounts.size(); i++) {
                Account existingAccount = this.accounts.elementAt(i);
                if (existingAccount.contains(account.getPath())) {
                    this.accounts.setElementAt(account, i);
                    save();
                    break;
                }
            }
        }
    }

    private class AddAccountDialog extends AlertDialog {
        protected AddAccountDialog(final Activity activity, final OperationListener operationListener) {
            super(activity);
            setCanceledOnTouchOutside(false);
            setTitle(C0180R.string.cer_menu_add_account);
            setIcon(0);
            Resources res = activity.getResources();
            setButton(-2, res.getString(C0180R.string.cer_misc_cancel), new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.AccountManager.AddAccountDialog.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    AddAccountDialog.this.dismiss();
                }
            });
            ListView listView = new ListView(activity);
            final FileItem[] fileItems = AccountManager.this.getFileItems(true);
            FileAdapter adapter = new FileAdapter(activity, null);
            listView.setAdapter((ListAdapter) adapter);
            adapter.update(fileItems, 2);
            setView(listView);
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.cerience.reader.app.AccountManager.AddAccountDialog.2
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (fileItems[position].getType() == 7) {
                        if (Build.VERSION.SDK_INT >= 9) {
                            Vector<Account> accounts = AccountManager.this.getAccounts();
                            Iterator<Account> it = accounts.iterator();
                            while (it.hasNext()) {
                                if (it.next().getType() == 7) {
                                    Utils.showAlertDlg((Context) activity, C0180R.string.cer_err_skydrive_multiple_accounts, false);
                                    return;
                                }
                            }
                        } else {
                            Utils.showAlertDlg((Context) activity, C0180R.string.cer_err_skydrive_incompatible_os, false);
                            return;
                        }
                    }
                    AddAccountDialog.this.dismiss();
                    Account account = AccountManager.this.create(fileItems[position].getType());
                    if (account != null) {
                        AccountManager.this.startAuthentication(activity, account, null, operationListener);
                    }
                }
            });
        }
    }
}
