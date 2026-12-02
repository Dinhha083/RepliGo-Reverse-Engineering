package com.cerience.reader.app;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.DialogFragment;
import android.support.v4.content.LocalBroadcastManager;
import android.view.ActionMode;
import android.view.ContextMenu;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class FilesFragment extends DialogFragment implements OperationListener, ThumbnailManager.ThumbnailListener, AdapterView.OnItemClickListener, AbsListView.OnScrollListener {
    public static final String ARG_CUR_DIR = "arg_cur_dir";
    public static final String ARG_FRAGMENT_ID = "arg_fragment_id";
    private static final int DIR_BACKWARD = -1;
    private static final int DIR_FORWARD = 1;
    public static final int FRAGMENT_ID_CLOUD = 3;
    public static final int FRAGMENT_ID_DEVICE = 2;
    public static final int FRAGMENT_ID_NONE = 0;
    public static final int FRAGMENT_ID_RECENT = 1;
    private static final int INVALID_POS = Integer.MIN_VALUE;
    private static final int RESERVE_CACHE_CAPACITY = 20000;
    public static final String TAG_OPEN_FILE_DIALOG = "tag_open_file_dialog";
    public static final String TAG_SELECT_FOLDER_DIALOG = "tag_select_folder_dialog";
    private AccountManager accountManager;
    private ActionMode actionMode;
    private DialogInterface.OnClickListener clickListener;
    private String curDir;
    private TextView emptyView;
    private FileAdapter fileAdapter;
    private int firstVisiblePos;
    private GridView gridView;
    private AdapterView.OnItemClickListener itemClickListener;
    private ListView listView;
    private TextView statusLabel;
    private SyncServiceReceiver syncServiceReceiver;
    private ThumbnailManager thumbnailManager;
    private OnViewChangedListener viewChangedListener;
    private String ext = FileFilterer.EXT_PDF;
    private int curPos = Integer.MIN_VALUE;
    private int thumbIncrement = 1;
    private boolean paused = false;
    private boolean scrolling = false;
    private HashMap<String, DirPosOffset> dirPosOffsets = new HashMap<>();

    interface OnViewChangedListener {
        void onItemsChanged();

        void onLayoutChanged();
    }

    public boolean canNavigateUp() {
        if (isDeviceFragment()) {
            return !this.curDir.equalsIgnoreCase(Device.getStorageRoot());
        }
        return isCloudFragment() && !this.curDir.equalsIgnoreCase(Device.getCachePath(getActivity(), Device.CACHE_DIR_CLOUD));
    }

    public void finishActionMode() {
        if (this.actionMode != null) {
            this.actionMode.finish();
        }
    }

    public String getCurDir() {
        return this.curDir;
    }

    public boolean navigateUp() {
        if (!canNavigateUp()) {
            return false;
        }
        saveDirPosOffset(true);
        setCurDir(FileItem.getParent(this.curDir));
        saveCurDir();
        return true;
    }

    private void promptRemoveRecent(final FileItem fileItem) {
        AlertDialog.Builder dlg = new AlertDialog.Builder(getActivity());
        dlg.setTitle(C0180R.string.cer_app_name);
        dlg.setMessage(C0180R.string.cer_err_recent_file_not_found);
        dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                Bookmarks.remove(FilesFragment.this.getActivity(), fileItem);
                RecentDocuments.remove(FilesFragment.this.getActivity(), fileItem);
                FilesFragment.this.refresh();
            }
        });
        dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
        dlg.show();
    }

    public synchronized void refresh() {
        if (this.actionMode != null) {
            this.actionMode.finish();
        }
        if (isRecentFragment()) {
            this.firstVisiblePos = Integer.MIN_VALUE;
            updateView(RecentDocuments.getFileItems(getActivity()));
            updateStatusBar(null);
        } else if (isDeviceFragment()) {
            updateStatusBar(getString(C0180R.string.cer_misc_please_wait));
            Device.list(getActivity(), this.curDir, this.ext, this);
        } else if (isCloudFragment()) {
            if (canNavigateUp()) {
                updateStatusBar(getString(C0180R.string.cer_misc_please_wait));
                Account account = this.accountManager.find(this.curDir);
                account.list(this.curDir, this);
                SyncService.syncFiles(getActivity());
            } else {
                this.firstVisiblePos = Integer.MIN_VALUE;
                FileItem[] fileItems = this.accountManager.getFileItems(false);
                if (fileItems.length > 0) {
                    SyncService.syncAccountInfo(getActivity());
                }
                updateView(fileItems);
                updateStatusBar(null);
            }
        }
    }

    public void setCurDir(String dir) {
        this.curDir = dir;
        refresh();
    }

    public void setOnClickListener(DialogInterface.OnClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnViewChangedListener(OnViewChangedListener listener) {
        this.viewChangedListener = listener;
    }

    @Override // android.support.v4.app.Fragment
    public boolean onContextItemSelected(MenuItem item) {
        if (!getUserVisibleHint()) {
            return false;
        }
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        FileItem[] fileItems = {(FileItem) getActiveView().getItemAtPosition(info.position)};
        switch (item.getItemId()) {
            case C0180R.id.cer_menu_delete /* 2131165295 */:
                delete(fileItems);
                break;
            case C0180R.id.cer_menu_share /* 2131165296 */:
                Intent intent = Utils.createShareIntent(getActivity(), fileItems[0].getName(getActivity()), Uri.fromFile(fileItems[0].getFile()));
                getActivity().startActivity(Intent.createChooser(intent, null));
                break;
            case C0180R.id.cer_menu_clear_recent /* 2131165297 */:
                RecentDocuments.remove(getActivity(), fileItems);
                refresh();
                break;
            case C0180R.id.cer_menu_rename /* 2131165298 */:
                RenameDialog renameDlg = new RenameDialog(getActivity(), this, fileItems[0]);
                renameDlg.show();
                break;
            case C0180R.id.cer_menu_details /* 2131165299 */:
                FileItem fileItem = fileItems[0];
                if (fileItem.isAccount()) {
                    Account account = this.accountManager.find(fileItem.getPath());
                    Utils.showAccountDetailsDlg(getActivity(), account);
                } else {
                    Utils.showFileDetailsDlg(getActivity(), fileItem);
                }
                break;
        }
        return true;
    }

    @Override // android.support.v4.app.DialogFragment, android.support.v4.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        String str;
        super.onCreate(savedInstanceState);
        Bundle args = savedInstanceState != null ? savedInstanceState : getArguments();
        if (args != null && (str = args.getString(ARG_CUR_DIR)) != null) {
            this.curDir = str;
        }
        if (this.curDir == null && isDeviceFragment()) {
            this.curDir = Prefs.getCurrentDeviceDirectory(getActivity());
        } else if (this.curDir == null && isCloudFragment()) {
            this.curDir = Prefs.getCurrentCloudDirectory(getActivity());
        }
        setHasOptionsMenu(true);
        this.accountManager = AccountManager.getInstance(getActivity());
        this.thumbnailManager = new ThumbnailManager(getActivity());
        this.fileAdapter = new FileAdapter(getActivity(), this.thumbnailManager);
    }

    @Override // android.support.v4.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (getTag() == TAG_SELECT_FOLDER_DIALOG) {
            this.ext = null;
        }
        View view = createView(LayoutInflater.from(getActivity()));
        view.setMinimumWidth(10000);
        view.setMinimumHeight(10000);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity()).setView(view).setNegativeButton(C0180R.string.cer_misc_cancel, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                if (FilesFragment.this.clickListener != null) {
                    FilesFragment.this.clickListener.onClick(dialog, whichButton);
                }
                dialog.dismiss();
            }
        });
        if (getTag() == TAG_OPEN_FILE_DIALOG) {
            builder.setTitle(C0180R.string.cer_menu_open);
        } else if (getTag() == TAG_SELECT_FOLDER_DIALOG) {
            builder.setTitle(C0180R.string.cer_misc_select_folder);
            builder.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    if (FilesFragment.this.clickListener != null) {
                        FilesFragment.this.clickListener.onClick(dialog, whichButton);
                    }
                    dialog.dismiss();
                }
            });
        }
        Dialog dlg = builder.create();
        dlg.setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.cerience.reader.app.FilesFragment.4
            @Override // android.content.DialogInterface.OnKeyListener
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (event.getAction() != 0 || keyCode != 4 || !FilesFragment.this.canNavigateUp()) {
                    return false;
                }
                FilesFragment.this.setCurDir(FileItem.getParent(FilesFragment.this.curDir));
                return true;
            }
        });
        return dlg;
    }

    @Override // android.support.v4.app.Fragment, android.view.View.OnCreateContextMenuListener
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (getDialog() == null) {
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
            FileItem fileItem = (FileItem) getActiveView().getItemAtPosition(info.position);
            if (!fileItem.isUp()) {
                getActivity().getMenuInflater().inflate(C0180R.menu.cer_file_actions, menu);
                updateMenu(menu, fileItem.isAccount() ? 1 : 0, 1, fileItem.isDirectory());
            }
        }
    }

    @Override // android.support.v4.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        getActivity().getMenuInflater().inflate(C0180R.menu.cer_files, menu);
    }

    @Override // android.support.v4.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (getDialog() == null) {
            return createView(inflater);
        }
        return null;
    }

    @Override // android.support.v4.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.thumbnailManager != null) {
            this.thumbnailManager.stop();
        }
    }

    @Override // android.support.v4.app.Fragment
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case C0180R.id.cer_menu_view_icons /* 2131165300 */:
                Prefs.setFileViewLayout(getActivity(), 1);
                if (this.viewChangedListener == null) {
                    return true;
                }
                this.viewChangedListener.onLayoutChanged();
                return true;
            case C0180R.id.cer_menu_view_list /* 2131165301 */:
                Prefs.setFileViewLayout(getActivity(), 2);
                if (this.viewChangedListener == null) {
                    return true;
                }
                this.viewChangedListener.onLayoutChanged();
                return true;
            case C0180R.id.cer_menu_refresh /* 2131165302 */:
                saveDirPosOffset(true);
                refresh();
                return true;
            case C0180R.id.cer_menu_clear_recent_docs /* 2131165303 */:
                RecentDocuments.removeAll(getActivity());
                refresh();
                return true;
            case C0180R.id.cer_menu_add_account /* 2131165304 */:
                this.accountManager.showAddAccountDialog(getActivity(), this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override // android.support.v4.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        int layout = Prefs.getFileViewLayout(getActivity());
        MenuItem item = menu.findItem(C0180R.id.cer_menu_view_list);
        item.setVisible(layout != 2);
        MenuItem item2 = menu.findItem(C0180R.id.cer_menu_view_icons);
        item2.setVisible(layout != 1);
        MenuItem item3 = menu.findItem(C0180R.id.cer_menu_refresh);
        if (item3 != null) {
            item3.setVisible(isDeviceFragment() || (isCloudFragment() && canNavigateUp()));
        }
        MenuItem item4 = menu.findItem(C0180R.id.cer_menu_clear_recent_docs);
        if (item4 != null) {
            item4.setVisible(isRecentFragment() && this.fileAdapter.getCount() > 0);
        }
        MenuItem item5 = menu.findItem(C0180R.id.cer_menu_add_account);
        if (item5 != null) {
            item5.setVisible(isCloudFragment());
        }
    }

    @Override // android.support.v4.app.Fragment
    public void onPause() {
        super.onPause();
        if (this.syncServiceReceiver != null) {
            LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(this.syncServiceReceiver);
            this.syncServiceReceiver = null;
        }
        this.paused = true;
        if (this.thumbnailManager != null) {
            this.thumbnailManager.cancelAll();
        }
        saveDirPosOffset(false);
    }

    @Override // android.support.v4.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.syncServiceReceiver == null) {
            this.syncServiceReceiver = new SyncServiceReceiver(this, null);
            IntentFilter intentFilter = new IntentFilter(SyncService.ACTION_SYNC_SERVICE);
            LocalBroadcastManager.getInstance(getActivity()).registerReceiver(this.syncServiceReceiver, intentFilter);
        }
        this.paused = false;
        refresh();
    }

    @Override // android.support.v4.app.DialogFragment, android.support.v4.app.Fragment
    public void onSaveInstanceState(Bundle args) {
        saveCurDir();
        super.onSaveInstanceState(args);
    }

    private int calcNextThumbnailPos(int requestedPos) {
        synchronized (this.fileAdapter) {
            if (this.thumbnailManager != null) {
                AbsListView fileView = getActiveView();
                int count = fileView.getCount();
                int firstPos = fileView.getFirstVisiblePosition();
                int lastPos = fileView.getLastVisiblePosition();
                if (lastPos < count) {
                    if (requestedPos >= firstPos && requestedPos <= lastPos) {
                        for (int pos = requestedPos; pos <= lastPos; pos++) {
                            FileItem fileItem = this.fileAdapter.getItem(pos);
                            if (fileItem.isFile() && fileItem.exists()) {
                                return pos;
                            }
                        }
                    }
                    if (this.thumbnailManager.cacheAvailable() > RESERVE_CACHE_CAPACITY) {
                        int thumbsPerScreen = (lastPos - firstPos) + 1;
                        int totalLoadedThumbs = thumbsPerScreen * 7;
                        int maxPos = Math.min(Math.max(firstPos - (totalLoadedThumbs / 2), 0) + totalLoadedThumbs, count - 1);
                        int minPos = Math.max(maxPos - totalLoadedThumbs, 0);
                        if (requestedPos > lastPos && requestedPos <= maxPos) {
                            for (int pos2 = requestedPos; pos2 <= maxPos; pos2++) {
                                FileItem fileItem2 = this.fileAdapter.getItem(pos2);
                                if (fileItem2.isFile() && fileItem2.exists()) {
                                    return pos2;
                                }
                            }
                        }
                        if (requestedPos > maxPos) {
                            requestedPos = firstPos - 1;
                            this.thumbIncrement = -1;
                        }
                        if (requestedPos >= minPos && requestedPos < firstPos) {
                            for (int pos3 = requestedPos; pos3 >= minPos; pos3--) {
                                FileItem fileItem3 = this.fileAdapter.getItem(pos3);
                                if (fileItem3.isFile() && fileItem3.exists()) {
                                    return pos3;
                                }
                            }
                        }
                    }
                }
                this.thumbIncrement = 1;
            }
            return Integer.MIN_VALUE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Intent createShareIntent() {
        int j;
        if (Build.VERSION.SDK_INT < 11) {
            return null;
        }
        String docTitle = null;
        AbsListView fileView = getActiveView();
        int checkedCount = fileView.getCheckedItemCount();
        int totalCount = fileView.getCount();
        Uri[] uris = new Uri[checkedCount];
        int i = 0;
        int j2 = 0;
        while (i < totalCount && j2 < checkedCount) {
            if (fileView.isItemChecked(i)) {
                FileItem fileItem = (FileItem) fileView.getItemAtPosition(i);
                j = j2 + 1;
                uris[j2] = Uri.fromFile(fileItem.getFile());
                if (checkedCount == 1) {
                    docTitle = fileItem.getName(getActivity());
                }
            } else {
                j = j2;
            }
            i++;
            j2 = j;
        }
        if (checkedCount == 1) {
            Intent intent = Utils.createShareIntent(getActivity(), docTitle, uris[0]);
            return intent;
        }
        Intent intent2 = Utils.createShareIntent(getActivity(), uris);
        return intent2;
    }

    private View createView(LayoutInflater inflater) {
        View view = inflater.inflate(C0180R.layout.cer_files, (ViewGroup) null);
        this.statusLabel = (TextView) view.findViewById(C0180R.id.cer_status_label);
        this.emptyView = (TextView) view.findViewById(android.R.id.empty);
        this.gridView = (GridView) view.findViewById(C0180R.id.cer_grid);
        int size = Utils.getThumbSize(getActivity());
        this.gridView.setColumnWidth((size * 120) / 100);
        initFileView(this.gridView, view);
        this.listView = (ListView) view.findViewById(C0180R.id.cer_list_with_icons);
        initFileView(this.listView, view);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void delete(final FileItem[] fileItems) {
        String msg;
        AlertDialog.Builder dlg = new AlertDialog.Builder(getActivity());
        dlg.setTitle(C0180R.string.cer_app_name);
        if (fileItems.length == 1) {
            msg = Utils.replace(getActivity(), C0180R.string.cer_confirm_delete, "%1", fileItems[0].getName(getActivity()));
        } else {
            msg = Utils.replace(getActivity(), C0180R.string.cer_confirm_delete_multiple, "%1", Integer.toString(fileItems.length));
        }
        dlg.setMessage(msg);
        dlg.setPositiveButton(C0180R.string.cer_misc_yes, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                if (fileItems[0].isAccount()) {
                    for (FileItem fileItem : fileItems) {
                        FilesFragment.this.accountManager.remove(fileItem.getPath(), FilesFragment.this);
                    }
                    FilesFragment.this.setCurDir(Device.getCachePath(FilesFragment.this.getActivity(), Device.CACHE_DIR_CLOUD));
                    FilesFragment.this.saveCurDir();
                    return;
                }
                FileItem[] deviceItems = FilesFragment.this.getFilteredItems(fileItems, null);
                if (deviceItems.length > 0) {
                    Device.delete(FilesFragment.this.getActivity(), deviceItems, FilesFragment.this);
                }
                Vector<Account> accounts = FilesFragment.this.accountManager.getAccounts();
                for (Account account : accounts) {
                    FileItem[] remoteItems = FilesFragment.this.getFilteredItems(fileItems, account);
                    if (remoteItems.length > 0) {
                        account.delete(FilesFragment.this.getActivity(), remoteItems, FilesFragment.this);
                    }
                }
            }
        });
        dlg.setNegativeButton(C0180R.string.cer_misc_no, (DialogInterface.OnClickListener) null);
        dlg.show().setCanceledOnTouchOutside(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public AbsListView getActiveView() {
        return Prefs.getFileViewLayout(getActivity()) == 2 ? this.listView : this.gridView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCloudFragment() {
        Bundle args = getArguments();
        return args != null && args.getInt(ARG_FRAGMENT_ID, 0) == 3;
    }

    private boolean isDeviceFragment() {
        Bundle args = getArguments();
        return args != null && args.getInt(ARG_FRAGMENT_ID, 0) == 2;
    }

    private boolean isRecentFragment() {
        Bundle args = getArguments();
        return args != null && args.getInt(ARG_FRAGMENT_ID, 0) == 1;
    }

    private void initFileView(AbsListView fileView, View view) {
        fileView.setOnItemClickListener(this);
        fileView.setOnScrollListener(this);
        if (getTag() != TAG_SELECT_FOLDER_DIALOG && getTag() != TAG_OPEN_FILE_DIALOG) {
            if (Build.VERSION.SDK_INT >= 11) {
                if (getDialog() == null) {
                    fileView.setChoiceMode(3);
                    fileView.setMultiChoiceModeListener(new MyMultiChoiceModeListener(this, null));
                    return;
                }
                return;
            }
            registerForContextMenu(fileView);
            return;
        }
        if (Utils.isNook()) {
            view.setBackgroundColor(-16777216);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public FileItem getCheckedItem() {
        AbsListView fileView = getActiveView();
        int totalCount = fileView.getCount();
        for (int i = 0; i < totalCount; i++) {
            if (fileView.isItemChecked(i)) {
                return (FileItem) fileView.getItemAtPosition(i);
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public FileItem[] getCheckedItems() {
        int j;
        AbsListView fileView = getActiveView();
        int checkedCount = fileView.getCheckedItemCount();
        int totalCount = fileView.getCount();
        FileItem[] fileItems = new FileItem[checkedCount];
        int i = 0;
        int j2 = 0;
        while (i < totalCount && j2 < checkedCount) {
            if (fileView.isItemChecked(i)) {
                j = j2 + 1;
                fileItems[j2] = (FileItem) fileView.getItemAtPosition(i);
            } else {
                j = j2;
            }
            i++;
            j2 = j;
        }
        return fileItems;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public FileItem[] getFilteredItems(FileItem[] fileItems, Account account) {
        ArrayList<FileItem> filteredItems = new ArrayList<>();
        if (account == null) {
            String cloudPath = Device.getCachePath(getActivity(), Device.CACHE_DIR_CLOUD).toLowerCase();
            for (FileItem fileItem : fileItems) {
                if (!fileItem.getPath().toLowerCase().startsWith(cloudPath)) {
                    filteredItems.add(fileItem);
                }
            }
        } else {
            for (FileItem fileItem2 : fileItems) {
                if (account.contains(fileItem2.getPath())) {
                    filteredItems.add(fileItem2);
                }
            }
        }
        return (FileItem[]) filteredItems.toArray(new FileItem[filteredItems.size()]);
    }

    private int nextThumbnail(int pos) {
        synchronized (this.fileAdapter) {
            if (this.thumbnailManager == null) {
                return Integer.MIN_VALUE;
            }
            int nextPos = calcNextThumbnailPos(pos);
            if (nextPos != Integer.MIN_VALUE) {
                AbsListView fileView = getActiveView();
                FileItem fileItem = this.fileAdapter.getItem(nextPos);
                this.fileAdapter.setProgressPos(nextPos);
                this.thumbnailManager.loadThumbnail(fileItem, nextPos, fileView, this);
            }
            this.curPos = nextPos;
            return nextPos;
        }
    }

    public void saveCurDir() {
        if (this.curDir != null && getTag() != TAG_SELECT_FOLDER_DIALOG && getTag() != TAG_OPEN_FILE_DIALOG) {
            if (isDeviceFragment()) {
                Prefs.setCurrentDeviceDirectory(getActivity(), this.curDir);
            } else if (isCloudFragment()) {
                Prefs.setCurrentCloudDirectory(getActivity(), this.curDir);
            }
        }
    }

    private void saveDirPosOffset(boolean reset) {
        if (!isRecentFragment()) {
            if (reset) {
                this.dirPosOffsets.put(this.curDir, new DirPosOffset(0, 0));
                return;
            }
            AbsListView fileView = getActiveView();
            int pos = fileView.getFirstVisiblePosition();
            View view = fileView.getChildAt(0);
            int offset = view != null ? view.getTop() : 0;
            this.dirPosOffsets.put(this.curDir, new DirPosOffset(pos, offset));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:9:0x001e  */
    public void selectAll() {
        AbsListView fileView = getActiveView();
        int count = fileView.getCount();
        for (int pos = 0; pos < count; pos++) {
            if (pos == 0) {
                FileItem fileItem = (FileItem) fileView.getItemAtPosition(0);
                if (!fileItem.isUp()) {
                    fileView.setItemChecked(pos, true);
                }
            } else {
                fileView.setItemChecked(pos, true);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateActionMode() {
        if (this.actionMode != null) {
            AbsListView fileView = getActiveView();
            int checkedCount = fileView.getCheckedItemCount();
            int accountsChecked = 0;
            boolean folderChecked = false;
            int totalCount = fileView.getCount();
            for (int i = 0; i < totalCount; i++) {
                if (fileView.isItemChecked(i)) {
                    FileItem fileItem = (FileItem) fileView.getItemAtPosition(i);
                    if (fileItem.isAccount()) {
                        accountsChecked++;
                    } else if (fileItem.isDirectory()) {
                        folderChecked = true;
                    }
                }
            }
            updateMenu(this.actionMode.getMenu(), accountsChecked, checkedCount, folderChecked);
            String title = Utils.replace(getActivity(), C0180R.string.cer_misc_num_selected, "%1", Integer.toString(checkedCount));
            ((Button) this.actionMode.getCustomView()).setText(title);
            this.actionMode.invalidate();
        }
    }

    private void updateMenu(Menu menu, int accountsChecked, int checkedCount, boolean folderChecked) {
        menu.findItem(C0180R.id.cer_menu_clear_recent).setVisible(isRecentFragment() && checkedCount > 0);
        menu.findItem(C0180R.id.cer_menu_delete).setVisible(checkedCount > 0);
        menu.findItem(C0180R.id.cer_menu_details).setVisible(checkedCount == 1);
        menu.findItem(C0180R.id.cer_menu_rename).setVisible(checkedCount == 1 && accountsChecked == 0);
        menu.findItem(C0180R.id.cer_menu_share).setVisible((checkedCount <= 0 || folderChecked || isCloudFragment()) ? false : true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateStatusBar(String status) {
        if (this.statusLabel != null && !SyncService.isUploading()) {
            if (status == null) {
                if (isRecentFragment()) {
                    this.statusLabel.setText(C0180R.string.cer_misc_recent_documents);
                    return;
                }
                if (isDeviceFragment()) {
                    this.statusLabel.setText(this.curDir);
                    return;
                }
                if (isCloudFragment()) {
                    if (canNavigateUp()) {
                        Account account = this.accountManager.find(this.curDir);
                        String str = account.getAccountName();
                        if (account.getUserName() != null) {
                            str = String.valueOf(str) + " (" + account.getUserName() + ")";
                        }
                        String path = account.getRemotePath(this.curDir);
                        if (!path.equalsIgnoreCase(Account.DIR_ROOT)) {
                            str = String.valueOf(str) + path;
                        }
                        this.statusLabel.setText(str);
                        return;
                    }
                    this.statusLabel.setText(C0180R.string.cer_misc_cloud_accounts);
                    return;
                }
                return;
            }
            this.statusLabel.setText(status);
        }
    }

    public void updateView(FileItem[] fileItems) {
        if (Prefs.getFileViewLayout(getActivity()) == 2) {
            this.gridView.setAdapter((ListAdapter) null);
            this.gridView.setEmptyView(null);
            this.gridView.setVisibility(8);
            if (this.listView.getAdapter() == null) {
                this.listView.setAdapter((ListAdapter) this.fileAdapter);
            }
            this.listView.setEmptyView(this.emptyView);
            this.listView.setVisibility(0);
            synchronized (this.fileAdapter) {
                this.fileAdapter.update(fileItems, 2);
            }
        } else {
            this.listView.setAdapter((ListAdapter) null);
            this.listView.setEmptyView(null);
            this.listView.setVisibility(8);
            if (this.gridView.getAdapter() == null) {
                this.gridView.setAdapter((ListAdapter) this.fileAdapter);
            }
            this.gridView.setEmptyView(this.emptyView);
            this.gridView.setVisibility(0);
            synchronized (this.fileAdapter) {
                this.fileAdapter.update(fileItems, 1);
            }
        }
        if (isRecentFragment()) {
            this.emptyView.setText(C0180R.string.cer_no_recent);
        } else if (isCloudFragment() && !canNavigateUp() && fileItems != null && fileItems.length == 0) {
            this.emptyView.setText(C0180R.string.cer_no_accounts);
        } else {
            this.emptyView.setText(C0180R.string.cer_no_files);
        }
        if (this.thumbnailManager != null && fileItems != null) {
            for (FileItem fileItem : fileItems) {
                if (fileItem.isFile()) {
                    this.thumbnailManager.verifyThumbnail(fileItem);
                }
            }
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
        if (this.actionMode == null) {
            FileItem fileItem = (FileItem) parent.getItemAtPosition(position);
            if (fileItem.isUp()) {
                navigateUp();
                return;
            }
            if (fileItem.isAccount() || fileItem.isDirectory()) {
                saveDirPosOffset(false);
                setCurDir(fileItem.getPath());
                saveCurDir();
                return;
            }
            Account account = this.accountManager.find(fileItem.getPath());
            if (account != null) {
                FileItem[] fileItems = {fileItem};
                account.download(getActivity(), fileItems, true, this);
                return;
            }
            if (isRecentFragment()) {
                if (fileItem.exists()) {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.fromFile(fileItem.getFile()), getActivity(), RenderScreen.class);
                    intent.putExtra("fileItem", fileItem.toString());
                    startActivity(intent);
                    return;
                }
                promptRemoveRecent(fileItem);
                return;
            }
            if (isDeviceFragment()) {
                if (fileItem.exists()) {
                    if (this.itemClickListener != null) {
                        this.itemClickListener.onItemClick(parent, v, position, id);
                        return;
                    }
                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.fromFile(fileItem.getFile()), getActivity(), RenderScreen.class);
                    intent2.putExtra("fileItem", fileItem.toString());
                    startActivity(intent2);
                    return;
                }
                AlertDialog.Builder dlg = new AlertDialog.Builder(getActivity());
                dlg.setTitle(C0180R.string.cer_app_name);
                dlg.setMessage(C0180R.string.cer_err_open_file);
                dlg.setPositiveButton(C0180R.string.cer_misc_ok, (DialogInterface.OnClickListener) null);
                dlg.show();
            }
        }
    }

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
        if (visibleItemCount > 0) {
            if (this.thumbnailManager != null && !this.scrolling && this.firstVisiblePos == Integer.MIN_VALUE) {
                this.thumbnailManager.cancelAll();
                this.thumbIncrement = 1;
                nextThumbnail(firstVisibleItem);
            }
            this.firstVisiblePos = firstVisibleItem;
        }
    }

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScrollStateChanged(AbsListView view, int scrollState) {
        if (this.thumbnailManager != null) {
            if (scrollState != 0) {
                this.scrolling = true;
                AbsListView fileView = getActiveView();
                if (this.curPos < fileView.getFirstVisiblePosition() || this.curPos > fileView.getLastVisiblePosition()) {
                    this.thumbnailManager.cancelAll();
                    return;
                }
                return;
            }
            if (this.scrolling) {
                this.scrolling = false;
                this.thumbIncrement = 1;
                this.thumbnailManager.cancelAll();
                nextThumbnail(this.firstVisiblePos);
            }
        }
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onAuthenticationFailed(final Account account, final Intent intent, int resId) {
        if (resId == C0180R.string.cer_err_authorization_required) {
            updateStatusBar(getString(C0180R.string.cer_err_connection_status));
            AlertDialog.Builder dlg = new AlertDialog.Builder(getActivity());
            dlg.setTitle(C0180R.string.cer_app_name);
            dlg.setMessage(resId);
            dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.6
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    if (!FilesFragment.this.accountManager.startAuthentication(FilesFragment.this.getActivity(), account, intent, FilesFragment.this)) {
                        Utils.showAlertDlg((Context) FilesFragment.this.getActivity(), C0180R.string.cer_err_operation_failed, false);
                    }
                }
            });
            dlg.setNegativeButton(C0180R.string.cer_misc_cancel, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    FilesFragment.this.accountManager.finishAuthentication(null);
                }
            });
            dlg.setCancelable(false);
            dlg.show();
            return;
        }
        this.accountManager.finishAuthentication(null);
        Utils.showAlertDlg((Context) getActivity(), resId, false);
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onAuthenticationSucceeded(Account account) {
        this.accountManager.finishAuthentication(account);
        setCurDir(Device.getCachePath(getActivity(), Device.CACHE_DIR_CLOUD));
        saveCurDir();
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onFilesDownloaded(FileItem[] fileItems, boolean openAfterDownload) {
        if (openAfterDownload) {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.fromFile(fileItems[0].getFile()), getActivity(), RenderScreen.class);
            intent.putExtra("fileItem", fileItems[0].toString());
            startActivity(intent);
        }
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onFileRename(FileItem fileItem, String newPath) {
        if ((fileItem.isAccount() && fileItem.getName(getActivity()).equals(newPath)) || fileItem.getPath().equalsIgnoreCase(newPath)) {
            if (this.actionMode != null) {
                this.actionMode.finish();
                return;
            }
            return;
        }
        Account account = this.accountManager.find(fileItem.getPath());
        if (account != null) {
            if (account.getPath().equalsIgnoreCase(fileItem.getPath())) {
                account.setAccountName(newPath);
                this.accountManager.update(account);
                refresh();
                return;
            }
            account.rename(getActivity(), fileItem, newPath, this);
            return;
        }
        Device.rename(fileItem, newPath, this);
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onFileRenamed(FileItem fileItem, String newPath) {
        Bookmarks.rename(getActivity(), fileItem, newPath);
        RecentDocuments.rename(getActivity(), fileItem, newPath);
        if (this.viewChangedListener != null) {
            this.viewChangedListener.onItemsChanged();
        }
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onFilesDeleted(FileItem[] fileItems) {
        Bookmarks.remove(getActivity(), fileItems);
        RecentDocuments.remove(getActivity(), fileItems);
        if (this.viewChangedListener != null) {
            this.viewChangedListener.onItemsChanged();
        }
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onFilesListed(String dir, FileItem[] fileItems, boolean finalList) {
        DirPosOffset dirPosOffset;
        if (this.paused) {
            return;
        }
        if (dir == null || dir.equalsIgnoreCase(this.curDir)) {
            if (fileItems != null) {
                this.firstVisiblePos = Integer.MIN_VALUE;
                updateView(fileItems);
                if (!this.scrolling && (dirPosOffset = this.dirPosOffsets.get(this.curDir)) != null && dirPosOffset.pos < fileItems.length) {
                    AbsListView fileView = getActiveView();
                    if (fileView instanceof ListView) {
                        ((ListView) fileView).setSelectionFromTop(dirPosOffset.pos, dirPosOffset.offset);
                    } else if (Build.VERSION.SDK_INT >= 11) {
                        fileView.smoothScrollToPositionFromTop(dirPosOffset.pos, dirPosOffset.offset, 0);
                    } else {
                        fileView.setSelection(dirPosOffset.pos);
                    }
                }
            }
            if (finalList) {
                updateStatusBar(null);
            }
        }
    }

    @Override // com.cerience.reader.app.OperationListener
    public void onOperationFailed(FileItem fileItem, int resId) {
        if (resId == C0180R.string.cer_err_connection_status) {
            updateStatusBar(getString(resId));
            return;
        }
        if (isRecentFragment() && fileItem != null && resId == C0180R.string.cer_err_open_unavailable) {
            promptRemoveRecent(fileItem);
            return;
        }
        Utils.showAlertDlg((Context) getActivity(), resId, false);
        saveDirPosOffset(false);
        refresh();
    }

    @Override // com.cerience.reader.app.ThumbnailManager.ThumbnailListener
    public void onThumbnailComplete(FileItem fileItem, int pos, Bitmap bitmap) {
        synchronized (this.fileAdapter) {
            if (!this.paused) {
                int nextPos = Integer.MIN_VALUE;
                AbsListView fileView = getActiveView();
                if (this.scrolling && (pos < fileView.getFirstVisiblePosition() || pos >= fileView.getLastVisiblePosition())) {
                    this.curPos = Integer.MIN_VALUE;
                } else {
                    nextPos = nextThumbnail(this.thumbIncrement + pos);
                }
                if ((pos >= fileView.getFirstVisiblePosition() && pos <= fileView.getLastVisiblePosition()) || (nextPos >= fileView.getFirstVisiblePosition() && nextPos <= fileView.getLastVisiblePosition())) {
                    this.fileAdapter.setProgressPos(nextPos);
                    this.fileAdapter.notifyDataSetChanged();
                }
            }
        }
    }

    private class MyMultiChoiceModeListener implements AbsListView.MultiChoiceModeListener {
        private MyMultiChoiceModeListener() {
        }

        /* synthetic */ MyMultiChoiceModeListener(FilesFragment filesFragment, MyMultiChoiceModeListener myMultiChoiceModeListener) {
            this();
        }

        @Override // android.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            switch (item.getItemId()) {
                case C0180R.id.cer_menu_delete /* 2131165295 */:
                    FilesFragment.this.delete(FilesFragment.this.getCheckedItems());
                    break;
                case C0180R.id.cer_menu_share /* 2131165296 */:
                    Intent intent = FilesFragment.this.createShareIntent();
                    FilesFragment.this.getActivity().startActivity(Intent.createChooser(intent, null));
                    break;
                case C0180R.id.cer_menu_clear_recent /* 2131165297 */:
                    RecentDocuments.remove(FilesFragment.this.getActivity(), FilesFragment.this.getCheckedItems());
                    FilesFragment.this.refresh();
                    break;
                case C0180R.id.cer_menu_rename /* 2131165298 */:
                    RenameDialog renameDlg = new RenameDialog(FilesFragment.this.getActivity(), FilesFragment.this, FilesFragment.this.getCheckedItem());
                    renameDlg.show();
                    break;
                case C0180R.id.cer_menu_details /* 2131165299 */:
                    FileItem fileItem = FilesFragment.this.getCheckedItem();
                    if (fileItem.isAccount()) {
                        Account account = FilesFragment.this.accountManager.find(fileItem.getPath());
                        Utils.showAccountDetailsDlg(FilesFragment.this.getActivity(), account);
                    } else {
                        Utils.showFileDetailsDlg(FilesFragment.this.getActivity(), fileItem);
                    }
                    break;
            }
            return true;
        }

        @Override // android.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            FilesFragment.this.actionMode = mode;
            FilesFragment.this.getActivity().getMenuInflater().inflate(C0180R.menu.cer_file_actions, menu);
            Spinner spinner = new Spinner(FilesFragment.this.getActivity());
            Button btn = new Button(FilesFragment.this.getActivity());
            btn.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
            btn.setBackgroundDrawable(spinner.getBackground());
            btn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.FilesFragment.MyMultiChoiceModeListener.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    PopupMenu popup = new PopupMenu(FilesFragment.this.getActivity(), v);
                    popup.getMenuInflater().inflate(C0180R.menu.cer_select_all, popup.getMenu());
                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.cerience.reader.app.FilesFragment.MyMultiChoiceModeListener.1.1
                        @Override // android.widget.PopupMenu.OnMenuItemClickListener
                        public boolean onMenuItemClick(MenuItem item) {
                            FilesFragment.this.selectAll();
                            return true;
                        }
                    });
                    popup.show();
                }
            });
            mode.setCustomView(btn);
            onItemCheckedStateChanged(mode, -1, -1L, true);
            return true;
        }

        @Override // android.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode mode) {
            FilesFragment.this.actionMode = null;
        }

        @Override // android.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override // android.widget.AbsListView.MultiChoiceModeListener
        public void onItemCheckedStateChanged(ActionMode mode, int position, long id, boolean checked) {
            if (checked && position == 0) {
                AbsListView fileView = FilesFragment.this.getActiveView();
                FileItem fileItem = (FileItem) fileView.getItemAtPosition(0);
                if (fileItem.isUp()) {
                    fileView.setItemChecked(0, false);
                }
            }
            FilesFragment.this.updateActionMode();
        }
    }

    private static class DirPosOffset {
        public int offset;
        public int pos;

        public DirPosOffset(int pos, int offset) {
            this.pos = pos;
            this.offset = offset;
        }
    }

    private class SyncServiceReceiver extends BroadcastReceiver {
        private SyncServiceReceiver() {
        }

        /* synthetic */ SyncServiceReceiver(FilesFragment filesFragment, SyncServiceReceiver syncServiceReceiver) {
            this();
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String status;
            if (intent.getAction().equals(SyncService.ACTION_SYNC_SERVICE)) {
                String type = intent.getStringExtra(SyncService.EXTRA_SYNC_TYPE);
                if (type.equals(SyncService.EXTRA_TYPE_ACCOUNT_INFO)) {
                    if (FilesFragment.this.isResumed() && FilesFragment.this.isCloudFragment() && !FilesFragment.this.canNavigateUp()) {
                        FilesFragment.this.refresh();
                        return;
                    }
                    return;
                }
                if (type.equals(SyncService.EXTRA_TYPE_FILES)) {
                    String name = intent.getStringExtra(SyncService.EXTRA_UPLOAD_NAME);
                    int progress = intent.getIntExtra(SyncService.EXTRA_UPLOAD_PROGRESS, 100);
                    if (name != null && progress <= 100) {
                        if (progress >= 0) {
                            String status2 = FilesFragment.this.getString(C0180R.string.cer_misc_uploading_progress);
                            status = Utils.replace(Utils.replace(status2, "%1", name), "%2", Integer.toString(progress));
                        } else {
                            String status3 = FilesFragment.this.getString(C0180R.string.cer_misc_uploading_indeterminate);
                            status = Utils.replace(status3, "%1", name);
                        }
                        if (FilesFragment.this.statusLabel != null) {
                            FilesFragment.this.statusLabel.setText(status);
                        }
                    }
                    if (progress == 100) {
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() { // from class: com.cerience.reader.app.FilesFragment.SyncServiceReceiver.1
                            @Override // java.lang.Runnable
                            public void run() {
                                FilesFragment.this.updateStatusBar(null);
                            }
                        }, 1000L);
                    }
                }
            }
        }
    }
}
